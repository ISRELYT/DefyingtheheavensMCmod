package com.example.defyingtheheavens.client.mixin;

import com.example.defyingtheheavens.client.ClientSoul;
import com.example.defyingtheheavens.client.ConsciousnessRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Colours the outline of an entity the Consciousness Domain lit ({@link MinecraftMixin}): white for mortals, red for
 * cultivators. Entities that truly glow (the effect, or a spectator's outline key) keep their team colour.
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
	@Redirect(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getTeamColor()I"))
	private int dth$consciousnessOutlineColor(Entity entity) {
		if (!entity.isCurrentlyGlowing() && ConsciousnessRenderer.isHighlighted(entity)) return ConsciousnessRenderer.outlineColor(entity);
		return entity.getTeamColor();
	}

	/**
	 * The films' light (step L: cinematic/FilmLight) on what the game lights as it draws from the world itself, particles and block
	 * entities: the higher of the block light there and the film's. (The land as it is built reads its light through its region,
	 * RenderChunkRegionMixin, where Fabric's renderer reads it too; Sodium's its own way, compat/mixin/SodiumLightDataMixin.) With no film
	 * playing, one read.
	 */
	@Inject(method = "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
			at = @At("RETURN"), cancellable = true)
	private static void dth$filmLight(net.minecraft.world.level.BlockAndTintGetter level, net.minecraft.world.level.block.state.BlockState state,
									  net.minecraft.core.BlockPos pos, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Integer> cir) {
		if (level instanceof net.minecraft.client.renderer.chunk.RenderChunkRegion) return; // the land: lit as its region reads it
		int film = com.example.defyingtheheavens.client.cinematic.FilmLight.at(pos.getX(), pos.getY(), pos.getZ());
		if (film <= 0) return;
		// A solid block keeps its own (none), for these readers too (falling and moving blocks, models drawn by other renderers), as the
		// region does: smooth lighting reads a solid neighbour's nothing as "the middle's".
		if (state.isSolidRender(level, pos)) return;
		int packed = cir.getReturnValueI();
		if (net.minecraft.client.renderer.LightTexture.block(packed) < film) {
			cir.setReturnValue(net.minecraft.client.renderer.LightTexture.pack(film, net.minecraft.client.renderer.LightTexture.sky(packed)));
		}
	}

	/**
	 * A projected soul inside solid rock sees out as a spectator does: vanilla's cave culling, which would hide everything from a
	 * camera inside an opaque block, is only waived for spectators.
	 */
	@ModifyArg(method = "renderLevel", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/LevelRenderer;setupRender(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/culling/Frustum;ZZ)V"),
			index = 3)
	private boolean dth$soulSeesThroughRock(boolean spectator) {
		return spectator || ClientSoul.isOut();
	}

	/**
	 * A soul possessing a body looks out through its eyes: in first person the body itself isn't drawn (vanilla always draws
	 * what the player rides, whatever EntityRenderDispatcher#shouldRender says, so it is skipped here).
	 */
	@Inject(method = "renderEntity", at = @At("HEAD"), cancellable = true)
	private void dth$possessedBodyUnseenFromWithin(Entity entity, double camX, double camY, double camZ, float partialTick, PoseStack poseStack,
												   MultiBufferSource buffers, CallbackInfo ci) {
		if (ClientSoul.isOut() && entity.getId() == ClientSoul.host() && Minecraft.getInstance().options.getCameraType().isFirstPerson()) ci.cancel();
		// So does a player's own soul playing the puppet it is held in (PuppetPlayers); and in any view its own player isn't drawn at all,
		// the puppet its body (here too for the shaders' shadow pass, which draws entities through this method itself).
		else if (com.example.defyingtheheavens.client.ClientPuppetPilot.seenFromWithin(entity)
				|| com.example.defyingtheheavens.client.ClientPuppetPilot.hidesSelf(entity)) ci.cancel();
	}
}
