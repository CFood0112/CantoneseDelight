package dev.cfood.cantonesedelight.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Generated from models/blockbench/goose.bbmodel by tools/Export-GooseModel.cjs. */
final class GooseGeometry {
    private GooseGeometry() {}
    static ModelPart createRoot() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var goose = root.addOrReplaceChild("goose", CubeListBuilder.create(), PartPose.offset(0F, 24F, 0F));
        var body = goose.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).mirror(false).addBox(-4F, -4F, -4F, 8F, 8F, 10F).texOffs(40, 0).mirror(false).addBox(-3F, -5F, -6F, 6F, 7F, 2F).texOffs(40, 10).mirror(false).addBox(-3F, -3F, 6F, 6F, 6F, 2F), PartPose.offset(0F, -7F, 1F));
        var tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 20).mirror(false).addBox(-2F, -2F, 0F, 4F, 2F, 3F), PartPose.offset(0F, -2F, 7F));
        var neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(16, 20).mirror(false).addBox(-1F, -9F, -1F, 2F, 9F, 2F), PartPose.offset(0F, -3F, -4F));
        var head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(40, 20).mirror(false).addBox(-1.5F, -2F, -2F, 3F, 3F, 3F), PartPose.offset(0F, -9F, 0F));
        var beak = head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(0, 32).mirror(false).addBox(-1F, -0.5F, -2F, 2F, 1F, 2F), PartPose.offset(0F, 0F, -2F));
        var left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(14, 32).mirror(false).addBox(0F, -1F, 0F, 1F, 6F, 8F).texOffs(38, 32).mirror(false).addBox(0F, 2F, 8F, 1F, 3F, 2F), PartPose.offset(4F, -3F, -2F));
        var right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(14, 32).mirror(true).addBox(-1F, -1F, 0F, 1F, 6F, 8F).texOffs(38, 32).mirror(true).addBox(-1F, 2F, 8F, 1F, 3F, 2F), PartPose.offset(-4F, -3F, -2F));
        var left_leg = goose.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(50, 32).mirror(false).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F).texOffs(0, 48).mirror(false).addBox(-1.5F, 2F, -3F, 3F, 1F, 4F), PartPose.offset(2F, -3F, 1F));
        var right_leg = goose.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(50, 32).mirror(false).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F).texOffs(0, 48).mirror(false).addBox(-1.5F, 2F, -3F, 3F, 1F, 4F), PartPose.offset(-2F, -3F, 1F));
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }
}
