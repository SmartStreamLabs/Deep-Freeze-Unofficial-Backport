package com.smartstreamlabs.deepfreeze.mixin;
import java.util.Map;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import com.smartstreamlabs.deepfreeze.phase4.ReleaseAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ServerAdvancementManager.class)
public abstract class ServerAdvancementManagerMixin {
 @ModifyVariable(method="get",at=@At("HEAD"),argsOnly=true)
 private ResourceLocation deepfreeze$legacy(ResourceLocation id){return com.smartstreamlabs.deepfreeze.registry.NamespaceIds.advancementId(id);}
 @Inject(method="apply",at=@At("HEAD"))
 private void deepfreeze$advancements(Map<ResourceLocation,JsonElement> data,ResourceManager resources,ProfilerFiller profiler,CallbackInfo ci){ReleaseAdvancements.patch(data);}
}
