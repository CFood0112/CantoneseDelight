package dev.cfood.cantonesedelight.audit.neoforge;

import dev.cfood.cantonesedelight.CantoneseDelight;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "cantonesedelight", value = Dist.CLIENT)
public final class Gate1NeoForgeClient {
    private static int titleTicks;
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var client = Minecraft.getInstance();
        if(Boolean.getBoolean("cantonesedelight.soundParticleClientAudit")){dev.cfood.cantonesedelight.audit.SoundParticleClientAudit.tick(client,"neoforge");return;}
        if(Boolean.getBoolean("cantonesedelight.modelImportClientAudit")){dev.cfood.cantonesedelight.audit.ModelImportClientAudit.tick(client,"neoforge",state -> client.getBlockRenderer().getBlockModel(state).getRenderTypes(state,net.minecraft.util.RandomSource.create(0),net.neoforged.neoforge.client.model.data.ModelData.EMPTY).contains(net.minecraft.client.renderer.RenderType.solid()));return;}
        if(Boolean.getBoolean("cantonesedelight.twoBlockOvenClientAudit")){dev.cfood.cantonesedelight.audit.TwoBlockOvenClientAudit.tick(client,"neoforge");return;}
        if(Boolean.getBoolean("cantonesedelight.gate131ClientAudit")){dev.cfood.cantonesedelight.audit.Gate131ClientAudit.tick(client,"neoforge");return;}
        if(Boolean.getBoolean("cantonesedelight.gate130ClientAudit")){dev.cfood.cantonesedelight.audit.Gate130ClientAudit.tick(client,"neoforge");return;}
        if(Boolean.getBoolean("cantonesedelight.gate10ClientAudit")){dev.cfood.cantonesedelight.audit.Gate10ClientAudit.tick(client,"neoforge");return;}
        if(Boolean.getBoolean("cantonesedelight.gate9ClientAudit")){dev.cfood.cantonesedelight.audit.Gate9ClientAudit.tick(client,"neoforge");return;}
        if(Boolean.getBoolean("cantonesedelight.gate81ClientAudit")){dev.cfood.cantonesedelight.audit.Gate81ClientAudit.tick(client,"neoforge");return;}
        if(Boolean.getBoolean("cantonesedelight.gate8ClientAudit")){dev.cfood.cantonesedelight.audit.Gate8ClientAudit.tick(client,"neoforge");return;}
        if(Boolean.getBoolean("cantonesedelight.gooseMeatClientAudit")){dev.cfood.cantonesedelight.audit.GooseMeatClientAudit.tick(client,"neoforge");return;}
        if(Boolean.getBoolean("cantonesedelight.gate7ClientAudit")){dev.cfood.cantonesedelight.audit.Gate7ClientAudit.tick(client,"neoforge");return;}
        if(Boolean.getBoolean("cantonesedelight.gate6ClientAudit")){dev.cfood.cantonesedelight.audit.Gate6ClientAudit.tick(client,"neoforge");return;}
        if(Boolean.getBoolean("cantonesedelight.gate5ClientAudit")){dev.cfood.cantonesedelight.audit.Gate5ClientAudit.tick(client,"neoforge");return;}
        if (client.screen instanceof AccessibilityOnboardingScreen && client.getOverlay() == null) {
            client.options.onboardAccessibility = false;
            client.setScreen(new TitleScreen());
        }
        if (client.screen instanceof TitleScreen && client.getOverlay() == null && ++titleTicks == 40) {
            dev.cfood.cantonesedelight.audit.Gate2ClientAudit.verify(client, "neoforge", state -> client.getBlockRenderer().getBlockModel(state)
                .getRenderTypes(state,net.minecraft.util.RandomSource.create(0),net.neoforged.neoforge.client.model.data.ModelData.EMPTY)
                .contains(net.minecraft.client.renderer.RenderType.cutout()));
            CantoneseDelight.LOGGER.info("GATE1 CLIENT TITLE SCREEN SUCCESS platform=neoforge");
            client.stop();
        }
    }
}
