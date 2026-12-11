package com.smartstreamlabs.deepfreeze.gameplay;

import com.smartstreamlabs.deepfreeze.registry.CanonicalRegistries;

import com.smartstreamlabs.deepfreeze.common.DecorativeBlocks;
import com.smartstreamlabs.deepfreeze.forge.DeepFreezeBackport;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.core.Position;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.*;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.*;
import java.util.*;

/** Official content uses verified vanilla IDs; technical adapters retain the mod namespace. */
public final class GameplayContent {
    public static final String MOD=DecorativeBlocks.MOD_ID;
    public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,"minecraft");
    public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,"minecraft");
    public static final DeferredRegister<EntityType<?>> ENTITIES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,"minecraft");
    public static final DeferredRegister<MobEffect> EFFECTS=DeferredRegister.create(ForgeRegistries.MOB_EFFECTS,"minecraft");
    public static final DeferredRegister<Potion> POTIONS=DeferredRegister.create(ForgeRegistries.POTIONS,"minecraft");
    public static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES=DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES,"minecraft");
    public static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(ForgeRegistries.SOUND_EVENTS,"minecraft");
    public static final DeferredRegister<com.mojang.serialization.Codec<? extends net.minecraftforge.common.world.BiomeModifier>> BIOME_CODECS=DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS,MOD);
    public static final RegistryObject<com.mojang.serialization.Codec<FrostbiteSpawns>> SPAWN_CODEC=BIOME_CODECS.register("frostbite_spawns",()->com.mojang.serialization.Codec.unit(FrostbiteSpawns.INSTANCE));
    private static final Map<String,RegistryObject<SoundEvent>> SOUND_MAP=new LinkedHashMap<>();
    static {
        for(String name:List.of("entity.frostbite.ambient","entity.frostbite.hurt","entity.frostbite.death","entity.frostbite.step","entity.frostbite.throw","entity.frostbite.converted_to_zombie","entity.zombie.converted_to_frostbite","entity.ice_ball.throw","entity.ice_ball.break","event.mob_effect.freezing","block.ice_crystal.ambient","block.icicle.land","block.brittle_ice.crack"))sound(name);
        for(String material:List.of("brittle_ice","ice_crystal","icicle","packed_ice"))for(String action:List.of("break","step","place","hit","fall"))sound("block."+material+"."+action);
        sound("music.overworld.sulfur_caves");sound("entity.drowned.converted_to_zombie");
    }
    private static void sound(String name){SOUND_MAP.put(name,CanonicalRegistries.register(SOUNDS,name,()->SoundEvent.createVariableRangeEvent(new net.minecraft.resources.ResourceLocation("minecraft",name))));}
    public static SoundEvent soundEvent(String name){return SOUND_MAP.get(name).get();}
    public static SoundType sounds(String name){return new SoundType(1,1,net.minecraft.sounds.SoundEvents.GLASS_BREAK,net.minecraft.sounds.SoundEvents.GLASS_STEP,net.minecraft.sounds.SoundEvents.GLASS_PLACE,net.minecraft.sounds.SoundEvents.GLASS_HIT,net.minecraft.sounds.SoundEvents.GLASS_FALL){
        @Override public SoundEvent getBreakSound(){return soundEvent("block."+name+".break");}
        @Override public SoundEvent getStepSound(){return soundEvent("block."+name+".step");}
        @Override public SoundEvent getPlaceSound(){return soundEvent("block."+name+".place");}
        @Override public SoundEvent getHitSound(){return soundEvent("block."+name+".hit");}
        @Override public SoundEvent getFallSound(){return soundEvent("block."+name+".fall");}
    };}

    public static final RegistryObject<MobEffect> FREEZING=CanonicalRegistries.register(EFFECTS,"freezing",FreezingEffect::new);
    public static final RegistryObject<Potion> FREEZING_POTION=CanonicalRegistries.register(POTIONS,"freezing",()->new Potion("freezing",new MobEffectInstance(FREEZING.get(),900)));
    public static final RegistryObject<Potion> LONG_FREEZING=CanonicalRegistries.register(POTIONS,"long_freezing",()->new Potion("freezing",new MobEffectInstance(FREEZING.get(),1800)));
    public static final RegistryObject<SimpleParticleType> FREEZING_PARTICLE=CanonicalRegistries.register(PARTICLES,"freezing",()->new SimpleParticleType(false));
    public static final RegistryObject<EntityType<Frostbite>> FROSTBITE=CanonicalRegistries.register(ENTITIES,"frostbite",()->EntityType.Builder.of(Frostbite::new,MobCategory.MONSTER).sized(0.6F,1.95F).clientTrackingRange(8).build("minecraft:frostbite"));
    public static final RegistryObject<EntityType<IceBall>> ICE_BALL_ENTITY=CanonicalRegistries.register(ENTITIES,"ice_ball",()->EntityType.Builder.<IceBall>of(IceBall::new,MobCategory.MISC).sized(0.25F,0.25F).clientTrackingRange(4).updateInterval(10).build("minecraft:ice_ball"));
    public static final RegistryObject<Item> ICE_BALL=CanonicalRegistries.register(ITEMS,"ice_ball",()->new IceBallItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> FROSTBITE_EGG=CanonicalRegistries.register(ITEMS,"frostbite_spawn_egg",()->new ForgeSpawnEggItem(FROSTBITE,0x718D94,0xD4ECF3,new Item.Properties()));
    public static final RegistryObject<Block> BRITTLE_ICE=CanonicalRegistries.register(BLOCKS,"brittle_ice",()->new BrittleIceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.5F).friction(0.98F).noOcclusion().instrument(NoteBlockInstrument.CHIME).sound(sounds("brittle_ice")).isValidSpawn((s,l,p,t)->t==EntityType.POLAR_BEAR).isRedstoneConductor((s,l,p)->false).pushReaction(PushReaction.DESTROY)));
    // Final 26.4: crystal emission is 4 in all 12 states; all 40 icicle
    // states emit 0. Neither block uses emissive/fullbright rendering.
    public static final RegistryObject<Block> ICE_CRYSTAL=CanonicalRegistries.register(BLOCKS,"ice_crystal",()->new IceCrystalBlock(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.5F).lightLevel(s->4).emissiveRendering((s,l,p)->false).noOcclusion().instrument(NoteBlockInstrument.CHIME).sound(sounds("ice_crystal")).isRedstoneConductor((s,l,p)->false).pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<Block> ICICLE=CanonicalRegistries.register(BLOCKS,"icicle",()->new IcicleBlock(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).forceSolidOn().strength(0.5F).lightLevel(s->0).emissiveRendering((s,l,p)->false).noOcclusion().dynamicShape().randomTicks().instrument(NoteBlockInstrument.CHIME).sound(sounds("icicle")).isRedstoneConductor((s,l,p)->false).pushReaction(PushReaction.DESTROY)));
    static {
        for(var block:List.of(BRITTLE_ICE,ICE_CRYSTAL,ICICLE))CanonicalRegistries.register(ITEMS,block.getId().getPath(),()->new BlockItem(block.get(),new Item.Properties()));
    }
    public static void register(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);EFFECTS.register(bus);POTIONS.register(bus);PARTICLES.register(bus);SOUNDS.register(bus);BIOME_CODECS.register(bus);bus.addListener(GameplayContent::attributes);bus.addListener(GameplayContent::placements);bus.addListener(GameplayContent::setup);MinecraftForge.EVENT_BUS.register(GameplayEvents.class);}
    private static void attributes(EntityAttributeCreationEvent e){e.put(FROSTBITE.get(),Frostbite.attributes().build());}
    private static void placements(SpawnPlacementRegisterEvent e){e.register(FROSTBITE.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Frostbite::checkSpawn,SpawnPlacementRegisterEvent.Operation.REPLACE);}
    private static void setup(FMLCommonSetupEvent e){e.enqueueWork(()->{
        BrewingRecipeRegistry.addRecipe(new FreezingBrewing());
        DispenserBlock.registerBehavior(ICE_BALL.get(),new AbstractProjectileDispenseBehavior(){
            protected Projectile getProjectile(Level level,Position pos,ItemStack stack){IceBall ball=new IceBall(level,pos.x(),pos.y(),pos.z());ball.setItem(stack);return ball;}
        });
        ConversionSync.register();
    });}
    private GameplayContent(){}
}
