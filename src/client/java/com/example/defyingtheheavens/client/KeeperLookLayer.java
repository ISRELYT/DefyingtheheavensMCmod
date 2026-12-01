package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.CultivatorNpc;
import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.PlayerCultivation;
import com.example.defyingtheheavens.Realm;
import com.example.defyingtheheavens.SacredKeepers;
import com.example.defyingtheheavens.Stage;
import com.example.defyingtheheavens.TwoPaths;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * A corpse realm's NPC keeper as it's seen (Part G's G2c; SacredKeepers#LOOK_*, synced on CultivatorNpc#keeperLook), laid over it on a body a
 * little larger than its robes (they're drawn as armour over the body):
 * <ul>
 *   <li><b>The Withered:</b> to one below Void Shattering, radiant (Radiance: the look the user took for every Sacred Vessel and above
 *   on 2026-12-01; its NPCs at that weight are drawn so here too); to a Void Shattering or stronger, what's beneath: washed ash-grey, cracked over its face, a dark red gash across its
 *   chest, cracks down its arms and legs (the brief §8.2: seeing through it proves one of that weight).</li>
 *   <li><b>The Two-Faced:</b> its face by the mind that wakes: the gracious one's closed eyes, gentle smile and jade brow-mark on a jade wash;
 *   the dangerous one's red slit eyes, hard brows, frown and crimson stripes on a crimson wash.</li>
 * </ul>
 * Checkpoint G's first visual review: the first take's tints alone read as a flat tinted statue and a flat coloured head, the two faces the
 * same; hence the aura, the wounds and the faces' own features.
 */
public class KeeperLookLayer extends RenderLayer<CultivatorNpc, PlayerModel<CultivatorNpc>> {
	/** One of this weight sees through the Withered's illusion. */
	static final int SEES_THROUGH = PlayerCultivation.rank(Realm.VOID_SHATTERING, Stage.EARLY);
	/** Plain white (a wash of one colour when tinted); the Withered's wounds; the Two-Faced's faces (64 x 32, the body's own layout). */
	private static final ResourceLocation WASH = DefyingTheHeavens.id("textures/entity/keeper_wash.png"),
			WOUNDS = DefyingTheHeavens.id("textures/entity/keeper_wounds.png"),
			GRACIOUS = DefyingTheHeavens.id("textures/entity/keeper_face_gracious.png"),
			DANGEROUS = DefyingTheHeavens.id("textures/entity/keeper_face_dangerous.png");

	/** The body a little larger than its clothes (the washes, the faces). */
	private final HumanoidModel<CultivatorNpc> veil = new HumanoidModel<>(LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(1.15f), 0), 64, 32).bakeRoot());

	public KeeperLookLayer(RenderLayerParent<CultivatorNpc, PlayerModel<CultivatorNpc>> parent) {
		super(parent);
	}

	/** Whether this client's player sees through the Withered's illusion. */
	static boolean seesThrough() {
		return Radiance.seesThrough();
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int light, CultivatorNpc npc, float limbSwing, float limbSwingAmount, float partialTick,
					   float ageInTicks, float netHeadYaw, float headPitch) {
		int look = npc.keeperLook();
		if (npc.isInvisible()) return;
		PlayerModel<CultivatorNpc> model = getParentModel();
		// Any Sacred Vessel or above, to one below Void Shattering: the radiance of the great (Radiance; the user's ask, 2026-12-01).
		boolean radiant = Radiance.radiant(npc);
		if (look == SacredKeepers.LOOK_NONE || look == SacredKeepers.LOOK_KEEPER) {
			if (radiant) Radiance.draw(pose, buffers, light, model, npc, ageInTicks);
			return;
		}
		model.copyPropertiesTo(veil); // its pose: sat, its arms, its head's turn
		veil.setAllVisible(true);
		int overlay = OverlayTexture.NO_OVERLAY;
		if (look == SacredKeepers.LOOK_WITHERED) {
			if (seesThrough()) {
				// Beneath: ash-grey, the colour gone out of it, its wounds over it; lit as it stands.
				veil.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(WASH)), light, overlay, 0.52f, 0.52f, 0.49f, 0.62f);
				veil.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(WOUNDS)), light, overlay, 1, 1, 1, 1);
			} else {
				// The illusion: the radiance (its look the user took for all the great, 2026-12-01), whatever its rank shows.
				Radiance.draw(pose, buffers, light, model, npc, ageInTicks);
			}
			return;
		}
		// The Two-Faced, gilded first where it's radiant: its face, the mind that wakes, shows over the gold all the same.
		if (radiant) Radiance.draw(pose, buffers, light, model, npc, ageInTicks);
		// The Two-Faced: its head washed in the colour of the mind that wakes, that mind's face over it.
		boolean dangerous = look == SacredKeepers.LOOK_DANGEROUS;
		float r = dangerous ? 0.8f : 0.45f, g = dangerous ? 0.08f : 0.9f, b = dangerous ? 0.16f : 0.7f;
		veil.head.render(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(WASH)), LightTexture.FULL_BRIGHT, overlay, r, g, b, 0.32f);
		veil.head.render(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(dangerous ? DANGEROUS : GRACIOUS)), LightTexture.FULL_BRIGHT, overlay, 1, 1, 1, 1);
	}
}
