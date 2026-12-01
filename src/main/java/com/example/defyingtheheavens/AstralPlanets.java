package com.example.defyingtheheavens;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The Astral Realm's planets and stars, the same for everyone who knows its seed (the server sends it on joining: ModPackets
 * ASTRAL_SEED; it is the world's seed hashed, so it gives away nothing else of the world).
 * <p>
 * Space ({@link ModDimensions#ASTRAL_VOID}) holds star systems: a star and its planets, some with moons and rings. The Overworld
 * is a planet of the home system in space's middle, with a few others round the same star; the other systems lie all round it, through
 * a ball (the user's pick, 2026-11-24: "I want them to be all around you"), on a scattered grid in three dimensions, until there are
 * {@link #PLANETS} planets in all. Planets in space are spheres drawn by the client (they aren't blocks); flying into one sets the flier
 * down on its land.
 * <p>
 * Every planet but the Overworld has its land in {@link ModDimensions#ASTRAL_SURFACES}: a square {@link #CELL} blocks across of a
 * {@link #GRID} by {@link #GRID} grid, the land itself out to {@link #LAND_RADIUS} from the square's middle (PlanetTerrain makes
 * it, by the planet's {@link Kind} and its own numbers). Each has its own qi density, never near the Upper Realm's.
 */
public final class AstralPlanets {
	/** Planets with land of their own: one to each square of the surfaces' grid. */
	public static final int GRID = 60, PLANETS = GRID * GRID;
	/**
	 * Each planet's square of the surfaces, and how far out from its middle its land goes before it ends at the edge of the void:
	 * {@link #LAND_RADIUS} east and west (once round its equator), {@link #LAND_POLE} north and south (pole to pole), so the land
	 * is the planet's map, as true to its shape near the equator as a map can be (PlanetTerrain#lonLat).
	 */
	public static final int CELL = 1_000_000, LAND_RADIUS = 480_000, LAND_POLE = LAND_RADIUS / 2;
	/** About how far apart neighbouring star systems lie in space (half of them nearer than some 14,700 blocks: {@link #BALL_STEP}). */
	public static final double SYSTEM_SPACING = 16_000;
	/**
	 * Space is a ball round the home system: its middle {@link #SPACE_CENTRE} (Taiyang, home's star), its bound {@link #SPACE_RADIUS}
	 * out, past every planet's air with room to spare, where a flier is turned back (AstralRealm#tickSpace). The void dimension itself is
	 * a sliver (ModDimensions#ASTRAL_VOID, 16 blocks: nothing is ever built in it, and a tall one would cost every client a column of
	 * empty sections to every chunk); the ball hangs far above it, its lowest point at some 30,000 (vanilla's void starts 64 blocks
	 * under the sliver; heights checked against vanilla 1.20.1, 2026-11-24: entities are tracked and saved by their column whatever their
	 * height, and the server clamps heights only at 20,000,000), and above all of the old flat layout's space ({@link #OLD_CEILING}).
	 */
	public static final double SPACE_Y = 170_000, SPACE_RADIUS = 140_000;
	/**
	 * The ball's grid: some {@link #SYSTEM_SPACING} between neighbours in three dimensions, as the old flat grid's (each system has more
	 * neighbours round it in a ball, so the same grid would bring them nearer: measured 2026-11-24, a median of 12,800 on a 16,000 grid
	 * against the flat one's 14,700).
	 */
	public static final double BALL_STEP = 18_400;
	/** How far a system's planets stray from its plane. */
	public static final double PLANET_TILT = 260;
	/**
	 * The old flat layout (to 2026-11-24): the systems across a grid {@link #SYSTEM_SPACING} apart round home, all within
	 * {@link #OLD_HEIGHT} of {@link #OLD_SPACE_Y}, between a floor at {@link #OLD_FLOOR} and a ceiling at {@link #OLD_CEILING}. Every
	 * system is still made there first (the same stars and planets, in the same order, from the same squares of that grid: their land,
	 * kept by their index, is the same too), then moved whole into the ball ({@link #ball}). Things left in space under it are known by
	 * where they hang ({@link #inOldLayout}) and moved with their systems ({@link #fromOldLayout}).
	 */
	public static final double OLD_SPACE_Y = 12_000, OLD_HEIGHT = 9_600, OLD_FLOOR = 300, OLD_CEILING = 24_000;
	/**
	 * Qi density never passes three times the lower realms' (the user's cap, 2026-10-18: at six, a rich planet outdid everything
	 * short of the Upper Realm's ten, {@link PlayerCultivation#UPPER_REALM_QI_MULTIPLIER}).
	 */
	public static final double MAX_QI = 3.0;
	/** Where the Overworld hangs in space, and how large. */
	public static final Vec3 OVERWORLD_POS = new Vec3(0, SPACE_Y, 0);
	public static final float OVERWORLD_RADIUS = 360;
	/** The home system's star, Taiyang, where it has always been beside the Overworld: space's middle. */
	public static final Vec3 SPACE_CENTRE = new Vec3(-2600, SPACE_Y + 260, 1500);
	/** How far home was moved up into the ball (the rest of the home system with it, unturned). */
	private static final Vec3 HOME_RAISED = new Vec3(0, SPACE_Y - OLD_SPACE_Y, 0);

	/**
	 * What a planet is like: its land's blocks and biomes (PlanetTerrain), its look from space (the client's PlanetPainter), its usual
	 * qi. Several kinds, and every planet's own numbers within its kind, keep most planets unlike each other; a few verdant ones come
	 * out much like the Overworld.
	 */
	public enum Kind {
		VERDANT("verdant", 0.8, 1.6),
		TEMPERATE("temperate", 0.8, 1.8),
		OCEAN("ocean", 0.9, 2.0),
		DESERT("desert", 0.4, 1.1),
		MESA("mesa", 0.5, 1.2),
		FROZEN("frozen", 0.5, 1.4),
		JUNGLE("jungle", 1.2, 2.6),
		MUSHROOM("mushroom", 1.0, 2.4),
		VOLCANIC("volcanic", 0.7, 1.8),
		ASHEN("ashen", 0.3, 0.9),
		CRYSTAL("crystal", 1.8, 3.0),
		SWAMP("swamp", 0.9, 1.9),
		BARREN("barren", 0.2, 0.6),
		BLOSSOM("blossom", 1.6, 2.8),
		SAVANNA("savanna", 0.7, 1.5),
		TAIGA("taiga", 0.7, 1.6);

		private final String id;
		private final double qiLow, qiHigh;

		Kind(String id, double qiLow, double qiHigh) {
			this.id = id;
			this.qiLow = qiLow;
			this.qiHigh = qiHigh;
		}

		public String getId() { return id; }

		public static Kind byIndex(int i) {
			Kind[] all = values();
			return i >= 0 && i < all.length ? all[i] : VERDANT;
		}
	}

	/** A star: where it burns, how large, its colour (0xRRGGBB), and its name. */
	public record Star(int index, Vec3 pos, float radius, int colour, String name) {}

	/**
	 * What part of a fallen True Immortal's body a corpse realm is (the Astral brief's Part F, §7.3): its land's big shapes and its body
	 * in space come from it. No skull (the brief: not unless the user says so).
	 */
	public enum CorpseKind {
		/** Three joint-lands in a row on knuckle ridges, one with the ring lake a ring wore for ages. */
		FINGER("finger"),
		/** A long land with a great knob at each end, the marrow channel a long rift valley with a river. */
		THIGH("thigh"),
		/** A palm basin with five ridges spreading from it, its creases running as rivers. */
		HAND("hand"),
		/** Curved ridge-lands arching round a sunken hollow sea. */
		RIBS("ribs"),
		/** A chain of vertebra plateaus with the spinal channel through them. */
		SPINE("spine"),
		/** A beast's horn, claw or tusk: a long curving land rising to a point. */
		HORN("horn"),
		/** A fan of bone spars, the membranes between them turned to plains. */
		WING("wing");

		private final String id;

		CorpseKind(String id) {
			this.id = id;
		}

		public String getId() { return id; }

		public static CorpseKind byIndex(int i) {
			CorpseKind[] all = values();
			return i >= 0 && i < all.length ? all[i] : FINGER;
		}
	}

	/**
	 * A Decaying Corpse Realm (Part F): a fragment of a True Immortal's corpse, fallen in the old war between Heaven and the demons (the
	 * user's pick, 2026-11-28), drifted down into the Astral Realm and become a small flat world under a shield. Its place among them
	 * ({@code index}), the system in whose outer reaches it hangs ({@code system}; -1 adrift in the dark between systems, with no sun),
	 * its {@code kind}, where it hangs in space, the way its length lies ({@code axis}, a unit) and where its land faced at the start of
	 * the first day ({@code face}, a unit square to it: it turns about its length once a day, so its land has day and night under its
	 * star), its length in space and its land's ({@code landLength}, blocks), its name, its law (one word), how wet, warm and decayed it
	 * is (0 to 1), the True Immortal it was ({@code immortal}), its unrest when it came to be, and its own seed.
	 */
	public record Corpse(int index, int system, CorpseKind kind, Vec3 pos, Vec3 axis, Vec3 face, float length, int landLength, String name,
						 String law, float wet, float warm, float decay, String immortal, int unrest, long seed) {
		public boolean adrift() { return system < 0; }

		/**
		 * Its shield in space (the brief §7.4: a glassy dome over its land, unseen under it; CorpseDraw): a capsule round its length, reaching
		 * this far from its middle along it (and no farther any way: the catalog spaces the corpses by it)...
		 */
		public double shield() { return length * CorpseShape.SHIELD_ALONG; }

		/**
		 * ...its radius round its length (its body's own spread and a little room: CorpseShape#across), never past {@link #shield()}. Round
		 * 1's review of Part F: a ball of the length's size round a thin body read as a specimen in a glass bubble, most of it empty...
		 */
		public double shieldAcross() { return CorpseShape.across(this) * length; }

		/** ...and the half-length of the straight stretch its radius runs along (its ends rounded past it). */
		public double shieldStraight() { return Math.max(0, shield() - shieldAcross()); }

		/** How far out from its middle its shield lies the way {@code dir} goes (a unit). */
		public double shieldTowards(Vec3 dir) {
			double along = Math.abs(dir.dot(axis)), out = Math.sqrt(Math.max(0, 1 - along * along)), r = shieldAcross(), h = shieldStraight();
			if (out > 1e-9 && r / out * along <= h) return r / out; // through its straight stretch
			return along * h + Math.sqrt(Math.max(0, r * r - h * h * out * out)); // through a rounded end
		}

		/** Whether {@code at} lies inside its shield, grown {@code margin} all round. */
		public boolean inShield(Vec3 at, double margin) {
			Vec3 rel = at.subtract(pos);
			double along = rel.dot(axis), out2 = Math.max(0, rel.lengthSqr() - along * along), r = shieldAcross() + margin;
			double past = Math.max(0, Math.abs(along) - shieldStraight());
			return past * past + out2 < r * r;
		}
	}

	/** About one corpse realm to this many star systems (the brief's 28: some 20 in all), and this many adrift. */
	public static final int SYSTEMS_PER_CORPSE = 28, CORPSES_ADRIFT = 3;
	/**
	 * The corpse realms in systems, all told, once the second wave has come (the user's ask, 2026-12-01: "like 100 at least"; the first
	 * wave's some 20 were few beside the planets). The second wave comes after the first and the drifting ones, on its own stream, so every
	 * corpse realm a world already has keeps its place and its number (its land, its Seat): first one to each far system without one, then
	 * (those spent, some 64 in all) a second in a system, farther out than its first.
	 */
	public static final int CORPSES_IN_SYSTEMS = 100;
	/** No corpse realm's system within this of home's star: the nearest a few systems out, found by one who goes looking. */
	public static final double CORPSE_HOME_CLEAR = 30_000;
	/**
	 * Every other star at least this many of its radii from a corpse realm in a system (#underItsOwnSun). Part F, round 3's takes: a hand
	 * hung some six of a neighbour's radii from that star, nearer it than its own, and from its land by night that star showed at its true
	 * size, a sun larger than its own by day. From 16 radii the sky draws a star some two and a half degrees across at most (its true seven,
	 * eased toward a speck: the client's StarDraw#sizeShare), its own sun twelve.
	 */
	public static final double CORPSE_FOREIGN_STARS = 16;
	/** The laws a corpse realm's titles would hold (the brief §7.3: one word each). */
	private static final String[] LAWS = {"Heaven", "Dusk", "Frost", "Iron", "Ember", "Tide", "Thunder", "Bloom", "Ash", "Stone", "Gale",
			"Shadow", "Jade", "Bone", "Moon", "Silence", "Root", "Blood", "Mist", "Sorrow"};

	/**
	 * A planet: its place among them ({@code index}; -1 is the Overworld), its star system, the planet it circles if it is a moon
	 * (-1 if not), its kind, where it hangs in space and how large, its qi density, its own seed (the land and the look come from
	 * it), whether it wears rings, and its name.
	 */
	public record Planet(int index, int system, int parent, Kind kind, Vec3 pos, float radius, double qi, long seed, boolean rings,
						 String name) {
		public boolean isOverworld() { return index < 0; }

		/** How far out from its middle a flier is taken down to its land (its atmosphere's edge). */
		public double atmosphere() { return radius * 1.12; }

		/** The middle of its square of land in the surfaces (meaningless for the Overworld). */
		public int landX() { return cellCentre(index % GRID); }

		public int landZ() { return cellCentre(index / GRID); }
	}

	private final long seed;
	private final List<Star> stars;
	private final List<Planet> planets;
	private final Planet overworld;
	/** The corpse realms (Part F), made after everything else from a random stream of their own: no star or planet moves for them. */
	private final List<Corpse> corpses;
	/** Each star's place in the old flat layout ({@link #OLD_SPACE_Y}; settling never moves a star), and each system's plane's up ({@link #ball}). */
	private final Vec3[] oldStars, tilts;
	/** The old flat layout's stars and planets as they were made, home lowered to where it hung, before the old layout settled them ({@link #oldPlanets}). */
	private final List<Star> flatStars;
	private final List<Planet> flatPlanets;
	/** Each planet's place in the old flat layout, as it settled them: worked out the first time it's asked for ({@link #oldPlanets}). */
	private volatile Vec3[] oldPlanets;

	private AstralPlanets(long seed) {
		this.seed = seed;
		List<Star> stars = new ArrayList<>();
		List<Planet> planets = new ArrayList<>();
		RandomSource random = RandomSource.create(seed);

		// The home system: the Overworld, its star, and a few others round it, in space's middle.
		Star home = new Star(0, SPACE_CENTRE, 900, 0xFFF1C8, "Taiyang");
		stars.add(home);
		overworld = new Planet(-1, 0, -1, Kind.VERDANT, OVERWORLD_POS, OVERWORLD_RADIUS, 1.0, seed ^ 0x6F766572L, false, "The Overworld");
		int siblings = 3 + random.nextInt(3);
		for (int i = 0; i < siblings && planets.size() < PLANETS; i++) {
			// Out past the star's heat as every system's planets are (its radius 1.8 times, and more), and clear of the Overworld.
			double orbit = home.radius() * 1.8 + 900 + i * 1700 + random.nextDouble() * 900;
			addPlanet(planets, home, orbit, random);
		}

		// The other systems, made as they always were: out from home on the old flat grid's squares, nearest first (so the same stars
		// and planets, in the same order). Each is then moved whole into the ball, nearest home first still (ball).
		List<int[]> cells = new ArrayList<>();
		int reach = 40;
		for (int gx = -reach; gx <= reach; gx++) for (int gz = -reach; gz <= reach; gz++) if (gx != 0 || gz != 0) cells.add(new int[]{gx, gz});
		cells.sort((a, b) -> Integer.compare(a[0] * a[0] + a[1] * a[1], b[0] * b[0] + b[1] * b[1]));
		for (int[] cell : cells) {
			if (planets.size() >= PLANETS) break;
			RandomSource here = RandomSource.create(seed ^ (cell[0] * 341873128712L + cell[1] * 132897987541L));
			if (here.nextFloat() < 0.18f) continue; // some reaches of space are empty
			Vec3 centre = new Vec3((cell[0] + (here.nextDouble() - 0.5) * 0.6) * SYSTEM_SPACING, OLD_SPACE_Y + (here.nextDouble() * 2 - 1) * OLD_HEIGHT,
					(cell[1] + (here.nextDouble() - 0.5) * 0.6) * SYSTEM_SPACING);
			Star star = new Star(stars.size(), centre, 600 + here.nextFloat() * 1500, starColour(here), name(here) );
			stars.add(star);
			int count = 2 + here.nextInt(6);
			for (int i = 0; i < count && planets.size() < PLANETS; i++) {
				double orbit = star.radius() * 1.8 + 900 + i * (1200 + here.nextDouble() * 1400);
				addPlanet(planets, star, orbit, here);
			}
		}
		// The old flat layout as it was made, home lowered to where it hung: for what was left there (fromOldLayout) and the dead sun's
		// fall (LegendSites#deadStar), its planets settled as the old code settled them only when first asked for (oldPlanets: the
		// client never needs them, and settling costs some 40 ms).
		List<Star> flatStars = new ArrayList<>(stars);
		List<Planet> flat = new ArrayList<>(planets);
		flatStars.set(0, new Star(0, home.pos().subtract(HOME_RAISED), home.radius(), home.colour(), home.name()));
		for (int i = 0; i < flat.size(); i++) if (flat.get(i).system() == 0) flat.set(i, moved(flat.get(i), flat.get(i).pos().subtract(HOME_RAISED)));
		this.flatStars = Collections.unmodifiableList(flatStars);
		this.flatPlanets = Collections.unmodifiableList(flat);
		oldStars = new Vec3[stars.size()];
		for (Star star : flatStars) oldStars[star.index()] = star.pos();
		// The home system stays as it was (the brief: "the Taiyang system stays as it is"): its planets exactly where the old layout settled
		// them by Taiyang, raised with it. They come first in the list, so settling them needs only them and the old stars (settle: a
		// planet moves off the stars, the Overworld and the planets before it), and the ball keeps every other star's heat off them (ball).
		int homeCount = 0;
		while (homeCount < flat.size() && flat.get(homeCount).system() == 0) homeCount++;
		List<Planet> homeFlat = new ArrayList<>(flat.subList(0, homeCount));
		settle(flatStars, homeFlat, OVERWORLD_POS.subtract(HOME_RAISED), true, OLD_PASSES);
		for (Planet planet : homeFlat) planets.set(planet.index(), moved(planet, planet.pos().add(HOME_RAISED)));
		tilts = new Vec3[stars.size()];
		ball(stars, planets, seed);
		settle(stars, planets, OVERWORLD_POS, false, PASSES);
		this.stars = Collections.unmodifiableList(stars);
		this.planets = Collections.unmodifiableList(planets);
		this.corpses = Collections.unmodifiableList(makeCorpses(seed));
	}

	/**
	 * The corpse realms (the brief §7.2), from their own random stream (the astral seed and a salt of their own), after every star and
	 * planet is settled, so worlds already played keep every planet as it was. About one for every {@link #SYSTEMS_PER_CORPSE}
	 * systems, never home's nor any within {@link #CORPSE_HOME_CLEAR} of it, each in its system's outer reaches past its last planet, in
	 * its plane, clear of every body's air and every star's heat, under its own sun alone (#underItsOwnSun); and {@link #CORPSES_ADRIFT}
	 * in the dark between systems, as far from every star as the ball allows.
	 */
	private List<Corpse> makeCorpses(long seed) {
		RandomSource random = RandomSource.create(seed ^ 0xC0B5E5A1F17EL);
		List<Corpse> made = new ArrayList<>();
		List<Star> candidates = new ArrayList<>();
		for (Star star : stars) if (star.index() > 0 && star.pos().distanceTo(SPACE_CENTRE) > CORPSE_HOME_CLEAR) candidates.add(star);
		// A fixed shuffle of the far systems (Fisher-Yates on the corpses' own stream).
		for (int i = candidates.size() - 1; i > 0; i--) Collections.swap(candidates, i, random.nextInt(i + 1));
		int wanted = Math.max(1, Math.round((stars.size() - 1) / (float) SYSTEMS_PER_CORPSE));
		double[] reach = new double[stars.size()];
		for (Planet p : planets) reach[p.system()] = Math.max(reach[p.system()], p.pos().distanceTo(stars.get(p.system()).pos()) + p.atmosphere());
		for (Star star : candidates) {
			if (made.size() >= wanted) break;
			Vec3 tilt = tilt(star.index());
			float length = 600 + random.nextFloat() * 1200;
			double orbit = Math.max(reach[star.index()], star.radius() * AstralRealm.STAR_HEAT) + length + 1_500 + random.nextDouble() * 2_500;
			Vec3 at = null;
			for (int tries = 0; tries < 16 && at == null; tries++) {
				double angle = random.nextDouble() * Math.PI * 2;
				Vec3 spot = star.pos().add(turnUpTo(tilt, new Vec3(Math.cos(angle) * orbit, 0, Math.sin(angle) * orbit)));
				if (corpseClear(spot, length, made) && underItsOwnSun(spot, star)) at = spot;
			}
			if (at != null) made.add(corpse(made.size(), star.index(), at, length, tilt, star.pos(), random));
		}
		// Adrift: of some candidates inside the ball, the ones farthest from every star (and from each other).
		for (int n = 0; n < CORPSES_ADRIFT; n++) {
			Vec3 best = null;
			double bestRoom = -1;
			float length = 600 + random.nextFloat() * 1200;
			for (int c = 0; c < 240; c++) {
				Vec3 spot = SPACE_CENTRE.add(randomDirection(random).scale(Math.cbrt(random.nextDouble()) * (SPACE_RADIUS - 12_000)));
				if (!corpseClear(spot, length, made)) continue;
				double room = Double.MAX_VALUE;
				for (Star star : stars) room = Math.min(room, star.pos().distanceTo(spot));
				for (Corpse other : made) room = Math.min(room, other.pos().distanceTo(spot) * 1.5);
				if (room > bestRoom) {
					bestRoom = room;
					best = spot;
				}
			}
			if (best != null) made.add(corpse(made.size(), -1, best, length, randomDirection(random), null, random));
		}
		// The second wave (2026-12-01): more systems' outer reaches, up to CORPSES_IN_SYSTEMS in systems all told, on a stream of its own
		// (the first wave and the drifting ones above as they always were), one to a system, numbered on from the last.
		RandomSource more = RandomSource.create(seed ^ 0x5EC0DD3AL);
		java.util.Set<Integer> taken = new java.util.HashSet<>();
		for (Corpse c : made) if (c.system() >= 0) taken.add(c.system());
		List<Star> rest = new ArrayList<>();
		for (Star star : candidates) if (!taken.contains(star.index())) rest.add(star);
		for (int i = rest.size() - 1; i > 0; i--) Collections.swap(rest, i, more.nextInt(i + 1));
		int inSystems = 0;
		for (Corpse c : made) if (c.system() >= 0) inSystems++;
		// First a system with none; then, the far systems spent (some 64 hold one), a second in a system, on a wider orbit than its first.
		for (int pass = 0; pass < 2 && inSystems < CORPSES_IN_SYSTEMS; pass++) {
			List<Star> these = pass == 0 ? rest : new ArrayList<>(candidates);
			if (pass == 1) for (int i = these.size() - 1; i > 0; i--) Collections.swap(these, i, more.nextInt(i + 1));
			for (Star star : these) {
				if (inSystems >= CORPSES_IN_SYSTEMS) break;
				Vec3 tilt = tilt(star.index());
				float length = 600 + more.nextFloat() * 1200;
				double orbit = Math.max(reach[star.index()], star.radius() * AstralRealm.STAR_HEAT) + length + 1_500 + more.nextDouble() * 2_500
						+ pass * (2_500 + more.nextDouble() * 3_000);
				Vec3 at = null;
				for (int tries = 0; tries < 24 && at == null; tries++) {
					double angle = more.nextDouble() * Math.PI * 2;
					Vec3 spot = star.pos().add(turnUpTo(tilt, new Vec3(Math.cos(angle) * orbit, 0, Math.sin(angle) * orbit)));
					if (corpseClear(spot, length, made) && underItsOwnSun(spot, star)) at = spot;
				}
				if (at != null) {
					made.add(corpse(made.size(), star.index(), at, length, tilt, star.pos(), more));
					inSystems++;
				}
			}
		}
		return made;
	}

	/**
	 * A corpse realm at {@code at}, {@code length} along in space, in system {@code system} (its plane's up {@code plane}; its star at
	 * {@code star}, null adrift). Its length lies across the way to its star (so turning about it sweeps its land through day and night).
	 */
	private Corpse corpse(int index, int system, Vec3 at, float length, Vec3 plane, Vec3 star, RandomSource random) {
		CorpseKind kind = CorpseKind.byIndex(random.nextInt(CorpseKind.values().length));
		Vec3 toStar = star == null ? randomDirection(random) : star.subtract(at).normalize();
		// Its length square to the way to its star, turned at random about that way (in its system's plane, or across it).
		Vec3 across = plane.cross(toStar);
		if (across.lengthSqr() < 1e-9) across = new Vec3(1, 0, 0).cross(toStar);
		across = across.normalize();
		Vec3 other = toStar.cross(across).normalize();
		double turn = random.nextDouble() * Math.PI;
		Vec3 axis = across.scale(Math.cos(turn)).add(other.scale(Math.sin(turn))).normalize();
		// Its land at sunrise at day time 0, so it faces its star at 6,000 (noon) and away at 18,000, as a planet's land by the hour
		// (corpseFace: axis x face is the way to its star).
		Vec3 face = toStar.cross(axis).normalize();
		int landLength = 6_000 + random.nextInt(34_001);
		String name = name(random);
		String law = LAWS[random.nextInt(LAWS.length)];
		float wet = random.nextFloat(), warm = random.nextFloat(), decay = 0.3f + random.nextFloat() * 0.7f;
		String immortal = name(random);
		int unrest = 10 + random.nextInt(51);
		long corpseSeed = seed * 0x2545F4914F6CDD1DL + index * 0x9E3779B97F4A7C15L ^ 0xC0B5EL;
		return new Corpse(index, system, kind, at, axis, face, length, landLength, name, law, wet, warm, decay, immortal, unrest, corpseSeed);
	}

	/**
	 * A corpse realm at {@code at} in {@code own}'s system lies under its own sun alone: nearer it than any other star, and every other
	 * {@link #CORPSE_FOREIGN_STARS} of its radii off (corpseClear keeps it only out of each star's heat, so one could hang deep in a
	 * neighbour's system).
	 */
	private boolean underItsOwnSun(Vec3 at, Star own) {
		double mine = at.distanceTo(own.pos());
		for (Star s : stars) {
			if (s.index() == own.index()) continue;
			double d = s.pos().distanceTo(at);
			if (d < mine || d < s.radius() * CORPSE_FOREIGN_STARS) return false;
		}
		return true;
	}

	/**
	 * Room for a corpse of {@code length} at {@code at}: inside space's bound, its shield well clear of every planet's air (and the
	 * Overworld's), every star's heat, and the corpses made before it.
	 */
	private boolean corpseClear(Vec3 at, float length, List<Corpse> made) {
		double shield = length * 0.62 + 400;
		if (!inBound(at, shield + 2_000)) return false;
		if (at.distanceTo(overworld.pos()) < shield + overworld.atmosphere()) return false;
		for (Star star : stars) if (at.distanceTo(star.pos()) < shield + star.radius() * AstralRealm.STAR_HEAT) return false;
		for (Planet p : planets) {
			double room = shield + p.atmosphere();
			if (Math.abs(at.x - p.pos().x) < room && Math.abs(at.z - p.pos().z) < room && at.distanceTo(p.pos()) < room) return false;
		}
		for (Corpse other : made) if (at.distanceTo(other.pos()) < shield + other.shield() + 400) return false;
		return true;
	}

	/** The old flat layout was settled in at most this many passes; the ball in up to this many (its neighbours lie closer round). */
	private static final int OLD_PASSES = 6, PASSES = 12;

	/** {@code p} at {@code at}. */
	private static Planet moved(Planet p, Vec3 at) {
		return new Planet(p.index(), p.system(), p.parent(), p.kind(), at, p.radius(), p.qi(), p.seed(), p.rings(), p.name());
	}

	/**
	 * A planet (and maybe a moon or two of it) on an orbit of {@code orbit} round {@code star}, at a place clear of every other
	 * planet's air in its system ({@link #clear}: turned further round its orbit, or out to a wider one, until it is); the moons
	 * count toward {@link #PLANETS} too.
	 */
	private void addPlanet(List<Planet> planets, Star sun, double orbit, RandomSource random) {
		int system = sun.index();
		Vec3 star = sun.pos();
		int index = planets.size();
		Kind kind = Kind.byIndex(random.nextInt(Kind.values().length));
		float radius = kind == Kind.BARREN ? 140 + random.nextFloat() * 180 : 220 + random.nextFloat() * 460;
		Vec3 at = aroundStar(star, orbit, random);
		for (int tries = 1; tries < 24 && !clear(planets, sun, at, radius); tries++) at = aroundStar(star, orbit + (tries / 6) * 900, random);
		long planetSeed = seed * 6364136223846793005L + index * 1442695040888963407L;
		boolean rings = kind != Kind.BARREN && random.nextFloat() < 0.14f;
		planets.add(new Planet(index, system, -1, kind, at, radius, qiFor(kind, random), planetSeed, rings, name(random)));
		int moons = random.nextFloat() < 0.32f ? 1 + (random.nextFloat() < 0.3f ? 1 : 0) : 0;
		for (int m = 0; m < moons && planets.size() < PLANETS; m++) {
			float moonRadius = 90 + random.nextFloat() * 110;
			Vec3 moonAt = at;
			for (int tries = 0; tries < 24; tries++) {
				Vec3 offset = randomDirection(random).multiply(1, 0.35, 1).normalize().scale(radius * 2.2 + 300 + random.nextDouble() * 700 + tries * 150);
				// Later tries swing it round to the planet's far side from its star.
				if (tries >= 12) offset = offset.add(at.subtract(star).normalize().scale(offset.length())).normalize().scale(offset.length());
				moonAt = at.add(offset);
				if (clear(planets, sun, moonAt, moonRadius)) break;
			}
			Kind moonKind = random.nextFloat() < 0.7f ? Kind.BARREN : random.nextBoolean() ? Kind.FROZEN : Kind.ASHEN;
			int moonIndex = planets.size();
			planets.add(new Planet(moonIndex, system, index, moonKind, moonAt, moonRadius, qiFor(moonKind, random),
					seed * 6364136223846793005L + moonIndex * 1442695040888963407L, false, name(random)));
		}
	}

	/**
	 * Room for a planet of {@code radius} at {@code at}: its air and every other's in its system (and the Overworld's) well apart,
	 * and out of its star's heat (AstralRealm#STAR_HEAT).
	 */
	private boolean clear(List<Planet> planets, Star sun, Vec3 at, float radius) {
		int system = sun.index();
		double air = radius * 1.12 + 150;
		if (at.distanceTo(sun.pos()) - air < sun.radius() * AstralRealm.STAR_HEAT) return false;
		if (system == 0 && at.distanceTo(OVERWORLD_POS) < air + OVERWORLD_RADIUS * 1.12) return false;
		for (int i = planets.size() - 1; i >= 0 && planets.get(i).system() == system; i--) {
			Planet other = planets.get(i);
			if (at.distanceTo(other.pos()) < air + other.atmosphere()) return false;
		}
		return true;
	}

	/**
	 * Systems lie near enough that a planet far out from its own star can stray into a neighbour's heat (even its body), or its
	 * air into another system's planet's: some nine to eighteen planets in every world (found 2026-10-18), for {@link #clear} only
	 * minds a planet's own system. Each such planet is moved, its moons with it, straight out from that star (or planet) until it
	 * is as clear as {@link #clear} keeps the rest. Nothing is drawn from the random here, so no other planet changes, nor any
	 * planet's land. The Overworld hangs at {@code overworld}; {@code oldBounds}: as the old flat layout was settled, never past its floor
	 * or ceiling ({@link #OLD_FLOOR}, {@link #OLD_CEILING}); else in the ball, where home's planets are never moved (they stay where the
	 * old layout settled them: the constructor; the others move off them). At most {@code passes} passes.
	 */
	private void settle(List<Star> stars, List<Planet> planets, Vec3 overworld, boolean oldBounds, int passes) {
		double overworldAir = this.overworld.atmosphere();
		for (int pass = 0; pass < passes; pass++) {
			boolean moved = false;
			for (int root = 0; root < planets.size(); root++) {
				if (planets.get(root).parent() >= 0 || !oldBounds && planets.get(root).system() == 0) continue;
				int end = root + 1;
				while (end < planets.size() && planets.get(end).parent() == root) end++;
				Vec3 push = Vec3.ZERO;
				for (int i = root; i < end; i++) {
					Planet p = planets.get(i);
					for (Star star : stars) push = away(push, p.pos(), star.pos(), star.radius() * AstralRealm.STAR_HEAT + p.atmosphere() + 150);
					push = away(push, p.pos(), overworld, overworldAir + p.atmosphere() + 150);
					// The planets placed before it stay; it moves off them (one placed after moves off it in turn).
					for (int j = 0; j < root; j++) {
						Planet other = planets.get(j);
						push = away(push, p.pos(), other.pos(), other.atmosphere() + p.atmosphere() + 150);
					}
				}
				if (push.lengthSqr() < 1e-6) continue;
				for (int i = root; i < end && oldBounds; i++) {
					Planet p = planets.get(i);
					double y = p.pos().y + push.y, low = OLD_FLOOR + 100 + p.atmosphere(), high = OLD_CEILING - 100 - p.atmosphere();
					if (y < low) push = new Vec3(push.x, low - p.pos().y, push.z);
					else if (y > high) push = new Vec3(push.x, high - p.pos().y, push.z);
				}
				for (int i = root; i < end; i++) planets.set(i, moved(planets.get(i), planets.get(i).pos().add(push)));
				moved = true;
			}
			if (!moved) return;
		}
	}

	/**
	 * Each system but home's moved whole, in its order (nearest home first), to the next place of a scattered grid in three dimensions
	 * {@link #BALL_STEP} apart round home ({@link #SPACE_CENTRE}), taken nearest first: some 18% of its places left empty (some reaches
	 * of space are empty) and each jittered by up to 0.3 of a step, as the flat grid's were. So the systems fill a ball round home and the
	 * whole sky from it, above, below and all round (the user's pick, 2026-11-24, over a thick disc), the near ones still near. Each is
	 * turned as it goes, its plane tilted at random (home's kept flat: the user's default), its planets keeping their places round their
	 * star; nothing is drawn from the systems' own random, so no planet changes. A star whose heat would reach a planet of home's, or the
	 * Overworld, is set farther out along its way from home, 500 blocks at a time, until it doesn't: home's planets are never moved in the
	 * ball (settle), so nothing else could part them. A guard: it moves a star in some 3 worlds of 13,500 (the technical review's round 2,
	 * 2026-11-24). (Round 1's 3 worlds of 701 with a home planet out of place were another thing: the old layout had pushed it off an old
	 * neighbour, and round 1 didn't replay that push; the constructor does now.)
	 */
	private void ball(List<Star> stars, List<Planet> planets, long seed) {
		List<Planet> home = new ArrayList<>();
		for (Planet p : planets) if (p.system() == 0) home.add(p);
		home.add(overworld);
		java.util.Arrays.fill(tilts, new Vec3(0, 1, 0));
		List<int[]> cells = new ArrayList<>();
		int reach = 12; // some 7,200 places within it: ten times what the systems take
		for (int gx = -reach; gx <= reach; gx++)
			for (int gy = -reach; gy <= reach; gy++)
				for (int gz = -reach; gz <= reach; gz++) {
					int d = gx * gx + gy * gy + gz * gz;
					if (d > 0 && d <= reach * reach) cells.add(new int[] {gx, gy, gz, d});
				}
		cells.sort((a, b) -> Integer.compare(a[3], b[3]));
		int next = 1;
		for (int[] cell : cells) {
			if (next >= stars.size()) break;
			RandomSource here = RandomSource.create(seed ^ (cell[0] * 341873128712L + cell[1] * 0x9E3779B97F4A7C15L + cell[2] * 132897987541L) ^ 0x5BA11L);
			if (here.nextFloat() < 0.18f) continue; // some reaches of space are empty
			Vec3 at = SPACE_CENTRE.add((cell[0] + (here.nextDouble() - 0.5) * 0.6) * BALL_STEP, (cell[1] + (here.nextDouble() - 0.5) * 0.6) * BALL_STEP,
					(cell[2] + (here.nextDouble() - 0.5) * 0.6) * BALL_STEP);
			Star old = stars.get(next);
			Vec3 out = at.subtract(SPACE_CENTRE).normalize();
			for (int step = 0; step < 40 && heatReaches(at, old.radius(), home); step++) at = at.add(out.scale(500));
			stars.set(next, new Star(old.index(), at, old.radius(), old.colour(), old.name()));
			tilts[next] = randomDirection(RandomSource.create(seed ^ next * 0x2545F4914F6CDD1DL ^ 0x7117L));
			next++;
		}
		for (int i = 0; i < planets.size(); i++) {
			Planet p = planets.get(i);
			int k = p.system();
			if (k == 0) continue;
			Vec3 at = stars.get(k).pos().add(turnUpTo(tilts[k], p.pos().subtract(oldStars[k])));
			planets.set(i, new Planet(p.index(), k, p.parent(), p.kind(), at, p.radius(), p.qi(), p.seed(), p.rings(), p.name()));
		}
	}

	/** Whether a star of {@code radius} at {@code at} would have its heat (and the room settle keeps) on any of {@code bodies}' air. */
	private static boolean heatReaches(Vec3 at, double radius, List<Planet> bodies) {
		for (Planet p : bodies) if (at.distanceTo(p.pos()) < radius * AstralRealm.STAR_HEAT + p.atmosphere() + 150 + 100) return true;
		return false;
	}

	/** {@code v} turned as a system is when its plane's up, (0, 1, 0), is turned to {@code up} (a unit): the least turn that does it. */
	static Vec3 turnUpTo(Vec3 up, Vec3 v) {
		double s = Math.sqrt(up.x * up.x + up.z * up.z), c = up.y;
		if (s < 1.0e-9) return c >= 0 ? v : new Vec3(v.x, -v.y, -v.z); // straight up; or straight down, half a turn about x
		// About the axis (0, 1, 0) x up, made a unit (its y is 0), by Rodrigues' rule: v c + (k x v) s + k (k . v)(1 - c).
		double kx = up.z / s, kz = -up.x / s, kv = kx * v.x + kz * v.z;
		return new Vec3(v.x * c - kz * v.y * s + kx * kv * (1 - c), v.y * c + (kz * v.x - kx * v.z) * s, v.z * c + kx * v.y * s + kz * kv * (1 - c));
	}

	// --- Space's bound, and the old layout ---

	/** Whether {@code at} lies inside space's bound, at least {@code margin} in from it. */
	public static boolean inBound(Vec3 at, double margin) {
		return at.distanceToSqr(SPACE_CENTRE) < sq(SPACE_RADIUS - margin);
	}

	/** {@code at} brought back inside space's bound, {@code margin} in from it, straight in toward the middle (itself if it is). */
	public static Vec3 intoBound(Vec3 at, double margin) {
		Vec3 out = at.subtract(SPACE_CENTRE);
		double d = out.length(), most = SPACE_RADIUS - margin;
		return d <= most ? at : SPACE_CENTRE.add(out.scale(most / d));
	}

	/**
	 * Whether a thing in space at {@code at} was left there under the old flat layout: below {@link #OLD_CEILING} (and a little), where
	 * the ball never reaches (its lowest point some 6,000 blocks above).
	 */
	public static boolean inOldLayout(Vec3 at) {
		return at.y < OLD_CEILING + 2_000;
	}

	/**
	 * Where a thing left at {@code old} in space under the old flat layout ({@link #inOldLayout}) lies now: moved with its system, as that
	 * system was moved into the ball and turned ({@link #ball}). Its system is the one of the old layout's nearest body, star or planet (a
	 * thing beside an outer planet goes with it, not with a nearer neighbour's star); kept inside the bound.
	 */
	public Vec3 fromOldLayout(Vec3 old) {
		int system = 0;
		double best = Double.MAX_VALUE;
		for (int k = 0; k < oldStars.length; k++) {
			double d = oldStars[k].distanceToSqr(old);
			if (d < best) {
				best = d;
				system = k;
			}
		}
		Vec3[] places = oldPlanets();
		for (int i = 0; i < places.length; i++) {
			double d = places[i].distanceToSqr(old);
			if (d < best) {
				best = d;
				system = planets.get(i).system();
			}
		}
		Vec3 now = stars.get(system).pos().add(turnUpTo(tilts[system], old.subtract(oldStars[system])));
		return intoBound(now, 100);
	}

	/** The way up from system {@code system}'s plane (its planets circle its star in the plane square to it): (0, 1, 0) for home's. */
	public Vec3 tilt(int system) {
		return system >= 0 && system < tilts.length ? tilts[system] : new Vec3(0, 1, 0);
	}

	/**
	 * Where planet {@code index} hung in the old flat layout, as the old code settled it (its floor and ceiling holding it): for what was
	 * left there and the dead sun's fall (LegendSites#deadStar).
	 */
	Vec3 oldPlace(int index) {
		return oldPlanets()[index];
	}

	/** Every planet's place in the old flat layout, settled as the old code settled them; worked out once, the first time it's asked for. */
	private Vec3[] oldPlanets() {
		Vec3[] places = oldPlanets;
		if (places != null) return places;
		synchronized (this) {
			if (oldPlanets == null) {
				List<Planet> flat = new ArrayList<>(flatPlanets);
				settle(new ArrayList<>(flatStars), flat, OVERWORLD_POS.subtract(HOME_RAISED), true, OLD_PASSES);
				Vec3[] made = new Vec3[flat.size()];
				for (Planet planet : flat) made[planet.index()] = planet.pos();
				oldPlanets = made;
			}
			return oldPlanets;
		}
	}

	/** {@code push}, lengthened if need be so that {@code at} moved by it lies {@code clearance} from {@code from}: straight away from it. */
	private static Vec3 away(Vec3 push, Vec3 at, Vec3 from, double clearance) {
		double dx = at.x + push.x - from.x, dy = at.y + push.y - from.y, dz = at.z + push.z - from.z;
		if (Math.abs(dx) >= clearance || Math.abs(dz) >= clearance || Math.abs(dy) >= clearance) return push;
		double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
		if (d >= clearance) return push;
		if (d < 1e-6) return push.add(clearance, 0, 0);
		double grow = (clearance - d) / d;
		return push.add(dx * grow, dy * grow, dz * grow);
	}

	private static double qiFor(Kind kind, RandomSource random) {
		double qi = Mth.lerp(random.nextDouble(), kind.qiLow, kind.qiHigh);
		// Now and then a planet rich in qi beyond its kind: a spirit world (but never past MAX_QI).
		if (random.nextFloat() < 0.04f) qi *= 1.6;
		return Math.min(MAX_QI, Math.round(qi * 100) / 100.0);
	}

	private static Vec3 aroundStar(Vec3 star, double orbit, RandomSource random) {
		double angle = random.nextDouble() * Math.PI * 2;
		return star.add(Math.cos(angle) * orbit, (random.nextDouble() * 2 - 1) * PLANET_TILT, Math.sin(angle) * orbit);
	}

	private static Vec3 randomDirection(RandomSource random) {
		double z = random.nextDouble() * 2 - 1, a = random.nextDouble() * Math.PI * 2, r = Math.sqrt(1 - z * z);
		return new Vec3(r * Math.cos(a), z, r * Math.sin(a));
	}

	/** Stars by kind: most yellow-white, some orange or red, a few blue-white. */
	private static int starColour(RandomSource random) {
		float f = random.nextFloat();
		if (f < 0.12f) return 0xA9C4FF;
		if (f < 0.45f) return 0xFFF4DE;
		if (f < 0.72f) return 0xFFE2A0;
		if (f < 0.90f) return 0xFFB36B;
		return 0xFF7A52;
	}

	private static final String[] SYLLABLES = {"qing", "lan", "xuan", "ming", "han", "yue", "tai", "yi", "zhao", "ling", "hua", "chen",
			"shan", "he", "feng", "yun", "jin", "mu", "shui", "huo", "tu", "xing", "ye", "wu", "kong", "zi", "bai", "hong", "lu", "jiang",
			"tian", "di", "an", "yao", "su", "rong", "qian", "kun", "li", "zhen", "dui", "gen", "xun", "luo", "mei", "song", "zhu", "lian"};

	/** A name of two or three syllables, capitalised ("Hanyue", "Qinglanyao"). */
	private static String name(RandomSource random) {
		StringBuilder b = new StringBuilder();
		int count = 2 + (random.nextFloat() < 0.25f ? 1 : 0);
		for (int i = 0; i < count; i++) b.append(SYLLABLES[random.nextInt(SYLLABLES.length)]);
		return Character.toUpperCase(b.charAt(0)) + b.substring(1);
	}

	/** The middle of grid square {@code i} along one axis: the squares run from -30 million to +30 million. */
	static int cellCentre(int i) {
		return (i - GRID / 2) * CELL + CELL / 2;
	}

	// --- Lookups ---

	public long seed() { return seed; }

	public List<Star> stars() { return stars; }

	/** The planets with land of their own, by index (the Overworld isn't among them: {@link #overworld()}). */
	public List<Planet> planets() { return planets; }

	public Planet overworld() { return overworld; }

	/** The corpse realms (Part F), by index. */
	public List<Corpse> corpses() { return corpses; }

	/** Corpse realm {@code index}, or null. */
	public Corpse corpse(int index) {
		return index >= 0 && index < corpses.size() ? corpses.get(index) : null;
	}

	/** The corpse realm whose shield {@code at} in space is inside (within {@code margin} of), or null. */
	public Corpse corpseShieldAt(Vec3 at, double margin) {
		for (Corpse c : corpses) {
			double reach = c.shield() + margin;
			if (Math.abs(at.x - c.pos().x) < reach && Math.abs(at.z - c.pos().z) < reach && c.inShield(at, margin)) return c;
		}
		return null;
	}

	/**
	 * Where corpse realm {@code c}'s land faces at {@code dayTime} (a unit, square to its length): it turns about its length once a day
	 * (PlanetDay#DAY), from {@link Corpse#face} at day time 0, as its planets turn (PlanetDay).
	 */
	public static Vec3 corpseFace(Corpse c, double dayTime) {
		double angle = dayTime / 24000.0 * Math.PI * 2;
		Vec3 k = c.axis(), v = c.face();
		// Rodrigues: v cos + (k x v) sin (k . v is 0: the face is square to the axis).
		return v.scale(Math.cos(angle)).add(k.cross(v).scale(Math.sin(angle)));
	}

	/** Planet {@code index}, the Overworld for -1, or null. */
	public Planet planet(int index) {
		if (index < 0) return overworld;
		return index < planets.size() ? planets.get(index) : null;
	}

	public Star star(int system) {
		return system >= 0 && system < stars.size() ? stars.get(system) : null;
	}

	/**
	 * The planet whose land holds (x, z) of the surfaces, or null past every planet's edge (in the void between them). The land's
	 * edges fall on chunk borders, so a chunk is all one planet's land or all void.
	 */
	public Planet planetAt(double x, double z) {
		int gx = Mth.floor(x / CELL) + GRID / 2, gz = Mth.floor(z / CELL) + GRID / 2;
		if (gx < 0 || gz < 0 || gx >= GRID || gz >= GRID) return null;
		Planet planet = planet(gz * GRID + gx);
		if (planet == null) return null;
		double dx = x - planet.landX(), dz = z - planet.landZ();
		return dx >= -LAND_RADIUS && dx < LAND_RADIUS && dz >= -LAND_POLE && dz < LAND_POLE ? planet : null;
	}

	/** The planet (or the Overworld) whose atmosphere {@code at} in space is inside, or null. */
	public Planet atmosphereAt(Vec3 at) {
		return atmosphereAt(at, 0);
	}

	/** The planet (or the Overworld) whose atmosphere {@code at} is within {@code margin} of (or inside), or null. */
	public Planet atmosphereAt(Vec3 at, double margin) {
		if (at.distanceToSqr(overworld.pos()) < sq(overworld.atmosphere() + margin)) return overworld;
		for (Planet planet : planets) {
			double reach = planet.atmosphere() + margin;
			if (Math.abs(at.x - planet.pos().x) < reach && Math.abs(at.z - planet.pos().z) < reach && at.distanceToSqr(planet.pos()) < reach * reach) return planet;
		}
		return null;
	}

	/** Where a straight way through space first meets a planet's atmosphere ({@link #atmosphereAlong}). */
	public record Crossing(Planet planet, Vec3 at) {}

	/**
	 * The planet (or the Overworld) whose atmosphere the straight way from {@code from} to {@code to} meets first, and where it meets
	 * it; or null. For the swift (AstralRealm#spaceSpeed), who can cross an atmosphere's edge, or a moon's whole air, in one tick.
	 */
	public Crossing atmosphereAlong(Vec3 from, Vec3 to) {
		Vec3 way = to.subtract(from);
		double length = way.length();
		if (length < 1.0e-6) return null;
		Vec3 dir = way.scale(1 / length);
		Crossing first = null;
		double nearest = length;
		double t = meets(from, dir, nearest, overworld.pos(), overworld.atmosphere());
		if (t >= 0) {
			first = new Crossing(overworld, from.add(dir.scale(t)));
			nearest = t;
		}
		double minX = Math.min(from.x, to.x), maxX = Math.max(from.x, to.x), minZ = Math.min(from.z, to.z), maxZ = Math.max(from.z, to.z);
		for (Planet planet : planets) {
			double air = planet.atmosphere();
			Vec3 c = planet.pos();
			if (c.x < minX - air || c.x > maxX + air || c.z < minZ - air || c.z > maxZ + air) continue;
			t = meets(from, dir, nearest, c, air);
			if (t >= 0) {
				first = new Crossing(planet, from.add(dir.scale(t)));
				nearest = t;
			}
		}
		return first;
	}

	/** Where the straight way from {@code from} to {@code to} first meets a corpse realm's shield (Part F), and whose; or null. */
	public record CorpseCrossing(Corpse corpse, Vec3 at) {}

	/** The corpse realm whose shield the straight way from {@code from} to {@code to} meets first (the swift, as {@link #atmosphereAlong}). */
	public CorpseCrossing corpseShieldAlong(Vec3 from, Vec3 to) {
		Vec3 way = to.subtract(from);
		double length = way.length();
		if (length < 1.0e-6) return null;
		Vec3 dir = way.scale(1 / length);
		CorpseCrossing first = null;
		double nearest = length;
		for (Corpse c : corpses) {
			double t = meetsShield(from, dir, nearest, c);
			if (t >= 0) {
				first = new CorpseCrossing(c, from.add(dir.scale(t)));
				nearest = t;
			}
		}
		return first;
	}

	/** How far along the way from {@code from} (heading {@code dir}, a unit) it meets the sphere, no farther than {@code reach}; or -1. */
	private static double meets(Vec3 from, Vec3 dir, double reach, Vec3 centre, double radius) {
		Vec3 off = from.subtract(centre);
		double b = off.dot(dir), c = off.lengthSqr() - radius * radius;
		if (c <= 0) return 0; // starting inside it
		double disc = b * b - c;
		if (b > 0 || disc < 0) return -1; // heading away, or passing wide
		double t = -b - Math.sqrt(disc);
		return t <= reach ? t : -1;
	}

	/**
	 * How far along the way from {@code from} (heading {@code dir}, a unit) it meets corpse {@code c}'s shield (Corpse#inShield: a capsule
	 * round its length), no farther than {@code reach}; or -1. The nearest of where it meets the straight stretch's tube and its two rounded
	 * ends.
	 */
	private static double meetsShield(Vec3 from, Vec3 dir, double reach, Corpse c) {
		if (c.inShield(from, 0)) return 0; // starting inside it
		Vec3 k = c.axis(), off = from.subtract(c.pos());
		double r = c.shieldAcross(), h = c.shieldStraight(), best = -1;
		// The tube round its straight stretch: |off's and dir's parts square to its length| meeting r, within the stretch.
		double oa = off.dot(k), da = dir.dot(k);
		Vec3 op = off.subtract(k.scale(oa)), dp = dir.subtract(k.scale(da));
		double qa = dp.lengthSqr(), qb = op.dot(dp), qc = op.lengthSqr() - r * r;
		if (qa > 1e-12) {
			double disc = qb * qb - qa * qc;
			if (disc >= 0) {
				double t = (-qb - Math.sqrt(disc)) / qa;
				if (t >= 0 && Math.abs(oa + t * da) <= h) best = t;
			}
		}
		// Its rounded ends.
		for (double end : new double[] {-h, h}) {
			Vec3 o = off.subtract(k.scale(end));
			double b = o.dot(dir), disc = b * b - (o.lengthSqr() - r * r);
			if (disc < 0) continue;
			double t = -b - Math.sqrt(disc);
			if (t >= 0 && (best < 0 || t < best)) best = t;
		}
		return best >= 0 && best <= reach ? best : -1;
	}

	/** The star whose heat {@code at} is inside (within {@code reach} times its radius), or null. */
	public Star starNear(Vec3 at, double reach) {
		for (Star star : stars) {
			double r = star.radius() * reach;
			if (Math.abs(at.x - star.pos().x) < r && Math.abs(at.z - star.pos().z) < r && at.distanceToSqr(star.pos()) < r * r) return star;
		}
		return null;
	}

	/** The nearest star system to {@code at} in space. */
	public Star nearestStar(Vec3 at) {
		Star best = stars.get(0);
		double bestDistance = Double.MAX_VALUE;
		for (Star star : stars) {
			double d = star.pos().distanceToSqr(at);
			if (d < bestDistance) {
				bestDistance = d;
				best = star;
			}
		}
		return best;
	}

	private static double sq(double v) { return v * v; }

	// --- The one in use ---

	private static volatile AstralPlanets current;

	/** The catalog for the astral seed {@code seed} (made once per seed; the server's at start, the client's when told it). */
	public static AstralPlanets forSeed(long seed) {
		AstralPlanets c = current;
		if (c != null && c.seed == seed) return c;
		c = new AstralPlanets(seed);
		current = c;
		return c;
	}

	/** The catalog in use on this side, or null before the seed is known. */
	public static AstralPlanets get() { return current; }

	/** A catalog for {@code seed} made afresh and not put in use (forSeed's stays as it is): for the game tests. */
	static AstralPlanets build(long seed) {
		return new AstralPlanets(seed);
	}

	/** The Astral Realm's seed from a world's seed: its hash, so knowing it tells nothing else of the world. */
	public static long astralSeed(long worldSeed) {
		long h = worldSeed * 0x9E3779B97F4A7C15L + 0x2545F4914F6CDD1DL;
		h ^= h >>> 31;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 29;
		return h;
	}
}
