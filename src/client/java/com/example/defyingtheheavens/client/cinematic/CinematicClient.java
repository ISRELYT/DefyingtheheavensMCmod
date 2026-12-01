package com.example.defyingtheheavens.client.cinematic;

import com.example.defyingtheheavens.Cinematics;
import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.ModDimensions;
import com.example.defyingtheheavens.ModPackets;
import com.example.defyingtheheavens.Realm;
import com.example.defyingtheheavens.Stage;
import com.example.defyingtheheavens.TwoPaths;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The breakthrough cinematics on this client (the VFX plan, step B1): the ones it has been told of (Cinematics, on the server), each
 * played from the server's start tick, so a late-comer joins it mid-way and the same seed always plays the same. Everything is worked
 * out from the elapsed ticks and the partial tick (Playing#elapsed): smooth at any frame rate, still while a single-player game is
 * paused.
 *
 * This client's own player's cinematic (FULL or SHORT) takes the camera (CinematicCamera, through the camera mixin), the HUD (the
 * letterbox, the title and the skip ring: CinematicHud), the music and the controls, and holds the player where they sat; anyone
 * else's is drawn in the world only (GreyBox), from wherever this player stands. Any failure ends them all and puts everything back.
 */
public final class CinematicClient {
	/** One cinematic this client knows of. */
	public static final class Playing {
		public final int entityId;
		public final UUID player;
		public final Realm realm;
		public final Stage stage;
		public final TwoPaths.Path path;
		public final Cinematics.Version version;
		public final long seed;
		public final Vec3 at;
		public final float facing;
		public final long start;
		public final int length;
		public final Sequence seq;
		public final Probe probe;
		/** Whether it takes this client's camera: the local player's own, FULL or SHORT. */
		public final boolean own;
		/** The world this client saw it begin in: a client that moves to another world drops it. */
		public final ResourceKey<Level> world;
		/** The obsession its player named before the tribulation (FourAxis.Axis's ordinal), or -1: none (its sign in the film: HeroFxLate#sign). */
		public int obsession = -1;
		/** Its own player's view as it began (the camera blends from it, so the take-over never cuts), and the camera they go back to. */
		CinematicCamera.View from;
		CameraType returnTo;
		/** Each shot's turn about its subject, where its own angle would stand in rock (CinematicCamera#turnOf); null till first asked. */
		Map<Sequence.Shot, Float> turns;

		Playing(int entityId, UUID player, Realm realm, Stage stage, TwoPaths.Path path, Cinematics.Version version, long seed, Vec3 at,
				float facing, long start, int length, Sequence seq, Probe probe, boolean own, ResourceKey<Level> world) {
			this.world = world;
			this.entityId = entityId;
			this.player = player;
			this.realm = realm;
			this.stage = stage;
			this.path = path;
			this.version = version;
			this.seed = seed;
			this.at = at;
			this.facing = facing;
			this.start = start;
			this.length = length;
			this.seq = seq;
			this.probe = probe;
			this.own = own;
		}

		/**
		 * Film ticks since it began, with the partial tick: everything shown is a function of this. A film tick lasts CinematicTimes.PACE
		 * of the world's (the user's 1.5, 2026-11-21: every film plays that much slower than it is written).
		 */
		public float elapsed(float partial) {
			Minecraft mc = Minecraft.getInstance();
			return mc.level == null ? 0
					: Math.max(0, ((mc.level.getGameTime() - start) + partial) / (float) com.example.defyingtheheavens.CinematicTimes.PACE);
		}

		/** The films' light's clock (FilmLight, step L): {@link #elapsed} at the tick, held where the server sets the world's clock back. */
		private float lightTicks = Float.NEGATIVE_INFINITY;

		/**
		 * Film ticks for the films' light, read once a client tick: the world's, but never going back. The server sets a client's clock back
		 * now and then, and a light read from it stepped the land 9, 6, 9 once (step L's technical review, round 1).
		 */
		float lightTicks() {
			return lightTicks = Math.max(lightTicks, elapsed(0));
		}

		/**
		 * The story's tick at this film's tick {@code t} (step B4): what is shown then. The short version is a cut of the full film
		 * (Sequence#story), so its camera, effects, overlays, grade, shake and title are the full film's at the story's tick; its takeover,
		 * hand-back, letterbox, sounds and the server's moments keep its own clock. The full version's story is its own clock.
		 */
		public float story(float t) {
			return seq.story(t);
		}

		private float shown = Float.NaN, shownPartial = Float.NaN;
		private long shownAt, shownTick = Long.MIN_VALUE;

		/**
		 * The film's clock for what is drawn this frame (the camera, the effects, the HUD: every one the same within a frame). B2a's technical
		 * review found the world's clock with the partial tick stepping a tick back, and later a tick ahead, every few seconds on a 30 fps
		 * client; this one runs on evenly by the frames' real time, pulled toward the world's each frame, and never goes back: when the
		 * world's falls behind it (a stalled server sends its ticks late), it holds until the world catches up; when it falls behind the
		 * world's (the stall over, the ticks come at once), it is pulled up faster, over a few frames, never in one jump, unless it is far
		 * behind (a long freeze: then at once, forward). B2b's technical review, round 1: it took the world's at once both ways. Ticks' own
		 * reckoning keeps {@link #elapsed}.
		 */
		public float shown(float partial) {
			Minecraft mc = Minecraft.getInstance();
			if (mc.level == null) return 0;
			long tick = mc.level.getGameTime();
			if (tick == shownTick && partial == shownPartial) return shown;
			float world = elapsed(partial);
			long now = System.nanoTime();
			float pace = (float) com.example.defyingtheheavens.CinematicTimes.PACE;
			if (Float.isNaN(shown) || world - shown > 40) {
				shown = Float.isNaN(shown) ? world : Math.max(shown, world);
			} else {
				// Where an even clock would be by now, never more than a world tick past the world's (a paused game, a stalled server hold it).
				float even = Math.min(shown + (now - shownAt) / 1.0E9f * 20f / pace, world + 1f / pace);
				// A third of the way to the world's each frame, half when more than two film ticks behind it.
				float pull = world - even > 2 ? 0.5f : 0.35f;
				shown = Math.max(shown, even + (world - even) * pull);
			}
			shownAt = now;
			shownTick = tick;
			shownPartial = partial;
			return shown;
		}
	}

	/** What the world round the start is like (the brief §6.7), read once as it begins. */
	/**
	 * Where a film plays, for what it changes there (the brief §6.7; B3, 2026-11-22): the overworld's way (its clouds, its gold); the
	 * Netherworld's (the ghost path's palette: the gold turned to yin cyan and teal, the storm teal: Fx#cold); the Upper Realm's (a storm
	 * with a jade cast under its jade sky); or a starlit void's (space, an airless world of the Astral Realm, the Great Void and the breach
	 * up to it: no clouds, so no storm deck, and the pillar runs on up to the stars).
	 */
	public enum Place { EARTH, NETHERWORLD, JADE, STARS }

	/**
	 * What the film reads of where it plays, as it begins: the ground's and the pillar's top's heights, whether the sky is open over it,
	 * the {@link Place}, whether the player sits in water or on it (rings and spray on the water: HeroFx#water), and under a roof the server
	 * carves open, the roof's underside over them ({@code roof}; NaN: none), which the strike is filmed against (CinematicCamera#roofStrike).
	 */
	public record Probe(double groundY, double topY, boolean openSky, Place place, boolean water, double roof) {
		/** How far up the pillar runs where there are no clouds and the stars are its sky (Place#STARS). */
		static final double STARS_UP = 180;

		/**
		 * The pillar goes up to the ceiling over the player, or to the clouds (or 100 blocks up where there are none). Under a roof the
		 * server carves open ({@code shaftTop}: the top of the shaft its pillar breaks through to the sky, BreakthroughShaft; NaN: none),
		 * the film plays as under open sky, its sky at least 24 blocks over the shaft's top; the rock hides the sky's effects until it opens.
		 */
		static Probe of(Level level, Vec3 at, double shaftTop) {
			Place place = placeOf(level);
			boolean water = inWater(level, at);
			// (The shaft is carved from two blocks over the feet, BreakthroughShaft#plan: the roof's underside is the first block from there.)
			if (!Double.isNaN(shaftTop)) return new Probe(at.y, Math.max(shaftTop + 24, sky(at, place)), true, place, water, firstSolid(level, at, 2));
			double ceiling = firstSolid(level, at, 3);
			return Double.isNaN(ceiling) ? new Probe(at.y, sky(at, place), true, place, water, Double.NaN)
					: new Probe(at.y, Math.max(at.y + 4, ceiling), false, place, water, Double.NaN);
		}

		/** The first block over {@code at} that isn't air, from {@code from} blocks up (its underside's height), or NaN: none within 160. */
		private static double firstSolid(Level level, Vec3 at, int from) {
			for (int dy = from; dy < 160 && at.y + dy < level.getMaxBuildHeight(); dy++) {
				if (!level.getBlockState(net.minecraft.core.BlockPos.containing(at.x, at.y + dy, at.z)).isAir()) return Math.floor(at.y + dy);
			}
			return Double.NaN;
		}

		/**
		 * The open sky's height over {@code at}: the clouds, kept between 40 and 140 blocks up (100 where there are none); where the stars
		 * are the sky, {@link #STARS_UP}.
		 */
		private static double sky(Vec3 at, Place place) {
			if (place == Place.STARS) return at.y + STARS_UP;
			float clouds = Minecraft.getInstance().level == null ? Float.NaN : Minecraft.getInstance().level.effects().getCloudHeight();
			return Float.isNaN(clouds) ? at.y + 100 : Math.max(at.y + 40, Math.min(clouds, at.y + 140));
		}

		/** Which {@link Place} {@code level} is: a planet's land is a starlit void's where it has too little air for clouds (AstralClient). */
		private static Place placeOf(Level level) {
			ResourceKey<Level> world = level.dimension();
			if (world.equals(ModDimensions.NETHERWORLD)) return Place.NETHERWORLD;
			if (world.equals(ModDimensions.UPPER_REALM)) return Place.JADE;
			if (world.equals(ModDimensions.ASTRAL_VOID) || world.equals(ModDimensions.GREAT_VOID) || world.equals(ModDimensions.VOID_BREACH)) return Place.STARS;
			if (world.equals(ModDimensions.ASTRAL_SURFACES) && level instanceof net.minecraft.client.multiplayer.ClientLevel client
					&& Float.isNaN(client.effects().getCloudHeight())) {
				return Place.STARS;
			}
			return Place.EARTH;
		}

		/** Whether the player sits in water or on it: their feet's block or the one under them holds water. */
		private static boolean inWater(Level level, Vec3 at) {
			net.minecraft.core.BlockPos feet = net.minecraft.core.BlockPos.containing(at);
			return level.getFluidState(feet).is(net.minecraft.tags.FluidTags.WATER) || level.getFluidState(feet.below()).is(net.minecraft.tags.FluidTags.WATER);
		}
	}

	private static final Map<UUID, Playing> PLAYING = new HashMap<>();
	/** This client's own player's cinematic, while it takes the camera. */
	private static Playing own;
	/** The last cinematic begun here, ended or not (the capture tool's record of which shots it played: VfxRecorder). */
	private static Playing lastBegun;
	private static CameraType cameraBefore;
	/** Ticks Sneak has been held toward a skip. */
	private static int skipHeld;

	public static void register() {
		CinematicSettings.load();
		ClientPlayNetworking.registerGlobalReceiver(ModPackets.CINEMATIC_START, (client, handler, buf, sender) -> {
			int entityId = buf.readVarInt();
			UUID player = buf.readUUID();
			Realm realm = Realm.values()[buf.readVarInt()];
			Stage stage = Stage.values()[buf.readVarInt()];
			TwoPaths.Path path = TwoPaths.Path.values()[buf.readVarInt()];
			Cinematics.Version version = Cinematics.Version.values()[buf.readVarInt()];
			long seed = buf.readLong();
			Vec3 at = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
			float facing = buf.readFloat();
			long start = buf.readLong();
			int length = buf.readVarInt();
			int obsession = buf.readVarInt();
			double shaftTop = buf.readDouble(); // under a roof, the top of the shaft its pillar carves to the sky; NaN: none
			client.execute(() -> safely(() -> begin(entityId, player, realm, stage, path, version, seed, at, facing, start, length, obsession,
					shaftTop)));
		});
		ClientPlayNetworking.registerGlobalReceiver(ModPackets.CINEMATIC_END, (client, handler, buf, sender) -> {
			UUID id = buf.readUUID();
			client.execute(() -> end(id));
		});
		// A new stage within a realm with a cinematic: its stage flourish, no camera taken (step B4, StageFlourish).
		ClientPlayNetworking.registerGlobalReceiver(ModPackets.CINEMATIC_FLOURISH, (client, handler, buf, sender) -> {
			int entityId = buf.readVarInt();
			UUID player = buf.readUUID();
			Realm realm = Realm.values()[buf.readVarInt()];
			Stage stage = Stage.values()[buf.readVarInt()];
			TwoPaths.Path path = TwoPaths.Path.values()[buf.readVarInt()];
			long seed = buf.readLong();
			Vec3 at = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
			float facing = buf.readFloat();
			long start = buf.readLong();
			client.execute(() -> safely(() -> StageFlourish.begin(entityId, player, realm, stage, path, at, facing, start, seed)));
		});
		ClientTickEvents.START_CLIENT_TICK.register(client -> safely(CinematicClient::swallowKeys));
		ClientTickEvents.END_CLIENT_TICK.register(client -> safely(CinematicClient::tick));
		ClientTickEvents.END_CLIENT_TICK.register(client -> safely(StageFlourish::tick));
		// The films' light (step L): after both, from what plays now; a film or flourish dropped on a failure goes out with the next tick,
		// the land built again without it.
		ClientTickEvents.END_CLIENT_TICK.register(client -> safely(FilmLight::tick));
		net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register(StageFlourish::hud);
		// What is drawn in the world: the effects into their own layer (client/fx; the grey box's stand-ins, for what isn't built yet, with
		// them), the torn-up ground's blocks into the world itself. The layer goes over the frame from GameRendererMixin (FxPost).
		com.example.defyingtheheavens.client.fx.Fx.register();
		com.example.defyingtheheavens.client.fx.FxLayer.painter(HeroFx::wants, HeroFx::paint);
		com.example.defyingtheheavens.client.fx.FxLayer.painter(StageFlourish::wants, StageFlourish::paint);
		WorldRenderEvents.END.register(com.example.defyingtheheavens.client.fx.FxLayer::onWorldEnd);
		WorldRenderEvents.AFTER_ENTITIES.register(HeroFx::renderWorld);
		// The effects' layer or the post chain failing part-way (logged there): every cinematic ended and everything put back, as here.
		com.example.defyingtheheavens.client.fx.Fx.onFailure(e -> {
			DefyingTheHeavens.LOGGER.error("[DTH-CINEMATIC] the effects failed: every cinematic ended and everything put back");
			boolean mine = own != null;
			clear();
			if (mine) sendSkip();
		});
		// Their textures, layer and post chain made ready on joining (over the first ticks, one a tick) and let go on leaving, so the first
		// cinematic seen never waits on them (one's own, or another player's seen from where one stands).
		ClientTickEvents.END_CLIENT_TICK.register(client -> com.example.defyingtheheavens.client.fx.FxLayer.warmTick());
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			sendPref();
			com.example.defyingtheheavens.client.fx.FxLayer.warmUp();
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
			clear();
			com.example.defyingtheheavens.client.fx.FxLayer.close();
			com.example.defyingtheheavens.client.fx.FxPost.close();
		}));
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
			@Override
			public ResourceLocation getFabricId() {
				return new ResourceLocation(DefyingTheHeavens.MOD_ID, "breakthroughs");
			}

			@Override
			public void onResourceManagerReload(ResourceManager manager) {
				Sequence.reload(manager);
				// The effects' textures given their mipmaps again, the post chain's programs and targets made anew: ahead of need once the
				// reload is done (or on first use, if a cinematic plays before).
				com.example.defyingtheheavens.client.fx.FxTextures.reloaded();
				com.example.defyingtheheavens.client.fx.FxPost.reloaded();
				com.example.defyingtheheavens.client.fx.FxLayer.close();
				com.example.defyingtheheavens.client.fx.FxLayer.warmUp();
			}
		});
	}

	/** The player's setting told to the server, which picks their version (or none) from it. */
	public static void sendPref() {
		var buf = PacketByteBufs.create();
		buf.writeVarInt(CinematicSettings.cinematics.ordinal());
		if (ClientPlayNetworking.canSend(ModPackets.CINEMATIC_PREF)) ClientPlayNetworking.send(ModPackets.CINEMATIC_PREF, buf);
	}

	private static void begin(int entityId, UUID player, Realm realm, Stage stage, TwoPaths.Path path, Cinematics.Version version, long seed,
							  Vec3 at, float facing, long start, int length, int obsession, double shaftTop) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		if (PLAYING.containsKey(player)) end(player); // a second one for the same player: it replaces the first
		boolean local = mc.player != null && mc.player.getUUID().equals(player);
		Sequence seq = Sequence.get(realm.getId(), version == Cinematics.Version.SHORT ? "short" : "full");
		if (seq == null || seq.length != length) {
			DefyingTheHeavens.LOGGER.error("[DTH-CINEMATIC] no playable sequence for {} {} (length {}): handed straight back", realm.getId(), version, length);
			if (local) sendSkip();
			return;
		}
		Playing p = new Playing(entityId, player, realm, stage, path, version, seed, at, facing, start, length, seq, Probe.of(mc.level, at, shaftTop),
				local && version != Cinematics.Version.OBSERVER, mc.level.dimension());
		p.obsession = obsession;
		PLAYING.put(player, p);
		lastBegun = p;
		if (p.own) {
			own = p;
			cameraBefore = mc.options.getCameraType();
			// Where the player's own camera is this moment, whatever they look at or however far behind them it stands: the film starts there.
			net.minecraft.client.Camera camera = mc.gameRenderer.getMainCamera();
			p.from = new CinematicCamera.View(camera.getPosition(), camera.getYRot(), camera.getXRot(), 0, mc.options.fov().get());
			p.returnTo = cameraBefore;
			mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); // the body drawn, no first-person hand
			mc.getSoundManager().stop(null, SoundSource.MUSIC);
			skipHeld = 0;
		}
	}

	/** The cinematic of {@code player} ends here (its length up, the server's word, a skip, a failure). */
	public static void end(UUID player) {
		Playing p = PLAYING.remove(player);
		CinematicSound.stop(player); // its sounds silenced at once, whatever ended it (step B3)
		if (p != null) HeroFx.forget(p);
		if (p != null && p == own) handBack();
	}

	/** The camera, the HUD and the controls back as they were. */
	private static void handBack() {
		own = null;
		skipHeld = 0;
		Minecraft mc = Minecraft.getInstance();
		if (cameraBefore != null) mc.options.setCameraType(cameraBefore);
		cameraBefore = null;
	}

	/** Every cinematic dropped (the world left, a failure): everything back. Every stage flourish too. */
	public static void clear() {
		PLAYING.clear();
		StageFlourish.clear();
		CinematicSound.stopAll();
		if (own != null) handBack();
	}

	private static void tick() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) {
			if (!PLAYING.isEmpty()) clear();
			return;
		}
		if (!PLAYING.isEmpty()) {
			// Its length up, or seen in a world this client has since left (the server tells only those in the player's world it ended).
			for (Playing p : new ArrayList<>(PLAYING.values())) {
				boolean ran = p.elapsed(0) >= p.length;
				if (!ran && p.world == mc.level.dimension()) continue;
				// This client's own player's film run out and handed back: the server is told, so it lets them go only now (step B3: it waited
				// for its own clock alone, and a client behind it was let go before its screen handed back). Not for a watcher's film.
				if (ran && mc.player != null && p.player.equals(mc.player.getUUID()) && ClientPlayNetworking.canSend(ModPackets.CINEMATIC_DONE)) {
					ClientPlayNetworking.send(ModPackets.CINEMATIC_DONE, PacketByteBufs.create());
				}
				end(p.player);
			}
			// Their sounds, on each film's own clock (step B3): every cue for this client's own film, the outside ones for a watcher.
			for (Playing p : PLAYING.values()) CinematicSound.tick(p, p == own);
		}
		Playing mine = mc.player == null ? null : PLAYING.get(mc.player.getUUID());
		if (mine != null) { // held where they sat, facing as they did (their own client, so the server never has to pull them back)
			mc.player.setPos(mine.at);
			mc.player.setDeltaMovement(Vec3.ZERO);
			mc.player.setYRot(mine.facing);
			mc.player.yRotO = mine.facing;
			mc.player.setXRot(0);
			mc.player.xRotO = 0;
			mc.player.yBodyRot = mc.player.yBodyRotO = mine.facing;
			mc.player.yHeadRot = mc.player.yHeadRotO = mine.facing;
		}
		if (own == null) return;
		if (mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		// The music kept silent through the sound engine: the music manager's own stop adds to its wait for the next song at every call.
		mc.getSoundManager().stop(null, SoundSource.MUSIC);
		float t = own.story(own.elapsed(0)); // the shake is the story's (the short version's that of the full film's moment it shows)
		float shake = 0;
		for (Sequence.Shake s : own.seq.shakes) {
			if (t >= s.from() && t < s.to()) shake = Math.max(shake, s.start() + (s.end() - s.start()) * (t - s.from()) / Math.max(1, s.to() - s.from()));
		}
		if (shake > 0) com.example.defyingtheheavens.client.ClientSpellFx.shakeAtLeast(shake * CinematicSettings.shake / 100f);
		// Hold Sneak a second to skip: the ring fills (CinematicHud), and at full the server lets the hold go.
		if (mc.options.keyShift.isDown() && mc.screen == null) {
			if (++skipHeld >= 20) {
				sendSkip();
				end(own.player);
			}
		} else {
			skipHeld = 0;
		}
	}

	/** The keys a held player keeps: Sneak (to skip), chat and commands, the player list, screenshots and full screen. */
	private static boolean kept(Options o, KeyMapping k) {
		return k == o.keyShift || k == o.keyChat || k == o.keyCommand || k == o.keyPlayerList || k == o.keyScreenshot || k == o.keyFullscreen;
	}

	/**
	 * While this client's player is held, at each tick's start (before vanilla reads its keys and the mod reads its own): every other
	 * key's presses thrown away and attack and use let go, so the player strikes, uses, picks, drops, swaps and opens nothing, and the
	 * mod's keys (abilities, spells, meditation) do nothing. The mouse's turning and scrolling: CinematicMouseMixin. The movement keys:
	 * SoulInputMixin. (The server refuses a held player's acts too: Cinematics, ModPackets#unlessHeld.)
	 */
	private static void swallowKeys() {
		if (!holdsLocal()) return;
		Options o = Minecraft.getInstance().options;
		for (KeyMapping k : o.keyMappings) {
			if (kept(o, k)) continue;
			while (k.consumeClick()) {
				// thrown away
			}
		}
		o.keyAttack.setDown(false);
		o.keyUse.setDown(false);
	}

	/** The cinematic's own HUD in place of the game's (GuiMixin), guarded as everything of it is: a failure ends it and puts all back. */
	public static void hud(GuiGraphics g, float partial) {
		safely(() -> CinematicHud.render(g, partial));
	}

	private static void sendSkip() {
		if (ClientPlayNetworking.canSend(ModPackets.CINEMATIC_SKIP)) ClientPlayNetworking.send(ModPackets.CINEMATIC_SKIP, PacketByteBufs.create());
	}

	/** Anything of the cinematics that throws ends them all, puts everything back, and is logged: the player is never left trapped. */
	static void safely(Runnable r) {
		try {
			r.run();
		} catch (RuntimeException e) {
			DefyingTheHeavens.LOGGER.error("[DTH-CINEMATIC] failed: every cinematic ended and everything put back", e);
			boolean mine = own != null;
			clear();
			if (mine) sendSkip();
		}
	}

	// --- For the mixins and the renderers ---

	/** This client's own cinematic's camera at this moment, or null when it has none (or it just failed and was ended). */
	public static CinematicCamera.View view(float partial) {
		if (own == null) return null;
		CinematicCamera.View[] out = {null};
		safely(() -> out[0] = CinematicCamera.view(own, own.shown(partial)));
		return own == null ? null : out[0];
	}

	/** This client's own cinematic, while it takes the camera, or null. */
	public static Playing own() {
		return own;
	}

	/** The last cinematic begun on this client, ended or not, or null. */
	public static Playing lastBegun() {
		return lastBegun;
	}

	/** All the cinematics this client knows of (drawn in the world, GreyBox). */
	public static Collection<Playing> playing() {
		return PLAYING.values();
	}

	/** Whether {@code player} sits held in a cinematic (drawn in the lotus pose: LotusPose). */
	public static boolean seated(UUID player) {
		return PLAYING.containsKey(player);
	}

	/** Whether this client's own player is held (the movement keys do nothing: SoulInputMixin). */
	public static boolean holdsLocal() {
		Minecraft mc = Minecraft.getInstance();
		return mc.player != null && PLAYING.containsKey(mc.player.getUUID());
	}

	/** How far the skip ring has filled, 0..1. */
	public static float skipProgress() {
		return Math.min(1, skipHeld / 20f);
	}

	private CinematicClient() {}
}
