package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.world.item.crafting.RecipeManager;
import com.smartstreamlabs.deepfreeze.registry.NamespaceIds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ServerRecipeBook.class)
public abstract class ServerRecipeBookMixin {
 @Inject(method="fromNbt",at=@At("HEAD"))
 private void deepfreeze$recipes(CompoundTag tag,RecipeManager manager,CallbackInfo ci){NamespaceIds.recipeBook(tag);}
}
