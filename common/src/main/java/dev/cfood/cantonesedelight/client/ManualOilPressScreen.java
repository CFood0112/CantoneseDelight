package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.menu.ManualOilPressMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class ManualOilPressScreen extends AbstractContainerScreen<ManualOilPressMenu> {
    public ManualOilPressScreen(ManualOilPressMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=176;imageHeight=166;}
    @Override protected void renderBg(GuiGraphics g,float partialTick,int mouseX,int mouseY){
        int x=leftPos,y=topPos;g.fill(x,y,x+176,y+166,0xFF3B3028);g.fill(x+2,y+2,x+174,y+164,0xFFD8C7A4);
        for(var slot:menu.slots){g.fill(x+slot.x-1,y+slot.y-1,x+slot.x+17,y+slot.y+17,0xFF51483C);g.fill(x+slot.x,y+slot.y,x+slot.x+16,y+slot.y+16,0xFF9F947D);}
        arrow(g,x+79,y+35,0xFF857A65);
        int width=menu.progressPixels();
        if(width>0){g.enableScissor(x+79,y+35,x+79+width,y+51);arrow(g,x+79,y+35,0xFFE8A62F);g.disableScissor();}
    }
    private static void arrow(GuiGraphics g,int x,int y,int color){g.fill(x,y+5,x+16,y+11,color);for(int i=0;i<8;i++)g.fill(x+16+i,y+i,x+17+i,y+16-i,color);}
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){
        super.renderLabels(g,mouseX,mouseY);
        for(int i=0;i<4;i++)g.drawString(font,Component.translatable("gui.cantonesedelight.oil_press."+new String[]{"source","bottle","oil","meal"}[i]),new int[]{20,50,116,140}[i],23,0xFF3B3028,false);
        g.drawString(font,Component.translatable("gui.cantonesedelight.oil_press.handle"),8,61,0xFF51483C,false);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){super.render(g,mouseX,mouseY,partialTick);renderTooltip(g,mouseX,mouseY);}
}
