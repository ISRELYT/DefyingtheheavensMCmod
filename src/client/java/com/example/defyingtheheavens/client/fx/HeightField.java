package com.example.defyingtheheavens.client.fx;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The ground's heights round a point, read once (as a cinematic begins), so rings, cracks and pools of light can lie over the terrain
 * (the brief §6.3: "they follow the terrain"). Each column's height is the top of the ground there at the start's height (or a water
 * surface): rising ground followed up to its top, within reach; never what stands over open air (a roof, a cave's ceiling); leaves
 * and plants don't count. Sampled smoothly between columns but never under a column's own top, so what lies on it doesn't sink into a
 * step.
 */
public final class HeightField {
	private final int x0, z0, size;
	private final float[] heights;
	private float fallback;

	private HeightField(int x0, int z0, int size, float[] heights, float fallback) {
		this.x0 = x0;
		this.z0 = z0;
		this.size = size;
		this.heights = heights;
		this.fallback = fallback;
	}

	/**
	 * The heights {@code half} blocks each way round (x, z): in each column, up the ground rising at {@code y}'s height (a slope, a wall) to
	 * the first open block over it, at most 8 blocks over {@code y}, then down from there to 24 under it. So what stands over open air is
	 * never taken for the ground: under a roof or in a cave, the floor (the pillar breaking through to the sky, 2026-11-22: before, the
	 * highest solid block within 8 was, and the film's rings, glow and pillar lay on the roof's top or were buried in the cave's rock).
	 */
	public static HeightField of(Level level, double x, double y, double z, int half) {
		int size = half * 2 + 1, bx = (int) Math.floor(x) - half, bz = (int) Math.floor(z) - half;
		float[] h = new float[size * size];
		int feet = (int) Math.floor(y), top = feet + 8, bottom = feet - 24;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int i = 0; i < size; i++) {
			for (int j = 0; j < size; j++) {
				int from = feet;
				while (from < top && !open(level, pos.set(bx + i, from, bz + j))) from++;
				float found = (float) y;
				for (int yy = from; yy >= bottom; yy--) {
					pos.set(bx + i, yy, bz + j);
					BlockState state = level.getBlockState(pos);
					if (!state.getFluidState().isEmpty()) {
						found = yy + state.getFluidState().getHeight(level, pos);
						break;
					}
					if (state.isAir() || state.is(BlockTags.LEAVES)) continue;
					VoxelShape shape = state.getCollisionShape(level, pos);
					if (shape.isEmpty()) continue;
					found = (float) (yy + shape.max(Direction.Axis.Y));
					break;
				}
				h[i * size + j] = found;
			}
		}
		return new HeightField(bx, bz, size, h, (float) y);
	}

	/** Level ground at {@code y} everywhere: for what lies at the feet of one standing in the air (a stage flourish: step B4). */
	public static HeightField flat(double y) {
		return new HeightField(0, 0, 0, new float[0], (float) y);
	}

	/** A field made by {@link #flat}, moved to level ground at {@code y} (kept by what follows one in the air: nothing made a frame). */
	public void level(double y) {
		if (size == 0) fallback = (float) y;
	}

	/** Whether {@code pos} is open: nothing there to stand on (air, leaves, a plant: no collision) and no water or lava. */
	private static boolean open(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!state.getFluidState().isEmpty()) return false;
		return state.isAir() || state.is(BlockTags.LEAVES) || state.getCollisionShape(level, pos).isEmpty();
	}

	/** The ground's height at (x, z): smooth between columns, never under the column's own top; the start's height beyond the field. */
	public float at(double x, double z) {
		double fx = x - x0 - 0.5, fz = z - z0 - 0.5;
		int i = (int) Math.floor(fx), j = (int) Math.floor(fz);
		if (i < 0 || j < 0 || i + 1 >= size || j + 1 >= size) return column((int) Math.floor(x - x0), (int) Math.floor(z - z0));
		float tx = (float) (fx - i), tz = (float) (fz - j);
		float a = heights[i * size + j], b = heights[(i + 1) * size + j], c = heights[i * size + j + 1], d = heights[(i + 1) * size + j + 1];
		float smooth = (a * (1 - tx) + b * tx) * (1 - tz) + (c * (1 - tx) + d * tx) * tz;
		return Math.max(smooth, column((int) Math.floor(x - x0), (int) Math.floor(z - z0)));
	}

	private float column(int i, int j) {
		if (i < 0 || j < 0 || i >= size || j >= size) return fallback;
		return heights[i * size + j];
	}
}
