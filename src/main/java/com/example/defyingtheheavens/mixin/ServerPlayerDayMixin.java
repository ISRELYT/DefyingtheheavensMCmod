package com.example.defyingtheheavens.mixin;

import com.example.defyingtheheavens.ModDimensions;
import com.example.defyingtheheavens.PlanetDay;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A player on a planet's land asks the hour where they are (PlanetDay#enter) as they tick (their waking at day: Player#tick) and as they go
 * to bed (sleeping only in the night there: ServerPlayer#startSleepInBed). They tick from their connection, not the level's entity ticks.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerDayMixin {
	/** How many places this player holds now (their tick, their going to bed): each let go as it ends, whatever realm they end it in. */
	@Unique
	private int dth$placesHeld;

	@Unique
	private void dth$hold(double x, double z) {
		ServerPlayer self = (ServerPlayer) (Object) this;
		if (!ModDimensions.hasOwnHours(self.level().dimension())) return;
		PlanetDay.enter(x, z);
		dth$placesHeld++;
	}

	@Unique
	private void dth$letGo() {
		if (dth$placesHeld <= 0) return;
		dth$placesHeld--;
		PlanetDay.leave();
	}

	@Inject(method = "doTick", at = @At("HEAD"))
	private void dth$hourOfTick(CallbackInfo ci) {
		ServerPlayer self = (ServerPlayer) (Object) this;
		dth$hold(self.getX(), self.getZ());
	}

	@Inject(method = "doTick", at = @At("RETURN"))
	private void dth$hourOfTickDone(CallbackInfo ci) {
		dth$letGo();
	}

	@Inject(method = "startSleepInBed", at = @At("HEAD"))
	private void dth$hourOfBed(BlockPos pos, CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> cir) {
		dth$hold(pos.getX() + 0.5, pos.getZ() + 0.5);
	}

	@Inject(method = "startSleepInBed", at = @At("RETURN"))
	private void dth$hourOfBedDone(BlockPos pos, CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> cir) {
		dth$letGo();
	}
}
