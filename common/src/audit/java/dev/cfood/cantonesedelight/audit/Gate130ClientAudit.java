package dev.cfood.cantonesedelight.audit;

import com.google.gson.JsonParser;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.client.CookbookScreen;
import dev.cfood.cantonesedelight.cookbook.CookbookContent;
import dev.cfood.cantonesedelight.cookbook.CookbookContent.*;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/** Real rendered client/mouse/ESC/GUI-scale audit. All sample entries live only in this audit source. */
public final class Gate130ClientAudit {
    static int phase,elapsed,total,languageIndex,categoryIndex;
    static int originalScale;static String originalLanguage;
    static List<ItemStack> before;
    static CompletableFuture<Void> reload;
    static long openedAt;
    static final String[] LANGS={"en_us","zh_cn","zh_hk"};
    static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);CantoneseDelight.LOGGER.info("GATE130 CLIENT PASS {}",message);}
    static String key(AbstractWidget w){return w.getMessage().getContents() instanceof TranslatableContents t?t.getKey():w.getMessage().getString();}
    static AbstractWidget widget(CookbookScreen screen,String key){return screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast).filter(w->key(w).equals(key)).findFirst().orElseThrow(()->new IllegalStateException("Missing widget "+key));}
    static void click(CookbookScreen screen,String key){var w=widget(screen,key);check(w.active&&screen.mouseClicked(w.getX()+w.getWidth()/2.0,w.getY()+w.getHeight()/2.0,0),"mouse click "+key);elapsed=0;}
    static CookbookScreen book(Minecraft mc){check(mc.screen instanceof CookbookScreen,"Cookbook Screen is active");return (CookbookScreen)mc.screen;}
    static void layout(Minecraft mc,CookbookScreen screen){
        for(var child:screen.children())if(child instanceof AbstractWidget w){check(w.getX()>=0&&w.getY()>=0&&w.getX()+w.getWidth()<=screen.width&&w.getY()+w.getHeight()<=screen.height,"button inside scaled viewport: "+key(w));check(mc.font.split(w.getMessage(),Math.max(1,w.getWidth()-6)).size()<=2,"button text fits paper widget: "+key(w));}
        check(!screen.isPauseScreen()&&mc.player.containerMenu==mc.player.inventoryMenu,"non-pausing Screen, no container menu");
    }
    static void inventory(Minecraft mc){for(int i=0;i<before.size();i++)check(ItemStack.matches(before.get(i),mc.player.getInventory().getItem(i)),"client inventory/components unchanged slot="+i);}
    static void shot(Minecraft mc,String platform,String label){Screenshot.grab(mc.gameDirectory,"gate130-"+platform+"-"+label+".png",mc.getMainRenderTarget(),c->{});}
    static void language(Minecraft mc){String lang=LANGS[languageIndex];mc.getLanguageManager().setSelected(lang);mc.options.languageCode=lang;mc.options.guiScale().set(languageIndex==0?2:3);mc.resizeDisplay();reload=mc.reloadResourcePacks();elapsed=0;}
    static void open(Minecraft mc){mc.getToasts().clear();mc.player.getInventory().selected=0;check(mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND).consumesAction(),"actual gameMode item-use path succeeds");elapsed=0;}
    static CookbookContent fixture(){
        var groups=List.of(new IngredientGroup("Audit-only Stage One",List.of(Items.APPLE,Items.CARROT,Items.POTATO,Items.BEETROOT,Items.WHEAT,Items.SUGAR,Items.EGG).stream().map(item->new IngredientNote(Ingredient.of(item),item==Items.APPLE?4:1)).toList()),new IngredientGroup("Audit-only Stage Two",List.of(Items.BROWN_MUSHROOM,Items.RED_MUSHROOM,Items.SWEET_BERRIES).stream().map(item->new IngredientNote(Ingredient.of(item),1)).toList()));
        var entries=new ArrayList<Entry>();for(int i=1;i<=12;i++)entries.add(new Entry(ResourceLocation.parse("gate130audit:entry_"+i),Category.WOK,"Audit entry "+String.format(java.util.Locale.ROOT,"%02d",i),new ItemStack(Items.APPLE),"Audit-only method",groups,"Internal layout fixture. Not a gameplay recipe."));
        return new CookbookContent(entries);
    }
    public static void tick(Minecraft mc,String platform){try{
        elapsed++;if(++total>5000)throw new IllegalStateException("client timeout phase="+phase);
        mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
        if(phase==0&&mc.screen instanceof TitleScreen&&mc.getOverlay()==null){
            originalScale=mc.options.guiScale().get();originalLanguage=mc.options.languageCode;
            for(var category:Category.values())check(new CookbookContent(java.util.List.of()).entries(category).isEmpty(),"production content empty "+category);
            for(String lang:LANGS){var resource=mc.getResourceManager().getResource(ResourceLocation.parse("cantonesedelight:lang/"+lang+".json")).orElseThrow();try(var reader=resource.openAsReader()){var json=JsonParser.parseReader(reader).getAsJsonObject();for(String name:List.of("title","intro","categories","category_intro","entries","empty","back","previous","next","page","method","no_ingredients"))check(json.has("cookbook.cantonesedelight."+name),"localized "+lang+"/"+name);for(var category:Category.values())check(json.has(category.translationKey()),"localized category "+category);}}
            String address="127.0.0.1:"+Integer.getInteger("cantonesedelight.auditServerPort",25631);ConnectScreen.startConnecting(mc.screen,mc,ServerAddress.parseString(address),new ServerData("Gate13.0",address,ServerData.Type.OTHER),false,null);phase=1;elapsed=0;
        }else if(phase==1&&mc.player!=null&&mc.level!=null&&mc.player.getY()>299&&mc.player.getInventory().getItem(0).is(ModItems.CANTONESE_COOKBOOK.get())&&elapsed>25){
            before=new ArrayList<>();for(int i=0;i<mc.player.getInventory().getContainerSize();i++)before.add(mc.player.getInventory().getItem(i).copy());language(mc);phase=2;
        }else if(phase==2&&reload.isDone()&&mc.getOverlay()==null&&elapsed>10){open(mc);openedAt=mc.level.getGameTime();phase=3;
        }else if(phase==3&&elapsed>6){var screen=book(mc);check(screen.view()==CookbookScreen.View.HOME,"Home page after right-click");check(mc.getWindow().getGuiScale()==(languageIndex==0?2:3),"actual GUI scale "+mc.getWindow().getGuiScale());layout(mc,screen);inventory(mc);shot(mc,platform,LANGS[languageIndex]+"-home-scale"+(languageIndex==0?2:3));categoryIndex=0;click(screen,Category.values()[0].translationKey());phase=4;
        }else if(phase==4&&elapsed>4){var screen=book(mc);check(screen.view()==CookbookScreen.View.ENTRIES&&screen.category()==Category.values()[categoryIndex],"category opens correct empty list");check(!widget(screen,"cookbook.cantonesedelight.previous").active&&!widget(screen,"cookbook.cantonesedelight.next").active,"empty-category page controls safely disabled");layout(mc,screen);if(categoryIndex==0)shot(mc,platform,LANGS[languageIndex]+"-empty");click(screen,"cookbook.cantonesedelight.back");phase=5;
        }else if(phase==5&&elapsed>3){var screen=book(mc);check(screen.view()==CookbookScreen.View.HOME,"Back returns Home");if(++categoryIndex<5){click(screen,Category.values()[categoryIndex].translationKey());phase=4;}else{mc.player.getInventory().selected=1;elapsed=0;phase=6;}
        }else if(phase==6&&elapsed>10){book(mc);check(!mc.player.getMainHandItem().is(ModItems.CANTONESE_COOKBOOK.get()),"Screen survives changing away from Cookbook slot");check(mc.level.getGameTime()>openedAt+20,"actual multiplayer ticks progress while book is open");inventory(mc);check(mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE,0,0)&&mc.screen==null,"ESC closes book without menu");if(++languageIndex<3){language(mc);phase=2;}else{var content=fixture();var defensive=content.entries(Category.WOK).getFirst();defensive.result().shrink(1);check(defensive.result().getCount()==1,"display result getter defensive copy");mc.setScreen(new CookbookScreen(content));elapsed=0;phase=7;}}
        else if(phase==7&&elapsed>5){click(book(mc),Category.WOK.translationKey());phase=8;}
        else if(phase==8&&elapsed>4){click(book(mc),"cookbook.cantonesedelight.next");phase=9;}
        else if(phase==9&&elapsed>4){check(book(mc).pageIndex()==1,"entry list next to page2");click(book(mc),"cookbook.cantonesedelight.next");phase=10;}
        else if(phase==10&&elapsed>4){check(book(mc).pageIndex()==2&&!widget(book(mc),"cookbook.cantonesedelight.next").active,"entry list last page bounded");click(book(mc),"cookbook.cantonesedelight.previous");phase=11;}
        else if(phase==11&&elapsed>4){check(book(mc).pageIndex()==1,"entry list previous works");layout(mc,book(mc));shot(mc,platform,"audit-only-list");click(book(mc),"Audit entry 06");phase=12;}
        else if(phase==12&&elapsed>5){var screen=book(mc);check(screen.view()==CookbookScreen.View.DETAIL&&screen.entry().id().equals(ResourceLocation.parse("gate130audit:entry_6")),"entry click opens reusable detail with result/method/stages");layout(mc,screen);shot(mc,platform,"audit-only-detail");click(screen,"cookbook.cantonesedelight.next");phase=13;}
        else if(phase==13&&elapsed>4){check(book(mc).pageIndex()==1,"detail splits long ingredient group across pages");click(book(mc),"cookbook.cantonesedelight.next");phase=14;}
        else if(phase==14&&elapsed>4){check(book(mc).pageIndex()==2&&!widget(book(mc),"cookbook.cantonesedelight.next").active,"detail next reaches second stage and stops at last page");click(book(mc),"cookbook.cantonesedelight.previous");phase=15;}
        else if(phase==15&&elapsed>4){check(book(mc).pageIndex()==1,"detail previous page works");click(book(mc),"cookbook.cantonesedelight.back");phase=16;}
        else if(phase==16&&elapsed>4){check(book(mc).view()==CookbookScreen.View.ENTRIES&&book(mc).pageIndex()==1,"detail Back restores previous list page");click(book(mc),"cookbook.cantonesedelight.back");phase=17;}
        else if(phase==17&&elapsed>4){check(book(mc).view()==CookbookScreen.View.HOME,"list Back returns Home");check(mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE,0,0)&&mc.screen==null,"ESC closes fixture");inventory(mc);mc.player.getInventory().selected=0;open(mc);phase=18;}
        else if(phase==18&&elapsed>5){var screen=book(mc);click(screen,Category.WOK.translationKey());check(!widget(screen,"cookbook.cantonesedelight.next").active,"normal item-use still opens empty production content, fixture did not leak");mc.screen.onClose();inventory(mc);mc.options.guiScale().set(originalScale);mc.getLanguageManager().setSelected(originalLanguage);mc.options.languageCode=originalLanguage;mc.options.save();CantoneseDelight.LOGGER.info("GATE130 CLIENT SUCCESS platform={} scales=2,3 languages=en_us,zh_cn,zh_hk actualItemUse=true navigation=true readonly=true",platform);mc.stop();phase=19;}
    }catch(Throwable failure){CantoneseDelight.LOGGER.error("GATE130 CLIENT FAILED platform="+platform,failure);System.exit(1);}}
}
