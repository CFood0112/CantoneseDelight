package dev.cfood.cantonesedelight.neoforge.compat.jade;

import dev.cfood.cantonesedelight.compat.jade.CantoneseJadePlugin;

import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * NeoForge entrypoint for the optional Jade integration. Jade scans every mod's scan data for
 * {@code @WailaPlugin} classes at load-complete and instantiates them reflectively, so this class is only
 * touched when Jade is installed. Everything else lives in the shared compat.jade package.
 */
@WailaPlugin
public final class JadeNeoForgePlugin implements IWailaPlugin {
    public JadeNeoForgePlugin() {}

    @Override public void register(IWailaCommonRegistration registration) {
        CantoneseJadePlugin.register(registration);
    }

    @Override public void registerClient(IWailaClientRegistration registration) {
        CantoneseJadePlugin.registerClient(registration);
    }
}
