package com.example.defyingtheheavens.mixin;

import com.example.defyingtheheavens.ModDimensions;
import com.example.defyingtheheavens.PlanetDay;
import com.example.defyingtheheavens.PlanetSleep;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

/**
 * An entity ticking on a planet's land (and each passenger it carries) asks the hour where it is (PlanetDay#enter): its goals and brain,
 * its burning in the sun, a villager's day, a sect disciple's, all by the planet's own hour there. Each of the level's ticks begins with
 * no place held (PlanetDay#reset). Its sleepers sleep by their own planet (PlanetSleep).
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelDayMixin {
	@Inject(method = "tick", at = @At("HEAD"))
	private void dth$noPlaceYet(BooleanSupplier hasTime, CallbackInfo ci) {
		PlanetDay.reset();
	}

	@Inject(method = "tickNonPassenger", at = @At("HEAD"))
	private void dth$hourOfEntity(Entity entity, CallbackInfo ci) {
		if (ModDimensions.hasOwnHours(((ServerLevel) (Object) this).dimension())) PlanetDay.enter(entity.getX(), entity.getZ());
	}

	@Inject(method = "tickNonPassenger", at = @At("RETURN"))
	private void dth$hourOfEntityDone(Entity entity, CallbackInfo ci) {
		if (ModDimensions.hasOwnHours(((ServerLevel) (Object) this).dimension())) PlanetDay.leave();
	}

	@Inject(method = "tickPassenger", at = @At("HEAD"))
	private void dth$hourOfPassenger(Entity vehicle, Entity passenger, CallbackInfo ci) {
		if (ModDimensions.hasOwnHours(((ServerLevel) (Object) this).dimension())) PlanetDay.enter(passenger.getX(), passenger.getZ());
	}

	@Inject(method = "tickPassenger", at = @At("RETURN"))
	private void dth$hourOfPassengerDone(Entity vehicle, Entity passenger, CallbackInfo ci) {
		if (ModDimensions.hasOwnHours(((ServerLevel) (Object) this).dimension())) PlanetDay.leave();
	}

	/**
	 * On the planets' lands vanilla's tally of sleepers (one for the whole level, every planet's players in it) is never kept, so its
	 * sleep never sets the level's clock there (a no-op: it keeps the Overworld's) nor wakes every planet's sleepers at once; each planet
	 * keeps its own (PlanetSleep#update).
	 */
	@Inject(method = "updateSleepingPlayerList", at = @At("HEAD"), cancellable = true)
	private void dth$eachPlanetsSleepers(CallbackInfo ci) {
		ServerLevel self = (ServerLevel) (Object) this;
		if (!ModDimensions.isPlanetSurface(self.dimension())) return;
		PlanetSleep.update(self);
		ci.cancel();
	}

	/** Where vanilla reckons its level's sleep each tick, each planet's sleepers skip their own planet's night (PlanetSleep#tick). */
	@Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/SleepStatus;areEnoughSleeping(I)Z"))
	private void dth$eachPlanetsNight(BooleanSupplier hasTime, CallbackInfo ci) {
		ServerLevel self = (ServerLevel) (Object) this;
		if (ModDimensions.isPlanetSurface(self.dimension())) PlanetSleep.tick(self);
	}
}
