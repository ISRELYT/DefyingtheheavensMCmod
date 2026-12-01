package com.example.defyingtheheavens;

import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The Seats of the corpse realms (the Astral brief's Part G, §8; the vault's plan-G-sacred-masters, stage G1: the rules; G2 builds the
 * Master's Hall, the Seat's screen, the keepers' bodies and the powers' looks round them).
 * <ul>
 *   <li><b>One realm, one Seat, one keeper; one Seat a player.</b> Each realm with a sun has a Seat ({@link #place}: the highest ground of
 *   the body's knobs), empty, kept by an NPC keeper (SacredMasters) or by a player at Sacred Vessel ({@link #mayHold}).</li>
 *   <li><b>The Seating rite</b> ({@link #take}, {@link #accept}): kneel at the Seat for a minute inside the hall's ring ({@link #RING})
 *   while the corpse resists (Vestiges, as many and as strong as its unrest; none for a Seat handed on), then survive one strike from the
 *   lid as hard as a Sacred Vessel Grand Perfection's blow; recognised across the realm, the Astral Realm and by every keeper; the realm's
 *   true name shown ({@link #trueName}) and known by it from then on.</li>
 *   <li><b>At home</b> (on its own land): ×{@link #HOME_MIGHT} health, blows and spells' harm; who comes in (the shield open, closed or
 *   to a list; exile orders; the gate's rhythm), the comings and goings told, cultivation forbidden, the best spot, offerings.</li>
 *   <li><b>Capacity:</b> more than {@link #CAPACITY} strong arrivals of the day still inside strain a realm: tremors and its qi halved.</li>
 *   <li><b>The burdens:</b> unrest at 100 draws a player keeper into the corpse (the Seat lost, the qi spilled, three days at half
 *   strength, no cultivation lost); every gain toward Entering Nirvana counts half while seated ({@link #BOUND_SHARE}).</li>
 *   <li><b>Unrest</b> ({@link #perDay}): -3 a day with its keeper at home, +1 with a player keeper away and others in, +2 unkept.</li>
 * </ul>
 * Saved with the corpse realms' unrest (CorpseUnrest.Data: the brief's one SavedData). Never confused with SacredVesselItem.
 */
public final class RealmSeat {
	/** Who keeps a Seat: nobody, an NPC keeper, a player. */
	public static final byte EMPTY = 0, NPC = 1, PLAYER = 2;

	/** Who a Seat's shield lets in: everyone, nobody new, those on its keeper's list (and its sect, if they say so). */
	public enum Shield {
		OPEN, CLOSED, LIST;

		public static Shield byIndex(int i) {
			return values()[Math.floorMod(i, values().length)];
		}
	}

	/** A realm's gate: open at each dawn (CorpseRealms#gateOpen), held open, or sealed. */
	public enum Gate {
		DAWN, OPEN, SEALED;

		public static Gate byIndex(int i) {
			return values()[Math.floorMod(i, values().length)];
		}
	}

	/** S2C: every corpse realm's Seat as the one told knows it ({@link #send}). */
	public static final ResourceLocation SEATS = DefyingTheHeavens.id("corpse_seats");

	/** A keeper at home: its health, its blows and its spells' harm this many times (the brief's start). */
	public static final double HOME_MIGHT = 4;
	/** Drawn into the corpse: health and harm at this share, for this long (game ticks: three in-game days). */
	public static final double WEAK_MIGHT = 0.5;
	public static final long WEAK_TICKS = 3 * PlanetDay.DAY;
	/** Unrest a day while anyone's on a kept realm's land: its keeper at home; a player keeper away, others in (half the unkept 2). */
	public static final double KEPT_PER_DAY = -3, AWAY_PER_DAY = 1;
	/** A Seat abandoned, or its NPC keeper fallen: the unrest rises this much. */
	public static final int ABANDONED = 40, FALLEN = 40;
	/** Offerings: one unrest lowered for every this many Low stones' worth (a Supreme stone's). */
	public static final int OFFERING_WORTH = 729;
	/** While one holds a Seat, every gain toward Entering Nirvana counts this share. */
	public static final double BOUND_SHARE = 0.5;
	/** The last stage before Entering Nirvana, on any path. */
	public static final int BOUND_RANK = PlayerCultivation.rank(Realm.SACRED_VESSEL, Stage.GRAND_PERFECTION);
	/** The rite: its length (ticks), how near the Seat it's begun (blocks), and the hall's ring: so far round, so far up or down. */
	public static final int RITE_TICKS = 1200, RITE_NEAR = 4, RING = 16, RING_UP = 12;
	/** How far over or under the Seat's ground one may stand to begin it. */
	static final int RITE_NEAR_UP = 8;
	/** The corpse's resistance: a Vestige for every this much unrest (rounded), from tick 100 to 1,000, crawling out this near the Seat. */
	static final double RESIST_PER = 16;
	static final int RESIST_FROM = 100, RESIST_TO = 1000, RESIST_NEAR = 10;
	/** Its Vestiges' might: Void Shattering Early at unrest 0, up to the Vestiges' cap (Sacred Vessel Grand Perfection) at 100. */
	static final int RESIST_LEAST = PlayerCultivation.rank(Realm.VOID_SHATTERING, Stage.EARLY);
	/** A handed-on Seat's offer stands this long (ticks: ten minutes). */
	static final long HANDOVER_STANDS = 12_000;
	/** Strong arrivals: Four Axis and up. More than this many of the day's still inside strain the realm. */
	public static final int CAPACITY = 4;
	public static final int STRONG_RANK = PlayerCultivation.rank(Realm.FOUR_AXIS, Stage.EARLY);
	/** A strained realm's qi share, and a tremor about every this many seconds for each one inside. */
	public static final double STRAINED_QI = 0.5;
	static final int STRAIN_TREMOR = 30;
	/** The best spot: this near where it's set (blocks), so much qi (three times an essence hollow's), for a day, once a day. */
	public static final int SPOT_RADIUS = 16;
	public static final double SPOT_QI = 3 * CorpseRealms.HOLLOW_QI;
	/** Abandoning a Seat: asked twice within this long (ticks). */
	static final long ABANDON_CONFIRM = 600;

	// --- A Seat ---

	/** One corpse realm's Seat: who keeps it, how it's kept, and what it remembers of this term. Saved (CorpseUnrest.Data). */
	public static final class Seat {
		byte keeper = EMPTY;
		/** A player keeper's id, and their name as last seen. */
		UUID player;
		String playerName = "";
		/** An NPC keeper's record (SacredMasters). */
		SacredMasters.Keeper npc;
		/** Game time the keeper took it. */
		long since;
		Shield shield = Shield.OPEN;
		final Set<UUID> list = new LinkedHashSet<>();
		/** On a list: the keeper's own sect's members let in too. */
		boolean sect;
		Gate gate = Gate.DAWN;
		/** Exile orders: who, until when (game time; Long.MAX_VALUE: till pardoned). */
		final Map<UUID, Long> exiles = new LinkedHashMap<>();
		/** Who knows who keeps it (Star Sight): told of it, offered it, barred by its keeper, the keepers. */
		final Set<UUID> known = new HashSet<>();
		/** Who its NPC keeper has offered it to (once each). */
		final Set<UUID> offered = new HashSet<>();
		/** This term: each player's kills of its people, and the unrest each drove up (SacredMasters' exile orders). */
		final Map<UUID, Integer> killed = new HashMap<>();
		final Map<UUID, Double> drove = new HashMap<>();
		/** Strong arrivals: who, when (game time; once a day each). */
		final Map<UUID, Long> arrivals = new HashMap<>();
		/** Who may not cultivate on its land. */
		final Set<UUID> forbidden = new HashSet<>();
		/** The best spot: where, till when, and when the keeper may set it again (game time). */
		BlockPos spot;
		long spotUntil, spotNext;
		/** Whether its true name is known. */
		boolean revealed;
		/** Its Master's Hall (MasterHall, G2a): the terrace's middle at its floor's level (null: not built yet), its Seat block, its style, and the look it was last given (kept or not). */
		BlockPos hall, seatBlock;
		MasterHall.Style style = MasterHall.Style.JADE;
		boolean hallKept;
		/**
		 * Its NPC keeper in the hall (SacredKeepers, G2c): its wounds (its health's share, kept while its body is away), who stood with it
		 * against the risen Vestige, when its last attendant came (0: never peopled), since when its attendants have had no NPC keeper to
		 * serve (0: they have one), and its summons: who was summoned when (the strong, once a day), who once (a new Sacred Vessel), who warned.
		 */
		float keeperHealth = 1;
		final Set<UUID> helped = new HashSet<>();
		long attendantCame, unservedSince;
		final Map<UUID, Long> summoned = new HashMap<>();
		final Set<UUID> summonedOnce = new HashSet<>(), warned = new HashSet<>();
		/**
		 * Its keeper's sky (KeeperPowers, G2d): the realm's weather (-1: the world's own; else KeeperPowers#CLEAR, #RAIN, #STORM) and when
		 * it may be turned again; whether its light is forbidden now (till dawn), and when it may be again (game time).
		 */
		byte weather = -1;
		long weatherNext, lightlessNext;
		boolean lightless;

		/** Whether it's kept (by an NPC or a player). */
		public boolean kept() {
			return keeper == PLAYER && player != null || keeper == NPC && npc != null;
		}

		public byte keeper() { return keeper; }

		public UUID player() { return keeper == PLAYER ? player : null; }

		public SacredMasters.Keeper npc() { return keeper == NPC ? npc : null; }

		public Shield shield() { return shield; }

		public Gate gate() { return gate; }

		public boolean revealed() { return revealed; }

		/** Its keeper's name ("" none). */
		public String keeperName() {
			return keeper == NPC && npc != null ? npc.name() : keeper == PLAYER && player != null ? playerName : "";
		}

		/** Whether {@code id} is barred from it at game time {@code now}. */
		public boolean exiled(UUID id, long now) {
			Long until = exiles.get(id);
			return until != null && until > now;
		}

		/** A new term (a new keeper, or none): the old one's orders, counts and settings end. Its true name, once known, stays known. */
		void newTerm() {
			keeper = EMPTY;
			player = null;
			playerName = "";
			npc = null;
			shield = Shield.OPEN;
			list.clear();
			sect = false;
			gate = Gate.DAWN;
			exiles.clear();
			known.clear();
			offered.clear();
			killed.clear();
			drove.clear();
			forbidden.clear();
			spot = null;
			spotUntil = spotNext = 0;
			keeperHealth = 1;
			helped.clear();
			summoned.clear();
			summonedOnce.clear();
			warned.clear();
			weather = -1;
			weatherNext = 0;
			lightless = false;
		}

		CompoundTag save() {
			CompoundTag t = new CompoundTag();
			t.putByte("Keeper", keeper);
			if (player != null) t.putUUID("Player", player);
			t.putString("PlayerName", playerName);
			if (npc != null) t.put("Npc", npc.save());
			t.putLong("Since", since);
			t.putByte("Shield", (byte) shield.ordinal());
			t.put("List", ids(list));
			t.putBoolean("Sect", sect);
			t.putByte("Gate", (byte) gate.ordinal());
			ListTag ex = new ListTag();
			exiles.forEach((id, until) -> {
				CompoundTag e = new CompoundTag();
				e.putUUID("Id", id);
				e.putLong("Until", until);
				ex.add(e);
			});
			t.put("Exiles", ex);
			t.put("Known", ids(known));
			t.put("Offered", ids(offered));
			t.put("Forbidden", ids(forbidden));
			ListTag kills = new ListTag();
			killed.forEach((id, n) -> {
				CompoundTag e = new CompoundTag();
				e.putUUID("Id", id);
				e.putInt("Count", n);
				kills.add(e);
			});
			t.put("Killed", kills);
			ListTag drives = new ListTag();
			drove.forEach((id, n) -> {
				CompoundTag e = new CompoundTag();
				e.putUUID("Id", id);
				e.putDouble("Amount", n);
				drives.add(e);
			});
			t.put("Drove", drives);
			ListTag came = new ListTag();
			arrivals.forEach((id, at) -> {
				CompoundTag e = new CompoundTag();
				e.putUUID("Id", id);
				e.putLong("At", at);
				came.add(e);
			});
			t.put("Arrivals", came);
			if (spot != null) {
				t.putLong("Spot", spot.asLong());
				t.putLong("SpotUntil", spotUntil);
			}
			t.putLong("SpotNext", spotNext);
			t.putBoolean("Revealed", revealed);
			if (hall != null) t.putLong("Hall", hall.asLong());
			if (seatBlock != null) t.putLong("SeatBlock", seatBlock.asLong());
			t.putString("Style", style.getId());
			t.putBoolean("HallKept", hallKept);
			t.putFloat("KeeperHealth", keeperHealth);
			t.put("Helped", ids(helped));
			t.putLong("AttendantCame", attendantCame);
			t.putLong("UnservedSince", unservedSince);
			ListTag called = new ListTag();
			summoned.forEach((id, at) -> {
				CompoundTag e = new CompoundTag();
				e.putUUID("Id", id);
				e.putLong("At", at);
				called.add(e);
			});
			t.put("Summoned", called);
			t.put("SummonedOnce", ids(summonedOnce));
			t.put("Warned", ids(warned));
			t.putByte("Weather", weather);
			t.putLong("WeatherNext", weatherNext);
			t.putBoolean("Lightless", lightless);
			t.putLong("LightlessNext", lightlessNext);
			return t;
		}

		static Seat load(CompoundTag t) {
			Seat s = new Seat();
			s.keeper = t.getByte("Keeper");
			s.player = t.hasUUID("Player") ? t.getUUID("Player") : null;
			s.playerName = t.getString("PlayerName");
			s.npc = t.contains("Npc", Tag.TAG_COMPOUND) ? SacredMasters.Keeper.load(t.getCompound("Npc")) : null;
			if (s.keeper == PLAYER && s.player == null || s.keeper == NPC && s.npc == null) s.keeper = EMPTY;
			s.since = t.getLong("Since");
			s.shield = Shield.byIndex(t.getByte("Shield"));
			readIds(t.getList("List", Tag.TAG_INT_ARRAY), s.list);
			s.sect = t.getBoolean("Sect");
			s.gate = Gate.byIndex(t.getByte("Gate"));
			for (Tag e : t.getList("Exiles", Tag.TAG_COMPOUND)) {
				CompoundTag c = (CompoundTag) e;
				if (c.hasUUID("Id")) s.exiles.put(c.getUUID("Id"), c.getLong("Until"));
			}
			readIds(t.getList("Known", Tag.TAG_INT_ARRAY), s.known);
			readIds(t.getList("Offered", Tag.TAG_INT_ARRAY), s.offered);
			readIds(t.getList("Forbidden", Tag.TAG_INT_ARRAY), s.forbidden);
			for (Tag e : t.getList("Killed", Tag.TAG_COMPOUND)) {
				CompoundTag c = (CompoundTag) e;
				if (c.hasUUID("Id")) s.killed.put(c.getUUID("Id"), c.getInt("Count"));
			}
			for (Tag e : t.getList("Drove", Tag.TAG_COMPOUND)) {
				CompoundTag c = (CompoundTag) e;
				if (c.hasUUID("Id")) s.drove.put(c.getUUID("Id"), c.getDouble("Amount"));
			}
			for (Tag e : t.getList("Arrivals", Tag.TAG_COMPOUND)) {
				CompoundTag c = (CompoundTag) e;
				if (c.hasUUID("Id")) s.arrivals.put(c.getUUID("Id"), c.getLong("At"));
			}
			if (t.contains("Spot")) {
				s.spot = BlockPos.of(t.getLong("Spot"));
				s.spotUntil = t.getLong("SpotUntil");
			}
			s.spotNext = t.getLong("SpotNext");
			s.revealed = t.getBoolean("Revealed");
			s.hall = t.contains("Hall") ? BlockPos.of(t.getLong("Hall")) : null;
			s.seatBlock = t.contains("SeatBlock") ? BlockPos.of(t.getLong("SeatBlock")) : null;
			MasterHall.Style style = MasterHall.Style.byId(t.getString("Style"));
			s.style = style == null ? MasterHall.Style.JADE : style;
			s.hallKept = t.getBoolean("HallKept");
			s.keeperHealth = t.contains("KeeperHealth") ? t.getFloat("KeeperHealth") : 1;
			readIds(t.getList("Helped", Tag.TAG_INT_ARRAY), s.helped);
			s.attendantCame = t.getLong("AttendantCame");
			s.unservedSince = t.getLong("UnservedSince");
			for (Tag e : t.getList("Summoned", Tag.TAG_COMPOUND)) {
				CompoundTag c = (CompoundTag) e;
				if (c.hasUUID("Id")) s.summoned.put(c.getUUID("Id"), c.getLong("At"));
			}
			readIds(t.getList("SummonedOnce", Tag.TAG_INT_ARRAY), s.summonedOnce);
			readIds(t.getList("Warned", Tag.TAG_INT_ARRAY), s.warned);
			s.weather = t.contains("Weather") ? t.getByte("Weather") : -1;
			s.weatherNext = t.getLong("WeatherNext");
			s.lightless = t.getBoolean("Lightless");
			s.lightlessNext = t.getLong("LightlessNext");
			return s;
		}

		private static ListTag ids(Set<UUID> ids) {
			ListTag list = new ListTag();
			for (UUID id : ids) list.add(NbtUtils.createUUID(id));
			return list;
		}

		private static void readIds(ListTag list, Set<UUID> into) {
			for (Tag t : list) into.add(NbtUtils.loadUUID(t));
		}
	}

	/** An NPC keeper who handed its Seat on and left (G2 gives it a body and its journey to the Great Void). Saved. */
	public record Departed(int corpse, SacredMasters.Keeper keeper, long at) {}

	/** A rite under way: who kneels, at which realm's Seat, round where, since when; calm or resisted; who hands it on (a player), or its NPC keeper. */
	static final class Rite {
		final ServerPlayer who;
		final int corpse;
		final BlockPos centre;
		final long start;
		final int resist, might;
		final UUID from;
		final boolean fromNpc;
		int risen;

		Rite(ServerPlayer who, int corpse, BlockPos centre, long start, int resist, int might, UUID from, boolean fromNpc) {
			this.who = who;
			this.corpse = corpse;
			this.centre = centre;
			this.start = start;
			this.resist = resist;
			this.might = might;
			this.from = from;
			this.fromNpc = fromNpc;
		}
	}

	/** A Seat offered: whose realm, by whom (a player keeper's id; null an NPC keeper's), standing till when (game time). */
	record Offer(int corpse, UUID from, boolean npc, long until) {}

	/** Rites under way, by realm. */
	private static final Map<Integer, Rite> RITES = new HashMap<>();
	/** Seats offered, by the one offered. */
	private static final Map<UUID, Offer> OFFERS = new HashMap<>();
	/** The might factor each online player's stats were last applied at (none: apply them at the next second). */
	private static final Map<UUID, Double> APPLIED = new HashMap<>();
	/** Who's been told their Seat binds them. */
	private static final Set<UUID> BOUND_TOLD = new HashSet<>();
	/** When each keeper first asked to abandon their Seat (game time). */
	private static final Map<UUID, Long> ABANDON_ASKED = new HashMap<>();
	/** The realms strained now. */
	private static final Set<Integer> STRAINED = new HashSet<>();
	/** On each player-kept realm's land last second (id, name), while its keeper was at home. */
	private static final Map<Integer, Map<UUID, String>> PRESENT = new HashMap<>();
	/** Seats changed since everyone was last told. */
	private static boolean changed;

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(RealmSeat::tick);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> joined(handler.getPlayer()));
		// The Seat's screen's acts (G2b): on the server's thread, a word of 64 at most.
		ServerPlayNetworking.registerGlobalReceiver(SEAT_ACT, (server, player, handler, buf, sender) -> {
			int act = buf.readByte();
			String word = buf.readUtf(64);
			server.execute(() -> act(player, act, word));
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			UUID id = handler.getPlayer().getUUID();
			APPLIED.remove(id);
			ABANDON_ASKED.remove(id);
			LAST_SAID.remove(id);
			REFRESHED.remove(id);
			ACTED.remove(id);
			Offer o = OFFERS.get(id);
			if (o != null && !o.npc()) OFFERS.remove(id);
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			RITES.clear();
			OFFERS.clear();
			APPLIED.clear();
			BOUND_TOLD.clear();
			ABANDON_ASKED.clear();
			LAST_SAID.clear();
			REFRESHED.clear();
			ACTED.clear();
			RESTYLED.clear();
			STRAINED.clear();
			PRESENT.clear();
			changed = false;
		});
		// The realm's people killed on its land (cultivators, villagers): counted to the player who did it (SacredMasters' exile orders).
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (!(entity.level() instanceof ServerLevel level) || !ModDimensions.isCorpseRealm(level.dimension())) return;
			if (!(entity instanceof CultivatorNpc || entity instanceof net.minecraft.world.entity.npc.AbstractVillager)) return;
			if (!(source.getEntity() instanceof ServerPlayer killer)) return;
			AstralPlanets.Corpse c = CorpseLand.at(entity.getX(), entity.getZ());
			if (c != null && SacredMasters.hasSeat(c)) SacredMasters.killed(level.getServer(), c, killer);
		});
	}

	// --- Lookups ---

	/** Corpse realm {@code c}'s Seat, made the first time it's asked about (SacredMasters#start). */
	public static Seat seat(MinecraftServer server, AstralPlanets.Corpse c) {
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		Seat s = data.seats.get(c.index());
		if (s == null) {
			s = SacredMasters.start(c);
			data.seats.put(c.index(), s);
			data.setDirty();
		}
		return s;
	}

	/** The realm whose Seat player {@code id} holds (its index), or -1. */
	public static int seatOf(MinecraftServer server, UUID id) {
		for (Map.Entry<Integer, Seat> e : CorpseUnrest.Data.get(server).seats.entrySet()) {
			Seat s = e.getValue();
			if (s.keeper == PLAYER && id.equals(s.player)) return e.getKey();
		}
		return -1;
	}

	/**
	 * Whether {@code p} may hold a Seat: at Sacred Vessel, any stage, by the highest of their paths (the Body Path's too), their own (never a
	 * body their soul has taken: Possession; the bug sweep of G1).
	 */
	public static boolean mayHold(ServerPlayer p) {
		PlayerCultivation c = CultivationManager.own(p);
		if (c.isMortal() && BodyPath.rank(c) < 0) return false;
		int rank = TwoPaths.travelRank(c);
		return rank >= PlayerCultivation.rank(Realm.SACRED_VESSEL, Stage.EARLY) && rank <= BOUND_RANK;
	}

	/** The corpse realm whose land {@code p} stands on, or null. */
	static AstralPlanets.Corpse landOf(ServerPlayer p) {
		if (!ModDimensions.isCorpseRealm(p.level().dimension())) return null;
		AstralPlanets.Corpse c = CorpseLand.at(p.getX(), p.getZ());
		return c != null && CorpseLand.hasLand(c.index()) ? c : null;
	}

	/** Whether {@code p} is a keeper at home: alive on the land of the realm whose Seat they hold. */
	public static boolean atHome(ServerPlayer p) {
		if (!p.isAlive()) return false;
		AstralPlanets.Corpse c = landOf(p);
		return c != null && seatOf(p.server, p.getUUID()) == c.index();
	}

	/** What {@code p}'s health and harm are multiplied by: ×{@link #HOME_MIGHT} at home, ×{@link #WEAK_MIGHT} while drawn-in's weakness lasts. */
	public static double mightFactor(ServerPlayer p) {
		double f = 1;
		Long weak = CorpseUnrest.Data.get(p.server).weakUntil.get(p.getUUID());
		if (weak != null && weak > p.server.overworld().getGameTime()) f *= WEAK_MIGHT;
		if (atHome(p)) f *= HOME_MIGHT;
		return f;
	}

	/**
	 * The might factor {@code p}'s stats were last applied at (CultivationStats#apply; {@code now} if none since they joined), {@code now}
	 * noted in its place: as it changes, their health keeps its share of the whole.
	 */
	public static double appliedMight(ServerPlayer p, double now) {
		Double was = APPLIED.put(p.getUUID(), now);
		return was == null ? now : was;
	}

	/** What a spell cast by {@code caster} harms by besides (Spells#harm): a player's {@link #mightFactor}, else 1. */
	public static double harmFactor(LivingEntity caster) {
		// An NPC keeper's spells at home ×4 too (SacredKeepers#homeMight, G2c), as its blows are (its attack damage).
		return caster instanceof ServerPlayer p ? mightFactor(p) : caster instanceof CultivatorNpc npc ? SacredKeepers.homeMight(npc) : 1;
	}

	/** The name corpse realm {@code c} goes by: its true name once known, else its own. */
	public static String shownName(MinecraftServer server, AstralPlanets.Corpse c) {
		Seat s = CorpseUnrest.Data.get(server).seats.get(c.index());
		return s != null && s.revealed ? trueName(c) : c.name();
	}

	/** "Sacred Master of <realm>" for player {@code id} holding a Seat, else null (G2's line under the name and in the Lists). */
	public static Component title(MinecraftServer server, UUID id) {
		String realm = seatRealm(server, id);
		return realm == null ? null : Component.translatable(ModLang.SEAT_TITLE, realm);
	}

	/**
	 * The name of the realm whose Seat {@code id} holds (its true name once known), or null: a player's, or an NPC keeper's (by its record's
	 * id). The plates and the Lists send it; the client words it "Sacred Master of %s" (G2e).
	 */
	public static String seatRealm(MinecraftServer server, UUID id) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return null;
		for (Map.Entry<Integer, Seat> e : CorpseUnrest.Data.get(server).seats.entrySet()) {
			Seat s = e.getValue();
			boolean holds = s.keeper == PLAYER && id.equals(s.player) || s.keeper == NPC && s.npc != null && id.equals(s.npc.id());
			AstralPlanets.Corpse c = holds ? planets.corpse(e.getKey()) : null;
			if (c != null) return shownName(server, c);
		}
		return null;
	}

	// --- The Seat's place ---

	private static final Map<Long, int[]> PLACES = java.util.Collections.synchronizedMap(new HashMap<>());

	/**
	 * Where corpse realm {@code c}'s Seat stands ({x, z} of the realms): the Sacred Mountain, the highest ground of the body's knobs. On a
	 * grid over its land, the point of greatest continentalness (a highland's mountains, else a ridge's), at least 200 blocks in from the edge
	 * (100, then 40, on a narrow body), 300 from the gate and clear of the essence hollows; none such, the heart. Found once by its seed.
	 */
	public static int[] place(AstralPlanets.Corpse c) {
		return PLACES.computeIfAbsent(c.seed(), s -> {
			int lx = CorpseLand.landX(c.index()), lz = CorpseLand.landZ(c.index());
			int step = Math.max(16, c.landLength() / 96);
			int[] gate = CorpseLand.gate(c);
			List<CorpseLand.Hollow> hollows = CorpseLand.hollows(c);
			for (double in : new double[] {200, 100, 40}) {
				double best = -Double.MAX_VALUE;
				int[] at = null;
				for (int dz = -c.landLength() / 2; dz <= c.landLength() / 2; dz += step) {
					for (int dx = -c.landLength() / 2; dx <= c.landLength() / 2; dx += step) {
						int x = lx + dx, z = lz + dz;
						double depth = CorpseLand.depth(c, x, z);
						if (depth < in) continue;
						if ((long) (x - gate[0]) * (x - gate[0]) + (long) (z - gate[2]) * (z - gate[2]) < 300L * 300L) continue;
						boolean clear = true;
						for (CorpseLand.Hollow h : hollows) {
							long r = h.radius() + 100;
							if ((long) (x - h.x()) * (x - h.x()) + (long) (z - h.z()) * (z - h.z()) < r * r) clear = false;
						}
						if (!clear) continue;
						double score = CorpseLand.shape(c, x, z).continents() + depth / 20_000;
						if (score > best) {
							best = score;
							at = new int[] {x, z};
						}
					}
				}
				if (at != null) return at;
			}
			return CorpseLand.heart(c);
		});
	}

	/**
	 * Whether {@code p} kneels near enough corpse realm {@code c}'s Seat to begin the rite (or to offer at it): within {@link #RITE_NEAR} of its
	 * Seat block (G2a), or, where no hall stands yet, of its place on the ground.
	 */
	static boolean atTheSeat(ServerPlayer p, AstralPlanets.Corpse c) {
		Seat s = seat(p.server, c);
		if (s.seatBlock != null) {
			double dx = p.getX() - (s.seatBlock.getX() + 0.5), dz = p.getZ() - (s.seatBlock.getZ() + 0.5);
			return dx * dx + dz * dz <= RITE_NEAR * RITE_NEAR && Math.abs(p.getY() - s.seatBlock.getY()) <= RITE_NEAR_UP && landOf(p) == c;
		}
		int[] at = place(c);
		double dx = p.getX() - (at[0] + 0.5), dz = p.getZ() - (at[1] + 0.5);
		if (dx * dx + dz * dz > RITE_NEAR * RITE_NEAR) return false;
		int ground = p.serverLevel().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at[0], at[1]);
		return Math.abs(p.getY() - ground) <= RITE_NEAR_UP;
	}

	/** The middle of corpse realm {@code c}'s hall's ring ({x, z}): its terrace's (G2a), or its place where no hall stands yet. */
	static int[] ringMiddle(MinecraftServer server, AstralPlanets.Corpse c) {
		Seat s = seat(server, c);
		return s.hall != null ? new int[] {s.hall.getX(), s.hall.getZ()} : place(c);
	}

	/** Whether {@code p} stands inside corpse realm {@code c}'s hall's ring (horizontally only: for a handing-on). */
	static boolean inTheHall(ServerPlayer p, AstralPlanets.Corpse c) {
		int[] at = ringMiddle(p.server, c);
		double dx = p.getX() - (at[0] + 0.5), dz = p.getZ() - (at[1] + 0.5);
		return dx * dx + dz * dz <= RING * RING && landOf(p) == c;
	}

	// --- True names ---

	private static final String[] NAME_FIRST = {"Willow", "Lantern", "Ink", "Jade", "Amber", "Frost", "Pine", "Silver", "Ember", "Moonlit",
			"Quiet", "Autumn", "Iron", "Reed", "Crimson", "Mist", "Bronze", "Snow", "Thunder", "Plum"};
	private static final String[] NAME_SECOND = {"Loom", "Mirror", "Scroll", "Bell", "Lute", "Garden", "Lotus", "Brush", "Censer", "Pavilion",
			"Bridge", "Seal", "Banner", "Harp", "Well", "Drum", "Screen", "Terrace", "Kite", "Cauldron"};
	private static final Map<Long, Map<Integer, String>> TRUE_NAMES = java.util.Collections.synchronizedMap(new HashMap<>());

	/**
	 * Corpse realm {@code c}'s hidden true name (the book's ch. 507: a realm shows it to the keeper who takes its Seat): two words of our own
	 * by its seed, no two realms of a catalog alike.
	 */
	public static String trueName(AstralPlanets.Corpse c) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return c.name();
		return TRUE_NAMES.computeIfAbsent(planets.seed(), s -> {
			Map<Integer, String> names = new HashMap<>();
			Set<String> taken = new HashSet<>();
			int all = NAME_FIRST.length * NAME_SECOND.length;
			for (AstralPlanets.Corpse k : planets.corpses()) {
				RandomSource r = RandomSource.create(k.seed() ^ 0x7A3EL);
				int n = r.nextInt(NAME_FIRST.length) * NAME_SECOND.length + r.nextInt(NAME_SECOND.length);
				String name = NAME_FIRST[n / NAME_SECOND.length] + " " + NAME_SECOND[n % NAME_SECOND.length];
				for (int i = 1; taken.contains(name) && i < all; i++) {
					int m = (n + i) % all;
					name = NAME_FIRST[m / NAME_SECOND.length] + " " + NAME_SECOND[m % NAME_SECOND.length];
				}
				taken.add(name);
				names.put(k.index(), name);
			}
			return names;
		}).getOrDefault(c.index(), c.name());
	}

	// --- Unrest, the gate, who comes in ---

	/**
	 * How much corpse realm {@code c}'s unrest moves in an in-game day while {@code here} stand on its land (CorpseUnrest#tick): -3 kept by an
	 * NPC keeper or with its player keeper among them; +1 kept by a player who's away (or offline); +2 unkept.
	 */
	public static double perDay(MinecraftServer server, AstralPlanets.Corpse c, List<ServerPlayer> here) {
		if (!SacredMasters.hasSeat(c)) return CorpseUnrest.RISE_PER_DAY;
		Seat s = seat(server, c);
		if (s.keeper == NPC && s.npc != null) return KEPT_PER_DAY;
		if (s.keeper == PLAYER && s.player != null) {
			for (ServerPlayer p : here) if (s.player.equals(p.getUUID())) return KEPT_PER_DAY;
			return AWAY_PER_DAY;
		}
		return CorpseUnrest.RISE_PER_DAY;
	}

	/** Whether corpse realm {@code c}'s gate stands open now, {@code dawnOpen} whether the dawn's opening is on (CorpseRealms#gateOpen). */
	public static boolean gateOpen(MinecraftServer server, AstralPlanets.Corpse c, boolean dawnOpen) {
		return switch (seat(server, c).gate) {
			case OPEN -> true;
			case SEALED -> false;
			default -> dawnOpen;
		};
	}

	/**
	 * Why corpse realm {@code c}'s shield won't let {@code p} in (a line's key), or null if it will: barred by its keeper, closed, or open only
	 * to its keeper's list (and sect). Its keeper, creative and spectators always pass. Access isn't harm: regardless of PvP.
	 */
	public static String refusal(MinecraftServer server, AstralPlanets.Corpse c, ServerPlayer p) {
		if (p.isCreative() || p.isSpectator() || !SacredMasters.hasSeat(c)) return null;
		Seat s = seat(server, c);
		UUID id = p.getUUID();
		if (s.keeper == PLAYER && id.equals(s.player)) return null;
		if (s.exiled(id, server.overworld().getGameTime())) return ModLang.MSG_SEAT_TURNED_BARRED;
		if (s.keeper != PLAYER) return null; // an NPC keeper's shield stands open (its exile orders aside)
		return switch (s.shield) {
			case CLOSED -> ModLang.MSG_SEAT_TURNED_CLOSED;
			case LIST -> s.list.contains(id) || s.sect && sameSect(server, s.player, id) ? null : ModLang.MSG_SEAT_TURNED_LISTED;
			default -> null;
		};
	}

	/** Whether players {@code a} and {@code b} belong to one living sect. */
	private static boolean sameSect(MinecraftServer server, UUID a, UUID b) {
		Sect one = SectMembership.liveSectOf(server, a), two = SectMembership.liveSectOf(server, b);
		return one != null && two != null && one.id.equals(two.id);
	}

	/**
	 * {@code p}, in space, refused by corpse realm {@code c}'s shield where they met it at {@code at} ({@code why}: the refusal's line): set back
	 * just outside it, a ripple where they touched, told why (CorpseRealms#enter).
	 */
	static void turnAway(ServerPlayer p, AstralPlanets.Corpse c, Vec3 at, String why) {
		Vec3 out = at.subtract(c.pos());
		out = out.lengthSqr() < 1.0e-6 ? new Vec3(0, 1, 0) : out.normalize();
		Vec3 back = c.pos().add(out.scale(c.shieldTowards(out) + CorpseRealms.LEAVE_MARGIN));
		CorpseRealms.rippleInSpace(p.serverLevel(), at, at.subtract(c.pos()));
		AstralRealm.move(p, p.serverLevel(), back, out);
		p.setDeltaMovement(out.scale(0.3));
		p.hurtMarked = true;
		AstralRealm.tell(p, why, 60, shownName(p.server, c));
	}

	/** {@code p} put out of corpse realm {@code c} into space over where they stood, safely (one the void can't bear, set down at their spawn). */
	static void putOut(ServerPlayer p, AstralPlanets.Corpse c) {
		p.stopRiding();
		CultivationManager.get(p).setFallProtected(true);
		RITES.values().removeIf(r -> r.who == p);
		if (AstralRealm.canBearTheVoid(p)) {
			CorpseRealms.leave(p, c, ModLang.MSG_SEAT_PUT_OUT);
			return;
		}
		ServerLevel home = p.server.getLevel(p.getRespawnDimension());
		BlockPos at = p.getRespawnPosition();
		if (home == null || at == null) {
			home = p.server.overworld();
			at = home.getSharedSpawnPos();
		}
		p.teleportTo(home, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, p.getYRot(), p.getXRot());
		p.sendSystemMessage(Component.translatable(ModLang.MSG_SEAT_PUT_OUT, shownName(p.server, c)).withStyle(ChatFormatting.LIGHT_PURPLE));
	}

	/**
	 * Corpse realm {@code c}'s keeper bars {@code who} till game time {@code until} ({@code days} in-game days; 0: till pardoned): they're told by
	 * whom and for how long, and put out at once if they're on its land.
	 */
	static void exile(MinecraftServer server, AstralPlanets.Corpse c, UUID who, long until, int days) {
		Seat s = seat(server, c);
		s.exiles.put(who, until);
		s.known.add(who);
		CorpseUnrest.Data.get(server).setDirty();
		changed = true;
		ServerPlayer p = server.getPlayerList().getPlayer(who);
		if (p == null) return;
		Component line = days > 0
				? Component.translatable(ModLang.MSG_SEAT_EXILED_DAYS, s.keeperName(), shownName(server, c), days)
				: Component.translatable(ModLang.MSG_SEAT_EXILED, s.keeperName(), shownName(server, c));
		p.sendSystemMessage(line.copy().withStyle(ChatFormatting.RED));
		if (landOf(p) == c && !p.isCreative() && !p.isSpectator()) putOut(p, c);
	}

	/** A strong arrival (Four Axis and up) on corpse realm {@code c}'s land, logged once a day each (CorpseRealms#enter); its keeper coming home isn't one. */
	static void arrived(MinecraftServer server, AstralPlanets.Corpse c, ServerPlayer p) {
		if (!SacredMasters.hasSeat(c) || p.isCreative() || p.isSpectator() || TwoPaths.travelRank(CultivationManager.get(p)) < STRONG_RANK) return;
		long now = server.overworld().getGameTime();
		Seat s = seat(server, c);
		if (s.keeper == PLAYER && p.getUUID().equals(s.player)) return;
		Long last = s.arrivals.get(p.getUUID());
		if (last == null || now - last >= PlanetDay.DAY) {
			s.arrivals.put(p.getUUID(), now);
			CorpseUnrest.Data.get(server).setDirty();
		}
	}

	/** Whether corpse realm {@code index} is strained now (more than {@link #CAPACITY} strong arrivals of the day inside). */
	public static boolean strained(int index) {
		return STRAINED.contains(index);
	}

	/** How many of {@code s}'s strong arrivals within the in-game day before game time {@code now} stand among {@code here}. */
	static int strongInside(Seat s, List<ServerPlayer> here, long now) {
		int strong = 0;
		for (ServerPlayer p : here) {
			Long at = s.arrivals.get(p.getUUID());
			if (at != null && now - at < PlanetDay.DAY && now >= at) strong++;
		}
		return strong;
	}

	/**
	 * The qi at {@code p}'s place on corpse realm {@code c}'s land, from {@code qi} as the land has it (CorpseRealms#tickPlayer): the best spot's
	 * within its reach; halved while the realm's strained. (One forbidden to cultivate keeps the place's qi for their pool and their years:
	 * their gains are what's barred, PlayerCultivation#isCultivationBarred.)
	 */
	static double qiAt(MinecraftServer server, AstralPlanets.Corpse c, ServerPlayer p, double qi) {
		if (!SacredMasters.hasSeat(c)) return qi;
		Seat s = seat(server, c);
		if (s.spot != null && s.spotUntil > server.overworld().getGameTime()
				&& p.blockPosition().distSqr(s.spot) <= (double) SPOT_RADIUS * SPOT_RADIUS) qi = Math.max(qi, SPOT_QI);
		return strained(c.index()) ? qi * STRAINED_QI : qi;
	}

	// --- The rite ---

	/** How many Vestiges resist a rite at {@code unrest}: one for every {@link #RESIST_PER} (rounded), 0 to 6. */
	public static int resistance(int unrest) {
		return (int) Math.round(Mth.clamp(unrest, 0, CorpseUnrest.MAX) / RESIST_PER);
	}

	/** Their might at {@code unrest}: Void Shattering Early at 0, the Vestiges' cap (Sacred Vessel Grand Perfection) at 100. */
	public static int resistMight(int unrest) {
		return RESIST_LEAST + (int) Math.round(Mth.clamp(unrest / 100.0, 0, 1) * (VoidVestige.MAX_MIGHT - RESIST_LEAST));
	}

	/** The test strike's harm: a Sacred Vessel Grand Perfection's blow (its attack damage and a bare hand's). */
	public static float testStrike() {
		return (float) (1 + CultivationStats.attackDamage(Realm.SACRED_VESSEL, Stage.GRAND_PERFECTION));
	}

	/** Whether {@code p} kneels in a rite now. */
	public static boolean inRite(ServerPlayer p) {
		for (Rite r : RITES.values()) if (r.who == p) return true;
		return false;
	}

	/**
	 * {@code p} begins the rite at corpse realm {@code c}'s Seat (checked: SacredMasters#hasSeat, at the Seat, nobody kneeling there, not in a rite
	 * already), calm for a Seat handed on ({@code from} the player handing it, or {@code fromNpc}); else resisted by its unrest.
	 */
	static boolean beginRite(ServerPlayer p, AstralPlanets.Corpse c, boolean calm, UUID from, boolean fromNpc) {
		if (RITES.containsKey(c.index())) {
			p.sendSystemMessage(Component.literal("Someone already kneels at this Seat.").withStyle(ChatFormatting.GRAY));
			return false;
		}
		if (inRite(p)) return false;
		int unrest = CorpseUnrest.of(p.server, c);
		// Risen, the corpse takes no keeper (seated at 100 one would be drawn in at once: the bug sweep of G1). Put its Vestige down first.
		if (unrest >= CorpseUnrest.RISEN) {
			p.sendSystemMessage(Component.literal("The corpse has risen: no Seat can be taken while its Vestige walks. Put it down first.").withStyle(ChatFormatting.GRAY));
			return false;
		}
		// The ring round the hall's terrace, level with its floor (G2a); where none stands yet, round the place, level with the kneeler.
		Seat hallOf = seat(p.server, c);
		int[] at = ringMiddle(p.server, c);
		int ringY = hallOf.hall != null ? hallOf.hall.getY() : Mth.floor(p.getY());
		Rite r = new Rite(p, c.index(), new BlockPos(at[0], ringY, at[1]), p.server.overworld().getGameTime(),
				calm ? 0 : resistance(unrest), resistMight(unrest), from, fromNpc);
		RITES.put(c.index(), r);
		p.sendSystemMessage(Component.translatable(calm ? ModLang.MSG_SEAT_RITE_CALM : ModLang.MSG_SEAT_RITE_BEGIN, shownName(p.server, c))
				.withStyle(ChatFormatting.GOLD));
		p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 0.5f);
		return true;
	}

	/** When the {@code n}th of a rite's {@code count} Vestiges crawls out (ticks into it): spread from {@link #RESIST_FROM} to {@link #RESIST_TO}. */
	static long riseAt(int n, int count) {
		return RESIST_FROM + (long) n * (RESIST_TO - RESIST_FROM) / Math.max(1, count);
	}

	/** Whether rite {@code r}'s kneeler still holds the hall's ring: within {@link #RING} round its middle and {@link #RING_UP} up or down. */
	static boolean inRing(ServerPlayer p, Rite r) {
		double dx = p.getX() - (r.centre.getX() + 0.5), dz = p.getZ() - (r.centre.getZ() + 0.5);
		AstralPlanets.Corpse c = landOf(p);
		return c != null && c.index() == r.corpse && dx * dx + dz * dz <= RING * RING && Math.abs(p.getY() - r.centre.getY()) <= RING_UP;
	}

	/** The rites under way at game time {@code now}: broken if their kneeler leaves the ring, the realm or the world; resisted; struck; won. */
	static void tickRites(MinecraftServer server, long now) {
		if (RITES.isEmpty()) return;
		AstralPlanets planets = AstralPlanets.get();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		for (Rite r : new ArrayList<>(RITES.values())) {
			AstralPlanets.Corpse c = planets == null ? null : planets.corpse(r.corpse);
			if (c == null || realms == null) {
				RITES.remove(r.corpse);
				continue;
			}
			ServerPlayer p = r.who;
			long t = now - r.start;
			String broke = null;
			if (p.hasDisconnected() || p.level() != realms) broke = ModLang.MSG_SEAT_RITE_BROKE_LEFT;
			else if (!p.isAlive()) broke = ModLang.MSG_SEAT_RITE_BROKE_FELL;
			else if ((t % 10 == 0 || t >= RITE_TICKS) && !inRing(p, r)) broke = ModLang.MSG_SEAT_RITE_BROKE_RING;
			if (broke != null) {
				RITES.remove(r.corpse);
				if (!p.hasDisconnected()) p.sendSystemMessage(Component.translatable(broke).withStyle(ChatFormatting.GRAY));
				// Its look (G2e): the ring gone in a puff of grey smoke at the kneeler, a dull sound.
				if (p.level() == realms) {
					KeeperPowers.particles(realms, ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 30, 0.6, 0.8, 0.6, 0.02);
					realms.playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.2f, 0.6f);
				}
				continue;
			}
			riteLook(realms, r, p, t);
			while (r.risen < r.resist && t >= riseAt(r.risen, r.resist)) {
				resist(realms, c, r);
				r.risen++;
			}
			if (t < RITE_TICKS) continue;
			RITES.remove(r.corpse);
			p.sendSystemMessage(Component.translatable(ModLang.MSG_SEAT_RITE_STRIKE).withStyle(ChatFormatting.WHITE));
			strike(realms, p);
			if (!p.isAlive()) continue;
			// The Seat as the rite found it still (taken while empty; handed on by the one who held it): else it comes to nothing. Nor while
			// the corpse has risen meanwhile (a Four Axis fight's last push).
			Seat s = seat(server, c);
			boolean still = r.fromNpc ? s.keeper == NPC : r.from != null ? s.keeper == PLAYER && r.from.equals(s.player) : s.keeper == EMPTY;
			if (!still || seatOf(server, p.getUUID()) >= 0 || !mayHold(p) || CorpseUnrest.of(server, c) >= CorpseUnrest.RISEN) {
				p.sendSystemMessage(Component.literal("The rite comes to nothing: the Seat is no longer as it was.").withStyle(ChatFormatting.GRAY));
				continue;
			}
			seated(server, c, p);
			recognised(server, realms, c, p);
		}
	}

	// --- The rite's look (G2e) ---

	/**
	 * The rite's ring of light: so many points on the terrace's edge ({@link #RING_SHOWN} round, inside its balustrade: the hall's ring itself,
	 * {@link #RING}, lies past the terrace, where the first capture, 2026-12-01, found its light lost in the ground), lit as an arc that closes
	 * round as the rite goes on.
	 */
	public static final int RING_POINTS = 96;
	static final double RING_SHOWN = 12.5;
	/** The ring's pale gold. */
	private static final DustParticleOptions RING_GOLD = new DustParticleOptions(new org.joml.Vector3f(0.95f, 0.86f, 0.52f), 2.4f);

	/** How many of the ring's {@link #RING_POINTS} are lit {@code t} ticks into the rite: none at its start, all at its end (a sixtieth a second). */
	public static int riteArc(long t) {
		return (int) Mth.clamp(t * RING_POINTS / RITE_TICKS, 0, RING_POINTS);
	}

	/** Rite {@code r}'s look {@code t} ticks in: its ring's arc, motes rising off its kneeler, a chime at its half and three quarters. */
	static void riteLook(ServerLevel realms, Rite r, ServerPlayer p, long t) {
		if (t % 10 == 0) {
			int lit = riteArc(t);
			for (int i = 0; i < lit; i++) {
				double a = Math.PI * 2 * i / RING_POINTS - Math.PI / 2; // from the north, by the Seat, round
				KeeperPowers.particles(realms, RING_GOLD, r.centre.getX() + 0.5 + Math.cos(a) * RING_SHOWN, r.centre.getY() + 0.35,
						r.centre.getZ() + 0.5 + Math.sin(a) * RING_SHOWN, 1, 0, 0.02, 0, 0);
			}
			// A mote rising off the kneeler, low (round its feet: the first capture's three a time crowded its own sight).
			KeeperPowers.particles(realms, ParticleTypes.END_ROD, p.getX(), p.getY() + 0.2, p.getZ(), 1, 0.5, 0.1, 0.5, 0.02);
			// In the hall itself, while it runs (Checkpoint G's third visual review: for a minute nothing in the hall showed a rite under
			// way): a ring of white motes held at the kneeler's feet, and a gold glow on the Seat growing from faint to bright.
			for (int i = 0; i < 12; i++) {
				double a = Math.PI * 2 * i / 12;
				KeeperPowers.particles(realms, ParticleTypes.END_ROD, p.getX() + Math.cos(a) * 1.1, p.getY() + 0.1, p.getZ() + Math.sin(a) * 1.1, 1, 0, 0, 0, 0);
			}
			Seat s = CorpseUnrest.Data.get(realms.getServer()).seats.get(r.corpse);
			if (s != null && s.seatBlock != null) {
				SpellFx.send(realms, SpellFx.Kind.FLASH, Vec3.atBottomCenterOf(s.seatBlock).add(0, 1.2, 0), Vec3.ZERO,
						0.4f + 1.4f * Math.min(1, t / (float) RITE_TICKS), 0xFFD870);
			}
		}
		// A white ripple running out from the kneeler's feet each second.
		if (t % 20 == 0) SpellFx.send(realms, SpellFx.Kind.RIPPLE, p.position().add(0, 0.05, 0), Vec3.ZERO, 2.0f, 0);
		if (t == RITE_TICKS / 2 || t == RITE_TICKS * 3 / 4) realms.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 2.0f, 0.7f);
	}

	/**
	 * {@code p} recognised as corpse realm {@code c}'s keeper (G2e): its whole sky flashing, everyone on its land shown "<name>" over "takes the
	 * Seat of <realm>", and a fountain of gold light off the Seat for three seconds with a bell.
	 */
	static void recognised(MinecraftServer server, ServerLevel realms, AstralPlanets.Corpse c, ServerPlayer p) {
		Component subtitle = Component.translatable(ModLang.MSG_SEAT_TAKEN_TITLE, shownName(server, c)).withStyle(ChatFormatting.GOLD);
		for (ServerPlayer q : server.getPlayerList().getPlayers()) {
			if (landOf(q) != c) continue;
			KeeperPowers.send(q, KeeperPowers.FLASH, KeeperPowers.FLASH_BROADCAST);
			q.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(10, 70, 20));
			q.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(p.getDisplayName().copy().withStyle(ChatFormatting.GOLD)));
			q.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(subtitle));
		}
		Seat s = seat(server, c);
		// The hall lit at once: the Seat glowing, its candles and lanterns (Checkpoint G's first visual review: the recognition showed an
		// unlit Seat in a dark hall, the hall's own catch-up some seconds after).
		MasterHall.applyLook(realms, s, true, c.seed());
		Vec3 at = s.seatBlock != null ? Vec3.atBottomCenterOf(s.seatBlock).add(0, 1.2, 0) : p.position().add(0, 1, 0);
		realms.playSound(null, BlockPos.containing(at), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 2.0f, 0.8f);
		SpellFx.send(realms, SpellFx.Kind.FLASH, at.add(0, 1.5, 0), Vec3.ZERO, 2.0f, 0xFFE08A);
		for (int k = 0; k < 60; k += 4) {
			int tick = k;
			KeeperPowers.later(realms, tick, () -> {
				// White light rising off the Seat into a column of gold glow over it, the Seat itself left clear to see lit (Checkpoint G's
				// second visual review: the gold dust took the hall's dim light, read brown, and hid the Seat).
				KeeperPowers.particles(realms, ParticleTypes.END_ROD, at.x, at.y + 1.2, at.z, 6, 0.25, 0.1, 0.25, 0.12);
				if (tick % 12 == 0) SpellFx.send(realms, SpellFx.Kind.FLASH, at.add(0, 2.2 + tick * 0.05, 0), Vec3.ZERO, 1.2f, 0xFFD870);
			});
		}
	}

	/** How long a Vestige takes to claw up out of the floor (ticks), and how deep it starts. */
	static final int CLAW_TICKS = 24;
	static final double CLAW_DEPTH = 2.0;

	/**
	 * One of the corpse's Vestiges claws up out of the floor beside rite {@code r}'s kneeler (none on Peaceful): on open floor within 2.5 to
	 * 5 blocks of it where there's one, else round the hall's ring as before; rising out of the floor over {@link #CLAW_TICKS} through the
	 * corpse-light's crack and the floor's own debris thrown up, only then let loose (Checkpoint G's third visual review: no Vestige was ever
	 * seen coming up in the hall).
	 */
	private static void resist(ServerLevel realms, AstralPlanets.Corpse c, Rite r) {
		if (realms.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
		RandomSource random = realms.random;
		Seat s = CorpseUnrest.Data.get(realms.getServer()).seats.get(c.index());
		BlockPos at = null;
		ServerPlayer kneeler = r.who;
		for (int tries = 0; tries < 12 && at == null && kneeler.level() == realms; tries++) {
			double a = random.nextDouble() * Math.PI * 2, d = 2.5 + random.nextDouble() * 2.5;
			BlockPos feet = BlockPos.containing(kneeler.getX() + Math.cos(a) * d, kneeler.getY() + 0.1, kneeler.getZ() + Math.sin(a) * d);
			if (realms.isEmptyBlock(feet) && realms.isEmptyBlock(feet.above()) && !realms.isEmptyBlock(feet.below())) at = feet;
		}
		if (at == null) {
			double a = random.nextDouble() * Math.PI * 2, d = 3 + random.nextDouble() * (RESIST_NEAR - 3);
			int x = Mth.floor(r.centre.getX() + 0.5 + Math.cos(a) * d), z = Mth.floor(r.centre.getZ() + 0.5 + Math.sin(a) * d);
			// Out of the hall's floor where one stands (G2a: not on its roof), else out of the ground.
			int y = s != null && s.hall != null ? s.hall.getY() - 1 : realms.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			at = new BlockPos(x, y + 1, z);
		}
		int x = at.getX(), y = at.getY() - 1, z = at.getZ();
		if (!realms.getChunkSource().hasChunk(x >> 4, z >> 4)) return;
		VoidVestige v = ModEntities.VOID_VESTIGE.create(realms);
		if (v == null) return;
		v.outbreakOf(c, VoidVestige.MIN_RANK);
		v.setMight(Mth.clamp(r.might + random.nextInt(3) - 1, RESIST_LEAST, VoidVestige.MAX_MIGHT));
		// Clawing up: held in the floor, rising a little each tick, the floor's debris thrown up round it; let loose once out.
		double fx = x + 0.5, fz = z + 0.5, top = y + 1;
		v.moveTo(fx, top - CLAW_DEPTH, fz, random.nextFloat() * 360, 0);
		v.noPhysics = true; // (not saved: a server stopping mid-claw leaves it whole; no NoAI flag, which would be)
		realms.addFreshEntity(v);
		net.minecraft.world.level.block.state.BlockState floor = realms.getBlockState(new BlockPos(x, y, z));
		net.minecraft.core.particles.ParticleOptions debris = floor.isAir() ? ParticleTypes.LARGE_SMOKE
				: new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, floor);
		for (int k = 1; k <= CLAW_TICKS; k++) {
			int tick = k;
			KeeperPowers.later(realms, tick, () -> {
				if (!v.isAlive()) return;
				v.setPos(fx, top - CLAW_DEPTH * (1 - tick / (double) CLAW_TICKS), fz);
				v.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
				if (tick % 2 == 0) KeeperPowers.particles(realms, debris, fx, top + 0.1, fz, 8, 0.4, 0.2, 0.4, 0.15);
				if (tick == CLAW_TICKS) v.noPhysics = false;
			});
		}
		realms.sendParticles(ParticleTypes.SCULK_SOUL, x + 0.5, y + 1, z + 0.5, 30, 1.5, 1, 1.5, 0.05);
		CorpseUnrest.crack(realms, x + 0.5, y + 1, z + 0.5, random); // the corpse-light cracking across the floor where it comes up (G2e)
		realms.playSound(null, x, y, z, SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 1.5f, 0.6f);
		r.who.displayClientMessage(Component.translatable(ModLang.MSG_SEAT_RITE_RESIST).withStyle(ChatFormatting.DARK_PURPLE), true);
	}

	/** The test: one strike from the lid onto {@code p}, as hard as {@link #testStrike}: the white strike's bolt (G2d; G1's was vanilla lightning). */
	static void strike(ServerLevel realms, ServerPlayer p) {
		KeeperPowers.boltFx(realms, p.position());
		p.invulnerableTime = 0;
		p.hurt(ModDamageTypes.seatTest(realms), testStrike());
	}

	/**
	 * {@code p} takes corpse realm {@code c}'s Seat: a new term in their name, its true name known from now on, an NPC keeper who handed it on
	 * gone for the Great Void; recognised by everyone in the Astral Realm, every keeper and those on its land; the keepers know each other.
	 */
	static void seated(MinecraftServer server, AstralPlanets.Corpse c, ServerPlayer p) {
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		Seat s = seat(server, c);
		long now = server.overworld().getGameTime();
		SacredMasters.Keeper old = s.keeper == NPC ? s.npc : null;
		String was = shownName(server, c);
		boolean first = !s.revealed;
		s.newTerm();
		s.keeper = PLAYER;
		s.player = p.getUUID();
		s.playerName = p.getGameProfile().getName();
		s.since = now;
		s.revealed = true;
		if (old != null) data.departed.add(new Departed(c.index(), old, now));
		for (Seat other : data.seats.values()) {
			if (other == s || other.keeper != PLAYER || other.player == null) continue;
			other.known.add(p.getUUID());
			s.known.add(other.player);
		}
		s.known.add(p.getUUID());
		OFFERS.remove(p.getUUID());
		data.setDirty();
		changed = true;
		// Recognised: everyone in the Astral Realm (space, the planets, the corpse realms) and every keeper online anywhere, the new keeper too.
		Component taken = Component.translatable(ModLang.MSG_SEAT_TAKEN, p.getDisplayName(), was).withStyle(ChatFormatting.GOLD);
		Set<ServerPlayer> told = new LinkedHashSet<>();
		told.add(p);
		for (ServerPlayer q : server.getPlayerList().getPlayers()) {
			net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> d = q.level().dimension();
			if (ModDimensions.isAstral(d) || ModDimensions.isCorpseRealm(d) || seatOf(server, q.getUUID()) >= 0) told.add(q);
		}
		for (ServerPlayer q : told) {
			q.sendSystemMessage(taken);
			s.known.add(q.getUUID());
		}
		// On its land, the realm answers: its true name shown (and the old keeper's leaving).
		Component named = Component.translatable(ModLang.MSG_SEAT_TRUE_NAME, trueName(c)).withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC);
		Set<ServerPlayer> here = new LinkedHashSet<>();
		here.add(p);
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		if (realms != null) for (ServerPlayer q : realms.players()) if (landOf(q) == c) here.add(q);
		for (ServerPlayer q : here) {
			if (first || q == p) q.sendSystemMessage(named);
			if (old != null) q.sendSystemMessage(Component.translatable(ModLang.MSG_SEAT_OLD_KEEPER, old.name()).withStyle(ChatFormatting.GRAY));
		}
		p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 0.8f);
	}

	// --- Offers, taking, accepting ---

	/** The line offering {@code s}'s Seat to one ("[accept]" runs /astral seat accept). */
	private static Component acceptWord() {
		return ComponentUtils.wrapInSquareBrackets(Component.translatable(ModLang.MSG_SEAT_ACCEPT_WORD)).withStyle(style -> style
				.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/astral seat accept"))
				.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("/astral seat accept"))));
	}

	private static String placeWords(AstralPlanets.Corpse c) {
		int[] at = place(c);
		return at[0] + ", " + at[1];
	}

	/**
	 * {@code p} uses the Seat block (SacredSeatBlock): one offered or handed it accepts it; an empty Seat is taken (the rite begins); its keeper,
	 * or anyone at a kept Seat, sees its state (G2b's screen replaces that).
	 */
	static void useSeat(ServerPlayer p) {
		AstralPlanets.Corpse c = landOf(p);
		if (c == null || !SacredMasters.hasSeat(c)) return;
		Seat s = seat(p.server, c);
		Offer o = OFFERS.get(p.getUUID());
		if (s.keeper == PLAYER && p.getUUID().equals(s.player)) {
			LAST_SAID.remove(p.getUUID()); // a fresh screen: no word left from a command or a screen closed long ago at its foot
			sendPage(p, true); // its keeper: the Seat's screen (G2b)
		}
		else if (o != null && o.corpse() == c.index()) accept(p);
		else if (!s.kept()) take(p);
		else info(p);
	}

	/** /astral seat take: {@code p} begins the rite at an empty Seat. */
	public static int take(ServerPlayer p) {
		AstralPlanets.Corpse c = landOf(p);
		if (c == null || !SacredMasters.hasSeat(c)) return fail(p, c == null ? "Not on a corpse realm's land." : "Nobody keeps a realm adrift: it has no Seat.");
		Seat s = seat(p.server, c);
		if (s.kept()) return fail(p, "This Seat is kept, by " + s.keeperName() + ".");
		String why = unworthy(p, s);
		if (why != null) return fail(p, why);
		if (!atTheSeat(p, c)) return fail(p, "Kneel at the Seat itself first: " + placeWords(c) + ".");
		return beginRite(p, c, false, null, false) ? 1 : 0;
	}

	/** /astral seat accept: {@code p} kneels for the Seat offered or handed to them (a calm rite). */
	public static int accept(ServerPlayer p) {
		AstralPlanets.Corpse c = landOf(p);
		Offer o = OFFERS.get(p.getUUID());
		if (c == null || o == null || o.corpse() != c.index()) return fail(p, "Nobody has offered you this Seat.");
		Seat s = seat(p.server, c);
		boolean stands = o.npc() ? s.keeper == NPC : s.keeper == PLAYER && o.from() != null && o.from().equals(s.player);
		if (!stands || p.server.overworld().getGameTime() > o.until()) {
			OFFERS.remove(p.getUUID());
			return fail(p, "The offer no longer stands.");
		}
		String why = unworthy(p, s);
		if (why != null) return fail(p, why);
		if (!atTheSeat(p, c)) return fail(p, "Kneel at the Seat itself to accept it: " + placeWords(c) + ".");
		if (SeatSummons.isSummoned(p)) SeatSummons.stay(p); // accepted in soul before the Seat: they kneel there in the flesh (G2c)
		return beginRite(p, c, true, o.npc() ? null : o.from(), o.npc()) ? 1 : 0;
	}

	/** Why {@code p} may not take {@code s} (a line), or null. */
	private static String unworthy(ServerPlayer p, Seat s) {
		if (!mayHold(p)) return "Only a Sacred Vessel may hold a Seat.";
		if (seatOf(p.server, p.getUUID()) >= 0) return "You hold a Seat already: one Seat to a keeper.";
		if (s.exiled(p.getUUID(), p.server.overworld().getGameTime())) return "You're barred from this realm.";
		return null;
	}

	/** {@code p} on corpse realm {@code c}'s land is offered its Seat by its NPC keeper (once), the offer standing while they stay. */
	static void offerByNpc(MinecraftServer server, AstralPlanets.Corpse c, Seat s, ServerPlayer p) {
		s.offered.add(p.getUUID());
		s.known.add(p.getUUID());
		CorpseUnrest.Data.get(server).setDirty();
		changed = true;
		OFFERS.put(p.getUUID(), new Offer(c.index(), null, true, Long.MAX_VALUE));
		// G2c: summoned in soul to its hall to hear it from the keeper; the line in chat where no summons can be (no hall yet, or it lapsed).
		if (!SeatSummons.request(server, c, s, p, SeatSummons.Reason.OFFER)) offerLine(server, c, s, p);
	}

	/** G1's offer in a line: who offers what, where its Seat is, and how to accept. */
	static void offerLine(MinecraftServer server, AstralPlanets.Corpse c, Seat s, ServerPlayer p) {
		if (s.npc == null) return;
		p.sendSystemMessage(Component.translatable(ModLang.MSG_SEAT_OFFER, s.npc.name(), shownName(server, c), placeWords(c), acceptWord())
				.withStyle(ChatFormatting.GOLD));
		p.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 0.6f);
	}

	// --- Leaving a Seat ---

	/**
	 * Corpse realm {@code c}'s player keeper is drawn into the corpse (its unrest at 100): thrown from the Seat, which stands empty; their qi
	 * spilled and a long weakness on them now if they're online, else when they next join. No cultivation lost.
	 */
	static void drawnIn(MinecraftServer server, AstralPlanets.Corpse c, Seat s) {
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		UUID id = s.player;
		String name = s.playerName;
		s.newTerm();
		s.since = server.overworld().getGameTime();
		data.setDirty();
		changed = true;
		ServerPlayer p = id == null ? null : server.getPlayerList().getPlayer(id);
		if (p != null) weaken(p, c);
		else if (id != null) data.drawnAway.put(id, c.index());
		tellRealmAndKeepers(server, c, Component.translatable(ModLang.MSG_SEAT_DRAWN, name, shownName(server, c)).withStyle(ChatFormatting.DARK_PURPLE));
	}

	/** Drawn into corpse realm {@code c}'s corpse: {@code p}'s qi spilled, thrown back from the Seat if near it, and three days' weakness. */
	static void weaken(ServerPlayer p, AstralPlanets.Corpse c) {
		CorpseUnrest.Data data = CorpseUnrest.Data.get(p.server);
		CultivationManager.own(p).setQi(0); // their own pool (never a body their soul has taken)
		data.weakUntil.put(p.getUUID(), p.server.overworld().getGameTime() + WEAK_TICKS);
		data.setDirty();
		showWeakness(p, WEAK_TICKS);
		if (c != null && landOf(p) == c && inTheHall(p, c)) {
			int[] at = place(c);
			Vec3 away = new Vec3(p.getX() - at[0] - 0.5, 0, p.getZ() - at[1] - 0.5);
			away = away.lengthSqr() < 1.0e-4 ? new Vec3(1, 0, 0) : away.normalize();
			p.push(away.x * 1.5, 0.6, away.z * 1.5);
			p.hurtMarked = true;
		}
		p.sendSystemMessage(Component.translatable(ModLang.MSG_SEAT_DRAWN_YOU, c == null ? "?" : shownName(p.server, c)).withStyle(ChatFormatting.DARK_PURPLE));
		p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.8f, 0.5f);
		CultivationManager.sync(p);
	}

	/**
	 * The drawn-in weakness shown as Weakness for {@code left} more ticks (ambient: ours, told from a potion's). The weakness itself goes by the
	 * world's time ({@code weakUntil}, on through one's time away), the effect by one's own ticks, so it's set again to what's left each second,
	 * and taken off when the weakness ends (the bug sweep of G1: a relog kept the icon past it).
	 */
	static void showWeakness(ServerPlayer p, long left) {
		MobEffectInstance shown = p.getEffect(MobEffects.WEAKNESS);
		if (shown != null && !shown.isAmbient()) return; // a potion's own: left be
		if (left <= 0) {
			if (shown != null) p.removeEffect(MobEffects.WEAKNESS);
			return;
		}
		if (shown != null && Math.abs(shown.getDuration() - left) <= 100) return;
		if (shown != null) p.removeEffect(MobEffects.WEAKNESS);
		p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, (int) Math.min(Integer.MAX_VALUE, left), 0, true, true, true));
	}

	/** Corpse realm {@code c}'s NPC keeper has fallen (G2's fight): unkept, its unrest up {@link #FALLEN}, everyone on it and every keeper told. */
	public static void npcKeeperFell(MinecraftServer server, AstralPlanets.Corpse c) {
		Seat s = seat(server, c);
		if (s.keeper != NPC || s.npc == null) return;
		String name = s.npc.name();
		s.newTerm();
		s.since = server.overworld().getGameTime();
		CorpseUnrest.Data.get(server).setDirty();
		changed = true;
		CorpseUnrest.set(server, c, CorpseUnrest.of(server, c) + FALLEN);
		tellRealmAndKeepers(server, c, Component.translatable(ModLang.MSG_SEAT_FALLEN, name, shownName(server, c)).withStyle(ChatFormatting.DARK_PURPLE));
	}

	/** {@code line} to everyone on corpse realm {@code c}'s land and every keeper online. */
	private static void tellRealmAndKeepers(MinecraftServer server, AstralPlanets.Corpse c, Component line) {
		for (ServerPlayer q : server.getPlayerList().getPlayers()) {
			if (landOf(q) == c || seatOf(server, q.getUUID()) >= 0) q.sendSystemMessage(line);
		}
	}

	// --- Each tick ---

	private static void tick(MinecraftServer server) {
		long now = server.overworld().getGameTime();
		try {
			tickRites(server, now);
		} catch (Exception e) {
			DefyingTheHeavens.LOGGER.error("The Seating rites failed", e);
			RITES.clear();
		}
		if (server.getTickCount() % 20 != 7) return;
		try {
			second(server, now);
		} catch (Exception e) {
			DefyingTheHeavens.LOGGER.error("The corpse realms' Seats failed", e);
		}
	}

	/** Once a second: the draw-ins, exiles put out, the strain, comings and goings, offers, and each online player's might and flags. */
	static void second(MinecraftServer server, long now) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return;
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		Map<Integer, List<ServerPlayer>> on = new HashMap<>();
		if (realms != null) {
			for (ServerPlayer p : realms.players()) {
				if (!p.isAlive() || SoulProjection.isSoul(p)) continue;
				AstralPlanets.Corpse c = landOf(p);
				if (c != null) on.computeIfAbsent(c.index(), k -> new ArrayList<>()).add(p);
			}
		}
		RandomSource random = realms == null ? RandomSource.create() : realms.random;
		for (Map.Entry<Integer, Seat> e : new ArrayList<>(data.seats.entrySet())) {
			AstralPlanets.Corpse c = planets.corpse(e.getKey());
			if (c == null) continue;
			Seat s = e.getValue();
			List<ServerPlayer> here = on.getOrDefault(c.index(), List.of());
			// Fed too little: the corpse draws its keeper in.
			if (s.keeper == PLAYER && s.player != null && CorpseUnrest.of(server, c) >= CorpseUnrest.RISEN) drawnIn(server, c, s);
			// Exile orders: lapsed ones go; the exiled inside are put out.
			if (s.exiles.values().removeIf(until -> until <= now)) {
				data.setDirty();
				changed = true;
			}
			for (ServerPlayer p : here) {
				if (s.exiled(p.getUUID(), now) && !p.isCreative() && !p.isSpectator()) putOut(p, c);
			}
			// The strain of too many strong arrivals.
			if (s.arrivals.values().removeIf(at -> now - at >= PlanetDay.DAY)) data.setDirty();
			boolean strained = strongInside(s, here, now) > CAPACITY;
			if (strained != STRAINED.contains(c.index())) {
				if (strained) STRAINED.add(c.index());
				else STRAINED.remove(c.index());
				Component line = Component.translatable(strained ? ModLang.MSG_SEAT_STRAIN : ModLang.MSG_SEAT_STRAIN_EASES, shownName(server, c))
						.withStyle(strained ? ChatFormatting.DARK_AQUA : ChatFormatting.GRAY);
				for (ServerPlayer p : here) p.sendSystemMessage(line);
			}
			if (strained && realms != null) for (ServerPlayer p : here) if (random.nextInt(STRAIN_TREMOR) == 0) CorpseUnrest.tremor(realms, p, random);
			// Comings and goings, told to a player keeper at home (from their second second home on).
			if (s.keeper == PLAYER && s.player != null) {
				Map<UUID, String> nowHere = new LinkedHashMap<>();
				ServerPlayer keeper = null;
				for (ServerPlayer p : here) {
					nowHere.put(p.getUUID(), p.getGameProfile().getName());
					if (s.player.equals(p.getUUID())) keeper = p;
				}
				Map<UUID, String> before = PRESENT.get(c.index());
				if (keeper == null) PRESENT.remove(c.index());
				else {
					if (before != null) {
						for (Map.Entry<UUID, String> n : nowHere.entrySet()) {
							if (!before.containsKey(n.getKey()) && !n.getKey().equals(s.player)) {
								keeper.sendSystemMessage(Component.translatable(ModLang.MSG_SEAT_COMES, n.getValue(), shownName(server, c)).withStyle(ChatFormatting.GRAY));
							}
						}
						for (Map.Entry<UUID, String> b : before.entrySet()) {
							if (!nowHere.containsKey(b.getKey())) keeper.sendSystemMessage(Component.translatable(ModLang.MSG_SEAT_GOES, b.getValue(), shownName(server, c)).withStyle(ChatFormatting.GRAY));
						}
					}
					PRESENT.put(c.index(), nowHere);
				}
			} else {
				PRESENT.remove(c.index());
			}
			// An NPC keeper's offer, to the first worthy who comes in.
			if (s.keeper == NPC && s.npc != null && SacredMasters.offers(s.npc)) {
				for (ServerPlayer p : here) {
					if (!s.offered.contains(p.getUUID()) && SacredMasters.worthy(server, s, p)) {
						offerByNpc(server, c, s, p);
						break;
					}
				}
			}
		}
		// Offers that lapsed: an NPC keeper's once one leaves its land, a keeper's handing-on after ten minutes.
		OFFERS.entrySet().removeIf(o -> {
			if (!o.getValue().npc()) return now > o.getValue().until();
			ServerPlayer p = server.getPlayerList().getPlayer(o.getKey());
			AstralPlanets.Corpse c = p == null ? null : landOf(p);
			return c == null || c.index() != o.getValue().corpse();
		});
		// Each online player: their Seat's bond and any bar on their cultivation (on their own record, never a body their soul has taken:
		// Possession lends one, or a shared sealed one; the bug sweep of G1), the weakness's end, and their stats at their might.
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			if (!p.isAlive()) continue;
			UUID id = p.getUUID();
			PlayerCultivation pc = CultivationManager.own(p);
			int held = seatOf(server, id);
			pc.setSeatBound(held >= 0);
			if (held >= 0) {
				Seat mine = data.seats.get(held);
				String name = p.getGameProfile().getName();
				if (mine != null && !name.equals(mine.playerName)) {
					mine.playerName = name;
					data.setDirty();
					changed = true;
				}
			}
			AstralPlanets.Corpse c = landOf(p);
			pc.setCultivationBarred(c != null && SacredMasters.hasSeat(c) && seat(server, c).forbidden.contains(id));
			Long weak = data.weakUntil.get(id);
			if (weak != null && weak <= now) {
				data.weakUntil.remove(id);
				data.setDirty();
				weak = null;
			}
			showWeakness(p, weak == null ? 0 : weak - now);
			// Their might changed (home, or the weakness), and nothing else has applied it yet: applied, the health keeping its share of the
			// whole (CultivationStats#apply, on the body in use).
			Double was = APPLIED.get(id);
			if (was == null || was != mightFactor(p)) CultivationStats.apply(p, CultivationManager.get(p));
			if (held >= 0 && atBoundStage(pc)) {
				if (BOUND_TOLD.add(id)) {
					AstralPlanets.Corpse mine = planets.corpse(held);
					p.sendSystemMessage(Component.translatable(ModLang.MSG_SEAT_BOUND, mine == null ? "?" : shownName(server, mine)).withStyle(ChatFormatting.GRAY));
				}
			} else {
				BOUND_TOLD.remove(id);
			}
		}
		if (changed) sendAll(server);
	}

	/** Whether {@code c} stands at the last stage before Entering Nirvana on any path (where its Seat binds it). */
	static boolean atBoundStage(PlayerCultivation c) {
		return c.getRealm() == Realm.SACRED_VESSEL && c.getStage() == Stage.GRAND_PERFECTION || DemonPath.rank(c) == BOUND_RANK
				|| BodyPath.rank(c) == BOUND_RANK || GhostMethods.ghostRank(c.netherworld()) == BOUND_RANK;
	}

	/** {@code p} joined: their stats at their might at the next second, a draw-in that came while they were away, every Seat told. */
	private static void joined(ServerPlayer p) {
		APPLIED.remove(p.getUUID());
		CorpseUnrest.Data data = CorpseUnrest.Data.get(p.server);
		Integer drawn = data.drawnAway.remove(p.getUUID());
		if (drawn != null) {
			data.setDirty();
			AstralPlanets planets = AstralPlanets.get();
			weaken(p, planets == null ? null : planets.corpse(drawn));
		}
		send(p);
	}

	// --- Told to the clients ---

	/** What {@code p} may do at corpse realm {@code s}'s shield now: 0 come in, 1 barred, 2 closed, 3 not on its list. */
	static byte access(MinecraftServer server, AstralPlanets.Corpse c, ServerPlayer p) {
		String why = refusal(server, c, p);
		return why == null ? 0 : why.equals(ModLang.MSG_SEAT_TURNED_BARRED) ? (byte) 1 : why.equals(ModLang.MSG_SEAT_TURNED_CLOSED) ? (byte) 2 : (byte) 3;
	}

	/**
	 * Every corpse realm's Seat to {@code p} (S2C {@link #SEATS}): a count, then each realm's index, who keeps it (0 none, 1 an NPC, 2 a
	 * player), its keeper's name if {@code p} knows it, its true name once known, whether its shield lets {@code p} in ({@link #access}) and its
	 * gate's rhythm.
	 */
	public static void send(ServerPlayer p) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return;
		MinecraftServer server = p.server;
		List<AstralPlanets.Corpse> with = new ArrayList<>();
		for (AstralPlanets.Corpse c : planets.corpses()) if (SacredMasters.hasSeat(c)) with.add(c);
		FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeVarInt(with.size());
		for (AstralPlanets.Corpse c : with) {
			Seat s = seat(server, c);
			boolean knows = s.known.contains(p.getUUID());
			buf.writeVarInt(c.index());
			buf.writeByte(s.kept() ? s.keeper : EMPTY);
			buf.writeUtf(knows ? s.keeperName() : "", 64);
			buf.writeUtf(s.revealed ? trueName(c) : "", 64);
			buf.writeByte(access(server, c, p));
			buf.writeByte(s.gate.ordinal());
		}
		ServerPlayNetworking.send(p, SEATS, buf);
	}

	/** Every Seat to everyone (a change). */
	static void sendAll(MinecraftServer server) {
		changed = false;
		for (ServerPlayer p : server.getPlayerList().getPlayers()) send(p);
	}

	// --- The keeper's own (the stand-ins for G2's Seat screen: /astral seat ...) ---

	private static int fail(ServerPlayer p, String why) {
		tell(p, Component.literal(why).withStyle(ChatFormatting.GRAY));
		return 0;
	}

	private static int done(ServerPlayer p, String what) {
		tell(p, Component.literal(what).withStyle(ChatFormatting.AQUA));
		return 1;
	}

	/** {@code line} to {@code p}, kept as the last thing said to them for the Seat's screen's foot (G2b). */
	private static void tell(ServerPlayer p, Component line) {
		p.sendSystemMessage(line);
		LAST_SAID.put(p.getUUID(), line);
	}

	/** The last line each player was told by the Seat's words (its screen's foot). */
	private static final Map<UUID, Component> LAST_SAID = new HashMap<>();
	/** When each player's Seat screen last had its page refreshed, and last acted on (game time). */
	private static final Map<UUID, Long> REFRESHED = new HashMap<>(), ACTED = new HashMap<>();
	/** When each realm's hall was last laid again in a new style (game time); at most once every {@link #RESTYLE_EVERY} ticks. */
	private static final Map<Integer, Long> RESTYLED = new HashMap<>();
	static final long RESTYLE_EVERY = 100;

	/** The last line {@code id} was told by the Seat's words (a test's look), or null. */
	static Component lastSaid(UUID id) {
		return LAST_SAID.get(id);
	}

	// --- The Seat's screen (G2b): S2C seat_page, C2S seat_act ---

	/** S2C: the Seat's page for its keeper (opening its screen, or brought up to date); C2S: something done on it. */
	public static final ResourceLocation SEAT_PAGE = DefyingTheHeavens.id("seat_page"), SEAT_ACT = DefyingTheHeavens.id("seat_act");
	/** What may be done on the page (C2S seat_act's first byte; its word after it). */
	public static final int ACT_REFRESH = 0, ACT_SHIELD = 1, ACT_SECT = 2, ACT_LIST_ADD = 3, ACT_LIST_REMOVE = 4, ACT_EXILE = 5, ACT_PARDON = 6,
			ACT_GATE = 7, ACT_FORBID = 8, ACT_ALLOW = 9, ACT_SPOT = 10, ACT_OFFER = 11, ACT_STYLE = 12, ACT_HANDOVER = 13, ACT_ABANDON = 14,
			ACT_STEP = 15;
	/** At most this many cultivators marked on the map. */
	static final int MAP_CULTIVATORS = 48;

	/** {@code id}'s name as the server last knew it (online, else the profile cache), else the start of their id. */
	static String nameOf(MinecraftServer server, UUID id) {
		ServerPlayer online = server.getPlayerList().getPlayer(id);
		if (online != null) return online.getGameProfile().getName();
		if (server.getProfileCache() != null) {
			java.util.Optional<GameProfile> known = server.getProfileCache().get(id);
			if (known.isPresent()) return known.get().getName();
		}
		for (GameProfile test : TEST_NAMES.values()) if (test.getId().equals(id)) return test.getName();
		return id.toString().substring(0, 8);
	}

	/**
	 * {@code p} did {@code act} on the Seat's page with {@code word} (C2S seat_act): done through the same rules as the commands (its keeper at
	 * home), and the page sent back with what came of it.
	 */
	static void act(ServerPlayer p, int act, String word) {
		// The two-second refresh keeps what came of the last thing done at the screen's foot (the G2 sweep: cleared by every act, it was
		// gone within two seconds), and is answered once a second at most (a page walks the realm's entities).
		if (act < ACT_REFRESH || act > ACT_STEP) return; // no such act: nothing done, no page sent (Checkpoint G's technical review)
		long now = p.server.overworld().getGameTime();
		if (act == ACT_REFRESH) {
			Long last = REFRESHED.get(p.getUUID());
			if (last != null && now - last < 20 && now >= last) return;
			REFRESHED.put(p.getUUID(), now);
		} else {
			LAST_SAID.remove(p.getUUID());
		}
		switch (act) {
			case ACT_SHIELD -> {
				Shield shield = word.equals("closed") ? Shield.CLOSED : word.equals("list") ? Shield.LIST : Shield.OPEN;
				setShield(p, shield);
			}
			case ACT_SECT -> listSect(p, word.equals("on"));
			case ACT_LIST_ADD -> list(p, word, true);
			case ACT_LIST_REMOVE -> list(p, word, false);
			case ACT_EXILE -> exileCommand(p, word);
			case ACT_PARDON -> pardon(p, word);
			case ACT_GATE -> setGate(p, word.equals("open") ? Gate.OPEN : word.equals("sealed") ? Gate.SEALED : Gate.DAWN);
			case ACT_FORBID -> forbid(p, word, true);
			case ACT_ALLOW -> forbid(p, word, false);
			case ACT_SPOT -> spot(p);
			case ACT_OFFER -> feed(p);
			case ACT_STYLE -> setStyle(p, word);
			case ACT_HANDOVER -> handover(p, word);
			case ACT_ABANDON -> abandon(p);
			case ACT_STEP -> KeeperPowers.stepTo(p, word); // the map's Step (G2d): "x z"
			default -> {}
		}
		// The page back at most once each 4 ticks (each walks the realms' entities: Checkpoint G's technical review; a flood of acts is done
		// but answered only so often, the screen's own refresh bringing it up to date).
		Long sent = ACTED.get(p.getUUID());
		if (act != ACT_REFRESH && sent != null && now - sent < 4 && now >= sent) return;
		ACTED.put(p.getUUID(), now);
		sendPage(p, false);
	}

	/**
	 * The Seat's page to {@code p} (S2C seat_page; {@code open}: open its screen): theirs only while they keep the realm whose land they stand
	 * on, else a page saying so (the screen closes). What it holds: the realm, its keeping, its unrest, the strain, the gate, who enters (the
	 * shield, the list, the sect, the exiles), who may not cultivate, the best spot, the hall's style, the stones in their hand, what came of
	 * the last thing done, and the map's marks (players, cultivators, Vestiges, the gate, the hall).
	 */
	static void sendPage(ServerPlayer p, boolean open) {
		sendPage(p, open, -1);
	}

	/** {@link #sendPage}, the screen turned to tab {@code tab} (-1: as it is; the capture tool's, AstralCapture#planSeat). */
	static void sendPage(ServerPlayer p, boolean open, int tab) {
		MinecraftServer server = p.server;
		AstralPlanets.Corpse c = landOf(p);
		FriendlyByteBuf buf = PacketByteBufs.create();
		boolean keeps = c != null && seatOf(server, p.getUUID()) == c.index();
		buf.writeBoolean(keeps);
		buf.writeBoolean(open);
		buf.writeByte(tab);
		if (!keeps) {
			ServerPlayNetworking.send(p, SEAT_PAGE, buf);
			return;
		}
		Seat s = seat(server, c);
		long now = server.overworld().getGameTime(), worldDay = PlanetDay.worldDay(server);
		buf.writeVarInt(c.index());
		buf.writeUtf(shownName(server, c), 64);
		buf.writeUtf(s.revealed ? trueName(c) : "", 64);
		buf.writeUtf(s.keeperName(), 64);
		buf.writeVarInt((int) Math.max(0, (now - s.since) / PlanetDay.DAY));
		buf.writeVarInt(CorpseUnrest.of(server, c));
		buf.writeBoolean(strained(c.index()));
		buf.writeByte(s.gate.ordinal());
		buf.writeVarLong(CorpseRealms.untilGate(worldDay));
		buf.writeByte(s.shield.ordinal());
		buf.writeBoolean(s.sect);
		buf.writeVarInt(s.list.size());
		for (UUID id : s.list) buf.writeUtf(nameOf(server, id), 64);
		buf.writeVarInt(s.exiles.size());
		for (Map.Entry<UUID, Long> e : s.exiles.entrySet()) {
			buf.writeUtf(nameOf(server, e.getKey()), 64);
			buf.writeVarInt(e.getValue() == Long.MAX_VALUE ? -1 : (int) Math.max(0, (e.getValue() - now + PlanetDay.DAY - 1) / PlanetDay.DAY));
		}
		buf.writeVarInt(s.forbidden.size());
		for (UUID id : s.forbidden) buf.writeUtf(nameOf(server, id), 64);
		boolean spotOn = s.spot != null && s.spotUntil > now;
		buf.writeBoolean(spotOn);
		if (spotOn) {
			buf.writeVarInt(s.spot.getX());
			buf.writeVarInt(s.spot.getZ());
			buf.writeVarLong(s.spotUntil - now);
		}
		buf.writeVarLong(Math.max(0, s.spotNext - now));
		buf.writeByte(s.style.ordinal());
		ItemStack hand = p.getMainHandItem();
		buf.writeVarInt(SpiritStoneItem.valueOf(hand));
		buf.writeVarInt(hand.getItem() instanceof SpiritStoneItem ? hand.getCount() : 0);
		Component said = LAST_SAID.get(p.getUUID());
		buf.writeBoolean(said != null);
		if (said != null) buf.writeComponent(said);
		// The map's marks: who's on its land, its cultivators (the nearest), its Vestiges, its gate, its hall.
		ServerLevel realms = p.serverLevel();
		List<ServerPlayer> people = new ArrayList<>();
		for (ServerPlayer q : realms.players()) if (landOf(q) == c && !q.isSpectator()) people.add(q);
		buf.writeVarInt(people.size());
		for (ServerPlayer q : people) {
			buf.writeUtf(q.getGameProfile().getName(), 64);
			buf.writeVarInt(Mth.floor(q.getX()));
			buf.writeVarInt(Mth.floor(q.getZ()));
		}
		List<CultivatorNpc> cultivators = new ArrayList<>();
		List<VoidVestige> vestiges = new ArrayList<>();
		for (net.minecraft.world.entity.Entity e : realms.getAllEntities()) {
			if (e instanceof CultivatorNpc npc && npc.isAlive() && CorpseLand.at(npc.getX(), npc.getZ()) == c) cultivators.add(npc);
			else if (e instanceof VoidVestige v && v.isAlive() && v.corpse() == c.index()) vestiges.add(v);
		}
		cultivators.sort(java.util.Comparator.comparingDouble(npc -> npc.distanceToSqr(p)));
		int marked = Math.min(MAP_CULTIVATORS, cultivators.size());
		buf.writeVarInt(marked);
		for (int i = 0; i < marked; i++) {
			buf.writeVarInt(Mth.floor(cultivators.get(i).getX()));
			buf.writeVarInt(Mth.floor(cultivators.get(i).getZ()));
		}
		buf.writeVarInt(vestiges.size());
		for (VoidVestige v : vestiges) {
			buf.writeVarInt(Mth.floor(v.getX()));
			buf.writeVarInt(Mth.floor(v.getZ()));
			buf.writeBoolean(v.kind() == VoidVestige.RISEN);
		}
		int[] gate = CorpseLand.gate(c);
		buf.writeVarInt(gate[0]);
		buf.writeVarInt(gate[2]);
		int[] hall = ringMiddle(server, c);
		buf.writeVarInt(hall[0]);
		buf.writeVarInt(hall[1]);
		ServerPlayNetworking.send(p, SEAT_PAGE, buf);
	}

	/** The realm {@code p} keeps and stands at home in, or null (told why not). */
	private static AstralPlanets.Corpse home(ServerPlayer p) {
		AstralPlanets.Corpse c = landOf(p);
		if (c == null || seatOf(p.server, p.getUUID()) != c.index()) {
			fail(p, "Only a keeper, at home in its own realm, can do that.");
			return null;
		}
		return c;
	}

	/** One named {@code name}: online by name, else as the server last knew them; null if never seen. */
	private static GameProfile profile(MinecraftServer server, String name) {
		ServerPlayer online = server.getPlayerList().getPlayerByName(name);
		if (online != null) return online.getGameProfile();
		GameProfile known = server.getProfileCache() == null ? null : server.getProfileCache().get(name).orElse(null);
		return known != null ? known : TEST_NAMES.get(name.toLowerCase(Locale.ROOT));
	}

	/** Names the game tests make known (their server keeps no profile cache), by name in lower case. */
	static final Map<String, GameProfile> TEST_NAMES = new HashMap<>();

	/** /astral seat: the Seat of the realm {@code p} stands in, as anyone may see it; its keeper sees its settings too. */
	public static int info(ServerPlayer p) {
		AstralPlanets.Corpse c = landOf(p);
		if (c == null) return fail(p, "Not on a corpse realm's land.");
		if (!SacredMasters.hasSeat(c)) return fail(p, c.name() + " drifts with no sun: nobody keeps it, and it has no Seat.");
		MinecraftServer server = p.server;
		Seat s = seat(server, c);
		long now = server.overworld().getGameTime();
		int[] at = place(c);
		int unrest = CorpseUnrest.of(server, c);
		StringBuilder b = new StringBuilder();
		b.append(String.format(Locale.ROOT, "The Seat of %s stands at %d, %d. %s. Unrest %d (%s).", shownName(server, c), at[0], at[1],
				keeperWords(server, s), unrest, Component.translatable(ModLang.unrestWord(unrest)).getString()));
		b.append(" Shield: ").append(s.keeper == PLAYER ? s.shield.name().toLowerCase(Locale.ROOT) : "open").append(". Gate: ")
				.append(s.gate == Gate.DAWN ? "opens at dawn" : s.gate == Gate.OPEN ? "held open" : "sealed").append('.');
		if (strained(c.index())) b.append(" Strained by too many strong arrivals.");
		if (s.keeper == PLAYER && p.getUUID().equals(s.player)) {
			b.append(String.format(Locale.ROOT, " Exiles: %d. List: %d%s. Forbidden: %d.", s.exiles.size(), s.list.size(), s.sect ? " and your sect" : "",
					s.forbidden.size()));
			if (s.spot != null && s.spotUntil > now) b.append(String.format(Locale.ROOT, " The best spot at %d %d %d.", s.spot.getX(), s.spot.getY(), s.spot.getZ()));
		}
		if (s.exiled(p.getUUID(), now)) b.append(" You're barred from it.");
		p.sendSystemMessage(Component.literal(b.toString()));
		return 1;
	}

	/** Who keeps {@code s}, in words for /astral where and /astral seat. */
	public static String keeperWords(MinecraftServer server, Seat s) {
		if (s.keeper == NPC && s.npc != null) {
			return "Kept by " + s.npc.name() + ", " + s.npc.archetype().getId().replace('_', '-') + ", at "
					+ PlayerCultivation.rankName(CultivatorNpc.realmOf(s.npc.rank()), CultivatorNpc.stageOf(s.npc.rank())).getString();
		}
		if (s.keeper == PLAYER && s.player != null) return "Kept by " + s.playerName;
		return "No keeper";
	}

	/** /astral seat offer: the spirit stones in {@code p}'s hand fed to the corpse at the Seat (1 unrest for every Supreme stone's worth). */
	public static int feed(ServerPlayer p) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return 0;
		if (!atTheSeat(p, c)) return fail(p, "Offerings are made at the Seat itself: " + placeWords(c) + ".");
		ItemStack stack = p.getMainHandItem();
		int worth = SpiritStoneItem.valueOf(stack);
		if (worth <= 0 || stack.isEmpty()) return fail(p, "Hold the spirit stones to offer.");
		double unrest = CorpseUnrest.Data.get(p.server).unrest(c);
		if (unrest <= 0) return fail(p, "The corpse lies quiet: it needs no offering.");
		// Only as many stones as it takes to quiet it (the bug sweep of G1: the whole stack went, the rest of its worth wasted).
		int each = worth / stack.getCount(), used = stonesNeeded(unrest, each, stack.getCount());
		feedWorth(p.server, c, used * each);
		stack.shrink(used);
		tell(p, Component.translatable(ModLang.MSG_SEAT_FED, shownName(p.server, c), CorpseUnrest.of(p.server, c)).withStyle(ChatFormatting.AQUA));
		p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 0.4f);
		return 1;
	}

	/**
	 * {@code worth} Low stones' worth fed to corpse realm {@code c}'s corpse: its unrest lowered one for every {@link #OFFERING_WORTH} (in
	 * fractions; its risen Vestige, if up, stays till it's put down), told to everyone.
	 */
	static void feedWorth(MinecraftServer server, AstralPlanets.Corpse c, int worth) {
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		data.set(c.index(), data.unrest(c) - worth / (double) OFFERING_WORTH);
		CorpseUnrest.sendAll(server);
	}

	/** How many of {@code have} stones each worth {@code each} Low stones an offering takes at {@code unrest}: enough to quiet it, one at least. */
	static int stonesNeeded(double unrest, int each, int have) {
		if (each <= 0 || have <= 0) return 0;
		long needed = (long) Math.ceil(unrest * OFFERING_WORTH / each - 1.0e-9);
		return (int) Math.max(1, Math.min(have, needed));
	}

	/** /astral seat style <jade|vermilion|moon|ink>: the keeper's hall laid again in that style (MasterHall#restyle, G2a). */
	public static int setStyle(ServerPlayer p, String id) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return 0;
		MasterHall.Style style = MasterHall.Style.byId(id);
		if (style == null) return fail(p, "A style is " + String.join(", ", MasterHall.styleIds()) + ".");
		Seat s = seat(p.server, c);
		if (s.hall == null) return fail(p, "No hall stands on " + shownName(p.server, c) + "'s Sacred Mountain yet.");
		if (s.style == style) return fail(p, "The hall stands in that style already.");
		// Once every so long: each restyle lays the whole hall again (Checkpoint G's second technical review: a client could flood it).
		long now = p.server.overworld().getGameTime();
		Long last = RESTYLED.get(c.index());
		if (last != null && now - last < RESTYLE_EVERY) return fail(p, "The hall is still settling into its last style. Wait a few seconds.");
		RESTYLED.put(c.index(), now);
		ServerLevel realms = p.serverLevel();
		if (!MasterHall.loaded(realms, s.hall.getX(), s.hall.getZ())) return fail(p, "Stand nearer the hall: its ground isn't loaded.");
		MasterHall.restyle(realms, c, s, style);
		dirty(p.server);
		tell(p, Component.translatable(ModLang.MSG_HALL_STYLE, shownName(p.server, c), MasterHall.words(style)).withStyle(ChatFormatting.AQUA));
		p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 0.7f);
		return 1;
	}

	/** /astral seat shield open|closed|list. */
	public static int setShield(ServerPlayer p, Shield shield) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return 0;
		Seat s = seat(p.server, c);
		s.shield = shield;
		dirty(p.server);
		return done(p, "The shield of " + shownName(p.server, c) + " is now " + (shield == Shield.OPEN ? "open to all"
				: shield == Shield.CLOSED ? "closed to anyone new" : "open only to your list" + (s.sect ? " and your sect" : "")) + ".");
	}

	/** /astral seat list add|remove <player>. */
	public static int list(ServerPlayer p, String name, boolean add) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return 0;
		GameProfile who = profile(p.server, name);
		if (who == null) return fail(p, "No player called " + name + " is known here.");
		Seat s = seat(p.server, c);
		if (add) s.list.add(who.getId());
		else s.list.remove(who.getId());
		dirty(p.server);
		return done(p, who.getName() + (add ? " is on your list." : " is off your list."));
	}

	/** /astral seat list sect on|off. */
	public static int listSect(ServerPlayer p, boolean on) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return 0;
		seat(p.server, c).sect = on;
		dirty(p.server);
		return done(p, on ? "Your sect's members may come in while the shield keeps to your list." : "Your sect no longer comes in by your list.");
	}

	/** /astral seat gate dawn|open|sealed: everyone on the land told. */
	public static int setGate(ServerPlayer p, Gate gate) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return 0;
		Seat s = seat(p.server, c);
		if (s.gate == gate) return fail(p, "The gate keeps that rhythm already.");
		s.gate = gate;
		dirty(p.server);
		String key = gate == Gate.DAWN ? ModLang.MSG_SEAT_GATE_DAWN : gate == Gate.OPEN ? ModLang.MSG_SEAT_GATE_OPEN : ModLang.MSG_SEAT_GATE_SEALED;
		Component line = Component.translatable(key, shownName(p.server, c)).withStyle(ChatFormatting.AQUA);
		ServerLevel realms = p.server.getLevel(ModDimensions.CORPSE_REALMS);
		if (realms != null) for (ServerPlayer q : realms.players()) if (landOf(q) == c && q != p) q.sendSystemMessage(line);
		tell(p, line);
		return 1;
	}

	/** /astral seat exile <player>: barred till pardoned. */
	public static int exileCommand(ServerPlayer p, String name) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return 0;
		GameProfile who = profile(p.server, name);
		if (who == null) return fail(p, "No player called " + name + " is known here.");
		if (who.getId().equals(p.getUUID())) return fail(p, "A keeper can't bar itself.");
		exile(p.server, c, who.getId(), Long.MAX_VALUE, 0);
		return done(p, who.getName() + " is barred from " + shownName(p.server, c) + " till you pardon them.");
	}

	/** /astral seat pardon <player>. */
	public static int pardon(ServerPlayer p, String name) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return 0;
		GameProfile who = profile(p.server, name);
		Seat s = seat(p.server, c);
		if (who == null || s.exiles.remove(who.getId()) == null) return fail(p, name + " isn't barred here.");
		dirty(p.server);
		ServerPlayer them = p.server.getPlayerList().getPlayer(who.getId());
		if (them != null) them.sendSystemMessage(Component.translatable(ModLang.MSG_SEAT_PARDONED, p.getGameProfile().getName(), shownName(p.server, c)).withStyle(ChatFormatting.GREEN));
		return done(p, who.getName() + " is pardoned.");
	}

	/** /astral seat forbid|allow <player>: their cultivation barred on the land, or let be. */
	public static int forbid(ServerPlayer p, String name, boolean forbid) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return 0;
		GameProfile who = profile(p.server, name);
		if (who == null) return fail(p, "No player called " + name + " is known here.");
		if (who.getId().equals(p.getUUID())) return fail(p, "Not your own.");
		Seat s = seat(p.server, c);
		if (forbid ? !s.forbidden.add(who.getId()) : !s.forbidden.remove(who.getId())) return fail(p, "It's so already.");
		dirty(p.server);
		ServerPlayer them = p.server.getPlayerList().getPlayer(who.getId());
		if (them != null && landOf(them) == c) {
			them.sendSystemMessage(Component.translatable(forbid ? ModLang.MSG_SEAT_FORBIDDEN : ModLang.MSG_SEAT_ALLOWED, shownName(p.server, c))
					.withStyle(forbid ? ChatFormatting.RED : ChatFormatting.GREEN));
		}
		return done(p, who.getName() + (forbid ? " may not cultivate here." : " may cultivate here again."));
	}

	/** /astral seat spot: the realm's richest place, round where the keeper stands, for a day (once a day). */
	public static int spot(ServerPlayer p) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return 0;
		Seat s = seat(p.server, c);
		long now = p.server.overworld().getGameTime();
		if (now < s.spotNext) return fail(p, String.format(Locale.ROOT, "The realm's veins answer again in %d min.", (s.spotNext - now) / 1200 + 1));
		s.spot = p.blockPosition();
		s.spotUntil = now + PlanetDay.DAY;
		s.spotNext = now + PlanetDay.DAY;
		dirty(p.server);
		tell(p, Component.translatable(ModLang.MSG_SEAT_SPOT, shownName(p.server, c)).withStyle(ChatFormatting.AQUA));
		return 1;
	}

	/** /astral seat handover <player>: offered to a Sacred Vessel inside the hall's ring with them; they accept at the Seat. */
	public static int handover(ServerPlayer p, String name) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return 0;
		if (!inTheHall(p, c)) return fail(p, "Hand the Seat on inside its hall: within " + RING + " blocks of " + placeWords(c) + ".");
		ServerPlayer to = p.server.getPlayerList().getPlayerByName(name);
		if (to == null || to == p || !inTheHall(to, c)) return fail(p, "Your successor must stand in the hall with you.");
		Seat s = seat(p.server, c);
		String why = unworthy(to, s);
		if (why != null) return fail(p, name + ": " + why);
		long now = p.server.overworld().getGameTime();
		OFFERS.put(to.getUUID(), new Offer(c.index(), p.getUUID(), false, now + HANDOVER_STANDS));
		to.sendSystemMessage(Component.translatable(ModLang.MSG_SEAT_HANDOVER, p.getDisplayName(), shownName(p.server, c), acceptWord()).withStyle(ChatFormatting.GOLD));
		return done(p, "You offer the Seat to " + to.getGameProfile().getName() + ". It stands ten minutes.");
	}

	/** /astral seat abandon (twice within 30 s): the Seat empty, the unrest up {@link #ABANDONED}, the realm and the keepers told. */
	public static int abandon(ServerPlayer p) {
		MinecraftServer server = p.server;
		int held = seatOf(server, p.getUUID());
		AstralPlanets planets = AstralPlanets.get();
		AstralPlanets.Corpse c = held < 0 || planets == null ? null : planets.corpse(held);
		if (c == null) return fail(p, "You hold no Seat.");
		long now = server.overworld().getGameTime();
		Long asked = ABANDON_ASKED.get(p.getUUID());
		if (asked == null || now - asked > ABANDON_CONFIRM || now < asked) {
			ABANDON_ASKED.put(p.getUUID(), now);
			tell(p, Component.translatable(ModLang.MSG_SEAT_ABANDON_ASK, shownName(server, c)).withStyle(ChatFormatting.YELLOW));
			return 1;
		}
		ABANDON_ASKED.remove(p.getUUID());
		leaveSeat(server, c, p, true);
		return 1;
	}

	/** {@code p} leaves corpse realm {@code c}'s Seat empty ({@code abandoned}: the unrest up {@link #ABANDONED}, everyone told). */
	static void leaveSeat(MinecraftServer server, AstralPlanets.Corpse c, ServerPlayer p, boolean abandoned) {
		Seat s = seat(server, c);
		s.newTerm();
		s.since = server.overworld().getGameTime();
		dirty(server);
		if (!abandoned) return;
		CorpseUnrest.set(server, c, CorpseUnrest.of(server, c) + ABANDONED);
		Component line = Component.translatable(ModLang.MSG_SEAT_ABANDONED, p.getDisplayName(), shownName(server, c)).withStyle(ChatFormatting.DARK_PURPLE);
		tellRealmAndKeepers(server, c, line);
		// Told once: on its land the realm's line reached them already (the bug sweep of G1: twice).
		if (landOf(p) != c) p.sendSystemMessage(line);
	}

	/** /astral keeper none|npc|me (ops, for testing): the Seat of the realm one stands in emptied, given its seed's NPC keeper, or the op's. */
	public static int keeperCommand(ServerPlayer p, String what) {
		AstralPlanets.Corpse c = landOf(p);
		if (c == null || !SacredMasters.hasSeat(c)) return fail(p, "Not on the land of a corpse realm with a Seat.");
		MinecraftServer server = p.server;
		Seat s = seat(server, c);
		switch (what) {
			case "none" -> {
				s.newTerm();
				dirty(server);
				return done(p, "The Seat of " + shownName(server, c) + " stands empty.");
			}
			case "npc" -> {
				s.newTerm();
				s.keeper = NPC;
				s.npc = SacredMasters.keeperFor(c);
				s.since = server.overworld().getGameTime();
				s.known.add(p.getUUID());
				dirty(server);
				return done(p, keeperWords(server, s) + ".");
			}
			case "me" -> {
				int held = seatOf(server, p.getUUID());
				if (held >= 0 && held != c.index()) {
					AstralPlanets.Corpse other = AstralPlanets.get().corpse(held);
					if (other != null) leaveSeat(server, other, p, false);
				}
				if (held != c.index()) seated(server, c, p);
				return done(p, "You hold the Seat of " + shownName(server, c) + ".");
			}
			case "summon" -> {
				// G2c: summoned in soul by this realm's NPC keeper now, as one strong coming in (the op's look at it).
				if (s.npc() == null || s.hall == null) return fail(p, "Only an NPC keeper with its hall built summons.");
				return SeatSummons.request(server, c, s, p, SeatSummons.Reason.STRONG) ? done(p, "Summoned once you're clear (not in creative).") : fail(p, "No summons can be (creative or spectator?).");
			}
			case "departed" -> {
				// G2c: the keepers who handed their Seats on, and where each one's journey to the Shore of Nirvana has got to.
				List<Departed> departed = CorpseUnrest.Data.get(server).departed;
				if (departed.isEmpty()) return done(p, "No departed keepers on their way.");
				long now = server.overworld().getGameTime();
				for (Departed d : departed) {
					int leg = SacredKeepers.leg(d, now);
					AstralPlanets.Corpse from = AstralPlanets.get() == null ? null : AstralPlanets.get().corpse(d.corpse());
					String where = leg >= SacredKeepers.LEGS.length ? "at the Shore of Nirvana's edge, waiting for room in its camp" : "crossing " + SacredKeepers.LEGS[leg];
					p.sendSystemMessage(Component.literal(d.keeper().name() + ", once of " + (from == null ? "a lost realm" : shownName(server, from)) + ": " + where + "."));
				}
				return 1;
			}
			default -> {
				SacredMasters.Archetype kind = null;
				for (SacredMasters.Archetype a : SacredMasters.Archetype.values()) if (a.getId().equals(what)) kind = a;
				if (kind == null) return fail(p, "none, npc, me, summon, departed, or an archetype (withered, two_faced, young, lightless, judge).");
				// An NPC keeper of that kind (the op's and the captures' look at each), its seed's id and name.
				SacredMasters.Keeper k = SacredMasters.keeperFor(c);
				s.newTerm();
				s.keeper = NPC;
				s.npc = new SacredMasters.Keeper(k.id(), k.name(), kind == SacredMasters.Archetype.YOUNG ? SacredMasters.YOUNG_RANK : SacredMasters.GP_RANK, kind);
				s.since = server.overworld().getGameTime();
				s.known.add(p.getUUID());
				dirty(server);
				return done(p, keeperWords(server, s) + ".");
			}
		}
	}

	/** The Seats changed: saved, and told to everyone at the next second. Package-private: MasterHall. */
	static void dirty(MinecraftServer server) {
		CorpseUnrest.Data.get(server).setDirty();
		changed = true;
	}

	// --- For the game tests ---

	/** The offer standing for {@code id} (a test's look), or null. */
	static Offer offerOf(UUID id) {
		return OFFERS.get(id);
	}

	/** A rite under way at corpse realm {@code index} (a test's look), or null. */
	static Rite riteAt(int index) {
		return RITES.get(index);
	}

	/** Forget the rites and offers (a test's clean-up). */
	static void forgetRites() {
		RITES.clear();
		OFFERS.clear();
	}

	private RealmSeat() {}
}
