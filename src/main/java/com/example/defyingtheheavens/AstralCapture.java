package com.example.defyingtheheavens;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.IntSupplier;

/**
 * The Astral Realm's capture runs (the Astral brief §10, 2026-11-23): {@code /vfxcapture} (VfxCapture) hands this every spec that begins
 * {@code astral:}. Dev only (-Ddth.dev=true), as the rest of the capture tool. The same recorder (VfxRecorder), the same folders and the
 * same records as the effects' runs, so the same checker builds their sheets; what only the Astral Realm needs (each view's way, the stars)
 * goes in the record's {@code astral} part, for tools/astral-check.
 * <ul>
 *   <li>{@code astral:star:<index|nearest> [angle=0|45|80] [secs=12] [far=<blocks>]}: a fly-in toward a star from {@link #STAR_FAR}
 *   blocks (or {@code far}: 60,000 starts it where Taiyang is a speck, so the point's change to a face is in the run; the perf runs keep
 *   20,000, the old code's figures measured on that way) to {@link #STAR_NEAR} of its radii, each tick the same share closer, the HUD
 *   off. One view a way of looking: the star straight ahead,
 *   or 45° or 80° to the side of the view's middle (all three unless one is asked for). "nearest": the star nearest the subject in
 *   space, or the Overworld's own (Taiyang) from anywhere else.</li>
 *   <li>{@code astral:sky:<orbit|deep|top|bottom>}: the six cube faces, held a second each, then a slow turn (twelve views 30° apart),
 *   from the Overworld's orbit ({@link #ORBIT} from its middle, off to the side of its sun), {@link #DEEP} blocks out, or just inside
 *   space's bound straight above or below its middle (its highest and lowest reach).</li>
 *   <li>{@code astral:sight:<index|nearest|up|down>}: Star Sight and the course key ({@link #planSight}).</li>
 *   <li>{@code astral:fly:<up|down|level> [secs=12]}: the subject's own flight toward a star, its client holding forward ({@link #planFly}).</li>
 *   <li>{@code compare:biome:<biome> [cave]} (Part C): that biome in the Overworld and on a new planet side by side, the same
 *   cameras at both, with the brief's numbers and the chunks' making times ({@link #planCompare}).</li>
 *   <li>{@code astral:life:<sect|clan|village>:<kind>} (Part D): that structure in the Overworld and on a habitable world of that kind side
 *   by side, the same cameras at both, and a flyover of the planet's from 200 blocks up ({@link #planLife}).</li>
 *   <li>{@code astral:day:<kind>} (2026-11-28, the planets turn): that kind's world nearest home turning, from space and on its land at its
 *   hours and latitudes ({@link #planDay}).</li>
 * </ul>
 * The subject is made a spectator for the run (no star's heat, no years, no Vestiges) with spectatorsGenerateChunks off (space's chunks
 * are empty; a fly-in a few hundred blocks a tick would otherwise make hundreds of them a tick), and set along its way every tick, its
 * aim held by its own client's recorder; its game mode, place and the rule are put back after, however the run ends.
 */
public final class AstralCapture {
	/** The fly-in: from this far (blocks), to this many of the star's radii, the closer end just outside its heat (AstralRealm#STAR_HEAT). */
	public static final double STAR_FAR = 20_000, STAR_NEAR = 1.7;
	/** The fly-in's length (ticks) unless the spec asks (secs=). */
	public static final int STAR_TICKS = 240;
	/** The sky's views: a face held this long (ticks), each of the turn's twelve this long. */
	private static final int FACE_TICKS = 20, TURN_TICKS = 10, TURN_STEPS = 12;
	/**
	 * Deep space: this far from the Overworld (blocks), out and a little up, among the outer systems of the ball (its farthest stars some
	 * 106,000 out; the flat layout's deep place was 200,000 out along its plane, its farthest 239,000).
	 */
	private static final double DEEP = 85_000;
	/** The Overworld's orbit: this far from its middle (blocks; its air reaches 403). */
	private static final double ORBIT = 1100;
	/** A view's first frame comes this many ticks after it begins (VfxRecorder records from then on). */
	private static final int LEAD = 5;
	/** After arriving somewhere new, this long before the first view (ticks): the client settled, the nebula and the planets painted. */
	private static final int SETTLE = 80;
	/** The eye over the feet of a spectator (blocks). */
	private static final double EYE = 1.62;
	private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

	/** One step of a run: the ticks to wait before the next, or -1 to be called again next tick (at most {@code limit} times). */
	private record Step(String name, IntSupplier action, int limit) {}

	private static final class Run {
		final String id, text, kind, label;
		final boolean perf = perfRun;
		final Path dir;
		final MinecraftServer server;
		final CommandSourceStack source;
		final UUID subject;
		final List<Step> steps = new ArrayList<>();
		int index, nextAt, age, repeats;
		final JsonObject json = new JsonObject(), astral = new JsonObject();
		final JsonArray views = new JsonArray(), events = new JsonArray(), notes = new JsonArray(), ways = new JsonArray();
		final List<Runnable> restores = new ArrayList<>();
		/** The view being recorded and its way (one row a tick: tick, eye x, y, z, yaw, pitch, distance). */
		JsonObject view;
		JsonArray way;

		Run(String id, String text, String kind, String label, Path dir, CommandSourceStack source, ServerPlayer subject) {
			this.id = id;
			this.text = text;
			this.kind = kind;
			this.label = label;
			this.dir = dir;
			this.server = source.getServer();
			this.source = source;
			this.subject = subject.getUUID();
		}

		ServerPlayer subject() {
			return server.getPlayerList().getPlayer(subject);
		}

		/** The server's game time (shared by every world), as the recorder names its frames. */
		long now() {
			return server.overworld().getGameTime();
		}

		void add(String name, IntSupplier action) {
			steps.add(new Step(name, action, 0));
		}

		void poll(String name, int limit, IntSupplier action) {
			steps.add(new Step(name, action, limit));
		}
	}

	private static Run run;
	/**
	 * The run being planned is a perf run ({@code perf}): its views record no frames, the frame rate unbound, the frame times alone
	 * (VfxRecorder's perf views), for the brief's budget (§6.4: the whole sky no more than before plus 1.5 ms a frame).
	 */
	private static boolean perfRun;

	/** Registered by VfxCapture#register (only with the dev flag). */
	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(AstralCapture::tick);
	}

	/** Whether {@code text} is one of this class's specs. */
	static boolean handles(String text) {
		String t = text.trim().toLowerCase(Locale.ROOT);
		return t.startsWith("astral:") || t.startsWith("compare:");
	}

	/** Whether a run of this class is going on (VfxCapture#busy counts it: the harness waits on it). */
	public static boolean busy() {
		return run != null;
	}

	/** /vfxcapture stop. */
	static void stop() {
		if (run != null) finish(run, "stopped by /vfxcapture stop");
	}

	// --- Starting a run ---

	static int start(CommandSourceStack source, String text) {
		if (run != null) {
			source.sendFailure(Component.literal("A capture is running already: " + run.id + " (/vfxcapture stop ends it)."));
			return 0;
		}
		ServerPlayer subject;
		try {
			subject = source.getPlayerOrException();
		} catch (Exception e) {
			source.sendFailure(Component.literal("vfxcapture: only a player can be recorded"));
			return 0;
		}
		AstralPlanets planets = AstralPlanets.get();
		ServerLevel space = source.getServer().getLevel(ModDimensions.ASTRAL_VOID);
		if (planets == null || space == null) {
			source.sendFailure(Component.literal("vfxcapture: there is no Astral Realm in this world"));
			return 0;
		}
		String[] tokens = text.trim().split("\\s+");
		String[] head = tokens[0].toLowerCase(Locale.ROOT).split(":");
		if (head.length < 3) {
			source.sendFailure(Component.literal("vfxcapture: astral:star:<index|nearest>, astral:sky:<orbit|deep|top|bottom>, astral:sight:<index|nearest|up|down>, "
					+ "astral:fly:<up|down|level> or compare:biome:<biome>"));
			return 0;
		}
		// "astral" or "compare"; a biome's target may carry its namespace (compare:biome:minecraft:forest).
		String family = head[0], what = head[1], target = String.join(":", java.util.Arrays.copyOfRange(head, 2, head.length)), label = "";
		Integer angle = null;
		int ticks = STAR_TICKS;
		double far = STAR_FAR;
		boolean eclipse = false, hudOn = false, caveToo = false, unturnedSky = false;
		perfRun = false;
		try {
			for (int i = 1; i < tokens.length; i++) {
				String t = tokens[i], lower = t.toLowerCase(Locale.ROOT);
				if (lower.equals("eclipse")) eclipse = true;
				else if (lower.equals("unturned")) unturnedSky = true;
				else if (lower.equals("cave")) caveToo = true;
				else if (lower.equals("hud")) hudOn = true;
				else if (lower.equals("perf")) perfRun = true;
				else if (lower.startsWith("angle=")) angle = Integer.parseInt(lower.substring(6));
				else if (lower.startsWith("far=")) far = Math.max(2_000, Math.min(200_000, Double.parseDouble(lower.substring(4))));
				else if (lower.startsWith("secs=")) ticks = Math.max(1, Math.min(60, Integer.parseInt(lower.substring(5)))) * 20;
				else if (lower.startsWith("label=")) label = t.substring(6).replaceAll("[^A-Za-z0-9_-]", "");
				else throw new IllegalArgumentException("what is " + t + "?");
			}
			if (angle != null && angle != 0 && angle != 45 && angle != 80) throw new IllegalArgumentException("angle is 0, 45 or 80");
		} catch (RuntimeException e) {
			source.sendFailure(Component.literal("vfxcapture: " + e.getMessage()));
			return 0;
		}
		String id = LocalDateTime.now().format(STAMP) + "-" + (perfRun ? "perf-" : "") + family + "-" + what + "-" + target.replace(':', '_')
				+ (eclipse ? "-eclipse" : "") + (label.isEmpty() ? "" : "-" + label);
		Path dir = root(source.getServer()).resolve(id);
		Run r = new Run(id, text.trim(), family + ":" + what, label, dir, source, subject);
		String problem;
		boolean passing = eclipse, withHud = hudOn, cave = caveToo, unturned = unturnedSky;
		int length = ticks;
		Integer turn = angle;
		double from = far;
		try {
			if (family.equals("compare")) {
				problem = what.equals("biome") ? planCompare(r, planets, source.getServer(), target, cave) : "compare:" + what + " is not a run (biome)";
			} else problem = switch (what) {
				case "star" -> passing ? planEclipse(r, planets, space, subject, target, length)
						: planStar(r, planets, space, subject, target, turn, length, withHud, from);
				case "sky" -> planSky(r, planets, space, target, unturned);
				case "sight" -> planSight(r, planets, space, target);
				case "fly" -> planFly(r, planets, space, subject, target, length);
				case "life" -> planLife(r, planets, source.getServer(), target);
				case "dump" -> planDump(r, source.getServer(), target);
				case "day" -> planDay(r, planets, source.getServer(), target);
				case "corpse" -> planCorpse(r, planets, source.getServer(), target);
				case "corpseland" -> planCorpseLand(r, planets, source.getServer(), target);
				case "unrest" -> planUnrest(r, planets, source.getServer(), target);
				case "hall" -> planHall(r, planets, source.getServer(), target);
				case "seat" -> planSeat(r, planets, source.getServer(), subject, target);
				case "keeper" -> planKeeper(r, planets, source.getServer(), subject, target);
				case "powers" -> planPowers(r, planets, source.getServer(), subject, target);
				case "rite" -> planRite(r, planets, source.getServer(), subject, target);
				case "plate" -> planPlate(r, planets, source.getServer(), subject, target);
				case "gap" -> planGap(r, source.getServer(), subject);
				default -> "astral:" + what + " is not a run (star, sky, sight, fly, life, dump, day, corpse, corpseland, unrest, hall, seat, keeper, powers, rite, plate)";
			};
		} catch (RuntimeException e) {
			problem = e.getMessage();
		}
		if (problem != null) {
			source.sendFailure(Component.literal("vfxcapture: " + problem));
			return 0;
		}
		try {
			Files.createDirectories(dir);
		} catch (IOException e) {
			source.sendFailure(Component.literal("vfxcapture: can't make " + dir + ": " + e.getMessage()));
			return 0;
		}
		stage(r, subject);
		r.json.addProperty("server", r.server.getServerVersion());
		r.json.addProperty("subject", subject.getGameProfile().getName());
		run = r;
		source.sendSuccess(() -> Component.literal("Capturing " + r.text + " into " + dir), false);
		DefyingTheHeavens.LOGGER.info("[DTH-VFX] run {} begins: {} ({} steps)", r.id, r.text, r.steps.size());
		return 1;
	}

	/** The folder runs are written in, as VfxCapture's: -Ddth.vfx.dir, else vfx-captures beside the game. */
	private static Path root(MinecraftServer server) {
		String dir = System.getProperty("dth.vfx.dir");
		return dir != null && !dir.isBlank() ? Path.of(dir) : server.getServerDirectory().toPath().resolve("vfx-captures");
	}

	/** The subject made a spectator, and spectators loading no chunks, for the run; both put back after, the subject where it stood. */
	private static void stage(Run r, ServerPlayer s) {
		ServerLevel home = s.serverLevel();
		Vec3 at = s.position();
		float yaw = s.getYRot(), pitch = s.getXRot();
		GameType mode = s.gameMode.getGameModeForPlayer();
		GameRules.BooleanValue generate = r.server.getGameRules().getRule(GameRules.RULE_SPECTATORSGENERATECHUNKS);
		boolean generated = generate.get();
		generate.set(false, r.server);
		r.restores.add(() -> generate.set(generated, r.server));
		s.setGameMode(GameType.SPECTATOR);
		r.restores.add(() -> {
			ServerPlayer p = r.subject();
			if (p == null) return;
			p.teleportTo(home, at.x, at.y, at.z, yaw, pitch);
			AstralRealm.teleported(p);
			p.setGameMode(mode);
		});
		r.json.addProperty("subjectMode", mode.getName());
		r.json.addProperty("subjectWorld", home.dimension().location().toString());
	}

	// --- astral:star ---

	private static String planStar(Run r, AstralPlanets planets, ServerLevel space, ServerPlayer subject, String target, Integer angle, int ticks,
			boolean hud, double far) {
		AstralPlanets.Star star;
		if (target.equals("nearest")) {
			star = subject.level().dimension() == ModDimensions.ASTRAL_VOID ? planets.nearestStar(subject.getEyePosition()) : planets.star(0);
		} else {
			try {
				star = planets.star(Integer.parseInt(target));
			} catch (NumberFormatException e) {
				return "astral:star takes a star's index or 'nearest'";
			}
		}
		if (star == null) return "no star " + target;
		Vec3 out = clearWay(planets, star, far);
		if (out == null) return "no clear way in to " + star.name() + " (planets or another star's heat on every line tried)";
		double near = star.radius() * STAR_NEAR;
		JsonObject t = new JsonObject();
		t.addProperty("index", star.index());
		t.addProperty("name", star.name());
		t.add("pos", vec(star.pos()));
		t.addProperty("radius", star.radius());
		t.addProperty("colour", String.format(Locale.ROOT, "%06X", star.colour() & 0xFFFFFF));
		t.add("out", vec(out));
		t.addProperty("far", far);
		t.addProperty("near", near);
		t.addProperty("ticks", ticks);
		r.astral.add("star", t);
		r.astral.add("stars", starsNear(planets, star.pos(), far * 2.5));
		r.astral.add("planets", planetsNear(planets, star.pos(), far * 1.5));
		List<Integer> angles = angle != null ? List.of(angle) : List.of(0, 45, 80);
		for (int a : angles) {
			// The aim: the way to the star, turned about the upright by the view's angle (the star then lies that far to one side).
			Vec3 toStar = out.scale(-1);
			Vec3 aim = turned(toStar, Math.toRadians(a));
			float yaw = yawOf(aim), pitch = pitchOf(aim);
			String name = "angle" + a;
			double offAxis = Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, aim.dot(toStar)))));
			int[] k = {0};
			r.add("place " + name, () -> {
				Vec3 eye = star.pos().add(out.scale(far));
				place(r, space, eye, yaw, pitch);
				return SETTLE;
			});
			r.add("begin " + name, () -> {
				begin(r, name, yaw, pitch, hud);
				r.view.addProperty("angle", a);
				r.view.addProperty("offAxis", Math.round(offAxis * 100) / 100.0);
				mark(r, "approach");
				return LEAD - 1; // the first place is set the tick before the recorder's first frame
			});
			r.poll("approach " + name, ticks + 2, () -> {
				int i = k[0]++;
				if (i >= ticks) return 0;
				double d = far * Math.pow(near / far, ticks == 1 ? 1 : i / (double) (ticks - 1));
				Vec3 eye = star.pos().add(out.scale(d));
				place(r, space, eye, yaw, pitch);
				JsonArray row = new JsonArray();
				row.add(r.now() + 1);
				row.add(eye.x);
				row.add(eye.y);
				row.add(eye.z);
				row.add(yaw);
				row.add(pitch);
				row.add(d);
				r.way.add(row);
				return -1;
			});
			r.add("hold " + name, () -> 3);
			r.add("end " + name, () -> {
				end(r);
				return 10;
			});
		}
		return null;
	}

	/**
	 * {@code astral:star:<i> eclipse}: one of the star's planets passes across its face. The eye stands beyond the planet on the line from
	 * the star through it, where the planet looks as large as the star, and is carried sideways across the line over the run, looking at
	 * the star; the planet's disc crosses the star's. One view, "eclipse".
	 */
	private static String planEclipse(Run r, AstralPlanets planets, ServerLevel space, ServerPlayer subject, String target, int ticks) {
		AstralPlanets.Star star = target.equals("nearest")
				? (subject.level().dimension() == ModDimensions.ASTRAL_VOID ? planets.nearestStar(subject.getEyePosition()) : planets.star(0))
				: planets.star(Integer.parseInt(target));
		if (star == null) return "no star " + target;
		AstralPlanets.Planet best = null;
		for (AstralPlanets.Planet p : planets.planets()) {
			if (p.system() != star.index() || p.parent() >= 0 || p.radius() >= star.radius() * 0.8) continue;
			if (best == null || p.pos().distanceTo(star.pos()) < best.pos().distanceTo(star.pos())) best = p;
		}
		if (best == null) return "no planet of " + star.name() + " small enough to pass across it";
		AstralPlanets.Planet planet = best;
		Vec3 line = planet.pos().subtract(star.pos());
		double gap = line.length();
		Vec3 dir = line.scale(1 / gap);
		// Beyond the planet, where it and the star look the same size: x = Rp * D / (Rs - Rp).
		double x = Math.max(planet.atmosphere() * 1.6, planet.radius() * gap / (star.radius() - planet.radius()));
		Vec3 middle = planet.pos().add(dir.scale(x));
		Vec3 side = dir.cross(new Vec3(0, 1, 0)).normalize();
		// Swept far enough sideways that the planet's disc starts and ends clear of the star's.
		double angle = star.radius() / (gap + x) + planet.radius() / x;
		double sweep = 1.25 * angle / (1 / x - 1 / (gap + x));
		Vec3 toStar = star.pos().subtract(middle).normalize();
		float yaw = yawOf(toStar), pitch = pitchOf(toStar);
		JsonObject t = new JsonObject();
		t.addProperty("index", star.index());
		t.addProperty("name", star.name());
		t.add("pos", vec(star.pos()));
		t.addProperty("radius", star.radius());
		t.addProperty("colour", String.format(Locale.ROOT, "%06X", star.colour() & 0xFFFFFF));
		t.addProperty("planet", planet.index());
		t.add("planetPos", vec(planet.pos()));
		t.addProperty("planetRadius", planet.radius());
		t.addProperty("sweep", sweep);
		r.astral.add("eclipse", t);
		r.astral.add("stars", starsNear(planets, star.pos(), STAR_FAR * 2.5));
		r.astral.add("planets", planetsNear(planets, star.pos(), STAR_FAR * 1.5));
		int[] k = {0};
		r.add("place eclipse", () -> {
			place(r, space, middle.add(side.scale(-sweep)), yaw, pitch);
			return SETTLE;
		});
		r.add("begin eclipse", () -> {
			begin(r, "eclipse", yaw, pitch);
			mark(r, "sweep");
			return LEAD - 1;
		});
		r.poll("sweep eclipse", ticks + 2, () -> {
			int i = k[0]++;
			if (i >= ticks) return 0;
			Vec3 eye = middle.add(side.scale(-sweep + 2 * sweep * i / (double) Math.max(1, ticks - 1)));
			place(r, space, eye, yaw, pitch);
			JsonArray row = new JsonArray();
			row.add(r.now() + 1);
			row.add(eye.x);
			row.add(eye.y);
			row.add(eye.z);
			row.add(yaw);
			row.add(pitch);
			row.add(eye.distanceTo(star.pos()));
			r.way.add(row);
			return -1;
		});
		r.add("hold eclipse", () -> 3);
		r.add("end eclipse", () -> {
			end(r);
			return 10;
		});
		return null;
	}

	/**
	 * A way in to {@code star} that no planet's air, and no other star's heat, lies across: a unit vector out from it, or null. Tried from
	 * just above the system's plane round it, then higher and lower.
	 */
	private static Vec3 clearWay(AstralPlanets planets, AstralPlanets.Star star, double far) {
		double near = star.radius() * STAR_NEAR * 0.98;
		for (double elevation : new double[] {8, 20, -12, 32, -28}) {
			for (int azimuth = 0; azimuth < 360; azimuth += 15) {
				double e = Math.toRadians(elevation), a = Math.toRadians(azimuth);
				Vec3 dir = new Vec3(Math.cos(e) * Math.cos(a), Math.sin(e), Math.cos(e) * Math.sin(a));
				Vec3 from = star.pos().add(dir.scale(far)), to = star.pos().add(dir.scale(near));
				if (planets.atmosphereAlong(from, to) != null) continue;
				if (planets.atmosphereAt(from, 400) != null || planets.atmosphereAt(to, 400) != null) continue;
				// Nor any planet across the star's face as seen from the way: its size is measured frame by frame (an eclipse is its own run).
				boolean across = false;
				for (AstralPlanets.Planet p : planets.planets()) {
					Vec3 off = p.pos().subtract(star.pos());
					double along = off.dot(dir);
					if (along > 0 && along < far && off.subtract(dir.scale(along)).length() < star.radius() * 1.3 + p.radius() * 1.2) {
						across = true;
						break;
					}
				}
				if (across) continue;
				boolean hot = false;
				for (int i = 0; i <= 40 && !hot; i++) {
					AstralPlanets.Star s = planets.starNear(from.add(to.subtract(from).scale(i / 40.0)), AstralRealm.STAR_HEAT * 1.2);
					hot = s != null && s.index() != star.index();
				}
				if (!hot) return dir;
			}
		}
		return null;
	}

	// --- astral:sky ---

	private static String planSky(Run r, AstralPlanets planets, ServerLevel space, String target, boolean unturned) {
		if (unturned) {
			// The world's day held where the Overworld lies as it did before the planets turned (PlanetDay#frame its own axes: noon at the
			// longitude its star stands over in space's), so its look can be set beside the painter's own light (PlanetDraw#devPaintedLight).
			MinecraftServer server = space.getServer();
			r.add("unturned", () -> {
				GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
				boolean cycled = cycle.get();
				long time = server.overworld().getDayTime();
				cycle.set(false, server);
				long day = unturnedDay(planets, planets.overworld(), time);
				server.overworld().setDayTime(day);
				r.astral.addProperty("unturnedWorldDay", day);
				r.restores.add(() -> {
					server.overworld().setDayTime(time);
					cycle.set(cycled, server);
				});
				return DAY_SET_TICKS;
			});
		}
		Vec3 eye;
		AstralPlanets.Planet home = planets.overworld();
		AstralPlanets.Star sun = planets.star(0);
		switch (target) {
			case "orbit" -> {
				// Off to the side of the Overworld from its sun: the planet in one face, the sun in another.
				Vec3 toSun = sun.pos().subtract(home.pos()).normalize();
				Vec3 side = toSun.cross(new Vec3(0, 1, 0)).normalize();
				eye = home.pos().add(side.scale(ORBIT)).add(0, 120, 0);
			}
			case "deep" -> {
				// Out and a little up (space is a ball: no plane to keep to), then nudged clear of any system's heat.
				Vec3 dir = new Vec3(Math.cos(0.7) * Math.cos(0.4), Math.sin(0.4), Math.sin(0.7) * Math.cos(0.4));
				eye = home.pos().add(dir.scale(DEEP));
				for (int i = 0; i < 24 && planets.starNear(eye, 3.5) != null; i++) eye = eye.add(3000, 0, 0);
			}
			case "top", "bottom" -> {
				// Space's highest and lowest reach, just inside its bound straight above (below) its middle: the shader pack's heights.
				eye = AstralPlanets.SPACE_CENTRE.add(0, (target.equals("top") ? 1 : -1) * (AstralPlanets.SPACE_RADIUS - 3000), 0);
				for (int i = 0; i < 24 && planets.starNear(eye, 3.5) != null; i++) eye = eye.add(3000, 0, 0);
			}
			default -> {
				return "astral:sky takes orbit, deep, top or bottom";
			}
		}
		if (planets.atmosphereAt(eye, 200) != null) return "the sky's place is in a planet's air";
		Vec3 at = eye;
		JsonObject s = new JsonObject();
		s.addProperty("place", target);
		s.add("eye", vec(at));
		r.astral.add("sky", s);
		r.astral.add("stars", starsNear(planets, at, Double.MAX_VALUE));
		// Every planet: a far one drawn as a dot is a real body, not the backdrop (the sky check masks them all).
		r.astral.add("planets", planetsNear(planets, at, Double.MAX_VALUE));
		r.add("place sky", () -> {
			place(r, space, at, 0, 0);
			return SETTLE;
		});
		String[] faces = {"face-pz", "face-nx", "face-nz", "face-px", "face-py", "face-ny"};
		float[][] aims = {{0, 0}, {90, 0}, {180, 0}, {-90, 0}, {0, -90}, {0, 90}};
		for (int i = 0; i < faces.length; i++) {
			String name = faces[i];
			float yaw = aims[i][0], pitch = aims[i][1];
			hold(r, space, at, name, yaw, pitch, FACE_TICKS);
		}
		for (int i = 0; i < TURN_STEPS; i++) {
			int degrees = i * 360 / TURN_STEPS;
			hold(r, space, at, String.format(Locale.ROOT, "turn-%03d", degrees), degrees, 0, TURN_TICKS);
		}
		return null;
	}

	// --- astral:sight ---

	/**
	 * {@code astral:sight:<star index|nearest|up|down>}: Star Sight and a course, the HUD on. From inside the Overworld's system, a while
	 * looking at that star (its marker comes after 0.3 s), the course key pressed on it (the harness's "[DTH-COURSE]"), then looking away
	 * (the course's arrow at the screen's edge), then looking at the Overworld (a planet's marker). "nearest": the star nearest Taiyang.
	 * "up" ("down"): the star nearest home with a clear way straight down (up) from it, looked at from {@link #SIGHT_UPRIGHT} below (above),
	 * straight up (down), and turned from it toward the horizon (space all around, 2026-11-24: picking overhead and underfoot).
	 */
	private static String planSight(Run r, AstralPlanets planets, ServerLevel space, String target) {
		AstralPlanets.Star home = planets.star(0);
		boolean upright = target.equals("up") || target.equals("down");
		AstralPlanets.Star star = null;
		Vec3 place = null;
		if (upright) {
			Vec3 dir = new Vec3(0, target.equals("up") ? 1 : -1, 0);
			List<AstralPlanets.Star> byHome = new ArrayList<>(planets.stars());
			byHome.sort(java.util.Comparator.comparingDouble(s -> s.pos().distanceTo(home.pos())));
			for (AstralPlanets.Star s : byHome) {
				if (s.index() == 0) continue;
				Vec3 at = s.pos().subtract(dir.scale(SIGHT_UPRIGHT));
				if (clearLine(planets, at, s.pos().subtract(dir.scale(s.radius() * 3)), s)) {
					star = s;
					place = at;
					break;
				}
			}
			if (star == null) return "no star with a clear way " + target + " to it";
		} else {
			if (target.equals("nearest")) {
				for (AstralPlanets.Star s : planets.stars()) {
					if (s.index() == 0) continue;
					if (star == null || s.pos().distanceTo(home.pos()) < star.pos().distanceTo(home.pos())) star = s;
				}
			} else {
				star = planets.star(Integer.parseInt(target));
			}
			if (star == null) return "no star " + target;
			// In the home system, off its plane, clear of every planet's air.
			place = home.pos().add(0, 2500, 0).add(home.pos().subtract(planets.overworld().pos()).normalize().scale(-2500));
			if (planets.atmosphereAt(place, 300) != null) place = place.add(0, 1500, 0);
		}
		AstralPlanets.Star picked = star;
		Vec3 eye = place;
		Vec3 toStar = star.pos().subtract(eye).normalize(), toHome = planets.overworld().pos().subtract(eye).normalize();
		float yaw = upright ? 0 : yawOf(toStar), pitch = upright ? (target.equals("up") ? -90 : 90) : pitchOf(toStar);
		Vec3 away = upright ? tilted(toStar, Math.toRadians(140)) : turned(toStar, Math.toRadians(140));
		JsonObject s = new JsonObject();
		s.addProperty("star", picked.index());
		s.addProperty("name", picked.name());
		s.addProperty("way", target);
		s.add("eye", vec(eye));
		r.astral.add("sight", s);
		r.astral.add("stars", starsNear(planets, eye, Double.MAX_VALUE));
		r.astral.add("planets", planetsNear(planets, eye, 40_000));
		r.add("place sight", () -> {
			place(r, space, eye, yaw, pitch);
			return SETTLE;
		});
		r.add("begin sight-star", () -> {
			place(r, space, eye, yaw, pitch);
			begin(r, "sight-star", yaw, pitch, true);
			return LEAD + 50;
		});
		r.add("course", () -> {
			ServerPlayer p = r.subject();
			if (p != null) p.sendSystemMessage(Component.literal("[DTH-COURSE] " + p.getGameProfile().getName()));
			mark(r, "course");
			return 30;
		});
		r.add("end sight-star", () -> {
			end(r);
			return 3;
		});
		// The course's own bracket while looking elsewhere: the star 25° off the view's middle, on screen (round 2's visual review: no
		// frame showed it), then turned away (its mark at the screen's edge). Looking straight up or down, turned toward the horizon.
		Vec3 aside = upright ? tilted(toStar, Math.toRadians(25)) : turned(toStar, Math.toRadians(25));
		hold(r, space, eye, "course-aside", yawOf(aside), pitchOf(aside), 40, true);
		hold(r, space, eye, "course-away", yawOf(away), pitchOf(away), 40, true);
		hold(r, space, eye, "sight-planet", yawOf(toHome), pitchOf(toHome), 50, true);
		return null;
	}

	// --- astral:life (Part D) ---

	/** How far the life run looks for its structure (placement regions round its place, as /locate counts them). */
	private static final int LIFE_REGIONS = 16;
	/** The flyover: from this far south of the structure's middle to this far north (blocks), over this many ticks. */
	private static final int FLY_HALF = 160, FLY_END = 40, FLY_TICKS = 200;
	/** The near camera's height over the ground and its pitch (degrees down). */
	private static final int LOW_UP = 8;
	private static final float LOW_PITCH = 8;
	/** Each life view held this long (ticks; round 1: at 40 the far edge of a view sometimes wasn't drawn yet in its last frame). */
	private static final int LIFE_TICKS = 80;
	/**
	 * How far out along a way the near camera stands (blocks from the plaza): within the grounds, which their sect keeps clear of the wild's
	 * trees (round 2: outside, among them, it saw leaves). The ways' own views stand by their gates (gateStand).
	 */
	private static final int NEAR_AXIS = 36;
	/** How far in toward the plaza the near camera ({@link #NEAR_AXIS}) may step to stand clear of leaves. */
	private static final int NEAR_LEAST = 16;

	/** The point {@code out} from {@code core} on its {@code side}th way: north, south, east, west. */
	private static BlockPos axisPoint(BlockPos core, int side, int out) {
		return switch (side) {
			case 0 -> core.offset(0, 0, -out);
			case 1 -> core.offset(0, 0, out);
			case 2 -> core.offset(out, 0, 0);
			default -> core.offset(-out, 0, 0);
		};
	}

	/**
	 * The first free block over column (x, z) by {@code type}, as the eye sees it: through a formation's barrier, whose cells are invisible
	 * but block motion, so the heightmaps stand on its dome (round 2's last take: the near camera stood on a sect's dome some 50 blocks
	 * over its ways, the camera "64 up" 117 over its plaza, and the checker's mask took the dome for land). A cell holding water or lava
	 * shows it, and counts as it.
	 */
	static int seenTop(ServerLevel level, Heightmap.Types type, int x, int z) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, level.getHeight(type, x, z) - 1, z);
		while (pos.getY() >= level.getMinBuildHeight()) {
			BlockState state = level.getBlockState(pos);
			boolean unseen = state.getFluidState().isEmpty() && (state.getBlock() instanceof SectBarrierBlock || state.getBlock() instanceof TrialBarrierBlock
					|| state.is(net.minecraft.world.level.block.Blocks.BARRIER));
			if (!unseen && type.isOpaque().test(state)) break;
			pos.move(net.minecraft.core.Direction.DOWN);
		}
		return pos.getY() + 1;
	}

	/**
	 * A camera on a way: 6 over its ground (the top without leaves there), and over any leaves standing on it (round 2's first take: under a
	 * tree's crown it saw nothing but leaves); both as the eye sees them ({@link #seenTop}).
	 */
	private static Vec3 wayEye(ServerLevel level, BlockPos at) {
		int ground = seenTop(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ());
		int crown = seenTop(level, Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ());
		return new Vec3(at.getX() + 0.5, Math.max(ground + 6, crown + 1), at.getZ() + 0.5);
	}

	/**
	 * Where on the {@code side}th way from {@code core} a camera stands: {@code out} blocks from the plaza, else the first column in from
	 * there (to {@code least}) clear of leaves ({@link #clearAt}; round 2: from over a tree's crown, a crystal sect's east way's view saw
	 * the crown and not the way); else {@code out} after all.
	 */
	private static BlockPos wayPlace(ServerLevel level, BlockPos core, int side, int out, int least) {
		for (int d = out; d >= least; d -= 2) {
			BlockPos at = axisPoint(core, side, d);
			if (clearAt(level, at)) return at;
		}
		return axisPoint(core, side, out);
	}

	/**
	 * Where a way's camera stands: on the way, 4 blocks inside the middle of its {@code gate} toward the plaza at {@code core}, or the
	 * first place in from there clear of leaves ({@link #clearAt}), at most 12 in; else 4 in.
	 */
	private static BlockPos gateStand(ServerLevel level, BlockPos core, net.minecraft.world.level.levelgen.structure.BoundingBox gate) {
		double gx = (gate.minX() + gate.maxX()) / 2.0 + 0.5, gz = (gate.minZ() + gate.maxZ()) / 2.0 + 0.5;
		double dx = core.getX() + 0.5 - gx, dz = core.getZ() + 0.5 - gz, d = Math.max(1, Math.hypot(dx, dz));
		BlockPos first = null;
		for (int in = 4; in <= 12; in += 2) {
			BlockPos at = BlockPos.containing(gx + dx / d * in, 0, gz + dz / d * in);
			if (first == null) first = at;
			if (clearAt(level, at)) return at;
		}
		return first;
	}

	/** Whether a camera 6 over column {@code at}'s ground stands clear: nothing over its column or the eight beside it above 4 over that ground. */
	private static boolean clearAt(ServerLevel level, BlockPos at) {
		int ground = seenTop(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ());
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (seenTop(level, Heightmap.Types.MOTION_BLOCKING, at.getX() + dx, at.getZ() + dz) > ground + 4) return false;
			}
		}
		return true;
	}

	/**
	 * Of the four ways' camera places round {@code core} (wayPlace, {@code out} from it), the one with the clearest line in: the least that
	 * stands over its eye (wayEye) along the line toward the plaza, from 8 blocks in to 4 short of the plaza's middle, at most 40 (the top,
	 * leaves and all, every 4 blocks).
	 */
	private static BlockPos openWay(ServerLevel level, BlockPos core, int out) {
		BlockPos best = null;
		int least = Integer.MAX_VALUE;
		for (int side = 0; side < 4; side++) {
			BlockPos at = wayPlace(level, core, side, out, NEAR_LEAST);
			Vec3 eye = wayEye(level, at);
			double dx = core.getX() - at.getX(), dz = core.getZ() - at.getZ(), d = Math.max(1, Math.hypot(dx, dz));
			int over = 0;
			for (int s = 8; s <= Math.min(40, d - 4); s += 4) {
				int px = (int) Math.floor(at.getX() + dx / d * s), pz = (int) Math.floor(at.getZ() + dz / d * s);
				over = Math.max(over, seenTop(level, Heightmap.Types.MOTION_BLOCKING, px, pz) - (int) eye.y);
			}
			if (over < least) {
				least = over;
				best = at;
			}
		}
		return best;
	}

	/** {@link #compareView} for the life run: held {@link #LIFE_TICKS}; no view at all where its place is null (a gate the structure hasn't). */
	private static void lifeView(Run r, ServerLevel level, java.util.function.Supplier<Vec3> at, java.util.function.Supplier<Float> yaw, String name, float pitch) {
		r.add("begin " + name, () -> {
			Vec3 eye = at.get();
			if (eye == null) return 0;
			float way = yaw.get();
			place(r, level, eye, way, pitch);
			begin(r, name, way, pitch);
			JsonArray row = new JsonArray();
			row.add(r.now() + LEAD);
			row.add(eye.x);
			row.add(eye.y);
			row.add(eye.z);
			row.add(way);
			row.add(pitch);
			row.add(0);
			r.way.add(row);
			return LEAD + LIFE_TICKS;
		});
		r.add("end " + name, () -> {
			if (r.view != null) end(r);
			return 3;
		});
	}

	/**
	 * {@code astral:life:<sect|clan|village>:<kind>} (the brief's §10, Part D): that structure in the Overworld and on the habitable world
	 * of {@code kind} nearest home, as /locate finds it (the planet's nearest a place at 30° north on its land; the Overworld's paired with
	 * it: in its biome, a sect of its path, from 3,000 blocks out), each made round it ({@link #COMPARE_REACH} chunks each way, its sect
	 * founded as its core first ticks) and held at noon. The same cameras at both: from 200 blocks up (60° down; under the world's top, so
	 * some 150 over a high one) and from 64 up (30° down), each south of its middle looking north at it; near and low, a sect's or a den's
	 * from {@link #NEAR_AXIS} out along its clearest way, 6 up, looking in, a village's {@link #LOW_UP} over the ground 48 to 96 blocks south;
	 * then on the planet each way from just inside its gate (gateStand) and a flyover from 200 up, {@link #FLY_HALF} blocks south of it to {@link #FLY_END}
	 * north over {@link #FLY_TICKS} ticks. The views are named as compare:biome's ({@code overworld-top}, {@code planet-top}, ...), with each place's
	 * heights, so AstralCheck's blind sheet takes them.
	 */
	private static String planLife(Run r, AstralPlanets planets, MinecraftServer server, String target) {
		String[] parts = target.split(":");
		if (parts.length != 2) return "astral:life takes <sect|clan|village>:<kind>";
		String what = parts[0];
		AstralPlanets.Kind kind = java.util.Arrays.stream(AstralPlanets.Kind.values()).filter(k -> k.getId().equals(parts[1])).findFirst().orElse(null);
		if (kind == null) return "no planet kind " + parts[1];
		ServerLevel overworld = server.overworld(), lands = server.getLevel(ModDimensions.ASTRAL_SURFACES);
		if (lands == null) return "no planets' lands";
		Registry<Structure> structures = server.registryAccess().registryOrThrow(Registries.STRUCTURE);
		HolderSet<Structure> onPlanet, inOverworld;
		switch (what) {
			case "sect" -> {
				onPlanet = HolderSet.direct(structures.getHolderOrThrow(ModStructures.SECT_PLANET));
				inOverworld = HolderSet.direct(structures.getHolderOrThrow(ModStructures.SECT));
			}
			case "clan" -> {
				onPlanet = HolderSet.direct(structures.getHolderOrThrow(ModStructures.DEMON_CLAN_PLANET));
				inOverworld = HolderSet.direct(structures.getHolderOrThrow(ModStructures.DEMON_CLAN));
			}
			case "village" -> {
				onPlanet = structures.getTag(net.minecraft.tags.StructureTags.VILLAGE).map(t -> (HolderSet<Structure>) t).orElse(null);
				inOverworld = onPlanet;
			}
			default -> {
				return "astral:life takes sect, clan or village";
			}
		}
		if (onPlanet == null) return "no villages";
		Vec3 home = planets.overworld().pos();
		AstralPlanets.Planet planet = null;
		for (AstralPlanets.Planet p : planets.planets()) {
			if (p.kind() != kind || p.parent() >= 0 || !PlanetLife.habitable(p)) continue;
			if (planet == null || p.pos().distanceToSqr(home) < planet.pos().distanceToSqr(home)) planet = p;
		}
		if (planet == null) return "no habitable " + kind.getId() + " world";
		BlockPos from = new BlockPos(planet.landX(), 64, planet.landZ() - (int) (30 / 180.0 * AstralPlanets.LAND_RADIUS));
		var found = lands.getChunkSource().getGenerator().findNearestMapStructure(lands, onPlanet, from, LIFE_REGIONS, false);
		if (found == null) return "no " + what + " near 30° north on " + planet.name() + " (" + kind.getId() + ")";
		// The Overworld's like it (round 1's visual review: pair like with like): near places of the planet's one's biome, of its path where it's
		// a sect (below).
		BlockPos plFound = found.getFirst();
		int plGround = lands.getChunkSource().getGenerator().getBaseHeight(plFound.getX(), plFound.getZ(), Heightmap.Types.WORLD_SURFACE_WG, lands,
				lands.getChunkSource().randomState());
		Holder<Biome> plBiome = lands.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(QuartPos.fromBlock(plFound.getX()), QuartPos.fromBlock(plGround),
				QuartPos.fromBlock(plFound.getZ()), lands.getChunkSource().randomState().sampler());
		// Round rings out from 3,000 blocks, up to eight places of that biome (sixteen for a sect, a ring's own point where none is near it):
		// the nearest structure to each, the best kept, each in the run's record (candidates). A sect: one of the planet's one's path first (its colours are its path's, drawn at random wherever it stands:
		// SectPalette; round 2's last take paired a neutral sect's teal roofs with a righteous one's dark tiles), then one standing in that
		// biome (its middle's ground's); else the first found (round 2: the nearest to one place of it stood in another biome).
		boolean sect = what.equals("sect");
		int plPath = sect ? sectPath(lands, found.getSecond(), plFound) : -1;
		BlockPos owFrom = new BlockPos(3000, 64, 0);
		Pair<BlockPos, Holder<Structure>> owFound = null;
		Pair<BlockPos, Holder<Biome>> owBiome = null;
		boolean sameBiome = false;
		int best = -1, owPath = -1, full = sect ? 3 : 1, tries = sect ? 16 : 8;
		JsonArray tried = new JsonArray();
		for (int k = 0; k < tries && best < full; k++) {
			double a = Math.PI * 2 * k / 8;
			int sx = (int) (Math.cos(a) * (3000 + 1500 * k)), sz = (int) (Math.sin(a) * (3000 + 1500 * k));
			Pair<BlockPos, Holder<Biome>> spot = overworld.getChunkSource().getGenerator().getBiomeSource().findBiomeHorizontal(sx, 64, sz, 3000, 32,
					b -> b.equals(plBiome), overworld.random, true, overworld.getChunkSource().randomState().sampler());
			if (spot == null && !sect) continue;
			BlockPos searched = spot != null ? spot.getFirst() : new BlockPos(sx, 64, sz);
			var near = overworld.getChunkSource().getGenerator().findNearestMapStructure(overworld, inOverworld, searched, LIFE_REGIONS, false);
			if (near == null) continue;
			BlockPos s = near.getFirst();
			int sy = overworld.getChunkSource().getGenerator().getBaseHeight(s.getX() + 8, s.getZ() + 8, Heightmap.Types.WORLD_SURFACE_WG, overworld,
					overworld.getChunkSource().randomState());
			boolean inBiome = overworld.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(QuartPos.fromBlock(s.getX() + 8), QuartPos.fromBlock(sy),
					QuartPos.fromBlock(s.getZ() + 8), overworld.getChunkSource().randomState().sampler()).equals(plBiome);
			int path = sect ? sectPath(overworld, near.getSecond(), s) : -1;
			int score = (inBiome ? 1 : 0) + (sect && path >= 0 && path == plPath ? 2 : 0);
			JsonObject one = new JsonObject();
			one.addProperty("searched", searched.toShortString() + (spot == null ? " (no such biome near)" : ""));
			one.addProperty("found", s.toShortString());
			one.addProperty("inThatBiome", inBiome);
			if (sect) one.addProperty("path", pathName(path));
			tried.add(one);
			if (score > best) {
				best = score;
				owFound = near;
				owBiome = spot;
				owFrom = searched;
				sameBiome = inBiome;
				owPath = path;
			}
		}
		if (owFound == null) owFound = overworld.getChunkSource().getGenerator().findNearestMapStructure(overworld, inOverworld, owFrom, LIFE_REGIONS, false);
		if (owFound == null) return "no " + what + " near " + owFrom.toShortString() + " in the Overworld";
		boolean pairedByBiome = sameBiome;

		JsonObject compare = new JsonObject(), owJson = new JsonObject(), planetJson = new JsonObject();
		compare.addProperty("life", what);
		compare.addProperty("kind", kind.getId());
		r.astral.add("compare", compare);
		owJson.addProperty("world", "overworld");
		owJson.addProperty("structure", owFound.getSecond().unwrapKey().map(k -> k.location().toString()).orElse("?"));
		owJson.addProperty("searchedFrom", owFrom.toShortString());
		owJson.addProperty("searchedNearBiome", plBiome.unwrapKey().map(k -> k.location().toString()).orElse("?") + (owBiome == null ? " (none found)" : ""));
		owJson.addProperty("standsInThatBiome", pairedByBiome);
		if (sect) {
			owJson.addProperty("path", pathName(owPath));
			owJson.addProperty("samePath", owPath >= 0 && owPath == plPath);
			planetJson.addProperty("path", pathName(plPath));
		}
		owJson.add("candidates", tried);
		planetJson.addProperty("world", "planet");
		planetJson.addProperty("planet", planet.index());
		planetJson.addProperty("name", planet.name());
		planetJson.addProperty("kind", planet.kind().getId());
		planetJson.addProperty("qi", planet.qi());
		planetJson.addProperty("lift", PlanetLife.lift(planet));
		planetJson.addProperty("madeNew", PlanetNoise.isNew(planet));
		planetJson.addProperty("structure", found.getSecond().unwrapKey().map(k -> k.location().toString()).orElse("?"));
		compare.add("overworld", owJson);
		compare.add("planet", planetJson);

		r.add("noon", () -> {
			GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
			boolean cycled = cycle.get();
			long time = overworld.getDayTime();
			cycle.set(false, server);
			overworld.setDayTime(6000);
			r.restores.add(() -> {
				overworld.setDayTime(time);
				cycle.set(cycled, server);
			});
			return 1;
		});
		lifePlace(r, overworld, owFound.getFirst(), "overworld", owJson, false);
		// Noon where the planet's structure stands: its land keeps its own hours (PlanetDay, 2026-11-28; the Overworld's noon is another hour there).
		atNoonOn(r, overworld, planet, found.getFirst().getX(), planetJson);
		lifePlace(r, lands, found.getFirst(), "planet", planetJson, true);
		return null;
	}

	/** The world's day time, held, set so it's noon on {@code planet}'s land at x of the surfaces (its own hour there: PlanetDay). */
	private static void atNoonOn(Run r, ServerLevel overworld, AstralPlanets.Planet planet, double x, JsonObject json) {
		r.add("noon on " + planet.name(), () -> {
			long day = worldDayFor(overworld.getDayTime(), planet, x, 6000);
			overworld.setDayTime(day);
			json.addProperty("worldDayAtItsNoon", day);
			return 30; // the clients told the time (every 20 ticks)
		});
	}

	/**
	 * The world's day time on the day of {@code now} at which it's {@code local} (a day time's hour: 6,000 noon, 18,000 midnight) on
	 * {@code planet}'s land at x of the surfaces (PlanetDay#dayTime; the Overworld's own hour on it).
	 */
	static long worldDayFor(long now, AstralPlanets.Planet planet, double x, long local) {
		return Math.floorDiv(now, PlanetDay.DAY) * PlanetDay.DAY + Math.floorMod(local - PlanetDay.dayTime(0, planet, x), PlanetDay.DAY);
	}

	// --- astral:day ---

	/** The day run's views are held this long (ticks), each after its world's day is set this long before (the clients are told every 20). */
	private static final int DAY_VIEW_TICKS = 20, DAY_SET_TICKS = 30;
	/** The land made round each of the day run's places on the ground (chunks each way). */
	private static final int DAY_REACH = 8;
	/** The day run's hours on the land (a day time's): dawn, morning, noon, afternoon, dusk and midnight. */
	private static final long[] DAY_HOURS = {23_200, 2_000, 6_000, 10_000, 12_600, 18_000};
	private static final String[] DAY_HOUR_NAMES = {"dawn", "morning", "noon", "afternoon", "dusk", "midnight"};

	/**
	 * {@code astral:day:<kind>} (2026-11-28, the user's word: the planets turn; PlanetDay): the world of that kind nearest home (not a
	 * moon), its day and night, the world's day held still for each view (the daylight cycle off, put back after):
	 * <ul>
	 *   <li>{@code orbit-side-<k>}: from space side on (square to the way to its star and to its axis, level with its equator, 2.6 of its
	 *   radii from its middle), six views a sixth of a day apart: its land turning under the line between its day and its night;</li>
	 *   <li>{@code orbit-night}, {@code orbit-day}: from space over its night side and over its day side (2.6 radii out, 25 degrees off the
	 *   line through its star and its middle, over its equator); then on the land under the middle of each view as the planet lies then
	 *   (PlanetDay#frame, as AstralRealm#landingColumn), its sky there: {@code night-east}, {@code night-up} (toward the south, 65 degrees
	 *   up), {@code night-west}, and the day's;</li>
	 *   <li>{@code <hour>-east|up|west}: on its equator under the day view, six hours of its day ({@link #DAY_HOURS});</li>
	 *   <li>{@code noon-0|45|70}: at its noon there, on the same meridian at the equator and 45 and 70 degrees north, looking south 40 degrees
	 *   up: its star lower toward the pole.</li>
	 * </ul>
	 * The places, each view's world day and the hour it is there go in the record's {@code day}.
	 */
	private static String planDay(Run r, AstralPlanets planets, MinecraftServer server, String target) {
		AstralPlanets.Kind kind = java.util.Arrays.stream(AstralPlanets.Kind.values()).filter(k -> k.getId().equals(target)).findFirst().orElse(null);
		if (kind == null) return "no planet kind " + target;
		ServerLevel overworld = server.overworld(), lands = server.getLevel(ModDimensions.ASTRAL_SURFACES), space = server.getLevel(ModDimensions.ASTRAL_VOID);
		if (lands == null || space == null) return "no planets' lands or space";
		// The world of that kind nearest home whose cameras in space stand clear of any other body's air and any star's heat (side on, on one
		// side or the other, and over its night and its day sides).
		Vec3 home = planets.overworld().pos();
		List<AstralPlanets.Planet> ofKind = new ArrayList<>();
		for (AstralPlanets.Planet p : planets.planets()) if (p.kind() == kind && p.parent() < 0) ofKind.add(p);
		ofKind.sort(java.util.Comparator.comparingDouble(p -> p.pos().distanceToSqr(home)));
		AstralPlanets.Planet found = null;
		Vec3 sideWay = null;
		search:
		for (AstralPlanets.Planet p : ofKind) {
			Vec3 s = PlanetDay.sun(planets, p), across = s.cross(PlanetDay.axis(planets, p, s));
			double o = p.radius() * 2.6, a = Math.toRadians(25);
			for (int sign : new int[] {1, -1}) {
				Vec3 e = across.scale(sign);
				Vec3[] eyes = {e, s.scale(-Math.cos(a)).add(e.scale(Math.sin(a))), s.scale(Math.cos(a)).add(e.scale(Math.sin(a)))};
				boolean clear = true;
				for (Vec3 eye : eyes) {
					Vec3 at = p.pos().add(eye.normalize().scale(o));
					AstralPlanets.Planet in = planets.atmosphereAt(at, 60);
					if (in != null && in != p || planets.starNear(at, AstralRealm.STAR_HEAT + 0.5) != null) clear = false;
				}
				if (clear) {
					found = p;
					sideWay = e;
					break search;
				}
			}
		}
		if (found == null) return "no " + kind.getId() + " world with room round it for the cameras";
		AstralPlanets.Planet world = found;
		Vec3 centre = world.pos(), sun = PlanetDay.sun(planets, world), pole = PlanetDay.axis(planets, world, sun), east = sideWay;
		double out = world.radius() * 2.6;
		JsonObject day = new JsonObject();
		day.addProperty("planet", world.index());
		day.addProperty("name", world.name());
		day.addProperty("kind", world.kind().getId());
		day.addProperty("system", world.system());
		day.addProperty("radius", world.radius());
		day.addProperty("start", PlanetDay.start(world));
		day.add("sun", vec(sun));
		day.add("pole", vec(pole));
		JsonArray views = new JsonArray();
		day.add("views", views);
		r.astral.add("day", day);

		long[] base = new long[1];
		r.add("still", () -> {
			GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
			boolean cycled = cycle.get();
			long time = overworld.getDayTime();
			cycle.set(false, server);
			base[0] = time;
			day.addProperty("worldDayBefore", time);
			r.restores.add(() -> {
				overworld.setDayTime(time);
				cycle.set(cycled, server);
			});
			return 1;
		});

		// Side on: its land turning under the line between its day and its night, a sixth of a day apart.
		Vec3 side = centre.add(east.scale(out));
		float sideYaw = yawOf(centre.subtract(side)), sidePitch = pitchOf(centre.subtract(side));
		r.add("settle side on", () -> {
			place(r, space, side, sideYaw, sidePitch);
			return SETTLE * 3; // its face painted, the sharpest last
		});
		for (int k = 0; k < 6; k++) {
			long ahead = k * PlanetDay.DAY / 6;
			String name = "orbit-side-" + k;
			dayAt(r, overworld, () -> base[0] + ahead, views, name, world, null);
			hold(r, space, side, name, sideYaw, sidePitch, DAY_VIEW_TICKS);
		}

		// Over its night side and its day side, then down on the land under the middle of each view as the planet lies then.
		int[][] columns = new int[2][];
		String[] sides = {"night", "day"};
		for (int i = 0; i < 2; i++) {
			int n = i;
			double a = Math.toRadians(25);
			Vec3 dir = sun.scale(n == 0 ? -Math.cos(a) : Math.cos(a)).add(east.scale(Math.sin(a))).normalize();
			Vec3 eye = centre.add(dir.scale(out));
			String name = "orbit-" + sides[n];
			dayAt(r, overworld, () -> base[0], views, name, world, null);
			hold(r, space, eye, name, yawOf(centre.subtract(eye)), pitchOf(centre.subtract(eye)), DAY_VIEW_TICKS);
			r.add("land under " + name, () -> {
				double[] land = PlanetTerrain.landUnder(PlanetDay.frame(planets, world, base[0]).toLand(dir));
				int x = Mth.floor(world.landX() + land[0]), z = Mth.floor(world.landZ() + land[1]);
				columns[n] = new int[] {x, z};
				JsonObject under = new JsonObject();
				under.addProperty("view", name);
				under.addProperty("x", x);
				under.addProperty("z", z);
				under.addProperty("hourThere", Math.floorMod(PlanetDay.dayTime(base[0], world, x + 0.5), PlanetDay.DAY));
				under.add("timings", make(lands, x, z, DAY_REACH));
				day.add("under-" + sides[n], under);
				ChunkPos middle = new ChunkPos(new BlockPos(x, 0, z));
				lands.getChunkSource().addRegionTicket(TicketType.FORCED, middle, DAY_REACH + 2, middle);
				r.restores.add(() -> lands.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, DAY_REACH + 2, middle));
				place(r, lands, groundEye(lands, x, z), -90, -8);
				return SETTLE * 2;
			});
			groundViews(r, lands, () -> columns[n], sides[n]);
		}

		// Six hours on its equator under the day view.
		for (int h = 0; h < DAY_HOURS.length; h++) {
			long local = DAY_HOURS[h];
			String hour = DAY_HOUR_NAMES[h];
			dayAt(r, overworld, () -> worldDayFor(base[0], world, columns[1][0] + 0.5, local), views, hour, world, () -> columns[1]);
			groundViews(r, lands, () -> columns[1], hour);
		}

		// Its noon on the same meridian at the equator and 45 and 70 degrees north, looking south 40 degrees up.
		int[] latitudes = {0, 45, 70};
		dayAt(r, overworld, () -> worldDayFor(base[0], world, columns[1][0] + 0.5, 6_000), views, "noon-0", world, () -> columns[1]);
		for (int lat : latitudes) {
			String name = "noon-" + lat;
			int[] at = new int[2];
			r.add("make " + name, () -> {
				at[0] = columns[1][0];
				at[1] = world.landZ() - (int) Math.round(AstralPlanets.LAND_POLE * lat / 90.0);
				if (lat > 0) {
					JsonObject made = new JsonObject();
					made.addProperty("x", at[0]);
					made.addProperty("z", at[1]);
					made.add("timings", make(lands, at[0], at[1], DAY_REACH));
					day.add(name, made);
					ChunkPos middle = new ChunkPos(new BlockPos(at[0], 0, at[1]));
					lands.getChunkSource().addRegionTicket(TicketType.FORCED, middle, DAY_REACH + 2, middle);
					r.restores.add(() -> lands.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, DAY_REACH + 2, middle));
				}
				place(r, lands, groundEye(lands, at[0], at[1]), 0, -40);
				return lat > 0 ? SETTLE * 2 : SETTLE;
			});
			dayView(r, lands, () -> groundEye(lands, at[0], at[1]), 0, -40, name);
		}
		return null;
	}

	// --- astral:corpse ---

	/** The corpse run's views are held this long (ticks: a few still frames), Star Sight's long enough for its dwell and fade. */
	private static final int CORPSE_VIEW_TICKS = 8, CORPSE_SIGHT_TICKS = 30;

	/**
	 * {@code astral:corpse:<all|kind>} (Part F, stage 1: the bodies in space): the corpse realm nearest home of each kind with a sun (or of
	 * the kind asked), and with "all" the nearest adrift. The world's day held still for each view (the daylight cycle off, put back
	 * after), as the corpse lies at that hour (AstralPlanets#corpseFace: its land at sunrise at day time 0, noon at 6,000):
	 * <ul>
	 *   <li>{@code <kind>-side-dawn|noon|dusk|midnight}: side on, 2.2 of its lengths out, square to its length and to the way to its star
	 *   (its length across the view, its star to one side): its land turning about its length (at dusk its land faces this way);</li>
	 *   <li>{@code <kind>-lit-noon}: from its star's side (35 degrees off the line to its star), its land lit from straight over it;</li>
	 *   <li>{@code <kind>-dark-midnight}: from behind it (60 degrees off the line away from its star), its night side, its land away;</li>
	 *   <li>{@code <kind>-far}, {@code <kind>-farther}: side on from 12 and 40 of its lengths (the crossfade by size);</li>
	 *   <li>{@code <kind>-sight}: side on from 4 of its lengths, the HUD shown, Star Sight on it.</li>
	 * </ul>
	 * Adrift ({@code adrift-...}, no star): the side views (from square to its length and to its land at day time 0) and the far ones.
	 * Every camera clear of every body's air, every star's heat and every other corpse's shield, on the other side if not, left out if
	 * neither (noted). The corpses and each view's place and hour go in the record's {@code corpses}.
	 */
	private static String planCorpse(Run r, AstralPlanets planets, MinecraftServer server, String target) {
		ServerLevel overworld = server.overworld(), space = server.getLevel(ModDimensions.ASTRAL_VOID);
		if (space == null) return "no space";
		Vec3 home = planets.overworld().pos();
		List<AstralPlanets.Corpse> byHome = new ArrayList<>(planets.corpses());
		byHome.sort(java.util.Comparator.comparingDouble(c -> c.pos().distanceToSqr(home)));
		boolean all = target.equals("all");
		List<AstralPlanets.Corpse> chosen = new ArrayList<>();
		java.util.Set<AstralPlanets.CorpseKind> kinds = java.util.EnumSet.noneOf(AstralPlanets.CorpseKind.class);
		for (AstralPlanets.Corpse c : byHome) {
			if (c.adrift() || kinds.contains(c.kind()) || !all && !c.kind().getId().equals(target)) continue;
			kinds.add(c.kind());
			chosen.add(c);
		}
		if (all) {
			for (AstralPlanets.Corpse c : byHome) {
				if (c.adrift()) {
					chosen.add(c);
					break;
				}
			}
		}
		if (chosen.isEmpty()) return "no corpse realm " + target + " (all, or a kind: finger, thigh, hand, ribs, spine, horn, wing)";
		JsonArray notes = new JsonArray();
		r.astral.add("corpses", notes);

		long[] base = new long[1];
		r.add("still", () -> {
			GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
			boolean cycled = cycle.get();
			long time = overworld.getDayTime();
			cycle.set(false, server);
			base[0] = Math.floorDiv(time, PlanetDay.DAY) * PlanetDay.DAY;
			r.astral.addProperty("worldDayBefore", time);
			r.restores.add(() -> {
				overworld.setDayTime(time);
				cycle.set(cycled, server);
			});
			return 1;
		});
		String[] hourNames = {"dawn", "noon", "dusk", "midnight"};
		for (AstralPlanets.Corpse c : chosen) {
			AstralPlanets.Star star = planets.star(c.system());
			Vec3 toSun = star == null ? null : star.pos().subtract(c.pos()).normalize();
			Vec3 side = c.axis().cross(toSun == null ? c.face() : toSun).normalize();
			double length = c.length();
			String tag = c.adrift() ? "adrift" : c.kind().getId();
			JsonObject note = new JsonObject();
			note.addProperty("index", c.index());
			note.addProperty("name", c.name());
			note.addProperty("kind", c.kind().getId());
			note.addProperty("system", c.system());
			note.addProperty("star", star == null ? "" : star.name());
			note.addProperty("length", length);
			note.addProperty("landLength", c.landLength());
			note.addProperty("shield", c.shield());
			note.addProperty("shieldAcross", c.shieldAcross());
			note.addProperty("law", c.law());
			note.addProperty("immortal", c.immortal());
			note.addProperty("unrest", c.unrest());
			note.addProperty("decay", c.decay());
			note.addProperty("homeDistance", c.pos().distanceTo(home));
			note.add("pos", vec(c.pos()));
			note.add("axis", vec(c.axis()));
			if (toSun != null) note.add("sun", vec(toSun));
			JsonArray views = new JsonArray();
			note.add("views", views);
			notes.add(note);
			// The views at each of its four hours (dawn, noon, dusk, midnight): {name, way out (side on as +1 or -1 of `side`, and how much
			// of the way to its star), lengths out, HUD}.
			List<List<Object[]>> byHour = new ArrayList<>();
			for (int h = 0; h < 4; h++) byHour.add(new ArrayList<>());
			for (int h = 0; h < 4; h++) byHour.get(h).add(new Object[] {tag + "-side-" + hourNames[h], 0.0, 2.2, false});
			if (toSun != null) {
				byHour.get(1).add(new Object[] {tag + "-lit-noon", Math.cos(Math.toRadians(35)), 2.2, false});
				byHour.get(3).add(new Object[] {tag + "-dark-midnight", -Math.cos(Math.toRadians(60)), 2.2, false});
				// Near, over its land (the brief's fly-in; round 1's review: at 2.2 lengths its cracks, rot and light couldn't be judged): at noon
				// its land faces its star, at midnight away (AstralPlanets#corpseFace).
				byHour.get(1).add(new Object[] {tag + "-near-noon", Math.cos(Math.toRadians(20)), 1.0, false});
				byHour.get(3).add(new Object[] {tag + "-near-midnight", -Math.cos(Math.toRadians(20)), 1.0, false});
			}
			byHour.get(1).add(new Object[] {tag + "-far", 0.0, 12.0, false});
			byHour.get(1).add(new Object[] {tag + "-farther", 0.0, 40.0, false});
			byHour.get(1).add(new Object[] {tag + "-sight", 0.0, 4.0, true});
			// Which side it's seen from: the first whose every camera is clear (one side for all its views, so they compare).
			double flip = 0;
			for (double sign : new double[] {1, -1}) {
				boolean clear = true;
				for (List<Object[]> views0 : byHour) {
					for (Object[] v : views0) {
						if (!corpseEyeClear(planets, corpseEye(c, side.scale(sign), toSun, (double) v[1], (double) v[2]), c)) clear = false;
					}
				}
				if (clear) {
					flip = sign;
					break;
				}
			}
			if (flip == 0) {
				note.addProperty("skipped", "no side with every camera clear of air, heat and other shields");
				continue;
			}
			Vec3 way = side.scale(flip);
			note.addProperty("side", flip);
			boolean[] first = {true};
			for (int h = 0; h < 4; h++) {
				long hour = h * PlanetDay.DAY / 4;
				String hourName = hourNames[h];
				r.add("hour " + hourName + " for " + tag, () -> {
					long t = base[0] + hour;
					overworld.setDayTime(t);
					JsonObject v = new JsonObject();
					v.addProperty("hour", hourName);
					v.addProperty("worldDay", t);
					v.add("face", vec(AstralPlanets.corpseFace(c, t)));
					views.add(v);
					return DAY_SET_TICKS;
				});
				for (Object[] v : byHour.get(h)) {
					String name = (String) v[0];
					Vec3 eye = corpseEye(c, way, toSun, (double) v[1], (double) v[2]);
					Vec3 look = c.pos().subtract(eye);
					float yaw = yawOf(look), pitch = pitchOf(look);
					if (first[0]) {
						first[0] = false;
						r.add("settle at " + tag, () -> {
							place(r, space, eye, yaw, pitch);
							return SETTLE;
						});
					}
					JsonObject seen = new JsonObject();
					seen.addProperty("view", name);
					seen.add("eye", vec(eye));
					seen.addProperty("lengthsOut", (double) v[2]);
					views.add(seen);
					hold(r, space, eye, name, yaw, pitch, (boolean) v[3] ? CORPSE_SIGHT_TICKS : CORPSE_VIEW_TICKS, (boolean) v[3]);
				}
			}
		}
		return null;
	}

	/** The land made round each of the corpse land run's places (chunks each way). */
	private static final int CORPSE_REACH = 6;

	/**
	 * {@code astral:corpseland:<kind|adrift>} (Part F, stages 2 and 3: a corpse's land under its shield): the corpse realm nearest home of
	 * that kind with a sun (or the nearest adrift), the world's day held still for each view (the daylight cycle off, put back after); the land
	 * made round each place first (its chunks' times in the record):
	 * <ul>
	 *   <li>{@code over}: high over its heart, under the lid, looking down along its length, at noon;</li>
	 *   <li>{@code ground-noon-east|up}, {@code ground-dusk-west}, {@code ground-night-east|up}: on the ground at its heart, its sky;</li>
	 *   <li>{@code edge-noon}, {@code edge-night}: at the land's edge (out from its heart across it), looking out and down: the cliffs and the
	 *   fragment's flank beneath, through the wall;</li>
	 *   <li>{@code gate-dawn} (open) and {@code gate-noon} (shut): under the gate's ring looking up;</li>
	 *   <li>{@code hollow}: over its first essence hollow, looking down into the bowl; {@code rot}: on its rot barrens nearest its heart.</li>
	 * </ul>
	 */
	private static String planCorpseLand(Run r, AstralPlanets planets, MinecraftServer server, String target) {
		ServerLevel overworld = server.overworld(), realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		if (realms == null) return "no corpse realms' lands";
		Vec3 home = planets.overworld().pos();
		boolean adrift = target.equals("adrift");
		AstralPlanets.Corpse c = null;
		for (AstralPlanets.Corpse k : planets.corpses()) {
			if (!CorpseLand.hasLand(k.index()) || k.adrift() != adrift || !adrift && !k.kind().getId().equals(target)) continue;
			if (c == null || k.pos().distanceToSqr(home) < c.pos().distanceToSqr(home)) c = k;
		}
		if (c == null) return "no corpse realm " + target + " with a land (a kind: finger, thigh, hand, ribs, spine, horn, wing; or adrift)";
		AstralPlanets.Corpse corpse = c;
		int[] heart = CorpseLand.heart(c);
		// Its edge: out from the heart across its length till past it, back in to 2 blocks in.
		double ez = heart[1];
		while (CorpseLand.depth(c, heart[0], ez) > 2) ez += 1;
		int[] edge = {heart[0], Mth.floor(ez)};
		int[] gate = CorpseLand.gate(c);
		CorpseLand.Hollow hollow = CorpseLand.hollows(c).isEmpty() ? null : CorpseLand.hollows(c).get(0);
		int[] rot = null;
		search:
		for (int ring = 64; ring <= 4000; ring += 64) {
			for (int k = 0; k < Math.max(8, ring / 32); k++) {
				double a = Math.PI * 2 * k / Math.max(8, ring / 32);
				int x = Mth.floor(heart[0] + Math.cos(a) * ring), z = Mth.floor(heart[1] + Math.sin(a) * ring);
				if (CorpseLand.at(x, z) == c && CorpseLand.depth(c, x, z) > 100 && CorpseLand.rot(c, x, z) > CorpseLand.ROT_FROM + 0.04) {
					rot = new int[] {x, z};
					break search;
				}
			}
		}
		JsonObject land = new JsonObject();
		land.addProperty("index", c.index());
		land.addProperty("name", c.name());
		land.addProperty("kind", c.kind().getId());
		land.addProperty("adrift", c.adrift());
		land.addProperty("landLength", c.landLength());
		land.addProperty("landX", CorpseLand.landX(c.index()));
		land.addProperty("landZ", CorpseLand.landZ(c.index()));
		land.add("heart", intPair(heart[0], heart[1]));
		land.add("edge", intPair(edge[0], edge[1]));
		land.add("gate", intPair(gate[0], gate[2]));
		if (hollow != null) land.add("hollow", intPair(hollow.x(), hollow.z()));
		if (rot != null) land.add("rot", intPair(rot[0], rot[1]));
		r.astral.add("corpseLand", land);

		long[] base = new long[1];
		r.add("still", () -> {
			GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
			boolean cycled = cycle.get();
			long time = overworld.getDayTime();
			cycle.set(false, server);
			base[0] = Math.floorDiv(time, PlanetDay.DAY) * PlanetDay.DAY;
			r.astral.addProperty("worldDayBefore", time);
			r.restores.add(() -> {
				overworld.setDayTime(time);
				cycle.set(cycled, server);
			});
			return 1;
		});
		java.util.Map<String, int[]> places = new java.util.LinkedHashMap<>();
		places.put("heart", heart);
		places.put("edge", edge);
		places.put("gate", new int[] {gate[0], gate[2]});
		if (hollow != null) places.put("hollow", new int[] {hollow.x(), hollow.z()});
		if (rot != null) places.put("rot", rot);
		for (java.util.Map.Entry<String, int[]> place : places.entrySet()) {
			int x = place.getValue()[0], z = place.getValue()[1];
			// The edge wider (round 4's visual review: looking straight down from it, the frame's sides reached past the land made, flat sky
			// there): 21 chunks across, the view straight down some 320 blocks across at the cliffs' foot (its far corners in the distance
			// fog), made a ring at a time (round 5: made in one step on the server's thread, a thigh's 625 chunks held it over 30 seconds and
			// the clients left; its 441 held it 24.6, the next slow run's loss: round 5's technical review, N39).
			int reach = place.getKey().equals("edge") ? CORPSE_REACH + 4 : CORPSE_REACH;
			for (int ring = CORPSE_REACH; ring <= reach; ring += 2) {
				int out = ring;
				r.add("make " + place.getKey() + (out == CORPSE_REACH ? "" : " to " + out), () -> {
					var timings = make(realms, x, z, out);
					if (out == CORPSE_REACH) land.add("timings-" + place.getKey(), timings);
					ChunkPos middle = new ChunkPos(new BlockPos(x, 0, z));
					realms.getChunkSource().addRegionTicket(TicketType.FORCED, middle, out + 2, middle);
					r.restores.add(() -> realms.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, out + 2, middle));
					return 2;
				});
			}
		}
		// A long settle on arriving (round 1: the client stalled some seconds on coming in, the first three views one frame each), and one at
		// each new place before its first view (its land sent first).
		r.add("settle on " + corpse.name(), () -> {
			place(r, realms, openEye(realms, heart[0], heart[1]), -90, -8);
			return SETTLE * 6;
		});
		corpseHour(r, overworld, base, 6000, "noon");
		dayView(r, realms, () -> groundEye(realms, heart[0], heart[1]).add(0, 60, -60), -90, 35, "over");
		dayView(r, realms, () -> openEye(realms, heart[0], heart[1]), -90, -8, "ground-noon-east");
		dayView(r, realms, () -> openEye(realms, heart[0], heart[1]), 0, -65, "ground-noon-up");
		goTo(r, realms, () -> openEye(realms, edge[0], edge[1]), 0, 20, "the edge");
		dayView(r, realms, () -> openEye(realms, edge[0], edge[1]), 0, 62, "edge-noon");
		// The view from the edge (the brief §7.5: "the moment a player understands where they are"): out over it, the flank beneath.
		// (40 down: from a knob's edge its ball falls away 60 degrees and more below the horizon, out of a frame looking 22 down: round 2's
		// thigh, sky alone.)
		dayView(r, realms, () -> openEye(realms, edge[0], edge[1]), 0, 40, "edge-out-noon");
		// The cliff and the flank from outside the wall (a spectator drifts through it): 40 blocks out, well under the land's top (its
		// bone), looking back; 200 out, just over the cliffs' foot, looking back and down at the flank curving away beneath the land (clear
		// of a great part's flank, which reaches out 0.4 of its radius); and 150 out, high, its cliffs and flank together (inside the view's
		// reach: round 2's 260 out was past it, the cliffs not drawn).
		spectating(r, true);
		dayView(r, realms, () -> groundEye(realms, edge[0], edge[1]).add(0, -56, 40), 180, -6, "cliff-noon");
		dayView(r, realms, () -> openEye(realms, edge[0], edge[1]).add(0, 2, 2), 0, 84, "edge-down");
		// (Within the view's reach of the land: round 2b's 200 out lost the cliffs' chunks; round 3's 120 out, under the pack, all of them.)
		goTo(r, realms, () -> new Vec3(edge[0] + 0.5, PlanetTerrain.MIN_Y + 10, edge[1] + 90.5), 180, 5, "under the cliffs");
		dayView(r, realms, () -> new Vec3(edge[0] + 0.5, PlanetTerrain.MIN_Y + 10, edge[1] + 90.5), 180, 5, "flank");
		dayView(r, realms, () -> new Vec3(edge[0] + 0.5, PlanetTerrain.MIN_Y + 60, edge[1] + 160.5), 180, 10, "flank-far");
		spectating(r, false);
		goTo(r, realms, () -> new Vec3(gate[0] + 0.5, gate[1] - 24, gate[2] + 0.5), 0, -78, "the gate");
		dayView(r, realms, () -> new Vec3(gate[0] + 0.5, gate[1] - 24, gate[2] + 0.5), 0, -78, "gate-noon");
		if (hollow != null) {
			int floor = CorpseNoise.floor(c, hollow);
			goTo(r, realms, () -> new Vec3(hollow.x() + 0.5, floor + 34, hollow.z() + 0.5 - hollow.radius() * 1.1), 0, 38, "the hollow");
			dayView(r, realms, () -> new Vec3(hollow.x() + 0.5, floor + 34, hollow.z() + 0.5 - hollow.radius() * 1.1), 0, 38, "hollow");
		}
		if (rot != null) {
			int[] at = rot;
			goTo(r, realms, () -> groundEye(realms, at[0], at[1]), -90, -6, "the rot");
			dayView(r, realms, () -> groundEye(realms, at[0], at[1]), -90, -6, "rot");
		}
		// Its people (Part F stage 5: Part D's sects, clans and villages on a corpse with a sun): the nearest of each to its heart as worldgen
		// puts them (none adrift), and a view over the first found (a village first, else a sect, else a clan).
		int[][] people = new int[3][];
		String[] kinds = {"village", "sect", "clan"};
		r.add("find its people", () -> {
			net.minecraft.core.Registry<net.minecraft.world.level.levelgen.structure.Structure> structures =
					realms.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
			for (int k = 0; k < 3; k++) {
				net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> set = k == 0
						? structures.getTag(net.minecraft.tags.StructureTags.VILLAGE).orElse(null)
						: structures.getHolder(k == 1 ? ModStructures.SECT_PLANET : ModStructures.DEMON_CLAN_PLANET).map(h -> (net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure>) net.minecraft.core.HolderSet.direct(h)).orElse(null);
				if (set == null || corpse.adrift()) continue;
				var found = realms.getChunkSource().getGenerator().findNearestMapStructure(realms, set, new BlockPos(heart[0], 64, heart[1]), 5, false);
				if (found != null && CorpseLand.at(found.getFirst().getX(), found.getFirst().getZ()) == corpse) {
					people[k] = new int[] {found.getFirst().getX(), found.getFirst().getZ()};
					land.add("nearest-" + kinds[k], intPair(people[k][0], people[k][1]));
				}
			}
			return 2;
		});
		int[] seen = new int[2];
		r.add("make its people", () -> {
			int[] first = people[0] != null ? people[0] : people[1] != null ? people[1] : people[2];
			if (first == null) return 0;
			seen[0] = first[0];
			seen[1] = first[1];
			land.add("timings-people", make(realms, first[0], first[1], 4));
			ChunkPos middle = new ChunkPos(new BlockPos(first[0], 0, first[1]));
			realms.getChunkSource().addRegionTicket(TicketType.FORCED, middle, 6, middle);
			r.restores.add(() -> realms.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, 6, middle));
			return SETTLE;
		});
		java.util.function.Supplier<Vec3> peopleEye = () -> people[0] == null && people[1] == null && people[2] == null ? null
				: groundEye(realms, seen[0], seen[1] + 40).add(0, 28, 0);
		goTo(r, realms, peopleEye, 180, 30, "its people");
		dayView(r, realms, peopleEye, 180, 30, "people");

		corpseHour(r, overworld, base, 12_600, "dusk");
		// Over the trees and a rift's walls (round 3's thigh, its heart in its marrow channel's rift, faced a wall of dirt at dusk).
		goTo(r, realms, () -> openEye(realms, heart[0], heart[1]).add(0, 36, 0), 90, -4, "the heart at dusk");
		dayView(r, realms, () -> openEye(realms, heart[0], heart[1]).add(0, 36, 0), 90, -4, "ground-dusk-west");
		corpseHour(r, overworld, base, 18_000, "night");
		dayView(r, realms, () -> openEye(realms, heart[0], heart[1]), -90, -8, "ground-night-east");
		// Over the clouds (round 3's rib cage, looking up from under one, saw almost no sky).
		dayView(r, realms, () -> {
			Vec3 eye = openEye(realms, heart[0], heart[1]);
			return new Vec3(eye.x, Math.max(eye.y, 206), eye.z);
		}, 0, -65, "ground-night-up");
		goTo(r, realms, () -> openEye(realms, edge[0], edge[1]), 0, 32, "the edge by night");
		dayView(r, realms, () -> openEye(realms, edge[0], edge[1]), 0, 32, "edge-night");
		dayView(r, realms, () -> openEye(realms, edge[0], edge[1]), 0, 36, "edge-out-night");
		corpseHour(r, overworld, base, PlanetDay.DAY + 600, "dawn");
		goTo(r, realms, () -> new Vec3(gate[0] + 0.5, gate[1] - 24, gate[2] + 0.5), 0, -78, "the gate at dawn");
		dayView(r, realms, () -> new Vec3(gate[0] + 0.5, gate[1] - 24, gate[2] + 0.5), 0, -78, "gate-dawn");
		return null;
	}

	/**
	 * {@code astral:hall:<kind>} (Part G, G2a): the Master's Hall of the corpse realm nearest home of that kind with a Seat, built if it isn't
	 * (MasterHall#build), by noon and by night, unkept (dark, overgrown) then kept (lit, its true name on its stele): from its steps' foot
	 * ({@code front}), a corner off and over ({@code quarter}), over the terrace ({@code above}), inside facing the Seat ({@code inside}) and at
	 * the stele ({@code stele}). Its Seat as it was is put back after (the hall stands on).
	 */
	private static String planHall(Run r, AstralPlanets planets, MinecraftServer server, String target) {
		ServerLevel overworld = server.overworld(), realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		if (realms == null) return "no corpse realms' lands";
		Vec3 home = planets.overworld().pos();
		AstralPlanets.Corpse c = null;
		for (AstralPlanets.Corpse k : planets.corpses()) {
			if (!SacredMasters.hasSeat(k) || !k.kind().getId().equals(target)) continue;
			if (c == null || k.pos().distanceToSqr(home) < c.pos().distanceToSqr(home)) c = k;
		}
		if (c == null) return "no corpse realm " + target + " with a Seat (a kind: finger, thigh, hand, ribs, spine, horn, wing)";
		AstralPlanets.Corpse corpse = c;
		int[] at = RealmSeat.place(c);
		JsonObject hall = new JsonObject();
		hall.addProperty("index", c.index());
		hall.addProperty("name", c.name());
		hall.addProperty("kind", c.kind().getId());
		hall.add("place", intPair(at[0], at[1]));
		r.astral.add("hall", hall);
		long[] base = new long[1];
		r.add("still", () -> {
			GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
			boolean cycled = cycle.get();
			long time = overworld.getDayTime();
			cycle.set(false, server);
			base[0] = Math.floorDiv(time, PlanetDay.DAY) * PlanetDay.DAY;
			net.minecraft.nbt.CompoundTag before = RealmSeat.seat(server, corpse).save();
			r.restores.add(() -> {
				overworld.setDayTime(time);
				cycle.set(cycled, server);
				RealmSeat.Seat was = RealmSeat.Seat.load(before);
				RealmSeat.Seat now = RealmSeat.seat(server, corpse);
				was.hall = now.hall;
				was.seatBlock = now.seatBlock;
				was.style = now.style;
				was.hallKept = now.hallKept;
				CorpseUnrest.Data.get(server).seats.put(corpse.index(), was);
				RealmSeat.dirty(server);
			});
			return 1;
		});
		r.add("make the mountain", () -> {
			hall.add("timings", make(realms, at[0], at[1], CORPSE_REACH));
			ChunkPos middle = new ChunkPos(new BlockPos(at[0], 0, at[1]));
			realms.getChunkSource().addRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle);
			r.restores.add(() -> realms.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle));
			return 2;
		});
		BlockPos[] centre = new BlockPos[1];
		r.add("build the hall", () -> {
			RealmSeat.Seat s = RealmSeat.seat(server, corpse);
			if (s.hall == null) MasterHall.build(realms, corpse, s);
			else MasterHall.buildAt(realms, s.hall, s.style, false); // built by an earlier run: its own blocks laid again as the code has them now
			if (realms.getBlockEntity(MasterHall.steleAt(s.hall)) instanceof TrueNameSteleBlockEntity stele) stele.setCorpse(corpse.index());
			centre[0] = s.hall;
			hall.add("centre", intPair(s.hall.getX(), s.hall.getZ()));
			hall.addProperty("floor", s.hall.getY());
			return 2;
		});
		r.add("settle on " + corpse.name(), () -> {
			place(r, realms, new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 4, centre[0].getZ() + 34.5), 180, -8);
			return SETTLE * 6;
		});
		for (boolean kept : new boolean[] {false, true}) {
			r.add(kept ? "keep it" : "leave it unkept", () -> {
				RealmSeat.Seat s = RealmSeat.seat(server, corpse);
				s.newTerm();
				if (kept) {
					s.keeper = RealmSeat.NPC;
					s.npc = SacredMasters.keeperFor(corpse);
					s.revealed = true;
				}
				MasterHall.applyLook(realms, s, kept, corpse.seed());
				RealmSeat.dirty(server);
				return 40;
			});
			String look = kept ? "kept" : "unkept";
			for (long hour : new long[] {6000, 18_000}) {
				String when = hour == 6000 ? "noon" : "night";
				corpseHour(r, overworld, base, hour, look + " " + when);
				java.util.function.Supplier<Vec3> front = () -> new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 4, centre[0].getZ() + 34.5);
				dayView(r, realms, front, 180, -8, look + "-" + when + "-front");
				dayView(r, realms, () -> new Vec3(centre[0].getX() + 26.5, centre[0].getY() + 13, centre[0].getZ() + 26.5), 135, 16, look + "-" + when + "-quarter");
				if (hour == 6000) dayView(r, realms, () -> new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 40, centre[0].getZ() + 30.5), 180, 45, look + "-" + when + "-above");
				dayView(r, realms, () -> new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 1.6, centre[0].getZ() + 3.5), 180, -6, look + "-" + when + "-inside");
				dayView(r, realms, () -> new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 1.6, centre[0].getZ() + 12.5), 180, 4, look + "-" + when + "-stele");
			}
		}
		return null;
	}

	/**
	 * {@code astral:keeper:<archetype>} (Part G, G2c): the hand realm nearest home kept by an NPC keeper of that archetype (withered,
	 * two_faced, young, lightless, judge), its hall built: the keeper on its Seat and its attendants at their posts, by noon and by night,
	 * from inside and from before the hall. The Withered also as a Void Shattering sees it (the camera player made one a moment); the
	 * Two-Faced by each of its faces (the day moved on till each wakes). Its Seat and the camera player's realm are put back after.
	 */
	private static String planKeeper(Run r, AstralPlanets planets, MinecraftServer server, ServerPlayer subject, String target) {
		ServerLevel overworld = server.overworld(), realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		if (realms == null) return "no corpse realms' lands";
		SacredMasters.Archetype kind = null;
		for (SacredMasters.Archetype a : SacredMasters.Archetype.values()) if (a.getId().equals(target)) kind = a;
		if (kind == null) return "no archetype " + target + " (withered, two_faced, young, lightless, judge)";
		SacredMasters.Archetype archetype = kind;
		Vec3 home = planets.overworld().pos();
		AstralPlanets.Corpse c = null;
		for (AstralPlanets.Corpse k : planets.corpses()) {
			if (!SacredMasters.hasSeat(k) || !k.kind().getId().equals("hand")) continue;
			if (c == null || k.pos().distanceToSqr(home) < c.pos().distanceToSqr(home)) c = k;
		}
		if (c == null) return "no hand realm with a Seat";
		AstralPlanets.Corpse corpse = c;
		int[] at = RealmSeat.place(c);
		JsonObject keeper = new JsonObject();
		keeper.addProperty("index", c.index());
		keeper.addProperty("name", c.name());
		keeper.addProperty("archetype", target);
		r.astral.add("keeper", keeper);
		long[] base = new long[1];
		r.add("still", () -> {
			GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
			boolean cycled = cycle.get();
			long time = overworld.getDayTime();
			cycle.set(false, server);
			base[0] = Math.floorDiv(time, PlanetDay.DAY) * PlanetDay.DAY;
			net.minecraft.nbt.CompoundTag before = RealmSeat.seat(server, corpse).save();
			PlayerCultivation pc = CultivationManager.get(subject);
			Realm realm = pc.getRealm();
			Stage stage = pc.getStage();
			double cultivation = pc.getCultivation();
			r.restores.add(() -> {
				overworld.setDayTime(time);
				cycle.set(cycled, server);
				RealmSeat.Seat was = RealmSeat.Seat.load(before);
				RealmSeat.Seat now = RealmSeat.seat(server, corpse);
				was.hall = now.hall;
				was.seatBlock = now.seatBlock;
				was.style = now.style;
				was.hallKept = now.hallKept;
				CorpseUnrest.Data.get(server).seats.put(corpse.index(), was);
				RealmSeat.dirty(server);
				CultivationManager.get(subject).setState(realm, stage, cultivation);
				CultivationManager.sync(subject);
			});
			return 1;
		});
		r.add("make the mountain", () -> {
			keeper.add("timings", make(realms, at[0], at[1], CORPSE_REACH));
			ChunkPos middle = new ChunkPos(new BlockPos(at[0], 0, at[1]));
			realms.getChunkSource().addRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle);
			r.restores.add(() -> realms.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle));
			return 2;
		});
		BlockPos[] centre = new BlockPos[1];
		r.add("build the hall and give it its keeper", () -> {
			RealmSeat.Seat s = RealmSeat.seat(server, corpse);
			if (s.hall == null) MasterHall.build(realms, corpse, s);
			else MasterHall.buildAt(realms, s.hall, s.style, false);
			centre[0] = s.hall;
			SacredMasters.Keeper k = SacredMasters.keeperFor(corpse);
			s.newTerm();
			s.keeper = RealmSeat.NPC;
			s.npc = new SacredMasters.Keeper(k.id(), k.name(), archetype == SacredMasters.Archetype.YOUNG ? SacredMasters.YOUNG_RANK : SacredMasters.GP_RANK, archetype);
			s.revealed = true;
			s.attendantCame = 0; // its attendants all at once, as the first time
			MasterHall.applyLook(realms, s, true, corpse.seed());
			RealmSeat.dirty(server);
			keeper.addProperty("keeper", k.name());
			return 2;
		});
		r.add("settle in the hall", () -> {
			place(r, realms, new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 1.6, centre[0].getZ() + 1.5), 180, -12);
			return SETTLE * 3; // the hall ticking: its keeper and attendants come (SacredKeepers, every two seconds)
		});
		java.util.function.Supplier<Vec3> inside = () -> new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 1.6, centre[0].getZ() + 1.5);
		java.util.function.Supplier<Vec3> before = () -> new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 3, centre[0].getZ() + 14.5);
		for (long hour : new long[] {6000, 18_000}) {
			String when = hour == 6000 ? "noon" : "night";
			corpseHour(r, overworld, base, hour, when);
			dayView(r, realms, inside, 180, -12, target + "-" + when + "-seat");
			dayView(r, realms, before, 180, -4, target + "-" + when + "-hall");
		}
		if (archetype == SacredMasters.Archetype.WITHERED) {
			// As one of Void Shattering sees it: the illusion seen through.
			corpseHour(r, overworld, base, 6000, "noon again");
			r.add("made a Void Shattering", () -> {
				CultivationManager.get(subject).setState(Realm.VOID_SHATTERING, Stage.EARLY, 0);
				CultivationManager.sync(subject);
				return 20;
			});
			dayView(r, realms, inside, 180, -12, target + "-noon-seat-seen-through");
		}
		if (archetype == SacredMasters.Archetype.TWO_FACED) {
			// Each face: the day moved on till that mind wakes, then two seconds for its look to reach the client.
			for (int face : new int[] {SacredKeepers.LOOK_GRACIOUS, SacredKeepers.LOOK_DANGEROUS}) {
				r.add("the day its " + (face == SacredKeepers.LOOK_GRACIOUS ? "gracious" : "dangerous") + " face wakes", () -> {
					SacredMasters.Keeper k = RealmSeat.seat(server, corpse).npc();
					for (int day = 0; day < 8 && k != null; day++) {
						overworld.setDayTime(base[0] + day * PlanetDay.DAY + 6000);
						if (SacredKeepers.lookOf(k, PlanetDay.worldDay(server)) == face) break;
					}
					return 60;
				});
				dayView(r, realms, inside, 180, -12, target + "-" + (face == SacredKeepers.LOOK_GRACIOUS ? "gracious" : "dangerous") + "-seat");
			}
		}
		return null;
	}

	/**
	 * {@code astral:powers:<kind>} (Part G, G2d): the camera player made the keeper of that kind's realm nearest home (its hall built), by noon
	 * each aimed power cast onto the ground below the hall's steps and watched from the terrace as it lands (the quake, the eruption, the
	 * meteor shower, the white strike); then by night the storm, the lightless night (looking up and out), and a broadcast's flash. Its Seat
	 * as it was is put back after.
	 */
	private static String planPowers(Run r, AstralPlanets planets, MinecraftServer server, ServerPlayer subject, String target) {
		ServerLevel overworld = server.overworld(), realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		if (realms == null) return "no corpse realms' lands";
		Vec3 home = planets.overworld().pos();
		AstralPlanets.Corpse c = null;
		for (AstralPlanets.Corpse k : planets.corpses()) {
			if (!SacredMasters.hasSeat(k) || !k.kind().getId().equals(target)) continue;
			if (c == null || k.pos().distanceToSqr(home) < c.pos().distanceToSqr(home)) c = k;
		}
		if (c == null) return "no corpse realm " + target + " with a Seat";
		AstralPlanets.Corpse corpse = c;
		int[] at = RealmSeat.place(c);
		JsonObject powers = new JsonObject();
		powers.addProperty("index", c.index());
		powers.addProperty("name", c.name());
		r.astral.add("powers", powers);
		long[] base = new long[1];
		r.add("still", () -> {
			GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
			boolean cycled = cycle.get();
			long time = overworld.getDayTime();
			cycle.set(false, server);
			base[0] = Math.floorDiv(time, PlanetDay.DAY) * PlanetDay.DAY;
			net.minecraft.nbt.CompoundTag before = RealmSeat.seat(server, corpse).save();
			r.restores.add(() -> {
				overworld.setDayTime(time);
				cycle.set(cycled, server);
				RealmSeat.Seat was = RealmSeat.Seat.load(before);
				RealmSeat.Seat now = RealmSeat.seat(server, corpse);
				was.hall = now.hall;
				was.seatBlock = now.seatBlock;
				was.style = now.style;
				was.hallKept = now.hallKept;
				CorpseUnrest.Data.get(server).seats.put(corpse.index(), was);
				RealmSeat.dirty(server);
			});
			return 1;
		});
		r.add("make the mountain", () -> {
			powers.add("timings", make(realms, at[0], at[1], CORPSE_REACH));
			ChunkPos middle = new ChunkPos(new BlockPos(at[0], 0, at[1]));
			realms.getChunkSource().addRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle);
			r.restores.add(() -> realms.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle));
			return 2;
		});
		BlockPos[] centre = new BlockPos[1];
		Vec3[] spot = new Vec3[1];
		r.add("build the hall and seat the camera", () -> {
			RealmSeat.Seat s = RealmSeat.seat(server, corpse);
			if (s.hall == null) MasterHall.build(realms, corpse, s);
			else MasterHall.buildAt(realms, s.hall, s.style, false);
			centre[0] = s.hall;
			s.newTerm();
			BlockPos eye = s.hall.offset(0, 0, 8);
			place(r, realms, new Vec3(eye.getX() + 0.5, eye.getY() + 1.62, eye.getZ() + 0.5), 0, 20);
			RealmSeat.seated(server, corpse, subject);
			// In creative while it casts: a spectator may not build, so the land took none of its powers' marks (the round-2 take's quake
			// and eruption left the ground as it was); a keeper in play can. Back to a spectator after.
			subject.setGameMode(GameType.CREATIVE);
			r.restores.add(() -> {
				ServerPlayer p = r.subject();
				if (p != null) p.setGameMode(GameType.SPECTATOR);
			});
			// North of the hall (the test world keeps each run's marks: the south, then the east and west, became burnt craters).
			int sx = s.hall.getX(), sz = s.hall.getZ() - 34;
			spot[0] = new Vec3(sx + 0.5, realms.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz), sz + 0.5);
			powers.add("spot", intPair(sx, sz));
			MasterHall.applyLook(realms, s, true, corpse.seed());
			RealmSeat.dirty(server);
			return SETTLE * 2;
		});
		corpseHour(r, overworld, base, 6000, "noon");
		java.util.function.Supplier<Vec3> terrace = () -> new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 10, centre[0].getZ() - 12.5);
		float east = 180; // (facing the spot: north now)
		// Each aimed power: cast, then watched from the terrace as it lands (its delay to its heart).
		Object[][] casts = {{Ability.REALM_QUAKE, 8, "quake"}, {Ability.REALM_ERUPTION, KeeperPowers.ERUPTION_WARN + 10, "eruption"},
				{Ability.METEOR_SHOWER, 45, "meteors"}, {Ability.WHITE_STRIKE, KeeperPowers.STRIKE_WARN, "strike"}};
		for (Object[] cast : casts) {
			Ability power = (Ability) cast[0];
			int delay = (Integer) cast[1];
			String name = (String) cast[2];
			r.add("cast " + name, () -> {
				KeeperPowers.cast(realms, subject, power, spot[0], RealmSeat.seat(server, corpse));
				return Math.max(1, delay - LEAD);
			});
			dayView(r, realms, terrace, east, 22, "power-" + name);
			r.add("settle after " + name, () -> 160);
		}
		// By night: the storm over its land, then the lightless night, then a broadcast's flash.
		corpseHour(r, overworld, base, 18_000, "night");
		r.add("the storm", () -> {
			KeeperPowers.turnWeather(server, corpse, RealmSeat.seat(server, corpse), KeeperPowers.STORM);
			return 120; // the rain eased in on the client
		});
		dayView(r, realms, terrace, east, 10, "power-storm-night");
		r.add("clear, and the lightless night", () -> {
			RealmSeat.Seat s = RealmSeat.seat(server, corpse);
			KeeperPowers.turnWeather(server, corpse, s, KeeperPowers.CLEAR);
			KeeperPowers.lightless(server, corpse, s, subject.getDisplayName());
			// Seen as everyone else on its land sees it (its keeper is spared the dark): the camera no longer its keeper (round 2 of
			// Checkpoint G: the first take watched it as the keeper and found it no darker than an ordinary night).
			s.keeper = RealmSeat.EMPTY;
			s.player = null;
			RealmSeat.dirty(server);
			return 120;
		});
		dayView(r, realms, terrace, east, -35, "power-lightless-sky");
		dayView(r, realms, terrace, east, 10, "power-lightless-land");
		r.add("the light back", () -> {
			RealmSeat.seat(server, corpse).lightless = false;
			subject.removeEffect(net.minecraft.world.effect.MobEffects.DARKNESS);
			return 40;
		});
		// The broadcast mid-view, with the HUD on (its white is drawn over the view, its words as a subtitle).
		r.add("begin power-broadcast", () -> {
			Vec3 eye = terrace.get();
			place(r, realms, eye, 0, -10);
			begin(r, "power-broadcast", 0, -10, true);
			JsonArray row = new JsonArray();
			row.add(r.now() + LEAD);
			row.add(eye.x);
			row.add(eye.y);
			row.add(eye.z);
			row.add(0);
			row.add(-10);
			row.add(0);
			r.way.add(row);
			return LEAD + 3;
		});
		r.add("broadcast", () -> {
			KeeperPowers.broadcastOver(server, corpse, subject.getDisplayName(), "Hear me, all of you on my land.");
			return DAY_VIEW_TICKS - 3;
		});
		r.add("end power-broadcast", () -> {
			if (r.view != null) end(r);
			return 3;
		});
		return null;
	}

	/**
	 * {@code astral:rite:<kind>} (Part G, G2e; G2f): the harness's other player (Greenie), made a Sacred Vessel a while (in creative: untouched),
	 * kneels in a rite resisted at {@link #RITE_UNREST} at the empty Seat of that kind's realm nearest home (its hall built): watched from over
	 * the terrace and from outside the hall about 10, 30 and 50 s in (the ring's arc closing round, the Vestiges coming up), then through the
	 * white strike and the recognition. Its Seat, its unrest, and the other player's realm, mode and place are put back after.
	 */
	private static final int RITE_UNREST = 48;

	private static String planRite(Run r, AstralPlanets planets, MinecraftServer server, ServerPlayer subject, String target) {
		ServerLevel overworld = server.overworld(), realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		ServerPlayer kneeler = server.getPlayerList().getPlayerByName("Greenie");
		if (realms == null || kneeler == null) return "no corpse realms' lands, or no second player (Greenie) to kneel";
		Vec3 home = planets.overworld().pos();
		AstralPlanets.Corpse c = null;
		for (AstralPlanets.Corpse k : planets.corpses()) {
			if (!SacredMasters.hasSeat(k) || !k.kind().getId().equals(target)) continue;
			if (c == null || k.pos().distanceToSqr(home) < c.pos().distanceToSqr(home)) c = k;
		}
		if (c == null) return "no corpse realm " + target + " with a Seat";
		AstralPlanets.Corpse corpse = c;
		int[] at = RealmSeat.place(c);
		JsonObject rite = new JsonObject();
		rite.addProperty("index", c.index());
		rite.addProperty("name", c.name());
		r.astral.add("rite", rite);
		long[] base = new long[1];
		r.add("still", () -> {
			GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
			boolean cycled = cycle.get();
			long time = overworld.getDayTime();
			cycle.set(false, server);
			base[0] = Math.floorDiv(time, PlanetDay.DAY) * PlanetDay.DAY;
			net.minecraft.nbt.CompoundTag before = RealmSeat.seat(server, corpse).save();
			PlayerCultivation pc = CultivationManager.get(kneeler);
			Realm realm = pc.getRealm();
			Stage stage = pc.getStage();
			double cultivation = pc.getCultivation();
			int unrestWas = CorpseUnrest.of(server, corpse);
			boolean ghostWas = pc.netherworld().ghost();
			ServerLevel kneelerHome = kneeler.serverLevel();
			Vec3 kneelerAt = kneeler.position();
			GameType kneelerMode = kneeler.gameMode.getGameModeForPlayer();
			r.restores.add(() -> {
				overworld.setDayTime(time);
				cycle.set(cycled, server);
				RealmSeat.forgetRites();
				RealmSeat.Seat was = RealmSeat.Seat.load(before);
				RealmSeat.Seat now = RealmSeat.seat(server, corpse);
				was.hall = now.hall;
				was.seatBlock = now.seatBlock;
				was.style = now.style;
				was.hallKept = now.hallKept;
				CorpseUnrest.Data.get(server).seats.put(corpse.index(), was);
				RealmSeat.dirty(server);
				CorpseUnrest.set(server, corpse, unrestWas);
				for (VoidVestige v : realms.getEntities(ModEntities.VOID_VESTIGE, v -> v.corpse() == corpse.index())) v.discard();
				CultivationManager.get(kneeler).setState(realm, stage, cultivation);
				CultivationManager.get(kneeler).netherworld().setGhost(ghostWas);
				GhostSystem.broadcast(kneeler);
				CultivationManager.sync(kneeler);
				kneeler.teleportTo(kneelerHome, kneelerAt.x, kneelerAt.y, kneelerAt.z, kneeler.getYRot(), kneeler.getXRot());
				kneeler.setGameMode(kneelerMode);
			});
			return 1;
		});
		r.add("make the mountain", () -> {
			rite.add("timings", make(realms, at[0], at[1], CORPSE_REACH));
			ChunkPos middle = new ChunkPos(new BlockPos(at[0], 0, at[1]));
			realms.getChunkSource().addRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle);
			r.restores.add(() -> realms.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle));
			return 2;
		});
		BlockPos[] centre = new BlockPos[1];
		r.add("build the hall, the Seat empty", () -> {
			RealmSeat.Seat s = RealmSeat.seat(server, corpse);
			if (s.hall == null) MasterHall.build(realms, corpse, s);
			else MasterHall.buildAt(realms, s.hall, s.style, false);
			centre[0] = s.hall;
			s.newTerm();
			MasterHall.applyLook(realms, s, false, corpse.seed());
			RealmSeat.dirty(server);
			// Resisted (round 2 of Checkpoint G: the first take's calm rite raised no Vestige): stirring, three come up through it.
			CorpseUnrest.set(server, corpse, RITE_UNREST);
			CultivationManager.get(kneeler).setState(Realm.SACRED_VESSEL, Stage.EARLY, 0);
			// Living (the harness's second player may be one of the dead in the test world, drawn as the dead's cyan light).
			CultivationManager.get(kneeler).netherworld().setGhost(false);
			GhostSystem.broadcast(kneeler);
			CultivationManager.sync(kneeler);
			kneeler.setGameMode(GameType.CREATIVE); // untouched by the Vestiges and the strike: the capture is of the rite's look
			BlockPos kneel = s.hall.offset(0, 0, -1);
			kneeler.teleportTo(realms, kneel.getX() + 0.5, kneel.getY(), kneel.getZ() + 0.5, 180, 10);
			place(r, realms, new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 18, centre[0].getZ() + 28.5), 180, 30);
			return SETTLE * 2;
		});
		corpseHour(r, overworld, base, 13_000, "dusk");
		r.add("kneel", () -> {
			RealmSeat.beginRite(kneeler, corpse, false, null, false);
			return 195;
		});
		// Inside the hall behind the kneeler, looking past it to the Seat (round 2's takes from over the terrace and from before the hall's
		// front saw the roof, then a small dark figure); and from outside the hall's south, high, its whole terrace and the ring's arc round it.
		java.util.function.Supplier<Vec3> over = () -> new Vec3(centre[0].getX() + 1.5, centre[0].getY() + 2.2, centre[0].getZ() + 5.5);
		java.util.function.Supplier<Vec3> out = () -> new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 18, centre[0].getZ() + 28.5);
		dayView(r, realms, over, 168, 12, "rite-10s");
		// The second Vestige coming up (RealmSeat#riseAt: 400 ticks in), watched from high over the terrace (round 2's second visual
		// review: no resistance seen).
		// The second Vestige clawing up beside the kneeler (RealmSeat#riseAt: 400 ticks in; RealmSeat#CLAW_TICKS), watched from behind it
		// in the hall (round 3's view from high outside saw none: they came up round the ring then).
		r.add("kneel on to the second Vestige", () -> 172);
		dayView(r, realms, () -> new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 2.6, centre[0].getZ() + 6.5), 180, 18, "rite-resist");
		r.add("kneel on to 30 s", () -> 172);
		dayView(r, realms, out, 180, 30, "rite-30s");
		r.add("kneel on to 50 s", () -> 372);
		dayView(r, realms, over, 168, 12, "rite-50s");
		r.add("to the strike", () -> 167);
		dayView(r, realms, out, 180, 25, "rite-strike");
		// Then, the rite won, inside the hall facing the Seat past the kneeler: the Seat lit, its fountain of light.
		dayView(r, realms, () -> new Vec3(centre[0].getX() + 0.5, centre[0].getY() + 1.62, centre[0].getZ() + 4.5), 180, -12, "rite-recognised");
		return null;
	}

	/**
	 * {@code astral:plate:<kind>} (Part G, G2f): the camera player made the keeper of that kind's realm nearest home (in creative, so its name
	 * shows), standing on the hall's terrace; the harness's other player (Greenie) set before it, facing it, takes a screenshot
	 * ([DTH-SHOT] plate): the name with "Sacred Master of <realm>" under it. By dusk and at noon. Its Seat and the players put back after.
	 */
	/**
	 * {@code astral:gap:any} (2026-12-01, the user: "the shaders on makes the spatial gap look really bad"): the camera player (made creative:
	 * the gap takes no spectator) cast into the Spatial Gap's shallows as a tear in does (SpatialTrialHandler#castIn), then held level, looking
	 * down and looking up.
	 */
	private static String planGap(Run r, MinecraftServer server, ServerPlayer subject) {
		ServerLevel gap = server.getLevel(ModDimensions.SPATIAL_GAP);
		if (gap == null) return "no Spatial Gap";
		Vec3 at = new Vec3(30.5, SpatialTrialHandler.TEAR_IN_Y, 10.5);
		r.add("into the gap", () -> {
			subject.setGameMode(GameType.CREATIVE);
			SpatialTrialHandler.castIn(subject, at, false);
			return SETTLE * 12; // (a shader pack compiles its programs for the world it's told this is: the first take's views passed in that)
		});
		java.util.function.Supplier<Vec3> eye = () -> at.add(0, 1.62, 0);
		dayView(r, gap, eye, 0, 0, "gap-level");
		dayView(r, gap, eye, 90, 35, "gap-down");
		dayView(r, gap, eye, 200, -30, "gap-up");
		return null;
	}

	private static String planPlate(Run r, AstralPlanets planets, MinecraftServer server, ServerPlayer subject, String target) {
		ServerLevel overworld = server.overworld(), realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		ServerPlayer other = server.getPlayerList().getPlayerByName("Greenie");
		if (realms == null || other == null) return "no corpse realms' lands, or no second player (Greenie)";
		Vec3 home = planets.overworld().pos();
		AstralPlanets.Corpse c = null;
		for (AstralPlanets.Corpse k : planets.corpses()) {
			if (!SacredMasters.hasSeat(k) || !k.kind().getId().equals(target)) continue;
			if (c == null || k.pos().distanceToSqr(home) < c.pos().distanceToSqr(home)) c = k;
		}
		if (c == null) return "no corpse realm " + target + " with a Seat";
		AstralPlanets.Corpse corpse = c;
		int[] at = RealmSeat.place(c);
		long[] base = new long[1];
		r.add("still", () -> {
			GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
			boolean cycled = cycle.get();
			long time = overworld.getDayTime();
			cycle.set(false, server);
			base[0] = Math.floorDiv(time, PlanetDay.DAY) * PlanetDay.DAY;
			net.minecraft.nbt.CompoundTag before = RealmSeat.seat(server, corpse).save();
			ServerLevel otherHome = other.serverLevel();
			Vec3 otherAt = other.position();
			GameType otherMode = other.gameMode.getGameModeForPlayer();
			r.restores.add(() -> {
				overworld.setDayTime(time);
				cycle.set(cycled, server);
				RealmSeat.Seat was = RealmSeat.Seat.load(before);
				RealmSeat.Seat now = RealmSeat.seat(server, corpse);
				was.hall = now.hall;
				was.seatBlock = now.seatBlock;
				was.style = now.style;
				was.hallKept = now.hallKept;
				CorpseUnrest.Data.get(server).seats.put(corpse.index(), was);
				RealmSeat.dirty(server);
				other.teleportTo(otherHome, otherAt.x, otherAt.y, otherAt.z, other.getYRot(), other.getXRot());
				other.setGameMode(otherMode);
				ServerPlayer p = r.subject();
				if (p != null) p.setGameMode(GameType.SPECTATOR);
			});
			return 1;
		});
		r.add("make the mountain", () -> {
			make(realms, at[0], at[1], CORPSE_REACH);
			ChunkPos middle = new ChunkPos(new BlockPos(at[0], 0, at[1]));
			realms.getChunkSource().addRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle);
			r.restores.add(() -> realms.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle));
			return 2;
		});
		r.add("seat the camera, the other before it", () -> {
			RealmSeat.Seat s = RealmSeat.seat(server, corpse);
			if (s.hall == null) MasterHall.build(realms, corpse, s);
			s.newTerm();
			RealmSeat.seated(server, corpse, subject);
			subject.setGameMode(GameType.CREATIVE);
			BlockPos stand = s.hall.offset(0, 0, 8);
			subject.teleportTo(realms, stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 0, 0);
			other.setGameMode(GameType.CREATIVE);
			other.teleportTo(realms, stand.getX() + 0.5, stand.getY(), stand.getZ() + 4.5, 180, -8);
			return SETTLE * 2; // the plates told (each second) and the land loaded round the other player
		});
		for (long hour : new long[] {6000, 13_000}) {
			String when = hour == 6000 ? "noon" : "dusk";
			corpseHour(r, overworld, base, hour, when);
			r.add("shoot the plate by " + when, () -> {
				other.sendSystemMessage(Component.literal("[DTH-SHOT] plate-" + when));
				return 40;
			});
		}
		return null;
	}

	/**
	 * {@code astral:seat:<kind>} (Part G, G2b): the Seat's screen, its camera player made the keeper of that kind's realm nearest home (its
	 * hall built if it isn't), standing in the hall by noon: each of its six tabs in turn, with a name on its list, an exile, one forbidden to
	 * cultivate and the best spot set, so each shows something. Its Seat as it was is put back after.
	 */
	private static String planSeat(Run r, AstralPlanets planets, MinecraftServer server, ServerPlayer subject, String target) {
		ServerLevel overworld = server.overworld(), realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		if (realms == null) return "no corpse realms' lands";
		Vec3 home = planets.overworld().pos();
		AstralPlanets.Corpse c = null;
		for (AstralPlanets.Corpse k : planets.corpses()) {
			if (!SacredMasters.hasSeat(k) || !k.kind().getId().equals(target)) continue;
			if (c == null || k.pos().distanceToSqr(home) < c.pos().distanceToSqr(home)) c = k;
		}
		if (c == null) return "no corpse realm " + target + " with a Seat";
		AstralPlanets.Corpse corpse = c;
		int[] at = RealmSeat.place(c);
		JsonObject seat = new JsonObject();
		seat.addProperty("index", c.index());
		seat.addProperty("name", c.name());
		r.astral.add("seat", seat);
		long[] base = new long[1];
		r.add("still", () -> {
			GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
			boolean cycled = cycle.get();
			long time = overworld.getDayTime();
			cycle.set(false, server);
			base[0] = Math.floorDiv(time, PlanetDay.DAY) * PlanetDay.DAY;
			net.minecraft.nbt.CompoundTag before = RealmSeat.seat(server, corpse).save();
			r.restores.add(() -> {
				overworld.setDayTime(time);
				cycle.set(cycled, server);
				RealmSeat.Seat was = RealmSeat.Seat.load(before);
				RealmSeat.Seat now = RealmSeat.seat(server, corpse);
				was.hall = now.hall;
				was.seatBlock = now.seatBlock;
				was.style = now.style;
				was.hallKept = now.hallKept;
				CorpseUnrest.Data.get(server).seats.put(corpse.index(), was);
				RealmSeat.dirty(server);
			});
			return 1;
		});
		r.add("make the mountain", () -> {
			seat.add("timings", make(realms, at[0], at[1], CORPSE_REACH));
			ChunkPos middle = new ChunkPos(new BlockPos(at[0], 0, at[1]));
			realms.getChunkSource().addRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle);
			r.restores.add(() -> realms.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle));
			return 2;
		});
		BlockPos[] centre = new BlockPos[1];
		r.add("build the hall and keep it", () -> {
			RealmSeat.Seat s = RealmSeat.seat(server, corpse);
			if (s.hall == null) MasterHall.build(realms, corpse, s);
			else MasterHall.buildAt(realms, s.hall, s.style, false);
			centre[0] = s.hall;
			s.newTerm();
			s.revealed = true;
			BlockPos eye = s.hall.offset(0, 0, 2);
			place(r, realms, new Vec3(eye.getX() + 0.5, eye.getY() + 1.62, eye.getZ() + 0.5), 180, -6);
			RealmSeat.seated(server, corpse, subject);
			// Something on each tab: names known to the server, one on the list, one barred, one forbidden; the best spot here.
			com.mojang.authlib.GameProfile lan = new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("dth-capture-lan".getBytes()), "LanQing");
			com.mojang.authlib.GameProfile mo = new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("dth-capture-mo".getBytes()), "MoXu");
			if (server.getProfileCache() != null) {
				server.getProfileCache().add(lan);
				server.getProfileCache().add(mo);
			}
			s.list.add(lan.getId());
			s.exiles.put(mo.getId(), server.overworld().getGameTime() + 4 * PlanetDay.DAY);
			s.forbidden.add(mo.getId());
			s.spot = s.hall;
			s.spotUntil = server.overworld().getGameTime() + PlanetDay.DAY;
			s.spotNext = s.spotUntil;
			MasterHall.applyLook(realms, s, true, corpse.seed());
			RealmSeat.dirty(server);
			return SETTLE * 4;
		});
		corpseHour(r, overworld, base, 6000, "noon");
		// Each tab open on the camera player's own screen, then a screenshot by the harness client ([DTH-SHOT]: the recorder closes screens,
		// so no view is recorded here; the shots land in the client's screenshots folder, named dth-seat-<tab>-<player>.png).
		String[] tabs = {"realm", "enter", "gate", "cultivation", "offerings", "hall"};
		for (int t = 0; t < tabs.length; t++) {
			int tab = t;
			r.add("open the " + tabs[t] + " tab", () -> {
				RealmSeat.sendPage(subject, true, tab);
				return 30;
			});
			r.add("shoot the " + tabs[t] + " tab", () -> {
				subject.sendSystemMessage(Component.literal("[DTH-SHOT] seat-" + tabs[tab]));
				return 40;
			});
		}
		// The G2 sweep's text pass: Who enters crowded (more names than its column holds, the longest names, exiles till pardoned) on the
		// List shield (its words two lines in a narrow font), the list scrolled by the wheel's absence: its first rows, its bar.
		r.add("crowd the lists", () -> {
			RealmSeat.Seat s = RealmSeat.seat(server, corpse);
			for (int i = 0; i < 16; i++) {
				com.mojang.authlib.GameProfile who = new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes(("dth-capture-crowd-" + i).getBytes()),
						String.format(java.util.Locale.ROOT, "Wandering%02dSage", i));
				if (server.getProfileCache() != null) server.getProfileCache().add(who);
				if (i % 2 == 0) s.list.add(who.getId());
				else s.exiles.put(who.getId(), Long.MAX_VALUE);
			}
			s.shield = RealmSeat.Shield.LIST;
			RealmSeat.sendPage(subject, true, 1);
			return 30;
		});
		r.add("shoot the crowded lists", () -> {
			subject.sendSystemMessage(Component.literal("[DTH-SHOT] seat-enter-crowded"));
			return 40;
		});
		r.add("close the screen", () -> {
			subject.sendSystemMessage(Component.literal("[DTH-NOTOASTS]"));
			return 2;
		});
		return null;
	}

	/** How long the camera is held at a new place before its first view (ticks: its land sent to the client first). */
	private static final int GO_TO_TICKS = 100;

	/** The camera taken to {@code at} and held there {@link #GO_TO_TICKS} first (round 1's captures: views begun 5 ticks after a far move). */
	private static void goTo(Run r, ServerLevel level, java.util.function.Supplier<Vec3> at, float yaw, float pitch, String name) {
		r.add("go to " + name, () -> {
			Vec3 eye = at.get();
			if (eye == null) return 0;
			place(r, level, eye, yaw, pitch);
			return GO_TO_TICKS;
		});
	}

	/**
	 * {@code astral:unrest:<kind>} (Part F, stage 4; the brief §7.10's sheets): the corpse realm nearest home of that kind with a sun, its
	 * unrest set to 0, 25, 50, 75 and 100 in turn (CorpseUnrest#set; its own put back after, and the Vestiges this run raised let go), by
	 * night on the ground at its heart: {@code u<n>-up} (its sky: the corpse-light's veils) and {@code u<n>-east}; at 100, {@code risen}
	 * looking at its risen Vestige from 50 blocks off (none: left out).
	 */
	private static String planUnrest(Run r, AstralPlanets planets, MinecraftServer server, String target) {
		ServerLevel overworld = server.overworld(), realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		if (realms == null) return "no corpse realms' lands";
		Vec3 home = planets.overworld().pos();
		AstralPlanets.Corpse c = null;
		for (AstralPlanets.Corpse k : planets.corpses()) {
			if (!CorpseLand.hasLand(k.index()) || k.adrift() || !k.kind().getId().equals(target)) continue;
			if (c == null || k.pos().distanceToSqr(home) < c.pos().distanceToSqr(home)) c = k;
		}
		if (c == null) return "no corpse realm " + target + " with a sun";
		AstralPlanets.Corpse corpse = c;
		int[] heart = CorpseLand.heart(c);
		int was = CorpseUnrest.of(server, c);
		JsonObject note = new JsonObject();
		note.addProperty("index", c.index());
		note.addProperty("name", c.name());
		note.addProperty("unrestBefore", was);
		r.astral.add("unrest", note);
		long[] base = new long[1];
		r.add("still", () -> {
			GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
			boolean cycled = cycle.get();
			long time = overworld.getDayTime();
			cycle.set(false, server);
			base[0] = Math.floorDiv(time, PlanetDay.DAY) * PlanetDay.DAY;
			r.restores.add(() -> {
				overworld.setDayTime(time);
				cycle.set(cycled, server);
				CorpseUnrest.set(server, corpse, was);
				for (VoidVestige v : realms.getEntities(ModEntities.VOID_VESTIGE, v -> v.corpse() == corpse.index())) v.discard();
				CorpseUnrest.Data.get(server).risen.remove(corpse.index());
			});
			return 1;
		});
		r.add("make heart", () -> {
			note.add("timings", make(realms, heart[0], heart[1], CORPSE_REACH));
			ChunkPos middle = new ChunkPos(new BlockPos(heart[0], 0, heart[1]));
			realms.getChunkSource().addRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle);
			r.restores.add(() -> realms.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle));
			return 2;
		});
		r.add("settle on " + c.name(), () -> {
			place(r, realms, openEye(realms, heart[0], heart[1]), -90, -8);
			return SETTLE * 6;
		});

		// By day at the rot barrens' edge (round 1's visual review: the unrest's look on the land wasn't shown): the camera just outside the
		// barrens looking into them; at each step the rot's creep of some minutes at once (CorpseUnrest#forCapture), a tremor at 25, an
		// outbreak before the camera at 50 and 75; at 100 the risen, by day. Then by night the sky's veils at each step, and the risen.
		int[] fringe = null;
		float[] fringeYaw = new float[1];
		double[] fringeWay = new double[2];
		search:
		for (int ring = 64; ring <= 4000; ring += 64) {
			for (int k = 0; k < Math.max(8, ring / 32); k++) {
				double a = Math.PI * 2 * k / Math.max(8, ring / 32);
				int x = Mth.floor(heart[0] + Math.cos(a) * ring), z = Mth.floor(heart[1] + Math.sin(a) * ring);
				double rotHere = CorpseLand.rot(c, x, z);
				if (CorpseLand.at(x, z) != c || CorpseLand.depth(c, x, z) < 160 || rotHere < CorpseLand.ROT_FROM - 0.1 || rotHere > CorpseLand.ROT_FROM - 0.05) continue;
				// Into the barrens: up the rot's slope.
				double gx = CorpseLand.rot(c, x + 16, z) - CorpseLand.rot(c, x - 16, z), gz = CorpseLand.rot(c, x, z + 16) - CorpseLand.rot(c, x, z - 16);
				if (gx * gx + gz * gz < 1e-8) continue;
				fringe = new int[] {x, z};
				fringeYaw[0] = yawOf(new Vec3(gx, 0, gz));
				double g = Math.sqrt(gx * gx + gz * gz);
				fringeWay[0] = gx / g;
				fringeWay[1] = gz / g;
				break search;
			}
		}
		if (fringe != null) {
			int[] f = fringe;
			note.add("fringe", intPair(f[0], f[1]));
			// The barrens' edge itself and the camera over the ground the rot creeps out over (round 2's and 3's takes: from over the fringe
			// the edge lay past the frame, and the creep showed only at 100, at its side): up the rot's slope from the fringe to where the rot
			// lies at unrest 0 (CorpseLand#ROT_FROM), the camera 36 blocks back from there and 24 over the trees, looking up the slope at it
			// (by 100 the rot reaches some 40 blocks out from it: CorpseUnrest#rotThreshold).
			double wx = fringeWay[0], wz = fringeWay[1];
			int[] edge = {f[0], f[1]};
			for (int step = 0; step <= 600; step += 2) {
				int x = Mth.floor(f[0] + wx * step), z = Mth.floor(f[1] + wz * step);
				if (CorpseLand.at(x, z) != c || CorpseLand.depth(c, x, z) < 60) break;
				if (CorpseLand.rot(c, x, z) >= CorpseLand.ROT_FROM) {
					edge[0] = x;
					edge[1] = z;
					break;
				}
			}
			int[] cam = {Mth.floor(edge[0] - wx * 36), Mth.floor(edge[1] - wz * 36)};
			note.add("barrensEdge", intPair(edge[0], edge[1]));
			r.add("make the barrens' edge", () -> {
				note.add("timingsFringe", make(realms, cam[0], cam[1], CORPSE_REACH));
				ChunkPos middle = new ChunkPos(new BlockPos(cam[0], 0, cam[1]));
				realms.getChunkSource().addRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle);
				r.restores.add(() -> realms.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, CORPSE_REACH + 2, middle));
				return 2;
			});
			corpseHour(r, overworld, base, 6000, "noon");
			java.util.function.Supplier<Vec3> over = () -> openEye(realms, cam[0], cam[1]).add(0, 24, 0);
			goTo(r, realms, over, fringeYaw[0], 32, "the barrens' edge");
			// The tremor seen close (round 3's take: from 45 up its dust and crack were specks): open ground some 18 blocks on toward the edge,
			// no tree's crown over it nor over the camera, 12 back from it and 12 over it, looking down at it.
			int[] mark = new int[2];
			Vec3[] close = new Vec3[1];
			for (int u : new int[] {0, 25, 50, 75, 100}) {
				r.add("unrest " + u + " by day", () -> {
					CorpseUnrest.set(server, corpse, u);
					ServerPlayer s = r.subject();
					if (s != null && u >= CorpseUnrest.RESTLESS) {
						// An outbreak well before the camera, to be seen whole (round 2's take: 22 blocks off, filling the frame).
						Vec3 ahead = Vec3.directionFromRotation(0, fringeYaw[0]), aside = new Vec3(-ahead.z, 0, ahead.x);
						Vec3 out = ahead.scale(u == 50 ? 46 : 58).add(aside.scale(u == 50 ? -12 : 14));
						BlockPos spot = u == 50 || u == 75 ? realms.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
								BlockPos.containing(s.getX() + out.x, 0, s.getZ() + out.z)) : null;
						CorpseUnrest.forCapture(realms, corpse, s, u, 30_000, null, spot);
					}
					return 40;
				});
				if (u == CorpseUnrest.RESTLESS) {
					r.add("open ground for the tremor", () -> {
						int[] g = openGround(realms, Mth.floor(cam[0] + wx * 18), Mth.floor(cam[1] + wz * 18), -wx * 12, -wz * 12, 28);
						mark[0] = g[0];
						mark[1] = g[1];
						int y = realms.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, g[0], g[1]);
						close[0] = new Vec3(g[0] + 0.5 - wx * 12, y + 12 + EYE, g[1] + 0.5 - wz * 12);
						note.add("tremorAt", intPair(g[0], g[1]));
						return 1;
					});
					goTo(r, realms, () -> close[0], fringeYaw[0], 45, "the tremor's ground");
					// The tremor just before its frame (its crack of corpse-light lives a second or two).
					r.add("a tremor", () -> {
						int y = realms.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, mark[0], mark[1]);
						CorpseUnrest.forCapture(realms, corpse, r.subject(), u, 0, new Vec3(mark[0] + 0.5, y, mark[1] + 0.5), null);
						return 2;
					});
					dayView(r, realms, () -> close[0], fringeYaw[0], 45, "day-u" + u);
					goTo(r, realms, over, fringeYaw[0], 32, "back over the barrens' edge");
					continue;
				}
				dayView(r, realms, over, fringeYaw[0], 32, "day-u" + u);
			}
			// The outbreaks' Vestiges let go before the risen one is shot (round 2's take: they stood before it).
			r.add("let the outbreaks go", () -> {
				for (VoidVestige v : realms.getEntities(ModEntities.VOID_VESTIGE, v -> v.kind() == VoidVestige.OUTBREAK && v.corpse() == corpse.index())) v.discard();
				return 2;
			});
			risenView(r, realms, corpse, heart, note, "risen-day");
		}
		corpseHour(r, overworld, base, 18_000, "night");
		goTo(r, realms, () -> openEye(realms, heart[0], heart[1]), 0, -65, "the heart by night");
		for (int u : new int[] {0, 25, 50, 75, 100}) {
			r.add("unrest " + u, () -> {
				CorpseUnrest.set(server, corpse, u);
				return 60;
			});
			dayView(r, realms, () -> openEye(realms, heart[0], heart[1]), 0, -65, "u" + u + "-up");
		}
		risenView(r, realms, corpse, heart, note, "risen");
		return null;
	}

	/** Its risen Vestige (raised within a second of 100: CorpseUnrest#rise), looked at from 60 blocks off as view {@code name} (none: left out). */
	private static void risenView(Run r, ServerLevel realms, AstralPlanets.Corpse corpse, int[] heart, JsonObject note, String name) {
		Vec3[] at = new Vec3[2];
		r.add("find the risen for " + name, () -> {
			at[0] = null;
			for (VoidVestige v : realms.getEntities(ModEntities.VOID_VESTIGE, v -> v.kind() == VoidVestige.RISEN && v.corpse() == corpse.index())) {
				Vec3 body = v.position().add(0, v.getBbHeight() / 2, 0);
				Vec3 back = new Vec3(heart[0] + 0.5 - body.x, 0, heart[1] + 0.5 - body.z);
				if (back.lengthSqr() < 1) back = new Vec3(1, 0, 0);
				// Near enough to fill a good share of the frame (round 2's take: at 0.7 of its length and 40 more, small).
				Vec3 eye = body.add(back.normalize().scale(v.length() * 0.45 + 24)).add(0, 8, 0);
				at[0] = eye;
				at[1] = body;
				note.add(name + "At", vec(body));
			}
			return 2;
		});
		r.add("go to the risen for " + name, () -> {
			if (at[0] == null) return 0;
			Vec3 look = at[1].subtract(at[0]);
			place(r, realms, at[0], yawOf(look), pitchOf(look));
			return 40;
		});
		r.add("begin " + name, () -> {
			if (at[0] == null) return 0;
			Vec3 look = at[1].subtract(at[0]);
			place(r, realms, at[0], yawOf(look), pitchOf(look));
			begin(r, name, yawOf(look), pitchOf(look), true);
			return LEAD + DAY_VIEW_TICKS;
		});
		r.add("end " + name, () -> {
			if (at[0] != null) end(r);
			return 3;
		});
	}

	/** The subject a spectator (past the corpses' walls) for the views that follow, or creative again. */
	private static void spectating(Run r, boolean on) {
		r.add(on ? "spectate" : "creative again", () -> {
			ServerPlayer s = r.subject();
			if (s != null) s.setGameMode(on ? net.minecraft.world.level.GameType.SPECTATOR : net.minecraft.world.level.GameType.CREATIVE);
			return 4;
		});
	}

	/** The world's day held at {@code hour} of the run's day (its base), before the views that follow. */
	private static void corpseHour(Run r, ServerLevel overworld, long[] base, long hour, String name) {
		r.add("hour " + name, () -> {
			overworld.setDayTime(base[0] + hour);
			return DAY_SET_TICKS;
		});
	}

	private static JsonArray intPair(int a, int b) {
		JsonArray pair = new JsonArray();
		pair.add(a);
		pair.add(b);
		return pair;
	}

	/**
	 * A camera {@code lengths} of corpse {@code c}'s lengths out from its middle: along {@code side} (square to its length), turned toward
	 * its star by {@code sunward} (the cosine of the angle off the line to its star: + toward, - away, 0 side on; none adrift).
	 */
	private static Vec3 corpseEye(AstralPlanets.Corpse c, Vec3 side, Vec3 toSun, double sunward, double lengths) {
		Vec3 dir = toSun == null || sunward == 0 ? side : toSun.scale(sunward).add(side.scale(Math.sqrt(1 - sunward * sunward))).normalize();
		return c.pos().add(dir.scale(c.length() * lengths));
	}

	/** Whether a camera at {@code eye} stands clear of every body's air, every star's heat and every corpse's shield but {@code c}'s. */
	private static boolean corpseEyeClear(AstralPlanets planets, Vec3 eye, AstralPlanets.Corpse c) {
		if (!AstralPlanets.inBound(eye, 500) || planets.atmosphereAt(eye, 60) != null || planets.starNear(eye, AstralRealm.STAR_HEAT + 0.5) != null) return false;
		AstralPlanets.Corpse in = planets.corpseShieldAt(eye, 60);
		return in == null || in == c && !c.inShield(eye, 0);
	}

	/**
	 * The world's day set (held: the cycle is off) to {@code at} before view {@code name}, noted with the hour it is on {@code world}'s land
	 * at {@code column} (null: none) and the noon's longitude there.
	 */
	private static void dayAt(Run r, ServerLevel overworld, java.util.function.LongSupplier at, JsonArray views, String name, AstralPlanets.Planet world,
			java.util.function.Supplier<int[]> column) {
		r.add("day for " + name, () -> {
			long t = at.getAsLong();
			overworld.setDayTime(t);
			JsonObject v = new JsonObject();
			v.addProperty("view", name);
			v.addProperty("worldDay", t);
			v.addProperty("noonLongitude", Math.toDegrees(PlanetDay.noonLongitude(world, t)));
			int[] c = column == null ? null : column.get();
			if (c != null) v.addProperty("hourThere", Math.floorMod(PlanetDay.dayTime(t, world, c[0] + 0.5), PlanetDay.DAY));
			views.add(v);
			return DAY_SET_TICKS;
		});
	}

	/**
	 * The world's day time, on the day of {@code now}, at which {@code planet} lies as it did before the planets turned: its noon at the
	 * longitude its star stands over in space's own axes (its frame then space's, where its axis is straight up, as home's planets' are).
	 */
	static long unturnedDay(AstralPlanets planets, AstralPlanets.Planet planet, long now) {
		Vec3 sun = PlanetDay.sun(planets, planet);
		double turns = Math.atan2(sun.z, sun.x) / (2 * Math.PI);
		long ahead = Math.round(6000 - PlanetDay.start(planet) - turns * PlanetDay.DAY);
		return Math.floorDiv(now, PlanetDay.DAY) * PlanetDay.DAY + Math.floorMod(ahead, PlanetDay.DAY);
	}

	/** How far round a building's box its hollows are looked for (blocks: the bank's slope and its walls' clearance, SectBeard). */
	private static final int HOLLOW_RING = 3;

	/**
	 * The hollows under a structure's raised buildings (Part D round 2's den; SectBeard#bank, the Overworld's too since 2026-11-28): in each
	 * made column under each of its sect's or den's building pieces (not its grounds) and {@link #HOLLOW_RING} round it, the blocks that
	 * aren't ground (not solid, or a tree's) with ground over them, from the piece's paving down to the land as made without the structure
	 * (ChunkGenerator#getBaseHeight), 24 at most: a shelf over a gap. {cells, columns with any, the deepest column's, pieces, columns}.
	 */
	private static JsonObject hollows(ServerLevel level, net.minecraft.world.level.levelgen.structure.StructureStart start) {
		int cells = 0, gapped = 0, deepest = 0, pieces = 0, looked = 0;
		java.util.Set<Long> seen = new java.util.HashSet<>();
		ChunkGenerator generator = level.getChunkSource().getGenerator();
		var random = level.getChunkSource().randomState();
		BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
		for (var piece : start.getPieces()) {
			if (!(piece instanceof SectPiece building) || building.kind() == SectPiece.Kind.TERRACE || building.kind() == SectPiece.Kind.CITY_GROUNDS) continue;
			var box = piece.getBoundingBox();
			pieces++;
			for (int x = box.minX() - HOLLOW_RING; x <= box.maxX() + HOLLOW_RING; x++) {
				for (int z = box.minZ() - HOLLOW_RING; z <= box.maxZ() + HOLLOW_RING; z++) {
					if (!level.hasChunk(x >> 4, z >> 4) || !seen.add(BlockPos.asLong(x, 0, z))) continue;
					looked++;
					int land = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
					boolean roofed = false;
					int gap = 0;
					for (int y = box.minY(); y > Math.max(land, box.minY() - 24); y--) {
						at.set(x, y, z);
						BlockState s = level.getBlockState(at);
						boolean ground = s.isSolid() && !s.is(BlockTags.LEAVES) && !s.is(BlockTags.LOGS);
						if (ground) roofed = true;
						else if (roofed) gap++;
					}
					if (gap > 0) {
						gapped++;
						cells += gap;
						deepest = Math.max(deepest, gap);
					}
				}
			}
		}
		JsonObject h = new JsonObject();
		h.addProperty("cells", cells);
		h.addProperty("columns", gapped);
		h.addProperty("deepest", deepest);
		h.addProperty("pieces", pieces);
		h.addProperty("columnsLooked", looked);
		return h;
	}

	/** The eye 2 over the land at (x, z) (the top that stops one, leaves aside, seen through any barrier). */
	private static Vec3 groundEye(ServerLevel level, int x, int z) {
		return new Vec3(x + 0.5, seenTop(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 2 + EYE, z + 0.5);
	}

	/**
	 * Over the ground at (x, z) and over any tree's crown within 2 blocks of it (the corpse lands' views: round 2's takes looked up into a
	 * swamp's canopy at a hand's heart, and out through a jungle's at a thigh's edge).
	 */
	private static Vec3 openEye(ServerLevel level, int x, int z) {
		int top = seenTop(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		for (int dz = -2; dz <= 2; dz++) {
			for (int dx = -2; dx <= 2; dx++) top = Math.max(top, seenTop(level, Heightmap.Types.MOTION_BLOCKING, x + dx, z + dz));
		}
		return new Vec3(x + 0.5, top + 2 + EYE, z + 0.5);
	}

	/**
	 * The nearest column to (x, z) within {@code reach} whose ground lies open to the sky over a 7 x 7 patch round it (no tree's crown over
	 * it), and with no crown more than 8 over that ground at the camera's column ({@code camDx}, {@code camDz} from it); (x, z) if none.
	 */
	private static int[] openGround(ServerLevel level, int x, int z, double camDx, double camDz, int reach) {
		for (int ring = 0; ring <= reach; ring += 2) {
			int n = Math.max(1, ring * 3);
			for (int k = 0; k < n; k++) {
				double a = Math.PI * 2 * k / n;
				int cx = x + (int) Math.round(Math.cos(a) * ring), cz = z + (int) Math.round(Math.sin(a) * ring);
				int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz);
				boolean open = true;
				for (int dx = -3; dx <= 3 && open; dx++) {
					for (int dz = -3; dz <= 3 && open; dz++) {
						open = level.getHeight(Heightmap.Types.MOTION_BLOCKING, cx + dx, cz + dz) == level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx + dx, cz + dz);
					}
				}
				int camX = Mth.floor(cx + camDx), camZ = Mth.floor(cz + camDz);
				for (int dx = -2; dx <= 2 && open; dx++) {
					for (int dz = -2; dz <= 2 && open; dz++) open = level.getHeight(Heightmap.Types.MOTION_BLOCKING, camX + dx, camZ + dz) <= ground + 8;
				}
				if (open) return new int[] {cx, cz};
			}
		}
		return new int[] {x, z};
	}

	/** On the land at {@code column}: looking east, toward the south 65 degrees up, and west ({@code <name>-east|up|west}). */
	private static void groundViews(Run r, ServerLevel level, java.util.function.Supplier<int[]> column, String name) {
		java.util.function.Supplier<Vec3> eye = () -> {
			int[] c = column.get();
			return c == null ? null : groundEye(level, c[0], c[1]);
		};
		dayView(r, level, eye, -90, -8, name + "-east");
		dayView(r, level, eye, 0, -65, name + "-up");
		dayView(r, level, eye, 90, -8, name + "-west");
	}

	/** A view held still {@link #DAY_VIEW_TICKS} at {@code at} (none where it's null), looking (yaw, pitch). */
	private static void dayView(Run r, ServerLevel level, java.util.function.Supplier<Vec3> at, float yaw, float pitch, String name) {
		r.add("begin " + name, () -> {
			Vec3 eye = at.get();
			if (eye == null) return 0;
			place(r, level, eye, yaw, pitch);
			begin(r, name, yaw, pitch);
			JsonArray row = new JsonArray();
			row.add(r.now() + LEAD);
			row.add(eye.x);
			row.add(eye.y);
			row.add(eye.z);
			row.add(yaw);
			row.add(pitch);
			row.add(0);
			r.way.add(row);
			return LEAD + DAY_VIEW_TICKS;
		});
		r.add("end " + name, () -> {
			if (r.view != null) end(r);
			return 3;
		});
	}

	/**
	 * {@code astral:dump:<x>:<y>:<z>:<r>} (a diagnosis, Part D round 2: a hollow under a den's plaza): on the planets' lands, the structure
	 * pieces whose boxes come within 12 of the box {@code r} each way round (x, y, z), kind and box; each of its columns' ground as the land
	 * is made with no structure (ChunkGenerator#getBaseColumn: its highest block that isn't air); and its blocks as they stand, a letter
	 * each, a slice for each z, top row first (dump.txt in the run's folder).
	 */
	private static String planDump(Run r, MinecraftServer server, String target) {
		String[] p = target.split(":");
		if (p.length != 4) return "astral:dump takes <x>:<y>:<z>:<r>";
		int x = Integer.parseInt(p[0]), y = Integer.parseInt(p[1]), z = Integer.parseInt(p[2]), rad = Integer.parseInt(p[3]);
		ServerLevel lands = server.getLevel(ModDimensions.ASTRAL_SURFACES);
		if (lands == null) return "no planets' lands";
		r.add("dump", () -> {
			StringBuilder out = new StringBuilder("box " + (x - rad) + ".." + (x + rad) + ", " + (y - rad) + ".." + (y + rad) + ", " + (z - rad) + ".." + (z + rad) + "\n");
			java.util.Set<Object> seen = new java.util.HashSet<>();
			for (int cx = (x - rad - 16) >> 4; cx <= (x + rad + 16) >> 4; cx++) {
				for (int cz = (z - rad - 16) >> 4; cz <= (z + rad + 16) >> 4; cz++) {
					for (var start : lands.structureManager().startsForStructure(new ChunkPos(cx, cz), s -> true)) {
						if (!seen.add(start)) continue;
						for (var piece : start.getPieces()) {
							var b = piece.getBoundingBox();
							if (b.maxX() < x - rad - 12 || b.minX() > x + rad + 12 || b.maxZ() < z - rad - 12 || b.minZ() > z + rad + 12) continue;
							out.append("piece ").append(piece instanceof SectPiece sp ? sp.kind().name() : piece.getClass().getSimpleName()).append(' ')
									.append(b.minX()).append(',').append(b.minY()).append(',').append(b.minZ()).append(" .. ")
									.append(b.maxX()).append(',').append(b.maxY()).append(',').append(b.maxZ()).append('\n');
						}
					}
				}
			}
			ChunkGenerator generator = lands.getChunkSource().getGenerator();
			out.append("ground with no structure (x across from ").append(x - rad).append(", z down from ").append(z - rad).append("):\n");
			for (int dz = -rad; dz <= rad; dz++) {
				for (int dx = -rad; dx <= rad; dx++) {
					var column = generator.getBaseColumn(x + dx, z + dz, lands, lands.getChunkSource().randomState());
					int top = lands.getMaxBuildHeight() - 1;
					while (top > lands.getMinBuildHeight() && column.getBlock(top).isAir()) top--;
					out.append(String.format(Locale.ROOT, "%4d", top + 1));
				}
				out.append('\n');
			}
			out.append("blocks: . air  G grass  d dirt  s stone  w water  l leaves  o log  c cobble  m moss  g gravel/path  # other\n");
			for (int dz = -rad; dz <= rad; dz++) {
				out.append("z ").append(z + dz).append('\n');
				for (int yy = y + rad; yy >= y - rad; yy--) {
					out.append(String.format(Locale.ROOT, "%4d ", yy));
					for (int dx = -rad; dx <= rad; dx++) out.append(letter(lands.getBlockState(new BlockPos(x + dx, yy, z + dz))));
					out.append('\n');
				}
			}
			try {
				Files.createDirectories(r.dir);
				Files.writeString(r.dir.resolve("dump.txt"), out);
			} catch (java.io.IOException e) {
				throw new java.io.UncheckedIOException(e);
			}
			return 1;
		});
		return null;
	}

	/** A block's letter in astral:dump. */
	private static char letter(BlockState state) {
		if (state.isAir()) return '.';
		if (state.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)) return 'G';
		if (state.is(BlockTags.DIRT)) return 'd';
		if (state.is(BlockTags.BASE_STONE_OVERWORLD)) return 's';
		if (!state.getFluidState().isEmpty()) return 'w';
		if (state.is(BlockTags.LEAVES)) return 'l';
		if (state.is(BlockTags.LOGS)) return 'o';
		if (state.is(net.minecraft.world.level.block.Blocks.COBBLESTONE) || state.is(net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE)) return 'c';
		if (state.is(net.minecraft.world.level.block.Blocks.MOSS_BLOCK)) return 'm';
		if (state.is(net.minecraft.world.level.block.Blocks.GRAVEL) || state.is(net.minecraft.world.level.block.Blocks.DIRT_PATH)) return 'g';
		if (!state.blocksMotion()) return '.';
		return '#';
	}

	/**
	 * The path (an {@link Alignment.Faction}'s ordinal) of the sect worldgen would start in {@code at}'s chunk, read from its first piece's
	 * tag as {@link SectPiece} saves it (the start laid out, no land made), or -1 where none would start.
	 */
	private static int sectPath(ServerLevel level, Holder<Structure> structure, BlockPos at) {
		ChunkGenerator generator = level.getChunkSource().getGenerator();
		net.minecraft.world.level.levelgen.structure.StructureStart start = structure.value().generate(level.registryAccess(), generator,
				generator.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(), new ChunkPos(at), 0,
				level, structure.value().biomes()::contains);
		if (!start.isValid()) return -1;
		for (net.minecraft.world.level.levelgen.structure.StructurePiece piece : start.getPieces()) {
			if (piece instanceof SectPiece) {
				return piece.createTag(net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext.fromLevel(level)).getInt("Faction");
			}
		}
		return -1;
	}

	/** A path's name for the run's record ("?" for none). */
	private static String pathName(int path) {
		return path >= 0 && path < Alignment.Faction.values().length ? Alignment.Faction.values()[path].name().toLowerCase(Locale.ROOT) : "?";
	}

	/**
	 * One place of the life run: its chunks made round {@code at} (timed), held loaded, its heights kept; the structure's sect founded (its
	 * core ticks: the run waits on it, at most a minute) and told in the run; then its three cameras and, {@code fly}, the flyover.
	 */
	private static void lifePlace(Run r, ServerLevel level, BlockPos at, String world, JsonObject json, boolean fly) {
		int x = at.getX(), z = at.getZ();
		json.addProperty("x", x);
		json.addProperty("z", z);
		int[] ground = new int[1], top = new int[1];
		r.add("make " + world, () -> {
			json.add("timings", make(level, x, z, COMPARE_REACH));
			ChunkPos middle = new ChunkPos(at);
			level.getChunkSource().addRegionTicket(TicketType.FORCED, middle, COMPARE_REACH + 2, middle);
			r.restores.add(() -> level.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, COMPARE_REACH + 2, middle));
			writeHeights(r, level, x, z, world, json);
			ground[0] = seenTop(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			// 200 blocks up, but under the world's top (round 1: a camera over it, at a high sect's 358, drew no land at all).
			top[0] = Math.min(ground[0] + 200, level.getMaxBuildHeight() - 8);
			json.addProperty("ground", ground[0]);
			json.addProperty("topAbove", top[0] - ground[0]);
			json.addProperty("biomeThere", level.getBiome(new BlockPos(x, ground[0], z)).unwrapKey().map(k -> k.location().toString()).orElse("?"));
			place(r, level, new Vec3(x + 0.5, top[0], z + 0.5 + (top[0] - ground[0]) / Math.tan(Math.toRadians(60))), 180, 60);
			return SETTLE * 4;
		});
		// Its sect founded (SectManager#found, as its core first ticks), up to a minute on; its gates kept for the near cameras.
		int[] waited = {0};
		List<BlockPos> gates = new ArrayList<>();
		BlockPos[] core = new BlockPos[1];
		// Its gates as the structure laid them: a sect's gate on its way up the middle and the torii of its two side ways, a den's gate and
		// its side ways' gates (no way runs out the back, where the main hall or the head's hall stands).
		List<net.minecraft.world.level.levelgen.structure.BoundingBox> gateBoxes = new ArrayList<>();
		List<String> gateNames = new ArrayList<>();
		// Its start, for the hollows under its buildings, counted after the views (the count holds the server some seconds: a view begun
		// just after it lost most of its frames as the server caught up).
		net.minecraft.world.level.levelgen.structure.StructureStart[] laid = new net.minecraft.world.level.levelgen.structure.StructureStart[1];
		r.poll("found " + world, 1200, () -> {
			Sect sect = null;
			for (Sect s : SectData.get(level.getServer()).all()) {
				if (!s.extinct && s.dimension == level.dimension() && Math.hypot(s.core.getX() - x, s.core.getZ() - z) < 96) sect = s;
			}
			if (sect == null && waited[0]++ < 1200 && json.has("structure") && !json.get("structure").getAsString().contains("village")) return -1;
			if (sect != null) {
				gates.addAll(sect.posts(Sect.Post.GATE));
				core[0] = sect.core;
				var start = level.structureManager().getStructureWithPieceAt(sect.core,
						ResourceKey.create(Registries.STRUCTURE, new ResourceLocation(json.get("structure").getAsString())));
				for (var piece : start.getPieces()) {
					if (!(piece instanceof SectPiece gate)) continue;
					SectPiece.Kind kind = gate.kind();
					if (kind != SectPiece.Kind.GATE && kind != SectPiece.Kind.TORII && kind != SectPiece.Kind.DEN_GATE) continue;
					gateBoxes.add(piece.getBoundingBox());
					gateNames.add(kind == SectPiece.Kind.TORII ? "a side way's torii" : gateBoxes.size() == 1 ? "its gate" : "a side way's gate");
				}
				json.addProperty("gatesLaid", gateBoxes.size());
				json.addProperty("sect", PlanetLife.named(sect));
				json.addProperty("members", sect.members.size());
				json.addProperty("gates", gates.size());
				int best = -1;
				for (Sect.Member m : sect.members.values()) best = Math.max(best, m.rank);
				json.addProperty("strongestRank", best);
				json.addProperty("floorRank", SectManager.floorRank(sect));
				if (start.isValid()) laid[0] = start;
			}
			return 0;
		});
		lifeView(r, level, () -> new Vec3(x + 0.5, top[0], z + 0.5 + (top[0] - ground[0]) / Math.tan(Math.toRadians(60))), () -> 180f, world + "-top", 60);
		lifeView(r, level, () -> new Vec3(x + 0.5, ground[0] + 64, z + 0.5 + 64 / Math.tan(Math.toRadians(30))), () -> 180f, world + "-high", 30);
		// Near and low: a sect's or a den's from the clearest of the four ways in (openWay: NEAR_AXIS out along each, 6 up, looking at its plaza);
		// a village's 8 over the lowest ground 48 to 96 blocks south (round 1: 48 off stood on a hall; at eye level it faced a bank; from a
		// sect's gate, the Overworld's faced a cutting).
		float[] nearYaw = {180};
		lifeView(r, level, () -> {
			BlockPos open = core[0] == null ? null : openWay(level, core[0], NEAR_AXIS);
			if (open != null) {
				Vec3 eye = wayEye(level, open);
				nearYaw[0] = yawOf(new Vec3(core[0].getX() + 0.5 - eye.x, 0, core[0].getZ() + 0.5 - eye.z));
				json.addProperty("nearFrom", open.toShortString());
				return eye;
			}
			int ez = z + 48, low = Integer.MAX_VALUE;
			for (int dz = 48; dz <= 96; dz += 4) {
				int h = seenTop(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z + dz);
				if (h < low) {
					low = h;
					ez = z + dz;
				}
			}
			return new Vec3(x + 0.5, low + LOW_UP, ez + 0.5);
		}, () -> nearYaw[0], world + "-low", LOW_PITCH);
		// The hollows under its buildings, counted now its views are taken, and a while for the server to catch up before any more.
		r.add("hollows " + world, () -> {
			if (laid[0] == null) return 1;
			json.add("hollows", hollows(level, laid[0]));
			return 60;
		});
		if (!fly) return;
		// On the planet, each of its sect's or den's ways from just inside its gate, looking in along it to the plaza (round 1's visual review:
		// show each way whole; round 2: a sect has three ways, not four, and a way's length is its size's, so the cameras stand by the gates
		// the structure laid, not at a set distance out).
		for (int i = 0; i < 4; i++) {
			int n = i;
			float[] wayYaw = {180};
			lifeView(r, level, () -> {
				if (core[0] == null || n >= gateBoxes.size()) return null;
				BlockPos stand = gateStand(level, core[0], gateBoxes.get(n));
				json.addProperty("way" + (n + 1) + "Out", (int) Math.round(Math.hypot(stand.getX() - core[0].getX(), stand.getZ() - core[0].getZ())));
				json.addProperty("way" + (n + 1) + "From", gateNames.get(n));
				Vec3 eye = wayEye(level, stand);
				wayYaw[0] = yawOf(new Vec3(core[0].getX() + 0.5 - eye.x, 0, core[0].getZ() + 0.5 - eye.z));
				return eye;
			}, () -> wayYaw[0], world + "-gate" + (i + 1), LOW_PITCH);
		}
		String name = world + "-fly";
		int[] k = {0};
		r.add("begin " + name, () -> {
			place(r, level, new Vec3(x + 0.5, top[0], z + 0.5 + FLY_HALF), 180, 60);
			begin(r, name, 180, 60);
			return LEAD;
		});
		r.poll("fly over " + world, FLY_TICKS + 5, () -> {
			if (k[0] > FLY_TICKS) return 0;
			double t = k[0]++ / (double) FLY_TICKS;
			// From FLY_HALF south of it to FLY_END north: the ground it looks at (some 90 blocks ahead) stays on the land made round it (round
			// 1: past it, the last frames showed no land).
			Vec3 eye = new Vec3(x + 0.5, top[0], z + 0.5 + FLY_HALF - (FLY_HALF + FLY_END) * t);
			place(r, level, eye, 180, 60);
			JsonArray row = new JsonArray();
			row.add(r.now());
			row.add(eye.x);
			row.add(eye.y);
			row.add(eye.z);
			row.add(180);
			row.add(60);
			row.add(0);
			r.way.add(row);
			return -1;
		});
		r.add("end " + name, () -> {
			end(r);
			return 3;
		});
	}

	// --- compare:biome (Part C) ---

	/** The chunks made and kept round each place (chunks each way): 17 by 17, what the views see. */
	private static final int COMPARE_REACH = 8;
	/** The stats' square (blocks: the surface's, the trees', the ores' and the caves', the brief's §4.4). */
	private static final int STATS_SIDE = 128;
	/** Each camera of the compare set held this long (ticks). */
	private static final int COMPARE_TICKS = 40;
	/** The eye-level camera's pitch (degrees down): the near ground and what stands on it, the land's far edge in the frame. */
	private static final float EYE_PITCH = 10;
	/**
	 * A compare place may have water standing over its ground at this many of its square's 64 points at most ({@link #wetPoints}); a
	 * swamp's or a mangrove swamp's at any (their water is the biome: Phase 5's swamp worlds, and no Overworld swamp was ever dry).
	 */
	private static final int WET_MAX = 2;

	private static int wetMax(ResourceKey<Biome> key) {
		return key.equals(net.minecraft.world.level.biome.Biomes.SWAMP) || key.equals(net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP) ? 64 : WET_MAX;
	}

	/** The kind of world a biome is its own of (PlanetClimate#lean): a compare looks on that kind's worlds first; null for none. */
	private static AstralPlanets.Kind kindFor(ResourceKey<Biome> key) {
		return switch (key.location().getPath()) {
			case "jungle", "bamboo_jungle", "sparse_jungle" -> AstralPlanets.Kind.JUNGLE;
			case "desert" -> AstralPlanets.Kind.DESERT;
			case "badlands", "eroded_badlands", "wooded_badlands" -> AstralPlanets.Kind.MESA;
			case "snowy_plains", "snowy_taiga", "ice_spikes", "snowy_slopes", "grove" -> AstralPlanets.Kind.FROZEN;
			case "taiga", "old_growth_pine_taiga", "old_growth_spruce_taiga" -> AstralPlanets.Kind.TAIGA;
			case "swamp", "mangrove_swamp" -> AstralPlanets.Kind.SWAMP;
			case "cherry_grove" -> AstralPlanets.Kind.BLOSSOM;
			case "savanna", "savanna_plateau", "windswept_savanna" -> AstralPlanets.Kind.SAVANNA;
			case "mushroom_fields" -> AstralPlanets.Kind.MUSHROOM;
			default -> null;
		};
	}

	/**
	 * {@code compare:biome:<biome> [cave]} (the brief's §10, Part C): that biome in the Overworld and on the nearest new planet that has
	 * it (PlanetNoise: of 24 new planets, the biome's own kind's first, then those nearest the Overworld in space), both places chosen by
	 * one rule: the biome over 80% of
	 * the 128-block square with no sea, river or beach in it, the spot the biome's deepest point ({@link #recentre}, {@link #squareShare}),
	 * no more than {@link #WET_MAX} of the square's 64 points with water standing over the ground ({@link #wetPoints}); the Overworld's
	 * clear of any surface structure's possible start, and with {@code cave} of any structure's ({@link #structureNear}: the planets have
	 * none); the planet's ground nearest the Overworld's (first within 10). The Overworld's searched round 36 starts on three rings 3,000, 6,000
	 * and 9,000 blocks out (on land not yet made: its chunks are timed fresh, as the planet's are), the planet's at its northern
	 * mid-latitudes. The same camera set at both, at noon, the daylight held: 64 blocks up, 20 blocks up, eye level looking the most open
	 * way, and with {@code cave} two spectator's views from in the rock (Y 0 and Y -32, in night vision). Before each place's views its
	 * chunks are made, each one's time noted, and its numbers counted ({@link #landStats}); then a planet still made the old way is timed
	 * the same way.
	 */
	private static String planCompare(Run r, AstralPlanets planets, MinecraftServer server, String biomeName, boolean cave) {
		ResourceLocation id = ResourceLocation.tryParse(biomeName.contains(":") ? biomeName : "minecraft:" + biomeName);
		if (id == null) return "no biome " + biomeName;
		ResourceKey<Biome> key = ResourceKey.create(Registries.BIOME, id);
		if (!server.registryAccess().registryOrThrow(Registries.BIOME).containsKey(key)) return "no biome " + biomeName;
		ServerLevel overworld = server.overworld();
		ServerLevel lands = server.getLevel(ModDimensions.ASTRAL_SURFACES);
		if (lands == null) return "no planets' lands";

		JsonObject owJson = new JsonObject(), planetJson = new JsonObject();
		// One rule for both places (Checkpoint C round 1's technical review; round 2's: standing water, and with the caves any structure):
		// the biome over 80% of the 128-block square, no sea, river or beach in it, the spot the biome's deepest point (recentre), at most
		// WET_MAX of the square's points under standing water; the Overworld's clear of any surface structure's possible start, and with the
		// caves of any structure's; the planet's ground nearest the Overworld's (the first within 10 blocks taken at once).
		BiomeSource owSource = overworld.getChunkSource().getGenerator().getBiomeSource();
		Climate.Sampler owSampler = overworld.getChunkSource().randomState().sampler();
		BlockPos owSpot = null;
		int owGround = 0, tried = 0, shareFails = 0, wetFails = 0, structureFails = 0;
		// Thirty-six starts on three rings round the origin, 3,000, 6,000 and 9,000 blocks out.
		for (int ring = 1; ring <= 3 && owSpot == null; ring++) {
			for (int k = 0; k < 12 && owSpot == null; k++) {
				double a = Math.PI * 2 * k / 12 + ring * 0.26;
				int sx = (int) (Math.cos(a) * 3000 * ring), sz = (int) (Math.sin(a) * 3000 * ring);
				Pair<BlockPos, Holder<Biome>> found = owSource.findBiomeHorizontal(sx, 64, sz, 2400, 48, h -> h.is(key), overworld.random, true, owSampler);
				if (found == null) continue;
				tried++;
				JsonObject trial = new JsonObject();
				BlockPos at = recentre(owSampler, found.getFirst(), key, trial, false);
				if (squareShare(owSampler, at, key, false) < 0.8) {
					shareFails++;
					continue;
				}
				int wet = wetPoints(overworld, at);
				trial.addProperty("wetPoints", wet);
				if (wet > wetMax(key)) {
					wetFails++;
					continue;
				}
				if (structureNear(overworld, owSampler, at, cave)) {
					structureFails++;
					continue;
				}
				owSpot = at;
				owJson.add("spotChoice", trial);
				owGround = overworld.getChunkSource().getGenerator().getBaseHeight(at.getX(), at.getZ(), Heightmap.Types.WORLD_SURFACE_WG, overworld,
						overworld.getChunkSource().randomState());
			}
		}
		owJson.addProperty("placesTried", tried);
		owJson.addProperty("placesUnder80Percent", shareFails);
		owJson.addProperty("placesWithStandingWater", wetFails);
		owJson.addProperty(cave ? "placesNearAnyStructure" : "placesNearASurfaceStructure", structureFails);
		if (owSpot == null) {
			return "no " + biomeName + " in the Overworld over 80% of a dry square with no " + (cave ? "" : "surface ") + "structure: " + tried
					+ " places tried, " + shareFails + " under 80% or by water, " + wetFails + " with standing water, " + structureFails + " by a structure";
		}

		// The planet's: the 24 new worlds nearest the Overworld in space, each at 15°, 30°, 45° and 60° north and three longitudes; the
		// worlds of the biome's own kind first (kindFor: a mesa world's badlands are its leant ones, a swamp world's swamps its own).
		List<AstralPlanets.Planet> worlds = new ArrayList<>();
		for (AstralPlanets.Planet p : planets.planets()) if (PlanetNoise.isNew(p)) worlds.add(p);
		Vec3 home = planets.overworld().pos();
		AstralPlanets.Kind own = kindFor(key);
		worlds.sort(java.util.Comparator.comparingInt((AstralPlanets.Planet p) -> p.kind() == own ? 0 : 1)
				.thenComparingDouble(p -> p.pos().distanceToSqr(home)));
		BiomeSource source = PlanetNoise.generator().getBiomeSource();
		AstralPlanets.Planet planet = null;
		BlockPos spot = null;
		int bestGap = Integer.MAX_VALUE;
		tried = 0;
		shareFails = 0;
		wetFails = 0;
		search:
		for (AstralPlanets.Planet p : worlds.subList(0, Math.min(24, worlds.size()))) {
			Climate.Sampler sampler = PlanetNoise.state(p).sampler();
			for (int lat = 15; lat <= 60; lat += 15) {
				for (int lon = -1; lon <= 1; lon++) {
					int x = p.landX() + lon * 120_000, z = p.landZ() - (int) (lat / 180.0 * AstralPlanets.LAND_RADIUS);
					Pair<BlockPos, Holder<Biome>> found = source.findBiomeHorizontal(x, 64, z, 2400, 48, h -> h.is(key), lands.random, true, sampler);
					if (found == null) continue;
					tried++;
					JsonObject trial = new JsonObject();
					BlockPos at = recentre(sampler, found.getFirst(), key, trial, true);
					if (squareShare(sampler, at, key, true) < 0.8) {
						shareFails++;
						continue;
					}
					int wet = wetPoints(lands, at);
					trial.addProperty("wetPoints", wet);
					if (wet > wetMax(key)) {
						wetFails++;
						continue;
					}
					int ground = lands.getChunkSource().getGenerator().getBaseHeight(at.getX(), at.getZ(), Heightmap.Types.WORLD_SURFACE_WG, lands,
							lands.getChunkSource().randomState());
					int gap = Math.abs(ground - owGround);
					if (gap < bestGap) {
						bestGap = gap;
						planet = p;
						spot = at;
						planetJson.add("spotChoice", trial);
					}
					if (gap <= 10) break search;
				}
			}
		}
		planetJson.addProperty("placesTried", tried);
		planetJson.addProperty("placesUnder80Percent", shareFails);
		planetJson.addProperty("placesWithStandingWater", wetFails);
		planetJson.addProperty("groundGapFromOverworld", bestGap);
		if (planet == null) return "no " + biomeName + " over 80% of a dry square, on the 24 new worlds nearest the Overworld";

		JsonObject compare = new JsonObject();
		compare.addProperty("biome", key.location().toString());
		compare.addProperty("cave", cave);
		r.astral.add("compare", compare);
		owJson.addProperty("world", "overworld");
		planetJson.addProperty("world", "planet");
		planetJson.addProperty("planet", planet.index());
		planetJson.addProperty("name", planet.name());
		planetJson.addProperty("kind", planet.kind().getId());
		compare.add("overworld", owJson);
		compare.add("planet", planetJson);

		// Noon, held, for both.
		r.add("noon", () -> {
			GameRules.BooleanValue cycle = server.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
			boolean cycled = cycle.get();
			long time = overworld.getDayTime();
			cycle.set(false, server);
			overworld.setDayTime(6000);
			r.restores.add(() -> {
				overworld.setDayTime(time);
				cycle.set(cycled, server);
			});
			return 1;
		});
		comparePlace(r, overworld, owSpot, "overworld", owJson, cave, key);
		atNoonOn(r, overworld, planet, spot.getX(), planetJson);
		comparePlace(r, lands, spot, "planet", planetJson, cave, key);
		// The old planet generator's chunk time, measured the same way: the nearest planet still made the old way (in a new world, a
		// volcanic, ashen, barren or crystal one), on land at 30° north.
		AstralPlanets.Planet old = null;
		for (AstralPlanets.Planet p : planets.planets()) {
			if (p.index() < 0 || p.parent() >= 0 || PlanetNoise.isNew(p)) continue;
			if (old == null || p.pos().distanceToSqr(home) < old.pos().distanceToSqr(home)) old = p;
		}
		if (old != null) {
			AstralPlanets.Planet oldPlanet = old;
			JsonObject oldJson = new JsonObject();
			oldJson.addProperty("planet", oldPlanet.index());
			oldJson.addProperty("name", oldPlanet.name());
			oldJson.addProperty("kind", oldPlanet.kind().getId());
			compare.add("oldPlanet", oldJson);
			r.add("make old planet", () -> {
				PlanetTerrain terrain = PlanetTerrain.of(oldPlanet);
				int dz = -(int) (30 / 180.0 * AstralPlanets.LAND_RADIUS), dx = 0;
				for (int k = 0; k < 64 && terrain.column(dx, dz, false).underFluid(); k++) dx += 4000;
				int x = oldPlanet.landX() + dx, z = oldPlanet.landZ() + dz;
				oldJson.addProperty("x", x);
				oldJson.addProperty("z", z);
				oldJson.add("timings", make(lands, x, z, COMPARE_REACH));
				return 5;
			});
		}
		return null;
	}

	/**
	 * The surface biome at block (x, z): vanilla's Overworld table at depth 0 (so a hill's insides don't read as caves); on the planets'
	 * lands ({@code onPlanets}) as the planet's kind has it (PlanetNoise#swapped: a blossom world's cherry groves, a mesa's badlands).
	 */
	private static Holder<Biome> surfaceBiome(Climate.Sampler sampler, int x, int z, boolean onPlanets) {
		Climate.TargetPoint t = sampler.sample(x >> 2, 16, z >> 2);
		Holder<Biome> b = PlanetNoise.biomes().findValue(new Climate.TargetPoint(t.temperature(), t.humidity(), t.continentalness(), t.erosion(), 0, t.weirdness()));
		if (!onPlanets) return b;
		AstralPlanets planets = AstralPlanets.get();
		return PlanetNoise.swapped(planets == null ? null : planets.planetAt(x, z), b, x, z);
	}

	/** The biome's surface share of the 128-block square round {@code at} (16 by 16 points), 0 if any of it is sea, river or beach. */
	private static double squareShare(Climate.Sampler sampler, BlockPos at, ResourceKey<Biome> key, boolean onPlanets) {
		int in = 0;
		for (int i = 0; i < 16; i++) {
			for (int j = 0; j < 16; j++) {
				int x = at.getX() - 60 + i * 8, z = at.getZ() - 60 + j * 8;
				Holder<Biome> b = surfaceBiome(sampler, x, z, onPlanets);
				if (b.is(BiomeTags.IS_OCEAN) || b.is(BiomeTags.IS_RIVER) || b.is(BiomeTags.IS_BEACH)) return 0;
				if (b.is(key)) in++;
			}
		}
		return in / 256.0;
	}

	/**
	 * How many of an 8 by 8 grid over the 128-block square round {@code at} (16 blocks apart) have water standing over the ground: the
	 * column's top block a fluid as the generator's noise makes it (a pond, a lake, a flooded hollow; round 2's technical review: one forest
	 * place was a pond-dotted lowland, and the rule saw only biomes).
	 */
	private static int wetPoints(ServerLevel level, BlockPos at) {
		ChunkGenerator generator = level.getChunkSource().getGenerator();
		int wet = 0;
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				int x = at.getX() - 56 + i * 16, z = at.getZ() - 56 + j * 16;
				NoiseColumn column = generator.getBaseColumn(x, z, level, level.getChunkSource().randomState());
				for (int y = level.getMaxBuildHeight() - 1; y >= level.getMinBuildHeight(); y--) {
					BlockState state = column.getBlock(y);
					if (state.isAir()) continue;
					if (!state.getFluidState().isEmpty()) wet++;
					break;
				}
			}
		}
		return wet;
	}

	/**
	 * Whether a structure could start near {@code at}: a start chunk of its set's placement within reach whose surface biome the structure
	 * may stand in (round 2's first try left the biome out, and nearly every place had some set's start chunk near it). Only those built on
	 * the surface (a village, an outpost, a ruin), within 6 chunks (some 100 blocks), unless {@code any}: then every kind, within 8 chunks
	 * (round 2: a mineshaft's timbers across the Overworld's view at Y -32, and the planets have no structures). Terrain checks aside, so
	 * it errs toward leaving a place out.
	 */
	private static boolean structureNear(ServerLevel level, Climate.Sampler sampler, BlockPos at, boolean any) {
		ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
		boolean onPlanets = level.dimension() == ModDimensions.ASTRAL_SURFACES;
		int cx = at.getX() >> 4, cz = at.getZ() >> 4, reach = any ? 8 : 6;
		for (Holder<StructureSet> set : state.possibleStructureSets()) {
			List<net.minecraft.world.level.levelgen.structure.Structure> kinds = new ArrayList<>();
			for (StructureSet.StructureSelectionEntry entry : set.value().structures()) {
				if (any || entry.structure().value().step() == GenerationStep.Decoration.SURFACE_STRUCTURES) kinds.add(entry.structure().value());
			}
			if (kinds.isEmpty()) continue;
			for (int dx = -reach; dx <= reach; dx++) {
				for (int dz = -reach; dz <= reach; dz++) {
					if (!set.value().placement().isStructureChunk(state, cx + dx, cz + dz)) continue;
					int bx = ((cx + dx) << 4) + 8, bz = ((cz + dz) << 4) + 8;
					Holder<Biome> b = surfaceBiome(sampler, bx, bz, onPlanets);
					for (var s : kinds) if (s.biomes().contains(b)) return true;
				}
			}
		}
		return false;
	}

	/**
	 * A spot well inside the biome found near {@code found}: twice, on a 17 by 17 grid 16 blocks apart round the spot, the point in
	 * the biome with the most of the biome round it (within 64 blocks), the biome read at the ground (its surface biome: the
	 * Overworld's table at depth 0, so a hill's insides don't count as caves). Not the middle of where it lies (round 1's second set):
	 * a forest ringing a peak has the peak at its middle. The share of the grid round the spot in the biome goes in {@code json}.
	 */
	private static BlockPos recentre(Climate.Sampler sampler, BlockPos found, ResourceKey<Biome> key, JsonObject json, boolean onPlanets) {
		int x = found.getX(), z = found.getZ();
		double share = 0;
		for (int pass = 0; pass < 2; pass++) {
			boolean[][] in = new boolean[17][17];
			int n = 0;
			for (int i = 0; i < 17; i++) {
				for (int j = 0; j < 17; j++) {
					int bx = x + (i - 8) * 16, bz = z + (j - 8) * 16;
					in[i][j] = surfaceBiome(sampler, bx, bz, onPlanets).is(key);
					if (in[i][j]) n++;
				}
			}
			share = n / 289.0;
			int best = -1, bi = 8, bj = 8;
			for (int i = 0; i < 17; i++) {
				for (int j = 0; j < 17; j++) {
					if (!in[i][j]) continue;
					int round = 0;
					for (int a = Math.max(0, i - 4); a <= Math.min(16, i + 4); a++) for (int b = Math.max(0, j - 4); b <= Math.min(16, j + 4); b++) if (in[a][b]) round++;
					// The nearer the grid's middle the better, between equals (the search found the biome there).
					if (round > best || round == best && Math.abs(i - 8) + Math.abs(j - 8) < Math.abs(bi - 8) + Math.abs(bj - 8)) {
						best = round;
						bi = i;
						bj = j;
					}
				}
			}
			if (best < 0) break;
			x += (bi - 8) * 16;
			z += (bj - 8) * 16;
		}
		json.addProperty("spotBiomeSharePercent", Math.round(share * 10000) / 100.0);
		json.addProperty("foundX", found.getX());
		json.addProperty("foundZ", found.getZ());
		return new BlockPos(x, 64, z);
	}

	/** One place of a compare run: its chunks made (timed) and kept, its numbers counted, then the camera set. */
	private static void comparePlace(Run r, ServerLevel level, BlockPos spot, String world, JsonObject json, boolean cave, ResourceKey<Biome> biome) {
		int x = spot.getX(), z = spot.getZ();
		json.addProperty("x", x);
		json.addProperty("z", z);
		int[] ground = new int[1];
		r.add("make " + world, () -> {
			json.add("timings", make(level, x, z, COMPARE_REACH));
			ChunkPos middle = new ChunkPos(spot);
			level.getChunkSource().addRegionTicket(TicketType.FORCED, middle, COMPARE_REACH + 2, middle);
			r.restores.add(() -> level.getChunkSource().removeRegionTicket(TicketType.FORCED, middle, COMPARE_REACH + 2, middle));
			json.add("stats", landStats(level, x, z, biome));
			writeHeights(r, level, x, z, world, json);
			ground[0] = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
			json.addProperty("ground", ground[0]);
			json.addProperty("biomeThere", level.getBiome(new BlockPos(x, ground[0], z)).unwrapKey().map(k -> k.location().toString()).orElse("?"));
			place(r, level, new Vec3(x + 0.5, ground[0] + 64, z + 0.5), 0, 30);
			// Four times the usual settling: the client has some 400 chunks to take and build after the server's long pause making them
			// (round 2: at two times, two first views came out a single frame of empty sky).
			return SETTLE * 4;
		});
		compareView(r, level, () -> new Vec3(x + 0.5, ground[0] + 64, z + 0.5), world + "-64", 30);
		compareView(r, level, () -> new Vec3(x + 0.5, ground[0] + 20, z + 0.5), world + "-20", 15);
		// Eye level on open ground, the place and way with the clearest view (openView), 10° down (Checkpoint C round 1: two of four faced
		// a bank; Phase 5 round 1: three had leaves across them).
		float[] eyeYaw = new float[1];
		compareView(r, level, () -> {
			Vec3 eye = openView(level, x, z, eyeYaw);
			json.addProperty("eyeYaw", eyeYaw[0]);
			json.addProperty("eyeX", eye.x);
			json.addProperty("eyeZ", eye.z);
			return eye;
		}, () -> eyeYaw[0], world + "-eye", EYE_PITCH);
		if (cave) {
			// Night vision for the view at Y 0 (a spectator in the rock sees the caves' faces round it, but in the dark: black frames).
			r.add("night vision", () -> {
				ServerPlayer s = r.subject();
				if (s != null) {
					s.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 60, 0, false, false));
					r.restores.add(() -> {
						ServerPlayer p = r.subject();
						if (p != null) p.removeEffect(MobEffects.NIGHT_VISION);
					});
				}
				return 1;
			});
			// Each eye in solid rock (round 2: an eye in a cave's air faced its wall up close), so the caves round show through it.
			compareView(r, level, () -> inRock(level, x, 0, z), world + "-cave", 0);
			// A second cave view each, deeper and turned (round 1: one view can't tell a cave system's chance from a tendency).
			compareView(r, level, () -> inRock(level, x, -32, z), () -> 90f, world + "-cave2", 0);
			r.add("night vision off", () -> {
				ServerPlayer s = r.subject();
				if (s != null) s.removeEffect(MobEffects.NIGHT_VISION);
				return 1;
			});
		}
	}

	/**
	 * The made land's heights round a compare place, for the checker's sky mask by depth (AstralCheck#maskByDepth; Phase 5 round 2: a
	 * mask by colour painted a frozen biome's sunlit snow out): over the {@link #COMPARE_REACH} chunks each way, the top of each column
	 * (MOTION_BLOCKING: trees, water and all), then its top without leaves (the ground and trunks: a line of sight can pass under a
	 * canopy; Phase 5 round 3), both as the eye sees them (through a barrier: {@link #seenTop}), written as {@code <world>-heights.bin} (big-endian shorts, row by row west to east, north to south, the
	 * two layers one after the other), its first column's block, the width and the layers in {@code json}.
	 */
	private static void writeHeights(Run r, ServerLevel level, int x, int z, String world, JsonObject json) {
		ChunkPos middle = new ChunkPos(new BlockPos(x, 0, z));
		int x0 = (middle.x - COMPARE_REACH) << 4, z0 = (middle.z - COMPARE_REACH) << 4, size = (COMPARE_REACH * 2 + 1) << 4;
		java.nio.ByteBuffer heights = java.nio.ByteBuffer.allocate(size * size * 4);
		for (Heightmap.Types layer : new Heightmap.Types[] {Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES}) {
			for (int dz = 0; dz < size; dz++) {
				for (int dx = 0; dx < size; dx++) heights.putShort((short) seenTop(level, layer, x0 + dx, z0 + dz));
			}
		}
		try {
			Files.write(r.dir.resolve(world + "-heights.bin"), heights.array());
			JsonObject h = new JsonObject();
			h.addProperty("file", world + "-heights.bin");
			h.addProperty("x0", x0);
			h.addProperty("z0", z0);
			h.addProperty("size", size);
			h.addProperty("layers", 2);
			json.add("heights", h);
		} catch (java.io.IOException e) {
			json.addProperty("heightsError", e.toString());
		}
	}

	/**
	 * The eye's place and way on open ground near (x, z), the way into {@code yaw} (Phase 5 round 1: in a cherry grove, a mangrove swamp
	 * and a snowy taiga the nearest open block left leaves across the view): of the first 60 places on open ground found ring by ring within
	 * 16 blocks (no tree over it, no trunk or water under it) and the eight ways round, the one with the fewest leaves, logs or solid
	 * blocks in the cone ahead (eight blocks out, 35° to either side, from the ground to three blocks up); between equals, the way the
	 * ground is lowest eight blocks ahead (a bank in front reads as solid already), then the nearest place. Else over (x, z), south.
	 */
	private static Vec3 openView(ServerLevel level, int x, int z, float[] yaw) {
		Vec3 best = null;
		int bestBlocked = Integer.MAX_VALUE, bestLow = Integer.MAX_VALUE, found = 0;
		float bestYaw = 0;
		for (int ring = 0; ring <= 16 && found < 60; ring++) {
			for (int dz = -ring; dz <= ring && found < 60; dz++) {
				for (int dx = -ring; dx <= ring && found < 60; dx++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
					int bx = x + dx, bz = z + dz;
					int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
					if (level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz) != top) continue;
					BlockState under = level.getBlockState(new BlockPos(bx, top - 1, bz));
					if (under.is(BlockTags.LOGS) || !under.getFluidState().isEmpty()) continue;
					found++;
					for (int k = 0; k < 8; k++) {
						float way = k * 45;
						double rad = Math.toRadians(way), fx = -Math.sin(rad), fz = Math.cos(rad);
						int blocked = 0;
						for (int d = 1; d <= 8; d++) {
							int side = (int) Math.ceil(d * 0.7);
							for (int s = -side; s <= side; s++) {
								int cx = Mth.floor(bx + 0.5 + fx * d - fz * s), cz = Mth.floor(bz + 0.5 + fz * d + fx * s);
								for (int up = 0; up <= 3; up++) {
									BlockPos pos = new BlockPos(cx, top + up, cz);
									BlockState state = level.getBlockState(pos);
									if (state.isAir()) continue;
									if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.isSolidRender(level, pos)) blocked++;
								}
							}
						}
						int low = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(bx + 0.5 + fx * 8), Mth.floor(bz + 0.5 + fz * 8));
						if (blocked < bestBlocked || blocked == bestBlocked && low < bestLow) {
							bestBlocked = blocked;
							bestLow = low;
							bestYaw = way;
							best = new Vec3(bx + 0.5, top + EYE, bz + 0.5);
						}
					}
				}
			}
		}
		yaw[0] = bestYaw;
		return best != null ? best : new Vec3(x + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + EYE, z + 0.5);
	}

	/** One camera of the compare set, looking south (yaw 0), {@code pitch} down, its place known only once the run gets there. */
	private static void compareView(Run r, ServerLevel level, java.util.function.Supplier<Vec3> at, String name, float pitch) {
		compareView(r, level, at, () -> 0f, name, pitch);
	}

	/** One camera of the compare set, looking {@code yaw} (known, as its place, once the run gets there), {@code pitch} down. */
	private static void compareView(Run r, ServerLevel level, java.util.function.Supplier<Vec3> at, java.util.function.Supplier<Float> yaw,
			String name, float pitch) {
		r.add("begin " + name, () -> {
			Vec3 eye = at.get();
			float way = yaw.get();
			place(r, level, eye, way, pitch);
			begin(r, name, way, pitch);
			JsonArray row = new JsonArray();
			row.add(r.now() + LEAD);
			row.add(eye.x);
			row.add(eye.y);
			row.add(eye.z);
			row.add(way);
			row.add(pitch);
			row.add(0);
			r.way.add(row);
			return LEAD + COMPARE_TICKS;
		});
		r.add("end " + name, () -> {
			end(r);
			return 3;
		});
	}

	/** An eye at height {@code y} in solid rock nearest (x, z) (within 16 blocks, the eye's block and the one under it solid), else over (x, z). */
	private static Vec3 inRock(ServerLevel level, int x, int y, int z) {
		for (int ring = 0; ring <= 16; ring++) {
			for (int dz = -ring; dz <= ring; dz++) {
				for (int dx = -ring; dx <= ring; dx++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
					BlockPos eye = new BlockPos(x + dx, y + 1, z + dz);
					if (level.getBlockState(eye).isSolidRender(level, eye) && level.getBlockState(eye.below()).isSolidRender(level, eye.below())) {
						return new Vec3(eye.getX() + 0.5, y + EYE, eye.getZ() + 0.5);
					}
				}
			}
		}
		return new Vec3(x + 0.5, y + EYE, z + 0.5);
	}

	/**
	 * The chunks round block (x, z), {@code reach} chunks each way, made now (to full) on the server thread one by one, each one's time
	 * noted: the count, the whole's time, and each chunk's mean, median, 95th percentile and longest (ms). A chunk already made isn't
	 * timed. The same way for both worlds, on the same machine.
	 */
	private static JsonObject make(ServerLevel level, int x, int z, int reach) {
		int cx = x >> 4, cz = z >> 4;
		List<Double> times = new ArrayList<>();
		long start = System.nanoTime();
		for (int dz = -reach; dz <= reach; dz++) {
			for (int dx = -reach; dx <= reach; dx++) {
				if (level.getChunkSource().hasChunk(cx + dx, cz + dz)) continue;
				long t0 = System.nanoTime();
				level.getChunk(cx + dx, cz + dz, ChunkStatus.FULL, true);
				times.add((System.nanoTime() - t0) / 1e6);
			}
		}
		JsonObject t = new JsonObject();
		t.addProperty("chunks", times.size());
		t.addProperty("totalMs", (System.nanoTime() - start) / 1e6);
		if (!times.isEmpty()) {
			List<Double> sorted = new ArrayList<>(times);
			java.util.Collections.sort(sorted);
			t.addProperty("meanMs", sorted.stream().mapToDouble(Double::doubleValue).average().orElse(0));
			t.addProperty("medianMs", sorted.get(sorted.size() / 2));
			t.addProperty("p95Ms", sorted.get(Math.min(sorted.size() - 1, (int) (sorted.size() * 0.95))));
			t.addProperty("maxMs", sorted.get(sorted.size() - 1));
		}
		return t;
	}

	/** The caves' bands (Y, from and to): deep, middle and high, all under the ground. */
	private static final int[][] CAVE_BANDS = {{-56, -25}, {-24, 7}, {8, 39}};

	/**
	 * The brief's numbers (§4.4) round block (x, z), a 128-block square, like with like (the first set, 05:34, compared a coastal forest
	 * with an inland hill and a village's plains with open plains):
	 * <ul>
	 *   <li>the surface (the top block that stops one walking, leaves aside, water as water) and trees per chunk (a log standing on dirt
	 *   or grass) over the columns of the biome compared alone, and none in a chunk a surface structure (a village, a ruin) reaches into
	 *   (the planets have none yet: Part D); the biome's share of the square and the chunks left out are given;</li>
	 *   <li>ores per thousand blocks of stone (stone, deepslate, tuff, granite, diorite, andesite, and the ores in them), all heights,
	 *   so a higher land's extra stone doesn't count as more ore; and per chunk beside it;</li>
	 *   <li>the caves: the open share (air, and water or lava) under the ground in three bands of 32 from Y -56 to 39, over the whole
	 *   square (2.1 million blocks: one 64-block cube was too small a sample, caves come in clusters).</li>
	 * </ul>
	 */
	private static JsonObject landStats(ServerLevel level, int x, int z, ResourceKey<Biome> biome) {
		int half = STATS_SIDE / 2;
		java.util.Map<String, Integer> surface = new java.util.TreeMap<>(), ores = new java.util.TreeMap<>();
		int trees = 0, columns = 0, built = 0, stone = 0;
		int[] air = new int[CAVE_BANDS.length], fluid = new int[CAVE_BANDS.length], under = new int[CAVE_BANDS.length];
		java.util.Map<Long, Boolean> structures = new java.util.HashMap<>();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int bz = z - half; bz < z + half; bz++) {
			for (int bx = x - half; bx < x + half; bx++) {
				int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1;
				int cx = bx >> 4, cz = bz >> 4;
				// A structure on the surface (a village, a ruin): the underground ones (mineshafts, strongholds) leave the land as it is.
				boolean structure = structures.computeIfAbsent(ChunkPos.asLong(cx, cz), k -> {
					var chunk = level.getChunk(cx, cz);
					for (var s : chunk.getAllReferences().keySet()) if (s.step() == GenerationStep.Decoration.SURFACE_STRUCTURES) return true;
					for (var s : chunk.getAllStarts().keySet()) if (s.step() == GenerationStep.Decoration.SURFACE_STRUCTURES) return true;
					return false;
				});
				boolean counted = !structure && level.getBiome(pos.set(bx, top + 1, bz)).is(biome);
				if (structure) built++;
				if (counted) {
					columns++;
					surface.merge(BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos.set(bx, top, bz)).getBlock()).getPath(), 1, Integer::sum);
				}
				int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, bx, bz);
				boolean dirtBelow = false;
				for (int y = level.getMinBuildHeight(); y <= top + 1; y++) {
					BlockState state = level.getBlockState(pos.set(bx, y, bz));
					String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
					if (path.endsWith("_ore")) {
						ores.merge(path.replace("deepslate_", ""), 1, Integer::sum);
						stone++;
					} else if (state.is(BlockTags.BASE_STONE_OVERWORLD)) {
						stone++;
					} else if (counted && dirtBelow && state.is(BlockTags.LOGS)) {
						trees++;
					}
					dirtBelow = state.is(BlockTags.DIRT);
					if (y < floor) {
						for (int b = 0; b < CAVE_BANDS.length; b++) {
							if (y < CAVE_BANDS[b][0] || y > CAVE_BANDS[b][1]) continue;
							under[b]++;
							if (state.isAir()) air[b]++;
							else if (!state.getFluidState().isEmpty() && !state.blocksMotion()) fluid[b]++;
						}
					}
				}
			}
		}
		int all = STATS_SIDE * STATS_SIDE;
		JsonObject stats = new JsonObject();
		stats.addProperty("biomeSharePercent", Math.round(columns * 10000.0 / all) / 100.0);
		stats.addProperty("structureChunks", structures.values().stream().filter(b -> b).count());
		stats.addProperty("columnsCounted", columns);
		JsonObject surfaceJson = new JsonObject();
		int counted = Math.max(1, columns);
		surface.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue())
				.forEach(e -> surfaceJson.addProperty(e.getKey(), Math.round(e.getValue() * 10000.0 / counted) / 100.0));
		stats.add("surfacePercent", surfaceJson);
		stats.addProperty("treesPerChunk", Math.round(trees * 100.0 / (counted / 256.0)) / 100.0);
		JsonObject perStone = new JsonObject(), perChunk = new JsonObject();
		int stoneAll = Math.max(1, stone);
		ores.forEach((k, v) -> {
			perStone.addProperty(k, Math.round(v * 1000.0 * 1000 / stoneAll) / 1000.0);
			perChunk.addProperty(k, Math.round(v * 100.0 / (all / 256.0)) / 100.0);
		});
		stats.add("oresPerThousandStone", perStone);
		stats.add("oresPerChunk", perChunk);
		stats.addProperty("stoneBlocks", stone);
		JsonObject caves = new JsonObject();
		for (int b = 0; b < CAVE_BANDS.length; b++) {
			String band = "y " + CAVE_BANDS[b][0] + " to " + CAVE_BANDS[b][1];
			caves.addProperty(band + ": air", under[b] == 0 ? 0 : Math.round(air[b] * 10000.0 / under[b]) / 100.0);
			caves.addProperty(band + ": water or lava", under[b] == 0 ? 0 : Math.round(fluid[b] * 10000.0 / under[b]) / 100.0);
		}
		stats.add("cavePercent", caves);
		return stats;
	}

	/** A view held still at {@code at}, looking (yaw, pitch), for {@code ticks}, the HUD off. */
	private static void hold(Run r, ServerLevel space, Vec3 at, String name, float yaw, float pitch, int ticks) {
		hold(r, space, at, name, yaw, pitch, ticks, false);
	}

	/** A view held still at {@code at}, looking (yaw, pitch), for {@code ticks}, the HUD shown or not. */
	private static void hold(Run r, ServerLevel space, Vec3 at, String name, float yaw, float pitch, int ticks, boolean hud) {
		r.add("begin " + name, () -> {
			place(r, space, at, yaw, pitch);
			begin(r, name, yaw, pitch, hud);
			JsonArray row = new JsonArray();
			row.add(r.now() + LEAD);
			row.add(at.x);
			row.add(at.y);
			row.add(at.z);
			row.add(yaw);
			row.add(pitch);
			row.add(0);
			r.way.add(row);
			return LEAD + ticks;
		});
		r.add("end " + name, () -> {
			end(r);
			return 3;
		});
	}

	// --- Moving and recording ---

	/** The subject's eye set at {@code eye} in space, looking (yaw, pitch). */
	private static void place(Run r, ServerLevel space, Vec3 eye, float yaw, float pitch) {
		ServerPlayer s = r.subject();
		if (s == null) return;
		s.teleportTo(space, eye.x, eye.y - EYE, eye.z, yaw, pitch);
		AstralRealm.teleported(s);
	}

	/** View {@code name} begins: the subject's client records every tick's frame from {@link #LEAD} ticks on, first person, the HUD off. */
	private static void begin(Run r, String name, float yaw, float pitch) {
		begin(r, name, yaw, pitch, false);
	}

	/** View {@code name} begins, the HUD shown or not. */
	private static void begin(Run r, String name, float yaw, float pitch, boolean hud) {
		if (r.view != null) end(r);
		ServerPlayer recorder = r.subject();
		if (recorder == null) return;
		long now = r.now();
		JsonObject v = new JsonObject();
		v.addProperty("name", name);
		v.addProperty("recorder", recorder.getGameProfile().getName());
		v.addProperty("startGameTime", now + LEAD);
		v.addProperty("camera", "first person");
		v.addProperty("hud", hud);
		v.addProperty("cellsOnly", false);
		v.addProperty("perf", r.perf);
		v.addProperty("aimYaw", yaw);
		v.addProperty("aimPitch", pitch);
		r.view = v;
		r.way = new JsonArray();
		JsonObject w = new JsonObject();
		w.addProperty("view", name);
		w.add("way", r.way);
		r.ways.add(w);
		r.views.add(v);
		FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeByte(VfxCapture.OP_BEGIN);
		buf.writeUtf(r.id);
		buf.writeUtf(name);
		buf.writeUtf(r.dir.toAbsolutePath().toString());
		buf.writeLong(now);
		buf.writeLong(now + LEAD);
		buf.writeBoolean(false); // every frame, not cells
		buf.writeBoolean(r.perf); // a perf run: no frames, the frame rate unbound, the frame times alone
		buf.writeBoolean(hud);
		buf.writeByte(VfxCapture.CAMERA_FIRST);
		buf.writeFloat(yaw);
		buf.writeFloat(pitch);
		buf.writeUtf(r.label);
		ServerPlayNetworking.send(recorder, VfxCapture.CHANNEL, buf);
		DefyingTheHeavens.LOGGER.info("[DTH-VFX] view {} of {} begins", name, r.id);
	}

	private static void mark(Run r, String name) {
		long now = r.now();
		JsonObject e = new JsonObject();
		e.addProperty("name", name);
		e.addProperty("gameTime", now);
		e.addProperty("view", r.view == null ? "" : r.view.get("name").getAsString());
		r.events.add(e);
		ServerPlayer recorder = r.subject();
		if (recorder == null) return;
		FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeByte(VfxCapture.OP_MARK);
		buf.writeUtf(name);
		buf.writeLong(now);
		ServerPlayNetworking.send(recorder, VfxCapture.CHANNEL, buf);
	}

	/** The view being recorded ends: its recorder writes out its frames and the run's record so far. */
	private static void end(Run r) {
		if (r.view == null) return;
		r.view.addProperty("endGameTime", r.now());
		ServerPlayer recorder = r.subject();
		if (recorder != null) {
			FriendlyByteBuf buf = PacketByteBufs.create();
			buf.writeByte(VfxCapture.OP_END);
			buf.writeUtf(record(r), 4_000_000);
			ServerPlayNetworking.send(recorder, VfxCapture.CHANNEL, buf);
		}
		DefyingTheHeavens.LOGGER.info("[DTH-VFX] view {} of {} ends", r.view.get("name").getAsString(), r.id);
		r.view = null;
	}

	// --- Ticking and ending ---

	private static void tick(MinecraftServer server) {
		Run r = run;
		if (r == null || r.server != server) return;
		r.age++;
		if (r.subject() == null) {
			finish(r, "the subject left the game");
			return;
		}
		while (r.index < r.steps.size() && r.age >= r.nextAt) {
			Step step = r.steps.get(r.index);
			int wait;
			try {
				wait = step.action().getAsInt();
			} catch (RuntimeException e) {
				DefyingTheHeavens.LOGGER.warn("[DTH-VFX] step '{}' of {} failed", step.name(), r.id, e);
				finish(r, step.name() + ": " + e.getMessage());
				return;
			}
			if (run != r) return;
			if (wait < 0) {
				if (++r.repeats > step.limit()) {
					finish(r, step.name() + ": waited too long");
					return;
				}
				r.nextAt = r.age + 1;
				break;
			}
			r.repeats = 0;
			r.index++;
			r.nextAt = r.age + wait;
		}
		if (r.index >= r.steps.size() && r.age >= r.nextAt) finish(r, null);
	}

	/** The run ends ({@code failure}: why, or null when it went through): everything it changed put back, its record written. */
	private static void finish(Run r, String failure) {
		run = null;
		if (failure != null) {
			r.notes.add("FAILED: " + failure);
			if (r.view != null) r.view.addProperty("cutShort", true);
		}
		try {
			end(r);
		} catch (RuntimeException e) {
			DefyingTheHeavens.LOGGER.warn("[DTH-VFX] ending {} threw", r.id, e);
		}
		for (int i = r.restores.size() - 1; i >= 0; i--) {
			try {
				r.restores.get(i).run();
			} catch (RuntimeException e) {
				DefyingTheHeavens.LOGGER.warn("[DTH-VFX] putting back after {} threw", r.id, e);
			}
		}
		r.json.addProperty("result", failure == null ? "done" : "failed");
		try {
			Files.writeString(r.dir.resolve("server.json"), record(r), StandardCharsets.UTF_8);
		} catch (IOException e) {
			DefyingTheHeavens.LOGGER.warn("[DTH-VFX] couldn't write {}'s record", r.id, e);
		}
		String line = failure == null ? "Capture " + r.id + " done." : "Capture " + r.id + " failed: " + failure;
		r.source.sendSystemMessage(Component.literal(line));
		DefyingTheHeavens.LOGGER.info("[DTH-VFX] run {} {}{}", r.id, failure == null ? "done" : "failed: ", failure == null ? "" : failure);
	}

	/** The run's record as it stands, as the effects' runs write theirs, with its Astral part. */
	private static String record(Run r) {
		JsonObject o = r.json.deepCopy();
		o.addProperty("id", r.id);
		o.addProperty("spec", r.text);
		o.addProperty("kind", r.kind);
		o.addProperty("label", r.label);
		o.addProperty("written", LocalDateTime.now().toString());
		o.add("views", r.views.deepCopy());
		o.add("events", r.events.deepCopy());
		o.add("cells", new JsonArray());
		o.add("world", new JsonArray());
		o.add("notes", r.notes.deepCopy());
		JsonObject astral = r.astral.deepCopy();
		astral.add("ways", r.ways.deepCopy());
		astral.addProperty("eyeHeight", EYE);
		o.add("astral", astral);
		return new GsonBuilder().setPrettyPrinting().create().toJson(o);
	}

	// --- Geometry and the catalog ---

	/** Every star within {@code reach} of {@code at}: index, x, y, z, radius, colour (0xRRGGBB), name. */
	private static JsonArray starsNear(AstralPlanets planets, Vec3 at, double reach) {
		JsonArray out = new JsonArray();
		for (AstralPlanets.Star s : planets.stars()) {
			if (s.pos().distanceTo(at) > reach) continue;
			JsonArray row = new JsonArray();
			row.add(s.index());
			row.add(s.pos().x);
			row.add(s.pos().y);
			row.add(s.pos().z);
			row.add(s.radius());
			row.add(s.colour() & 0xFFFFFF);
			row.add(s.name());
			out.add(row);
		}
		return out;
	}

	/** Every planet (and the Overworld) within {@code reach} of {@code at}: index, x, y, z, radius, kind. */
	private static JsonArray planetsNear(AstralPlanets planets, Vec3 at, double reach) {
		JsonArray out = new JsonArray();
		List<AstralPlanets.Planet> all = new ArrayList<>(planets.planets());
		all.add(0, planets.overworld());
		for (AstralPlanets.Planet p : all) {
			if (p.pos().distanceTo(at) > reach) continue;
			JsonArray row = new JsonArray();
			row.add(p.index());
			row.add(p.pos().x);
			row.add(p.pos().y);
			row.add(p.pos().z);
			row.add(p.radius());
			row.add(p.kind().getId());
			// Its star system: the checker shrinks it as the sky does, by its own star (the nearest star to a planet isn't always its own).
			row.add(p.system());
			out.add(row);
		}
		return out;
	}

	/** {@code v} turned by {@code radians} about the upright. */
	private static Vec3 turned(Vec3 v, double radians) {
		double c = Math.cos(radians), s = Math.sin(radians);
		return new Vec3(v.x * c - v.z * s, v.y, v.x * s + v.z * c).normalize();
	}

	/** {@code v} (a unit) turned by {@code radians} toward the horizon, south first if it is straight up or down: for upright views. */
	private static Vec3 tilted(Vec3 v, double radians) {
		Vec3 level = new Vec3(v.x, 0, v.z);
		level = level.lengthSqr() < 1.0e-8 ? new Vec3(0, 0, 1) : level.normalize();
		// The unit square to v in the upright plane through it, on the horizon's side.
		Vec3 side = level.subtract(v.scale(level.dot(v))).normalize();
		return v.scale(Math.cos(radians)).add(side.scale(Math.sin(radians))).normalize();
	}

	/** The upright sight's eye lies this far below (above) its star (blocks). */
	private static final double SIGHT_UPRIGHT = 18_000;

	/**
	 * Whether the straight way from {@code from} to {@code to} meets no planet's air and passes through no star's heat (but {@code target}'s,
	 * which it heads for), {@code from} clear of both too.
	 */
	private static boolean clearLine(AstralPlanets planets, Vec3 from, Vec3 to, AstralPlanets.Star target) {
		if (planets.atmosphereAlong(from, to) != null || planets.atmosphereAt(from, 400) != null) return false;
		for (int i = 0; i <= 64; i++) {
			AstralPlanets.Star near = planets.starNear(from.lerp(to, i / 64.0), AstralRealm.STAR_HEAT + 1.5);
			if (near != null && near != target) return false;
		}
		return AstralPlanets.inBound(from, 2000);
	}

	// --- astral:fly ---

	/**
	 * {@code astral:fly:<up|down|level> [secs=12]} (space all around, 2026-11-24): flying where one looks (client SpaceFlight), by the
	 * subject's own flight, not set along a way. In creative (no heat, no years, no Vestiges), at its realm's speed in space (a plan sets
	 * the realm first), from below (above, level with) a star near home with a clear way to it, looking straight at it, its client holding
	 * forward and sprint (the harness's "[DTH-FLY]") while the frames are recorded and the eye's place each tick (the rows: its speed up as
	 * level). The way is long enough for the flight to end some six radii short of the star.
	 */
	private static String planFly(Run r, AstralPlanets planets, ServerLevel space, ServerPlayer subject, String target, int ticks) {
		Vec3 dir = switch (target) {
			case "up" -> new Vec3(0, 1, 0);
			case "down" -> new Vec3(0, -1, 0);
			case "level" -> new Vec3(1, 0, 0);
			default -> null;
		};
		if (dir == null) return "astral:fly takes up, down or level";
		float speed = AstralRealm.spaceSpeed(CultivationManager.get(subject));
		double travel = 22.2 * speed * ticks; // sprinting, as QiFlight#stepAt has it
		AstralPlanets.Star home = planets.star(0), star = null;
		Vec3 from = null;
		List<AstralPlanets.Star> byHome = new ArrayList<>(planets.stars());
		byHome.sort(java.util.Comparator.comparingDouble(s -> s.pos().distanceTo(home.pos())));
		for (AstralPlanets.Star s : byHome) {
			double length = travel + s.radius() * 6;
			Vec3 at = s.pos().subtract(dir.scale(length));
			if (clearLine(planets, at, s.pos().subtract(dir.scale(s.radius() * 4)), s)) {
				star = s;
				from = at;
				break;
			}
		}
		if (star == null) return "no star with a clear way " + target + " to it";
		AstralPlanets.Star to = star;
		Vec3 eye = from;
		float yaw = target.equals("level") ? yawOf(dir) : 0, pitch = pitchOf(dir);
		JsonObject f = new JsonObject();
		f.addProperty("way", target);
		f.addProperty("star", to.index());
		f.addProperty("name", to.name());
		f.addProperty("radius", to.radius());
		f.add("pos", vec(to.pos()));
		f.add("from", vec(eye));
		f.addProperty("flyingSpeed", speed);
		f.addProperty("ticks", ticks);
		r.astral.add("fly", f);
		r.astral.add("stars", starsNear(planets, to.pos(), travel * 3));
		r.astral.add("planets", planetsNear(planets, to.pos(), travel * 2));
		String name = "fly-" + target;
		int[] k = {0};
		r.add("place " + name, () -> {
			ServerPlayer p = r.subject();
			if (p == null) return 1;
			p.setGameMode(GameType.CREATIVE);
			place(r, space, eye, yaw, pitch);
			p.getAbilities().flying = true;
			p.onUpdateAbilities();
			return SETTLE;
		});
		r.add("begin " + name, () -> {
			place(r, space, eye, yaw, pitch);
			begin(r, name, yaw, pitch, false);
			return LEAD - 1;
		});
		r.add("hold forward " + name, () -> {
			ServerPlayer p = r.subject();
			if (p != null) p.sendSystemMessage(Component.literal("[DTH-FLY] " + p.getGameProfile().getName() + " " + ticks));
			mark(r, "forward");
			return 1;
		});
		r.poll("fly " + name, ticks + 25, () -> {
			ServerPlayer p = r.subject();
			if (p == null || k[0]++ >= ticks + 20) return 0;
			Vec3 at = p.getEyePosition();
			JsonArray row = new JsonArray();
			row.add(r.now());
			row.add(at.x);
			row.add(at.y);
			row.add(at.z);
			row.add(p.getYRot());
			row.add(p.getXRot());
			row.add(at.distanceTo(to.pos()));
			r.way.add(row);
			return -1;
		});
		r.add("end " + name, () -> {
			end(r);
			ServerPlayer p = r.subject();
			if (p != null) p.setGameMode(GameType.SPECTATOR);
			return 10;
		});
		return null;
	}

	/** Minecraft's yaw for looking along {@code v} (0 is +Z, south; 90 is -X). */
	private static float yawOf(Vec3 v) {
		return (float) Math.toDegrees(Math.atan2(-v.x, v.z));
	}

	/** Minecraft's pitch for looking along {@code v} (down is positive). */
	private static float pitchOf(Vec3 v) {
		return (float) Math.toDegrees(-Math.asin(Math.max(-1, Math.min(1, v.normalize().y))));
	}

	private static JsonArray vec(Vec3 v) {
		JsonArray a = new JsonArray();
		a.add(v.x);
		a.add(v.y);
		a.add(v.z);
		return a;
	}

	private AstralCapture() {}
}
