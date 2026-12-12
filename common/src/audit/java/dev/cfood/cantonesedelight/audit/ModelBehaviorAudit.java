package dev.cfood.cantonesedelight.audit;

import com.mojang.authlib.GameProfile;
import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.*;
import dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity;
import dev.cfood.cantonesedelight.block.entity.WokBlockEntity;
import dev.cfood.cantonesedelight.registry.ModBlocks;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.*;
import java.util.UUID;

/** Isolated world probes; excluded from production builds. */
public final class ModelBehaviorAudit {
    private static final BlockPos POS=new BlockPos(16,300,16),DISK=POS.offset(8,0,0);
    private static void check(boolean ok,String name){Gate1Audit.require(ok,"MODEL_BEHAVIOR: "+name);}
    private static class Actor extends ServerPlayer {
        Actor(ServerLevel l){super(l.getServer(),l,new GameProfile(UUID.randomUUID(),"PlantAudit"),ClientInformation.createDefault());
            var transport=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
            new io.netty.channel.embedded.EmbeddedChannel(transport);
            connection=new net.minecraft.server.network.ServerGamePacketListenerImpl(l.getServer(),transport,this,net.minecraft.server.network.CommonListenerCookie.createInitial(getGameProfile(),false));
            setPos(POS.getX()+.5,POS.getY(),POS.getZ()+.5);gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        }
    }
    private static void clean(ServerLevel l){l.getEntitiesOfClass(ItemEntity.class,new AABB(POS).inflate(4)).forEach(ItemEntity::discard);}
    private static int drops(ServerLevel l){return l.getEntitiesOfClass(ItemEntity.class,new AABB(POS).inflate(4)).stream().mapToInt(e->e.getItem().getCount()).sum();}
    private static void clear(ServerLevel l){l.removeBlock(POS,false);l.removeBlock(POS.above(),false);l.setBlockAndUpdate(POS.below(),Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE,7));clean(l);}
    private static DelightCropBlock crop(CropKind k){return (DelightCropBlock)ModBlocks.crop(k.id).get();}
    private static void plant(ServerLevel l,DelightCropBlock c,int age){clear(l);l.setBlockAndUpdate(POS,c.getStateForAge(age));PlantHalves.sync(l,POS,l.getBlockState(POS));}
    private static void verify(MinecraftServer server,String platform){
        var l=server.overworld();l.getChunk(POS);l.getChunk(DISK);
        if(Boolean.getBoolean("cantonesedelight.modelBehaviorReload")){
            check(l.getBlockState(DISK).is(crop(CropKind.GINGER))&&l.getBlockState(DISK).getValue(CropBlock.AGE)==7,"disk lower age preserved");
            check(PlantHalves.upper(l.getBlockState(DISK.above()))&&l.getBlockState(DISK.above()).getValue(CropBlock.AGE)==7,"disk upper occupancy and age preserved");
            check(l.getBlockState(DISK.above()).canSurvive(l,DISK.above()),"reloaded upper retains valid lower link");
            for(int i=0;i<3;i++)check(l.isEmptyBlock(DISK.offset(i,4,0)),"orphaned upper removed after real chunk load "+i);
            check(l.getEntitiesOfClass(ItemEntity.class,new AABB(DISK.above(4)).inflate(3)).isEmpty(),"orphan cleanup produces no drops");
            CantoneseDelight.LOGGER.info("MODEL_BEHAVIOR SUCCESS platform={} reload=true",platform);
            return;
        }
        var actor=new Actor(l);
        var wokPos = POS.offset(3,0,3);
        var wokState = ModBlocks.WOK.get().defaultBlockState();
        l.setBlockAndUpdate(wokPos, wokState);
        var wok = (WokBlockEntity) l.getBlockEntity(wokPos);
        wok.restorePlacedOil(1);
        actor.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BEEF));
        wok.interact(actor, InteractionHand.MAIN_HAND);
        l.setBlockAndUpdate(wokPos.west(), Blocks.STONE.defaultBlockState());
        l.setBlockAndUpdate(wokPos.east(), WokBlock.withHandles(wokState,l,wokPos.east()));
        check(l.getBlockState(wokPos).getValue(WokBlock.LEFT_FOLDED)
                && l.getBlockState(wokPos).getValue(WokBlock.RIGHT_FOLDED), "both handles beside occupied cells");
        l.removeBlock(wokPos.west(),false);
        l.removeBlock(wokPos.east(),false);
        check(l.getBlockState(wokPos)==wokState && l.getBlockEntity(wokPos)==wok
                && wok.oilForDrop()==1 && wok.ingredients().size()==1 && wok.ingredients().getFirst().is(Items.BEEF)
                && actor.getMainHandItem().isEmpty() && drops(l)==0, "handle changes preserve oil and ingredient");
        l.removeBlock(wokPos,false);
        check(drops(l)==1, "one ingredient on wok removal");
        clean(l);
        for(boolean explosion:new boolean[]{false,true}){
            plant(l,crop(CropKind.BELL_PEPPER),7);BatchTwoHarvestAudit.upper(l,POS,actor,explosion);
        }
        for(var kind:CropKind.values()){
            var c=crop(kind);
            for(int age=0;age<8;age++){
                plant(l,c,age);var s=l.getBlockState(POS);
                check(PlantHalves.upper(l.getBlockState(POS.above()))==PlantHalves.needsUpper(s),kind+" stage "+age+" occupancy");
                check(s.getShape(l,POS).max(Direction.Axis.Y)<=1.0001,kind+" lower shape within cell");
                check(s.getCollisionShape(l,POS).isEmpty(),kind+" no plant collision");
                if(PlantHalves.needsUpper(s)){
                    var up=l.getBlockState(POS.above());check(up.canSurvive(l,POS.above())&&up.getShape(l,POS.above()).max(Direction.Axis.Y)<=1.0001,"upper survival and shape");
                }
            }
            int first=0;while(first<8&&!PlantHalves.needsUpper(c.getStateForAge(first)))first++;
            if(first<8){
                plant(l,c,first-1);l.setBlockAndUpdate(POS.above(),Blocks.GLASS.defaultBlockState());
                check(!c.isValidBonemealTarget(l,POS,l.getBlockState(POS)),kind+" blocked bonemeal target");
                c.growCrops(l,POS,l.getBlockState(POS));c.randomTick(l.getBlockState(POS),l,POS,l.random);
                check(l.getBlockState(POS).getValue(CropBlock.AGE)==first-1&&l.getBlockState(POS.above()).is(Blocks.GLASS),kind+" growth never overwrites ceiling");
                l.removeBlock(POS.above(),false);c.growCrops(l,POS,l.getBlockState(POS));
                check(PlantHalves.upper(l.getBlockState(POS.above())),kind+" growth installs upper");
                int age=l.getBlockState(POS).getValue(CropBlock.AGE);c.performBonemeal(l,l.random,POS.above(),l.getBlockState(POS.above()));
                check(l.getBlockState(POS).getValue(CropBlock.AGE)>=age,"upper bonemeal forwards to lower");
                for(boolean upper:new boolean[]{false,true})for(boolean creative:new boolean[]{false,true}){
                    plant(l,c,7);actor.gameMode.changeGameModeForPlayer(creative?GameType.CREATIVE:GameType.SURVIVAL);
                    check(actor.gameMode.destroyBlock(upper?POS.above():POS),"actual player break");
                    check(l.getBlockState(POS).isAir()&&l.getBlockState(POS.above()).isAir(),kind+" removes both halves");
                    check(creative?drops(l)==0:drops(l)>=1&&drops(l)<=3,kind+" single loot result creative="+creative);
                }
                // Legacy single-cell plant is repaired without changing age or replacing a solid block.
                clear(l);l.setBlock(POS,c.getStateForAge(7),2);l.setBlock(POS.above(),Blocks.GLASS.defaultBlockState(),2);
                check(!PlantHalves.sync(l,POS,l.getBlockState(POS))&&l.getBlockState(POS.above()).is(Blocks.GLASS),"legacy obstruction preserved");
                l.removeBlock(POS.above(),false);c.randomTick(l.getBlockState(POS),l,POS,l.random);
                check(PlantHalves.upper(l.getBlockState(POS.above())),"legacy mature plant repairs");
            }
            var wild=ModBlocks.wild(kind.wildId).get();clear(l);l.setBlockAndUpdate(POS.below(),Blocks.GRASS_BLOCK.defaultBlockState());
            l.setBlockAndUpdate(POS,wild.defaultBlockState());PlantHalves.sync(l,POS,l.getBlockState(POS));
            if(PlantHalves.needsUpper(wild.defaultBlockState())){
                check(PlantHalves.upper(l.getBlockState(POS.above())),kind+" wild two cells");
                clean(l);l.destroyBlock(POS.above(),true);check(l.getBlockState(POS).isAir()&&drops(l)>0&&drops(l)<=3,"wild upper one harvest");
            }
        }
        actor.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);actor.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        var pepper=crop(CropKind.BELL_PEPPER);plant(l,pepper,7);var hit=new BlockHitResult(Vec3.atCenterOf(POS.above()),Direction.NORTH,POS.above(),false);
        l.getBlockState(POS.above()).useWithoutItem(l,actor,hit);
        check(l.getBlockState(POS).getValue(CropBlock.AGE)==4&&drops(l)==2&&PlantHalves.upper(l.getBlockState(POS.above())),"upper pepper harvest resets both ages, still tall");
        l.getBlockState(POS.above()).useWithoutItem(l,actor,hit);check(drops(l)==2,"repeat upper harvest gives nothing");
        var scallion=crop(CropKind.SCALLION);plant(l,scallion,7);
        var knife=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("farmersdelight:iron_knife")));actor.setItemInHand(InteractionHand.MAIN_HAND,knife);
        l.getBlockState(POS.above()).useItemOn(knife,l,actor,InteractionHand.MAIN_HAND,hit);
        check(l.getBlockState(POS).getValue(CropBlock.AGE)==3&&l.getBlockState(POS.above()).isAir()&&drops(l)==2&&knife.getDamageValue()==1,"upper knife harvest removes upper once and costs one durability");
        for(var block:new Block[]{ModBlocks.WOK.get(),ModBlocks.CLAY_POT.get(),ModBlocks.STEAMER.get(),ModBlocks.CROCK.get(),ModBlocks.OIL_PRESS.get(),ModBlocks.GROCERY_SHELF.get(),ModBlocks.HANGING_SAUSAGE.get()}){
            for(var s:block.getStateDefinition().getPossibleStates()){var shape=s.getShape(l,POS);check(!shape.isEmpty()&&shape.min(Direction.Axis.Y)>=0&&shape.max(Direction.Axis.Y)<=1.001,"machine shape bounded: "+s);}
        }
        for(int count=1;count<=3;count++){
            var state=ModBlocks.STEAMER.get().defaultBlockState().setValue(dev.cfood.cantonesedelight.block.SteamerBlock.LAYERS,count);
            double expected=(4+4*count)/16.0;
            check(Math.abs(state.getCollisionShape(l,POS).max(Direction.Axis.Y)-expected)<.00001
                &&Math.abs(state.getShape(l,POS).max(Direction.Axis.Y)-expected)<.00001,"steamer collision and outline follow exact tray height "+count);
        }
        clear(l);l.setBlockAndUpdate(POS,ModBlocks.OIL_PRESS.get().defaultBlockState());var press=(ManualOilPressBlockEntity)l.getBlockEntity(POS);
        var cube=net.minecraft.world.phys.shapes.Shapes.block().bounds();
        check(l.getBlockState(POS).getShape(l,POS).bounds().equals(cube)&&l.getBlockState(POS).getCollisionShape(l,POS).bounds().equals(cube),"press uses 1x1x1 cube outline and collision");
        Gate5Audit.fillPress(press,"soybean",4,1);
        check(press.tryStart(actor),"real batch lowers handle");
        check(l.getBlockState(POS).getShape(l,POS).bounds().equals(cube),"press selection stays clean 1x1x1 during processing");
        l.setBlockAndUpdate(DISK.below(),Blocks.FARMLAND.defaultBlockState());l.setBlockAndUpdate(DISK,crop(CropKind.GINGER).getStateForAge(7));PlantHalves.sync(l,DISK,l.getBlockState(DISK));// Bypass placement/neighbor callbacks to model damaged disk data.
        for(int i=0;i<3;i++){
            var p=DISK.offset(i,4,0);
            var upper=switch(i){
                case 0 -> ModBlocks.ROASTING_OVEN.get().defaultBlockState();
                case 1 -> crop(CropKind.GINGER).getStateForAge(7);
                default -> ModBlocks.wild(CropKind.GINGER.wildId).get().defaultBlockState();
            };
            var chunk=l.getChunkAt(p);
            chunk.getSection(chunk.getSectionIndex(p.getY())).setBlockState(p.getX()&15,p.getY()&15,p.getZ()&15,upper.setValue(PlantHalves.HALF,DoubleBlockHalf.UPPER));
            chunk.setUnsaved(true);
        }
        server.saveEverything(false,true,true);
        CantoneseDelight.LOGGER.info("MODEL_BEHAVIOR SUCCESS platform={} reload={}",platform,Boolean.getBoolean("cantonesedelight.modelBehaviorReload"));
    }
    public static void run(MinecraftServer server,String platform){
        Gate131Audit.pending=true;
        server.overworld().setChunkForced(DISK.getX()>>4,DISK.getZ()>>4,true);
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int ticks;boolean done;public void tick(MinecraftServer s){if(s!=server||done||++ticks<50)return;done=true;
            try{verify(server,platform);Gate1Audit.passed=true;}catch(Throwable e){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("MODEL_BEHAVIOR FAILED "+platform,e);}finally{server.overworld().setChunkForced(DISK.getX()>>4,DISK.getZ()>>4,false);Gate131Audit.pending=false;server.halt(false);}
        }});
    }
}
