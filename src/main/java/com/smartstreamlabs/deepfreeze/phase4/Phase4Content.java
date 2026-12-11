package com.smartstreamlabs.deepfreeze.phase4;

import com.smartstreamlabs.deepfreeze.registry.CanonicalRegistries;

import com.google.gson.JsonParser;
import com.smartstreamlabs.deepfreeze.gameplay.GameplayContent;
import com.smartstreamlabs.deepfreeze.forge.DeepFreezeBackport;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;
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
    public static final DeferredRegister<net.minecraft.world.level.gameevent.GameEvent> GAME_EVENTS=DeferredRegister.create(Registries.GAME_EVENT,"minecraft");
    public static final RegistryObject<net.minecraft.world.level.gameevent.GameEvent> BOUNCE=CanonicalRegistries.register(GAME_EVENTS,"bounce",()->new net.minecraft.world.level.gameevent.GameEvent("minecraft:bounce",16));
    // Legacy rule spelling follows the 1.20 command API; the source default is true.
    public static final net.minecraft.world.level.GameRules.Key<net.minecraft.world.level.GameRules.BooleanValue> TNT_EXPLODES=net.minecraft.world.level.GameRules.register("tntExplodes",net.minecraft.world.level.GameRules.Category.MISC,net.minecraft.world.level.GameRules.BooleanValue.create(true));
    public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,"minecraft");
    public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,"minecraft");
    public static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(ForgeRegistries.SOUND_EVENTS,"minecraft");
    public static final DeferredRegister<EntityType<?>> ENTITIES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,"minecraft");
    public static final DeferredRegister<Attribute> ATTRIBUTES=DeferredRegister.create(ForgeRegistries.ATTRIBUTES,"minecraft");
    public static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES=DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES,"minecraft");
    public static final RegistryObject<Attribute> BOUNCINESS=CanonicalRegistries.register(ATTRIBUTES,"bounciness",()->new RangedAttribute("attribute.name.bounciness",0,0,1).setSyncable(true));
    public static final RegistryObject<Attribute> FRICTION=CanonicalRegistries.register(ATTRIBUTES,"friction_modifier",()->new RangedAttribute("attribute.name.friction_modifier",1,0,2048).setSyncable(true));
    public static final RegistryObject<Attribute> AIR_DRAG=CanonicalRegistries.register(ATTRIBUTES,"air_drag_modifier",()->new RangedAttribute("attribute.name.air_drag_modifier",1,0,2048).setSyncable(true));
    public static final RegistryObject<Attribute> EXPLOSION_RESISTANCE=CanonicalRegistries.register(ATTRIBUTES,"explosion_knockback_resistance",()->new RangedAttribute("attribute.name.explosion_knockback_resistance",0,0,1).setSyncable(true));
    public static final RegistryObject<SimpleParticleType> GOO=CanonicalRegistries.register(PARTICLES,"sulfur_cube_goo",()->new SimpleParticleType(false));
    public static final ResourceKey<DamageType> HOT_DAMAGE=ResourceKey.create(Registries.DAMAGE_TYPE,new net.minecraft.resources.ResourceLocation("minecraft","sulfur_cube_hot"));
    private static final Map<String,RegistryObject<SoundEvent>> SOUND_MAP=new LinkedHashMap<>();
    static {
        try(var in=Phase4Content.class.getResourceAsStream("/data/"+MOD+"/phase4_sounds.json")){
            if(in==null)throw new IOException("Missing verified sound plan");
            for(var value:JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray()){
                String key=value.getAsString();SOUND_MAP.put(key,CanonicalRegistries.register(SOUNDS,key,()->SoundEvent.createVariableRangeEvent(new net.minecraft.resources.ResourceLocation("minecraft",key))));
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
    public static final RegistryObject<Block> CHISELED_SOULSHALE=CanonicalRegistries.register(BLOCKS,"chiseled_soulshale",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_STEM).strength(2,6).sound(blockSounds("chiseled_soulshale"))));
    public static final RegistryObject<Item> SOULSHALE_ITEM=CanonicalRegistries.register(ITEMS,"chiseled_soulshale",()->new BlockItem(CHISELED_SOULSHALE.get(),new Item.Properties()));
    public static final RegistryObject<Item> FLURRY=CanonicalRegistries.register(ITEMS,"music_disc_flurry",()->new RecordItem(7,()->sound("music_disc.flurry"),new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON),3080));
    public static final RegistryObject<EntityType<SulfurCube>> SULFUR_CUBE=CanonicalRegistries.register(ENTITIES,"sulfur_cube",()->EntityType.Builder.of(SulfurCube::new,MobCategory.MONSTER).sized(.49F,.49F).clientTrackingRange(10).build("minecraft:sulfur_cube"));
    public static final RegistryObject<Item> SULFUR_EGG=CanonicalRegistries.register(ITEMS,"sulfur_cube_spawn_egg",()->new net.minecraftforge.common.ForgeSpawnEggItem(SULFUR_CUBE,0xF5C93D,0x706822,new Item.Properties()));
    public static final RegistryObject<Item> SULFUR_BUCKET=CanonicalRegistries.register(ITEMS,"sulfur_cube_bucket",()->new SulfurBucketItem(new Item.Properties().stacksTo(1)));
    public static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS=DeferredRegister.create(ForgeRegistries.MENU_TYPES,MOD);
    public static final RegistryObject<net.minecraft.world.inventory.MenuType<JukeboxPlaylistMenu>> PLAYLIST_MENU=MENUS.register("jukebox_playlist",()->net.minecraftforge.common.extensions.IForgeMenuType.create((id,inventory,buffer)->new JukeboxPlaylistMenu(id,inventory)));
    public static void register(IEventBus bus){GAME_EVENTS.register(bus);BLOCKS.register(bus);ITEMS.register(bus);SOUNDS.register(bus);ENTITIES.register(bus);ATTRIBUTES.register(bus);PARTICLES.register(bus);MENUS.register(bus);bus.addListener((net.minecraftforge.event.entity.EntityAttributeCreationEvent e)->e.put(SULFUR_CUBE.get(),SulfurCube.attributes().build()));bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent e)->e.enqueueWork(ReleaseSetup::run));bus.addListener((net.minecraftforge.event.entity.SpawnPlacementRegisterEvent e)->e.register(SULFUR_CUBE.get(),SpawnPlacements.Type.ON_GROUND,net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,level,reason,pos,random)->true,net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation.REPLACE));MinecraftForge.EVENT_BUS.register(PlaylistHooks.class);MinecraftForge.EVENT_BUS.register(ReleaseLoot.class);MinecraftForge.EVENT_BUS.register(IceInteractions.class);MinecraftForge.EVENT_BUS.register(SulfurDispensers.class);MinecraftForge.EVENT_BUS.register(PlayerMotion.class);}
    private Phase4Content(){}
}
