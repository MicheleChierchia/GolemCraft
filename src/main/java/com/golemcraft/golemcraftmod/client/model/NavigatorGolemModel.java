package com.golemcraft.golemcraftmod.client.model;

import com.golemcraft.golemcraftmod.client.renderer.BaseGolemRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class NavigatorGolemModel extends BaseGolemModel {

    public NavigatorGolemModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createNavigatorBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -5.0F, -5.0F, 8.0F, 5.0F, 10.0F)
                .texOffs(56, 0).addBox(-1.0F, -3.0F, -7.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(0, 38).addBox(-4.0F, -5.2F, -5.0F, 8.0F, 2.2F, 10.0F, new CubeDeformation(0.25F))
                .texOffs(26, 38).addBox(-1.5F, -4.5F, 5.0F, 3.0F, 2.0F, 1.5F)
                .texOffs(26, 42).addBox(-2.0F, -3.2F, 5.3F, 1.5F, 3.0F, 1.0F)
                .texOffs(32, 42).addBox(0.5F, -3.2F, 5.3F, 1.5F, 2.5F, 1.0F),
                PartPose.offset(0.0F, 13.0F, 0.0F));

        partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 6.0F, 6.0F),
                PartPose.offset(0.0F, 13.0F, 0.0F));

        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 10.0F, 4.0F),
                PartPose.offset(-5.5F, 13.0F, 0.0F));

        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(50, 16).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 6.5F, 4.0F)
                .texOffs(36, 38).addBox(-1.5F, 6.5F, -1.5F, 3.0F, 1.0F, 3.0F)
                .texOffs(48, 38).addBox(-0.5F, 7.5F, -0.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(52, 38).addBox(-0.5F, 9.5F, -2.0F, 1.0F, 1.0F, 2.5F)
                .texOffs(52, 42).addBox(-0.5F, 8.0F, -2.0F, 1.0F, 1.5F, 1.0F),
                PartPose.offset(5.5F, 13.0F, 0.0F));

        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(-2.0F, 19.0F, 0.0F));

        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(16, 27).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(2.0F, 19.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(BaseGolemRenderState state) {
        super.setupAnim(state);
        if (!state.rightHandItemState.isEmpty()) {
            this.rightArm.xRot = -0.85F;
            this.rightArm.yRot = -0.1F;
        }
    }
}
