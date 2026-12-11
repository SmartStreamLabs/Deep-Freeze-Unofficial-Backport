package com.smartstreamlabs.deepfreeze.registry;

import com.google.gson.JsonParser;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Exact, registry-scoped saved-name aliases. No world traversal or mutable world state. */
public final class NamespaceIds {
    public static final String LEGACY = "deepfreeze_backport";
    public static boolean verifiedAddition(Identifier registry,Identifier id){return registry.toString().equals("minecraft:sound_event")&&id.toString().equals("minecraft:entity.drowned.converted_to_zombie");}
    public static Identifier advancementId(Identifier id){return canonical(Identifier.fromNamespaceAndPath("minecraft","advancement"),id);}
    public record Entry(Identifier registry, Identifier oldId, Identifier newId) {}
    /** Removal-only aliases, never registrations or client resource aliases. */
    public static final List<Entry> REMOVALS = removals();
    private static final Map<Identifier,Map<Identifier,Identifier>> REMOVAL_LOOKUP=removalLookup();
    private static Map<Identifier,Map<Identifier,Identifier>> removalLookup(){
        Map<Identifier,Map<Identifier,Identifier>> map=new HashMap<>();
        for(var row:REMOVALS)map.computeIfAbsent(row.registry(),key->new HashMap<>()).put(row.oldId(),row.newId());
        map.replaceAll((key,value)->Map.copyOf(value));return Map.copyOf(map);
    }
    private static List<Entry> removals(){
        List<Entry> rows=new ArrayList<>();
        for(String namespace:List.of(LEGACY,"minecraft")){
            for(String wax:List.of("","waxed_"))for(String age:List.of("","exposed_","weathered_","oxidized_")){
                for(String registry:List.of("block","item"))rows.add(new Entry(Identifier.fromNamespaceAndPath("minecraft",registry),Identifier.fromNamespaceAndPath(namespace,wax+age+"copper_chest"),Identifier.fromNamespaceAndPath("minecraft","chest")));
            }
            rows.add(new Entry(Identifier.fromNamespaceAndPath("minecraft","block_entity_type"),Identifier.fromNamespaceAndPath(namespace,"copper_chest"),Identifier.fromNamespaceAndPath("minecraft","chest")));
            for(String stage:List.of("","_weathered","_oxidized"))for(String action:List.of("open","close"))rows.add(new Entry(Identifier.fromNamespaceAndPath("minecraft","sound_event"),Identifier.fromNamespaceAndPath(namespace,"block.copper_chest"+stage+"."+action),Identifier.fromNamespaceAndPath("minecraft","block.chest."+action)));
        }
        return List.copyOf(rows);
    }
    public static Identifier removal(Identifier registry,Identifier id){
        var mappings=REMOVAL_LOOKUP.get(registry);
        var target=mappings==null?null:mappings.get(id);
        if(target!=null){
            var active=net.minecraft.core.registries.BuiltInRegistries.REGISTRY.getValue(registry);
            // A real provider wins. Forge aliases are intentionally not real keys.
            if(active!=null&&active.keySet().contains(id))return id;
            return target;
        }
        return id;
    }
    public static final List<Entry> ENTRIES;
    private static final Map<Identifier,Map<Identifier,Identifier>> LOOKUP;
    static {
        List<Entry> entries=new ArrayList<>();
        Map<Identifier,Map<Identifier,Identifier>> lookup=new HashMap<>();
        try(var in=NamespaceIds.class.getResourceAsStream("/data/deepfreeze_backport/registry-migration.json")) {
            if(in==null)throw new IllegalStateException("Missing verified registry migration inventory");
            for(var value:JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray()) {
                var row=value.getAsJsonObject();
                var registry=Identifier.parse(row.get("registry").getAsString());
                // 26.3 merges configured features into the feature registry.
                // Keep both saved item paths and the original mapping file intact.
                if(registry.toString().equals("minecraft:worldgen/configured_feature"))registry=Identifier.withDefaultNamespace("worldgen/feature");
                Entry entry=new Entry(registry,Identifier.parse(row.get("old").getAsString()),Identifier.parse(row.get("new").getAsString()));
                entries.add(entry);
                if(lookup.computeIfAbsent(entry.registry(),x->new HashMap<>()).put(entry.oldId(),entry.newId())!=null)throw new IllegalStateException("Duplicate migration: "+entry);
            }
        }catch(java.io.IOException e){throw new ExceptionInInitializerError(e);}
        ENTRIES=List.copyOf(entries);
        lookup.replaceAll((key,value)->Map.copyOf(value));LOOKUP=Map.copyOf(lookup);
    }
    public static Identifier canonical(Identifier registry,Identifier id) {
        if(id!=null){var removed=removal(registry,id);if(!removed.equals(id))return removed;}
        if(id==null||!LEGACY.equals(id.getNamespace()))return id;
        var mappings=LOOKUP.get(registry);return mappings==null?id:mappings.getOrDefault(id,id);
    }
    /** Called only while a registry decodes an explicit saved holder reference. */
    public static <T> ResourceKey<T> holderKey(ResourceKey<T> key) {
        if(key==null)return null;
        Identifier id=canonical(key.registry(),key.identifier());
        return id==key.identifier()?key:ResourceKey.create(ResourceKey.createRegistryKey(key.registry()),id);
    }
    public static Identifier location(Registry<?> registry,Identifier id){return canonical(registry.key().identifier(),id);}
    private static void stringId(net.minecraft.nbt.CompoundTag tag,String field,String registry){
        if(!com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.contains(tag,field,net.minecraft.nbt.Tag.TAG_STRING))return;
        var old=Identifier.tryParse(tag.getStringOr(field,""));if(old==null)return;
        var value=canonical(Identifier.fromNamespaceAndPath("minecraft",registry),old);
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
        if(!com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.contains(stack,"tag",net.minecraft.nbt.Tag.TAG_COMPOUND))return stack;
        var tag=stack.getCompoundOrEmpty("tag");stringId(tag,"Potion","potion");
        for(String list:List.of("ChargedProjectiles","Items"))for(var value:com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.list(tag,list,net.minecraft.nbt.Tag.TAG_COMPOUND))item((net.minecraft.nbt.CompoundTag)value);
        if(com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.contains(tag,"BlockEntityTag",net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            var block=tag.getCompoundOrEmpty("BlockEntityTag");stringId(block,"id","block_entity_type");stringId(block,"LootTable","loot_table");
            for(var value:com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.list(block,"Items",net.minecraft.nbt.Tag.TAG_COMPOUND))item((net.minecraft.nbt.CompoundTag)value);
            if(com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.contains(block,"RecordItem",net.minecraft.nbt.Tag.TAG_COMPOUND))item(block.getCompoundOrEmpty("RecordItem"));
        }
        if(com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.contains(tag,"EntityTag",net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            var entity=tag.getCompoundOrEmpty("EntityTag");stringId(entity,"id","entity_type");
            for(String list:List.of("HandItems","ArmorItems"))for(var value:com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.list(entity,list,net.minecraft.nbt.Tag.TAG_COMPOUND))item((net.minecraft.nbt.CompoundTag)value);
            for(var value:com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.list(entity,"Attributes",net.minecraft.nbt.Tag.TAG_COMPOUND))stringId((net.minecraft.nbt.CompoundTag)value,"Name","attribute");
        }
        return stack;
    }
    /** Only the two recipe-book ID lists are rewritten, when that player's book is loaded. */
    public static net.minecraft.nbt.CompoundTag recipeBook(net.minecraft.nbt.CompoundTag tag){
        for(String name:List.of("recipes","toBeDisplayed")) {
            var list=com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.list(tag,name,net.minecraft.nbt.Tag.TAG_STRING);
            for(int i=0;i<list.size();i++){
                var id=Identifier.tryParse(list.getStringOr(i,""));if(id==null)continue;
                var canonical=canonical(Identifier.fromNamespaceAndPath("minecraft","recipe"),id);
                if(!id.equals(canonical))list.set(i,net.minecraft.nbt.StringTag.valueOf(canonical.toString()));
            }
        }
        return tag;
    }
    private NamespaceIds(){}
}
