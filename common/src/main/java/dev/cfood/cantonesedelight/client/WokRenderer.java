package dev.cfood.cantonesedelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cfood.cantonesedelight.block.entity.WokBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;

/** Renders ingredients laid flat inside the wok basin and tosses/flips them smoothly on every spatula stir. */
public final class WokRenderer implements BlockEntityRenderer<WokBlockEntity> {
    private static final float TOSS_DURATION_TICKS = 12.0F;
    private static final float GOLDEN_ANGLE = 2.3999632F;

    public WokRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WokBlockEntity wok, float partialTick, PoseStack pose, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        var level = wok.getLevel();
        if (level == null) return;

        var items = wok.renderIngredients();
        var finished = wok.renderResult();
        if (items.isEmpty() && finished.isEmpty()) return;
        int light = packedLight;
        var itemRenderer = Minecraft.getInstance().getItemRenderer();
        int seedBase = (int) wok.getBlockPos().asLong();

        if (!finished.isEmpty()) {
            pose.pushPose();
            pose.translate(0.5F, 3.26F / 16.0F, 0.5F);
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            pose.scale(0.48F, 0.48F, 0.48F);
            itemRenderer.renderStatic(finished, ItemDisplayContext.FIXED, light, packedOverlay, pose, buffers, level, seedBase);
            pose.popPose();
            return;
        }


        long stirTick = wok.clientStirTick();
        int stirCount = wok.clientStirCount();
        float elapsed = stirTick == Long.MIN_VALUE ? -1.0F : (level.getGameTime() - stirTick) + partialTick;
        boolean tossing = elapsed >= 0.0F && elapsed < TOSS_DURATION_TICKS;

        for (int i = 0; i < items.size(); i++) {
            var stack = items.get(i);
            if (stack.isEmpty()) continue;

            // Organic phyllotaxis spread inside the curved wok basin (re-shuffled cleanly after every toss)
            float angle = i * GOLDEN_ANGLE + stirCount * 0.95F;
            // The narrow foot sits below the two usable ingredient tiers at y=2 and y=3.
            float baseRadius = i == 0 ? 0.0F : i == 1 ? 0.06F : 0.12F;
            float scale = i == 0 ? 0.19F : 0.22F;
            float baseY = ((i == 0 ? 2.14F : i == 1 ? 2.45F : 3.14F) + i * 0.035F) / 16.0F;

            float lift = 0.0F;
            float flipX = 90.0F;
            float flipZ = 0.0F;
            float yaw = (i * 67.0F + stirCount * 53.0F) % 360.0F;
            float radius = baseRadius;

            if (tossing) {
                float stagger = (i % 4) * 0.65F;
                float u = Math.clamp((elapsed - stagger) / (TOSS_DURATION_TICKS - 2.2F), 0.0F, 1.0F);
                float arc = (float) Math.sin(Math.PI * u);
                lift = arc * (0.26F + (i % 3) * 0.055F);
                radius = baseRadius * (1.0F - 0.35F * arc);
                flipX = 90.0F + u * 360.0F;
                flipZ = arc * ((i % 2 == 0) ? 38.0F : -38.0F);
                // Interpolate from the previous resting pose to the current one.
                yaw -= (1.0F - u) * 53.0F;
                angle -= (1.0F - u) * 0.95F;
            }

            float x = 0.5F + (float) Math.cos(angle) * radius;
            float z = 0.5F + (float) Math.sin(angle) * radius;

            pose.pushPose();
            pose.translate(x, baseY + lift, z);
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            pose.mulPose(Axis.XP.rotationDegrees(flipX));
            if (flipZ != 0.0F) pose.mulPose(Axis.ZP.rotationDegrees(flipZ));
            pose.scale(scale, scale, scale);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, packedOverlay, pose, buffers, level, seedBase + i + 1);
            pose.popPose();
        }
    }
}
