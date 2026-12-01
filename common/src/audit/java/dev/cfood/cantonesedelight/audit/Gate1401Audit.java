package dev.cfood.cantonesedelight.audit;

import com.mojang.authlib.GameProfile;
import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.FermentationCrockBlock.Stage;
import dev.cfood.cantonesedelight.block.entity.FermentationCrockBlockEntity;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;

/** Targeted Crock-only regression. Does not run old Gates or shorten production recipe times. */
public final class Gate1401Audit {
    static final BlockPos POS=new BlockPos(16,300,16),DISK=POS.offset(4,0,0);
    static final AABB BOX=new AABB(POS).inflate(10);
    static void check(boolean ok,String message){Gate1Audit.require(ok,"Gate14.0.1: "+message);}
    static final class Actor extends ServerPlayer {
        final List<String> messages=new ArrayList<>();
        Actor(ServerLevel level){super(level.getServer(),level,new GameProfile(UUID.randomUUID(),"CrockAudit"),ClientInformation.createDefault());
            connection=new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(),new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND),this,net.minecraft.server.network.CommonListenerCookie.createInitial(getGameProfile(),false));
            setPos(16.5,300,16.5);
        }
        @Override public void displayClientMessage(Component text,boolean actionBar){messages.add(text.getString());}
    }
    static void click(FermentationCrockBlockEntity c,Actor p,ItemStack held){Gate4Audit.click(c,p,held);}
    static void clearDrops(ServerLevel l){l.getEntitiesOfClass(ItemEntity.class,BOX).forEach(ItemEntity::discard);}
    static FermentationCrockBlockEntity fresh(ServerLevel l,Actor p){var c=Gate4Audit.crock(l,POS);clearDrops(l);p.getInventory().clearContent();p.setShiftKeyDown(false);p.messages.clear();return c;}
    static void unchangedOpen(FermentationCrockBlockEntity c,int size,int water){
        check(c.stage()==Stage.OPEN&&c.ingredients().size()==size&&c.waterCharge()==water&&c.remainingTicks()==0&&c.pendingResult().isEmpty(),"wrong/missing/extra combination remains open, unlocked, no time/result/water use");
    }
    static void withdraw(FermentationCrockBlockEntity c,Actor p){p.setShiftKeyDown(true);click(c,p,ItemStack.EMPTY);p.setShiftKeyDown(false);}
    static ItemStack namedCarrot(){var result=new ItemStack(Items.CARROT);result.set(DataComponents.CUSTOM_NAME,Component.literal("Crock component probe"));return result;}
    static void verify(MinecraftServer s,String platform){
        var l=s.overworld();l.getChunkAt(POS);l.getChunkAt(DISK);var p=new Actor(l);
        var recipes=s.getRecipeManager().getRecipes().stream().filter(h->h.value().getType()==ModRecipes.FERMENTING.get()).toList();
        check(recipes.size()==2,"exactly two production fermentation recipes");
        for(var h:recipes){var r=(dev.cfood.cantonesedelight.recipe.FermentingRecipe)h.value();boolean soy=r.result().is(ModItems.SOY_SAUCE.get());check(r.time()==(soy?120000:72000)&&r.water()==(soy?1:0)&&r.result().getCount()==(soy?8:4),"unchanged frozen recipe "+h.id());}
        var c=fresh(l,p);
        for(Item item:List.of(Items.CARROT,Items.POTATO,Items.BEEF,ModItems.SOYBEAN.get(),ModItems.SALT.get(),Items.SUGAR)){
            int before=c.ingredients().size();click(c,p,new ItemStack(item,2));check(c.ingredients().size()==before+1&&c.ingredients().getLast().is(item)&&p.getMainHandItem().getCount()==1,"broad cooking material admitted one at a time: "+item);
        }
        check(!new ItemStack(Items.SUGAR).has(DataComponents.FOOD)&&!new ItemStack(ModItems.SALT.get()).has(DataComponents.FOOD),"salt/sugar use existing cooking tag, not food-only admission");
        click(c,p,new ItemStack(Items.WATER_BUCKET));check(c.waterCharge()==1&&inventoryCount(p,Items.BUCKET)==1,"wrong mix still accepts one separate water charge and returns bucket");
        click(c,p,ItemStack.EMPTY);Gate4Audit.ticks(c,200);unchangedOpen(c,6,1);
        check(p.messages.isEmpty(),"wrong combination gives no recipe-candidate/invalid/incomplete/conflict hint");
        Item[] reverse={Items.SUGAR,ModItems.SALT.get(),ModItems.SOYBEAN.get(),Items.BEEF,Items.POTATO,Items.CARROT};
        for(Item item:reverse){int before=inventoryCount(p,item);withdraw(c,p);check(inventoryCount(p,item)==before+1,"LIFO returns exactly one original "+item);}
        unchangedOpen(c,0,1);for(Item item:reverse)check(inventoryCount(p,item)==2,"insert/withdraw preserves original two-item supply "+item);
        click(c,p,new ItemStack(Items.GLASS_BOTTLE));check(c.waterCharge()==0&&inventoryCount(p,Items.POTION)==1&&inventoryCount(p,Items.BUCKET)==1,"recover water with supplied bottle without another free bucket");
        check(p.messages.isEmpty(),"withdraw/recovery does not expose recipe status");
        c=fresh(l,p);
        for(Item item:List.of(Items.DIAMOND,Items.IRON_SWORD,Items.DIRT,Items.REDSTONE)){
            var held=new ItemStack(item);click(c,p,held);check(c.ingredients().isEmpty()&&ItemStack.matches(p.getMainHandItem(),new ItemStack(item)),"non-cooking material silently refused unchanged: "+item);
        }
        click(c,p,PotionContents.createItemStack(Items.POTION,Potions.POISON));check(c.ingredients().isEmpty()&&c.waterCharge()==0&&p.getMainHandItem().is(Items.POTION),"poison potion is neither water nor a cooking material");
        click(c,p,ItemStack.EMPTY);unchangedOpen(c,0,0);check(p.messages.isEmpty(),"nonfood/empty seal has no recipe hint");
        // No fermentation candidates at all: normal food, tag-only material and water still enter.
        var manager=s.getRecipeManager();var original=new ArrayList<RecipeHolder<?>>(manager.getRecipes());
        try{
            manager.replaceRecipes(original.stream().filter(h->h.value().getType()!=ModRecipes.FERMENTING.get()).toList());
            c=fresh(l,p);click(c,p,new ItemStack(Items.CARROT));click(c,p,stack("salt",1));click(c,p,stack("soy_sauce_mash",1));click(c,p,new ItemStack(Items.WATER_BUCKET));click(c,p,ItemStack.EMPTY);
            unchangedOpen(c,3,1);check(p.messages.isEmpty(),"admission works with zero fermentation recipes; missing candidates cannot leak");
        }finally{manager.replaceRecipes(original);}
        // A valid recipe plus one extra ingredient must stay editable, with water unchanged.
        c=fresh(l,p);click(c,p,stack("soy_sauce_mash",1));click(c,p,PotionContents.createItemStack(Items.POTION,Potions.WATER));click(c,p,new ItemStack(Items.SUGAR));click(c,p,ItemStack.EMPTY);unchangedOpen(c,2,1);
        withdraw(c,p);check(c.ingredients().size()==1&&inventoryCount(p,Items.SUGAR)==1,"extra cooking ingredient can be withdrawn before starting");
        // Ambiguous real match is also silent and non-destructive.
        var soy=recipes.stream().filter(h->((dev.cfood.cantonesedelight.recipe.FermentingRecipe)h.value()).water()==1).findFirst().orElseThrow();
        try{
            var duplicated=new ArrayList<RecipeHolder<?>>(original);duplicated.add(new RecipeHolder<>(net.minecraft.resources.ResourceLocation.parse("gate1401audit:duplicate_soy"),soy.value()));manager.replaceRecipes(duplicated);
            click(c,p,ItemStack.EMPTY);unchangedOpen(c,1,1);check(p.messages.isEmpty(),"ambiguous matches silently preserve open inputs/water");
        }finally{manager.replaceRecipes(original);}
        // Sealed snapshots, early opening, and complete production-duration fermentation.
        click(c,p,ItemStack.EMPTY);check(c.stage()==Stage.SEALED&&c.remainingTicks()==120000&&c.pendingResult().getCount()==8,"soy sauce still seals only complete unique recipe");
        click(c,p,new ItemStack(Items.CARROT));check(p.getMainHandItem().is(Items.CARROT)&&c.ingredients().size()==1,"sealed batch remains locked");
        Gate4Audit.ticks(c,123);c=Gate4Audit.roundtrip(l,c);check(c.remainingTicks()==119877&&c.waterCharge()==1&&c.pendingResult().getCount()==8,"sealed NBT preserves exact progress, water and result");
        click(c,p,ItemStack.EMPTY);check(c.stage()==Stage.OPEN&&c.remainingTicks()==0&&c.ingredients().isEmpty()&&inventoryCount(p,ModItems.SOY_SAUCE_MASH.get())==1&&c.waterCharge()==1,"early opening refunds original mash, clears progress, retains decanted water");
        c=fresh(l,p);click(c,p,stack("soy_sauce_mash",1));click(c,p,ItemStack.EMPTY);unchangedOpen(c,1,0);check(p.messages.isEmpty(),"missing water remains open without hint");
        click(c,p,PotionContents.createItemStack(Items.POTION,Potions.WATER));check(c.waterCharge()==1&&inventoryCount(p,Items.GLASS_BOTTLE)==1,"valid soy water bottle returns exactly one empty bottle");
        click(c,p,new ItemStack(Items.WATER_BUCKET));check(c.waterCharge()==1&&p.getMainHandItem().is(Items.WATER_BUCKET)&&inventoryCount(p,Items.BUCKET)==0,"capacity-only second charge rejection preserves held bucket");
        click(c,p,ItemStack.EMPTY);Gate4Audit.ticks(c,119999);check(c.stage()==Stage.SEALED&&c.remainingTicks()==1,"not done before exact production time");Gate4Audit.ticks(c,1);
        check(c.stage()==Stage.READY&&c.pendingResult().getCount()==8&&c.ingredients().isEmpty()&&c.waterCharge()==0,"full production time creates eight soy servings and consumes one water");
        click(c,p,ItemStack.EMPTY);check(c.pendingResult().getCount()==8&&inventoryCount(p,ModItems.SOY_SAUCE.get())==0,"no empty bottle means no free bottled output");
        click(c,p,new ItemStack(Items.GLASS_BOTTLE,8));for(int i=0;i<7;i++)c.interact(p,InteractionHand.MAIN_HAND);
        check(c.stage()==Stage.OPEN&&c.pendingResult().isEmpty()&&inventoryCount(p,ModItems.SOY_SAUCE.get())==8&&inventoryCount(p,Items.GLASS_BOTTLE)==1,"eight supplied bottles yield exactly eight soy sauce; original water bottle remains");
        c=fresh(l,p);click(c,p,stack("tofu",1));click(c,p,stack("salt",1));click(c,p,new ItemStack(Items.WATER_BUCKET));click(c,p,ItemStack.EMPTY);unchangedOpen(c,2,1);check(p.messages.isEmpty(),"bean curd with extra water stays open, no candidate-based rejection or hint");
        click(c,p,new ItemStack(Items.GLASS_BOTTLE));check(c.waterCharge()==0&&inventoryCount(p,Items.BUCKET)==1&&inventoryCount(p,Items.POTION)==1,"extra water recovered with supplied bottle; bucket not duplicated");
        click(c,p,ItemStack.EMPTY);check(c.stage()==Stage.SEALED&&c.remainingTicks()==72000&&c.pendingResult().getCount()==4,"bean curd still water0/time72000/result4");
        Gate4Audit.ticks(c,71999);check(c.stage()==Stage.SEALED&&c.remainingTicks()==1,"curd not done one tick early");Gate4Audit.ticks(c,1);click(c,p,ItemStack.EMPTY);
        check(c.stage()==Stage.OPEN&&inventoryCount(p,ModItems.FERMENTED_BEAN_CURD.get())==4&&c.pendingResult().isEmpty(),"curd normal four-serving empty-hand collection unchanged");
        // Wrong preparation NBT keeps order and components, not just item IDs.
        c=fresh(l,p);click(c,p,namedCarrot());click(c,p,new ItemStack(Items.SUGAR));click(c,p,new ItemStack(Items.WATER_BUCKET));c=Gate4Audit.roundtrip(l,c);
        check(c.ingredients().size()==2&&ItemStack.matches(c.ingredients().getFirst(),namedCarrot())&&c.ingredients().getLast().is(Items.SUGAR)&&c.waterCharge()==1,"wrong preparation NBT preserves order, components and water");
        click(c,p,ItemStack.EMPTY);unchangedOpen(c,2,1);withdraw(c,p);withdraw(c,p);
        check(inventoryCount(p,Items.CARROT)==1&&inventoryCount(p,Items.SUGAR)==1&&p.getInventory().items.stream().anyMatch(stack->ItemStack.matches(stack,namedCarrot()))&&p.messages.isEmpty(),"wrong reloaded combination withdraws originals exactly without hints");
        // Full inventory path remains world-drop based, without bottle/result duplication.
        c=fresh(l,p);click(c,p,stack("soy_sauce_mash",1));click(c,p,new ItemStack(Items.WATER_BUCKET));click(c,p,ItemStack.EMPTY);Gate4Audit.ticks(c,120000);fill(p);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.GLASS_BOTTLE,2));c.interact(p,InteractionHand.MAIN_HAND);
        check(p.getMainHandItem().getCount()==1&&c.pendingResult().getCount()==7&&drops(l,BOX,ModItems.SOY_SAUCE.get())==1,"full inventory consumes one bottle, drops exactly one soy, keeps seven unbottled");
        l.destroyBlock(POS,true);check(drops(l,BOX,ModItems.SOY_SAUCE.get())==1,"break after collection adds no unbottled-soy bottle or duplicate output");clearDrops(l);
        // Persist a genuinely invalid preparation for a new server JVM; no RecipeManager fixtures survive.
        c=Gate4Audit.crock(l,DISK);p.getInventory().clearContent();p.messages.clear();click(c,p,namedCarrot());click(c,p,new ItemStack(Items.POTATO));click(c,p,stack("salt",1));click(c,p,new ItemStack(Items.SUGAR));click(c,p,new ItemStack(Items.WATER_BUCKET));click(c,p,ItemStack.EMPTY);
        unchangedOpen(c,4,1);check(p.messages.isEmpty(),"disk fixture has invalid broad ingredients and no recipe hints");c.setChanged();
        check(s.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==58&&ModItems.ids().size()==75,"58 production recipes/75 items unchanged; isolated duplicate fixture removed");
        CantoneseDelight.LOGGER.info("GATE1401 TARGETED SUCCESS platform={} recipes=2 timings=120000,72000 yields=8,4; wrong preparation saved for new JVM",platform);
    }
    static void reload(MinecraftServer s,String platform){
        var l=s.overworld();l.getChunkAt(DISK);var c=(FermentationCrockBlockEntity)l.getBlockEntity(DISK);check(c!=null,"saved invalid preparation exists in new server JVM");unchangedOpen(c,4,1);
        check(ItemStack.matches(c.ingredients().get(0),namedCarrot())&&c.ingredients().get(1).is(Items.POTATO)&&c.ingredients().get(2).is(ModItems.SALT.get())&&c.ingredients().get(3).is(Items.SUGAR),"new JVM restores wrong inputs in exact order and custom components");
        var p=new Actor(l);click(c,p,ItemStack.EMPTY);Gate4Audit.ticks(c,100);unchangedOpen(c,4,1);
        for(Item item:List.of(Items.SUGAR,ModItems.SALT.get(),Items.POTATO,Items.CARROT)){int count=inventoryCount(p,item);withdraw(c,p);check(inventoryCount(p,item)==count+1,"new JVM wrong batch LIFO return "+item);}
        check(c.ingredients().isEmpty()&&p.getInventory().items.stream().anyMatch(stack->ItemStack.matches(stack,namedCarrot())),"new JVM returns original named carrot, no lost/duplicated ingredients");
        click(c,p,new ItemStack(Items.GLASS_BOTTLE));check(c.waterCharge()==0&&inventoryCount(p,Items.POTION)==1&&p.messages.isEmpty(),"new JVM wrong batch water recovers exactly once without recipe hints");l.setBlockAndUpdate(DISK,Blocks.AIR.defaultBlockState());clearDrops(l);
        CantoneseDelight.LOGGER.info("GATE1401 NEW JVM RELOAD SUCCESS platform={}",platform);
    }
    public static void run(MinecraftServer s,String platform){Gate131Audit.pending=true;TickEvent.SERVER_POST.register(new TickEvent.Server(){int age;boolean done;public void tick(MinecraftServer current){if(current!=s||done||++age<10)return;done=true;try{if(Boolean.getBoolean("cantonesedelight.gate1401Reload"))reload(s,platform);else verify(s,platform);Gate1Audit.passed=true;}catch(Throwable failure){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GATE1401 TARGETED FAILED platform="+platform,failure);}finally{Gate131Audit.pending=false;s.halt(false);}}});}
}
