package com.example.defyingtheheavens;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * The Demon Path (the user's ask, 2026-10-23: "you should be able to cultivate both the heaven and demon path as a demon or human, but
 * as demons you have a demon core already however as humans you need to form one after receiving a bloodline of a beast"): a third path
 * beside the heaven and ghost paths (TwoPaths), its realms and stages the heaven path's own (their names kept: the user's word), its
 * bar as long, its bottlenecks where the heaven path's are, its tribulations the heavens' and the harder for it ({@link #TRIBULATION_HARM}).
 * <ul>
 *   <li><b>A demon</b> (Bloodline#isBeast) is born with its demon core: its Demon Path begins at Qi Refining Early, and it is never a
 *       mortal, its core having opened its meridians ({@link #born}: on joining, on choosing its blood, born again).</li>
 *   <li><b>A human</b> forms a demon core by drinking a race's blood (DemonBlood, the user's ask, 2026-10-24): a half-blood
 *       ({@link #isHalfBlood}), its look its own, its race's gifts at half strength; too much blood, or blood far above its other
 *       paths, and it is that race's wholly. Until then the path is closed to it.</li>
 *   <li><b>No scripture, pill or ritual</b> carries it: its blood does. Its method is <b>Bloodline Purification</b> (the user's rules,
 *       2026-10-31), whose volumes are the blood itself: the race's blood, drunk, opens its realms, and unlike the heaven path's no
 *       breakthrough is made without it ({@link #heldByBlood}); every realm reached gathers ({@link #canGain}) but Four Axis, whose axes
 *       are every path's method (FourAxis#fillBars). The bloodline's inheritance teaches the race's own element's spells as the path
 *       climbs ({@link #inherits}): the Tiger's Metal, the Lizard's Earth, the Fox's Fire, the Dragon's Wood.</li>
 *   <li>It is cultivated as the heaven path is, at its own realm's pace, by its race's ({@link #racePace}: the Dragon slowest).</li>
 *   <li>Its body is the mightier ({@link #BODY}); it shares the qi pool, its own share of it smaller ({@link #QI_SHARE}).</li>
 * </ul>
 */
public final class DemonPath {
	/** A body the Demon Path gives is this much mightier than the heaven path's of the same rank (TwoPaths#body). */
	public static final double BODY = 1.2;
	/** The qi pool and its gathering the Demon Path gives, of the heaven path's at the same rank (PlayerCultivation#maxQi). */
	public static final double QI_SHARE = 0.85;
	/** The Demon Path's tribulations strike this much the harder: the heavens hate demons. */
	public static final float TRIBULATION_HARM = 1.25f;
	/** A true dragon cultivates the slowest. */
	public static final double DRAGON_PACE = 0.8;

	// --- The race ---

	/** The element a race's inheritance teaches (null for a human): the White Tiger's Metal, the Azure Dragon's Wood. */
	public static QiElement element(Bloodline bloodline) {
		return switch (bloodline) {
			case TIGER -> QiElement.METAL;
			case LIZARD -> QiElement.EARTH;
			case FOX -> QiElement.FIRE;
			case DRAGON -> QiElement.WOOD;
			case HUMAN -> null;
		};
	}

	/** {@code c}'s blood (DemonState#bloodline, kept as the world's Bloodlines says): a half-blood's is a human's. */
	public static Bloodline bloodline(PlayerCultivation c) {
		return c.demon().bloodline();
	}

	/** One of the demon races (born to it, or turned: DemonBlood). A half-blood is not. */
	public static boolean isDemon(PlayerCultivation c) {
		return bloodline(c).isBeast();
	}

	/**
	 * A human with a race's blood in it (DemonBlood, the user's ask, 2026-10-24): a demon core and the Demon Path, its race's gifts at
	 * half strength ({@link #giftStrength}), its look and all else a human's.
	 */
	public static boolean isHalfBlood(PlayerCultivation c) {
		return !isDemon(c) && c.demon().halfBlood() != null;
	}

	/** The race whose demon core {@code c} has: its own (a demon's), the blood it drank (a half-blood's), or a human's (none). */
	public static Bloodline race(PlayerCultivation c) {
		if (isDemon(c)) return bloodline(c);
		Bloodline half = c.demon().halfBlood();
		return half == null ? Bloodline.HUMAN : half;
	}

	/** Whether {@code c} has a demon core: a demon, or a half-blood. */
	public static boolean hasCore(PlayerCultivation c) {
		return race(c).isBeast();
	}

	/** How strong its race's gifts are in {@code c} (RaceGifts): a demon's whole, a half-blood's half, a human's none. */
	public static double giftStrength(PlayerCultivation c) {
		return isDemon(c) ? 1.0 : isHalfBlood(c) ? HALF_BLOOD_GIFTS : 0.0;
	}

	/** A half-blood's gifts, of a demon's. */
	public static final double HALF_BLOOD_GIFTS = 0.5;

	/** How fast {@code bloodline} cultivates the Demon Path: the Dragon the slowest, the rest alike. */
	public static double racePace(Bloodline bloodline) {
		return bloodline == Bloodline.DRAGON ? DRAGON_PACE : 1.0;
	}

	// --- Where it stands ---

	/** The Demon Path's rank (PlayerCultivation#rank), or -1: no demon core (a human's, or not begun). */
	public static int rank(PlayerCultivation c) {
		return hasCore(c) ? c.demon().rank() : -1;
	}

	public static Realm realm(int rank) {
		return Realm.byIndex(Math.min(Realm.values().length - 1, Math.max(0, rank) / Stage.values().length));
	}

	public static Stage stage(int rank) {
		return Stage.byIndex(Math.max(0, rank) % Stage.values().length);
	}

	/** The Demon Path's bar through the stage {@code rank} stands for: the heaven path's own (PlayerCultivation#required). 0 for none. */
	public static double required(int rank) {
		return rank < 0 ? 0 : PlayerCultivation.required(realm(rank), stage(rank));
	}

	/** How far through its stage, 0 to 1 (the Cultivation tab's bar). */
	public static double stageProgress(PlayerCultivation c) {
		double required = required(rank(c));
		return required <= 0 ? 0 : Math.min(1, c.demon().cultivation() / required);
	}

	/** Leaving the stage {@code rank} stands for takes a tribulation: Grand Perfection always, every stage from Nascent Soul. */
	public static boolean needsTribulation(int rank) {
		return stage(rank).isLast() || realm(rank).hasStageTribulations();
	}

	public static boolean isMaxed(PlayerCultivation c) {
		return rank(c) >= PlayerCultivation.LAST_RANK;
	}

	/** The bar full at a stage only a tribulation leaves. */
	public static boolean atBottleneck(PlayerCultivation c) {
		int rank = rank(c);
		return rank >= 0 && needsTribulation(rank) && c.demon().cultivation() >= required(rank);
	}

	/**
	 * Held at the lower realms' cap, as the heaven path is (PlayerCultivation#isBreakthroughLocked): the Upper Realm wanted; or, into True
	 * Immortal and past it, outside the Immortal Realm (PlayerCultivation#isImmortalRealmLocked). Why: PlayerCultivation#lockLine.
	 */
	public static boolean locked(PlayerCultivation c) {
		return !isMaxed(c) && (c.isLowerRealmBound()
				&& rank(c) + 1 > PlayerCultivation.rank(PlayerCultivation.LOWER_REALM_CAP_REALM, PlayerCultivation.LOWER_REALM_CAP_STAGE)
				|| rank(c) >= 0 && c.isImmortalRealmLocked(rank(c) + 1));
	}

	/** At a Four Axis stage's bottleneck with its axis of virtue not complete (FourAxis: the cultivator's, every path's). */
	public static boolean heldByAxis(PlayerCultivation c) {
		return atBottleneck(c) && FourAxis.holds(c, rank(c));
	}

	/**
	 * At a realm's Grand Perfection with its blood not awakened to the realm ahead (DemonState#bloodRealm): the breakthrough waits on
	 * drinking its race's blood of that realm or higher (DemonBlood), as the heaven path's waits on a method of it.
	 */
	public static boolean heldByBlood(PlayerCultivation c) {
		int rank = rank(c);
		return atBottleneck(c) && stage(rank).isLast() && !isMaxed(c) && c.demon().bloodRealm() < realm(rank).ordinal() + 1;
	}

	/**
	 * Whether {@code c}'s Demon Path has Bloodline Purification's volume for {@code realm}: its blood is the volume, so every realm reached
	 * has one, and every realm its blood is awakened to (DemonState#bloodRealm); Four Axis none (its axes are the method there).
	 */
	public static boolean hasVolume(PlayerCultivation c, Realm realm) {
		int rank = rank(c);
		if (rank < 0 || realm == null || realm == Realm.FOUR_AXIS) return false;
		return realm.ordinal() <= realm(rank).ordinal() || c.demon().bloodRealm() >= realm.ordinal();
	}

	/**
	 * Whether {@code c}'s Demon Path can gather where it stands: begun, the method it practises holding its volume (CultivationMethods#holdsVolume:
	 * the blood, for every demon method known), not at Four Axis.
	 */
	public static boolean canGain(PlayerCultivation c) {
		return rank(c) >= 0 && CultivationMethods.holdsVolume(c, TwoPaths.Path.DEMON);
	}

	/** The most taint foreign cores can leave in the blood (Core Devouring: DemonState#taint). */
	public static final double TAINT_MAX = 0.6;
	/** Each foreign core eaten taints the blood this much more. */
	public static final double TAINT_PER_CORE = 0.04;
	/** Bloodline Purification's meditation cleanses this much taint for each whole stage's cultivation it gathers. */
	public static final double CLEANSE_PER_STAGE = 0.5;

	/** Bloodline Purification's meditation gathered {@code gained} at {@code rank}: the blood's taint cleansed by its share ({@link #CLEANSE_PER_STAGE}). */
	static void cleanse(PlayerCultivation c, int rank, double gained) {
		double taint = c.demon().taint();
		if (taint <= 0 || gained <= 0) return;
		c.demon().setTaint(taint - CLEANSE_PER_STAGE * gained / Math.max(1.0, required(rank)));
	}

	/** Why its breakthrough waits on blood ({@link #heldByBlood}): its race's of the realm ahead, or higher. */
	public static Component bloodGateLine(PlayerCultivation c) {
		int rank = rank(c);
		return Component.translatable(ModLang.DEMON_HELD_BY_BLOOD, realm(rank).getDisplayName(), race(c).getDisplayName(), realm(rank + 1).getDisplayName());
	}

	/**
	 * At a realm's Grand Perfection with the realm ahead one of the ladder past True Immortal (phase 3) and too few of the Laws held for
	 * it (Laws#opensWay): blood alone climbs no further (the merchants sell the ladder's blood too: CultivatorTrades#immortalBlood).
	 */
	public static boolean heldByLaws(PlayerCultivation c) {
		int rank = rank(c);
		return atBottleneck(c) && stage(rank).isLast() && !isMaxed(c) && !Laws.opensWay(c, realm(rank + 1));
	}

	/** Why its breakthrough waits on the Laws ({@link #heldByLaws}). */
	public static Component lawGateLine(PlayerCultivation c) {
		return Laws.gateLine(c, realm(rank(c) + 1));
	}

	/** Ready for its tribulation. */
	public static boolean canBreakthrough(PlayerCultivation c) {
		return atBottleneck(c) && !isMaxed(c) && !locked(c) && !heldByAxis(c) && !heldByBlood(c) && !heldByLaws(c);
	}

	public static Component rankName(int rank) {
		return PlayerCultivation.rankName(realm(rank), stage(rank));
	}

	// --- Cultivating it ---

	/**
	 * Adds {@code amount} to the bar; its stages step on by themselves to a bottleneck, where the bar stops full. Nothing without a demon
	 * core. @return how many stages were gained
	 */
	public static int addCultivation(PlayerCultivation c, double amount) {
		int rank = rank(c);
		amount = c.seatShare(rank, amount); // a keeper's: half toward Entering Nirvana, none where barred (RealmSeat)
		if (rank < 0 || amount <= 0) return 0;
		double cultivation = c.demon().cultivation() + amount;
		int gained = 0;
		while (cultivation >= required(rank)) {
			if (needsTribulation(rank)) {
				cultivation = required(rank);
				break;
			}
			cultivation -= required(rank);
			rank++;
			gained++;
		}
		c.demon().set(rank, cultivation);
		return gained;
	}

	/**
	 * What a second's meditation on it gathers before the meditation's own boosts (MeditationManager multiplies those in): its realm's and
	 * stage's own rate, as the heaven path's (PlayerCultivation#meditationCultivationPerSecond), by the race's pace. Nothing while the land
	 * holds the cultivator below its realm (as the heaven path: PlayerCultivation#isSuppressed).
	 */
	public static double perSecond(PlayerCultivation c, double bonus) {
		int rank = rank(c);
		if (rank < 0 || c.sustained(rank) < rank) return 0;
		double rate = realm(rank).getCultivationPerSecond() * stage(rank).getPowerMultiplier() + bonus;
		return rate * c.placeFactor() * c.favourFactor() * c.physiqueCultivationFactor() * StatPoints.cultivationFactor(c) * racePace(race(c));
	}

	/** Its tribulation survived: on to the next stage, its bar empty. */
	public static boolean breakthrough(PlayerCultivation c) {
		int rank = rank(c);
		if (rank < 0 || rank >= PlayerCultivation.LAST_RANK) return false;
		c.demon().set(rank + 1, 0);
		return true;
	}

	/** Its tribulation failed: a stage down, its cultivation there lost. */
	public static void fallOneStage(PlayerCultivation c) {
		int rank = rank(c);
		if (rank < 0) return;
		c.demon().set(Math.max(0, rank - 1), 0);
	}

	/** Falls to {@code rank} (a nascent soul lost, a core detonated), its cultivation there lost; one at or below it is untouched. */
	public static void fallTo(PlayerCultivation c, int rank) {
		if (rank(c) <= rank) return;
		c.demon().set(rank, 0);
	}

	// --- Its pool's share, its inheritance ---

	/** The qi pool the Demon Path gives (before the pool's own factors: PlayerCultivation#maxQi), 0 with none. */
	public static double poolBase(PlayerCultivation c) {
		int rank = c.wielded(rank(c));
		return rank < 0 ? 0 : CultivationStats.maxQi(realm(rank), stage(rank)) * QI_SHARE;
	}

	/** The qi a second the Demon Path gathers (PlayerCultivation#qiGatherAt), 0 with none. */
	public static double gatherBase(PlayerCultivation c) {
		int rank = c.wielded(rank(c));
		return rank < 0 ? 0 : CultivationStats.qiGather(realm(rank), stage(rank)) * QI_SHARE;
	}

	/**
	 * Whether {@code c}'s bloodline inheritance teaches {@code spell}: one of its race's element, once the Demon Path has reached the stage
	 * the spell's layer stands for (Spell#realmNeeded), as a heaven method of that element would; the living's (the dead's paths are the
	 * dead's).
	 */
	public static boolean inherits(PlayerCultivation c, Spell spell) {
		QiElement element = element(race(c));
		return element != null && spell.element() == element && !c.netherworld().ghost() && rank(c) >= spell.realmNeeded();
	}

	// --- Born with it ---

	/**
	 * {@code player}'s record takes its blood from the world's Bloodlines; a demon's demon core is there from birth: its Demon Path
	 * begun at Qi Refining Early if it wasn't, and (its meridians opened by its core) never a mortal, its heaven path at Qi Refining
	 * Early too. Shattered Meridians are no demon's ({@link #mendShattered}). Told the first time. On joining, on choosing or being given
	 * its blood, and born again.
	 */
	public static void born(ServerPlayer player) {
		if (Possession.isHeld(player.getUUID())) return;
		PlayerCultivation c = CultivationManager.own(player);
		Bloodline bloodline = Bloodlines.of(player.server, player.getUUID());
		boolean changed = c.demon().bloodline() != bloodline;
		c.demon().setBloodline(bloodline);
		if (bloodline.isBeast()) changed |= mendShattered(player, c);
		if (bloodline.isBeast() && c.demon().halfBlood() != null) { // a half-blood turned (DemonBlood#turn): wholly its race's now
			c.demon().setHalfBlood(null);
			changed = true;
		}
		if (bloodline.isBeast() && !c.demon().begun()) {
			c.demon().set(0, 0);
			if (c.isMortal() && !c.hasShatteredMeridians()) {
				c.awaken(0);
				c.setMortal(false);
			}
			player.sendSystemMessage(Component.translatable(ModLang.MSG_DEMON_CORE, bloodline.getDisplayName(),
					element(bloodline).getDisplayName()).withStyle(ChatFormatting.DARK_RED));
			player.playNotifySound(SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.4f, 1.6f);
			Journal.note(player, "demon_path", ModLang.JOURNAL_DEMON_PATH, Component.translatable(ModLang.JOURNAL_DEMON_PATH_TEXT,
					bloodline.getDisplayName(), element(bloodline).getDisplayName()));
			changed = true;
		}
		if (bloodline.isBeast() && c.demon().bloodRealm() < 0) { // born with its race's blood awake to Qi Refining
			c.demon().setBloodRealm(Realm.QI_REFINING.ordinal());
			changed = true;
		}
		if (changed) {
			CultivationManager.markDirty(player.server);
			CultivationManager.refresh(player);
			Spells.sync(player);
		}
	}

	/**
	 * A demon's core opens the meridians it is born with, so no demon keeps Shattered Meridians: one rolled them as it joined, before its
	 * blood was chosen, is given another physique (rolled again until it isn't those: Physiques#give tells it), and the core it was born
	 * with opens them (as {@link #born}), its Demon Path begun or not. Before the sweep of 2026-10-23 such a demon stayed a mortal with a
	 * demon core it could never cultivate. Not while its soul is in another's body (Physiques#give would give the body the physique): it
	 * is mended the next time it is born. Returns whether anything changed.
	 */
	private static boolean mendShattered(ServerPlayer player, PlayerCultivation c) {
		if (!c.hasShatteredMeridians() || CultivationManager.get(player) != c) return false;
		Physique physique = Physique.roll(player.getRandom());
		while (physique == Physique.SHATTERED_MERIDIANS) physique = Physique.roll(player.getRandom());
		Physiques.give(player, physique);
		if (c.isMortal() && c.demon().begun()) {
			c.awaken(0);
			c.setMortal(false);
		}
		return true;
	}

	/** A stage or more gained ({@code before} the rank it stood at): told, the spells its inheritance now teaches put on the wheel. */
	public static void afterRank(ServerPlayer player, int before) {
		PlayerCultivation c = CultivationManager.get(player);
		int rank = rank(c);
		player.displayClientMessage(Component.translatable(ModLang.MSG_DEMON_STAGE_UP, rankName(rank)).withStyle(ChatFormatting.RED), true);
		boolean any = false;
		for (Spell spell : Spell.values()) {
			if (spell.element() == null || spell.element() != element(race(c))) continue;
			if (spell.realmNeeded() <= before || spell.realmNeeded() > rank) continue;
			c.netherworld().addToWheel(spell);
			player.sendSystemMessage(Component.translatable(ModLang.MSG_DEMON_INHERITS, spell.getDisplayName()).withStyle(ChatFormatting.RED));
			any = true;
		}
		if (any) player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 0.7f);
		CultivationManager.markDirty(player.server);
		CultivationManager.refresh(player);
		Spells.sync(player);
	}

	private DemonPath() {}
}
