package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.registry.*;
import dev.cfood.cantonesedelight.world.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Block;
import java.util.*;

/** Formal terms + crafting + real Vanilla menu/restock paths; no natural AI or old machine suite. */
public final class Gate121Audit {
    public static boolean pending;
    static final String[] IDS={"salt","white_vinegar","soy_sauce","oyster_sauce","fermented_bean_curd","cantonese_cookbook","maltose","shrimp_paste","five_spice_powder"};
    static final int[] PRICE={1,1,2,2,2,6,2,3,2},COUNT={4,1,1,1,1,1,1,1,1},STOCK={16,12,12,10,10,4,8,8,8},XP={1,1,1,5,5,10,10,10,10};
    static void check(boolean ok,String m){Gate1Audit.require(ok,"Gate12.1: "+m);}
    static ResourceLocation id(String path){return ResourceLocation.parse("cantonesedelight:"+path);}
    static Item item(String name){return BuiltInRegistries.ITEM.get(id(name));}
    static Villager grocer(ServerLevel level,int rank){var v=EntityType.VILLAGER.create(level);v.setVillagerData(v.getVillagerData().setProfession(ModVillagers.GROCER.get()).setLevel(rank));return v;}
    static void offer(MerchantOffer o,int i){
        check(o.getBaseCostA().is(Items.EMERALD)&&o.getBaseCostA().getCount()==PRICE[i]&&o.getCostB().isEmpty()&&o.getResult().is(item(IDS[i]))&&o.getResult().getCount()==COUNT[i]&&o.getMaxUses()==STOCK[i]&&o.getXp()==XP[i]&&Float.compare(o.getPriceMultiplier(),.05F)==0,"exact frozen price/count/stock/XP/multiplier: "+IDS[i]);
    }
    static void tiers(MinecraftServer s){
        check(GrocerTrades.approvedTerms().size()==9,"nine formal terms, no test configuration");
        var progressing=grocer(s.overworld(),1);
        for(int rank=1;rank<=5;rank++){
            progressing.setVillagerData(progressing.getVillagerData().setLevel(rank));var offers=progressing.getOffers();int size=Math.min(rank,3)*3;
            check(offers.size()==size,"promoted rank "+rank+" has exactly "+size+" offers");
            for(int i=0;i<size;i++)offer(offers.get(i),i);
            var snapshot=List.copyOf(offers);check(progressing.getOffers().equals(snapshot),"reopening promoted rank does not replace/duplicate offers");
            var fresh=grocer(s.overworld(),rank);check(fresh.getOffers().size()==size,"fresh rank "+rank+" includes all lower-tier goods");
            for(var o:fresh.getOffers())check(!o.getResult().is(Items.EMERALD),"no V1 buyback or other currency result");
        }
        check(GrocerTrades.products(GrocerTrades.Tier.EXPERT).isEmpty()&&GrocerTrades.products(GrocerTrades.Tier.MASTER).isEmpty(),"Expert/Master deliberately have no extra products");
        check(new ItemStack(ModItems.CANTONESE_COOKBOOK.get()).getMaxStackSize()==1&&ModItems.CANTONESE_COOKBOOK.get() instanceof dev.cfood.cantonesedelight.item.CantoneseCookbookItem,"registered cookbook trades as a single book");
    }
    static List<ItemStack> grid(Item plank){return new ArrayList<>(List.of(new ItemStack(plank),new ItemStack(plank),new ItemStack(plank),new ItemStack(Items.STICK),ItemStack.EMPTY,new ItemStack(Items.STICK),new ItemStack(plank),new ItemStack(plank),new ItemStack(plank)));}
    static void crafting(MinecraftServer s){
        var recipe=s.getRecipeManager().byKey(id("crafting/grocery_shelf")).orElseThrow().value();check(recipe instanceof ShapedRecipe,"shelf shaped recipe loaded");var r=(CraftingRecipe)recipe;
        check(s.getRecipeManager().getRecipes().stream().filter(h->h.value() instanceof CraftingRecipe&&h.value().getResultItem(s.registryAccess()).is(ModItems.GROCERY_SHELF.get())).count()==1,"unique shelf crafting recipe, no shapeless alternative");
        var planks=BuiltInRegistries.ITEM.stream().filter(i->BuiltInRegistries.ITEM.getKey(i).getNamespace().equals("minecraft")&&new ItemStack(i).is(ItemTags.PLANKS)).toList();
        for(var expected:List.of(Items.OAK_PLANKS,Items.SPRUCE_PLANKS,Items.BIRCH_PLANKS,Items.JUNGLE_PLANKS,Items.ACACIA_PLANKS,Items.DARK_OAK_PLANKS,Items.MANGROVE_PLANKS,Items.CHERRY_PLANKS,Items.BAMBOO_PLANKS,Items.CRIMSON_PLANKS,Items.WARPED_PLANKS))check(planks.contains(expected),"Vanilla plank tag includes "+expected);
        for(var plank:planks){var input=CraftingInput.of(3,3,grid(plank));check(r.matches(input,s.overworld()),"any tagged Vanilla plank matches: "+plank);var result=r.assemble(input,s.registryAccess());check(result.is(ModItems.GROCERY_SHELF.get())&&result.getCount()==1,"one shelf output");}
        var mixed=grid(Items.OAK_PLANKS);int n=0;for(int i:List.of(0,1,2,6,7,8))mixed.set(i,new ItemStack(planks.get(n++%planks.size())));check(r.matches(CraftingInput.of(3,3,mixed),s.overworld()),"mixed tagged planks accepted");
        var proper=grid(Items.OAK_PLANKS);
        for(int i=0;i<9;i++){var copy=new ArrayList<>(proper);if(i==4)copy.set(i,new ItemStack(Items.STICK));else copy.set(i,ItemStack.EMPTY);check(!r.matches(CraftingInput.of(3,3,copy),s.overworld()),"missing/extra material rejected at cell "+i);}
        var wrong=new ArrayList<>(proper);Collections.swap(wrong,0,4);check(!r.matches(CraftingInput.of(3,3,wrong),s.overworld()),"same material counts but wrong pattern rejected");
        var mirrored=new ArrayList<ItemStack>();for(int y=0;y<3;y++)for(int x=0;x<3;x++)mirrored.add(proper.get(y*3+2-x));check(r.matches(CraftingInput.of(3,3,mirrored),s.overworld()),"normal Vanilla shaped mirror accepted");
        var pos=new net.minecraft.core.BlockPos(8,300,8);
        var level=s.overworld();
        level.setBlockAndUpdate(pos,ModBlocks.GROCERY_SHELF.get().defaultBlockState());
        check(level.getBlockState(pos).is(ModBlocks.GROCERY_SHELF.get())&&!level.getBlockState(pos).hasBlockEntity()&&level.getBlockEntity(pos)==null,"placed shelf has no block entity");
    }
    static MerchantMenu open(Villager v,ServerPlayer p,int i){v.setTradingPlayer(p);var menu=new MerchantMenu(1,p.getInventory(),v);menu.setSelectionHint(i);return menu;}
    static void purchase(Villager v,ServerPlayer p,MerchantMenu menu,int index){
        var o=v.getOffers().get(index);int cost=o.getCostA().getCount(),uses=o.getUses(),xp=v.getVillagerXp();var result=o.getResult();int before=Gate2ContentAudit.inventoryCount(p,result.getItem());
        menu.getSlot(0).set(new ItemStack(Items.EMERALD,cost));menu.setSelectionHint(index);
        check(menu.getSlot(2).getItem().is(result.getItem())&&menu.getSlot(2).getItem().getCount()==result.getCount(),"Vanilla merchant output slot populated");
        check(!menu.quickMoveStack(p,2).isEmpty(),"Vanilla output shift-click performs trade");
        check(menu.getSlot(0).getItem().isEmpty()&&o.getUses()==uses+1&&v.getVillagerXp()==xp+o.getXp()&&Gate2ContentAudit.inventoryCount(p,result.getItem())==before+result.getCount(),"exact emerald consumption/result/one use/XP via Vanilla transaction");
    }
    static void transactions(MinecraftServer s){
        var level=s.overworld();var p=(ServerPlayer)Gate2ContentAudit.actor(level);
        for(int i=0;i<9;i++){
            p.getInventory().clearContent();var v=grocer(level,5);var original=v.getOffers().get(i);var menu=open(v,p,i);purchase(v,p,menu,i);menu.removed(p);
            var reopened=open(v,p,i);check(v.getOffers().get(i)==original&&original.getUses()==1&&v.getOffers().size()==9,"closing/reopening retains same used offer: "+IDS[i]);reopened.removed(p);
        }
        var v=grocer(level,2);var oyster=v.getOffers().get(3);var menu=open(v,p,3);
        for(int i=0;i<10;i++)purchase(v,p,menu,3);
        menu.getSlot(0).set(new ItemStack(Items.EMERALD,64));menu.setSelectionHint(3);check(oyster.isOutOfStock()&&menu.getSlot(2).getItem().isEmpty(),"maxUses10 exhausts oyster sale, no eleventh result");menu.removed(p);
        check(v.canRestock()&&v.shouldRestock(),"Vanilla restock eligibility remains available for used offers");
        v.restock();check(v.getOffers().get(3)==oyster&&oyster.getUses()==0&&!oyster.isOutOfStock()&&v.getOffers().size()==6,"Vanilla restock restores stock without rebuilding or adding offers");
        check(oyster.getCostA().getCount()>oyster.getBaseCostA().getCount(),"Vanilla demand changes effective price after sold-out restock");
        var reopened=open(v,p,3);check(v.getOffers().get(3)==oyster&&oyster.getCostA().getCount()>oyster.getBaseCostA().getCount(),"reopening preserves Vanilla demand price");purchase(v,p,reopened,3);reopened.removed(p);
        check(!v.shouldRestock(),"Vanilla same-day restock cooldown retained");
        // Vanilla in-memory NBT round-trip protects persisted stock/demand without a new JVM or AI suite.
        var tag=v.saveWithoutId(new net.minecraft.nbt.CompoundTag());var restored=grocer(level,2);restored.load(tag);check(restored.getOffers().size()==6&&restored.getOffers().get(3).getUses()==1&&restored.getOffers().get(3).getCostA().getCount()==oyster.getCostA().getCount(),"Vanilla saved merchant offers preserve uses/demand");
        for(var profession:List.of(VillagerProfession.FARMER,VillagerProfession.FISHERMAN)){
            var other=EntityType.VILLAGER.create(level);other.setVillagerData(other.getVillagerData().setProfession(profession));var offers=other.getOffers();var original=List.copyOf(offers);GrocerTrades.append(other,offers);check(offers.equals(original),"Grocer hook leaves existing "+profession+" offers unchanged");
        }
    }
    private static void farmerFilter(MinecraftServer server){
        var level=server.overworld();
        var farmer=net.minecraft.world.entity.EntityType.VILLAGER.create(level);
        farmer.setVillagerData(farmer.getVillagerData().setProfession(net.minecraft.world.entity.npc.VillagerProfession.FARMER).setLevel(1));
        var wanted=dev.cfood.cantonesedelight.world.AcquisitionTrades.unlocked(farmer.getUUID(),farmer.getVillagerData().getProfession(),1);
        var obsolete=dev.cfood.cantonesedelight.world.AcquisitionTrades.ENTRIES.stream().filter(e->e.level()==1&&e.profession()==farmer.getVillagerData().getProfession()&&!wanted.contains(e)).findFirst().orElseThrow();
        var old=dev.cfood.cantonesedelight.world.AcquisitionTrades.create(obsolete);
        var other=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,9),old.getResult().copy(),12,2,.05F);
        other.increaseUses();
        var offers=new net.minecraft.world.item.trading.MerchantOffers();offers.add(old);offers.add(other);
        dev.cfood.cantonesedelight.world.AcquisitionTrades.append(farmer,offers);
        check(!offers.contains(old)&&offers.contains(other)&&other.getUses()==1,"farmer retires only the old signature; preserves modified terms and uses");
    }
    static void counts(MinecraftServer s){
        check(ModItems.ids().size()==76&&Gate120Audit.count(BuiltInRegistries.ITEM)==76&&Gate120Audit.count(BuiltInRegistries.BLOCK)==20&&Gate120Audit.count(BuiltInRegistries.VILLAGER_PROFESSION)==1&&Gate120Audit.count(BuiltInRegistries.POINT_OF_INTEREST_TYPE)==1,"76 items /20 blocks /1 profession /1 POI");
        check(Gate120Audit.count(BuiltInRegistries.BLOCK_ENTITY_TYPE)==7&&Gate120Audit.count(BuiltInRegistries.MENU)==3&&s.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==58,"7 BE /3 Menu /58 recipes");
        for(String product:List.of("white_vinegar","oyster_sauce","shrimp_paste"))check(GrocerTrades.PRODUCTS.stream().anyMatch(entry->entry.item().equals(id(product)))&&GrocerTrades.approvedTerms().containsKey(id(product)),"formal reached-tier Survival source: "+product);
    }
    public static void run(MinecraftServer s,String platform){
        pending=true;s.overworld().getChunk(1,1);
        dev.architectury.event.events.common.TickEvent.SERVER_POST.register(new dev.architectury.event.events.common.TickEvent.Server(){int warm;boolean finished;public void tick(MinecraftServer current){if(current!=s||finished||++warm<10)return;finished=true;try{counts(s);farmerFilter(s);crafting(s);tiers(s);transactions(s);Gate1Audit.passed=true;CantoneseDelight.LOGGER.info("GATE121 TRADES AND CRAFTING SUCCESS platform={}",platform);}catch(Throwable failure){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GATE121 FAILED platform="+platform,failure);}finally{pending=false;s.halt(false);}}});
    }
}
