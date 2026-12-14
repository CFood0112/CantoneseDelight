package dev.cfood.cantonesedelight.compat.jade;

import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;

/**
 * Fabric entrypoint for the optional Jade integration, declared in fabric.mod.json under
 * {@code entrypoints."jade"}. Fabric's Jade addon loader only reads that key when Jade is installed, so this
 * class (and every other class in compat.jade) is never loaded without Jade. Public no-arg constructor required.
 */
public final class JadeFabricPlugin implements IWailaPlugin {
    public JadeFabricPlugin() {}

    @Override public void register(IWailaCommonRegistration registration) {
        CantoneseJadePlugin.register(registration);
    }

    @Override public void registerClient(IWailaClientRegistration registration) {
        CantoneseJadePlugin.registerClient(registration);
    }
}
