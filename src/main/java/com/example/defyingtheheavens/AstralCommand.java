package com.example.defyingtheheavens;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.Locale;

/**
 * The Astral Realm's commands: /astral where (anyone: the planet one is on, or the nearest star and planet in space); op-only
 * helpers: /astral visit <kind> (into space beside the nearest planet of that kind, on its lit side), /astral planet <index>
 * (beside that planet), /astral vestige <rank> (a Vestige of the Void of that cultivation rank, 12 Nascent Soul Early to 19
 * Heavenly Being Grand Perfection, near you in space), /astral life (on a planet: its nearest sect, demon clan and village, and how strong
 * its sects are: the Astral brief's Part D). The corpse realms' Seats (Part G, RealmSeat): /astral seat and its words (anyone, where they
 * may: take, accept, and a keeper's own at home), /astral keeper none|npc|me (op-only).
 */
public final class AstralCommand {
	private static final SuggestionProvider<CommandSourceStack> KINDS = (ctx, builder) ->
			SharedSuggestionProvider.suggest(java.util.stream.Stream.concat(Arrays.stream(AstralPlanets.Kind.values()).map(AstralPlanets.Kind::getId),
					java.util.stream.Stream.of("corpse")), builder);

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
				dispatcher.register(Commands.literal("astral")
						.then(Commands.literal("where").executes(ctx -> where(ctx.getSource().getPlayerOrException())))
						.then(Commands.literal("visit").requires(src -> src.hasPermission(2))
								.then(Commands.argument("kind", StringArgumentType.word()).suggests(KINDS)
										.executes(ctx -> visit(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "kind")))))
						.then(Commands.literal("planet").requires(src -> src.hasPermission(2))
								.then(Commands.argument("index", IntegerArgumentType.integer(-1, AstralPlanets.PLANETS - 1))
										.executes(ctx -> toPlanet(ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "index")))))
						.then(Commands.literal("vestige").requires(src -> src.hasPermission(2))
								.then(Commands.argument("rank", IntegerArgumentType.integer(VoidVestige.MIN_RANK, VoidVestige.MAX_RANK))
										.executes(ctx -> vestige(ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "rank")))))
						.then(Commands.literal("life").requires(src -> src.hasPermission(2))
								.executes(ctx -> life(ctx.getSource().getPlayerOrException())))
						// The corpse realms (Part F, the brief §7.9): into one's land by its index, or out in space beside the nearest.
						.then(Commands.literal("corpse").requires(src -> src.hasPermission(2))
								.then(Commands.argument("index", IntegerArgumentType.integer(0))
										.executes(ctx -> toCorpse(ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "index")))))
						// A corpse realm's Master's Hall (Part G: RealmSeat#place): onto its terrace before its doors, or over its place where none
						// is built yet (MasterHall#tick builds it once one is near, the ground loaded). The user's ask, 2026-12-01.
						.then(Commands.literal("hall").requires(src -> src.hasPermission(2))
								.then(Commands.argument("index", IntegerArgumentType.integer(0))
										.executes(ctx -> toHall(ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "index")))))
						.then(Commands.literal("unrest").requires(src -> src.hasPermission(2))
								.then(Commands.argument("value", IntegerArgumentType.integer(0, CorpseUnrest.MAX))
										.executes(ctx -> unrest(ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "value")))))
						// The corpse realms' Seats (Part G: RealmSeat): the stand-ins for the Seat's screen (G2), anyone's to use where they may.
						.then(seat())
						.then(Commands.literal("keeper").requires(src -> src.hasPermission(2))
								.then(Commands.argument("who", StringArgumentType.word()).suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
												java.util.stream.Stream.of("none", "npc", "me", "summon", "departed", "withered", "two_faced", "young", "lightless", "judge"), builder))
										.executes(ctx -> RealmSeat.keeperCommand(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "who")))))));
	}

	/**
	 * /astral seat (the Astral brief's Part G, RealmSeat): the Seat of the realm one stands in; take or accept it at the Seat; and a keeper's
	 * own at home: offer, shield, list, gate, exile, pardon, forbid, allow, spot, handover, abandon.
	 */
	private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> seat() {
		SuggestionProvider<CommandSourceStack> players = (ctx, builder) -> SharedSuggestionProvider.suggest(ctx.getSource().getOnlinePlayerNames(), builder);
		return Commands.literal("seat").executes(ctx -> RealmSeat.info(ctx.getSource().getPlayerOrException()))
				.then(Commands.literal("take").executes(ctx -> RealmSeat.take(ctx.getSource().getPlayerOrException())))
				.then(Commands.literal("accept").executes(ctx -> RealmSeat.accept(ctx.getSource().getPlayerOrException())))
				.then(Commands.literal("offer").executes(ctx -> RealmSeat.feed(ctx.getSource().getPlayerOrException())))
				.then(Commands.literal("shield")
						.then(Commands.literal("open").executes(ctx -> RealmSeat.setShield(ctx.getSource().getPlayerOrException(), RealmSeat.Shield.OPEN)))
						.then(Commands.literal("closed").executes(ctx -> RealmSeat.setShield(ctx.getSource().getPlayerOrException(), RealmSeat.Shield.CLOSED)))
						.then(Commands.literal("list").executes(ctx -> RealmSeat.setShield(ctx.getSource().getPlayerOrException(), RealmSeat.Shield.LIST))))
				.then(Commands.literal("list")
						.then(Commands.literal("add").then(Commands.argument("player", StringArgumentType.word()).suggests(players)
								.executes(ctx -> RealmSeat.list(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "player"), true))))
						.then(Commands.literal("remove").then(Commands.argument("player", StringArgumentType.word()).suggests(players)
								.executes(ctx -> RealmSeat.list(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "player"), false))))
						.then(Commands.literal("sect")
								.then(Commands.literal("on").executes(ctx -> RealmSeat.listSect(ctx.getSource().getPlayerOrException(), true)))
								.then(Commands.literal("off").executes(ctx -> RealmSeat.listSect(ctx.getSource().getPlayerOrException(), false)))))
				.then(Commands.literal("gate")
						.then(Commands.literal("dawn").executes(ctx -> RealmSeat.setGate(ctx.getSource().getPlayerOrException(), RealmSeat.Gate.DAWN)))
						.then(Commands.literal("open").executes(ctx -> RealmSeat.setGate(ctx.getSource().getPlayerOrException(), RealmSeat.Gate.OPEN)))
						.then(Commands.literal("sealed").executes(ctx -> RealmSeat.setGate(ctx.getSource().getPlayerOrException(), RealmSeat.Gate.SEALED))))
				.then(Commands.literal("exile").then(Commands.argument("player", StringArgumentType.word()).suggests(players)
						.executes(ctx -> RealmSeat.exileCommand(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "player")))))
				.then(Commands.literal("pardon").then(Commands.argument("player", StringArgumentType.word()).suggests(players)
						.executes(ctx -> RealmSeat.pardon(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "player")))))
				.then(Commands.literal("forbid").then(Commands.argument("player", StringArgumentType.word()).suggests(players)
						.executes(ctx -> RealmSeat.forbid(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "player"), true))))
				.then(Commands.literal("allow").then(Commands.argument("player", StringArgumentType.word()).suggests(players)
						.executes(ctx -> RealmSeat.forbid(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "player"), false))))
				.then(Commands.literal("spot").executes(ctx -> RealmSeat.spot(ctx.getSource().getPlayerOrException())))
				.then(Commands.literal("style").then(Commands.argument("style", StringArgumentType.word())
						.suggests((ctx, builder) -> SharedSuggestionProvider.suggest(MasterHall.styleIds(), builder))
						.executes(ctx -> RealmSeat.setStyle(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "style")))))
				.then(Commands.literal("handover").then(Commands.argument("player", StringArgumentType.word()).suggests(players)
						.executes(ctx -> RealmSeat.handover(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "player")))))
				.then(Commands.literal("abandon").executes(ctx -> RealmSeat.abandon(ctx.getSource().getPlayerOrException())))
				// A keeper's broadcast (KeeperPowers, G2d): its words across its realm's sky.
				.then(Commands.literal("broadcast").then(Commands.argument("words", StringArgumentType.greedyString())
						.executes(ctx -> KeeperPowers.broadcast(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "words")))));
	}

	/** /astral corpse <index> (op-only): down onto corpse realm {@code index}'s land at its heart, the landing harmless. */
	private static int toHall(ServerPlayer p, int index) {
		AstralPlanets planets = AstralPlanets.get();
		AstralPlanets.Corpse c = planets == null ? null : planets.corpse(index);
		ServerLevel realms = p.server.getLevel(ModDimensions.CORPSE_REALMS);
		if (c == null || realms == null || !SacredMasters.hasSeat(c)) {
			p.sendSystemMessage(Component.literal("Corpse realm " + index + " has no Seat (a drifting one, or none by that number: 0 to "
					+ (planets == null ? 0 : planets.corpses().size() - 1) + ")."));
			return 0;
		}
		RealmSeat.Seat s = RealmSeat.seat(p.server, c);
		CultivationManager.get(p).setFallProtected(true);
		if (s.hall != null) {
			BlockPos stand = s.hall.offset(0, 1, 8);
			AstralRealm.move(p, realms, new Vec3(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5), null);
			p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "Before the Master's Hall of %s (#%d).", RealmSeat.shownName(p.server, c), index)));
		} else {
			int[] at = RealmSeat.place(c);
			int y = Math.min(CorpseLand.LID_Y - 20, CorpseNoise.surface(c, at[0], at[1], true) + CorpseRealms.ARRIVAL_ABOVE);
			AstralRealm.move(p, realms, new Vec3(at[0] + 0.5, y, at[1] + 0.5), null);
			p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "Over the Sacred Mountain of %s (#%d): its hall rises once the ground about it loads.",
					RealmSeat.shownName(p.server, c), index)));
		}
		return 1;
	}

	private static int toCorpse(ServerPlayer p, int index) {
		AstralPlanets planets = AstralPlanets.get();
		AstralPlanets.Corpse c = planets == null ? null : planets.corpse(index);
		ServerLevel realms = p.server.getLevel(ModDimensions.CORPSE_REALMS);
		if (c == null || realms == null || !CorpseLand.hasLand(index)) {
			p.sendSystemMessage(Component.literal("No corpse realm " + index + " (0 to " + (planets == null ? 0 : planets.corpses().size() - 1) + ")."));
			return 0;
		}
		int[] heart = CorpseLand.heart(c);
		int y = Math.min(CorpseLand.LID_Y - 20, CorpseNoise.surface(c, heart[0], heart[1], true) + CorpseRealms.ARRIVAL_ABOVE);
		CultivationManager.get(p).setFallProtected(true);
		AstralRealm.move(p, realms, new Vec3(heart[0] + 0.5, y, heart[1] + 0.5), null);
		p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "Over %s (#%d), %s.", c.name(), index, c.kind().getId())));
		return 1;
	}

	/** /astral visit corpse (op-only): out in space beside the corpse realm nearest one, outside its shield, facing it. */
	private static int visitCorpse(ServerPlayer p) {
		AstralPlanets planets = AstralPlanets.get();
		ServerLevel space = p.server.getLevel(ModDimensions.ASTRAL_VOID);
		if (planets == null || space == null || planets.corpses().isEmpty()) return 0;
		Vec3 from = ModDimensions.isSpace(p.level().dimension()) ? p.position() : planets.overworld().pos();
		AstralPlanets.Corpse best = null;
		for (AstralPlanets.Corpse c : planets.corpses()) if (best == null || c.pos().distanceToSqr(from) < best.pos().distanceToSqr(from)) best = c;
		Vec3 way = from.subtract(best.pos());
		way = way.lengthSqr() < 1 ? new Vec3(1, 0, 0) : way.normalize();
		Vec3 at = best.pos().add(way.scale(best.shieldTowards(way) + 300));
		AstralRealm.move(p, space, at, way.scale(-1));
		p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "Beside %s (#%d), %s%s.", best.name(), best.index(), best.kind().getId(), best.adrift() ? ", adrift" : "")));
		return 1;
	}

	/** /astral unrest <value> (op-only): the unrest of the corpse realm one stands in set (CorpseUnrest). */
	private static int unrest(ServerPlayer p, int value) {
		AstralPlanets.Corpse c = ModDimensions.isCorpseRealm(p.level().dimension()) ? CorpseLand.at(p.getX(), p.getZ()) : null;
		if (c == null) {
			p.sendSystemMessage(Component.literal("Not in a corpse realm."));
			return 0;
		}
		CorpseUnrest.set(p.server, c, value);
		p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "%s's unrest: %d (%s).", c.name(), value, Component.translatable(ModLang.unrestWord(value)).getString())));
		return 1;
	}

	/**
	 * How far /astral life looks (placement regions round the player, as /locate counts them: a sect's are 32 chunks across, so some 3,000
	 * blocks each way). Asking whether a sect stands at a site samples its ground (tens of milliseconds), so not as far as /locate.
	 */
	private static final int LIFE_REGIONS = 6;

	/**
	 * /astral life (op-only, the Astral brief's Part D): on a planet, the nearest sect, demon clan and village of its land as worldgen puts
	 * them (as /locate finds them: nothing generated to find out), each with its distance and way, a sect's or clan's name once it's founded;
	 * and how strong the world's sects are (PlanetLife#lift).
	 */
	private static int life(ServerPlayer p) {
		AstralPlanets planets = AstralPlanets.get();
		ServerLevel level = p.serverLevel();
		// On a corpse realm's land (Part F): its nearest sect, demon clan and village, as worldgen puts them there.
		if (ModDimensions.isCorpseRealm(level.dimension())) {
			AstralPlanets.Corpse c = CorpseLand.at(p.getX(), p.getZ());
			if (c == null || c.adrift()) {
				p.sendSystemMessage(Component.literal(c == null ? "Not on a corpse realm's land." : "Nobody lives on " + c.name() + ": it drifts with no sun."));
				return 1;
			}
			net.minecraft.core.Registry<net.minecraft.world.level.levelgen.structure.Structure> structures =
					level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
			structures.getHolder(ModStructures.SECT_PLANET).ifPresent(sect -> nearestOn(p, c, "sect", net.minecraft.core.HolderSet.direct(sect)));
			structures.getHolder(ModStructures.DEMON_CLAN_PLANET).ifPresent(clan -> nearestOn(p, c, "demon clan", net.minecraft.core.HolderSet.direct(clan)));
			structures.getTag(net.minecraft.tags.StructureTags.VILLAGE).ifPresent(villages -> nearestOn(p, c, "village", villages));
			return 1;
		}
		AstralPlanets.Planet planet = PlanetLife.planetAt(level.dimension(), p.blockPosition());
		if (planets == null || planet == null) {
			p.sendSystemMessage(Component.literal("Not on a planet's land."));
			return 0;
		}
		if (!PlanetLife.habitable(planet)) {
			p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "No people live on %s, a %s world: no sects, clans or villages.", planet.name(), planet.kind().getId())));
			return 1;
		}
		int lift = PlanetLife.lift(planet);
		p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "%s, qi x%.2f: its sects lifted %d stage%s%s.", planet.name(), planet.qi(), lift,
				lift == 1 ? "" : "s", PlanetLife.modOnly(planet) ? " (a crystal world: sects and clans only)" : "")));
		net.minecraft.core.Registry<net.minecraft.world.level.levelgen.structure.Structure> structures =
				level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
		structures.getHolder(ModStructures.SECT_PLANET).ifPresent(sect -> nearest(p, planets, planet, "sect", net.minecraft.core.HolderSet.direct(sect)));
		structures.getHolder(ModStructures.DEMON_CLAN_PLANET).ifPresent(clan -> nearest(p, planets, planet, "demon clan", net.minecraft.core.HolderSet.direct(clan)));
		structures.getTag(net.minecraft.tags.StructureTags.VILLAGE).ifPresent(villages -> nearest(p, planets, planet, "village", villages));
		return 1;
	}

	/** The nearest of {@code structures} on corpse realm {@code c}'s land round the player, said in a line. */
	private static void nearestOn(ServerPlayer p, AstralPlanets.Corpse c, String what,
			net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures) {
		ServerLevel level = p.serverLevel();
		var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, structures, p.blockPosition(), LIFE_REGIONS, false);
		if (found == null || CorpseLand.at(found.getFirst().getX(), found.getFirst().getZ()) != c) {
			p.sendSystemMessage(Component.literal("Nearest " + what + ": none within reach."));
			return;
		}
		net.minecraft.core.BlockPos at = found.getFirst();
		int distance = (int) Math.round(Math.hypot(at.getX() - p.getX(), at.getZ() - p.getZ()));
		p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "Nearest %s: %,d blocks ", what, distance))
				.append(Component.translatable(ModLang.talkDirection(TalkSystem.direction(p.blockPosition(), at))))
				.append(String.format(Locale.ROOT, ", at %d %d.", at.getX(), at.getZ())));
	}

	/** The nearest of {@code structures} on {@code planet} round the player, said in a line. */
	private static void nearest(ServerPlayer p, AstralPlanets planets, AstralPlanets.Planet planet, String what,
			net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures) {
		ServerLevel level = p.serverLevel();
		var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, structures, p.blockPosition(), LIFE_REGIONS, false);
		if (found == null || !planet.equals(planets.planetAt(found.getFirst().getX(), found.getFirst().getZ()))) {
			p.sendSystemMessage(Component.literal("Nearest " + what + ": none within reach."));
			return;
		}
		net.minecraft.core.BlockPos at = found.getFirst();
		int distance = (int) Math.round(Math.hypot(at.getX() - p.getX(), at.getZ() - p.getZ()));
		String way = TalkSystem.direction(p.blockPosition(), at);
		String name = "";
		for (Sect sect : SectData.get(p.server).all()) {
			if (!sect.extinct && sect.dimension == level.dimension() && Math.hypot(sect.core.getX() - at.getX(), sect.core.getZ() - at.getZ()) < 96) {
				name = " (the " + PlanetLife.named(sect) + ")";
				break;
			}
		}
		p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "Nearest %s: %,d blocks ", what, distance))
				.append(Component.translatable(ModLang.talkDirection(way))).append(String.format(Locale.ROOT, ", at %d %d%s.", at.getX(), at.getZ(), name)));
	}

	private static int where(ServerPlayer p) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return 0;
		if (ModDimensions.isPlanetSurface(p.level().dimension())) {
			AstralPlanets.Planet planet = planets.planetAt(p.getX(), p.getZ());
			if (planet == null) {
				p.sendSystemMessage(Component.literal("Between the planets' lands."));
				return 1;
			}
			double dx = p.getX() - planet.landX(), dz = p.getZ() - planet.landZ();
			p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "On %s (#%d), a %s world, qi x%.2f, at %.1f° latitude, %.1f° longitude.",
					planet.name(), planet.index(), planet.kind().getId(), planet.qi(), Math.toDegrees(PlanetTerrain.lat(dz)), Math.toDegrees(PlanetTerrain.lon(dx)))));
			return 1;
		}
		// A corpse realm (Part F, the brief §7.9): its name, kind, unrest, keeper and the gate's time.
		if (ModDimensions.isCorpseRealm(p.level().dimension())) {
			AstralPlanets.Corpse c = CorpseLand.at(p.getX(), p.getZ());
			if (c == null) {
				p.sendSystemMessage(Component.literal("Between the corpse realms' lands."));
				return 1;
			}
			long wait = CorpseRealms.untilGate(PlanetDay.worldDay(p.server));
			String gate = wait == 0 ? "open now, till " + (CorpseRealms.GATE_OPEN - Math.floorMod(PlanetDay.worldDay(p.server), PlanetDay.DAY)) / 20 + " s from now"
					: String.format(Locale.ROOT, "opens at dawn, in %d min %02d s", wait / 1200, wait / 20 % 60);
			int[] at = CorpseLand.gate(c);
			// Its Seat (Part G, RealmSeat): who keeps it, its shield and its gate's rhythm, where the Seat stands.
			String keeper = "no keeper";
			if (SacredMasters.hasSeat(c)) {
				RealmSeat.Seat s = RealmSeat.seat(p.server, c);
				int[] seatAt = RealmSeat.place(c);
				keeper = RealmSeat.keeperWords(p.server, s).toLowerCase(Locale.ROOT).charAt(0) + RealmSeat.keeperWords(p.server, s).substring(1)
						+ String.format(Locale.ROOT, "; the Seat at %d, %d", seatAt[0], seatAt[1]);
				if (s.keeper() == RealmSeat.PLAYER) keeper += "; its shield " + s.shield().name().toLowerCase(Locale.ROOT);
				if (s.gate() != RealmSeat.Gate.DAWN) gate = s.gate() == RealmSeat.Gate.OPEN ? "held open by its keeper" : "sealed by its keeper";
			} else if (c.adrift()) {
				keeper = "no keeper (adrift, no Seat)";
			}
			String name = RealmSeat.shownName(p.server, c);
			p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "In %s (#%d), the corpse realm of %s, %s (the law of %s): unrest %d, %s; %s. %.0f blocks in from its edge."
					+ " Its gate (%d %d %d): %s.", name.equals(c.name()) ? name : name + ", once " + c.name(), c.index(), c.immortal(),
					Component.translatable(ModLang.corpseKind(c.kind())).getString(), c.law(), CorpseUnrest.of(p.server, c),
					Component.translatable(ModLang.unrestWord(CorpseUnrest.of(p.server, c))).getString(), keeper,
					CorpseLand.depth(c, p.getX(), p.getZ()), at[0], at[1], at[2], gate)));
			return 1;
		}
		if (!ModDimensions.isSpace(p.level().dimension())) {
			p.sendSystemMessage(Component.literal("Not in the Astral Realm."));
			return 1;
		}
		AstralPlanets.Star star = planets.nearestStar(p.position());
		AstralPlanets.Planet nearest = null;
		double best = Double.MAX_VALUE;
		for (AstralPlanets.Planet planet : planets.planets()) {
			double d = planet.pos().distanceTo(p.position()) - planet.radius();
			if (d < best) {
				best = d;
				nearest = planet;
			}
		}
		double home = planets.overworld().pos().distanceTo(p.position());
		p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "Nearest star: %s, %.0f blocks. Nearest planet: %s (a %s world), %.0f blocks. The Overworld: %.0f blocks.",
				star.name(), star.pos().distanceTo(p.position()) - star.radius(), nearest == null ? "-" : nearest.name(),
				nearest == null ? "-" : nearest.kind().getId(), best, home)));
		// The course set with the course key (client StarSight; the Astral brief's Part B): how far, and which way (the yaw and pitch to face).
		int[] course = AstralVisits.course(p);
		if (course != null) {
			Vec3 at = null;
			String name = "?";
			if (course[0] == AstralVisits.STAR && planets.star(course[1]) != null) {
				at = planets.star(course[1]).pos();
				name = planets.star(course[1]).name();
			} else if (course[0] == AstralVisits.PLANET && planets.planet(course[1]) != null) {
				at = planets.planet(course[1]).pos();
				name = planets.planet(course[1]).name();
			} else if (course[0] == AstralVisits.CORPSE && planets.corpse(course[1]) != null) {
				at = planets.corpse(course[1]).pos();
				name = planets.corpse(course[1]).name();
			}
			if (at != null) {
				Vec3 way = at.subtract(p.getEyePosition());
				double length = way.length();
				Vec3 dir = way.scale(1 / Math.max(1e-6, length));
				String bearing = String.format(Locale.ROOT, "yaw %.0f°, pitch %.0f°", Math.toDegrees(Math.atan2(-dir.x, dir.z)), Math.toDegrees(-Math.asin(dir.y)));
				p.sendSystemMessage(Component.translatable(ModLang.ASTRAL_WHERE_COURSE, name, String.format(Locale.ROOT, "%.0f", length), bearing));
			}
		}
		return 1;
	}

	private static int visit(ServerPlayer p, String kindId) {
		if (kindId.equals("corpse")) return visitCorpse(p); // /astral visit corpse (Part F, the brief §7.9)
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return 0;
		AstralPlanets.Planet best = null;
		double bestDistance = Double.MAX_VALUE;
		Vec3 from = ModDimensions.isSpace(p.level().dimension()) ? p.position() : AstralPlanets.OVERWORLD_POS;
		for (AstralPlanets.Planet planet : planets.planets()) {
			if (!planet.kind().getId().equals(kindId)) continue;
			double d = planet.pos().distanceTo(from);
			if (d < bestDistance) {
				bestDistance = d;
				best = planet;
			}
		}
		if (best == null) {
			p.sendSystemMessage(Component.literal("No planet of that kind."));
			return 0;
		}
		return toPlanet(p, best.index());
	}

	private static int toPlanet(ServerPlayer p, int index) {
		AstralPlanets planets = AstralPlanets.get();
		ServerLevel space = p.server.getLevel(ModDimensions.ASTRAL_VOID);
		AstralPlanets.Planet planet = planets == null ? null : planets.planet(index);
		if (planet == null || space == null) return 0;
		AstralPlanets.Star star = planets.star(planet.system());
		Vec3 sun = star.pos().subtract(planet.pos()).normalize();
		Vec3 at = planet.pos().add(sun.scale(planet.radius() * 3));
		// A large planet near its star has less room than that on its lit side: just outside its air instead, not in the heat.
		if (planets.starNear(at, AstralRealm.STAR_HEAT) != null) at = planet.pos().add(sun.scale(planet.atmosphere() + 60));
		Vec3 look = planet.pos().subtract(at);
		float yaw = (float) Math.toDegrees(Math.atan2(-look.x, look.z)), pitch = (float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance()));
		p.teleportTo(space, at.x, at.y, at.z, yaw, pitch);
		p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "Beside %s (#%d), a %s world, qi x%.2f%s.", planet.name(), planet.index(),
				planet.kind().getId(), planet.qi(), planet.parent() >= 0 ? ", a moon" : "")));
		return 1;
	}

	private static int vestige(ServerPlayer p, int rank) {
		if (!ModDimensions.isSpace(p.level().dimension())) {
			p.sendSystemMessage(Component.literal("Only in open space."));
			return 0;
		}
		VoidVestige vestige = ModEntities.VOID_VESTIGE.create(p.serverLevel());
		if (vestige == null) return 0;
		vestige.setRank(rank);
		Vec3 at = p.position().add(p.getLookAngle().scale(60));
		vestige.moveTo(at.x, at.y, at.z, p.getYRot() + 180, 0);
		p.serverLevel().addFreshEntity(vestige);
		return 1;
	}

	private AstralCommand() {}
}
