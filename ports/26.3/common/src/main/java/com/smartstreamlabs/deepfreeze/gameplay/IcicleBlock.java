package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import javax.annotation.Nullable;

/** Bounded local column rules, with vanilla falling-block entities and water ticks. */
public final class IcicleBlock extends Block implements SimpleWaterloggedBlock,Fallable {
    public static final EnumProperty<Direction> TIP_DIRECTION=BlockStateProperties.VERTICAL_DIRECTION;
    public static final EnumProperty<SpeleothemThickness> THICKNESS=BlockStateProperties.SPELEOTHEM_THICKNESS;
    public static final BooleanProperty WATERLOGGED=BlockStateProperties.WATERLOGGED,ATTACHED=BlockStateProperties.ATTACHED;
    private static final VoxelShape BASE=box(2,0,2,14,16,14),MIDDLE=box(3,0,3,13,16,13),FRUSTUM=box(4,0,4,12,16,12),UP_TIP=box(5,0,5,11,11,11),DOWN_TIP=box(5,5,5,11,16,11),MERGED=box(5,0,5,11,16,11);
    public IcicleBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(TIP_DIRECTION,Direction.UP).setValue(THICKNESS,SpeleothemThickness.TIP).setValue(WATERLOGGED,false).setValue(ATTACHED,false));}
    protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(TIP_DIRECTION,THICKNESS,WATERLOGGED,ATTACHED);}
    public boolean same(BlockState s,Direction direction){return s.is(this)&&s.getValue(TIP_DIRECTION)==direction;}
    public boolean start(BlockState s,BlockGetter level,BlockPos pos){return !level.getBlockState(pos.relative(s.getValue(TIP_DIRECTION).getOpposite())).is(this);}
    @Override public boolean isPathfindable(BlockState state,net.minecraft.world.level.pathfinder.PathComputationType type){return false;}
    @Override public boolean canSurvive(BlockState s,LevelReader level,BlockPos pos){Direction d=s.getValue(TIP_DIRECTION);BlockPos behind=pos.relative(d.getOpposite());return level.getBlockState(behind).isFaceSturdy(level,behind,d)||same(level.getBlockState(behind),d);}
    private SpeleothemThickness thickness(BlockGetter level,BlockPos pos,Direction d,boolean merge){BlockState front=level.getBlockState(pos.relative(d));if(same(front,d.getOpposite()))return merge||front.getValue(THICKNESS)==SpeleothemThickness.TIP_MERGE?SpeleothemThickness.TIP_MERGE:SpeleothemThickness.TIP;if(!same(front,d))return SpeleothemThickness.TIP;SpeleothemThickness t=front.getValue(THICKNESS);if(t==SpeleothemThickness.TIP||t==SpeleothemThickness.TIP_MERGE)return SpeleothemThickness.FRUSTUM;return same(level.getBlockState(pos.relative(d.getOpposite())),d)?SpeleothemThickness.MIDDLE:SpeleothemThickness.BASE;}
    @Override @Nullable public BlockState getStateForPlacement(BlockPlaceContext c){Direction d=c.getNearestLookingVerticalDirection().getOpposite();BlockState state=defaultBlockState().setValue(TIP_DIRECTION,d);if(!canSurvive(state,c.getLevel(),c.getClickedPos())){d=d.getOpposite();state=state.setValue(TIP_DIRECTION,d);if(!canSurvive(state,c.getLevel(),c.getClickedPos()))return null;}return state.setValue(THICKNESS,thickness(c.getLevel(),c.getClickedPos(),d,!c.isSecondaryUseActive())).setValue(WATERLOGGED,c.getLevel().getFluidState(c.getClickedPos()).isSourceOfType(Fluids.WATER)).setValue(ATTACHED,start(state,c.getLevel(),c.getClickedPos()));}
    @Override public BlockState updateShape(BlockState s,LevelReader level,net.minecraft.world.level.ScheduledTickAccess ticks,BlockPos pos,Direction side,BlockPos next,BlockState neighbor,RandomSource random){if(s.getValue(WATERLOGGED))ticks.scheduleTick(pos,Fluids.WATER,Fluids.WATER.getTickDelay(level));if(side.getAxis()!=Direction.Axis.Y)return s;Direction d=s.getValue(TIP_DIRECTION);if(d==Direction.DOWN&&ticks.getBlockTicks().hasScheduledTick(pos,this))return s;if(side==d.getOpposite()&&!canSurvive(s,level,pos)){ticks.scheduleTick(pos,this,d==Direction.DOWN?2:1);return s;}return s.setValue(THICKNESS,thickness(level,pos,d,s.getValue(THICKNESS)==SpeleothemThickness.TIP_MERGE));}
    @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return switch(s.getValue(THICKNESS)){case TIP_MERGE->MERGED;case TIP->s.getValue(TIP_DIRECTION)==Direction.UP?UP_TIP:DOWN_TIP;case FRUSTUM->FRUSTUM;case MIDDLE->MIDDLE;case BASE->BASE;};}
    @Override public FluidState getFluidState(BlockState s){return s.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(s);}
    @Override public void tick(BlockState s,ServerLevel level,BlockPos pos,RandomSource random){if(s.getValue(TIP_DIRECTION)==Direction.UP){if(!canSurvive(s,level,pos))level.destroyBlock(pos,true);}else fall(level,pos);}
    private void fall(ServerLevel level,BlockPos top){BlockPos p=top;while(level.hasChunkAt(p)){BlockState s=level.getBlockState(p);if(!same(s,Direction.DOWN))break;FallingBlockEntity falling=FallingBlockEntity.fall(level,p,s);if(s.getValue(THICKNESS)==SpeleothemThickness.TIP||s.getValue(THICKNESS)==SpeleothemThickness.TIP_MERGE){falling.setHurtsEntities(Math.max(1+top.getY()-p.getY(),6),40);break;}p=p.below();}}
    public boolean wouldMelt(LevelReader level,BlockPos pos){return level.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.WATER_EVAPORATES,pos)||level.getBrightness(LightLayer.BLOCK,pos)>4||level.getBlockState(pos.below()).is(Blocks.MAGMA_BLOCK)||level.getBlockState(pos.below(2)).is(Blocks.MAGMA_BLOCK);}
    public void tryGrow(ServerLevel level,BlockPos top){BlockState root=level.getBlockState(top);if(!same(root,Direction.DOWN)||!start(root,level,top)||!level.getBlockState(top.above()).is(Blocks.PACKED_ICE)||wouldMelt(level,top))return;BlockPos tip=top;for(int i=0;i<4;i++){BlockState s=level.getBlockState(tip);if(!same(s,Direction.DOWN))return;if(s.getValue(THICKNESS)==SpeleothemThickness.TIP){if(!s.getValue(WATERLOGGED)&&level.isEmptyBlock(tip.below())&&level.getFluidState(tip.below()).isEmpty())level.setBlockAndUpdate(tip.below(),defaultBlockState().setValue(TIP_DIRECTION,Direction.DOWN));return;}tip=tip.below();}}
    @Override public void randomTick(BlockState s,ServerLevel level,BlockPos pos,RandomSource random){if(!start(s,level,pos)&&wouldMelt(level,pos)){if(s.getValue(TIP_DIRECTION)==Direction.DOWN&&(s.getValue(THICKNESS)!=SpeleothemThickness.TIP&&s.getValue(THICKNESS)!=SpeleothemThickness.TIP_MERGE||level.isEmptyBlock(pos.below())))fall(level,pos);else level.destroyBlock(pos,true);}else if(random.nextFloat()<0.011377778F)tryGrow(level,pos);}
    @Override public void animateTick(BlockState s,Level level,BlockPos pos,RandomSource random){if(s.getValue(TIP_DIRECTION)==Direction.DOWN&&s.getValue(THICKNESS)==SpeleothemThickness.TIP&&!s.getValue(WATERLOGGED)&&random.nextFloat()<=0.02F)level.addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST,Blocks.SNOW.defaultBlockState()),pos.getX()+0.5,pos.getY()+0.25,pos.getZ()+0.5,0,0,0);}
    @Override public void fallOn(Level level,BlockState s,BlockPos pos,Entity entity,double distance){if(s.getValue(TIP_DIRECTION)==Direction.UP&&s.getValue(THICKNESS)==SpeleothemThickness.TIP)entity.causeFallDamage(distance+2.5F,2,level.damageSources().stalagmite());else super.fallOn(level,s,pos,entity,distance);}
    @Override public void onProjectileHit(Level level,BlockState s,BlockHitResult hit,Projectile projectile){if(!level.isClientSide()&&projectile instanceof ThrownTrident&&projectile.getDeltaMovement().length()>0.6&&projectile.mayInteract((ServerLevel)level,hit.getBlockPos()))level.destroyBlock(hit.getBlockPos(),true);}
    @Override public DamageSource getFallDamageSource(Entity entity){return entity.damageSources().fallingStalactite(entity);}
    @Override public void onBrokenAfterFall(Level level,BlockPos pos,FallingBlockEntity entity){if(!entity.isSilent())level.playSound(null,pos,GameplayContent.soundEvent("block.icicle.land"),net.minecraft.sounds.SoundSource.BLOCKS,2,level.getRandom().nextFloat()*0.1F+0.9F);}
}
