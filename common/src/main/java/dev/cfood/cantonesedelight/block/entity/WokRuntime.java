package dev.cfood.cantonesedelight.block.entity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import java.util.*;
import java.util.function.*;

/** Wok-only server configuration; production matching reads the live RecipeManager. */
public final class WokRuntime {
    public record Outcome(ResourceLocation recipe, ItemStack result) {
        public Outcome { Objects.requireNonNull(recipe); if(result.isEmpty()) throw new IllegalArgumentException("Empty Wok result"); result=result.copy(); }
        @Override public ItemStack result(){return result.copy();}
    }
    public record Setup(WokParameters parameters, Predicate<List<ItemStack>> stageOne,
                        BiFunction<List<ItemStack>,List<ItemStack>,Optional<Outcome>> stageTwo) {
        public Setup { Objects.requireNonNull(parameters); Objects.requireNonNull(stageOne); Objects.requireNonNull(stageTwo); }
    }
    private static final Map<MinecraftServer,Setup> SERVERS=new WeakHashMap<>();
    public static void configure(MinecraftServer server, Setup setup){
        if(!server.isSameThread())throw new IllegalStateException("Wok configuration is server-thread owned");
        SERVERS.put(server,Objects.requireNonNull(setup));
    }
    static Setup override(MinecraftServer server){return SERVERS.get(server);}
    public static Optional<Setup> setup(MinecraftServer server){var override=SERVERS.get(server);return Optional.of(override!=null?override:production(server));}
    private static Setup production(MinecraftServer server){
        return new Setup(WokParameters.RELEASE,
            items->server.getRecipeManager().getAllRecipesFor(dev.cfood.cantonesedelight.registry.ModRecipes.WOK_COOKING.get()).stream().anyMatch(h->h.value().matchesFirst(items)),
            (one,two)->{
                var input=new dev.cfood.cantonesedelight.recipe.WokRecipe.Input(one,two);
                var matches=server.getRecipeManager().getAllRecipesFor(dev.cfood.cantonesedelight.registry.ModRecipes.WOK_COOKING.get()).stream().filter(h->h.value().matches(input,server.overworld())).limit(2).toList();
                return matches.size()==1?Optional.of(new Outcome(matches.getFirst().id(),matches.getFirst().value().result())):Optional.empty();
            });
    }
    private WokRuntime(){}
}
