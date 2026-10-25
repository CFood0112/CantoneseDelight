package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.world.*;
import dev.cfood.cantonesedelight.mixin.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.*;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.entries.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2Audit.check;

/** Regression fixtures never included in release builds. */
public final class Gate3CorrectionsAudit {
    static String key(ItemStack stack){return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();}
    public static void tradeDistribution(ServerLevel level){
        Map<Integer,Integer> counts=new TreeMap<>();Set<String> crops=new TreeSet<>();
        for(int trial=0;trial<512;trial++){
            var farmer=new Villager(EntityType.VILLAGER,level);farmer.setUUID(new UUID(0x43414E544F4E4553L,trial));
            farmer.setVillagerData(farmer.getVillagerData().setProfession(VillagerProfession.FARMER).setLevel(5));
            var offers=farmer.getOffers();var ids=offers.stream().map(o->key(o.getResult())).filter(k->k.startsWith("cantonesedelight:")).toList();
            if(Collections.frequency(ids,"cantonesedelight:pineapple")!=1)throw new IllegalStateException("Missing pineapple farmer "+trial);
            var cropIds=ids.stream().filter(k->!k.endsWith(":pineapple")).toList();
            if(cropIds.size()>2)throw new IllegalStateException("Too many convenience crops");counts.merge(cropIds.size(),1,Integer::sum);crops.addAll(cropIds);
            for(int reopen=0;reopen<3;reopen++)if(!farmer.getOffers().stream().map(o->key(o.getResult())).filter(k->k.startsWith("cantonesedelight:")).toList().equals(ids))throw new IllegalStateException("Trade reroll");
        }
        check(crops.size()==6&&counts.getOrDefault(0,0)>30&&counts.getOrDefault(1,0)>30&&counts.getOrDefault(2,0)>30,"all six convenience crops and zero/one/two selections observed");
        Gate3Audit.log("CORRECTION TRADE DISTRIBUTION farmers=512 counts="+counts+" crops="+crops);
    }
    private static LootPool.Builder fixture(){
        return LootPool.lootPool().setRolls(ConstantValue.exactly(1))
            .when(LootItemRandomChanceCondition.randomChance(1))
            .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)))
            .add(LootItem.lootTableItem(Items.COD).setWeight(60))
            .add(LootItem.lootTableItem(Items.SALMON).setWeight(25))
            .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(7)); // models another mod's weighted entry
    }
    private static com.google.gson.JsonObject json(MinecraftServer server,LootPool pool){
        return LootPool.CODEC.encodeStart(net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE,server.registryAccess()),pool).getOrThrow().getAsJsonObject();
    }
    private static void comparePrefix(MinecraftServer server,LootPool pool,com.google.gson.JsonObject before){
        var after=json(server,pool);var all=after.getAsJsonArray("entries");check(all.size()==5,"only two candidate entries appended");
        var prefix=new com.google.gson.JsonArray();for(int i=0;i<3;i++)prefix.add(all.get(i));after.add("entries",prefix);
        check(after.equals(before),"existing entries, weights, conditions, functions, rolls and bonus rolls unchanged");
    }
    public static void fishing(MinecraftServer server){
        var outer=LootTable.lootTable().withPool(fixture()).withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(0)).add(LootItem.lootTableItem(Items.EMERALD))).build();
        var pools=((LootTableAccess)outer).cantonesedelight$pools();var pool=pools.getFirst();var extra=pools.get(1);
        var original=List.copyOf(FishingCandidates.entries(pool));var before=json(server,pool);
        FishingCandidates.append(pool);FishingCandidates.append(pool);comparePrefix(server,pool,before);
        check(((LootTableAccess)outer).cantonesedelight$pools()==pools&&pools.size()==2&&pools.getFirst()==pool&&pools.get(1)==extra,"table and pool identities preserved, including another mod's extra pool");
        for(int i=0;i<original.size();i++)check(FishingCandidates.entries(pool).get(i)==original.get(i),"entry-only adapter retains other mod entry object "+i);
        var builder=fixture();FishingCandidates.append(builder);FishingCandidates.append(builder);comparePrefix(server,builder.build(),before);
        var level=server.overworld();var player=Gate2ContentAudit.actor(level);var hook=new FishingHook(player,level,0,0);
        var params=new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN,player.position()).withParameter(LootContextParams.TOOL,new ItemStack(Items.FISHING_ROD))
            .withParameter(LootContextParams.THIS_ENTITY,hook).create(LootContextParamSets.FISHING);
        int sentinel=0;for(int i=0;i<2000;i++)for(var result:poolResult(pool,params,i))if(result.is(Items.DIAMOND))sentinel++;
        check(sentinel>0,"simulated other mod diamond entry remains selectable after append");
        var fish=server.reloadableRegistries().getLootTable(BuiltInLootTables.FISHING_FISH);
        check(((LootTableAccess)fish).cantonesedelight$pools().size()==1,"normal fish table still has one pool; no bonus pool");
        var actual=FishingCandidates.primaryPool(fish);var encoded=json(server,actual);Map<String,Integer> weights=new TreeMap<>();
        for(var element:encoded.getAsJsonArray("entries")){var entry=element.getAsJsonObject();weights.put(entry.get("name").getAsString(),entry.has("weight")?entry.get("weight").getAsInt():1);}
        check(weights.get("minecraft:cod")==60&&weights.get("minecraft:salmon")==25&&weights.get("minecraft:pufferfish")==13&&weights.get("minecraft:tropical_fish")==2,"vanilla fish weights unchanged");
        check(weights.get("cantonesedelight:shrimp")==10&&weights.get("cantonesedelight:sea_bass")==10,"new candidate weights are ten each");
        var root=server.reloadableRegistries().getLootTable(BuiltInLootTables.FISHING);Map<String,Integer> counts=new TreeMap<>();
        for(int roll=0;roll<4000;roll++){
            var result=root.getRandomItems(params,roll);if(result.size()!=1)throw new IllegalStateException("Extra fishing result at roll "+roll+": "+result);
            for(var stack:result){counts.merge(key(stack),stack.getCount(),Integer::sum);if(stack.is(Gate3Audit.item("shrimp"))||stack.is(Gate3Audit.item("sea_bass")))check(stack.getCount()==1,"one new aquatic item per catch");}
        }
        check(true,"all 4000 root fishing rolls yielded one result, no bonus aquatic output");
        check(counts.getOrDefault("cantonesedelight:shrimp",0)>0&&counts.getOrDefault("cantonesedelight:sea_bass",0)>0&&counts.getOrDefault("minecraft:cod",0)>0&&counts.getOrDefault("minecraft:salmon",0)>0,"normal root fishing selects both new and original fish");
        Gate3Audit.log("CORRECTION FISHING SUCCESS rolls=4000 weights="+weights+" results="+counts);hook.discard();
    }
    private static List<ItemStack> poolResult(LootPool pool,LootParams params,int seed){
        var context=new LootContext.Builder(params).withOptionalRandomSeed(seed).create(Optional.empty());var result=new ArrayList<ItemStack>();pool.addRandomItems(result::add,context);return result;
    }
}
