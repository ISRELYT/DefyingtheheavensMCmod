package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.ArtifactGrade;
import com.example.defyingtheheavens.CircuitBoard;
import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.PuppetBlueprint;
import com.example.defyingtheheavens.PuppetEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * A puppet (PuppetEntity): its GeckoLib model (geo/puppet, made with the spells' shapes: tools/spell-art, Puppets), the humanoid's or the
 * bee's, of its frame's grade's matter (wood, bronze, dark iron and jade, silver-white, gold), its light whatever the light about it (its
 * `_glowmask`), a bee's wings seen through. Awake, its head turns to what it looks at. For one with Qi Sense on, its circuits glow on the
 * panel on its back ({@link Circuits}), its board as it stands now, cuts and all.
 */
public class PuppetRenderer extends GeoEntityRenderer<PuppetEntity> {
	private final boolean bee;

	/** A body of flesh's look (phase 2b): the player model a cultivator wears. */
	private final net.minecraft.client.model.PlayerModel<net.minecraft.world.entity.LivingEntity> flesh;

	public PuppetRenderer(EntityRendererProvider.Context context, boolean bee) {
		super(context, new Model(bee));
		this.bee = bee;
		this.shadowRadius = bee ? 0.4f : 0.45f;
		addRenderLayer(new AutoGlowingGeoLayer<>(this));
		addRenderLayer(new Circuits(this, bee));
		if (!bee) addRenderLayer(new HeldItems(this));
		flesh = new net.minecraft.client.model.PlayerModel<>(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER), false);
	}

	/**
	 * A puppet made of a cultivator's body (Puppetry phase 2b: PuppetBodies) is drawn in the dead's likeness; one whose copy of a player's
	 * soul is whole (phase 2d) wears that player's look; any other as its frame.
	 */
	@Override
	public void render(PuppetEntity puppet, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
		com.example.defyingtheheavens.PuppetBodies.Dead look = bee ? null : puppet.bodyLook();
		java.util.UUID wears = bee || look != null ? null : puppet.soulLook();
		if (look == null && wears == null) {
			super.render(puppet, yaw, partialTick, pose, buffers, light);
			return;
		}
		if (look != null) {
			com.example.defyingtheheavens.Bloodline race = look.race().isEmpty() ? null : com.example.defyingtheheavens.Bloodline.byId(look.race());
			ClientBloodlines.Look demon = race == null ? null : new ClientBloodlines.Look(race, look.raceVariant(), look.tails());
			ResourceLocation skin = demon != null ? ClientBloodlines.skinOf(demon) : CultivatorNpcRenderer.skinOf(look.skin());
			renderFlesh(puppet, skin, demon, race, partialTick, pose, buffers, light);
		} else {
			renderFlesh(puppet, playerSkin(wears), null, null, partialTick, pose, buffers, light);
		}
	}

	/** {@code player}'s skin, as this client knows it (from the player list while they are in the world), else Minecraft's default for them. */
	private static ResourceLocation playerSkin(java.util.UUID player) {
		net.minecraft.client.multiplayer.ClientPacketListener connection = net.minecraft.client.Minecraft.getInstance().getConnection();
		net.minecraft.client.multiplayer.PlayerInfo info = connection == null ? null : connection.getPlayerInfo(player);
		return info != null ? info.getSkinLocation() : net.minecraft.client.resources.DefaultPlayerSkin.getDefaultSkin(player);
	}

	/**
	 * The body standing and moving as a cultivator does in {@code skin} (a demon's race's skin and beast's head as CorpseRenderer lays them),
	 * a little pale; its head turned to its look, its arms swinging as it walks and strikes; slumped while still.
	 */
	private void renderFlesh(PuppetEntity puppet, ResourceLocation skin, @Nullable ClientBloodlines.Look demon,
			com.example.defyingtheheavens.@Nullable Bloodline race, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
		pose.pushPose();
		float bodyYaw = Mth.rotLerp(partialTick, puppet.yBodyRotO, puppet.yBodyRot), headYaw = Mth.rotLerp(partialTick, puppet.yHeadRotO, puppet.yHeadRot);
		float pitch = Mth.lerp(partialTick, puppet.xRotO, puppet.getXRot());
		pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180 - bodyYaw));
		pose.scale(-0.9375f, -0.9375f, 0.9375f);
		pose.translate(0, -1.501f, 0);
		float swing = puppet.walkAnimation.position(partialTick), amount = Math.min(1, puppet.walkAnimation.speed(partialTick));
		flesh.attackTime = puppet.getAttackAnim(partialTick);
		flesh.riding = false;
		flesh.young = false;
		flesh.crouching = false;
		// An arm holding something (what the soul playing it holds: PuppetEntity#shownHeld) carried a little forward, as a player's is.
		flesh.rightArmPose = puppet.shownHeld(net.minecraft.world.entity.HumanoidArm.RIGHT).isEmpty()
				? net.minecraft.client.model.HumanoidModel.ArmPose.EMPTY : net.minecraft.client.model.HumanoidModel.ArmPose.ITEM;
		flesh.leftArmPose = puppet.shownHeld(net.minecraft.world.entity.HumanoidArm.LEFT).isEmpty()
				? net.minecraft.client.model.HumanoidModel.ArmPose.EMPTY : net.minecraft.client.model.HumanoidModel.ArmPose.ITEM;
		flesh.prepareMobModel(puppet, swing, amount, partialTick);
		flesh.setupAnim(puppet, swing, amount, puppet.tickCount + partialTick, Mth.wrapDegrees(headYaw - bodyYaw), pitch);
		if (puppet.isStill()) {
			// Stilled (inert, frozen, stalled): its head hung, its arms down.
			flesh.head.xRot = 0.6f;
			flesh.hat.xRot = 0.6f;
			flesh.rightArm.xRot = flesh.leftArm.xRot = 0.1f;
		}
		BeastHeadModels.Head beast = demon == null || race == null ? null : BeastHeadModels.get(race.head());
		flesh.head.visible = beast == null;
		flesh.hat.visible = beast == null;
		int overlay = net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(puppet, 0);
		flesh.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(skin)), light, overlay, 0.86f, 0.86f, 0.9f, 1.0f);
		if (beast != null) {
			beast.on(puppet, demon);
			beast.follow(flesh);
			beast.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(beast.texture())), light, overlay, 0.86f, 0.86f, 0.9f, 1.0f);
		}
		// What the soul playing it holds, in the dead's hands, laid as vanilla lays a player's (ItemInHandLayer).
		for (net.minecraft.world.entity.HumanoidArm side : net.minecraft.world.entity.HumanoidArm.values()) {
			net.minecraft.world.item.ItemStack stack = puppet.shownHeld(side);
			if (stack.isEmpty()) continue;
			boolean left = side == net.minecraft.world.entity.HumanoidArm.LEFT;
			pose.pushPose();
			flesh.translateToHand(side, pose);
			pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90));
			pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180));
			pose.translate((left ? -1 : 1) / 16f, 0.125f, -0.625f);
			net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer().renderItem(puppet, stack,
					left ? net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND : net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
					left, pose, buffers, light);
			pose.popPose();
		}
		pose.popPose();
	}

	/**
	 * Its own arm in the first person of the player whose soul plays it (ClientPuppetPilot#drawArm, in place of the player's own; the user,
	 * 2026-11-22), where vanilla lays a player's arm ({@code arm}, posed by PlayerRenderer#renderHand, so it swings with the player's blows):
	 * a body of flesh's skin on the player model's arm, pale as the body is drawn ({@link #renderFlesh}); a frame's own arm as it was made
	 * (upper arm and forearm, its grade's matter and its glow), at rest, none of its walk's swing, turned about the player arm's pivot, its
	 * hand where a player's hand is. A bee has none to show.
	 */
	public void firstPersonArm(PuppetEntity puppet, PoseStack pose, MultiBufferSource buffers, int light,
			net.minecraft.client.model.geom.ModelPart arm, boolean right) {
		if (bee) return;
		com.example.defyingtheheavens.PuppetBodies.Dead look = puppet.bodyLook();
		java.util.UUID wears = look != null ? null : puppet.soulLook();
		int overlay = net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;
		if (look != null || wears != null) {
			ResourceLocation skin;
			if (look != null) {
				com.example.defyingtheheavens.Bloodline race = look.race().isEmpty() ? null : com.example.defyingtheheavens.Bloodline.byId(look.race());
				skin = race != null ? ClientBloodlines.skinOf(new ClientBloodlines.Look(race, look.raceVariant(), look.tails())) : CultivatorNpcRenderer.skinOf(look.skin());
			} else {
				skin = playerSkin(wears);
			}
			// The flesh model's own (broad) arm and sleeve, laid as the player's is, straight out as vanilla lays it (xRot 0).
			net.minecraft.client.model.geom.ModelPart limb = right ? flesh.rightArm : flesh.leftArm, sleeve = right ? flesh.rightSleeve : flesh.leftSleeve;
			VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucent(skin));
			for (net.minecraft.client.model.geom.ModelPart part : new net.minecraft.client.model.geom.ModelPart[] {limb, sleeve}) {
				part.copyFrom(arm);
				part.xRot = 0;
				part.render(pose, buffer, light, overlay, 0.86f, 0.86f, 0.9f, 1.0f);
			}
			return;
		}
		GeoBone upper = getGeoModel().getBakedModel(getGeoModel().getModelResource(puppet)).getBone(right ? "arm_r" : "arm_l").orElse(null);
		if (upper == null) return;
		ResourceLocation texture = getGeoModel().getTextureResource(puppet);
		pose.pushPose();
		// Into the player arm's own frame as vanilla turns it (its pivot, its sway; xRot 0 as vanilla lays it), then into this model's (GeckoLib
		// bakes x mirrored and y up: the player model's frame turned about z), the shoulder's pivot on the player arm's. Its cubes are laid in the
		// model's own space, so drawing them with no bone's turn draws the arm as it was made.
		pose.translate(arm.x / 16f, arm.y / 16f, arm.z / 16f);
		pose.mulPose(new org.joml.Quaternionf().rotationZYX(arm.zRot, arm.yRot, 0));
		// Its hand where a player's hand is: a frame's arm reaches further below its shoulder than a player's 10 px (14 on the humanoids), so
		// it is drawn up its own length by the difference (else its hand reached into the middle of the view).
		pose.translate(0, -Math.max(0, upper.getPivotY() / 16f - lowest(upper) - PLAYER_ARM_REACH), 0);
		pose.scale(-1, -1, 1);
		pose.translate(-upper.getPivotX() / 16f, -upper.getPivotY() / 16f, -upper.getPivotZ() / 16f);
		drawAtRest(pose, upper, buffers.getBuffer(getRenderType(puppet, texture, buffers, 0)), light, overlay);
		// Its glow as the glow layer draws it on the whole puppet (its `_glowmask`, full bright).
		drawAtRest(pose, upper, buffers.getBuffer(software.bernie.geckolib.cache.texture.AutoGlowingTexture.getRenderType(texture)),
				net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, overlay);
		pose.popPose();
	}

	/** How far a player's arm reaches below its shoulder's pivot (the player model's arm: 2 px above it to 10 below), in blocks. */
	private static final float PLAYER_ARM_REACH = 10 / 16f;

	/** The lowest point of {@code bone}'s cubes and its children's as the model was made (blocks, the model's own y up). */
	private static float lowest(GeoBone bone) {
		float low = Float.MAX_VALUE;
		for (software.bernie.geckolib.cache.object.GeoCube cube : bone.getCubes()) {
			for (software.bernie.geckolib.cache.object.GeoQuad quad : cube.quads()) {
				if (quad == null) continue;
				for (software.bernie.geckolib.cache.object.GeoVertex vertex : quad.vertices()) low = Math.min(low, vertex.position().y());
			}
		}
		for (GeoBone child : bone.getChildBones()) low = Math.min(low, lowest(child));
		return low;
	}

	/** {@code bone}'s cubes and its children's, as the model was made (no bone turned, moved or hidden by its animations). */
	private void drawAtRest(PoseStack pose, GeoBone bone, VertexConsumer buffer, int light, int overlay) {
		for (software.bernie.geckolib.cache.object.GeoCube cube : bone.getCubes()) {
			pose.pushPose();
			renderCube(pose, cube, buffer, light, overlay, 1, 1, 1, 1);
			pose.popPose();
		}
		for (GeoBone child : bone.getChildBones()) drawAtRest(pose, child, buffer, light, overlay);
	}

	@Override
	public RenderType getRenderType(PuppetEntity puppet, ResourceLocation texture, @Nullable MultiBufferSource buffers, float partialTick) {
		return bee ? RenderType.entityTranslucent(texture) : super.getRenderType(puppet, texture, buffers, partialTick);
	}

	/** Its model, texture and animations by its shape and grade (geo/puppet/humanoid_spirit ...), its head turned to its look. */
	static final class Model extends GeoModel<PuppetEntity> {
		private final ResourceLocation[] geo = new ResourceLocation[5], texture = new ResourceLocation[5], animations = new ResourceLocation[5];

		Model(boolean bee) {
			for (ArtifactGrade grade : ArtifactGrade.values()) {
				String id = (bee ? "bee_" : "humanoid_") + grade.getId();
				geo[grade.ordinal()] = DefyingTheHeavens.id("geo/puppet/" + id + ".geo.json");
				texture[grade.ordinal()] = DefyingTheHeavens.id("textures/entity/puppet/" + id + ".png");
				animations[grade.ordinal()] = DefyingTheHeavens.id("animations/puppet/" + id + ".animation.json");
			}
		}

		@Override
		public ResourceLocation getModelResource(PuppetEntity puppet) { return geo[puppet.frameGrade().ordinal()]; }

		@Override
		public ResourceLocation getTextureResource(PuppetEntity puppet) { return texture[puppet.frameGrade().ordinal()]; }

		@Override
		public ResourceLocation getAnimationResource(PuppetEntity puppet) { return animations[puppet.frameGrade().ordinal()]; }

		/** The head bone the look last turned, and by how much (radians about x and y), to be taken off before the next frame's. */
		private @Nullable CoreGeoBone looked;
		private float lookX, lookY;
		private boolean customised;

		/**
		 * Last frame's look taken off the head before GeckoLib sets anything (as BeastModels does): a bone no playing animation keys keeps
		 * what was set last frame, so a look added to it piled up frame on frame and the head spun every way (the user's video, 2026-11-17).
		 * When GeckoLib draws the same frame again and sets nothing, the look goes back on as it was.
		 */
		@Override
		public void handleAnimations(PuppetEntity puppet, long instanceId, AnimationState<PuppetEntity> state) {
			CoreGeoBone last = looked;
			float lastX = lookX, lastY = lookY;
			if (last != null) {
				last.setRotX(last.getRotX() - lastX);
				last.setRotY(last.getRotY() - lastY);
			}
			looked = null;
			lookX = lookY = 0;
			customised = false;
			super.handleAnimations(puppet, instanceId, state);
			if (customised || last == null) return;
			last.setRotX(last.getRotX() + lastX);
			last.setRotY(last.getRotY() + lastY);
			looked = last;
			lookX = lastX;
			lookY = lastY;
		}

		@Override
		public void setCustomAnimations(PuppetEntity puppet, long instanceId, AnimationState<PuppetEntity> state) {
			customised = true;
			if (puppet.isStill()) return;
			CoreGeoBone head = getAnimationProcessor().getBone("head");
			EntityModelData look = state.getData(DataTickets.ENTITY_MODEL_DATA);
			if (head == null || look == null) return;
			// Wrapped: the head's and the body's turns can be a whole turn apart, read as the wrong side.
			float x = Mth.clamp(look.headPitch(), -30, 30) * Mth.DEG_TO_RAD, y = Mth.clamp(Mth.wrapDegrees(look.netHeadYaw()), -50, 50) * Mth.DEG_TO_RAD;
			head.setRotX(head.getRotX() + x);
			head.setRotY(head.getRotY() + y);
			looked = head;
			lookX = x;
			lookY = y;
		}
	}

	/**
	 * What the player's soul playing it holds, in its hands (PuppetEntity#shownHeld; the user, 2026-11-22): at the end of each forearm, turning
	 * with it, laid as vanilla lays a thing in a player's hand (ItemInHandLayer), the forearm's elbow standing for the player arm's shoulder.
	 */
	static final class HeldItems extends GeoRenderLayer<PuppetEntity> {
		HeldItems(PuppetRenderer renderer) {
			super(renderer);
		}

		@Override
		public void renderForBone(PoseStack pose, PuppetEntity puppet, GeoBone bone, RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
				float partialTick, int light, int overlay) {
			boolean right = bone.getName().equals("arm_r_low");
			if (!right && !bone.getName().equals("arm_l_low")) return;
			net.minecraft.world.item.ItemStack stack = puppet.shownHeld(right ? net.minecraft.world.entity.HumanoidArm.RIGHT : net.minecraft.world.entity.HumanoidArm.LEFT);
			if (stack.isEmpty()) return;
			pose.pushPose();
			// At the elbow as the forearm is turned (the pose here is the model's with this bone's turn on it), in a player arm's own frame (the
			// player model's is this model's turned half about z: y down the arm), then as vanilla lays a thing in a hand, its grip at the
			// forearm's end.
			pose.translate(bone.getPivotX() / 16f, bone.getPivotY() / 16f, bone.getPivotZ() / 16f);
			pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180));
			pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90));
			pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180));
			pose.translate((right ? 1 : -1) / 16f, 0.125f, -(bone.getPivotY() / 16f - lowest(bone)));
			net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer().renderItem(puppet, stack,
					right ? net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND,
					!right, pose, buffers, light);
			pose.popPose();
			// The model's own batch begun again for the bones drawn after this one (as GeckoLib's own BlockAndItemGeoLayer does): fetching the
			// item's buffers ended it.
			buffers.getBuffer(type);
		}
	}

	/**
	 * Its circuits on the panel on its back (the humanoid's, its torso's: tools/spell-art Puppets, back face at z 2.9 px; the bee's on its
	 * abdomen's back, top face at y 9.35 px), for one with Qi Sense on.
	 */
	static final class Circuits extends GeoRenderLayer<PuppetEntity> {
		private final boolean bee;

		Circuits(PuppetRenderer renderer, boolean bee) {
			super(renderer);
			this.bee = bee;
		}

		@Override
		public void renderForBone(PoseStack pose, PuppetEntity puppet, GeoBone bone, RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
				float partialTick, int light, int overlay) {
			if (!bone.getName().equals(bee ? "abdomen" : "body") || !QiSenseClientHandler.isActive()) return;
			byte[] strokes = puppet.shownStrokes();
			int size = CircuitBoard.sizeFor(puppet.frameGrade().ordinal());
			if (strokes.length < size * size) return;
			float px = 1 / 16f;
			Vec3 corner, across, down, normal;
			if (bee) {
				// Its abdomen's back, seen from above: the board's top toward its head (-z).
				double s = 4.6 * px;
				corner = new Vec3(-s / 2, 9.42 * px, 4.9 * px - s / 2);
				across = new Vec3(s, 0, 0);
				down = new Vec3(0, 0, s);
				normal = new Vec3(0, 1, 0);
			} else {
				// Its torso's back panel, seen from behind: the board's top up.
				double s = 6.2 * px;
				corner = new Vec3(-s / 2, 19.6 * px + s / 2, 2.96 * px);
				across = new Vec3(s, 0, 0);
				down = new Vec3(0, -s, 0);
				normal = new Vec3(0, 0, 1);
			}
			float glow = 0.75f + 0.25f * Mth.sin((puppet.tickCount + partialTick) * 0.15f);
			CircuitGlow.draw(QiSenseTreasures.glow(buffers), pose.last().pose(), strokes, size, bee ? PuppetBlueprint.BEE : PuppetBlueprint.HUMANOID,
					corner, across, down, normal, glow);
		}
	}
}
