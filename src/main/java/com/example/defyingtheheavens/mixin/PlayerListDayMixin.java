package com.example.defyingtheheavens.mixin;

import com.example.defyingtheheavens.PlanetDay;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A player sent a world's time (as they come into it) is sent the world's own day, wherever the server thread was asking the hour from
 * (PlanetDay: a planet's land keeps its own hours where it's asked; the player's client reckons the hour where they stand from the world's,
 * and from a planet's it would reckon it twice).
 */
@Mixin(PlayerList.class)
public abstract class PlayerListDayMixin {
	@Inject(method = "sendLevelInfo", at = @At("HEAD"))
	private void dth$worldsOwnDay(ServerPlayer player, ServerLevel level, CallbackInfo ci) {
		PlanetDay.enterNowhere();
	}

	@Inject(method = "sendLevelInfo", at = @At("RETURN"))
	private void dth$worldsOwnDayDone(ServerPlayer player, ServerLevel level, CallbackInfo ci) {
		PlanetDay.leave();
	}
}
