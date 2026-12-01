package com.example.defyingtheheavens;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

/**
 * The Decaying Corpse Realms' lands (the Astral brief's Part F, §7.5 and §7.6), in a world of their own (ModDimensions#CORPSE_REALMS):
 * each corpse's land in a square of its own on a grid ({@link #CELL}, as the planets' lands), its length along x, its middle at
 * ({@link #landX}, {@link #landZ}). The land is the body's top face (CorpseShape): a point (u, v) from its middle is the point (u / its land's
 * length, v / its land's length) of the body's frame, and there is land where a part's shadow from above falls; past it, the void, and the
 * shield's wall ({@link #WALL}). Over it the shield's lid ({@link #LID_Y}).
 * <p>
 * Its big shapes come from what each part is to it (CorpseShape.Role) as a planet's come from its climate (PlanetClimate): vanilla's
 * continentalness and erosion from the roles of the parts one stands deepest in (a soft choice among them, so a knuckle's ridge rises out
 * of the joints' plains and a knob's highland out of a shaft's), its seas and its ring lake kept off the edge; its rivers where its
 * channels run (vanilla's weirdness held to its valleys along them); its warmth and damp the corpse's own, temperate on the whole (the
 * brief: "flatter on the whole", vanilla's biomes "where they fit"). Vanilla's local noise of each wanders over that, as on the planets.
 */
public final class CorpseLand {
	/** A corpse's square (blocks): room for the longest land (40,000) and its widest (a wing's or a hand's, some 0.85 of its length). */
	public static final int CELL = 48_000, COLUMNS = 6, ROWS = 5;
	/**
	 * The grid's rows all told: the first {@link #ROWS} round the world's middle as they always were, more running on south one after
	 * another (2026-12-01: room for the second wave of corpse realms, AstralPlanets#CORPSES_IN_SYSTEMS; every land already made keeps its
	 * square). 24 rows: 144 lands, the last some 1,000,000 blocks south.
	 */
	public static final int ALL_ROWS = 24;
	/** The shield's lid over the land (the brief §7.5: under the planets' way out at 340, so the sky feels lower). */
	public static final int LID_Y = 300;
	/** Past the land's edge by this (blocks), the shield's wall: nobody walks or flies out sideways. */
	public static final double WALL = 3;
	/** Within this of the land's edge (blocks) its cliffs are rock to the bottom: no cave, no water runs out of them. */
	public static final int SOLID_EDGE = 12;
	/** Within this of the edge (blocks) no sea or lake: a rim of land holds them in. */
	private static final double RIM = 600, RIM_FULL = 150;
	/**
	 * A ring lake (narrow, and on a joint's land only a few hundred blocks wide on the smallest fingers) is held off the edge by less: none
	 * within RING_RIM, fading in over RING_RIM_EASE more.
	 */
	private static final double RING_RIM = 80, RING_RIM_EASE = 40;
	/** How softly the roles of the parts one stands in are chosen among (blocks: a knuckle's ridge some 400 blocks into a joint's plain). */
	private static final double SOFT = 200;
	/** A sea's part counts no deeper than this (blocks): any other part one stands as deep in (a rib over the hollow) rises out of it. */
	private static final double SEA_DEPTH = 300;
	/** How much vanilla's local noise of each adds (less than on the planets: the body's shapes hold). */
	private static final double LOCAL_CONTINENTS = 0.12, LOCAL_EROSION = 0.45, LOCAL_TEMPERATURE = 0.3, LOCAL_VEGETATION = 0.4;
	/** A river's valley along a channel: vanilla's weirdness held to 0 within its half-width, easing back over this (blocks). */
	private static final double RIVER_EASE = 300;

	/** Vanilla's continentalness and erosion by role (CorpseShape.Role: plain, ridge, highland, basin, sea, channel). */
	private static final double[][] ROLE = {{0.22, 0.5}, {0.42, -0.15}, {0.72, -0.62}, {0.12, 0.72}, {-0.36, 0.3}, {0.2, 0.4}};

	/** The middle of corpse {@code index}'s land, x (its length runs along x). */
	public static int landX(int index) {
		return (index % COLUMNS - COLUMNS / 2) * CELL + CELL / 2;
	}

	/** The middle of corpse {@code index}'s land, z. */
	public static int landZ(int index) {
		return (index / COLUMNS - ROWS / 2) * CELL + CELL / 2;
	}

	/** Whether corpse {@code index} has a land (the grid holds {@link #COLUMNS} by {@link #ALL_ROWS}). */
	public static boolean hasLand(int index) {
		return index >= 0 && index < COLUMNS * ALL_ROWS;
	}

	/** The corpse whose square holds (x, z) of the realms, or null (past the grid, or a square with none). */
	public static AstralPlanets.Corpse at(double x, double z) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return null;
		int col = Mth.floor((x + COLUMNS / 2 * (double) CELL) / CELL), row = Mth.floor((z + ROWS / 2 * (double) CELL) / CELL);
		if (col < 0 || col >= COLUMNS || row < 0 || row >= ALL_ROWS) return null;
		return planets.corpse(row * COLUMNS + col);
	}

	/**
	 * How far inside corpse {@code c}'s land (x, z) of the realms lies (blocks: + inside, - outside): its body's edge ({@link #rawDepth})
	 * with the cliffs' line bitten back into bays ({@link #bite}), the bite easing out over {@link #BITE_FADE} blocks in (so the depth runs
	 * on unbroken). Round 2's visual review: the land stopped on a ruler-straight line, its cliffs' faces never seen from it.
	 */
	public static double depth(AstralPlanets.Corpse c, double x, double z) {
		double raw = rawDepth(c, x, z);
		if (raw <= -2 || raw >= BITE_FADE) return raw;
		return raw - bite(c, x, z) * Mth.clamp(1 - raw / BITE_FADE, 0, 1);
	}

	/** The deepest bay bitten into the cliffs' line (blocks, at the body's edge), and how far in its bite eases out. */
	public static final double EDGE_BITE = 40, BITE_FADE = 60;

	/** How deep a bay is bitten into corpse {@code c}'s cliffs at (x, z) (blocks: 0 to {@link #EDGE_BITE}): where two slow patterns run high. */
	public static double bite(AstralPlanets.Corpse c, double x, double z) {
		double n = CorpseNoise.noise2(c.seed() ^ 0xB17EL, x / 120.0, z / 120.0) * 0.7 + CorpseNoise.noise2(c.seed() ^ 0xB17FL, x / 40.0, z / 40.0) * 0.3;
		return EDGE_BITE * Mth.clamp((n - 0.38) / 0.4, 0, 1);
	}

	/**
	 * How high over the cliffs' foot a bay's floor of bare bone stands at (x, z), {@code raw} its depth before the bite ({@link #rawDepth}):
	 * none past the body's edge, rising inward to the bay's own cliff (the body's top laid bare where the land was bitten away).
	 */
	public static int bayFloor(double raw) {
		return raw <= 0 ? 0 : Math.min(16, 1 + (int) (raw * 0.5));
	}

	/**
	 * How far inside corpse {@code c}'s body's land (x, z) lies before the cliffs' bays are bitten (blocks: + inside, - outside): the deepest
	 * of its parts' shadows from above there (CorpseFlank's flank runs from this line).
	 */
	public static double rawDepth(AstralPlanets.Corpse c, double x, double z) {
		double length = c.landLength();
		double bx = (x - landX(c.index())) / length, bz = (z - landZ(c.index())) / length;
		if (Math.abs(bx) > 0.75 || Math.abs(bz) > 0.75) return -Math.max(Math.abs(bx), Math.abs(bz)) * length;
		CorpseShape.Body body = CorpseShape.of(c);
		double best = -Double.MAX_VALUE;
		// The body's parts' top faces (CorpseShape#landDepth: past the land's edge its flank curves away beneath), the land's own shapes whole.
		for (CorpseShape.Part p : body.body()) if (CorpseShape.makesLand(p)) best = Math.max(best, CorpseShape.landDepth(p, bx, bz));
		for (CorpseShape.Part p : body.landOnly()) if (CorpseShape.makesLand(p)) best = Math.max(best, CorpseShape.depth(p, bx, bz));
		return best * length;
	}

	/** {@link #depth} where one stands: the corpse there and how far into its land, or null where there's none. */
	public static double depthAt(double x, double z) {
		AstralPlanets.Corpse c = at(x, z);
		return c == null ? -Double.MAX_VALUE : depth(c, x, z);
	}

	/** The land's big shape at a point: how deep in (blocks), vanilla's continentalness and erosion, and its weirdness held (NaN: not). */
	public record Shape(double depth, double continents, double erosion, double river) {}

	/** Each thread's last shapes asked (a chunk asks the same 5 by 5 columns for each field). */
	private static final ThreadLocal<long[]> KEYS = ThreadLocal.withInitial(() -> {
		long[] keys = new long[64];
		java.util.Arrays.fill(keys, Long.MIN_VALUE);
		return keys;
	});
	private static final ThreadLocal<Shape[]> VALUES = ThreadLocal.withInitial(() -> new Shape[64]);

	/** Corpse {@code c}'s land's big shape at (x, z) of the realms (blocks), before vanilla's local noise. */
	public static Shape shape(AstralPlanets.Corpse c, int x, int z) {
		// Its seed in the key too: the cache lives on pooled worker threads from one world to the next (round 1's technical review).
		long key = ((long) x << 32) ^ (z & 0xFFFFFFFFL) ^ (long) c.index() << 58 ^ c.seed() * 0x9E3779B97F4A7C15L;
		int slot = (int) ((x >> 2) * 31 + (z >> 2) & 63);
		long[] keys = KEYS.get();
		Shape[] values = VALUES.get();
		if (keys[slot] == key && values[slot] != null) return values[slot];
		Shape s = computeShape(c, x, z);
		keys[slot] = key;
		values[slot] = s;
		return s;
	}

	private static Shape computeShape(AstralPlanets.Corpse c, int x, int z) {
		double length = c.landLength();
		double bx = (x - landX(c.index())) / length, bz = (z - landZ(c.index())) / length;
		CorpseShape.Body body = CorpseShape.of(c);
		// The parts one stands in, chosen softly by how deep (a sea's no deeper than SEA_DEPTH): their roles' continentalness and erosion.
		double deepest = -Double.MAX_VALUE;
		List<CorpseShape.Part> all = new java.util.ArrayList<>(body.body().size() + body.landOnly().size());
		all.addAll(body.body());
		all.addAll(body.landOnly());
		double[] depths = new double[all.size()];
		int bodyParts = body.body().size();
		for (int i = 0; i < all.size(); i++) {
			// As #depth: the body's parts by their top faces, the land's own shapes whole.
			depths[i] = (i < bodyParts ? CorpseShape.landDepth(all.get(i), bx, bz) : CorpseShape.depth(all.get(i), bx, bz)) * length;
			if (CorpseShape.makesLand(all.get(i))) deepest = Math.max(deepest, depths[i]);
		}
		double weights = 0, cont = 0, eros = 0, top = -Double.MAX_VALUE;
		for (int i = 0; i < all.size(); i++) {
			CorpseShape.Part p = all.get(i);
			if (!CorpseShape.makesLand(p)) continue;
			double d = p.role() == CorpseShape.Role.SEA ? Math.min(depths[i], SEA_DEPTH) : depths[i];
			top = Math.max(top, d);
		}
		for (int i = 0; i < all.size(); i++) {
			CorpseShape.Part p = all.get(i);
			if (!CorpseShape.makesLand(p)) continue;
			double d = p.role() == CorpseShape.Role.SEA ? Math.min(depths[i], SEA_DEPTH) : depths[i];
			double w = Math.exp((d - top) / SOFT);
			weights += w;
			cont += w * ROLE[p.role().ordinal()][0];
			eros += w * ROLE[p.role().ordinal()][1];
		}
		cont /= weights;
		eros /= weights;
		double river = Double.NaN;
		for (int i = 0; i < all.size(); i++) {
			CorpseShape.Part p = all.get(i);
			if (p.role() == CorpseShape.Role.CHANNEL) {
				// A river down a channel: vanilla's valleys (weirdness 0) along its line, easing back to its own off it.
				double hold = Mth.clamp((depths[i] + RIVER_EASE) / RIVER_EASE, 0, 1);
				if (hold > 0) river = Double.isNaN(river) ? hold : Math.max(river, hold);
			}
		}
		// No sea within the rim: the land holds its waters in (the cliffs at its edge are dry rock).
		double rim = 1 - Mth.clamp((deepest - RIM_FULL) / (RIM - RIM_FULL), 0, 1);
		if (rim > 0) cont = Math.max(cont, Mth.lerp(rim, cont, 0.18));
		// A ring lake: its ring (the land's own, inside a joint), after the rim (it's held off the edge by its own: RING_RIM). Before it,
		// the rim had it all but everywhere (round 1's technical review: at 6,000 long none at all).
		double ringRim = Mth.clamp((deepest - RING_RIM) / RING_RIM_EASE, 0, 1);
		for (int i = 0; i < all.size() && ringRim > 0; i++) {
			if (!(all.get(i) instanceof CorpseShape.Ring)) continue;
			double share = Mth.clamp((depths[i] + 80) / 180, 0, 1);
			share = share * share * (3 - 2 * share) * ringRim;
			cont = Mth.lerp(share, cont, -0.4);
			eros = Mth.lerp(share, eros, 0.3);
		}
		return new Shape(deepest, cont, eros, river);
	}

	/**
	 * {@code field} at block (x, z) of the realms, {@code local} vanilla's noise of that field: from the corpse's land's big shape and its
	 * own warmth and damp; past every land, a deep ocean's (no chunk there is ever filled).
	 */
	public static double value(Field field, int x, int z, DensityFunction.NoiseHolder local) {
		AstralPlanets.Corpse c = at(x, z);
		if (c == null || !hasLand(c.index())) return field == Field.CONTINENTS ? -0.8 : 0;
		double n = local.getValue(x * 0.25, 0, z * 0.25);
		Shape s = shape(c, x, z);
		return switch (field) {
			case CONTINENTS -> s.continents() + LOCAL_CONTINENTS * n;
			// Flatter on the whole (the brief): a little more erosion everywhere.
			case EROSION -> Mth.clamp(s.erosion() + 0.1 + LOCAL_EROSION * n, -1, 1);
			// Temperate on the whole: never vanilla's frozen band nor its hot one.
			case TEMPERATURE -> Mth.clamp(-0.2 + (c.warm() - 0.5) * 0.7 + LOCAL_TEMPERATURE * n, -0.44, 0.5);
			case VEGETATION -> Mth.clamp(-0.05 + (c.wet() - 0.5) * 0.9 + LOCAL_VEGETATION * n, -1, 1);
			// Vanilla's weirdness, held to its valleys (0) along a channel.
			case RIDGES -> Double.isNaN(s.river()) ? n : Mth.lerp(s.river(), n, 0);
		};
	}

	/** The fields vanilla's generator is given from a corpse's land (PlanetNoise#build). */
	public enum Field implements StringRepresentable {
		CONTINENTS("continents"), EROSION("erosion"), TEMPERATURE("temperature"), VEGETATION("vegetation"), RIDGES("ridges");

		public static final com.mojang.serialization.Codec<Field> CODEC = StringRepresentable.fromEnum(Field::values);
		private final String name;

		Field(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	/** A corpse realm's field as one of vanilla's density functions (registered as "corpse_climate"; never read from a datapack). */
	public record Input(Field field, DensityFunction.NoiseHolder local) implements DensityFunction {
		public static final KeyDispatchDataCodec<Input> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec(instance -> instance.group(
				Field.CODEC.fieldOf("field").forGetter(Input::field),
				DensityFunction.NoiseHolder.CODEC.fieldOf("local").forGetter(Input::local)).apply(instance, Input::new)));

		@Override
		public double compute(FunctionContext context) {
			return value(field, context.blockX(), context.blockZ(), local);
		}

		@Override
		public void fillArray(double[] out, ContextProvider provider) {
			provider.fillAllDirectly(out, this);
		}

		@Override
		public DensityFunction mapAll(Visitor visitor) {
			// The noise wired to the corpse's own (RandomState's visitor), as vanilla's noises are.
			return visitor.apply(new Input(field, visitor.visitNoise(local)));
		}

		@Override
		public double minValue() {
			return -2.5;
		}

		@Override
		public double maxValue() {
			return 2.5;
		}

		@Override
		public KeyDispatchDataCodec<? extends DensityFunction> codec() {
			return CODEC;
		}
	}

	// --- Where things are on a land ---

	/** Each corpse's heart (the point of its land deepest in from the edge), found once: {x, z} of the realms. */
	private static final Map<Long, int[]> HEARTS = java.util.Collections.synchronizedMap(new java.util.HashMap<>());

	/** Corpse {@code c}'s land's heart: the point deepest in from its edge (blocks of the realms), on a coarse look over its square. */
	public static int[] heart(AstralPlanets.Corpse c) {
		return HEARTS.computeIfAbsent(c.seed(), s -> {
			int lx = landX(c.index()), lz = landZ(c.index());
			double best = -Double.MAX_VALUE;
			int[] at = {lx, lz};
			int step = Math.max(16, c.landLength() / 96);
			for (int dz = -c.landLength() / 2; dz <= c.landLength() / 2; dz += step) {
				for (int dx = -c.landLength() / 2; dx <= c.landLength() / 2; dx += step) {
					double d = depth(c, lx + dx, lz + dz);
					if (d > best) {
						best = d;
						at = new int[] {lx + dx, lz + dz};
					}
				}
			}
			return at;
		});
	}

	/**
	 * The point of corpse {@code c}'s land nearest (x, z) at least {@code in} blocks in from its edge: (x, z) itself if it is, else along the
	 * way from it to the land's heart.
	 */
	public static double[] inward(AstralPlanets.Corpse c, double x, double z, double in) {
		if (depth(c, x, z) >= in) return new double[] {x, z};
		int[] heart = heart(c);
		double dx = heart[0] - x, dz = heart[1] - z, length = Math.sqrt(dx * dx + dz * dz);
		if (length < 1) return new double[] {heart[0], heart[1]};
		// March in, a little at a time near, the depth's own step far.
		double t = 0;
		while (t < length) {
			double px = x + dx * t / length, pz = z + dz * t / length;
			double d = depth(c, px, pz);
			if (d >= in) return new double[] {px, pz};
			t += Math.max(1, Math.min(64, (in - d) * 0.5));
		}
		return new double[] {heart[0], heart[1]};
	}

	/**
	 * Where on corpse {@code c}'s land one comes down who met its shield at {@code at} in space at world day time {@code worldDay}: the land
	 * under that point of the body as it lies then (its length along x, across its face z: AstralPlanets#corpseFace), at least 48 blocks in.
	 */
	public static double[] landing(AstralPlanets.Corpse c, Vec3 at, double worldDay) {
		Vec3 rel = at.subtract(c.pos());
		Vec3 face = AstralPlanets.corpseFace(c, worldDay), across = c.axis().cross(face);
		double bx = Mth.clamp(rel.dot(c.axis()) / c.length(), -0.5, 0.5), bz = Mth.clamp(rel.dot(across) / c.length(), -0.5, 0.5);
		return inward(c, landX(c.index()) + bx * c.landLength(), landZ(c.index()) + bz * c.landLength(), 48);
	}

	/**
	 * Where in space one comes out who leaves corpse {@code c}'s land at (x, z) of the realms through its lid (or its gate) at world day
	 * time {@code worldDay}: over that point of the body as it lies then, just past its shield on its land's side.
	 */
	public static Vec3 outOver(AstralPlanets.Corpse c, double x, double z, double worldDay, double margin) {
		double bx = (x - landX(c.index())) / c.landLength(), bz = (z - landZ(c.index())) / c.landLength();
		Vec3 face = AstralPlanets.corpseFace(c, worldDay), across = c.axis().cross(face);
		Vec3 way = c.axis().scale(bx).add(across.scale(bz)).add(face.scale(0.45)).normalize();
		return c.pos().add(way.scale(c.shieldTowards(way) + margin));
	}

	/**
	 * The gate's middle over corpse {@code c}'s land (blocks of the realms; its y a little under the lid): over one end of the land, the
	 * end of its length its seed picks, a good way in from the edge.
	 */
	public static int[] gate(AstralPlanets.Corpse c) {
		// Found once by its seed (asked each tick for each player inside, and for each chunk decorated: round 1's technical review).
		return GATES.computeIfAbsent(c.seed(), s -> {
			int lx = landX(c.index()), lz = landZ(c.index());
			double sign = (c.seed() & 1) == 0 ? 1 : -1;
			double[] at = inward(c, lx + sign * c.landLength() * 0.42, lz, 160);
			return new int[] {Mth.floor(at[0]), LID_Y - 14, Mth.floor(at[1])};
		});
	}

	private static final Map<Long, int[]> GATES = java.util.Collections.synchronizedMap(new java.util.HashMap<>());

	/** The gate's ring: its radius (blocks), the opening inside it. */
	public static final int GATE_RADIUS = 9;

	/** A structure stands no nearer its land's edge than this (blocks: the biggest, a sect's grounds, clear of the cliffs). */
	public static final double STRUCTURE_IN = 320;

	/**
	 * Whether a structure may start at {@code chunk} of the corpse realms (StructurePlanetMixin, Part D's people on the corpses): on the
	 * land of a corpse with a sun (nobody lives on those adrift), {@link #STRUCTURE_IN} in from its edge.
	 */
	public static boolean mayStand(net.minecraft.world.level.ChunkPos chunk) {
		AstralPlanets.Corpse c = at(chunk.getMiddleBlockX(), chunk.getMiddleBlockZ());
		return c != null && !c.adrift() && hasLand(c.index()) && depth(c, chunk.getMiddleBlockX(), chunk.getMiddleBlockZ()) >= STRUCTURE_IN;
	}

	// --- The rot barrens and the essence hollows (the brief §7.6) ---

	/** A corpse's land is rot barrens where {@link #rot} is over this. */
	public static final double ROT_FROM = 0.7;

	/**
	 * How rotten corpse {@code c}'s land is at (x, z): a slow pattern over it and a finer one (0 to 1 about a half), more of it the more
	 * decayed the corpse (its barrens some 1% of a fresh one's land, a fifth of the most decayed's).
	 */
	public static double rot(AstralPlanets.Corpse c, int x, int z) {
		return CorpseNoise.noise2(c.seed() ^ 0x5070L, x / 640.0, z / 640.0) * 0.65 + CorpseNoise.noise2(c.seed() ^ 0x5071L, x / 170.0, z / 170.0) * 0.35
				+ (c.decay() - 0.65) * 0.3;
	}

	/** An essence hollow (the brief: where the corpse's last essence pools under a vein): its middle (blocks of the realms) and radius. */
	public record Hollow(int x, int z, int radius) {}

	/** An essence hollow lies at least this far in from its land's edge (blocks). */
	public static final double HOLLOW_IN = 300;

	private static final Map<Long, List<Hollow>> HOLLOWS = java.util.Collections.synchronizedMap(new java.util.HashMap<>());

	/**
	 * Corpse {@code c}'s essence hollows, found once by its seed: about one to every 60 square km of its land (one at least), each
	 * {@link #HOLLOW_IN} blocks in from the edge at least, not under a sea, 2,500 blocks apart at least.
	 */
	public static List<Hollow> hollows(AstralPlanets.Corpse c) {
		return HOLLOWS.computeIfAbsent(c.seed(), s -> {
			net.minecraft.util.RandomSource r = net.minecraft.util.RandomSource.create(c.seed() ^ 0x4011L);
			double length = c.landLength();
			int wanted = Math.max(1, (int) Math.round(length * length * 0.15 / 60_000_000.0));
			List<Hollow> made = new java.util.ArrayList<>();
			int lx = landX(c.index()), lz = landZ(c.index());
			for (int tries = 0; tries < 600 && made.size() < wanted; tries++) {
				int x = Mth.floor(lx + (r.nextDouble() - 0.5) * length), z = Mth.floor(lz + (r.nextDouble() - 0.5) * length);
				if (depth(c, x, z) < HOLLOW_IN || computeShape(c, x, z).continents() < 0.05) continue;
				boolean clear = true;
				for (Hollow h : made) if ((long) (h.x() - x) * (h.x() - x) + (long) (h.z() - z) * (h.z() - z) < 2500L * 2500L) clear = false;
				if (clear) made.add(new Hollow(x, z, 48 + r.nextInt(25)));
			}
			return List.copyOf(made);
		});
	}

	/** The hollow of {@code c}'s land within {@code reach} of its radius of (x, z), or null. */
	public static Hollow hollowAt(AstralPlanets.Corpse c, double x, double z, double reach) {
		for (Hollow h : hollows(c)) {
			double dx = x - h.x(), dz = z - h.z(), r = h.radius() * reach;
			if (dx * dx + dz * dz < r * r) return h;
		}
		return null;
	}

	private CorpseLand() {}
}
