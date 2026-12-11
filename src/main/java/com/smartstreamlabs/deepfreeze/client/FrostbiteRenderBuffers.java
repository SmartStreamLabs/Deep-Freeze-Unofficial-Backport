package com.smartstreamlabs.deepfreeze.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/** Use vanilla's fixed opaque buffers instead of flushing body/outer per mob.
 * Three bounded buffers, installed at login only. No geometry, shader, alpha,
 * animation, lighting, translucent ordering or culling changes.
 */
public final class FrostbiteRenderBuffers {
    private static final Field FIXED=ObfuscationReflectionHelper.findField(MultiBufferSource.BufferSource.class,"f_109905_");
    private static boolean warned;
    @SuppressWarnings("unchecked") public static void install(){
        try{
            var source=Minecraft.getInstance().renderBuffers().bufferSource();
            var fixed=(Map<RenderType,BufferBuilder>)FIXED.get(source);
            for(var texture:new net.minecraft.resources.ResourceLocation[]{FrostbiteRenderer.ADULT_TEXTURE,FrostbiteRenderer.BABY_TEXTURE,FrostbiteRenderer.OUTER_TEXTURE}){
                var type=RenderType.entityCutoutNoCull(texture);
                fixed.computeIfAbsent(type,key->new BufferBuilder(key.bufferSize()));
            }
        }catch(IllegalAccessException|UnsupportedOperationException failure){
            if(!warned){warned=true;LogUtils.getLogger().warn("Frostbite fixed render buffers unavailable; retaining vanilla drawing",failure);}
        }
    }
    private FrostbiteRenderBuffers(){}
}
