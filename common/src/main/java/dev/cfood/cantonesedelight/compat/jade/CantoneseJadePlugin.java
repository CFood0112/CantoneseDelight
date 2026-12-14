package dev.cfood.cantonesedelight.compat.jade;

import dev.cfood.cantonesedelight.block.ClayPotBlock;
import dev.cfood.cantonesedelight.block.FermentationCrockBlock;
import dev.cfood.cantonesedelight.block.HangingCantoneseSausageBlock;
import dev.cfood.cantonesedelight.block.ManualOilPressBlock;
import dev.cfood.cantonesedelight.block.RoastingOvenBlock;
import dev.cfood.cantonesedelight.block.SteamerBlock;
import dev.cfood.cantonesedelight.block.WokBlock;
import dev.cfood.cantonesedelight.block.entity.ClayPotBlockEntity;
import dev.cfood.cantonesedelight.block.entity.FermentationCrockBlockEntity;
import dev.cfood.cantonesedelight.block.entity.HangingCantoneseSausageBlockEntity;
import dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity;
import dev.cfood.cantonesedelight.block.entity.RoastingOvenBlockEntity;
import dev.cfood.cantonesedelight.block.entity.SteamerBlockEntity;
import dev.cfood.cantonesedelight.block.entity.WokBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;

/**
 * Loader-neutral Jade registration shared by the Fabric {@code "jade"} entrypoint and the NeoForge
 * {@code @WailaPlugin} class. Neither loader touches this package unless Jade itself is installed.
 */
public final class CantoneseJadePlugin {
    private CantoneseJadePlugin() {}

    public static void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(WokJade.Server.INSTANCE, WokBlockEntity.class);
        registration.registerBlockDataProvider(ClayPotJade.Server.INSTANCE, ClayPotBlockEntity.class);
        registration.registerBlockDataProvider(SteamerJade.Server.INSTANCE, SteamerBlockEntity.class);
        // The oven is a two-block structure with one block entity in the lower half. Keying the provider by the
        // block class lets both halves resolve that block entity through the same lookup.
        registration.registerBlockDataProvider(RoastingOvenJade.Server.INSTANCE, RoastingOvenBlock.class);
        registration.registerBlockDataProvider(FermentationCrockJade.Server.INSTANCE, FermentationCrockBlockEntity.class);
        registration.registerBlockDataProvider(ManualOilPressJade.Server.INSTANCE, ManualOilPressBlockEntity.class);
        registration.registerBlockDataProvider(HangingSausageJade.Server.INSTANCE, HangingCantoneseSausageBlockEntity.class);
    }

    public static void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(WokJade.Client.INSTANCE, WokBlock.class);
        registration.registerBlockComponent(ClayPotJade.Client.INSTANCE, ClayPotBlock.class);
        registration.registerBlockComponent(SteamerJade.Client.INSTANCE, SteamerBlock.class);
        registration.registerBlockComponent(RoastingOvenJade.Client.INSTANCE, RoastingOvenBlock.class);
        registration.registerBlockComponent(FermentationCrockJade.Client.INSTANCE, FermentationCrockBlock.class);
        registration.registerBlockComponent(ManualOilPressJade.Client.INSTANCE, ManualOilPressBlock.class);
        registration.registerBlockComponent(HangingSausageJade.Client.INSTANCE, HangingCantoneseSausageBlock.class);
    }
}
