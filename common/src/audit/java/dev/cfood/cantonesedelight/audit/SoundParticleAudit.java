package dev.cfood.cantonesedelight.audit;

import com.mojang.authlib.GameProfile;
import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.entity.*;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import java.util.*;

/** Real server packets, production ticker and all eight production Wok recipes. */
public final class SoundParticleAudit {
    private static final BlockPos POS=new BlockPos(24,300,24);
    private static void check(boolean value,String label){Gate1Audit.require(value,"SOUND_PARTICLES: "+label);}
    private static final class Observer extends ServerPlayer {
        final List<Packet<?>> packets=new ArrayList<>();
        Observer(ServerLevel level){
            super(level.getServer(),level,new GameProfile(UUID.randomUUID(),"SoundAudit"),ClientInformation.createDefault());
            var transport=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
            new io.netty.channel.embedded.EmbeddedChannel(transport);
            connection=new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(),transport,this,net.minecraft.server.network.CommonListenerCookie.createInitial(getGameProfile(),false)){
                @Override public void send(Packet<?> packet){packets.add(packet);}
            };
            setPos(24.5,300,26.5);
        }
        long sound(String path){return packets.stream().filter(p->p instanceof ClientboundSoundPacket s&&s.getSound().value().getLocation().toString().equals("cantonesedelight:"+path)).count();}
        long particles(){return packets.stream().filter(p->p instanceof ClientboundLevelParticlesPacket).count();}
    }
    private static WokBlockEntity fixture(ServerLevel level,String phase,long elapsed,long duration,boolean stirred){
        level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(POS.below(),Blocks.CAMPFIRE.defaultBlockState());
        level.setBlockAndUpdate(POS,ModBlocks.WOK.get().defaultBlockState());
        var wok=(WokBlockEntity)level.getBlockEntity(POS);var tag=wok.saveCustomOnly(level.registryAccess());
        boolean active="stage_1".equals(phase)||"stage_2".equals(phase);
        tag.putString("Phase",phase);tag.putLong("PhaseElapsedTicks",elapsed);tag.putLong("PhaseDurationTicks",duration);
        tag.put("BatchParameters",WokParameters.RELEASE.save());tag.putBoolean("StageOneStirred",!"stage_1".equals(phase));tag.putBoolean("StageTwoStirred",stirred);
        var inputs=new net.minecraft.nbt.ListTag();
        if(active){
            inputs.add(new ItemStack(Items.BEEF).save(level.registryAccess()));
            tag.putInt("StageOneIngredientCount",1);tag.putInt("ReservedOil",WokParameters.RELEASE.chargesPerBatch());
            if(stirred)tag.putString("Recipe","cantonesedelight:wok_cooking/beef_chow_fun");
        }
        tag.put("Ingredients",inputs);
        tag.put("Result",new ItemStack(Items.COOKED_CHICKEN).save(level.registryAccess()));wok.loadWithComponents(tag,level.registryAccess());return wok;
    }
    private static void ticks(WokBlockEntity wok,int ticks){for(int i=0;i<ticks;i++)WokBlockEntity.tick(wok.getLevel(),POS,wok.getBlockState(),wok);}
    private static void collectAndCheckSilence(WokBlockEntity wok,Observer observer){
        observer.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        wok.interact(observer,net.minecraft.world.InteractionHand.MAIN_HAND);
        check(wok.phase()==WokBlockEntity.Phase.IDLE,"collection empties the pan");
        observer.packets.clear();
        ticks(wok,48);
        check(observer.packets.stream().noneMatch(p->p instanceof ClientboundSoundPacket||p instanceof ClientboundLevelParticlesPacket),
            "no further sounds or particles after collection");
    }
    private static void verify(MinecraftServer server,String platform){
        var level=server.overworld();level.getChunkAt(POS);var observer=new Observer(level);
        var players=((dev.cfood.cantonesedelight.audit.mixin.SoundAuditPlayers)server.getPlayerList()).cantonesedelight$soundAuditPlayers();
        players.add(observer);level.addNewPlayer(observer);
        try{
            var wok=fixture(level,"stage_1",0,160,false);observer.packets.clear();ticks(wok,48);
            check(observer.sound("block.wok.sizzle")==2,"active cooking cadence: 2 sound packets/48 ticks");
            check(observer.particles()==6,"light steam cadence: 6 packets/48 ticks");
            check(wok.phaseElapsedTicks()==48,"feedback does not change cooking timing");
            level.setBlockAndUpdate(POS.below(),Blocks.STONE.defaultBlockState());observer.packets.clear();ticks(wok,48);
            check(observer.sound("block.wok.sizzle")==0&&observer.particles()==0&&wok.phaseElapsedTicks()==48,"heat pause is silent, particle-free and timer-frozen");
            wok=fixture(level,"stage_1",160,160,false);observer.packets.clear();ticks(wok,48);
            check(observer.sound("block.wok.sizzle")==2&&observer.particles()==0&&wok.phaseElapsedTicks()==160,"first stir wait sizzles without advancing");
            wok=fixture(level,"stage_2",0,160,false);observer.packets.clear();ticks(wok,48);
            check(observer.sound("block.wok.sizzle")==2&&observer.particles()==0&&wok.phaseElapsedTicks()==0,"second-stage preparation sizzles without advancing");
            wok=fixture(level,"stage_2",0,160,true);observer.packets.clear();ticks(wok,48);
            check(observer.sound("block.wok.sizzle")==2&&observer.particles()==6,"stirred second stage cooks audibly");
            wok=fixture(level,"done",0,300,true);observer.packets.clear();ticks(wok,48);
            check(observer.sound("block.wok.sizzle")==2&&observer.particles()==1,"ready dish keeps sizzling with lighter steam");
            collectAndCheckSilence(wok,observer);
            wok=fixture(level,"overcooking",0,200,true);observer.packets.clear();ticks(wok,48);
            check(observer.sound("block.wok.overcook")==2&&observer.sound("block.wok.sizzle")==0&&observer.particles()==8,"overcook sustained changed sound and denser smoke");
            wok=fixture(level,"overcooking",199,200,true);observer.packets.clear();ticks(wok,1);
            check(wok.phase()==WokBlockEntity.Phase.BURNT&&observer.sound("block.wok.burnt")==1,"burnt transition has one sound");
            observer.packets.clear();ticks(wok,48);check(observer.sound("block.wok.burnt")==0&&observer.sound("block.wok.sizzle")==2&&observer.particles()==0,"burnt food keeps sizzling without repeating the burnt cue");
            collectAndCheckSilence(wok,observer);
            check(!wok.saveCustomOnly(level.registryAccess()).contains("AmbienceTicks"),"presentation counter not persisted");
            wok=fixture(level,"overcooking",0,200,true);var legacy=wok.saveCustomOnly(level.registryAccess());legacy.remove("BatchParameters");wok.loadWithComponents(legacy,level.registryAccess());observer.packets.clear();ticks(wok,48);
            check(observer.sound("block.wok.overcook")==0&&observer.particles()==0&&wok.phaseElapsedTicks()==0,"incomplete legacy snapshot stays paused and quiet");
        }finally{level.removePlayerImmediately(observer,Entity.RemovalReason.DISCARDED);players.remove(observer);}
        Gate112Audit.eightDishes(server);
        CantoneseDelight.LOGGER.info("SOUND PARTICLE SERVER SUCCESS platform={} packetCadence=true heatPause=true waitingSizzle=true readySizzle=true collectionSilent=true smokePersistent=true eightProductionRecipes=true",platform);
    }
    public static void run(MinecraftServer server,String platform){
        Gate131Audit.pending=true;
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int age;boolean done;
            public void tick(MinecraftServer current){if(current!=server||done||++age<8)return;done=true;
                try{verify(server,platform);Gate1Audit.passed=true;}catch(Throwable error){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("SOUND PARTICLE SERVER FAILED platform="+platform,error);}
                finally{Gate131Audit.pending=false;server.halt(false);}
            }
        });
    }
}
