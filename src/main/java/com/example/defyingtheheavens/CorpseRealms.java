package com.example.defyingtheheavens;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The Decaying Corpse Realms in play (the Astral brief's Part F, §7.5; the user's answers, 2026-11-28):
 * <ul>
 *   <li><b>In.</b> Flying into a corpse's shield from space (AstralRealm#tickSpace; the swift where their way met it) sets one down in the
 *   sky over its land, under where one came in (CorpseLand#landing), the landing harmless. The first time, a line says what this place
 *   is and how to leave it.</li>
 *   <li><b>The lid</b> at {@link CorpseLand#LID_Y}: below Four Axis one is pressed back down, a ripple of light spreading from where one
 *   met it; Four Axis and up rise through it, out into space over the fragment.</li>
 *   <li><b>The wall</b> at the land's edge ({@link CorpseLand#WALL} past it): nobody out sideways, whatever their realm; one who drops off
 *   the cliffs into the void under them, or into a bay bitten into them, is caught and set back on the land.</li>
 *   <li><b>The gate:</b> a ring of old bone and light under the lid over one end of the land (CorpseLandGenerator), open {@link #GATE_OPEN}
 *   ticks from each dawn (every corpse's land faces its sunrise at the world's day time 0: AstralPlanets#corpseFace), told to everyone
 *   inside {@link #GATE_WARNING} ticks before, as it opens and as it closes. While it's open anyone flies out up through it.</li>
 *   <li><b>Through the shield otherwise:</b> no Spatial Tear opens in a corpse realm below Four Axis; from Four Axis on, one tears out
 *   through it into space ({@link #tearOut}). Dying sends one to one's spawn, as anywhere.</li>
 *   <li><b>Qi:</b> half the lower realms' (decaying), three times that in an essence hollow ({@link #QI}, {@link #HOLLOW_QI}).</li>
 *   <li><b>Its Seat</b> (Part G, RealmSeat): its keeper's shield turns away the barred (and, closed or keeping to a list, those it doesn't
 *   let in) where they meet it in space; its gate keeps its keeper's rhythm (its dawn, held open, sealed); strong arrivals are logged for its
 *   capacity; its qi as its Seat has it (the best spot, the strain).</li>
 * </ul>
 */
public final class CorpseRealms {
	/** Coming down over a corpse's land: this high over its ground (never higher than 20 under the lid). */
	public static final int ARRIVAL_ABOVE = 40;
	/** The gate opens at each dawn for this long (ticks: three minutes), told of this long before (a minute). */
	public static final int GATE_OPEN = 3600, GATE_WARNING = 1200;
	/** Out of a corpse realm into space, one comes out this far past its shield (so as not to fall straight back in). */
	public static final double LEAVE_MARGIN = 40;
	/**
	 * Falling into a bay of the cliffs (CorpseLand#bite): caught once this far fallen (blocks) and under this height over the cliffs' foot
	 * (a bay's floor stands 16 over it at most: some six ticks' fall above it at full speed).
	 */
	static final float BAY_FALL = 12;
	static final int BAY_CATCH = 40;
	/** A corpse realm's qi against the lower realms' (the brief: half, it's decaying), and an essence hollow's (three times that). */
	public static final double QI = 0.5, HOLLOW_QI = 1.5;
	/** The way one turns back at the lid: pressed down to this far under it, at this speed. */
	private static final double LID_PRESS = 2.5, LID_DOWN = -0.7;

	/** Where each player last stood inside a corpse's wall, to be put back there. */
	private static final Map<UUID, Vec3> LAST_INSIDE = new HashMap<>();
	/** The world's day time as last seen (for the gate's moments), and none yet. */
	private static long lastHour = Long.MIN_VALUE;

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(CorpseRealms::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			LAST_INSIDE.clear();
			lastHour = Long.MIN_VALUE;
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> LAST_INSIDE.remove(handler.getPlayer().getUUID()));
	}

	/**
	 * Whether {@code p} rises through a corpse's lid and tears through its shield: Four Axis and up by their true rank, any path's (the Body
	 * Path's too: TwoPaths#travelRank, as the Immortal Gate and the Void Breach go by), creative and spectators too. Not the rank the lower
	 * realms' cap leaves them inside (the corpse realms are a lower realm: by that a Four Axis or Dao Integration cultivator was held in,
	 * round 1's technical review).
	 */
	public static boolean passesTheLid(ServerPlayer p) {
		if (p.isCreative() || p.isSpectator()) return true;
		return TwoPaths.travelRank(CultivationManager.get(p)) >= PlayerCultivation.rank(Realm.FOUR_AXIS, Stage.EARLY);
	}

	/** Whether the corpses' gates stand open at world day time {@code worldDay}. */
	public static boolean gateOpen(long worldDay) {
		return Math.floorMod(worldDay, PlanetDay.DAY) < GATE_OPEN;
	}

	/** Ticks till the gates next open at world day time {@code worldDay} (0 while they're open). */
	public static long untilGate(long worldDay) {
		long t = Math.floorMod(worldDay, PlanetDay.DAY);
		return t < GATE_OPEN ? 0 : PlanetDay.DAY - t;
	}

	// --- In from space ---

	/**
	 * {@code p}, in space, met corpse {@code c}'s shield at {@code at}: set down in the sky over its land under where they met it (the land's
	 * height by its noise, no chunk made), the landing harmless; told where they are, the first time what it is and how to leave.
	 */
	static void enter(ServerPlayer p, AstralPlanets.Corpse c, Vec3 at) {
		ServerLevel realms = p.server.getLevel(ModDimensions.CORPSE_REALMS);
		if (realms == null || !CorpseLand.hasLand(c.index())) return;
		// Its Seat's shield (Part G: RealmSeat#refusal): one barred, or not let in by a closed shield or its keeper's list, is turned away.
		String refused = RealmSeat.refusal(p.server, c, p);
		if (refused != null) {
			RealmSeat.turnAway(p, c, at, refused);
			return;
		}
		double[] land = CorpseLand.landing(c, at, PlanetDay.worldDay(p.server));
		int x = Mth.floor(land[0]), z = Mth.floor(land[1]);
		int y = Math.min(CorpseLand.LID_Y - 20, CorpseNoise.surface(c, x, z, true) + ARRIVAL_ABOVE);
		CultivationManager.get(p).setFallProtected(true);
		// The shield's ripple in space where they touched it (the brief §7.4), for anyone near to see.
		rippleInSpace(p.serverLevel(), at, at.subtract(c.pos()));
		AstralRealm.move(p, realms, new Vec3(x + 0.5, y, z + 0.5), null);
		LAST_INSIDE.put(p.getUUID(), p.position());
		RealmSeat.arrived(p.server, c, p); // a strong arrival, for the realm's capacity
		p.sendSystemMessage(Component.translatable(ModLang.MSG_CORPSE_ENTER, RealmSeat.shownName(p.server, c), Component.translatable(ModLang.corpseKind(c.kind())))
				.withStyle(ChatFormatting.AQUA));
		if (AstralVisits.Data.get(p.server).enterCorpse(p.getUUID(), c.index())) {
			p.sendSystemMessage(Component.translatable(ModLang.MSG_CORPSE_FIRST, c.immortal()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		}
		realms.playSound(null, x + 0.5, y, z + 0.5, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 0.35f);
	}

	/** {@code p} out of corpse {@code c}'s land into space, over where they stood (its lid, its gate, a tear), told so. */
	static void leave(ServerPlayer p, AstralPlanets.Corpse c) {
		leave(p, c, ModLang.MSG_CORPSE_LEAVE);
	}

	/** {@link #leave}, told by line {@code key} (its realm's name its one argument: RealmSeat's exile puts one out by another). */
	static void leave(ServerPlayer p, AstralPlanets.Corpse c, String key) {
		ServerLevel space = p.server.getLevel(ModDimensions.ASTRAL_VOID);
		if (space == null) return;
		Vec3 at = CorpseLand.outOver(c, p.getX(), p.getZ(), PlanetDay.worldDay(p.server), LEAVE_MARGIN);
		AstralRealm.move(p, space, at, at.subtract(c.pos()).normalize());
		LAST_INSIDE.remove(p.getUUID());
		p.sendSystemMessage(Component.translatable(key, RealmSeat.shownName(p.server, c)).withStyle(ChatFormatting.LIGHT_PURPLE));
	}

	/**
	 * A Spatial Tear in a corpse realm (SpatialTrialHandler#tear): below Four Axis the shield holds space shut (false, told so); from Four
	 * Axis on, one tears out through it into space over the fragment (true). Not in a corpse realm: false, nothing done.
	 */
	public static boolean tearOut(ServerPlayer p) {
		if (!ModDimensions.isCorpseRealm(p.level().dimension())) return false;
		AstralPlanets.Corpse c = CorpseLand.at(p.getX(), p.getZ());
		if (c == null) return false;
		if (!passesTheLid(p)) {
			p.displayClientMessage(Component.translatable(ModLang.MSG_TEAR_SHIELD), true);
			return true;
		}
		ripple(p.serverLevel(), p.position().add(0, 1, 0));
		leave(p, c);
		return true;
	}

	// --- Each tick ---

	private static void tick(MinecraftServer server) {
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		if (realms == null) return;
		long worldDay = PlanetDay.worldDay(server);
		gateMoments(server, realms, worldDay);
		if (realms.players().isEmpty()) return;
		boolean open = gateOpen(worldDay);
		for (ServerPlayer p : new java.util.ArrayList<>(realms.players())) {
			if (!p.isAlive() || SoulProjection.isSoul(p)) continue;
			try {
				tickPlayer(p, realms, open, server.getTickCount());
			} catch (Exception e) {
				DefyingTheHeavens.LOGGER.error("Corpse realm rules failed for {}", p.getScoreboardName(), e);
			}
		}
	}

	/** One tick of the shield's rules for {@code p} on the realms' lands, the gates {@code open} or not. Package-private for the game tests. */
	static void tickPlayer(ServerPlayer p, ServerLevel realms, boolean open, int now) {
		AstralPlanets.Corpse c = CorpseLand.at(p.getX(), p.getZ());
		if (c == null || !CorpseLand.hasLand(c.index())) return;
		UUID id = p.getUUID();
		// Its thin qi (an essence hollow's richer), once a second; as its Seat has it (Part G, RealmSeat#qiAt: the best spot's, halved by the
		// strain; one forbidden to cultivate keeps it, their gains barred instead).
		if (now % 20 == 0) {
			double qi = (CorpseLand.hollowAt(c, p.getX(), p.getZ(), 1.0) != null ? HOLLOW_QI : QI)
					* (CorpseUnrest.of(p.server, c) >= CorpseUnrest.GROANING ? CorpseUnrest.GROANING_QI : 1);
			qi = RealmSeat.qiAt(p.server, c, p, qi);
			if (CultivationManager.get(p).setPlaceQi(qi)) CultivationManager.sync(p);
		}
		// The gate, open (by its dawn, or held open by its keeper; never sealed): up through its ring and out, whatever one's realm.
		int[] gate = CorpseLand.gate(c);
		if (RealmSeat.gateOpen(p.server, c, open) && p.getY() > gate[1] + 0.5) {
			double dx = p.getX() - (gate[0] + 0.5), dz = p.getZ() - (gate[2] + 0.5);
			if (dx * dx + dz * dz < CorpseLand.GATE_RADIUS * CorpseLand.GATE_RADIUS) {
				leave(p, c);
				return;
			}
		}
		// The lid: Four Axis and up rise through it; the rest are pressed back down, a ripple spreading from where they met it.
		if (p.getY() > CorpseLand.LID_Y) {
			if (passesTheLid(p)) {
				leave(p, c);
				return;
			}
			// Off a mount first (a teleport alone leaves the rider on it, and the mount carries them on through: round 1's technical review),
			// the fall from up here harmless.
			if (p.isPassenger()) {
				p.stopRiding();
				CultivationManager.get(p).setFallProtected(true);
			}
			p.connection.teleport(p.getX(), CorpseLand.LID_Y - LID_PRESS, p.getZ(), p.getYRot(), p.getXRot());
			p.setDeltaMovement(p.getDeltaMovement().x, LID_DOWN, p.getDeltaMovement().z);
			p.hurtMarked = true;
			ripple(realms, new Vec3(p.getX(), CorpseLand.LID_Y, p.getZ()));
			AstralRealm.tell(p, ModLang.MSG_CORPSE_LID, 80);
			return;
		}
		// The wall at the land's edge (spectators drift through it).
		double depth = CorpseLand.depth(c, p.getX(), p.getZ());
		if (depth < -CorpseLand.WALL && !p.isSpectator()) {
			Vec3 back = LAST_INSIDE.get(id);
			if (back == null || back.distanceToSqr(p.position()) > 64 * 64 || CorpseLand.at(back.x, back.z) != c) {
				double[] in = CorpseLand.inward(c, p.getX(), p.getZ(), 1);
				back = new Vec3(in[0], p.getY(), in[1]);
			}
			ripple(realms, new Vec3(p.getX(), p.getY() + 1, p.getZ()));
			if (p.isPassenger()) {
				p.stopRiding();
				CultivationManager.get(p).setFallProtected(true);
			}
			p.connection.teleport(back.x, back.y, back.z, p.getYRot(), p.getXRot());
			p.setDeltaMovement(Vec3.ZERO);
			p.hurtMarked = true;
			AstralRealm.tell(p, ModLang.MSG_CORPSE_WALL, 80);
			return;
		}
		if (depth > -1) LAST_INSIDE.put(id, p.position());
		// Fallen into the void under the cliffs, or off them into a bay bitten into them (its floor of bare bone a hundred blocks and more
		// down: CorpseLand#bayFloor; round 3's own check: there the fall was no longer caught): caught by the shield and set back on the
		// land, the landing harmless. One flying down into a bay is let be.
		boolean intoTheVoid = p.getY() < PlanetTerrain.MIN_Y - 6;
		boolean intoABay = depth < 0 && p.fallDistance > BAY_FALL && p.getY() < PlanetTerrain.MIN_Y + BAY_CATCH && !p.getAbilities().flying;
		if ((intoTheVoid || intoABay) && !p.isSpectator()) {
			double[] in = CorpseLand.inward(c, p.getX(), p.getZ(), 8);
			int x = Mth.floor(in[0]), z = Mth.floor(in[1]);
			realms.getChunk(x >> 4, z >> 4);
			int top = realms.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
			p.stopRiding();
			CultivationManager.get(p).setFallProtected(true);
			p.fallDistance = 0;
			p.connection.teleport(x + 0.5, Math.max(top, PlanetTerrain.SEA_LEVEL) + 2, z + 0.5, p.getYRot(), p.getXRot());
			p.setDeltaMovement(Vec3.ZERO);
			AstralRealm.tell(p, ModLang.MSG_CORPSE_CAUGHT, 40);
		}
	}

	/**
	 * A ripple of cold light spreading over a shield in space from {@code at}, along its face ({@code out}: away from the corpse's middle),
	 * to anyone within 512 blocks (the particles forced past vanilla's 32: the swift fly far between ticks).
	 */
	static void rippleInSpace(ServerLevel space, Vec3 at, Vec3 out) {
		if (out.lengthSqr() < 1e-6) return;
		Vec3 n = out.normalize();
		Vec3 u = Math.abs(n.y) < 0.9 ? n.cross(new Vec3(0, 1, 0)).normalize() : n.cross(new Vec3(1, 0, 0)).normalize(), v = n.cross(u);
		for (ServerPlayer near : space.players()) {
			if (near.distanceToSqr(at) > 512 * 512) continue;
			for (int i = 0; i < 40; i++) {
				double a = Math.PI * 2 * i / 40;
				Vec3 d = u.scale(Math.cos(a)).add(v.scale(Math.sin(a)));
				space.sendParticles(near, ParticleTypes.END_ROD, true, at.x + d.x * 2, at.y + d.y * 2, at.z + d.z * 2, 0, d.x, d.y, d.z, 1.2);
			}
		}
		space.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 0.4f);
	}

	/** A ripple of cold light spreading through the shield from {@code at}. */
	static void ripple(ServerLevel level, Vec3 at) {
		for (int i = 0; i < 24; i++) {
			double a = Math.PI * 2 * i / 24;
			level.sendParticles(ParticleTypes.END_ROD, at.x + Math.cos(a) * 0.6, at.y, at.z + Math.sin(a) * 0.6, 0, Math.cos(a), 0, Math.sin(a), 0.25);
		}
		level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7f, 0.5f);
	}

	/**
	 * The gate's moments, told to everyone inside each corpse's land: a minute before dawn, as it opens, as it closes (the world's day as it
	 * passes each, however it got there); and while it's open, its light rising through each ring someone is near.
	 */
	private static void gateMoments(MinecraftServer server, ServerLevel realms, long worldDay) {
		long t = Math.floorMod(worldDay, PlanetDay.DAY), last = lastHour;
		lastHour = t;
		if (last == Long.MIN_VALUE || realms.players().isEmpty()) return;
		long warn = PlanetDay.DAY - GATE_WARNING;
		String key = null;
		if (last < warn && t >= warn) key = ModLang.MSG_CORPSE_GATE_SOON;
		else if (t < last && t < GATE_OPEN) key = ModLang.MSG_CORPSE_GATE_OPEN; // the day turned over: dawn
		else if (last < GATE_OPEN && t >= GATE_OPEN) key = ModLang.MSG_CORPSE_GATE_CLOSED;
		java.util.Set<Integer> lit = new java.util.HashSet<>();
		for (ServerPlayer p : realms.players()) {
			AstralPlanets.Corpse c = CorpseLand.at(p.getX(), p.getZ());
			if (c == null || !CorpseLand.hasLand(c.index())) continue;
			// Its own rhythm (Part G, RealmSeat.Gate): the dawn's lines only for a gate kept to its dawn; a gate held open lit always, a sealed one never.
			RealmSeat.Gate rhythm = RealmSeat.seat(server, c).gate();
			if (key != null && rhythm == RealmSeat.Gate.DAWN) {
				p.sendSystemMessage(Component.translatable(key, RealmSeat.shownName(server, c)).withStyle(key == ModLang.MSG_CORPSE_GATE_CLOSED ? ChatFormatting.GRAY : ChatFormatting.AQUA));
				if (key == ModLang.MSG_CORPSE_GATE_OPEN) realms.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.AMBIENT, 1.0f, 0.6f);
			}
			boolean openNow = rhythm == RealmSeat.Gate.OPEN || rhythm == RealmSeat.Gate.DAWN && t < GATE_OPEN;
			if (openNow && t % 10 == 0 && lit.add(c.index())) {
				int[] gate = CorpseLand.gate(c);
				for (int i = 0; i < 16; i++) {
					double a = Math.PI * 2 * i / 16 + t * 0.05, r = CorpseLand.GATE_RADIUS * 0.7 * realms.random.nextDouble();
					realms.sendParticles(ParticleTypes.END_ROD, gate[0] + 0.5 + Math.cos(a) * r, gate[1] - 6, gate[2] + 0.5 + Math.sin(a) * r, 0, 0, 1, 0, 0.6);
				}
			}
		}
	}

	/** The land's top at (x, z) of the realms where it's made, for a landing on it. */
	static BlockPos top(ServerLevel realms, int x, int z) {
		return new BlockPos(x, realms.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
	}

	private CorpseRealms() {}
}
