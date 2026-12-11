package com.smartstreamlabs.deepfreeze.probe;

import com.google.gson.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.registries.ForgeRegistries;
import java.nio.file.*;

/** Saves genuine registered chest states using update flag 2, no production hooks. */
final class CopperSaveProbe {
    CopperSaveProbe(){MinecraftForge.EVENT_BUS.addListener(this::commands);}
    private void commands(RegisterCommandsEvent event){
        event.getDispatcher().register(Commands.literal("df_copper_fixture").requires(s->s.hasPermission(4)).executes(c->{
            var level=c.getSource().getLevel();String namespace=ForgeRegistries.BLOCKS.getKeys().contains(new ResourceLocation("minecraft","waxed_oxidized_copper_chest"))?"minecraft":"deepfreeze_backport";
            var block=ForgeRegistries.BLOCKS.getValue(new ResourceLocation(namespace,"waxed_oxidized_copper_chest"));
            for(int i=0;i<2;i++){
                var p=new BlockPos(30+i,200,8);
                level.setBlock(p,block.defaultBlockState().setValue(ChestBlock.FACING,net.minecraft.core.Direction.NORTH).setValue(ChestBlock.TYPE,i==0?ChestType.LEFT:ChestType.RIGHT),2);
                ((ChestBlockEntity)level.getBlockEntity(p)).setItem(0,new ItemStack(Items.DIAMOND,31+i));
            }
            return 1;
        }));
        event.getDispatcher().register(Commands.literal("df_copper_audit").requires(s->s.hasPermission(4)).executes(c->{try{
            var level=c.getSource().getLevel();JsonObject root=new JsonObject();JsonArray blocks=new JsonArray();
            for(int i=0;i<10;i++){
                BlockPos p=i<8?new BlockPos(2+i*3,200,2):new BlockPos(30+i-8,200,8);
                JsonObject row=new JsonObject();row.addProperty("state",level.getBlockState(p).toString());
                var entity=level.getBlockEntity(p);row.addProperty("nbt",entity==null?"null":entity.saveWithFullMetadata().toString());blocks.add(row);
            }
            root.add("blocks",blocks);JsonArray registrations=new JsonArray();
            for(var id:ForgeRegistries.BLOCKS.getKeys())if(id.getPath().endsWith("copper_chest"))registrations.add(id.toString());root.add("copper_registrations",registrations);
            Files.writeString(Path.of("copper-save-audit.json"),new GsonBuilder().setPrettyPrinting().create().toJson(root));return 1;
        }catch(Exception e){throw new RuntimeException(e);}}));
    }
}
