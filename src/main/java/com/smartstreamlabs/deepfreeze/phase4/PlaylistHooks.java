package com.smartstreamlabs.deepfreeze.phase4;

import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Local jukebox lifecycle hooks. Native playback, packets and inventory remain in use. */
public final class PlaylistHooks {
    private static final java.lang.reflect.Field EVENT_TICKS=net.minecraftforge.fml.util.ObfuscationReflectionHelper.findField(JukeboxBlockEntity.class,"f_238796_");
    public static void started(JukeboxBlockEntity box){try{EVENT_TICKS.setInt(box,19);}catch(IllegalAccessException e){throw new IllegalStateException("Jukebox event cadence",e);}}
    public static final BooleanProperty PLAYLIST_MODE=BooleanProperty.create("playlist_mode");
    public static final TagKey<Block> CONTAINERS=TagKey.create(Registries.BLOCK,new ResourceLocation(Phase4Content.MOD,"jukebox_containers"));
    public static final String POSITION="playlist_position";
    public static void addProperty(StateDefinition.Builder<Block,BlockState> builder){builder.add(PLAYLIST_MODE);}
    public static boolean enabled(LevelReader level,BlockPos pos){
        BlockPos top=pos.above();BlockState state=level.getBlockState(top);
        return state.is(CONTAINERS)&&level.getBlockEntity(top) instanceof Container&&(!(state.getBlock() instanceof ChestBlock)||state.getValue(ChestBlock.TYPE)==ChestType.SINGLE);
    }
    public static BlockState update(BlockState state,LevelReader level,BlockPos pos){return state.setValue(PLAYLIST_MODE,enabled(level,pos));}
    @SubscribeEvent public static void changed(BlockEvent.NeighborNotifyEvent e){
        if(e.getLevel() instanceof Level level){refresh(level,e.getPos());refresh(level,e.getPos().below());}
    }
    private static void refresh(Level level,BlockPos pos){
        BlockState state=level.getBlockState(pos);if(!state.is(Blocks.JUKEBOX)||!state.hasProperty(PLAYLIST_MODE))return;
        BlockState next=update(state,level,pos);if(next!=state)level.setBlock(pos,next,3);
    }
    public static boolean disc(ItemStack item){return item.getItem() instanceof RecordItem;}
    public static boolean playable(ItemStack item,TagKey<Item> ignored){return disc(item);}
    public static net.minecraft.world.inventory.AbstractContainerMenu menu(ChestBlockEntity chest,int id,net.minecraft.world.entity.player.Inventory player){
        Level level=chest.getLevel();if(level==null||!(level.getBlockEntity(chest.getBlockPos().below()) instanceof JukeboxBlockEntity box))return null;
        return new JukeboxPlaylistMenu(id,player,chest,new net.minecraft.world.inventory.ContainerData(){public int get(int index){var tag=box.getPersistentData();return index==0&&tag.contains(POSITION)?tag.getInt(POSITION):-1;}public void set(int index,int value){if(index==0)box.getPersistentData().putInt(POSITION,value);}public int getCount(){return 1;}});
    }
    public static void save(JukeboxBlockEntity box,net.minecraft.nbt.CompoundTag tag){var data=box.getPersistentData();if(data.contains(POSITION))tag.putInt(POSITION,data.getInt(POSITION));}
    public static void load(JukeboxBlockEntity box,net.minecraft.nbt.CompoundTag tag){try{long elapsed=tag.getLong("TickCount")-tag.getLong("RecordStartTick");EVENT_TICKS.setInt(box,(int)Math.floorMod(elapsed+19,20));}catch(IllegalAccessException e){throw new IllegalStateException("Jukebox saved cadence",e);}if(tag.contains(POSITION))box.getPersistentData().putInt(POSITION,tag.getInt(POSITION));else box.getPersistentData().remove(POSITION);}
    public static BlockState placement(JukeboxBlock block,net.minecraft.world.item.context.BlockPlaceContext c){return update(block.defaultBlockState(),c.getLevel(),c.getClickedPos());}
    public static boolean particles(Level level,BlockPos pos){
        if(!enabled(level,pos))return false;
        if(level instanceof net.minecraft.server.level.ServerLevel server){Vec3 p=Vec3.atBottomCenterOf(pos).add(0,2.2F,0);server.sendParticles(net.minecraft.core.particles.ParticleTypes.NOTE,p.x,p.y,p.z,0,level.random.nextInt(4)/24.0F,0,0,1);}
        return true;
    }
    public static int next(Container inventory,int previous){
        int size=inventory.getContainerSize();if(size==0)return -1;int start=Math.max(-1,Math.min(previous,size));
        for(int step=1;step<=size;step++){int slot=(start+step)%size;if(disc(inventory.getItem(slot)))return slot;}return -1;
    }
    public static void advance(JukeboxBlockEntity box,boolean replay){
        Level level=box.getLevel();if(level==null||level.isClientSide||!enabled(level,box.getBlockPos()))return;
        if(!(level.getBlockEntity(box.getBlockPos().above()) instanceof Container inventory))return;
        var saved=box.getPersistentData();int slot=next(inventory,saved.contains(POSITION)?saved.getInt(POSITION):-1);
        if(slot<0){saved.remove(POSITION);if(replay&&disc(box.getFirstItem()))box.startPlaying();}
        else{
            ItemStack incoming=inventory.getItem(slot),outgoing=box.getFirstItem();
            inventory.setItem(slot,outgoing);inventory.setChanged();saved.putInt(POSITION,slot);box.setItem(0,incoming);
        }
        box.setChanged();
    }
    public static void afterTick(Level level,BlockPos pos,BlockState state,JukeboxBlockEntity box){if(!level.isClientSide&&!box.isRecordPlaying()&&disc(box.getFirstItem()))advance(box,true);}
    public static BlockEntityTicker<?> emptyTicker(Level level,BlockState state,BlockEntityType<?> type){
        return !level.isClientSide&&type==BlockEntityType.JUKEBOX&&state.hasProperty(PLAYLIST_MODE)&&state.getValue(PLAYLIST_MODE)&&!state.getValue(JukeboxBlock.HAS_RECORD)
            ? (BlockEntityTicker<JukeboxBlockEntity>)(l,p,s,b)->advance(b,false):null;
    }
    public static boolean pop(JukeboxBlockEntity box){
        Level level=box.getLevel();if(level==null||level.isClientSide||!enabled(level,box.getBlockPos()))return false;
        ItemStack old=box.getFirstItem();if(!old.isEmpty()){
            box.removeFirstItem();Vec3 p=Vec3.atBottomCenterOf(box.getBlockPos()).add(0,2.2F,0);
            ItemEntity drop=new ItemEntity(level,p.x,p.y,p.z,old.copy());drop.setDefaultPickUpDelay();level.addFreshEntity(drop);
        }return true;
    }
    private PlaylistHooks(){}
}
