package com.smartstreamlabs.deepfreeze.qa;
import net.minecraft.world.item.*;
import net.minecraft.server.level.ServerLevel;
/** Test-only access to the actual native 1.21 implementations. */
public final class Qa1211 {
 static ItemStack legacyStack(ServerLevel level,net.minecraft.nbt.CompoundTag old){com.smartstreamlabs.deepfreeze.registry.NamespaceIds.item(old);var fixed=net.minecraft.util.datafix.DataFixers.getDataFixer().update(net.minecraft.util.datafix.fixes.References.ITEM_STACK,new com.mojang.serialization.Dynamic<>(net.minecraft.nbt.NbtOps.INSTANCE,old),3465,net.minecraft.SharedConstants.getCurrentVersion().dataVersion().version()).getValue();return parse(level.registryAccess(),fixed).orElseThrow();}
 static net.minecraft.world.level.storage.loot.LootTable loot(ServerLevel level,net.minecraft.resources.Identifier id){return level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,id));}
 static ItemStack brew(ServerLevel level,ItemStack input,ItemStack reagent){var brewing=new net.minecraft.world.item.crafting.BrewingInput(input,reagent);return level.getServer().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.BREWING,brewing,level).map(holder->holder.value().assemble(brewing)).orElse(ItemStack.EMPTY);}
 static JukeboxSong song(Item item,ServerLevel level){return item.getDefaultInstance().get(net.minecraft.core.component.DataComponents.JUKEBOX_PLAYABLE).song().value();}
 static java.util.Optional<ItemStack> parse(net.minecraft.core.HolderLookup.Provider lookup,net.minecraft.nbt.Tag tag){return ItemStack.CODEC.parse(lookup.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE),tag).result();}
 static void save(net.minecraft.world.entity.Entity entity,net.minecraft.nbt.CompoundTag target){var output=net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING,entity.registryAccess());entity.saveWithoutId(output);target.merge(output.buildResult());}
 static void load(net.minecraft.world.entity.Entity entity,net.minecraft.nbt.CompoundTag tag){entity.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING,entity.registryAccess(),tag));}

 static net.minecraft.resources.ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> recipeKey(net.minecraft.resources.Identifier id){return net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE,id);}
 static ItemStack result(net.minecraft.world.item.crafting.Recipe<?> recipe){for(Class<?> type=recipe.getClass();type!=null;type=type.getSuperclass())try{var field=type.getDeclaredField("result");field.setAccessible(true);return ((ItemStackTemplate)field.get(recipe)).create();}catch(NoSuchFieldException absent){}catch(ReflectiveOperationException error){throw new IllegalStateException(error);}throw new IllegalArgumentException("Recipe has no declared result: "+recipe);}
 record BooleanRule(ServerLevel level,net.minecraft.world.level.gamerules.GameRule<Boolean> key){boolean get(){return level.getGameRules().get(key);}void set(boolean value,net.minecraft.server.MinecraftServer server){level.getGameRules().set(key,value,server);}}
 static BooleanRule rule(ServerLevel level,net.minecraft.world.level.gamerules.GameRule<Boolean> key){return new BooleanRule(level,key);}

 static boolean shieldFaces(net.minecraft.world.entity.LivingEntity entity,net.minecraft.world.damagesource.DamageSource source){return entity.getItemBlockingWith()!=null&&source.getSourcePosition().subtract(entity.position()).multiply(1,0,1).normalize().dot(net.minecraft.world.phys.Vec3.directionFromRotation(0,entity.getYHeadRot()))>0;}

}
