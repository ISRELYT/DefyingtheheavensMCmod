package com.example.defyingtheheavens;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Casting spells (see Spell). The spell wheel (held open by its key) readies a spell with a click, or casts one at once with a
 * right click; the cast key casts the readied one. A cast needs the spell's layer, its ghostly qi, and its cooldown past (a
 * player's while the gamerule spellCooldowns is on, {@link #cooldownsHeld}: off by default from 2026-10-24, on again from 2026-11-10, and
 * the shorter the higher its caster stands above it, Laws#cooldown); not
 * on the Soul River, and not while dispersed. A spell of both paths (TwoPaths, HeavenDemonSpells) needs the heaven path and the
 * Demon Path at its realm, and costs qi alone; the ghost foundations' great spells from Dao Integration on are GhostSpells'.
 */
public final class Spells {
	public static final int WHEEL_SLOTS = 8;
	/** Ghost Fire: this many blows, within this long, set what they strike burning this long; each such blow costs this much. */
	public static final int GHOST_FIRE_BLOWS = 3, GHOST_FIRE_ARMED_TICKS = 20 * 20, GHOST_FIRE_BURN_TICKS = 4 * 20;
	public static final double GHOST_FIRE_PER_HIT = 3;
	/** The burn: this much a second, this many times over on the dead. */
	public static final float GHOST_FIRE_DAMAGE = 1.0f, GHOST_FIRE_DEAD_FACTOR = 3.0f;
	/** From the seventh layer of the Ghost Fire Scripture the fire leaps to a second foe this close. */
	public static final int GHOST_FIRE_LEAP_LAYER = 7;
	public static final double GHOST_FIRE_LEAP_RADIUS = 4;
	/** Ghost Fire Bolt: reach and harm (the dead's), and it sets the struck burning. */
	public static final double BOLT_RANGE = 24;
	public static final float BOLT_DAMAGE = 6.0f;
	/** Soul Dash: the rush's speed (about eight blocks), and how long falls do no harm after it. */
	public static final double DASH_SPEED = 1.6;
	public static final int DASH_SAFE_TICKS = 40;
	/** Ghostly Wail: its reach, the harm to the dead, and how long it slows and weakens. */
	public static final double WAIL_RADIUS = 8;
	public static final float WAIL_DEAD_DAMAGE = 4.0f;
	public static final int WAIL_TICKS = 5 * 20;
	/** Yellow Springs Tide: how far ahead and how wide (the cosine of half its angle), the harm to the dead, how long it slows. */
	public static final double TIDE_RANGE = 7, TIDE_CONE = 0.5;
	public static final float TIDE_DEAD_DAMAGE = 6.0f;
	public static final int TIDE_TICKS = 4 * 20;
	/** Marrow Ward: how long the bones hold (Resistance II and four hearts of absorption). */
	public static final int WARD_TICKS = 10 * 20;
	/** Ghost Core Burst: its reach and harm (the dead's), and it sets the struck burning. */
	public static final double BURST_RADIUS = 5;
	public static final float BURST_DAMAGE = 8.0f;
	/** King's Decree: its reach, and how long the hostile are weakened, slowed and shown. */
	public static final double DECREE_RADIUS = 16;
	public static final int DECREE_TICKS = 8 * 20;
	/** Soul Rend: its reach and harm, to every being along the beam. */
	public static final double REND_RANGE = 32;
	public static final float REND_DAMAGE = 16.0f;
	/** Nine Nether Step: how far, and how long falls do no harm after it (a step off a ledge may fall a long way). */
	public static final double STEP_RANGE = 24;
	public static final int STEP_SAFE_TICKS = 5 * 20;
	/** Yama's Verdict: reach and harm, twice over on one below half its health. */
	public static final double VERDICT_RANGE = 32;
	public static final float VERDICT_DAMAGE = 20.0f;
	/** Chains of Hell: reach, and how long the chained are held. */
	public static final double CHAINS_RADIUS = 12;
	public static final int CHAINS_TICKS = 3 * 20;
	/** Six Paths Annihilation: reach and harm. */
	public static final double ANNIHILATION_RADIUS = 12;
	public static final float ANNIHILATION_DAMAGE = 40.0f;
	/**
	 * How long each spell's shape is seen (SpellConstruct: tools/spell-art Underworld, 2026-10-25), in ticks, its fading out included: the cold
	 * fire kindled in the hands, the bolt's flight, the wraith a dash leaves, the wail's face, the tide, the ward's bones kept on its caster, the
	 * core's burst, the decree, the ways through the dark, Yama's tablet, the wheel, the six pillars; Soul Rend's beam (a SpellField).
	 */
	static final int KINDLE_SHOWN = 18, BOLT_FLIGHT = 4, WRAITH_SHOWN = 24, WAIL_SHOWN = 34, TIDE_SHOWN = 26, WARD_SHOWN = 50, BURST_SHOWN = 22,
			DECREE_SHOWN = 44, POOL_SHOWN = 20, VERDICT_SHOWN = 36, SAMSARA_SHOWN = 50, SIX_SHOWN = 36, REND_SHOWN = 12;

	/** Ghost Fire on the hands: blows left, and until when. */
	private static final Map<UUID, long[]> FIRE = new HashMap<>();
	private static final Map<UUID, Long> SAFE_FALL = new HashMap<>();

	/** Casts {@code spell} (null: the readied one). */
	public static void cast(ServerPlayer p, Spell spell) {
		if (SeatSummons.isSummoned(p)) return; // a soul summoned to a Master's Hall casts nothing (Part G's review)
		NetherworldState s = CultivationManager.get(p).netherworld();
		if (spell == null) spell = s.readiedSpell();
		if (spell == null) {
			HeavenSpells.tell(p, Component.translatable(ModLang.MSG_SPELL_NONE_READY));
			return;
		}
		PlayerCultivation c = CultivationManager.get(p);
		if (!p.isAlive() || p.isSpectator() || s.reforming() || !spell.isKnown(c)) return;
		// A projected soul touches nothing (SoulProjection): its one act is to enter a being. In a person's body it casts as that body.
		if (SoulProjection.isSoul(p)) {
			HeavenSpells.tell(p, Component.translatable(ModLang.MSG_SOUL_BUSY));
			return;
		}
		if (ModDimensions.isPassage(p.level().dimension())) {
			HeavenSpells.tell(p, Component.translatable(ModLang.MSG_SPELL_NOT_HERE));
			return;
		}
		if (Talismans.qiSealed(p)) { // struck by a Qi-Sealing Talisman (Talismans#seal): no spell while it lasts
			HeavenSpells.tell(p, Component.translatable(ModLang.MSG_QI_SEALED_CAST));
			return;
		}
		if ((spell == Spell.SOUL_DASH || spell == Spell.NINE_NETHER_STEP) && p.hasEffect(ModEffects.QUELLED)) { // bound where it stands (QuelledEffect)
			HeavenSpells.tell(p, Component.translatable(ModLang.MSG_QUELLED_HELD));
			return;
		}
		if (spell == Spell.NINE_NETHER_STEP && EarthSpells.spaceLocked(p)) { // space locked round it (Earth Veins Lock the Void): no step through it
			HeavenSpells.tell(p, Component.translatable(ModLang.MSG_SPACE_LOCKED));
			return;
		}
		if (steps(spell) && LawDomains.locksSpace(p)) { // or within a foe's domain of Space (LawDomains): no step through the dark either
			HeavenSpells.tell(p, Component.translatable(ModLang.MSG_DOMAIN_SPACE_LOCKED));
			return;
		}
		long now = p.level().getGameTime();
		long readyAt = cooldowns(p).getOrDefault(spell, 0L);
		if (now < readyAt && cooldownsHeld(p)) {
			// One with no cooldown left (Spell#cooldownGone) is ready again the next tick: a second cast this same tick is let fall, untold.
			if (readyAt - now > NEXT_TICK) HeavenSpells.tell(p, Component.translatable(ModLang.MSG_SPELL_COOLING, spell.getDisplayName(), (readyAt - now + 19) / 20));
			return;
		}
		// A yang bomb set is set off for nothing (FireSpells#canCast), however little qi is left.
		boolean free = HeavenSpells.creative(p) || spell == Spell.REMOTE_YANG_BOMB && FireSpells.hasBomb(p);
		if (!free && (s.ghostQi() < spell.cost() || c.getQi() < spell.qiCost())) {
			p.displayClientMessage(Component.translatable(spell.isHeaven() || spell.isDual() ? ModLang.MSG_SPELL_NO_HEAVEN_QI : ModLang.MSG_SPELL_NO_QI,
					spell.getDisplayName()), true);
			return;
		}
		// A heaven method's spell: its element's own kit (HeavenSpells), refused (and nothing paid) where it can't take hold; one of both paths
		// as well (a seal with nothing to seal).
		if (spell.isHeaven() && !HeavenSpells.canCast(p, spell) || spell.isDual() && !HeavenDemonSpells.canCast(p, spell)) return;
		if (!free) {
			s.setGhostQi(s.ghostQi() - spell.cost());
			if (spell.qiCost() > 0) c.setQi(c.getQi() - spell.qiCost());
		}
		// The shorter for each realm above the spell's own and by the Law of Time (Laws#cooldown), the longer in a foe's domain of Time
		// (LawDomains#stretched); none at all six realms above it, when it is ready again the next tick (once a tick at most).
		cooldowns(p).put(spell, now + Math.max(NEXT_TICK, LawDomains.stretched(p, Laws.cooldown(p, spell))));
		RaceGifts.breakIllusion(p); // a fox unseen is seen as it casts
		perform(p, spell, s);
		Milestones.onSpell(p, spell);
		CultivationManager.markDirty(p.server);
		NetherworldManager.refresh(p);
		if (spell.qiCost() > 0 && !free) CultivationManager.sync(p); // the qi pool's share
		sync(p);
	}

	/**
	 * {@code npc} casts {@code spell} (CultivatorSpells chose it, facing what it casts at): as a player casts, but from its own qi (a
	 * ghost path's spell's ghostly qi out of it too), on its own cooldowns, and never in a passage (the Spatial Gap, the Soul River).
	 * Refused where the spell can't take hold, nothing paid. @return whether it was cast
	 */
	public static boolean castBy(CultivatorNpc npc, Spell spell) {
		if (spell == null || !npc.isAlive() || npc.isRemoved() || ModDimensions.isPassage(npc.level().dimension())) return false;
		if (Talismans.qiSealed(npc)) return false; // struck by a Qi-Sealing Talisman (Talismans#seal)
		PlayerCultivation c = npc.cultivation();
		long now = npc.level().getGameTime();
		if (now < cooldowns(npc).getOrDefault(spell, 0L)) return false;
		double cost = spell.qiCost() + spell.cost();
		if (c.getQi() < cost || spell.isHeaven() && !HeavenSpells.canCast(npc, spell)) return false;
		// Space locked round it (Earth Veins Lock the Void, a player's domain of Space): no step through it, as a player is refused.
		if (steps(spell) && (spell == Spell.NINE_NETHER_STEP && EarthSpells.spaceLocked(npc) || LawDomains.locksSpace(npc))) return false;
		c.setQi(c.getQi() - cost);
		// The shorter for each realm above the spell's own, as a player's (Laws#cooldown); the longer in a player's domain of Time.
		cooldowns(npc).put(spell, now + Math.max(NEXT_TICK, LawDomains.stretched(npc, Laws.cooldown(npc, spell))));
		perform(npc, spell, c.netherworld());
		return true;
	}

	/** A step through the dark (Nine Nether Step, Soul Dash): what space locked on its caster refuses (LawDomains#locksSpace). */
	private static boolean steps(Spell spell) {
		return spell == Spell.NINE_NETHER_STEP || spell == Spell.SOUL_DASH;
	}

	/**
	 * What a cast does once paid for: the hooks that hear of it and its seal, then the spell itself (a heaven one: its element's kit), what
	 * it aims at reaching the farther by its caster's Laws while it is cast (Laws#reach).
	 */
	private static void perform(LivingEntity p, Spell spell, NetherworldState s) {
		Laws.casting(p, spell);
		try {
			performNow(p, spell, s);
		} finally {
			Laws.castDone();
		}
	}

	private static void performNow(LivingEntity p, Spell spell, NetherworldState s) {
		HeavenSpells.onCast(p, spell); // what lingers that hears of a cast (a mist's hiding broken)
		HeavenSpells.castSeal(p, spell); // an element spell's seal, turning under its caster
		switch (spell) {
			case GHOST_FIRE -> ghostFire(p);
			case GHOST_FIRE_BOLT -> bolt(p);
			case SOUL_DASH -> dash(p);
			case GHOSTLY_WAIL -> wail(p, s);
			case YELLOW_SPRINGS_TIDE -> tide(p);
			case MARROW_WARD -> marrowWard(p);
			case GHOST_CORE_BURST -> coreBurst(p);
			case KINGS_DECREE -> decree(p);
			case SOUL_REND -> soulRend(p);
			case NINE_NETHER_STEP -> netherStep(p);
			case YAMA_VERDICT -> verdict(p);
			case HELL_CHAINS -> chains(p);
			case SAMSARA_WHEEL -> samsara(p, s);
			case SIX_PATHS_ANNIHILATION -> annihilation(p);
			case PROCESSION_OF_TEN_THOUSAND_GHOSTS, GATE_OF_TEN_THOUSAND_GHOSTS, RIFT_TO_THE_NINE_NETHERS, BRIDGE_OF_NO_RETURN, MIRROR_OF_RETRIBUTION,
					SOUL_LOCKING_PAGODA, BLACK_AND_WHITE_IMPERMANENCE, BOOK_OF_LIFE_AND_DEATH, FENGDU_WALLS_RISE, TEN_THOUSAND_SOULS_ASCEND -> GhostSpells.cast(p, spell);
			default -> {
				if (spell.isDual()) HeavenDemonSpells.cast(p, spell);
				else HeavenSpells.cast(p, spell);
			}
		}
	}

	/**
	 * {@code p}'s cooldowns: kept on its own record (NetherworldState#spellReady: saved, a soul's in another's body its own); a
	 * cultivator's on its own (saved with it).
	 */
	private static Map<Spell, Long> cooldowns(LivingEntity p) {
		if (p instanceof ServerPlayer player) return CultivationManager.own(player).netherworld().spellReady();
		if (p instanceof CultivatorNpc npc) return npc.cultivation().netherworld().spellReady();
		return new java.util.EnumMap<>(Spell.class);
	}

	/** Whether {@code p}'s spells wait out their cooldowns: a cultivator's always, a player's while the gamerule spellCooldowns is on (its default). */
	public static boolean cooldownsHeld(LivingEntity p) {
		return !(p instanceof ServerPlayer player) || player.serverLevel().getGameRules().getBoolean(ModGameRules.SPELL_COOLDOWNS);
	}

	/** Ticks until {@code spell} can be cast again by {@code p}. */
	public static int cooldownLeft(LivingEntity p, Spell spell) {
		return (int) Math.max(0, cooldowns(p).getOrDefault(spell, 0L) - p.level().getGameTime());
	}

	/** A spell with no cooldown (Spell#cooldownGone) is ready again this many ticks after it is cast: the next, so once a tick at most. */
	static final int NEXT_TICK = 1;

	/**
	 * How many times as hard {@code spell} strikes, cast by {@code caster} (Spell#harmFor, the user's ask of 2026-11-15): a player by its highest
	 * qi path as the land and any pressure let it wield it (TwoPaths#higherRank: the Body Path is no qi path, and casts nothing), a cultivator by
	 * its realm as the land holds it (CultivatorNpc#sustainedRank); anything else, or a caster gone, as the spell is. Every spell's harm goes by it:
	 * HeavenSpells#strike, GhostSpells#strike, HeavenDemonSpells#strike, the dead's arts here, a golem's blows, an aura's.
	 */
	public static float harm(LivingEntity caster, Spell spell) {
		if (spell == null) return 1;
		int rank;
		if (caster instanceof ServerPlayer player) rank = TwoPaths.higherRank(CultivationManager.get(player), true);
		else if (caster instanceof CultivatorNpc npc) rank = npc.sustainedRank();
		else if (caster instanceof PuppetEntity puppet) rank = puppet.rank(); // a cultivator's soul's arts, cast at the puppet's own realm
		else return 1;
		// A corpse realm's keeper at home strikes with four times its might (RealmSeat#harmFactor; half while drawn-in's weakness lasts).
		return (float) (spell.harmFor(rank) * RealmSeat.harmFactor(caster));
	}

	/** Takes {@code ticks} off every cooldown {@code p} has running (a heaven spell's rain: HeavenSpells). */
	public static void hasten(LivingEntity p, int ticks) {
		cooldowns(p).replaceAll((spell, readyAt) -> readyAt - ticks);
		if (p instanceof ServerPlayer player) CultivationManager.markDirty(player.server);
	}

	/** Sets {@code spell}'s cooldown to end {@code ticks} from now (a spell that is ready again sooner when it goes unused). */
	public static void setCooldown(LivingEntity p, Spell spell, int ticks) {
		cooldowns(p).put(spell, p.level().getGameTime() + Math.max(0, ticks));
		if (p instanceof ServerPlayer player) CultivationManager.markDirty(player.server);
	}

	/** No fall harm for {@code p} for the next {@code ticks} (a heaven spell's leap, haul or swap); a longer one already set stays. */
	public static void safeFall(LivingEntity p, int ticks) {
		SAFE_FALL.merge(p.getUUID(), p.level().getGameTime() + ticks, Math::max);
	}

	// --- The spells ---

	private static void ghostFire(LivingEntity p) {
		FIRE.put(p.getUUID(), new long[]{GHOST_FIRE_BLOWS, p.level().getGameTime() + GHOST_FIRE_ARMED_TICKS});
		ServerLevel level = HeavenSpells.level(p);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0f, 0.8f);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.5f, 0.5f);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SOUL_SAND_BREAK, SoundSource.PLAYERS, 0.8f, 0.6f);
		// The cold fire kindled in the hands themselves (SpellAura GHOST_FIRE: wreathing both hands as long as its blows last, drawn on the arms by
		// every watcher and in first person: SpellAuraLayer; the user's ask, 2026-10-25, it was two balls of it hanging before the caster).
		SpellAuras.put(p, SpellAura.GHOST_FIRE, GHOST_FIRE_ARMED_TICKS);
		Vec3 hands = p.position().add(p.getViewVector(1.0f).multiply(0.5, 0, 0.5)).add(0, p.getBbHeight() * 0.45, 0);
		level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, hands.x, hands.y, hands.z, 10, 0.35, 0.15, 0.35, 0.015);
		level.sendParticles(ParticleTypes.SOUL, hands.x, hands.y, hands.z, 3, 0.3, 0.1, 0.3, 0.02);
		HeavenSpells.tell(p, Component.translatable(ModLang.MSG_GHOST_FIRE_ARMED, GHOST_FIRE_BLOWS));
	}

	/**
	 * A blow struck by {@code attacker} landed on {@code target}: with Ghost Fire on the hands (and the ghostly qi for it), it
	 * sets the target burning, and from the seventh layer a second foe nearby.
	 */
	public static void onMeleeHit(ServerPlayer attacker, LivingEntity target) {
		// What the heaven spells do with a blow (HeavenSpells#onMelee: Flame Fist's fire, Steel Hurricane's cut), once the blow itself
		// has landed: dealt inside it (before the sweep of 2026-10-23) their harm opened the target's guard first, and the blow lost as
		// much and its knockback, so they added nothing.
		net.minecraft.server.MinecraftServer server = attacker.getServer();
		if (server != null) {
			server.tell(new net.minecraft.server.TickTask(server.getTickCount(), () -> {
				if (attacker.isAlive() && target.isAlive()) HeavenSpells.onMelee(attacker, target);
			}));
		}
		long[] fire = FIRE.get(attacker.getUUID());
		if (fire == null) return;
		if (attacker.level().getGameTime() > fire[1] || fire[0] <= 0) {
			FIRE.remove(attacker.getUUID());
			SpellAuras.remove(attacker, SpellAura.GHOST_FIRE);
			return;
		}
		NetherworldState s = CultivationManager.get(attacker).netherworld();
		boolean free = attacker.getAbilities().instabuild;
		if (!free && s.ghostQi() < GHOST_FIRE_PER_HIT) {
			FIRE.remove(attacker.getUUID());
			SpellAuras.remove(attacker, SpellAura.GHOST_FIRE);
			attacker.displayClientMessage(Component.translatable(ModLang.MSG_SPELL_NO_QI, Spell.GHOST_FIRE.getDisplayName()), true);
			return;
		}
		if (!free) s.setGhostQi(s.ghostQi() - GHOST_FIRE_PER_HIT);
		ignite(target);
		if (s.layer(GhostMethod.GHOST_FIRE_SCRIPTURE) >= GHOST_FIRE_LEAP_LAYER) {
			// To a second foe (HeavenSpells#foe: never a pet, a sect fellow, a player one may not harm), not to whoever stands near.
			for (LivingEntity other : attacker.level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(GHOST_FIRE_LEAP_RADIUS),
					e -> e != target && e != attacker && e.isAlive() && HeavenSpells.foe(attacker, e))) {
				ignite(other);
				if (attacker.level() instanceof ServerLevel level) trail(level, target.position().add(0, 1, 0), other.position().add(0, 1, 0));
				break;
			}
		}
		if (--fire[0] <= 0) {
			FIRE.remove(attacker.getUUID());
			SpellAuras.remove(attacker, SpellAura.GHOST_FIRE); // its last blow struck: the fire on the hands gutters out
		}
		NetherworldManager.refresh(attacker);
	}

	private static void ignite(LivingEntity target) {
		target.addEffect(new MobEffectInstance(ModEffects.GHOST_FIRE, GHOST_FIRE_BURN_TICKS, 0));
		target.level().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 0.8f, 1.5f);
	}

	private static void bolt(LivingEntity p) {
		ServerLevel level = HeavenSpells.level(p);
		Vec3 from = p.getEyePosition();
		Vec3 look = p.getViewVector(1.0f);
		Vec3 to = from.add(look.scale(BOLT_RANGE));
		HitResult block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
		if (block.getType() != HitResult.Type.MISS) to = block.getLocation();
		// Past whom the caster's spells spare (HeavenSpells#spared: its pets, its sect fellows, a player it may not harm).
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, p, from, to, new AABB(from, to).inflate(1.0),
				e -> e instanceof LivingEntity living && living.isAlive() && e != p && !e.isSpectator() && !HeavenSpells.spared(p, living));
		Vec3 end = hit != null ? hit.getLocation() : to;
		// From an arm's length out, so the caster's own view isn't filled with its flames: the bolt itself (SpellConstruct GHOST_BOLT) flying
		// out along its streak, bursting where it ends.
		Vec3 start = from.add(look.scale(1.5));
		trail(level, start, end);
		float[] way = HeavenSpells.facing(end.subtract(start));
		SpellConstruct body = SpellConstruct.create(level, SpellConstruct.Kind.GHOST_BOLT, start, way[0], way[1], BOLT_FLIGHT + 14, p).spawn();
		HeavenSpells.linger(new Flight(p, body, start, end, BOLT_FLIGHT, "burst", 4));
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.7f, 0.6f);
		if (hit != null && hit.getEntity() instanceof LivingEntity target) {
			// Burning only where it struck home (not a blow turned aside: PvP off, a ward).
			if (target.hurt(ModDamageTypes.ghostly(level, p), BOLT_DAMAGE * harm(p, Spell.GHOST_FIRE_BOLT))) ignite(target);
			level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, end.x, end.y, end.z, 25, 0.3, 0.3, 0.3, 0.08);
		}
	}

	/** A streak of cold fire from {@code a} to {@code b}. */
	private static void trail(ServerLevel level, Vec3 a, Vec3 b) {
		double length = a.distanceTo(b);
		for (double d = 0; d < length; d += 0.4) {
			Vec3 at = a.add(b.subtract(a).scale(d / Math.max(length, 1.0e-6)));
			level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 1, 0.03, 0.03, 0.03, 0.0);
		}
	}

	private static void dash(LivingEntity p) {
		Vec3 look = p.getViewVector(1.0f);
		Vec3 along = new Vec3(look.x, Math.max(-0.2, Math.min(0.35, look.y)), look.z).normalize();
		p.setDeltaMovement(along.scale(DASH_SPEED).add(0, 0.12, 0));
		p.hurtMarked = true; // sends the new motion to the client, which moves the player
		p.fallDistance = 0;
		SAFE_FALL.put(p.getUUID(), p.level().getGameTime() + DASH_SAFE_TICKS);
		ServerLevel level = HeavenSpells.level(p);
		level.sendParticles(ParticleTypes.SOUL, p.getX(), p.getY() + 1.0, p.getZ(), 4, 0.3, 0.6, 0.3, 0.02);
		level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 0.5, p.getZ(), 6, 0.3, 0.3, 0.3, 0.04);
		// The caster's own ghost left along its way (SpellConstruct SOUL_AFTERIMAGE: their own skin in the dead's light, one where they were each
		// tick of the dash, lunging after it and thinning away: SpellGhosts; the user's ask, 2026-10-25, it was a wraith of a model of its own).
		float yaw = along.horizontalDistanceSqr() < 1.0e-4 ? p.getYRot() : HeavenSpells.facing(along)[0];
		shown(p, SpellConstruct.create(level, SpellConstruct.Kind.SOUL_AFTERIMAGE, p.position(), yaw, 0, WRAITH_SHOWN, p).spawn());
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PHANTOM_SWOOP, SoundSource.PLAYERS, 0.9f, 1.3f);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0f, 1.5f);
	}

	/** Whether a fall should do {@code p} no harm: just after a Soul Dash, or on Yin Wind Steps. */
	public static boolean fallIsSafe(LivingEntity p) {
		Long until = SAFE_FALL.get(p.getUUID());
		return until != null && p.level().getGameTime() <= until || p instanceof ServerPlayer player && CultivationManager.get(player).isAbilityActive(Ability.YIN_WIND_STEPS);
	}

	/** Ticks from a Ghostly Wail's casting to its cry breaking out (its ghost risen over its caster: SpellGhosts' WAIL_AT). */
	static final int WAIL_RISES = 8;

	/**
	 * Ghostly Wail: the caster's own ghost rises out of them, swelling giant at their back (SpellConstruct WAIL_SPECTRE, held on them, drawn as
	 * the dead are: SpellGhosts; the user's ask, 2026-10-25, it was a face of a model of its own), and as it throws its head forward its cry
	 * breaks out ({@link #WAIL_RISES} after): everything within {@link #WAIL_RADIUS} is driven back, slowed and weakened, the dead struck.
	 */
	private static void wail(LivingEntity p, NetherworldState s) {
		ServerLevel level = HeavenSpells.level(p);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.5f, 0.5f);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 0.8f, 1.6f);
		SpellConstruct spectre = SpellConstruct.create(level, SpellConstruct.Kind.WAIL_SPECTRE, p.position(), p.yBodyRot, 0, WAIL_SHOWN, p)
				.anchor(p, SpellAnchor.BODY, Vec3.ZERO).spawn();
		shown(p, spectre);
		HeavenSpells.linger(new FireSpells.Delayed(p, WAIL_RISES, () -> {
			if (!p.isAlive() || p.level() != level) return;
			spectre.act("wail");
			level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.PLAYERS, 2.0f, 0.75f);
			level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GHAST_SCREAM, SoundSource.PLAYERS, 2.0f, 0.4f);
			level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.VEX_CHARGE, SoundSource.PLAYERS, 1.5f, 0.6f);
			level.sendParticles(ParticleTypes.SONIC_BOOM, p.getX(), p.getY() + 1.6, p.getZ(), 1, 0, 0, 0, 0);
			for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(WAIL_RADIUS),
					e -> !spared(p, e) && e.distanceToSqr(p) <= WAIL_RADIUS * WAIL_RADIUS)) {
				target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, WAIL_TICKS, 1));
				target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, WAIL_TICKS, 0));
				Vec3 away = target.position().subtract(p.position()).multiply(1, 0, 1);
				if (away.lengthSqr() > 1.0e-4) target.knockback(1.2, -away.x, -away.z);
				level.sendParticles(ParticleTypes.SCULK_SOUL, target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 4, 0.2, 0.3, 0.2, 0.03);
				if (GhostSystem.isDead(target)) target.hurt(ModDamageTypes.ghostly(level, p), WAIL_DEAD_DAMAGE * harm(p, Spell.GHOSTLY_WAIL)); // ghosts and the dead's kind
			}
		}));
	}

	// --- The deeper foundations' spells ---

	/**
	 * Spared by a caster's spells, as by the heaven spells (HeavenSpells#spared): the caster, spectators, its own tamed creatures, a
	 * player it may not harm (PvP off, a team) and its sect's fellows. No hold, push or slowing reaches them either (only the harm
	 * minded PvP before the 2026-10-20 sweep).
	 */
	private static boolean spared(LivingEntity p, LivingEntity e) {
		return HeavenSpells.spared(p, e);
	}

	/** A foe of the caster's: a monster, or anything set on it (a mob or a cultivator with it as its target). */
	private static boolean foe(LivingEntity p, LivingEntity e) {
		if (spared(p, e)) return false;
		return e instanceof net.minecraft.world.entity.monster.Enemy || e instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() == p;
	}

	private static java.util.List<LivingEntity> around(LivingEntity p, double radius, java.util.function.Predicate<LivingEntity> which) {
		return p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(radius),
				e -> e.distanceToSqr(p) <= radius * radius && which.test(e));
	}

	private static void push(LivingEntity p, LivingEntity target, double strength) {
		Vec3 away = target.position().subtract(p.position()).multiply(1, 0, 1);
		if (away.lengthSqr() > 1.0e-4) target.knockback(strength, -away.x, -away.z);
	}

	private static final org.joml.Vector3f BLOOD_RED = new org.joml.Vector3f(0.55f, 0.04f, 0.06f);

	/** Yellow Springs Tide: a surge of the springs' yellow water rushes out ahead, driving back and slowing all in it. */
	private static void tide(LivingEntity p) {
		ServerLevel level = HeavenSpells.level(p);
		Vec3 look = p.getViewVector(1.0f).multiply(1, 0, 1);
		if (look.lengthSqr() < 1.0e-4) look = Vec3.directionFromRotation(0, p.getYRot());
		look = look.normalize();
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 1.4f, 0.6f);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0f, 0.8f);
		// The springs' water itself surging out, crashing at the tide's reach (SpellConstruct SPRINGS_TIDE); its spray where it breaks.
		shown(p, SpellConstruct.create(level, SpellConstruct.Kind.SPRINGS_TIDE, p.position(), HeavenSpells.facing(look)[0], 0, TIDE_SHOWN, p).spawn());
		for (double a = -0.9; a <= 0.9; a += 0.3) {
			Vec3 at = p.position().add(look.yRot((float) a).scale(TIDE_RANGE * 0.85)).add(0, 0.6, 0);
			level.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 6, 0.4, 0.2, 0.4, 0.1);
		}
		Vec3 ahead = look;
		for (LivingEntity target : around(p, TIDE_RANGE, e -> !spared(p, e))) {
			Vec3 to = target.position().subtract(p.position()).multiply(1, 0, 1);
			if (to.lengthSqr() > 1.0e-4 && to.normalize().dot(ahead) < TIDE_CONE) continue;
			target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, TIDE_TICKS, 1));
			push(p, target, 1.5);
			if (GhostSystem.isDead(target)) target.hurt(ModDamageTypes.ghostly(level, p), TIDE_DEAD_DAMAGE * harm(p, Spell.YELLOW_SPRINGS_TIDE));
		}
	}

	/** Marrow Ward: the bones steeped in the Yellow Springs hold like iron for a while. */
	private static void marrowWard(LivingEntity p) {
		p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, WARD_TICKS, 1));
		p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, WARD_TICKS, 1));
		ServerLevel level = HeavenSpells.level(p);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BONE_BLOCK_PLACE, SoundSource.PLAYERS, 1.2f, 0.6f);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.PLAYERS, 1.0f, 0.7f);
		// The bones themselves closing round it (SpellConstruct MARROW_WARD), worn a while, then crumbling away.
		SpellConstruct ward = SpellConstruct.create(level, SpellConstruct.Kind.MARROW_WARD, p.position(), p.yBodyRot, 0, WARD_SHOWN + 20, p).spawn();
		HeavenSpells.linger(new Worn(p, ward, WARD_SHOWN, "crumble"));
	}

	/** Ghost Core Burst: the core flares, and everything near takes its cold fire. */
	private static void coreBurst(LivingEntity p) {
		ServerLevel level = HeavenSpells.level(p);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0f, 1.4f);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.5f, 0.5f);
		level.sendParticles(ParticleTypes.FLASH, p.getX(), p.getY() + 1, p.getZ(), 1, 0, 0, 0, 0);
		// Its core's fire flaring out of its breast and over the ground to the burst's reach (SpellConstruct CORE_BURST); sparks of it flung out.
		shown(p, SpellConstruct.create(level, SpellConstruct.Kind.CORE_BURST, p.position(), 0, 0, BURST_SHOWN, p).spawn());
		for (int i = 0; i < 24; i++) {
			double a = Math.PI * 2 * i / 24, b = (i % 4 - 1.5) * 0.4;
			level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1, p.getZ(), 0, Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b), 0.45);
		}
		for (LivingEntity target : around(p, BURST_RADIUS, e -> !spared(p, e))) {
			target.hurt(ModDamageTypes.ghostly(level, p), BURST_DAMAGE * harm(p, Spell.GHOST_CORE_BURST));
			ignite(target);
			push(p, target, 1.0);
		}
	}

	/** King's Decree: a Ghost King's word, and every foe near is cowed: weakened, slowed, and shown for all to see. */
	private static void decree(LivingEntity p) {
		ServerLevel level = HeavenSpells.level(p);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.2f, 0.5f);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.0f, 0.6f);
		// The decree unrolled in the air over it, the king's seal stamped under it (SpellConstruct KINGS_DECREE).
		shown(p, SpellConstruct.create(level, SpellConstruct.Kind.KINGS_DECREE, p.position(), p.getYRot(), 0, DECREE_SHOWN, p).spawn());
		for (LivingEntity target : around(p, DECREE_RADIUS, e -> foe(p, e))) {
			target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, DECREE_TICKS, 1));
			target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, DECREE_TICKS, 2));
			target.addEffect(new MobEffectInstance(MobEffects.GLOWING, DECREE_TICKS, 0));
			level.sendParticles(ParticleTypes.SCULK_SOUL, target.getX(), target.getY() + target.getBbHeight() + 0.3, target.getZ(), 6, 0.2, 0.1, 0.2, 0.02);
		}
	}

	/** The end of a beam from the eyes {@code range} along the look, stopped by the first block. */
	private static Vec3 beamEnd(LivingEntity p, double range) {
		Vec3 from = p.getEyePosition();
		Vec3 to = from.add(p.getViewVector(1.0f).scale(range));
		HitResult block = p.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
		return block.getType() == HitResult.Type.MISS ? to : block.getLocation();
	}

	/** Soul Rend: a beam of the Nine Nethers' dark through every being in its line. */
	private static void soulRend(LivingEntity p) {
		ServerLevel level = HeavenSpells.level(p);
		Vec3 from = p.getEyePosition();
		Vec3 to = beamEnd(p, REND_RANGE);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0f, 1.5f);
		// The beam itself, from an arm's length out (SpellField SOUL_REND: the dark, its cold fire, wisps winding round it).
		Vec3 look = p.getViewVector(1.0f), out = from.add(look.scale(1.5));
		if (out.distanceToSqr(from) < to.distanceToSqr(from)) {
			SpellField.create(level, SpellField.Kind.SOUL_REND, out, 0.5f, (float) out.distanceTo(to), REND_SHOWN, p).facing(p.getYRot(), p.getXRot()).fleeting().spawn();
		}
		for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.0), e -> !spared(p, e))) {
			if (target.getBoundingBox().inflate(0.4).clip(from, to).isEmpty()) continue;
			target.hurt(ModDamageTypes.ghostly(level, p), REND_DAMAGE * harm(p, Spell.SOUL_REND));
			level.sendParticles(ParticleTypes.SCULK_SOUL, target.getX(), target.getY() + 1, target.getZ(), 12, 0.3, 0.5, 0.3, 0.05);
		}
	}

	/** Nine Nether Step: a step through the dark, to where the caster looks (as far as {@link #STEP_RANGE}, short of a wall). */
	private static void netherStep(LivingEntity p) {
		ServerLevel level = HeavenSpells.level(p);
		Vec3 look = p.getViewVector(1.0f);
		Vec3 eye = beamEnd(p, STEP_RANGE).subtract(look.scale(0.6));
		Vec3 feet = eye.subtract(0, p.getEyeHeight(), 0);
		Vec3 start = p.position();
		// Up out of the ground first: where it looks lies on the ground, the body under the eye's place there sinks into it (and backing off
		// along a level look rose too little to leave it, all the way back to where it stood: no step at all, found checking its shape in
		// game, 2026-10-25).
		for (double up = 0; up <= p.getEyeHeight() + 0.3; up += 0.25) {
			Vec3 at = feet.add(0, up, 0);
			if (level.noCollision(p, p.getBoundingBox().move(at.subtract(start)))) {
				feet = at;
				break;
			}
		}
		// Else back along the way until the body fits, never past where it started.
		for (int i = 0; i < 64 && !level.noCollision(p, p.getBoundingBox().move(feet.subtract(start))); i++) {
			feet = feet.subtract(look.scale(0.5));
			if (feet.distanceToSqr(start) < 1) {
				feet = start;
				break;
			}
		}
		level.sendParticles(ParticleTypes.SCULK_SOUL, start.x, start.y + 1, start.z, 10, 0.3, 0.6, 0.3, 0.02);
		p.teleportTo(feet.x, feet.y, feet.z);
		p.fallDistance = 0;
		SAFE_FALL.put(p.getUUID(), level.getGameTime() + STEP_SAFE_TICKS);
		level.sendParticles(ParticleTypes.SCULK_SOUL, feet.x, feet.y + 1, feet.z, 10, 0.3, 0.6, 0.3, 0.02);
		// The ground opened to the Nine Nethers where it stepped in and where it stepped out (SpellConstruct NETHER_POOL), closing after it.
		if (feet.distanceToSqr(start) >= 1) {
			for (Vec3 at : new Vec3[] {start, feet}) {
				SpellConstruct pool = SpellConstruct.create(level, SpellConstruct.Kind.NETHER_POOL, at, 0, 0, POOL_SHOWN, p).spawn();
				HeavenSpells.linger(new FireSpells.Delayed(p, POOL_SHOWN - SpellConstruct.FADE - 4, () -> pool.act("close")));
				shown(p, pool);
			}
		}
		level.playSound(null, start.x, start.y, start.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 0.5f);
		level.playSound(null, feet.x, feet.y, feet.z, SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0f, 0.6f);
	}

	/** Yama's Verdict: one foe judged and struck, and one already failing struck twice as hard. */
	private static void verdict(LivingEntity p) {
		ServerLevel level = HeavenSpells.level(p);
		Vec3 from = p.getEyePosition();
		Vec3 to = beamEnd(p, VERDICT_RANGE);
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, p, from, to, new AABB(from, to).inflate(1.0),
				e -> e instanceof LivingEntity living && !spared(p, living));
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.2f, 0.5f);
		if (hit == null || !(hit.getEntity() instanceof LivingEntity target)) return;
		boolean failing = target.getHealth() < target.getMaxHealth() / 2;
		target.hurt(ModDamageTypes.ghostly(level, p), (failing ? VERDICT_DAMAGE * 2 : VERDICT_DAMAGE) * harm(p, Spell.YAMA_VERDICT));
		// Yama's tablet of judgement cast down out of the sky and driven into the ground behind it, facing its judge (SpellConstruct
		// YAMA_TABLET), sinking back into the ground after.
		Vec3 away = target.position().subtract(p.position()).multiply(1, 0, 1);
		Vec3 spot = target.position().add(away.lengthSqr() < 1.0e-4 ? Vec3.ZERO : away.normalize().scale(target.getBbWidth() / 2 + 0.9));
		Vec3 ground = HeavenSpells.groundBelow(level, spot.add(0, 1.5, 0), 3, 8);
		if (ground != null) spot = ground;
		SpellConstruct tablet = SpellConstruct.create(level, SpellConstruct.Kind.YAMA_TABLET, spot, HeavenSpells.facing(p.position().subtract(spot))[0], 0, VERDICT_SHOWN, p).spawn();
		HeavenSpells.linger(new FireSpells.Delayed(p, VERDICT_SHOWN - SpellConstruct.FADE - 4, () -> tablet.act("sink")));
		shown(p, tablet);
		net.minecraft.core.particles.DustParticleOptions blood = new net.minecraft.core.particles.DustParticleOptions(BLOOD_RED, 2.0f);
		for (double y = 6; y > 0; y -= 0.4) {
			level.sendParticles(blood, target.getX(), target.getY() + y, target.getZ(), 2, 0.15, 0.05, 0.15, 0);
		}
		level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, target.getX(), target.getY() + 0.5, target.getZ(), 20, 0.4, 0.2, 0.4, 0.04);
		level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0f, 0.5f);
	}

	/** Chains of Hell: how long its chains take to lash out to what they bind, how long they haul it in, and how thick their links are. */
	static final int CHAINS_LASH = 7, CHAINS_HAUL = 16;
	static final float CHAINS_GIRTH = 2.2f;

	private static void chains(LivingEntity p) {
		HeavenSpells.endLingering(p.getUUID(), Chains.class);
		HeavenSpells.linger(new Chains(p));
	}

	/**
	 * Chains of Hell (the user's report, 2026-10-25: "using chains of hell literally does nothing, no chains": it took only what had its caster for
	 * its target, and its links were drawn a hair thick): a way down to hell tears open at its caster's feet (SpellConstruct HELL_GATE) and out of
	 * it a chain of black iron, ghost fire running along it, lashes to each foe within {@link #CHAINS_RADIUS} (HeavenSpells#mark: a monster, a
	 * person not spared; with none, the nearest living thing it may take) and winds round it (HELL_CHAIN, drawn by hand: TendrilRenderer). Once
	 * bound ({@link #CHAINS_LASH}) it is hauled in to the way to hell over {@link #CHAINS_HAUL} and held fast there, slowed to a crawl and
	 * weakened, for {@link #CHAINS_TICKS}; then the chains let go and draw back down.
	 */
	static final class Chains extends HeavenSpells.Timed {
		private final Vec3 root;
		private final SpellConstruct gate;
		private final Map<LivingEntity, SpellConstruct> bound = new java.util.LinkedHashMap<>();

		Chains(LivingEntity caster) {
			super(caster, CHAINS_LASH + CHAINS_TICKS + SpellConstruct.FADE);
			this.root = caster.position();
			int life = (int) (end - start) + SpellConstruct.FADE;
			this.gate = SpellConstruct.create(level, SpellConstruct.Kind.HELL_GATE, root, 0, 0, life, caster).spawn();
			java.util.List<LivingEntity> taken = around(caster, CHAINS_RADIUS, e -> HeavenSpells.mark(caster, e) || foe(caster, e));
			if (taken.isEmpty()) {
				// None to take for a foe: the nearest living thing its spells don't spare, so the chains never lash at nothing.
				LivingEntity nearest = null;
				for (LivingEntity e : around(caster, CHAINS_RADIUS, e -> !spared(caster, e))) if (nearest == null || e.distanceToSqr(caster) < nearest.distanceToSqr(caster)) nearest = e;
				if (nearest != null) taken = java.util.List.of(nearest);
			}
			for (LivingEntity target : taken) {
				bound.put(target, SpellConstruct.create(level, SpellConstruct.Kind.HELL_CHAIN, root.add(0, 0.1, 0), 0, 0, life, caster).size(CHAINS_GIRTH).target(target).spawn());
			}
			sound(root, SoundEvents.CHAIN_BREAK, 1.6f, 0.5f);
			sound(root, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 1.4f, 0.6f);
			sound(root, SoundEvents.SOUL_ESCAPE, 1.6f, 0.4f);
			level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, root.x, root.y + 0.2, root.z, 24, 1.2, 0.1, 1.2, 0.04);
		}

		@Override
		protected boolean run(long age, long now) {
			if (age == CHAINS_LASH) {
				for (LivingEntity target : bound.keySet()) {
					if (!HeavenSpells.present(target, level)) continue;
					target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, CHAINS_TICKS, 6));
					target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, CHAINS_TICKS, 1));
					sound(target, SoundEvents.CHAIN_PLACE, 1.4f, 0.55f);
					level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 10, 0.3, 0.4, 0.3, 0.03);
				}
				sound(root, SoundEvents.IRON_GOLEM_DAMAGE, 1.2f, 0.5f);
			}
			if (age < CHAINS_LASH) return true;
			// Hauled in to the way to hell, then held fast there (a great beast only held where it stands).
			for (LivingEntity target : bound.keySet()) {
				if (!HeavenSpells.present(target, level)) continue;
				Vec3 in = root.subtract(target.position());
				double distance = in.multiply(1, 0, 1).length();
				if (HeavenSpells.greatBeast(caster, target)) HeavenSpells.still(target);
				else if (age < CHAINS_LASH + CHAINS_HAUL && distance > 2.2) {
					HeavenSpells.move(target, in.normalize().scale(Math.min(1.4, 0.35 + distance * 0.12)).add(0, distance > 4 ? 0.12 : 0, 0));
				} else if (distance > 3) HeavenSpells.move(target, in.normalize().scale(0.4));
				else HeavenSpells.still(target);
				target.resetFallDistance();
			}
			if ((age - CHAINS_LASH) % 14 == 7 && !bound.isEmpty()) sound(root, SoundEvents.CHAIN_STEP, 1.5f, 0.5f + level.random.nextFloat() * 0.2f);
			if (age % 3 == 0) level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, root.x, root.y + 0.15, root.z, 3, 0.9, 0.05, 0.9, 0.02);
			return true;
		}

		@Override
		public void end() {
			for (SpellConstruct chain : bound.values()) chain.dissolve();
			for (LivingEntity target : bound.keySet()) if (HeavenSpells.present(target, level)) HeavenSpells.safeFall(target, 40);
			bound.clear();
			gate.dissolve();
			HeavenSpells.sound(level, root, SoundEvents.CHAIN_BREAK, 1.2f, 0.7f);
		}
	}

	/** Wheel of Samsara: the six paths turn, and what was taken comes back: whole health, harmful effects gone, half the yin. */
	private static void samsara(LivingEntity p, NetherworldState s) {
		p.setHealth(p.getMaxHealth());
		p.clearFire();
		for (MobEffectInstance effect : new java.util.ArrayList<>(p.getActiveEffects())) {
			if (effect.getEffect().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL) p.removeEffect(effect.getEffect());
		}
		if (!s.ghost()) s.setYinCorruption(s.yinCorruption() / 2);
		ServerLevel level = HeavenSpells.level(p);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 0.7f);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.5f, 0.5f);
		// The wheel of the six paths itself turning at its back (SpellConstruct SAMSARA_WHEEL), as it goes; a few motes of its light.
		SpellConstruct wheel = SpellConstruct.create(level, SpellConstruct.Kind.SAMSARA_WHEEL, p.position(), p.yBodyRot, 0, SAMSARA_SHOWN, p).spawn();
		HeavenSpells.linger(new Worn(p, wheel, SAMSARA_SHOWN - SpellConstruct.FADE, null));
		for (int i = 0; i < 12; i++) {
			double a = Math.PI * 2 * i / 12;
			// GLOW, not SOUL: a soul particle comes out a dull brown face in the light.
			level.sendParticles(ParticleTypes.GLOW, p.getX() + Math.cos(a) * 1.9, p.getY() + 1.1, p.getZ() + Math.sin(a) * 1.9, 1, 0, 0.02, 0, 0.01);
		}
	}

	/** Six Paths Annihilation: six pillars of cold fire rise round the caster, and all within their ring is unmade. */
	private static void annihilation(LivingEntity p) {
		ServerLevel level = HeavenSpells.level(p);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 2.0f, 0.5f);
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.5f, 0.6f);
		// The six pillars of cold fire bursting up round it on the six paths' figure (SpellConstruct SIX_PATHS), falling in on all between them.
		SpellConstruct pillars = SpellConstruct.create(level, SpellConstruct.Kind.SIX_PATHS, p.position(), 0, 0, SIX_SHOWN, p).spawn();
		HeavenSpells.linger(new FireSpells.Delayed(p, SIX_SHOWN - SpellConstruct.FADE - 6, () -> pillars.act("collapse")));
		shown(p, pillars);
		SpellFx.send(level, SpellFx.Kind.SHOCKWAVE, p.position().add(0, 0.2, 0), Vec3.ZERO, (float) ANNIHILATION_RADIUS, 0);
		for (int path = 0; path < 6; path++) {
			double a = Math.PI * 2 * path / 6;
			double x = p.getX() + Math.sin(a) * ANNIHILATION_RADIUS * 0.6, z = p.getZ() + Math.cos(a) * ANNIHILATION_RADIUS * 0.6;
			level.sendParticles(ParticleTypes.EXPLOSION, x, p.getY() + 1, z, 2, 0.4, 0.4, 0.4, 0);
		}
		for (LivingEntity target : around(p, ANNIHILATION_RADIUS, e -> !spared(p, e))) {
			target.hurt(ModDamageTypes.ghostly(level, p), ANNIHILATION_DAMAGE * harm(p, Spell.SIX_PATHS_ANNIHILATION));
			push(p, target, 2.0);
		}
	}

	// --- Their shapes (SpellConstruct) ---

	/** {@code shape} let go in time to have faded out by the end of its life: its spell does nothing more with it. */
	private static void shown(LivingEntity p, SpellConstruct shape) {
		HeavenSpells.linger(new FireSpells.Delayed(p, Math.max(1, shape.life() - SpellConstruct.FADE), shape::dissolve));
	}

	/** A shape flown from {@code from} to {@code to} over {@code ticks}, facing its way; there it plays {@code move}, and goes {@code after} ticks on. */
	static final class Flight extends HeavenSpells.Timed {
		private final SpellConstruct body;
		private final Vec3 from, to;
		private final int ticks;
		private final String move;

		Flight(LivingEntity caster, SpellConstruct body, Vec3 from, Vec3 to, int ticks, String move, int after) {
			super(caster, ticks + after);
			this.body = body;
			this.from = from;
			this.to = to;
			this.ticks = ticks;
			this.move = move;
		}

		@Override
		protected boolean run(long age, long now) {
			if (age <= ticks) body.place(from.lerp(to, age / (double) ticks), body.getYRot(), body.getXRot());
			if (age == ticks && move != null) body.act(move);
			return true;
		}

		@Override
		public void end() {
			body.dissolve();
		}
	}

	/**
	 * A shape worn by its caster for {@code ticks} (kept on them as they go, turned as their body is); then it plays {@code move} (or none)
	 * and fades out after it.
	 */
	static final class Worn extends HeavenSpells.Timed {
		private final SpellConstruct shape;
		private final int ticks;
		private final String move;
		private float yaw;

		Worn(LivingEntity caster, SpellConstruct shape, int ticks, String move) {
			super(caster, ticks + (move == null ? 0 : SpellConstruct.FADE));
			this.shape = shape;
			this.ticks = ticks;
			this.move = move;
			this.yaw = caster.yBodyRot;
			shape.anchor(caster, SpellAnchor.BODY, Vec3.ZERO); // drawn on its caster each frame, never a step behind them
		}

		@Override
		protected boolean run(long age, long now) {
			if (!casterHere()) return false;
			yaw = net.minecraft.util.Mth.approachDegrees(yaw, caster.yBodyRot, 20);
			shape.place(caster.position(), yaw, 0);
			if (age == ticks && move != null) shape.act(move);
			return true;
		}

		@Override
		public void end() {
			shape.dissolve();
		}
	}

	/** Every tick: the spells' lingering effects (HeavenSpells#tick: the elements', both paths' and the ghost foundations' great spells). */
	public static void tick(net.minecraft.server.MinecraftServer server) {
		HeavenSpells.tick(server);
	}

	// --- Readying, arranging, practising ---

	/** Readies {@code spell} for the cast key (null clears it). */
	public static void ready(ServerPlayer p, Spell spell) {
		PlayerCultivation c = CultivationManager.get(p);
		if (spell != null && !spell.isKnown(c)) return;
		c.netherworld().setReadiedSpell(spell);
		CultivationManager.markDirty(p.server);
		if (spell != null) HeavenSpells.tell(p, Component.translatable(ModLang.MSG_SPELL_READIED, spell.getDisplayName()));
		sync(p);
	}

	/** Puts a spell in a slot of the spell wheel (null empties it). Only a spell known can be placed. */
	public static void setSlot(ServerPlayer p, int slot, Spell spell) {
		PlayerCultivation c = CultivationManager.get(p);
		if (slot < 0 || slot >= WHEEL_SLOTS || spell != null && !spell.isKnown(c)) return;
		c.netherworld().setSpellSlot(slot, spell);
		CultivationManager.markDirty(p.server);
		sync(p);
	}

	/** Makes {@code method} the one meditation cultivates. */
	public static void practise(ServerPlayer p, GhostMethod method) {
		NetherworldState s = CultivationManager.get(p).netherworld();
		if (method == null || !s.knows(method)) return;
		s.setActiveMethod(method);
		CultivationManager.markDirty(p.server);
		HeavenSpells.tell(p, Component.translatable(ModLang.MSG_METHOD_PRACTISED, method.getDisplayName()).withStyle(ChatFormatting.AQUA));
		sync(p);
	}

	/** Tells the client its methods, active method, readied spell, spell wheel and cooldowns (none, while they aren't heeded). */
	public static void sync(ServerPlayer p) {
		boolean held = cooldownsHeld(p);
		ModPackets.sendMethods(p, CultivationManager.get(p).netherworld(), spell -> held ? cooldownLeft(p, spell) : 0);
	}

	public static void forget(UUID id) {
		FIRE.remove(id);
		SAFE_FALL.remove(id);
		HeavenSpells.forget(id);
	}

	public static void clear() {
		FIRE.clear();
		SAFE_FALL.clear();
		HeavenSpells.clear();
	}

	private Spells() {}
}
