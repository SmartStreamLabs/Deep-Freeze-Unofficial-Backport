package com.smartstreamlabs.deepfreeze.fabric;
import net.minecraft.nbt.CompoundTag;
/** Per-instance vanilla NBT adapter. No global entity/world references. */
public interface PersistentData {
    CompoundTag deepfreeze$data();
    static CompoundTag of(Object owner){return ((PersistentData)owner).deepfreeze$data();}
}
