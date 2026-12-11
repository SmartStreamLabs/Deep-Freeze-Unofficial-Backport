package com.smartstreamlabs.deepfreeze.mixin;
import java.util.Map;
import com.google.gson.JsonElement;
import net.minecraft.resources.Identifier;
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
 private Identifier deepfreeze$legacy(Identifier id){return com.smartstreamlabs.deepfreeze.registry.NamespaceIds.advancementId(id);}
}
