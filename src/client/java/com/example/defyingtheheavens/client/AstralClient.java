package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.AstralPlanets;
import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.ModDimensions;
import com.example.defyingtheheavens.PlanetDay;
import com.example.defyingtheheavens.client.compat.ShaderPacks;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * The Astral Realm on the client: space's sky (AstralSky) and its near-black, all but fogless void; the planets' lands with their
 * own skies (the planet's star rising and setting by the hour where one stands, as the planet turns: PlanetDay; its sister planets and
 * moons where they truly hang, the stars by night, all day where there is no air), their own clouds only where there is air. The hour on
 * a planet's land is the eye's (PlanetDay#eye, kept each tick and frame): its light, sky and fog by the planet's own hour there.
 */
public final class AstralClient {
	/** Space and an airless world: next to no fog (there is no air to hold it). */
	private static final float[] CLEAR = {0.97f, 1.0f};
	/** The degrees above the horizon over which a planet's sky runs from its horizon's colour to its zenith's (SkyDome#drawGradient). */
	private static final float GRADIENT_BAND = 38.0f;

	public static void register() {
		DimensionRenderingRegistry.registerDimensionEffects(ModDimensions.ASTRAL_VOID_EFFECTS, new VoidEffects());
		DimensionRenderingRegistry.registerSkyRenderer(ModDimensions.ASTRAL_VOID, new AstralSky());
		DimensionRenderingRegistry.registerCloudRenderer(ModDimensions.ASTRAL_VOID, context -> {});
		DimensionRenderingRegistry.registerDimensionEffects(ModDimensions.ASTRAL_SURFACES_EFFECTS, new SurfaceEffects());
		DimensionRenderingRegistry.registerSkyRenderer(ModDimensions.ASTRAL_SURFACES, AstralClient::surfaceSky);
		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(com.example.defyingtheheavens.ModEntities.VOID_VESTIGE, VestigeRenderer::new);
		// The Seat's screen (Part G, G2b): opened by its keeper at their Seat, brought up to date as acts come back; closed once theirs no more.
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(com.example.defyingtheheavens.RealmSeat.SEAT_PAGE,
				(client, handler, buf, sender) -> {
					boolean keeps = buf.readBoolean(), open = buf.readBoolean();
					int tab = buf.readByte();
					SeatScreen.Page page = keeps ? SeatScreen.read(buf) : null;
					client.execute(() -> {
						if (page == null) {
							if (client.screen instanceof SeatScreen) client.setScreen(null);
						} else if (client.screen instanceof SeatScreen screen) {
							screen.update(page);
							if (tab >= 0) screen.turnTo(tab);
						} else if (open) {
							SeatScreen screen = new SeatScreen(page);
							client.setScreen(screen);
							if (tab >= 0) screen.turnTo(tab);
							if (KeeperSkyClient.stepNext) { // (a keeper's Step asked for before its page came: G2d)
								KeeperSkyClient.stepNext = false;
								screen.stepMode();
							}
						}
					});
				});
		// A Master's Hall's true-name stele (Part G, G2a): the realm's true name cut in gold, once known.
		net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(com.example.defyingtheheavens.ModBlockEntities.TRUE_NAME_STELE, TrueNameSteleRenderer::new);
		KeeperSkyClient.register(); // a keeper's powers (Part G, G2d): the land's weather and lightless sky, the step map, the broadcast's flash
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(PlanetTextures::clear));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(CorpseDraw::clear)); // the corpses' painted lands (Part F)
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> PlanetDay.noEye());
		// The nights slept away on a server's planets are that server's (PlanetSleep): none carried to the next (its own sent on joining; one's
		// own world's set as its server starts). Not in one's own world: there the map is its server's too, which ticks on after the client
		// leaves until it halts (DNF round 1's technical review: every slept-on planet's hour set back for that tick); it clears it as it stops.
		// Asked by isLocalServer, true until that server has shut down (round 2's: hasSingleplayerServer's field may already be cleared by the
		// client thread when the connection's own thread tells of the leaving).
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			if (!client.isLocalServer()) PlanetDay.forgetSleptAhead();
		});
		// The hour on a planet's land is where the eye is (PlanetDay#eye): kept each tick and before each frame is drawn.
		ClientTickEvents.START_CLIENT_TICK.register(AstralClient::keepEye);
		WorldRenderEvents.START.register(context -> keepEye(Minecraft.getInstance()));
		StarDraw.register(); // a star's face shader (the Astral brief's Part A)
		PlanetDraw.register(); // a planet's face shader: lit by the hour of each place as it turns (PlanetDay)
		net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register(StarDraw::heat);
		StarSight.register(); // Star Sight and courses (Part B)
		CorpseSky.register(); // the sky inside a corpse realm (Part F)
		CorpseGate.register(); // a corpse realm's gate's light while it's open
	}

	/** Fog start/end as fractions of the render distance for an Astral Realm dimension, or null for vanilla's. */
	public static float[] fogFor(ResourceKey<Level> dimension) {
		if (ModDimensions.isSpace(dimension)) return CLEAR;
		if (ModDimensions.isPlanetSurface(dimension)) {
			AstralPlanets.Planet here = here();
			return here == null || airless(here) ? CLEAR : null;
		}
		return null;
	}

	/** Where the eye stands, for the hour on a planet's land (the camera's, else the player's; none out of a world). */
	private static void keepEye(Minecraft mc) {
		if (mc.level == null) {
			PlanetDay.noEye();
			return;
		}
		if (mc.gameRenderer != null && mc.gameRenderer.getMainCamera() != null && mc.gameRenderer.getMainCamera().isInitialized()) {
			Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
			PlanetDay.eye(eye.x, eye.z);
		} else if (mc.player != null) {
			PlanetDay.eye(mc.player.getX(), mc.player.getZ());
		}
	}

	/** The planet whose land the eye is over, or null. */
	@Nullable
	static AstralPlanets.Planet here() {
		AstralPlanets planets = AstralPlanets.get();
		Minecraft mc = Minecraft.getInstance();
		if (planets == null || mc.gameRenderer == null || mc.gameRenderer.getMainCamera() == null) return null;
		Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
		return planets.planetAt(eye.x, eye.z);
	}

	static boolean airless(AstralPlanets.Planet planet) {
		return PlanetLooks.of(planet).atmosphereStrength() <= 0;
	}

	/** Whether the eye is over an airless world's land (its sky is space's: under a shader pack all of it laid over the pack's, SkyLayer). */
	static boolean airlessHere() {
		AstralPlanets.Planet here = here();
		return here != null && airless(here);
	}

	/** A planet's sky: its air's gradient (black where it has none), then the Astral Realm turned to the planet's day. */
	private static void surfaceSky(WorldRenderContext context) {
		ClientLevel level = context.world();
		if (level == null || context.camera() == null) return;
		AstralPlanets planets = AstralPlanets.get();
		AstralPlanets.Planet here = here();
		try {
			PlanetTextures.frame();
			if (planets == null || here == null) return;
			float partialTick = context.tickDelta();
			Vec3 eye = context.camera().getPosition();
			PoseStack poseStack = context.matrixStack();
			boolean airless = airless(here);
			float timeOfDay = level.getTimeOfDay(partialTick);
			float day = Mth.clamp(Mth.cos(timeOfDay * Mth.TWO_PI) * 2.0f + 0.5f, 0.0f, 1.0f);
			RenderSystem.depthMask(false);
			RenderSystem.disableDepthTest();
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			float[][] gradient = null;
			if (!airless) {
				Vec3 skyColour = level.getSkyColor(eye, partialTick);
				int air = PlanetLooks.of(here).atmosphere();
				float[] sky = {(float) skyColour.x, (float) skyColour.y, (float) skyColour.z};
				float[] horizon = SkyDome.lerp(sky, new float[] {PlanetLooks.r(air) * day, PlanetLooks.g(air) * day, PlanetLooks.b(air) * day}, 0.35f);
				gradient = new float[][] {sky, horizon, {sky[0] * 0.8f, sky[1] * 0.8f, sky[2] * 0.85f}};
				SkyDome.drawGradient(poseStack.last().pose(), gradient[0], gradient[1], gradient[2], GRADIENT_BAND);
				sunrise(poseStack, level, timeOfDay, partialTick);
			}

			// Under a shader pack its own passes draw the sky and its sun, keep the mod's stars and nebulae well, and turned the mod's sun and
			// planets in it to dark discs: here its stars but its sun (the pack's is the sun) and the planets' bodies, their light added over
			// its finished frame instead (SkyLayer: surfaceBodies). An airless world's sky is space's, all of it laid over the pack's (SkyLayer:
			// the pack's sun was hidden behind the mod's black, and the mod's not drawn). Where the layer can't draw, all of it here, as before.
			boolean pack = ShaderPacks.inUse() && !SkyLayer.drawing();
			if (!pack || (airless ? !SkyLayer.ready() : !SkyLayer.canAddBodies())) {
				bodies(context, level, planets, here, eye, timeOfDay, partialTick, airless, AstralSky.Bodies.ALL, gradient);
			} else if (!airless) {
				bodies(context, level, planets, here, eye, timeOfDay, partialTick, false, AstralSky.Bodies.STARS, null);
			}
		} catch (Exception e) {
			DefyingTheHeavens.LOGGER.error("Planet sky rendering failed", e);
		} finally {
			AstralSky.restore();
		}
	}

	/**
	 * Under a shader pack, on a planet's land: the planets and moons, into the layer added to the pack's finished sky where it's open
	 * (SkyLayer#onWorldEnd); the backdrop and the stars are in the pack's own sky pass (surfaceSky), and none of the mod's sun (the pack's
	 * is the sun).
	 */
	static void surfaceBodies(WorldRenderContext context) {
		ClientLevel level = context.world();
		if (level == null || context.camera() == null) return;
		AstralPlanets planets = AstralPlanets.get();
		AstralPlanets.Planet here = here();
		if (planets == null || here == null) return;
		try {
			float partialTick = context.tickDelta();
			RenderSystem.depthMask(false);
			RenderSystem.disableDepthTest();
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			bodies(context, level, planets, here, context.camera().getPosition(), level.getTimeOfDay(partialTick), partialTick, airless(here),
					AstralSky.Bodies.PLANETS, null);
		} catch (Exception e) {
			DefyingTheHeavens.LOGGER.error("Planet sky's bodies failed", e);
		} finally {
			AstralSky.restore();
		}
	}

	/**
	 * The sky as from where one stands on the turning planet (PlanetDay#sky): its star where the hour here puts it (the hour the light and the
	 * land's day go by: Level#getTimeOfDay, the eye's own on a planet), overhead at noon on the equator and lower toward the poles,
	 * everything else in the Astral Realm turned with it. {@code which}: all of it, or under a shader pack the backdrop and the stars but the
	 * planet's own (its own sky pass) or the planets alone (the layer over it): AstralSky.Bodies. {@code gradient}: the air's gradient as drawn
	 * (zenith, horizon, nadir; null where there's none), the colour of the air before each planet (PlanetDraw.Airlight).
	 */
	private static void bodies(WorldRenderContext context, ClientLevel level, AstralPlanets planets, AstralPlanets.Planet here, Vec3 eye, float timeOfDay,
			float partialTick, boolean airless, AstralSky.Bodies which, float[][] gradient) {
		PoseStack poseStack = context.matrixStack();
		poseStack.pushPose();
		Vec3[] axes = PlanetDay.sky(planets, here, eye.z - here.landZ(), timeOfDay * Mth.TWO_PI);
		poseStack.last().pose().mul(worldAxes(axes[1], axes[0], axes[2]));
		Matrix4f celestial = poseStack.last().pose();
		float rain = 1 - level.getRainLevel(partialTick);
		float night = airless ? 1 : level.getStarBrightness(partialTick) * 2 * rain;
		// The land lies on its sphere mirrored (east, up and north over it are left-handed in space: PlanetDay#sky), so the sky as from where
		// one stands is space's in a mirror, and a mirror turns every globe in it inside out: drawn as wound, one saw each star's and
		// planet's far side from within (a star a dim, mottled disc in a bright rim, a planet in front of it lit). While the mirrored sky is
		// drawn its faces are wound the other way (from whatever winding was set), so each shows the side toward the eye.
		boolean mirrored = axes[1].cross(axes[0]).dot(axes[2]) > 0;
		int winding = GL11.glGetInteger(GL11.GL_FRONT_FACE);
		if (mirrored) GL11.glFrontFace(winding == GL11.GL_CW ? GL11.GL_CCW : GL11.GL_CW);
		try {
			float shown = Math.min(1, night);
			// In a shader pack's own sky pass its twilight is its own: the mod's backdrop and far stars come in there with the full night alone
			// (the stars at their brightest: its sun some 6 degrees under, the weather clear), whole; and then, in the layer over the pack's
			// frame, the planets' discs hide them behind the planets ({@code cover}). The pack lays a sky texture by the texture's own alpha,
			// not the share it's drawn at (Complementary's gbuffers_skytextured), so the backdrop at any share was a black sky over its
			// sunrise (DNF round 2's visual review; round 3: still at a share of 0.01 at the dawn's hour).
			boolean fullNight = shown >= 0.95f;
			float dark = which == AstralSky.Bodies.STARS ? (fullNight ? 1 : 0) : shown;
			if (which != AstralSky.Bodies.PLANETS) AstralSky.backdrop(celestial, planets.seed(), level.getGameTime() + partialTick, dark, false);
			// The air before a planet, from a land with air (not under a pack, whose sky is its own): the gradient as drawn, dimmed as the
			// backdrop's nebula, laid toward black at the night's share, dims it (PlanetDraw.Airlight).
			PlanetDraw.Airlight air = gradient == null || which != AstralSky.Bodies.ALL ? null
					: new PlanetDraw.Airlight(gradient[0], gradient[1], gradient[2], GRADIENT_BAND, axes[0], 1 - shown * PlanetTextures.nebulaFade());
			// Seen from just above its ground, toward the sky: from the point on the sphere over the land one stands on.
			Vec3 over = here.pos().add(axes[0].scale(here.radius() * 1.02));
			AstralSky.universe(celestial, planets, over, AstralSky.pixelsPerRadian(), Math.min(1, 0.35f + night), dark, here.system(), here,
					0.22, level.getGameTime() + partialTick, which, dark, air, which == AstralSky.Bodies.PLANETS && fullNight);
		} finally {
			if (mirrored) GL11.glFrontFace(winding);
			poseStack.popPose();
		}
	}

	/**
	 * A sunrise's or a sunset's glow low over the east or the west, as the Overworld's sky has it (LevelRenderer#renderSky's fan, by the hour
	 * where one stands): the star rises due east and sets due west at every latitude, its axis square to it.
	 */
	private static void sunrise(PoseStack poseStack, ClientLevel level, float timeOfDay, float partialTick) {
		float[] glow = level.effects().getSunriseColor(timeOfDay, partialTick);
		if (glow == null) return;
		RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionColorShader);
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		poseStack.pushPose();
		poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90.0f));
		poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(Mth.sin(timeOfDay * Mth.TWO_PI) < 0.0f ? 180.0f : 0.0f));
		poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(90.0f));
		Matrix4f pose = poseStack.last().pose();
		com.mojang.blaze3d.vertex.BufferBuilder buffer = com.mojang.blaze3d.vertex.Tesselator.getInstance().getBuilder();
		buffer.begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.TRIANGLE_FAN, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
		buffer.vertex(pose, 0.0f, 100.0f, 0.0f).color(glow[0], glow[1], glow[2], glow[3]).endVertex();
		for (int n = 0; n <= 16; n++) {
			float a = n * Mth.TWO_PI / 16.0f, s = Mth.sin(a), c = Mth.cos(a);
			buffer.vertex(pose, s * 120.0f, c * 120.0f, -c * 40.0f * glow[3]).color(glow[0], glow[1], glow[2], 0.0f).endVertex();
		}
		com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(buffer.end());
		poseStack.popPose();
	}

	/**
	 * Turns space's axes into the world's where one stands: the way {@code east} to +x, {@code up} to +y, {@code north} to -z (the world's
	 * z runs south). Over a planet's land a mirror, not a turn ({@link #bodies} winds its faces the other way while it holds).
	 */
	private static Matrix4f worldAxes(Vec3 east, Vec3 up, Vec3 north) {
		// The matrix whose rows are east, up and south in space. JOML takes it column by column.
		return new Matrix4f(
				(float) east.x, (float) up.x, (float) -north.x, 0,
				(float) east.y, (float) up.y, (float) -north.y, 0,
				(float) east.z, (float) up.z, (float) -north.z, 0,
				0, 0, 0, 1);
	}

	/** Space: no ground, no clouds, near-black fog. */
	private static final class VoidEffects extends DimensionSpecialEffects {
		VoidEffects() {
			super(Float.NaN, false, SkyType.NONE, false, false);
		}

		@Override
		public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
			return new Vec3(0.004, 0.004, 0.012);
		}

		@Override
		public boolean isFoggyAt(int x, int y) {
			return false;
		}
	}

	/** A planet's land: the Overworld's ways, but clouds and sunrises only where there is air. */
	private static final class SurfaceEffects extends DimensionSpecialEffects {
		SurfaceEffects() {
			super(192.0f, true, SkyType.NORMAL, false, false);
		}

		@Override
		public float getCloudHeight() {
			AstralPlanets.Planet here = here();
			return here == null || airless(here) || PlanetLooks.of(here).cloudCover() < 0.12 ? Float.NaN : 192.0f;
		}

		@Override
		public float[] getSunriseColor(float timeOfDay, float partialTicks) {
			AstralPlanets.Planet here = here();
			return here == null || airless(here) ? null : super.getSunriseColor(timeOfDay, partialTicks);
		}

		@Override
		public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
			AstralPlanets.Planet here = here();
			if (here == null || airless(here)) return new Vec3(0.004, 0.004, 0.01);
			return fogColor.multiply(brightness * 0.94 + 0.06, brightness * 0.94 + 0.06, brightness * 0.91 + 0.09);
		}

		@Override
		public boolean isFoggyAt(int x, int y) {
			return false;
		}
	}

	private AstralClient() {}
}
