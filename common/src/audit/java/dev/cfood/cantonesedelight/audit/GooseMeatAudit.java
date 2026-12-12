package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.Foods;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.phys.AABB;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;

/** Incremental post-adjustment only: no Goose AI/spawn/breeding/navigation or old Gate suites. */
public final class GooseMeatAudit {
    public static boolean pending;
    static final BlockPos POS=new BlockPos(16,300,16);static final AABB BOX=new AABB(POS).inflate(5);
    static void check(boolean ok,String message){Gate1Audit.require(ok,"Goose meat: "+message);}
    static void clean(ServerLevel level){level.getEntitiesOfClass(ItemEntity.class,BOX).forEach(ItemEntity::discard);}
    public static void run(MinecraftServer server,String platform){
        var level=server.overworld();level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
        for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)level.setChunkForced(x,z,true);pending=true;
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int warmup;boolean started;
            public void tick(MinecraftServer current){if(current!=server||started||++warmup<25)return;started=true;
                try{registry(server);death(server);cutting(server);roast(server);cooking(server);Gate1Audit.passed=true;CantoneseDelight.LOGGER.info("GOOSE MEAT POST AUDIT SUCCESS platform={}",platform);}
                catch(Throwable failure){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GOOSE MEAT POST AUDIT FAILED platform="+platform,failure);}
                finally{level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());clean(level);for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)level.setChunkForced(x,z,false);pending=false;server.halt(false);}
            }
        });
    }
    static void registry(MinecraftServer server){
        check(ModItems.ids().size()==76&&server.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==58,"76 V1 items, 58 recipes including goose meat");
        var raw=stack("raw_goose_meat",1).get(DataComponents.FOOD);var cooked=stack("cooked_goose_meat",1).get(DataComponents.FOOD);
        check(raw.equals(Foods.CHICKEN)&&cooked.equals(Foods.COOKED_CHICKEN),"food properties exactly match vanilla raw/cooked chicken");
        check(raw.nutrition()==2&&Math.abs(raw.saturation()-1.2)<.001&&cooked.nutrition()==6&&Math.abs(cooked.saturation()-7.2)<.001,"nutrition/saturation raw 2/1.2; cooked 6/7.2");
        check(raw.effects().size()==1&&Math.abs(raw.effects().getFirst().probability()-.3)<.001&&raw.effects().getFirst().effect().getDuration()==600&&cooked.effects().isEmpty(),"vanilla raw-chicken thirty-percent Hunger / 600 ticks, cooked no effect");
        check(stack("raw_goose_meat",1).is(TagKey.create(Registries.ITEM,ResourceLocation.parse("c:foods/raw_meat")))&&stack("cooked_goose_meat",1).is(TagKey.create(Registries.ITEM,ResourceLocation.parse("c:foods/cooked_meat"))),"canonical common food tags load on this Loader");
        check(server.getRecipeManager().getRecipes().stream().noneMatch(h->h.value().getResultItem(server.registryAccess()).is(ModItems.RAW_GOOSE.get())),"no loaded recipe reassembles raw goose from meat or any other source");
    }
    static void death(MinecraftServer server){
        var level=server.overworld();var player=actor(level);
        for(int i=0;i<3;i++){clean(level);var goose=ModEntities.GOOSE.get().create(level);goose.setPos(16.5,300,16.5);level.addFreshEntity(goose);goose.hurt(level.damageSources().playerAttack(player),100);
            check(drops(level,BOX,ModItems.RAW_GOOSE.get())==1&&drops(level,BOX,Items.FEATHER)<=2&&drops(level,BOX,ModItems.RAW_GOOSE_MEAT.get())==0&&drops(level,BOX,ModItems.COOKED_GOOSE_MEAT.get())==0,"actual adult death still drops one whole raw goose, zero divided meat");goose.discard();}
        clean(level);
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    static void cutting(MinecraftServer server)throws Exception{
        var level=server.overworld();var knives=BuiltInRegistries.ITEM.stream().filter(i->new ItemStack(i).is(TagKey.create(Registries.ITEM,ResourceLocation.parse("c:tools/knife")))).toList();check(!knives.isEmpty(),"legal knives discovered from tag, not fixed item IDs");
        var inputClass=Class.forName("vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput");
        for(var item:knives){clean(level);level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(POS.below(),Blocks.STONE.defaultBlockState());
            RecipeInput input=(RecipeInput)inputClass.getConstructor(ItemStack.class,ItemStack.class).newInstance(stack("raw_goose",1),new ItemStack(item));
            var matches=server.getRecipeManager().getRecipes().stream().filter(h->h.value().getType()==BuiltInRegistries.RECIPE_TYPE.get(ResourceLocation.parse("farmersdelight:cutting"))&&((Recipe)h.value()).matches(input,level)).toList();
            check(matches.size()==1&&matches.getFirst().id().toString().equals("cantonesedelight:cutting/raw_goose"),"no competing cutting recipe for raw goose: "+BuiltInRegistries.ITEM.getKey(item));
            level.setBlockAndUpdate(POS,BuiltInRegistries.BLOCK.get(ResourceLocation.parse("farmersdelight:cutting_board")).defaultBlockState());
            var board=level.getBlockEntity(POS);var cls=board.getClass();cls.getMethod("addItem",ItemStack.class).invoke(board,stack("raw_goose",2));
            var process=cls.getMethod("processStoredItemUsingTool",ItemStack.class,Player.class);var player=actor(level);fill(player);var knife=new ItemStack(item);player.getInventory().setItem(0,knife);
            check(!(boolean)process.invoke(board,new ItemStack(Items.SHEARS),player)&&drops(level,BOX,ModItems.RAW_GOOSE_MEAT.get())==0,"non-knife does not process");
            for(int count=1;count<=2;count++){
                check((boolean)process.invoke(board,knife,player),"actual FD cutting board operation succeeds");
                check(((ItemStack)cls.getMethod("getStoredItem").invoke(board)).getCount()==2-count&&drops(level,BOX,ModItems.RAW_GOOSE_MEAT.get())==3*count,"one input yields exactly three meat: operation="+count);
                check(level.getEntitiesOfClass(ItemEntity.class,BOX).stream().allMatch(e->e.getItem().is(ModItems.RAW_GOOSE_MEAT.get())),"no bones/feathers/offal/other byproducts");
                check(knife.getCount()==1&&(!knife.isDamageableItem()||knife.getDamageValue()==count),"knife body retained with normal one durability per cut");
            }
        }clean(level);CantoneseDelight.LOGGER.info("GOOSE MEAT CUTTING SUCCESS taggedKnives={}",knives.size());
    }
    static void roast(MinecraftServer server){
        var level=server.overworld();level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());clean(level);var player=actor(level);fill(player);
        var menu=new AbstractContainerMenu(null,0){public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}public boolean stillValid(Player p){return true;}};
        var grid=new TransientCraftingContainer(menu,3,3);var ingredients=List.of("raw_goose","five_spice_powder","minecraft:sugar","salt","soy_sauce","oyster_sauce","maltose","white_vinegar");
        for(int i=0;i<ingredients.size();i++)grid.setItem(i,stack(ingredients.get(i),2));
        var holder=server.getRecipeManager().byKey(ResourceLocation.parse("cantonesedelight:crafting/raw_roast_goose")).orElseThrow();var recipe=(CraftingRecipe)holder.value();
        check(recipe.matches(grid.asCraftInput(),level)&&recipe.assemble(grid.asCraftInput(),server.registryAccess()).is(ModItems.RAW_ROAST_GOOSE.get()),"whole raw goose still matches exact frozen eight-ingredient roast blank recipe");
        var result=new ResultContainer();result.setItem(0,stack("raw_roast_goose",1));var slot=new ResultSlot(player,grid,result,0,0,0);var taken=slot.remove(1);slot.onTake(player,taken);
        check(taken.is(ModItems.RAW_ROAST_GOOSE.get())&&grid.getItem(0).is(ModItems.RAW_GOOSE.get())&&grid.getItem(0).getCount()==1,"actual crafting result slot consumes one whole goose, not the divided meat");
        check(drops(level,BOX,Items.GLASS_BOTTLE)+inventoryCount(player,Items.GLASS_BOTTLE)+grid.getItems().stream().filter(s->s.is(Items.GLASS_BOTTLE)).mapToInt(ItemStack::getCount).sum()==4,"existing roast seasoning bottle remainders unchanged");
        grid.setItem(0,stack("raw_goose_meat",1));check(!recipe.matches(grid.asCraftInput(),level),"divided meat is not a substitute for whole goose in roast blank");clean(level);
    }
    static void cooking(MinecraftServer server){
        var level=server.overworld();
        for(var entry:Map.of("smelting",200,"smoking",100,"campfire_cooking",600).entrySet()){
            var recipe=(AbstractCookingRecipe)server.getRecipeManager().byKey(ResourceLocation.parse("cantonesedelight:"+entry.getKey()+"/cooked_goose_meat")).orElseThrow().value();
            check(recipe.getCookingTime()==entry.getValue()&&Math.abs(recipe.getExperience()-.35)<.001&&recipe.getResultItem(server.registryAccess()).getCount()==1,"vanilla time/experience and one output: "+entry.getKey());
            if(entry.getKey().equals("campfire_cooking"))continue;
            level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(POS,(entry.getKey().equals("smelting")?Blocks.FURNACE:Blocks.SMOKER).defaultBlockState());clean(level);
            var furnace=(AbstractFurnaceBlockEntity)level.getBlockEntity(POS);furnace.setItem(0,stack("raw_goose_meat",2));furnace.setItem(1,new ItemStack(Items.COAL));
            for(int i=0;i<entry.getValue()-1;i++)AbstractFurnaceBlockEntity.serverTick(level,POS,level.getBlockState(POS),furnace);
            check(furnace.getItem(2).isEmpty(),"no early output: "+entry.getKey());AbstractFurnaceBlockEntity.serverTick(level,POS,level.getBlockState(POS),furnace);
            check(furnace.getItem(0).getCount()==1&&furnace.getItem(2).is(ModItems.COOKED_GOOSE_MEAT.get())&&furnace.getItem(2).getCount()==1,"actual furnace/smoker consumes one and produces one: "+entry.getKey());
            for(int i=0;i<entry.getValue();i++)AbstractFurnaceBlockEntity.serverTick(level,POS,level.getBlockState(POS),furnace);
            check(furnace.getItem(0).isEmpty()&&furnace.getItem(2).getCount()==2&&level.getEntitiesOfClass(ItemEntity.class,BOX).isEmpty(),"stack cooking finishes without duplicate drops or stray containers: "+entry.getKey());
        }
        level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(POS,Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT,true));clean(level);
        var camp=(CampfireBlockEntity)level.getBlockEntity(POS);var input=stack("raw_goose_meat",2);var recipe=camp.getCookableRecipe(input).orElseThrow();check(recipe.id().toString().equals("cantonesedelight:campfire_cooking/cooked_goose_meat"),"campfire selects correct new recipe");
        check(camp.placeFood(actor(level),input,recipe.value().getCookingTime())&&input.getCount()==1,"actual campfire inserts exactly one meat");
        for(int i=0;i<599;i++)CampfireBlockEntity.cookTick(level,POS,level.getBlockState(POS),camp);
        check(drops(level,BOX,ModItems.COOKED_GOOSE_MEAT.get())==0,"campfire does not finish at 599 ticks");CampfireBlockEntity.cookTick(level,POS,level.getBlockState(POS),camp);
        check(drops(level,BOX,ModItems.COOKED_GOOSE_MEAT.get())==1&&camp.getItems().stream().allMatch(ItemStack::isEmpty)&&input.getCount()==1,"actual campfire produces one cooked meat at 600 ticks");
    }
}
