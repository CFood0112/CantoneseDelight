package dev.cfood.cantonesedelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cfood.cantonesedelight.entity.GooseEntity;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;

public final class GooseRenderer extends MobRenderer<GooseEntity,GooseModel> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("cantonesedelight", "textures/entity/goose.png");
    public GooseRenderer(EntityRendererProvider.Context context){super(context,new GooseModel(),.35F);}
    @Override public ResourceLocation getTextureLocation(GooseEntity entity){return TEXTURE;}
    @Override protected void scale(GooseEntity entity,PoseStack pose,float partialTick){float scale=entity.isBaby()?.4F:.8F;pose.scale(scale,scale,scale);}
}
