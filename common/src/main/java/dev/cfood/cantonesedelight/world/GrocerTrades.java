package dev.cfood.cantonesedelight.world;

import dev.cfood.cantonesedelight.registry.ModVillagers;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import java.util.*;

/** Seed and seasoning listings plus a starter barter and level-scaled page stock. */
public final class GrocerTrades {
    private static final Map<Product,VillagerTrades.ItemListing> registeredSales=new LinkedHashMap<>();
    public enum Tier {
        NOVICE(1),APPRENTICE(2),JOURNEYMAN(3),EXPERT(4),MASTER(5);
        public final int level;
        Tier(int level){this.level=level;}
    }
    public record Product(Tier tier,ResourceLocation item){}
    public record SaleTerms(int emeralds,int count,int maxUses,int xp,float priceMultiplier){
        public SaleTerms{
            if(emeralds<1||emeralds>64||count<1||maxUses<1||xp<0||!Float.isFinite(priceMultiplier)||priceMultiplier<0)throw new IllegalArgumentException("Invalid Grocer sale terms");
        }
    }
    private static Product product(Tier tier,String id){return new Product(tier,NaturalAcquisition.id(id));}
    public static final List<Product> PRODUCTS=List.of(
        product(Tier.NOVICE,"salt"),product(Tier.NOVICE,"white_vinegar"),product(Tier.NOVICE,"soy_sauce"),
        product(Tier.APPRENTICE,"chinese_kale_seeds"),product(Tier.APPRENTICE,"oyster_sauce"),product(Tier.APPRENTICE,"fermented_bean_curd"),
        product(Tier.JOURNEYMAN,"maltose"),product(Tier.JOURNEYMAN,"shrimp_paste"),product(Tier.JOURNEYMAN,"five_spice_powder"));
    private static final Map<ResourceLocation,SaleTerms> APPROVED_TERMS=Map.of(
        NaturalAcquisition.id("chinese_kale_seeds"),new SaleTerms(1,4,16,1,.05F),
        NaturalAcquisition.id("salt"),new SaleTerms(1,4,16,1,.05F),
        NaturalAcquisition.id("white_vinegar"),new SaleTerms(1,1,12,1,.05F),
        NaturalAcquisition.id("soy_sauce"),new SaleTerms(2,1,12,1,.05F),
        NaturalAcquisition.id("oyster_sauce"),new SaleTerms(2,1,10,5,.05F),
        NaturalAcquisition.id("fermented_bean_curd"),new SaleTerms(2,1,10,5,.05F),
        NaturalAcquisition.id("maltose"),new SaleTerms(2,1,8,10,.05F),
        NaturalAcquisition.id("shrimp_paste"),new SaleTerms(3,1,8,10,.05F),
        NaturalAcquisition.id("five_spice_powder"),new SaleTerms(2,1,8,10,.05F));
    public static Map<ResourceLocation,SaleTerms> approvedTerms(){return APPROVED_TERMS;}
    public static List<Product> products(Tier tier){return PRODUCTS.stream().filter(p->p.tier()==tier).toList();}
    public static Map<Tier,List<VillagerTrades.ItemListing>> listings(Map<ResourceLocation,SaleTerms> terms){
        if(!PRODUCTS.stream().map(Product::item).toList().containsAll(terms.keySet()))throw new IllegalArgumentException("Unknown Grocer product");
        var result=new EnumMap<Tier,List<VillagerTrades.ItemListing>>(Tier.class);
        for(var tier:Tier.values()){
            var entries=new ArrayList<VillagerTrades.ItemListing>();
            for(var product:products(tier)){
                var sale=terms.get(product.item());if(sale==null)continue;
                var item=BuiltInRegistries.ITEM.get(product.item());
                if(item==Items.AIR||sale.count()>item.getDefaultMaxStackSize())throw new IllegalArgumentException("Invalid product/quantity: "+product.item());
                entries.add((entity,random)->new MerchantOffer(new ItemCost(Items.EMERALD,sale.emeralds()),new ItemStack(item,sale.count()),sale.maxUses(),sale.xp(),sale.priceMultiplier()));
            }
            result.put(tier,List.copyOf(entries));
        }
        return Collections.unmodifiableMap(result);
    }
    public static void register(){
        var tiers=listings(approvedTerms());
        for(var tier:Tier.values()){
            var goods=products(tier);for(int i=0;i<goods.size();i++)registeredSales.put(goods.get(i),tiers.get(tier).get(i));
        }
    }
    /** Include every approved reached-tier good, bypassing Vanilla's two-random-candidates limit. */
    public static void append(Villager villager,MerchantOffers offers){
        if(villager.level().isClientSide||villager.getVillagerData().getProfession()!=ModVillagers.GROCER.get())return;
        offers.removeIf(o -> o.getResult().is(ModItems.CANTONESE_COOKBOOK.get())
            && o.getBaseCostA().is(Items.EMERALD) && o.getBaseCostA().getCount()==6
            && o.getCostB().isEmpty() && o.getMaxUses()==4 && o.getXp()==10);
        var existing=new HashSet<Item>();
        for(var offer:offers)existing.add(offer.getResult().getItem());
        int level=villager.getVillagerData().getLevel();
        if (!existing.contains(ModItems.TATTERED_COOKBOOK.get())) {
            offers.add(new MerchantOffer(new ItemCost(Items.PAPER, 3), Optional.of(new ItemCost(ModItems.SOYBEAN.get(), 5)),
                new ItemStack(ModItems.TATTERED_COOKBOOK.get()), 4, 2, 0F));
        }
        int stock = 2 * level;
        if (!existing.contains(ModItems.COOKBOOK_TORN_PAGE.get())) {
            offers.add(pageOffer(0, stock));
        } else {
            for (int i = 0; i < offers.size(); i++) {
                var sale = offers.get(i);
                if (sale.getResult().is(ModItems.COOKBOOK_TORN_PAGE.get()) && sale.getMaxUses() < stock
                        && sale.getBaseCostA().is(Items.EMERALD) && sale.getBaseCostA().getCount() == 3 && sale.getCostB().isEmpty()) {
                    offers.set(i, pageOffer(sale.getUses(), stock));
                    break;
                }
            }
        }
        registeredSales.forEach((product,listing)->{
            if(product.tier().level<=level&&existing.add(BuiltInRegistries.ITEM.get(product.item())))
                offers.add(listing.getOffer(villager,villager.getRandom()));
        });
    }
    private static MerchantOffer pageOffer(int used, int stock) {
        return new MerchantOffer(new ItemCost(Items.EMERALD, 3), Optional.empty(),
            new ItemStack(ModItems.COOKBOOK_TORN_PAGE.get()), used, stock, 5, 0F);
    }
    private GrocerTrades(){}
}
