package com.smartstreamlabs.deepfreeze.fabric.mixin;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
@Mixin(Minecraft.class)
public abstract class MinecraftPackMixin {
 @ModifyArgs(method="<init>",at=@At(value="INVOKE",target="Lnet/minecraft/server/packs/repository/PackRepository;<init>([Lnet/minecraft/server/packs/repository/RepositorySource;)V"))
 private void deepfreeze$resources(Args args){RepositorySource[] sources=args.get(0);var extended=java.util.Arrays.copyOf(sources,sources.length+1);extended[sources.length]=com.smartstreamlabs.deepfreeze.client.LocalReferenceResources::resources;args.set(0,extended);}
}
