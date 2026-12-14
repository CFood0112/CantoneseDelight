package dev.cfood.cantonesedelight.world;

import dev.cfood.cantonesedelight.registry.ModBlocks;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.*;
import java.util.ArrayList;

/** Uses the vanilla rule processor, appended only to vanilla village farm templates. */
public final class VillageFarmCrops {
    private static final class Rules {
        static final RuleProcessor INSTANCE=create();
        static RuleProcessor create(){
            var rules=new ArrayList<ProcessorRule>();
            for(var vanilla:new Block[]{Blocks.WHEAT,Blocks.CARROTS,Blocks.POTATOES,Blocks.BEETROOTS})
                for(String crop:new String[]{"soybean","scallion","garlic","chinese_kale"})
                    rules.add(new ProcessorRule(new RandomBlockMatchTest(vanilla,0.02F),AlwaysTrueTest.INSTANCE,
                        ((CropBlock)ModBlocks.crop(crop).get()).getStateForAge(1)));
            return new RuleProcessor(rules);
        }
    }
    public static StructureProcessor processor(){return Rules.INSTANCE;}
}
