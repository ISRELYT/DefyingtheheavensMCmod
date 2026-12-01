package com.example.defyingtheheavens;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Where each player has been in the Astral Realm, and where they're heading (the user's ask, 2026-11-23, the Astral brief's Part B):
 * <ul>
 *   <li><b>Systems reached:</b> coming within {@link #REACH} of a star (in space) reaches its system, and its name is told once in the
 *   action bar ("The Hanyue system · 4 planets"), again only after leaving it (past {@link #REACH} and a quarter).</li>
 *   <li><b>Planets landed on:</b> setting foot on a planet's land.</li>
 *   <li>Both are saved ({@link Data}) and sent to the player ({@link #VISITS}): Star Sight's tick (client StarSight).</li>
 *   <li><b>The course</b> each player has set with the course key (client StarSight, {@link #COURSE}): a star or a planet, kept while they
 *   are on, for /astral where.</li>
 * </ul>
 */
public final class AstralVisits {
	/** S2C: the stars whose systems the player has reached, then the planets they have landed on (each a count and the indices). */
	public static final ResourceLocation VISITS = DefyingTheHeavens.id("astral_visits");
	/** C2S: the course the player has set: its kind ({@link #NONE}, {@link #STAR}, {@link #PLANET}, {@link #CORPSE}) and index. */
	public static final ResourceLocation COURSE = DefyingTheHeavens.id("astral_course");
	/** What a course or Star Sight is on: nothing, a star, a planet, a corpse realm (Part F). */
	public static final int NONE = 0, STAR = 1, PLANET = 2, CORPSE = 3;
	/** Within this of a star (blocks), one is in its system. */
	public static final double REACH = 5000;

	private static final Map<UUID, int[]> COURSES = new HashMap<>();
	/** The system each player is inside now (told its name on arriving), by its star's index. */
	private static final Map<UUID, Integer> INSIDE = new HashMap<>();

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(AstralVisits::tick);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> send(handler.getPlayer()));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			COURSES.remove(handler.getPlayer().getUUID());
			INSIDE.remove(handler.getPlayer().getUUID());
		});
		ServerPlayNetworking.registerGlobalReceiver(COURSE, (server, player, handler, buf, sender) -> {
			int kind = buf.readByte(), index = buf.readVarInt();
			server.execute(() -> {
				if (kind == STAR || kind == PLANET || kind == CORPSE) COURSES.put(player.getUUID(), new int[] {kind, index});
				else COURSES.remove(player.getUUID());
			});
		});
	}

	/** The course {@code player} has set ({kind, index}), or null. */
	public static int[] course(ServerPlayer player) {
		return COURSES.get(player.getUUID());
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % 10 != 0) return;
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return;
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			ResourceKey<Level> dimension = p.level().dimension();
			if (ModDimensions.isSpace(dimension)) {
				Vec3 eye = p.getEyePosition();
				AstralPlanets.Star star = planets.nearestStar(eye);
				double distance = star.pos().distanceTo(eye);
				Integer inside = INSIDE.get(p.getUUID());
				if (distance < REACH) {
					if (inside == null || inside != star.index()) {
						INSIDE.put(p.getUUID(), star.index());
						p.displayClientMessage(Component.translatable(ModLang.ASTRAL_SYSTEM, star.name(), planetsOf(planets, star.index())), true);
						if (Data.get(server).reach(p.getUUID(), star.index())) send(p);
					}
				} else if (inside != null && (inside != star.index() || distance > REACH * 1.25)) {
					INSIDE.remove(p.getUUID());
				}
			} else {
				INSIDE.remove(p.getUUID());
				if (ModDimensions.isPlanetSurface(dimension)) {
					AstralPlanets.Planet planet = planets.planetAt(p.getX(), p.getZ());
					if (planet != null && Data.get(server).land(p.getUUID(), planet.index())) send(p);
				}
			}
		}
	}

	/** How many planets (not moons) circle star {@code system}: the Overworld counted in its own. */
	public static int planetsOf(AstralPlanets planets, int system) {
		int count = system == 0 ? 1 : 0;
		for (AstralPlanets.Planet planet : planets.planets()) if (planet.system() == system && planet.parent() < 0) count++;
		return count;
	}

	/** Sends {@code player} where they have been. */
	public static void send(ServerPlayer player) {
		Data data = Data.get(player.server);
		FriendlyByteBuf buf = PacketByteBufs.create();
		write(buf, data.stars.get(player.getUUID()));
		write(buf, data.planets.get(player.getUUID()));
		ServerPlayNetworking.send(player, VISITS, buf);
	}

	private static void write(FriendlyByteBuf buf, BitSet set) {
		if (set == null) {
			buf.writeVarInt(0);
			return;
		}
		buf.writeVarInt(set.cardinality());
		for (int i = set.nextSetBit(0); i >= 0; i = set.nextSetBit(i + 1)) buf.writeVarInt(i);
	}

	/** Every player's systems reached and planets landed on. Saved. */
	public static final class Data extends SavedData {
		private static final String NAME = DefyingTheHeavens.MOD_ID + "_astral_visits";
		/** The systems reached, the planets landed on, and (Part F) the corpse realms entered. */
		final Map<UUID, BitSet> stars = new HashMap<>(), planets = new HashMap<>(), corpses = new HashMap<>();

		public static Data get(MinecraftServer server) {
			return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
		}

		/** Marks {@code star}'s system reached by {@code player}: true if it is the first time. */
		public boolean reach(UUID player, int star) {
			return mark(stars, player, star);
		}

		/** Marks {@code planet} landed on by {@code player}: true if it is the first time. */
		public boolean land(UUID player, int planet) {
			return planet >= 0 && mark(planets, player, planet);
		}

		/** Marks corpse realm {@code corpse} entered by {@code player}: true if it is the first time. */
		public boolean enterCorpse(UUID player, int corpse) {
			return corpse >= 0 && mark(corpses, player, corpse);
		}

		public boolean reached(UUID player, int star) {
			BitSet set = stars.get(player);
			return set != null && set.get(star);
		}

		public boolean landed(UUID player, int planet) {
			BitSet set = planets.get(player);
			return set != null && planet >= 0 && set.get(planet);
		}

		private boolean mark(Map<UUID, BitSet> map, UUID player, int index) {
			BitSet set = map.computeIfAbsent(player, p -> new BitSet());
			if (set.get(index)) return false;
			set.set(index);
			setDirty();
			return true;
		}

		@Override
		public CompoundTag save(CompoundTag tag) {
			ListTag list = new ListTag();
			java.util.Set<UUID> players = new java.util.HashSet<>(stars.keySet());
			players.addAll(planets.keySet());
			players.addAll(corpses.keySet());
			for (UUID player : players) {
				CompoundTag entry = new CompoundTag();
				entry.putUUID("Player", player);
				if (stars.containsKey(player)) entry.putLongArray("Stars", stars.get(player).toLongArray());
				if (planets.containsKey(player)) entry.putLongArray("Planets", planets.get(player).toLongArray());
				if (corpses.containsKey(player)) entry.putLongArray("Corpses", corpses.get(player).toLongArray());
				list.add(entry);
			}
			tag.put("Visits", list);
			return tag;
		}

		public static Data load(CompoundTag tag) {
			Data data = new Data();
			for (Tag t : tag.getList("Visits", Tag.TAG_COMPOUND)) {
				CompoundTag entry = (CompoundTag) t;
				if (!entry.hasUUID("Player")) continue;
				UUID player = entry.getUUID("Player");
				if (entry.contains("Stars")) data.stars.put(player, BitSet.valueOf(entry.getLongArray("Stars")));
				if (entry.contains("Planets")) data.planets.put(player, BitSet.valueOf(entry.getLongArray("Planets")));
				if (entry.contains("Corpses")) data.corpses.put(player, BitSet.valueOf(entry.getLongArray("Corpses")));
			}
			return data;
		}
	}

	private AstralVisits() {}
}
