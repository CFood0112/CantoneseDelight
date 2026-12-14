package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.cookbook.CookbookContent;
import dev.cfood.cantonesedelight.cookbook.CookbookContent.*;
import dev.cfood.cantonesedelight.registry.ModItems;
import dev.cfood.cantonesedelight.network.CookeryStatsRequest;
import dev.cfood.cantonesedelight.world.CookeryStats.CookbookStats;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** A read-only Cantonese culinary tome; all state belongs to this Screen instance, never to an ItemStack/world. */
public final class CookbookScreen extends Screen {
    public enum View {HOME,ENTRIES,DETAIL,RECORDS}
    private static final ResourceLocation BOOK_BG=ResourceLocation.fromNamespaceAndPath(CantoneseDelight.MOD_ID,"textures/gui/cookbook_bg.png");
    private static final int PAGE_SIZE=5,DETAIL_PAGE_SIZE=5;
    private static final int INK=0xFF472F1C,TITLE_INK=0xFF8C2418,MUTED_INK=0xFF7D603B,RULE_COL=0xFFC8A972;
    private final CookbookContent content;
    private View view=View.HOME;
    private Category category;
    private Entry entry;
    private int listPage,detailPage,x,y,bookWidth,bookHeight,pageWidth,left,right;
    private ItemStack hovered=ItemStack.EMPTY;
    private boolean alternatives;
    private record Section(String titleKey,List<IngredientNote> ingredients,String noteKey){}
    private boolean tattered;
    private ClientPacketListener recordsConnection;
    private CookeryStatsClient records;

    // Run once on open, not on widget rebuilds, page changes or window resizes.
    void requestRecords() {
        var client = Minecraft.getInstance();
        if (tattered || records != null || client.player == null || client.getConnection() == null) return;
        recordsConnection = client.getConnection();
        records = new CookeryStatsClient(client.player.getUUID());
        new CookeryStatsRequest(records.requestId()).sendToServer();
    }

    public static void receiveRecords(UUID requestId, UUID owner, CookbookStats stats) {
        var client = Minecraft.getInstance();
        if (client.screen instanceof CookbookScreen book && book.records != null
                && client.getConnection() == book.recordsConnection
                && client.player != null && client.player.getUUID().equals(owner)) {
            book.records.accept(requestId, owner, stats);
        }
    }

    @Override public void removed() {
        records = null;
        recordsConnection = null;
        super.removed();
    }

    /** The inventory key also closes the book, matching the familiar open/close rhythm. */
    @Override public boolean keyPressed(int keyCode,int scanCode,int modifiers){
        if(Minecraft.getInstance().options.keyInventory.matches(keyCode,scanCode)){onClose();return true;}
        return super.keyPressed(keyCode,scanCode,modifiers);
    }
    public CookbookScreen(){this(false);}
    public CookbookScreen(boolean tattered){this(CookbookContent.release(Objects.requireNonNull(Minecraft.getInstance().level).getRecipeManager(),Minecraft.getInstance().level.registryAccess()));this.tattered=tattered;}
    public CookbookScreen(CookbookContent content){super(text("title"));this.content=Objects.requireNonNull(content);}
    private static Component text(String key){return Component.translatable("cookbook.cantonesedelight."+key);}
    public View view(){return view;}
    public Category category(){return category;}
    public Entry entry(){return entry;}
    public int pageIndex(){return view==View.DETAIL?detailPage:listPage;}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void renderBackground(GuiGraphics g,int mouseX,int mouseY,float partial){}
    @Override protected void init(){
        bookWidth=Math.min(360,width-12);bookHeight=Math.min(228,height-12);
        x=(width-bookWidth)/2;y=(height-bookHeight)/2;
        int marginX=Math.max(24,bookWidth*30/360);
        int gutter=Math.max(22,bookWidth*32/360);
        pageWidth=(bookWidth-marginX*2-gutter)/2;
        left=x+marginX;
        right=left+pageWidth+gutter;
        addRenderableWidget(new PaperButton(x+bookWidth-34,y+22,14,14,text("close"),Component.literal("×"),b->onClose(),true));
        if(view==View.HOME){
            int n=0;
            for(var value:Category.values()){
                addRenderableWidget(new PaperButton(right+2,y+52+n++*26,pageWidth-4,22,value.title(),b->{category=value;view=View.ENTRIES;listPage=0;rebuildWidgets();}));
            }
            if(!tattered){
                // Personal cookery records are a bonus chapter of the complete tome only.
                addRenderableWidget(new PaperButton(left+2,y+bookHeight-42,pageWidth-4,20,text("records"),b->{view=View.RECORDS;rebuildWidgets();}));
            }
        }else{
            int backW=Math.min(54,pageWidth/2-4);
            addRenderableWidget(new PaperButton(left+2,y+bookHeight-42,backW,18,text("back"),b->{if(view==View.DETAIL){view=View.ENTRIES;entry=null;detailPage=0;}else{view=View.HOME;category=null;}rebuildWidgets();}));
            if(view!=View.RECORDS){
                if(view==View.DETAIL&&entry!=null&&!sections().isEmpty()){
                    boolean pinned=PinnedRecipeHud.isPinned(entry);
                    int pinW=pageWidth-backW-8;
                    addRenderableWidget(new PaperButton(left+backW+6,y+bookHeight-42,pinW,18,text(pinned?"unpin":"pin"),b->{PinnedRecipeHud.toggle(entry);rebuildWidgets();}));
                }
                int pages=pageCount();int current=pageIndex();
                int navW=(pageWidth-6)/2;
                var previous=new PaperButton(right+1,y+bookHeight-42,navW,18,text("previous"),b->turn(-1));previous.active=current>0;addRenderableWidget(previous);
                var next=new PaperButton(right+pageWidth-navW-1,y+bookHeight-42,navW,18,text("next"),b->turn(1));next.active=current+1<pages;addRenderableWidget(next);
                if(view==View.ENTRIES){
                    var entries=content.entries(category);int from=listPage*PAGE_SIZE;
                    for(int i=from;i<Math.min(entries.size(),from+PAGE_SIZE);i++){
                        var value=entries.get(i);
                        addRenderableWidget(new PaperButton(right+2,y+48+(i-from)*23,pageWidth-4,20,value.title(),b->{entry=value;detailPage=0;view=View.DETAIL;rebuildWidgets();}));
                    }
                }
            }
        }
    }
    private boolean locked(){return tattered && entry!=null && !CookbookKnowledge.learned(entry);}
    private List<Section> sections(){
        if(locked())return List.of();
        var result=new ArrayList<Section>();
        for(var group:entry.groups()){
            if(group.ingredients().isEmpty())continue;
            for(int i=0;i<group.ingredients().size();i+=DETAIL_PAGE_SIZE)result.add(new Section(group.titleKey(),group.ingredients().subList(i,Math.min(i+DETAIL_PAGE_SIZE,group.ingredients().size())),""));
        }
        return result;
    }
    private int pageCount(){return view==View.RECORDS?1:view==View.DETAIL?Math.max(1,sections().size()):Math.max(1,(content.entries(category).size()+PAGE_SIZE-1)/PAGE_SIZE);}
    private void turn(int delta){if(view==View.RECORDS)return;if(view==View.DETAIL)detailPage=Math.clamp(detailPage+delta,0,pageCount()-1);else listPage=Math.clamp(listPage+delta,0,pageCount()-1);rebuildWidgets();}
    private void paragraph(GuiGraphics g,Component value,int px,int py,int maxWidth,int maxHeight,int color){
        int row=0;for(var line:font.split(value,maxWidth)){if((row+1)*(font.lineHeight+1)>maxHeight)break;g.drawString(font,line,px,py+row++*(font.lineHeight+1),color,false);}
    }
    private void drawHeader(GuiGraphics g,Component titleText,int px,int py,int maxW){
        g.drawString(font,titleText,px,py,TITLE_INK,false);
        g.fill(px,py+12,px+maxW,py+13,RULE_COL);
        g.fill(px,py+13,px+Math.min(28,maxW),py+14,TITLE_INK);
    }
    private void drawMedallion(GuiGraphics g,int cx,int cy,ItemStack stack){
        int bx=cx-14,by=cy-14;
        g.fill(bx,by,bx+28,by+28,0xFFB58E52);
        g.fill(bx+1,by+1,bx+27,by+27,0xFFFCF3DC);
        g.fill(bx+2,by+2,bx+26,by+26,0xFFEAD5A4);
        g.fill(bx+2,by+2,bx+4,by+4,TITLE_INK);
        g.fill(bx+24,by+2,bx+26,by+4,TITLE_INK);
        g.fill(bx+2,by+24,bx+4,by+26,TITLE_INK);
        g.fill(bx+24,by+24,bx+26,by+26,TITLE_INK);
        g.renderItem(stack,cx-8,cy-8);
        g.renderItemDecorations(font,stack,cx-8,cy-8);
    }
    private void drawBook(GuiGraphics g){
        g.blit(BOOK_BG,x,y,bookWidth,bookHeight,0,0,360,228,360,228);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        g.fill(0,0,width,height,0x8A0B0604);
        drawBook(g);
        hovered=ItemStack.EMPTY;alternatives=false;
        if(view==View.HOME){
            drawHeader(g,title,left+4,y+26,pageWidth-8);
            drawMedallion(g,left+pageWidth/2,y+76,new ItemStack(tattered?ModItems.TATTERED_COOKBOOK.get():ModItems.CANTONESE_COOKBOOK.get()));
            paragraph(g,text("intro"),left+4,y+106,pageWidth-8,bookHeight-136,INK);
            drawHeader(g,text("categories"),right+4,y+26,pageWidth-22);
        }else if(view==View.ENTRIES){
            drawHeader(g,category.title(),left+4,y+26,pageWidth-8);
            paragraph(g,text("category_intro"),left+4,y+54,pageWidth-8,110,INK);
            drawHeader(g,text("entries"),right+4,y+26,pageWidth-22);
            if(content.entries(category).isEmpty())paragraph(g,text("empty"),right+4,y+76,pageWidth-8,70,MUTED_INK);
        }else if(view==View.RECORDS){
            renderRecords(g);
        }else{
            drawHeader(g,entry.title(),left+4,y+26,pageWidth-8);
            drawMedallion(g,left+pageWidth/2,y+64,entry.result());
            g.drawString(font,text("method"),left+4,y+86,MUTED_INK,false);
            paragraph(g,Component.translatable(entry.methodKey()),left+4,y+98,pageWidth-8,22,TITLE_INK);
            g.fill(left+4,y+114,left+pageWidth-4,y+115,RULE_COL);
            paragraph(g,Component.translatable(entry.descriptionKey()),left+4,y+120,pageWidth-8,bookHeight-168,INK);
            var sections=sections();
            if(sections.isEmpty())paragraph(g,text(locked()?"locked":"no_ingredients"),right+4,y+68,pageWidth-8,80,MUTED_INK);
            else{
                var section=sections.get(detailPage);
                drawHeader(g,Component.translatable(section.titleKey()),right+4,y+26,pageWidth-22);
                for(int i=0;i<section.ingredients().size();i++){
                    var note=section.ingredients().get(i);var options=note.ingredient().getItems();if(options.length==0)continue;
                    var stack=options[0].copy();stack.setCount(note.count());
                    int sx=right+3,iy=y+48+i*23;
                    boolean slotHover=mouseX>=sx&&mouseX<sx+20&&mouseY>=iy&&mouseY<iy+20;
                    g.fill(sx,iy,sx+20,iy+20,slotHover?TITLE_INK:0xFFB89660);
                    g.fill(sx+1,iy+1,sx+19,iy+19,slotHover?0xFFF5DFA8:0xFFEAD7A8);
                    g.renderItem(stack,sx+2,iy+2);g.renderItemDecorations(font,stack,sx+2,iy+2);
                    paragraph(g,stack.getHoverName(),sx+25,iy+5,pageWidth-30,18,INK);
                    if(slotHover){hovered=stack;alternatives=options.length>1;}
                }
            }
        }
        if(view==View.ENTRIES||view==View.DETAIL){
            var pageLabel=Component.translatable("cookbook.cantonesedelight.page",pageIndex()+1,pageCount());
            g.drawString(font,pageLabel,right+(pageWidth-font.width(pageLabel))/2,y+bookHeight-54,MUTED_INK,false);
        }
        super.render(g,mouseX,mouseY,partial);
        if(!hovered.isEmpty()){
            if(alternatives)g.renderComponentTooltip(font,List.of(hovered.getHoverName(),text("alternatives")),mouseX,mouseY);
            else g.renderTooltip(font,hovered,mouseX,mouseY);
        }
    }
    /** Personal cookery record: counters on the left page, favourites and provenance on the right. */
    private void renderRecords(GuiGraphics g){
        drawHeader(g,text("records"),left+4,y+26,pageWidth-8);
        drawHeader(g,text("records.more"),right+4,y+26,pageWidth-22);
        var stats=records==null ? null : records.get();
        if(stats==null){
            paragraph(g,text("records.loading"),left+4,y+52,pageWidth-8,40,MUTED_INK);
            return;
        }
        int lx=left+4,lw=pageWidth-8;
        recordRow(g,text("records.mastered"),Component.translatable("cookbook.cantonesedelight.records.out_of",stats.mastered(),stats.totalAvailable()),lx,y+48,lw);
        recordRow(g,text("records.total"),Component.literal(Integer.toString(stats.totalDishes())),lx,y+74,lw);
        recordRow(g,text("records.stirs"),Component.literal(Integer.toString(stats.stirs())),lx,y+100,lw);
        recordRow(g,text("records.siu_mei"),Component.literal(Integer.toString(stats.siuMei())),lx,y+126,lw);
        recordRow(g,text("records.burnt"),Component.literal(Integer.toString(stats.burnt())),lx,y+152,lw);
        int rx=right+4,rw=pageWidth-8;
        g.drawString(font,text("records.favorite"),rx,y+48,MUTED_INK,false);
        if(stats.bestDish().isEmpty()||stats.bestCount()<=0)
            paragraph(g,text("records.none"),rx,y+59,rw,20,MUTED_INK);
        else
            paragraph(g,Component.translatable("cookbook.cantonesedelight.records.count",dishName(stats.bestDish()),stats.bestCount()),rx,y+59,rw,20,INK);
        g.drawString(font,text("records.first_learned"),rx,y+84,MUTED_INK,false);
        if(stats.firstLearned().isEmpty())
            paragraph(g,text("records.unrecorded"),rx,y+95,rw,20,MUTED_INK);
        else
            paragraph(g,dishName(stats.firstLearned()),rx,y+95,rw,20,INK);
        g.drawString(font,text("records.started"),rx,y+120,MUTED_INK,false);
        // The ledger stores a 0-based game day; show the familiar "Day N" (day 1 is the first day).
        paragraph(g,Component.translatable("cookbook.cantonesedelight.records.day",stats.startedDay()+1),rx,y+131,rw,20,INK);
        if(stats.legacyStart())paragraph(g,text("records.legacy"),rx,y+154,rw,34,TITLE_INK);
        // Footer note only when the full-height page leaves room below the legacy warning.
        if(bookHeight>=228)paragraph(g,text("records.pure"),rx,y+186,rw,24,MUTED_INK);
    }
    private void recordRow(GuiGraphics g,Component label,Component value,int px,int py,int maxWidth){
        g.drawString(font,label,px,py,MUTED_INK,false);
        paragraph(g,value,px,py+11,maxWidth,20,TITLE_INK);
    }
    private static Component dishName(String id){
        if(id==null||id.isEmpty())return text("records.none");
        var key=ResourceLocation.fromNamespaceAndPath(CantoneseDelight.MOD_ID,id);
        if(BuiltInRegistries.ITEM.containsKey(key))return BuiltInRegistries.ITEM.get(key).getDescription();
        return Component.literal(id);
    }
    /** Handcrafted beveled parchment button matching the Lingnan culinary tome palette. */
    private static final class PaperButton extends Button {
        private final Component visualLabel;
        private final boolean accentClose;
        PaperButton(int x,int y,int w,int h,Component label,OnPress action){this(x,y,w,h,label,label,action,false);}
        PaperButton(int x,int y,int w,int h,Component label,Component visualLabel,OnPress action,boolean accentClose){
            super(x,y,w,h,label,action,DEFAULT_NARRATION);
            this.visualLabel=visualLabel;
            this.accentClose=accentClose;
        }
        @Override protected void renderWidget(GuiGraphics g,int mouseX,int mouseY,float partial){
            boolean hover=active&&isHoveredOrFocused();
            int border=active?(hover?(accentClose?0xFF8C2418:0xFF9A3524):0xFFA37E4C):0xFFCBB68E;
            int fill=active?(hover?(accentClose?0xFFE8B4A0:0xFFF3D89A):0xFFF6E7C1):0xFFEDE0BE;
            int hi=active?(hover?0xFFFFF4D8:0xFFFCF3DE):0xFFF2E7C8;
            int sh=active?(hover?0xFFD4AC68:0xFFDCC38E):0xFFDCCBA5;
            g.fill(getX(),getY(),getX()+width,getY()+height,border);
            g.fill(getX()+1,getY()+1,getX()+width-1,getY()+height-1,fill);
            g.fill(getX()+1,getY()+1,getX()+width-1,getY()+2,hi);
            g.fill(getX()+1,getY()+1,getX()+2,getY()+height-1,hi);
            g.fill(getX()+1,getY()+height-2,getX()+width-1,getY()+height-1,sh);
            g.fill(getX()+width-2,getY()+1,getX()+width-1,getY()+height-1,sh);
            var font=Minecraft.getInstance().font;
            var lines=font.split(visualLabel,Math.max(1,width-6));
            int count=Math.min(2,lines.size());
            int textCol=active?(hover&&accentClose?0xFF7A1812:INK):0xFFA28E6B;
            for(int i=0;i<count;i++){
                g.drawString(font,lines.get(i),getX()+(width-font.width(lines.get(i)))/2,getY()+(height-count*font.lineHeight)/2+i*font.lineHeight,textCol,false);
            }
        }
    }
}
