package com.example.defyingtheheavens;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A Decaying Corpse Realm's body (the Astral brief's Part F, §7.3 and §7.4): a few smooth parts by its kind, in its own frame (x along its
 * length from -0.5 to 0.5, y its land's up, z across), the same for the body seen from space (client CorpseDraw, which builds its mesh
 * from them) and for its land (CorpseLand: the land is the body's top face, each part's shadow from above a part of it, shaped by what
 * the part is to the land: its {@link Role}). A few shapes only the land has: a finger's ring lake, a rib cage's hollow, the creases of a
 * hand and the channels of a thigh bone and a spine ({@link #landOnly}).
 */
public final class CorpseShape {
	/**
	 * What a part is to the land on it (the brief §7.3): a joint's or a membrane's plain, a knuckle's or a spar's ridge, a knob's highland,
	 * a palm's basin, a sunken sea, a river's channel (the land's own, under its others).
	 */
	public enum Role { PLAIN, RIDGE, HIGHLAND, BASIN, SEA, CHANNEL }

	/** A part of the body. */
	public sealed interface Part permits Capsule, Ellipsoid, Membrane, Ring {
		Role role();
	}

	/** A tapered capsule from a (radius ra) to b (radius rb), its ends rounded: a joint, a shaft, a rib, a spar. */
	public record Capsule(float ax, float ay, float az, float bx, float by, float bz, float ra, float rb, Role role) implements Part {}

	/** An ellipsoid (a ball when its half-widths are one): a knuckle, a knob, a palm, a hull. */
	public record Ellipsoid(float cx, float cy, float cz, float rx, float ry, float rz, Role role) implements Part {}

	/** A membrane between a wing's root and two spars' joints ({3: x, y, z}) and tips ({0: x, y, z}). */
	public record Membrane(float rx, float ry, float rz, float[] one, float[] two, Role role) implements Part {}

	/** A ring on the land (a ring lake): its middle, radius and half-width, across the land (x, z). The land's own (no body). */
	public record Ring(float cx, float cz, float radius, float half, Role role) implements Part {}

	/** A body's parts, made once per corpse (by its seed). */
	private static final java.util.Map<Long, Body> BODIES = Collections.synchronizedMap(new java.util.HashMap<>());

	/** A corpse's parts: those of its body (in the order its mesh is built) and those only its land has. */
	public record Body(List<Part> body, List<Part> landOnly) {}

	/** {@code corpse}'s parts. */
	public static Body of(AstralPlanets.Corpse corpse) {
		return BODIES.computeIfAbsent(corpse.seed(), s -> build(corpse));
	}

	/** The land's own seas that are a body's floor (a rib cage's hollow): drawn with its body, though the land takes their whole shadow. */
	public static List<Ellipsoid> floors(AstralPlanets.Corpse corpse) {
		List<Ellipsoid> out = new ArrayList<>();
		for (Part p : of(corpse).landOnly()) if (p instanceof Ellipsoid e && e.role() == Role.SEA) out.add(e);
		return out;
	}

	private static final java.util.Map<Long, Double> ACROSS = Collections.synchronizedMap(new java.util.HashMap<>());

	/** The shield's reach along a body's length either way from its middle (its lengths: AstralPlanets.Corpse#shield). */
	public static final double SHIELD_ALONG = 0.62;
	/** The room the shield leaves round the body (its lengths). */
	private static final double SHIELD_ROOM = 0.06;

	/**
	 * {@code corpse}'s shield's radius (in its lengths): the shield a capsule round the body's length, its straight stretch to
	 * {@link #SHIELD_ALONG} less this either way, its ends rounded, so it reaches no farther along than SHIELD_ALONG; the radius the least
	 * that holds every part (each part's balls: a capsule's ends, an ellipsoid's bounding ball, a membrane's corners), a little room round
	 * them. A body curled far from its line (a horn) makes it a ball.
	 */
	public static double across(AstralPlanets.Corpse corpse) {
		return ACROSS.computeIfAbsent(corpse.seed(), s -> {
			// Each part's balls: {along, out from the length's line, radius}.
			List<double[]> balls = new ArrayList<>();
			for (Part p : of(corpse).body()) {
				if (p instanceof Capsule k) {
					balls.add(new double[] {k.ax(), Math.hypot(k.ay(), k.az()), k.ra()});
					balls.add(new double[] {k.bx(), Math.hypot(k.by(), k.bz()), k.rb()});
				} else if (p instanceof Ellipsoid e) {
					balls.add(new double[] {e.cx(), Math.hypot(e.cy(), e.cz()), Math.max(e.rx(), Math.max(e.ry(), e.rz()))});
				} else if (p instanceof Membrane m) {
					balls.add(new double[] {m.rx(), Math.hypot(m.ry(), m.rz()), 0});
					for (float[] spar : new float[][] {m.one(), m.two()}) {
						balls.add(new double[] {spar[0], Math.hypot(spar[1], spar[2]), 0});
						balls.add(new double[] {spar[3], Math.hypot(spar[4], spar[5]), 0});
					}
				}
			}
			// The least radius that holds them, its straight stretch shortening as it grows (each step no smaller than the last).
			double radius = 0;
			for (double[] b : balls) radius = Math.max(radius, b[1] + b[2]);
			for (int step = 0; step < 24 && radius < SHIELD_ALONG; step++) {
				double straight = SHIELD_ALONG - radius, need = 0;
				for (double[] b : balls) need = Math.max(need, Math.hypot(Math.max(0, Math.abs(b[0]) - straight), b[1]) + b[2]);
				if (need <= radius + 1e-6) break;
				radius = need;
			}
			return Math.min(SHIELD_ALONG, radius + SHIELD_ROOM);
		});
	}

	private static Body build(AstralPlanets.Corpse corpse) {
		List<Part> body = new ArrayList<>(), land = new ArrayList<>();
		RandomSource r = RandomSource.create(corpse.seed() ^ 0x5BAAEL);
		switch (corpse.kind()) {
			case FINGER -> {
				// Three joints in a row, curling a little, on knuckles; the nail's end rounded. The joints the land's plains, the knuckles its
				// ridges; round the first joint (the one a ring was worn on for ages) a ring lake.
				float curl = 0.02f + r.nextFloat() * 0.04f;
				body.add(new Capsule(-0.50f, 0, 0, -0.14f, curl * 0.5f, 0, 0.088f, 0.078f, Role.PLAIN));
				body.add(new Ellipsoid(-0.125f, curl * 0.6f, 0, 0.097f, 0.097f, 0.097f, Role.RIDGE));
				body.add(new Capsule(-0.11f, curl * 0.7f, 0, 0.17f, curl * 1.6f, 0, 0.077f, 0.068f, Role.PLAIN));
				body.add(new Ellipsoid(0.185f, curl * 1.7f, 0, 0.083f, 0.083f, 0.083f, Role.RIDGE));
				body.add(new Capsule(0.20f, curl * 1.9f, 0, 0.47f, curl * 3.4f - 0.01f, 0, 0.066f, 0.046f, Role.PLAIN));
				// Well inside the joint's land (some 0.05 of the length each side of its line, after the inset): round 1's had the ring past it.
				land.add(new Ring(-0.33f, 0, 0.028f, 0.007f, Role.SEA));
			}
			case THIGH -> {
				// A long shaft, bowed a little, a great knob at each end: two condyles at one, the head on its neck at the other. The shaft the
				// land's plain, the knobs its highlands, the marrow channel a rift with a river down the shaft's length.
				// The shaft runs on in between the two condyles (inside them in space: unseen), so each knob's land meets the shaft's some 0.013
				// of the length deep (77 blocks on the shortest land) and no bay (CorpseLand#bite, up to 24 in) can cut a knob off. Part F's
				// round 3 technical review: from -0.36 the smaller condyle hung on a neck 15 blocks deep at 6,000, cut off on one land in six.
				body.add(new Capsule(-0.40f, 0, 0, 0.0f, 0.012f, 0, 0.058f, 0.052f, Role.PLAIN));
				body.add(new Capsule(0.0f, 0.012f, 0, 0.36f, 0, 0, 0.052f, 0.062f, Role.PLAIN));
				body.add(new Ellipsoid(-0.42f, -0.01f, 0.065f, 0.105f, 0.105f, 0.105f, Role.HIGHLAND));
				body.add(new Ellipsoid(-0.42f, -0.01f, -0.065f, 0.098f, 0.098f, 0.098f, Role.HIGHLAND));
				body.add(new Ellipsoid(0.33f, 0.02f, -0.06f, 0.075f, 0.075f, 0.075f, Role.HIGHLAND));
				body.add(new Capsule(0.34f, 0.0f, 0.0f, 0.42f, 0.03f, 0.07f, 0.06f, 0.055f, Role.RIDGE));
				body.add(new Ellipsoid(0.44f, 0.035f, 0.085f, 0.095f, 0.095f, 0.095f, Role.HIGHLAND));
				land.add(new Capsule(-0.34f, 0, 0, 0.32f, 0, 0, 0.004f, 0.004f, Role.CHANNEL));
			}
			case HAND -> {
				// A cupped hand, palm up: a broad flat palm (its basin), the knuckles' bar across its top and its heel at the wrist; four
				// fingers spreading from the knuckles, each of three bones with a knuckle at each joint, curling up a little toward their tips;
				// the thumb from the palm's side, two bones and a knuckle. The fingers the land's ridges, the palm its basin, its creases
				// rivers. (Round 1's review: a round palm with five straight sticks read as a jellyfish or a shuttlecock.)
				// Every part's land (its top face, drawn in by INSET) meets the palm's or the bar's, so the land is one piece (round 2's
				// technical review: the bar, the heel and the thumb stood clear of the palm, four islands, the gate on one the palm couldn't
				// reach): the bar and the heel overlap the palm's land, the fingers' roots the bar's, the thumb's root the palm's.
				body.add(new Ellipsoid(-0.21f, 0, 0, 0.17f, 0.04f, 0.16f, Role.BASIN));
				body.add(new Capsule(-0.10f, 0.012f, -0.15f, -0.10f, 0.012f, 0.15f, 0.05f, 0.05f, Role.RIDGE));
				body.add(new Capsule(-0.32f, 0.004f, -0.09f, -0.32f, 0.004f, 0.09f, 0.048f, 0.048f, Role.PLAIN));
				float[] spread = {-0.30f, -0.10f, 0.08f, 0.26f};
				float[] reach = {0.40f, 0.46f, 0.44f, 0.36f};
				float[] share = {0.45f, 0.30f, 0.25f};
				float[] radius = {0.033f, 0.026f, 0.02f, 0.014f};
				for (int f = 0; f < 4; f++) {
					float a = spread[f] + (r.nextFloat() - 0.5f) * 0.06f, len = reach[f];
					float x0 = -0.08f, y0 = 0.012f, z0 = (f - 1.5f) * 0.095f;
					float lx = x0, ly = y0, lz = z0, along = 0;
					for (int bone = 0; bone < 3; bone++) {
						along += share[bone];
						float bx = Math.min(0.49f, x0 + (float) Math.cos(a) * len * along), by = y0 + 0.07f * along * along;
						float bz = z0 + (float) Math.sin(a) * len * along;
						body.add(new Capsule(lx, ly, lz, bx, by, bz, radius[bone], radius[bone + 1], Role.RIDGE));
						if (bone < 2) body.add(new Ellipsoid(bx, by, bz, radius[bone + 1] * 1.45f, radius[bone + 1] * 1.3f, radius[bone + 1] * 1.45f, Role.RIDGE));
						lx = bx;
						ly = by;
						lz = bz;
					}
				}
				body.add(new Capsule(-0.25f, 0.004f, -0.06f, -0.15f, 0.02f, -0.28f, 0.042f, 0.034f, Role.RIDGE));
				body.add(new Ellipsoid(-0.15f, 0.02f, -0.28f, 0.047f, 0.04f, 0.047f, Role.RIDGE));
				body.add(new Capsule(-0.15f, 0.02f, -0.28f, -0.03f, 0.05f, -0.38f, 0.032f, 0.02f, Role.RIDGE));
				land.add(new Capsule(-0.36f, 0, -0.10f, -0.08f, 0, 0.12f, 0.003f, 0.003f, Role.CHANNEL));
				land.add(new Capsule(-0.30f, 0, 0.14f, -0.06f, 0, -0.06f, 0.003f, 0.003f, Role.CHANNEL));
			}
			case RIBS -> {
				// A rib cage lying on its back like a ship's hull: the spine its keel along the bottom, rib pairs arching up and out from it
				// and a little in again at their tops, swept back as they rise, the middle ones the widest; between them, on the hollow's
				// floor, its sunken sea. The ribs the land's ridges, the floor its sea. (Round 1's review: ribs hanging straight down from a
				// bar along the top read as a comb or a fish bone.)
				// (Round 2's visual review: thin ribs hooked in at their tips read as a beetle's legs: thicker now, their tips rising out.)
				// (Round 6's visual review: six thick ribs of one span over the sea's oval, the end ones far past its narrowing shore, read as a
				// tortoise's plated shell with legs. Now nine pairs, thinner, each as wide as the sea where it stands and a little more (the
				// middle ones the longest, as a cage's), arching up from the keel and curling back in over the sea, their tips inside its shore.)
				body.add(new Capsule(-0.47f, -0.10f, 0, 0.47f, -0.10f, 0, 0.05f, 0.045f, Role.RIDGE));
				int pairs = 9;
				for (int k = 0; k < pairs; k++) {
					float px = -0.34f + k * 0.68f / (pairs - 1);
					float size = Math.max(0.08f, 0.2f * (float) Math.sqrt(Math.max(0, 1 - (px / 0.40f) * (px / 0.40f))) + 0.02f);
					for (int side = -1; side <= 1; side += 2) {
						float lastX = px, lastY = -0.10f, lastZ = 0;
						int segments = 6;
						for (int s = 1; s <= segments; s++) {
							double t = s / (double) segments * Math.PI * 0.74;
							float xx = px - s * 0.012f, yy = -0.10f + (float) (1 - Math.cos(t)) * size * 0.62f, zz = side * (float) Math.sin(t) * size;
							body.add(new Capsule(lastX, lastY, lastZ, xx, yy, zz, 0.026f - s * 0.0015f, 0.025f - s * 0.0015f, Role.RIDGE));
							lastX = xx;
							lastY = yy;
							lastZ = zz;
						}
					}
				}
				// The hollow's floor: the land's own (its whole shadow its sea), drawn as the floor in space and under the land's edge
				// (CorpseDraw, CorpseFlank: #floors).
				land.add(new Ellipsoid(0, -0.05f, 0, 0.40f, 0.035f, 0.2f, Role.SEA));
			}
			case SPINE -> {
				// Vertebrae in a slight S, smaller toward one end, each with its spine and wings of bone: the vertebrae the land's plateaus,
				// their wings its plains, the spinal channel a river through them.
				int count = 9;
				for (int k = 0; k < count; k++) {
					float t = k / (count - 1f), px = -0.45f + t * 0.90f, py = (float) Math.sin(t * Math.PI * 2) * 0.03f;
					float size = 0.075f - t * 0.03f;
					// Long enough that each one's land meets the next's (round 2's technical review: the smallest stood clear, an island).
					body.add(new Capsule(px - size * 0.75f, py, 0, px + size * 0.75f, py, 0, size, size * 0.95f, Role.HIGHLAND));
					body.add(new Capsule(px, py + size * 0.6f, 0, px - size * 0.5f, py + size * 2.0f, 0, size * 0.32f, size * 0.18f, Role.RIDGE));
					body.add(new Capsule(px, py, size * 0.5f, px, py - size * 0.1f, size * 1.6f, size * 0.26f, size * 0.16f, Role.PLAIN));
					body.add(new Capsule(px, py, -size * 0.5f, px, py - size * 0.1f, -size * 1.6f, size * 0.26f, size * 0.16f, Role.PLAIN));
				}
				land.add(new Capsule(-0.47f, 0, 0, 0.47f, 0, 0, 0.004f, 0.004f, Role.CHANNEL));
			}
			case HORN -> {
				// A long curving cone rising to a point: the land low and broad at its root, rising to a ridge, highland at its tip. Its curve
				// laid about the line from its root to its tip (its length's line), so its shield, a capsule round that line, fits it (round 3's
				// visual review: curled up off its line, the horn's shield was a great ball, the horn a crescent planet from its dark side). Its
				// root from -0.48, so its broad end lies inside the shield's reach along its length (#SHIELD_ALONG: from -0.5 it reached 0.626,
				// and #across, unable to hold it, grew the shield's radius at every step it took).
				float bend = 0.18f + r.nextFloat() * 0.16f;
				int steps = 14;
				float lastX = -0.48f, lastY = 0;
				for (int s = 1; s <= steps; s++) {
					float t = s / (float) steps;
					float xx = -0.48f + 0.98f * t, yy = bend * t * (t - 1);
					Role role = t <= 0.45f ? Role.PLAIN : t <= 0.75f ? Role.RIDGE : Role.HIGHLAND;
					body.add(new Capsule(lastX, lastY, 0, xx, yy, 0, 0.12f * (1 - (s - 1) / (float) steps) + 0.006f, 0.12f * (1 - t) + 0.004f, role));
					lastX = xx;
					lastY = yy;
				}
			}
			case WING -> {
				// Bone spars fanning from a root, the membranes between them: the spars the land's ridges, the membranes its plains.
				// The spars stand proud of the membranes (round 2's visual review: a flat green fan, hair-thin spars, no bone to be seen),
				// the leading one heaviest.
				int spars = 5;
				float[][] tips = new float[spars][];
				for (int k = 0; k < spars; k++) {
					float a = -0.55f + k * 1.1f / (spars - 1), heavy = k == 0 ? 1.35f : 1f;
					float ex = -0.46f + (float) Math.cos(a) * 0.95f, ez = (float) Math.sin(a) * 0.62f;
					float mx = -0.46f + (ex + 0.46f) * 0.5f, mz = ez * 0.5f;
					body.add(new Capsule(-0.46f, 0.02f, 0, mx, 0.04f, mz, 0.052f * heavy, 0.04f * heavy, Role.RIDGE));
					body.add(new Ellipsoid(mx, 0.04f, mz, 0.046f * heavy, 0.046f * heavy, 0.046f * heavy, Role.RIDGE));
					body.add(new Capsule(mx, 0.04f, mz, Math.min(0.49f, ex), 0.02f, ez, 0.036f * heavy, 0.018f * heavy, Role.RIDGE));
					tips[k] = new float[] {Math.min(0.49f, ex), 0.0f, ez, mx, 0.02f, mz};
				}
				for (int k = 0; k + 1 < spars; k++) body.add(new Membrane(-0.46f, 0, 0, tips[k], tips[k + 1], Role.PLAIN));
			}
		}
		return new Body(List.copyOf(body), List.copyOf(land));
	}

	// --- From above (the land's map) ---

	/**
	 * How far inside part {@code p}'s shadow from above (x, z) of the body's frame lies (in the body's lengths: + inside, - outside), and
	 * for a channel or a ring how far from its line (the same: + within its half-width).
	 */
	public static double depth(Part p, double x, double z) {
		if (p instanceof Capsule c) {
			double dx = c.bx() - c.ax(), dz = c.bz() - c.az();
			double len2 = dx * dx + dz * dz;
			double t = len2 < 1e-12 ? 0 : Mth.clamp(((x - c.ax()) * dx + (z - c.az()) * dz) / len2, 0, 1);
			double px = c.ax() + dx * t - x, pz = c.az() + dz * t - z;
			// A capsule standing up out of the land (a spine's process) casts its fuller end's shadow.
			double radius = len2 < 1e-12 ? Math.max(c.ra(), c.rb()) : Mth.lerp(t, c.ra(), c.rb());
			return radius - Math.sqrt(px * px + pz * pz);
		}
		if (p instanceof Ellipsoid e) {
			double ux = (x - e.cx()) / e.rx(), uz = (z - e.cz()) / e.rz();
			return (1 - Math.sqrt(ux * ux + uz * uz)) * Math.min(e.rx(), e.rz());
		}
		if (p instanceof Membrane m) {
			double best = Double.NEGATIVE_INFINITY;
			float[][] tris = {{m.rx(), m.rz(), m.two()[3], m.two()[5], m.one()[3], m.one()[5]},
					{m.one()[3], m.one()[5], m.two()[3], m.two()[5], m.two()[0], m.two()[2]},
					{m.one()[3], m.one()[5], m.two()[0], m.two()[2], m.one()[0], m.one()[2]}};
			for (float[] t : tris) best = Math.max(best, triangle(t, x, z));
			return best;
		}
		Ring ring = (Ring) p;
		double d = Math.sqrt((x - ring.cx()) * (x - ring.cx()) + (z - ring.cz()) * (z - ring.cz()));
		return ring.half() - Math.abs(d - ring.radius());
	}

	/**
	 * How much of a round part's half-width its land leaves to its flank: the land is the body's top face, not its whole shadow, so past the
	 * land's edge the bone curves away beneath, seen from the edge (the brief §7.5; Part F's first land takes: with the land the whole shadow
	 * the body's widest lay straight under the cliffs, out of sight). At 0.4 the edge stands a fifth of the part's radius under its top.
	 */
	public static final double INSET = 0.4;

	/** {@link #depth} of the land on part {@code p}: its top face (a round part's shadow drawn in by {@link #INSET} of its half-width). */
	public static double landDepth(Part p, double x, double z) {
		if (p instanceof Capsule c) {
			double dx = c.bx() - c.ax(), dz = c.bz() - c.az();
			double len2 = dx * dx + dz * dz;
			double t = len2 < 1e-12 ? 0 : Mth.clamp(((x - c.ax()) * dx + (z - c.az()) * dz) / len2, 0, 1);
			double px = c.ax() + dx * t - x, pz = c.az() + dz * t - z;
			double radius = len2 < 1e-12 ? Math.max(c.ra(), c.rb()) : Mth.lerp(t, c.ra(), c.rb());
			return radius * (1 - INSET) - Math.sqrt(px * px + pz * pz);
		}
		if (p instanceof Ellipsoid e) {
			double ux = (x - e.cx()) / e.rx(), uz = (z - e.cz()) / e.rz();
			return (1 - INSET - Math.sqrt(ux * ux + uz * uz)) * Math.min(e.rx(), e.rz());
		}
		return depth(p, x, z);
	}

	/** How far inside triangle {@code t} ({x0, z0, x1, z1, x2, z2}) (x, z) lies: + inside (to its nearest edge), - outside. */
	private static double triangle(float[] t, double x, double z) {
		double nearest = Double.MAX_VALUE;
		boolean inside = true;
		double area = (t[2] - t[0]) * (t[5] - t[1]) - (t[3] - t[1]) * (t[4] - t[0]);
		for (int i = 0; i < 3; i++) {
			double ax = t[i * 2], az = t[i * 2 + 1], bx = t[(i + 1) % 3 * 2], bz = t[(i + 1) % 3 * 2 + 1];
			double cross = (bx - ax) * (z - az) - (bz - az) * (x - ax);
			if (cross * area < 0) inside = false;
			double dx = bx - ax, dz = bz - az, len2 = dx * dx + dz * dz;
			double s = len2 < 1e-12 ? 0 : Mth.clamp(((x - ax) * dx + (z - az) * dz) / len2, 0, 1);
			double px = ax + dx * s - x, pz = az + dz * s - z;
			nearest = Math.min(nearest, Math.sqrt(px * px + pz * pz));
		}
		return inside ? nearest : -nearest;
	}

	/** Whether part {@code p} makes land where it lies (a channel or a ring shapes the land under others but makes none of its own). */
	public static boolean makesLand(Part p) {
		return !(p instanceof Ring) && p.role() != Role.CHANNEL;
	}

	/** How far across the body's frame its parts reach from above: {minX, maxX, minZ, maxZ} (in its lengths). */
	public static float[] reach(Body body) {
		float[] out = {Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE};
		for (List<Part> parts : List.of(body.body(), body.landOnly())) {
			for (Part p : parts) {
				if (!makesLand(p)) continue;
				if (p instanceof Capsule c) {
					float r = Math.max(c.ra(), c.rb());
					out[0] = Math.min(out[0], Math.min(c.ax(), c.bx()) - r);
					out[1] = Math.max(out[1], Math.max(c.ax(), c.bx()) + r);
					out[2] = Math.min(out[2], Math.min(c.az(), c.bz()) - r);
					out[3] = Math.max(out[3], Math.max(c.az(), c.bz()) + r);
				} else if (p instanceof Ellipsoid e) {
					out[0] = Math.min(out[0], e.cx() - e.rx());
					out[1] = Math.max(out[1], e.cx() + e.rx());
					out[2] = Math.min(out[2], e.cz() - e.rz());
					out[3] = Math.max(out[3], e.cz() + e.rz());
				} else if (p instanceof Membrane m) {
					for (float[] q : new float[][] {{m.rx(), m.rz()}, {m.one()[0], m.one()[2]}, {m.one()[3], m.one()[5]}, {m.two()[0], m.two()[2]}, {m.two()[3], m.two()[5]}}) {
						out[0] = Math.min(out[0], q[0]);
						out[1] = Math.max(out[1], q[0]);
						out[2] = Math.min(out[2], q[1]);
						out[3] = Math.max(out[3], q[1]);
					}
				}
			}
		}
		return out;
	}

	private CorpseShape() {}
}
