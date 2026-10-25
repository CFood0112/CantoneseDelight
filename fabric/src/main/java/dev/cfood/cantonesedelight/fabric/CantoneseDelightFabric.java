package dev.cfood.cantonesedelight.fabric;

import dev.cfood.cantonesedelight.CantoneseDelight;
import net.fabricmc.api.ModInitializer;

public final class CantoneseDelightFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        CantoneseDelight.init();
    }
}
