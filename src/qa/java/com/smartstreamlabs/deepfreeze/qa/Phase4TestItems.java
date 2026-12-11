package com.smartstreamlabs.deepfreeze.qa;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.*;
/** Test-only short modded record, deliberately absent from the music-disc tag. */
public final class Phase4TestItems {
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,"deepfreeze_backport_qa");
    public static final RegistryObject<RecordItem> SHORT=ITEMS.register("short_disc",()->new RecordItem(9,()->net.minecraft.sounds.SoundEvents.MUSIC_DISC_CAT,new Item.Properties().stacksTo(1),20));
    static void register(net.minecraftforge.eventbus.api.IEventBus bus){ITEMS.register(bus);}
}
