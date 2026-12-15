package dev.vault.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;

/** Draws the Starlit Bandana on your own head. */
public final class BandanaLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private static final Identifier TEXTURE =
			Identifier.fromNamespaceAndPath(Cosmetics.MOD_ID, "textures/bandana/starlit.png");

	private final BandanaModel model;

	public BandanaLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, BandanaModel model) {
		super(parent);
		this.model = model;
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector nodeCollector, int light,
			AvatarRenderState state, float limbAngle, float limbDistance) {
		Minecraft mc = Minecraft.getInstance();
		if (!VaultConfig.get().bandana || mc.player == null || !Cosmetics.isLocalPlayer(state)) {
			return;
		}
		ArmorRenderer.submitTransformCopyingModel(this.getParentModel(), state, this.model, state, false,
				nodeCollector.order(0), poseStack, RenderTypes.armorCutoutNoCull(TEXTURE),
				light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
	}
}
