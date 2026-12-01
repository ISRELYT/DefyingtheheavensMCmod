package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.TrueNameSteleBlock;
import com.example.defyingtheheavens.TrueNameSteleBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/**
 * A Master's Hall's true-name stele (the Astral brief's Part G, §8.3): once the realm's true name is known (RealmSeat's S2C corpse_seats,
 * StarSight#trueNameOf), its two words cut into the stele's face in gold, one above the other as an inscription runs, lit a little from within
 * so it reads by night; the face bare before.
 */
public class TrueNameSteleRenderer implements BlockEntityRenderer<TrueNameSteleBlockEntity> {
	/** The stele's face, out from its middle (its body 6/16 thick), and the letters' size (blocks a font pixel) and lines' heights. */
	private static final float FACE = 3f / 16 + 0.003f, SCALE = 0.016f;
	private static final float[] LINES = {1.08f, 0.78f};
	/** Gold (the Style Bible's), and the cut's shadow just behind it. */
	private static final int GOLD = 0xFFD54F, CUT = 0x3A2A08;

	private final Font font;

	public TrueNameSteleRenderer(BlockEntityRendererProvider.Context context) {
		font = context.getFont();
	}

	@Override
	public void render(TrueNameSteleBlockEntity stele, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
		String name = StarSight.trueNameOf(stele.corpse());
		if (name.isEmpty()) return;
		String[] words = name.split(" ", 2);
		Direction facing = stele.getBlockState().getValue(TrueNameSteleBlock.FACING);
		// A little light of its own, so the gold reads at night; the day's own light over it by day.
		int lit = LightTexture.pack(Math.max(LightTexture.block(light), 11), LightTexture.sky(light));
		pose.pushPose();
		pose.translate(0.5, 0, 0.5);
		pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
		for (int i = 0; i < words.length && i < LINES.length; i++) {
			String word = words[i];
			float width = font.width(word);
			// Shrunk to the face's width (12/16 of a block) if a word runs long.
			float scale = Math.min(SCALE, 0.68f / Math.max(1, width));
			for (int layer = 0; layer < 2; layer++) {
				pose.pushPose();
				pose.translate(layer == 0 ? 0.004 : 0, LINES[i] - (layer == 0 ? 0.004 : 0), FACE - (layer == 0 ? 0.001 : 0));
				pose.scale(scale, -scale, scale);
				font.drawInBatch(word, -width / 2, -font.lineHeight / 2f, layer == 0 ? CUT : GOLD, false, pose.last().pose(), buffers,
						Font.DisplayMode.POLYGON_OFFSET, 0, layer == 0 ? light : lit);
				pose.popPose();
			}
		}
		pose.popPose();
	}
}
