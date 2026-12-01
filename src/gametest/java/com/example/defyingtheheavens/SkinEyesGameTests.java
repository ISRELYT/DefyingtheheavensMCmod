package com.example.defyingtheheavens;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * The soul's eyes found on the player's skin (SkinEyes; the breakthrough brief §6.3; B3, 2026-11-22): faces drawn here pixel by pixel, as
 * a 64-wide skin holds them. (Checked as well, outside the game, on its nine default faces: all found at the standard spots.)
 */
public class SkinEyesGameTests implements FabricGameTest {
	private static final int SKIN = 0xC69680, WHITE = 0xFFFFFF, IRIS = 0x2A3D8F, HAIR = 0x3B2A1A, MOUTH = 0x7A4A3A;

	/** A face of skin, its hair over rows 0 and 1 and a mouth on row 6 (columns 3 and 4), in a skin otherwise see-through. */
	private static int[] face() {
		int[] argb = new int[64 * 64];
		for (int r = 0; r < 8; r++) {
			for (int c = 0; c < 8; c++) px(argb, c, r, r < 2 ? HAIR : SKIN);
		}
		px(argb, 3, 6, MOUTH);
		px(argb, 4, 6, MOUTH);
		return argb;
	}

	/** The face's pixel at column {@code c}, row {@code r} painted {@code rgb}. */
	private static int[] px(int[] argb, int c, int r, int rgb) {
		argb[(8 + r) * 64 + 8 + c] = 0xFF000000 | rgb;
		return argb;
	}

	/** An eye: its iris at column {@code c}, row {@code r}, and its white beside it on the side {@code white} (-1 or +1; 0 none). */
	private static int[] eye(int[] argb, int c, int r, int white) {
		px(argb, c, r, IRIS);
		return white == 0 ? argb : px(argb, c + white, r, WHITE);
	}

	private static boolean at(SkinEyes.Eyes eyes, float right, float left, float row) {
		return eyes.right() == right && eyes.left() == left && eyes.row() == row;
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void theSoulsEyesAreFoundOnTheSkin(GameTestHelper helper) {
		// A classic face: irises in columns 2 and 5 of row 4, their whites outside them.
		SkinEyes.Eyes classic = SkinEyes.find(eye(eye(face(), 2, 4, -1), 5, 4, 1), 64);
		helper.assertTrue(at(classic, 2.5f, 5.5f, 4.5f), "A classic face's eyes: " + classic);
		// Set wide and high: columns 1 and 6 of row 3.
		SkinEyes.Eyes wide = SkinEyes.find(eye(eye(face(), 1, 3, -1), 6, 3, 1), 64);
		helper.assertTrue(at(wide, 1.5f, 6.5f, 3.5f), "Eyes set wide and high: " + wide);
		// Looking aside: both irises one column to the left (as drawn), their whites to their right.
		SkinEyes.Eyes aside = SkinEyes.find(eye(eye(face(), 3, 4, -1), 6, 4, -1), 64);
		helper.assertTrue(at(aside, 3.5f, 6.5f, 4.5f), "Eyes looking aside: " + aside);
		// Under dark brows (row 3, over each eye): the eyes, not the brows.
		int[] browed = eye(eye(face(), 2, 4, -1), 5, 4, 1);
		for (int c : new int[] {1, 2, 5, 6}) px(browed, c, 3, HAIR);
		SkinEyes.Eyes underBrows = SkinEyes.find(browed, 64);
		helper.assertTrue(at(underBrows, 2.5f, 5.5f, 4.5f), "Eyes under dark brows: " + underBrows);
		// A light fringe over a darker pixel on row 3: the light hair is no eye's white, so the eyes below are found.
		int[] fringed = eye(eye(face(), 2, 4, -1), 5, 4, 1);
		for (int c : new int[] {0, 7}) px(fringed, c, 3, 0xFBED91);
		for (int c : new int[] {1, 6}) px(fringed, c, 3, 0xB08060);
		SkinEyes.Eyes underFringe = SkinEyes.find(fringed, 64);
		helper.assertTrue(at(underFringe, 2.5f, 5.5f, 4.5f), "Eyes under a light fringe: " + underFringe);
		// No eyes on the face at all, or only one: the standard spots.
		helper.assertTrue(SkinEyes.find(face(), 64) == SkinEyes.STANDARD, "A face with no eyes: the standard spots");
		helper.assertTrue(SkinEyes.find(eye(face(), 2, 4, -1), 64) == SkinEyes.STANDARD, "A face with one eye: the standard spots");
		// No skin to read: the standard spots.
		helper.assertTrue(SkinEyes.find(null, 64) == SkinEyes.STANDARD && SkinEyes.find(new int[16], 4) == SkinEyes.STANDARD,
				"No skin to read: the standard spots");
		helper.succeed();
	}
}
