package com.example.defyingtheheavens.client.mixin;

import com.example.defyingtheheavens.client.ClientGhosts;
import com.example.defyingtheheavens.client.SoulRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A ghost's own hand in first person (empty-handed, or holding a map) is the dead's cyan light, as the rest of it is to everyone
 * else (SoulRenderer#drawGhostArm): drawn once the model is posed for the hand, in place of the skin. It goes by the look
 * (ClientGhosts#drawnAsLight): the living in a Ghost King's form too, the dead in a human form not. A soul playing a puppet's is the
 * puppet's arm (ClientPuppetPilot#drawArm).
 */
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
	@Inject(method = "renderHand", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/model/PlayerModel;setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",
			shift = At.Shift.AFTER), cancellable = true)
	private void dth$ghostlyHand(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, ModelPart arm,
								 ModelPart sleeve, CallbackInfo ci) {
		// A player's own soul playing a puppet: the puppet's arm, never the player's skin (ClientPuppetPilot#drawArm; a bee's, none).
		if (com.example.defyingtheheavens.client.ClientPuppetPilot.drawArm(pose, buffers, light, player, arm,
				arm == ((PlayerRenderer) (Object) this).getModel().rightArm)) {
			ci.cancel();
			return;
		}
		// A body of the dead walked in (CorpseWalk): its own hand, paled or rotting, or a skeleton's (ClientBodies#drawCorpseArm).
		if (com.example.defyingtheheavens.client.ClientBodies.drawCorpseArm(pose, buffers, light, player, arm, sleeve,
				arm == ((PlayerRenderer) (Object) this).getModel().rightArm)) {
			ci.cancel();
			return;
		}
		if (!ClientGhosts.drawnAsLight(player)) return; // a form is a look: a Ghost King's form's hand too, a human form's not
		// One lingering after its death as its nascent soul (Lingering): a soul's violet hand, as it is drawn to others.
		SoulRenderer.drawGhostArm(pose, buffers, player.getSkinTextureLocation(), arm, sleeve, light, ClientGhosts.lingeringSoul(player));
		ci.cancel();
	}

	/** A body of the dead gone to bones, walked in (CorpseWalk), is drawn as a skeleton in place of the player (CorpseBonesRenderer). */
	@Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
			at = @At("HEAD"), cancellable = true)
	private void dth$walkingBones(AbstractClientPlayer player, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light,
								  CallbackInfo ci) {
		if (com.example.defyingtheheavens.client.ClientBodies.corpseRot(player) != com.example.defyingtheheavens.CorpseBlock.Rot.BONES) return;
		if (com.example.defyingtheheavens.client.CorpseBonesRenderer.draw(player, yaw, partialTick, pose, buffers, light)) ci.cancel();
	}

	/**
	 * A player in an NPC cultivator's body (Possession) carries that NPC's plate over their head, not a name tag (ClientBodies). While this
	 * client's own breakthrough cinematic plays, no one's name tag or plate is drawn: the film is a picture, not the HUD.
	 */
	@Inject(method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
			at = @At("HEAD"), cancellable = true)
	private void dth$theNpcsPlate(AbstractClientPlayer player, net.minecraft.network.chat.Component name, PoseStack pose, MultiBufferSource buffers,
								  int light, CallbackInfo ci) {
		if (com.example.defyingtheheavens.client.cinematic.CinematicClient.own() != null) {
			ci.cancel();
			return;
		}
		if (com.example.defyingtheheavens.client.ClientBodies.drawPlate(player, pose, buffers, light)) ci.cancel();
	}

	/** Over a player's name, their plate (ClientPlates): the title they have taken, and their sect's title for them, each on its own line. */
	@Inject(method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
			at = @At("TAIL"))
	private void dth$titles(AbstractClientPlayer player, net.minecraft.network.chat.Component name, PoseStack pose, MultiBufferSource buffers, int light,
							CallbackInfo ci) {
		com.example.defyingtheheavens.client.ClientPlates.drawAbove(player, pose, buffers, light);
	}

	/** The spells' auras on your own arm in first person (SpellAuraLayer#firstPersonArm): Flame Fist's fire, a ward's skin. */
	@Inject(method = "renderHand", at = @At("TAIL"))
	private void dth$spellAurasOnHand(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, ModelPart arm,
									  ModelPart sleeve, CallbackInfo ci) {
		boolean right = arm == ((PlayerRenderer) (Object) this).getModel().rightArm;
		com.example.defyingtheheavens.client.SpellAuraLayer.firstPersonArm(pose, buffers, player, arm, sleeve, light, right);
	}
}
