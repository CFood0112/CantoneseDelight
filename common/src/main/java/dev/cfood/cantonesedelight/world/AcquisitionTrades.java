package dev.cfood.cantonesedelight.world;

import net.minecraft.world.entity.npc.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import java.util.*;
import net.minecraft.util.RandomSource;

/** Three guaranteed fallback goods plus at most two stable random crop conveniences per farmer. */
public final class AcquisitionTrades {
    public record Entry(VillagerProfession profession,int level,String item,int price,int count){}
    public static final List<Entry> ENTRIES=List.of(
        new Entry(VillagerProfession.FARMER,1,"soybean",2,1),new Entry(VillagerProfession.FARMER,1,"scallion",2,1),
        new Entry(VillagerProfession.FARMER,2,"ginger",2,1),new Entry(VillagerProfession.FARMER,2,"pineapple",3,2),
        new Entry(VillagerProfession.FARMER,3,"garlic",2,1),new Entry(VillagerProfession.FARMER,3,"water_spinach",2,1),
        new Entry(VillagerProfession.FARMER,4,"bell_pepper",2,1),
        new Entry(VillagerProfession.FISHERMAN,1,"shrimp",2,2),new Entry(VillagerProfession.FISHERMAN,2,"sea_bass",3,2));
    public static List<Entry> unlocked(UUID uuid,VillagerProfession profession,int level){
        var chosen=new ArrayList<Entry>();
        if(profession==VillagerProfession.FARMER){
            // UUID is already saved by Vanilla: no reroll on opening, restocking, promotion or restart.
            var random=RandomSource.create(uuid.getMostSignificantBits()^Long.rotateLeft(uuid.getLeastSignificantBits(),17)^0x43414E544F4E4553L);
            for(var group:List.of(List.of("soybean","scallion","ginger"),List.of("garlic","water_spinach","bell_pepper")))
                if(random.nextBoolean()){
                    String selected=group.get(random.nextInt(group.size()));
                    ENTRIES.stream().filter(e->e.item.equals(selected)).findFirst().ifPresent(chosen::add);
                }
        }
        ENTRIES.stream().filter(e->e.item.equals("pineapple")||e.profession==VillagerProfession.FISHERMAN).forEach(chosen::add);
        return chosen.stream().filter(e->e.profession==profession&&e.level<=level).toList();
    }
    private static Item item(Entry entry){return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(NaturalAcquisition.id(entry.item));}
    public static MerchantOffer create(Entry entry){return new MerchantOffer(new ItemCost(Items.EMERALD,entry.price),new ItemStack(item(entry),entry.count),12,entry.level*2,0.05F);}
    private static boolean legacyCrop(MerchantOffer offer){
        // Migrate only the exact signature of our Gate 3 crop offers; never clear a profession's list.
        return ENTRIES.stream().filter(e->e.profession==VillagerProfession.FARMER&&!e.item.equals("pineapple"))
            .anyMatch(e->offer.getResult().is(item(e))&&offer.getResult().getCount()==e.count
                &&offer.getBaseCostA().is(Items.EMERALD)&&offer.getBaseCostA().getCount()==e.price&&offer.getCostB().isEmpty()
                &&offer.getMaxUses()==12&&offer.getXp()==e.level*2&&Float.compare(offer.getPriceMultiplier(),0.05F)==0);
    }
    public static void append(Villager villager,MerchantOffers offers){
        if(villager.level().isClientSide)return;
        var data=villager.getVillagerData();
        var desired=unlocked(villager.getUUID(),data.getProfession(),data.getLevel());
        if(data.getProfession()==VillagerProfession.FARMER)
            offers.removeIf(o->legacyCrop(o)&&desired.stream().noneMatch(e->o.getResult().is(item(e))));
        for(var entry:desired){
            if(offers.stream().anyMatch(o->o.getResult().is(item(entry))))continue;
            offers.add(create(entry));
        }
    }
}
