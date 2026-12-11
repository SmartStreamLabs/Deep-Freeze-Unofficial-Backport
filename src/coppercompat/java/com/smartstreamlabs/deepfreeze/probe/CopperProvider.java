package com.smartstreamlabs.deepfreeze.probe;

import com.google.gson.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import java.nio.file.*;
import java.util.*;

/** Isolated server-only stand-in provider to test IDs, not substitute artwork/content. */
@Mod("df_copper_provider")
public final class CopperProvider {
    static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,"minecraft");
    static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,"minecraft");
    static final DeferredRegister<BlockEntityType<?>> TYPES=DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES,"minecraft");
    static final DeferredRegister<Block> FOREIGN=DeferredRegister.create(ForgeRegistries.BLOCKS,"df_copper_provider");
    static final List<RegistryObject<ProviderChest>> CHESTS=new ArrayList<>();
    static {for(String wax:List.of("","waxed_"))for(String age:List.of("","exposed_","weathered_","oxidized_")){
        String path=wax+age+"copper_chest";var ref=BLOCKS.register(path,ProviderChest::new);CHESTS.add(ref);ITEMS.register(path,()->new BlockItem(ref.get(),new Item.Properties()));
    } CHESTS.add(FOREIGN.register("foreign_chest",ProviderChest::new));}
    static final RegistryObject<BlockEntityType<ProviderEntity>> TYPE=TYPES.register("copper_chest",()->BlockEntityType.Builder.of(ProviderEntity::new,CHESTS.stream().map(RegistryObject::get).toArray(Block[]::new)).build(null));
    public CopperProvider(){var bus=FMLJavaModLoadingContext.get().getModEventBus();BLOCKS.register(bus);ITEMS.register(bus);TYPES.register(bus);FOREIGN.register(bus);MinecraftForge.EVENT_BUS.addListener(this::commands);}
    static final class ProviderChest extends ChestBlock {
        ProviderChest(){super(BlockBehaviour.Properties.copy(Blocks.CHEST),()->CopperProvider.TYPE.get());}
        @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new ProviderEntity(pos,state);}
    }
    static final class ProviderEntity extends ChestBlockEntity {
        ProviderEntity(BlockPos pos,BlockState state){super(TYPE.get(),pos,state);}
    }
    void commands(RegisterCommandsEvent event){event.getDispatcher().register(Commands.literal("df_provider_test").requires(s->s.hasPermission(4)).executes(c->{try{
        var level=c.getSource().getLevel();JsonArray results=new JsonArray();int x=0;
        for(var ref:CHESTS){
            if(ForgeRegistries.BLOCKS.getValue(ref.getId())!=ref.get())throw new AssertionError("Provider block alias hijacked "+ref.getId());
            if(ref.getId().getNamespace().equals("minecraft")&&ForgeRegistries.ITEMS.getValue(ref.getId())!=ref.get().asItem())throw new AssertionError("Provider item hijacked");
            var pos=new BlockPos(2+x++*3,200,12);level.setBlock(pos,Blocks.JUKEBOX.defaultBlockState(),3);level.setBlock(pos.above(),ref.get().defaultBlockState(),3);
            boolean enabled=level.getBlockState(pos).getValues().entrySet().stream().anyMatch(e->e.getKey().getName().equals("playlist_mode")&&e.getValue().equals(true));
            if(!enabled)throw new AssertionError("Optional/native container not eligible "+ref.getId());
            var chest=(ChestBlockEntity)level.getBlockEntity(pos.above());chest.setItem(0,new ItemStack(Items.MUSIC_DISC_CAT));
            var saved=chest.saveWithFullMetadata();var loaded=BlockEntity.loadStatic(pos.above(),ref.get().defaultBlockState(),saved);
            if(!(loaded instanceof ProviderEntity entity)||!entity.getItem(0).is(Items.MUSIC_DISC_CAT))throw new AssertionError("Provider BE redirected");
            results.add(ref.getId().toString());
        }
        Files.writeString(Path.of("copper-provider-results.json"),new GsonBuilder().setPrettyPrinting().create().toJson(results));return results.size();
    }catch(Exception e){throw new RuntimeException(e);}}));}
}
