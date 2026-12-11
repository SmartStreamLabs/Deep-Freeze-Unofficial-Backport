package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.gameevent.GameEvent;

public final class BrittleIceBlock extends HalfTransparentBlock {
    public static final IntegerProperty AGE=BlockStateProperties.AGE_3;
    public BrittleIceBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(AGE,0));}
    protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(AGE);}
    @Override public void stepOn(Level level,BlockPos pos,BlockState state,Entity entity){
        if(!(level instanceof ServerLevel server)||!(entity instanceof LivingEntity)||entity.getType().builtInRegistryHolder().is(GameplayEvents.BRITTLE_IMMUNE))return;
        if(entity instanceof Player player){if(server.getServer().isUnderSpawnProtection(server,pos,player))return;}
        else if(!server.getGameRules().get(GameRules.MOB_GRIEFING))return;
        if(server.getBlockTicks().hasScheduledTick(pos,this))return;
        if(crack(server,pos,state))for(Direction d:Direction.values()){BlockPos next=pos.relative(d);if(!server.hasChunkAt(next))continue;BlockState neighbor=server.getBlockState(next);if(neighbor.is(this)&&!crack(server,next,neighbor))server.scheduleTick(next,this,24);}
        server.scheduleTick(pos,this,24);
    }
    private boolean crack(ServerLevel level,BlockPos pos,BlockState state){int age=state.getValue(AGE);if(age==3){level.destroyBlock(pos,false);return true;}level.setBlock(pos,state.setValue(AGE,age+1),2);level.playSound(null,pos,GameplayContent.soundEvent("block.brittle_ice.crack"),SoundSource.BLOCKS,1,1);if(age==0)ConversionSync.crack(level,pos,state);level.gameEvent(GameEvent.BLOCK_CHANGE,pos,GameEvent.Context.of(state));return false;}
    @Override public boolean skipRendering(BlockState state,BlockState other,Direction dir){return other.is(this)||other.is(Blocks.ICE)||other.is(Blocks.FROSTED_ICE)||super.skipRendering(state,other,dir);}
}
