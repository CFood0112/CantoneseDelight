package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.menu.SteamerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class SteamerScreen extends AbstractContainerScreen<SteamerMenu> {
    public SteamerScreen(SteamerMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=176;imageHeight=menu.waterY()+120;inventoryLabelY=menu.waterY()+26;}
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        int x=leftPos,y=topPos;g.fill(x,y,x+176,y+imageHeight,0xFF443B29);g.fill(x+2,y+2,x+174,y+imageHeight-2,0xFFDDCAA0);
        for(var s:menu.slots){g.fill(x+s.x-1,y+s.y-1,x+s.x+17,y+s.y+17,0xFF544B37);g.fill(x+s.x,y+s.y,x+s.x+16,y+s.y+16,0xFFA99A7A);}
        for(int i=0;i<menu.layerCount();i++){int ay=y+26+i*30;arrow(g,x+120,ay,0xFF94836A);int w=menu.progressPixels(i);if(w>0){g.enableScissor(x+120,ay,x+120+w,ay+16);arrow(g,x+120,ay,0xFFECA83B);g.disableScissor();}}
        int wy=y+menu.waterY()+3;g.fill(x+33,wy-1,x+167,wy+11,0xFF544B37);g.fill(x+34,wy,x+166,wy+10,0xFF8A8575);g.fill(x+34,wy,x+34+menu.waterPixels(),wy+10,0xFF478EB4);
    }
    private static void arrow(GuiGraphics g,int x,int y,int c){g.fill(x,y+5,x+16,y+11,c);for(int i=0;i<8;i++)g.fill(x+16+i,y+i,x+17+i,y+16-i,c);}
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){super.render(g,mouseX,mouseY,partial);renderTooltip(g,mouseX,mouseY);}
}
