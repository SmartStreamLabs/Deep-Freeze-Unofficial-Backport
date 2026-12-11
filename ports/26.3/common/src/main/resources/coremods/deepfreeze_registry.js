function initializeCoreMod() {
    var O=Java.type('org.objectweb.asm.Opcodes');
    var L=Java.type('org.objectweb.asm.tree.InsnList');
    var V=Java.type('org.objectweb.asm.tree.VarInsnNode');
    var M=Java.type('org.objectweb.asm.tree.MethodInsnNode');
    function holder(method){
        var list=new L();list.add(new V(O.ALOAD,1));
        list.add(new M(O.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/registry/NamespaceIds','holderKey','(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/resources/ResourceKey;',false));
        list.add(new V(O.ASTORE,1));method.instructions.insert(list);return method;
    }
    return {
        'retired_copper_container_payload':{
            target:{type:'METHOD',class:'net.minecraft.world.level.block.entity.BlockEntity',methodName:'m_155241_',methodDesc:'(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/world/level/block/entity/BlockEntity;'},
            transformer:function(method){var list=new L();list.add(new V(O.ALOAD,2));list.add(new M(O.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/registry/NamespaceIds','blockEntity','(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;',false));list.add(new V(O.ASTORE,2));method.instructions.insert(list);return method;}
        },
        'legacy_advancement_identity':{
            target:{type:'METHOD',class:'net.minecraft.server.ServerAdvancementManager',methodName:'m_136041_',methodDesc:'(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/advancements/Advancement;'},
            transformer:function(method){var list=new L();list.add(new V(O.ALOAD,1));list.add(new M(O.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/registry/NamespaceIds','advancementId','(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/resources/ResourceLocation;',false));list.add(new V(O.ASTORE,1));method.instructions.insert(list);return method;}
        },
        'legacy_forge_holder':{target:{type:'METHOD',class:'net.minecraftforge.registries.NamespacedWrapper',methodName:'m_203636_',methodDesc:'(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;'},transformer:holder},
        'legacy_forge_location_holder':{
            target:{type:'METHOD',class:'net.minecraftforge.registries.NamespacedWrapper',methodName:'getHolder',methodDesc:'(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;'},
            transformer:function(method){var list=new L();list.add(new V(O.ALOAD,0));list.add(new V(O.ALOAD,1));list.add(new M(O.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/registry/NamespaceIds','location','(Lnet/minecraft/core/Registry;Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/resources/ResourceLocation;',false));list.add(new V(O.ASTORE,1));method.instructions.insert(list);return method;}
        },
        'legacy_item_payload':{
            target:{type:'METHOD',class:'net.minecraft.world.item.ItemStack',methodName:'m_41712_',methodDesc:'(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/world/item/ItemStack;'},
            transformer:function(method){var list=new L();list.add(new V(O.ALOAD,0));list.add(new M(O.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/registry/NamespaceIds','item','(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;',false));list.add(new V(O.ASTORE,0));method.instructions.insert(list);return method;}
        },
        'legacy_saved_holder':{target:{type:'METHOD',class:'net.minecraft.core.MappedRegistry',methodName:'m_203636_',methodDesc:'(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;'},transformer:holder},
        'legacy_forward_holder':{target:{type:'METHOD',class:'net.minecraft.core.MappedRegistry',methodName:'m_245420_',methodDesc:'(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/core/Holder$Reference;'},transformer:holder},
        'legacy_key_lookup':{target:{type:'METHOD',class:'net.minecraft.core.MappedRegistry',methodName:'m_6246_',methodDesc:'(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;'},transformer:holder},
        'legacy_location_lookup':{
            target:{type:'METHOD',class:'net.minecraft.core.MappedRegistry',methodName:'m_7745_',methodDesc:'(Lnet/minecraft/resources/ResourceLocation;)Ljava/lang/Object;'},
            transformer:function(method){var list=new L();list.add(new V(O.ALOAD,0));list.add(new V(O.ALOAD,1));list.add(new M(O.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/registry/NamespaceIds','location','(Lnet/minecraft/core/Registry;Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/resources/ResourceLocation;',false));list.add(new V(O.ASTORE,1));method.instructions.insert(list);return method;}
        },
        'legacy_recipe_book':{
            target:{type:'METHOD',class:'net.minecraft.stats.ServerRecipeBook',methodName:'m_12794_',methodDesc:'(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/world/item/crafting/RecipeManager;)V'},
            transformer:function(method){var list=new L();list.add(new V(O.ALOAD,1));list.add(new M(O.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/registry/NamespaceIds','recipeBook','(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;',false));list.add(new V(O.ASTORE,1));method.instructions.insert(list);return method;}
        }
    };
}
