package com.smartstreamlabs.deepfreeze.qa;
@net.neoforged.fml.common.Mod("deepfreeze_backport_qa")
public final class QaMod {
 public QaMod(net.neoforged.bus.api.IEventBus bus){
  Phase4TestItems.register(bus);
  var functions=net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.TEST_FUNCTION,"deepfreeze_backport");
  for(var test:TestCatalog.collect())functions.register(TestCatalog.path(test),test::function);
  functions.register(bus);
 }
}
