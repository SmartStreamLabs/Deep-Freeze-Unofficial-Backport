package com.smartstreamlabs.deepfreeze.probe;

import com.google.gson.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.registries.RegistryManager;
import java.nio.file.*;

/** Disposable registry/migration observer; never included in the distributable mod. */
final class NamespaceProbe {
    NamespaceProbe(){MinecraftForge.EVENT_BUS.addListener(this::commands);}
    private void commands(RegisterCommandsEvent event){event.getDispatcher().register(Commands.literal("df_namespace_dump").requires(s->s.hasPermission(4)).executes(c->{try{
        var level=c.getSource().getLevel();var server=c.getSource().getServer();JsonObject root=new JsonObject(),registries=new JsonObject(),checks=new JsonObject();
        for(var registry:BuiltInRegistries.REGISTRY){JsonObject values=new JsonObject();for(var id:registry.keySet()){Object value=registry.get(id);values.addProperty(id.toString(),value.getClass().getName());}registries.add(registry.key().location().toString(),values);}
        for(var entry:server.registryAccess().registries().toList()){JsonObject values=new JsonObject();for(var id:entry.value().keySet())values.addProperty(id.toString(),true);registries.add(entry.key().location().toString(),values);}
        root.add("registries",registries);
        var mappings=JsonParser.parseString(Files.readString(Path.of("namespace-map.json"))).getAsJsonArray();JsonArray content=new JsonArray(),tooltips=new JsonArray();int failed=0;
        for(var element:mappings){var row=element.getAsJsonObject();String registry=row.get("registry").getAsString();ResourceLocation oldId=new ResourceLocation(row.get("old").getAsString()),newId=new ResourceLocation(row.get("new").getAsString());
            JsonObject result=row.deepCopy();boolean pass=true;var forge=RegistryManager.ACTIVE.getRegistry(new ResourceLocation(registry));
            if(forge!=null&&forge.getKeys().contains(newId)){Object current=forge.getValue(newId);result.addProperty("actual_key",forge.getKey(current).toString());result.addProperty("legacy_alias",forge.getValue(oldId)==current);result.addProperty("numeric_id",forge.getID(newId));pass=forge.getValue(oldId)==current;}
            else if(forge!=null&&forge.getKeys().contains(oldId)){result.addProperty("actual_key",oldId.toString());result.addProperty("numeric_id",forge.getID(oldId));}
            if(registry.equals("minecraft:recipe")){
                boolean canonical=server.getRecipeManager().byKey(newId).isPresent();pass&=canonical||server.getRecipeManager().byKey(oldId).isPresent();result.addProperty("actual_key",(canonical?newId:oldId).toString());
            }else if(registry.equals("minecraft:advancement")){
                var canonical=server.getAdvancements().getAdvancement(newId);pass&=canonical!=null&&canonical.getId().equals(newId);result.addProperty("actual_key",canonical==null?"missing":canonical.getId().toString());
            }else if(registry.equals("minecraft:loot_table")){
                var ids=server.getLootData().getKeys(net.minecraft.world.level.storage.loot.LootDataType.TABLE);boolean canonical=ids.contains(newId);pass&=canonical||ids.contains(oldId);result.addProperty("actual_key",(canonical?newId:oldId).toString());
            }else{
                var ids=registries.getAsJsonObject(registry);pass&=ids!=null&&(ids.has(newId.toString())||ids.has(oldId.toString()));
                if(ids!=null)result.addProperty("actual_key",ids.has(newId.toString())?newId.toString():oldId.toString());
            }
            if(registry.equals("minecraft:item")) {
                CompoundTag data=new CompoundTag();data.putString("id",oldId.toString());data.putByte("Count",(byte)7);var stack=ItemStack.of(data);var expected=BuiltInRegistries.ITEM.containsKey(newId)?newId:oldId;
                pass&=!stack.isEmpty()&&stack.getCount()==7&&BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(expected);result.addProperty("legacy_item_roundtrip",stack.save(new CompoundTag()).toString());
                JsonArray lines=new JsonArray();for(var text:stack.getTooltipLines(null,TooltipFlag.Default.ADVANCED))lines.add(text.getString());JsonObject tip=new JsonObject();tip.addProperty("id",expected.toString());tip.add("lines",lines);tooltips.add(tip);pass&=lines.toString().contains(expected.toString());
            }
            if(registry.equals("minecraft:block")){
                CompoundTag state=new CompoundTag();state.putString("Name",oldId.toString());var restored=NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK),state);result.addProperty("legacy_block_roundtrip",NbtUtils.writeBlockState(restored).toString());pass&=!restored.isAir();
            }
            if(registry.equals("minecraft:worldgen/biome")){
                var lookup=level.registryAccess().registryOrThrow(Registries.BIOME);var holder=lookup.getHolder(ResourceKey.create(Registries.BIOME,oldId));var expected=lookup.keySet().contains(newId)?newId:oldId;
                pass&=holder.isPresent()&&holder.get().unwrapKey().orElseThrow().location().equals(expected);result.addProperty("legacy_biome_holder",holder.map(h->h.unwrapKey().orElseThrow().location().toString()).orElse("missing"));
            }
            if(!pass)failed++;result.addProperty("pass",pass);content.add(result);
        }
        root.add("mapping_checks",content);root.add("advanced_tooltips",tooltips);
        JsonArray blocks=new JsonArray();for(int i=0;i<33;i++){BlockPos pos=new BlockPos(2+i,200,2);JsonObject row=new JsonObject();row.addProperty("x",pos.getX());row.addProperty("state",level.getBlockState(pos).toString());blocks.add(row);}root.add("placed_blocks",blocks);
        JsonObject containers=new JsonObject();for(int x:new int[]{0,40,42}){var block=level.getBlockEntity(new BlockPos(x,200,x==0?0:2));if(block!=null)containers.addProperty("x"+x,block.saveWithFullMetadata().toString());}root.add("containers",containers);
        JsonArray entities=new JsonArray();for(var entity:level.getAllEntities())if(entity.getTags().contains("namespace_fixture")){CompoundTag tag=new CompoundTag();entity.save(tag);entities.add(tag.toString());}root.add("fixture_entities",entities);
        var potion=ItemStack.of(TagParser.parseTag("{id:\"minecraft:potion\",Count:1b,tag:{Potion:\"deepfreeze_backport:freezing\",display:{Name:'{\"text\":\"deepfreeze_backport:frostbite\"}'}}}"));checks.addProperty("potion_nbt",potion.save(new CompoundTag()).toString());checks.addProperty("potion_resolved",BuiltInRegistries.POTION.getKey(PotionUtils.getPotion(potion)).toString());
        CompoundTag bookTag=new CompoundTag();ListTag known=new ListTag();for(var element:mappings){var row=element.getAsJsonObject();if(row.get("registry").getAsString().equals("minecraft:recipe"))known.add(StringTag.valueOf(row.get("old").getAsString()));}bookTag.put("recipes",known);bookTag.put("toBeDisplayed",known.copy());var book=new ServerRecipeBook();book.fromNbt(bookTag,server.getRecipeManager());checks.addProperty("recipe_book",book.toNbt().toString());
        JsonObject inventories=new JsonObject();for(var player:server.getPlayerList().getPlayers()){var tag=player.saveWithoutId(new CompoundTag());inventories.add(player.getGameProfile().getName(),net.minecraft.nbt.NbtOps.INSTANCE.convertTo(com.mojang.serialization.JsonOps.INSTANCE,tag.getList("Inventory",Tag.TAG_COMPOUND)));}root.add("player_inventories",inventories);
        root.add("checks",checks);root.addProperty("failed_mapping_checks",failed);root.addProperty("players",server.getPlayerCount());
        Files.writeString(Path.of("namespace-dump.json"),new GsonBuilder().setPrettyPrinting().create().toJson(root));int failures=failed;c.getSource().sendSuccess(()->Component.literal("NAMESPACE_DUMP "+content.size()+" mapping checks; failures="+failures),false);return failed==0?1:0;
    }catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}}));}
}
