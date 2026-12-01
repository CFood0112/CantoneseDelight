package dev.cfood.cantonesedelight.audit;

import com.google.gson.JsonParser;
import net.minecraft.client.sounds.JOrbisAudioStream;
import dev.cfood.cantonesedelight.CantoneseDelight;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public final class SoundParticleClientAudit {
    private static int ticks;
    public static void tick(Minecraft mc,String platform){try{
        if(++ticks>2400)throw new IllegalStateException("Sound client timeout");
        if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
        if(!(mc.screen instanceof TitleScreen)||mc.getOverlay()!=null)return;
        var manager=mc.getResourceManager();int files=0;
        var resource=manager.getResourceOrThrow(ResourceLocation.parse("cantonesedelight:sounds.json"));
        com.google.gson.JsonObject events;try(var reader=resource.openAsReader()){events=JsonParser.parseReader(reader).getAsJsonObject();}
        for(var entry:events.entrySet()){
            var id=ResourceLocation.fromNamespaceAndPath("cantonesedelight",entry.getKey());
            if(!BuiltInRegistries.SOUND_EVENT.containsKey(id)||mc.getSoundManager().getSoundEvent(id)==null)throw new IllegalStateException("Sound event not loaded: "+id);
            var event=entry.getValue().getAsJsonObject();String subtitle=event.get("subtitle").getAsString();
            for(String lang:new String[]{"en_us","zh_cn","zh_hk"})try(var reader=manager.getResourceOrThrow(ResourceLocation.parse("cantonesedelight:lang/"+lang+".json")).openAsReader()){
                if(!JsonParser.parseReader(reader).getAsJsonObject().has(subtitle))throw new IllegalStateException("Missing subtitle "+lang+"/"+subtitle);
            }
            for(var sound:event.getAsJsonArray("sounds")){
                String name=sound.getAsJsonObject().get("name").getAsString().split(":")[1];
                try(var ogg=new JOrbisAudioStream(manager.getResourceOrThrow(ResourceLocation.parse("cantonesedelight:sounds/"+name+".ogg")).open())){
                    if(ogg.getFormat().getChannels()!=1||ogg.getFormat().getSampleRate()!=44100||ogg.readAll().remaining()==0)throw new IllegalStateException("Invalid PCM sound "+name);
                }
                files++;
            }
        }
        if(events.size()!=12||files!=23)throw new IllegalStateException("Unexpected sound inventory");
        CantoneseDelight.LOGGER.info("SOUND PARTICLE CLIENT SUCCESS platform={} events=12 files=23 nativeVorbisDecode=true mono44100=true subtitles=3",platform);mc.stop();
    }catch(Throwable error){CantoneseDelight.LOGGER.error("SOUND PARTICLE CLIENT FAILED platform="+platform,error);System.exit(1);}}
}
