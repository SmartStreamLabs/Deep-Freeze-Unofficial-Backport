package com.smartstreamlabs.deepfreeze.qa;

import com.google.gson.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionUtils;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Independent reference facts, shared by actual server and in-game GUI checks. */
public final class CreativeInventoryChecks {
    public static String id(ItemStack stack){String id=BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();return stack.is(Items.POTION)||stack.is(Items.SPLASH_POTION)||stack.is(Items.LINGERING_POTION)||stack.is(Items.TIPPED_ARROW)?id+"@"+BuiltInRegistries.POTION.getKey(PotionUtils.getPotion(stack)):id;}
    static List<String> strings(JsonArray values){List<String> result=new ArrayList<>();for(var v:values)result.add(v.getAsString());return result;}
    public static JsonObject reference(){try(var in=CreativeInventoryChecks.class.getResourceAsStream("/expected/creative-26.4.json")){return JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();}catch(IOException e){throw new RuntimeException(e);}}
    private static void check(boolean value,String label){if(!value)throw new AssertionError(label);}
    public static JsonObject audit(){
        JsonObject reference=reference(),result=new JsonObject(),tabs=new JsonObject();List<String> content=strings(reference.getAsJsonArray("content"));
        check(BuiltInRegistries.CREATIVE_MODE_TAB.keySet().stream().noneMatch(id->id.getNamespace().equals("deepfreeze_backport")),"custom Creative tab still registered");
        for(var tab:BuiltInRegistries.CREATIVE_MODE_TAB){
            String tabId=BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab).toString();List<String> display=tab.getDisplayItems().stream().map(CreativeInventoryChecks::id).toList();
            var unique=ItemStackLinkedSet.createTypeAndTagSet();for(var stack:tab.getDisplayItems())check(unique.add(stack),"duplicate stack "+tabId+" / "+id(stack));
            check(!display.contains("minecraft:chiseled_soulshale")&&tab.getSearchTabDisplayItems().stream().noneMatch(s->id(s).equals("minecraft:chiseled_soulshale")),"hidden Soulshale exposed in "+tabId);
            if(tab.getType()==CreativeModeTab.Type.CATEGORY){
                List<String> nativeOrder=reference.getAsJsonObject("sequences").has(tabId)?strings(reference.getAsJsonObject("sequences").getAsJsonArray(tabId)):List.of();
                for(String id:content){int count=Collections.frequency(display,id);check(count==(nativeOrder.contains(id)?1:0),"category mismatch "+tabId+" / "+id+" / "+count);}
                List<String> ordered=new ArrayList<>(content);if(tabId.equals("minecraft:building_blocks"))ordered.addAll(strings(reference.getAsJsonArray("base_building_entries")));
                for(String id:ordered)if(nativeOrder.contains(id)){
                    int at=display.indexOf(id),source=nativeOrder.indexOf(id);check(at>=0,"missing "+id);
                    for(int i=source-1;i>=0;i--)if(display.contains(nativeOrder.get(i))){check(display.indexOf(nativeOrder.get(i))<at,"previous native neighbor wrong "+id+" / "+nativeOrder.get(i));break;}
                    for(int i=source+1;i<nativeOrder.size();i++)if(display.contains(nativeOrder.get(i))){check(at<display.indexOf(nativeOrder.get(i)),"next native neighbor wrong "+id+" / "+nativeOrder.get(i));break;}
                }
            }
            if(tab.getType()==CreativeModeTab.Type.SEARCH)for(String id:content)check(Collections.frequency(display,id)==(id.equals("minecraft:chiseled_soulshale")?0:1),"Search inventory mismatch "+id);
            tabs.add(tabId,new Gson().toJsonTree(display));
        }
        result.add("tabs",tabs);result.addProperty("registry_tab_count",BuiltInRegistries.CREATIVE_MODE_TAB.size());result.addProperty("visible_backported_stack_variants",content.size()-1);result.addProperty("hidden_soulshale_registered",BuiltInRegistries.ITEM.containsKey(new net.minecraft.resources.ResourceLocation("minecraft","chiseled_soulshale")));result.addProperty("result","PASS");return result;
    }
}
