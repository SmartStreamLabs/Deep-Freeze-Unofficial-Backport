package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.registries.VanillaRegistries;
import com.smartstreamlabs.deepfreeze.worldgen.BootstrapScope;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(VanillaRegistries.class)
public abstract class VanillaRegistriesMixin {
 @WrapMethod(method="createWorldLookup")
 private static HolderLookup.Provider deepfreeze$vanillaValidation(Operation<HolderLookup.Provider> original){BootstrapScope.enter();try{return original.call();}finally{BootstrapScope.exit();}}
}
