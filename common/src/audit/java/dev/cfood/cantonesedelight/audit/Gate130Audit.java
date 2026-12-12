package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.cookbook.CookbookContent;
import dev.cfood.cantonesedelight.item.CantoneseCookbookItem;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import java.util.*;

/** Dedicated-safe probes plus a minimal real-client fixture; no cookbook data shipped. */
public final class Gate130Audit {
    public static boolean pending;
    static void check(boolean ok,String m){Gate1Audit.require(ok,"Gate13.0: "+m);}
    static List<ItemStack> inventory(ServerPlayer p){var result=new ArrayList<ItemStack>();for(int i=0;i<p.getInventory().getContainerSize();i++)result.add(p.getInventory().getItem(i).copy());return result;}
    static void same(List<ItemStack> before,ServerPlayer p){var after=inventory(p);check(before.size()==after.size(),"inventory size unchanged");for(int i=0;i<before.size();i++)check(ItemStack.matches(before.get(i),after.get(i)),"inventory stack/components unchanged slot="+i);}
    static void data(MinecraftServer s){
        check(ModItems.ids().size()==76&&Gate120Audit.count(net.minecraft.core.registries.BuiltInRegistries.BLOCK)==20&&Gate120Audit.count(net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE)==7&&Gate120Audit.count(net.minecraft.core.registries.BuiltInRegistries.MENU)==3&&s.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==58,"76 Items /20 Blocks /7 BE /3 Menu /58 Recipes, no new registrations");
        for(var category:CookbookContent.Category.values())check(new CookbookContent(java.util.List.of()).entries(category).isEmpty(),"release category empty: "+category);
        var p=(ServerPlayer)Gate2ContentAudit.actor(s.overworld());var stack=new ItemStack(ModItems.CANTONESE_COOKBOOK.get());stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,Component.literal("Readonly sentinel"));p.setItemInHand(InteractionHand.MAIN_HAND,stack);var before=inventory(p);
        check(stack.getMaxStackSize()==1&&stack.getItem() instanceof CantoneseCookbookItem,"same Cookbook ID with stack1 and read-only use");
        CantoneseCookbookItem.setClientOpener(()->{throw new AssertionError("Dedicated server invoked client callback");});
        try{var result=stack.getItem().use(s.overworld(),p,InteractionHand.MAIN_HAND);check(result.getObject()==stack&&stack.getCount()==1,"server item use retains same object/count without opening client classes");same(before,p);}finally{CantoneseCookbookItem.setClientOpener(()->{});}
        var v=EntityType.VILLAGER.create(s.overworld());v.setVillagerData(v.getVillagerData().setProfession(ModVillagers.GROCER.get()).setLevel(2));var offers=v.getOffers();check(offers.size()==6,"Grocer Apprentice still has six offers");var offer=offers.get(5);check(offer.getResult().is(ModItems.CANTONESE_COOKBOOK.get())&&offer.getResult().getCount()==1&&offer.getBaseCostA().getCount()==6&&offer.getMaxUses()==4&&offer.getXp()==10&&offer.getPriceMultiplier()==.05F,"Cookbook sale terms unchanged");
        p.getInventory().clearContent();v.setTradingPlayer(p);var menu=new MerchantMenu(1,p.getInventory(),v);menu.setSelectionHint(5);menu.getSlot(0).set(new ItemStack(Items.EMERALD,6));check(!menu.quickMoveStack(p,2).isEmpty()&&Gate2ContentAudit.inventoryCount(p,ModItems.CANTONESE_COOKBOOK.get())==1&&offer.getUses()==1,"actual Vanilla merchant purchase of existing Cookbook succeeds");menu.removed(p);
        CantoneseDelight.LOGGER.info("GATE130 DEDICATED DATA SUCCESS");
    }
    public static void run(MinecraftServer s,String platform){
        pending=true;var level=s.overworld();level.getChunk(1,1);
        dev.architectury.event.events.common.TickEvent.SERVER_POST.register(new dev.architectury.event.events.common.TickEvent.Server(){int age;boolean ready,joined,finished;ServerPlayer player;List<ItemStack> before;float health;int food,xp;long joinedAt;
            public void tick(MinecraftServer current){if(current!=s||finished)return;try{
                if(++age==10){data(s);if(!Boolean.getBoolean("cantonesedelight.gate130ClientServer")){finish(true,null);return;}
                    level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,s);level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,s);level.setDayTime(6000);level.setWeatherParameters(60000,0,false,false);
                    for(int x=13;x<=20;x++)for(int z=13;z<=20;z++)level.setBlockAndUpdate(new BlockPos(x,299,z),Blocks.STONE.defaultBlockState());ready=true;CantoneseDelight.LOGGER.info("GATE130 CLIENT SERVER READY platform={}",platform);
                }
                var players=s.getPlayerList().getPlayers();
                if(ready&&!joined&&!players.isEmpty()){
                    player=players.getFirst();player.getInventory().clearContent();player.teleportTo(16.5,300,16.5);player.getInventory().setItem(0,new ItemStack(ModItems.CANTONESE_COOKBOOK.get()));player.getInventory().setItem(1,new ItemStack(Items.DIAMOND));player.getInventory().selected=0;player.inventoryMenu.broadcastChanges();before=inventory(player);health=player.getHealth();food=player.getFoodData().getFoodLevel();xp=player.totalExperience;joinedAt=level.getGameTime();joined=true;
                }
                if(joined&&players.isEmpty()){
                    same(before,player);check(player.getHealth()==health&&player.getFoodData().getFoodLevel()==food&&player.totalExperience==xp&&player.getActiveEffects().isEmpty(),"read-only UI leaves player health/food/XP/effects unchanged");
                    check(level.getGameTime()-joinedAt>40,"multiplayer world kept ticking during read-only book");
                    for(int x=13;x<=20;x++)for(int z=13;z<=20;z++)check(level.getBlockState(new BlockPos(x,299,z)).is(Blocks.STONE)&&level.getBlockState(new BlockPos(x,300,z)).isAir(),"UI leaves fixture world blocks unchanged");finish(true,null);
                }
                if(age>4800)throw new IllegalStateException("real client fixture timed out");
            }catch(Throwable failure){finish(false,failure);}}
            void finish(boolean ok,Throwable failure){finished=true;pending=false;Gate1Audit.passed=ok;if(ok)CantoneseDelight.LOGGER.info("GATE130 {} SUCCESS platform={}",joined?"CLIENT SERVER":"DEDICATED",platform);else CantoneseDelight.LOGGER.error("GATE130 SERVER FAILED platform="+platform,failure);s.halt(false);}
        });
    }
}
