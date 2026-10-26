package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.menu.RoastingOvenMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class RoastingOvenScreen extends AbstractContainerScreen<RoastingOvenMenu> {
    public RoastingOvenScreen(RoastingOvenMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=176;imageHeight=206;inventoryLabelY=112;}
    @Override protected void renderBg(GuiGraphics g,float partialTick,int mouseX,int mouseY){
        int x=leftPos,y=topPos;g.fill(x,y,x+176,y+206,0xFF47352C);g.fill(x+2,y+2,x+174,y+204,0xFFD8C7A4);
        for(var slot:menu.slots){g.fill(x+slot.x-1,y+slot.y-1,x+slot.x+17,y+slot.y+17,0xFF51483C);g.fill(x+slot.x,y+slot.y,x+slot.x+16,y+slot.y+16,0xFF9F947D);}
        for(int i=0;i<3;i++){
            int ay=y+31+i*24;arrow(g,x+79,ay,0xFF857A65);int w=menu.progressPixels(i);
            if(w>0){g.enableScissor(x+79,ay,x+79+w,ay+16);arrow(g,x+79,ay,0xFFE8A62F);g.disableScissor();}
        }
        g.fill(x+10,y+57,x+22,y+71,0xFF6D6251);int fuel=menu.fuelPixels();g.fill(x+10,y+71-fuel,x+22,y+71,0xFFDF6D24);
    }
    private static void arrow(GuiGraphics g,int x,int y,int c){g.fill(x,y+5,x+16,y+11,c);for(int i=0;i<8;i++)g.fill(x+16+i,y+i,x+17+i,y+16-i,c);}
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){
        super.renderLabels(g,mouseX,mouseY);
        g.drawString(font,Component.translatable("gui.cantonesedelight.roasting_oven.input"),40,19,0xFF47352C,false);
        g.drawString(font,Component.translatable("gui.cantonesedelight.roasting_oven.output"),112,19,0xFF47352C,false);
        g.drawString(font,Component.translatable("gui.cantonesedelight.roasting_oven.fuel"),8,98,0xFF47352C,false);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){super.render(g,mouseX,mouseY,partialTick);renderTooltip(g,mouseX,mouseY);}
}
