package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.DefyingTheHeavens;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;

/**
 * The corpses' bone, as a face to lay over them (the flank under a land's edge, CorpseFlank; the body in space, CorpseDraw): old ivory
 * with a fine grain and fibres along its length, weathered as long bone weathers: fissures running with its grain (along the texture's
 * u, the length of what it's laid on), hairline cracks between, in old dark umber; and beside it its corpse-light, the same cracks as a
 * glow ({@link #glow}: white, its alpha the cracks', laid over with added light in cold teal). Its stains are laid where it lies, none in
 * the tile (CorpseFlank#corner, CorpseDraw's mesh), so they never repeat; its cracks run crooked; and over all the flank a finer crazing
 * ({@link #fine}: plain close to, a faint even grey far off). Made once, tiling every way, mipmapped so it doesn't glitter far off. Round 2's visual review of Part F: the flank a
 * smooth sand dune by day, the bodies clean bone with no cracks or stains. Round 4's: a web of even plates with grey bands round them and
 * stains repeating in rows to the horizon, it read "more as dried mud than as bone".
 */
final class BoneFace {
	/** Texels a side of the bone's face and its glow: two to a block where the flank lays a tile every 256 blocks (CorpseFlank#TILE). */
	private static final int SIZE = 512;
	/** Texels a side of the crazing laid over the flank ({@link #fine}: a tile every 32 blocks, eight texels to a block). */
	private static final int FINE = 256;
	/** Texels a side of the coarse face the bodies wear in space ({@link #coarse}: a tile some two thirds of a body's length). */
	private static final int COARSE = 256;
	private static ResourceLocation bone, glow, fine, coarse, coarseGlow;

	/** The bone's face (its colour: multiply it by the light). */
	static ResourceLocation bone() {
		make();
		return bone;
	}

	/** Its cracks' glow (white, its alpha the cracks'). */
	static ResourceLocation glow() {
		make();
		return glow;
	}

	/** A fine crazing of the bone's surface (its colour the cracks': white a line, black none; laid over darkening by it: CorpseFlank). */
	static ResourceLocation fine() {
		make();
		return fine;
	}

	/**
	 * The bone's face as it reads from space (CorpseDraw; round 6's visual review: from space the bone clean, no cracks or rot stains at
	 * any size it's seen at): a handful of bold dark fissures, crooked, and large dark rot stains, soft-edged; white elsewhere (laid over the
	 * bone darkening by its colour).
	 */
	static ResourceLocation coarse() {
		make();
		return coarse;
	}

	/**
	 * Its bold fissures' corpse-light: the fissures and a soft halo round them, as light seeping from them and pooling (round 6's visual
	 * review: the corpse-light an even tint and an edge, not a mist from cracks); its strength in its colour (white the most), its alpha
	 * whole, so vanilla's cut of a faint alpha never breaks it.
	 */
	static ResourceLocation coarseGlow() {
		make();
		return coarseGlow;
	}

	/** The GL textures already set up (#prepare): their mipmaps made once, not at each draw (round 3's technical review, N15). */
	private static final java.util.Set<Integer> PREPARED = new java.util.HashSet<>();

	/**
	 * Bound and, the first time, set up to tile, its mipmaps made (DynamicTexture uploads none) and filtered across as well as along (seen
	 * edge on far off, the flank's cracks broke into dotted rows: round 3's visual review), before it's drawn.
	 */
	static void prepare(ResourceLocation id) {
		int gl = Minecraft.getInstance().getTextureManager().getTexture(id).getId();
		GlStateManager._bindTexture(gl);
		if (!PREPARED.add(gl)) return;
		GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
		GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
		GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 7);
		GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LOD, 7);
		GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
		GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
		GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
		if (org.lwjgl.opengl.GL.getCapabilities().GL_EXT_texture_filter_anisotropic) {
			float most = GL11.glGetFloat(org.lwjgl.opengl.EXTTextureFilterAnisotropic.GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT);
			GL11.glTexParameterf(GL11.GL_TEXTURE_2D, org.lwjgl.opengl.EXTTextureFilterAnisotropic.GL_TEXTURE_MAX_ANISOTROPY_EXT, Math.min(8, most));
		}
	}

	private static void make() {
		var textures = Minecraft.getInstance().getTextureManager();
		if (bone != null && glow != null && fine != null && coarse != null && coarseGlow != null && textures.getTexture(bone) instanceof DynamicTexture
				&& textures.getTexture(fine) instanceof DynamicTexture && textures.getTexture(coarse) instanceof DynamicTexture) return;
		NativeImage face = new NativeImage(NativeImage.Format.RGBA, SIZE, SIZE, false), light = new NativeImage(NativeImage.Format.RGBA, SIZE, SIZE, false);
		long seed = 0xB0E_FACEL;
		// The fissures: a tiling web whose cells run long along the bone's length (its distances along u shrunk to 0.35), some 40 to a
		// tile; the hairlines between them a finer web each way, some 220.
		Web fissures = new Web(points(seed, 40, SIZE), SIZE, 0.35), hairlines = new Web(points(seed ^ 0x5EEDL, 220, SIZE), SIZE, 1);
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				double grain = noise(seed ^ 1, x, y, 64, 64, SIZE) * 0.6 + noise(seed ^ 2, x, y, 16, 16, SIZE) * 0.4;
				// Its fibres: faint long streaks along its length.
				double fibre = noise(seed ^ 6, x, y, 6, 140, SIZE) - 0.5;
				// (No stains in the tile itself: they're laid where it lies, so they never repeat; round 5's first takes, the faint ones left here
				// showed in rows to the horizon.)
				// The cracks run crooked, as cracks do (a web's straight edges read as flagstones: round 5's first takes): looked up through
				// a slow wander of some 5 texels each way (gentle enough never to fold a crack back on itself: at 9, small dark wedges where it
				// did), the hairlines through half of it and a finer one of their own.
				double wx = (noise(seed ^ 8, x, y, 14, 14, SIZE) - 0.5) * 11, wy = (noise(seed ^ 9, x, y, 14, 14, SIZE) - 0.5) * 11;
				double hx = wx * 0.5 + (noise(seed ^ 10, x, y, 48, 48, SIZE) - 0.5) * 4, hy = wy * 0.5 + (noise(seed ^ 11, x, y, 48, 48, SIZE) - 0.5) * 4;
				double wide = fissures.crack(x + wx, y + wy, 1.0), fineCrack = hairlines.crack(x + hx, y + hy, 0.55) * 0.55;
				double crack = Math.max(wide, fineCrack);
				// Old ivory, grained and fibred; in its cracks old dark umber (not the ivory darkened grey).
				double r = 0.96 - 0.06 * grain + 0.04 * fibre, g = 0.93 - 0.06 * grain + 0.035 * fibre, b = 0.85 - 0.07 * grain + 0.025 * fibre;
				r = Mth.lerp(crack * 0.88, r, 0.24);
				g = Mth.lerp(crack * 0.88, g, 0.2);
				b = Mth.lerp(crack * 0.88, b, 0.16);
				face.setPixelRGBA(x, y, abgr(255, r, g, b));
				// The corpse-light in the fissures, flickering along them, more in some stretches than others; a little in the hairlines.
				double seep = wide * (0.45 + 0.55 * noise(seed ^ 5, x, y, 8, 8, SIZE)) * (0.6 + 0.4 * noise(seed ^ 3, x, y, 4, 4, SIZE)) + fineCrack * 0.25;
				light.setPixelRGBA(x, y, abgr((int) Math.round(Mth.clamp(seep, 0, 1) * 255), 1, 1, 1));
			}
		}
		// The crazing: a web of small cells, its lines thin; in its colour (white the line, black none), its alpha whole, so it's laid on by
		// its colour and vanilla's cut of a faint alpha never breaks its lines (round 5's technical review, S15).
		NativeImage crazing = new NativeImage(NativeImage.Format.RGBA, FINE, FINE, false);
		Web craze = new Web(points(seed ^ 0xC4A2EL, 300, FINE), FINE, 0.8);
		for (int y = 0; y < FINE; y++) {
			for (int x = 0; x < FINE; x++) {
				double cx = (noise(seed ^ 12, x, y, 24, 24, FINE) - 0.5) * 6, cy = (noise(seed ^ 13, x, y, 24, 24, FINE) - 0.5) * 6;
				double k = Mth.clamp(craze.crack(x + cx, y + cy, 0.7) * (0.55 + 0.45 * noise(seed ^ 7, x, y, 8, 8, FINE)), 0, 1);
				crazing.setPixelRGBA(x, y, abgr(255, k, k, k));
			}
		}
		// The face from space: a few great cells (some nine to a tile, long along it), their edges bold crooked fissures some ten texels
		// wide (at four and seven, round 7's takes: seen only enlarged), and great soft stains of rot over a good share of it; their light
		// the fissures' cores alone, some three texels, with a narrow halo (a halo twenty texels round them flooded a dark side teal: round
		// 7b's takes).
		NativeImage rough = new NativeImage(NativeImage.Format.RGBA, COARSE, COARSE, false), seepage = new NativeImage(NativeImage.Format.RGBA, COARSE, COARSE, false);
		Web bold = new Web(points(seed ^ 0xB01DL, 9, COARSE), COARSE, 0.45), lesser = new Web(points(seed ^ 0x1E55L, 30, COARSE), COARSE, 0.6);
		for (int y = 0; y < COARSE; y++) {
			for (int x = 0; x < COARSE; x++) {
				double wx = (noise(seed ^ 14, x, y, 6, 6, COARSE) - 0.5) * 18, wy = (noise(seed ^ 15, x, y, 6, 6, COARSE) - 0.5) * 18;
				double wide = bold.crack(x + wx, y + wy, 10.0), lesserCrack = lesser.crack(x + wx * 0.6, y + wy * 0.6, 4.5) * 0.6;
				double crack = Math.max(wide, lesserCrack);
				double stain = Mth.clamp((noise(seed ^ 16, x, y, 2, 2, COARSE) * 0.7 + noise(seed ^ 17, x, y, 5, 5, COARSE) * 0.3 - 0.47) * 4.0, 0, 1);
				// White where clean (the bone as it is), its stains a darker ash, its fissures old dark umber.
				double r = Mth.lerp(stain * 0.85, 1, 0.44), g = Mth.lerp(stain * 0.85, 1, 0.4), b = Mth.lerp(stain * 0.85, 1, 0.35);
				r = Mth.lerp(crack * 0.85, r, 0.24);
				g = Mth.lerp(crack * 0.85, g, 0.2);
				b = Mth.lerp(crack * 0.85, b, 0.16);
				rough.setPixelRGBA(x, y, abgr(255, r, g, b));
				double core = bold.crack(x + wx, y + wy, 3.0), halo = bold.crack(x + wx, y + wy, 9.0), lesserCore = lesser.crack(x + wx * 0.6, y + wy * 0.6, 1.5);
				double seep = Mth.clamp(core * 0.95 + halo * 0.22 + lesserCore * 0.25, 0, 1) * (0.55 + 0.45 * noise(seed ^ 18, x, y, 6, 6, COARSE));
				seepage.setPixelRGBA(x, y, abgr(255, seep, seep, seep));
			}
		}
		// Made afresh: every texture set up again (a GL name freed may come back as one of these).
		PREPARED.clear();
		bone = DefyingTheHeavens.id("corpse_bone_face");
		glow = DefyingTheHeavens.id("corpse_bone_glow");
		fine = DefyingTheHeavens.id("corpse_bone_crazing");
		coarse = DefyingTheHeavens.id("corpse_bone_coarse");
		coarseGlow = DefyingTheHeavens.id("corpse_bone_coarse_glow");
		textures.register(bone, new DynamicTexture(face));
		textures.register(glow, new DynamicTexture(light));
		textures.register(fine, new DynamicTexture(crazing));
		textures.register(coarse, new DynamicTexture(rough));
		textures.register(coarseGlow, new DynamicTexture(seepage));
	}

	private static int abgr(int a, double r, double g, double b) {
		int ri = Mth.clamp((int) Math.round(r * 255), 0, 255), gi = Mth.clamp((int) Math.round(g * 255), 0, 255), bi = Mth.clamp((int) Math.round(b * 255), 0, 255);
		return a << 24 | bi << 16 | gi << 8 | ri;
	}

	/** {@code count} points over a tile {@code size} texels a side. */
	private static float[][] points(long seed, int count, int size) {
		java.util.Random r = new java.util.Random(seed);
		float[][] p = new float[count][2];
		for (float[] q : p) {
			q[0] = r.nextFloat() * size;
			q[1] = r.nextFloat() * size;
		}
		return p;
	}

	/**
	 * A tiling Voronoi web of points over a tile {@code size} texels a side, its distances along x shrunk by {@code stretch} (its cells long
	 * along x); its points kept by a grid of cells, some two to a cell, the nearest two found ring by ring of cells (exact: a ring farther
	 * can hold nothing nearer than the ring's own distance), the whole of them where the grid is too small to ring.
	 */
	private static final class Web {
		private final float[][] points;
		private final int size, grid;
		private final double cell, stretch;
		private final int[][] cells;

		Web(float[][] points, int size, double stretch) {
			this.points = points;
			this.size = size;
			this.stretch = stretch;
			this.grid = Math.max(1, (int) Math.sqrt(points.length / 2.0));
			this.cell = size / (double) grid;
			java.util.List<java.util.List<Integer>> lists = new java.util.ArrayList<>();
			for (int i = 0; i < grid * grid; i++) lists.add(new java.util.ArrayList<>());
			for (int i = 0; i < points.length; i++) {
				int cx = Math.min(grid - 1, (int) (points[i][0] / cell)), cy = Math.min(grid - 1, (int) (points[i][1] / cell));
				lists.get(cy * grid + cx).add(i);
			}
			cells = new int[grid * grid][];
			for (int i = 0; i < cells.length; i++) cells[i] = lists.get(i).stream().mapToInt(Integer::intValue).toArray();
		}

		/**
		 * How near the point (x, y) of the tile (a texel's corner; any, it wraps) lies to an edge of the web: 1 on it, fading over
		 * {@code width} texels of its true distance from that edge (round 5's first takes: measured in the stretched web's own units, an edge
		 * running across the stretch spread into a wide soft band, a dark smudge baked into the tile, so repeating in rows).
		 */
		double crack(double x, double y, double width) {
			double px = Math.floorMod((long) Math.floor((x + 0.5) * 256), (long) size * 256) / 256.0, py = Math.floorMod((long) Math.floor((y + 0.5) * 256), (long) size * 256) / 256.0;
			// The nearest two (by the stretched web), and the ways to them (stretched): {d1, d2, to1 x, y, to2 x, y}.
			double[] best = {Double.MAX_VALUE, Double.MAX_VALUE, 0, 0, 0, 0};
			int cx = (int) (px / cell), cy = (int) (py / cell), rings = (grid - 1) / 2;
			boolean settled = false;
			for (int ring = 0; ring <= rings && !settled; ring++) {
				for (int dy = -ring; dy <= ring; dy++) {
					for (int dx = -ring; dx <= ring; dx++) {
						if (Math.max(Math.abs(dx), Math.abs(dy)) != ring) continue;
						for (int i : cells[Math.floorMod(cy + dy, grid) * grid + Math.floorMod(cx + dx, grid)]) near(px, py, i, best);
					}
				}
				// Every point a ring farther lies at least this far off (along x, shrunk by the stretch).
				settled = best[1] <= ring * cell * Math.min(1, stretch);
			}
			if (!settled) {
				best[0] = best[1] = Double.MAX_VALUE;
				for (int i = 0; i < points.length; i++) near(px, py, i, best);
			}
			// The edge between the two is their bisector in the stretched web: its distance there, then turned to the tile's own texels.
			double ex = best[4] - best[2], ey = best[5] - best[3], apart = Math.sqrt(ex * ex + ey * ey);
			if (apart < 1e-9) return 1;
			double stretched = (best[1] * best[1] - best[0] * best[0]) / (2 * apart);
			double real = stretched / Math.sqrt(stretch * stretch * ex * ex / (apart * apart) + ey * ey / (apart * apart));
			return Mth.clamp(1 - real / width, 0, 1);
		}

		private void near(double px, double py, int i, double[] best) {
			double dx = points[i][0] - px, dy = points[i][1] - py;
			if (dx > size / 2.0) dx -= size;
			else if (dx < -size / 2.0) dx += size;
			if (dy > size / 2.0) dy -= size;
			else if (dy < -size / 2.0) dy += size;
			dx *= stretch;
			double d = Math.sqrt(dx * dx + dy * dy);
			if (d < best[0]) {
				best[1] = best[0];
				best[4] = best[2];
				best[5] = best[3];
				best[0] = d;
				best[2] = dx;
				best[3] = dy;
			} else if (d < best[1]) {
				best[1] = d;
				best[4] = dx;
				best[5] = dy;
			}
		}
	}

	/** A tiling value noise (0 to 1) over a tile {@code size} texels a side, {@code cellsX} by {@code cellsY} cells across it. */
	private static double noise(long seed, int x, int y, int cellsX, int cellsY, int size) {
		double fx = (x + 0.5) * cellsX / (double) size, fy = (y + 0.5) * cellsY / (double) size;
		int ix = Mth.floor(fx), iy = Mth.floor(fy);
		double tx = fx - ix, ty = fy - iy;
		tx = tx * tx * (3 - 2 * tx);
		ty = ty * ty * (3 - 2 * ty);
		double a = hash(seed, ix, iy, cellsX, cellsY), b = hash(seed, ix + 1, iy, cellsX, cellsY);
		double c = hash(seed, ix, iy + 1, cellsX, cellsY), d = hash(seed, ix + 1, iy + 1, cellsX, cellsY);
		return Mth.lerp(ty, Mth.lerp(tx, a, b), Mth.lerp(tx, c, d));
	}

	private static double hash(long seed, int ix, int iy, int cellsX, int cellsY) {
		long h = seed ^ Math.floorMod(ix, cellsX) * 0x9E3779B97F4A7C15L ^ Math.floorMod(iy, cellsY) * 0xC2B2AE3D27D4EB4FL;
		h = (h ^ (h >>> 31)) * 0xBF58476D1CE4E5B9L;
		h ^= h >>> 29;
		return (h >>> 11) * 0x1.0p-53;
	}

	private BoneFace() {}
}
