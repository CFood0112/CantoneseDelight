package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.cfood.cantonesedelight.CantoneseDelight;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import java.util.LinkedHashSet;
import java.util.List;
import dev.cfood.cantonesedelight.item.SiuMeiPair;
import dev.cfood.cantonesedelight.item.SiuMeiRiceItem;

/** Dedicated Cantonese Delight Creative Tab with curated gallery ordering across all 76 items. */
public final class ModCreativeTabs {
    private static final List<String> ORDERED_IDS = List.of(
        // 1. Cookbook, Cookware & Workstations
        "tattered_cookbook", "cookbook_torn_page", "cantonese_cookbook", "wok", "wok_spatula", "clay_pot", "steamer",
        "roasting_oven", "fermentation_crock", "manual_oil_press", "grocery_shelf",
        // 2. Wok Dishes (9)
        "beef_chow_fun", "shrimp_scrambled_eggs", "pineapple_sweet_and_sour_pork", "soy_sauce_shrimp",
        "soy_sauce_fried_noodles", "ginger_scallion_beef", "shrimp_paste_water_spinach", "fermented_bean_curd_water_spinach", "stir_fried_chinese_kale",
        // 3. Clay Pot Dishes (6) + Crispy Rice
        "cantonese_sausage_claypot_rice", "sizzling_chicken_claypot", "hakka_stuffed_tofu_claypot",
        "fermented_bean_curd_chicken", "shrimp_congee", "garlic_vermicelli_shrimp_claypot", "crispy_rice",
        // 4. Steamer Dishes (4)
        "steamed_sea_bass", "stuffed_bell_pepper", "steamed_garlic_vermicelli_shrimp", "steamed_egg_custard",
        // 5. Siu Mei Portions (4) & Burnt Mess
        "roast_goose_portion", "roast_chicken_portion", "crispy_roast_pork_portion", "char_siu_portion", "burnt_mess",
        // 5b. Siu Mei Rice Bowls (v1.2)
        "roast_goose_rice", "crispy_roast_pork_rice", "roast_chicken_rice", "sorrowful_soul_rice", "siu_mei_double_rice",
        // 6. Whole Roasts, Raw Blanks & Cantonese Sausage
        "roast_goose", "roast_chicken", "crispy_roast_pork", "char_siu",
        "raw_roast_goose", "raw_roast_chicken", "raw_crispy_roast_pork", "raw_char_siu",
        "cantonese_sausage", "raw_cantonese_sausage",
        // 7. Bottled Seasonings, Condiments & Processed Ingredients
        "cooking_oil", "soy_sauce", "oyster_sauce", "white_vinegar", "maltose", "seawater_bottle", "soy_milk",
        "salt", "five_spice_powder", "shrimp_paste", "fermented_bean_curd", "soy_sauce_mash",
        "tofu", "starch", "rice_noodles", "vermicelli", "soybean_meal", "minced_pork",
        // 8. Crops, Produce, Seafood, Goose & Spawn Egg
        "soybean", "bean_sprouts", "scallion", "ginger", "garlic", "water_spinach", "chinese_kale", "chinese_kale_seeds", "bell_pepper", "pineapple",
        "shrimp", "peeled_shrimp", "sea_bass", "raw_goose", "raw_goose_meat", "cooked_goose_meat", "goose_egg", "goose_spawn_egg"
    );

    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(CantoneseDelight.MOD_ID, Registries.CREATIVE_MODE_TAB);
    public static final RegistrySupplier<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeTabRegistry.create(builder -> builder
        .title(Component.translatable("itemGroup.cantonesedelight"))
        .icon(() -> new ItemStack(ModItems.CANTONESE_COOKBOOK.get()))
        .displayItems((parameters, output) -> {
            var all = new LinkedHashSet<String>();
            for (String id : ORDERED_IDS) {
                if (ModItems.ids().contains(id)) all.add(id);
            }
            all.addAll(ModItems.ids());
            for (String id : all) {
                if (id.equals("siu_mei_double_rice")) {
                    var portions = SiuMeiRiceItem.PORTIONS.stream().sorted().toList();
                    for (int i = 0; i < portions.size(); i++)
                        for (int k = i + 1; k < portions.size(); k++)
                            output.accept(SiuMeiRiceItem.of(SiuMeiPair.of(portions.get(i), portions.get(k))));
                    continue;
                }
                output.accept(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(CantoneseDelight.MOD_ID, id)));
            }
        })));

    private ModCreativeTabs() {}
    public static void register() { TABS.register(); }
}
