package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;

public final class Gate1FabricClient implements ClientModInitializer {
    private int titleTicks;
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if(Boolean.getBoolean("cantonesedelight.soundParticleClientAudit")){SoundParticleClientAudit.tick(client,"fabric");return;}
            if(Boolean.getBoolean("cantonesedelight.modelImportClientAudit")){ModelImportClientAudit.tick(client,"fabric",state -> net.minecraft.client.renderer.ItemBlockRenderTypes.getChunkRenderType(state)==net.minecraft.client.renderer.RenderType.solid());return;}
            if(Boolean.getBoolean("cantonesedelight.twoBlockOvenClientAudit")){TwoBlockOvenClientAudit.tick(client,"fabric");return;}
            if(Boolean.getBoolean("cantonesedelight.gate131ClientAudit")){Gate131ClientAudit.tick(client,"fabric");return;}
            if(Boolean.getBoolean("cantonesedelight.gate130ClientAudit")){Gate130ClientAudit.tick(client,"fabric");return;}
            if(Boolean.getBoolean("cantonesedelight.gate10ClientAudit")){Gate10ClientAudit.tick(client,"fabric");return;}
            if(Boolean.getBoolean("cantonesedelight.gate9ClientAudit")){Gate9ClientAudit.tick(client,"fabric");return;}
            if(Boolean.getBoolean("cantonesedelight.gate81ClientAudit")){Gate81ClientAudit.tick(client,"fabric");return;}
            if(Boolean.getBoolean("cantonesedelight.gate8ClientAudit")){Gate8ClientAudit.tick(client,"fabric");return;}
            if(Boolean.getBoolean("cantonesedelight.gooseMeatClientAudit")){GooseMeatClientAudit.tick(client,"fabric");return;}
            if(Boolean.getBoolean("cantonesedelight.gate7ClientAudit")){Gate7ClientAudit.tick(client,"fabric");return;}
            if(Boolean.getBoolean("cantonesedelight.gate6ClientAudit")){Gate6ClientAudit.tick(client,"fabric");return;}
            if(Boolean.getBoolean("cantonesedelight.gate5ClientAudit")){Gate5ClientAudit.tick(client,"fabric");return;}
            if (client.screen instanceof AccessibilityOnboardingScreen && client.getOverlay() == null) {
                client.options.onboardAccessibility = false;
                client.setScreen(new TitleScreen());
            }
            if (client.screen instanceof TitleScreen && client.getOverlay() == null && ++titleTicks == 40) {
                Gate2ClientAudit.verify(client, "fabric", state -> net.minecraft.client.renderer.ItemBlockRenderTypes.getChunkRenderType(state)==net.minecraft.client.renderer.RenderType.cutout());
                CantoneseDelight.LOGGER.info("GATE1 CLIENT TITLE SCREEN SUCCESS platform=fabric");
                client.stop();
            }
        });
    }
}
