package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.client.CookbookScreen;
import dev.cfood.cantonesedelight.cookbook.CookbookContent.Category;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import java.util.concurrent.CompletableFuture;

/** One real zh_cn client session per Loader, using formal loaded content only. */
public final class Gate131ClientAudit {
    static int phase,ticks,total,category,detailTurns;static CompletableFuture<Void> reload;static String oldLanguage;static int oldScale;
    static void check(boolean ok,String text){if(!ok)throw new IllegalStateException(text);CantoneseDelight.LOGGER.info("GATE131 CLIENT PASS {}",text);}
    static CookbookScreen screen(Minecraft mc){check(mc.screen instanceof CookbookScreen,"formal Screen active");return (CookbookScreen)mc.screen;}
    static void click(Minecraft mc,String key){Gate130ClientAudit.click(screen(mc),key);ticks=0;}
    static void shot(Minecraft mc,String platform,String label){Screenshot.grab(mc.gameDirectory,"gate131-"+platform+"-"+label+".png",mc.getMainRenderTarget(),c->{});}
    static void layout(Minecraft mc){var s=screen(mc);Gate130ClientAudit.layout(mc,s);if(s.entry()!=null){int width=(Math.min(360,s.width-12)-36)/2-16;for(var group:s.entry().groups())if(!group.noteKey().isEmpty())check(mc.font.split(Component.translatable(group.noteKey()),width).size()<=(group.ingredients().isEmpty()?14:3),"formal note fits its page: "+group.noteKey());}}
    public static void tick(Minecraft mc,String platform){try{
        ticks++;mc.options.pauseOnLostFocus=false;if(++total>4000)throw new IllegalStateException("formal client timeout phase="+phase);
        if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
        if(phase==0&&mc.screen instanceof TitleScreen&&mc.getOverlay()==null){oldLanguage=mc.options.languageCode;oldScale=mc.options.guiScale().get();String address="127.0.0.1:"+Integer.getInteger("cantonesedelight.auditServerPort",25633);ConnectScreen.startConnecting(mc.screen,mc,ServerAddress.parseString(address),new ServerData("Gate13.1",address,ServerData.Type.OTHER),false,null);phase=1;ticks=0;}
        else if(phase==1&&mc.level!=null&&mc.player!=null&&mc.player.getY()>299&&mc.player.getInventory().getItem(0).is(ModItems.CANTONESE_COOKBOOK.get())&&ticks>25){mc.getLanguageManager().setSelected("zh_cn");mc.options.languageCode="zh_cn";mc.options.guiScale().set(3);mc.resizeDisplay();reload=mc.reloadResourcePacks();phase=2;ticks=0;}
        else if(phase==2&&reload.isDone()&&mc.getOverlay()==null&&ticks>10){mc.getToasts().clear();mc.player.getInventory().selected=0;check(mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND).consumesAction(),"normal Cookbook use opens formal content");phase=3;ticks=0;}
        else if(phase==3&&ticks>6){check(screen(mc).view()==CookbookScreen.View.HOME,"Home");layout(mc);shot(mc,platform,"home");category=0;click(mc,Category.values()[0].translationKey());phase=4;}
        else if(phase==4&&ticks>5){var s=screen(mc);check(s.view()==CookbookScreen.View.ENTRIES&&s.category()==Category.values()[category],"formal category "+category);layout(mc);shot(mc,platform,"list-"+category);String name=Gate131Audit.ORDER[category][0];String key=category==4?"cookbook.cantonesedelight.entry."+name:"item.cantonesedelight."+name;click(mc,key);phase=5;}
        else if(phase==5&&ticks>6){var s=screen(mc);check(s.view()==CookbookScreen.View.DETAIL&&s.entry().id().getPath().equals("cookbook/"+Gate131Audit.ORDER[category][0]),"real formal entry opened");layout(mc);shot(mc,platform,"detail-"+category);check(!s.entry().sourceRecipes().isEmpty(),"formal recipe links exist");detailTurns=0;click(mc,"cookbook.cantonesedelight.next");phase=6;}
        else if(phase==6&&ticks>5){var s=screen(mc);check(s.pageIndex()==++detailTurns,"detail next page "+detailTurns);layout(mc);shot(mc,platform,"detail-"+category+"-page"+detailTurns);
            if(category==0&&detailTurns==1)check(s.entry().groups().get(1).ingredients().size()==6,"Wok Stage2 long ingredient group");
            if(category==3&&detailTurns==3)check(s.entry().result().getCount()==3&&s.entry().groups().get(3).ingredients().getLast().ingredient().getItems().length>1,"whole roast to3 portions with generic Knife");
            int target=category==3?4:category==0?3:category==4?2:1;
            if(detailTurns<target&&Gate130ClientAudit.widget(s,"cookbook.cantonesedelight.next").active)click(mc,"cookbook.cantonesedelight.next");else{click(mc,"cookbook.cantonesedelight.previous");phase=7;}
        }else if(phase==7&&ticks>4){check(screen(mc).pageIndex()==detailTurns-1,"previous page");click(mc,"cookbook.cantonesedelight.back");phase=8;}
        else if(phase==8&&ticks>4){check(screen(mc).view()==CookbookScreen.View.ENTRIES,"detail Back to list");if(category==0||category==4){click(mc,"cookbook.cantonesedelight.next");phase=9;}else{click(mc,"cookbook.cantonesedelight.back");phase=11;}}
        else if(phase==9&&ticks>4){check(screen(mc).pageIndex()==1,"formal list next page");shot(mc,platform,"list-"+category+"-page2");if(category==4){click(mc,"cookbook.cantonesedelight.entry.grocer");phase=10;}else{click(mc,"cookbook.cantonesedelight.previous");phase=12;}}
        else if(phase==10&&ticks>5){layout(mc);check(screen(mc).entry().id().getPath().equals("cookbook/grocer"),"Grocer acquisition guide");shot(mc,platform,"grocer-plank-tag");click(mc,"cookbook.cantonesedelight.back");phase=12;}
        else if(phase==12&&ticks>4){if(screen(mc).pageIndex()==1){click(mc,"cookbook.cantonesedelight.previous");phase=12;}else{click(mc,"cookbook.cantonesedelight.back");phase=11;}}
        else if(phase==11&&ticks>4){check(screen(mc).view()==CookbookScreen.View.HOME,"category Back Home");if(++category<5){click(mc,Category.values()[category].translationKey());phase=4;}else{check(mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE,0,0)&&mc.screen==null,"ESC closes formal book");check(mc.player.getInventory().getItem(0).getCount()==1,"Cookbook not consumed");mc.options.guiScale().set(oldScale);mc.getLanguageManager().setSelected(oldLanguage);mc.options.languageCode=oldLanguage;mc.options.save();CantoneseDelight.LOGGER.info("GATE131 CLIENT SUCCESS platform={} language=zh_cn categories=5 formalEntries=true pagination=true",platform);mc.stop();phase=13;}}
    }catch(Throwable failure){CantoneseDelight.LOGGER.error("GATE131 CLIENT FAILED platform="+platform,failure);System.exit(1);}}
}
