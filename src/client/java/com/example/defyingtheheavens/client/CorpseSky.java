package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.AstralPlanets;
import com.example.defyingtheheavens.CorpseLand;
import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.ModDimensions;
import com.example.defyingtheheavens.client.compat.ShaderPacks;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * The sky inside a Decaying Corpse Realm (the Astral brief's Part F, §7.6), under its shield's lid:
 * <ul>
 *   <li>its air's gradient by day, the land's biome's sky a little greyed and dimmed through the shield;</li>
 *   <li>the real universe through the shield, a little dimmed, turned as the corpse lies now (AstralPlanets#corpseFace: its land's east the
 *   body's length, its up the body's face), its own star its sun (far out in its system: smaller and paler than a planet's), the corpse it
 *   stands on left out (AstralSky#skipCorpse);</li>
 *   <li>by night, slow cold veils of corpse-light drifting under the lid, the thicker the more restless the realm;</li>
 *   <li>the body itself under its land, its flank curving away beneath past the edge (CorpseFlank: the view from the edge);</li>
 *   <li>adrift (no sun): night always (PlanetDay#dayTimeAt keeps its hour at midnight).</li>
 * </ul>
 * Under a shader pack only the backdrop and the stars, in the pack's own pass (no veils, no flank: the pack's sky is its own).
 */
final class CorpseSky {
	/** The degrees above the horizon over which the air runs from its horizon's colour to its zenith's (as the planets': SkyDome#drawGradient). */
	private static final float GRADIENT_BAND = 38.0f;
	/** How much of the universe's light comes through the shield. */
	private static final float THROUGH = 0.8f;

	static void register() {
		DimensionRenderingRegistry.registerDimensionEffects(ModDimensions.CORPSE_REALMS_EFFECTS, new Effects());
		DimensionRenderingRegistry.registerSkyRenderer(ModDimensions.CORPSE_REALMS, CorpseSky::sky);
	}

	/** The fog's start and end over the rot barrens at their thickest (shares of the render distance): its low cold mist. */
	private static final float[] BARRENS_MIST = {0.08f, 0.62f};

	/**
	 * The fog where the eye is (UpperRealmClient#fogFor; null: vanilla's): over the rot barrens their low cold mist, closing in over the
	 * barrens' edge (CorpseLand#rot: their own biome's pale fog colour). Round 1's review: the barrens showed no mist.
	 */
	static float[] fog() {
		AstralPlanets.Corpse here = here();
		Minecraft mc = Minecraft.getInstance();
		if (here == null || here.adrift() || mc.gameRenderer == null) return null;
		Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
		double rot = CorpseLand.rot(here, Mth.floor(eye.x), Mth.floor(eye.z));
		float t = (float) Mth.clamp((rot - (CorpseLand.ROT_FROM - 0.04)) / 0.1, 0, 1);
		if (t <= 0) return null;
		// From vanilla's (its fog from nine tenths of the way) to the mist's.
		return new float[] {Mth.lerp(t, 0.9f, BARRENS_MIST[0]), Mth.lerp(t, 1.0f, BARRENS_MIST[1])};
	}

	/** The corpse realm whose land the eye is over, or null. */
	static AstralPlanets.Corpse here() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.gameRenderer == null || mc.gameRenderer.getMainCamera() == null) return null;
		Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
		return CorpseLand.at(eye.x, eye.z);
	}

	private static void sky(WorldRenderContext context) {
		ClientLevel level = context.world();
		if (level == null || context.camera() == null) return;
		AstralPlanets planets = AstralPlanets.get();
		AstralPlanets.Corpse here = here();
		try {
			PlanetTextures.frame();
			if (planets == null || here == null) return;
			float partial = context.tickDelta();
			Vec3 eye = context.camera().getPosition();
			PoseStack poseStack = context.matrixStack();
			float timeOfDay = level.getTimeOfDay(partial); // midnight always adrift (PlanetDay)
			float day = here.adrift() ? 0 : Mth.clamp(Mth.cos(timeOfDay * Mth.TWO_PI) * 2.0f + 0.5f, 0.0f, 1.0f);
			boolean pack = ShaderPacks.inUse() && !SkyLayer.drawing();
			RenderSystem.depthMask(false);
			RenderSystem.disableDepthTest();
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			if (!pack && day > 0) {
				// The air under the lid: the biome's sky, a little greyed and dimmed through the shield.
				Vec3 c = level.getSkyColor(eye, partial);
				float grey = (float) (c.x + c.y + c.z) / 3;
				float[] sky = {Mth.lerp(0.25f, (float) c.x, grey) * 0.9f, Mth.lerp(0.25f, (float) c.y, grey) * 0.9f, Mth.lerp(0.25f, (float) c.z, grey) * 0.92f};
				float[] horizon = SkyDome.lerp(sky, new float[] {0.74f * day, 0.78f * day, 0.78f * day}, 0.35f);
				// Groaning and risen, the corpse-light soured over the day's sky too (#sour; round 3's visual review: at 75 and 100 the day sky
				// was the clear blue of 0).
				float sour = sour(here);
				if (sour > 0) {
					sky = SkyDome.lerp(sky, scale(SOUR, day), sour);
					horizon = SkyDome.lerp(horizon, scale(SOUR, day * 1.1f), sour);
				}
				// Risen, the day itself darkened under the corpse-light (round 6's visual review: 100 looked as 75 by day and by night).
				if (StarSight.unrest(here) >= 100) {
					sky = scale(sky, RISEN_DAY);
					horizon = scale(horizon, RISEN_DAY);
				}
				// The shield's air is thin: overhead a deeper blue; under the horizon, the ways the land has ended within sight, the body's own
				// shadow, dark by 35 degrees down (#shadowUnder; round 6's visual review: from the hand's edge by day a plain blue sky over a
				// plain, no drop to be felt).
				float[] zenith = {sky[0] * 0.82f, sky[1] * 0.87f, sky[2] * 0.97f};
				SkyDome.drawGradient(poseStack.last().pose(), zenith, horizon, new float[] {sky[0] * 0.8f, sky[1] * 0.8f, sky[2] * 0.85f}, GRADIENT_BAND);
				shadowUnder(poseStack.last().pose(), openWays(here, eye), 1);
				// Its lid by day: a faint sheen high overhead, light caught on the shield's glass.
				lid(poseStack.last().pose(), here, level.getGameTime() + partial, day);
			}

			// The universe through the shield, turned as the corpse lies now: its length the land's east, its face the land's up.
			double worldDay = level.getLevelData().getDayTime() + (level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DAYLIGHT) ? partial : 0);
			Vec3 face = AstralPlanets.corpseFace(here, worldDay), east = here.axis(), south = east.cross(face);
			poseStack.pushPose();
			poseStack.last().pose().mul(new Matrix4f(
					(float) east.x, (float) face.x, (float) south.x, 0,
					(float) east.y, (float) face.y, (float) south.y, 0,
					(float) east.z, (float) face.z, (float) south.z, 0,
					0, 0, 0, 1));
			Matrix4f celestial = poseStack.last().pose();
			float rain = 1 - level.getRainLevel(partial);
			float night = here.adrift() ? 1 : level.getStarBrightness(partial) * 2 * rain;
			float shown = Math.min(1, night);
			// In a shader pack's own sky pass, as on the planets' lands (AstralClient#bodies): the backdrop and the stars with the full night
			// alone, whole (the pack lays a sky texture by its own alpha, not the share it's drawn at). Round 1's review: under the pack the
			// night sky inside was all but empty.
			float through = pack ? (shown >= 0.95f ? 1 : 0) : shown * THROUGH;
			// Its keeper's lightless night (KeeperPowers, Part G's G2d): no universe through the shield, no star, no sun, till dawn.
			boolean dark = KeeperSkyClient.lightless();
			if (dark) through = 0;
			try {
				if (through > 0) AstralSky.backdrop(celestial, planets.seed(), level.getGameTime() + partial, through, false);
				// By day, the universe in the body's shadow under the horizon, the ways the land has ended within sight (AstralSky#dayFill,
				// #dayOpen): looking out past the edge, space beneath; inland, the land's own haze as ever.
				float[] ways = openWays(here, eye);
				if (!pack && shown < 0.99f && anyOpen(ways)) underStars(celestial, planets.seed(), face, east, south, ways, level.getGameTime() + partial, 1 - shown);
				Vec3 over = here.pos().add(face.scale(here.length() * 0.15));
				AstralSky.skipCorpse = here.index();
				AstralSky.ownStarOverride = here.adrift() ? -1 : here.system();
				AstralSky.lostInGlare = true;
				if (!dark) AstralSky.universe(celestial, planets, over, AstralSky.pixelsPerRadian(), pack ? Math.min(1, 0.35f + night) : Math.min(1, 0.35f + night) * THROUGH,
						through, here.system(), null, 0.22, level.getGameTime() + partial, pack ? AstralSky.Bodies.STARS : AstralSky.Bodies.ALL,
						pack ? through : shown, null, false);
			} finally {
				AstralSky.skipCorpse = -1;
				AstralSky.ownStarOverride = -1;
				AstralSky.lostInGlare = false;
				poseStack.popPose();
			}
			if (pack) return;
			// Its wall at the horizon, edge on (over the sky, under the flank and the land).
			wall(poseStack.last().pose(), here, level.getGameTime() + partial, day);

			// Its flank beneath, past the land's edge, lit by its star as it lies in the land's own axes now.
			AstralPlanets.Star star = planets.star(here.system());
			Vec3 sun = null;
			if (star != null) {
				Vec3 s = star.pos().subtract(here.pos()).normalize();
				sun = new Vec3(s.dot(east), s.dot(face), s.dot(south));
			}
			// The land sits on the bone, its cliffs' foot on it, the flank curving away from under the edge (CorpseFlank: smooth at the land's
			// own size; the space model's few great facets that size showed as a floor of bone in Part F's first land takes).
			CorpseFlank.draw(poseStack.last().pose(), here, eye, com.example.defyingtheheavens.PlanetTerrain.MIN_Y, sun, day);
			// By night, the corpse-light's veils under the lid; groaning, faint by day too, and risen whole by day (round 2's visual review: at
			// 75 the day sky didn't change; round 6's: 100 looked as 75).
			// None in a lightless night (Checkpoint G's first visual review: their glow kept it as light as an ordinary night).
			float veiled = KeeperSkyClient.lightless() ? 0 : Math.max(night, veilsByDay(here));
			if (veiled > 0.05f) veils(poseStack.last().pose(), here, level.getGameTime() + partial, Math.min(1, veiled));
		} catch (Exception e) {
			DefyingTheHeavens.LOGGER.error("Corpse realm sky rendering failed", e);
		} finally {
			AstralSky.restore();
		}
	}

	/**
	 * Under a shader pack, into the sky layer laid over the pack's finished frame where its sky is open (SkyLayer, adding): the flank under
	 * the land's edge, opaque (its alpha 1, so it hides the pack's sky there), and the corpse-light's veils by night, their light alone
	 * added. Round 2's visual review: under the pack no flank was drawn, nor the veils.
	 */
	static void packBodies(WorldRenderContext context) {
		ClientLevel level = context.world();
		AstralPlanets planets = AstralPlanets.get();
		AstralPlanets.Corpse here = here();
		if (level == null || planets == null || here == null || context.camera() == null) return;
		float partial = context.tickDelta();
		Vec3 eye = context.camera().getPosition();
		float timeOfDay = level.getTimeOfDay(partial);
		float day = here.adrift() ? 0 : Mth.clamp(Mth.cos(timeOfDay * Mth.TWO_PI) * 2.0f + 0.5f, 0.0f, 1.0f);
		double worldDay = level.getLevelData().getDayTime() + (level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DAYLIGHT) ? partial : 0);
		Vec3 face = AstralPlanets.corpseFace(here, worldDay), east = here.axis(), south = east.cross(face);
		AstralPlanets.Star star = planets.star(here.system());
		Vec3 sun = null;
		if (star != null) {
			Vec3 s = star.pos().subtract(here.pos()).normalize();
			sun = new Vec3(s.dot(east), s.dot(face), s.dot(south));
		}
		Matrix4f pose = context.matrixStack().last().pose();
		float night = here.adrift() ? 1 : level.getStarBrightness(partial) * 2 * (1 - level.getRainLevel(partial));
		try {
			// The layer's depth state its own (round 7's technical review, N52: the day's block took it as it found it).
			RenderSystem.disableDepthTest();
			RenderSystem.depthMask(false);
			// By day, as #sky's, first: the body's shadow under the horizon the ways the land has ended, covering the pack's sky by its share
			// and by the day's (round 7's technical review, S20: laid after the night's stars at its whole strength till the night was 0.99,
			// then gone in a frame: the stars under the horizon there faded through dusk and came back at once).
			float shown = Math.min(1, night);
			float[] ways = here.adrift() || shown >= 0.99f ? null : openWays(here, eye);
			if (ways != null && anyOpen(ways)) {
				RenderSystem.colorMask(true, true, true, true);
				shadowUnder(pose, ways, 1 - shown);
			}
			// Then (the flank over it below the edge), by the full night as the pack's own pass draws them: the universe's light low in the
			// sky and under the horizon that the pack's pass leaves out (AstralSky#horizonFill; round 3's visual review: the night's edge,
			// looking out, had no stars at all under the pack).
			RenderSystem.colorMask(true, true, true, false);
			if (shown >= 0.95f && !KeeperSkyClient.lightless()) horizon(context, planets, here, face, east, south, night);
			// And by day the universe's light in the shadow (added, no cover). Round 7's takes: under the pack the edge by day was a plain
			// under a pale sky.
			if (ways != null && anyOpen(ways)) {
				PoseStack poseStack = context.matrixStack();
				poseStack.pushPose();
				poseStack.last().pose().mul(new Matrix4f(
						(float) east.x, (float) face.x, (float) south.x, 0,
						(float) east.y, (float) face.y, (float) south.y, 0,
						(float) east.z, (float) face.z, (float) south.z, 0,
						0, 0, 0, 1));
				try {
					underStars(poseStack.last().pose(), planets.seed(), face, east, south, ways, level.getGameTime() + partial, 1 - shown);
				} finally {
					poseStack.popPose();
				}
			}
			RenderSystem.colorMask(true, true, true, true);
			CorpseFlank.draw(pose, here, eye, com.example.defyingtheheavens.PlanetTerrain.MIN_Y, sun, day);
			RenderSystem.colorMask(true, true, true, false);
			// None in a lightless night (Checkpoint G's first visual review: their glow kept it as light as an ordinary night).
			float veiled = KeeperSkyClient.lightless() ? 0 : Math.max(night, veilsByDay(here));
			if (veiled > 0.05f) veils(pose, here, level.getGameTime() + partial, Math.min(1, veiled));
		} finally {
			RenderSystem.colorMask(true, true, true, false);
		}
	}

	/** The backdrop and the stars, as the pack's own pass draws them (#sky), but only the share of their light it leaves out low down. */
	private static void horizon(WorldRenderContext context, AstralPlanets planets, AstralPlanets.Corpse here, Vec3 face, Vec3 east, Vec3 south, float night) {
		ClientLevel level = context.world();
		float partial = context.tickDelta();
		PoseStack poseStack = context.matrixStack();
		poseStack.pushPose();
		poseStack.last().pose().mul(new Matrix4f(
				(float) east.x, (float) face.x, (float) south.x, 0,
				(float) east.y, (float) face.y, (float) south.y, 0,
				(float) east.z, (float) face.z, (float) south.z, 0,
				0, 0, 0, 1));
		Matrix4f celestial = poseStack.last().pose();
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		try {
			// The world's up in the universe's frame: the land's up is the corpse's face (the turn above takes a direction d of the universe to
			// (east . d, face . d, south . d); round 4's first takes, with its rows' heights taken instead, filled the wrong third of the sky).
			AstralSky.horizonFill = face;
			AstralSky.backdrop(celestial, planets.seed(), level.getGameTime() + partial, 1, false);
			AstralSky.skipCorpse = here.index();
			AstralSky.ownStarOverride = here.adrift() ? -1 : here.system();
			AstralSky.universe(celestial, planets, here.pos().add(face.scale(here.length() * 0.15)), AstralSky.pixelsPerRadian(), Math.min(1, 0.35f + night),
					1, here.system(), null, 0.22, level.getGameTime() + partial, AstralSky.Bodies.STARS, 1, null, false);
		} finally {
			AstralSky.horizonFill = null;
			AstralSky.skipCorpse = -1;
			AstralSky.ownStarOverride = -1;
			poseStack.popPose();
		}
	}

	/**
	 * Slow cold veils of corpse-light under the lid: long soft bands high over the land, drifting, their light added (the more restless the
	 * realm, the thicker: StarSight#unrest, the starting unrest till the realm's own is told).
	 */
	private static void veils(Matrix4f pose, AstralPlanets.Corpse here, float time, float night) {
		// Faint at rest (the first takes: 0.05 to 0.17 didn't show), thickening with the unrest, the more from groaning on (CorpseUnrest: 75).
		float u = Mth.clamp(StarSight.unrest(here) / 100f, 0, 1);
		// Risen (100), many more of them, far thicker, a third of them streaked with the void's violet, the risen one's own (round 1's review
		// and round 6's: 100 looked as 75).
		boolean risen = u >= 0.995f;
		float thick = risen ? 0.72f : 0.10f + 0.22f * u + (u >= 0.75f ? 0.14f : 0);
		int count = risen ? 15 : u >= 0.75f ? 8 : 6;
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		java.util.Random r = new java.util.Random(here.seed());
		for (int v = 0; v < count; v++) {
			double elevation = Math.toRadians(32 + r.nextDouble() * 44), height = Math.toRadians(4 + r.nextDouble() * 5);
			double start = r.nextDouble() * Math.PI * 2 + time * (0.0004 + r.nextDouble() * 0.0006), span = Math.toRadians(70 + r.nextDouble() * 70);
			float peak = thick * night * (0.6f + 0.4f * r.nextFloat());
			float[] colour = risen && v % 3 == 2 ? VOID_VIOLET : new float[] {0.32f, 0.86f, 0.78f};
			int steps = 24;
			for (int k = 0; k < steps; k++) {
				double a0 = start + span * k / steps, a1 = start + span * (k + 1) / steps;
				float f0 = (float) Math.sin(Math.PI * k / steps), f1 = (float) Math.sin(Math.PI * (k + 1) / steps);
				float s0 = 0.75f + 0.25f * Mth.sin(time * 0.01f + k * 0.7f + v), s1 = 0.75f + 0.25f * Mth.sin(time * 0.01f + (k + 1) * 0.7f + v);
				// Two quads: the band's lower half fading in to its middle, and its upper half fading out.
				for (int half = 0; half < 2; half++) {
					double e0 = elevation + (half - 1) * height, e1 = elevation + half * height;
					float alphaLow = half == 0 ? 0 : 1, alphaHigh = half == 0 ? 1 : 0;
					point(buffer, pose, a0, e0, peak * f0 * s0 * alphaLow, colour[0], colour[1], colour[2]);
					point(buffer, pose, a1, e0, peak * f1 * s1 * alphaLow, colour[0], colour[1], colour[2]);
					point(buffer, pose, a1, e1, peak * f1 * s1 * alphaHigh, colour[0], colour[1], colour[2]);
					point(buffer, pose, a0, e1, peak * f0 * s0 * alphaHigh, colour[0], colour[1], colour[2]);
				}
			}
		}
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.enableCull();
		RenderSystem.defaultBlendFunc();
	}

	private static void point(BufferBuilder buffer, Matrix4f pose, double azimuth, double elevation, float alpha) {
		point(buffer, pose, azimuth, elevation, alpha, 0.32f, 0.86f, 0.78f);
	}

	private static void point(BufferBuilder buffer, Matrix4f pose, double azimuth, double elevation, float alpha, float r, float g, float b) {
		double reach = 90, c = Math.cos(elevation);
		buffer.vertex(pose, (float) (Math.cos(azimuth) * c * reach), (float) (Math.sin(elevation) * reach), (float) (Math.sin(azimuth) * c * reach))
				.color(r, g, b, Math.max(0, alpha)).endVertex();
	}

	/** The sour, greyed teal the corpse-light turns a groaning realm's day sky toward. */
	private static final float[] SOUR = {0.44f, 0.6f, 0.58f};
	/** The body's own shadow under the land's horizon by day: the sky's nadir, near the void's own dark. */
	private static final float[] SHADOW = {0.025f, 0.035f, 0.07f};
	/** Risen (100), the day's sky darkened to this share of its light. */
	private static final float RISEN_DAY = 0.62f;
	/**
	 * The void's violet (VestigeRenderer: the Vestiges' sheen), in the risen realm's veils: greyed toward the corpse-light's cold (round 7's
	 * visual review: at 0.55, 0.24, 0.95 the risen night's bands were the most saturated thing in the work, at the edge of the neon the
	 * brief rules out).
	 */
	private static final float[] VOID_VIOLET = {0.44f, 0.34f, 0.68f};

	/**
	 * How far toward {@link #SOUR} a realm's day sky and fog are turned: none under groaning (75), 0.38 at 75 to 0.5 at 99, and risen (100)
	 * 0.8, a sky gone over to the corpse-light (round 6's visual review: 100 looked as 75). (Round 4's first takes: at a quarter and two
	 * fifths the sky's blue fell some 12 and 19 of 255, hard to see.)
	 */
	static float sour(AstralPlanets.Corpse here) {
		int unrest = StarSight.unrest(here);
		return unrest < 75 ? 0 : unrest >= 100 ? 0.8f : 0.38f + 0.12f * Mth.clamp((unrest - 75) / 24f, 0, 1);
	}

	/** Ways round the eye looked along for the land's end (from the land's east toward its south, evenly). */
	private static final int WAYS = 72;
	/** The ways the land has ended within sight, as last found: for which corpse, from where. */
	private static float[] open;
	private static int openCorpse = -1;
	private static double openX = Double.NaN, openZ = Double.NaN;

	/**
	 * Which ways round {@code eye} the land has ended within sight (1 ended, 0 on; eased between ways): no land half the sight's reach or
	 * its whole reach off that way. Found again once the eye has gone 16 blocks. Round 7's takes: the body's shadow and the stars laid all
	 * round under the horizon, past the drawn land inland the land seemed to float on night by day; it ended only past the edge.
	 */
	private static float[] openWays(AstralPlanets.Corpse here, Vec3 eye) {
		if (open != null && openCorpse == here.index() && Math.abs(eye.x - openX) <= 16 && Math.abs(eye.z - openZ) <= 16) return open;
		double reach = Minecraft.getInstance().options.getEffectiveRenderDistance() * 16.0;
		float[] raw = new float[WAYS];
		for (int i = 0; i < WAYS; i++) {
			double a = Math.PI * 2 * i / WAYS, cx = Math.cos(a), cz = Math.sin(a);
			boolean ended = CorpseLand.depth(here, eye.x + cx * reach * 0.5, eye.z + cz * reach * 0.5) < 0
					|| CorpseLand.depth(here, eye.x + cx * reach, eye.z + cz * reach) < 0;
			raw[i] = ended ? 1 : 0;
		}
		float[] eased = new float[WAYS];
		for (int i = 0; i < WAYS; i++) {
			float sum = 0;
			for (int k = -2; k <= 2; k++) sum += raw[Math.floorMod(i + k, WAYS)];
			eased[i] = sum / 5;
		}
		open = eased;
		openCorpse = here.index();
		openX = eye.x;
		openZ = eye.z;
		return open;
	}

	/**
	 * The backdrop under the horizon alone, the ways the land has ended ({@code ways}), {@code strength} of it, in {@code celestial} (the
	 * frame turned as the corpse lies: its east, face and south the land's): by day, the universe in the body's shadow.
	 */
	private static void underStars(Matrix4f celestial, long seed, Vec3 face, Vec3 east, Vec3 south, float[] ways, float time, float strength) {
		AstralSky.horizonFill = face;
		AstralSky.dayFill = true;
		AstralSky.dayOpen = ways;
		AstralSky.dayEast = east;
		AstralSky.daySouth = south;
		try {
			AstralSky.backdrop(celestial, seed, time, strength, false);
		} finally {
			AstralSky.horizonFill = null;
			AstralSky.dayFill = false;
			AstralSky.dayOpen = null;
			AstralSky.dayEast = null;
			AstralSky.daySouth = null;
		}
	}

	private static boolean anyOpen(float[] ways) {
		for (float w : ways) if (w > 0) return true;
		return false;
	}

	/**
	 * By day, under the horizon the ways the land has ended within sight ({@code ways}: #openWays), the body's own shadow: near the void's
	 * dark by 35 degrees down, laid over the day's gradient, {@code strength} of it.
	 */
	private static void shadowUnder(Matrix4f pose, float[] ways, float strength) {
		if (!anyOpen(ways) || strength <= 0) return;
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		for (int k = 0; k < WAYS; k++) {
			float o0 = ways[k] * strength, o1 = ways[(k + 1) % WAYS] * strength;
			if (o0 <= 0 && o1 <= 0) continue;
			double a0 = Math.PI * 2 * k / WAYS, a1 = Math.PI * 2 * (k + 1) / WAYS;
			for (int lat = 0; lat > -90; lat -= 10) {
				double e0 = Math.toRadians(lat), e1 = Math.toRadians(lat - 10);
				float s0 = shade(-lat / 35f), s1 = shade((10 - lat) / 35f);
				point(buffer, pose, a0, e0, o0 * s0, SHADOW[0], SHADOW[1], SHADOW[2]);
				point(buffer, pose, a1, e0, o1 * s0, SHADOW[0], SHADOW[1], SHADOW[2]);
				point(buffer, pose, a1, e1, o1 * s1, SHADOW[0], SHADOW[1], SHADOW[2]);
				point(buffer, pose, a0, e1, o0 * s1, SHADOW[0], SHADOW[1], SHADOW[2]);
			}
		}
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.enableCull();
	}

	/** The shadow's share {@code t} of the way to its darkest, eased (at most nine tenths: the void's dark, not a hole). */
	private static float shade(float t) {
		t = Mth.clamp(t, 0, 1);
		return 0.9f * t * t * (3 - 2 * t);
	}

	/** How much of the corpse-light's veils show by day: groaning some half, risen whole (round 6's visual review: 100 looked as 75). */
	private static float veilsByDay(AstralPlanets.Corpse here) {
		int unrest = StarSight.unrest(here);
		return unrest >= 100 ? 1f : unrest >= 75 ? 0.55f : 0;
	}

	/**
	 * Its wall seen edge on at the horizon all round: a thin band of cold sheen where the shield's glass, met at a grazing angle, catches the
	 * light, drifting slowly brighter and fainter along it (round 6's visual review: from the hand's edge no sign of the wall). By day; by
	 * night a faint cold teal.
	 */
	private static void wall(Matrix4f pose, AstralPlanets.Corpse here, float time, float day) {
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		java.util.Random r = new java.util.Random(here.seed() ^ 0xA11L);
		double phase = r.nextDouble() * Math.PI * 2;
		int steps = 72;
		float peak = 0.03f + 0.09f * day;
		float red = Mth.lerp(day, 0.32f, 0.7f), green = Mth.lerp(day, 0.86f, 0.88f), blue = Mth.lerp(day, 0.78f, 0.98f);
		for (int k = 0; k < steps; k++) {
			double a0 = Math.PI * 2 * k / steps, a1 = Math.PI * 2 * (k + 1) / steps;
			// Brighter and fainter along it, slowly drifting: light on rippled glass.
			float s0 = 0.55f + 0.45f * Mth.sin((float) (a0 * 5 + phase + time * 0.0007)) * Mth.sin((float) (a0 * 2 - time * 0.0004));
			float s1 = 0.55f + 0.45f * Mth.sin((float) (a1 * 5 + phase + time * 0.0007)) * Mth.sin((float) (a1 * 2 - time * 0.0004));
			// From a degree under the horizon, brightest on it, fading out some five degrees up.
			double e0 = Math.toRadians(-1.5), e1 = Math.toRadians(0.5), e2 = Math.toRadians(5.5);
			point(buffer, pose, a0, e0, 0, red, green, blue);
			point(buffer, pose, a1, e0, 0, red, green, blue);
			point(buffer, pose, a1, e1, peak * s1, red, green, blue);
			point(buffer, pose, a0, e1, peak * s0, red, green, blue);
			point(buffer, pose, a0, e1, peak * s0, red, green, blue);
			point(buffer, pose, a1, e1, peak * s1, red, green, blue);
			point(buffer, pose, a1, e2, 0, red, green, blue);
			point(buffer, pose, a0, e2, 0, red, green, blue);
		}
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.enableCull();
		RenderSystem.defaultBlendFunc();
	}

	private static float[] scale(float[] c, float k) {
		return new float[] {c[0] * k, c[1] * k, c[2] * k};
	}

	/**
	 * Its lid by day (round 3's visual review: the day sky gave no hint of one): a few broad, faint arcs of cold sheen high overhead, the
	 * light caught on the shield's glass, drifting slowly; never more than a hint (some 4% of the light).
	 */
	private static void lid(Matrix4f pose, AstralPlanets.Corpse here, float time, float day) {
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		java.util.Random r = new java.util.Random(here.seed() ^ 0x11DL);
		for (int v = 0; v < 4; v++) {
			double elevation = Math.toRadians(52 + r.nextDouble() * 28), height = Math.toRadians(2.5 + r.nextDouble() * 3);
			double start = r.nextDouble() * Math.PI * 2 + time * 0.00015 * (r.nextBoolean() ? 1 : -1), span = Math.toRadians(90 + r.nextDouble() * 80);
			float peak = 0.045f * day * (0.6f + 0.4f * r.nextFloat());
			int steps = 24;
			for (int k = 0; k < steps; k++) {
				double a0 = start + span * k / steps, a1 = start + span * (k + 1) / steps;
				float f0 = (float) Math.sin(Math.PI * k / steps), f1 = (float) Math.sin(Math.PI * (k + 1) / steps);
				for (int half = 0; half < 2; half++) {
					double e0 = elevation + (half - 1) * height, e1 = elevation + half * height;
					float low = half == 0 ? 0 : 1, high = half == 0 ? 1 : 0;
					point(buffer, pose, a0, e0, peak * f0 * low, 0.66f, 0.86f, 0.98f);
					point(buffer, pose, a1, e0, peak * f1 * low, 0.66f, 0.86f, 0.98f);
					point(buffer, pose, a1, e1, peak * f1 * high, 0.66f, 0.86f, 0.98f);
					point(buffer, pose, a0, e1, peak * f0 * high, 0.66f, 0.86f, 0.98f);
				}
			}
		}
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.enableCull();
		RenderSystem.defaultBlendFunc();
	}

	/** A corpse realm: the Overworld's ways (clouds under the lid, sunrises where it has a sun), its fog a little greyed. */
	private static final class Effects extends DimensionSpecialEffects {
		Effects() {
			super(192.0f, true, SkyType.NORMAL, false, false);
		}

		@Override
		public float[] getSunriseColor(float timeOfDay, float partialTicks) {
			AstralPlanets.Corpse here = here();
			float[] glow = here == null || here.adrift() ? null : super.getSunriseColor(timeOfDay, partialTicks);
			if (glow == null) return null;
			// Muted through the shield, its sky already dark with stars at dusk (round 3's visual review: the far land, in a fog of the
			// sunset's whole orange, stood flat orange against it).
			return new float[] {glow[0] * 0.7f, glow[1] * 0.62f, glow[2] * 0.7f, glow[3] * 0.4f};
		}

		@Override
		public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
			AstralPlanets.Corpse here = here();
			if (here != null && here.adrift()) return new Vec3(0.01, 0.014, 0.016);
			Vec3 fog = fogColor.multiply(brightness * 0.86 + 0.05, brightness * 0.88 + 0.06, brightness * 0.86 + 0.07);
			// Groaning and risen, its fog soured as its day sky (#sour); risen, darkened as it is (round 7's technical review, N64: soured but
			// not darkened, the far land faded toward a colour lighter than the sky behind it).
			float sour = here == null ? 0 : sour(here);
			Vec3 soured = sour <= 0 ? fog : fog.lerp(new Vec3(SOUR[0], SOUR[1], SOUR[2]).scale(brightness * 0.9 + 0.05), sour);
			return here != null && StarSight.unrest(here) >= 100 ? soured.scale(RISEN_DAY) : soured;
		}

		@Override
		public boolean isFoggyAt(int x, int y) {
			return false;
		}
	}

	private CorpseSky() {}
}
