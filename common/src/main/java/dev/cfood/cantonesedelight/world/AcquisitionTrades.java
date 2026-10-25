package dev.cfood.cantonesedelight.world;

import net.minecraft.world.entity.npc.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import java.util.List;

/** Guaranteed additive fallback offers; never replaces a profession's random vanilla/FD pool. */
public final class AcquisitionTrades {
    public record Entry(VillagerProfession profession,int level,String item,int price,int count){}
    public static final List<Entry> ENTRIES=List.of(
        new Entry(VillagerProfession.FARMER,1,"soybean",2,1),new Entry(VillagerProfession.FARMER,1,"scallion",2,1),
        new Entry(VillagerProfession.FARMER,2,"ginger",2,1),new Entry(VillagerProfession.FARMER,2,"pineapple",3,2),
        new Entry(VillagerProfession.FARMER,3,"garlic",2,1),new Entry(VillagerProfession.FARMER,3,"water_spinach",2,1),
        new Entry(VillagerProfession.FARMER,4,"bell_pepper",2,1),
        new Entry(VillagerProfession.FISHERMAN,1,"shrimp",2,2),new Entry(VillagerProfession.FISHERMAN,2,"sea_bass",3,2));
    public static void append(Villager villager,MerchantOffers offers){
        if(villager.level().isClientSide)return;
        var data=villager.getVillagerData();
        for(var entry:ENTRIES){
            if(data.getProfession()!=entry.profession||data.getLevel()<entry.level)continue;
            Item item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(NaturalAcquisition.id(entry.item));
            if(offers.stream().anyMatch(o->o.getResult().is(item)))continue;
            offers.add(new MerchantOffer(new ItemCost(Items.EMERALD,entry.price),new ItemStack(item,entry.count),12,entry.level*2,0.05F));
        }
    }
}
