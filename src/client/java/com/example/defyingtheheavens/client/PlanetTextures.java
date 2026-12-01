package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.AstralPlanets;
import com.example.defyingtheheavens.DefyingTheHeavens;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The Astral Realm's painted textures: each planet's face at the size it is seen (PlanetPainter#layers, on two threads of their own, the
 * nearest and largest first: its colours and its relief, unlit, the planet_face shader lighting them as it turns), its rings, the nebula
 * behind everything, a star's face and a soft glow. A planet keeps its best face until a sharper one is ready (no flicker as it grows
 * nearer); those not seen for a while are let go, the largest first when they take too much memory.
 */
final class PlanetTextures {
	/** Sizes a planet is painted at (width; height half that). */
	static final int[] SIZES = {128, 256, 512, 1024, 2048};
	/** Most pixels kept for planets at once (about 128 MB: each face two textures); past this, those least lately seen go. */
	private static final long BUDGET = 32_000_000L;

	/** A planet's face as painted: its colours (opaque) and its relief, glow and clouds (PlanetPainter#layers). */
	record Face(ResourceLocation colours, ResourceLocation relief) {}
	/** Unseen this long (ms), a planet's texture goes. */
	private static final long FORGET_AFTER = 45_000;

	private static final AtomicInteger THREADS = new AtomicInteger();
	private static final ThreadPoolExecutor PAINTERS = new ThreadPoolExecutor(2, 2, 30, TimeUnit.SECONDS, new PriorityBlockingQueue<>(), runnable -> {
		Thread thread = new Thread(runnable, "DTH planet painter " + THREADS.incrementAndGet());
		thread.setDaemon(true);
		thread.setPriority(Thread.MIN_PRIORITY + 1);
		return thread;
	});

	/** A planet's face as it stands. */
	private static final class Entry {
		Face face;
		int width;
		/** The width being painted now (0: none). */
		int painting;
		long seen;
	}

	private record Done(long seed, int width, PlanetPainter.Layers layers, int generation) {}

	private static final Map<Long, Entry> PLANETS = new HashMap<>();
	private static final Map<Long, ResourceLocation> RINGS = new HashMap<>();
	private static final ConcurrentLinkedQueue<Done> DONE = new ConcurrentLinkedQueue<>();
	/** Bumped when everything is let go (a new world), so paintings from before land nowhere. */
	private static volatile int generation;
	private static ResourceLocation nebula, starFace, glow;
	/** The realm seed the nebula texture is of, and the one last asked for (painted, or painting now). */
	private static long nebulaFor;
	private static volatile long nebulaAskedFor;
	private static boolean nebulaAsked;
	/** When the nebula went up to the GPU (Util#getMillis), for its fade in ({@link #nebulaFade}). */
	private static long nebulaShownAt;
	/** The nebula comes in over this long once it's painted (ms): never all at once (it lights a seventh of the sky in one frame). */
	private static final double NEBULA_FADE_MS = 2000;

	/** A nebula painted, with the seed it is of: a painting for a world since left must never become the next one's sky. */
	private record Painted(long seed, NativeImage image) {}

	private static final AtomicReference<Painted> NEBULA_DONE = new AtomicReference<>();

	/** A painting job, the one most needed first. */
	private record Job(double priority, Runnable work) implements Runnable, Comparable<Job> {
		@Override public void run() { work.run(); }

		@Override public int compareTo(Job other) { return Double.compare(other.priority, priority); }
	}

	/** The width a planet {@code pixels} across on screen should be painted at: about as many texels round its face as it shows. */
	static int widthFor(double pixels) {
		double want = pixels * 2.2;
		for (int size : SIZES) if (size >= want) return size;
		return SIZES[SIZES.length - 1];
	}

	/**
	 * The best face {@code planet} has now (null: none yet), asking for one {@code width} wide if it lacks it. {@code priority}: how much
	 * it's needed (its size on screen). Unlit, so one painting serves at every hour as the planet turns, wherever one sees it from.
	 */
	static Face planet(AstralPlanets.Planet planet, int width, double priority) {
		Entry entry = PLANETS.computeIfAbsent(planet.seed(), s -> new Entry());
		entry.seen = System.currentTimeMillis();
		if (entry.width < width && entry.painting < width) {
			// Smallest first while there is nothing at all, so something shows at once; then straight to the size wanted.
			int paint = entry.face == null && width > SIZES[2] ? SIZES[2] : width;
			entry.painting = paint;
			int gen = generation;
			PAINTERS.execute(new Job(priority + (entry.face == null ? 1e6 : 0), () -> {
				try {
					DONE.add(new Done(planet.seed(), paint, PlanetPainter.layers(planet, paint), gen));
				} catch (Throwable t) {
					DefyingTheHeavens.LOGGER.error("Painting planet {} failed", planet.name(), t);
				}
			}));
		}
		return entry.face;
	}

	/** Dev only (PlanetDraw#devPaintedLight): each planet's face lit as the painter lights it, painted here and now, kept by seed and width. */
	private static final Map<Long, ResourceLocation> DEV_LIT = new HashMap<>();
	private static final Map<Long, Integer> DEV_LIT_WIDTH = new HashMap<>();

	/** Dev only: {@code planet}'s face lit from {@code sun} (PlanetPainter#paint, in space's axes as before the planets turned), at least {@code width}. */
	static ResourceLocation devLitPainting(AstralPlanets.Planet planet, net.minecraft.world.phys.Vec3 sun, int width) {
		Integer has = DEV_LIT_WIDTH.get(planet.seed());
		if (has != null && has >= width) return DEV_LIT.get(planet.seed());
		ResourceLocation old = DEV_LIT.get(planet.seed());
		ResourceLocation id = register("astral/devlit_" + Long.toHexString(planet.seed()) + "_" + width, PlanetPainter.paint(planet, sun, width));
		if (old != null) Minecraft.getInstance().getTextureManager().release(old);
		DEV_LIT.put(planet.seed(), id);
		DEV_LIT_WIDTH.put(planet.seed(), width);
		return id;
	}

	/** {@code planet}'s rings (painted at once: a strip). */
	static ResourceLocation rings(AstralPlanets.Planet planet, PlanetLooks.Look look) {
		return RINGS.computeIfAbsent(planet.seed(), seed -> register("astral/rings_" + Long.toHexString(seed), PlanetPainter.rings(planet, look)));
	}

	/** The nebula behind everything, for this realm's seed (painted on a painter thread; null until it's ready). */
	static ResourceLocation nebula(long seed) {
		if (nebula != null && nebulaFor == seed) return nebula;
		Painted ready = NEBULA_DONE.getAndSet(null);
		if (ready != null) {
			if (ready.seed() == seed) {
				if (nebula != null) Minecraft.getInstance().getTextureManager().release(nebula);
				nebula = register("astral/nebula_" + Long.toHexString(seed), ready.image());
				nebulaFor = seed;
				nebulaShownAt = net.minecraft.Util.getMillis();
				return nebula;
			}
			ready.image().close(); // painted for another realm (a world left while it was painting)
		}
		if (!nebulaAsked || nebulaAskedFor != seed) {
			nebulaAsked = true;
			nebulaAskedFor = seed;
			// The Astral Realm's own sky is the calm one (the Astral brief's Part B); other realms' (the Great Void's, the small worlds') keep theirs.
			AstralPlanets astral = AstralPlanets.get();
			boolean calm = astral != null && astral.seed() == seed;
			PAINTERS.execute(new Job(2e6, () -> {
				try {
					NativeImage image = PlanetPainter.nebula(seed, 2048, calm);
					if (seed != nebulaAskedFor) {
						image.close();
						return;
					}
					Painted old = NEBULA_DONE.getAndSet(new Painted(seed, image));
					if (old != null) old.image().close();
				} catch (Throwable t) {
					DefyingTheHeavens.LOGGER.error("Painting the nebula failed", t);
				}
			}));
		}
		return null;
	}

	/**
	 * How far the nebula has come in (0 to 1) since its painting went up: it fades in over {@link #NEBULA_FADE_MS} rather than lighting the
	 * whole sky in one frame (Checkpoint B's pack-on fly-in: painted a few seconds into the session, it popped in, the frame's light
	 * doubling). Whole once it's been there that long, and at once when it was already painted on arrival.
	 */
	static float nebulaFade() {
		if (nebula == null) return 0;
		double t = Math.min(1, Math.max(0, (net.minecraft.Util.getMillis() - nebulaShownAt) / NEBULA_FADE_MS));
		return (float) (t * t * (3 - 2 * t));
	}

	static ResourceLocation starFace() {
		if (starFace == null) starFace = register("astral/star_face", PlanetPainter.starFace());
		return starFace;
	}

	static ResourceLocation glow() {
		if (glow == null) glow = register("astral/glow", PlanetPainter.glow());
		return glow;
	}

	/** Each frame, on the render thread: what the painters finished goes up to the GPU, and what's long unseen goes. */
	static void frame() {
		Done done;
		while ((done = DONE.poll()) != null) {
			if (done.generation != generation) {
				done.layers.close();
				continue;
			}
			Entry entry = PLANETS.get(done.seed);
			if (entry == null || done.width <= entry.width) {
				done.layers.close();
				if (entry != null && entry.painting == done.width) entry.painting = 0;
				continue;
			}
			Face old = entry.face;
			String name = "astral/planet_" + Long.toHexString(done.seed) + "_" + done.width;
			entry.face = new Face(register(name, done.layers.face()), register(name + "_relief", done.layers.relief()));
			entry.width = done.width;
			if (entry.painting == done.width) entry.painting = 0;
			if (old != null) release(old);
		}
		long now = System.currentTimeMillis();
		long pixels = 0;
		for (Iterator<Map.Entry<Long, Entry>> it = PLANETS.entrySet().iterator(); it.hasNext(); ) {
			Entry entry = it.next().getValue();
			if (now - entry.seen > FORGET_AFTER && entry.painting == 0) {
				if (entry.face != null) release(entry.face);
				it.remove();
				continue;
			}
			pixels += (long) entry.width * entry.width; // its two textures, each half as high as wide
		}
		if (pixels > BUDGET) shrink(pixels);
	}

	private static void release(Face face) {
		var textures = Minecraft.getInstance().getTextureManager();
		textures.release(face.colours());
		textures.release(face.relief());
	}

	/** Over the budget: the least lately seen go first. */
	private static void shrink(long pixels) {
		java.util.List<Map.Entry<Long, Entry>> all = new java.util.ArrayList<>(PLANETS.entrySet());
		all.sort((a, b) -> Long.compare(a.getValue().seen, b.getValue().seen));
		for (Map.Entry<Long, Entry> e : all) {
			if (pixels <= BUDGET * 3 / 4) break;
			Entry entry = e.getValue();
			if (entry.face == null || entry.painting != 0) continue;
			pixels -= (long) entry.width * entry.width;
			release(entry.face);
			PLANETS.remove(e.getKey());
		}
	}

	private static ResourceLocation register(String path, NativeImage image) {
		DynamicTexture texture = new DynamicTexture(image);
		texture.setFilter(true, false);
		ResourceLocation id = DefyingTheHeavens.id(path);
		Minecraft.getInstance().getTextureManager().register(id, texture);
		return id;
	}

	/** Leaving the world: every painted texture goes. */
	static void clear() {
		generation++;
		var textures = Minecraft.getInstance().getTextureManager();
		for (Entry entry : PLANETS.values()) if (entry.face != null) release(entry.face);
		for (ResourceLocation id : RINGS.values()) textures.release(id);
		for (ResourceLocation id : DEV_LIT.values()) textures.release(id);
		PLANETS.clear();
		RINGS.clear();
		DEV_LIT.clear();
		DEV_LIT_WIDTH.clear();
		Done done;
		while ((done = DONE.poll()) != null) done.layers.close();
		if (nebula != null) textures.release(nebula);
		nebula = null;
		nebulaAsked = false;
		Painted pending = NEBULA_DONE.getAndSet(null);
		if (pending != null) pending.image().close();
	}

	private PlanetTextures() {}
}
