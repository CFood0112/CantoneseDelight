package dev.cfood.cantonesedelight.compat.jei;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.recipe.*;
import dev.cfood.cantonesedelight.registry.ModItems;
import dev.cfood.cantonesedelight.registry.ModRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import java.util.Arrays;
import java.util.List;

/** Optional JEI integration for all six custom Cantonese Delight machines; never loaded when JEI is absent. */
@JeiPlugin
public final class CantoneseJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(CantoneseDelight.MOD_ID, "jei_plugin");
    private static final RecipeType<WokRecipe> WOK = RecipeType.create(CantoneseDelight.MOD_ID, "wok_cooking", WokRecipe.class);
    private static final RecipeType<ClayPotRecipe> CLAY_POT = RecipeType.create(CantoneseDelight.MOD_ID, "clay_pot_cooking", ClayPotRecipe.class);
    private static final RecipeType<SteamingRecipe> STEAMING = RecipeType.create(CantoneseDelight.MOD_ID, "steaming", SteamingRecipe.class);
    private static final RecipeType<RoastingRecipe> ROASTING = RecipeType.create(CantoneseDelight.MOD_ID, "roasting", RoastingRecipe.class);
    private static final RecipeType<FermentingRecipe> FERMENTING = RecipeType.create(CantoneseDelight.MOD_ID, "fermenting", FermentingRecipe.class);
    private static final RecipeType<OilPressingRecipe> OIL_PRESSING = RecipeType.create(CantoneseDelight.MOD_ID, "oil_pressing", OilPressingRecipe.class);

    @Override public ResourceLocation getPluginUid() { return UID; }

    @Override
    public void registerCategories(IRecipeCategoryRegistration reg) {
        IGuiHelper gui = reg.getJeiHelpers().getGuiHelper();
        reg.addRecipeCategories(
            new WokCategory(gui),
            new ClayPotCategory(gui),
            new SteamingCategory(gui),
            new RoastingCategory(gui),
            new FermentingCategory(gui),
            new OilPressingCategory(gui)
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration reg) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var rm = level.getRecipeManager();
        reg.addRecipes(WOK, rm.getAllRecipesFor(ModRecipes.WOK_COOKING.get()).stream().map(RecipeHolder::value).toList());
        reg.addRecipes(CLAY_POT, rm.getAllRecipesFor(ModRecipes.CLAY_POT_COOKING.get()).stream().map(RecipeHolder::value).toList());
        reg.addRecipes(STEAMING, rm.getAllRecipesFor(ModRecipes.STEAMING.get()).stream().map(RecipeHolder::value).toList());
        reg.addRecipes(ROASTING, rm.getAllRecipesFor(ModRecipes.ROASTING.get()).stream().map(RecipeHolder::value).toList());
        reg.addRecipes(FERMENTING, rm.getAllRecipesFor(ModRecipes.FERMENTING.get()).stream().map(RecipeHolder::value).toList());
        reg.addRecipes(OIL_PRESSING, rm.getAllRecipesFor(ModRecipes.OIL_PRESSING.get()).stream().map(RecipeHolder::value).toList());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration reg) {
        reg.addRecipeCatalyst(new ItemStack(ModItems.WOK.get()), WOK);
        reg.addRecipeCatalyst(new ItemStack(ModItems.WOK_SPATULA.get()), WOK);
        reg.addRecipeCatalyst(new ItemStack(ModItems.CLAY_POT.get()), CLAY_POT);
        reg.addRecipeCatalyst(new ItemStack(ModItems.STEAMER.get()), STEAMING);
        reg.addRecipeCatalyst(new ItemStack(ModItems.ROASTING_OVEN.get()), ROASTING);
        reg.addRecipeCatalyst(new ItemStack(ModItems.FERMENTATION_CROCK.get()), FERMENTING);
        reg.addRecipeCatalyst(new ItemStack(ModItems.MANUAL_OIL_PRESS.get()), OIL_PRESSING);
    }

    private static ItemStack waterBottle(int count) {
        return PotionContents.createItemStack(Items.POTION, Potions.WATER).copyWithCount(count);
    }

    private static List<ItemStack> counted(Ingredient ingredient, int count) {
        return Arrays.stream(ingredient.getItems()).map(s -> s.copyWithCount(count)).toList();
    }

    private static void drawSlot(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF8B8B8B);
        g.fill(x, y, x + 16, y + 16, 0xFFC6C6C6);
    }

    private static void drawArrow(GuiGraphics g, int x, int y) {
        g.fill(x, y + 5, x + 14, y + 9, 0xFF6B533B);
        g.fill(x + 12, y + 2, x + 15, y + 12, 0xFF6B533B);
        g.fill(x + 15, y + 4, x + 17, y + 10, 0xFF6B533B);
        g.fill(x + 17, y + 6, x + 19, y + 8, 0xFF6B533B);
    }

    private abstract static class BaseCategory<T> implements IRecipeCategory<T> {
        private final RecipeType<T> type;
        private final Component title;
        private final IDrawable icon;
        private final int width, height;

        protected BaseCategory(IGuiHelper gui, RecipeType<T> type, String key, ItemStack iconStack, int width, int height) {
            this.type = type;
            this.title = Component.translatable("jei.cantonesedelight." + key);
            this.icon = gui.createDrawableIngredient(VanillaTypes.ITEM_STACK, iconStack);
            this.width = width;
            this.height = height;
        }

        @Override public RecipeType<T> getRecipeType() { return type; }
        @Override public Component getTitle() { return title; }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return width; }
        @Override public int getHeight() { return height; }
    }

    private static final class WokCategory extends BaseCategory<WokRecipe> {
        WokCategory(IGuiHelper gui) { super(gui, WOK, "wok_cooking", new ItemStack(ModItems.WOK.get()), 164, 62); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder b, WokRecipe r, IFocusGroup f) {
            for (int i = 0; i < r.stageOne().size(); i++)
                b.addSlot(RecipeIngredientRole.INPUT, 4 + i * 19, 13).addIngredients(r.stageOne().get(i));
            for (int i = 0; i < r.stageTwo().size(); i++)
                b.addSlot(RecipeIngredientRole.INPUT, 4 + i * 19, 43).addIngredients(r.stageTwo().get(i));
            b.addSlot(RecipeIngredientRole.OUTPUT, 142, 23).addItemStack(r.result().copy());
        }

        @Override
        public void draw(WokRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            var font = Minecraft.getInstance().font;
            g.drawString(font, Component.translatable("jei.cantonesedelight.stage_one"), 4, 2, 0x4A321F, false);
            g.drawString(font, Component.translatable("jei.cantonesedelight.stage_two"), 4, 32, 0x4A321F, false);
            for (int i = 0; i < r.stageOne().size(); i++) drawSlot(g, 4 + i * 19, 13);
            for (int i = 0; i < r.stageTwo().size(); i++) drawSlot(g, 4 + i * 19, 43);
            drawArrow(g, 120, 24);
            drawSlot(g, 142, 23);
        }
    }

    private static final class ClayPotCategory extends BaseCategory<ClayPotRecipe> {
        ClayPotCategory(IGuiHelper gui) { super(gui, CLAY_POT, "clay_pot_cooking", new ItemStack(ModItems.CLAY_POT.get()), 156, 56); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder b, ClayPotRecipe r, IFocusGroup f) {
            for (int i = 0; i < r.ingredients().size(); i++) {
                int col = i % 4, row = i / 4;
                b.addSlot(RecipeIngredientRole.INPUT, 4 + col * 19, 6 + row * 19).addIngredients(r.ingredients().get(i));
            }
            if (r.water() > 0) b.addSlot(RecipeIngredientRole.INPUT, 84, 15).addItemStack(waterBottle(r.water()));
            b.addSlot(RecipeIngredientRole.OUTPUT, 132, r.crispyRice() ? 6 : 15).addItemStack(r.result().copyWithCount(r.result().getCount() * r.servings()));
            if (r.crispyRice()) b.addSlot(RecipeIngredientRole.OUTPUT, 132, 27).addItemStack(new ItemStack(ModItems.CRISPY_RICE.get()));
        }

        @Override
        public void draw(ClayPotRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            for (int i = 0; i < r.ingredients().size(); i++) drawSlot(g, 4 + (i % 4) * 19, 6 + (i / 4) * 19);
            if (r.water() > 0) drawSlot(g, 84, 15);
            drawArrow(g, 106, 16);
            drawSlot(g, 132, r.crispyRice() ? 6 : 15);
            if (r.crispyRice()) drawSlot(g, 132, 27);
            var font = Minecraft.getInstance().font;
            g.drawString(font, Component.translatable("jei.cantonesedelight.seconds", r.cookingTime() / 20), 104, 44, 0x555555, false);
        }
    }

    private static final class SteamingCategory extends BaseCategory<SteamingRecipe> {
        SteamingCategory(IGuiHelper gui) { super(gui, STEAMING, "steaming", new ItemStack(ModItems.STEAMER.get()), 136, 52); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder b, SteamingRecipe r, IFocusGroup f) {
            for (int i = 0; i < r.ingredients().size(); i++) {
                var in = r.ingredients().get(i);
                var slot = b.addSlot(RecipeIngredientRole.INPUT, 4 + (i % 3) * 19, 6 + (i / 3) * 19);
                if (in.waterBottle()) slot.addItemStack(waterBottle(1));
                else slot.addIngredients(in.ingredient());
            }
            b.addSlot(RecipeIngredientRole.OUTPUT, 110, 15).addItemStack(r.result().copy());
        }

        @Override
        public void draw(SteamingRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            for (int i = 0; i < r.ingredients().size(); i++) drawSlot(g, 4 + (i % 3) * 19, 6 + (i / 3) * 19);
            drawArrow(g, 74, 16);
            drawSlot(g, 110, 15);
            g.drawString(Minecraft.getInstance().font, Component.translatable("jei.cantonesedelight.seconds", r.cookingTime() / 20), 74, 38, 0x555555, false);
        }
    }

    private static final class RoastingCategory extends BaseCategory<RoastingRecipe> {
        RoastingCategory(IGuiHelper gui) { super(gui, ROASTING, "roasting", new ItemStack(ModItems.ROASTING_OVEN.get()), 116, 40); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder b, RoastingRecipe r, IFocusGroup f) {
            b.addSlot(RecipeIngredientRole.INPUT, 12, 10).addIngredients(r.ingredient());
            b.addSlot(RecipeIngredientRole.OUTPUT, 86, 10).addItemStack(r.result().copy());
        }

        @Override
        public void draw(RoastingRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            drawSlot(g, 12, 10);
            drawArrow(g, 48, 11);
            drawSlot(g, 86, 10);
            g.drawString(Minecraft.getInstance().font, Component.translatable("jei.cantonesedelight.seconds", r.cookingTime() / 20), 48, 29, 0x555555, false);
        }
    }

    private static final class FermentingCategory extends BaseCategory<FermentingRecipe> {
        FermentingCategory(IGuiHelper gui) { super(gui, FERMENTING, "fermenting", new ItemStack(ModItems.FERMENTATION_CROCK.get()), 146, 44); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder b, FermentingRecipe r, IFocusGroup f) {
            int col = 0;
            for (var in : r.ingredients()) b.addSlot(RecipeIngredientRole.INPUT, 6 + col++ * 19, 10).addIngredients(in);
            if (r.water() > 0) b.addSlot(RecipeIngredientRole.INPUT, 6 + col * 19, 10).addItemStack(waterBottle(r.water()));
            b.addSlot(RecipeIngredientRole.OUTPUT, 120, 10).addItemStack(r.result().copy());
        }

        @Override
        public void draw(FermentingRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            int count = r.ingredients().size() + (r.water() > 0 ? 1 : 0);
            for (int i = 0; i < count; i++) drawSlot(g, 6 + i * 19, 10);
            drawArrow(g, 84, 11);
            drawSlot(g, 120, 10);
            int days = Math.max(1, r.time() / 24000);
            g.drawString(Minecraft.getInstance().font, Component.translatable("jei.cantonesedelight.days", days), 84, 32, 0x555555, false);
        }
    }

    private static final class OilPressingCategory extends BaseCategory<OilPressingRecipe> {
        OilPressingCategory(IGuiHelper gui) { super(gui, OIL_PRESSING, "oil_pressing", new ItemStack(ModItems.MANUAL_OIL_PRESS.get()), 146, 48); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder b, OilPressingRecipe r, IFocusGroup f) {
            b.addSlot(RecipeIngredientRole.INPUT, 6, 14).addItemStacks(counted(r.ingredient(), r.ingredientCount()));
            b.addSlot(RecipeIngredientRole.INPUT, 26, 14).addItemStack(new ItemStack(Items.GLASS_BOTTLE));
            b.addSlot(RecipeIngredientRole.OUTPUT, 92, 14).addItemStack(r.oil().copy());
            if (!r.byproduct().isEmpty()) b.addSlot(RecipeIngredientRole.OUTPUT, 114, 14).addItemStack(r.byproduct().copy());
        }

        @Override
        public void draw(OilPressingRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            drawSlot(g, 6, 14);
            drawSlot(g, 26, 14);
            drawArrow(g, 58, 15);
            drawSlot(g, 92, 14);
            if (!r.byproduct().isEmpty()) drawSlot(g, 114, 14);
            g.drawString(Minecraft.getInstance().font, Component.translatable("jei.cantonesedelight.seconds", r.time() / 20), 58, 35, 0x555555, false);
        }
    }
}
