package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.registry.*;
import dev.cfood.cantonesedelight.world.GrocerTrades;
import dev.cfood.cantonesedelight.world.GrocerTrades.Tier;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import java.util.*;

/** Gate 12.0 only: real Vanilla job-site acquisition/loss, no old machine or Wok suites. */
public final class Gate120Audit {
    public static boolean pending;
    static final BlockPos POS=new BlockPos(8,300,8);
    static void check(boolean ok,String m){Gate1Audit.require(ok,"Gate12.0: "+m);}
    static ResourceLocation id(String path){return ResourceLocation.parse("cantonesedelight:"+path);}
    static long count(net.minecraft.core.Registry<?> r){return r.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count();}
    static void data(MinecraftServer s){
        check(ModItems.ids().size()==76&&count(BuiltInRegistries.ITEM)==76&&count(BuiltInRegistries.BLOCK)==20,"76 unique items /20 blocks");
        check(count(BuiltInRegistries.POINT_OF_INTEREST_TYPE)==1&&count(BuiltInRegistries.VILLAGER_PROFESSION)==1,"one POI and one Grocer profession");
        check(count(BuiltInRegistries.BLOCK_ENTITY_TYPE)==7&&count(BuiltInRegistries.MENU)==3&&s.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==58,"7 BE /3 menus /58 recipes");
        check(ModItems.GROCERY_SHELF.get() instanceof BlockItem b&&b.getBlock()==ModBlocks.GROCERY_SHELF.get(),"shelf BlockItem points to correct block");
        check(ModBlocks.GROCERY_SHELF.get() instanceof dev.cfood.cantonesedelight.block.GroceryShelfBlock && !(ModBlocks.GROCERY_SHELF.get() instanceof net.minecraft.world.level.block.EntityBlock),"shaped grocery shelf without a block entity");
        check(ModBlocks.GROCERY_SHELF.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE)&&ModBlocks.STEAMER.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE)&&ModBlocks.OIL_PRESS.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE),"shelf axe tag appended, existing steamer/oil-press entries retained");
        for(var state:ModBlocks.GROCERY_SHELF.get().getStateDefinition().getPossibleStates())check(PoiTypes.forState(state).orElseThrow().is(ModVillagers.SHELF_KEY),"all shelf states bound in Vanilla POI index");
        var holder=BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolderOrThrow(ModVillagers.SHELF_KEY);
        check(holder.value().maxTickets()==1&&VillagerProfession.ALL_ACQUIRABLE_JOBS.test(holder),"one worker capacity and acquire-job tag");
        check(BuiltInRegistries.VILLAGER_PROFESSION.getKey(ModVillagers.GROCER.get()).equals(id("grocer")),"profession ID exact");
        check(ModVillagers.GROCER.get().heldJobSite().test(holder)&&ModVillagers.GROCER.get().acquirableJobSite().test(holder),"Grocer holds/acquires own shelf");
        for(var profession:BuiltInRegistries.VILLAGER_PROFESSION)if(profession!=ModVillagers.GROCER.get()&&profession!=VillagerProfession.NONE)check(!profession.heldJobSite().test(holder)&&!profession.acquirableJobSite().test(holder),"other profession does not own/acquire shelf: "+profession);
        for(var h:BuiltInRegistries.POINT_OF_INTEREST_TYPE.holders().toList())if(!h.is(ModVillagers.SHELF_KEY))check(!ModVillagers.GROCER.get().heldJobSite().test(h)&&!ModVillagers.GROCER.get().acquirableJobSite().test(h),"Grocer cannot claim another workstation");
        check(GrocerTrades.approvedTerms().size()==9&&GrocerTrades.listings(GrocerTrades.approvedTerms()).values().stream().mapToInt(List::size).sum()==9,"all nine production sales have approved terms");
        String[][] expected={{"salt","white_vinegar","soy_sauce"},{"oyster_sauce","fermented_bean_curd","cantonese_cookbook"},{"maltose","shrimp_paste","five_spice_powder"},{},{}};
        var testTerms=new HashMap<ResourceLocation,GrocerTrades.SaleTerms>();
        for(var tier:Tier.values()){
            check(GrocerTrades.products(tier).stream().map(p->p.item().getPath()).toList().equals(List.of(expected[tier.ordinal()])),"frozen product tier "+tier);
            for(var p:GrocerTrades.products(tier)){
                check(BuiltInRegistries.ITEM.containsKey(p.item())&&ModItems.ids().contains(p.item().getPath()),"reuse existing registered item "+p.item());
                testTerms.put(p.item(),new GrocerTrades.SaleTerms(7,1,3,2,.09F)); // Audit-only values; never installed in profession trades.
            }
        }
        var listings=GrocerTrades.listings(testTerms);var actor=Gate2ContentAudit.actor(s.overworld());
        for(var tier:Tier.values())for(int i=0;i<listings.get(tier).size();i++){
            var offer=listings.get(tier).get(i).getOffer(actor,s.overworld().random);var p=GrocerTrades.products(tier).get(i);
            check(offer!=null&&offer.getResult().is(BuiltInRegistries.ITEM.get(p.item()))&&offer.getResult().getCount()==1&&offer.getBaseCostA().getCount()==7&&offer.getMaxUses()==3&&offer.getXp()==2&&Float.compare(offer.getPriceMultiplier(),.09F)==0,"central parameter入口 produces exact audit-only offer: "+p.item());
        }
        // Exercise the exact common getOffers hook with temporary audit-only terms; restore before real AI probe.
        try{
            var field=GrocerTrades.class.getDeclaredField("registeredSales");field.setAccessible(true);var previous=field.get(null);
            try{
                field.set(null,listings);var probe=EntityType.VILLAGER.create(s.overworld());probe.setVillagerData(probe.getVillagerData().setProfession(ModVillagers.GROCER.get()));
                for(int level=1;level<=5;level++){
                    probe.setVillagerData(probe.getVillagerData().setLevel(level));var offers=probe.getOffers();
                    check(offers.size()==Math.min(level,3)*3,"audit-only reached-tier hook includes all goods, level="+level);
                    check(probe.getOffers().size()==offers.size(),"reopening does not duplicate Grocer offers");
                }
                var first=probe.getOffers().getFirst();first.increaseUses();check(probe.getOffers().getFirst()==first&&first.getUses()==1,"reopening preserves offer stock/uses object");
                for(var profession:List.of(VillagerProfession.FARMER,VillagerProfession.FISHERMAN)){
                    var other=EntityType.VILLAGER.create(s.overworld());other.setVillagerData(other.getVillagerData().setProfession(profession));var offers=other.getOffers();var snapshot=List.copyOf(offers);GrocerTrades.append(other,offers);check(snapshot.equals(offers),"Grocer hook leaves existing offers unchanged for "+profession);
                }
            }finally{field.set(null,previous);}
        }catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
        check(ModItems.CANTONESE_COOKBOOK.get().getClass()==Item.class&&ModItems.CANTONESE_COOKBOOK.get()==BuiltInRegistries.ITEM.get(id("cantonese_cookbook")),"existing plain Cookbook reused, no functionality introduced");
    }
    public static void run(MinecraftServer s,String platform){
        pending=true;var l=s.overworld();l.setChunkForced(0,0,true);
        dev.architectury.event.events.common.TickEvent.SERVER_POST.register(new dev.architectury.event.events.common.TickEvent.Server(){
            int age,phase;Villager villager;ServerPlayer player;boolean finished;
            public void tick(MinecraftServer current){if(current!=s||finished)return;age++;
                try{
                    if(phase==0&&age==30){
                        data(s);l.setDayTime(3000);l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,s);
                        for(int x=2;x<=13;x++)for(int z=2;z<=13;z++){
                            l.setBlockAndUpdate(new BlockPos(x,299,z),Blocks.STONE.defaultBlockState());
                            for(int y=300;y<=303;y++)l.setBlockAndUpdate(new BlockPos(x,y,z),(x==2||x==13||z==2||z==13)?Blocks.GLASS.defaultBlockState():Blocks.AIR.defaultBlockState());
                        }
                        l.getEntitiesOfClass(ItemEntity.class,new AABB(POS).inflate(4)).forEach(ItemEntity::discard);
                        player=(ServerPlayer)Gate2ContentAudit.actor(l);player.setPos(8.5,300,10.5);
                        var held=new ItemStack(ModItems.GROCERY_SHELF.get(),2);player.setItemInHand(InteractionHand.MAIN_HAND,held);
                        check(held.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atBottomCenterOf(POS),Direction.UP,POS.below(),false))).consumesAction()&&held.getCount()==1&&l.getBlockState(POS).is(ModBlocks.GROCERY_SHELF.get()),"real shelf placement consumes exactly one");
                        check(l.getBlockEntity(POS)==null&&l.getBlockState(POS).getMenuProvider(l,POS)==null,"no BE/Container/Menu on shelf");
                        check(l.getPoiManager().getType(POS).orElseThrow().is(ModVillagers.SHELF_KEY),"world POI manager detects placed shelf");
                        phase=1;
                    }else if(phase==1&&age>=35){
                        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_AXE));check(player.gameMode.destroyBlock(POS),"survival axe breaks shelf");phase=2;
                    }else if(phase==2&&age>=40){
                        check(Gate2ContentAudit.drops(l,new AABB(POS).inflate(3),ModItems.GROCERY_SHELF.get())==1,"exactly one shelf dropped, no duplicate");
                        check(l.getPoiManager().getType(POS).isEmpty(),"break removes shelf POI");
                        l.setBlockAndUpdate(POS,ModBlocks.GROCERY_SHELF.get().defaultBlockState());
                        l.getPoiManager().ensureLoadedAndValid(l,POS,16);
                        villager=EntityType.VILLAGER.create(l);villager.moveTo(9.5,300,8.5,0,0);villager.setVillagerData(villager.getVillagerData().setProfession(VillagerProfession.NONE));villager.refreshBrain(l);check(l.addFreshEntity(villager),"ordinary adult unemployed Villager spawned, no job memory injected");phase=3;
                    }else if(phase==3){
                        if(villager.getVillagerData().getProfession()==ModVillagers.GROCER.get()){
                            check(villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).orElseThrow().equals(GlobalPos.of(l.dimension(),POS)),"Vanilla AI naturally acquired shelf and became Grocer");
                            var name=villager.getName().getContents();check(name instanceof net.minecraft.network.chat.contents.TranslatableContents,"profession has translatable display name");
                            CantoneseDelight.LOGGER.info("GATE120 profession translation key={}",((net.minecraft.network.chat.contents.TranslatableContents)name).getKey());
                            for(String lang:List.of("en_us","zh_cn","zh_hk")){
                                try(var stream=Gate120Audit.class.getResourceAsStream("/assets/cantonesedelight/lang/"+lang+".json")){
                                    var json=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(Objects.requireNonNull(stream),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                                    check(json.has(((net.minecraft.network.chat.contents.TranslatableContents)name).getKey())&&json.has("block.cantonesedelight.grocery_shelf")&&json.has("item.cantonesedelight.cantonese_cookbook"),"actual platform profession name /shelf /Cookbook localized: "+lang);
                                }
                            }
                            check(!villager.getOffers().isEmpty() && villager.getOffers().stream().allMatch(o -> GrocerTrades.approvedTerms().containsKey(BuiltInRegistries.ITEM.getKey(o.getResult().getItem()))),"production Grocer has approved offers");
                            l.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());phase=4;age=0;
                        }else check(age<1000,"natural profession acquisition within bounded audit time");
                    }else if(phase==4){
                        if(villager.getVillagerData().getProfession()==VillagerProfession.NONE){
                            check(villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).isEmpty(),"untraded Grocer loses removed workstation through Vanilla AI");
                            villager.discard();finished=true;Gate1Audit.passed=true;CantoneseDelight.LOGGER.info("GATE120 FOUNDATION SUCCESS platform={}",platform);finish();
                        }else check(age<500,"untraded profession reset after shelf removal within bounded audit time");
                    }
                }catch(Throwable failure){finished=true;Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GATE120 FAILED platform="+platform,failure);finish();}
            }
            void finish(){if(villager!=null)villager.discard();l.setChunkForced(0,0,false);pending=false;s.halt(false);}
        });
    }
}
