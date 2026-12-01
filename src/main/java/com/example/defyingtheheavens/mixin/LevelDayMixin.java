package com.example.defyingtheheavens.mixin;

import com.example.defyingtheheavens.ModDimensions;
import com.example.defyingtheheavens.PlanetDay;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A planet's land keeps the hour where it is asked (PlanetDay, the user's word 2026-11-28: the planets turn): its day time, its day and
 * night and its sky's darkness by the place of whatever is ticking (the server: an entity, a player, a block entity) or by the eye (the
 * client), and its light by the block asked about. Every other realm, and a planet's land asked from nowhere in it (a command, the level's
 * own tick), keeps the Overworld's.
 * Vanilla's own reckonings build on these: Level#getTimeOfDay and the sun's angle on dayTime, a mob's burning and a bed on isDay, the
 * dark a monster spawns in on getMaxLocalRawBrightness, the client's light and sky on getTimeOfDay.
 */
@Mixin(Level.class)
public abstract class LevelDayMixin implements LevelAccessor {
	@ModifyReturnValue(method = "getDayTime", at = @At("RETURN"))
	private long dth$dayTimeHere(long own) {
		return PlanetDay.dayTimeHere((Level) (Object) this, own);
	}

	@ModifyReturnValue(method = "getSkyDarken", at = @At("RETURN"))
	private int dth$darkHere(int own) {
		int here = PlanetDay.skyDarkenHere((Level) (Object) this);
		return here >= 0 ? here : own;
	}

	@ModifyReturnValue(method = "isDay", at = @At("RETURN"))
	private boolean dth$dayHere(boolean own) {
		int here = PlanetDay.skyDarkenHere((Level) (Object) this);
		return here >= 0 ? !this.dimensionType().hasFixedTime() && here < 4 : own;
	}

	/** A block entity ticking on a planet's land asks the hour where it stands (PlanetDay#enter): a hive's bees, a daylight detector. */
	@WrapOperation(method = "tickBlockEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/TickingBlockEntity;tick()V"))
	private void dth$hourOfBlockEntity(TickingBlockEntity ticking, Operation<Void> original) {
		Level self = (Level) (Object) this;
		if (self.isClientSide || !ModDimensions.hasOwnHours(self.dimension())) {
			original.call(ticking);
			return;
		}
		BlockPos pos = ticking.getPos();
		PlanetDay.enter(pos.getX() + 0.5, pos.getZ() + 0.5);
		try {
			original.call(ticking);
		} finally {
			PlanetDay.leave();
		}
	}

	/** The day time the hour is reckoned by (LevelAccessor's own reads the level's): where it's asked now, on a planet's land. */
	@Override
	public long dayTime() {
		return PlanetDay.dayTimeHere((Level) (Object) this, this.getLevelData().getDayTime());
	}

	/** The light at {@code pos} as the sky's darkness is there (LevelReader's own takes the level's): a planet's land's own hour at the block. */
	@Override
	public int getMaxLocalRawBrightness(BlockPos pos) {
		return this.getMaxLocalRawBrightness(pos, PlanetDay.skyDarkenAt((Level) (Object) this, pos));
	}
}
