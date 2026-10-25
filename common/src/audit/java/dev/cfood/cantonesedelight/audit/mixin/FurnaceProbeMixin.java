package dev.cfood.cantonesedelight.audit.mixin;

import dev.cfood.cantonesedelight.audit.FurnaceProbe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class FurnaceProbeMixin {
    @Inject(method = "serverTick", at = @At("HEAD"))
    private static void before(Level level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity furnace, CallbackInfo ci) {
        FurnaceProbe.before.set(FurnaceProbe.enabled && furnace.getItem(0).is(Items.HONEY_BOTTLE) ? furnace.getItem(0).getCount() : 0);
    }
    @Inject(method = "serverTick", at = @At("RETURN"))
    private static void after(Level level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity furnace, CallbackInfo ci) {
        Integer before = FurnaceProbe.before.get();
        FurnaceProbe.before.remove();
        if (before != null && before > 0 && furnace.getItem(2).is(Items.SUGAR)) {
            int after = furnace.getItem(0).is(Items.HONEY_BOTTLE) ? furnace.getItem(0).getCount() : 0;
            if (before == after + 1) Containers.dropItemStack(level, pos.getX() + .5, pos.getY() + 1, pos.getZ() + .5, new ItemStack(Items.GLASS_BOTTLE));
        }
    }
}
