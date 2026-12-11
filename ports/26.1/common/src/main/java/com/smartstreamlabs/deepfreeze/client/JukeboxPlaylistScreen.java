package com.smartstreamlabs.deepfreeze.client;
import com.smartstreamlabs.deepfreeze.phase4.JukeboxPlaylistMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
/** Same chest geometry and next-disc tooltip, using the native extraction API. */
public final class JukeboxPlaylistScreen extends AbstractContainerScreen<JukeboxPlaylistMenu> {
    private final JukeboxPlaylistMenu playlist;
    public JukeboxPlaylistScreen(JukeboxPlaylistMenu menu,Inventory inventory,Component title){super(menu,inventory,title,176,168);playlist=menu;inventoryLabelY=imageHeight-94;}
    @Override public void extractBackground(GuiGraphicsExtractor gui,int x,int y,float partial){
        super.extractBackground(gui,x,y,partial);
        var texture=net.minecraft.resources.Identifier.fromNamespaceAndPath("deepfreeze_backport","textures/gui/container/generic_54.png");
        gui.blit(RenderPipelines.GUI_TEXTURED,texture,leftPos,topPos,0,0,imageWidth,71,256,256);
        gui.blit(RenderPipelines.GUI_TEXTURED,texture,leftPos,topPos+71,0,126,imageWidth,96,256,256);
    }
    @Override protected void extractTooltip(GuiGraphicsExtractor gui,int x,int y){
        if(menu.getCarried().isEmpty()&&hoveredSlot!=null&&hoveredSlot.hasItem()&&hoveredSlot.index==playlist.next()){
            var stack=hoveredSlot.getItem();java.util.List<Component> lines=new java.util.ArrayList<>(getTooltipFromContainerItem(stack));lines.add(Component.translatable("record.playingNext"));gui.setTooltipForNextFrame(font,lines,stack.getTooltipImage(),x,y,stack.get(net.minecraft.core.component.DataComponents.TOOLTIP_STYLE));
        }else super.extractTooltip(gui,x,y);
    }
}
