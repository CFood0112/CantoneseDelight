package dev.cfood.cantonesedelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cfood.cantonesedelight.block.RoastingOvenBlock;
import dev.cfood.cantonesedelight.block.entity.RoastingOvenBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;

/** Renders the three roasting lanes hanging directly from the three modeled iron hooks inside the upper chamber. */
public final class RoastingOvenRenderer implements BlockEntityRenderer<RoastingOvenBlockEntity> {
    // Exact hook anchor positions in lower-block space for facing=NORTH (model y=0); upper model is at y+16.
    // Hook 0: front-left (hook_bend_5.1), Hook 1: center-inner (hook_bend_8), Hook 2: front-right (hook_bend_10.9)
    private static final float[][] HOOKS = {
        { 5.35F / 16F, 20.15F / 16F, 2.82F / 16F },
        { 8.10F / 16F, 17.10F / 16F, 7.42F / 16F },
        { 10.85F / 16F, 20.15F / 16F, 2.82F / 16F }
    };

    public RoastingOvenRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public boolean shouldRenderOffScreen(RoastingOvenBlockEntity oven) {
        return true;
    }

    @Override
    public void render(RoastingOvenBlockEntity oven, float partialTick, PoseStack pose, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        var level = oven.getLevel();
        if (level == null) return;
        // Keep off-screen eligibility for the second block, but skip light and pose work on empty ovens.
        if (oven.displayItem(0).isEmpty() && oven.displayItem(1).isEmpty() && oven.displayItem(2).isEmpty()) return;
        var state = oven.getBlockState();
        if (!state.hasProperty(RoastingOvenBlock.FACING)) return;

        int light = LevelRenderer.getLightColor(level, oven.getBlockPos().above());
        if (state.hasProperty(RoastingOvenBlock.LIT) && state.getValue(RoastingOvenBlock.LIT)) {
            light = LightTexture.pack(Math.max(12, LightTexture.block(light)), LightTexture.sky(light));
        }

        float rotY = switch (state.getValue(RoastingOvenBlock.FACING)) {
            case EAST -> -90F;
            case SOUTH -> -180F;
            case WEST -> -270F;
            default -> 0F;
        };

        var itemRenderer = Minecraft.getInstance().getItemRenderer();
        pose.pushPose();
        pose.translate(0.5F, 0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(rotY));
        pose.translate(-0.5F, 0F, -0.5F);

        for (int lane = 0; lane < 3; lane++) {
            var stack = oven.displayItem(lane);
            if (stack.isEmpty()) continue;
            float[] hook = HOOKS[lane];
            pose.pushPose();
            pose.translate(hook[0], hook[1], hook[2]);
            pose.scale(0.38F, 0.38F, 0.38F);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, packedOverlay, pose, buffers, level, (int) oven.getBlockPos().asLong() + lane);
            pose.popPose();
        }
        pose.popPose();
    }
}
