package dev.cfood.cantonesedelight.audit;

import com.mojang.authlib.GameProfile;
import dev.cfood.cantonesedelight.CantoneseDelight;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import java.lang.reflect.Method;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2Audit.*;

/** Isolated audit build only. Calls actual FD block entities and vanilla crafting/result slots. */
public final class Gate2ContentAudit {
    static Item item(String name) { return BuiltInRegistries.ITEM.get(id(name.contains(":") ? name : "cantonesedelight:" + name)); }
    static ItemStack stack(String name, int count) { return new ItemStack(item(name), count); }
    static Player actor(ServerLevel level) {
        var profile = new GameProfile(UUID.randomUUID(), "Gate2Audit");
        var player = new net.minecraft.server.level.ServerPlayer(level.getServer(), level, profile,
            net.minecraft.server.level.ClientInformation.createDefault());
        player.connection = new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(),
            new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND), player,
            net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false));
        player.setPos(16.5,300,16.5);
        return player;
    }
    static void fill(Player player) { for (int i=0; i<player.getInventory().getContainerSize(); i++) player.getInventory().setItem(i, new ItemStack(Items.STONE,64)); }
    static int inventoryCount(Player p, Item item) {
        int count=0; for (int i=0;i<p.getInventory().getContainerSize();i++) if(p.getInventory().getItem(i).is(item)) count+=p.getInventory().getItem(i).getCount(); return count;
    }
    static int drops(ServerLevel level, AABB box, Item item) { return level.getEntitiesOfClass(ItemEntity.class,box).stream().filter(e->e.getItem().is(item)).mapToInt(e->e.getItem().getCount()).sum(); }
    static void clearDrops(ServerLevel level, AABB box, Set<UUID> previous) { level.getEntitiesOfClass(ItemEntity.class,box).stream().filter(e->!previous.contains(e.getUUID())).forEach(ItemEntity::discard); }

    public static void run(MinecraftServer server, String platform) throws Exception {
        check(server.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==26, "22 prior recipes plus four Gate 7 goose-meat recipes loaded");
        for(String bottle:List.of("soy_milk","soy_sauce","cooking_oil","seawater_bottle","oyster_sauce","white_vinegar","maltose"))
            check(item(bottle).getCraftingRemainingItem()==Items.GLASS_BOTTLE, bottle+" has exactly one glass-bottle crafting remainder");
        check(item("farmersdelight:tomato_sauce").getCraftingRemainingItem()==Items.BOWL, "locked FD sauce defines bowl remainder");
        for(String blank:List.of("raw_roast_goose","raw_roast_chicken","raw_crispy_roast_pork","raw_char_siu","raw_cantonese_sausage"))
            check(!stack(blank,1).has(net.minecraft.core.component.DataComponents.FOOD), blank+" is not edible");
        MincedPorkAudit.run(server,platform);
        cutting(server,"minecraft:potato","starch");
        cutting(server,"shrimp","peeled_shrimp");
        cutting(server,"farmersdelight:bacon","minced_pork");
        for(String output:List.of("vermicelli","rice_noodles","soy_milk","tofu")) pot(server,output);
        crafting(server);
        bowlRemainder(server);
        drinking(server);
        CantoneseDelight.LOGGER.info("GATE2 CONTENT AUDIT SUCCESS platform={}",platform);
    }

    @SuppressWarnings({"rawtypes","unchecked"})
    static void cutting(MinecraftServer server,String source,String output) throws Exception {
        var level=server.overworld(); var pos=new BlockPos(16,300,16); var box=new AABB(pos).inflate(4);
        var old=level.getBlockState(pos); var support=level.getBlockState(pos.below());
        var previous=new HashSet<>(level.getEntitiesOfClass(ItemEntity.class,box).stream().map(ItemEntity::getUUID).toList());
        try {
            var inputClass=Class.forName("vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput");
            RecipeInput input=(RecipeInput)inputClass.getConstructor(ItemStack.class,ItemStack.class).newInstance(stack(source,1),stack("farmersdelight:iron_knife",1));
            var matches=server.getRecipeManager().getRecipes().stream().filter(h->h.value().getType()==BuiltInRegistries.RECIPE_TYPE.get(id("farmersdelight:cutting"))&&((Recipe)h.value()).matches(input,level)).toList();
            String recipePath=output.equals("minced_pork")?"bacon":output;
            check(matches.size()==1&&matches.getFirst().id().toString().equals("cantonesedelight:cutting/"+recipePath), "unique live cutting lookup for "+source);
            level.setBlockAndUpdate(pos.below(),Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos,BuiltInRegistries.BLOCK.get(id("farmersdelight:cutting_board")).defaultBlockState());
            var board=level.getBlockEntity(pos); var cls=board.getClass();
            cls.getMethod("addItem",ItemStack.class).invoke(board,stack(source,2));
            Player player=actor(level); fill(player);
            ItemStack knife=stack("farmersdelight:iron_knife",1); player.getInventory().setItem(0,knife);
            var process=cls.getMethod("processStoredItemUsingTool",ItemStack.class,Player.class);
            check(!(boolean)process.invoke(board,new ItemStack(Items.SHEARS),player),"wrong tool rejects "+source);
            for(int i=0;i<2;i++) check((boolean)process.invoke(board,knife,player),"real cutting operation "+output+" batch "+i);
            check(((ItemStack)cls.getMethod("getStoredItem").invoke(board)).isEmpty(),"exactly two inputs consumed: "+source);
            int expectedOutput=output.equals("minced_pork")?4:2;
            check(drops(level,box,item(output))==expectedOutput,"full inventory cutting drops exactly "+expectedOutput+" "+output);
            check(knife.getCount()==1&&knife.getDamageValue()==2,"knife retained with exactly two durability used: "+output);
        } finally { level.setBlockAndUpdate(pos,old); level.setBlockAndUpdate(pos.below(),support); clearDrops(level,box,previous); }
    }

    static final class Pot {
        final Object be, inventory; final Method set,get,tick; final ServerLevel level; final BlockPos pos;
        Pot(ServerLevel level,BlockPos pos) throws Exception {
            this.level=level;this.pos=pos;
            level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(pos.below(),Blocks.MAGMA_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(pos,BuiltInRegistries.BLOCK.get(id("farmersdelight:cooking_pot")).defaultBlockState());
            be=level.getBlockEntity(pos); inventory=be.getClass().getMethod("getInventory").invoke(be);
            set=inventory.getClass().getMethod("setStackInSlot",int.class,ItemStack.class);set.setAccessible(true);
            get=inventory.getClass().getMethod("getStackInSlot",int.class);get.setAccessible(true);
            tick=be.getClass().getMethod("cookingTick",net.minecraft.world.level.Level.class,BlockPos.class,net.minecraft.world.level.block.state.BlockState.class,be.getClass());
        }
        void set(int slot,ItemStack value)throws Exception{set.invoke(inventory,slot,value);}
        ItemStack get(int slot)throws Exception{return (ItemStack)get.invoke(inventory,slot);}
        void ticks(int count)throws Exception{for(int i=0;i<count;i++)tick.invoke(null,level,pos,level.getBlockState(pos),be);}
        int total(Item value)throws Exception{int n=0;for(int i=0;i<9;i++)if(get(i).is(value))n+=get(i).getCount();return n;}
    }
    static boolean ingredientMatch(List<Ingredient> ingredients,List<ItemStack> inputs,int index,boolean[] used){
        if(index==ingredients.size())return true;
        for(int i=0;i<inputs.size();i++)if(!used[i]&&ingredients.get(index).test(inputs.get(i))){used[i]=true;if(ingredientMatch(ingredients,inputs,index+1,used))return true;used[i]=false;}
        return false;
    }
    static void pot(MinecraftServer server,String output)throws Exception{
        var level=server.overworld(); var pos=new BlockPos(16,300,16);var box=new AABB(pos).inflate(4);
        var old=level.getBlockState(pos);var support=level.getBlockState(pos.below());
        var previous=new HashSet<>(level.getEntitiesOfClass(ItemEntity.class,box).stream().map(ItemEntity::getUUID).toList());
        String input=switch(output){case "vermicelli"->"starch";case "rice_noodles"->"farmersdelight:rice";case "soy_milk"->"soybean";default->"soy_milk";};
        boolean water=!output.equals("tofu"), bottled=output.equals("soy_milk");
        try{
            List<ItemStack> inputs=new ArrayList<>();inputs.add(stack(input,1));if(water)inputs.add(new ItemStack(Items.WATER_BUCKET));
            var own=server.getRecipeManager().byKey(id("cantonesedelight:cooking/"+output)).orElseThrow();
            var matching=server.getRecipeManager().getRecipes().stream().filter(h->h.value().getType()==own.value().getType()&&h.value().getIngredients().size()==inputs.size()
                &&ingredientMatch(h.value().getIngredients(),inputs,0,new boolean[inputs.size()])).toList();
            check(matching.size()==1&&matching.getFirst().id().equals(own.id()),"unique pot ingredient matching: "+output);
            Pot pot=new Pot(level,pos);pot.set(0,stack(input,1));if(water)pot.set(1,new ItemStack(Items.WATER_BUCKET));
            int glassBefore=drops(level,box,Items.GLASS_BOTTLE),bucketBefore=drops(level,box,Items.BUCKET);
            pot.ticks(205);
            if(bottled){
                check(pot.get(6).is(item(output))&&pot.get(6).getCount()==1&&pot.get(8).isEmpty(),"soy milk waits in meal buffer without inventing a glass bottle");
                pot.set(7,new ItemStack(Items.GLASS_BOTTLE));pot.ticks(2);
                check(pot.get(7).isEmpty()&&pot.get(6).isEmpty()&&pot.get(8).is(item(output)),"one container-slot glass bottle makes one bottled soy milk");
            }
            check(pot.get(0).isEmpty()&&(!water||pot.get(1).isEmpty()),"pot consumes exactly listed inputs: "+output);
            check(pot.total(item(output))==1,"pot produces exactly one "+output);
            check(drops(level,box,Items.BUCKET)-bucketBefore==(water?1:0),"pot water bucket return conserved: "+output);
            check(drops(level,box,Items.GLASS_BOTTLE)-glassBefore==(water?0:1),"pot ingredient glass return conserved: "+output);
            // Both storage stages full: no input or vessel may be consumed. Then free exactly one capacity.
            pot=new Pot(level,pos);pot.set(0,stack(input,1));if(water)pot.set(1,new ItemStack(Items.WATER_BUCKET));
            int max=stack(output,1).getMaxStackSize();int mealCapacity=Math.max(64,max);
            pot.set(6,stack(output,mealCapacity));pot.set(8,stack(output,max));if(bottled)pot.set(7,new ItemStack(Items.GLASS_BOTTLE,2));
            glassBefore=drops(level,box,Items.GLASS_BOTTLE);bucketBefore=drops(level,box,Items.BUCKET);
            pot.ticks(250);
            check(pot.get(0).getCount()==1&&(!water||pot.get(1).is(Items.WATER_BUCKET)),"full meal and output preserve input: "+output);
            check(!bottled||pot.get(7).getCount()==2,"full output preserves empty bottles");
            check(drops(level,box,Items.GLASS_BOTTLE)==glassBefore&&drops(level,box,Items.BUCKET)==bucketBefore,"blocked pot ejects no duplicate containers: "+output);
            pot.set(6,stack(output,mealCapacity-1));pot.ticks(205);
            check(pot.get(0).isEmpty()&&pot.total(item(output))==mealCapacity+max,"freeing one internal capacity processes one input: "+output);
            check(!bottled||pot.get(7).getCount()==2,"buffered soy milk does not spend bottles while output full");
            if(bottled){pot.set(8,ItemStack.EMPTY);pot.ticks(2);check(pot.get(7).isEmpty()&&pot.get(8).getCount()==2&&pot.total(item(output))==mealCapacity,"only two available bottles transfer two buffered soy milk");}
        }finally{level.setBlockAndUpdate(pos,old);level.setBlockAndUpdate(pos.below(),support);clearDrops(level,box,previous);}
    }

    static void crafting(MinecraftServer server)throws Exception{
        Map<String,List<String>> expected=new LinkedHashMap<>();
        expected.put("soy_sauce_mash",List.of("soybean","minecraft:wheat","salt"));
        expected.put("raw_cantonese_sausage",List.of("minced_pork","minecraft:sugar","salt"));
        expected.put("raw_roast_goose",List.of("raw_goose","five_spice_powder","minecraft:sugar","salt","soy_sauce","oyster_sauce","maltose","white_vinegar"));
        expected.put("raw_roast_chicken",List.of("minecraft:chicken","five_spice_powder","minecraft:sugar","salt","soy_sauce","oyster_sauce","maltose"));
        expected.put("raw_crispy_roast_pork",List.of("minecraft:porkchop","five_spice_powder","minecraft:sugar","salt","soy_sauce","oyster_sauce","white_vinegar"));
        expected.put("raw_char_siu",List.of("minecraft:porkchop","five_spice_powder","minecraft:sugar","salt","soy_sauce","oyster_sauce","fermented_bean_curd","maltose"));
        var level=server.overworld();var box=new AABB(new BlockPos(16,300,16)).inflate(5);
        var previous=new HashSet<>(level.getEntitiesOfClass(ItemEntity.class,box).stream().map(ItemEntity::getUUID).toList());
        try{for(var entry:expected.entrySet())for(int count:List.of(1,2)){
            Player player=actor(level);fill(player);
            var menu=new AbstractContainerMenu(null,0){public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}public boolean stillValid(Player p){return true;}};
            var grid=new TransientCraftingContainer(menu,3,3);
            for(int i=0;i<entry.getValue().size();i++)grid.setItem(i,stack(entry.getValue().get(i),count));
            var input=grid.asCraftInput();
            var matching=server.getRecipeManager().getRecipes().stream().filter(h->h.value() instanceof CraftingRecipe r&&r.matches(input,level)).toList();
            check(matching.size()==1&&matching.getFirst().id().toString().equals("cantonesedelight:crafting/"+entry.getKey()),"frozen complete ingredients have unique crafting recipe: "+entry.getKey());
            CraftingRecipe recipe=(CraftingRecipe)matching.getFirst().value();
            check(recipe.assemble(input,server.registryAccess()).is(item(entry.getKey())),"crafting result: "+entry.getKey());
            int bottles=(int)entry.getValue().stream().filter(s->item(s).getCraftingRemainingItem()==Items.GLASS_BOTTLE).count();
            int before=drops(level,box,Items.GLASS_BOTTLE);
            var result=new ResultContainer();result.setItem(0,stack(entry.getKey(),1));
            var slot=new ResultSlot(player,grid,result,0,0,0);
            ItemStack taken=slot.remove(1);slot.onTake(player,taken);
            int inGrid=grid.getItems().stream().filter(s->s.is(Items.GLASS_BOTTLE)).mapToInt(ItemStack::getCount).sum();
            check(inGrid+inventoryCount(player,Items.GLASS_BOTTLE)+drops(level,box,Items.GLASS_BOTTLE)-before==bottles,"real ResultSlot returns all seasoning bottles with full inventory, input stack="+count+": "+entry.getKey());
            for(int i=0;i<entry.getValue().size();i++)if(count==2)check(grid.getItem(i).is(item(entry.getValue().get(i)))&&grid.getItem(i).getCount()==1,"crafting consumes one item per ingredient");
            grid.setItem(0,ItemStack.EMPTY);
            check(!recipe.matches(grid.asCraftInput(),level),"missing frozen ingredient rejects recipe: "+entry.getKey());
            clearDrops(level,box,previous);
        }}finally{clearDrops(level,box,previous);}
    }
    static void drinking(MinecraftServer server){
        var level=server.overworld();var box=new AABB(new BlockPos(16,300,16)).inflate(5);
        var previous=new HashSet<>(level.getEntitiesOfClass(ItemEntity.class,box).stream().map(ItemEntity::getUUID).toList());
        try{for(boolean full:List.of(false,true))for(int count:List.of(1,2)){
            Player player=actor(level);if(full)fill(player);player.getFoodData().setFoodLevel(10);
            int before=drops(level,box,Items.GLASS_BOTTLE);
            ItemStack result=item("soy_milk").finishUsingItem(stack("soy_milk",count),level,player);
            int glass=(result.is(Items.GLASS_BOTTLE)?result.getCount():0)+inventoryCount(player,Items.GLASS_BOTTLE)+drops(level,box,Items.GLASS_BOTTLE)-before;
            check(glass==1,"drinking returns one glass bottle: full="+full+" stack="+count);
            check(count==1?result.is(Items.GLASS_BOTTLE):result.is(item("soy_milk"))&&result.getCount()==1,"drinking consumes exactly one soy milk");
            clearDrops(level,box,previous);
        }
            Player creative=actor(level);creative.getAbilities().instabuild=true;
            ItemStack result=item("soy_milk").finishUsingItem(stack("soy_milk",2),level,creative);
            check(result.is(item("soy_milk"))&&result.getCount()==2&&inventoryCount(creative,Items.GLASS_BOTTLE)==0&&drops(level,box,Items.GLASS_BOTTLE)==0,"creative drink consumes nothing and creates no bottle");
        }finally{clearDrops(level,box,previous);}
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    static void bowlRemainder(MinecraftServer server)throws Exception{
        var manager=server.getRecipeManager();var original=new ArrayList<RecipeHolder<?>>(manager.getRecipes());
        var level=server.overworld();var pos=new BlockPos(16,300,16);var box=new AABB(pos).inflate(4);
        var old=level.getBlockState(pos);var support=level.getBlockState(pos.below());
        var previous=new HashSet<>(level.getEntitiesOfClass(ItemEntity.class,box).stream().map(ItemEntity::getUUID).toList());
        try{
            var codec=manager.byKey(id("cantonesedelight:cooking/tofu")).orElseThrow().value().getSerializer().codec().codec();
            var json=com.google.gson.JsonParser.parseString("{\"ingredients\":[{\"item\":\"farmersdelight:tomato_sauce\"}],\"result\":{\"id\":\"minecraft:sugar\",\"count\":1},\"cookingtime\":2,\"experience\":0}");
            Recipe fixture=(Recipe)codec.parse(net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE,server.registryAccess()),json).getOrThrow();
            var temporary=new ArrayList<RecipeHolder<?>>(original);temporary.add(new RecipeHolder(id("gate2audit:bowl_fixture"),fixture));manager.replaceRecipes(temporary);
            Pot pot=new Pot(level,pos);pot.set(0,stack("farmersdelight:tomato_sauce",2));int before=drops(level,box,Items.BOWL);pot.ticks(8);
            check(pot.get(0).isEmpty()&&pot.total(Items.SUGAR)==2&&drops(level,box,Items.BOWL)-before==2,"real FD pot returns two bowls for two FD tomato sauces (isolated fixture)");
        }finally{manager.replaceRecipes(original);level.setBlockAndUpdate(pos,old);level.setBlockAndUpdate(pos.below(),support);clearDrops(level,box,previous);}
    }
}
