package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.cookbook.CookbookContent;
import dev.cfood.cantonesedelight.cookbook.CookbookContent.*;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** A read-only paper book; all state belongs to this Screen instance, never to an ItemStack/world. */
public final class CookbookScreen extends Screen {
    public enum View {HOME,ENTRIES,DETAIL}
    private static final int PAGE_SIZE=5,INK=0xFF49321F;
    private final CookbookContent content;
    private View view=View.HOME;
    private Category category;
    private Entry entry;
    private int listPage,detailPage,x,y,bookWidth,bookHeight,pageWidth,left,right;
    private ItemStack hovered=ItemStack.EMPTY;
    private boolean alternatives;
    private record Section(String titleKey,List<IngredientNote> ingredients,String noteKey){}
    public CookbookScreen(){this(CookbookContent.release(Objects.requireNonNull(Minecraft.getInstance().level).getRecipeManager(),Minecraft.getInstance().level.registryAccess()));}
    public CookbookScreen(CookbookContent content){super(text("title"));this.content=Objects.requireNonNull(content);}
    private static Component text(String key){return Component.translatable("cookbook.cantonesedelight."+key);}
    public View view(){return view;}
    public Category category(){return category;}
    public Entry entry(){return entry;}
    public int pageIndex(){return view==View.DETAIL?detailPage:listPage;}
    @Override public boolean isPauseScreen(){return false;}
    // Screen.render calls renderBackground before widgets; our paper/dim pass is already drawn.
    @Override public void renderBackground(GuiGraphics g,int mouseX,int mouseY,float partial){}
    @Override protected void init(){
        bookWidth=Math.min(360,width-12);bookHeight=Math.min(228,height-12);
        x=(width-bookWidth)/2;y=(height-bookHeight)/2;pageWidth=(bookWidth-36)/2;left=x+12;right=x+24+pageWidth;
        addRenderableWidget(new PaperButton(x+bookWidth-23,y+5,16,16,text("close"),Component.literal("×"),b->onClose()));
        if(view==View.HOME){
            int n=0;for(var value:Category.values())addRenderableWidget(new PaperButton(right+4,y+52+n++*27,pageWidth-8,24,value.title(),b->{category=value;view=View.ENTRIES;listPage=0;rebuildWidgets();}));
        }else{
            addRenderableWidget(new PaperButton(left+4,y+bookHeight-26,Math.min(80,pageWidth-8),18,text("back"),b->{if(view==View.DETAIL){view=View.ENTRIES;entry=null;detailPage=0;}else{view=View.HOME;category=null;}rebuildWidgets();}));
            int pages=pageCount();int current=pageIndex();
            var previous=new PaperButton(right,y+bookHeight-26,(pageWidth-4)/2,18,text("previous"),b->turn(-1));previous.active=current>0;addRenderableWidget(previous);
            var next=new PaperButton(right+(pageWidth+4)/2,y+bookHeight-26,(pageWidth-4)/2,18,text("next"),b->turn(1));next.active=current+1<pages;addRenderableWidget(next);
            if(view==View.ENTRIES){
                var entries=content.entries(category);int from=listPage*PAGE_SIZE;
                for(int i=from;i<Math.min(entries.size(),from+PAGE_SIZE);i++){
                    var value=entries.get(i);addRenderableWidget(new PaperButton(right+4,y+50+(i-from)*27,pageWidth-8,24,value.title(),b->{entry=value;detailPage=0;view=View.DETAIL;rebuildWidgets();}));
                }
            }
        }
    }
    private List<Section> sections(){
        var result=new ArrayList<Section>();
        for(var group:entry.groups()){
            int size=group.noteKey().isEmpty()?PAGE_SIZE:4;
            if(group.ingredients().isEmpty())result.add(new Section(group.titleKey(),List.of(),group.noteKey()));
            for(int i=0;i<group.ingredients().size();i+=size)result.add(new Section(group.titleKey(),group.ingredients().subList(i,Math.min(i+size,group.ingredients().size())),group.noteKey()));
        }
        return result;
    }
    private int pageCount(){return view==View.DETAIL?Math.max(1,sections().size()):Math.max(1,(content.entries(category).size()+PAGE_SIZE-1)/PAGE_SIZE);}
    private void turn(int delta){if(view==View.DETAIL)detailPage=Math.clamp(detailPage+delta,0,pageCount()-1);else listPage=Math.clamp(listPage+delta,0,pageCount()-1);rebuildWidgets();}
    private void paragraph(GuiGraphics g,Component value,int px,int py,int maxWidth,int maxHeight){
        int row=0;for(var line:font.split(value,maxWidth)){if((row+1)*font.lineHeight>maxHeight)break;g.drawString(font,line,px,py+row++*font.lineHeight,INK,false);}
    }
    private void paper(GuiGraphics g){
        g.fill(x-2,y+3,x+bookWidth+2,y+bookHeight,0xAA100B07);
        g.fill(x,y,x+bookWidth,y+bookHeight,0xFF4D321E);
        g.fill(x+3,y+3,x+bookWidth-3,y+bookHeight-3,0xFF9B7347);
        g.fill(x+7,y+6,x+bookWidth/2-3,y+bookHeight-6,0xFFF0DFB4);
        g.fill(x+bookWidth/2+3,y+6,x+bookWidth-7,y+bookHeight-6,0xFFF5E5BD);
        g.fill(x+bookWidth/2-3,y+7,x+bookWidth/2+3,y+bookHeight-7,0xFFB29664);
        g.fill(x+bookWidth/2+3,y+7,x+bookWidth/2+5,y+bookHeight-7,0xFFD2B986);
        g.fill(x+10,y+bookHeight-9,x+bookWidth/2-7,y+bookHeight-8,0xFFC8AF7D);
        g.fill(x+bookWidth/2+8,y+bookHeight-9,x+bookWidth-10,y+bookHeight-8,0xFFC8AF7D);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        g.fill(0,0,width,height,0x88000000);paper(g);hovered=ItemStack.EMPTY;alternatives=false;
        if(view==View.HOME){
            paragraph(g,title,left+8,y+24,pageWidth-16,32);g.renderItem(new ItemStack(ModItems.CANTONESE_COOKBOOK.get()),left+pageWidth/2-8,y+72);
            paragraph(g,text("intro"),left+8,y+106,pageWidth-16,bookHeight-126);paragraph(g,text("categories"),right+6,y+25,pageWidth-16,20);
        }else if(view==View.ENTRIES){
            paragraph(g,category.title(),left+8,y+24,pageWidth-16,32);paragraph(g,text("category_intro"),left+8,y+76,pageWidth-16,90);
            paragraph(g,text("entries"),right+6,y+24,pageWidth-18,20);
            if(content.entries(category).isEmpty())paragraph(g,text("empty"),right+8,y+87,pageWidth-16,70);
        }else{
            paragraph(g,entry.title(),left+8,y+24,pageWidth-16,32);g.renderItem(entry.result(),left+pageWidth/2-8,y+66);g.renderItemDecorations(font,entry.result(),left+pageWidth/2-8,y+66);
            paragraph(g,text("method"),left+8,y+94,pageWidth-16,12);paragraph(g,Component.translatable(entry.methodKey()),left+8,y+108,pageWidth-16,24);
            paragraph(g,Component.translatable(entry.descriptionKey()),left+8,y+143,pageWidth-16,bookHeight-178);
            var sections=sections();
            if(sections.isEmpty())paragraph(g,text("no_ingredients"),right+8,y+72,pageWidth-16,80);
            else{
                var section=sections.get(detailPage);paragraph(g,Component.translatable(section.titleKey()),right+6,y+24,pageWidth-16,24);
                if(!section.noteKey().isEmpty())paragraph(g,Component.translatable(section.noteKey()),right+6,y+51,pageWidth-16,section.ingredients().isEmpty()?bookHeight-98:27);
                for(int i=0;i<section.ingredients().size();i++){
                    var note=section.ingredients().get(i);var options=note.ingredient().getItems();if(options.length==0)continue;var stack=options[0].copy();stack.setCount(note.count());int iy=y+(section.noteKey().isEmpty()?53:84)+i*25;
                    g.renderItem(stack,right+5,iy);g.renderItemDecorations(font,stack,right+5,iy);paragraph(g,stack.getHoverName(),right+27,iy+1,pageWidth-33,20);
                    if(mouseX>=right+5&&mouseX<right+21&&mouseY>=iy&&mouseY<iy+16){hovered=stack;alternatives=options.length>1;}
                }
            }
        }
        if(view!=View.HOME)g.drawCenteredString(font,Component.translatable("cookbook.cantonesedelight.page",pageIndex()+1,pageCount()),right+pageWidth/2,y+bookHeight-40,INK);
        super.render(g,mouseX,mouseY,partial);
        if(!hovered.isEmpty()){if(alternatives)g.renderComponentTooltip(font,List.of(hovered.getHoverName(),text("alternatives")),mouseX,mouseY);else g.renderTooltip(font,hovered,mouseX,mouseY);}
    }
    /** Original pixel-paper widgets, no copied GUI assets or external fonts. */
    private static final class PaperButton extends Button {
        private final Component visualLabel;
        PaperButton(int x,int y,int w,int h,Component label,OnPress action){this(x,y,w,h,label,label,action);}
        PaperButton(int x,int y,int w,int h,Component label,Component visualLabel,OnPress action){
            super(x,y,w,h,label,action,DEFAULT_NARRATION);
            this.visualLabel=visualLabel;
        }
        @Override protected void renderWidget(GuiGraphics g,int mouseX,int mouseY,float partial){
            int edge=active?0xFF8D6B43:0xFFB8A47F,fill=active&&(isHoveredOrFocused())?0xFFE2C893:0xFFF0DDB0;
            g.fill(getX(),getY(),getX()+width,getY()+height,edge);g.fill(getX()+1,getY()+1,getX()+width-1,getY()+height-1,fill);
            var font=Minecraft.getInstance().font;var lines=font.split(visualLabel,Math.max(1,width-6));int count=Math.min(2,lines.size());
            for(int i=0;i<count;i++)g.drawString(font,lines.get(i),getX()+(width-font.width(lines.get(i)))/2,getY()+(height-count*font.lineHeight)/2+i*font.lineHeight,active?INK:0xFF9A8868,false);
        }
    }
}
