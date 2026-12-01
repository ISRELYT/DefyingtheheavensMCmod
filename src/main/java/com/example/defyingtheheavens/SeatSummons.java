package com.example.defyingtheheavens;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Summons in soul (the Astral brief's Part G, §8.2: "drawn in soul to the Master's Hall for a talk, while the body sits safe where it was";
 * the vault's plan-G-sacred-masters, G2c). A corpse realm's NPC keeper summons, from its own land:
 * <ul>
 *   <li>a Void Shattering or stronger who comes onto it ({@link Reason#STRONG}, once an in-game day each);</li>
 *   <li>one whose unrest driven up reaches half its exile line ({@link Reason#WARNING}, once a term: SacredMasters#droveUp);</li>
 *   <li>a worthy Sacred Vessel, by a keeper that offers ({@link Reason#OFFER}: the summons is G1's offer, RealmSeat#offerByNpc);</li>
 *   <li>once, a player who breaks through to Sacred Vessel on it ({@link Reason#VESSEL}).</li>
 * </ul>
 * Their body is left sitting where they stood (an InnerBodyEntity, the Inner Realm's way: a blow to it, or a push, brings the soul back to
 * take it); the soul stands before the Seat, takes no harm, strikes nothing, breaks and sets nothing, and may use the Seat (to accept an
 * offer: {@link #stay}). The keeper speaks its words (by its kind and the reason) and its talk opens. Ending the talk, {@link #LASTS}, or
 * walking out of the hall's ring brings the soul back; so does logging out (they're saved at their body). Never during a tribulation, a
 * fight, a rite, or in a clone or a projection: a summons waits for them to be clear, {@link #WAITS} at most.
 */
public final class SeatSummons {
	/** Why one is summoned (its words: ModLang#seatSummons). */
	public enum Reason {
		STRONG("strong"), WARNING("warning"), OFFER("offer"), VESSEL("vessel");

		private final String id;

		Reason(String id) {
			this.id = id;
		}

		public String getId() { return id; }
	}

	/** A summons lasts this long at most (ticks); waits this long for its keeper to be in its hall; waits this long for one to be clear. */
	public static final long LASTS = 1800, KEEPER_WAIT = 200, WAITS = 12_000;
	/** Struck or striking this recently (ticks): in a fight. */
	static final int FIGHTING = 200;
	/** Where the soul stands: before the dais, in the hall's middle, looking north to the Seat. */
	static final float FACING = 180;
	private static final TicketType<ChunkPos> BODY_TICKET = TicketType.create("defying-the-heavens:summoned_body", Comparator.comparingLong(ChunkPos::toLong));

	/** A summons waiting for its player to be clear. */
	record Pending(int corpse, Reason reason, long until) {}

	/** A summons under way: whose realm, why, the body left sitting and where, when it began, when the keeper spoke (0: not yet). */
	static final class Summons {
		final int corpse;
		final Reason reason;
		final InnerBodyEntity bodyEntity;
		final UUID body;
		final Vec3 back;
		final float yRot, xRot;
		final long began;
		long spoke;

		Summons(int corpse, Reason reason, InnerBodyEntity body, Vec3 back, float yRot, float xRot, long began) {
			this.corpse = corpse;
			this.reason = reason;
			this.bodyEntity = body;
			this.body = body.getUUID();
			this.back = back;
			this.yRot = yRot;
			this.xRot = xRot;
			this.began = began;
		}
	}

	private static final Map<UUID, Pending> PENDING = new HashMap<>();
	private static final Map<UUID, Summons> ACTIVE = new HashMap<>();
	/** Each online player's rank (TwoPaths#travelRank) and the realm whose land they stood on, at the last look. */
	private static final Map<UUID, Integer> LAST_RANK = new HashMap<>();
	private static final Map<UUID, Integer> LAST_LAND = new HashMap<>();

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 10 != 3) return;
			try {
				tick(server);
			} catch (Exception e) {
				DefyingTheHeavens.LOGGER.error("The keepers' summons failed", e);
			}
		});
		// The soul in the hall: no harm comes to it, it strikes nothing, breaks nothing, and uses nothing but the Seat.
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !(entity instanceof ServerPlayer p && ACTIVE.containsKey(p.getUUID())));
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
				player instanceof ServerPlayer p && ACTIVE.containsKey(p.getUUID()) ? InteractionResult.FAIL : InteractionResult.PASS);
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> !(player instanceof ServerPlayer p && ACTIVE.containsKey(p.getUUID())));
		// Nor uses its things (an item's use, a spell's cast: Spells#cast asks #isSummoned) (Checkpoint G's technical review).
		net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.register((player, level, hand) ->
				player instanceof ServerPlayer p && ACTIVE.containsKey(p.getUUID())
						? net.minecraft.world.InteractionResultHolder.fail(player.getItemInHand(hand)) : net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(hand)));
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!(player instanceof ServerPlayer p) || !ACTIVE.containsKey(p.getUUID())) return InteractionResult.PASS;
			return level.getBlockState(hit.getBlockPos()).is(ModBlocks.SACRED_SEAT) ? InteractionResult.PASS : InteractionResult.FAIL;
		});
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> clear());
		// Logging out with the soul away: back at the body first, so they're saved there.
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			ServerPlayer p = handler.getPlayer();
			if (ACTIVE.containsKey(p.getUUID())) end(p, false);
			PENDING.remove(p.getUUID());
			LAST_RANK.remove(p.getUUID());
			LAST_LAND.remove(p.getUUID());
		});
	}

	/** A test's clean slate. */
	static void clear() {
		PENDING.clear();
		ACTIVE.clear();
		LAST_RANK.clear();
		LAST_LAND.clear();
	}

	/** Whether {@code p}'s soul is away in a hall now. */
	public static boolean isSummoned(ServerPlayer p) {
		return ACTIVE.containsKey(p.getUUID());
	}

	/** Whether {@code p} has a summons waiting (a test's look). */
	static boolean pending(ServerPlayer p) {
		return PENDING.containsKey(p.getUUID());
	}

	/** Whether {@code body} is the body {@code owner}'s soul left sitting for a summons (InnerBodyEntity). */
	public static boolean holds(ServerPlayer owner, UUID body) {
		Summons s = ACTIVE.get(owner.getUUID());
		return s != null && s.body.equals(body);
	}

	/**
	 * {@code p} on corpse realm {@code c}'s land is to be summoned by its NPC keeper for {@code reason}: queued till they're clear. False where
	 * no summons can be (no NPC keeper, no hall yet): the caller says its piece some other way.
	 */
	public static boolean request(MinecraftServer server, AstralPlanets.Corpse c, RealmSeat.Seat s, ServerPlayer p, Reason reason) {
		if (s.npc() == null || s.hall == null || p.isCreative() || p.isSpectator()) return false;
		// None replaces one under way (an offer coming then is said in a line); one waiting gives way to a weightier one only.
		Summons now = ACTIVE.get(p.getUUID());
		if (now != null) return reason != Reason.OFFER || now.reason == Reason.OFFER;
		Pending was = PENDING.get(p.getUUID());
		if (was == null || weight(reason) > weight(was.reason())) {
			PENDING.put(p.getUUID(), new Pending(c.index(), reason, server.overworld().getGameTime() + WAITS));
		}
		return true;
	}

	/** How much a summons weighs against another waiting: an offer, then a warning, then a new Sacred Vessel's, then the strong's. */
	private static int weight(Reason reason) {
		return switch (reason) {
			case OFFER -> 3;
			case WARNING -> 2;
			case VESSEL -> 1;
			case STRONG -> 0;
		};
	}

	/** Whether {@code p} may be summoned now: alive, at peace, in their own body. */
	static boolean clear(ServerPlayer p) {
		return p.isAlive() && !p.isSpectator() && !p.isSleeping() && !p.isPassenger() && !TribulationManager.isActive(p.getUUID())
				&& !RealmSeat.inRite(p) && !Clones.inClone(p) && !SoulProjection.isSoul(p) && !Lingering.isSoul(p) && !InnerRealm.isInside(p)
				&& p.tickCount - p.getLastHurtByMobTimestamp() > FIGHTING && p.tickCount - p.getLastHurtMobTimestamp() > FIGHTING;
	}

	// --- Every half second ---

	static void tick(MinecraftServer server) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return;
		long now = server.overworld().getGameTime();
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		// Who comes onto a kept land strong, and who breaks through to Sacred Vessel on one.
		if (server.getTickCount() % 40 == 3) {
			int vessel = PlayerCultivation.rank(Realm.SACRED_VESSEL, Stage.EARLY), strong = PlayerCultivation.rank(Realm.VOID_SHATTERING, Stage.EARLY);
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				AstralPlanets.Corpse c = RealmSeat.landOf(p);
				int rank = TwoPaths.travelRank(CultivationManager.get(p));
				Integer was = LAST_RANK.put(p.getUUID(), rank), land = c == null ? null : LAST_LAND.put(p.getUUID(), c.index());
				if (c == null) {
					LAST_LAND.remove(p.getUUID());
					continue;
				}
				RealmSeat.Seat s = data.seats.get(c.index());
				if (s == null || s.npc() == null || s.hall == null) continue;
				if (was != null && was < vessel && rank >= vessel && s.summonedOnce.add(p.getUUID())) {
					data.setDirty();
					request(server, c, s, p, Reason.VESSEL);
				} else if (rank >= strong && (land == null || land != c.index())) {
					Long last = s.summoned.get(p.getUUID());
					if (last == null || now - last >= PlanetDay.DAY) request(server, c, s, p, Reason.STRONG);
				}
			}
		}
		// Those waiting: summoned once clear, on the realm's land; let go when gone, or when it's waited too long (an offer then said in a line).
		for (Iterator<Map.Entry<UUID, Pending>> it = PENDING.entrySet().iterator(); it.hasNext(); ) {
			Map.Entry<UUID, Pending> e = it.next();
			Pending w = e.getValue();
			ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
			AstralPlanets.Corpse c = planets.corpse(w.corpse());
			RealmSeat.Seat s = c == null ? null : data.seats.get(c.index());
			if (p == null || c == null || s == null || s.npc() == null || s.hall == null) {
				it.remove();
				continue;
			}
			boolean there = RealmSeat.landOf(p) == c;
			if (now > w.until() || !there && w.reason() != Reason.OFFER) {
				it.remove();
				if (w.reason() == Reason.OFFER && there) RealmSeat.offerLine(server, c, s, p);
				continue;
			}
			if (!there || !clear(p)) continue;
			it.remove();
			begin(server, c, s, p, w.reason());
		}
		// Those in a hall: the keeper speaks once it's there; back when the talk's over, the time's up, they've left the ring, or it's gone.
		for (UUID id : new HashSet<>(ACTIVE.keySet())) {
			ServerPlayer p = server.getPlayerList().getPlayer(id);
			Summons s = ACTIVE.get(id);
			if (p == null) {
				ACTIVE.remove(id);
				continue;
			}
			AstralPlanets.Corpse c = planets.corpse(s.corpse);
			RealmSeat.Seat seat = c == null ? null : data.seats.get(c.index());
			if (c == null || seat == null || seat.npc() == null || seat.hall == null || RealmSeat.landOf(p) != c || now - s.began > LASTS) {
				end(p, false);
				continue;
			}
			double dx = p.getX() - (seat.hall.getX() + 0.5), dz = p.getZ() - (seat.hall.getZ() + 0.5);
			if (dx * dx + dz * dz > RealmSeat.RING * RealmSeat.RING || s.bodyEntity.isRemoved()) {
				end(p, false);
				continue;
			}
			CultivatorNpc keeper = p.serverLevel().getEntity(seat.npc().id()) instanceof CultivatorNpc k && k.isAlive() ? k : null;
			if (s.spoke == 0) {
				if (keeper != null && keeper.distanceToSqr(p) < 16 * 16) {
					speak(server, c, seat, p, keeper, s.reason);
					s.spoke = now;
				} else if (now - s.began > KEEPER_WAIT) {
					p.displayClientMessage(Component.translatable(ModLang.MSG_SUMMONS_EMPTY).withStyle(ChatFormatting.GRAY), true);
					end(p, false);
				}
			} else if (now - s.spoke > 60 && (keeper == null || keeper.talkPartner() != p)) {
				end(p, false);
			}
		}
	}

	/** {@code p} summoned: their body left sitting where they stand, their soul before realm {@code c}'s Seat. */
	static void begin(MinecraftServer server, AstralPlanets.Corpse c, RealmSeat.Seat s, ServerPlayer p, Reason reason) {
		ServerLevel level = p.serverLevel();
		long now = server.overworld().getGameTime();
		InnerBodyEntity body = new InnerBodyEntity(ModEntities.INNER_BODY, level);
		body.setOwner(p);
		body.setLook(TwoPaths.look(CultivationManager.get(p)));
		body.moveTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
		body.setYBodyRot(p.getYRot());
		body.setYHeadRot(p.getYRot());
		level.addFreshEntity(body);
		ChunkPos chunk = new ChunkPos(p.blockPosition());
		level.getChunkSource().addRegionTicket(BODY_TICKET, chunk, 2, chunk);
		ACTIVE.put(p.getUUID(), new Summons(c.index(), reason, body, p.position(), p.getYRot(), p.getXRot(), now));
		if (reason == Reason.STRONG) s.summoned.put(p.getUUID(), now);
		CorpseUnrest.Data.get(server).setDirty();
		// A moment's dark, as the Inner Realm's turning inward; then the hall.
		p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false, false));
		level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 20, 0.3, 0.6, 0.3, 0.03);
		BlockPos at = s.hall;
		p.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, FACING, 0);
		p.fallDistance = 0;
		level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 0.5f);
		p.displayClientMessage(Component.translatable(ModLang.MSG_SUMMONS_DRAWN, RealmSeat.shownName(server, c)).withStyle(ChatFormatting.AQUA), true);
	}

	/** The keeper's words to {@code p} (by its kind and {@code reason}; first its thanks if they stood with it), then its talk. */
	static void speak(MinecraftServer server, AstralPlanets.Corpse c, RealmSeat.Seat seat, ServerPlayer p, CultivatorNpc keeper, Reason reason) {
		SacredMasters.Keeper k = seat.npc();
		String kind = kindOf(k, PlanetDay.worldDay(server));
		String why = reason == Reason.OFFER && !SacredMasters.offers(k) ? Reason.STRONG.getId() : reason.getId();
		if (seat.helped.contains(p.getUUID())) say(p, keeper, Component.translatable(ModLang.seatSummons(kind, "helped")));
		say(p, keeper, Component.translatable(ModLang.seatSummons(kind, why)));
		if (reason == Reason.OFFER) p.sendSystemMessage(Component.translatable(ModLang.MSG_SUMMONS_ACCEPT).withStyle(ChatFormatting.GOLD));
		keeper.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, p.getEyePosition());
		TalkSystem.open(p, keeper);
	}

	/** Which words a keeper speaks with: its kind's, the Two-Faced's by the face that wakes. */
	static String kindOf(SacredMasters.Keeper k, long worldDay) {
		return switch (k.archetype()) {
			case TWO_FACED -> SacredMasters.dangerous(k, worldDay) ? "dangerous" : "gracious";
			default -> k.archetype().getId();
		};
	}

	/** "<keeper>: "<words>"", in chat (kept to read back). */
	static void say(ServerPlayer p, CultivatorNpc keeper, Component words) {
		p.sendSystemMessage(Component.translatable(ModLang.TALK_SAYS, TalkSystem.nameOf(keeper), Component.literal("“").append(words).append("”")));
	}

	/**
	 * {@code p}'s soul goes back to its body, which is let go ({@code stayHere}: the soul stays where it stands, the body let go: one accepting
	 * an offer kneels at the Seat in the flesh).
	 */
	static void end(ServerPlayer p, boolean stayHere) {
		Summons s = ACTIVE.remove(p.getUUID());
		if (s == null) return;
		// The body's own level (not where the player is now: one exiled or torn out mid-summons is elsewhere. Checkpoint G's review).
		ServerLevel level = s.bodyEntity.level() instanceof ServerLevel own ? own : p.serverLevel();
		if (!s.bodyEntity.isRemoved()) s.bodyEntity.discard();
		ChunkPos chunk = new ChunkPos(BlockPos.containing(s.back));
		level.getChunkSource().removeRegionTicket(BODY_TICKET, chunk, 2, chunk);
		if (!stayHere) {
			p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20, 0, false, false, false));
			p.teleportTo(level, s.back.x, s.back.y, s.back.z, s.yRot, s.xRot);
			p.displayClientMessage(Component.translatable(ModLang.MSG_SUMMONS_BACK).withStyle(ChatFormatting.AQUA), true);
		}
		p.fallDistance = 0;
	}

	/** {@code p} accepts an offer in soul at the Seat: the summons ends with them here in the flesh (RealmSeat#accept). */
	static void stay(ServerPlayer p) {
		end(p, true);
	}

	/** The body was pushed or moved: the soul is jolted back. */
	static void onBodyDisturbed(ServerPlayer owner) {
		end(owner, false);
	}

	/** Something struck the body: the soul snaps back and takes the blow (as InnerRealm#onBodyHurt). */
	static void onBodyHurt(ServerPlayer owner, DamageSource source, float amount) {
		end(owner, false);
		owner.hasChangedDimension();
		owner.hurt(source, amount);
	}

	/** Whether {@code reason}'s summons is waiting or under way for {@code p} (a test's look). */
	static Reason reasonOf(ServerPlayer p) {
		Summons s = ACTIVE.get(p.getUUID());
		if (s != null) return s.reason;
		Pending w = PENDING.get(p.getUUID());
		return w == null ? null : w.reason();
	}

	/** The body {@code p}'s soul left sitting, or null (a test's look). */
	static InnerBodyEntity bodyOf(ServerPlayer p) {
		Summons s = ACTIVE.get(p.getUUID());
		return s == null ? null : s.bodyEntity;
	}

	/** The realms of those summoned now (a test's look). */
	static Set<UUID> summonedNow() {
		return ACTIVE.keySet();
	}

	private SeatSummons() {}
}
