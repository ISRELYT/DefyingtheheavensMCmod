package com.example.defyingtheheavens;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * A corpse realm's keeper's powers at home (the Astral brief's Part G, §8.4; the vault's plan-G-sacred-masters, stage G2d): eight acts on the
 * ability wheel (Ability#KEEPER_STEP..#REALM_BROADCAST), awakened while one holds a Seat and used only on one's own realm's land, and the NPC
 * keepers' own in a fight ({@link #npcUse}).
 * <ul>
 *   <li><b>Step</b> ({@link #STEP_COOLDOWN}): the Seat's screen's map in step mode; a place clicked is stepped to ({@link #stepTo}).</li>
 *   <li><b>Quake</b>, <b>Eruption</b>, <b>Meteor shower</b>, <b>White strike</b>: at the spot looked at ({@link #AIM_REACH}), striking whom the
 *   spells wouldn't spare (HeavenSpells#spared: players only with PvP on), the land changed for good only with spellGriefing on
 *   (HeavenSpells#carvesLand), else given back after {@link #LAND_TICKS}; never the Master's Hall.</li>
 *   <li><b>Weather</b> (once an in-game day): Clear, Rain, Storm over the realm's own land (the clients on it: {@link #SKY}).</li>
 *   <li><b>Lightless night</b> (once every {@link #LIGHTLESS_DAYS} days, after dusk): no sun, moon or stars over it and darkness on all on its
 *   land but its keeper, till dawn.</li>
 *   <li><b>Broadcast</b> ({@link #BROADCAST_COOLDOWN}): the realm's sky flashes and its words are read by everyone on its land.</li>
 * </ul>
 */
public final class KeeperPowers {
	/** How far an aimed power reaches (blocks). */
	public static final int AIM_REACH = 64;
	/** Cooldowns (ticks). */
	public static final long STEP_COOLDOWN = 200, QUAKE_COOLDOWN = 600, ERUPTION_COOLDOWN = 900, METEOR_COOLDOWN = 1800, STRIKE_COOLDOWN = 1200,
			BROADCAST_COOLDOWN = 1200;
	/** Quake: its rings, out to so far (blocks), each a ring of so wide, a ring every so many ticks. */
	public static final int QUAKE_RINGS = 3, QUAKE_REACH = 12, QUAKE_EVERY = 10;
	/** Eruption: its warning (ticks), its fire's height and reach (blocks), how long it burns (ticks), what burns those in it (seconds). */
	public static final int ERUPTION_WARN = 40, ERUPTION_HEIGHT = 12, ERUPTION_REACH = 4, ERUPTION_TICKS = 60, ERUPTION_BURN = 6;
	/** Meteor shower: so many, within so far of the spot, over so long (ticks). */
	public static final int METEORS = 7, METEOR_SPREAD = 10, METEOR_OVER = 120;
	/** White strike: its warning ring (ticks), its reach (blocks), its bolt's width. */
	public static final int STRIKE_WARN = 30, STRIKE_REACH = 3;
	static final float BOLT_WIDTH = 2.6f;
	/** Lightless night: once every so many in-game days. */
	public static final int LIGHTLESS_DAYS = 7;
	/** Broadcast: its words at most. */
	public static final int BROADCAST_MOST = 200;
	/** How long the land a power changed stays so with spellGriefing off (ticks). */
	public static final int LAND_TICKS = 1200;
	/** The realm's weather. */
	public static final byte CLEAR = 0, RAIN = 1, STORM = 2;
	/** An NPC keeper's powers: once every so long in a fight (ticks), stepping to its foe from farther than this (blocks). */
	static final long NPC_EVERY = 80;
	static final double NPC_STEP_FROM = 24;

	/** S2C: one's sky (whether one holds a Seat, the land's weather, its light forbidden); a screen to open; a broadcast's flash. */
	public static final ResourceLocation SKY = DefyingTheHeavens.id("keeper_sky"), OPEN = DefyingTheHeavens.id("keeper_open"),
			FLASH = DefyingTheHeavens.id("keeper_flash");
	/** KEEPER_OPEN's screens: the Seat screen's map in step mode; chat with the broadcast written in. */
	public static final int OPEN_STEP = 0, OPEN_BROADCAST = 1;
	/** KEEPER_FLASH's kinds: a storm's (the sky alone); a broadcast's (the sky, and white over the whole view a moment). */
	public static final int FLASH_STORM = 0, FLASH_BROADCAST = 1;

	/** When each caster (a player, an NPC keeper) may use each power again (game time). */
	private static final Map<UUID, Map<Ability, Long>> READY = new HashMap<>();
	/** Who an NPC keeper has dragged meteors down on this fight (keeper, foe), and when it may next use a power. */
	private static final Set<String> SHOWERED = new HashSet<>();
	private static final Map<UUID, Long> NPC_NEXT = new HashMap<>();
	/** What each player was last sent of their sky (KEEPER_SKY), packed. */
	private static final Map<UUID, Integer> SKY_SENT = new HashMap<>();
	/** Powers' later parts: when, and what. */
	private record Task(long due, Runnable run) {}
	private static final List<Task> TASKS = new ArrayList<>();

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			try {
				runTasks(server);
				if (server.getTickCount() % 20 == 11) second(server);
			} catch (Exception e) {
				DefyingTheHeavens.LOGGER.error("The keepers' powers failed", e);
				TASKS.clear();
			}
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SKY_SENT.remove(handler.getPlayer().getUUID()));
		// A world closed: nothing of it carried into the next (Checkpoint G's technical review, B1: a delayed eruption ran on a closed world).
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			clear();
			SKY_SENT.clear();
		});
	}

	/** A test's clean slate. */
	static void clear() {
		READY.clear();
		SHOWERED.clear();
		NPC_NEXT.clear();
		TASKS.clear();
	}

	public static boolean isPower(Ability ability) {
		return ability.ordinal() >= Ability.KEEPER_STEP.ordinal() && ability.ordinal() <= Ability.REALM_BROADCAST.ordinal();
	}

	/** Ticks as seconds, for the words. */
	public static long seconds(long ticks) {
		return ticks / 20;
	}

	static long cooldown(Ability power) {
		return switch (power) {
			case KEEPER_STEP -> STEP_COOLDOWN;
			case REALM_QUAKE -> QUAKE_COOLDOWN;
			case REALM_ERUPTION -> ERUPTION_COOLDOWN;
			case METEOR_SHOWER -> METEOR_COOLDOWN;
			case WHITE_STRIKE -> STRIKE_COOLDOWN;
			case REALM_BROADCAST -> BROADCAST_COOLDOWN;
			default -> 0;
		};
	}

	/** How long till {@code who} may use {@code power} again at game time {@code now} (0: ready). */
	static long waitFor(UUID who, Ability power, long now) {
		Map<Ability, Long> ready = READY.get(who);
		Long at = ready == null ? null : ready.get(power);
		return at == null ? 0 : Math.max(0, at - now);
	}

	static void used(UUID who, Ability power, long now) {
		READY.computeIfAbsent(who, k -> new EnumMap<>(Ability.class)).put(power, now + cooldown(power));
	}

	// --- A player keeper's ---

	/** The keeper's realm {@code p} stands on at home, or null (told why). */
	static AstralPlanets.Corpse home(ServerPlayer p) {
		AstralPlanets.Corpse c = RealmSeat.landOf(p);
		if (c == null || !p.isAlive() || RealmSeat.seatOf(p.server, p.getUUID()) != c.index()) {
			p.displayClientMessage(Component.translatable(ModLang.MSG_POWER_HOME_ONLY).withStyle(ChatFormatting.GRAY), true);
			return null;
		}
		return c;
	}

	/** {@code p} used {@code power} on the wheel. */
	public static void act(ServerPlayer p, Ability power) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return;
		MinecraftServer server = p.server;
		ServerLevel level = p.serverLevel();
		RealmSeat.Seat s = RealmSeat.seat(server, c);
		long now = server.overworld().getGameTime();
		long wait = waitFor(p.getUUID(), power, now);
		if (wait > 0) {
			tellWait(p, wait);
			return;
		}
		switch (power) {
			case KEEPER_STEP -> {
				RealmSeat.sendPage(p, true, 0);
				send(p, OPEN, OPEN_STEP);
			}
			case REALM_QUAKE, REALM_ERUPTION, METEOR_SHOWER, WHITE_STRIKE -> {
				Vec3 spot = aim(p);
				if (spot == null) {
					p.displayClientMessage(Component.translatable(ModLang.MSG_POWER_NO_AIM).withStyle(ChatFormatting.GRAY), true);
					return;
				}
				if (CorpseLand.at(spot.x, spot.z) != c) {
					p.displayClientMessage(Component.translatable(ModLang.MSG_POWER_OFF_LAND).withStyle(ChatFormatting.GRAY), true);
					return;
				}
				cast(level, p, power, spot, s);
				used(p.getUUID(), power, now);
			}
			case REALM_WEATHER -> {
				if (now < s.weatherNext) {
					tellWait(p, s.weatherNext - now);
					return;
				}
				turnWeather(server, c, s, (byte) ((Math.max(-1, s.weather) + 1) % 3));
				s.weatherNext = now + PlanetDay.DAY;
			}
			case LIGHTLESS_NIGHT -> {
				if (!PlanetDay.isNight(level, p.getX(), p.getZ())) {
					p.displayClientMessage(Component.translatable(ModLang.MSG_POWER_NOT_NIGHT).withStyle(ChatFormatting.GRAY), true);
					return;
				}
				if (now < s.lightlessNext) {
					tellWait(p, s.lightlessNext - now);
					return;
				}
				lightless(server, c, s, p.getDisplayName());
			}
			case REALM_BROADCAST -> send(p, OPEN, OPEN_BROADCAST);
			default -> { }
		}
	}

	static void tellWait(ServerPlayer p, long ticks) {
		long seconds = (ticks + 19) / 20;
		String left = seconds >= 2 * 60 * 60 ? (seconds / 3600) + " h" : seconds >= 120 ? (seconds / 60) + " min" : seconds + " s";
		p.displayClientMessage(Component.translatable(ModLang.MSG_POWER_WAIT, left).withStyle(ChatFormatting.GRAY), true);
	}

	/** Where {@code p} looks: the top of the block looked at within {@link #AIM_REACH}, or null. */
	static Vec3 aim(ServerPlayer p) {
		Vec3 eye = p.getEyePosition();
		BlockHitResult hit = p.serverLevel().clip(new ClipContext(eye, eye.add(p.getViewVector(1).scale(AIM_REACH)), ClipContext.Block.OUTLINE,
				ClipContext.Fluid.NONE, p));
		return hit.getType() == HitResult.Type.BLOCK ? Vec3.atBottomCenterOf(hit.getBlockPos().above()) : null;
	}

	/**
	 * The Step (the Seat screen's map, C2S seat_act STEP "x z"): {@code p} at home to the ground at (x, z) of their own realm's land, under its
	 * lid, in a flash at both ends. Refused off their land, past its edge (no ground), or on its cooldown.
	 */
	public static boolean stepTo(ServerPlayer p, String word) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return false;
		long now = p.server.overworld().getGameTime();
		long wait = waitFor(p.getUUID(), Ability.KEEPER_STEP, now);
		if (wait > 0) {
			tellWait(p, wait);
			return false;
		}
		String[] xz = word.trim().split("\\s+");
		int x, z;
		try {
			x = Integer.parseInt(xz[0]);
			z = Integer.parseInt(xz[1]);
		} catch (RuntimeException e) {
			return false;
		}
		ServerLevel level = p.serverLevel();
		Vec3 to = groundAt(level, c, x, z);
		if (to == null) {
			p.displayClientMessage(Component.translatable(ModLang.MSG_POWER_OFF_LAND).withStyle(ChatFormatting.GRAY), true);
			return false;
		}
		flash(level, p.position());
		p.teleportTo(level, to.x, to.y, to.z, p.getYRot(), p.getXRot());
		p.fallDistance = 0;
		flash(level, to);
		used(p.getUUID(), Ability.KEEPER_STEP, now);
		return true;
	}

	/** The ground at (x, z) of realm {@code c}'s land: the first open block over it, under the lid; null off its land or over nothing. */
	static Vec3 groundAt(ServerLevel level, AstralPlanets.Corpse c, int x, int z) {
		if (CorpseLand.at(x, z) != c || CorpseLand.depth(c, x, z) < 0) return null;
		level.getChunk(x >> 4, z >> 4); // loaded to look at
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		if (y <= level.getMinBuildHeight() + 1 || y >= CorpseLand.LID_Y - 2) return null;
		return new Vec3(x + 0.5, y, z + 0.5);
	}

	/** A step's flash where one goes or comes. */
	static void flash(ServerLevel level, Vec3 at) {
		particles(level, ParticleTypes.END_ROD, at.x, at.y + 1, at.z, 30, 0.3, 0.8, 0.3, 0.05);
		level.playSound(null, BlockPos.containing(at), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 0.5f);
	}

	/** {@code /astral seat broadcast <words>}: {@code p}'s words across their realm's sky. */
	public static int broadcast(ServerPlayer p, String words) {
		AstralPlanets.Corpse c = home(p);
		if (c == null) return 0;
		long now = p.server.overworld().getGameTime();
		long wait = waitFor(p.getUUID(), Ability.REALM_BROADCAST, now);
		if (wait > 0) {
			tellWait(p, wait);
			return 0;
		}
		String said = words.length() > BROADCAST_MOST ? words.substring(0, BROADCAST_MOST) : words;
		broadcastOver(p.server, c, p.getDisplayName(), said);
		used(p.getUUID(), Ability.REALM_BROADCAST, now);
		return 1;
	}

	/** {@code words} from {@code who} across realm {@code c}'s sky: a harmless flash, and the words in the middle of the screen and in chat. */
	static void broadcastOver(MinecraftServer server, AstralPlanets.Corpse c, Component who, String words) {
		String shown = words.length() > 80 ? words.substring(0, 77) + "..." : words;
		Component line = Component.translatable(ModLang.MSG_POWER_BROADCAST, who, RealmSeat.shownName(server, c), words).withStyle(ChatFormatting.GOLD);
		for (ServerPlayer q : server.getPlayerList().getPlayers()) {
			if (RealmSeat.landOf(q) != c) continue;
			send(q, FLASH, FLASH_BROADCAST);
			q.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
			q.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
			q.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(shown).withStyle(ChatFormatting.GOLD)));
			q.sendSystemMessage(line);
		}
	}

	// --- The aimed powers, by anyone (a player, an NPC keeper) ---

	/** {@code caster} uses {@code power} on {@code spot} of realm {@code s}'s land. */
	static void cast(ServerLevel level, LivingEntity caster, Ability power, Vec3 spot, RealmSeat.Seat s) {
		switch (power) {
			case REALM_QUAKE -> quake(level, caster, spot, s);
			case REALM_ERUPTION -> eruption(level, caster, spot, s);
			case METEOR_SHOWER -> meteors(level, caster, spot);
			case WHITE_STRIKE -> whiteStrike(level, caster, spot, (float) (RealmSeat.testStrike() * RealmSeat.harmFactor(caster)));
			default -> { }
		}
	}

	/** {@code caster}'s blow (its attack: a keeper's at home ×4 already). */
	static float blow(LivingEntity caster) {
		return (float) Math.max(1, caster.getAttributeValue(Attributes.ATTACK_DAMAGE));
	}

	/** Whether a power of {@code caster}'s reaches {@code other}: not itself, not the spared, not an armour stand. */
	static boolean reaches(LivingEntity caster, LivingEntity other) {
		return other != caster && other.isAlive() && !(other instanceof ArmorStand) && !HeavenSpells.spared(caster, other);
	}

	/** Quake: {@link #QUAKE_RINGS} rings of the earth heaving out from {@code at}, the ground cracking under it. */
	static void quake(ServerLevel level, LivingEntity caster, Vec3 at, RealmSeat.Seat s) {
		level.playSound(null, at.x, at.y, at.z, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 2.0f, 0.5f);
		int width = QUAKE_REACH / QUAKE_RINGS;
		for (int ring = 0; ring < QUAKE_RINGS; ring++) {
			int r = ring;
			later(level, ring * QUAKE_EVERY, () -> quakeRing(level, caster, at, r * width, (r + 1) * width, r));
		}
		RandomSource random = level.getRandom();
		// (No crack of the corpse-light: the second review read its teal as water or magic, not earth.)
		// The ground torn in earth's own colours: churned soil and gravel round the middle, and dark fissures running out from it the length of
		// the rings (Checkpoint G's first visual review: "no cracks", sparkles and flat rings).
		BlockState[] churned = {Blocks.COARSE_DIRT.defaultBlockState(), Blocks.ROOTED_DIRT.defaultBlockState(), Blocks.GRAVEL.defaultBlockState()};
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				if (dx * dx + dz * dz > 16 || random.nextInt(3) == 0) continue;
				landTo(level, caster, groundAt(level, (int) Math.floor(at.x) + dx, (int) Math.floor(at.z) + dz), churned[random.nextInt(churned.length)], s);
			}
		}
		BlockState fissure = Blocks.COBBLED_DEEPSLATE.defaultBlockState(), edge = Blocks.COARSE_DIRT.defaultBlockState();
		double turn = random.nextDouble() * Math.PI * 2;
		for (int ray = 0; ray < 6; ray++) {
			double a = turn + ray * Math.PI / 3 + (random.nextDouble() - 0.5) * 0.4;
			int length = QUAKE_REACH - 2 + random.nextInt(4);
			for (int k = 2; k <= length; k++) {
				double wobble = Math.sin(k * 0.9 + ray) * 0.6;
				double x = at.x + Math.cos(a) * k - Math.sin(a) * wobble, z = at.z + Math.sin(a) * k + Math.cos(a) * wobble;
				landTo(level, caster, groundAt(level, (int) Math.floor(x), (int) Math.floor(z)), fissure, s);
				if (k < length - 2) landTo(level, caster, groundAt(level, (int) Math.floor(x + Math.sin(a)), (int) Math.floor(z - Math.cos(a))), edge, s);
			}
		}
	}

	/** The top ground block at (x, z). */
	private static BlockPos groundAt(ServerLevel level, int x, int z) {
		return new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
	}

	static void quakeRing(ServerLevel level, LivingEntity caster, Vec3 at, double inner, double outer, int ring) {
		if (!caster.isAlive()) return;
		DamageSource source = ModDamageTypes.bodyArt(level, caster);
		float harm = blow(caster);
		for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(outer, 6, outer), o -> reaches(caster, o))) {
			double dx = other.getX() - at.x, dz = other.getZ() - at.z, d = Math.sqrt(dx * dx + dz * dz);
			if (d < inner || d > outer || Math.abs(other.getY() - at.y) > 6) continue;
			other.invulnerableTime = 0;
			other.hurt(source, harm);
			Vec3 out = d < 1.0e-3 ? Vec3.ZERO : new Vec3(dx / d, 0, dz / d);
			other.setDeltaMovement(other.getDeltaMovement().multiply(0.3, 0, 0.3).add(out.scale(0.5)).add(0, 0.7, 0));
			other.hurtMarked = true;
		}
		SpellFx.send(level, SpellFx.Kind.SHOCKWAVE, at.add(0, 0.05, 0), Vec3.ZERO, (float) outer, 0);
		int bursts = Math.max(6, (int) Math.round(outer * 1.2));
		for (int i = 0; i < bursts; i++) {
			double a = Math.PI * 2 * (i + 0.5 * ring) / bursts;
			Vec3 point = at.add(Math.cos(a) * outer, 0, Math.sin(a) * outer);
			Vec3 ground = HeavenSpells.groundBelow(level, point.add(0, 3, 0), 3, 6);
			Vec3 on = ground != null ? ground : point;
			// Rock thrown up and a cloud of the ground's own dust (Checkpoint G's second visual review: the earth bursts' glowing rings
			// overlapped all over the meadow).
			int earth = Block.getId(level.getBlockState(BlockPos.containing(on).below()));
			SpellFx.send(level, SpellFx.Kind.ROCK_CHIPS, on, Vec3.ZERO, 3.0f, earth);
			SpellFx.send(level, SpellFx.Kind.DUST, on, Vec3.ZERO, 2.5f, earth);
		}
		level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.6f, 0.4f + 0.1f * ring);
	}

	/** Eruption: the ground at {@code at} glowing and rumbling, then fire bursting up out of it, burning all near; magma round the vent. */
	static void eruption(ServerLevel level, LivingEntity caster, Vec3 at, RealmSeat.Seat s) {
		// The vent first: the ground round it turned to magma at once, glowing red under a pulsing orange light as it rumbles (Checkpoint G's
		// first visual review: "a thin one-block flame trickle with no ground glow").
		RandomSource random = level.getRandom();
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				if (dx * dx + dz * dz > 5) continue;
				landTo(level, caster, groundAt(level, (int) Math.floor(at.x) + dx, (int) Math.floor(at.z) + dz), Blocks.MAGMA_BLOCK.defaultBlockState(), s);
			}
		}
		for (int t = 0; t < ERUPTION_WARN; t += 5) {
			int k = t;
			later(level, t, () -> {
				// (Every half second: round 3's technical review counted five flashes a second, over the gate's three.)
				if (k % 10 == 0) SpellFx.send(level, SpellFx.Kind.FLASH, at.add(0, 0.3, 0), Vec3.ZERO, 1.5f + k / 40f, 0xFF5A14);
				particles(level, ParticleTypes.LAVA, at.x, at.y + 0.2, at.z, 6 + k / 4, 1.2, 0.1, 1.2, 0);
				particles(level, ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.3, at.z, 4, 1.2, 0.1, 1.2, 0.02);
				if (k % 10 == 0) level.playSound(null, at.x, at.y, at.z, SoundEvents.BASALT_BREAK, SoundSource.HOSTILE, 1.5f, 0.4f);
			});
		}
		later(level, ERUPTION_WARN, () -> {
			level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0f, 0.6f);
			level.playSound(null, at.x, at.y, at.z, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0f, 0.5f);
			SpellFx.send(level, SpellFx.Kind.FIRE_EXPLOSION, at.add(0, 0.5, 0), Vec3.ZERO, ERUPTION_REACH * 1.5f, 0);
			for (int i = 0; i < 10; i++) Devastation.ignite(caster, level, groundAt(level, (int) Math.floor(at.x) + random.nextInt(7) - 3, (int) Math.floor(at.z) + random.nextInt(7) - 3).above());
		});
		// The column: a broad pillar of flame and molten rock the vent's width, bursts of fire up its height, smoke rolling off its top.
		for (int t = 0; t < ERUPTION_TICKS; t += 4) {
			int k = t;
			later(level, ERUPTION_WARN + t, () -> {
				for (int h = 0; h < ERUPTION_HEIGHT; h += 2) {
					particles(level, ParticleTypes.FLAME, at.x, at.y + h, at.z, 28, 1.1, 1.0, 1.1, 0.08);
					particles(level, ParticleTypes.LAVA, at.x, at.y + h, at.z, 4, 0.9, 0.5, 0.9, 0);
				}
				SpellFx.send(level, SpellFx.Kind.FLAME_BURST, at.add(0, 1 + (k % 12), 0), Vec3.ZERO, 3.0f, 0);
				if (k % 12 == 0) SpellFx.send(level, SpellFx.Kind.FLASH, at.add(0, 2, 0), Vec3.ZERO, 2.5f, 0xFF6A1E);
				particles(level, ParticleTypes.LARGE_SMOKE, at.x, at.y + ERUPTION_HEIGHT, at.z, 14, 2.0, 0.8, 2.0, 0.04);
				if (k % 10 != 0 || !caster.isAlive()) return;
				DamageSource source = ModDamageTypes.bodyArt(level, caster);
				for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(ERUPTION_REACH, ERUPTION_HEIGHT, ERUPTION_REACH),
						o -> reaches(caster, o))) {
					if (other.position().distanceToSqr(at.x, other.getY(), at.z) > ERUPTION_REACH * ERUPTION_REACH || other.getY() < at.y - 2) continue;
					other.invulnerableTime = 0;
					other.hurt(source, blow(caster) * 0.5f);
					other.setSecondsOnFire(ERUPTION_BURN);
					other.setDeltaMovement(other.getDeltaMovement().add(0, 0.3, 0));
					other.hurtMarked = true;
				}
			});
		}
	}

	/** Meteor shower: {@link #METEORS} Blazing Meteors' falls (FireSpells#fallOn) onto points about {@code at}, one after another. */
	static void meteors(ServerLevel level, LivingEntity caster, Vec3 at) {
		RandomSource random = level.getRandom();
		level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 2.5f, 0.3f);
		for (int i = 0; i < METEORS; i++) {
			double a = random.nextDouble() * Math.PI * 2, r = i == 0 ? 0 : random.nextDouble() * METEOR_SPREAD;
			Vec3 point = at.add(Math.cos(a) * r, 0, Math.sin(a) * r);
			FireSpells.fallOn(caster, Spell.BLAZING_METEOR, point, SpellProjectile.Shape.METEOR, SpellConstruct.Kind.METEOR_MASS, 1.0f, FireSpells.METEOR_FALL,
					FireSpells.METEOR_RADIUS, FireSpells.METEOR_DAMAGE, FireSpells.METEOR_CRATER, i * METEOR_OVER / METEORS);
		}
	}

	/** White strike: a white ring marking {@code at}, then a white bolt from the realm's lid onto it, striking all within {@link #STRIKE_REACH}. */
	static void whiteStrike(ServerLevel level, LivingEntity caster, Vec3 at, float harm) {
		for (int t = 0; t < STRIKE_WARN; t += 5) {
			later(level, t, () -> {
				for (int i = 0; i < 24; i++) {
					double a = Math.PI * 2 * i / 24;
					particles(level, ParticleTypes.END_ROD, at.x + Math.cos(a) * STRIKE_REACH, at.y + 0.1, at.z + Math.sin(a) * STRIKE_REACH, 1, 0, 0.05, 0, 0);
				}
			});
		}
		level.playSound(null, at.x, at.y, at.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0f, 1.6f);
		later(level, STRIKE_WARN, () -> {
			boltFx(level, at);
			DamageSource source = caster == null ? ModDamageTypes.seatTest(level) : ModDamageTypes.bodyArt(level, caster);
			for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(STRIKE_REACH, 4, STRIKE_REACH),
					o -> caster == null || reaches(caster, o))) {
				if (other.position().distanceToSqr(at.x, other.getY(), at.z) > STRIKE_REACH * STRIKE_REACH) continue;
				other.invulnerableTime = 0;
				other.hurt(source, harm);
			}
		});
	}

	/** The white bolt's look at {@code at}: from the ground up to the lid, its flash, its shockwave, its thunder. */
	public static void boltFx(ServerLevel level, Vec3 at) {
		Vec3 top = new Vec3(at.x, Math.max(at.y + 40, CorpseLand.LID_Y - 2), at.z);
		SpellFx.send(level, SpellFx.Kind.WHITE_BOLT, at, top, BOLT_WIDTH, 0, 256);
		SpellFx.send(level, SpellFx.Kind.FLASH, at.add(0, 1, 0), Vec3.ZERO, 3, 0xFFFFFF, 256);
		SpellFx.send(level, SpellFx.Kind.SHOCKWAVE, at.add(0, 0.05, 0), Vec3.ZERO, STRIKE_REACH * 2, 0);
		level.playSound(null, at.x, at.y, at.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 4.0f, 1.2f);
		level.playSound(null, at.x, at.y, at.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 2.0f, 0.8f);
	}

	/**
	 * The ground at {@code pos} turned to {@code state} by a power of {@code caster}'s: for good with spellGriefing on (and the spells able to
	 * take it), else for {@link #LAND_TICKS}; never inside the Master's Hall's barrier.
	 */
	static void landTo(ServerLevel level, LivingEntity caster, BlockPos pos, BlockState state, RealmSeat.Seat s) {
		if (s != null && s.hall != null && MasterHall.guards(s.hall, pos)) return;
		if (level.getBlockState(pos).isAir()) return;
		if (HeavenSpells.carvesLand(caster) && HeavenSpells.couldCarve(level, pos, caster)) level.setBlock(pos, state, Block.UPDATE_ALL);
		else HeavenSpells.stainTemporary(level, pos, state, LAND_TICKS, caster);
	}

	// --- The sky's powers ---

	/** Realm {@code c}'s weather turned to {@code weather}, told to all on its land. */
	static void turnWeather(MinecraftServer server, AstralPlanets.Corpse c, RealmSeat.Seat s, byte weather) {
		s.weather = weather;
		RealmSeat.dirty(server);
		SacredKeepers.tellLand(server, c, Component.translatable(ModLang.MSG_POWER_WEATHER, RealmSeat.shownName(server, c),
				Component.translatable(ModLang.realmWeather(weather))).withStyle(ChatFormatting.AQUA));
	}

	/** Realm {@code c}'s light forbidden till dawn by {@code who}, told to all on its land. */
	static void lightless(MinecraftServer server, AstralPlanets.Corpse c, RealmSeat.Seat s, Component who) {
		s.lightless = true;
		s.lightlessNext = server.overworld().getGameTime() + LIGHTLESS_DAYS * PlanetDay.DAY;
		RealmSeat.dirty(server);
		SacredKeepers.tellLand(server, c, Component.translatable(ModLang.MSG_POWER_LIGHTLESS, who, RealmSeat.shownName(server, c)).withStyle(ChatFormatting.DARK_PURPLE));
	}

	/** Once a second: the lightless nights' darkness and their dawns, the storms' flashes, and each player's sky sent when it changes. */
	static void second(MinecraftServer server) {
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets planets = AstralPlanets.get();
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		if (realms != null && planets != null) {
			for (Map.Entry<Integer, RealmSeat.Seat> e : data.seats.entrySet()) {
				RealmSeat.Seat s = e.getValue();
				AstralPlanets.Corpse c = planets.corpse(e.getKey());
				if (c == null || !s.lightless) continue;
				int[] middle = RealmSeat.ringMiddle(server, c);
				if (!PlanetDay.isNight(realms, middle[0] + 0.5, middle[1] + 0.5)) {
					s.lightless = false;
					RealmSeat.dirty(server);
					SacredKeepers.tellLand(server, c, Component.translatable(ModLang.MSG_POWER_LIGHTLESS_ENDS, RealmSeat.shownName(server, c)).withStyle(ChatFormatting.GOLD));
				}
			}
		}
		RandomSource random = server.overworld().getRandom();
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			AstralPlanets.Corpse c = RealmSeat.landOf(p);
			RealmSeat.Seat s = c == null ? null : data.seats.get(c.index());
			boolean keeps = c != null && RealmSeat.seatOf(server, p.getUUID()) == c.index();
			int weather = s == null ? -1 : s.weather;
			boolean dark = s != null && s.lightless && !keeps;
			if (dark) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, true, false, false));
			if (weather == STORM && random.nextInt(15) == 0) {
				send(p, FLASH, FLASH_STORM);
				p.playNotifySound(SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 0.6f, 0.7f + random.nextFloat() * 0.3f);
			}
			boolean bound = CultivationManager.own(p).isSeatBound();
			// The hall's barrier over the land one stands on, drawn by the client (G2f: the reviews found it had no look of its own).
			BlockPos hall = s == null ? null : s.hall;
			boolean hallKept = s != null && s.kept();
			int packed = 31 * java.util.Objects.hashCode(hall)
					+ ((bound ? 1 : 0) | (dark ? 2 : 0) | (s != null && s.lightless ? 4 : 0) | ((weather + 1) << 3) | (hallKept ? 64 : 0));
			Integer was = SKY_SENT.put(p.getUUID(), packed);
			if (was == null || was != packed) {
				FriendlyByteBuf buf = PacketByteBufs.create();
				buf.writeBoolean(bound);
				buf.writeByte(weather);
				buf.writeBoolean(s != null && s.lightless);
				buf.writeBoolean(hall != null);
				if (hall != null) {
					buf.writeBlockPos(hall);
					buf.writeBoolean(hallKept);
				}
				ServerPlayNetworking.send(p, SKY, buf);
			}
		}
	}

	/** {@code p} sent {@code channel} with one byte. */
	static void send(ServerPlayer p, ResourceLocation channel, int value) {
		FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeByte(value);
		ServerPlayNetworking.send(p, channel, buf);
	}

	// --- The NPC keepers' ---

	/**
	 * NPC keeper {@code keeper} of realm {@code c}, fighting {@code foe} on its land: once every {@link #NPC_EVERY}, a step to it from afar,
	 * else the readiest of the white strike, the quake and the eruption on it, and once a fight a meteor shower on a foe of Entering Nirvana
	 * or more (or the risen one). @return the power used, or null
	 */
	static Ability npcUse(ServerLevel level, AstralPlanets.Corpse c, RealmSeat.Seat s, CultivatorNpc keeper, LivingEntity foe) {
		long now = level.getServer().overworld().getGameTime();
		Long next = NPC_NEXT.get(keeper.getUUID());
		if (next != null && now < next || SacredKeepers.homeMight(keeper) <= 1 || !foe.isAlive() || CorpseLand.at(foe.getX(), foe.getZ()) != c) return null;
		NPC_NEXT.put(keeper.getUUID(), now + NPC_EVERY);
		if (keeper.distanceTo(foe) > NPC_STEP_FROM) {
			Vec3 to = groundAt(level, c, (int) Math.floor(foe.getX() + (keeper.getX() - foe.getX()) * 0.1), (int) Math.floor(foe.getZ() + (keeper.getZ() - foe.getZ()) * 0.1));
			if (to != null) {
				SacredKeepers.step(level, keeper, to);
				return Ability.KEEPER_STEP;
			}
		}
		Vec3 spot = foe.position();
		String fight = keeper.getUUID() + "/" + foe.getUUID();
		boolean worthy = foe instanceof VoidVestige || foe instanceof ServerPlayer p
				&& TwoPaths.travelRank(CultivationManager.get(p)) >= PlayerCultivation.rank(Realm.ENTERING_NIRVANA, Stage.EARLY);
		if (worthy && waitFor(keeper.getUUID(), Ability.METEOR_SHOWER, now) == 0 && SHOWERED.add(fight)) {
			cast(level, keeper, Ability.METEOR_SHOWER, spot, s);
			used(keeper.getUUID(), Ability.METEOR_SHOWER, now);
			return Ability.METEOR_SHOWER;
		}
		for (Ability power : new Ability[] {Ability.WHITE_STRIKE, Ability.REALM_QUAKE, Ability.REALM_ERUPTION}) {
			if (waitFor(keeper.getUUID(), power, now) > 0) continue;
			cast(level, keeper, power, spot, s);
			used(keeper.getUUID(), power, now);
			return power;
		}
		return null;
	}

	/** {@code keeper} may use a power at once again (a test's: its pace between powers set aside). */
	static void npcRested(UUID keeper) {
		NPC_NEXT.remove(keeper);
	}

	/** A fight of {@code keeper}'s over: its once-a-fight meteor shower ready again for its next foe. */
	static void fightOver(CultivatorNpc keeper) {
		String prefix = keeper.getUUID() + "/";
		SHOWERED.removeIf(f -> f.startsWith(prefix));
	}

	// --- Helpers ---

	/** {@code run} in {@code ticks}. */
	static void later(ServerLevel level, int ticks, Runnable run) {
		if (ticks <= 0) run.run();
		else TASKS.add(new Task(level.getServer().overworld().getGameTime() + ticks, run));
	}

	private static void runTasks(MinecraftServer server) {
		if (TASKS.isEmpty()) return;
		long now = server.overworld().getGameTime();
		List<Task> due = new ArrayList<>();
		TASKS.removeIf(t -> {
			if (t.due() > now) return false;
			due.add(t);
			return true;
		});
		for (Task t : due) t.run().run();
	}

	/** Particles every player within 160 blocks sees, however far (the particle reach gotcha: past 32 they're dropped unless forced). */
	static void particles(ServerLevel level, ParticleOptions type, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
		for (ServerPlayer p : level.players()) {
			if (p.distanceToSqr(x, y, z) <= 160 * 160) level.sendParticles(p, type, true, x, y, z, count, dx, dy, dz, speed);
		}
	}

	private KeeperPowers() {}
}
