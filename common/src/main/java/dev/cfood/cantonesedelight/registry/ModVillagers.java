package dev.cfood.cantonesedelight.registry;

import com.google.common.collect.ImmutableSet;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.registry.registries.*;
import dev.cfood.cantonesedelight.mixin.PoiTypesInvoker;
import dev.cfood.cantonesedelight.world.GrocerTrades;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.*;
import net.minecraft.world.entity.npc.VillagerProfession;
import java.util.Set;

/** Shared registry and Vanilla POI state binding; no custom villager AI. */
public final class ModVillagers {
    public static final ResourceKey<PoiType> SHELF_KEY=ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE,ResourceLocation.parse("cantonesedelight:grocery_shelf"));
    private static final DeferredRegister<PoiType> POIS=DeferredRegister.create("cantonesedelight",Registries.POINT_OF_INTEREST_TYPE);
    private static final DeferredRegister<VillagerProfession> PROFESSIONS=DeferredRegister.create("cantonesedelight",Registries.VILLAGER_PROFESSION);
    public static final RegistrySupplier<PoiType> GROCERY_SHELF=POIS.register("grocery_shelf",()->new PoiType(Set.copyOf(ModBlocks.GROCERY_SHELF.get().getStateDefinition().getPossibleStates()),1,1));
    public static final RegistrySupplier<VillagerProfession> GROCER=PROFESSIONS.register("grocer",()->new VillagerProfession("cantonesedelight:grocer",h->h.is(SHELF_KEY),h->h.is(SHELF_KEY),ImmutableSet.of(),ImmutableSet.of(),SoundEvents.VILLAGER_WORK_LIBRARIAN));
    public static void register(){
        POIS.register();PROFESSIONS.register();
        LifecycleEvent.SETUP.register(()->{
            var holder=BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolderOrThrow(SHELF_KEY);
            // Some Loader hooks already populate this Vanilla index. Never overwrite another POI.
            for(var state:GROCERY_SHELF.get().matchingStates()){
                var existing=PoiTypes.forState(state);
                if(existing.isPresent()){
                    if(!existing.get().is(SHELF_KEY))throw new IllegalStateException("Grocery Shelf already belongs to another POI");
                }else PoiTypesInvoker.cantonesedelight$registerBlockStates(holder,Set.of(state));
            }
            GrocerTrades.register();
        });
    }
    private ModVillagers(){}
}
