package dev.cfood.cantonesedelight.mixin;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.List;

/** Entry-only bridge for NeoForge's load event; never replaces a pool or table. */
@Mixin(LootPool.class)
public interface LootPoolAccess {
    @Accessor("entries") List<LootPoolEntryContainer> cantonesedelight$entries();
    @Mutable @Accessor("entries") void cantonesedelight$entries(List<LootPoolEntryContainer> entries);
}
