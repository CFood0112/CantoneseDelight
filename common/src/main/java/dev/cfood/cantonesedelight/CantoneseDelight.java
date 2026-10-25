package dev.cfood.cantonesedelight;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dev.cfood.cantonesedelight.registry.ModItems;

/** Shared initialization for both Loaders. */
public final class CantoneseDelight {
    public static final String MOD_ID = "cantonesedelight";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private CantoneseDelight() {}

    public static void init() {
        ModItems.register();
        LOGGER.info("Cantonese Delight initialized; Java {}", Runtime.version());
    }
}
