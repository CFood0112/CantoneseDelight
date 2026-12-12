package dev.cfood.cantonesedelight.mixin;

import dev.cfood.cantonesedelight.block.PairedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Let vanilla and the loader run the complete harvest operation once on the owning block. */
@Mixin(ServerPlayerGameMode.class)
abstract class PairedBlockBreakMixin {
    @Shadow protected ServerLevel level;
    @ModifyVariable(method="destroyBlock",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private BlockPos cantonesedelight$harvestOwner(BlockPos target){return PairedBlocks.owner(level,target);}
}
