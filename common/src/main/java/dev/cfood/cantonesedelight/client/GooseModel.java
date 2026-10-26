package dev.cfood.cantonesedelight.client;

import com.mojang.blaze3d.vertex.*;
import dev.cfood.cantonesedelight.entity.GooseEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

/** Code-native development art: long neck, white body, orange bill/feet and black eyes. */
public final class GooseModel extends EntityModel<GooseEntity> {
    private final ModelPart body,head,beak,eyes,leftWing,rightWing,leftLeg,rightLeg;
    public GooseModel(){
        var mesh=new MeshDefinition();var root=mesh.getRoot();
        root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(0,0).addBox(-4,-4,-6,8,8,12),PartPose.offset(0,13,1));
        root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(0,0).addBox(-2,-2,-2,4,4,4).addBox(-1.5F,0,-1.5F,3,8,3),PartPose.offset(0,3,-4));
        root.addOrReplaceChild("beak",CubeListBuilder.create().texOffs(0,0).addBox(-1.5F,-.25F,-4,3,1.5F,2.5F),PartPose.offset(0,3,-4));
        root.addOrReplaceChild("eyes",CubeListBuilder.create().texOffs(0,0).addBox(-2.05F,-1.25F,-1.25F,.15F,.75F,.75F).addBox(1.9F,-1.25F,-1.25F,.15F,.75F,.75F),PartPose.offset(0,3,-4));
        root.addOrReplaceChild("left_wing",CubeListBuilder.create().texOffs(0,0).addBox(0,0,-4,1,6,9),PartPose.offset(4,10,1));
        root.addOrReplaceChild("right_wing",CubeListBuilder.create().texOffs(0,0).addBox(-1,0,-4,1,6,9),PartPose.offset(-4,10,1));
        root.addOrReplaceChild("left_leg",CubeListBuilder.create().texOffs(0,0).addBox(-.75F,0,-.75F,1.5F,6,1.5F).addBox(-1.5F,5,-3,3,1,4),PartPose.offset(2,18,1));
        root.addOrReplaceChild("right_leg",CubeListBuilder.create().texOffs(0,0).addBox(-.75F,0,-.75F,1.5F,6,1.5F).addBox(-1.5F,5,-3,3,1,4),PartPose.offset(-2,18,1));
        var baked=LayerDefinition.create(mesh,16,16).bakeRoot();body=baked.getChild("body");head=baked.getChild("head");beak=baked.getChild("beak");eyes=baked.getChild("eyes");leftWing=baked.getChild("left_wing");rightWing=baked.getChild("right_wing");leftLeg=baked.getChild("left_leg");rightLeg=baked.getChild("right_leg");
    }
    @Override public void setupAnim(GooseEntity goose,float limbSwing,float limbAmount,float time,float yaw,float pitch){
        boolean warning=goose.behavior()==GooseEntity.Behavior.WARNING,attack=goose.behavior()==GooseEntity.Behavior.ATTACK;
        head.yRot=yaw*Mth.DEG_TO_RAD;head.xRot=pitch*Mth.DEG_TO_RAD+(attack?.2F:0);beak.copyFrom(head);eyes.copyFrom(head);
        leftLeg.xRot=Mth.cos(limbSwing*.6662F)*1.2F*limbAmount;rightLeg.xRot=Mth.cos(limbSwing*.6662F+Mth.PI)*1.2F*limbAmount;
        leftWing.zRot=warning?-.8F-Mth.sin(time*.8F)*.15F:attack?-.45F:-.05F;rightWing.zRot=-leftWing.zRot;
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer vertices,int light,int overlay,int color){
        for(var part:new ModelPart[]{body,head,leftWing,rightWing})part.render(pose,vertices,light,overlay,color);
        for(var part:new ModelPart[]{beak,leftLeg,rightLeg})part.render(pose,vertices,light,overlay,0xFFFFA43A);
        eyes.render(pose,vertices,light,overlay,0xFF202020);
    }
}
