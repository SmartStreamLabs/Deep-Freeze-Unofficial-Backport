package com.smartstreamlabs.deepfreeze.registry;

import com.google.gson.JsonParser;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Exact, registry-scoped saved-name aliases. No world traversal or mutable world state. */
public final class NamespaceIds {
    public static final String LEGACY = "deepfreeze_backport";
    public static boolean verifiedAddition(ResourceLocation registry,ResourceLocation id){return registry.toString().equals("minecraft:sound_event")&&id.toString().equals("minecraft:entity.drowned.converted_to_zombie");}
    public static ResourceLocation advancementId(ResourceLocation id){return canonical(ResourceLocation.fromNamespaceAndPath("minecraft","advancement"),id);}
    public record Entry(ResourceLocation registry, ResourceLocation oldId, ResourceLocation newId) {}
    /** Removal-only aliases, never registrations or client resource aliases. */
    public static final List<Entry> REMOVALS = removals();
    private static final Map<ResourceLocation,Map<ResourceLocation,ResourceLocation>> REMOVAL_LOOKUP=removalLookup();
    private static Map<ResourceLocation,Map<ResourceLocation,ResourceLocation>> removalLookup(){
        Map<ResourceLocation,Map<ResourceLocation,ResourceLocation>> map=new HashMap<>();
        for(var row:REMOVALS)map.computeIfAbsent(row.registry(),key->new HashMap<>()).put(row.oldId(),row.newId());
        map.replaceAll((key,value)->Map.copyOf(value));return Map.copyOf(map);
    }
    private static List<Entry> removals(){
        List<Entry> rows=new ArrayList<>();
        for(String namespace:List.of(LEGACY,"minecraft")){
            for(String wax:List.of("","waxed_"))for(String age:List.of("","exposed_","weathered_","oxidized_")){
                for(String registry:List.of("block","item"))rows.add(new Entry(ResourceLocation.fromNamespaceAndPath("minecraft",registry),ResourceLocation.fromNamespaceAndPath(namespace,wax+age+"copper_chest"),ResourceLocation.fromNamespaceAndPath("minecraft","chest")));
            }
            rows.add(new Entry(ResourceLocation.fromNamespaceAndPath("minecraft","block_entity_type"),ResourceLocation.fromNamespaceAndPath(namespace,"copper_chest"),ResourceLocation.fromNamespaceAndPath("minecraft","chest")));
            for(String stage:List.of("","_weathered","_oxidized"))for(String action:List.of("open","close"))rows.add(new Entry(ResourceLocation.fromNamespaceAndPath("minecraft","sound_event"),ResourceLocation.fromNamespaceAndPath(namespace,"block.copper_chest"+stage+"."+action),ResourceLocation.fromNamespaceAndPath("minecraft","block.chest."+action)));
        }
        return List.copyOf(rows);
    }
    public static ResourceLocation removal(ResourceLocation registry,ResourceLocation id){
        var mappings=REMOVAL_LOOKUP.get(registry);
        var target=mappings==null?null:mappings.get(id);
        if(target!=null){
            var active=net.minecraft.core.registries.BuiltInRegistries.REGISTRY.get(registry);
            // A real provider wins. Forge aliases are intentionally not real keys.
            if(active!=null&&active.keySet().contains(id))return id;
            return target;
        }
        return id;
    }
    public static final List<Entry> ENTRIES;
    private static final Map<ResourceLocation,Map<ResourceLocation,ResourceLocation>> LOOKUP;
    static {
        List<Entry> entries=new ArrayList<>();
        Map<ResourceLocation,Map<ResourceLocation,ResourceLocation>> lookup=new HashMap<>();
        try(var in=NamespaceIds.class.getResourceAsStream("/data/deepfreeze_backport/registry-migration.json")) {
            if(in==null)throw new IllegalStateException("Missing verified registry migration inventory");
            for(var value:JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray()) {
                var row=value.getAsJsonObject();
                Entry entry=new Entry(ResourceLocation.parse(row.get("registry").getAsString()),ResourceLocation.parse(row.get("old").getAsString()),ResourceLocation.parse(row.get("new").getAsString()));
                entries.add(entry);
                if(lookup.computeIfAbsent(entry.registry(),x->new HashMap<>()).put(entry.oldId(),entry.newId())!=null)throw new IllegalStateException("Duplicate migration: "+entry);
            }
        }catch(java.io.IOException e){throw new ExceptionInInitializerError(e);}
        ENTRIES=List.copyOf(entries);
        lookup.replaceAll((key,value)->Map.copyOf(value));LOOKUP=Map.copyOf(lookup);
    }
    public static ResourceLocation canonical(ResourceLocation registry,ResourceLocation id) {
        if(id!=null){var removed=removal(registry,id);if(!removed.equals(id))return removed;}
        if(id==null||!LEGACY.equals(id.getNamespace()))return id;
        var mappings=LOOKUP.get(registry);return mappings==null?id:mappings.getOrDefault(id,id);
    }
    /** Called only while a registry decodes an explicit saved holder reference. */
    public static <T> ResourceKey<T> holderKey(ResourceKey<T> key) {
        if(key==null)return null;
        ResourceLocation id=canonical(key.registry(),key.location());
        return id==key.location()?key:ResourceKey.create(ResourceKey.createRegistryKey(key.registry()),id);
    }
    public static ResourceLocation location(Registry<?> registry,ResourceLocation id){return canonical(registry.key().location(),id);}
    private static void stringId(net.minecraft.nbt.CompoundTag tag,String field,String registry){
        if(!tag.contains(field,net.minecraft.nbt.Tag.TAG_STRING))return;
        var old=ResourceLocation.tryParse(tag.getString(field));if(old==null)return;
        var value=canonical(ResourceLocation.fromNamespaceAndPath("minecraft",registry),old);
        if(!old.equals(value))tag.putString(field,value.toString());
    }
    /** Translate the retired container identity only when loading its saved NBT.
     * No aliases are installed before other mods have registered their blocks. */
    public static net.minecraft.nbt.CompoundTag blockEntity(net.minecraft.nbt.CompoundTag tag){
        stringId(tag,"id","block_entity_type");return tag;
    }
    /** Normalize only documented vanilla item payload fields; never arbitrary user text/NBT. */
    public static net.minecraft.nbt.CompoundTag item(net.minecraft.nbt.CompoundTag stack){
        stringId(stack,"id","item");
        if(!stack.contains("tag",net.minecraft.nbt.Tag.TAG_COMPOUND))return stack;
        var tag=stack.getCompound("tag");stringId(tag,"Potion","potion");
        for(String list:List.of("ChargedProjectiles","Items"))for(var value:tag.getList(list,net.minecraft.nbt.Tag.TAG_COMPOUND))item((net.minecraft.nbt.CompoundTag)value);
        if(tag.contains("BlockEntityTag",net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            var block=tag.getCompound("BlockEntityTag");stringId(block,"id","block_entity_type");stringId(block,"LootTable","loot_table");
            for(var value:block.getList("Items",net.minecraft.nbt.Tag.TAG_COMPOUND))item((net.minecraft.nbt.CompoundTag)value);
            if(block.contains("RecordItem",net.minecraft.nbt.Tag.TAG_COMPOUND))item(block.getCompound("RecordItem"));
        }
        if(tag.contains("EntityTag",net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            var entity=tag.getCompound("EntityTag");stringId(entity,"id","entity_type");
            for(String list:List.of("HandItems","ArmorItems"))for(var value:entity.getList(list,net.minecraft.nbt.Tag.TAG_COMPOUND))item((net.minecraft.nbt.CompoundTag)value);
            for(var value:entity.getList("Attributes",net.minecraft.nbt.Tag.TAG_COMPOUND))stringId((net.minecraft.nbt.CompoundTag)value,"Name","attribute");
        }
        return stack;
    }
    /** Only the two recipe-book ID lists are rewritten, when that player's book is loaded. */
    public static net.minecraft.nbt.CompoundTag recipeBook(net.minecraft.nbt.CompoundTag tag){
        for(String name:List.of("recipes","toBeDisplayed")) {
            var list=tag.getList(name,net.minecraft.nbt.Tag.TAG_STRING);
            for(int i=0;i<list.size();i++){
                var id=ResourceLocation.tryParse(list.getString(i));if(id==null)continue;
                var canonical=canonical(ResourceLocation.fromNamespaceAndPath("minecraft","recipe"),id);
                if(!id.equals(canonical))list.set(i,net.minecraft.nbt.StringTag.valueOf(canonical.toString()));
            }
        }
        return tag;
    }
    private NamespaceIds(){}
}
