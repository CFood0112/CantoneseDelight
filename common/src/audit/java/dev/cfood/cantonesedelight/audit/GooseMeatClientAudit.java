package dev.cfood.cantonesedelight.audit;

import com.google.gson.JsonParser;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.List;

/** Title-screen resource checks limited to the whole goose and two new meat items. */
public final class GooseMeatClientAudit {
    private static int titleTicks;
    public static void tick(Minecraft mc,String platform){try{
        if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
        if(!(mc.screen instanceof TitleScreen)||mc.getOverlay()!=null||++titleTicks<40)return;
        for(String id:List.of("raw_goose","raw_goose_meat","cooked_goose_meat")){
            var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("cantonesedelight:"+id)));var model=mc.getItemRenderer().getModel(stack,null,null,0);
            if(model==mc.getModelManager().getMissingModel()||model.getParticleIcon().contents().name().getPath().equals("missingno"))throw new IllegalStateException("missing item model: "+id);
        }
        for(String language:List.of("en_us","zh_cn","zh_hk")){
            var resource=mc.getResourceManager().getResource(ResourceLocation.parse("cantonesedelight:lang/"+language+".json")).orElseThrow();
            try(var reader=resource.openAsReader()){
                var json=JsonParser.parseReader(reader).getAsJsonObject();for(String id:List.of("raw_goose","raw_goose_meat","cooked_goose_meat"))if(!json.has("item.cantonesedelight."+id))throw new IllegalStateException("missing translation: "+language+" / "+id);
                if(language.equals("zh_cn")&&(!json.get("item.cantonesedelight.raw_goose").getAsString().equals("整只生鹅")||!json.get("item.cantonesedelight.raw_goose_meat").getAsString().equals("生鹅肉")||!json.get("item.cantonesedelight.cooked_goose_meat").getAsString().equals("熟鹅肉")))throw new IllegalStateException("whole and divided goose names ambiguous");
            }
        }
        if(ModItems.ids().size()!=76)throw new IllegalStateException("unexpected item registry size");
        CantoneseDelight.LOGGER.info("GOOSE MEAT CLIENT RESOURCES SUCCESS platform={} checkedItems=3 languages=3",platform);mc.stop();titleTicks=-100000;
    }catch(Throwable failure){CantoneseDelight.LOGGER.error("GOOSE MEAT CLIENT RESOURCE FAILED platform="+platform,failure);System.exit(1);}}
}
