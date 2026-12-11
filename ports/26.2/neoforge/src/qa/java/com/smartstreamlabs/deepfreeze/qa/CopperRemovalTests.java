package com.smartstreamlabs.deepfreeze.qa;

import com.smartstreamlabs.deepfreeze.registry.NamespaceIds;
import com.smartstreamlabs.deepfreeze.phase4.PlaylistHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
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
            var registry=net.minecraft.core.registries.BuiltInRegistries.REGISTRY.getValue(row.registry());
            boolean nativePresent=registry.keySet().contains(row.oldId());
            check(!row.oldId().getNamespace().equals("deepfreeze_backport")||!nativePresent,"no retired mod registrations "+row.oldId());
            check(NamespaceIds.canonical(row.registry(),row.oldId()).equals(nativePresent?row.oldId():row.newId()),"saved-name migration "+row);
        }
        for(String namespace:new String[]{"minecraft","deepfreeze_backport"})for(String wax:new String[]{"","waxed_"})for(String age:new String[]{"","exposed_","weathered_","oxidized_"}){
            String id=namespace+":"+wax+age+"copper_chest";
            CompoundTag stack=new CompoundTag();stack.putString("id",id);stack.putByte("Count",(byte)7);
            var payload=new CompoundTag();var display=new CompoundTag();display.putString("Name","\"Preserved name\"");payload.put("display",display);stack.put("tag",payload);
            ItemStack loaded=Qa1211.legacyStack(h.getLevel(),stack);check(loaded.is(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(Identifier.parse(id))==null?Items.CHEST:net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(Identifier.parse(id)))&&loaded.getCount()==7&&loaded.getHoverName().getString().equals("Preserved name"),"saved inventory stack "+id);
            check(!namespace.equals("deepfreeze_backport")||h.getLevel().recipeAccess().byKey(Qa1211.recipeKey(net.minecraft.resources.Identifier.parse(id))).isEmpty(),"no Copper Age recipe "+id);
        }
        h.succeed();
    }
    @GameTest(template="phase4_empty",batch="phase4")
    public static void old_block_entity_nbt_keeps_items_lock_name_and_loot(GameTestHelper h){
        for(String namespace:new String[]{"minecraft","deepfreeze_backport"})for(String lockName:java.util.List.of("secret","A \"quoted\" sleutel","{\"text\":\"literal\"}")){
            BlockPos p=h.absolutePos(new BlockPos(12,5,12));
            var state=(namespace.equals("minecraft")?net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace("copper_chest")):Blocks.CHEST).defaultBlockState();
            var original=new ChestBlockEntity(p,Blocks.CHEST.defaultBlockState());original.setItem(26,new ItemStack(Items.DIAMOND,31));
            var nbt=original.saveWithFullMetadata(h.getLevel().registryAccess());nbt.putString("id",namespace+":copper_chest");nbt.putString("Lock",lockName);nbt.putString("CustomName","\"Old name\"");
            var loaded=BlockEntity.loadStatic(p,state,nbt.copy(),h.getLevel().registryAccess());
            check(loaded instanceof ChestBlockEntity chest&&chest.getItem(26).is(Items.DIAMOND)&&chest.getItem(26).getCount()==31,"saved chest payload "+namespace);
            var saved=loaded.saveWithFullMetadata(h.getLevel().registryAccess());check(loaded.getType()==((net.minecraft.world.level.block.EntityBlock)state.getBlock()).newBlockEntity(p,state).getType()&&((net.minecraft.world.level.block.entity.BaseContainerBlockEntity)loaded).isLocked()&&((net.minecraft.world.level.block.entity.BaseContainerBlockEntity)loaded).getCustomName().getString().equals("Old name"),"vanilla persisted identity/metadata "+saved);
            var lock=net.minecraft.world.LockCode.fromTag(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING,h.getLevel().registryAccess(),saved));
            var key=new ItemStack(Items.TRIPWIRE_HOOK);key.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal(lockName));
            check(lock.unlocksWith(key),"original named key must unlock migrated chest "+namespace+" "+saved);
            check(!lock.unlocksWith(new ItemStack(Items.TRIPWIRE_HOOK)),"unnamed item must not unlock migrated chest "+namespace);
            nbt.remove("Items");nbt.putString("LootTable","minecraft:chests/simple_dungeon");nbt.putLong("LootTableSeed",947);
            loaded=BlockEntity.loadStatic(p,state,nbt.copy(),h.getLevel().registryAccess());saved=loaded.saveWithFullMetadata(h.getLevel().registryAccess());
            check(saved.getStringOr("LootTable","").equals("minecraft:chests/simple_dungeon")&&saved.getLongOr("LootTableSeed",0L)==947,"unopened loot metadata");
            nbt.putString("Lock","");loaded=BlockEntity.loadStatic(p,state,nbt.copy(),h.getLevel().registryAccess());
            check(!((BaseContainerBlockEntity)loaded).isLocked(),"empty legacy name must remain unlocked");
            var nativeLock=new CompoundTag();var nativeComponents=new CompoundTag();nativeComponents.putString("minecraft:custom_name",lockName);nativeLock.put("components",nativeComponents);nbt.put("lock",nativeLock.copy());nbt.putString("Lock","stale legacy value");
            loaded=BlockEntity.loadStatic(p,state,nbt.copy(),h.getLevel().registryAccess());saved=loaded.saveWithFullMetadata(h.getLevel().registryAccess());
            check(saved.getCompoundOrEmpty("lock").equals(nativeLock),"existing native lock must remain intact");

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
