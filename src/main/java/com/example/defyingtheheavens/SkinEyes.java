package com.example.defyingtheheavens;

import java.util.Arrays;

/**
 * Where a player's skin has its eyes (the breakthrough brief §6.3, the soul's eyes: "Find the eyes from the player's skin (on face rows
 * 3–5, the darker or more saturated pairs of pixels). If you can't, use the standard spots."; B3, 2026-11-22).
 * <p>
 * The face is the front of the head: 8 pixels square at (8, 8) of the 64-wide skin, its columns counted from the left as it is drawn (the
 * player's right first). Its skin colour is the middle of rows 4 to 6 (the eyes' row, the cheeks, the mouth's: mostly skin, where the
 * forehead may be all hair). An eye is a pixel in rows 3 to 5 darker or more saturated than that skin (never one lighter: that is an
 * eye's white), the more so with a white beside it (lighter than the skin and nearly grey: light hair is no white). The eyes are the pair
 * that stands out most, mirrored on one row and never in the two middle columns (a nose, a mouth); else, for a face drawn looking aside,
 * the pixel standing out most in each half. Where none stands out enough, the standard spots: a classic skin's irises in columns 2 and 5
 * of row 4. Checked on the game's nine default faces (all at the standard spots, found; Steve's whites and Sunny's fringe had misled the
 * first try) and on faces drawn otherwise (eyes set wide and high, looking aside, under dark brows, with no whites). One it can't tell:
 * eyes with no whites under brows as dark as them are taken a row high, at the brows.
 * Pure: the client reads the skin's pixels (HeroFxLate) and asks here, once a film.
 */
public final class SkinEyes {
	/** How far (0 to 1) a pixel must stand out from the face's skin to be taken for an eye; less, and the standard spots are used. */
	static final float STANDS_OUT = 0.16f;
	/** What an eye's white beside a pixel adds to it (at its side on its row: lighter than the skin, and nearly grey). */
	static final float WHITE_BESIDE = 0.3f;

	/** The eyes' middles on the face, in its pixels (0 to 8): each eye's column across (the player's right eye first) and their row down. */
	public record Eyes(float right, float left, float row) {}

	/** The standard spots: a classic skin's irises, the middles of columns 2 and 5 of row 4. */
	public static final Eyes STANDARD = new Eyes(2.5f, 5.5f, 4.5f);

	/** The eyes in a skin's pixels ({@code argb}, row by row, {@code width} wide: 64), or {@link #STANDARD} where none stand out. */
	public static Eyes find(int[] argb, int width) {
		if (argb == null || width < 16 || argb.length < width * 16) return STANDARD;
		int[] face = new int[64];
		for (int r = 0; r < 8; r++) {
			for (int c = 0; c < 8; c++) face[r * 8 + c] = argb[(8 + r) * width + 8 + c];
		}
		int skin = middle(face, 4, 6);
		// A mirrored pair on one row, the pair as strong as its weaker eye.
		float pair = 0;
		int pairColumn = -1, pairRow = -1;
		for (int r = 3; r <= 5; r++) {
			for (int c = 0; c <= 2; c++) {
				float s = Math.min(eye(face, c, r, skin), eye(face, 7 - c, r, skin));
				if (s > pair) {
					pair = s;
					pairColumn = c;
					pairRow = r;
				}
			}
		}
		if (pair >= STANDS_OUT) return new Eyes(pairColumn + 0.5f, 7 - pairColumn + 0.5f, pairRow + 0.5f);
		// Else one in each half (a face drawn looking aside).
		float[] right = best(face, skin, 0), left = best(face, skin, 4);
		if (right[2] < STANDS_OUT || left[2] < STANDS_OUT) return STANDARD;
		return new Eyes(right[0] + 0.5f, left[0] + 0.5f, (right[1] + left[1]) / 2 + 0.5f);
	}

	/** In columns {@code from} to {@code from + 3} (a half), rows 3 to 5: the pixel standing out most as an eye: [column, row, how much]. */
	private static float[] best(int[] face, int skin, int from) {
		float[] best = {from, 4, 0};
		for (int r = 3; r <= 5; r++) {
			for (int c = from; c <= from + 3; c++) {
				float s = eye(face, c, r, skin);
				if (s > best[2]) best = new float[] {c, r, s};
			}
		}
		return best;
	}

	/**
	 * How much (0 and up) the face's pixel at column {@code c}, row {@code r} stands out from {@code skin} as an eye: how much darker it
	 * is, or more saturated; nothing if it is neither (a white, the skin itself) or see-through; more with a white beside it.
	 */
	static float eye(int[] face, int c, int r, int skin) {
		int px = face[r * 8 + c];
		if ((px >>> 24) < 128) return 0;
		float s = Math.max(Math.max(0, luma(skin) - luma(px)), Math.max(0, saturation(px) - saturation(skin)));
		if (s <= 0) return 0;
		for (int side = -1; side <= 1; side += 2) {
			int n = c + side;
			if (n < 0 || n > 7) continue;
			int beside = face[r * 8 + n];
			if ((beside >>> 24) >= 128 && luma(beside) - luma(skin) > 0.05f && saturation(beside) < Math.min(0.25f, saturation(skin))) {
				s += WHITE_BESIDE;
				break;
			}
		}
		return s;
	}

	/** The middle colour of the face's rows {@code from} to {@code to}: each channel's median over their pixels (mostly skin). */
	private static int middle(int[] face, int from, int to) {
		int n = (to - from + 1) * 8;
		int[] r = new int[n], g = new int[n], b = new int[n];
		for (int i = 0; i < n; i++) {
			int px = face[from * 8 + i];
			r[i] = px >> 16 & 255;
			g[i] = px >> 8 & 255;
			b[i] = px & 255;
		}
		Arrays.sort(r);
		Arrays.sort(g);
		Arrays.sort(b);
		int m = n / 2;
		return 0xFF000000 | r[m] << 16 | g[m] << 8 | b[m];
	}

	private static float red(int px) { return (px >> 16 & 255) / 255f; }

	private static float green(int px) { return (px >> 8 & 255) / 255f; }

	private static float blue(int px) { return (px & 255) / 255f; }

	private static float luma(int px) { return 0.2126f * red(px) + 0.7152f * green(px) + 0.0722f * blue(px); }

	private static float saturation(int px) {
		float hi = Math.max(red(px), Math.max(green(px), blue(px))), lo = Math.min(red(px), Math.min(green(px), blue(px)));
		return hi <= 0 ? 0 : (hi - lo) / hi;
	}

	private SkinEyes() {}
}
