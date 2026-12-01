package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.CultivatorNpc;
import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.PlayerCultivation;
import com.example.defyingtheheavens.PlayerTitles;
import com.example.defyingtheheavens.Realm;
import com.example.defyingtheheavens.Stage;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * The radiance of the great (the user's ask, 2026-12-01, after Part G's Withered: "everyone sacred vessel and above looks like that to everyone
 * below void shattering ... you cant [make out] their individual features besides their names and lore and powers ... players must now look
 * like this too"). To one below Void Shattering, a Sacred Vessel or above (a player, by the realm their path shows: PlayerTitles#RADIANT; an
 * NPC by its shown rank, CultivatorNpc#shownRank) is a figure of gold light and nothing of their own: their body gilded solid over skin,
 * clothes and armour, one serene face that isn't theirs, light flowing up over them, a soft breathing halo brightest about the head, and
 * their light cast on what's near (a glow about them, a pool under them). Their names, titles and what they hold and do still show. To a
 * Void Shattering or stronger, as they are. One's own self is never gilded to oneself.
 */
public final class Radiance {
	/** From this rank one is radiant; from this one, one sees through it. */
	public static final int RADIANT_FROM = PlayerCultivation.rank(Realm.SACRED_VESSEL, Stage.EARLY);
	public static final int SEES_FROM = PlayerCultivation.rank(Realm.VOID_SHATTERING, Stage.EARLY);

	private static final ResourceLocation WASH = DefyingTheHeavens.id("textures/entity/keeper_wash.png"),
			SWIRL = DefyingTheHeavens.id("textures/entity/keeper_flow.png"),
			FACE = DefyingTheHeavens.id("textures/entity/keeper_face_radiant.png");
	/** The gilding's light: lit as a glowing thing is, never dimmer (a dim hall turned it brown). */
	private static final int GILT_LIGHT = 12;
	private static final float[] GOLD = {1.0f, 0.84f, 0.5f};

	/** The players the server says are radiant (PlayerTitles#RADIANT). */
	private static final Set<UUID> PLAYERS = new HashSet<>();
	/** The radiant drawn this frame, whose light is cast after the entities ({@link #castLight}). */
	private static final List<LivingEntity> SEEN = new ArrayList<>();

	/** The body just over its clothes and armour (the gilding); a little larger (its flowing light, its face); wider still (its aura). */
	private static final HumanoidModel<LivingEntity> SKIN = model(1.02f), VEIL = model(1.15f), AURA = model(2.4f);

	private static HumanoidModel<LivingEntity> model(float grow) {
		return new HumanoidModel<>(LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(grow), 0), 64, 32).bakeRoot());
	}

	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(PlayerTitles.RADIANT, (client, handler, buf, sender) -> {
			int n = buf.readVarInt();
			Set<UUID> ids = new HashSet<>();
			for (int i = 0; i < n; i++) ids.add(buf.readUUID());
			client.execute(() -> {
				PLAYERS.clear();
				PLAYERS.addAll(ids);
			});
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
			PLAYERS.clear();
			SEEN.clear();
		}));
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof PlayerRenderer players) helper.register(new PlayerLayer(players));
		});
		WorldRenderEvents.AFTER_ENTITIES.register(Radiance::castLight);
	}

	/** Whether this client's player sees the great as they are. */
	static boolean seesThrough() {
		return com.example.defyingtheheavens.TwoPaths.travelRank(ClientCultivationData.get()) >= SEES_FROM;
	}

	/** Whether {@code player} is drawn radiant to this client. */
	static boolean radiant(AbstractClientPlayer player) {
		return player != Minecraft.getInstance().player && PLAYERS.contains(player.getUUID()) && !seesThrough();
	}

	/** Whether NPC {@code npc} is drawn radiant to this client. */
	static boolean radiant(CultivatorNpc npc) {
		return npc.shownRank() >= RADIANT_FROM && !seesThrough();
	}

	/** {@code entity} drawn radiant over its own look, in {@code parent}'s pose. */
	@SuppressWarnings({"unchecked", "rawtypes"})
	static void draw(PoseStack pose, MultiBufferSource buffers, int light, HumanoidModel parent, LivingEntity entity, float ageInTicks) {
		parent.copyPropertiesTo((HumanoidModel) SKIN);
		parent.copyPropertiesTo((HumanoidModel) VEIL);
		parent.copyPropertiesTo((HumanoidModel) AURA);
		SKIN.setAllVisible(true);
		VEIL.setAllVisible(true);
		AURA.setAllVisible(true);
		int overlay = OverlayTexture.NO_OVERLAY;
		// Breathing: the gilding and its light swell and ebb every four seconds or so.
		float breath = 0.5f + 0.5f * (float) Math.sin(ageInTicks * 0.08);
		float glow = 0.82f + 0.18f * breath;
		int gilt = LightTexture.pack(Math.max(GILT_LIGHT + Math.round(3 * breath), LightTexture.block(light)), LightTexture.sky(light));
		// Gilded solid: nothing of its own skin, clothes or armour shows through.
		SKIN.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(WASH)), gilt, overlay, glow, 0.86f * glow, 0.48f * glow, 1.0f);
		// One serene face, not its own: closed eyes, a faint smile, a sun on its brow, holding its own light.
		VEIL.head.render(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(FACE)), LightTexture.FULL_BRIGHT, overlay, 1, 1, 1, 0.75f + 0.25f * breath);
		float flow = ageInTicks * 0.012f;
		VEIL.renderToBuffer(pose, buffers.getBuffer(RenderType.energySwirl(SWIRL, flow, -flow * 2)), LightTexture.FULL_BRIGHT, overlay, 1.0f, 0.82f, 0.4f, 1);
		AURA.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(WASH)), LightTexture.FULL_BRIGHT, overlay, 1.0f, 0.9f, 0.6f,
				0.08f + 0.06f * breath);
		AURA.head.render(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(WASH)), LightTexture.FULL_BRIGHT, overlay, 1.0f, 0.92f, 0.65f,
				0.12f + 0.1f * breath);
		SEEN.add(entity);
	}

	/**
	 * WorldRenderEvents.AFTER_ENTITIES: round each radiant one drawn this frame, its light cast on what's near: a soft gold glow about its
	 * body and a pool of light under it, breathing with it. Light laid over, not real block light: only those who see the radiance see it.
	 */
	static void castLight(WorldRenderContext context) {
		if (SEEN.isEmpty()) return;
		Minecraft mc = Minecraft.getInstance();
		Vec3 cam = context.camera().getPosition();
		Quaternionf facing = context.camera().rotation();
		float partial = context.tickDelta();
		MultiBufferSource buffers = SpellBuffers.begin(context.consumers() == null ? mc.renderBuffers().bufferSource() : context.consumers());
		PoseStack pose = context.matrixStack();
		try {
			for (LivingEntity e : SEEN) {
				if (e.isRemoved()) continue;
				Vec3 at = e.getPosition(partial).subtract(cam);
				float breath = 0.5f + 0.5f * (float) Math.sin((e.tickCount + partial) * 0.08);
				pose.pushPose();
				pose.translate(at.x, at.y, at.z);
				SpellRender.billboard(buffers.getBuffer(SpellRender.glow(SpellRender.GLOW)), pose, facing, 0, (float) (e.getBbHeight() * 0.55), 0,
						3.2f + 0.6f * breath, 0, GOLD, 0.22f + 0.12f * breath, 0, 0, 1, 1, SpellRender.FULL_BRIGHT);
				SpellRender.disc(buffers.getBuffer(SpellRender.glow(SpellRender.GLOW)), pose.last(), 2.6f + 0.4f * breath, 0.06f, 0, GOLD,
						0.28f + 0.12f * breath, SpellRender.FULL_BRIGHT);
				pose.popPose();
			}
		} finally {
			SpellBuffers.end();
			SEEN.clear();
		}
	}

	/** On every player's renderer: the radiant drawn so. */
	static final class PlayerLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
		PlayerLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
			super(parent);
		}

		@Override
		public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
						   float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
			if (player.isInvisible() || !radiant(player)) return;
			draw(pose, buffers, light, getParentModel(), player, ageInTicks);
		}
	}

	private Radiance() {}
}
