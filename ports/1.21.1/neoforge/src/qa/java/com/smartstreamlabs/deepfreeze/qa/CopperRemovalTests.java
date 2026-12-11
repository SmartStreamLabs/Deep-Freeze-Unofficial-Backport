package com.smartstreamlabs.deepfreeze.qa;

import com.smartstreamlabs.deepfreeze.registry.NamespaceIds;
import com.smartstreamlabs.deepfreeze.phase4.PlaylistHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.neoforge.gametest.*;


@GameTestHolder("deepfreeze_backport") @PrefixGameTestTemplate(false)
public final class CopperRemovalTests {
    private static void check(boolean value,String label){if(!value)throw new AssertionError(label);}
    @GameTest(template="phase4_empty",batch="phase4")
    public static void removal_aliases_keep_inventory_and_no_registrations(GameTestHelper h){
        for(var row:NamespaceIds.REMOVALS){
            var registry=net.minecraft.core.registries.BuiltInRegistries.REGISTRY.get(row.registry());
            check(!registry.keySet().contains(row.oldId()),"removed registration "+row.oldId());
            check(NamespaceIds.canonical(row.registry(),row.oldId()).equals(row.newId()),"saved-name migration "+row);
        }
        for(String namespace:new String[]{"minecraft","deepfreeze_backport"})for(String wax:new String[]{"","waxed_"})for(String age:new String[]{"","exposed_","weathered_","oxidized_"}){
            String id=namespace+":"+wax+age+"copper_chest";
            CompoundTag stack=new CompoundTag();stack.putString("id",id);stack.putByte("Count",(byte)7);
            var payload=new CompoundTag();var display=new CompoundTag();display.putString("Name","\"Preserved name\"");payload.put("display",display);stack.put("tag",payload);
            ItemStack loaded=Qa1211.legacyStack(h.getLevel(),stack);check(loaded.is(Items.CHEST)&&loaded.getCount()==7&&loaded.getHoverName().getString().equals("Preserved name"),"saved inventory stack "+id);
            check(h.getLevel().getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.parse(id)).isEmpty(),"no Copper Age recipe "+id);
        }
        h.succeed();
    }
    @GameTest(template="phase4_empty",batch="phase4")
    public static void old_block_entity_nbt_keeps_items_lock_name_and_loot(GameTestHelper h){
        for(String namespace:new String[]{"minecraft","deepfreeze_backport"}){
            BlockPos p=h.absolutePos(new BlockPos(12,5,12));
            var original=new ChestBlockEntity(p,Blocks.CHEST.defaultBlockState());original.setItem(26,new ItemStack(Items.DIAMOND,31));
            var nbt=original.saveWithFullMetadata(h.getLevel().registryAccess());nbt.putString("id",namespace+":copper_chest");nbt.putString("Lock","secret");nbt.putString("CustomName","\"Old name\"");
            var loaded=BlockEntity.loadStatic(p,Blocks.CHEST.defaultBlockState(),nbt,h.getLevel().registryAccess());
            check(loaded instanceof ChestBlockEntity chest&&chest.getItem(26).is(Items.DIAMOND)&&chest.getItem(26).getCount()==31,"saved chest payload "+namespace);
            var saved=loaded.saveWithFullMetadata(h.getLevel().registryAccess());check(saved.getString("id").equals("minecraft:chest")&&saved.getString("Lock").equals("secret")&&saved.getString("CustomName").contains("Old name"),"vanilla persisted identity/metadata");
            nbt.remove("Items");nbt.putString("LootTable","minecraft:chests/simple_dungeon");nbt.putLong("LootTableSeed",947);
            loaded=BlockEntity.loadStatic(p,Blocks.CHEST.defaultBlockState(),nbt,h.getLevel().registryAccess());saved=loaded.saveWithFullMetadata(h.getLevel().registryAccess());
            check(saved.getString("LootTable").equals("minecraft:chests/simple_dungeon")&&saved.getLong("LootTableSeed")==947,"unopened loot metadata");
        }
        h.succeed();
    }
    @GameTest(template="phase4_empty",batch="phase4")
    public static void trapped_chest_playlist_and_double_negative(GameTestHelper h){
        var level=h.getLevel();var p=h.absolutePos(new BlockPos(12,5,12));
        level.setBlock(p,Blocks.JUKEBOX.defaultBlockState(),3);level.setBlock(p.above(),Blocks.TRAPPED_CHEST.defaultBlockState(),3);
        check(PlaylistHooks.enabled(level,p),"trapped chest playlist enabled");
        var box=(JukeboxBlockEntity)level.getBlockEntity(p);var chest=(ChestBlockEntity)level.getBlockEntity(p.above());
        chest.setItem(4,new ItemStack(Items.MUSIC_DISC_CAT));PlaylistHooks.advance(box,false);
        check(box.getTheItem().is(Items.MUSIC_DISC_CAT)&&chest.getItem(4).isEmpty(),"trapped chest advances and consumes one slot");
        box.setItem(0,new ItemStack(Items.MUSIC_DISC_11));chest.setItem(5,new ItemStack(Items.MUSIC_DISC_13));PlaylistHooks.advance(box,false);
        check(box.getTheItem().is(Items.MUSIC_DISC_13)&&chest.getItem(5).is(Items.MUSIC_DISC_11),"trapped chest cyclic exchange");
        level.setBlock(p.above(),Blocks.TRAPPED_CHEST.defaultBlockState().setValue(ChestBlock.TYPE,ChestType.LEFT),2);
        check(!PlaylistHooks.enabled(level,p),"double trapped chest excluded");h.succeed();
    }
}
