package com.smartstreamlabs.deepfreeze.probe;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.registries.ForgeRegistries;

/** Disposable exhaustive saved-state fixture. Never shipped in the mod. */
final class ForwardStateProbe {
 static java.util.List<com.mojang.datafixers.util.Pair<net.minecraft.world.level.biome.Climate.ParameterPoint,net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>>> dumpPoints() throws Exception {
  var values=new java.util.ArrayList<com.mojang.datafixers.util.Pair<net.minecraft.world.level.biome.Climate.ParameterPoint,net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>>>();
  java.util.function.Consumer<com.mojang.datafixers.util.Pair<net.minecraft.world.level.biome.Climate.ParameterPoint,net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>>> output=values::add;
  net.minecraftforge.fml.util.ObfuscationReflectionHelper.findMethod(net.minecraft.world.level.biome.OverworldBiomeBuilder.class,"m_187175_",java.util.function.Consumer.class).invoke(new net.minecraft.world.level.biome.OverworldBiomeBuilder(),output);return values;
 }
 static long fit(net.minecraft.world.level.biome.Climate.ParameterPoint p,net.minecraft.world.level.biome.Climate.TargetPoint t){var ps=new net.minecraft.world.level.biome.Climate.Parameter[]{p.temperature(),p.humidity(),p.continentalness(),p.erosion(),p.depth(),p.weirdness()};long[] v={t.temperature(),t.humidity(),t.continentalness(),t.erosion(),t.depth(),t.weirdness()};long result=p.offset()*p.offset();for(int i=0;i<6;i++){long d=Math.max(0,Math.max(ps[i].min()-v[i],v[i]-ps[i].max()));result+=d*d;}return result;}
 ForwardStateProbe(){MinecraftForge.EVENT_BUS.addListener(this::commands);}
 void commands(RegisterCommandsEvent event){
  event.getDispatcher().register(Commands.literal("df_distribution_index").requires(s->s.hasPermission(4)).executes(c->{try{
   var level=c.getSource().getLevel();var source=level.getChunkSource().getGenerator().getBiomeSource();if(!(source instanceof net.minecraft.world.level.biome.MultiNoiseBiomeSource multi))return 0;
   var list=(net.minecraft.world.level.biome.Climate.ParameterList<?>)net.minecraftforge.fml.util.ObfuscationReflectionHelper.findMethod(net.minecraft.world.level.biome.MultiNoiseBiomeSource.class,"m_274409_").invoke(multi);var marker=net.minecraft.world.level.biome.Climate.Parameter.class.getField("deepfreeze$halfOpen");int marked=0,total=0;
   for(var pair:list.values()){var p=pair.getFirst();for(var axis:new net.minecraft.world.level.biome.Climate.Parameter[]{p.temperature(),p.humidity(),p.continentalness(),p.erosion(),p.depth(),p.weirdness()}){total++;if(marker.getBoolean(axis))marked++;}}
   var result=new JsonObject();result.addProperty("dimension",level.dimension().location().toString());result.addProperty("parameters",list.values().size());result.addProperty("marked_axes",marked);result.addProperty("total_axes",total);result.addProperty("unrelated_parameter_distance_at_max",new net.minecraft.world.level.biome.Climate.Parameter(0,0).distance(0));Object tree=net.minecraftforge.fml.util.ObfuscationReflectionHelper.findField(net.minecraft.world.level.biome.Climate.ParameterList.class,"f_186847_").get(list);result.addProperty("tree_class",tree.getClass().getName());var fields=new JsonArray();for(Class<?> type=tree.getClass();type!=null;type=type.getSuperclass())for(var f:type.getDeclaredFields()){if(f.getName().toLowerCase(java.util.Locale.ROOT).contains("flat")){f.setAccessible(true);Object v=f.get(tree);fields.add(f.getName()+":"+(v==null?"null":v.getClass().getName()));}}result.add("flat_fields",fields);Files.writeString(Path.of("climate-index-"+level.dimension().location().getPath()+".json"),result.toString());return 1;
  }catch(Exception e){throw new RuntimeException(e);}}));
  event.getDispatcher().register(Commands.literal("df_distribution_winner").requires(s->s.hasPermission(4)).executes(c->{try{
   var target=new net.minecraft.world.level.biome.Climate.TargetPoint(-5563,-3390,1462,1878,5847,6198);var points=dumpPoints();points.sort(java.util.Comparator.comparingLong(p->fit(p.getFirst(),target)));StringBuilder out=new StringBuilder();for(int i=0;i<8;i++)out.append(fit(points.get(i).getFirst(),target)).append(" ").append(points.get(i)).append("\n");Files.writeString(Path.of("climate-winner.txt"),out);return 1;
  }catch(Exception e){throw new RuntimeException(e);}}));
  event.getDispatcher().register(Commands.literal("df_distribution_climate").requires(s->s.hasPermission(4)).executes(c->{try{
   var level=c.getSource().getLevel();var sampler=level.getChunkSource().randomState().sampler();var source=level.getChunkSource().getGenerator().getBiomeSource();StringBuilder out=new StringBuilder();int count=0;
   for(String line:Files.readAllLines(Path.of("climate-positions.csv"))){String[] values=line.split(",");int x=Integer.parseInt(values[0])>>2,y=Integer.parseInt(values[1])>>2,z=Integer.parseInt(values[2])>>2;var target=sampler.sample(x,y,z);out.append(line).append(",").append(source.getNoiseBiome(x,y,z,sampler).unwrapKey().orElseThrow().location()).append(",").append(target.temperature()).append(",").append(target.humidity()).append(",").append(target.continentalness()).append(",").append(target.erosion()).append(",").append(target.depth()).append(",").append(target.weirdness()).append("\n");count++;}
   Files.writeString(Path.of("climate-results.csv"),out);return count;
  }catch(Exception e){throw new RuntimeException(e);}}));
  event.getDispatcher().register(Commands.literal("df_forward_capture").requires(s->s.hasPermission(4)).executes(c->{try{
   var level=c.getSource().getLevel();net.minecraft.world.item.ItemStack adult=null,baby=null;
   for(var entity:level.getAllEntities())if(entity instanceof net.minecraft.world.entity.animal.Bucketable bucket){
    if(entity.getTags().contains("cold")){adult=bucket.getBucketItemStack();bucket.saveToBucketTag(adult);}
    if(entity.getTags().contains("cube_baby")){baby=bucket.getBucketItemStack();bucket.saveToBucketTag(baby);}
   }
   if(adult==null||baby==null)throw new IllegalStateException("Source cubes not loaded");
   var chest=(net.minecraft.world.level.block.entity.ChestBlockEntity)level.getBlockEntity(new BlockPos(8,200,12));chest.setItem(9,adult);chest.setItem(11,baby);chest.setChanged();
   var uuid=java.util.UUID.nameUUIDFromBytes("OfflinePlayer:ForwardQA".getBytes(java.nio.charset.StandardCharsets.UTF_8));var file=level.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR).resolve(uuid+".dat").toFile();var player=net.minecraft.nbt.NbtIo.readCompressed(file);var ender=player.getList("EnderItems",10);ender.removeIf(t->((net.minecraft.nbt.CompoundTag)t).getByte("Slot")>=2);var a=adult.save(new net.minecraft.nbt.CompoundTag());a.putByte("Slot",(byte)2);ender.add(a);var b=baby.save(new net.minecraft.nbt.CompoundTag());b.putByte("Slot",(byte)3);ender.add(b);player.put("EnderItems",ender);net.minecraft.nbt.NbtIo.writeCompressed(player,file);return 1;
  }catch(Exception e){throw new RuntimeException(e);}}));
  event.getDispatcher().register(Commands.literal("df_forward_biomes").requires(s->s.hasPermission(4)).executes(c->{try{
   var level=c.getSource().getLevel();StringBuilder out=new StringBuilder();int count=0;
   for(String line:Files.readAllLines(Path.of("forward-biome-positions.csv"))){String[] values=line.split(",");var p=new BlockPos(Integer.parseInt(values[0]),Integer.parseInt(values[1]),Integer.parseInt(values[2]));out.append(line).append(",").append(level.getBiome(p).unwrapKey().orElseThrow().location()).append("\n");count++;}
   Files.writeString(Path.of("forward-biome-results.csv"),out);return count;
  }catch(Exception e){throw new RuntimeException(e);}}));
  event.getDispatcher().register(Commands.literal("df_forward_player").requires(s->s.hasPermission(4)).executes(c->{try{
   var level=c.getSource().getLevel();var uuid=java.util.UUID.nameUUIDFromBytes("OfflinePlayer:ForwardQA".getBytes(java.nio.charset.StandardCharsets.UTF_8));
   var player=net.minecraftforge.common.util.FakePlayerFactory.get(level,new com.mojang.authlib.GameProfile(uuid,"ForwardQA"));player.getInventory().clearContent();player.getEnderChestInventory().clearContent();player.moveTo(4.5,201,16.5);
   var mappings=JsonParser.parseString(Files.readString(Path.of("namespace-map.json"))).getAsJsonArray();int slot=0;
   for(var v:mappings){var row=v.getAsJsonObject();if(row.get("registry").getAsString().equals("minecraft:item"))player.getInventory().setItem(slot++,new net.minecraft.world.item.ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(row.get("new").getAsString()))));}
   int ender=0;for(String item:List.of("potion","splash_potion","lingering_potion","tipped_arrow"))for(String potion:List.of("freezing","long_freezing")){
    var stack=net.minecraft.world.item.alchemy.PotionUtils.setPotion(new net.minecraft.world.item.ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft",item))),ForgeRegistries.POTIONS.getValue(new ResourceLocation("minecraft",potion)));
    if(slot<36)player.getInventory().setItem(slot++,stack);else player.getEnderChestInventory().setItem(ender++,stack);
   }
   var bucket=new net.minecraft.world.item.ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft","sulfur_cube_bucket")));bucket.getOrCreateTag().putInt("Age",-24000);bucket.getOrCreateTag().putBoolean("age_locked",true);var absorbed=new net.minecraft.world.item.ItemStack(Blocks.BLUE_ICE).save(new net.minecraft.nbt.CompoundTag());bucket.getOrCreateTag().put("absorbed_block",absorbed);player.getEnderChestInventory().setItem(ender,bucket);
   var saved=player.saveWithoutId(new net.minecraft.nbt.CompoundTag());saved.putInt("DataVersion",3465);var folder=level.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR);Files.createDirectories(folder);net.minecraft.nbt.NbtIo.writeCompressed(saved,folder.resolve(uuid+".dat").toFile());Files.writeString(Path.of("forward-player-uuid.txt"),uuid.toString());return 1;
  }catch(Exception e){throw new RuntimeException(e);}}));
  event.getDispatcher().register(Commands.literal("df_forward_states").requires(s->s.hasPermission(4)).executes(c->{try{
  var level=c.getSource().getLevel();var mappings=JsonParser.parseString(Files.readString(Path.of("namespace-map.json"))).getAsJsonArray();Set<String> ids=new LinkedHashSet<>();
  for(var v:mappings){var row=v.getAsJsonObject();if(row.get("registry").getAsString().equals("minecraft:block"))ids.add(row.get("new").getAsString());}
  int index=0;JsonArray records=new JsonArray();
  for(String id:ids)for(var state:ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id)).getStateDefinition().getPossibleStates()){
   BlockPos p=new BlockPos((index%64)*4,200,64+(index/64)*4);level.setBlock(p.below(),Blocks.PACKED_ICE.defaultBlockState(),2);level.setBlock(p,state,2);
   var row=new JsonObject();row.addProperty("x",p.getX());row.addProperty("y",p.getY());row.addProperty("z",p.getZ());row.addProperty("state",NbtUtils.writeBlockState(level.getBlockState(p)).toString());records.add(row);index++;
  }
  Files.writeString(Path.of("forward-state-fixture.json"),new GsonBuilder().setPrettyPrinting().create().toJson(records));int total=index;c.getSource().sendSuccess(()->net.minecraft.network.chat.Component.literal("FORWARD_STATES "+total),false);return index;
 }catch(Exception e){throw new RuntimeException(e);}}));}
}
