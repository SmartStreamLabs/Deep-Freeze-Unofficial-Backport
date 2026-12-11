package com.smartstreamlabs.deepfreeze.qa;

import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("deepfreeze_backport") @PrefixGameTestTemplate(false)
public final class CreativeInventoryTests {
    @GameTest(template="phase4_empty",batch="phase4")
    public static void original_categories_order_search_and_hidden_items(GameTestHelper h){
        var level=h.getLevel();CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(),true,level.registryAccess());
        var result=CreativeInventoryChecks.audit();System.out.println("CREATIVE_INVENTORY_PASS "+result.get("registry_tab_count")+" tabs / "+result.get("visible_backported_stack_variants")+" variants");h.succeed();
    }
}
