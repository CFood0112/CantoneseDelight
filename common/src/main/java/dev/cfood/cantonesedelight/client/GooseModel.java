package dev.cfood.cantonesedelight.client;

import com.mojang.blaze3d.vertex.*;
import dev.cfood.cantonesedelight.entity.GooseEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

/** Authored goose geometry and atlas, with the existing behavior animations. */
public final class GooseModel extends EntityModel<GooseEntity> {
    private final ModelPart root, head, leftWing, rightWing, leftLeg, rightLeg;
    public GooseModel() {
        root = GooseGeometry.createRoot();
        var goose = root.getChild("goose");
        var body = goose.getChild("body");
        head = body.getChild("neck").getChild("head");
        leftWing = body.getChild("left_wing");
        rightWing = body.getChild("right_wing");
        leftLeg = goose.getChild("left_leg");
        rightLeg = goose.getChild("right_leg");
    }
    @Override public void setupAnim(GooseEntity goose,float limbSwing,float limbAmount,float time,float yaw,float pitch){
        boolean warning=goose.behavior()==GooseEntity.Behavior.WARNING,attack=goose.behavior()==GooseEntity.Behavior.ATTACK,splashing=goose.isSplashing();
        head.yRot=yaw*Mth.DEG_TO_RAD;head.xRot=pitch*Mth.DEG_TO_RAD+(attack?.2F:0);
        leftLeg.xRot=Mth.cos(limbSwing*.6662F)*1.2F*limbAmount;rightLeg.xRot=Mth.cos(limbSwing*.6662F+Mth.PI)*1.2F*limbAmount;
        // Warning and attack poses keep priority; the water splash is a faster paddle-like beat.
        leftWing.zRot=warning?-.8F-Mth.sin(time*.8F)*.15F:attack?-.45F:splashing?-.55F-Mth.sin(time*1.6F)*.3F:-.05F;rightWing.zRot=-leftWing.zRot;
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer vertices,int light,int overlay,int color){
        root.render(pose,vertices,light,overlay,color);
    }
}
