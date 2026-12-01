package com.example.defyingtheheavens;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The NPC Sacred Masters (the Astral brief's Part G, §8.2; the vault's plan-G-sacred-masters, stage G1: their records and their rules).
 * <ul>
 *   <li><b>Who keeps what:</b> half the corpse realms with a sun (rounded) start kept, the half whose seeds hash lowest; none adrift. One
 *   kept realm in four (by seed) has a {@link Archetype#YOUNG Young Keeper} at Sacred Vessel Early; the rest keepers at Sacred Vessel Grand
 *   Perfection, each {@link Archetype#WITHERED the Withered}, {@link Archetype#TWO_FACED the Two-Faced}, {@link Archetype#LIGHTLESS the
 *   Lightless} or {@link Archetype#JUDGE the Judge}. Each has a name from NpcNames, by an id made from its realm's seed (G2's body in the
 *   hall gets that id, so the same name).</li>
 *   <li><b>Their presence</b> holds unrest down (RealmSeat#perDay: -3 a day while anyone's on the land).</li>
 *   <li><b>Exile orders</b> ({@link #killed}, {@link #droveUp}): one who kills {@link #KILLS} of the realm's people on its land, or drives
 *   its unrest up {@link #DROVE} through Four Axis fights, is barred for {@link #EXILE_DAYS} in-game days; the Judge, and the Two-Faced while
 *   its dangerous mind wakes ({@link #dangerous}), at {@link #KILLS_JUDGED} and {@link #DROVE_JUDGED}, for {@link #EXILE_DAYS_JUDGED}.</li>
 *   <li><b>Offers:</b> a Young Keeper or the Withered offers its Seat to the first worthy Sacred Vessel who comes in ({@link #offers},
 *   {@link #worthy}; RealmSeat#tick).</li>
 * </ul>
 * In G2, not here: their bodies in the halls, ×4 might at home, coming down for the risen Vestige, summons, the Withered's illusion, the
 * Lightless's dark nights. Never confused with SacredVesselItem (the elemental relics).
 */
public final class SacredMasters {
	/** The keepers' kinds (our own, after the book's: never its names nor its exact characters). */
	public enum Archetype {
		/** A radiant illusion over a withered, wounded keeper (seen through from Void Shattering on: G2); it offers its Seat. */
		WITHERED("withered"),
		/** Two faces and two minds taking turns ({@link #FACE_DAYS} in-game days each), one gracious, one dangerous. */
		TWO_FACED("two_faced"),
		/** Bored, tired, at Sacred Vessel Early, desperate for a successor: offers its Seat at once to a worthy Sacred Vessel. */
		YOUNG("young"),
		/** Once in a long while forbids light over its whole realm for a night (G2). */
		LIGHTLESS("lightless"),
		/** Stern, quick with exile orders. */
		JUDGE("judge");

		private final String id;

		Archetype(String id) {
			this.id = id;
		}

		public String getId() { return id; }

		public static Archetype byIndex(int i) {
			Archetype[] all = values();
			return all[Math.floorMod(i, all.length)];
		}
	}

	/** An NPC keeper: its id (its name's, and its body's in G2), name, rank (PlayerCultivation#rank) and kind. */
	public record Keeper(UUID id, String name, int rank, Archetype archetype) {
		CompoundTag save() {
			CompoundTag tag = new CompoundTag();
			tag.putUUID("Id", id);
			tag.putString("Name", name);
			tag.putInt("Rank", rank);
			tag.putInt("Archetype", archetype.ordinal());
			return tag;
		}

		static Keeper load(CompoundTag tag) {
			return new Keeper(tag.getUUID("Id"), tag.getString("Name"), tag.getInt("Rank"), Archetype.byIndex(tag.getInt("Archetype")));
		}
	}

	/** Ranks: most keepers at Sacred Vessel Grand Perfection, the young at its Early stage. */
	public static final int GP_RANK = PlayerCultivation.rank(Realm.SACRED_VESSEL, Stage.GRAND_PERFECTION),
			YOUNG_RANK = PlayerCultivation.rank(Realm.SACRED_VESSEL, Stage.EARLY);
	/** One kept realm in this many has a Young Keeper. */
	public static final int YOUNG_ONE_IN = 4;
	/** Exile triggers: the realm's people killed, its unrest driven up; the Judge's (and the dangerous mind's) lower. */
	public static final int KILLS = 6, KILLS_JUDGED = 3;
	public static final double DROVE = 10, DROVE_JUDGED = 5;
	/** An NPC keeper's exile lasts this many in-game days (the Judge's, and the dangerous mind's, longer). */
	public static final int EXILE_DAYS = 10, EXILE_DAYS_JUDGED = 30;
	/** The Two-Faced's minds take turns, this many in-game days each. */
	public static final int FACE_DAYS = 3;

	/** By catalog (its seed): the realms that start kept. */
	private static final Map<Long, java.util.Set<Integer>> STARTS_KEPT = java.util.Collections.synchronizedMap(new HashMap<>());

	/** Whether corpse realm {@code c} has a Seat at all: a realm with a sun and a land (nobody lives on those adrift). */
	public static boolean hasSeat(AstralPlanets.Corpse c) {
		return c != null && !c.adrift() && CorpseLand.hasLand(c.index());
	}

	/**
	 * Whether corpse realm {@code c} starts kept: of the realms with a Seat, the half (rounded) whose seeds hash lowest, so exactly half of
	 * them are kept however the catalog fell.
	 */
	public static boolean startsKept(AstralPlanets.Corpse c) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null || !hasSeat(c)) return false;
		return STARTS_KEPT.computeIfAbsent(planets.seed(), s -> {
			List<AstralPlanets.Corpse> sunlit = new ArrayList<>();
			for (AstralPlanets.Corpse k : planets.corpses()) if (hasSeat(k)) sunlit.add(k);
			sunlit.sort(Comparator.comparingLong(k -> mix(k.seed() ^ 0x5ACDL)));
			java.util.Set<Integer> kept = new java.util.HashSet<>();
			for (int i = 0; i < Math.round(sunlit.size() / 2.0); i++) kept.add(sunlit.get(i).index());
			return kept;
		}).contains(c.index());
	}

	/** Corpse realm {@code c}'s keeper as its seed makes it (whether or not the realm starts kept: the op's /astral keeper npc). */
	public static Keeper keeperFor(AstralPlanets.Corpse c) {
		RandomSource r = RandomSource.create(c.seed() ^ 0x5EA7L);
		boolean young = r.nextInt(YOUNG_ONE_IN) == 0;
		Archetype[] old = {Archetype.WITHERED, Archetype.TWO_FACED, Archetype.LIGHTLESS, Archetype.JUDGE};
		Archetype archetype = young ? Archetype.YOUNG : old[r.nextInt(old.length)];
		UUID id = new UUID(r.nextLong(), r.nextLong());
		return new Keeper(id, NpcNames.of(id), young ? YOUNG_RANK : GP_RANK, archetype);
	}

	/** A fresh Seat for corpse realm {@code c}, the first time it's asked about: its seed's keeper if it starts kept, else empty. */
	static RealmSeat.Seat start(AstralPlanets.Corpse c) {
		RealmSeat.Seat s = new RealmSeat.Seat();
		if (startsKept(c)) {
			s.keeper = RealmSeat.NPC;
			s.npc = keeperFor(c);
		}
		return s;
	}

	/** Whether {@code k} judges now as the Judge does: the Judge itself, or the Two-Faced while its dangerous mind wakes. */
	public static boolean judges(Keeper k, long worldDay) {
		return k.archetype() == Archetype.JUDGE || dangerous(k, worldDay);
	}

	/** Whether the Two-Faced {@code k}'s dangerous mind wakes at world day time {@code worldDay} (its minds take turns, {@link #FACE_DAYS} days each). */
	public static boolean dangerous(Keeper k, long worldDay) {
		if (k.archetype() != Archetype.TWO_FACED) return false;
		long turn = Math.floorDiv(worldDay, FACE_DAYS * PlanetDay.DAY) + (k.id().getLeastSignificantBits() & 1);
		return Math.floorMod(turn, 2) == 1;
	}

	/** Whether {@code k} offers its Seat to the first worthy Sacred Vessel: a Young Keeper, or the Withered (the wounded). */
	public static boolean offers(Keeper k) {
		return k.archetype() == Archetype.YOUNG || k.archetype() == Archetype.WITHERED;
	}

	/**
	 * Whether {@code p} is worthy of {@code s}'s keeper's offer: a Sacred Vessel (RealmSeat#mayHold) who holds no Seat, isn't barred, and
	 * hasn't killed any of the realm's people.
	 */
	static boolean worthy(MinecraftServer server, RealmSeat.Seat s, ServerPlayer p) {
		return RealmSeat.mayHold(p) && RealmSeat.seatOf(server, p.getUUID()) < 0 && !s.exiled(p.getUUID(), server.overworld().getGameTime())
				&& s.killed.getOrDefault(p.getUUID(), 0) == 0;
	}

	/** {@code killer} killed one of corpse realm {@code c}'s people on its land: counted, and under an NPC keeper, barred at the count. */
	static void killed(MinecraftServer server, AstralPlanets.Corpse c, ServerPlayer killer) {
		RealmSeat.Seat s = RealmSeat.seat(server, c);
		int count = s.killed.merge(killer.getUUID(), 1, Integer::sum);
		CorpseUnrest.Data.get(server).setDirty();
		if (s.keeper != RealmSeat.NPC || s.npc == null) return;
		boolean judged = judges(s.npc, PlanetDay.worldDay(server));
		if (count >= (judged ? KILLS_JUDGED : KILLS)) exileByNpc(server, c, s, killer.getUUID(), judged);
	}

	/**
	 * {@code who} drove corpse realm {@code c}'s unrest up {@code amount} by a Four Axis fight they struck in (CorpseUnrest#fought; never one
	 * against the corpse's own Vestiges): counted, and under an NPC keeper, barred at the count.
	 */
	static void droveUp(MinecraftServer server, AstralPlanets.Corpse c, ServerPlayer who, double amount) {
		RealmSeat.Seat s = RealmSeat.seat(server, c);
		double total = s.drove.merge(who.getUUID(), amount, Double::sum);
		CorpseUnrest.Data.get(server).setDirty();
		if (s.keeper != RealmSeat.NPC || s.npc == null) return;
		boolean judged = judges(s.npc, PlanetDay.worldDay(server));
		double line = judged ? DROVE_JUDGED : DROVE;
		if (total >= line) exileByNpc(server, c, s, who.getUUID(), judged);
		// Half way to its line: summoned to hear a warning, once a term (G2c: SeatSummons).
		else if (total >= line / 2 && s.warned.add(who.getUUID())) SeatSummons.request(server, c, s, who, SeatSummons.Reason.WARNING);
	}

	/**
	 * {@code who} struck {@code s}'s NPC keeper and the fight is over with the keeper alive (SacredKeepers: they fled, or fell): barred as
	 * for killing its people ({@link #EXILE_DAYS}, or {@link #EXILE_DAYS_JUDGED} judged).
	 */
	static void barForStriking(MinecraftServer server, AstralPlanets.Corpse c, RealmSeat.Seat s, UUID who) {
		if (s.keeper != RealmSeat.NPC || s.npc == null) return;
		exileByNpc(server, c, s, who, judges(s.npc, PlanetDay.worldDay(server)));
	}

	/** {@code s}'s NPC keeper bars {@code who} ({@link #EXILE_DAYS} days, or {@link #EXILE_DAYS_JUDGED} judged), unless it already has. */
	private static void exileByNpc(MinecraftServer server, AstralPlanets.Corpse c, RealmSeat.Seat s, UUID who, boolean judged) {
		long now = server.overworld().getGameTime();
		if (s.exiled(who, now)) return;
		int days = judged ? EXILE_DAYS_JUDGED : EXILE_DAYS;
		RealmSeat.exile(server, c, who, now + days * PlanetDay.DAY, days);
	}

	/** A seed's bits stirred (SplitMix64's finaliser), so neighbouring seeds hash apart. */
	private static long mix(long z) {
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	private SacredMasters() {}
}
