package com.example.defyingtheheavens;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Sleeping on a planet's land skips that planet's night (the user's word, 2026-11-28: "sleeping should skip the night by on a planet").
 * Vanilla's sleep sets its level's clock, and the planets' lands keep the Overworld's (every realm's: PlanetDay), so a bed there only woke
 * its sleeper at the dawn of the place. Now each planet sleeps as vanilla's sleep reckons a realm: when enough of the players on its land
 * are deep asleep (the playersSleepingPercentage rule; a bed's first hundred ticks: ServerLevel#tick's own reckoning), its day goes on to
 * the next sunrise where its first sleeper lies (its day time there the next whole day, as vanilla sets its level's) and its sleepers wake.
 * The Overworld's clock, every other planet's day and /time are untouched: the days slept away are the planet's own
 * (PlanetDay#sleptAhead), kept with the world and sent to every client. With doDaylightCycle off its sleepers only wake, as vanilla's.
 * On a server the count of sleepers (vanilla's "x/y players sleeping") is each planet's, told to its own players. Rain isn't cleared by it:
 * a planet's weather is the Overworld's; so only a night is slept away (in a thunderstorm by day its sleepers only wake).
 */
public final class PlanetSleep {
	private PlanetSleep() {}

	/** Each planet's last tally (as vanilla's SleepStatus): {players on its land but spectators, those asleep}, by planet index. */
	private static final Map<Integer, int[]> TALLIES = new HashMap<>();

	public static void register() {
		ServerLifecycleEvents.SERVER_STARTED.register(server -> PlanetDay.setSleptAhead(Data.get(server).ahead));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			PlanetDay.forgetSleptAhead();
			TALLIES.clear();
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> send(handler.getPlayer()));
	}

	/**
	 * Each tick of the planets' lands, where vanilla's own sleep is reckoned (ServerLevelDayMixin: its tally for the whole level is never
	 * kept there, so it never skips or wakes all).
	 */
	public static void tick(ServerLevel level) {
		boolean anyAsleep = false;
		for (ServerPlayer p : level.players()) {
			if (p.isSleeping()) {
				anyAsleep = true;
				break;
			}
		}
		if (!anyAsleep) return;
		reckon(level, level.players(), level.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE),
				level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT));
	}

	/**
	 * A planet whose {@code players} on its land (in {@code level}, the planets' lands) are enough of them deep asleep, as vanilla's
	 * SleepStatus counts ({@code percent} of those not spectating, one at least): its night skipped while the days go by
	 * ({@code daylight}), and its sleepers woken. Each planet by its own.
	 */
	static void reckon(ServerLevel level, List<ServerPlayer> players, int percent, boolean daylight) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return;
		for (Map.Entry<AstralPlanets.Planet, List<ServerPlayer>> on : byPlanet(planets, players).entrySet()) {
			int active = 0, deep = 0;
			ServerPlayer first = null;
			for (ServerPlayer p : on.getValue()) {
				if (p.isSpectator()) continue;
				active++;
				if (p.isSleepingLongEnough()) {
					deep++;
					if (first == null) first = p;
				}
			}
			if (first == null || deep < needed(active, percent)) continue;
			AstralPlanets.Planet planet = on.getKey();
			if (daylight) {
				// The day time where its first sleeper lies, on to the next whole day (vanilla's: the level's + a day, less its share of one).
				// Only a night: in a thunderstorm by day (one may sleep then) its sleepers only wake. Vanilla's sleep clears the storm, but a
				// planet's weather is the Overworld's and isn't cleared, so they'd sleep one day after another away (DNF round 1's review).
				double x = first.getSleepingPos().map(bed -> bed.getX() + 0.5).orElse(first.getX());
				long now = PlanetDay.dayTime(level.getLevelData().getDayTime(), planet, x);
				if (PlanetDay.nightBesidesThunder(level, now)) {
					long next = now + PlanetDay.DAY;
					sleptAway(level.getServer(), planet, next - Math.floorMod(next, PlanetDay.DAY) - now);
				}
			}
			// Woken as vanilla's #wakeUpAllPlayers wakes a level's (its tally of sleepers none, told nothing), here only this planet's.
			int[] tally = TALLIES.get(planet.index());
			if (tally != null) tally[1] = 0;
			for (ServerPlayer p : on.getValue()) {
				if (p.isSleeping()) p.stopSleepInBed(false, false);
			}
		}
	}

	/** How many must sleep of {@code active} players for a night to be skipped: vanilla's SleepStatus#sleepersNeeded. */
	static int needed(int active, int percent) {
		return Math.max(1, Mth.ceil(active * percent / 100.0F));
	}

	/** {@code players} by the planet whose land each stands on (none for one off every land), in their order. */
	private static Map<AstralPlanets.Planet, List<ServerPlayer>> byPlanet(AstralPlanets planets, List<ServerPlayer> players) {
		Map<AstralPlanets.Planet, List<ServerPlayer>> on = new LinkedHashMap<>();
		for (ServerPlayer p : players) {
			AstralPlanets.Planet planet = planets.planetAt(p.getX(), p.getZ());
			if (planet != null && !planet.isOverworld()) on.computeIfAbsent(planet, k -> new ArrayList<>()).add(p);
		}
		return on;
	}

	/**
	 * The planets' lands' players went to bed or woke, came or left (ServerLevel#updateSleepingPlayerList, which keeps vanilla's tally
	 * no longer there): each planet's tally, and where it changed with any asleep, on a server (not one's own world unopened to others),
	 * its players told how many sleep there of how many must, as vanilla's #announceSleepStatus tells a level's.
	 */
	public static void update(ServerLevel level) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null || level.players().isEmpty()) return;
		Map<Integer, int[]> now = new HashMap<>();
		Map<AstralPlanets.Planet, List<ServerPlayer>> on = byPlanet(planets, level.players());
		for (Map.Entry<AstralPlanets.Planet, List<ServerPlayer>> e : on.entrySet()) {
			int[] tally = new int[2];
			for (ServerPlayer p : e.getValue()) {
				if (p.isSpectator()) continue;
				tally[0]++;
				if (p.isSleeping()) tally[1]++;
			}
			now.put(e.getKey().index(), tally);
			int[] was = TALLIES.getOrDefault(e.getKey().index(), new int[2]);
			if ((was[1] > 0 || tally[1] > 0) && (was[0] != tally[0] || was[1] != tally[1])) announce(level, e.getValue(), tally);
		}
		TALLIES.clear();
		TALLIES.putAll(now);
	}

	/** Vanilla's #announceSleepStatus for one planet's {@code players}, its {@code tally} {awake or asleep, asleep}. */
	private static void announce(ServerLevel level, List<ServerPlayer> players, int[] tally) {
		if (!level.canSleepThroughNights()) return;
		MinecraftServer server = level.getServer();
		if (server.isSingleplayer() && !server.isPublished()) return;
		int need = needed(tally[0], level.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE));
		Component message = tally[1] >= need ? Component.translatable("sleep.skipping_night")
				: Component.translatable("sleep.players_sleeping", tally[1], need);
		for (ServerPlayer p : players) p.displayClientMessage(message, true);
	}

	// --- The nights slept away: kept with the world, sent to every client ---

	/** {@code planet}'s day goes on {@code ticks} by its sleepers: kept, and every player told. */
	static void sleptAway(MinecraftServer server, AstralPlanets.Planet planet, long ticks) {
		Data data = Data.get(server);
		set(server, planet, data.ahead.get(planet.seed()) + ticks);
	}

	/** {@code planet}'s nights slept away all told are {@code ahead} ticks (a test puts back what it moved): kept, and every player told. */
	static void set(MinecraftServer server, AstralPlanets.Planet planet, long ahead) {
		Data data = Data.get(server);
		if (ahead == 0) data.ahead.remove(planet.seed());
		else data.ahead.put(planet.seed(), ahead);
		data.setDirty();
		PlanetDay.setSleptAhead(data.ahead);
		for (ServerPlayer p : server.getPlayerList().getPlayers()) send(p);
	}

	/** S2C planet_nights: every planet's nights slept away (PlanetDay#sleptAhead), on joining and whenever one is. */
	static void send(ServerPlayer player) {
		Long2LongMap ahead = Data.get(player.server).ahead;
		FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeVarInt(ahead.size());
		for (Long2LongMap.Entry e : ahead.long2LongEntrySet()) {
			buf.writeLong(e.getLongKey());
			buf.writeVarLong(e.getLongValue());
		}
		ServerPlayNetworking.send(player, ModPackets.PLANET_NIGHTS, buf);
	}

	/** The nights slept away on each planet, by planet seed: ticks its day has gone on. */
	static final class Data extends SavedData {
		private static final String NAME = DefyingTheHeavens.MOD_ID + "_planet_nights";
		final Long2LongOpenHashMap ahead = new Long2LongOpenHashMap();

		static Data get(MinecraftServer server) {
			return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
		}

		@Override
		public CompoundTag save(CompoundTag tag) {
			ListTag list = new ListTag();
			for (Long2LongMap.Entry e : ahead.long2LongEntrySet()) {
				CompoundTag entry = new CompoundTag();
				entry.putLong("Planet", e.getLongKey());
				entry.putLong("Ahead", e.getLongValue());
				list.add(entry);
			}
			tag.put("SleptAhead", list);
			return tag;
		}

		static Data load(CompoundTag tag) {
			Data data = new Data();
			for (Tag t : tag.getList("SleptAhead", Tag.TAG_COMPOUND)) {
				CompoundTag entry = (CompoundTag) t;
				if (entry.getLong("Ahead") != 0) data.ahead.put(entry.getLong("Planet"), entry.getLong("Ahead"));
			}
			return data;
		}
	}
}
