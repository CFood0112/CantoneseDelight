package dev.cfood.cantonesedelight.mixin;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.List;

@Mixin(LootTable.class)
public interface LootTableAccess {
    @Accessor("pools") List<LootPool> cantonesedelight$pools();
    /** Only ever replaced with the original pools plus one appended page pool. */
    @Mutable @Accessor("pools") void cantonesedelight$pools(List<LootPool> pools);
}
