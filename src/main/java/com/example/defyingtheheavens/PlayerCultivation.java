package com.example.defyingtheheavens;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * One player's cultivation state. Used on the server (authoritative) and as a mirror on the client.
 * <p>
 * realm/stage/cultivation are the player's TRUE cultivation and are never lowered by Realm Suppression. While the player
 * is in a lower realm (Overworld, Nether, End) the EFFECTIVE stage, which drives stats, is capped at
 * {@link #LOWER_REALM_CAP_REALM} - {@link #LOWER_REALM_CAP_STAGE}, and nothing may advance past that cap; from
 * {@link #FREE_OF_LOWER_REALMS} on (either path), nothing holds a cultivator there at all.
 * Breakthroughs past the cap can only happen in the Upper Realm itself, not in the Spatial Gap either. In the Upper Realm,
 * meditation gathers {@link #UPPER_REALM_QI_MULTIPLIER} times as much cultivation as in the lower realms, and the realms
 * only it can sustain (Four Axis and above) need that many times more cultivation, so lower cultivators who reach it race
 * ahead while those realms still take real time.
 * <p>
 * Qi is a separate, spendable pool for spells, flight and other techniques. It refills by itself at the qi gather rate,
 * {@link #UPPER_REALM_QI_MULTIPLIER} times faster in the Upper Realm. Its maximum and gather rate follow the EFFECTIVE
 * stage, so suppression shrinks the pool too.
 * <p>
 * Separately, a stronger cultivator's Realm Suppress ability ({@link RealmSuppressSystem}) can put this one under
 * PRESSURE: the effective stage drops by {@link #getPressureStages()} more, and the qi pool and its gathering shrink by
 * {@link #getPressurePenalty()}. Pressure is never saved; qi above the shrunken pool is held back, not lost, and returns
 * when the pressure lifts.
 * <p>
 * Every player starts as a MORTAL: no cultivation, no qi, no realm bonuses and no abilities, until a Marrow Cleansing Elixir
 * opens their meridians ({@link #awaken}) and they begin at Qi Refining Early. Saves from before mortals existed load as
 * cultivators. Breaking into Foundation Building and Core Formation also takes a pill ({@link #requiresPill}), eaten at Grand
 * Perfection to prepare the breakthrough ({@link #prepareBreakthrough}).
 * <p>
 * The heaven methods (HeavenMethods) ride on the cultivation bar rather than make it: one cultivates with none (more slowly), a
 * method known is understood as far as the realm has come, and only a major breakthrough waits on one, of the realm ahead or deeper
 * ({@link #isHeldByMethod}). A fall (a failed tribulation, the nascent soul lost, the Chief Judge's gaze) takes the methods' layers
 * past the stage fallen to with it ({@link #setBackTo}). Cultivator NPCs advance by their own reckoning (CultivatorNpc#advance).
 */
public class PlayerCultivation {
	/** The most the lower realms can sustain. */
	public static final Realm LOWER_REALM_CAP_REALM = Realm.HEAVENLY_BEING;
	public static final Stage LOWER_REALM_CAP_STAGE = Stage.GRAND_PERFECTION;
	private static final int CAP_RANK = rank(LOWER_REALM_CAP_REALM, LOWER_REALM_CAP_STAGE);
	/**
	 * From this realm on (either path's), the lower realms hold no one down (the user's ask, 2026-10-22: "once reaching void shattering
	 * realm the lower realm no longer supresses you"): a cultivator wields its whole might there, and gathers there as the thin qi lets
	 * it ({@link #beyondLowerRealms}). Breaking through still wants the Upper Realm ({@link #isBreakthroughLocked}).
	 */
	public static final Realm FREE_OF_LOWER_REALMS = Realm.VOID_SHATTERING;
	private static final int FREE_RANK = rank(FREE_OF_LOWER_REALMS, Stage.EARLY);
	/** The very top of cultivation, every path's: the last realm's Grand Perfection (Heavenly Lord's since phase 3, 2026-10-26; True Immortal's before). */
	public static final int LAST_RANK = rank(Realm.values()[Realm.values().length - 1], Stage.GRAND_PERFECTION);
	/**
	 * The Upper Realm's dense qi: everything meditation gathers there (Ring of Power bonus included) and the qi pool's
	 * refill are multiplied by this. The cultivation requirements of upper-realm-only realms are multiplied by it too (see
	 * {@link #cultivationRequired()}).
	 */
	public static final double UPPER_REALM_QI_MULTIPLIER = 10.0;
	/**
	 * The Great Void Realm's denser qi (2026-10-25), as the Upper Realm's is: everything meditation gathers there and the qi pool's
	 * refill are multiplied by this ({@link #placeFactor}: RealmSuppressionHandler sets it as the place's own), and the realms only it
	 * sustains at their pace ({@link #GREAT_VOID_REALMS_FROM} and above) need that many times their base (the user's pick: "like the Upper
	 * Realm rule"), so those realms take as long there as before and ten times longer below it, and a Dao Integration carried up races
	 * ahead. The years spent stay as they were (Lifespan#placeSaving reckons the place against the realm's own need, {@link #qiNeed}).
	 */
	public static final double GREAT_VOID_QI_MULTIPLIER = 100.0;
	/** The first realm the Great Void alone sustains at its pace: the breach is torn from it on (VoidBreach). */
	public static final Realm GREAT_VOID_REALMS_FROM = Realm.VOID_SHATTERING;
	/**
	 * The Immortal Realm's qi, immortal qi (phase 2, 2026-10-25), as the Great Void's is to its: a thousand times the lower realms'
	 * ({@link #placeFactor}: RealmSuppressionHandler sets it as the place's own), and the realm only it sustains at its pace
	 * ({@link #IMMORTAL_REALMS_FROM}) needs that many times its base (the Great Void's rule a step up), so True Immortal takes as long
	 * there as it did in the Great Void and ten times longer anywhere below; an Entering Nirvana carried up races ahead. The years
	 * spent stay as they were (Lifespan#placeSaving).
	 */
	public static final double IMMORTAL_QI_MULTIPLIER = 1000.0;
	/** The first realm the Immortal Realm alone sustains at its pace (and every realm of the ladder past it, phase 3). */
	public static final Realm IMMORTAL_REALMS_FROM = Realm.TRUE_IMMORTAL;
	/** Each Cultivation Pill raises pill resistance by this much; the next one works that much less. */
	public static final double PILL_RESISTANCE_PER_PILL = 0.25;
	/** Pill resistance never passes this, so a pill always does something. */
	public static final double MAX_PILL_RESISTANCE = 0.9;
	/** The body clears one pill's worth of resistance every ten minutes. */
	public static final double PILL_RESISTANCE_DECAY_PER_SECOND = PILL_RESISTANCE_PER_PILL / 600.0;
	/** Meditation refines unrefined qi at this many times its own cultivation rate, on top of that rate. */
	public static final double REFINE_RATE = 2.0;
	/** Slots on the ability wheel (held open by a key to switch abilities without the menu). */
	public static final int WHEEL_SLOTS = 8;

	/** No cultivation at all until a Marrow Cleansing Elixir opens the meridians (see {@link #awaken}). */
	private boolean mortal = true;
	/** A mortal's body tempering (see {@link Tempering}): the stage, and progress toward the next one. */
	private MortalStage mortalStage = MortalStage.LOW;
	private double tempering;
	private Realm realm = Realm.QI_REFINING;
	private Stage stage = Stage.EARLY;
	/** Progress toward the next stage. */
	private double cultivation;
	/**
	 * The spendable qi pool; may briefly exceed {@link #maxQi()} after the maximum drops, until {@link #gatherQi} trims it
	 * (never while under pressure: see {@link #heldQi()}).
	 */
	private double qi;
	/** A True Immortal's immortal essence (ImmortalEssence), beside its qi: filled only in the Immortal Realm. */
	private double essence;
	private boolean lowerRealmBound;
	/** Abilities switched off on the Abilities tab (or never switched on, for those that start off); everything else is on. */
	private final EnumSet<Ability> disabledAbilities = Ability.offByDefault();
	/**
	 * The ability wheel's slots, clockwise from the top (null: empty); each ability sits in one slot at most. Saved and synced.
	 * It starts with the abilities in their menu order, so the wheel works before the player has arranged it.
	 */
	private final Ability[] wheel = defaultWheel();
	/** Rumours told to this player (see Journal). Saved, sent on its own packet. */
	private final List<Journal.Entry> journal = new ArrayList<>();
	/** The Netherworld's hold on them: ghostly qi, yin corruption, the Soul River. Saved only when not at its defaults. */
	private final NetherworldState netherworld = new NetherworldState();
	/** The heaven arts known (see HeavenMethods), understood as far as this record's realm stands. Saved only when one is. */
	private final HeavenState heaven = new HeavenState(this);
	/** The Demon Path, the demon races' (DemonPath), and the blood the record is of. Saved when begun. */
	private final DemonState demon = new DemonState();
	/** The Body Path, the body's own (BodyPath, 2026-11-01). Saved when begun. */
	private final BodyState body = new BodyState();
	/** An immortal's Laws (Laws, phase 3) and the Five Decays' reckoning with it (FiveDecays). Saved once any of it is. */
	private final LawState laws = new LawState();
	/** Synced but not saved: re-evaluated from the player's dimension on every join. */
	private boolean inUpperRealm;
	/**
	 * Synced but not saved, as {@link #inUpperRealm}: whether the body stands in the Immortal Realm, the only place a breakthrough into
	 * True Immortal or past it may be made ({@link #isImmortalRealmLocked}).
	 */
	private boolean inImmortalRealm;
	/** Synced but not saved (SmallWorlds#onJoin sets it from the world's records): whether they have refined a small world of their own. */
	private boolean smallWorld;
	/**
	 * How dense ordinary qi is where they stand, against the lower realms' (1): space's thin qi, a planet's own (AstralRealm sets it
	 * as they move; synced, not saved). The Upper Realm's is {@link #UPPER_REALM_QI_MULTIPLIER} regardless.
	 */
	private double placeQi = 1.0;
	/** Realm Suppress from a stronger cultivator (see {@link RealmSuppressSystem}): synced but never saved. */
	private int pressureStages;
	private double pressurePenalty;

	// Alchemy (see PillItem): saved and synced.
	/** The realm a breakthrough pill has prepared the way into (null: none), and the share of its first stage it grants. */
	private Realm preparedRealm;
	private double preparedBonus;
	/** Extra qi gathering from a Qi Gathering Pill (0.5 = +50%), for as long as its effect lasts (see QiManager). */
	private double qiBoost;
	/**
	 * Medicinal toxicity (stored as pill resistance): how much less the next Cultivation Pill or Cultivation Fruit does (0 to
	 * {@link #MAX_PILL_RESISTANCE}); it wears off over time.
	 */
	private double pillResistance;
	/**
	 * Unrefined qi from pills and fruit: it only becomes cultivation while meditating, at {@link #REFINE_RATE} times the
	 * meditation rate (see MeditationManager).
	 */
	private double medicinalQi;
	/** While the soul is in the Inner Realm: where the body is (see {@link InnerRealm}); null otherwise. Saved. */
	private net.minecraft.nbt.CompoundTag innerReturn;
	/**
	 * While the nascent soul is out of the body (see {@link SoulProjection}): where the body sits and how it was. Saved, so a crash
	 * or a stop with the soul out still ends with the player back in their body; null otherwise.
	 */
	private net.minecraft.nbt.CompoundTag soulReturn;
	/**
	 * The harm the nascent soul carries and hasn't mended yet (health below its whole, SoulProjection#mendSouls): kept from one going
	 * out to the next, mended only while the soul rests in a body (its own, or one it possesses). Saved and synced; 0 when whole.
	 */
	private float soulWounds;
	/**
	 * A possession under way ({@link Possession}): for a soul in another's body, whose body and its own things put by ("Tenant",
	 * "Body", "Npc", "Stash"); for a player whose body is held, by whom and their game mode before ("Held", "By", "Mode", and
	 * "Returned": their body's things waiting for them after a crash). Saved, so a crash mid-way is put right as each comes back;
	 * null otherwise.
	 */
	private net.minecraft.nbt.CompoundTag possession;
	/** The techniques learned from manuals (Technique: TechniqueManualItem), known for good. Saved and synced. */
	private final java.util.EnumSet<Technique> techniques = java.util.EnumSet.noneOf(Technique.class);
	/** Spells learned from a manual, apart from any method (TechniqueManualItem; Spell#isKnown). Saved and synced. */
	private final java.util.EnumSet<Spell> manualSpells = java.util.EnumSet.noneOf(Spell.class);
	/**
	 * A clone split off this body (Clones): where the body not played stands, what it carries, the clone's own cultivation (its qi),
	 * and whether its player is in it now. Saved, so it outlasts a logout or a crash; null with none out.
	 */
	private net.minecraft.nbt.CompoundTag clone;
	/** The game time before which no clone may be split off again, after one was lost (Clones#REFORM_TICKS): saved; 0 for none. */
	private long cloneReadyAt;
	/**
	 * The game time this one last met its heart demon (QiSurges#DEMON_COOLDOWN): saved; 0 for never. Kept only in memory by server
	 * tick before the sweep of 2026-10-23, a relog brought the demon (and its reward) back at once.
	 */
	private long heartDemonAt;
	/** The nascent soul's state ({@link SoulProjection.State} ordinal): synced, never saved. */
	private int soulState;

	/**
	 * The heavens' leave to cultivate past Qi Refining Mid, granted by the Ritual to the Heavens ({@link HeavenRitual}); until
	 * then cultivation stops full at Qi Refining Mid. Saved and synced; anyone already past Qi Refining Mid has it.
	 */
	private boolean heavensLeave;
	/** Heaven's Favour from a generous offering (0 none, up to 3): every cultivation bonus and cultivation speed, raised. Saved and synced. */
	private int favour;
	/** Server-only, saved: the game day a Ritual to the Heavens last failed on; no new one until the next dawn. -1: none. */
	private long ritualFailedDay = -1;

	/** The cultivator's path, {@link Alignment#MIN} (devil) to {@link Alignment#MAX} (saint); saved and synced. */
	private int alignment;

	/** The body they were born with (see Physique): null until rolled, on their first join. Saved and synced. */
	private Physique physique;
	/** Its marrow washed by the Marrow-Washing Fruit (the Cave Abode's, once a life): its physique a grade higher ({@link #physiqueGrade}). */
	private boolean marrowWashed;
	/** A Myriad Form Body's two forms (Physique#rollForms): bodies it was born with besides, all their gifts its own. Saved and synced. */
	private final EnumSet<Physique> forms = EnumSet.noneOf(Physique.class);
	/** Three or True Element Roots (or a form of them): the elements whose heaven methods they may take up. Saved and synced. */
	private final EnumSet<QiElement> rootElements = EnumSet.noneOf(QiElement.class);
	/**
	 * Shattered Meridians: how far past a mortal's Peak the body has been refined (BodyRefining's stage, 0 none yet); the progress
	 * toward the next is {@link #tempering}. Saved and synced.
	 */
	private int bodyRefining;
	/** Extra qi gathering from cultivator clothing worn (see ClothingItem#qiGatherBonus): synced, not saved. */
	private double gearQiBonus;

	// Server-only bookkeeping for the Spatial Gap (not synced).
	private SpatialTrialHandler.Route pendingTrial = SpatialTrialHandler.Route.NONE;
	private boolean fallProtected;
	/** Torn into the Spatial Gap from the Upper Realm (SpatialTrialHandler#tear): tearing out leads back there, not to the Overworld. */
	private boolean gapFromUpper;
	/**
	 * Server-only, saved: a Heavenly Tribulation is under way. Set when one starts and cleared when it ends, so a player who
	 * leaves mid-trial (logging out, quitting, the game closing) still carries it on their return, where it counts as failed
	 * (see TribulationManager#onJoin).
	 */
	private boolean inTribulation;

	public Realm getRealm() { return realm; }
	public Stage getStage() { return stage; }
	public double getCultivation() { return cultivation; }

	/** Sets the realm and stage outright (commands, sync, tests); whoever has one is a cultivator, no longer a mortal. */
	public void setState(Realm realm, Stage stage, double cultivation) {
		this.mortal = false;
		this.realm = realm;
		this.stage = stage;
		this.cultivation = Math.max(0, cultivation);
		if (rank(realm, stage) > RITUAL_RANK) heavensLeave = true; // whoever is already past the ritual had the heavens' leave
	}

	// --- The Ritual to the Heavens (see HeavenRitual) ---

	/** The stage the heavens' leave is needed to leave: Qi Refining Mid. */
	public static final int RITUAL_RANK = rank(Realm.QI_REFINING, Stage.MID);
	/** What each step of Heaven's Favour adds to every cultivation bonus and to cultivation speed. */
	public static final double FAVOUR_PER_STEP = 0.05;

	public boolean hasHeavensLeave() { return heavensLeave; }

	public void setHeavensLeave(boolean leave) { heavensLeave = leave; }

	public int getFavour() { return favour; }

	public void setFavour(int favour) { this.favour = Math.max(0, Math.min(3, favour)); }

	/** What Heaven's Favour multiplies every cultivation bonus, the qi pool, its gathering and cultivation speed by. */
	public double favourFactor() { return 1 + FAVOUR_PER_STEP * favour; }

	public long getRitualFailedDay() { return ritualFailedDay; }

	public void setRitualFailedDay(long day) { ritualFailedDay = day; }

	/** As if the ritual had never been asked (an op setting a cultivator back to or below Qi Refining Mid): no leave, no Favour. */
	public void resetRitual() {
		heavensLeave = false;
		favour = 0;
		ritualFailedDay = -1;
	}

	/**
	 * At the stage only the heavens' leave lets one leave, without it: Qi Refining Mid. A Heaven Sacred Body has it from birth, and a
	 * Heaven-Defying Body never asks it.
	 */
	public boolean needsHeavensLeave() {
		return !mortal && !heavensLeave && !hasPhysique(Physique.HEAVEN_SACRED_BODY) && !hasPhysique(Physique.HEAVEN_DEFYING_BODY)
				&& rank(realm, stage) == RITUAL_RANK;
	}

	// --- The body they were born with (see Physique) ---

	/** Their physique, or null until it is rolled (their first join). */
	public Physique getPhysique() { return physique; }

	/** Their physique, or a plain mortal body until one is rolled. */
	public Physique physique() { return physique == null ? Physique.FIVE_ELEMENT_ROOTS : physique; }

	public void setPhysique(Physique physique) { this.physique = physique; }

	/** A Myriad Form Body's forms (empty for any other body). */
	public java.util.Set<Physique> getForms() { return forms; }

	public void setForms(java.util.Collection<Physique> bodies) {
		forms.clear();
		forms.addAll(bodies);
	}

	/** Born with {@code body}: their physique, or one of a Myriad Form Body's forms. Ask this, not {@link #physique()} ==. */
	public boolean hasPhysique(Physique body) { return physique() == body || forms.contains(body); }

	public boolean isMarrowWashed() { return marrowWashed; }

	public void setMarrowWashed(boolean washed) { marrowWashed = washed; }

	/** Its physique's grade as it stands: its own, a grade higher once its marrow is washed (never past Immortal). */
	public Physique.Grade physiqueGrade() {
		Physique.Grade grade = physique().grade();
		return marrowWashed ? Physique.Grade.values()[Math.min(Physique.Grade.values().length - 1, grade.ordinal() + 1)] : grade;
	}

	/** Its talent (Lifespan#talent): its physique's (Physique#talent), a grade higher's once its marrow is washed. */
	public double physiqueTalent() {
		Physique.Grade base = physique() == Physique.ETERNAL_REINCARNATION_BODY ? Physique.Grade.LOW : physique().grade();
		return marrowWashed ? Physique.Grade.values()[Math.min(Physique.Grade.values().length - 1, base.ordinal() + 1)].talent() : physique().talent();
	}

	/** Its small edge to either path's pace (Physique#speed), a grade higher's once its marrow is washed. */
	public double physiqueSpeed() {
		Physique.Grade base = physique() == Physique.ETERNAL_REINCARNATION_BODY ? Physique.Grade.LOW : physique().grade();
		return marrowWashed ? Physique.Grade.values()[Math.min(Physique.Grade.values().length - 1, base.ordinal() + 1)].speed() : physique().speed();
	}

	/** What the heaven path's cultivation is multiplied by for the body they were born with (Physique#cultivationFactor, its forms' too). */
	public double physiqueCultivationFactor() {
		double factor = physique().cultivationFactor() * physiqueSpeed(); // its grade's small edge (Physique#speed)
		for (Physique form : forms) factor *= form.cultivationFactor();
		return factor;
	}

	/** What the ghost path's cultivation is multiplied by for the body they were born with (Physique#ghostFactor, its forms' too). */
	public double physiqueGhostFactor() {
		double factor = physique().ghostFactor() * physiqueSpeed(); // its grade's small edge (Physique#speed)
		for (Physique form : forms) factor *= form.ghostFactor();
		return factor;
	}

	/** What the qi pool and its gathering are multiplied by for the body they were born with (Physique#qiFactor, its forms' too). */
	public double physiqueQiFactor() {
		double factor = physique().qiFactor();
		for (Physique form : forms) factor *= form.qiFactor();
		return factor;
	}

	/** How many elements their roots are of (0: no limit), a form's roots counting as the body's own. */
	public int rootCount() {
		int count = physique().rootCount();
		for (Physique form : forms) count = Math.max(count, form.rootCount());
		return count;
	}

	/** Three or True Element Roots: their roots' elements (empty for any other physique). */
	public java.util.Set<QiElement> getRootElements() { return rootElements; }

	public void setRootElements(java.util.Collection<QiElement> elements) {
		rootElements.clear();
		rootElements.addAll(elements);
	}

	/** Whether their roots let them take up a heaven method of {@code element}. */
	public boolean rootsAllow(QiElement element) { return rootCount() == 0 || rootElements.contains(element); }

	/** Shattered Meridians: the stage of body refining past a mortal's Peak (0 none yet). */
	public int getBodyRefining() { return bodyRefining; }

	// --- Lifespan (Lifespan) ---

	/** The age, in years (a game day online a year): one clock, alive and dead alike (Lifespan). */
	private double age = Lifespan.START_AGE;
	/**
	 * Years of lifespan won besides the realms' (the Axis of Longevity's, taken from those whose wishes were granted; Longevity
	 * Pills').
	 */
	private double extraYears;
	/** Longevity Pills taken this life: each works a share less than the one before (PillItem#longevityYears). Saved. */
	private int longevityPills;

	public double age() { return age; }
	public void setAge(double years) { age = Math.max(0, years); }
	public double extraYears() { return extraYears; }
	public void setExtraYears(double years) { extraYears = Math.max(0, years); }

	/**
	 * Settlements' fortune shared with this one (Wishes#give) and not yet absorbed toward its Axis of Fortune, in Low stones' worth, as
	 * reckoned on the game day {@link #fortuneOwedDay} (Wishes#owedFortune lets it lapse day by day). Saved.
	 */
	private double fortuneOwed;
	private long fortuneOwedDay;

	public double fortuneOwed() { return fortuneOwed; }
	public long fortuneOwedDay() { return fortuneOwedDay; }
	public void setFortuneOwed(double worth, long day) {
		fortuneOwed = Math.max(0, worth);
		fortuneOwedDay = day;
	}

	/** The lifespan tribulation's ticks of power so far (LifespanTribulation), or -1: none. Saved, so it waits through a logout. */
	private int lifespanTrial = -1;
	/** Died while the lifespan tribulation ran: the life ends whole as they come back (LifespanTribulation#onRespawn). Saved. */
	private boolean lifeEnded;

	public int lifespanTrial() { return lifespanTrial; }
	public void setLifespanTrial(int ticks) { lifespanTrial = Math.max(-1, ticks); }
	public boolean lifeEnded() { return lifeEnded; }
	public void setLifeEnded(boolean ended) { lifeEnded = ended; }
	public int longevityPills() { return longevityPills; }
	public void setLongevityPills(int count) { longevityPills = Math.max(0, count); }

	/**
	 * The pace its meditation goes at (the Cultivation tab: x1 its own, up to Lifespan#MEDITATION_SPEEDS), its years paid as it goes
	 * (Lifespan#pacePrice: what it wins costs the more years, Lifespan#seclude). Saved.
	 */
	private int meditationSpeed = 1;

	public int meditationSpeed() { return meditationSpeed; }
	public void setMeditationSpeed(int speed) { meditationSpeed = Math.max(1, Math.min(Lifespan.MEDITATION_SPEEDS, speed)); }

	// --- The four axes of virtue (FourAxis) ---

	/** How far each axis is filled, in its own measure (FourAxis#need: years, a stone's worth, hearts, stages), by its place. */
	private final int[] axisProgress = new int[FourAxis.Axis.values().length];

	public int axisProgress(FourAxis.Axis axis) { return axisProgress[axis.ordinal()]; }
	public void setAxisProgress(FourAxis.Axis axis, int progress) { axisProgress[axis.ordinal()] = Math.max(0, progress); }

	/** The obsession named before the tribulation into Heavenly Being (Obsession), or null: none named yet. Lost only with a spent life. */
	private FourAxis.Axis obsession;

	public FourAxis.Axis obsession() { return obsession; }
	public void setObsession(FourAxis.Axis obsession) { this.obsession = obsession; }

	/**
	 * The breakthrough cinematics this cultivator has seen in full (Cinematics: "path:realm" keys). The first time a realm is reached
	 * plays the full cinematic, every later time the short one. A spent life starts a fresh record (Lifespan), so a new life's first
	 * breakthroughs play in full again.
	 */
	private final java.util.Set<String> cinematicsSeen = new java.util.HashSet<>();

	public boolean hasSeenCinematic(String key) { return cinematicsSeen.contains(key); }
	public void markCinematicSeen(String key) { cinematicsSeen.add(key); }

	/**
	 * The methods learned from Method Manuals (CultivationMethod#fromManual): how far each one's volumes reach (a realm's ordinal); and
	 * the method each path practises (CultivationMethods#practised: none chosen, its orthodox one). The methods overhaul's phase 2.
	 */
	private final java.util.EnumMap<CultivationMethod, Integer> methodReach = new java.util.EnumMap<>(CultivationMethod.class);
	private final java.util.EnumMap<TwoPaths.Path, CultivationMethod> practising = new java.util.EnumMap<>(TwoPaths.Path.class);

	/** How far {@code method}'s volumes learned reach (a realm's ordinal), or -1 if none are known. */
	public int methodReach(CultivationMethod method) { return methodReach.getOrDefault(method, -1); }

	public void setMethodReach(CultivationMethod method, int realm) {
		if (realm < 0) methodReach.remove(method);
		else methodReach.put(method, realm);
	}

	/** The methods with volumes learned from manuals. */
	public java.util.Set<CultivationMethod> methodsLearned() { return java.util.Collections.unmodifiableSet(methodReach.keySet()); }

	/** The method {@code path} practises as chosen, or null: its orthodox one. */
	public CultivationMethod practising(TwoPaths.Path path) { return practising.get(path); }

	public void setPractising(TwoPaths.Path path, CultivationMethod method) {
		if (method == null || method.path() != path) practising.remove(path);
		else practising.put(path, method);
	}

	/** The demon beast bound to it (Spirit Beast Bond: SpiritBonds), or null: one at a time. */
	private java.util.UUID spiritBeast;

	public java.util.UUID spiritBeast() { return spiritBeast; }
	public void setSpiritBeast(java.util.UUID beast) { this.spiritBeast = beast; }

	/** The natal treasure bound to one's core (NatalTreasures: the id written on it), or null: one at a time. */
	private java.util.UUID natalTreasure;
	/** Until when (game time) one's soul is wounded: a natal treasure broken, or its bond severed (NatalTreasures#wound); 0 none. */
	private long soulWoundUntil;
	/** A wounded soul now (NatalTreasures, each second; the client's own by its effects: ModEffects#SOUL_WOUND): half the qi pool. Not saved. */
	private boolean soulWounded;

	public java.util.UUID natalTreasure() { return natalTreasure; }
	public void setNatalTreasure(java.util.UUID id) { this.natalTreasure = id; }
	public long soulWoundUntil() { return soulWoundUntil; }
	public void setSoulWoundUntil(long until) { this.soulWoundUntil = Math.max(0, until); }
	public boolean soulWounded() { return soulWounded; }
	public void setSoulWounded(boolean wounded) { this.soulWounded = wounded; }

	/** One's personal disciple (PersonalDisciples: a cultivator's UUID), or null: one at a time. */
	private java.util.UUID personalDisciple;
	/** Until when (game time) one mourns a disciple that died, taking no other; 0 none. */
	private long discipleMournUntil;

	public java.util.UUID personalDisciple() { return personalDisciple; }
	public void setPersonalDisciple(java.util.UUID id) { this.personalDisciple = id; }
	public long discipleMournUntil() { return discipleMournUntil; }
	public void setDiscipleMournUntil(long until) { this.discipleMournUntil = Math.max(0, until); }

	/**
	 * The title one has taken (PlayerTitles; the user's ask, 2026-10-27: "from void shattering onwards ... name themselves or give themselves
	 * a title"), "" for none. Kept below Void Shattering, only not shown or used there.
	 */
	private String epithet = "";

	public String epithet() { return epithet; }
	public void setEpithet(String epithet) { this.epithet = epithet == null ? "" : epithet; }

	/** At a Four Axis stage's bottleneck with its axis of virtue not yet complete: the breakthrough waits on it (FourAxis). */
	public boolean isHeldByAxis() {
		return isAtBottleneck() && FourAxis.holds(this, rank(realm, stage));
	}

	/** Points put into each stat (StatPoints), by the stat's place. */
	private final int[] statPoints = new int[StatPoints.Stat.values().length];

	/**
	 * The order the points were put in (a stat's place for each point, the first first): a fall in cultivation takes back the last
	 * put in first, and keeps the rest where they were put (StatPoints#settle). Saved; a save from before it is read in stat order.
	 */
	private final java.util.ArrayList<Integer> statPointOrder = new java.util.ArrayList<>();

	public int getStatPoints(StatPoints.Stat stat) { return statPoints[stat.ordinal()]; }

	/** Sets {@code stat}'s points: more are put in last (in {@link #statPointOrder}); fewer are taken from its latest. */
	public void setStatPoints(StatPoints.Stat stat, int points) {
		int i = stat.ordinal();
		int target = Math.max(0, points);
		while (statPoints[i] < target) {
			statPointOrder.add(i);
			statPoints[i]++;
		}
		while (statPoints[i] > target) {
			statPointOrder.remove(statPointOrder.lastIndexOf(i));
			statPoints[i]--;
		}
	}

	/** Takes back the point put in last (StatPoints#settle). @return its stat, or null if none is spent */
	public StatPoints.Stat takeBackLastStatPoint() {
		if (statPointOrder.isEmpty()) return null;
		int i = statPointOrder.remove(statPointOrder.size() - 1);
		statPoints[i] = Math.max(0, statPoints[i] - 1);
		return StatPoints.Stat.byIndex(i);
	}

	/** The points' order (a stat's place for each point, the first first), for saving and the game tests. */
	public int[] statPointOrder() {
		return statPointOrder.stream().mapToInt(Integer::intValue).toArray();
	}

	/** Every point spent, all stats together. */
	public int statPointsSpent() {
		int spent = 0;
		for (int points : statPoints) spent += points;
		return spent;
	}

	public void clearStatPoints() {
		java.util.Arrays.fill(statPoints, 0);
		statPointOrder.clear();
	}

	/** Stat points given by Ancient Essence (a secret realm's: AncientEssenceItem), over those the realms earn (StatPoints#earned). */
	private int essencePoints;

	public int essencePoints() { return essencePoints; }

	public void addEssencePoint() { essencePoints++; }

	/** As the server told it (the client's copy, ModPackets#sendSync). */
	public void setEssencePoints(int points) { essencePoints = Math.max(0, points); }

	/** The practice gathered in each craft (CraftMastery), by the craft's place: kept for life, carried over a reincarnation. */
	private final int[] mastery = new int[CraftMastery.Craft.values().length];

	public int getMastery(CraftMastery.Craft craft) { return mastery[craft.ordinal()]; }

	public void setMastery(CraftMastery.Craft craft, int practice) { mastery[craft.ordinal()] = Math.max(0, practice); }

	/**
	 * Heaven's brand on them (the Tribulation Spear's art, LegendaryWeaponItem#heavensBrand): how many percent more bolts each of their
	 * heavenly tribulations brings, for good (TribulationManager#branded; LegendaryWeaponItem#BRAND_MOST at most). Carried over a reincarnation.
	 */
	private int tribulationBrand;

	public int getTribulationBrand() { return tribulationBrand; }

	public void setTribulationBrand(int percent) { tribulationBrand = Math.max(0, Math.min(LegendaryWeaponItem.BRAND_MOST, percent)); }

	/** The ability selected on the ability wheel, which the Use Selected Ability key switches (null: none yet). */
	private Ability selectedAbility;

	public Ability getSelectedAbility() { return selectedAbility; }

	public void setSelectedAbility(Ability ability) { selectedAbility = ability; }

	public void setBodyRefining(int stage) { bodyRefining = Math.max(0, Math.min(BodyRefining.LAST, stage)); }

	/** Born with shattered meridians: they can't cultivate, and temper the body instead. */
	public boolean hasShatteredMeridians() { return physique == Physique.SHATTERED_MERIDIANS; }

	/** {@link #needsHeavensLeave()} with the stage's cultivation full: the stage goes no further until the ritual is done. */
	public boolean isAtRitualGate() { return needsHeavensLeave() && cultivation >= cultivationRequired(); }

	/** No more cultivation fits: at a tribulation's bottleneck or at the Ritual to the Heavens' gate. */
	public boolean isStalled() { return isAtBottleneck() || isAtRitualGate(); }

	// --- The Laws' gate (see HeavenMethods#opensWay) ---

	/**
	 * At Grand Perfection's bottleneck with the realm ahead past True Immortal and the Laws it wants not yet comprehended (Laws#opensWay).
	 * Below it no scripture holds a breakthrough back (the user's rule, 2026-10-31): one breaks through without Circulation's volume for
	 * the realm ahead, and gathers nothing there until one is found (HeavenMethods#canGain).
	 */
	public boolean isHeldByMethod() {
		return isAtBottleneck() && stage.isLast() && !isMaxed() && realm.next().isPastTrueImmortal() && !HeavenMethods.opensWay(this, realm.next());
	}

	// --- The mortal path ---

	public boolean isMortal() { return mortal; }

	public void setMortal(boolean mortal) { this.mortal = mortal; }

	public MortalStage getMortalStage() { return mortalStage; }

	public double getTempering() { return tempering; }

	/** Tempering the current mortal stage needs to reach the next (0 at Peak: past it, the Body Path's, BodyPath). */
	public double temperingRequired() {
		return mortalStage.getTemperingToNext();
	}

	/**
	 * Whether a mortal's tempering can still take this body further: a mortal below Peak. Past it the body is the Body Path's (BodyPath; the
	 * user's ask of 2026-11-01: anyone's, Shattered Meridians' body refining with it).
	 */
	public boolean canTemper() {
		return mortal && !mortalStage.isLast();
	}

	public void setMortalState(MortalStage stage, double tempering) {
		this.mortalStage = stage;
		this.tempering = Math.max(0, tempering);
		if (!canTemper()) this.tempering = 0;
	}

	/** Mortal Peak: the body can take a Marrow Cleansing Elixir. */
	public boolean isMortalPeak() { return mortal && mortalStage.isLast(); }

	/**
	 * Adds tempering to a mortal's body, moving up through the stages; nothing past Peak.
	 *
	 * @return true if at least one stage was gained
	 */
	public boolean addTempering(double amount) {
		if (!canTemper() || amount <= 0) return false;
		boolean advanced = false;
		tempering += amount;
		while (canTemper() && tempering >= temperingRequired()) {
			tempering -= temperingRequired();
			mortalStage = mortalStage.next();
			advanced = true;
		}
		if (!canTemper()) tempering = 0;
		return advanced;
	}

	/**
	 * A Marrow Cleansing Elixir opens a mortal's meridians: they become a Qi Refining Early cultivator, starting with
	 * {@code startFraction} of that stage's cultivation already gathered.
	 */
	public void awaken(double startFraction) {
		setState(Realm.QI_REFINING, Stage.EARLY, 0);
		cultivation = cultivationRequired() * Math.max(0, Math.min(1, startFraction));
		qi = 0;
	}

	// --- Breakthrough pills ---

	/** Breaking into these realms takes a pill on top of the tribulation: Foundation Building and Core Formation. */
	public static boolean requiresPill(Realm target) {
		return target == Realm.FOUNDATION_BUILDING || target == Realm.CORE_FORMATION;
	}

	/** At the Grand Perfection before {@code target}: the moment a breakthrough pill for it can be taken. */
	public boolean canPrepare(Realm target) {
		return !mortal && stage.isLast() && !realm.isLast() && realm.next() == target && preparedRealm != target;
	}

	public Realm getPreparedRealm() { return preparedRealm; }

	public double getPreparedBonus() { return preparedBonus; }

	/** A breakthrough pill has been taken: the breakthrough into {@code target} may go ahead and starts {@code bonus} of the way in. */
	public void prepareBreakthrough(Realm target, double bonus) {
		preparedRealm = target;
		preparedBonus = Math.max(0, Math.min(1, bonus));
	}

	/** The next breakthrough leads into a realm that needs a pill, and none has been taken for it yet. */
	public boolean isMissingBreakthroughPill() {
		return !mortal && stage.isLast() && !realm.isLast() && requiresPill(realm.next()) && preparedRealm != realm.next();
	}

	// --- Qi Gathering Pills and pill resistance ---

	public double getQiBoost() { return qiBoost; }

	public void setQiBoost(double boost) { qiBoost = Math.max(0, boost); }

	public double getPillResistance() { return pillResistance; }

	public double getMedicinalQi() { return medicinalQi; }

	public net.minecraft.nbt.CompoundTag getInnerReturn() { return innerReturn; }

	public void setInnerReturn(net.minecraft.nbt.CompoundTag back) { innerReturn = back; }

	public net.minecraft.nbt.CompoundTag getSoulReturn() { return soulReturn; }

	public void setSoulReturn(net.minecraft.nbt.CompoundTag back) { soulReturn = back; }

	public float getSoulWounds() { return soulWounds; }

	public void setSoulWounds(float wounds) { soulWounds = Math.max(0, wounds); }

	public net.minecraft.nbt.CompoundTag getPossession() { return possession; }

	public void setPossession(net.minecraft.nbt.CompoundTag tag) { possession = tag; }

	public boolean knowsTechnique(Technique technique) { return techniques.contains(technique); }

	public java.util.Set<Technique> techniques() { return java.util.Collections.unmodifiableSet(techniques); }

	/** @return whether it was new */
	public boolean learnTechnique(Technique technique) { return techniques.add(technique); }

	public boolean knowsByManual(Spell spell) { return manualSpells.contains(spell); }

	public java.util.Set<Spell> manualSpells() { return java.util.Collections.unmodifiableSet(manualSpells); }

	/** @return whether it was new */
	public boolean learnFromManual(Spell spell) { return manualSpells.add(spell); }

	/** The client's mirror, as synced (ModPackets#sendSync): the techniques and manual spells as the server has them. */
	public void setTechniques(java.util.Set<Technique> known) {
		techniques.clear();
		techniques.addAll(known);
	}

	public void setManualSpells(java.util.Set<Spell> known) {
		manualSpells.clear();
		manualSpells.addAll(known);
	}

	public net.minecraft.nbt.CompoundTag getClone() { return clone; }

	/** The game time a new clone may be split off from, after one was lost (Clones#REFORM_TICKS); 0 or past: now. */
	public long cloneReadyAt() { return cloneReadyAt; }

	public void setCloneReadyAt(long gameTime) { cloneReadyAt = Math.max(0, gameTime); }

	/** The game time this one last met its heart demon (QiSurges); 0: never. */
	public long heartDemonAt() { return heartDemonAt; }

	public void setHeartDemonAt(long gameTime) { heartDemonAt = Math.max(0, gameTime); }

	/** A clone out (Clones), or none: the Clone switch shows which (on, as Soul Projection's is while the soul is out). */
	public void setClone(net.minecraft.nbt.CompoundTag tag) {
		clone = tag;
		setAbilityEnabled(Ability.CLONE, tag != null);
	}

	public SoulProjection.State getSoulState() { return SoulProjection.State.byIndex(soulState); }

	public void setSoulState(SoulProjection.State state) { soulState = state.ordinal(); }

	/** The nascent soul is out of the body (flying free, possessing, in another's body, or on its way back), not merely gathering to leave. */
	public boolean isSoulOut() {
		SoulProjection.State state = getSoulState();
		return state == SoulProjection.State.PROJECTED || state == SoulProjection.State.RECALLING || state == SoulProjection.State.INHABITING;
	}

	/**
	 * Qi Sense is open: switched on. A soul sets out with it open (it is how a nascent soul sees: SoulProjection#emerge), but may
	 * shut it while out like anyone else.
	 */
	public boolean isQiSenseOn() {
		return Ability.QI_SENSE.isUnlocked(this) && isAbilityEnabled(Ability.QI_SENSE);
	}

	// --- Soul Projection's numbers (see SoulProjection) ---

	/**
	 * The path the nascent soul is born of (TwoPaths#awakens): the heaven path once it stands at Nascent Soul, else the ghost path.
	 * The soul draws on that path's pool, and losing it is that path's fall (SoulProjection); how far it reaches and what it weighs go
	 * by the highest of the paths ({@link #soulRank}).
	 */
	public TwoPaths.Path soulPath() {
		TwoPaths.Path path = TwoPaths.awakens(this, Realm.NASCENT_SOUL, true);
		return path == null ? TwoPaths.Path.HEAVEN : path;
	}

	/**
	 * The rank Soul Projection reckons from: the highest of the paths', as wielded (TwoPaths#higherRank; the user's ask, 2026-10-30,
	 * possession and then the rest of the soul "to include the other paths as well": it was the soul's own path's), and never below
	 * Nascent Soul Early.
	 */
	private int soulRank() {
		return Math.max(rank(Realm.NASCENT_SOUL, Stage.EARLY), TwoPaths.higherRank(this, true));
	}

	/**
	 * Hearts the projected soul holds: 1, and 3 more for each stage the ghost path stands past Nascent Soul Early (10 at its Grand
	 * Perfection, 34 at Four Axis's), as wielded. The heaven path adds none (the user's call, 2026-10-19): a soul's strength is the
	 * ghost path's, so one born of the heaven path alone sets out on a single heart.
	 */
	public int soulHearts() {
		return 1 + 3 * Math.max(0, TwoPaths.ghostRank(this, true) - rank(Realm.NASCENT_SOUL, Stage.EARLY));
	}

	/** How far (blocks) the tether lets the soul stray from its body: from Void Shattering, without end ({@link #soulTetherEndless}). */
	public int soulTetherRadius() {
		if (soulTetherEndless()) return SoulProjection.ENDLESS_TETHER;
		return SoulProjection.TETHER_RADII[Math.min(SoulProjection.TETHER_RADII.length - 1, soulRank() - rank(Realm.NASCENT_SOUL, Stage.EARLY))];
	}

	/**
	 * From Void Shattering on (the highest of the paths, as wielded: {@link #soulRank}) the tether has no end (the user's ask,
	 * 2026-10-23): the soul goes as far as it will, at what it costs beside its body ({@link #soulCostPerSecond}, its reach always
	 * nothing).
	 */
	public boolean soulTetherEndless() {
		return soulRank() >= rank(Realm.VOID_SHATTERING, Stage.EARLY);
	}

	/**
	 * Qi a second the soul costs at {@code reach} (0 at the body, 1 at the tether's end): half of SoulProjection#SOUL_QI_BASE at the
	 * body, twice it at the end of the tether, and that much again on top while possessing. The same at every realm (the user's ask,
	 * 2026-10-23: it was the realm's own gathering, the same share of the pool at every realm, which ran a True Immortal's soul as dry
	 * as a Nascent Soul's): a Nascent Soul's still runs dry, a Heavenly Being's hardly, from Four Axis never. A soul born of the ghost
	 * path ({@link #soulPath}) costs ghost qi, reckoned the same way from what that pool gathers in the Netherworld
	 * (SoulProjection#GHOST_SOUL_BASE): it fills by the place's ghostly density, not by the realm.
	 */
	public double soulCostPerSecond(double reach, boolean possessing) {
		double base = soulPath() == TwoPaths.Path.GHOST ? SoulProjection.GHOST_SOUL_BASE : SoulProjection.SOUL_QI_BASE;
		return base * (0.5 + 1.5 * Math.max(0, Math.min(1, reach))) + (possessing ? base : 0);
	}

	public void setMedicinalQi(double amount) { medicinalQi = Math.max(0, amount); }

	/**
	 * A Cultivation Pill or Fruit: {@code amount} weakened by the current toxicity goes into the unrefined pool, and the
	 * toxicity rises. Returns what actually went in.
	 */
	public double takeMedicine(double amount) {
		double taken = amount * (1 - pillResistance);
		medicinalQi += taken;
		addPillResistance();
		// A Jade Poison Body refines it the moment it is taken (what doesn't fit before the next bottleneck waits, refined as soon as it does).
		if (hasPhysique(Physique.JADE_POISON_BODY)) refineAtOnce();
		return taken;
	}

	/** A Jade Poison Body's unrefined qi, refined into cultivation at once as far as it fits. @return whether any was */
	public boolean refineAtOnce() {
		if (!hasPhysique(Physique.JADE_POISON_BODY) || medicinalQi <= 0) return false;
		double refined = refine(medicinalQi);
		if (refined <= 0) return false;
		addCultivation(refined);
		return true;
	}

	/**
	 * Meditation refines up to {@code max} unrefined qi into cultivation (nothing at a bottleneck, so none is lost there).
	 * Returns how much was refined.
	 */
	public double refine(double max) {
		if (mortal || medicinalQi <= 0 || isStalled() || isSuppressed()) return 0;
		double refined = Math.min(Math.min(medicinalQi, Math.max(0, max)), roomToBottleneck());
		medicinalQi -= refined;
		return refined;
	}

	/** Cultivation that still fits before the next bottleneck (the lower realm's cap, or the ritual's gate), across minor stages. */
	private double roomToBottleneck() {
		double room = cultivationRequired() - cultivation;
		Realm r = realm;
		Stage s = stage;
		while (!(s.isLast() || r.hasStageTribulations()) && !(rank(r, s) == RITUAL_RANK && !heavensLeave)) {
			s = s.next();
			if (lowerRealmBound && rank(r, s) > CAP_RANK) break;
			room += required(r, s);
		}
		return Math.max(0, room);
	}

	public void setPillResistance(double resistance) { pillResistance = Math.max(0, Math.min(MAX_PILL_RESISTANCE, resistance)); }

	/** A Cultivation Pill was taken: the next one works {@link #PILL_RESISTANCE_PER_PILL} less (a Jade Poison Body builds up no toxicity). */
	public void addPillResistance() {
		if (!hasPhysique(Physique.JADE_POISON_BODY)) setPillResistance(pillResistance + PILL_RESISTANCE_PER_PILL);
	}

	// --- Alignment and clothing ---

	public int getAlignment() { return alignment; }

	public void setAlignment(int alignment) { this.alignment = Alignment.clamp(alignment); }

	public double getGearQiBonus() { return gearQiBonus; }

	/** @return true if it changed */
	public boolean setGearQiBonus(double bonus) {
		bonus = Math.max(0, bonus);
		if (Math.abs(bonus - gearQiBonus) < 1.0e-9) return false;
		gearQiBonus = bonus;
		return true;
	}

	/** The body clears pill resistance over {@code seconds}. @return true if it changed */
	public boolean decayPillResistance(double seconds) {
		if (pillResistance <= 0) return false;
		pillResistance = Math.max(0, pillResistance - PILL_RESISTANCE_DECAY_PER_SECOND * seconds);
		return true;
	}

	/** Single ordering over every realm/stage pair; higher is stronger. */
	public static int rank(Realm realm, Stage stage) {
		return realm.ordinal() * Stage.COUNT + stage.ordinal(); // (Stage.values() copies the stages on every call)
	}

	// --- Realm Suppression ---

	public boolean isLowerRealmBound() { return lowerRealmBound; }

	/** @return true if the flag changed */
	public boolean setLowerRealmBound(boolean bound) {
		if (lowerRealmBound == bound) return false;
		lowerRealmBound = bound;
		return true;
	}

	/** Realms that start beyond the cap (Four Axis and above): only the Upper Realm can sustain cultivating them. */
	public static boolean isUpperRealmOnly(Realm realm) { return rank(realm, Stage.EARLY) > CAP_RANK; }

	/** Realms beyond what the Jade Firmament sustains at their pace ({@link #GREAT_VOID_REALMS_FROM} and above: the breach's). */
	public static boolean isGreatVoidRealm(Realm realm) { return realm.ordinal() >= GREAT_VOID_REALMS_FROM.ordinal(); }

	/** The realm the Immortal Realm alone sustains at its pace ({@link #IMMORTAL_REALMS_FROM} and above). */
	public static boolean isImmortalRealmRealm(Realm realm) { return realm.ordinal() >= IMMORTAL_REALMS_FROM.ordinal(); }

	/**
	 * How many times its base {@code realm}'s cultivation needs, offsetting the dense qi of the place that sustains it: the Immortal
	 * Realm's {@link #IMMORTAL_QI_MULTIPLIER} for True Immortal, the Great Void's {@link #GREAT_VOID_QI_MULTIPLIER} for Void Shattering
	 * to Entering Nirvana, the Upper Realm's {@link #UPPER_REALM_QI_MULTIPLIER} for Four Axis and Dao Integration, else 1.
	 */
	public static double qiNeed(Realm realm) {
		return isImmortalRealmRealm(realm) ? IMMORTAL_QI_MULTIPLIER : isGreatVoidRealm(realm) ? GREAT_VOID_QI_MULTIPLIER
				: isUpperRealmOnly(realm) ? UPPER_REALM_QI_MULTIPLIER : 1.0;
	}

	/** True cultivation exceeds what the current (lower) realm can sustain. */
	public boolean isSuppressed() { return heldBelow() && rank(realm, stage) > CAP_RANK; }

	/** Whether one of {@code rank} (its higher path's true rank) is beyond the lower realms' hold: {@link #FREE_OF_LOWER_REALMS} or above. */
	public static boolean beyondLowerRealms(int rank) { return rank >= FREE_RANK; }

	/**
	 * In a lower realm and held by it: below {@link #FREE_OF_LOWER_REALMS} on every path, the body's too (TwoPaths#travelRank, true ranks: a
	 * Star-Forged Body is as free there as a Void Shattering cultivator, 2026-11-01; it was held to the cap while the qi paths weren't).
	 */
	private boolean heldBelow() {
		return lowerRealmBound && !beyondLowerRealms(TwoPaths.travelRank(this));
	}

	/**
	 * The rank the realm the player stands in lets them wield: the true rank, capped by Realm Suppression in the lower
	 * realms. Another cultivator's pressure doesn't lower it, so Realm Suppress compares cultivators by this (no chains of
	 * suppressed suppressors).
	 */
	public int sustainedRank() {
		return sustained(rank(realm, stage));
	}

	/**
	 * Any rank as the realm the player stands in lets them sustain it ({@link #sustainedRank} is the heaven path's): capped by Realm
	 * Suppression in the lower realms, another's pressure left out (TwoPaths#weighedRank). -1 (none) stays -1.
	 */
	public int sustained(int rank) {
		if (rank < 0) return rank;
		return heldBelow() ? Math.min(rank, CAP_RANK) : rank;
	}

	/** {@link #sustainedRank()} less the stages another cultivator's pressure takes off; drives stats, qi and the domain. */
	public int effectiveRank() { return Math.max(0, sustainedRank() - pressureStages); }

	/**
	 * Any rank as the realm the player stands in and another's pressure let them wield it, as {@link #effectiveRank} is the true
	 * rank's: the ghost path's, say (TwoPaths). -1 (none) stays -1.
	 */
	public int wielded(int rank) {
		if (rank < 0) return rank;
		return Math.max(0, (heldBelow() ? Math.min(rank, CAP_RANK) : rank) - pressureStages);
	}

	public Realm getEffectiveRealm() { return Realm.byIndex(effectiveRank() / Stage.COUNT); }
	public Stage getEffectiveStage() { return Stage.byIndex(effectiveRank() % Stage.COUNT); }

	// --- Realm Suppress pressure (another cultivator's ability) ---

	public boolean isUnderPressure() { return pressureStages > 0 || pressurePenalty > 0; }
	/** Stages the pressure takes off the effective stage (a whole realm's worth when the suppressor is a realm above). */
	public int getPressureStages() { return pressureStages; }
	/** Fraction (0-1) the pressure takes off the qi pool and its gathering; attributes lose the same through modifiers. */
	public double getPressurePenalty() { return pressurePenalty; }

	/** @return true if anything changed */
	public boolean setPressure(int stages, double penalty) {
		stages = Math.max(0, stages);
		penalty = Math.max(0, Math.min(1, penalty));
		if (pressureStages == stages && pressurePenalty == penalty) return false;
		pressureStages = stages;
		pressurePenalty = penalty;
		return true;
	}

	public boolean isInUpperRealm() { return inUpperRealm; }

	/** @return true if the flag changed */
	public boolean setInUpperRealm(boolean value) {
		if (inUpperRealm == value) return false;
		inUpperRealm = value;
		return true;
	}

	public boolean isInImmortalRealm() { return inImmortalRealm; }

	/** Whether they have a small world of their own (SmallWorlds): its door is theirs to open (Ability#SMALL_WORLD). */
	public boolean hasSmallWorld() { return smallWorld; }

	public void setSmallWorld(boolean value) { smallWorld = value; }

	/** @return true if the flag changed */
	public boolean setInImmortalRealm(boolean value) {
		if (inImmortalRealm == value) return false;
		inImmortalRealm = value;
		return true;
	}

	/**
	 * From this rank on, a breakthrough is the Immortal Realm's alone (the user's rule, 2026-10-26: "make it so you can only do
	 * breakthroughs for true immortal and up in the immortal realm"): into True Immortal Early, and into every stage and realm past it.
	 */
	public static final int IMMORTAL_BREAKTHROUGH_RANK = rank(Realm.TRUE_IMMORTAL, Stage.EARLY);

	/** Whether a breakthrough into {@code targetRank} (any path's) is shut here: one of {@link #IMMORTAL_BREAKTHROUGH_RANK} or past it, outside the Immortal Realm. */
	public boolean isImmortalRealmLocked(int targetRank) {
		return targetRank >= IMMORTAL_BREAKTHROUGH_RANK && !inImmortalRealm;
	}

	/** The heaven path's next breakthrough shut here for want of the Immortal Realm ({@link #isImmortalRealmLocked(int)}). */
	public boolean isImmortalRealmLocked() {
		return !mortal && !isMaxed() && isImmortalRealmLocked(rank(breakthroughRealm(), breakthroughStage()));
	}

	/**
	 * Why a breakthrough into {@code targetRank} can't be made here ({@link #isBreakthroughLocked}, a path's own lock): only the Immortal
	 * Realm holds one into True Immortal or past it; past the lower realms' cap, only the Jade Firmament and the realms above it.
	 */
	public Component lockLine(int targetRank) {
		if (isImmortalRealmLocked(targetRank)) {
			return Component.translatable(ModLang.MSG_IMMORTAL_REALM_LOCKED, rankName(Realm.byIndex(targetRank / Stage.values().length), Stage.byIndex(targetRank % Stage.values().length)));
		}
		return Component.translatable(ModLang.MSG_REALM_LOCKED, rankName(LOWER_REALM_CAP_REALM, LOWER_REALM_CAP_STAGE));
	}

	/** {@link #lockLine(int)} for the heaven path's next breakthrough. */
	public Component lockLine() {
		return lockLine(rank(breakthroughRealm(), breakthroughStage()));
	}

	public double getPlaceQi() { return placeQi; }

	/**
	 * Whether one holds a corpse realm's Seat (RealmSeat, the Astral brief's Part G: every gain toward Entering Nirvana counts half, on every
	 * path), and whether a keeper has barred one's cultivation where one stands. Neither saved: RealmSeat sets them each second from its own
	 * saved Seats (and the ghost path's mirror with them).
	 */
	private boolean seatBound, cultivationBarred;

	public boolean isSeatBound() { return seatBound; }

	public void setSeatBound(boolean bound) {
		seatBound = bound;
		netherworld.setSeatBound(bound);
	}

	public boolean isCultivationBarred() { return cultivationBarred; }

	public void setCultivationBarred(boolean barred) {
		cultivationBarred = barred;
		netherworld.setCultivationBarred(barred);
	}

	/** {@code amount} of a path's gain at {@code rank} as one's Seat and any bar leave it (DemonPath, BodyPath: RealmSeat). */
	public double seatShare(int rank, double amount) {
		if (cultivationBarred) return 0;
		return seatBound && rank == RealmSeat.BOUND_RANK ? amount * RealmSeat.BOUND_SHARE : amount;
	}

	/** @return true if it changed */
	public boolean setPlaceQi(double value) {
		if (Math.abs(placeQi - value) < 1.0e-9) return false;
		placeQi = value;
		return true;
	}

	/**
	 * How many times the lower realms' qi this place gives: the Upper Realm's {@link #UPPER_REALM_QI_MULTIPLIER}, else the place's own
	 * density (the Great Void's {@link #GREAT_VOID_QI_MULTIPLIER}, a planet's, space's).
	 */
	public double placeFactor() { return inUpperRealm ? UPPER_REALM_QI_MULTIPLIER : placeQi; }

	/**
	 * Where Realm Suppression holds (the lower realms), no breakthrough may lead past the cap. Anywhere else (the Upper Realm, the
	 * Astral Realm, the Netherworld's ways...) a Heavenly Being of Grand Perfection may break into Four Axis, and a Four Axis
	 * cultivator through its stages (the user's call, 2026-10-19: "anywhere there isnt suppression"). And a breakthrough into True
	 * Immortal or past it only in the Immortal Realm ({@link #isImmortalRealmLocked()}; why, {@link #lockLine()}).
	 */
	public boolean isBreakthroughLocked() {
		return !isMaxed() && (lowerRealmBound && rank(breakthroughRealm(), breakthroughStage()) > CAP_RANK || isImmortalRealmLocked());
	}

	// --- Spatial Gap bookkeeping ---

	public SpatialTrialHandler.Route getPendingTrial() { return pendingTrial; }
	public void setPendingTrial(SpatialTrialHandler.Route route) { pendingTrial = route == null ? SpatialTrialHandler.Route.NONE : route; }
	public boolean isFallProtected() { return fallProtected; }
	public void setFallProtected(boolean value) { fallProtected = value; }
	public boolean isGapFromUpper() { return gapFromUpper; }
	public void setGapFromUpper(boolean value) { gapFromUpper = value; }

	// --- Heavenly Tribulation bookkeeping ---

	public boolean isInTribulation() { return inTribulation; }
	public void setInTribulation(boolean value) { inTribulation = value; }

	// --- Abilities ---

	public boolean isAbilityEnabled(Ability ability) { return !disabledAbilities.contains(ability); }

	/**
	 * Switches an ability on or off; switching on one of a pair that excludes each other switches the other off, and switching on a Law's
	 * domain any other domain (LawDomains: one at a time).
	 */
	public void setAbilityEnabled(Ability ability, boolean enabled) {
		if (enabled) {
			disabledAbilities.remove(ability);
			if (ability.exclusiveWith() != null) disabledAbilities.add(ability.exclusiveWith());
			if (ability.law() != null) {
				for (Ability other : Ability.values()) if (other != ability && other.law() != null) disabledAbilities.add(other);
			}
		} else {
			disabledAbilities.add(ability);
		}
	}

	/** Awakened by the realm and switched on: the ability takes effect. */
	public boolean isAbilityActive(Ability ability) { return ability.isUnlocked(this) && isAbilityEnabled(ability); }

	/**
	 * Switched-off abilities as a bit mask over their ordinals, for the sync packet: a long, so 64 at most (an int's 32 were outgrown by the
	 * secret realms' war arts, 2026-10-31: the 33rd's bit came round onto the first's).
	 */
	public long getDisabledAbilityMask() {
		long mask = 0;
		for (Ability ability : disabledAbilities) mask |= 1L << ability.ordinal();
		return mask;
	}

	public void setDisabledAbilityMask(long mask) {
		disabledAbilities.clear();
		for (Ability ability : Ability.values()) {
			if ((mask & (1L << ability.ordinal())) != 0) disabledAbilities.add(ability);
		}
	}

	private static Ability[] defaultWheel() {
		Ability[] wheel = new Ability[WHEEL_SLOTS];
		for (int i = 0; i < WHEEL_SLOTS && i < Ability.values().length; i++) wheel[i] = Ability.values()[i];
		return wheel;
	}

	/** The ability in a wheel slot, or null if the slot is empty. */
	public Ability getWheelSlot(int slot) { return wheel[slot]; }

	/**
	 * Puts an ability in a wheel slot (null empties it). An ability already elsewhere on the wheel trades places with the
	 * slot's old occupant, so dragging one ability onto another swaps them and no ability is ever on the wheel twice.
	 */
	public void setWheelSlot(int slot, Ability ability) {
		if (slot < 0 || slot >= WHEEL_SLOTS) return;
		if (ability != null) {
			for (int i = 0; i < WHEEL_SLOTS; i++) {
				if (i != slot && wheel[i] == ability) wheel[i] = wheel[slot];
			}
		}
		wheel[slot] = ability;
	}

	// --- Qi (the spendable pool) ---

	/** Qi in the pool, never more than {@link #maxQi()}. */
	public double getQi() { return Math.min(qi, maxQi()); }

	public void setQi(double qi) { this.qi = Math.max(0, qi); }

	/** The immortal essence held (ImmortalEssence), never more than its pool; none short of True Immortal. */
	public double essence() { return Math.min(essence, ImmortalEssence.max(this)); }

	public void setEssence(double essence) { this.essence = Math.max(0, essence); }

	/**
	 * Most qi the pool holds. Follows the effective stage, so a suppressed cultivator holds less, and pressure shrinks it. A
	 * mortal has none.
	 */
	public double maxQi() {
		// The pool the higher of the heaven path and the Demon Path gives (DemonPath#poolBase: its share the smaller); a mortal's none.
		double base = Math.max(mortal ? 0 : CultivationStats.maxQi(getEffectiveRealm(), getEffectiveStage()), DemonPath.poolBase(this));
		if (base <= 0) return 0;
		// The paths' harmony fills it as it strengthens the body (TwoPaths#harmony; the user, 2026-10-24: walking all three paths to True
		// Immortal Grand Perfection near doubled their health, and their qi not at all).
		return base * favourFactor() * (1 + TwoPaths.harmony(this)) * (1 - pressurePenalty) * physiqueQiFactor()
				* StatPoints.poolFactor(this) * Clones.strength(this) // a clone's pool half its maker's
				* NatalTreasures.poolFactor(this); // a wounded soul's (its natal treasure broken, its bond severed) half
	}

	/**
	 * Qi gathered per second where the player is now: {@link #UPPER_REALM_QI_MULTIPLIER} times faster in the Upper Realm, by the
	 * place's own density in the Astral Realm ({@link #placeFactor}), raised by a Qi Gathering Pill and by cultivator clothing,
	 * slowed by pressure. A mortal gathers none.
	 */
	public double qiGatherPerSecond() {
		return qiGatherAt(placeFactor());
	}

	/** {@link #qiGatherPerSecond} as if where they are gave {@code place} (a clone's main body, where it sits: Clones#feed). */
	public double qiGatherAt(double place) {
		double base = Math.max(mortal ? 0 : CultivationStats.qiGather(getEffectiveRealm(), getEffectiveStage()), DemonPath.gatherBase(this));
		if (base <= 0) return 0;
		return (base * place
				* (1 + qiBoost) * (1 + gearQiBonus) * favourFactor() * (1 - pressurePenalty) * physiqueQiFactor()
				* StatPoints.gatherFactor(this)
				+ HeavenPassives.amount(this, QiElement.WATER)) // Ceaseless Flow, the water methods' passive
				* FiveDecays.gatherFactor(this); // the qi faltering under the Five Decays
	}

	/** Qi above the shrunken pool that pressure holds back; it is back in the pool as soon as the pressure lifts. */
	private double heldQi() { return isUnderPressure() ? Math.max(0, qi - maxQi()) : 0; }

	/**
	 * Gathers {@code seconds} worth of qi while spending {@code spendPerSecond} on ongoing techniques (Qi Flight, Realm
	 * Suppress), never past the maximum or below zero. Qi above the maximum (left over after it dropped, e.g. when
	 * suppression set in) is trimmed, except what pressure holds back.
	 *
	 * @return true if the pool changed
	 */
	public boolean gatherQi(double seconds, double spendPerSecond) {
		double max = maxQi();
		double next = heldQi() + Math.max(0, Math.min(max, getQi() + (qiGatherPerSecond() - spendPerSecond) * seconds));
		if (next == qi) return false;
		qi = next;
		return true;
	}

	/**
	 * Qi a second of flight costs. Follows the effective realm, and doesn't grow with the stage, so later stages fly longer on
	 * their larger pools.
	 */
	public double qiFlightCostPerSecond() {
		Realm realm = flightRealm();
		// A true dragon flies a realm sooner (DemonPath, RaceGifts), at the cost Core Formation's flight takes.
		return (realm.canFlyOnQi() ? realm : Realm.CORE_FORMATION).getQiFlightCost();
	}

	/**
	 * The realm flight goes by: the higher of the heaven path's (as the land and pressure leave it) and a demon's Demon Path's, which
	 * shares the qi pool and so its flight (DemonPath; Qi Flight and Sword Flight were the heaven path's alone before it).
	 */
	public Realm flightRealm() {
		Realm heaven = getEffectiveRealm();
		int demon = wielded(DemonPath.rank(this));
		if (demon < 0) return heaven;
		Realm demonRealm = DemonPath.realm(demon);
		return demonRealm.ordinal() > heaven.ordinal() ? demonRealm : heaven;
	}

	/** Whether Qi Flight is awakened: Core Formation by {@link #flightRealm}, a true dragon's from Foundation Building (RaceGifts). */
	public boolean canFlyOnQi() {
		if (flightRealm().canFlyOnQi()) return true;
		return DemonPath.bloodline(this) == Bloodline.DRAGON && DemonPath.rank(this) >= 0
				&& DemonPath.realm(wielded(DemonPath.rank(this))).ordinal() >= Realm.FOUNDATION_BUILDING.ordinal();
	}

	/** Whether Sword Flight is awakened: Foundation Building by {@link #flightRealm}. */
	public boolean canRideSword() {
		return flightRealm().canRideSword();
	}

	/** Gathering here keeps up with Qi Flight, so it can go on forever (always in the Upper Realm, everywhere from Heavenly Being). */
	public boolean isQiFlightSustained() { return qiGatherPerSecond() >= qiFlightCostPerSecond(); }

	/** Qi a second of riding a sword costs ({@link SwordFlight}): less than Qi Flight, by the effective realm, not the stage. */
	public double swordFlightCostPerSecond() { return flightRealm().getSwordFlightCost(); }

	/** Spends qi for a spell or technique. @return false, spending nothing, if the pool holds less than {@code amount} */
	public boolean consumeQi(double amount) {
		if (amount < 0 || getQi() < amount) return false;
		qi = heldQi() + getQi() - amount;
		return true;
	}

	// --- Progression ---

	/**
	 * Cultivation needed to fill the current stage. Upper-realm-only realms need {@link #UPPER_REALM_QI_MULTIPLIER} times
	 * the realm's base, offsetting the dense qi they can only be cultivated in; the Great Void's realms
	 * {@link #GREAT_VOID_QI_MULTIPLIER} times ({@link #qiNeed}).
	 */
	public double cultivationRequired() {
		return required(realm, stage);
	}

	/** {@link #cultivationRequired()} for any realm and stage (the heaven methods' layers share it out: HeavenMethods#layerCost). */
	public static double required(Realm realm, Stage stage) {
		return realm.getCultivationBase() * stage.getCultivationMultiplier() * qiNeed(realm) * STAGE_LENGTH;
	}

	/**
	 * Every stage's cultivation, on every path (this one, the Demon Path's, the ghost path's: GhostMethods#required), this many times
	 * the realms' own bases: the user's retune of 2026-10-27 ("cultivation is too fast with all the bonuses"; their pick, both slower
	 * stages and weaker boosts), x4.2 at first, so an Immortal talent with a method, good clothes, four 10,000-year pedestals and the
	 * Inner Realm took some ten hours from Qi Refining to True Immortal; halved the same night ("lets half the time in total it takes to
	 * reach each realm"): five. The years are paid by the stage's share won, so halving it leaves them as they were. The cultivators
	 * of the world (CultivatorNpc) keep their own pace, made up for in theirs.
	 */
	public static final double STAGE_LENGTH = 2.1;

	public double cultivationPerSecond() { return realm.getCultivationPerSecond() * stage.getPowerMultiplier(); }

	/**
	 * Cultivation meditation actually gathers per second where the player is now: the stage's rate plus a flat bonus
	 * (Rings of Power), times {@link #UPPER_REALM_QI_MULTIPLIER} in the Upper Realm or the place's own density in the Astral Realm
	 * ({@link #placeFactor}), raised by Heaven's Favour. Nothing while suppressed.
	 */
	public double meditationCultivationPerSecond(double bonus) {
		if (mortal || isSuppressed()) return 0;
		return (cultivationPerSecond() + bonus) * placeFactor() * favourFactor() * physiqueCultivationFactor()
				* StatPoints.cultivationFactor(this);
	}

	/** Leaving this stage takes a tribulation: Grand Perfection always, and every stage from Nascent Soul on. */
	private boolean needsTribulation() { return stage.isLast() || realm.hasStageTribulations(); }

	/** Full cultivation bar at a stage that can only be left through a tribulation. */
	public boolean isAtBottleneck() { return !mortal && needsTribulation() && cultivation >= cultivationRequired(); }

	/**
	 * Ready for the tribulation: at the bottleneck, not sealed by the lower realm, any pill the next realm needs taken, and past True
	 * Immortal the Laws it wants ({@link #isHeldByMethod}).
	 */
	public boolean canBreakthrough() {
		return isAtBottleneck() && !isMaxed() && !isBreakthroughLocked() && !isMissingBreakthroughPill() && !isHeldByMethod() && !isHeldByAxis();
	}

	/** Grand Perfection of the highest realm (currently Four Axis). */
	public boolean isMaxed() { return realm.isLast() && stage.isLast(); }

	/** Realm a breakthrough from the current stage leads to. */
	public Realm breakthroughRealm() { return stage.isLast() ? realm.next() : realm; }

	/** Stage a breakthrough from the current stage leads to. */
	public Stage breakthroughStage() { return stage.isLast() ? Stage.EARLY : stage.next(); }

	/**
	 * Adds cultivation. Minor stages advance automatically until a bottleneck, where cultivation is capped at the
	 * stage's requirement until the player breaks through (or, at Qi Refining Mid, until the heavens grant their leave). A
	 * suppressed cultivator gains nothing. The heaven methods hold no minor stage back (their layers settle in after it:
	 * HeavenMethods#settle).
	 *
	 * @return true if at least one minor stage was gained
	 */
	public boolean addCultivation(double amount) {
		if (mortal) return false; // sealed meridians hold nothing
		if (isSuppressed()) return false; // the lower realm can't sustain any further growth
		if (cultivationBarred) return false; // a keeper's ban on its land (RealmSeat)
		// Bound to a Seat: toward Entering Nirvana every gain counts half (RealmSeat#BOUND_SHARE, the Astral brief's Part G).
		if (seatBound && realm == Realm.SACRED_VESSEL && stage == Stage.GRAND_PERFECTION) amount *= RealmSeat.BOUND_SHARE;
		boolean advanced = false;
		cultivation += Math.max(0, amount);
		while (cultivation >= cultivationRequired()) {
			boolean pastCap = lowerRealmBound && rank(realm, stage.next()) > CAP_RANK;
			if (needsTribulation() || pastCap || needsHeavensLeave()) {
				cultivation = cultivationRequired();
				break;
			}
			cultivation -= cultivationRequired();
			stage = stage.next();
			advanced = true;
		}
		return advanced;
	}

	/**
	 * Moves to the breakthrough target (next stage, or next realm's Early stage) and empties cultivation; a pill taken for
	 * this realm is used up, starting the new stage part of the way in. The new stage's heaven layers settle in with meditation.
	 */
	public boolean breakthrough() {
		if (!canBreakthrough()) return false;
		Realm nextRealm = breakthroughRealm();
		Stage nextStage = breakthroughStage();
		realm = nextRealm;
		stage = nextStage;
		cultivation = 0;
		if (preparedRealm == realm) {
			cultivation = cultivationRequired() * preparedBonus;
			preparedRealm = null;
			preparedBonus = 0;
		}
		return true;
	}

	/**
	 * Tribulation failure: drop one minor stage (Early falls to the previous realm's Grand Perfection) and lose all cultivation,
	 * the heaven methods' layers past it with it ({@link #setBackTo}). A breakthrough pill's power is spent with it.
	 */
	public void fallOneStage() {
		preparedRealm = null;
		preparedBonus = 0;
		if (stage.ordinal() > 0) {
			stage = stage.previous();
		} else if (realm.ordinal() > 0) {
			realm = realm.previous();
			stage = Stage.GRAND_PERFECTION;
		}
		setBackTo(realm, stage);
	}

	/**
	 * Set back to {@code realm} {@code stage} with none of it cultivated (a tribulation failed, the nascent soul lost, the Chief
	 * Judge's gaze): the heaven methods' layers past the stage are lost with it (HeavenMethods#clampTo), to settle in again when the
	 * realm climbs back.
	 */
	public void setBackTo(Realm realm, Stage stage) {
		setState(realm, stage, 0);
		HeavenMethods.clampTo(heaven, rank(realm, stage));
	}

	/**
	 * Born again with {@code old}'s cultivation (an Eternal Reincarnation Body: Lifespan#reincarnate; the user's ask, 2026-10-22: "you
	 * dont lose stuff"): a mortal's tempering, or each path's realm, stage and what of the stage it had cultivated (NetherworldState#
	 * carryOver), the heaven and ghost methods as deep as they were understood, the qi in its pool, the stat points as they were put
	 * in, the axes of virtue as far as they were filled and the obsession named, the heavens' leave and Heaven's Favour, a breakthrough
	 * pill taken, its alignment, and its abilities, wheels and pace as they were set. The life's own (its years and what was owed of
	 * them, its pills' and wounds' marks) stay this record's, begun anew.
	 */
	public void carryOver(PlayerCultivation old) {
		mortal = old.mortal;
		mortalStage = old.mortalStage;
		tempering = old.tempering;
		bodyRefining = old.bodyRefining;
		essencePoints = old.essencePoints;
		realm = old.realm;
		stage = old.stage;
		cultivation = old.cultivation;
		qi = old.qi;
		lowerRealmBound = old.lowerRealmBound; // where it is born again, it stands: held there as before
		preparedRealm = old.preparedRealm;
		preparedBonus = old.preparedBonus;
		heavensLeave = old.heavensLeave;
		favour = old.favour;
		ritualFailedDay = old.ritualFailedDay;
		alignment = old.alignment;
		clearStatPoints();
		for (int i : old.statPointOrder) setStatPoints(StatPoints.Stat.byIndex(i), statPoints[i] + 1); // in the order they were put in
		System.arraycopy(old.axisProgress, 0, axisProgress, 0, axisProgress.length);
		obsession = old.obsession;
		methodReach.clear();
		methodReach.putAll(old.methodReach);
		practising.clear();
		practising.putAll(old.practising);
		spiritBeast = old.spiritBeast;
		natalTreasure = old.natalTreasure;
		soulWoundUntil = old.soulWoundUntil;
		personalDisciple = old.personalDisciple;
		discipleMournUntil = old.discipleMournUntil;
		selectedAbility = old.selectedAbility;
		disabledAbilities.clear();
		disabledAbilities.addAll(old.disabledAbilities);
		System.arraycopy(old.wheel, 0, wheel, 0, wheel.length);
		meditationSpeed = old.meditationSpeed;
		heaven.load(old.heaven.save());
		netherworld.carryOver(old.netherworld);
		demon.carryOver(old.demon); // and the Demon Path
		body.carryOver(old.body); // and the Body Path
		laws.carryOver(old.laws); // and the Laws comprehended (the Decays' reckoning begins anew)
		techniques.addAll(old.techniques); // and the techniques and spells learned from manuals
		manualSpells.addAll(old.manualSpells);
		System.arraycopy(old.mastery, 0, mastery, 0, mastery.length); // and the crafts' mastery
		tribulationBrand = old.tribulationBrand; // and heaven's brand, which no new body sheds
		marrowWashed = old.marrowWashed; // and its washed marrow, with the body it keeps
	}

	/**
	 * The nascent soul is lost (its tether cut, its body slain, the soul itself destroyed): whatever was built on it goes with it,
	 * down to Core Formation Grand Perfection with no cultivation (the methods' layers past it too), so the soul has to be formed
	 * again (the Nascent Soul tribulation). A breakthrough pill's power is spent too.
	 */
	public void loseNascentSoul() {
		if (mortal || realm.ordinal() < Realm.NASCENT_SOUL.ordinal()) return;
		setBackTo(Realm.CORE_FORMATION, Stage.GRAND_PERFECTION);
		preparedRealm = null;
		preparedBonus = 0;
	}

	/** "Nascent Soul - Mid" style name. */
	public static Component rankName(Realm realm, Stage stage) {
		return Component.empty().append(realm.getDisplayName()).append(" - ").append(stage.getDisplayName());
	}

	/**
	 * True and effective stages are stored separately. The true stage is the source of truth and is never overwritten by
	 * suppression; the effective stage is written alongside it for inspection and recomputed from the true stage on load.
	 */
	public CompoundTag save() {
		CompoundTag tag = new CompoundTag();
		tag.putBoolean("Mortal", mortal);
		tag.putInt("MortalStage", mortalStage.ordinal());
		tag.putDouble("Tempering", tempering);
		tag.putInt("PreparedRealm", preparedRealm == null ? -1 : preparedRealm.ordinal());
		tag.putDouble("PreparedBonus", preparedBonus);
		tag.putDouble("QiBoost", qiBoost);
		tag.putDouble("PillResistance", pillResistance);
		tag.putDouble("MedicinalQi", medicinalQi);
		if (innerReturn != null) tag.put("InnerReturn", innerReturn.copy());
		if (soulReturn != null) tag.put("SoulReturn", soulReturn.copy());
		if (soulWounds > 0) tag.putFloat("SoulWounds", soulWounds);
		if (possession != null) tag.put("Possession", possession.copy());
		if (!techniques.isEmpty()) {
			ListTag known = new ListTag();
			for (Technique technique : techniques) known.add(StringTag.valueOf(technique.getId()));
			tag.put("Techniques", known);
		}
		if (!manualSpells.isEmpty()) {
			ListTag spells = new ListTag();
			for (Spell spell : manualSpells) spells.add(StringTag.valueOf(spell.getId()));
			tag.put("ManualSpells", spells);
		}
		if (clone != null) tag.put("Clone", clone.copy());
		if (cloneReadyAt > 0) tag.putLong("CloneReadyAt", cloneReadyAt);
		if (heartDemonAt > 0) tag.putLong("HeartDemonAt", heartDemonAt);
		tag.putInt("Realm", realm.ordinal());
		tag.putInt("Stage", stage.ordinal());
		tag.putDouble("Cultivation", cultivation);
		tag.putDouble("Qi", qi);
		if (essence > 0) tag.putDouble("ImmortalEssence", essence);
		tag.putInt("EffectiveRealm", getEffectiveRealm().ordinal());
		tag.putInt("EffectiveStage", getEffectiveStage().ordinal());
		tag.putBoolean("LowerRealmBound", lowerRealmBound);
		tag.putString("SpatialTrial", pendingTrial.name());
		tag.putBoolean("FallProtected", fallProtected);
		if (gapFromUpper) tag.putBoolean("GapFromUpper", true);
		tag.putBoolean("InTribulation", inTribulation);
		tag.putInt("Alignment", alignment);
		if (physique != null) tag.putString("Physique", physique.getId());
		if (marrowWashed) tag.putBoolean("MarrowWashed", true);
		if (!forms.isEmpty()) {
			ListTag bodies = new ListTag();
			for (Physique form : forms) bodies.add(StringTag.valueOf(form.getId()));
			tag.put("PhysiqueForms", bodies);
		}
		if (!rootElements.isEmpty()) {
			ListTag roots = new ListTag();
			for (QiElement element : rootElements) roots.add(StringTag.valueOf(element.name()));
			tag.put("RootElements", roots);
		}
		if (bodyRefining > 0) tag.putInt("BodyRefining", bodyRefining);
		if (essencePoints > 0) tag.putInt("EssencePoints", essencePoints);
		if (statPointsSpent() > 0) {
			tag.putIntArray("StatPoints", statPoints.clone());
			tag.putIntArray("StatPointOrder", statPointOrder());
		}
		if (java.util.Arrays.stream(mastery).anyMatch(practice -> practice > 0)) tag.putIntArray("Mastery", mastery.clone());
		if (tribulationBrand > 0) tag.putInt("TribulationBrand", tribulationBrand);
		if (selectedAbility != null) tag.putString("SelectedAbility", selectedAbility.getId());
		tag.putBoolean("HeavensLeave", heavensLeave);
		tag.putInt("Favour", favour);
		tag.putLong("RitualFailedDay", ritualFailedDay);
		// Both lists, so an ability missing from either (one added since the save) takes its default.
		ListTag disabled = new ListTag();
		ListTag enabled = new ListTag();
		for (Ability ability : Ability.values()) {
			(disabledAbilities.contains(ability) ? disabled : enabled).add(StringTag.valueOf(ability.getId()));
		}
		tag.put("DisabledAbilities", disabled);
		tag.put("EnabledAbilities", enabled);
		ListTag wheelTag = new ListTag();
		for (Ability ability : wheel) wheelTag.add(StringTag.valueOf(ability == null ? "" : ability.getId()));
		tag.put("AbilityWheel", wheelTag);
		if (!journal.isEmpty()) tag.put("Journal", Journal.save(journal));
		tag.putDouble("Age", age);
		for (int v : axisProgress) {
			if (v <= 0) continue;
			tag.putIntArray("AxisProgress", axisProgress.clone());
			break;
		}
		if (obsession != null) tag.putString("Obsession", obsession.getId());
		if (!cinematicsSeen.isEmpty()) {
			net.minecraft.nbt.ListTag seen = new net.minecraft.nbt.ListTag();
			for (String key : cinematicsSeen) seen.add(net.minecraft.nbt.StringTag.valueOf(key));
			tag.put("CinematicsSeen", seen);
		}
		if (natalTreasure != null) tag.putUUID("NatalTreasure", natalTreasure);
		if (soulWoundUntil > 0) tag.putLong("SoulWoundUntil", soulWoundUntil);
		if (personalDisciple != null) tag.putUUID("PersonalDisciple", personalDisciple);
		if (discipleMournUntil > 0) tag.putLong("DiscipleMournUntil", discipleMournUntil);
		if (!methodReach.isEmpty() || !practising.isEmpty() || spiritBeast != null) {
			CompoundTag methods = new CompoundTag(), reach = new CompoundTag(), practise = new CompoundTag();
			methodReach.forEach((method, realm) -> reach.putInt(method.getId(), realm));
			practising.forEach((path, method) -> practise.putString(path.name(), method.getId()));
			methods.put("Reach", reach);
			methods.put("Practise", practise);
			if (spiritBeast != null) methods.putUUID("SpiritBeast", spiritBeast);
			tag.put("CultivationMethods", methods);
		}
		if (!epithet.isEmpty()) tag.putString("Epithet", epithet);
		if (extraYears > 0) tag.putDouble("ExtraYears", extraYears);
		if (fortuneOwed > 0) {
			tag.putDouble("FortuneOwed", fortuneOwed);
			tag.putLong("FortuneOwedDay", fortuneOwedDay);
		}
		if (lifespanTrial >= 0) tag.putInt("LifespanTrial", lifespanTrial);
		if (lifeEnded) tag.putBoolean("LifeEnded", true);
		if (longevityPills > 0) tag.putInt("LongevityPills", longevityPills);
		if (meditationSpeed > 1) tag.putInt("MeditationSpeed", meditationSpeed);
		CompoundTag nether = netherworld.save();
		if (!nether.isEmpty()) tag.put("Netherworld", nether);
		CompoundTag methods = heaven.save();
		if (!methods.isEmpty()) tag.put("HeavenMethods", methods);
		CompoundTag demonPath = demon.save();
		if (!demonPath.isEmpty()) tag.put("Demon", demonPath);
		CompoundTag bodyPath = body.save();
		if (!bodyPath.isEmpty()) tag.put("Body", bodyPath);
		CompoundTag lawsTag = laws.save();
		if (!lawsTag.isEmpty()) tag.put("Laws", lawsTag);
		tag.putInt("PathModel", PATH_MODEL);
		tag.putInt("ManualsModel", MANUALS_MODEL);
		return tag;
	}

	/**
	 * How the heaven path is saved: 3 since the methods are understood as far as the realm (HeavenMethods#understoodTo). Before it
	 * (2: the realm followed the methods' layers; below: the methods grew apart from it) the cultivation saved stands as it was.
	 */
	private static final int PATH_MODEL = 3;

	public static PlayerCultivation load(CompoundTag tag) {
		PlayerCultivation c = new PlayerCultivation();
		// Saves from before the qi pool kept cultivation progress under "Qi"; their pool starts empty and fills up.
		boolean legacy = !tag.contains("Cultivation");
		c.setState(Realm.byIndex(tag.getInt("Realm")), Stage.byIndex(tag.getInt("Stage")), tag.getDouble(legacy ? "Qi" : "Cultivation"));
		c.setQi(legacy ? 0 : tag.getDouble("Qi"));
		c.setEssence(tag.getDouble("ImmortalEssence"));
		// Saves from before the mortal path were already cultivating, so a missing flag means "not mortal".
		c.mortal = tag.contains("Mortal") && tag.getBoolean("Mortal");
		// The body first: shattered meridians temper on past a mortal's Peak (saves from before physiques roll one on joining).
		c.physique = tag.contains("Physique") ? Physique.byId(tag.getString("Physique")) : null;
		c.marrowWashed = tag.getBoolean("MarrowWashed");
		ListTag bodies = tag.getList("PhysiqueForms", Tag.TAG_STRING);
		for (int i = 0; i < bodies.size(); i++) {
			Physique form = Physique.byId(bodies.getString(i));
			if (form != null && c.physique == Physique.MYRIAD_FORM_BODY) c.forms.add(form);
		}
		ListTag roots = tag.getList("RootElements", Tag.TAG_STRING);
		for (int i = 0; i < roots.size(); i++) {
			try {
				c.rootElements.add(QiElement.valueOf(roots.getString(i)));
			} catch (IllegalArgumentException ignored) {
				// an element no longer known: dropped
			}
		}
		c.setBodyRefining(tag.getInt("BodyRefining"));
		c.essencePoints = Math.max(0, tag.getInt("EssencePoints"));
		int[] points = tag.getIntArray("StatPoints"); // none spent (or a save from before them): all zero
		int[] order = tag.getIntArray("StatPointOrder");
		int[] counted = new int[c.statPoints.length];
		boolean whole = true;
		for (int i : order) {
			if (i < 0 || i >= counted.length) whole = false;
			else counted[i]++;
		}
		for (int i = 0; i < c.statPoints.length; i++) whole &= counted[i] == (i < points.length ? Math.max(0, points[i]) : 0);
		if (whole) {
			for (int i : order) c.statPointOrder.add(i);
			for (int i = 0; i < c.statPoints.length; i++) c.statPoints[i] = counted[i];
		} else { // from before the order was kept (or not matching it): in stat order
			for (int i = 0; i < points.length && i < c.statPoints.length; i++) c.setStatPoints(StatPoints.Stat.byIndex(i), points[i]);
		}
		int[] mastery = tag.getIntArray("Mastery"); // none practised (or a save from before the crafts): all zero
		for (int i = 0; i < mastery.length && i < c.mastery.length; i++) c.mastery[i] = Math.max(0, mastery[i]);
		c.setTribulationBrand(tag.getInt("TribulationBrand")); // never branded (or a save from before the spear): none
		c.selectedAbility = Ability.byId(tag.getString("SelectedAbility")); // none yet: null
		c.setMortalState(MortalStage.byIndex(tag.getInt("MortalStage")), tag.getDouble("Tempering"));
		int prepared = tag.contains("PreparedRealm") ? tag.getInt("PreparedRealm") : -1;
		c.preparedRealm = prepared >= 0 && prepared < Realm.values().length ? Realm.byIndex(prepared) : null;
		c.preparedBonus = tag.getDouble("PreparedBonus");
		c.qiBoost = tag.getDouble("QiBoost");
		c.setPillResistance(tag.getDouble("PillResistance"));
		c.medicinalQi = Math.max(0, tag.getDouble("MedicinalQi"));
		c.innerReturn = tag.contains("InnerReturn") ? tag.getCompound("InnerReturn").copy() : null;
		c.soulReturn = tag.contains("SoulReturn") ? tag.getCompound("SoulReturn").copy() : null;
		c.soulWounds = Math.max(0, tag.getFloat("SoulWounds"));
		c.possession = tag.contains("Possession") ? tag.getCompound("Possession").copy() : null;
		ListTag known = tag.getList("Techniques", Tag.TAG_STRING);
		for (int i = 0; i < known.size(); i++) {
			Technique technique = Technique.byId(known.getString(i));
			if (technique != null) c.techniques.add(technique); // one no longer known: dropped
		}
		ListTag spells = tag.getList("ManualSpells", Tag.TAG_STRING);
		for (int i = 0; i < spells.size(); i++) {
			Spell spell = Spell.byId(spells.getString(i));
			if (spell != null) c.manualSpells.add(spell);
		}
		c.clone = tag.contains("Clone") ? tag.getCompound("Clone").copy() : null;
		c.cloneReadyAt = tag.getLong("CloneReadyAt");
		c.heartDemonAt = tag.getLong("HeartDemonAt");
		c.lowerRealmBound = tag.getBoolean("LowerRealmBound");
		c.pendingTrial = SpatialTrialHandler.Route.byName(tag.getString("SpatialTrial"));
		c.fallProtected = tag.getBoolean("FallProtected");
		c.gapFromUpper = tag.getBoolean("GapFromUpper");
		c.inTribulation = tag.getBoolean("InTribulation");
		c.setAlignment(tag.getInt("Alignment")); // saves from before alignment start neutral (0)
		// Saves from before the ritual: past Qi Refining Mid already counts as leave (setState); at or below it, they need it.
		if (tag.getBoolean("HeavensLeave")) c.heavensLeave = true;
		c.setFavour(tag.getInt("Favour"));
		c.ritualFailedDay = tag.contains("RitualFailedDay") ? tag.getLong("RitualFailedDay") : -1;
		// Starts from the defaults (the constructor's), so saves from before an ability existed get its default.
		ListTag disabled = tag.getList("DisabledAbilities", Tag.TAG_STRING);
		for (int i = 0; i < disabled.size(); i++) {
			Ability ability = Ability.byId(disabled.getString(i));
			if (ability != null) c.disabledAbilities.add(ability); // unknown ids (a removed ability) are dropped
		}
		ListTag enabled = tag.getList("EnabledAbilities", Tag.TAG_STRING);
		for (int i = 0; i < enabled.size(); i++) {
			Ability ability = Ability.byId(enabled.getString(i));
			if (ability != null) c.disabledAbilities.remove(ability);
		}
		// Saves from before the wheel keep the default one.
		if (tag.contains("AbilityWheel", Tag.TAG_LIST)) {
			ListTag wheelTag = tag.getList("AbilityWheel", Tag.TAG_STRING);
			for (int i = 0; i < WHEEL_SLOTS; i++) c.wheel[i] = null;
			for (int i = 0; i < WHEEL_SLOTS && i < wheelTag.size(); i++) c.setWheelSlot(i, Ability.byId(wheelTag.getString(i)));
		}
		Journal.load(tag.getList("Journal", Tag.TAG_COMPOUND), c.journal);
		c.age = tag.contains("Age") ? Math.max(0, tag.getDouble("Age")) : Lifespan.START_AGE; // from before lifespans: just come of age
		// From before one clock (2026-10-20): the soul's years among the dead, its own clock then, are years of its life now.
		c.age += Math.max(0, tag.getDouble("SoulYears"));
		c.extraYears = Math.max(0, tag.getDouble("ExtraYears"));
		c.setFortuneOwed(tag.getDouble("FortuneOwed"), tag.getLong("FortuneOwedDay"));
		c.lifespanTrial = tag.contains("LifespanTrial") ? Math.max(0, tag.getInt("LifespanTrial")) : -1;
		c.lifeEnded = tag.getBoolean("LifeEnded");
		c.longevityPills = Math.max(0, tag.getInt("LongevityPills"));
		c.setMeditationSpeed(tag.contains("MeditationSpeed") ? tag.getInt("MeditationSpeed") : 1);
		c.obsession = FourAxis.Axis.byId(tag.getString("Obsession"));
		net.minecraft.nbt.ListTag seen = tag.getList("CinematicsSeen", net.minecraft.nbt.Tag.TAG_STRING);
		for (int i = 0; i < seen.size(); i++) c.cinematicsSeen.add(seen.getString(i));
		CompoundTag methods = tag.getCompound("CultivationMethods");
		CompoundTag reach = methods.getCompound("Reach"), practise = methods.getCompound("Practise");
		for (String key : reach.getAllKeys()) {
			CultivationMethod method = CultivationMethod.byId(key);
			if (method != null) c.methodReach.put(method, reach.getInt(key));
		}
		for (TwoPaths.Path path : TwoPaths.Path.values()) c.setPractising(path, CultivationMethod.byId(practise.getString(path.name())));
		c.spiritBeast = methods.hasUUID("SpiritBeast") ? methods.getUUID("SpiritBeast") : null;
		c.natalTreasure = tag.hasUUID("NatalTreasure") ? tag.getUUID("NatalTreasure") : null;
		c.soulWoundUntil = tag.getLong("SoulWoundUntil");
		c.personalDisciple = tag.hasUUID("PersonalDisciple") ? tag.getUUID("PersonalDisciple") : null;
		c.discipleMournUntil = tag.getLong("DiscipleMournUntil");
		c.epithet = PlayerTitles.clean(tag.getString("Epithet"));
		if (tag.contains("AxisProgress", Tag.TAG_INT_ARRAY)) {
			int[] progress = tag.getIntArray("AxisProgress");
			for (int i = 0; i < progress.length && i < c.axisProgress.length; i++) c.axisProgress[i] = Math.max(0, progress[i]);
		} else {
			// Saves from before the axes had their own measures (2026-10-20): virtue, 100 an axis, in each one's measure now.
			int[] virtue = tag.getIntArray("AxisVirtue");
			for (int i = 0; i < virtue.length && i < c.axisProgress.length; i++) {
				c.axisProgress[i] = FourAxis.fromVirtue(c, FourAxis.Axis.byIndex(i), virtue[i]);
			}
		}
		c.netherworld.load(tag.getCompound("Netherworld")); // an empty compound when missing: every default
		c.heaven.load(tag.getCompound("HeavenMethods"));
		c.demon.load(tag.getCompound("Demon"));
		c.body.load(tag.getCompound("Body"));
		// Shattered Meridians' body refining from before the Body Path (2026-11-01) is the Body Path's now: each of its stages the rank it was
		// as strong as (BodyRefining#rank), what it had tempered toward the next kept as its share of the stage, drawn in (no other path is).
		if (!c.body.begun() && c.bodyRefining > 0) {
			int rank = BodyRefining.rank(c.bodyRefining);
			double next = BodyRefining.toNext(c.bodyRefining), toward = next <= 0 ? 0 : Math.min(1, tag.getDouble("Tempering") / next);
			c.body.set(rank, toward * BodyPath.required(rank));
			c.body.setCultivating(true);
			c.bodyRefining = 0;
		}
		c.laws.load(tag.getCompound("Laws"));
		// Saves from before: every method known understood as far as the realm, none behind it or past it.
		if (tag.getInt("PathModel") < PATH_MODEL && !c.mortal) HeavenMethods.alignTo(c.heaven, rank(c.realm, c.stage));
		// Saves from before every method came from its manual (2026-11-16): Qi Circulation's volumes went as far as the deepest heaven scripture known,
		// Netherworld Breathing's as the deepest ghost foundation; so they still do (nobody loses what they could gather by: the scriptures and
		// foundations teach only their arts from now on).
		if (tag.getInt("ManualsModel") < MANUALS_MODEL) c.keepOrthodoxReach();
		return c;
	}

	/**
	 * Where Qi Circulation's and Netherworld Breathing's volumes are saved: 1 since their own manuals (2026-11-16), in {@link #methodReach} as every
	 * manual's. Before it the scriptures and foundations known carried them, as far as the deepest went: such a save keeps that reach.
	 */
	private static final int MANUALS_MODEL = 1;

	/** Qi Circulation's and Netherworld Breathing's reach raised to what the scriptures and foundations known carried (a save from before 2026-11-16). */
	public void keepOrthodoxReach() {
		Realm scripture = HeavenMethods.deepestRealm(heaven);
		if (scripture != null) raiseReach(CultivationMethod.QI_CIRCULATION, CultivationMethod.QI_CIRCULATION.volumeFor(scripture));
		Realm foundation = GhostMethods.foundationReach(netherworld);
		if (foundation != null) raiseReach(CultivationMethod.NETHERWORLD_BREATHING, CultivationMethod.NETHERWORLD_BREATHING.volumeFor(foundation));
	}

	/** {@code method}'s volumes known as far as {@code realm} at least. */
	public void raiseReach(CultivationMethod method, Realm realm) {
		if (methodReach(method) < realm.ordinal()) methodReach.put(method, realm.ordinal());
	}

	/** The Netherworld's hold on this cultivator (see NetherworldState). */
	public NetherworldState netherworld() {
		return netherworld;
	}

	/** The heaven methods this cultivator knows (see HeavenMethods). */
	public HeavenState heaven() {
		return heaven;
	}

	/** The Demon Path, and the blood this record is of (see DemonPath). */
	public DemonState demon() {
		return demon;
	}

	/** The Body Path (see BodyPath). */
	public BodyState body() {
		return body;
	}

	/** The Laws this immortal holds, and the Five Decays' reckoning (see Laws, FiveDecays). */
	public LawState laws() {
		return laws;
	}

	/** The rumours this player has been told (see Journal), newest first. Not part of the sync packet: sent on its own. */
	public List<Journal.Entry> journal() {
		return journal;
	}
}
