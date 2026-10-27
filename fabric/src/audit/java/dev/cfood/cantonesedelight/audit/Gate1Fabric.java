package dev.cfood.cantonesedelight.audit;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class Gate1Fabric implements ModInitializer {
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(server->{if(Boolean.getBoolean("cantonesedelight.gate113Quick"))Gate113QuickAudit.run(server,"fabric");});
        ServerLifecycleEvents.SERVER_STARTING.register(server->{if(Boolean.getBoolean("cantonesedelight.gate101Quick"))Gate101QuickAudit.run(server,"fabric");});
        ServerLifecycleEvents.SERVER_STARTING.register(server->{if(Boolean.getBoolean("cantonesedelight.gate91Quick"))Gate91QuickAudit.run(server,"fabric");});
        ServerLifecycleEvents.SERVER_STARTED.register(server -> Gate1Audit.run(server, "fabric"));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            if (Boolean.getBoolean("cantonesedelight.auditStop")) Gate1Audit.exitAfterServerThread();
        });
    }
}
