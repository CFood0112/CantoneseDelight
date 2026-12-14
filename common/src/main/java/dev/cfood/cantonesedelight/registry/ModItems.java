package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.cfood.cantonesedelight.CantoneseDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.food.FoodProperties;
import dev.architectury.registry.CreativeTabRegistry;
import dev.cfood.cantonesedelight.item.SoyMilkItem;
import dev.cfood.cantonesedelight.item.BurntMessItem;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(CantoneseDelight.MOD_ID, Registries.ITEM);
    private static final Map<String, RegistrySupplier<Item>> ENTRIES = new LinkedHashMap<>();
    public static final RegistrySupplier<Item> GROCERY_SHELF=add("grocery_shelf",()->new net.minecraft.world.item.BlockItem(ModBlocks.GROCERY_SHELF.get(),new Item.Properties()));
    // Wok food balance, shared consumption path.
    public static final RegistrySupplier<Item> BEEF_CHOW_FUN=nourishingFood("beef_chow_fun",7,.8F,6000,net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,600);
    public static final RegistrySupplier<Item> SHRIMP_SCRAMBLED_EGGS=nourishingFood("shrimp_scrambled_eggs",5,.8F,4800,net.minecraft.world.effect.MobEffects.REGENERATION,100);
    public static final RegistrySupplier<Item> PINEAPPLE_SWEET_AND_SOUR_PORK=nourishingFood("pineapple_sweet_and_sour_pork",7,.8F,6000,net.minecraft.world.effect.MobEffects.DAMAGE_BOOST,400);
    public static final RegistrySupplier<Item> SOY_SAUCE_SHRIMP=nourishingFood("soy_sauce_shrimp",6,.8F,4800,net.minecraft.world.effect.MobEffects.DIG_SPEED,600);
    public static final RegistrySupplier<Item> SOY_SAUCE_FRIED_NOODLES=nourishingFood("soy_sauce_fried_noodles",6,.8F,6000,null,0);
    public static final RegistrySupplier<Item> GINGER_SCALLION_BEEF=nourishingFood("ginger_scallion_beef",6,.8F,4800,net.minecraft.world.effect.MobEffects.DAMAGE_BOOST,400);
    public static final RegistrySupplier<Item> SHRIMP_PASTE_WATER_SPINACH=nourishingFood("shrimp_paste_water_spinach",4,.7F,3600,null,0);
    public static final RegistrySupplier<Item> FERMENTED_BEAN_CURD_WATER_SPINACH=nourishingFood("fermented_bean_curd_water_spinach",4,.7F,3600,null,0);
    public static final RegistrySupplier<Item> WOK=add("wok",()->new net.minecraft.world.item.BlockItem(ModBlocks.WOK.get(),new Item.Properties()));
    public static final RegistrySupplier<Item> CLAY_POT=add("clay_pot",()->new net.minecraft.world.item.BlockItem(ModBlocks.CLAY_POT.get(),new Item.Properties()));
    public static final RegistrySupplier<Item> SIZZLING_CHICKEN_CLAYPOT=comfortFood("sizzling_chicken_claypot",6,.8F,4800,net.minecraft.world.effect.MobEffects.DAMAGE_BOOST,400);
    public static final RegistrySupplier<Item> HAKKA_STUFFED_TOFU_CLAYPOT=comfortFood("hakka_stuffed_tofu_claypot",5,.8F,4800,net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,400);
    public static final RegistrySupplier<Item> CANTONESE_SAUSAGE_CLAYPOT_RICE=comfortFood("cantonese_sausage_claypot_rice",7,.8F,6000,net.minecraft.world.effect.MobEffects.DIG_SPEED,900);
    public static final RegistrySupplier<Item> FERMENTED_BEAN_CURD_CHICKEN=comfortFood("fermented_bean_curd_chicken",6,.8F,4800,net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE,600);
    public static final RegistrySupplier<Item> SHRIMP_CONGEE=comfortFood("shrimp_congee",3,.6F,2400,net.minecraft.world.effect.MobEffects.REGENERATION,100);
    public static final RegistrySupplier<Item> GARLIC_VERMICELLI_SHRIMP_CLAYPOT=comfortFood("garlic_vermicelli_shrimp_claypot",5,.8F,4800,net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,600);
    public static final RegistrySupplier<Item> STEAMER=add("steamer",()->new net.minecraft.world.item.BlockItem(ModBlocks.STEAMER.get(),new Item.Properties()));
    public static final RegistrySupplier<Item> STEAMED_SEA_BASS=nourishingFood("steamed_sea_bass",5,.8F,3600,net.minecraft.world.effect.MobEffects.WATER_BREATHING,1200);
    public static final RegistrySupplier<Item> STUFFED_BELL_PEPPER=nourishingFood("stuffed_bell_pepper",5,.7F,3600,net.minecraft.world.effect.MobEffects.ABSORPTION,600);
    public static final RegistrySupplier<Item> STEAMED_GARLIC_VERMICELLI_SHRIMP=nourishingFood("steamed_garlic_vermicelli_shrimp",6,.8F,3600,net.minecraft.world.effect.MobEffects.LUCK,1800);
    public static final RegistrySupplier<Item> STEAMED_EGG_CUSTARD=nourishingFood("steamed_egg_custard",4,.8F,4800,net.minecraft.world.effect.MobEffects.REGENERATION,200);
    public static final RegistrySupplier<Item> ROASTING_OVEN = add("roasting_oven", () -> new net.minecraft.world.item.BlockItem(ModBlocks.ROASTING_OVEN.get(),new Item.Properties()));
    public static final RegistrySupplier<Item> ROAST_GOOSE = plain("roast_goose");
    public static final RegistrySupplier<Item> ROAST_CHICKEN = plain("roast_chicken");
    public static final RegistrySupplier<Item> CRISPY_ROAST_PORK = plain("crispy_roast_pork");
    public static final RegistrySupplier<Item> CHAR_SIU = plain("char_siu");
    public static final RegistrySupplier<Item> ROAST_GOOSE_PORTION = portion("roast_goose_portion",6,6000,net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,600);
    public static final RegistrySupplier<Item> ROAST_CHICKEN_PORTION = portion("roast_chicken_portion",5,3600,net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,600);
    public static final RegistrySupplier<Item> CRISPY_ROAST_PORK_PORTION = portion("crispy_roast_pork_portion",5,3600,net.minecraft.world.effect.MobEffects.DAMAGE_BOOST,400);
    public static final RegistrySupplier<Item> CHAR_SIU_PORTION = portion("char_siu_portion",4,3600,net.minecraft.world.effect.MobEffects.DIG_SPEED,900);
    // v1.2 rice bowls: each inherits the exact buff of the siu mei portion it is built from.
    public static final RegistrySupplier<Item> ROAST_GOOSE_RICE = riceDish("roast_goose_rice",8,.8F,6000,net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,600);
    public static final RegistrySupplier<Item> CRISPY_ROAST_PORK_RICE = riceDish("crispy_roast_pork_rice",7,.8F,3600,net.minecraft.world.effect.MobEffects.DAMAGE_BOOST,400);
    public static final RegistrySupplier<Item> ROAST_CHICKEN_RICE = riceDish("roast_chicken_rice",7,.8F,3600,net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,600);
    public static final RegistrySupplier<Item> SORROWFUL_SOUL_RICE = add("sorrowful_soul_rice",()->{
        var food=new FoodProperties.Builder().nutrition(9).saturationModifier(1F)
            .effect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION,200,0),1F)
            .effect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST,600,0),1F);
        return new dev.cfood.cantonesedelight.item.DelightFoodItem(bowlFood(food),dev.cfood.cantonesedelight.item.DelightFoodItem.NOURISHMENT,6000);
    });
    public static final RegistrySupplier<Item> GOOSE_EGG = add("goose_egg",()->new dev.cfood.cantonesedelight.item.GooseEggItem(new Item.Properties().stacksTo(16)));
    /** Buffs are derived from the two recorded portions, never from this item's own food data. */
    public static final RegistrySupplier<Item> SIU_MEI_DOUBLE_RICE = add("siu_mei_double_rice",()->new dev.cfood.cantonesedelight.item.SiuMeiRiceItem(
        bowlFood(new FoodProperties.Builder().nutrition(7).saturationModifier(.8F))));
    public static final RegistrySupplier<Item> FERMENTATION_CROCK = add("fermentation_crock", () -> new net.minecraft.world.item.BlockItem(ModBlocks.CROCK.get(),new Item.Properties()));
    public static final RegistrySupplier<Item> MANUAL_OIL_PRESS = add("manual_oil_press", () -> new net.minecraft.world.item.BlockItem(ModBlocks.OIL_PRESS.get(),new Item.Properties()));

    public static final RegistrySupplier<Item> CHINESE_KALE = add("chinese_kale", () -> new Item(new Item.Properties().food(nutrition(1))));
    public static final RegistrySupplier<Item> CHINESE_KALE_SEEDS = add("chinese_kale_seeds", () ->
        new net.minecraft.world.item.ItemNameBlockItem(ModBlocks.crop("chinese_kale").get(), new Item.Properties()));
    public static final RegistrySupplier<Item> STIR_FRIED_CHINESE_KALE = comfortFood("stir_fried_chinese_kale",6,.7F,3600,net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,600);
    public static final RegistrySupplier<Item> SOYBEAN = crop("soybean", 1);
    public static final RegistrySupplier<Item> BEAN_SPROUTS = food("bean_sprouts", 1);
    public static final RegistrySupplier<Item> SCALLION = crop("scallion", 1);
    public static final RegistrySupplier<Item> GINGER = crop("ginger", 1);
    public static final RegistrySupplier<Item> GARLIC = crop("garlic", 1);
    public static final RegistrySupplier<Item> WATER_SPINACH = crop("water_spinach", 1);
    public static final RegistrySupplier<Item> BELL_PEPPER = crop("bell_pepper", 2);
    public static final RegistrySupplier<Item> PINEAPPLE = food("pineapple", 3);
    public static final RegistrySupplier<Item> SHRIMP = food("shrimp", 2);
    public static final RegistrySupplier<Item> PEELED_SHRIMP = food("peeled_shrimp", 2);
    public static final RegistrySupplier<Item> SEA_BASS = food("sea_bass", 2);
    public static final RegistrySupplier<Item> RAW_GOOSE = food("raw_goose", 2);
    public static final RegistrySupplier<Item> RAW_GOOSE_MEAT = add("raw_goose_meat", () -> new Item(new Item.Properties().food(net.minecraft.world.food.Foods.CHICKEN)));
    public static final RegistrySupplier<Item> COOKED_GOOSE_MEAT = add("cooked_goose_meat", () -> new Item(new Item.Properties().food(net.minecraft.world.food.Foods.COOKED_CHICKEN)));
    public static final RegistrySupplier<Item> RICE_NOODLES = plain("rice_noodles");
    public static final RegistrySupplier<Item> VERMICELLI = plain("vermicelli");
    public static final RegistrySupplier<Item> STARCH = plain("starch");
    public static final RegistrySupplier<Item> MINCED_PORK = plain("minced_pork");
    public static final RegistrySupplier<Item> SOY_MILK = add("soy_milk", () -> new SoyMilkItem(bottleProperties().food(nutrition(2))));
    public static final RegistrySupplier<Item> TOFU = food("tofu", 2);
    public static final RegistrySupplier<Item> SOY_SAUCE_MASH = plain("soy_sauce_mash");
    public static final RegistrySupplier<Item> FERMENTED_BEAN_CURD = food("fermented_bean_curd", 2);
    public static final RegistrySupplier<Item> SOY_SAUCE = bottle("soy_sauce");
    public static final RegistrySupplier<Item> COOKING_OIL = bottle("cooking_oil");
    public static final RegistrySupplier<Item> SOYBEAN_MEAL = plain("soybean_meal");
    public static final RegistrySupplier<Item> SALT = plain("salt");
    public static final RegistrySupplier<Item> SEAWATER_BOTTLE = bottle("seawater_bottle");
    public static final RegistrySupplier<Item> RAW_CANTONESE_SAUSAGE = add("raw_cantonese_sausage", () -> new net.minecraft.world.item.ItemNameBlockItem(ModBlocks.HANGING_SAUSAGE.get(),new Item.Properties()));
    public static final RegistrySupplier<Item> CANTONESE_SAUSAGE = food("cantonese_sausage", 6);
    public static final RegistrySupplier<Item> OYSTER_SAUCE = bottle("oyster_sauce");
    public static final RegistrySupplier<Item> SHRIMP_PASTE = plain("shrimp_paste");
    public static final RegistrySupplier<Item> FIVE_SPICE_POWDER = plain("five_spice_powder");
    public static final RegistrySupplier<Item> WHITE_VINEGAR = bottle("white_vinegar");
    public static final RegistrySupplier<Item> MALTOSE = bottle("maltose");
    public static final RegistrySupplier<Item> RAW_ROAST_GOOSE = plain("raw_roast_goose");
    public static final RegistrySupplier<Item> RAW_ROAST_CHICKEN = plain("raw_roast_chicken");
    public static final RegistrySupplier<Item> RAW_CRISPY_ROAST_PORK = plain("raw_crispy_roast_pork");
    public static final RegistrySupplier<Item> RAW_CHAR_SIU = plain("raw_char_siu");
    public static final RegistrySupplier<Item> CRISPY_RICE = add("crispy_rice",()->new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(.6F).build())));
    public static final RegistrySupplier<Item> BURNT_MESS = add("burnt_mess", () -> new BurntMessItem(new Item.Properties()));
    public static final RegistrySupplier<Item> TATTERED_COOKBOOK = add("tattered_cookbook", () -> new dev.cfood.cantonesedelight.item.CantoneseCookbookItem(new Item.Properties().stacksTo(1), true));
    public static final RegistrySupplier<Item> COOKBOOK_TORN_PAGE = add("cookbook_torn_page", () -> new dev.cfood.cantonesedelight.item.CookbookPageItem(new Item.Properties()));
    public static final RegistrySupplier<Item> CANTONESE_COOKBOOK = add("cantonese_cookbook", () -> new dev.cfood.cantonesedelight.item.CantoneseCookbookItem(new Item.Properties().stacksTo(1)));
    public static final RegistrySupplier<Item> WOK_SPATULA = add("wok_spatula", () -> new dev.cfood.cantonesedelight.item.WokSpatulaItem(
        new Item.Properties().durability(256).attributes(dev.cfood.cantonesedelight.item.WokSpatulaItem.createAttributes())));

    private static FoodProperties nutrition(int amount) { return new FoodProperties.Builder().nutrition(amount).saturationModifier(0.2F).build(); }
    /** Bowl food: stack of 16 and the empty bowl is returned, matching Farmers' Delight meals. */
    private static Item.Properties bowlFood(FoodProperties.Builder food){return new Item.Properties().stacksTo(16).food(food.usingConvertsTo(Items.BOWL).build());}
    private static RegistrySupplier<Item> riceDish(String id,int amount,float saturation,int nourishmentTicks,net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,int effectTicks){
        return add(id,()->{
            var food=new FoodProperties.Builder().nutrition(amount).saturationModifier(saturation);
            if(effect!=null)food.effect(new net.minecraft.world.effect.MobEffectInstance(effect,effectTicks,0),1F);
            return new dev.cfood.cantonesedelight.item.DelightFoodItem(bowlFood(food),dev.cfood.cantonesedelight.item.DelightFoodItem.NOURISHMENT,nourishmentTicks);
        });
    }
    private static RegistrySupplier<Item> portion(String id,int amount,int nourishmentTicks,net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,int effectTicks){
        return nourishingFood(id,amount,.8F,nourishmentTicks,effect,effectTicks);
    }
    private static RegistrySupplier<Item> nourishingFood(String id,int amount,float saturation,int nourishmentTicks,net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,int effectTicks){
        return delightFood(id,amount,saturation,dev.cfood.cantonesedelight.item.DelightFoodItem.NOURISHMENT,nourishmentTicks,effect,effectTicks);
    }
    private static RegistrySupplier<Item> comfortFood(String id,int amount,float saturation,int comfortTicks,net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,int effectTicks){
        return delightFood(id,amount,saturation,dev.cfood.cantonesedelight.item.DelightFoodItem.COMFORT,comfortTicks,effect,effectTicks);
    }
    private static RegistrySupplier<Item> delightFood(String id,int amount,float saturation,net.minecraft.resources.ResourceKey<net.minecraft.world.effect.MobEffect> fdEffect,int fdTicks,net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,int effectTicks){
        return add(id,()->{
            var food=new FoodProperties.Builder().nutrition(amount).saturationModifier(saturation);
            if(effect!=null)food.effect(new net.minecraft.world.effect.MobEffectInstance(effect,effectTicks,0),1F);
            return new dev.cfood.cantonesedelight.item.DelightFoodItem(new Item.Properties().food(food.build()),fdEffect,fdTicks);
        });
    }
    private static Item.Properties bottleProperties() { return new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE); }
    private static RegistrySupplier<Item> plain(String id) { return add(id, () -> new Item(new Item.Properties())); }
    private static RegistrySupplier<Item> food(String id, int amount) { return add(id, () -> new Item(new Item.Properties().food(nutrition(amount)))); }
    private static RegistrySupplier<Item> crop(String id, int amount) { return add(id, () -> new dev.cfood.cantonesedelight.item.CropFoodItem(ModBlocks.crop(id).get(), new Item.Properties().food(nutrition(amount)))); }
    private static RegistrySupplier<Item> bottle(String id) { return add(id, () -> new Item(bottleProperties())); }
    private static RegistrySupplier<Item> add(String id, java.util.function.Supplier<Item> factory) {
        RegistrySupplier<Item> result = ITEMS.register(id, factory);
        ENTRIES.put(id, result);
        return result;
    }

    public static Set<String> ids() { return java.util.Collections.unmodifiableSet(ENTRIES.keySet()); }

    private ModItems() {}

    public static void register(java.util.function.Supplier<Item> eggFactory) {
        add("goose_spawn_egg", eggFactory);
        ITEMS.register();
        // v1.2: every item lives only in the Cantonese Delight tab; vanilla tabs stay untouched.
    }
}
