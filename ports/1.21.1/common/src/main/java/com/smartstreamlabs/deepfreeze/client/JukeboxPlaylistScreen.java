package com.smartstreamlabs.deepfreeze.client;
import com.smartstreamlabs.deepfreeze.phase4.JukeboxPlaylistMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
/** Original playlist screen: normal chest slots with the next-disc tooltip. */
public final class JukeboxPlaylistScreen extends AbstractContainerScreen<JukeboxPlaylistMenu> {
    private final JukeboxPlaylistMenu playlist;
    public JukeboxPlaylistScreen(JukeboxPlaylistMenu menu,Inventory inventory,Component title){super(menu,inventory,title);playlist=menu;imageHeight=168;inventoryLabelY=imageHeight-94;}
    @Override public void render(GuiGraphics gui,int x,int y,float partial){renderBackground(gui,x,y,partial);super.render(gui,x,y,partial);renderTooltip(gui,x,y);}
    @Override protected void renderBg(GuiGraphics gui,float partial,int x,int y){var texture=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("deepfreeze_backport","textures/gui/container/generic_54.png");gui.blit(texture,leftPos,topPos,0,0,imageWidth,71);gui.blit(texture,leftPos,topPos+71,0,126,imageWidth,96);}
    @Override protected void renderTooltip(GuiGraphics gui,int x,int y){
        if(menu.getCarried().isEmpty()&&hoveredSlot!=null&&hoveredSlot.hasItem()&&hoveredSlot.index==playlist.next()){
            var stack=hoveredSlot.getItem();java.util.List<Component> lines=new java.util.ArrayList<>(getTooltipFromItem(minecraft,stack));lines.add(Component.translatable("record.playingNext"));gui.renderTooltip(font,lines,stack.getTooltipImage(),x,y);
        }else super.renderTooltip(gui,x,y);
    }
}
