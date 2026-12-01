package com.example.defyingtheheavens;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The breakthrough cinematics' times that matter outside the client (the VFX plan, step B1, 2026-11-21): each realm's full and short
 * length, its blast tick and the tick its white-out begins, and its acts. The server holds the player for the length and throws mobs
 * back at the blast; the capture tool cuts its sheets by the acts and lines the reference's white-out up on ours. The client checks
 * its sequences (assets/defying-the-heavens/breakthroughs/) against this table as it loads them.
 *
 * Only realms with a cinematic are here; a breakthrough into any other keeps the old burst (TribulationManager#succeed).
 */
public final class CinematicTimes {
	public record Act(String name, int from, int to, int beat) {
		/** An act whose moment to judge it by (the capture tool's beat) is its middle. */
		public Act(String name, int from, int to) {
			this(name, from, to, (from + to) / 2);
		}
	}

	/**
	 * One version of a cinematic: its length in film ticks (see PACE), the blast, the white-out's first tick, the pillar's strike (where a
	 * roof over the player is carved open to the sky: BreakthroughShaft), its acts end to end.
	 */
	public record Times(int length, int blast, int whiteOut, int pillar, List<Act> acts) {}

	public record Entry(Times full, Times shortVersion) {
		public Times of(boolean full) {
			return full ? this.full : shortVersion;
		}
	}

	/**
	 * How much slower than written every breakthrough cinematic plays: the user, 2026-11-21, on B2a ("its pretty fast paced ... can we slow
	 * it all down by 1.5X? and do the same for all times for all breakthroughs to come in the plan"). Every tick in this table and in the
	 * sequences (assets/defying-the-heavens/breakthroughs/) is a film tick, written at the reference's pace, and each lasts PACE of the
	 * world's: the clients run a film's clock at 1/PACE (CinematicClient.Playing#elapsed), and the server holds and blasts in world ticks
	 * (ticks).
	 */
	public static final double PACE = 1.5;

	private static final Map<Realm, Entry> TABLE = new EnumMap<>(Realm.class);

	static {
		// The hero: Nascent Soul Grand Perfection into Heavenly Being (the breakthrough brief §5; the plan's beat sheet). The blast at 528
		// and the white-out's rise from 532 are the reference's own timing (f2480 to f2524).
		TABLE.put(Realm.HEAVENLY_BEING, new Entry(
				new Times(790, 528, 532, 240, List.of(
						new Act("Stillness", 0, 70),
						new Act("Gathering", 70, 210),
						new Act("The soul stirs, the pillar", 210, 330),
						new Act("The soul sea", 330, 450),
						new Act("Ignition", 450, 590),
						new Act("Awakening", 590, 650),
						new Act("Return and renewal", 650, 790))),
				// The short version (step B4): a cut of the full film (the client's heavenly_being_short.json), so its white-out rises 4 ticks
				// after its blast as the full film's does (its first table, from B1, said 2). Its acts are its stretches (B4's gate, round 1:
				// the blink opens on the face's shot, 15 long; the blast runs on until the white-out has cleared, 38). Two are judged off
				// their middles (round 1 judged them on a cut and in the takeover's blend): the blink at 13, its face whole once the blink's
				// dark has lifted (at 12 it is still lifting); the last act at 197, the merge, its middle (215) being the cut to the hero shot.
				new Times(240, 140, 144, 80, List.of(
						new Act("The blink", 0, 15, 13),
						new Act("Threads and absorption", 15, 80),
						new Act("The pillar", 80, 110),
						new Act("The soul turns gold", 110, 140),
						new Act("Blast and white-out", 140, 178),
						new Act("The eyes open", 178, 190),
						new Act("Merge, renewal and title", 190, 240, 197)))));
	}

	/** The cinematic into {@code realm}, or null where there is none yet. */
	public static Entry of(Realm realm) {
		return realm == null ? null : TABLE.get(realm);
	}

	/** The world's ticks for {@code filmTicks} of a cinematic, at PACE (rounded up: the server never lets go before a client's film ends). */
	public static int ticks(int filmTicks) {
		return (int) Math.ceil(filmTicks * PACE);
	}

	/** The film ticks a piece of a film's music must still have to run, on its cue, for it to be begun again after the sound engine dropped it; a quarter of its cue where that is less. */
	public static final int MUSIC_AGAIN_LEFT = 40;

	/** The film ticks a piece cued from {@code from} to {@code to} must still have to run to be begun again: {@link #MUSIC_AGAIN_LEFT}, or a quarter of its cue where that is less. */
	public static int musicAgainLeft(int from, int to) {
		return Math.min(MUSIC_AGAIN_LEFT, (to - from) / 4);
	}

	/**
	 * Whether a piece of a film's music, cued from film tick {@code from} to {@code to}, is begun again at film tick {@code t} (step B3): the
	 * sound engine dropped it (F3+T reloads the engine, stopping every sound) and the film has a good while of it still to run. Only:
	 * - a piece the engine was seen to hold ({@code heldBefore}) and holds no more ({@code heldNow}). With its volume at nothing the engine
	 *   never keeps a sound, and that is no drop (B3's gate, round 2: on the muted test clients every piece was begun again on its second
	 *   tick);
	 * - while more of its cue remains than {@link #musicAgainLeft}: 40 film ticks of the full film's long cues, a quarter of a short
	 *   version's cut ones (B4's gate, round 1: 40 left the short's 66-tick second piece under 2 seconds in which it could be begun again,
	 *   less than a reload takes);
	 * - while its own length hasn't run out by real time since it began ({@code playedMillis}). Each piece is made to fill its full-film cue
	 *   (18, 21.6 and 19.65 seconds against cues of 18.45, 22.05 and 19.65 at the pace), and a short version cuts each shorter, so a piece
	 *   that has played its cue's length, less the same margin, can't have stopped of itself before: a film running behind the world (a slow
	 *   server) never takes a piece's own end for a drop (B3's gate, round 2);
	 * - once ({@code begunAgainBefore}).
	 */
	public static boolean musicBegunAgain(boolean heldBefore, boolean heldNow, boolean begunAgainBefore, float t, int from, int to, long playedMillis) {
		int left = musicAgainLeft(from, to);
		if (!heldBefore || heldNow || begunAgainBefore || t >= to - left) return false;
		return playedMillis < (long) ((to - from - left) * PACE * 50);
	}

	private CinematicTimes() {}
}
