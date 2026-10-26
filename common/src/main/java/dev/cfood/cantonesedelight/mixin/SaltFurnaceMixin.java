package dev.cfood.cantonesedelight.mixin;

import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class SaltFurnaceMixin {
    @Unique private int cantonesedelight$inputBefore;
    @Unique private int cantonesedelight$saltBefore;
    @Inject(method="serverTick",at=@At("HEAD"))
    private static void before(Level level,BlockPos pos,BlockState state,AbstractFurnaceBlockEntity furnace,CallbackInfo ci) {
        var self=(SaltFurnaceMixin)(Object)furnace;
        self.cantonesedelight$inputBefore=0;
        var input=furnace.getItem(0);
        if(input.is(ModItems.SEAWATER_BOTTLE.get()) && state.is(net.minecraft.world.level.block.Blocks.FURNACE)
            && level.getRecipeManager().getRecipeFor(RecipeType.SMELTING,new SingleRecipeInput(input),level)
                .filter(h->h.id().equals(ResourceLocation.parse("cantonesedelight:smelting/salt"))).isPresent()) {
            self.cantonesedelight$inputBefore=input.getCount();
            self.cantonesedelight$saltBefore=furnace.getItem(2).is(ModItems.SALT.get())?furnace.getItem(2).getCount():0;
        }
    }
    @Inject(method="serverTick",at=@At("RETURN"))
    private static void after(Level level,BlockPos pos,BlockState state,AbstractFurnaceBlockEntity furnace,CallbackInfo ci) {
        var self=(SaltFurnaceMixin)(Object)furnace;
        int before=self.cantonesedelight$inputBefore;
        self.cantonesedelight$inputBefore=0;
        int after=furnace.getItem(0).is(ModItems.SEAWATER_BOTTLE.get())?furnace.getItem(0).getCount():0;
        if(before>0 && before==after+1 && furnace.getItem(2).is(ModItems.SALT.get())
            && furnace.getItem(2).getCount()==self.cantonesedelight$saltBefore+1) {
            // One synchronous settlement; no pending bottle state to duplicate on reload/break.
            Containers.dropItemStack(level,pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,new ItemStack(Items.GLASS_BOTTLE));
        }
    }
}
