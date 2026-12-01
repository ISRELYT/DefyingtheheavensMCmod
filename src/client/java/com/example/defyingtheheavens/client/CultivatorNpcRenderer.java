package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.Alignment;
import com.example.defyingtheheavens.CultivatorNpc;
import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.HolyLands;
import com.example.defyingtheheavens.ModLang;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import org.joml.Matrix4f;

import java.util.List;

/**
 * NPC cultivators: the player model in one of {@link CultivatorNpc#SKINS} skins, wearing whatever clothing or armor they
 * have, and always carrying a nameplate over their heads: their name ("Mo Lian", see NpcNames; or what a name tag called
 * them), their title ("[Sect Master]", "[Rogue Cultivator]") in its colour, a red health bar with the numbers on it, and
 * their path with its alignment ("Righteous (+120)"). A secluded cultivator's Concealment Barrier hides the plate unless
 * you're close. Over it all, whatever it is saying of its own accord (NpcSpeech, ClientNpcSpeech).
 */
public class CultivatorNpcRenderer extends HumanoidMobRenderer<CultivatorNpc, PlayerModel<CultivatorNpc>> {
	private static final ResourceLocation[] SKINS = new ResourceLocation[CultivatorNpc.SKINS];
	private static final double PLATE_RANGE = 48;
	private static final double CONCEALED_RANGE = 10;
	private static final int BAR_WIDTH = 50;
	private static final int BAR_HEIGHT = 9;
	/** Depth between the health bar's layers, in plate units (the plate is drawn 1/40 of a block per unit). */
	private static final float LAYER = 0.6f;
	/** What it says (NpcSpeech) wraps at this width, in plate units, and is drawn in this warm white. */
	private static final int SPEECH_WIDTH = 160;
	private static final int SPEECH_COLOR = 0xF2E8CF;

	static {
		for (int i = 0; i < SKINS.length; i++) SKINS[i] = DefyingTheHeavens.id("textures/entity/cultivator/cultivator_" + i + ".png");
	}

	public CultivatorNpcRenderer(EntityRendererProvider.Context context) {
		this(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false));
	}

	/** Drawn with {@code model} (a reflection's, glassy: MirrorReflectionRenderer). */
	protected CultivatorNpcRenderer(EntityRendererProvider.Context context, PlayerModel<CultivatorNpc> model) {
		super(context, model, 0.5f);
		addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
				new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
		addLayer(new KeeperLookLayer(this)); // a corpse realm's keeper as it's seen: the Withered's illusion, the Two-Faced's faces (Part G, G2c)
	}

	@Override
	public ResourceLocation getTextureLocation(CultivatorNpc npc) {
		return skinFor(npc);
	}

	/** Its skin: a demon's its race's (ClientBloodlines#npcLook; its beast's head and tail by BeastLayer), else its own face. */
	static ResourceLocation skinFor(CultivatorNpc npc) {
		ClientBloodlines.Look look = ClientBloodlines.npcLook(npc);
		return look != null ? ClientBloodlines.skinOf(look) : skinOf(npc.getSkin());
	}

	/** One of the cultivator skins (CultivatorNpc#getSkin). */
	static ResourceLocation skinOf(int skin) {
		return SKINS[Mth.clamp(skin, 0, SKINS.length - 1)];
	}

	/** Whether its body is drawn here: the Netherworld's dead are drawn as light on the sense layer instead (SoulRenderer). */
	protected boolean drawsBody(CultivatorNpc npc) {
		return true;
	}

	/** The plate replaces the vanilla name tag. */
	@Override
	protected boolean shouldShowName(CultivatorNpc npc) {
		return false;
	}

	@Override
	public void render(CultivatorNpc npc, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
		if (npc.isVacant()) return; // set aside while a soul uses its body: its body (the soul's player) is drawn in its likeness instead
		if (drawsBody(npc)) super.render(npc, yaw, partialTick, poseStack, buffers, light);
		Minecraft mc = Minecraft.getInstance();
		if (mc.options.hideGui || npc.isInvisible()) return;
		double distanceSqr = entityRenderDispatcher.distanceToSqr(npc);
		double range = npc.isConcealed() ? CONCEALED_RANGE : PLATE_RANGE;
		if (distanceSqr > range * range) return;
		plate(npc, poseStack, buffers, light, partialTick);
	}

	/**
	 * How high over its feet the plate floats: over its head; lower over one sitting cross-legged (so a seated crowd's plates
	 * sit beneath the one standing before them, the lecturer's), lower still over a sleeper, whose box is a flat sliver.
	 */
	protected double plateHeight(CultivatorNpc npc) {
		return npc.hasPose(Pose.SLEEPING) ? 0.9 : npc.isMeditating() ? npc.getBbHeight() - 0.2 : npc.getBbHeight() + 0.5;
	}

	/** How large its plate is: one taller than a man (the Gate's keepers) carries a larger one, read from as far as it stands. */
	protected float plateSize(CultivatorNpc npc) {
		return Mth.clamp(Mth.sqrt(npc.getScale()), 1.0f, 2.0f);
	}

	private void plate(CultivatorNpc npc, PoseStack poseStack, MultiBufferSource buffers, int light, float partialTick) {
		drawPlate(npc, npc.getHealth(), npc.getMaxHealth(), plateHeight(npc), plateSize(npc), poseStack, buffers, light, partialTick);
	}

	/**
	 * {@code npc}'s plate ({@link #plate}) over whatever is drawn at the pose's origin, {@code height} above it, with {@code health}
	 * of {@code max} on its bar: an NPC's own, or the player whose soul is in its body, drawn in its likeness (ClientBodies).
	 */
	static void drawPlate(CultivatorNpc npc, float health, float max, double height, float plateSize, PoseStack poseStack,
						  MultiBufferSource buffers, int light, float partialTick) {
		Minecraft mc = Minecraft.getInstance();
		Font font = mc.font;
		poseStack.pushPose();
		poseStack.translate(0, height, 0);
		poseStack.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
		float size = 0.025f * plateSize;
		poseStack.scale(-size, -size, size);
		Matrix4f matrix = poseStack.last().pose();
		int background = (int) (Minecraft.getInstance().options.getBackgroundOpacity(0.25f) * 255.0f) << 24;

		// The name, on top: the one it was born with, or what a name tag called it.
		Component name = npc.hasCustomName() ? npc.getCustomName() : Component.literal(npc.getPersonalName());
		float nameX = -font.width(name) / 2f;
		font.drawInBatch(name, nameX, -35, 0x20FFFFFF, false, matrix, buffers, Font.DisplayMode.SEE_THROUGH, background, light);
		font.drawInBatch(name, nameX, -35, 0xFFFFFFFF, false, matrix, buffers, Font.DisplayMode.NORMAL, 0, light);

		// What it is saying, over its name (NpcSpeech): in quotes, a line or a few, fading in and out.
		ClientNpcSpeech.Said said = ClientNpcSpeech.of(npc);
		if (said != null) {
			float fade = said.alpha(npc.level().getGameTime(), partialTick);
			Component quoted = Component.literal("“").append(said.line()).append("”").withStyle(ChatFormatting.ITALIC);
			List<FormattedCharSequence> rows = font.split(quoted, SPEECH_WIDTH);
			// The font draws an alpha below 4 fully opaque, so the fade stops just short of nothing.
			int alpha = Math.max(4, (int) (fade * 255));
			int faint = Math.max(4, alpha / 8);
			int back = (int) (Minecraft.getInstance().options.getBackgroundOpacity(0.25f) * 255.0f * fade) << 24;
			float y = -46 - (rows.size() - 1) * 10;
			for (FormattedCharSequence row : rows) {
				float x = -font.width(row) / 2f;
				font.drawInBatch(row, x, y, faint << 24 | 0xFFFFFF, false, matrix, buffers, Font.DisplayMode.SEE_THROUGH, back, light);
				font.drawInBatch(row, x, y, alpha << 24 | SPEECH_COLOR, false, matrix, buffers, Font.DisplayMode.NORMAL, 0, light);
				y += 10;
			}
		}

		// The title, in its colour (a gate guard's post rather than its rank).
		Component title = Component.translatable(ModLang.NPC_TITLE_BRACKETS,
				npc.isGateGuard() ? Component.translatable(ModLang.NPC_GATE_GUARD)
						: npc.getTitle().getDisplayName(npc.isDemon(), HolyLands.isHolyLand(npc.level().dimension()),
								com.example.defyingtheheavens.ImmortalSects.isImmortalSect(npc.level().dimension())));
		int titleColor = 0xFF000000 | npc.getTitle().getColor();
		float tx = -font.width(title) / 2f;
		font.drawInBatch(title, tx, -24, 0x20FFFFFF, false, matrix, buffers, Font.DisplayMode.SEE_THROUGH, background, light);
		font.drawInBatch(title, tx, -24, titleColor, false, matrix, buffers, Font.DisplayMode.NORMAL, 0, light);

		// The health bar: a gold frame, a dark track, the red of what's left, the numbers over it. Each layer sits a whole
		// LAYER in front of the one behind (in plate units, 1/40 block): any closer and the depth buffer can't tell them
		// apart at a distance, so the numbers flicker through the red and the font's own shadow shows as a second copy.
		health = Math.max(0, health);
		max = Math.max(1, max);
		float x0 = -BAR_WIDTH / 2f, y0 = -13.5f;
		float fill = BAR_WIDTH * Math.min(1, health / max);
		VertexConsumer quads = buffers.getBuffer(RenderType.textBackground());
		quad(quads, matrix, x0 - 1, y0 - 1, x0 + BAR_WIDTH + 1, y0 + BAR_HEIGHT + 1, 0, 0xC0B8860B, light);
		quad(quads, matrix, x0, y0, x0 + BAR_WIDTH, y0 + BAR_HEIGHT, -LAYER, 0xE0200A0A, light);
		quad(quads, matrix, x0, y0, x0 + fill, y0 + BAR_HEIGHT, -2 * LAYER, 0xF0C0262B, light);
		quad(quads, matrix, x0, y0, x0 + fill, y0 + 2, -3 * LAYER, 0xF0E8585C, light);
		Component numbers = Component.literal(Mth.ceil(health) + " / " + Mth.ceil(max));
		float nx = -font.width(numbers) / 2f;
		poseStack.pushPose();
		// A dark shadow one pixel down and right, then the white numbers in front of it.
		poseStack.translate(0, 0, -4 * LAYER);
		font.drawInBatch(numbers, nx + 1, y0 + 2, 0xFF3A0A0C, false, poseStack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
		poseStack.translate(0, 0, -LAYER);
		font.drawInBatch(numbers, nx, y0 + 1, 0xFFFFFFFF, false, poseStack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
		poseStack.popPose();

		// The path.
		Component path = Alignment.describe(npc.getAlignment());
		float px = -font.width(path) / 2f;
		font.drawInBatch(path, px, -2, 0xFFFFFFFF, false, matrix, buffers, Font.DisplayMode.NORMAL, background, light);
		poseStack.popPose();
	}

	/** A flat rectangle, both windings, so it shows whichever way the culling of the render type runs. */
	private static void quad(VertexConsumer buffer, Matrix4f matrix, float x0, float y0, float x1, float y1, float z, int argb, int light) {
		int a = argb >>> 24, r = argb >> 16 & 0xFF, g = argb >> 8 & 0xFF, b = argb & 0xFF;
		buffer.vertex(matrix, x0, y0, z).color(r, g, b, a).uv2(light).endVertex();
		buffer.vertex(matrix, x0, y1, z).color(r, g, b, a).uv2(light).endVertex();
		buffer.vertex(matrix, x1, y1, z).color(r, g, b, a).uv2(light).endVertex();
		buffer.vertex(matrix, x1, y0, z).color(r, g, b, a).uv2(light).endVertex();
		buffer.vertex(matrix, x1, y0, z).color(r, g, b, a).uv2(light).endVertex();
		buffer.vertex(matrix, x1, y1, z).color(r, g, b, a).uv2(light).endVertex();
		buffer.vertex(matrix, x0, y1, z).color(r, g, b, a).uv2(light).endVertex();
		buffer.vertex(matrix, x0, y0, z).color(r, g, b, a).uv2(light).endVertex();
	}
}
