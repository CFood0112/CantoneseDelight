package dev.cfood.cantonesedelight.neoforge;

import dev.cfood.cantonesedelight.CantoneseDelight;
import net.neoforged.fml.common.Mod;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

@Mod(CantoneseDelight.MOD_ID)
public final class CantoneseDelightNeoForge {
    public CantoneseDelightNeoForge(IEventBus modBus) {
        dev.cfood.cantonesedelight.recipe.RoastingFuel.install(s->s.getBurnTime(net.minecraft.world.item.crafting.RecipeType.SMELTING),net.minecraft.world.item.ItemStack::getCraftingRemainingItem);
        CantoneseDelight.init(() -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
            dev.cfood.cantonesedelight.registry.ModEntities.GOOSE,
            0xF3F0E4, 0xE49030, new net.minecraft.world.item.Item.Properties()));
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) ->
            event.enqueueWork(() -> net.minecraft.world.level.block.DispenserBlock.registerProjectileBehavior(
                dev.cfood.cantonesedelight.registry.ModItems.GOOSE_EGG.get())));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ChunkEvent.Load event)->{
            if(event.getLevel() instanceof net.minecraft.server.level.ServerLevel level&&event.getChunk() instanceof net.minecraft.world.level.chunk.LevelChunk chunk)
                dev.cfood.cantonesedelight.block.PairedBlocks.checkChunk(level,chunk);
        });
        modBus.addListener((RegisterCapabilitiesEvent event)->event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,ModBlockEntities.OIL_PRESS.get(),
            (press,side)->new PressHandler(new SidedInvWrapper(press,side==null?Direction.UP:side))));
    }
    /** Keep the wrapper's unrestricted setStackInSlot and mutable backing stacks private. */
    private record PressHandler(SidedInvWrapper slots) implements IItemHandler {
        public int getSlots(){return slots.getSlots();}
        public ItemStack getStackInSlot(int i){return slots.getStackInSlot(i).copy();}
        public ItemStack insertItem(int i,ItemStack stack,boolean simulate){return slots.insertItem(i,stack,simulate);}
        public ItemStack extractItem(int i,int count,boolean simulate){return slots.extractItem(i,count,simulate);}
        public int getSlotLimit(int i){return slots.getSlotLimit(i);}
        public boolean isItemValid(int i,ItemStack stack){return slots.isItemValid(i,stack);}
    }
}
