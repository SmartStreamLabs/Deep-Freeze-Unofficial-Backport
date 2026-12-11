package com.smartstreamlabs.deepfreeze.registry;
import net.minecraft.resources.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.util.function.Supplier;
/** Supplies the required native property ID while retaining existing factories. */
public final class RegistryProperties {
 private static final ThreadLocal<Identifier> CURRENT=new ThreadLocal<>();
 private RegistryProperties(){}
 public static <T> T create(Identifier id,Supplier<? extends T> factory){
  Identifier previous=CURRENT.get();CURRENT.set(id);
  try{return factory.get();}finally{if(previous==null)CURRENT.remove();else CURRENT.set(previous);}
 }
 private static Identifier id(){Identifier id=CURRENT.get();if(id==null)throw new IllegalStateException("Registered properties require their canonical ID");return id;}
 public static Item.Properties item(){return new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id()));}
 public static BlockBehaviour.Properties block(){return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK,id()));}
 public static BlockBehaviour.Properties copyBlock(Block block){return BlockBehaviour.Properties.ofFullCopy(block).setId(ResourceKey.create(Registries.BLOCK,id()));}
}
