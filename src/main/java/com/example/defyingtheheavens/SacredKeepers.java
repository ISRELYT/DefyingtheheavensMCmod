package com.example.defyingtheheavens;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The corpse realms' NPC keepers in their Master's Halls, and those who attend them (the Astral brief's Part G, §8.2; the vault's
 * plan-G-sacred-masters, stage G2c). The Seat's record (RealmSeat.Seat, SacredMasters.Keeper) is the truth; the body is a shell of it.
 * <ul>
 *   <li><b>The keeper:</b> while its hall ticks (a player near), its keeper sits on the Seat facing south: a cultivator with the record's
 *   own id (so its name, and never two), its rank, titled Sacred Master, settled at the Seat. Its wounds are kept on the record. On its own
 *   land ×{@link RealmSeat#HOME_MIGHT} ({@link #homeMight}).</li>
 *   <li><b>Its attendants:</b> {@link #ATTENDANTS} at their posts (two at the dais's foot, one by the open south side), Four Axis by the realm's
 *   seed, all at once the first time, then one an in-game day while short. Without an NPC keeper to serve, they leave after a day.</li>
 *   <li><b>The risen Vestige:</b> while the corpse's own risen Vestige is up and loaded, its keeper steps down to it (from anywhere in its
 *   realm: the Step of §8.4) and fights it, and remembers who stood with it ({@link #onRisenStruck}); then back to its Seat.</li>
 *   <li><b>Striking it:</b> its attendants answer; the striker is barred once the fight is over ({@link #FIGHT_ENDS} without a blow, or they
 *   fell), so that taking a Seat by force stays possible. Its death: RealmSeat#npcKeeperFell.</li>
 *   <li><b>Departing:</b> a keeper that handed its Seat on rises from its hall and leaves; its record goes on, a leg an in-game day, to the
 *   Shore of Nirvana's camp in the Great Void (NirvanaCamp: {@link #dueAtShore}).</li>
 * </ul>
 */
public final class SacredKeepers {
	public static final String KEEPER_TAG = "dth_sacred_master", ATTENDANT_TAG = "dth_hall_attendant", DEPARTING_TAG = "dth_keeper_departing";
	/** A keeper's look, synced for the client (CultivatorNpc#keeperLook): none, the Withered, the Two-Faced's two faces, any other keeper. */
	public static final int LOOK_NONE = 0, LOOK_WITHERED = 1, LOOK_GRACIOUS = 2, LOOK_DANGEROUS = 3, LOOK_KEEPER = 4;
	/** Attendants in a hall. */
	public static final int ATTENDANTS = 3;
	/** Regard won by standing with a keeper against its risen Vestige (once a fight). */
	public static final int HELPED_REGARD = 25;
	/** A fight with a keeper is over after this long (ticks) without a blow from the striker. */
	public static final long FIGHT_ENDS = 600;
	/** Farther than this from the risen one (blocks), the keeper steps to it. */
	static final double STEP_FROM = 40;
	/** A departed keeper's journey: its legs (the Astral Realm, the Jade Firmament's sky, the Void Breach, the Great Void, the Shore), each this long. */
	public static final long LEG_TICKS = PlanetDay.DAY;
	public static final String[] LEGS = {"the Astral Realm", "the Jade Firmament's sky", "the Void Breach", "the Great Void", "the Shore of Nirvana"};
	/** A departing body rises this far (blocks) before it's gone, this fast (blocks a tick). */
	static final double RISE = 40, RISE_SPEED = 0.3;

	/** Who struck which realm's keeper when: realm → player → last blow (game time). Not saved: a restart ends the fight. */
	private static final Map<Integer, Map<UUID, Long>> STRUCK = new HashMap<>();
	/** This fight against the risen one: realm → who has helped (once each). */
	private static final Map<Integer, Set<UUID>> HELPING = new HashMap<>();
	/** Realms whose keeper is down from its Seat for the risen one, and that keeper (its going told once, its return once). */
	private static final Map<Integer, CultivatorNpc> ON_DUTY = new HashMap<>();
	/** Keeper bodies already given their record's wounds this session (entity ids). */
	private static final Set<Integer> WOUNDED = new HashSet<>();
	/** Bodies rising out of their halls, and from where. */
	private static final Map<CultivatorNpc, Double> RISING = new HashMap<>();

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			try {
				rise(server);
				if (server.getTickCount() % 40 == 21) tick(server);
			} catch (Exception e) {
				DefyingTheHeavens.LOGGER.error("The Sacred Masters' halls failed", e);
			}
		});
		// A world closed: no fight, duty, rising body or wound carried into the next (Checkpoint G's technical review, B1).
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> clear());
		// Who stands with a keeper against its risen Vestige (watched, never stopped).
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (entity instanceof VoidVestige v && v.kind() == VoidVestige.RISEN && source.getEntity() instanceof ServerPlayer p) onRisenStruck(v, p);
			return true;
		});
	}

	/** A test's clean slate. */
	static void clear() {
		STRUCK.clear();
		HELPING.clear();
		ON_DUTY.clear();
		WOUNDED.clear();
		RISING.clear();
	}

	// --- Who they are ---

	public static boolean isKeeper(CultivatorNpc npc) {
		return npc.getTags().contains(KEEPER_TAG);
	}

	public static boolean isAttendant(CultivatorNpc npc) {
		return npc.getTags().contains(ATTENDANT_TAG);
	}

	/** One of a Master's Hall's own (its keeper, an attendant): they keep to the hall, never wander. */
	public static boolean ofHall(CultivatorNpc npc) {
		return isKeeper(npc) || isAttendant(npc);
	}

	/** The corpse realm whose hall {@code npc} belongs to (by where it's settled), or null. */
	static AstralPlanets.Corpse hallOf(CultivatorNpc npc) {
		BlockPos at = npc.settledAt();
		return at == null || !ofHall(npc) ? null : CorpseLand.at(at.getX(), at.getZ());
	}

	/** Its might's multiple: ×{@link RealmSeat#HOME_MIGHT} for a realm's own NPC keeper on that realm's land, else 1. */
	public static double homeMight(CultivatorNpc npc) {
		if (!(npc.level() instanceof ServerLevel level) || !ModDimensions.isCorpseRealm(level.dimension()) || !isKeeper(npc)) return 1;
		AstralPlanets.Corpse c = CorpseLand.at(npc.getX(), npc.getZ());
		if (c == null) return 1;
		RealmSeat.Seat s = CorpseUnrest.Data.get(level.getServer()).seats.get(c.index());
		return s != null && s.npc() != null && s.npc().id().equals(npc.getUUID()) ? RealmSeat.HOME_MIGHT : 1;
	}

	/** Keeper {@code k}'s look at world day time {@code worldDay}. */
	public static int lookOf(SacredMasters.Keeper k, long worldDay) {
		return switch (k.archetype()) {
			case WITHERED -> LOOK_WITHERED;
			case TWO_FACED -> SacredMasters.dangerous(k, worldDay) ? LOOK_DANGEROUS : LOOK_GRACIOUS;
			default -> LOOK_KEEPER;
		};
	}

	/** Where a hall round {@code hall} posts its attendants: either side at the dais's foot, and by its open south side. */
	static List<BlockPos> posts(BlockPos hall) {
		return List.of(hall.offset(-2, 0, -1), hall.offset(2, 0, -1), hall.offset(3, 0, 6));
	}

	/** The rank of the attendant at post {@code i} of realm {@code c}: Four Axis, Early to Late by its seed. */
	static int attendantRank(AstralPlanets.Corpse c, int i) {
		long bits = c.seed() ^ 0xA77E4DL * (i + 1);
		return PlayerCultivation.rank(Realm.FOUR_AXIS, Stage.byIndex((int) Math.floorMod(bits, 3)));
	}

	// --- Every two seconds ---

	static void tick(MinecraftServer server) {
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets planets = AstralPlanets.get();
		if (realms == null || planets == null) return;
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		long now = server.overworld().getGameTime();
		// The halls' people loaded now, by realm; and each realm's risen Vestige, if up and loaded.
		Map<Integer, List<CultivatorNpc>> people = new HashMap<>();
		for (CultivatorNpc npc : CultivatorNpc.loaded(realms)) {
			if (!npc.isAlive() || npc.getTags().contains(DEPARTING_TAG)) continue;
			AstralPlanets.Corpse c = hallOf(npc);
			if (c != null) people.computeIfAbsent(c.index(), k -> new ArrayList<>()).add(npc);
		}
		Map<Integer, VoidVestige> risen = new HashMap<>();
		for (VoidVestige v : realms.getEntities(EntityTypeTest.forClass(VoidVestige.class), v -> v.isAlive() && v.kind() == VoidVestige.RISEN)) {
			risen.put(v.corpse(), v);
		}
		for (Map.Entry<Integer, RealmSeat.Seat> e : data.seats.entrySet()) {
			RealmSeat.Seat s = e.getValue();
			AstralPlanets.Corpse c = planets.corpse(e.getKey());
			if (s.hall == null || c == null) continue;
			keep(realms, c, s, people.getOrDefault(c.index(), List.of()), risen.get(c.index()), now);
		}
	}

	/** Realm {@code c}'s hall looked over: its keeper and attendants, the risen one, those who struck its keeper. */
	static void keep(ServerLevel realms, AstralPlanets.Corpse c, RealmSeat.Seat s, List<CultivatorNpc> here, VoidVestige risen, long now) {
		MinecraftServer server = realms.getServer();
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		BlockPos seat = s.seatBlock != null ? s.seatBlock : MasterHall.seatAt(s.hall);
		boolean ticking = realms.isPositionEntityTicking(seat);
		SacredMasters.Keeper record = s.npc();
		CultivatorNpc keeper = null;
		List<CultivatorNpc> attendants = new ArrayList<>();
		for (CultivatorNpc npc : here) {
			if (isAttendant(npc)) attendants.add(npc);
			else if (record != null && npc.getUUID().equals(record.id())) keeper = npc;
			else depart(realms, c, npc); // a keeper no longer keeping (handed on, replaced): it leaves
		}
		if (record != null) {
			s.unservedSince = 0;
			if (keeper == null && (ticking || risen != null)) keeper = arrive(realms, c, s, seat, risen);
			if (keeper != null) {
				keeper.setKeeperLook(lookOf(record, PlanetDay.worldDay(server)));
				keeper.refreshStrength();
				if (WOUNDED.add(keeper.getId())) keeper.setHealth(Math.max(1, keeper.getMaxHealth() * s.keeperHealth));
				// (The Withered's wounds are in its look only: held at half its health, it fled and begged as the wounded do, off its Seat. The G2c capture.)
				if (risen != null) duty(realms, c, s, keeper, risen);
				else {
					offDuty(realms, c, s, keeper);
					if (!toSeat(keeper, seat, ticking)) keeper = null; // a shell away from its unloaded hall: gone till the hall ticks
				}
				if (keeper != null) {
					float share = keeper.getHealth() / keeper.getMaxHealth();
					if (Math.abs(share - s.keeperHealth) > 0.01f) {
						s.keeperHealth = share;
						data.setDirty();
					}
					// The Two-Faced's dangerous mind turns on anyone near with a kill or unrest against them (the plan's G2c; built after
					// Checkpoint G's technical review found it missing).
					if (keeper.getTarget() == null && SacredMasters.dangerous(record, PlanetDay.worldDay(server))) {
						ServerPlayer nearest = null;
						for (ServerPlayer q : realms.players()) {
							if (q.isCreative() || q.isSpectator() || !q.isAlive() || q.distanceToSqr(keeper) > 24 * 24) continue;
							if (s.killed.getOrDefault(q.getUUID(), 0) <= 0 && s.drove.getOrDefault(q.getUUID(), 0.0) <= 0) continue;
							if (nearest == null || q.distanceToSqr(keeper) < nearest.distanceToSqr(keeper)) nearest = q;
						}
						if (nearest != null) keeper.setTarget(nearest);
					}
					// In a fight at home it fights with the realm itself (KeeperPowers, G2d).
					net.minecraft.world.entity.LivingEntity foe = keeper.getTarget();
					if (foe != null && foe.isAlive()) KeeperPowers.npcUse(realms, c, s, keeper, foe);
					else KeeperPowers.fightOver(keeper);
				}
			}
			// The Lightless: one night in seven by its realm's seed, at dusk, with anyone on its land, it forbids the light and says so (G2d).
			if (record.archetype() == SacredMasters.Archetype.LIGHTLESS && !s.lightless && now >= s.lightlessNext
					&& Math.floorMod(PlanetDay.worldDay(server) / PlanetDay.DAY + c.seed(), KeeperPowers.LIGHTLESS_DAYS) == 0
					&& PlanetDay.isNight(realms, seat.getX() + 0.5, seat.getZ() + 0.5) && anyoneOn(server, c)) {
				Component who = Component.literal(record.name());
				KeeperPowers.lightless(server, c, s, who);
				KeeperPowers.broadcastOver(server, c, who, Component.translatable(ModLang.MSG_POWER_LIGHTLESS_WORDS).getString());
			}
			if (ticking) attendants(realms, c, s, attendants, now);
		} else if (!attendants.isEmpty()) {
			// No NPC keeper to serve (it fell, or handed its Seat on): its attendants leave after a day.
			if (s.unservedSince == 0) {
				s.unservedSince = now;
				data.setDirty();
			} else if (now - s.unservedSince >= PlanetDay.DAY) {
				attendants.forEach(SacredKeepers::dismiss);
				s.unservedSince = 0;
				s.attendantCame = 0;
				data.setDirty();
			}
		}
		strikers(server, c, s, keeper, now);
	}

	/** Realm {@code c}'s keeper put in the world: on its Seat, or ({@code risen} up and its hall not ticking) beside the risen one. */
	static CultivatorNpc arrive(ServerLevel realms, AstralPlanets.Corpse c, RealmSeat.Seat s, BlockPos seat, VoidVestige risen) {
		SacredMasters.Keeper record = s.npc();
		CultivatorNpc npc = CultivatorNpc.createFor(realms);
		if (npc == null || record == null) return null;
		npc.setUUID(record.id());
		Vec3 sitAt = sitAt(seat);
		npc.moveTo(sitAt.x, sitAt.y, sitAt.z, 0, 0);
		if (risen != null && !realms.isPositionEntityTicking(seat)) {
			Vec3 at = stepBeside(realms, risen, seat);
			npc.moveTo(at.x, at.y, at.z, 0, 0);
		}
		npc.addTag(KEEPER_TAG); // first: of its hall as it's made a rogue (CultivatorNpc#decideRogueCourse: no ascent, no seclusion)
		npc.becomeRogue(record.rank(), 0, realms.getRandom());
		npc.setRace(Bloodline.HUMAN, 0);
		npc.setRank(record.rank(), true); // the Seat's own, whatever room the realms have for their strong (HighRealms)
		npc.setTitle(NpcTitle.SACRED_MASTER);
		npc.setSettledAt(seat);
		npc.refreshStrength();
		npc.setHealth(Math.max(1, npc.getMaxHealth() * s.keeperHealth));
		if (!realms.addFreshEntity(npc)) return null; // its body is in the world already (unloaded, or not yet gone)
		WOUNDED.add(npc.getId());
		return npc;
	}

	/**
	 * Where a keeper sits on its Seat (facing south): on its cushion (7/16 up), toward its front, so its body clears the Seat's back (the
	 * first capture, 2026-11-30: sat in the middle, its box met the back and the game pushed it up onto the Seat's top).
	 */
	static Vec3 sitAt(BlockPos seat) {
		return new Vec3(seat.getX() + 0.5, seat.getY() + 7 / 16.0, seat.getZ() + 0.66);
	}

	/** Where a keeper steps to beside the risen one: on the ground some blocks short of it, on the hall's side. */
	static Vec3 stepBeside(ServerLevel realms, VoidVestige risen, BlockPos from) {
		Vec3 way = new Vec3(from.getX() + 0.5 - risen.getX(), 0, from.getZ() + 0.5 - risen.getZ());
		way = way.lengthSqr() < 1 ? new Vec3(1, 0, 0) : way.normalize();
		double x = risen.getX() + way.x * 12, z = risen.getZ() + way.z * 12;
		int y = realms.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
		return new Vec3(x, Math.max(y, risen.getY()), z);
	}

	/** Its keeper down from the Seat for the risen one: stepped to it if far, set on it. Told to the realm once. */
	static void duty(ServerLevel realms, AstralPlanets.Corpse c, RealmSeat.Seat s, CultivatorNpc keeper, VoidVestige risen) {
		if (ON_DUTY.put(c.index(), keeper) == null) {
			tellLand(realms.getServer(), c, Component.translatable(ModLang.MSG_KEEPER_STEPS, TalkSystem.nameOf(keeper)).withStyle(ChatFormatting.GOLD));
		}
		keeper.setMeditating(false);
		if (keeper.distanceTo(risen) > STEP_FROM) step(realms, keeper, stepBeside(realms, risen, keeper.blockPosition()));
		if (keeper.getTarget() != risen) {
			keeper.setTarget(risen);
			keeper.setLastHurtByMob(risen);
		}
	}

	/** The risen one gone: its helpers' fight over, its return told once. */
	static void offDuty(ServerLevel realms, AstralPlanets.Corpse c, RealmSeat.Seat s, CultivatorNpc keeper) {
		HELPING.remove(c.index());
		if (keeper.getTarget() instanceof VoidVestige) keeper.setTarget(null);
		if (ON_DUTY.remove(c.index()) != null) {
			tellLand(realms.getServer(), c, Component.translatable(ModLang.MSG_KEEPER_RETURNS, TalkSystem.nameOf(keeper),
					RealmSeat.shownName(realms.getServer(), c)).withStyle(ChatFormatting.GOLD));
		}
	}

	/** {@code npc} steps to {@code at}: gone from where it stood in a flash, there in another (the keeper's Step, §8.4). */
	static void step(ServerLevel level, CultivatorNpc npc, Vec3 at) {
		level.sendParticles(ParticleTypes.END_ROD, npc.getX(), npc.getY() + 1, npc.getZ(), 30, 0.3, 0.8, 0.3, 0.05);
		npc.getNavigation().stop();
		npc.moveTo(at.x, at.y, at.z, npc.getYRot(), 0);
		level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 1, at.z, 30, 0.3, 0.8, 0.3, 0.05);
		level.playSound(null, BlockPos.containing(at), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.0f, 0.5f);
	}

	/**
	 * Its keeper back on its Seat when it isn't busy (fighting, talking): sat cross-legged facing south, stepped back from afar while its hall
	 * ticks. Away from its hall with the hall not ticking, its body is let go (its record keeps it): false.
	 */
	static boolean toSeat(CultivatorNpc keeper, BlockPos seat, boolean ticking) {
		Vec3 sitAt = sitAt(seat);
		double off = keeper.position().distanceToSqr(sitAt);
		if (!ticking) {
			if (off > 64 * 64) {
				keeper.discard();
				return false;
			}
			return true;
		}
		if (keeper.getTarget() != null && keeper.getTarget().isAlive() || keeper.isInCombat() || keeper.talkPartner() != null) return true;
		if (off > 0.04) {
			// (Stepped back in a flash only from afar: from near it walked a little off the Seat, and the flash every two seconds was noise.)
			if (off > 16 * 16 && keeper.level() instanceof ServerLevel level) step(level, keeper, sitAt);
			keeper.getNavigation().stop();
			keeper.moveTo(sitAt.x, sitAt.y, sitAt.z, 0, 0);
		}
		keeper.setMeditating(true);
		keeper.setYRot(0);
		keeper.setYHeadRot(0);
		keeper.yBodyRot = 0;
		return true;
	}

	/** Its attendants kept to their posts; the hall peopled the first time all at once, then one an in-game day while short. */
	static void attendants(ServerLevel realms, AstralPlanets.Corpse c, RealmSeat.Seat s, List<CultivatorNpc> attendants, long now) {
		List<BlockPos> posts = posts(s.hall);
		Set<BlockPos> manned = new HashSet<>();
		for (CultivatorNpc npc : attendants) {
			manned.add(npc.settledAt());
			toPost(npc, npc.settledAt());
		}
		boolean first = s.attendantCame == 0;
		if (!first && now - s.attendantCame < PlanetDay.DAY) return;
		for (int i = 0; i < posts.size(); i++) {
			if (manned.contains(posts.get(i)) || !realms.isPositionEntityTicking(posts.get(i))) continue;
			arriveAttendant(realms, c, posts.get(i), attendantRank(c, i));
			s.attendantCame = now;
			CorpseUnrest.Data.get(realms.getServer()).setDirty();
			if (!first) break;
		}
	}

	/** An attendant for {@code post}: of the realm's people, at {@code rank}, of neither path's extreme, looking south. */
	static CultivatorNpc arriveAttendant(ServerLevel realms, AstralPlanets.Corpse c, BlockPos post, int rank) {
		CultivatorNpc npc = CultivatorNpc.createFor(realms);
		if (npc == null) return null;
		RandomSource random = realms.getRandom();
		npc.moveTo(post.getX() + 0.5, post.getY(), post.getZ() + 0.5, 0, 0);
		npc.addTag(ATTENDANT_TAG); // first: of its hall as it's made a rogue (no ascent from here: CultivatorNpc#decideRogueCourse)
		npc.becomeRogue(rank, random.nextInt(41) - 20, random);
		npc.setRank(rank, true);
		npc.setTitle(NpcTitle.HALL_ATTENDANT);
		npc.setSettledAt(post);
		npc.setHealth(npc.getMaxHealth());
		realms.addFreshEntity(npc);
		return npc;
	}

	/** Back to its post when not busy: walked from near, set back from afar; standing there facing south. */
	static void toPost(CultivatorNpc npc, BlockPos post) {
		if (post == null || npc.getTarget() != null && npc.getTarget().isAlive() || npc.isInCombat() || npc.talkPartner() != null) return;
		Vec3 at = Vec3.atBottomCenterOf(post);
		double off = npc.position().distanceToSqr(at);
		if (off > 24 * 24) {
			npc.getNavigation().stop();
			npc.moveTo(at.x, at.y, at.z, 0, 0);
		} else if (off > 4) {
			npc.setMeditating(false);
			if (npc.getNavigation().isDone()) npc.getNavigation().moveTo(at.x, at.y, at.z, 0.7);
		} else if (npc.getNavigation().isDone()) {
			npc.setYRot(0);
			npc.setYHeadRot(0);
			npc.yBodyRot = 0;
		}
	}

	/** An attendant with no keeper left to serve: one of the realm's rogues now, free to go its way. */
	static void dismiss(CultivatorNpc npc) {
		npc.removeTag(ATTENDANT_TAG);
		npc.setTitle(NpcTitle.ROGUE);
		npc.setSettledAt(null);
	}

	// --- Striking it, its death ---

	/** {@code npc} struck by {@code player}: a keeper's striker noted (barred when the fight is over) and its attendants set on them. */
	static void onStruck(ServerLevel level, CultivatorNpc npc, ServerPlayer player) {
		if (!isKeeper(npc)) return;
		AstralPlanets.Corpse c = hallOf(npc);
		RealmSeat.Seat s = c == null ? null : CorpseUnrest.Data.get(level.getServer()).seats.get(c.index());
		if (s == null || s.npc() == null || !s.npc().id().equals(npc.getUUID())) return;
		STRUCK.computeIfAbsent(c.index(), k -> new HashMap<>()).put(player.getUUID(), level.getServer().overworld().getGameTime());
		for (CultivatorNpc other : CultivatorNpc.loaded(level)) {
			if (other.isAlive() && isAttendant(other) && hallOf(other) == c && other.distanceToSqr(npc) < 64 * 64) {
				other.setLastHurtByMob(player);
				if (other.getTarget() == null) other.setTarget(player);
			}
		}
	}

	/** Who struck realm {@code c}'s keeper: barred once their fight is over (no blow for {@link #FIGHT_ENDS}, or they fell), the keeper alive. */
	static void strikers(MinecraftServer server, AstralPlanets.Corpse c, RealmSeat.Seat s, CultivatorNpc keeper, long now) {
		Map<UUID, Long> struck = STRUCK.get(c.index());
		if (struck == null) return;
		for (Iterator<Map.Entry<UUID, Long>> it = struck.entrySet().iterator(); it.hasNext(); ) {
			Map.Entry<UUID, Long> e = it.next();
			ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
			boolean fell = p != null && !p.isAlive(); // (logged out mid-fight: fled, barred when the time's up)
			if (!fell && now - e.getValue() < FIGHT_ENDS) continue;
			it.remove();
			if (s.npc() != null) SacredMasters.barForStriking(server, c, s, e.getKey());
		}
		if (struck.isEmpty()) STRUCK.remove(c.index());
	}

	/** Whether {@code who} is in a fight with realm {@code c}'s keeper now (a test's look). */
	static boolean fighting(AstralPlanets.Corpse c, UUID who) {
		Map<UUID, Long> struck = STRUCK.get(c.index());
		return struck != null && struck.containsKey(who);
	}

	/** {@code npc} died: a realm's own keeper fallen leaves the realm unkept (RealmSeat#npcKeeperFell); the fight with it is over. */
	static void onDeath(ServerLevel level, CultivatorNpc npc) {
		if (!isKeeper(npc)) return;
		AstralPlanets.Corpse c = hallOf(npc);
		if (c == null) return;
		RealmSeat.Seat s = CorpseUnrest.Data.get(level.getServer()).seats.get(c.index());
		if (s == null || s.npc() == null || !s.npc().id().equals(npc.getUUID())) return;
		STRUCK.remove(c.index());
		HELPING.remove(c.index());
		ON_DUTY.remove(c.index());
		RealmSeat.npcKeeperFell(level.getServer(), c);
	}

	// --- The risen one ---

	/** {@code p} struck realm {@code v}'s risen Vestige: if its keeper is fighting it, it remembers them (once a fight). */
	static void onRisenStruck(VoidVestige v, ServerPlayer p) {
		if (!(v.level() instanceof ServerLevel level) || v.kind() != VoidVestige.RISEN || p.isCreative()) return;
		RealmSeat.Seat s = CorpseUnrest.Data.get(level.getServer()).seats.get(v.corpse());
		CultivatorNpc keeper = ON_DUTY.get(v.corpse());
		if (s == null || s.npc() == null || keeper == null || !keeper.isAlive() || !keeper.getUUID().equals(s.npc().id()) || keeper.getTarget() != v) return;
		if (!HELPING.computeIfAbsent(v.corpse(), k -> new HashSet<>()).add(p.getUUID())) return;
		s.helped.add(p.getUUID());
		CorpseUnrest.Data.get(level.getServer()).setDirty();
		keeper.changeRegard(p, HELPED_REGARD);
		p.displayClientMessage(Component.translatable(ModLang.MSG_KEEPER_HELPED, TalkSystem.nameOf(keeper)).withStyle(ChatFormatting.GOLD), true);
	}

	// --- Departing ---

	/** A keeper's body that no longer keeps its realm: it rises out of its hall and is gone (its record's journey: {@link #dueAtShore}). */
	static void depart(ServerLevel realms, AstralPlanets.Corpse c, CultivatorNpc npc) {
		if (RISING.containsKey(npc)) return;
		npc.addTag(DEPARTING_TAG);
		npc.removeTag(KEEPER_TAG);
		npc.setTarget(null);
		npc.setMeditating(false);
		npc.getNavigation().stop();
		npc.setNoGravity(true);
		npc.setNoAi(true);
		npc.setInvulnerable(true);
		RISING.put(npc, npc.getY());
		boolean departed = false;
		for (RealmSeat.Departed d : CorpseUnrest.Data.get(realms.getServer()).departed) departed |= d.keeper().id().equals(npc.getUUID());
		if (departed) {
			tellLand(realms.getServer(), c, Component.translatable(ModLang.MSG_KEEPER_DEPARTS, TalkSystem.nameOf(npc),
					RealmSeat.shownName(realms.getServer(), c)).withStyle(ChatFormatting.GOLD));
		}
	}

	/** Each tick: the departing rise, a trail of light under them, and are gone at the top of their rise. */
	static void rise(MinecraftServer server) {
		if (RISING.isEmpty()) return;
		for (Iterator<Map.Entry<CultivatorNpc, Double>> it = RISING.entrySet().iterator(); it.hasNext(); ) {
			Map.Entry<CultivatorNpc, Double> e = it.next();
			CultivatorNpc npc = e.getKey();
			if (npc.isRemoved() || !(npc.level() instanceof ServerLevel level)) {
				it.remove();
				continue;
			}
			npc.setPos(npc.getX(), npc.getY() + RISE_SPEED, npc.getZ());
			if (npc.tickCount % 4 == 0) level.sendParticles(ParticleTypes.END_ROD, npc.getX(), npc.getY(), npc.getZ(), 3, 0.2, 0.1, 0.2, 0.01);
			if (npc.getY() - e.getValue() >= RISE) {
				level.sendParticles(ParticleTypes.FLASH, npc.getX(), npc.getY() + 1, npc.getZ(), 1, 0, 0, 0, 0);
				npc.discard();
				it.remove();
			}
		}
	}

	/** Which leg of its journey departed keeper {@code d} is on at game time {@code now} (0 to {@link #LEGS}.length; past the last, arrived). */
	public static int leg(RealmSeat.Departed d, long now) {
		return (int) Math.max(0, (now - d.at()) / LEG_TICKS);
	}

	/** The departed keeper whose journey has brought it to the Shore of Nirvana, or null (NirvanaCamp's next newcomer). */
	public static RealmSeat.Departed dueAtShore(MinecraftServer server) {
		long now = server.overworld().getGameTime();
		for (RealmSeat.Departed d : CorpseUnrest.Data.get(server).departed) if (leg(d, now) >= LEGS.length) return d;
		return null;
	}

	/** Departed keeper {@code d} has come to the Shore's camp: its journey over. */
	public static void arrivedAtShore(MinecraftServer server, RealmSeat.Departed d) {
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		data.departed.remove(d);
		data.setDirty();
		DefyingTheHeavens.LOGGER.info("[DTH-KEEPER] {}, once keeper of a corpse realm, comes to wait on the Shore of Nirvana", d.keeper().name());
	}

	// --- Words ---

	/** Whether anyone (a player, not a spectator) stands on corpse realm {@code c}'s land. */
	static boolean anyoneOn(MinecraftServer server, AstralPlanets.Corpse c) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) if (!p.isSpectator() && RealmSeat.landOf(p) == c) return true;
		return false;
	}

	/** {@code line} to everyone on corpse realm {@code c}'s land. */
	static void tellLand(MinecraftServer server, AstralPlanets.Corpse c, Component line) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) if (RealmSeat.landOf(p) == c) p.sendSystemMessage(line);
	}

	private SacredKeepers() {}
}
