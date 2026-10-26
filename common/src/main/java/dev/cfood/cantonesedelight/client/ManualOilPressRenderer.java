package dev.cfood.cantonesedelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.resources.ResourceLocation;

/** Only moving metal parts; the body and inventory item keep ordinary baked models. */
public final class ManualOilPressRenderer implements BlockEntityRenderer<ManualOilPressBlockEntity> {
    private static final RenderType METAL=RenderType.entitySolid(ResourceLocation.withDefaultNamespace("textures/block/iron_block.png"));
    private final ModelPart handle,shaft;
    public ManualOilPressRenderer(BlockEntityRendererProvider.Context context){
        var mesh=new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("handle",CubeListBuilder.create().texOffs(0,0).addBox(2,10,6,12,2,4),PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("shaft",CubeListBuilder.create().texOffs(0,0).addBox(7,0,7,2,5,2),PartPose.ZERO);
        var root=LayerDefinition.create(mesh,16,16).bakeRoot();handle=root.getChild("handle");shaft=root.getChild("shaft");
    }
    @Override public void render(ManualOilPressBlockEntity press,float partialTick,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        float height=press.handleHeight(partialTick);
        var vertices=buffers.getBuffer(METAL);
        pose.pushPose();pose.translate(0,4F*height/16F,0);handle.render(pose,vertices,light,overlay);pose.popPose();
        pose.pushPose();pose.translate(0,9F/16F,0);pose.scale(1,(1+4*height)/5F,1);shaft.render(pose,vertices,light,overlay);pose.popPose();
    }
}
