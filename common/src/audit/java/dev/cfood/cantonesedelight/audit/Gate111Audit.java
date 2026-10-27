package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.entity.*;
import dev.cfood.cantonesedelight.block.entity.WokBlockEntity.Phase;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.*;
import java.util.*;

/** Audit-only values and two-stage fixture. Never registers a production recipe or dish. */
public final class Gate111Audit {
    public static boolean pending;
    static final BlockPos POS=new BlockPos(16,300,16),SAVED=new BlockPos(48,300,16);
    static final WokParameters TEST=new WokParameters(4,1,8,4,5,3,2);
    static void check(boolean ok,String message){Gate1Audit.require(ok,"Gate11.1: "+message);}
    static void configure(MinecraftServer s,WokParameters parameters){
        WokRuntime.configure(s,new WokRuntime.Setup(parameters,
            items->matches(items,Items.CARROT,ModItems.SOY_SAUCE.get()),
            (one,two)->matches(one,Items.CARROT,ModItems.SOY_SAUCE.get())&&matches(two,Items.POTATO,Items.SUGAR)
                ?Optional.of(new WokRuntime.Outcome(ResourceLocation.parse("cantonesedelight:audit_wok_only"),new ItemStack(Items.BAKED_POTATO,2))):Optional.empty()));
    }
    static boolean matches(List<ItemStack> items,Item a,Item b){return items.size()==2&&items.stream().allMatch(i->i.getCount()==1)&&items.stream().filter(i->i.is(a)).count()==1&&items.stream().filter(i->i.is(b)).count()==1;}
    static ServerPlayer actor(WokBlockEntity wok){var p=(ServerPlayer)Gate2ContentAudit.actor((ServerLevel)wok.getLevel());p.setPos(wok.getBlockPos().getX()+.5,300,wok.getBlockPos().getZ()+2.5);return p;}
    static AABB box(BlockPos p){return new AABB(p).inflate(2);}
    static void clean(ServerLevel l,BlockPos p){l.getEntitiesOfClass(ItemEntity.class,box(p)).forEach(ItemEntity::discard);}
    static void heat(WokBlockEntity b,boolean lit){b.getLevel().setBlockAndUpdate(b.getBlockPos().below(),Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT,lit));}
    static WokBlockEntity fresh(ServerLevel l,BlockPos pos){l.getChunk(pos);l.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(pos.below(),Blocks.CAMPFIRE.defaultBlockState());l.setBlockAndUpdate(pos,ModBlocks.WOK.get().defaultBlockState());clean(l,pos);return (WokBlockEntity)l.getBlockEntity(pos);}
    static void click(WokBlockEntity b,Player p,ItemStack held){if(held.isEmpty()&&!p.getMainHandItem().isEmpty()){int slot=-1;for(int i=0;i<9;i++)if(p.getInventory().getItem(i).isEmpty()){slot=i;break;}if(slot<0)throw new IllegalStateException("Empty-hand fixture requires an empty hotbar slot");p.getInventory().selected=slot;}p.setItemInHand(InteractionHand.MAIN_HAND,held);var hit=new BlockHitResult(Vec3.atCenterOf(b.getBlockPos()),Direction.UP,b.getBlockPos(),false);if(held.isEmpty())b.getBlockState().useWithoutItem(b.getLevel(),p,hit);else b.getBlockState().useItemOn(held,b.getLevel(),p,InteractionHand.MAIN_HAND,hit);}
    static void ticks(WokBlockEntity b,int count){for(int i=0;i<count;i++)WokBlockEntity.tick(b.getLevel(),b.getBlockPos(),b.getBlockState(),b);}
    static ItemStack namedCarrot(){var s=new ItemStack(Items.CARROT);s.set(DataComponents.CUSTOM_NAME,Component.literal("Gate111 ordered input"));return s;}
    static void oil(WokBlockEntity b,Player p){click(b,p,new ItemStack(ModItems.COOKING_OIL.get()));}
    static void one(WokBlockEntity b,Player p){click(b,p,namedCarrot());click(b,p,new ItemStack(ModItems.SOY_SAUCE.get()));}
    static void two(WokBlockEntity b,Player p){click(b,p,new ItemStack(Items.POTATO));click(b,p,new ItemStack(Items.SUGAR));}
    static ItemStack spatula(){return new ItemStack(ModItems.WOK_SPATULA.get());}
    static int drops(WokBlockEntity b,Item item){return Gate2ContentAudit.drops((ServerLevel)b.getLevel(),box(b.getBlockPos()),item);}
    static int inventory(Player p,Item item){return Gate2ContentAudit.inventoryCount(p,item);}
    static WokBlockEntity stageOne(ServerLevel l,BlockPos pos){var b=fresh(l,pos);var p=actor(b);oil(b,p);one(b,p);ticks(b,1);check(b.phase()==Phase.STAGE_1&&b.oilCharges()==3&&b.stageOneIngredientCount()==2,"valid first stage reserves one oil and locks ordered prefix");return b;}
    static WokBlockEntity stageTwoPrep(ServerLevel l,BlockPos pos){var b=stageOne(l,pos);ticks(b,4);click(b,actor(b),spatula());return b;}
    static WokBlockEntity stageTwo(ServerLevel l,BlockPos pos){var b=stageTwoPrep(l,pos);var p=actor(b);two(b,p);click(b,p,spatula());return b;}
    static WokBlockEntity done(ServerLevel l,BlockPos pos){var b=stageTwo(l,pos);ticks(b,5);return b;}
    static void defaultsAndInputs(MinecraftServer s){var l=s.overworld();var b=fresh(l,POS);var p=actor(b);
        check(WokRuntime.setup(s).isEmpty(),"release has no implicit test parameters or recipe provider");
        var bottle=new ItemStack(ModItems.COOKING_OIL.get(),2);click(b,p,bottle);check(bottle.getCount()==2&&b.oilCharges()==0,"unconfigured oil safely refused without consuming bottle");
        configure(s,TEST);
        var carrots=namedCarrot();carrots.setCount(3);click(b,p,carrots);check(carrots.getCount()==2&&b.ingredients().size()==1,"one successful world interaction consumes exactly one component-preserving item");
        var sauce=new ItemStack(ModItems.SOY_SAUCE.get(),2);click(b,p,sauce);check(sauce.getCount()==1&&b.ingredients().get(0).is(Items.CARROT)&&b.ingredients().get(1).is(ModItems.SOY_SAUCE.get()),"actual insertion order persisted");
        var off=new ItemStack(Items.APPLE);p.setItemInHand(InteractionHand.OFF_HAND,off);b.interact(p,InteractionHand.OFF_HAND);check(off.getCount()==1&&b.ingredients().size()==2,"offhand cannot duplicate insertion");
        var diamond=new ItemStack(Items.DIAMOND);click(b,p,diamond);check(diamond.getCount()==1&&b.ingredients().size()==2,"broad cooking-material acceptance rejects unrelated items");
        p.getInventory().clearContent();p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);check(inventory(p,ModItems.SOY_SAUCE.get())==1&&inventory(p,Items.GLASS_BOTTLE)==0,"LIFO returns original sauce, not empty glass");
        click(b,p,ItemStack.EMPTY);check(b.ingredients().isEmpty()&&p.getInventory().items.stream().anyMatch(i->ItemStack.matches(i,namedCarrot())),"last pre-start input returned with components");click(b,p,ItemStack.EMPTY);check(inventory(p,Items.CARROT)==1,"repeated empty withdrawal does not duplicate");
        p.setShiftKeyDown(false);for(int i=0;i<12;i++)click(b,p,new ItemStack(Items.APPLE));check(b.ingredients().size()==12,"no invented eight-slot capacity");
        Gate2ContentAudit.fill(p);p.getInventory().setItem(8,ItemStack.EMPTY);p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);check(b.ingredients().size()==11&&inventory(p,Items.APPLE)==1,"withdrawal uses the last empty hand slot without losing input");
        b=fresh(l,POS);p=actor(b);Gate2ContentAudit.fill(p);click(b,p,new ItemStack(ModItems.COOKING_OIL.get(),2));check(b.oilCharges()==4&&drops(b,Items.GLASS_BOTTLE)==1,"oil accepts existing cooking_oil and returns one glass even with full inventory; oil="+b.oilCharges()+" drops="+drops(b,Items.GLASS_BOTTLE)+" inv="+inventory(p,Items.GLASS_BOTTLE));
        click(b,p,new ItemStack(ModItems.COOKING_OIL.get(),2));bottle=new ItemStack(ModItems.COOKING_OIL.get());click(b,p,bottle);check(b.oilCharges()==8&&bottle.getCount()==1&&drops(b,Items.GLASS_BOTTLE)==2,"full oil reserve refuses whole bottle without overflow");
        b=fresh(l,POS);p=actor(b);one(b,p);ticks(b,20);check(b.phase()==Phase.IDLE,"no oil cannot start");oil(b,p);heat(b,false);ticks(b,20);check(b.phase()==Phase.IDLE&&b.oilCharges()==4,"no heat cannot start or reserve oil");
    }
    static void stagesAndHeat(MinecraftServer s){var l=s.overworld();var b=stageOne(l,POS);var p=actor(b);
        click(b,p,spatula());check(!b.stageOneStirred(),"early spatula cannot satisfy stage one time");
        var extra=new ItemStack(Items.POTATO);click(b,p,extra);p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);p.setShiftKeyDown(false);check(extra.getCount()==1&&b.ingredients().size()==2,"stage one locks insertion and withdrawal");
        ticks(b,2);heat(b,false);long before=b.phaseElapsedTicks();ticks(b,20);check(b.phaseElapsedTicks()==before&&b.phase()==Phase.STAGE_1,"unlit campfire pauses without resetting phase");
        l.setDayTime(l.getDayTime()+240000);ticks(b,1);check(b.phaseElapsedTicks()==before,"world-time jump does not advance cooking");
        l.setBlockAndUpdate(POS.below(),Blocks.STONE.defaultBlockState());ticks(b,1);check(b.phaseElapsedTicks()==before,"stone not a heat source");
        var stove=BuiltInRegistries.BLOCK.get(ResourceLocation.parse("farmersdelight:stove")).defaultBlockState();
        if(stove.hasProperty(BlockStateProperties.LIT))stove=stove.setValue(BlockStateProperties.LIT,true);l.setBlockAndUpdate(POS.below(),stove);ticks(b,1);check(b.phaseElapsedTicks()==before+1,"locked FD stove actually provides heat");
        heat(b,true);ticks(b,50);check(b.phase()==Phase.STAGE_1&&b.phaseElapsedTicks()==4&&!b.stageOneStirred(),"time alone cannot pass first stage");
        click(b,p,ItemStack.EMPTY);click(b,p,new ItemStack(Items.STICK));check(b.phase()==Phase.STAGE_1&&!b.stageOneStirred(),"empty hand and ordinary tool cannot stir");
        var tool=spatula();click(b,p,tool);check(b.phase()==Phase.STAGE_2&&b.stageOneStirred()&&!b.stageTwoStirred()&&b.phaseElapsedTicks()==0,"first stir opens second-stage preparation, not second stir");
        click(b,p,tool);ticks(b,50);check(!b.stageTwoStirred()&&b.phaseElapsedTicks()==0,"repeated first stir with incomplete second stage cannot advance, prep has no countdown");
        p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);p.setShiftKeyDown(false);check(b.ingredients().size()==2,"stage-two preparation cannot withdraw already-cooking first-stage inputs");
        two(b,p);check(b.ingredients().size()==4&&b.stageOneIngredientCount()==2&&b.ingredients().get(2).is(Items.POTATO),"only stage-two preparation accepts second-stage inputs");
        // Changes to future balance must not alter the already-reserved batch.
        configure(s,new WokParameters(2,1,10,40,50,30,20));
        click(b,p,tool);check(b.stageTwoStirred()&&b.phase()==Phase.STAGE_2&&b.phaseElapsedTicks()==0&&b.phaseDurationTicks()==5,"independent second stir locks batch and uses saved stage duration");
        click(b,p,tool);click(b,p,tool);extra=new ItemStack(Items.CARROT);click(b,p,extra);check(b.phase()==Phase.STAGE_2&&b.phaseElapsedTicks()==0&&extra.getCount()==1&&b.ingredients().size()==4,"one interaction never skips stages; repeats do not advance or append");
        check(tool.getDamageValue()==0&&tool.getCount()==1,"spatula durability and item unchanged");
        ticks(b,2);heat(b,false);ticks(b,50);check(b.phaseElapsedTicks()==2&&b.stageTwoStirred(),"second-stage loss of heat preserves timer and stir flag");
        heat(b,true);ticks(b,3);check(b.phase()==Phase.DONE&&b.phaseDurationTicks()==3&&b.ingredients().isEmpty()&&b.oilCharges()==3&&drops(b,Items.GLASS_BOTTLE)==1,"stage two needs its time, produces DONE and returns sauce glass exactly once");
        heat(b,false);ticks(b,50);check(b.phase()==Phase.DONE&&b.phaseElapsedTicks()==0,"DONE safe window pauses without heat");heat(b,true);ticks(b,3);check(b.phase()==Phase.OVERCOOKING,"DONE enters overcooking after saved safe duration");
        heat(b,false);ticks(b,50);check(b.phaseElapsedTicks()==0&&b.phase()==Phase.OVERCOOKING,"overcooking pauses without heat");heat(b,true);ticks(b,2);check(b.phase()==Phase.BURNT,"overcooking reaches burnt");
        p.getInventory().clearContent();click(b,p,ItemStack.EMPTY);click(b,p,ItemStack.EMPTY);ticks(b,30);check(inventory(p,ModItems.BURNT_MESS.get())==1&&inventory(p,Items.BAKED_POTATO)==0&&b.phase()==Phase.IDLE&&drops(b,Items.GLASS_BOTTLE)==1,"burnt collected once, no cooked result or repeated glass");
        configure(s,TEST);
        for(boolean warning:List.of(false,true)){b=done(l,POS);if(warning)ticks(b,3);p=actor(b);click(b,p,ItemStack.EMPTY);click(b,p,ItemStack.EMPTY);check(inventory(p,Items.BAKED_POTATO)==2&&b.phase()==Phase.IDLE,"DONE/OVERCOOKING result remains collectible exactly once");}
    }
    static void breakCases(MinecraftServer s){var l=s.overworld();for(int scenario=0;scenario<7;scenario++){
        WokBlockEntity b;
        if(scenario==0){b=fresh(l,POS);var p=actor(b);oil(b,p);one(b,p);}
        else if(scenario==1)b=stageOne(l,POS);
        else if(scenario==2)b=stageTwoPrep(l,POS);
        else if(scenario==3)b=stageTwo(l,POS);
        else {b=done(l,POS);if(scenario>=5)ticks(b,3);if(scenario==6)ticks(b,2);}
        int glassBefore=drops(b,Items.GLASS_BOTTLE);var p=actor(b);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_PICKAXE));
        check(p.gameMode.destroyBlock(POS),"survival breaks Wok scenario="+scenario);b.releaseOnRemoval();
        check(Gate2ContentAudit.drops(l,box(POS),ModItems.WOK.get())==1,"one Wok item, repeated removal cannot duplicate contents");
        check(Gate2ContentAudit.drops(l,box(POS),Items.CARROT)==(scenario<=3?1:0)&&Gate2ContentAudit.drops(l,box(POS),ModItems.SOY_SAUCE.get())==(scenario<=3?1:0),"raw inputs refunded only before completion");
        check(Gate2ContentAudit.drops(l,box(POS),Items.POTATO)==(scenario==3?1:0)&&Gate2ContentAudit.drops(l,box(POS),Items.SUGAR)==(scenario==3?1:0),"second-stage raw inputs refunded without extra products");
        check(Gate2ContentAudit.drops(l,box(POS),Items.BAKED_POTATO)==(scenario==4||scenario==5?2:0)&&Gate2ContentAudit.drops(l,box(POS),ModItems.BURNT_MESS.get())==(scenario==6?1:0),"phase-specific finished/burnt settlement only");
        check(Gate2ContentAudit.drops(l,box(POS),Items.GLASS_BOTTLE)==glassBefore,"breaking never emits sauce remainder a second time");
        var dropped=l.getEntitiesOfClass(ItemEntity.class,box(POS)).stream().filter(e->e.getItem().is(ModItems.WOK.get())).findFirst().orElseThrow();var wokItem=dropped.getItem().copy();dropped.discard();
        int expectedOil=scenario<=3?4:3;check(wokItem.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt("WokOilCharges")==expectedOil,"remaining plus interrupted reserved oil retained on dropped Wok");
        p.setItemInHand(InteractionHand.MAIN_HAND,wokItem);var hit=new BlockHitResult(Vec3.atBottomCenterOf(POS),Direction.UP,POS.below(),false);check(wokItem.useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,hit)).consumesAction(),"oil-bearing Wok re-places normally");
        var replacement=(WokBlockEntity)l.getBlockEntity(POS);check(replacement.oilCharges()==expectedOil&&replacement.phase()==Phase.IDLE&&replacement.ingredients().isEmpty(),"replaced Wok restores only oil, not old inputs/progress/results");
        var held=new ItemStack(Items.APPLE);p.setItemInHand(InteractionHand.MAIN_HAND,held);b.interact(p,InteractionHand.MAIN_HAND);check(held.getCount()==1&&replacement.ingredients().isEmpty(),"stale removed BE cannot accept input");
    }}
    static void preparePersistence(MinecraftServer s){var l=s.overworld();for(int i=0;i<7;i++){
        var pos=SAVED.offset(i*4,0,0);WokBlockEntity b;
        if(i==0){b=fresh(l,pos);var p=actor(b);oil(b,p);one(b,p);}
        else if(i==1){b=stageOne(l,pos);ticks(b,2);}
        else if(i==2)b=stageTwoPrep(l,pos);
        else if(i==3){b=stageTwo(l,pos);ticks(b,2);}
        else {b=done(l,pos);if(i>=5)ticks(b,3);if(i==6)ticks(b,2);else ticks(b,1);}
        heat(b,false);b.setChanged();
    }}
    static void reload(MinecraftServer s){var l=s.overworld();for(int i=0;i<7;i++){
        var pos=SAVED.offset(i*4,0,0);l.getChunk(pos);var b=(WokBlockEntity)l.getBlockEntity(pos);check(b!=null,"actual disk-loaded Wok exists");
        var expected=new Phase[]{Phase.IDLE,Phase.STAGE_1,Phase.STAGE_2,Phase.STAGE_2,Phase.DONE,Phase.OVERCOOKING,Phase.BURNT}[i];
        long elapsed=new long[]{0,2,0,2,1,1,0}[i];check(b.phase()==expected&&b.phaseElapsedTicks()==elapsed&&b.oilCharges()==(i==0?4:3),"new JVM restores phase/effective elapsed/oil scenario="+i);
        check(b.stageOneStirred()==(i>=2)&&b.stageTwoStirred()==(i>=3),"new JVM restores independent stir flags");
        if(i<=3){var in=b.ingredients();check(in.size()==(i==3?4:2)&&ItemStack.matches(in.getFirst(),namedCarrot())&&in.get(1).is(ModItems.SOY_SAUCE.get())&&b.stageOneIngredientCount()==(i==0?0:2),"new JVM preserves order, components and stage boundary");}
        var before=b.saveCustomOnly(s.registryAccess());ticks(b,40);check(before.equals(b.saveCustomOnly(s.registryAccess())),"paused disk snapshot remains exact; no offline catch-up");
        if(i==1){heat(b,true);ticks(b,2);check(b.phaseElapsedTicks()==4&&!b.stageOneStirred(),"restored first stage resumes then waits for stir");}
        if(i==2){var p=actor(b);heat(b,true);two(b,p);click(b,p,spatula());ticks(b,5);check(b.phase()==Phase.DONE,"restored preparation accepts second stage and finishes normally");}
        if(i==3){int bottles=drops(b,Items.GLASS_BOTTLE);heat(b,true);ticks(b,3);check(b.phase()==Phase.DONE&&drops(b,Items.GLASS_BOTTLE)==bottles+1,"restored active batch finishes and emits one saved sauce remainder");}
        if(i>=4){int bottles=drops(b,Items.GLASS_BOTTLE);var p=actor(b);click(b,p,ItemStack.EMPTY);click(b,p,ItemStack.EMPTY);check(inventory(p,i==6?ModItems.BURNT_MESS.get():Items.BAKED_POTATO)==(i==6?1:2)&&drops(b,Items.GLASS_BOTTLE)==bottles,"restored finished/burnt batch settles once without replaying remainder");}
    }}
    private static void verify(MinecraftServer s,String platform){
        if(Boolean.getBoolean("cantonesedelight.gate111Reload")){configure(s,TEST);reload(s);}
        else {defaultsAndInputs(s);stagesAndHeat(s);breakCases(s);preparePersistence(s);}
        check(ModItems.ids().size()==66&&s.getRecipeManager().getRecipes().stream().filter(r->r.id().getNamespace().equals("cantonesedelight")).count()==47,"no formal dishes or recipes added");
        Gate1Audit.passed=true;CantoneseDelight.LOGGER.info("GATE111 {} SUCCESS platform={}",Boolean.getBoolean("cantonesedelight.gate111Reload")?"NEW JVM RELOAD":"CORE AND SAVE",platform);
    }
    public static void run(MinecraftServer s,String platform){
        pending=true;for(int x=0;x<=5;x++)for(int z=0;z<=2;z++)s.overworld().setChunkForced(x,z,true);
        dev.architectury.event.events.common.TickEvent.SERVER_POST.register(new dev.architectury.event.events.common.TickEvent.Server(){
            int warm;boolean done;
            public void tick(MinecraftServer current){
                if(current!=s||done||++warm<30)return;done=true;
                try{verify(s,platform);}catch(Throwable failure){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GATE111 FAILED platform="+platform,failure);}
                finally{pending=false;for(int x=0;x<=5;x++)for(int z=0;z<=2;z++)s.overworld().setChunkForced(x,z,false);s.halt(false);}
            }
        });
    }
}
