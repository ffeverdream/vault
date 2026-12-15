package dev.vault.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** A band around the head with a small knot and two tails at the back. */
public final class BandanaModel extends EntityModel<AvatarRenderState> {
	public BandanaModel(ModelPart root) {
		super(root);
	}

	public static LayerDefinition layer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild(PartNames.HEAD,
				CubeListBuilder.create()
						// the band around the forehead
						.texOffs(0, 0).addBox(-4f, -6f, -4f, 8f, 2f, 8f, new CubeDeformation(0.55f))
						// knot and two tails at the back of the head
						.texOffs(16, 12).addBox(-1f, -6f, 4f, 2f, 2f, 1f, new CubeDeformation(0.6f))
						.texOffs(0, 12).addBox(-2.5f, -5f, 4.2f, 2f, 4f, 1f, new CubeDeformation(0.1f))
						.texOffs(8, 12).addBox(0.5f, -4.5f, 4.2f, 2f, 5f, 1f, new CubeDeformation(0.1f)),
				PartPose.ZERO);

		// The other body parts stay empty. They exist so the head pose can be copied from the player model.
		for (String name : new String[] {
				PartNames.HAT, PartNames.BODY, PartNames.LEFT_ARM, PartNames.RIGHT_ARM,
				PartNames.LEFT_LEG, PartNames.RIGHT_LEG}) {
			root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		}
		return LayerDefinition.create(mesh, 64, 32);
	}
}
