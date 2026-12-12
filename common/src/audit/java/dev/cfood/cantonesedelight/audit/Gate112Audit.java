package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.entity.*;
import dev.cfood.cantonesedelight.block.entity.WokBlockEntity.Phase;
import dev.cfood.cantonesedelight.recipe.WokRecipe;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.phys.*;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate111Audit.actor;
import static dev.cfood.cantonesedelight.audit.Gate111Audit.click;
import static dev.cfood.cantonesedelight.audit.Gate111Audit.ticks;
import static dev.cfood.cantonesedelight.audit.Gate111Audit.fresh;
import static dev.cfood.cantonesedelight.audit.Gate111Audit.heat;

/** Production provider/JSON/parameters only; does not configure an audit recipe or shortened timing. */
public final class Gate112Audit {
    public static boolean pending;
    static final BlockPos POS=new BlockPos(16,300,16),SAVED=new BlockPos(48,300,16);
    static final String[] IDS={"beef_chow_fun","shrimp_scrambled_eggs","pineapple_sweet_and_sour_pork","soy_sauce_shrimp","soy_sauce_fried_noodles","ginger_scallion_beef","shrimp_paste_water_spinach","fermented_bean_curd_water_spinach"};
    static final String[][] ONE={{"minecraft:beef"},{"peeled_shrimp"},{"minecraft:porkchop","minecraft:egg","starch"},{"shrimp"},{"farmersdelight:raw_pasta","farmersdelight:onion","bean_sprouts"},{"minecraft:beef"},{"water_spinach","garlic"},{"water_spinach","garlic"}};
    static final String[][] TWO={{"rice_noodles","scallion","bean_sprouts","soy_sauce","salt","minecraft:sugar"},{"minecraft:egg","scallion","salt"},{"pineapple","bell_pepper","salt","minecraft:sugar","white_vinegar","farmersdelight:tomato_sauce"},{"scallion","ginger","garlic","soy_sauce","minecraft:sugar","oyster_sauce"},{"scallion","soy_sauce","oyster_sauce"},{"scallion","ginger","soy_sauce","oyster_sauce","salt"},{"shrimp_paste"},{"fermented_bean_curd"}};
    static final int[] GLASS={1,0,1,2,2,2,0,0};
    static void check(boolean ok,String message){Gate1Audit.require(ok,"Gate11.2: "+message);}
    static ResourceLocation id(String name){return ResourceLocation.parse(name.contains(":")?name:"cantonesedelight:"+name);}
    static Item item(String name){return BuiltInRegistries.ITEM.get(id(name));}
    static List<ItemStack> stacks(String[] names){return Arrays.stream(names).map(n->new ItemStack(item(n))).toList();}
    static int inv(ServerPlayer p,Item item){return Gate2ContentAudit.inventoryCount(p,item);}
    static int drops(WokBlockEntity b,Item item){return Gate2ContentAudit.drops((ServerLevel)b.getLevel(),new AABB(b.getBlockPos()).inflate(2),item);}
    static void put(WokBlockEntity b,ServerPlayer p,String[] names,boolean reverse){var list=new ArrayList<>(stacks(names));if(reverse)Collections.reverse(list);for(var stack:list)click(b,p,stack);}
    static void oil(WokBlockEntity b,ServerPlayer p){click(b,p,new ItemStack(ModItems.COOKING_OIL.get()));}
    static ItemStack spatula(){return new ItemStack(ModItems.WOK_SPATULA.get());}
    static WokBlockEntity start(ServerLevel l,BlockPos pos,int recipe){var b=fresh(l,pos);var p=actor(b);oil(b,p);put(b,p,ONE[recipe],false);ticks(b,1);check(b.phase()==Phase.STAGE_1&&b.oilCharges()==3&&b.phaseDurationTicks()==160,"formal first stage starts; exactly one charge reserved");return b;}
    static WokBlockEntity prep(ServerLevel l,BlockPos pos,int recipe){var b=start(l,pos,recipe);ticks(b,160);click(b,actor(b),spatula());return b;}
    static WokBlockEntity cookingTwo(ServerLevel l,BlockPos pos,int recipe){var b=prep(l,pos,recipe);var p=actor(b);put(b,p,TWO[recipe],false);click(b,p,spatula());return b;}
    static WokBlockEntity done(ServerLevel l,BlockPos pos,int recipe){var b=cookingTwo(l,pos,recipe);ticks(b,160);return b;}
    static List<RecipeHolder<WokRecipe>> recipes(MinecraftServer s){return s.getRecipeManager().getAllRecipesFor(ModRecipes.WOK_COOKING.get());}
    static void registryAndMatching(MinecraftServer s){
        check(WokRuntime.setup(s).orElseThrow().parameters().equals(new WokParameters(4,1,8,160,160,300,200)),"release uses exact frozen parameters without audit overrides");
        check(ModItems.ids().size()==76&&s.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==58&&recipes(s).size()==8,"76 items /58 recipes /8 Wok recipes");
        check(BuiltInRegistries.RECIPE_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==6&&BuiltInRegistries.MENU.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==3,"one Wok type/serializer, no menu");
        for(String fd:List.of("farmersdelight:raw_pasta","farmersdelight:onion","farmersdelight:tomato_sauce"))check(BuiltInRegistries.ITEM.containsKey(id(fd)),"locked FD item exists: "+fd);
        for(int i=0;i<8;i++){
            final int index=i;var input=new WokRecipe.Input(stacks(ONE[i]),stacks(TWO[i]));var matching=recipes(s).stream().filter(h->h.value().matches(input,s.overworld())).toList();
            check(matching.size()==1&&matching.getFirst().id().equals(id("wok_cooking/"+IDS[i]))&&matching.getFirst().value().result().is(item(IDS[i]))&&matching.getFirst().value().result().getCount()==1,"unique exact full-stage recipe: "+IDS[i]);
            var swapped=new WokRecipe.Input(stacks(TWO[i]),stacks(ONE[i]));check(recipes(s).stream().noneMatch(h->h.value().matches(swapped,s.overworld())),"whole-stage swap does not match: "+IDS[i]);
            var wrongFirst=new ArrayList<>(stacks(ONE[i]));var wrongSecond=new ArrayList<>(stacks(TWO[i]));wrongFirst.add(wrongSecond.removeFirst());check(recipes(s).stream().noneMatch(h->h.value().matches(new WokRecipe.Input(wrongFirst,wrongSecond),s.overworld())),"moving one second-stage ingredient to first fails: "+IDS[i]);
            for(int j=0;j<8;j++){var mix=new WokRecipe.Input(stacks(ONE[i]),stacks(TWO[j]));long found=recipes(s).stream().filter(h->h.value().matches(mix,s.overworld())).count();boolean same=new HashSet<>(List.of(ONE[i])).equals(new HashSet<>(List.of(ONE[j])));check(found==(same?1:0),"cross-recipe stage pairs only share identical legitimate first stages "+i+"/"+j);}
            var buf=new RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),s.registryAccess());try{var serializer=ModRecipes.WOK_SERIALIZER.get();serializer.streamCodec().encode(buf,matching.getFirst().value());var roundtrip=serializer.streamCodec().decode(buf);check(roundtrip.matches(input,s.overworld())&&roundtrip.result().is(item(IDS[index])),"network codec preserves both stages and output");}finally{buf.release();}
            var food=new ItemStack(item(IDS[i])).get(DataComponents.FOOD);
            check(food!=null&&food.nutrition()==List.of(7,5,7,6,6,6,4,4).get(i),"released dish has registered nutrition: "+IDS[i]);
        }
        var beef=stacks(ONE[0]);check(recipes(s).stream().filter(h->h.value().matchesFirst(beef)).count()==2,"beef first stage intentionally keeps both candidates");
        check(recipes(s).stream().filter(h->h.value().matchesFirst(stacks(ONE[6]))).count()==2,"spinach/garlic first stage intentionally keeps both candidates");
    }
    static void exploration(MinecraftServer s){var l=s.overworld();var b=fresh(l,POS);var p=actor(b);var oil=new ItemStack(ModItems.COOKING_OIL.get(),2);click(b,p,oil);check(b.oilCharges()==4&&oil.getCount()==1&&inv(p,Items.GLASS_BOTTLE)==1,"one oil bottle becomes four charges and returns one glass");
        click(b,p,new ItemStack(ModItems.COOKING_OIL.get()));var extraOil=new ItemStack(ModItems.COOKING_OIL.get());click(b,p,extraOil);check(b.oilCharges()==8&&extraOil.getCount()==1,"eight maximum rejects overflowing bottle unchanged");
        var named=new ItemStack(Items.DIAMOND);named.set(DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("Exploration marker"));click(b,p,named);click(b,p,new ItemStack(Items.DIRT));click(b,p,new ItemStack(Items.IRON_SWORD));ticks(b,1000);check(b.phase()==Phase.IDLE&&b.oilCharges()==8&&b.ingredients().size()==3,"arbitrary nonfood items accepted, invalid combination remains IDLE with all oil and inputs");
        var tool=spatula();click(b,p,tool);check(tool.getDamageValue()==0,"invalid IDLE spatula does not consume durability");p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);check(inv(p,Items.IRON_SWORD)==1&&b.ingredients().size()==2,"IDLE LIFO returns last tool");click(b,p,ItemStack.EMPTY);click(b,p,ItemStack.EMPTY);check(b.ingredients().isEmpty()&&p.getInventory().items.stream().anyMatch(st->st.is(Items.DIAMOND)&&st.has(DataComponents.CUSTOM_NAME)),"invalid inputs recover with components");
        p.setShiftKeyDown(false);for(int i=0;i<12;i++)click(b,p,new ItemStack(Items.COBBLESTONE));check(b.ingredients().size()==12,"no new capacity cap");
        b=prep(l,POS,0);p=actor(b);click(b,p,new ItemStack(Items.DIAMOND));click(b,p,new ItemStack(Items.DIRT));tool=spatula();click(b,p,tool);ticks(b,1000);check(b.phase()==Phase.STAGE_2&&!b.stageTwoStirred()&&b.phaseElapsedTicks()==0&&b.oilCharges()==3&&tool.getDamageValue()==0,"wrong second stage waits indefinitely without spending more oil or durability");
        p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);check(inv(p,Items.DIRT)==1&&b.ingredients().getLast().is(Items.DIAMOND),"Stage2 preparation LIFO returns only latest stage2 item");click(b,p,ItemStack.EMPTY);click(b,p,ItemStack.EMPTY);check(b.ingredients().size()==1&&b.stageOneIngredientCount()==1&&b.ingredients().getFirst().is(Items.BEEF),"Stage2 withdrawal never crosses first-stage prefix");
        p.setShiftKeyDown(false);put(b,p,TWO[0],true);click(b,p,tool);check(b.stageTwoStirred()&&tool.getDamageValue()==1,"corrected second stage starts and damages tool exactly once");p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);check(b.ingredients().size()==7,"active second stage forbids withdrawal");
        b=start(l,POS,0);p=actor(b);p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);check(b.ingredients().size()==1,"active first stage forbids withdrawal");
        ticks(b,160);p.setShiftKeyDown(false);tool=spatula();tool.setDamageValue(tool.getMaxDamage()-1);click(b,p,tool);check(tool.isEmpty()&&b.stageOneStirred()&&!b.stageTwoStirred(),"last durability breaks spatula once after successful first stir");
    }
    static void eightDishes(MinecraftServer s){var l=s.overworld();for(int i=0;i<8;i++)for(boolean reverse:List.of(false,true)){
        var b=fresh(l,POS);var p=actor(b);oil(b,p);put(b,p,ONE[i],reverse);ticks(b,1);var tool=spatula();click(b,p,tool);check(tool.getDamageValue()==0&&!b.stageOneStirred(),"early stir costs nothing");ticks(b,159);click(b,p,tool);check(b.phaseElapsedTicks()==159&&!b.stageOneStirred()&&tool.getDamageValue()==0,"Stage1 exact159 cannot stir");ticks(b,1);ticks(b,1000);check(b.phase()==Phase.STAGE_1&&b.phaseElapsedTicks()==160,"Stage1 waits indefinitely at160");click(b,p,tool);check(b.stageOneStirred()&&tool.getDamageValue()==1&&!b.stageTwoStirred(),"first effective stir costs one");click(b,p,tool);ticks(b,1000);check(tool.getDamageValue()==1&&!b.stageTwoStirred()&&b.phaseElapsedTicks()==0,"empty preparation and repeated stir have no time limit or cost");
        put(b,p,TWO[i],reverse);click(b,p,tool);check(b.stageTwoStirred()&&tool.getDamageValue()==2&&b.phaseElapsedTicks()==0&&b.phaseDurationTicks()==160,"second independent stir costs one and starts160tick stage");click(b,p,tool);check(tool.getDamageValue()==2,"repeated active-stage click has no durability cost");ticks(b,159);check(b.phase()==Phase.STAGE_2&&b.phaseElapsedTicks()==159,"Stage2 exact159 not complete");ticks(b,1);check(b.phase()==Phase.DONE&&b.phaseDurationTicks()==300&&b.oilCharges()==3,"Stage2 exact160 DONE, one total charge");
        check(drops(b,Items.GLASS_BOTTLE)==GLASS[i]&&drops(b,Items.BOWL)==(i==2?1:0),"native sauce containers returned exactly once: "+IDS[i]);click(b,p,ItemStack.EMPTY);click(b,p,ItemStack.EMPTY);ticks(b,10);check(inv(p,item(IDS[i]))==1&&b.phase()==Phase.IDLE&&drops(b,Items.GLASS_BOTTLE)==GLASS[i],"one real dish collected, no duplicate container/output: "+IDS[i]+" reversed="+reverse);
    }}
    static void windowsAndConflict(MinecraftServer s){var l=s.overworld();var b=done(l,POS,0);heat(b,false);ticks(b,400);check(b.phaseElapsedTicks()==0&&b.phase()==Phase.DONE,"DONE pauses with no heat");heat(b,true);ticks(b,299);check(b.phase()==Phase.DONE&&b.phaseElapsedTicks()==299,"DONE remains safe at299");ticks(b,1);check(b.phase()==Phase.OVERCOOKING&&b.phaseDurationTicks()==200,"DONE exact300 transitions");heat(b,false);ticks(b,400);check(b.phaseElapsedTicks()==0,"overcooking pauses with no heat");heat(b,true);ticks(b,199);check(b.phase()==Phase.OVERCOOKING,"overcooking still recoverable at199");ticks(b,1);check(b.phase()==Phase.BURNT,"overcooking exact200 burns");var p=actor(b);click(b,p,ItemStack.EMPTY);click(b,p,ItemStack.EMPTY);check(inv(p,ModItems.BURNT_MESS.get())==1&&inv(p,item(IDS[0]))==0,"burnt gives one burnt mess only");
        b=done(l,POS,0);ticks(b,300);p=actor(b);click(b,p,ItemStack.EMPTY);check(inv(p,item(IDS[0]))==1,"overcooking can still return real dish");
        var original=new ArrayList<RecipeHolder<?>>(s.getRecipeManager().getRecipes());var duplicate=new ArrayList<>(original);duplicate.add(new RecipeHolder<>(id("audit_duplicate_wok"),recipes(s).stream().filter(h->h.id().equals(id("wok_cooking/"+IDS[0]))).findFirst().orElseThrow().value()));
        try{s.getRecipeManager().replaceRecipes(duplicate);b=prep(l,POS,0);p=actor(b);put(b,p,TWO[0],false);var tool=spatula();click(b,p,tool);check(!b.stageTwoStirred()&&tool.getDamageValue()==0&&b.ingredients().size()==7,"injected ambiguous duplicate recipe safely refuses start without consuming inputs/tool");}finally{s.getRecipeManager().replaceRecipes(original);}
    }
    static void breaking(MinecraftServer s){var l=s.overworld();for(int state=0;state<7;state++){
        WokBlockEntity b;if(state==0){b=fresh(l,POS);var p=actor(b);oil(b,p);put(b,p,ONE[0],false);}else if(state==1)b=start(l,POS,0);else if(state==2){b=prep(l,POS,0);click(b,actor(b),new ItemStack(Items.DIAMOND));}else if(state==3)b=cookingTwo(l,POS,0);else{b=done(l,POS,0);if(state>=5)ticks(b,300);if(state==6)ticks(b,200);}
        int beforeGlass=drops(b,Items.GLASS_BOTTLE);var p=actor(b);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_PICKAXE));check(p.gameMode.destroyBlock(POS),"formal batch breaks at state="+state);b.releaseOnRemoval();
        check(drops(b,ModItems.WOK.get())==1&&drops(b,Items.BEEF)==(state<=3?1:0)&&drops(b,item(IDS[0]))==(state==4||state==5?1:0)&&drops(b,ModItems.BURNT_MESS.get())==(state==6?1:0),"raw/dish/burnt exclusive settlement; one Wok");
        if(state==2)check(drops(b,Items.DIAMOND)==1,"wrong second-stage preparation item refunded on break");if(state==3)for(String input:TWO[0])check(drops(b,item(input))==1,"active second-stage input refund: "+input);
        check(drops(b,Items.GLASS_BOTTLE)==beforeGlass,"break does not replay consumed container");
        var e=l.getEntitiesOfClass(ItemEntity.class,new AABB(POS).inflate(2)).stream().filter(v->v.getItem().is(ModItems.WOK.get())).findFirst().orElseThrow();var stack=e.getItem().copy();e.discard();int oil=state<=3?4:3;check(stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt("WokOilCharges")==oil,"remaining oil plus unfinished reservation saved in drop");p.setItemInHand(InteractionHand.MAIN_HAND,stack);check(stack.useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atBottomCenterOf(POS),Direction.UP,POS.below(),false))).consumesAction(),"oil-bearing Wok places");var next=(WokBlockEntity)l.getBlockEntity(POS);check(next.oilCharges()==oil&&next.phase()==Phase.IDLE&&next.ingredients().isEmpty()&&next.phaseElapsedTicks()==0,"re-placement only restores oil");
    }}
    static void save(MinecraftServer s){for(int i=0;i<8;i++){var pos=SAVED.offset(i*4,0,0);var b=i%2==0?start(s.overworld(),pos,i):cookingTwo(s.overworld(),pos,i);ticks(b,80);heat(b,false);b.setChanged();check(b.saveCustomOnly(s.registryAccess()).getCompound("BatchParameters").equals(WokParameters.RELEASE.save()),"saved formal parameter snapshot for "+IDS[i]);}}
    static void reload(MinecraftServer s){for(int i=0;i<8;i++){var pos=SAVED.offset(i*4,0,0);s.overworld().getChunk(pos);var b=(WokBlockEntity)s.overworld().getBlockEntity(pos);check(b!=null&&b.phase()==(i%2==0?Phase.STAGE_1:Phase.STAGE_2)&&b.phaseElapsedTicks()==80&&b.oilCharges()==3&&b.stageOneIngredientCount()==ONE[i].length,"new JVM retains exact phase/timer/oil/boundary: "+IDS[i]);check(b.stageOneStirred()==(i%2==1)&&b.stageTwoStirred()==(i%2==1),"new JVM retains both independent stir flags");check(b.saveCustomOnly(s.registryAccess()).getCompound("BatchParameters").equals(WokParameters.RELEASE.save()),"new JVM retains frozen formal parameters");var inputs=b.ingredients();var expected=new ArrayList<>(stacks(ONE[i]));if(i%2==1)expected.addAll(stacks(TWO[i]));check(inputs.size()==expected.size(),"saved input count");for(int k=0;k<inputs.size();k++)check(ItemStack.matches(inputs.get(k),expected.get(k)),"saved ingredient order remains exact");ticks(b,500);check(b.phaseElapsedTicks()==80,"no heat or offline-time progress");heat(b,true);var p=actor(b);if(i%2==0){ticks(b,80);click(b,p,spatula());put(b,p,TWO[i],true);click(b,p,spatula());ticks(b,160);}else ticks(b,80);check(b.phase()==Phase.DONE&&drops(b,Items.GLASS_BOTTLE)==GLASS[i]&&drops(b,Items.BOWL)==(i==2?1:0),"restored real recipe completes and returns containers once");click(b,p,ItemStack.EMPTY);click(b,p,ItemStack.EMPTY);check(inv(p,item(IDS[i]))==1,"restored dish collected once");}}
    static void selfTaughtAdvancement(MinecraftServer s){
        var adv=s.getAdvancements().get(id("self_taught_chef"));check(adv!=null,"self_taught_chef advancement registered");
        var l=s.overworld();
        var wokHei=s.getAdvancements().get(id("wok_hei"));
        check(wokHei!=null && wokHei.value().criteria().containsKey("cook_wok_dish"),"manual wok milestone");
        var b=done(l,POS,0);ticks(b,500);var p=actor(b);click(b,p,ItemStack.EMPTY);
        check(inv(p,ModItems.BURNT_MESS.get())==1&&!p.getAdvancements().getOrStartProgress(adv).isDone(),"burnt mess does not grant self_taught_chef");
        b=done(l,POS,0);p=actor(b);click(b,p,ItemStack.EMPTY);
        check(!p.getAdvancements().getOrStartProgress(wokHei).isDone() && !p.getAdvancements().getOrStartProgress(adv).isDone(),"collecting someone else's dish grants neither award");
        b=start(l,POS,0);p=actor(b);ticks(b,160);click(b,p,spatula());
        put(b,p,TWO[0],false);click(b,p,spatula());ticks(b,160);
        p.getInventory().setItem(8,new ItemStack(ModItems.CANTONESE_COOKBOOK.get()));click(b,p,ItemStack.EMPTY);
        check(p.getAdvancements().getOrStartProgress(wokHei).isDone(),"both stirs unlock wok hei even carrying a book");
        check(inv(p,item(IDS[0]))==1&&!p.getAdvancements().getOrStartProgress(adv).isDone(),"carrying cookbook does not grant self_taught_chef");
        b=start(l,POS,0);p=actor(b);ticks(b,160);click(b,p,spatula());
        b.loadCustomOnly(b.saveCustomOnly(s.registryAccess()),s.registryAccess());
        put(b,p,TWO[0],false);click(b,p,spatula());ticks(b,160);click(b,p,ItemStack.EMPTY);
        check(inv(p,item(IDS[0]))==1&&p.getAdvancements().getOrStartProgress(adv).isDone(),"cooking wok dish without cookbook grants self_taught_chef");
    }
    public static void run(MinecraftServer s,String platform){pending=true;for(int x=0;x<=6;x++)for(int z=0;z<=2;z++)s.overworld().setChunkForced(x,z,true);dev.architectury.event.events.common.TickEvent.SERVER_POST.register(new dev.architectury.event.events.common.TickEvent.Server(){int warm;boolean finished;public void tick(MinecraftServer current){if(current!=s||finished||++warm<30)return;finished=true;try{registryAndMatching(s);if(Boolean.getBoolean("cantonesedelight.gate112Reload"))reload(s);else{exploration(s);eightDishes(s);windowsAndConflict(s);selfTaughtAdvancement(s);breaking(s);save(s);}Gate1Audit.passed=true;CantoneseDelight.LOGGER.info("GATE112 {} SUCCESS platform={}",Boolean.getBoolean("cantonesedelight.gate112Reload")?"NEW JVM RELOAD":"RECIPES AND SAVE",platform);}catch(Throwable f){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GATE112 FAILED platform="+platform,f);}finally{pending=false;for(int x=0;x<=6;x++)for(int z=0;z<=2;z++)s.overworld().setChunkForced(x,z,false);s.halt(false);}}});}
}
