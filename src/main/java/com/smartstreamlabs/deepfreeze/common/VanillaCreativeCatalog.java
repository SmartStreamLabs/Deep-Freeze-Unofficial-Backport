package com.smartstreamlabs.deepfreeze.common;

import com.google.gson.JsonParser;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Loader-independent registry-name facts from the verified final 26.4 inventory.
 * Adapters must merge these groups into existing tabs, never register a new tab.
 * An item absent from the source inventory must remain absent, including Search. */
public final class VanillaCreativeCatalog {
    public record Stack(String item,String potion) {
        public static Stack parse(String value){String[] parts=value.split("@",2);return new Stack(parts[0],parts.length==2?parts[1]:null);}
    }
    public record Group(String tab,List<Stack> entries,List<Stack> after,List<Stack> before){}
    private record Data(List<Group> groups,Map<String,List<Stack>> orders){}
    private static final Data DATA=load();
    public static final List<Group> GROUPS=DATA.groups();
    public static final Map<String,List<Stack>> ORDERS=DATA.orders();
    private static List<Stack> stacks(com.google.gson.JsonArray values){List<Stack> list=new ArrayList<>();for(var v:values)list.add(Stack.parse(v.getAsString()));return List.copyOf(list);}
    private static Data load(){
        try(var in=VanillaCreativeCatalog.class.getResourceAsStream("/data/deepfreeze_backport/creative-inventory.json")){
            if(in==null)throw new IOException("Missing verified Creative inventory");
            var root=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();List<Group> groups=new ArrayList<>();
            for(var value:root.getAsJsonArray("groups")){var row=value.getAsJsonObject();groups.add(new Group(row.get("tab").getAsString(),stacks(row.getAsJsonArray("entries")),stacks(row.getAsJsonArray("after")),stacks(row.getAsJsonArray("before"))));}
            Map<String,List<Stack>> orders=new HashMap<>();
            for(var row:root.getAsJsonObject("orders").entrySet())orders.put(row.getKey(),stacks(row.getValue().getAsJsonArray()));
            return new Data(List.copyOf(groups),Map.copyOf(orders));
        }catch(IOException e){throw new ExceptionInInitializerError(e);}
    }
    private VanillaCreativeCatalog(){}
}
