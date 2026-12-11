package com.smartstreamlabs.deepfreeze.qa;
import java.util.*;
import net.minecraft.gametest.framework.GameTestHelper;
/** Adapt existing regression entry points to the native test-function registry. Assertions remain in their original classes. */
public final class TestCatalog {
 public static String path(TestFunction function){return function.testName().toLowerCase(java.util.Locale.ROOT).replace(':','.');}
 public static List<TestFunction> collect(){
  List<TestFunction> tests=new ArrayList<>();
  for(Class<?> type:new Class<?>[]{ClimateCompatibilityTests.class,ClimateDistanceTests.class,CopperRemovalTests.class,CreativeInventoryTests.class,FinalAuditTests.class,LightingTests.class,ParityTests.class,Phase2Tests.class,Phase3Tests.class,Phase4Tests.class,EntityTagPortTests.class,PortMigrationTests.class,TerralithRegistryDataTests.class})for(var method:type.getDeclaredMethods())try{
   if(method.isAnnotationPresent(GameTestGenerator.class)){@SuppressWarnings("unchecked")var generated=(Collection<TestFunction>)method.invoke(null);tests.addAll(generated);}
   var data=method.getAnnotation(GameTest.class);if(data!=null)tests.add(new TestFunction(data.batch(),type.getSimpleName().toLowerCase(java.util.Locale.ROOT)+"."+method.getName().toLowerCase(java.util.Locale.ROOT),"deepfreeze_backport:"+data.template(),data.timeoutTicks(),data.setupTicks(),data.required(),helper->{try{method.invoke(null,helper);}catch(java.lang.reflect.InvocationTargetException failure){Throwable cause=failure.getCause();if(cause instanceof RuntimeException runtime)throw runtime;throw new IllegalStateException(cause);}catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}}));
  }catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}
  if(tests.size()!=163)throw new IllegalStateException("Expected 161 original plus two entity-tag regressions: "+tests.size());
  Set<String> seen=new HashSet<>();for(var test:tests)if(!seen.add(path(test)))throw new IllegalStateException("Duplicate regression test: "+path(test));
  return List.copyOf(tests);
 }
 private TestCatalog(){}
}
