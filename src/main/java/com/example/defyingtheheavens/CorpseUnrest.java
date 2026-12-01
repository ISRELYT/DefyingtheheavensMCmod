package com.example.defyingtheheavens;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A corpse realm's unrest (the Astral brief's Part F, §7.8, its pace as the brief has it: the user's answer, 2026-11-28): how near the
 * corpse is to stirring, 0 to 100, saved with each realm, beginning at its catalog's (10 to 60, by seed).
 * <ul>
 *   <li><b>Rising:</b> {@link #RISE_PER_DAY} a day while anyone is on its land (none while nobody's there); a fight of Four Axis or
 *   stronger on it adds 1 (at most once a minute). Under a keeper (Part G: RealmSeat#perDay) it falls 3 a day while its keeper is at
 *   home (an NPC keeper always is), and rises 1 while a player keeper is away and others are in.</li>
 *   <li><b>Falling:</b> each of its outbreaks' Vestiges put down lowers it 1 (an outbreak's two, 2); its own risen Vestige put down sets it
 *   to {@link #AFTER_RISEN}.</li>
 *   <li><b>25, restless:</b> now and then the ground shudders (a jolt, dust falling, a rumble, a crack of corpse-light), and the rot creeps
 *   out from its barrens over natural ground (grass and soil only, never what's built: {@link #ROT_PER_SECOND} columns a second at most,
 *   loaded ones near someone), and recedes as the unrest falls (the grass comes back).</li>
 *   <li><b>50, stirring:</b> by night, outbreaks: Vestiges crawl out of its rot (VoidVestige#outbreakOf, Nascent Soul Early to Heavenly
 *   Being Grand Perfection by how restless it is).</li>
 *   <li><b>75, groaning:</b> its corpse-light thickens over the sky (CorpseSky's veils, told to the clients), its qi thins further
 *   ({@link #GROANING_QI}), and the outbreaks come by day too.</li>
 *   <li><b>100, risen:</b> the corpse's own Vestige rises (VoidVestige#risenOf: of Entering Nirvana's might, a boss over the realm); put down,
 *   the unrest falls to {@link #AFTER_RISEN}. It never leaves its realm.</li>
 * </ul>
 * Each realm's unrest is told to every player (S2C {@link #UNREST}: Star Sight's words, the night's veils).
 */
public final class CorpseUnrest {
	public static final int MAX = 100, RESTLESS = 25, STIRRING = 50, GROANING = 75, RISEN = 100, AFTER_RISEN = 30;
	/** S2C: every corpse realm's unrest (a count, then index and unrest pairs). */
	public static final ResourceLocation UNREST = DefyingTheHeavens.id("corpse_unrest");
	/** How much it rises a day while anyone's on its land (the brief: 2). */
	public static final double RISE_PER_DAY = 2;
	/** A Four Axis fight adds this, at most every this many ticks a realm. */
	private static final int FIGHT_ADDS = 1, FIGHT_EVERY = 1200;
	/** The qi's share left at groaning (on top of a corpse realm's half: CorpseRealms#QI). */
	public static final double GROANING_QI = 0.6;
	/** The rot's changes a second, at most, a realm. */
	private static final int ROT_PER_SECOND = 12;
	/** How much farther the rot reaches at the full 100 (its pattern's threshold lowered by this from the barrens' own). */
	private static final double ROT_REACH = 0.12;
	/** A tremor about every this many seconds for one standing in a restless realm. */
	private static final int TREMOR_EVERY = 150;
	/** An outbreak about every this many seconds a stirring realm, while it has fewer than this many out. */
	private static final int OUTBREAK_EVERY = 50, OUTBREAKS_OUT = 4;

	/** Each realm's last Four Axis fight that counted (server ticks). */
	private static final Map<Integer, Integer> LAST_FIGHT = new HashMap<>();
	/** The rot's own changes kept at most, a realm (the creep stops there till some recede). */
	static final int ROT_KEPT = 120_000;

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(CorpseUnrest::tick);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> send(handler.getPlayer(), server));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> LAST_FIGHT.clear());
		// A fight of Four Axis or stronger on a corpse's land stirs it (never stops the blow).
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (entity.level() instanceof ServerLevel level && ModDimensions.isCorpseRealm(level.dimension())) fought(level, entity, source.getEntity());
			return true;
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof VoidVestige v && v.kind() != VoidVestige.VOID && entity.level() instanceof ServerLevel level) putDown(level, v);
		});
	}

	/** Corpse realm {@code c}'s unrest now (its catalog's if none saved yet). */
	public static int of(MinecraftServer server, AstralPlanets.Corpse c) {
		return (int) Math.floor(Data.get(server).unrest(c));
	}

	/**
	 * Corpse realm {@code c}'s unrest set to {@code value} (0 to {@link #MAX}), told to everyone. Below risen, its risen Vestige (if up and
	 * loaded) is let go and its record cleared, so it can rise again (round 1's technical review: the record outlived it).
	 */
	public static void set(MinecraftServer server, AstralPlanets.Corpse c, int value) {
		Data data = Data.get(server);
		data.set(c.index(), Mth.clamp(value, 0, MAX));
		if (value < RISEN && data.risen.remove(c.index()) != null) {
			ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
			if (realms != null) for (VoidVestige v : realms.getEntities(ModEntities.VOID_VESTIGE, v -> v.kind() == VoidVestige.RISEN && v.corpse() == c.index())) v.discard();
			data.setDirty();
		}
		sendAll(server);
	}

	/**
	 * Corpse realm {@code index}'s risen Vestige gone without being put down (discarded: on Peaceful, by a command): its record cleared, so
	 * it can rise again (VoidVestige#remove). Its unrest stays.
	 */
	static void risenGone(MinecraftServer server, int index, java.util.UUID uuid) {
		Data data = Data.get(server);
		// Only if it's the one on record (an older one let go as it comes back with its chunk leaves the record: #isTheRisen).
		if (uuid.equals(data.risen.get(index))) {
			data.risen.remove(index);
			data.setDirty();
		}
	}

	/**
	 * Whether {@code uuid} is corpse realm {@code index}'s risen Vestige on record. One that isn't (its record cleared while its chunk
	 * slept: #set under 100 lets go only one loaded; round 2's technical review) is let go when it next stirs (VoidVestige#tick).
	 */
	static boolean isTheRisen(MinecraftServer server, int index, java.util.UUID uuid) {
		return uuid.equals(Data.get(server).risen.get(index));
	}

	// --- Each tick ---

	private static void tick(MinecraftServer server) {
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets planets = AstralPlanets.get();
		if (realms == null || planets == null || server.getTickCount() % 20 != 0) return;
		// Who's on which corpse's land.
		Map<AstralPlanets.Corpse, List<ServerPlayer>> on = new HashMap<>();
		for (ServerPlayer p : realms.players()) {
			AstralPlanets.Corpse c = CorpseLand.at(p.getX(), p.getZ());
			if (c != null && p.isAlive()) on.computeIfAbsent(c, k -> new ArrayList<>()).add(p);
		}
		Data data = Data.get(server);
		boolean changed = false;
		for (Map.Entry<AstralPlanets.Corpse, List<ServerPlayer>> e : on.entrySet()) {
			AstralPlanets.Corpse c = e.getKey();
			List<ServerPlayer> here = e.getValue();
			int before = (int) Math.floor(data.unrest(c));
			data.add(c, RealmSeat.perDay(server, c, here) * 20 / PlanetDay.DAY);
			int now = (int) Math.floor(data.unrest(c));
			if (now != before) {
				changed = true;
				steps(c, here, before, now);
			}
			RandomSource random = realms.random;
			rot(realms, c, here.get(random.nextInt(here.size())), now, random);
			if (now >= RESTLESS) for (ServerPlayer p : here) if (random.nextInt(TREMOR_EVERY) == 0) tremor(realms, p, random);
			if (now >= STIRRING && random.nextInt(OUTBREAK_EVERY) == 0) outbreak(realms, c, here.get(random.nextInt(here.size())), now, random);
			if (now >= RISEN && !data.risen.containsKey(c.index())) rise(realms, data, c, here.get(random.nextInt(here.size())), random);
		}
		if (changed) sendAll(server);
	}

	/** The steps crossed on the way up from {@code before} to {@code now}, told to those on the land. */
	private static void steps(AstralPlanets.Corpse c, List<ServerPlayer> here, int before, int now) {
		String key = before < GROANING && now >= GROANING ? ModLang.MSG_CORPSE_STEP_GROANING
				: before < STIRRING && now >= STIRRING ? ModLang.MSG_CORPSE_STEP_STIRRING
				: before < RESTLESS && now >= RESTLESS ? ModLang.MSG_CORPSE_STEP_RESTLESS : null;
		if (key == null || here.isEmpty()) return;
		String name = RealmSeat.shownName(here.get(0).server, c);
		for (ServerPlayer p : here) p.sendSystemMessage(Component.translatable(key, name).withStyle(ChatFormatting.DARK_AQUA));
	}

	/**
	 * A tremor under {@code p}: a jolt, dust falling round them, a rumble, a crack of cold corpse-light along the ground. Package-private:
	 * RealmSeat's strain.
	 */
	static void tremor(ServerLevel level, ServerPlayer p, RandomSource random) {
		p.push((random.nextDouble() - 0.5) * 0.25, 0.12, (random.nextDouble() - 0.5) * 0.25);
		p.hurtMarked = true;
		level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.AMBIENT, 0.6f, 0.5f);
		// On the ground under them (one flying over it sees the crack below).
		crack(level, p.getX(), p.getY(), p.getZ(), random);
		p.displayClientMessage(Component.translatable(ModLang.MSG_CORPSE_TREMOR).withStyle(ChatFormatting.DARK_AQUA), true);
	}

	/** The corpse-light's cold teal, as a tremor's crack glows (CorpseDraw's TEAL). */
	private static final org.joml.Vector3f CRACK_TEAL = new org.joml.Vector3f(0.32f, 0.86f, 0.78f);

	/**
	 * A tremor's mark on the ground under (x, y, z): dust shaken down over it, and a zigzag crack of corpse-light across it, some 30 blocks
	 * long: a line of cold teal lying on the ground for a few seconds (teal dust, and motes in it that shine by night too), souls rising off
	 * it. Round 3's visual review: a few teal specks for a second, easy to miss. Package-private: a keeper's quake cracks the ground so too
	 * (KeeperPowers, G2d).
	 */
	static void crack(ServerLevel level, double px, double py, double pz, RandomSource random) {
		double ground = Math.min(py, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(px), Mth.floor(pz)));
		// Sent to everyone within CRACK_SEEN of it, however high (round 4's technical review, N26: unforced, only those within 32 of each
		// mote saw it, and one flying over it didn't).
		List<ServerPlayer> seeing = new ArrayList<>();
		for (ServerPlayer p : level.players()) if (p.distanceToSqr(px, ground, pz) < CRACK_SEEN * CRACK_SEEN) seeing.add(p);
		if (seeing.isEmpty()) return;
		send(level, seeing, new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.GRAVEL.defaultBlockState()), px, ground + 5, pz, 90, 7, 2, 7, 0);
		double a = random.nextDouble() * Math.PI * 2, wander = 0;
		net.minecraft.core.particles.DustParticleOptions glow = new net.minecraft.core.particles.DustParticleOptions(CRACK_TEAL, 2.2f);
		for (int i = -50; i <= 50; i++) {
			// The crack zigzags as it runs, its line wandering, on the ground where it lies (it follows the ground's rise and fall).
			wander = Mth.clamp(wander + (random.nextDouble() - 0.5) * 0.5, -2.5, 2.5);
			double along = i * 0.3, off = wander + Math.sin(i * 0.55) * 0.45;
			double x = px + Math.cos(a) * along - Math.sin(a) * off, z = pz + Math.sin(a) * along + Math.cos(a) * off;
			double y = Math.min(ground + 3, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z))) + 0.08;
			send(level, seeing, glow, x, y, z, 2, 0.06, 0.01, 0.06, 0);
			if ((i & 1) == 0) send(level, seeing, ParticleTypes.GLOW, x, y + 0.1, z, 1, 0.05, 0.02, 0.05, 0.005);
			if (i % 5 == 0) send(level, seeing, ParticleTypes.SCULK_SOUL, x, y + 0.1, z, 1, 0.1, 0.05, 0.1, 0.01);
		}
	}

	/** How far off a tremor's crack is seen (blocks). */
	private static final double CRACK_SEEN = 128;

	/** Particles sent to each of {@code to} however far within the view (the forced kind). */
	private static <T extends net.minecraft.core.particles.ParticleOptions> void send(ServerLevel level, List<ServerPlayer> to, T options, double x, double y,
			double z, int count, double dx, double dy, double dz, double speed) {
		for (ServerPlayer p : to) level.sendParticles(p, options, true, x, y, z, count, dx, dy, dz, speed);
	}

	// --- The rot ---

	/** How far the rot reaches at unrest {@code unrest}: the threshold over which its pattern (CorpseLand#rot) is rot. */
	static double rotThreshold(int unrest) {
		return CorpseLand.ROT_FROM - (unrest <= RESTLESS ? 0 : ROT_REACH * (unrest - RESTLESS) / (double) (MAX - RESTLESS));
	}

	/**
	 * Up to {@link #ROT_PER_SECOND} columns' changes near {@code near} (loaded, on the land). Where the rot now reaches it advances as a
	 * front, in patches ({@link #ROT_PATCH} across): from its barrens or its own ash beside it, and now and then a patch ahead of it; each
	 * natural grass or soil top turned to ash (mostly tuff's grey, coarse dirt in patches: nothing that falls), the plants on it gone (now and
	 * then a dead bush), the leaves over it stripped (natural ones only: never a placed one), each change kept ({@link Data#rotted},
	 * {@link #ROT_KEPT} at most). Where it no longer reaches, the rot's own ash (only a top it changed and still stands as it left it) back to
	 * grass, in patches; the stripped trees stay bare. Nothing else is ever turned back: a path or a sect's road of gravel or coarse dirt is
	 * no ash of the rot's (round 1's technical review). Round 3's visual review: changed a column at a time at random, in tuff and coarse dirt
	 * mixed block by block, under green trees, it read as confetti, not decay.
	 */
	private static void rot(ServerLevel level, AstralPlanets.Corpse c, ServerPlayer near, int unrest, RandomSource random) {
		rot(level, c, near, unrest, random, ROT_PER_SECOND);
	}

	/** A patch of the rot's creep: its radius (blocks). */
	private static final int ROT_PATCH = 2;
	/** Ahead of its front, one patch in this many of those tried starts on its own. */
	private static final int ROT_AHEAD = 6;

	/** As above over {@code columns} columns' changes (the capture tool's: the creep of minutes at once). */
	private static void rot(ServerLevel level, AstralPlanets.Corpse c, ServerPlayer near, int unrest, RandomSource random, int columns) {
		double threshold = rotThreshold(unrest);
		Data data = Data.get(level.getServer());
		it.unimi.dsi.fastutil.longs.LongSet rotted = data.rotted(c.index());
		int changes = 0;
		for (int tries = 0; tries < columns * 4 && changes < columns; tries++) {
			int x = Mth.floor(near.getX() + (random.nextDouble() - 0.5) * 160), z = Mth.floor(near.getZ() + (random.nextDouble() - 0.5) * 160);
			if (!level.getChunkSource().hasChunk(x >> 4, z >> 4) || CorpseLand.at(x, z) != c || CorpseLand.depth(c, x, z) < 4) continue;
			double rot = CorpseLand.rot(c, x, z);
			if (rot > threshold) {
				// From its front (its barrens or its ash beside this), or now and then a patch of its own ahead of it.
				if (!besideRot(level, c, rotted, x, z) && random.nextInt(ROT_AHEAD) != 0) continue;
				changes += rotPatch(level, c, data, rotted, x, z, threshold, random, columns - changes);
			} else if (rot < threshold - 0.01) {
				changes += recede(level, c, data, rotted, x, z, threshold, columns - changes);
			}
		}
	}

	/** Whether the rot's barrens or its own ash lies within a patch's reach of column (x, z): its front. */
	private static boolean besideRot(ServerLevel level, AstralPlanets.Corpse c, it.unimi.dsi.fastutil.longs.LongSet rotted, int x, int z) {
		for (int k = 0; k < 8; k++) {
			int nx = x + Math.round((float) Math.cos(k * Math.PI / 4) * (ROT_PATCH + 1)), nz = z + Math.round((float) Math.sin(k * Math.PI / 4) * (ROT_PATCH + 1));
			if (CorpseLand.rot(c, nx, nz) > CorpseLand.ROT_FROM) return true;
			if (!level.getChunkSource().hasChunk(nx >> 4, nz >> 4)) continue;
			if (rotted.contains(BlockPos.asLong(nx, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, nx, nz) - 1, nz))) return true;
		}
		return false;
	}

	/** The rot over a patch round (x, z), no more than {@code most} columns: its count. */
	private static int rotPatch(ServerLevel level, AstralPlanets.Corpse c, Data data, it.unimi.dsi.fastutil.longs.LongSet rotted, int x0, int z0, double threshold,
			RandomSource random, int most) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int changed = 0;
		for (int dz = -ROT_PATCH; dz <= ROT_PATCH && changed < most; dz++) {
			for (int dx = -ROT_PATCH; dx <= ROT_PATCH && changed < most; dx++) {
				if (dx * dx + dz * dz > ROT_PATCH * ROT_PATCH + 1) continue;
				int x = x0 + dx, z = z0 + dz;
				if (!level.getChunkSource().hasChunk(x >> 4, z >> 4) || CorpseLand.rot(c, x, z) <= threshold || CorpseLand.depth(c, x, z) < 4) continue;
				int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
				pos.set(x, top, z);
				// A trunk: its own crown over it stripped too (round 4's takes: a tuft of leaves left on each bare trunk), its ground not its;
				// plainly a wild tree (#wildTree, asked before its leaves go), it dies as the barrens' trees stand (#deadTree); anything else
				// with logs on top (a post, a wall, a cabin under a tree: round 5's technical review, B1) is never touched but for wild leaves.
				if (level.getBlockState(pos).is(net.minecraft.tags.BlockTags.LOGS)) {
					boolean wild = wildTree(level, x, top, z);
					if (stripLeaves(level, pos, x, top + 1, z) > 0 && wild) deadTree(level, c, pos, x, top, z);
					continue;
				}
				// Never a top with air under it: a roof or a ledge of sod someone laid (round 2's technical review).
				if (!natural(level.getBlockState(pos)) || rotted.size() >= ROT_KEPT || level.getBlockState(pos.below()).isAir()) continue;
				level.setBlock(pos, ash(c, x, z), 2);
				rotted.add(pos.asLong());
				data.setDirty();
				changed++;
				// The plants on it gone (now and then a dead bush): grass, ferns, flowers, snow; never a leaf someone set there (round 4's
				// technical review, S13: leaves are of vanilla's replaceable_by_trees, so a hedge's foot went too), nor a vine or glow lichen.
				BlockState over = level.getBlockState(pos.set(x, top + 1, z));
				boolean leaf = over.is(net.minecraft.tags.BlockTags.LEAVES);
				boolean plant = leaf ? isWild(over)
						: over.is(net.minecraft.tags.BlockTags.REPLACEABLE_BY_TREES) && !over.is(Blocks.VINE) && !over.is(Blocks.GLOW_LICHEN)
								|| over.is(net.minecraft.tags.BlockTags.FLOWERS) || over.is(Blocks.SNOW);
				if (plant) level.setBlock(pos, !leaf && random.nextInt(10) == 0 ? Blocks.DEAD_BUSH.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
				// The leaves over it stripped (a tree's own, never placed ones): its trees left bare.
				stripLeaves(level, pos, x, top + 2, z);
			}
		}
		return changed;
	}

	/** A tree's own leaves (never placed ones) in column (x, z) from {@code from} up {@link #LEAVES_OVER} over it, gone: how many. */
	private static int stripLeaves(ServerLevel level, BlockPos.MutableBlockPos pos, int x, int from, int z) {
		int gone = 0;
		for (int y = from; y < from + LEAVES_OVER; y++) {
			BlockState s = level.getBlockState(pos.set(x, y, z));
			if (s.is(net.minecraft.tags.BlockTags.LEAVES) && isWild(s)) {
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
				gone++;
			}
		}
		return gone;
	}

	/**
	 * Whether the logs topped at (x, top, z) are plainly a wild tree's trunk, so the rot may kill it (round 5's technical review, B1: a log
	 * has nothing that tells a grown one from a placed one, and a canopy hangs over what's built under it): the logs trees grow (vanilla's
	 * overworld_natural_logs, the Blue Spirit tree's; never stripped logs, wood or stems), every log down it the same block, upright; on its
	 * top nothing but its crown's leaf, air or snow (never a torch, a head, a pot, a candle, a carpet); its crown's wild leaf on its top or
	 * against its top log; under it soil trees grow on (never tuff or gravel: the rot never takes the ground under a trunk, so neither is its
	 * ash there; round 6's technical review, S17); beside every log of it nothing but air, leaves and vines, its neighbours' chunks loaded
	 * (N41). Anything else (a post, a palisade, a cabin's wall, a big tree's twinned trunk) is left be. A lone post of a tree's own logs, bare
	 * on soil with nothing on it, its top against a wild crown, is block for block a tree, and is taken for one.
	 * Package-private for the game tests.
	 */
	static boolean wildTree(net.minecraft.world.level.Level level, int x, int top, int z) {
		for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
			if (!level.getChunkSource().hasChunk((x + d.getStepX()) >> 4, (z + d.getStepZ()) >> 4)) return false;
		}
		BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(x, top, z);
		BlockState log = level.getBlockState(at);
		if (!(log.is(net.minecraft.tags.BlockTags.OVERWORLD_NATURAL_LOGS) || log.is(ModBlocks.BLUE_SPIRIT_LOG))
				|| !log.hasProperty(net.minecraft.world.level.block.RotatedPillarBlock.AXIS)
				|| log.getValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS) != net.minecraft.core.Direction.Axis.Y) return false;
		// Nothing set on its top: its crown's leaf, air or snow alone.
		BlockState onTop = level.getBlockState(at.set(x, top + 1, z));
		if (!onTop.isAir() && !wildLeaf(onTop) && !onTop.is(Blocks.SNOW)) return false;
		// Its crown on it: a wild leaf on its top or against its top log.
		boolean crowned = wildLeaf(onTop);
		for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
			if (crowned) break;
			crowned = wildLeaf(level.getBlockState(at.set(x + d.getStepX(), top, z + d.getStepZ())));
		}
		if (!crowned) return false;
		int y = top;
		for (; y > top - 32; y--) {
			BlockState s = level.getBlockState(at.set(x, y, z));
			if (!s.is(net.minecraft.tags.BlockTags.LOGS)) break;
			if (s != log) return false; // one kind, upright, all the way down
			for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
				// Beside it only what grows wild (air, leaves, vines, grass and flowers at its foot, snow): never a plank, a fence, a torch.
				BlockState beside = level.getBlockState(at.set(x + d.getStepX(), y, z + d.getStepZ()));
				if (!beside.isAir() && !beside.is(net.minecraft.tags.BlockTags.REPLACEABLE_BY_TREES) && !beside.is(net.minecraft.tags.BlockTags.FLOWERS)
						&& !beside.is(Blocks.SNOW)) return false;
			}
			at.set(x, y, z);
		}
		BlockState under = level.getBlockState(at.set(x, y, z));
		return natural(under) || under.is(Blocks.COARSE_DIRT);
	}

	private static boolean wildLeaf(BlockState s) {
		return s.is(net.minecraft.tags.BlockTags.LEAVES) && isWild(s);
	}

	/**
	 * A wild tree the rot has just stripped (#wildTree; its trunk's top log at (x, top, z)) dies as the barrens' own trees stand (round 4's
	 * visual review: a field of bare trunks like fence posts): by its place, felled to a stump of one or two logs (three in ten), its top
	 * broken off with a stub at the break (some as many), or left standing with a bare branch or two; its own wood, only into air or its
	 * own wild leaves.
	 */
	private static void deadTree(ServerLevel level, AstralPlanets.Corpse c, BlockPos.MutableBlockPos pos, int x, int top, int z) {
		BlockState log = level.getBlockState(pos.set(x, top, z));
		int bottom = top;
		while (bottom > top - 32 && level.getBlockState(pos.set(x, bottom - 1, z)).is(net.minecraft.tags.BlockTags.LOGS)) bottom--;
		int height = top - bottom + 1;
		double pick = CorpseNoise.hash(c.seed() ^ 0xDEADL, x, top, z), more = CorpseNoise.hash(c.seed() ^ 0xDEAEL, x, top, z);
		net.minecraft.core.Direction way = net.minecraft.core.Direction.from2DDataValue((int) (more * 4));
		if (pick < 0.3 && height > 2) {
			// Felled: a stump.
			for (int y = bottom + 1 + (int) (more * 2); y <= top; y++) level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
		} else if (pick < 0.62 && height > 3) {
			// Its top broken off, a stub leaning out at the break.
			int broken = top - 1 - (int) (more * 2);
			for (int y = broken + 1; y <= top; y++) level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
			branch(level, log, x + way.getStepX(), broken, z + way.getStepZ(), way, 1);
		} else if (height > 2) {
			// Standing, a bare branch or two from its upper half.
			branch(level, log, x + way.getStepX(), top - 1, z + way.getStepZ(), way, 1 + (int) (more * 2));
			net.minecraft.core.Direction other = way.getOpposite().getClockWise();
			if (pick > 0.8) branch(level, log, x + other.getStepX(), top - 2, z + other.getStepZ(), other, 1);
		}
	}

	/**
	 * A bare branch of {@code log}'s wood from (x, y, z) out {@code way}, {@code length} long: only into air or the tree's own wild leaves
	 * (round 5's technical review, N29: by air alone most of a crown still standing kept them off), only in a loaded chunk (N28), never into
	 * anyone standing there (N31).
	 */
	private static void branch(ServerLevel level, BlockState log, int x, int y, int z, net.minecraft.core.Direction way, int length) {
		BlockState piece = log.hasProperty(net.minecraft.world.level.block.RotatedPillarBlock.AXIS)
				? log.setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, way.getAxis()) : log;
		BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(x, y, z);
		for (int i = 0; i < length; i++) {
			if (!level.getChunkSource().hasChunk(at.getX() >> 4, at.getZ() >> 4)) return;
			BlockState here = level.getBlockState(at);
			if (!here.isAir() && !wildLeaf(here)) return;
			if (!level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(at)).isEmpty()) return;
			level.setBlock(at, piece, 2);
			at.move(way);
		}
	}

	/** Whether leaves {@code s} are a tree's own (not persistent: none a player set, which never decay). */
	private static boolean isWild(BlockState s) {
		return s.hasProperty(net.minecraft.world.level.block.LeavesBlock.PERSISTENT) && !s.getValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT);
	}

	/** How high over the ground the rot strips a tree's leaves (blocks). */
	private static final int LEAVES_OVER = 24;

	/**
	 * The rot's own ash in a patch round (x, z) where it no longer reaches back to grass (only as the rot left it), no more than {@code most}
	 * columns (round 4's technical review, N21: held to what's left of the second's budget): its count.
	 */
	private static int recede(ServerLevel level, AstralPlanets.Corpse c, Data data, it.unimi.dsi.fastutil.longs.LongSet rotted, int x0, int z0, double threshold,
			int most) {
		int changed = 0;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dz = -ROT_PATCH; dz <= ROT_PATCH && changed < most; dz++) {
			for (int dx = -ROT_PATCH; dx <= ROT_PATCH && changed < most; dx++) {
				int x = x0 + dx, z = z0 + dz;
				if (!level.getChunkSource().hasChunk(x >> 4, z >> 4) || CorpseLand.rot(c, x, z) >= threshold - 0.01) continue;
				pos.set(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
				if (!rotted.remove(pos.asLong())) continue;
				data.setDirty();
				changed++;
				BlockState ground = level.getBlockState(pos);
				if (ground.is(Blocks.TUFF) || ground.is(Blocks.COARSE_DIRT)) level.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
			}
		}
		return changed;
	}

	/** Natural grass and soil the rot may take (nothing built: no stone, no planks, no path). Package-private for the game tests. */
	static boolean natural(BlockState s) {
		return s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.PODZOL) || s.is(Blocks.MOSS_BLOCK) || s.is(Blocks.ROOTED_DIRT) || s.is(Blocks.MYCELIUM);
	}

	/**
	 * The rot's ash at column (x, z): ash-grey tuff, coarse dirt's rust in patches some blocks across (no gravel: laid over a hollow it
	 * fell). Round 3's visual review: the two mixed block by block, more rust than ash.
	 */
	private static BlockState ash(AstralPlanets.Corpse c, int x, int z) {
		return CorpseNoise.noise2(c.seed() ^ 0xA5L, x / 6.0, z / 6.0) < 0.7 ? Blocks.TUFF.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState();
	}

	// --- Outbreaks and the risen ---

	/**
	 * An outbreak near {@code near} (stirring: by night; groaning: by day too): one or two Vestiges crawled out of the rot 24 to 48 blocks
	 * off (its rot if any there, else its ground), of a rank by the unrest (Nascent Soul Early at 50 to Heavenly Being Grand Perfection by
	 * 100), while fewer than {@link #OUTBREAKS_OUT} of its own are out.
	 */
	private static void outbreak(ServerLevel level, AstralPlanets.Corpse c, ServerPlayer near, int unrest, RandomSource random) {
		if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
		if (unrest < GROANING && !PlanetDay.isNight(level, near.getX(), near.getZ())) return;
		if (near.isCreative() || near.isSpectator()) return;
		int out = level.getEntities(ModEntities.VOID_VESTIGE, v -> v.kind() == VoidVestige.OUTBREAK && v.corpse() == c.index()).size();
		if (out >= OUTBREAKS_OUT) return;
		double threshold = rotThreshold(unrest);
		BlockPos spot = null;
		for (int tries = 0; tries < 8; tries++) {
			double a = random.nextDouble() * Math.PI * 2, d = 24 + random.nextDouble() * 24;
			int x = Mth.floor(near.getX() + Math.cos(a) * d), z = Mth.floor(near.getZ() + Math.sin(a) * d);
			if (!level.getChunkSource().hasChunk(x >> 4, z >> 4) || CorpseLand.at(x, z) != c || CorpseLand.depth(c, x, z) < 24) continue;
			spot = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
			if (CorpseLand.rot(c, x, z) > threshold) break;
		}
		if (spot == null) return;
		outbreakAt(level, c, spot, unrest, random);
	}

	/** Two of the corpse's Vestiges crawled out of the ground at {@code spot}, of a rank by the unrest; told to those near. */
	private static void outbreakAt(ServerLevel level, AstralPlanets.Corpse c, BlockPos spot, int unrest, RandomSource random) {
		int rank = VoidVestige.MIN_RANK + (int) Math.round(Mth.clamp((unrest - STIRRING) / 50.0, 0, 1) * (VoidVestige.MAX_RANK - VoidVestige.MIN_RANK));
		// Two each (each put down lowers the unrest 1: an outbreak put down, 2, as the brief has it).
		for (int i = 0; i < 2; i++) {
			VoidVestige v = ModEntities.VOID_VESTIGE.create(level);
			if (v == null) return;
			v.outbreakOf(c, Mth.clamp(rank + random.nextInt(3) - 1, VoidVestige.MIN_RANK, VoidVestige.MAX_RANK));
			v.moveTo(spot.getX() + 0.5 + i * 3, spot.getY() + 3, spot.getZ() + 0.5, random.nextFloat() * 360, 0);
			level.addFreshEntity(v);
		}
		level.sendParticles(ParticleTypes.SCULK_SOUL, spot.getX() + 0.5, spot.getY() + 1, spot.getZ() + 0.5, 30, 2, 1, 2, 0.05);
		level.playSound(null, spot, SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 1.5f, 0.6f);
		for (ServerPlayer p : level.players()) {
			if (p.distanceToSqr(spot.getX(), spot.getY(), spot.getZ()) < 96 * 96) p.displayClientMessage(Component.translatable(ModLang.MSG_CORPSE_OUTBREAK).withStyle(ChatFormatting.DARK_PURPLE), true);
		}
	}

	/**
	 * For the capture tool (AstralCapture#planUnrest: the unrest seen on the land by day): the rot's creep at {@code unrest} over
	 * {@code columns} columns round {@code near} at once; a tremor's mark and rumble at {@code tremorAt} (null: none: the camera's subject
	 * floats over the ground, the mark set where the camera looks); an outbreak at {@code spot} (null: none), whatever their game mode and
	 * the hour.
	 */
	static void forCapture(ServerLevel level, AstralPlanets.Corpse c, ServerPlayer near, int unrest, int columns, Vec3 tremorAt, BlockPos spot) {
		RandomSource random = level.getRandom();
		if (columns > 0) rot(level, c, near, unrest, random, columns);
		if (tremorAt != null) {
			level.playSound(null, BlockPos.containing(tremorAt), SoundEvents.WARDEN_EMERGE, SoundSource.AMBIENT, 0.6f, 0.5f);
			crack(level, tremorAt.x, tremorAt.y, tremorAt.z, random);
		}
		if (spot != null) outbreakAt(level, c, spot, unrest, random);
	}

	/** The corpse's own Vestige rises, high over the land some way from {@code near}; told to everyone on its land. */
	private static void rise(ServerLevel level, Data data, AstralPlanets.Corpse c, ServerPlayer near, RandomSource random) {
		if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return; // no monster rises on Peaceful (it would be let go at once)
		double a = random.nextDouble() * Math.PI * 2;
		double[] at = CorpseLand.inward(c, near.getX() + Math.cos(a) * 64, near.getZ() + Math.sin(a) * 64, 48);
		int x = Mth.floor(at[0]), z = Mth.floor(at[1]);
		if (!level.getChunkSource().hasChunk(x >> 4, z >> 4)) return;
		VoidVestige v = ModEntities.VOID_VESTIGE.create(level);
		if (v == null) return;
		v.risenOf(c);
		v.moveTo(x + 0.5, Math.min(CorpseLand.LID_Y - 40, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + 30), z + 0.5, random.nextFloat() * 360, 0);
		level.addFreshEntity(v);
		data.risen.put(c.index(), v.getUUID());
		data.setDirty();
		for (ServerPlayer p : level.players()) {
			if (CorpseLand.at(p.getX(), p.getZ()) == c) {
				p.sendSystemMessage(Component.translatable(ModLang.MSG_CORPSE_RISEN, c.immortal()).withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
				level.playSound(null, p.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0f, 0.5f);
			}
		}
	}

	/** One of a corpse's Vestiges put down: an outbreak's lowers its unrest 1; its own risen, to {@link #AFTER_RISEN}. */
	private static void putDown(ServerLevel level, VoidVestige v) {
		AstralPlanets planets = AstralPlanets.get();
		AstralPlanets.Corpse c = planets == null ? null : planets.corpse(v.corpse());
		if (c == null) return;
		Data data = Data.get(level.getServer());
		if (v.kind() == VoidVestige.RISEN) {
			data.risen.remove(c.index());
			data.set(c.index(), AFTER_RISEN);
			for (ServerPlayer p : level.players()) {
				if (CorpseLand.at(p.getX(), p.getZ()) == c) p.sendSystemMessage(Component.translatable(ModLang.MSG_CORPSE_RISEN_DOWN, c.immortal()).withStyle(ChatFormatting.DARK_AQUA));
			}
		} else {
			data.set(c.index(), Math.max(0, data.unrest(c) - 1));
		}
		sendAll(level.getServer());
	}

	/** A blow on a corpse's land where the struck or the striker is of Four Axis or stronger: +1, at most once a minute a realm. */
	private static void fought(ServerLevel level, LivingEntity struck, Entity striker) {
		if (!(fourAxis(struck) || striker instanceof LivingEntity s && fourAxis(s))) return;
		AstralPlanets.Corpse c = CorpseLand.at(struck.getX(), struck.getZ());
		if (c == null) return;
		int now = level.getServer().getTickCount();
		Integer last = LAST_FIGHT.get(c.index());
		if (last != null && now - last < FIGHT_EVERY && now >= last) return;
		LAST_FIGHT.put(c.index(), now);
		Data data = Data.get(level.getServer());
		data.set(c.index(), Math.min(MAX, data.unrest(c) + FIGHT_ADDS));
		// Counted to a player who struck (Part G: an NPC keeper bars one who drives it up), never for a blow at the corpse's own Vestiges.
		boolean itsOwn = struck instanceof VoidVestige v && v.kind() != VoidVestige.VOID && v.corpse() == c.index();
		if (striker instanceof ServerPlayer p && !itsOwn && SacredMasters.hasSeat(c)) SacredMasters.droveUp(level.getServer(), c, p, FIGHT_ADDS);
		sendAll(level.getServer());
	}

	private static boolean fourAxis(LivingEntity e) {
		int least = PlayerCultivation.rank(Realm.FOUR_AXIS, Stage.EARLY);
		// By the true rank, any path's (the cap held inside doesn't make a Four Axis fight a lesser one).
		if (e instanceof ServerPlayer p) return !p.isCreative() && TwoPaths.travelRank(CultivationManager.get(p)) >= least;
		if (e instanceof CultivatorNpc npc) return npc.getRank() >= least;
		if (e instanceof VoidVestige v) return v.mightRank() >= least;
		return false;
	}

	// --- Told to the clients ---

	/** Every realm's unrest to {@code p}. */
	public static void send(ServerPlayer p, MinecraftServer server) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return;
		Data data = Data.get(server);
		FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeVarInt(planets.corpses().size());
		for (AstralPlanets.Corpse c : planets.corpses()) {
			buf.writeVarInt(c.index());
			buf.writeVarInt((int) Math.floor(data.unrest(c)));
		}
		ServerPlayNetworking.send(p, UNREST, buf);
	}

	/** Every realm's unrest to everyone. Package-private: RealmSeat's offerings. */
	static void sendAll(MinecraftServer server) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) send(p, server);
	}

	/**
	 * Every corpse realm's unrest (fractional, so its slow rise adds up), whose own Vestige is up, and the rot's own changes; and (Part G) each
	 * realm's Seat (RealmSeat), the keepers drawn in while away, the weakened, and the NPC keepers who handed their Seats on and left: the
	 * brief's one SavedData for the corpse realms and their Seats. Saved.
	 */
	public static final class Data extends SavedData {
		private static final String NAME = DefyingTheHeavens.MOD_ID + "_corpse_unrest";
		private final Map<Integer, Double> unrest = new HashMap<>();
		final Map<Integer, UUID> risen = new HashMap<>();
		/** By realm, the tops the rot turned to ash (BlockPos#asLong): only these ever recede. */
		private final Map<Integer, it.unimi.dsi.fastutil.longs.LongOpenHashSet> rotted = new HashMap<>();
		/** Each realm's Seat, made the first time it's asked about (RealmSeat#seat). */
		final Map<Integer, RealmSeat.Seat> seats = new HashMap<>();
		/** Keepers drawn into their corpse while away: whose realm (the qi and the weakness wait for them to join). */
		final Map<UUID, Integer> drawnAway = new HashMap<>();
		/** Each weakened keeper's weakness's end (game time). */
		final Map<UUID, Long> weakUntil = new HashMap<>();
		/** NPC keepers who handed their Seats on and left for the Great Void (G2 gives them their bodies and journeys). */
		final List<RealmSeat.Departed> departed = new ArrayList<>();

		/** Realm {@code index}'s rot's own changes. */
		it.unimi.dsi.fastutil.longs.LongSet rotted(int index) {
			return rotted.computeIfAbsent(index, i -> new it.unimi.dsi.fastutil.longs.LongOpenHashSet());
		}

		public static Data get(MinecraftServer server) {
			return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
		}

		/** {@code c}'s unrest (its catalog's till it has its own). */
		public double unrest(AstralPlanets.Corpse c) {
			return unrest.getOrDefault(c.index(), (double) c.unrest());
		}

		void add(AstralPlanets.Corpse c, double amount) {
			set(c.index(), Math.min(MAX, unrest(c) + amount));
		}

		void set(int index, double value) {
			unrest.put(index, Mth.clamp(value, 0, MAX));
			setDirty();
		}

		@Override
		public CompoundTag save(CompoundTag tag) {
			ListTag list = new ListTag();
			unrest.forEach((index, value) -> {
				CompoundTag entry = new CompoundTag();
				entry.putInt("Corpse", index);
				entry.putDouble("Unrest", value);
				if (risen.containsKey(index)) entry.putUUID("Risen", risen.get(index));
				list.add(entry);
			});
			risen.forEach((index, id) -> {
				if (unrest.containsKey(index)) return;
				CompoundTag entry = new CompoundTag();
				entry.putInt("Corpse", index);
				entry.putUUID("Risen", id);
				list.add(entry);
			});
			tag.put("Realms", list);
			ListTag rot = new ListTag();
			rotted.forEach((index, set) -> {
				if (set.isEmpty()) return;
				CompoundTag entry = new CompoundTag();
				entry.putInt("Corpse", index);
				entry.putLongArray("Tops", set.toLongArray());
				rot.add(entry);
			});
			tag.put("Rotted", rot);
			ListTag seatList = new ListTag();
			seats.forEach((index, seat) -> {
				CompoundTag entry = seat.save();
				entry.putInt("Corpse", index);
				seatList.add(entry);
			});
			tag.put("Seats", seatList);
			ListTag drawn = new ListTag();
			drawnAway.forEach((id, index) -> {
				CompoundTag entry = new CompoundTag();
				entry.putUUID("Id", id);
				entry.putInt("Corpse", index);
				drawn.add(entry);
			});
			tag.put("DrawnAway", drawn);
			ListTag weak = new ListTag();
			weakUntil.forEach((id, until) -> {
				CompoundTag entry = new CompoundTag();
				entry.putUUID("Id", id);
				entry.putLong("Until", until);
				weak.add(entry);
			});
			tag.put("Weak", weak);
			ListTag gone = new ListTag();
			for (RealmSeat.Departed d : departed) {
				CompoundTag entry = d.keeper().save();
				entry.putInt("Corpse", d.corpse());
				entry.putLong("At", d.at());
				gone.add(entry);
			}
			tag.put("Departed", gone);
			return tag;
		}

		public static Data load(CompoundTag tag) {
			Data data = new Data();
			for (Tag t : tag.getList("Realms", Tag.TAG_COMPOUND)) {
				CompoundTag entry = (CompoundTag) t;
				int index = entry.getInt("Corpse");
				if (entry.contains("Unrest")) data.unrest.put(index, entry.getDouble("Unrest"));
				if (entry.hasUUID("Risen")) data.risen.put(index, entry.getUUID("Risen"));
			}
			for (Tag t : tag.getList("Rotted", Tag.TAG_COMPOUND)) {
				CompoundTag entry = (CompoundTag) t;
				data.rotted.put(entry.getInt("Corpse"), new it.unimi.dsi.fastutil.longs.LongOpenHashSet(entry.getLongArray("Tops")));
			}
			for (Tag t : tag.getList("Seats", Tag.TAG_COMPOUND)) {
				CompoundTag entry = (CompoundTag) t;
				data.seats.put(entry.getInt("Corpse"), RealmSeat.Seat.load(entry));
			}
			for (Tag t : tag.getList("DrawnAway", Tag.TAG_COMPOUND)) {
				CompoundTag entry = (CompoundTag) t;
				if (entry.hasUUID("Id")) data.drawnAway.put(entry.getUUID("Id"), entry.getInt("Corpse"));
			}
			for (Tag t : tag.getList("Weak", Tag.TAG_COMPOUND)) {
				CompoundTag entry = (CompoundTag) t;
				if (entry.hasUUID("Id")) data.weakUntil.put(entry.getUUID("Id"), entry.getLong("Until"));
			}
			for (Tag t : tag.getList("Departed", Tag.TAG_COMPOUND)) {
				CompoundTag entry = (CompoundTag) t;
				if (entry.hasUUID("Id")) data.departed.add(new RealmSeat.Departed(entry.getInt("Corpse"), SacredMasters.Keeper.load(entry), entry.getLong("At")));
			}
			return data;
		}
	}

	private CorpseUnrest() {}
}
