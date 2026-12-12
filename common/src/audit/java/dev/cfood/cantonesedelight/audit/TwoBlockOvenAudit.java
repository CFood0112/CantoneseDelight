package dev.cfood.cantonesedelight.audit;

import com.mojang.authlib.GameProfile;
import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.RoastingOvenBlock;
import dev.cfood.cantonesedelight.block.entity.RoastingOvenBlockEntity;
import dev.cfood.cantonesedelight.menu.RoastingOvenMenu;
import dev.cfood.cantonesedelight.registry.ModBlocks;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.*;
import java.util.*;

/** Isolated, real-server regression for the two-cell oven; never included in release builds. */
public final class TwoBlockOvenAudit {
    public static boolean pending;
    private static final BlockPos POS=new BlockPos(16,300,16),DISK=POS.offset(6,0,0);
    private static final AABB BOX=new AABB(POS).inflate(3);
    private static final String[] RAW={"raw_roast_goose","raw_roast_chicken","raw_crispy_roast_pork"};
    private static final String[] DONE={"roast_goose","roast_chicken","crispy_roast_pork"};
    private static void check(boolean ok,String message){Gate1Audit.require(ok,"TWO_BLOCK_OVEN: "+message);}
    private static Item item(String name){return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("cantonesedelight",name));}
    private static ItemStack stack(String name){return new ItemStack(item(name));}
    private static RoastingOvenBlock block(){return (RoastingOvenBlock)ModBlocks.ROASTING_OVEN.get();}
    private static final class Actor extends ServerPlayer {
        Actor(ServerLevel l){super(l.getServer(),l,new GameProfile(UUID.randomUUID(),"OvenAudit"),ClientInformation.createDefault());
            var transport=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
            new io.netty.channel.embedded.EmbeddedChannel(transport);
            connection=new net.minecraft.server.network.ServerGamePacketListenerImpl(l.getServer(),transport,this,net.minecraft.server.network.CommonListenerCookie.createInitial(getGameProfile(),false));
            setPos(POS.getX()+.5,POS.getY(),POS.getZ()+.5);
            gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        }
    }
    private static void cleanDrops(ServerLevel l){l.getEntitiesOfClass(ItemEntity.class,BOX).forEach(ItemEntity::discard);}
    private static void clear(ServerLevel l,BlockPos p){l.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(p.above(),Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(p.below(),Blocks.STONE.defaultBlockState());cleanDrops(l);}
    private static BlockPlaceContext context(Actor p,BlockPos pos){return new BlockPlaceContext(p,InteractionHand.MAIN_HAND,p.getMainHandItem(),new BlockHitResult(new Vec3(pos.getX()+.5,pos.getY(),pos.getZ()+.5),Direction.UP,pos.below(),false));}
    private static RoastingOvenBlockEntity place(ServerLevel l,Actor p,BlockPos pos,Direction facing){
        clear(l,pos);p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);p.setYRot(facing.getOpposite().toYRot());p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(block().asItem()));
        check(((BlockItem)block().asItem()).place(context(p,pos)).consumesAction(),"actual BlockItem places two halves facing "+facing);
        check(p.getMainHandItem().isEmpty(),"one oven item consumed");
        check(l.getBlockState(pos).getValue(RoastingOvenBlock.HALF)==DoubleBlockHalf.LOWER&&l.getBlockState(pos.above()).getValue(RoastingOvenBlock.HALF)==DoubleBlockHalf.UPPER,"lower/upper pair present");
        check(l.getBlockState(pos).getValue(RoastingOvenBlock.FACING)==facing&&l.getBlockState(pos.above()).getValue(RoastingOvenBlock.FACING)==facing,"both halves face together");
        check(l.getBlockEntity(pos) instanceof RoastingOvenBlockEntity&&l.getBlockEntity(pos.above())==null,"exactly one lower inventory BE");
        return (RoastingOvenBlockEntity)l.getBlockEntity(pos);
    }
    private static void ticks(RoastingOvenBlockEntity b,int count){for(int i=0;i<count;i++)RoastingOvenBlockEntity.tick(b.getLevel(),b.getBlockPos(),b.getBlockState(),b);}
    private static int drops(ServerLevel l,Item item){return l.getEntitiesOfClass(ItemEntity.class,BOX).stream().filter(e->e.getItem().is(item)).mapToInt(e->e.getItem().getCount()).sum();}
    private static void fillAll(RoastingOvenBlockEntity b,ServerLevel l){
        var tag=b.saveCustomOnly(l.registryAccess());var items=NonNullList.withSize(7,ItemStack.EMPTY);
        for(int i=0;i<3;i++){items.set(i,stack(RAW[i]));items.set(i+3,stack(DONE[i]));}items.set(6,new ItemStack(Items.COAL,7));ContainerHelper.saveAllItems(tag,items,l.registryAccess());b.loadCustomOnly(tag,l.registryAccess());
    }
    private static void verify(MinecraftServer s){
        var l=s.overworld();l.getChunkAt(POS);l.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false,s);var p=new Actor(l);
        var fuel=new ItemStack(Items.LAVA_BUCKET);
        fuel.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("audit"));
        for(var stack:List.of(fuel,new ItemStack(Items.LAVA_BUCKET))){
            check(dev.cfood.cantonesedelight.recipe.RoastingFuel.duration(stack)==20000
                &&ItemStack.matches(dev.cfood.cantonesedelight.recipe.RoastingFuel.fuelRemainder(stack),new ItemStack(Items.BUCKET)),"item fuel contract: named and plain lava both return one plain bucket after 20000 ticks");
        }
        for(boolean explosion:List.of(false,true)){
            place(l,p,POS,Direction.NORTH);BatchTwoHarvestAudit.upper(l,POS,p,explosion);
        }
        for(var direction:Direction.Plane.HORIZONTAL){var b=place(l,p,POS,direction);for(var pos:List.of(POS,POS.above())){
            check(l.getBlockState(pos).getCollisionShape(l,pos).bounds().equals(new AABB(0,0,0,1,1,1)),"each half occupies its own collision cell");
            check(l.getBlockState(pos).getBlock().getCloneItemStack(l,pos,l.getBlockState(pos)).is(block().asItem()),"pick-block either half returns oven");
            p.closeContainer();l.getBlockState(pos).useWithoutItem(l,p,new BlockHitResult(Vec3.atCenterOf(pos),direction,pos,false));
            check(p.containerMenu instanceof RoastingOvenMenu,"both halves open the oven menu");check(p.containerMenu.stillValid(p),"menu remains valid at either half");p.closeContainer();
        }}
        clear(l,POS);l.setBlockAndUpdate(POS.above(),Blocks.STONE.defaultBlockState());p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(block().asItem()));
        check(!((BlockItem)block().asItem()).place(context(p,POS)).consumesAction()&&p.getMainHandItem().getCount()==1&&l.isEmptyBlock(POS),"occupied upper cell rejects placement without consuming item");
        clear(l,POS);var pig=EntityType.PIG.create(l);pig.setPos(POS.getX()+.5,POS.getY()+1,POS.getZ()+.5);l.addFreshEntity(pig);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(block().asItem()));
        check(!((BlockItem)block().asItem()).place(context(p,POS)).consumesAction()&&l.isEmptyBlock(POS),"upper-cell entity blocks placement");pig.discard();
        var high=new BlockPos(16,l.getMaxBuildHeight()-1,16);l.getChunkAt(high);clear(l,high);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(block().asItem()));
        check(!((BlockItem)block().asItem()).place(context(p,high)).consumesAction()&&p.getMainHandItem().getCount()==1,"world ceiling rejects placement");l.setBlockAndUpdate(high.below(),Blocks.AIR.defaultBlockState());
        var b=place(l,p,POS,Direction.NORTH);for(int i=0;i<3;i++)b.setItem(i,stack(RAW[i]));b.setItem(6,new ItemStack(Items.COAL,2));ticks(b,1);
        check(l.getBlockState(POS).getValue(RoastingOvenBlock.LIT)&&l.getBlockState(POS.above()).getValue(RoastingOvenBlock.LIT),"processing light syncs to upper half");
        check(l.getBlockState(POS).getLightEmission()==13&&l.getBlockState(POS.above()).getLightEmission()==0,"only firebox emits block light");
        MachineStorageAudit.closed.accept(b,b.getItem(0).copy());
        check(b.progress(0)==1&&b.progress(1)==1&&b.progress(2)==1&&b.burnTime()==1599,"one lower ticker advances three lanes and burns one shared tick");ticks(b,1199);
        for(int i=0;i<3;i++)check(b.getItem(i).isEmpty()&&b.getItem(i+3).is(item(DONE[i])),"unchanged 1200-tick roasting output lane "+i);
        check(!l.getBlockState(POS).getValue(RoastingOvenBlock.LIT)&&!l.getBlockState(POS.above()).getValue(RoastingOvenBlock.LIT),"finished oven unlights both halves");int heat=b.burnTime();ticks(b,20);check(b.burnTime()==heat,"idle oven preserves retained fuel");
        for(boolean creative:List.of(false,true))for(boolean upper:List.of(false,true)){
            b=place(l,p,POS,Direction.EAST);fillAll(b,l);cleanDrops(l);p.gameMode.changeGameModeForPlayer(creative?GameType.CREATIVE:GameType.SURVIVAL);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.DIAMOND_PICKAXE));
            check(p.gameMode.destroyBlock(upper?POS.above():POS),"actual player break "+(upper?"upper":"lower")+" creative="+creative);
            check(l.isEmptyBlock(POS)&&l.isEmptyBlock(POS.above()),"breaking either half removes entire oven");check(drops(l,block().asItem())==(creative?0:1),"machine item drops exactly once, none in creative");
            for(int i=0;i<3;i++)check(drops(l,item(RAW[i]))==1&&drops(l,item(DONE[i]))==1,"all input/output contents drop once lane "+i);
            check(drops(l,Items.COAL)==7,"unburned fuel drops exactly once");cleanDrops(l);
        }
        b=place(l,p,POS,Direction.SOUTH);fillAll(b,l);cleanDrops(l);l.setBlockAndUpdate(POS.above(),Blocks.STONE.defaultBlockState());
        check(l.isEmptyBlock(POS)&&l.getBlockState(POS.above()).is(Blocks.STONE)&&drops(l,block().asItem())==1&&drops(l,Items.COAL)==7,"replacing upper preserves replacement and removes lower once");
        clear(l,POS);l.setBlockAndUpdate(POS,block().defaultBlockState());b=(RoastingOvenBlockEntity)l.getBlockEntity(POS);b.setItem(0,stack(RAW[0]));b.setItem(6,new ItemStack(Items.COAL,2));l.setBlockAndUpdate(POS.above(),Blocks.STONE.defaultBlockState());ticks(b,10);
        check(b.progress(0)==0&&b.getItem(6).getCount()==2&&b.burnTime()==0&&l.getBlockState(POS.above()).is(Blocks.STONE),"legacy blocked upper does not overwrite blocks, cook or consume fuel");l.setBlockAndUpdate(POS.above(),Blocks.AIR.defaultBlockState());ticks(b,1);
        check(l.getBlockState(POS.above()).is(block())&&b.progress(0)==1&&b.burnTime()==1599,"legacy oven safely fills free upper cell and resumes");
        var disk=place(l,p,DISK,Direction.WEST);fillAll(disk,l);ticks(disk,1);var tag=disk.saveCustomOnly(l.registryAccess());tag.putIntArray("Progress",new int[]{21,33,45});tag.putIntArray("Duration",new int[]{1200,1200,1200});tag.putInt("BurnTime",777);tag.putInt("TotalBurnTime",1600);disk.loadCustomOnly(tag,l.registryAccess());disk.setChanged();s.saveEverything(false,true,true);
        CantoneseDelight.LOGGER.info("TWO_BLOCK_OVEN CORE SUCCESS; disk fixture saved");
    }
    private static void reload(MinecraftServer s){
        var l=s.overworld();l.getChunkAt(DISK);var b=(RoastingOvenBlockEntity)l.getBlockEntity(DISK);check(b!=null&&l.getBlockEntity(DISK.above())==null,"restart retains one lower BE");
        check(l.getBlockState(DISK).getValue(RoastingOvenBlock.HALF)==DoubleBlockHalf.LOWER&&l.getBlockState(DISK.above()).getValue(RoastingOvenBlock.HALF)==DoubleBlockHalf.UPPER,"restart retains both halves");
        check(l.getBlockState(DISK).getValue(RoastingOvenBlock.FACING)==Direction.WEST&&l.getBlockState(DISK.above()).getValue(RoastingOvenBlock.FACING)==Direction.WEST,"restart retains facing");
        for(int i=0;i<3;i++)check(b.getItem(i).is(item(RAW[i]))&&b.getItem(i+3).is(item(DONE[i]))&&b.progress(i)==new int[]{21,33,45}[i],"restart retains inventories and full-width progress lane "+i);
        check(b.getItem(6).getCount()==7&&b.burnTime()==777&&b.totalBurnTime()==1600,"restart retains fuel and heat without catch-up");for(int i=0;i<3;i++)b.removeItem(i+3,1);ticks(b,1);check(b.progress(0)==22&&b.burnTime()==776&&l.getBlockState(DISK.above()).getValue(RoastingOvenBlock.LIT),"restored oven resumes once and syncs light");
    }
    public static void run(MinecraftServer server,String platform){
        pending=true;
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int ticks;boolean ran;public void tick(MinecraftServer s){if(s!=server||ran||++ticks<20)return;ran=true;try{
            if(Boolean.getBoolean("cantonesedelight.twoBlockOvenReload"))reload(s);else verify(s);
            Gate1Audit.passed=true;CantoneseDelight.LOGGER.info("TWO_BLOCK_OVEN {} SUCCESS platform={}",Boolean.getBoolean("cantonesedelight.twoBlockOvenReload")?"DISK RESTART":"SERVER AUDIT",platform);
        }catch(Throwable e){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("TWO_BLOCK_OVEN FAILED platform="+platform,e);}finally{pending=false;s.halt(false);}}});
    }
}
