package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.KeeperPowers;
import com.example.defyingtheheavens.ModDimensions;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;

/**
 * A corpse realm keeper's powers, the client's side (KeeperPowers, Part G's G2d):
 * <ul>
 *   <li>one's sky (S2C keeper_sky): whether one holds a Seat (the powers awaken on the Abilities tab and the wheel), the weather of the land
 *   one stands on (rain or a storm drawn over it, the server's own weather untouched; the corpse realms share one world), and its light
 *   forbidden (CorpseSky draws no universe through the shield);</li>
 *   <li>a screen to open (S2C keeper_open): the Seat screen's map in step mode, or chat with {@code /astral seat broadcast } written in;</li>
 *   <li>a flash across the sky (S2C keeper_flash): a broadcast's, a storm's.</li>
 * </ul>
 */
public final class KeeperSkyClient {
	/** The land's weather (-1: the world's own; KeeperPowers#CLEAR, #RAIN, #STORM) and its light forbidden, as last sent. */
	private static int weather = -1;
	private static boolean lightless;
	/** The rain and thunder the world had before the land's weather was laid over it (restored as it lifts); -1: not laid. */
	private static float rainBefore = -1, thunderBefore;
	/** The Seat screen's next opening is in step mode. */
	static boolean stepNext;
	/** A broadcast's white over the view: its ticks, how white at first, the ticks left. */
	private static final int WHITE_TICKS = 10;
	private static final float WHITE_MOST = 0.3f; // (the second review: at half white the view read washed out, the words dark on grey)
	private static int whiteLeft;

	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(KeeperPowers.SKY, (client, handler, buf, sender) -> {
			boolean bound = buf.readBoolean();
			int w = buf.readByte();
			boolean dark = buf.readBoolean();
			BlockPos hallAt = buf.readBoolean() ? buf.readBlockPos() : null;
			boolean kept = hallAt != null && buf.readBoolean();
			client.execute(() -> {
				ClientCultivationData.get().setSeatBound(bound);
				weather = w;
				lightless = dark;
				HallBarrier.set(hallAt, kept);
			});
		});
		ClientPlayNetworking.registerGlobalReceiver(KeeperPowers.OPEN, (client, handler, buf, sender) -> {
			int what = buf.readByte();
			client.execute(() -> {
				if (what == KeeperPowers.OPEN_BROADCAST) {
					client.setScreen(new ChatScreen("/astral seat broadcast "));
				} else if (client.screen instanceof SeatScreen screen) {
					screen.stepMode();
				} else {
					stepNext = true;
				}
			});
		});
		ClientPlayNetworking.registerGlobalReceiver(KeeperPowers.FLASH, (client, handler, buf, sender) -> {
			int what = buf.readByte();
			client.execute(() -> {
				if (client.level == null) return;
				client.level.setSkyFlashTime(what == KeeperPowers.FLASH_BROADCAST ? 4 : 2);
				// A broadcast's flash fills the whole view a moment, white fading out (Checkpoint G's first visual review: the sky's flash
				// alone read as nothing on a day sky).
				if (what == KeeperPowers.FLASH_BROADCAST && !client.options.hideLightningFlash().get()) whiteLeft = WHITE_TICKS;
				if (client.player != null) client.player.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.4f, 1.3f);
			});
		});
		ClientTickEvents.END_CLIENT_TICK.register(KeeperSkyClient::tick);
		WorldRenderEvents.AFTER_ENTITIES.register(HallBarrier::render);
		Radiance.register(); // the great's radiance: its players' list, their layer, the light they cast
		HudRenderCallback.EVENT.register((graphics, partialTick) -> {
			if (whiteLeft <= 0) return;
			float left = Math.max(0, whiteLeft - partialTick) / WHITE_TICKS;
			int alpha = (int) (WHITE_MOST * left * left * 255);
			if (alpha > 0) graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), alpha << 24 | 0xFFF6E0);
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
			whiteLeft = 0;
			HallBarrier.set(null, false);
			weather = -1;
			lightless = false;
			rainBefore = -1;
			stepNext = false;
		}));
	}

	/** Whether the land one stands on has its light forbidden now (CorpseSky). */
	public static boolean lightless() {
		return lightless;
	}

	/** The land's weather laid over the world's each tick while one is on it; the world's own back once it lifts. */
	private static void tick(Minecraft mc) {
		if (whiteLeft > 0) whiteLeft--;
		ClientLevel level = mc.level;
		if (level == null) return;
		boolean laid = weather >= 0 && ModDimensions.isCorpseRealm(level.dimension());
		if (laid) {
			if (rainBefore < 0) {
				rainBefore = level.getRainLevel(1);
				thunderBefore = level.getThunderLevel(1);
			}
			float rain = weather >= KeeperPowers.RAIN ? 1 : 0, thunder = weather == KeeperPowers.STORM ? 1 : 0;
			// Eased toward it, as the world's own weather comes and goes.
			level.setRainLevel(approach(level.getRainLevel(1), rain));
			level.setThunderLevel(approach(level.getThunderLevel(1), thunder));
		} else if (rainBefore >= 0) {
			level.setRainLevel(rainBefore);
			level.setThunderLevel(thunderBefore);
			rainBefore = -1;
		}
	}

	private static float approach(float now, float to) {
		return now < to ? Math.min(to, now + 0.02f) : Math.max(to, now - 0.02f);
	}

	private KeeperSkyClient() {}
}
