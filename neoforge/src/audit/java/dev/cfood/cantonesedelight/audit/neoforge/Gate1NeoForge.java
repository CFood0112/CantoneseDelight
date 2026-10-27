package dev.cfood.cantonesedelight.audit.neoforge;

import dev.cfood.cantonesedelight.audit.Gate1Audit;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber(modid = "cantonesedelight")
public final class Gate1NeoForge {
    @SubscribeEvent public static void gate113(net.neoforged.neoforge.event.server.ServerAboutToStartEvent event){if(Boolean.getBoolean("cantonesedelight.gate113Quick"))dev.cfood.cantonesedelight.audit.Gate113QuickAudit.run(event.getServer(),"neoforge");}
    @SubscribeEvent public static void gate101(net.neoforged.neoforge.event.server.ServerAboutToStartEvent event){if(Boolean.getBoolean("cantonesedelight.gate101Quick"))dev.cfood.cantonesedelight.audit.Gate101QuickAudit.run(event.getServer(),"neoforge");}
    @SubscribeEvent public static void beforeWorlds(net.neoforged.neoforge.event.server.ServerAboutToStartEvent event){if(Boolean.getBoolean("cantonesedelight.gate91Quick"))dev.cfood.cantonesedelight.audit.Gate91QuickAudit.run(event.getServer(),"neoforge");}
    @SubscribeEvent
    public static void started(ServerStartedEvent event) { Gate1Audit.run(event.getServer(), "neoforge"); }
    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        if (Boolean.getBoolean("cantonesedelight.auditStop")) Gate1Audit.exitAfterServerThread();
    }
}
