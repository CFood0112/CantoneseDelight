package dev.cfood.cantonesedelight.audit;

import com.google.gson.*;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.registry.*;
import dev.cfood.cantonesedelight.item.DelightFoodItem;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import java.util.*;
import java.nio.file.*;

/** Release inventory and data-only probes; no content registrations or old gameplay suite. */
public final class Gate140Audit {
    static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    static final String NS="cantonesedelight";
    static void check(boolean ok,String message){if(!ok)throw new IllegalStateException("Gate140: "+message);}
    static List<String> ids(Registry<?> registry){return registry.keySet().stream().filter(id->id.getNamespace().equals(NS)).map(Object::toString).sorted().toList();}
    static void refs(JsonElement e,Set<String> items,Set<String> tags){
        if(e.isJsonArray()){for(var x:e.getAsJsonArray())refs(x,items,tags);}
        if(!e.isJsonObject())return;
        for(var p:e.getAsJsonObject().entrySet()){
            if(p.getValue().isJsonPrimitive()&&p.getValue().getAsJsonPrimitive().isString()){
                String value=p.getValue().getAsString();
                if(p.getKey().equals("item")||p.getKey().equals("id")){check(BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(value)),"missing item "+value);items.add(value);}
                if(p.getKey().equals("tag")){var key=TagKey.create(Registries.ITEM,ResourceLocation.parse(value));check(BuiltInRegistries.ITEM.getTag(key).map(h->h.size()>0).orElse(false),"empty/missing item tag "+value);tags.add(value);}
            }else refs(p.getValue(),items,tags);
        }
    }
    static void verify(MinecraftServer s,String platform)throws Exception{
        var report=new LinkedHashMap<String,Object>();report.put("platform",platform);
        var registries=new LinkedHashMap<String,List<String>>();
        registries.put("Item",ids(BuiltInRegistries.ITEM));registries.put("Block",ids(BuiltInRegistries.BLOCK));registries.put("BlockEntity",ids(BuiltInRegistries.BLOCK_ENTITY_TYPE));registries.put("Entity",ids(BuiltInRegistries.ENTITY_TYPE));registries.put("RecipeType",ids(BuiltInRegistries.RECIPE_TYPE));registries.put("Serializer",ids(BuiltInRegistries.RECIPE_SERIALIZER));registries.put("Menu",ids(BuiltInRegistries.MENU));registries.put("Profession",ids(BuiltInRegistries.VILLAGER_PROFESSION));registries.put("POI",ids(BuiltInRegistries.POINT_OF_INTEREST_TYPE));report.put("registries",registries);
        int[] counts={76,20,7,1,6,6,3,1,1};int n=0;for(var row:registries.entrySet())check(row.getValue().size()==counts[n++],"registry count "+row.getKey());
        report.put("functionalBlockItems",ModItems.ids().stream().filter(id->BuiltInRegistries.ITEM.get(ResourceLocation.parse(NS+":"+id)).getClass()==BlockItem.class).sorted().toList());
        report.put("allBlockItemSubclasses",ModItems.ids().stream().filter(id->BuiltInRegistries.ITEM.get(ResourceLocation.parse(NS+":"+id)) instanceof BlockItem).sorted().toList());
        var resources=s.getResourceManager().listResources("recipe",id->id.getNamespace().equals(NS)&&id.getPath().endsWith(".json"));
        check(resources.size()==58,"resource recipes=58");var recipes=new TreeMap<String,Object>();var signatures=new HashSet<String>();
        for(var entry:resources.entrySet()){
            String path=entry.getKey().getPath();var id=ResourceLocation.parse(NS+":"+path.substring(7,path.length()-5));var loaded=s.getRecipeManager().byKey(id).orElseThrow();JsonObject raw;
            try(var reader=entry.getValue().openAsReader()){raw=JsonParser.parseReader(reader).getAsJsonObject();}
            check(BuiltInRegistries.RECIPE_SERIALIZER.containsKey(ResourceLocation.parse(raw.get("type").getAsString())),"serializer "+id);
            check(BuiltInRegistries.RECIPE_TYPE.getKey(loaded.value().getType())!=null,"type "+id);
            var items=new TreeSet<String>();var tags=new TreeSet<String>();refs(raw,items,tags);
            check(!loaded.value().getResultItem(s.registryAccess()).isEmpty(),"empty result "+id);
            check(signatures.add(raw.toString()),"exact duplicate recipe "+id);
            recipes.put(id.toString(),Map.of("type",raw.get("type").getAsString(),"items",items,"tags",tags,"data",raw));
        }
        report.put("recipes",recipes);
        check(s.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals(NS)).count()==58,"all58 loaded");
        var translations=new TreeMap<String,JsonObject>();
        for(String lang:List.of("en_us","zh_cn","zh_hk"))try(var in=Gate140Audit.class.getResourceAsStream("/assets/"+NS+"/lang/"+lang+".json")){translations.put(lang,JsonParser.parseReader(new java.io.InputStreamReader(Objects.requireNonNull(in),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject());}
        var missing=new TreeSet<String>();
        var rawFish=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,ResourceLocation.parse("c:foods/raw_fish"));
        check(new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(NS+":sea_bass"))).is(rawFish),"sea bass resolves in c:foods/raw_fish");
        for(var lang:translations.entrySet()){
            check(!lang.getValue().get("cookbook.cantonesedelight.close").getAsString().isBlank(),"close narration "+lang.getKey());
            for(String id:registries.get("Item")){String key=BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)).getDescriptionId();if(!lang.getValue().has(key))missing.add(lang.getKey()+":"+key);}
            for(String id:registries.get("Block")){String key=BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).getDescriptionId();if(!lang.getValue().has(key))missing.add(lang.getKey()+":"+key);}
        }
        report.put("missingRegistryTranslations",missing);
        var foods=new TreeMap<String,Object>();
        for(String id:ModItems.ids()){
            var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse(NS+":"+id));var food=item.getDefaultInstance().get(DataComponents.FOOD);if(food==null)continue;
            var record=new LinkedHashMap<String,Object>();record.put("nutrition",food.nutrition());record.put("saturation",food.saturation());record.put("alwaysEat",food.canAlwaysEat());
            record.put("effects",food.effects().stream().map(e->Map.of("id",BuiltInRegistries.MOB_EFFECT.getKey(e.effect().getEffect().value()).toString(),"amplifier",e.effect().getAmplifier(),"ticks",e.effect().getDuration(),"probability",e.probability())).toList());
            if(item instanceof DelightFoodItem delight){record.put("fdEffect",delight.delightEffect().location().toString());record.put("fdTicks",delight.delightEffectTicks());}foods.put(id,record);
        }report.put("foods",foods);
        CompletionAudit.verify(s);
        Gate131Audit.verify(s); // Current Cookbook/Recipe cross-check, data only.
        var level=s.overworld();var pos=new BlockPos(16,300,16);level.getChunkAt(pos);
        var crock=Gate4Audit.crock(level,pos);var player=Gate2ContentAudit.actor(level);
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.CARROT));crock.interact(player,InteractionHand.MAIN_HAND);
        check(crock.ingredients().size()==1&&crock.ingredients().getFirst().is(Items.CARROT)&&player.getMainHandItem().isEmpty(),"RB-01 regression: edible carrot allowed independently of candidates");
        report.put("blockerStatus", "RB-01 CLOSED by Gate14.0.1; see targeted validation for complete conservation/sealing checks. Gate14.0 stored inventory remains a historical baseline.");
        level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());
        Files.writeString(Path.of("gate140-runtime.json"),JSON.toJson(report));
        CantoneseDelight.LOGGER.info("GATE140 DATA AUDIT SUCCESS platform={} recipes=58 registry=76/20/7/1/6/6/3/1/1 RB-01=closed missingRegistryTranslations={}",platform,missing.size());
    }
    public static void run(MinecraftServer s,String platform){
        Gate131Audit.pending=true;
        dev.architectury.event.events.common.TickEvent.SERVER_POST.register(new dev.architectury.event.events.common.TickEvent.Server(){int age;boolean done;public void tick(MinecraftServer current){if(current!=s||done||++age<10)return;done=true;try{verify(s,platform);Gate1Audit.passed=true;}catch(Throwable failure){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GATE140 AUDIT FAILED",failure);}finally{Gate131Audit.pending=false;s.halt(false);}}});
    }
}
