package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.registries.*;
import dev.cfood.cantonesedelight.block.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.util.*;

public final class ModBlocks {
    private static final DeferredRegister<Block> BLOCKS=DeferredRegister.create("cantonesedelight",Registries.BLOCK);
    public static final RegistrySupplier<Block> GROCERY_SHELF=BLOCKS.register("grocery_shelf",()->new GroceryShelfBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.5F).noOcclusion()));
    public static final RegistrySupplier<Block> WOK=BLOCKS.register("wok",()->new WokBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).strength(2.5F).noOcclusion()));
    public static final RegistrySupplier<Block> CLAY_POT=BLOCKS.register("clay_pot",()->new ClayPotBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TERRACOTTA).strength(2.5F).noOcclusion()));
    public static final RegistrySupplier<Block> STEAMER=BLOCKS.register("steamer",()->new SteamerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BAMBOO_PLANKS).strength(2.5F).noOcclusion()));
    public static final RegistrySupplier<Block> ROASTING_OVEN=BLOCKS.register("roasting_oven",()->new RoastingOvenBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SMOKER).strength(3.5F).noOcclusion().lightLevel(s->s.getValue(RoastingOvenBlock.LIT)&&s.getValue(RoastingOvenBlock.HALF)==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER?13:0)));
    public static final RegistrySupplier<Block> CROCK=BLOCKS.register("fermentation_crock",()->new FermentationCrockBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TERRACOTTA).strength(2.5F).noOcclusion()));
    public static final RegistrySupplier<Block> OIL_PRESS=BLOCKS.register("manual_oil_press",()->new ManualOilPressBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.5F).noOcclusion()));
    public static final RegistrySupplier<Block> HANGING_SAUSAGE=BLOCKS.register("hanging_cantonese_sausage",()->new HangingCantoneseSausageBlock(BlockBehaviour.Properties.of().strength(.2F).sound(SoundType.WOOL).noCollission().noOcclusion()));
    private static final Map<String,RegistrySupplier<Block>> CROPS=new LinkedHashMap<>(),WILD=new LinkedHashMap<>();
    static {
        for(CropKind kind:CropKind.values()){
            CROPS.put(kind.id,BLOCKS.register(kind.id+"_crop",()->new DelightCropBlock(kind,BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT))));
            WILD.put(kind.wildId,BLOCKS.register(kind.wildId,()->new WildCropBlock(kind,BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS))));
        }
    }
    public static RegistrySupplier<Block> crop(String id){return CROPS.get(id);}
    public static RegistrySupplier<Block> wild(String id){return WILD.get(id);}
    public static List<Block> all(){var result=new ArrayList<Block>();CROPS.values().forEach(s->result.add(s.get()));WILD.values().forEach(s->result.add(s.get()));return result;}
    public static void register(){BLOCKS.register();}
}
