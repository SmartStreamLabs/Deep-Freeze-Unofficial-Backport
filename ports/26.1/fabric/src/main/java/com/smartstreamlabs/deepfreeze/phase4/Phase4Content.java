package com.smartstreamlabs.deepfreeze.phase4;
import com.smartstreamlabs.deepfreeze.fabric.FabricRegister;

import com.smartstreamlabs.deepfreeze.registry.RegistryObject;
import com.smartstreamlabs.deepfreeze.registry.CanonicalRegistries;

import com.google.gson.JsonParser;
import com.smartstreamlabs.deepfreeze.gameplay.GameplayContent;
import com.smartstreamlabs.deepfreeze.forge.DeepFreezeBackport;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Final-release content uses canonical IDs with explicit legacy save migration. */
public final class Phase4Content {
    public static final String MOD=GameplayContent.MOD;
    public static final FabricRegister<com.mojang.serialization.MapCodec<? extends net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect>> ENCHANTMENT_EFFECTS=FabricRegister.create(Registries.ENCHANTMENT_LOCATION_BASED_EFFECT_TYPE,MOD);
    static{ENCHANTMENT_EFFECTS.register("frost_walker",()->FrostWalkerEffect.CODEC);}
    public static final FabricRegister<net.minecraft.world.level.gameevent.GameEvent> GAME_EVENTS=FabricRegister.create(Registries.GAME_EVENT,"minecraft");
    public static final RegistryObject<net.minecraft.world.level.gameevent.GameEvent> BOUNCE=CanonicalRegistries.register(GAME_EVENTS,"bounce",()->new net.minecraft.world.level.gameevent.GameEvent(16));
    // Legacy rule spelling follows the 1.20 command API; the source default is true.
    public static final net.minecraft.world.level.gamerules.GameRule<Boolean> TNT_EXPLODES=net.minecraft.world.level.gamerules.GameRules.TNT_EXPLODES;
    public static final FabricRegister<Block> BLOCKS=FabricRegister.create(net.minecraft.core.registries.BuiltInRegistries.BLOCK,"minecraft");
    public static final FabricRegister<Item> ITEMS=FabricRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM,"minecraft");
    public static final FabricRegister<SoundEvent> SOUNDS=FabricRegister.create(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT,"minecraft");
    public static final FabricRegister<EntityType<?>> ENTITIES=FabricRegister.create(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE,"minecraft");
    public static final FabricRegister<Attribute> ATTRIBUTES=FabricRegister.create(net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE,"minecraft");
    public static final FabricRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES=FabricRegister.create(net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE,"minecraft");
    public static final RegistryObject<Attribute> BOUNCINESS=CanonicalRegistries.register(ATTRIBUTES,"bounciness",()->new RangedAttribute("attribute.name.bounciness",0,0,1).setSyncable(true));
    public static final RegistryObject<Attribute> FRICTION=CanonicalRegistries.register(ATTRIBUTES,"friction_modifier",()->new RangedAttribute("attribute.name.friction_modifier",1,0,2048).setSyncable(true));
    public static final RegistryObject<Attribute> AIR_DRAG=CanonicalRegistries.register(ATTRIBUTES,"air_drag_modifier",()->new RangedAttribute("attribute.name.air_drag_modifier",1,0,2048).setSyncable(true));
    public static final RegistryObject<Attribute> EXPLOSION_RESISTANCE=CanonicalRegistries.nativeEntry(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE);
    public static final RegistryObject<SimpleParticleType> GOO=CanonicalRegistries.register(PARTICLES,"sulfur_cube_goo",()->new SimpleParticleType(false));
    public static final ResourceKey<DamageType> HOT_DAMAGE=ResourceKey.create(Registries.DAMAGE_TYPE,net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft","sulfur_cube_hot"));
    private static final Map<String,RegistryObject<SoundEvent>> SOUND_MAP=new LinkedHashMap<>();
    static {
        try(var in=Phase4Content.class.getResourceAsStream("/data/"+MOD+"/phase4_sounds.json")){
            if(in==null)throw new IOException("Missing verified sound plan");
            for(var value:JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray()){
                String key=value.getAsString();SOUND_MAP.put(key,CanonicalRegistries.register(SOUNDS,key,()->SoundEvent.createVariableRangeEvent(net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft",key))));
            }
        }catch(IOException e){throw new ExceptionInInitializerError(e);}
    }
    public static SoundEvent sound(String id){return SOUND_MAP.get(id).get();}
    public static List<String> soundIds(){return List.copyOf(SOUND_MAP.keySet());}
    public static SoundType blockSounds(String key){return new SoundType(1,1,net.minecraft.sounds.SoundEvents.STONE_BREAK,net.minecraft.sounds.SoundEvents.STONE_STEP,net.minecraft.sounds.SoundEvents.STONE_PLACE,net.minecraft.sounds.SoundEvents.STONE_HIT,net.minecraft.sounds.SoundEvents.STONE_FALL){
        @Override public SoundEvent getBreakSound(){return sound("block."+key+".break");}
        @Override public SoundEvent getStepSound(){return sound("block."+key+".step");}
        @Override public SoundEvent getPlaceSound(){return sound("block."+key+".place");}
        @Override public SoundEvent getHitSound(){return sound("block."+key+".hit");}
        @Override public SoundEvent getFallSound(){return sound("block."+key+".fall");}
    };}
    public static final RegistryObject<Block> CHISELED_SOULSHALE=CanonicalRegistries.register(BLOCKS,"chiseled_soulshale",()->new Block(com.smartstreamlabs.deepfreeze.registry.RegistryProperties.block().mapColor(MapColor.WARPED_STEM).strength(2,6).sound(blockSounds("chiseled_soulshale"))));
    public static final RegistryObject<Item> SOULSHALE_ITEM=CanonicalRegistries.register(ITEMS,"chiseled_soulshale",()->new BlockItem(CHISELED_SOULSHALE.get(),com.smartstreamlabs.deepfreeze.registry.RegistryProperties.item()));
    public static final RegistryObject<Item> FLURRY=CanonicalRegistries.register(ITEMS,"music_disc_flurry",()->new Item(com.smartstreamlabs.deepfreeze.registry.RegistryProperties.item().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG,net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft","flurry")))));
    public static final RegistryObject<EntityType<SulfurCube>> SULFUR_CUBE=CanonicalRegistries.register(ENTITIES,"sulfur_cube",()->EntityType.Builder.of(SulfurCube::new,MobCategory.MONSTER).sized(.49F,.49F).clientTrackingRange(10).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,net.minecraft.resources.Identifier.parse("minecraft:sulfur_cube"))));
    public static final RegistryObject<Item> SULFUR_EGG=CanonicalRegistries.register(ITEMS,"sulfur_cube_spawn_egg",()->new SpawnEggItem(com.smartstreamlabs.deepfreeze.registry.RegistryProperties.item().spawnEgg(SULFUR_CUBE.get())));
    public static final RegistryObject<Item> SULFUR_BUCKET=CanonicalRegistries.register(ITEMS,"sulfur_cube_bucket",()->new SulfurBucketItem(com.smartstreamlabs.deepfreeze.registry.RegistryProperties.item().stacksTo(1)));
    public static final FabricRegister<net.minecraft.world.inventory.MenuType<?>> MENUS=FabricRegister.create(net.minecraft.core.registries.BuiltInRegistries.MENU,MOD);
    public static final RegistryObject<net.minecraft.world.inventory.MenuType<JukeboxPlaylistMenu>> PLAYLIST_MENU=RegistryObject.wrap(MENUS.register("jukebox_playlist",()->new net.minecraft.world.inventory.MenuType<>(JukeboxPlaylistMenu::new,net.minecraft.world.flag.FeatureFlags.VANILLA_SET)));
    public static void register(){
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry.register(SULFUR_CUBE.get(),SulfurCube.attributes());
        SpawnPlacements.register(SULFUR_CUBE.get(),SpawnPlacementTypes.ON_GROUND,net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,level,reason,pos,random)->true);
        ReleaseSetup.run(); ReleaseLoot.install(); SulfurDispensers.install(); PlayerMotion.install();
    }
    private Phase4Content(){}
}
