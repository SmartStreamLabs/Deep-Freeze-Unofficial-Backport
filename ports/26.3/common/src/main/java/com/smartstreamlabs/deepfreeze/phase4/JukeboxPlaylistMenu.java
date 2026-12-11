package com.smartstreamlabs.deepfreeze.phase4;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
/** Native three-row chest inventory plus a single change-only synchronized cursor. */
public final class JukeboxPlaylistMenu extends ChestMenu {
    private final Container inventory;private final ContainerData progress;
    public JukeboxPlaylistMenu(int id,Inventory player){this(id,player,new SimpleContainer(27),new SimpleContainerData(1));}
    public JukeboxPlaylistMenu(int id,Inventory player,Container inventory,ContainerData data){super(Phase4Content.PLAYLIST_MENU.get(),id,player,inventory,3);this.inventory=inventory;progress=data;addDataSlots(data);}
    public int next(){return PlaylistHooks.next(inventory,progress.get(0));}
}
