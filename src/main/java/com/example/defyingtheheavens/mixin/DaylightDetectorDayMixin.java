package com.example.defyingtheheavens.mixin;

import com.example.defyingtheheavens.ModDimensions;
import com.example.defyingtheheavens.PlanetDay;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A daylight detector on a planet's land reads the sky by the planet's own hour where it stands (PlanetDay#enter). */
@Mixin(DaylightDetectorBlock.class)
public abstract class DaylightDetectorDayMixin {
	@Inject(method = "updateSignalStrength", at = @At("HEAD"))
	private static void dth$hourOfDetector(BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
		if (ModDimensions.hasOwnHours(level.dimension())) PlanetDay.enter(pos.getX() + 0.5, pos.getZ() + 0.5);
	}

	@Inject(method = "updateSignalStrength", at = @At("RETURN"))
	private static void dth$hourOfDetectorDone(BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
		if (ModDimensions.hasOwnHours(level.dimension())) PlanetDay.leave();
	}
}
