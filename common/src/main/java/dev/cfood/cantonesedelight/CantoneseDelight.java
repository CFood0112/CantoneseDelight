package dev.cfood.cantonesedelight;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Gate 1 bootstrap. No gameplay registrations. */
public final class CantoneseDelight {
    public static final String MOD_ID = "cantonesedelight";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private CantoneseDelight() {}

    public static void init() {
        LOGGER.info("Cantonese Delight Gate 1 bootstrap initialized; Java {}", Runtime.version());
    }
}
