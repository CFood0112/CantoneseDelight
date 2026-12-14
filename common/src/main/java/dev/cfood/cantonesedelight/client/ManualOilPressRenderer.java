package dev.cfood.cantonesedelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cfood.cantonesedelight.block.ManualOilPressBlock;
import dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

/** Authored moving parts, baked with original face UVs on the block atlas. */
public final class ManualOilPressRenderer implements BlockEntityRenderer<ManualOilPressBlockEntity> {
    public static final ResourceLocation HANDLE=ResourceLocation.fromNamespaceAndPath("cantonesedelight","block/manual_oil_press_handle");
    public static final ResourceLocation SHAFT=ResourceLocation.fromNamespaceAndPath("cantonesedelight","block/manual_oil_press_shaft");
    public static java.util.function.Function<ResourceLocation,net.minecraft.client.resources.model.BakedModel> models;
    public ManualOilPressRenderer(BlockEntityRendererProvider.Context context){}
    private static void draw(ResourceLocation id,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        var client=Minecraft.getInstance();
        var model=models.apply(id);
        client.getBlockRenderer().getModelRenderer().renderModel(pose.last(),buffers.getBuffer(RenderType.cutout()),null,model,1,1,1,light,overlay);
    }
    @Override public void render(ManualOilPressBlockEntity press,float partialTick,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        float height=press.handleHeight(partialTick);
        var facing = press.getBlockState().getValue(ManualOilPressBlock.FACING);
        pose.pushPose();
        pose.translate(.5, 0, .5);
        pose.mulPose(Axis.YN.rotationDegrees(facing.getOpposite().toYRot()));
        pose.translate(-.5, 0, -.5);
        pose.pushPose();
        pose.translate(0, -4F*(1-height)/16F, 0);
        draw(HANDLE,pose,buffers,light,overlay);
        pose.popPose();
        pose.translate(0,9F/16F,0);
        pose.scale(1,.2F+.8F*height,1);
        pose.translate(0,-9F/16F,0);
        draw(SHAFT,pose,buffers,light,overlay);
        pose.popPose();
    }
}
