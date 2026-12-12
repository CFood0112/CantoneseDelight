package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;

/** Exercises real recipes, escrow, capacity, interrupted batches and restart-safe NBT. */
public final class OilPressBatchAudit {
    private static void check(boolean ok,String text){Gate1Audit.require(ok,"OIL_BATCH: "+text);}
    private static void verify(MinecraftServer server){
        var l=server.overworld();l.getChunk(Gate5Audit.POS);var actor=Gate2ContentAudit.actor(l);
        var codec=dev.cfood.cantonesedelight.recipe.OilPressingRecipe.CODEC.codec();
        var ops=net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE,server.registryAccess());
        var recipes=server.getRecipeManager().getAllRecipesFor(dev.cfood.cantonesedelight.registry.ModRecipes.OIL_PRESSING.get());
        check(recipes.size()==3,"three registered V1 oil sources");
        var json=codec.encodeStart(ops,recipes.getFirst().value()).getOrThrow().getAsJsonObject();
        var allowed=json.get("ingredient");
        var foreign=new com.google.gson.JsonObject();foreign.addProperty("item","minecraft:wheat_seeds");
        json.add("ingredient",foreign);
        check(codec.parse(ops,json).error().isPresent(),"fourth source rejected by serializer");
        var mixed=new com.google.gson.JsonArray();mixed.add(allowed);mixed.add(foreign);json.add("ingredient",mixed);
        check(codec.parse(ops,json).error().isPresent(),"mixed allowed and unsupported source rejected");
        var testPress=Gate5Audit.fresh(l);Gate5Audit.fillPress(testPress,"soybean",28,8);
        MachineStorageAudit.press.accept(testPress);
        Gate5Audit.seedOutput(testPress,2,new ItemStack(ModItems.COOKING_OIL.get(),2));
        check(testPress.tryStart(actor),"start with earlier outputs");Gate5Audit.ticks(testPress,7);
        MachineStorageAudit.press.accept(testPress);
        check(testPress.getItem(2).getCount()==1&&testPress.progress()==7,"commit changes exactly one output");
        var below=testPress.getBlockPos().below();
        l.setBlockAndUpdate(below,net.minecraft.world.level.block.Blocks.HOPPER.defaultBlockState());
        var hopper=(net.minecraft.world.level.block.entity.HopperBlockEntity)l.getBlockEntity(below);
        net.minecraft.world.level.block.entity.HopperBlockEntity.pushItemsTick(l,below,l.getBlockState(below),hopper);
        check(hopper.getItem(0).is(ModItems.COOKING_OIL.get())&&testPress.getItem(2).isEmpty()
            &&testPress.getItem(0).getCount()==8&&testPress.getItem(1).getCount()==3,"hopper skips both locked leftovers");
        l.setBlockAndUpdate(below,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        var p=Gate5Audit.fresh(l);Gate5Audit.fillPress(p,"soybean",28,8);
        check(p.tryStart(actor),"start five portions");
        check(p.lockedSource().getCount()==20&&p.lockedBottle().getCount()==5&&p.getItem(0).getCount()==8&&p.getItem(1).getCount()==3,"exact reservation and leftovers");
        check(!p.tryStart(actor)&&p.removeItem(0,64).isEmpty()&&p.removeItem(1,64).isEmpty(),"repeat press and reserved input access blocked");
        check(p.duration()==100,"five portions still one 100 tick cycle");Gate5Audit.ticks(p,37);p=Gate5Audit.roundtrip(p);
        check(p.progress()==37&&p.lockedSource().getCount()==20&&p.lockedBottle().getCount()==5,"NBT roundtrip retains full batch and progress");
        Gate5Audit.ticks(p,62);check(p.isProcessing()&&p.getItem(2).isEmpty()&&p.getItem(3).isEmpty(),"no output before tick 100");Gate5Audit.ticks(p,1);
        check(!p.isProcessing()&&p.getItem(2).getCount()==5&&p.getItem(3).getCount()==10,"atomic five oil and ten meal");
        Gate5Audit.ticks(p,200);check(p.getItem(2).getCount()==5&&p.getItem(0).getCount()==8,"no auto repeat");
        p=Gate5Audit.fresh(l);Gate5Audit.fillPress(p,"soybean",11,9);check(p.tryStart(actor)&&p.lockedBottle().getCount()==2&&p.getItem(0).getCount()==3,"ingredient limited partial batch");Gate5Audit.ticks(p,100);check(p.getItem(2).getCount()==2&&p.getItem(3).getCount()==4,"partial products");
        p=Gate5Audit.fresh(l);Gate5Audit.fillPress(p,"soybean",64,3);check(p.tryStart(actor)&&p.lockedSource().getCount()==12,"bottle limited batch");
        int oilMax=new ItemStack(ModItems.COOKING_OIL.get()).getMaxStackSize();
        p=Gate5Audit.fresh(l);Gate5Audit.fillPress(p,"soybean",64,8);Gate5Audit.seedOutput(p,2,new ItemStack(ModItems.COOKING_OIL.get(),oilMax-2));check(p.tryStart(actor)&&p.lockedBottle().getCount()==2,"oil output room limits batch");Gate5Audit.ticks(p,100);check(p.getItem(2).getCount()==oilMax&&p.getItem(3).getCount()==4,"output capacity respected");
        p=Gate5Audit.fresh(l);Gate5Audit.fillPress(p,"soybean",64,8);Gate5Audit.seedOutput(p,3,new ItemStack(ModItems.SOYBEAN_MEAL.get(),59));check(p.tryStart(actor)&&p.lockedBottle().getCount()==2,"byproduct room limits whole portions");Gate5Audit.ticks(p,100);check(p.getItem(3).getCount()==63,"no partial third portion");
        p=Gate5Audit.fresh(l);Gate5Audit.fillPress(p,"soybean",20,5);Gate5Audit.seedOutput(p,2,new ItemStack(ModItems.COOKING_OIL.get(),oilMax));check(!p.tryStart(actor)&&p.getItem(0).getCount()==20&&p.getItem(1).getCount()==5,"blocked start consumes nothing");
        for(String source:new String[]{"minecraft:pumpkin_seeds","minecraft:melon_seeds"}){
            p=Gate5Audit.fresh(l);Gate5Audit.fillPress(p,source,48,6);Gate5Audit.seedOutput(p,3,new ItemStack(ModItems.SOYBEAN_MEAL.get(),64));
            check(p.tryStart(actor)&&p.lockedSource().getCount()==40,"seed five portions with unused full byproduct slot");Gate5Audit.ticks(p,100);check(p.getItem(2).getCount()==5&&p.getItem(3).getCount()==64&&p.getItem(0).getCount()==8,"seed products and leftovers");
        }
        p=Gate5Audit.fresh(l);Gate5Audit.fillPress(p,"soybean",20,5);check(p.tryStart(actor),"blocked finish fixture");Gate5Audit.seedOutput(p,2,new ItemStack(ModItems.COOKING_OIL.get(),oilMax));Gate5Audit.ticks(p,100);
        check(p.isProcessing()&&p.getItem(3).isEmpty()&&p.lockedBottle().getCount()==5,"midbatch blockage holds both products");p.removeItem(2,64);Gate5Audit.ticks(p,1);check(!p.isProcessing()&&p.getItem(2).getCount()==5&&p.getItem(3).getCount()==10,"unblocked settles once");
        p=Gate5Audit.fresh(l);Gate5Audit.fillPress(p,"soybean",28,8);check(p.tryStart(actor),"break fixture");Gate5Audit.ticks(p,50);p=Gate5Audit.roundtrip(p);Gate5Audit.clean(l);l.destroyBlock(Gate5Audit.POS,true);
        var drops=l.getEntitiesOfClass(ItemEntity.class,new AABB(Gate5Audit.POS).inflate(5));
        check(drops.stream().filter(e->e.getItem().is(ModItems.SOYBEAN.get())).mapToInt(e->e.getItem().getCount()).sum()==28,"break returns all reserved and unused source");
        check(drops.stream().filter(e->e.getItem().is(Items.GLASS_BOTTLE)).mapToInt(e->e.getItem().getCount()).sum()==8,"break returns eight bottles, no minting");
        check(drops.stream().noneMatch(e->e.getItem().is(ModItems.COOKING_OIL.get())||e.getItem().is(ModItems.SOYBEAN_MEAL.get())),"interruption produces no output");
        // Existing one-portion saves must remain one portion, even after the new limit is installed.
        p=Gate5Audit.fresh(l);Gate5Audit.fillPress(p,"soybean",4,1);check(p.tryStart(actor),"single portion compatible");Gate5Audit.ticks(p,50);p=Gate5Audit.roundtrip(p);Gate5Audit.ticks(p,50);check(p.getItem(2).getCount()==1&&p.getItem(3).getCount()==2,"legacy-size batch not multiplied on load");
    }
    public static void run(MinecraftServer server,String platform){
        Gate131Audit.pending=true;
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int age;boolean done;public void tick(MinecraftServer s){if(s!=server||done||++age<10)return;done=true;
            try{BatchTwoPerformanceAudit.run(s);verify(s);Gate1Audit.passed=true;CantoneseDelight.LOGGER.info("OIL_BATCH SUCCESS platform={}",platform);}catch(Throwable e){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("OIL_BATCH FAILED "+platform,e);}finally{Gate131Audit.pending=false;s.halt(false);}
        }});
    }
}
