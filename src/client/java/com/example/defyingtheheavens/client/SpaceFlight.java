package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.ModDimensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

/**
 * Flying in space goes where one looks (the user's ask, 2026-11-24, with space become a ball round home: a star overhead no harder to
 * reach than one ahead). Vanilla's flight moves one across by the look's turn alone, and up and down by jump and sneak at less than half
 * its speed across; here forward and back go along the look itself, up or down as it points, strafing goes level to either side, and
 * jump and sneak still go straight up and down, every way as fast as the rest. The pace is vanilla's own (the flying speed, twice it
 * sprinting, kept 0.91 of a tick to the next as vanilla's air keeps it), only turned, so the swift's speeds (AstralRealm#spaceSpeed) and
 * the server's checks on them (QiFlight#reachAt) are the same as level flight's always were (MeteorFlightMixin calls it).
 */
public final class SpaceFlight {
	/** What a flier keeps of its speed from one tick to the next: vanilla's air (LivingEntity#travel). */
	private static final double AIR = 0.91;

	/** Whether {@code player} flies space's way this tick: in space, flying, riding nothing, not spectating (a spectator flies as vanilla). */
	public static boolean active(LocalPlayer player) {
		return ModDimensions.isSpace(player.level().dimension()) && player.getAbilities().flying && !player.isPassenger() && !player.isSpectator();
	}

	/**
	 * {@code player}'s flight this tick, in vanilla's Player#travel's place ({@code input}: its strafe, up and forward, as vanilla takes
	 * them): true if it was flown here, false to leave it to vanilla.
	 */
	public static boolean travel(LocalPlayer player, Vec3 input) {
		if (!active(player)) return false;
		float speed = player.getAbilities().getFlyingSpeed();
		int up = (player.input.jumping ? 1 : 0) - (player.input.shiftKeyDown ? 1 : 0);
		Vec3 v = player.getDeltaMovement();
		// Vanilla's own push up or down for jump and sneak this tick (LocalPlayer#aiStep: three times the flying speed, for the one whose
		// view it is) taken back out: here they go with the rest, at its pace.
		if (Minecraft.getInstance().getCameraEntity() == player) v = v.subtract(0, up * speed * 3.0f, 0);
		double yaw = player.getYRot() * Mth.DEG_TO_RAD;
		Vec3 left = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
		Vec3 wish = player.getViewVector(1.0f).scale(input.z).add(left.scale(input.x)).add(0, up, 0);
		if (wish.lengthSqr() > 1) wish = wish.normalize();
		v = v.add(wish.scale(player.isSprinting() ? speed * 2 : speed));
		player.setDeltaMovement(v);
		player.move(MoverType.SELF, v);
		player.setDeltaMovement(player.getDeltaMovement().scale(AIR));
		player.resetFallDistance();
		if (player.isFallFlying()) player.stopFallFlying();
		player.calculateEntityAnimation(false);
		return true;
	}

	private SpaceFlight() {}
}
