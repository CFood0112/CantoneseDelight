package dev.cfood.cantonesedelight.mixin.client;

import dev.cfood.cantonesedelight.client.PinnedRecipeHud;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the pinned recipe note in container screens: after the dim layer, before the container background. */
@Mixin(AbstractContainerScreen.class)
abstract class ContainerHudMixin {
    @Inject(method = "renderBackground",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V",
            shift = At.Shift.BEFORE))
    private void cantonesedelight$pinnedHud(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        PinnedRecipeHud.renderOnContainer(g);
    }
}
