package com.smartstreamlabs.deepfreeze.registry;

import com.mojang.serialization.*;
import net.minecraft.nbt.*;
import net.minecraft.world.level.storage.*;
import java.util.stream.Stream;

/** 26.1 storage adapter retaining the existing root-level mod NBT keys. */
public final class NativeSaveAccess {
 private NativeSaveAccess(){}
 public static final MapCodec<CompoundTag> ROOT=new MapCodec<>() {
  @Override public <T> DataResult<CompoundTag> decode(DynamicOps<T> ops,MapLike<T> input){
   return CompoundTag.CODEC.parse(ops,ops.createMap(input.entries()));
  }
  @Override public <T> RecordBuilder<T> encode(CompoundTag tag,DynamicOps<T> ops,RecordBuilder<T> output){
   var encoded=CompoundTag.CODEC.encodeStart(ops,tag).flatMap(ops::getMap);
   encoded.result().ifPresent(map->map.entries().forEach(entry->output.add(entry.getFirst(),entry.getSecond())));
   return output.withErrorsFrom(encoded);
  }
  @Override public <T> Stream<T> keys(DynamicOps<T> ops){return Stream.empty();}
 };
 public static CompoundTag read(ValueInput input){return input.read(ROOT).orElseGet(CompoundTag::new);}
 public static void write(ValueOutput output,CompoundTag tag){output.store(ROOT,tag);}
 public static Tag encodeItem(net.minecraft.core.HolderLookup.Provider lookup,net.minecraft.world.item.ItemStack stack){
  return net.minecraft.world.item.ItemStack.CODEC.encodeStart(lookup.createSerializationContext(NbtOps.INSTANCE),stack).getOrThrow();
 }
 public static java.util.Optional<net.minecraft.world.item.ItemStack> decodeItem(net.minecraft.core.HolderLookup.Provider lookup,CompoundTag tag){
  return net.minecraft.world.item.ItemStack.CODEC.parse(lookup.createSerializationContext(NbtOps.INSTANCE),tag).result();
 }
 public static boolean contains(CompoundTag tag,String key,int type){
  Tag value=tag.get(key);return value!=null&&(type==99?value instanceof NumericTag:value.getId()==type);
 }
 public static ListTag list(CompoundTag tag,String key,int elementType){
  ListTag result=tag.getListOrEmpty(key);
  for(Tag value:result)if(value.getId()!=elementType)return new ListTag();
  return result;
 }
}
