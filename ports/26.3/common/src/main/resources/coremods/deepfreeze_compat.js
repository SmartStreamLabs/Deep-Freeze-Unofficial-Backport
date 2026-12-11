function initializeCoreMod() {
    var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
    var Opcodes = Java.type('org.objectweb.asm.Opcodes');
    var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var VarInsnNode = Java.type('org.objectweb.asm.tree.VarInsnNode');
    var InsnList = Java.type('org.objectweb.asm.tree.InsnList');
    var InsnNode = Java.type('org.objectweb.asm.tree.InsnNode');
    var JumpInsnNode = Java.type('org.objectweb.asm.tree.JumpInsnNode');
    var LabelNode = Java.type('org.objectweb.asm.tree.LabelNode');
    return {
        'zombie_cold_conversion_after_tick': {
            target:{type:'METHOD',class:'net.minecraft.world.entity.monster.Zombie',methodName:'m_8119_',methodDesc:'()V'},
            transformer:function(method){var nodes=method.instructions.toArray(),count=0;for(var i=0;i<nodes.length;i++)if(nodes[i].getOpcode()===Opcodes.RETURN){var list=new InsnList();list.add(new VarInsnNode(Opcodes.ALOAD,0));list.add(new MethodInsnNode(Opcodes.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/gameplay/GameplayEvents','tickCold','(Lnet/minecraft/world/entity/monster/Zombie;)V',false));method.instructions.insertBefore(nodes[i],list);count++;}if(count!==1)throw new Error('Deep Freeze: expected one Zombie tick return, found '+count);return method;}
        },
        'effect_particle_sync': {
            target:{type:'METHOD',class:'net.minecraft.world.entity.LivingEntity',methodName:'m_8034_',methodDesc:'()V'},
            transformer:function(method){var nodes=method.instructions.toArray();for(var i=0;i<nodes.length;i++)if(nodes[i].getOpcode()===Opcodes.RETURN){var list=new InsnList();list.add(new VarInsnNode(Opcodes.ALOAD,0));list.add(new MethodInsnNode(Opcodes.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/gameplay/FreezingParticleSync','changed','(Lnet/minecraft/world/entity/LivingEntity;)V',false));method.instructions.insertBefore(nodes[i],list);}return method;}
        },
        'effect_particle_dispatch': {
            target:{type:'METHOD',class:'net.minecraft.world.entity.LivingEntity',methodName:'m_21217_',methodDesc:'()V'},
            transformer:function(method){var nodes=method.instructions.toArray(),count=0;for(var i=0;i<nodes.length;i++){var n=nodes[i];if(n.getOpcode()===Opcodes.INVOKEVIRTUAL&&n.name===ASMAPI.mapMethod('m_7106_')&&n.desc==='(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V'){method.instructions.insertBefore(n,new VarInsnNode(Opcodes.ALOAD,0));method.instructions.set(n,new MethodInsnNode(Opcodes.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/gameplay/FreezingParticleSync','vanillaParticle','(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/particles/ParticleOptions;DDDDDDLnet/minecraft/world/entity/LivingEntity;)V',false));count++;}}if(count!==1)throw new Error('Deep Freeze: expected one effect particle call, found '+count);return method;}
        },
        'leather_cold_conversion': {
            target: {type:'METHOD',class:'net.minecraft.world.entity.monster.Skeleton',methodName:'m_8119_',methodDesc:'()V'},
            transformer: function(method) {
                var name=ASMAPI.mapField('f_146808_');var nodes=method.instructions.toArray();var count=0;
                for(var i=0;i<nodes.length;i++)if(nodes[i].getOpcode()===Opcodes.GETFIELD && nodes[i].name===name){method.instructions.set(nodes[i],new MethodInsnNode(Opcodes.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/gameplay/FrozenHooks','canConvertInPowderSnow','(Lnet/minecraft/world/entity/LivingEntity;)Z',false));count++;}
                if(count!==1)throw new Error('Deep Freeze: expected one Skeleton powder-snow check, found '+count);
                return method;
            }
        },
        'retain_effect_freezing': {
            target: {type:'METHOD',class:'net.minecraft.world.entity.LivingEntity',methodName:'m_8107_',methodDesc:'()V'},
            transformer: function(method) {
                var name=ASMAPI.mapMethod('m_146917_');
                var count=0;
                var nodes=method.instructions.toArray();
                for(var i=0;i<nodes.length;i++) {
                    var node=nodes[i];
                    if(node.getOpcode()===Opcodes.INVOKEVIRTUAL && node.name===name && node.desc==='(I)V') {
                        method.instructions.set(node,new MethodInsnNode(Opcodes.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/gameplay/FrozenHooks','setFrozenTicks','(Lnet/minecraft/world/entity/LivingEntity;I)V',false));
                        count++;
                    }
                }
                if(count!==2)throw new Error('Deep Freeze: expected two frozen-tick writes, found '+count);
                return method;
            }
        },
        'ice_face_culling': {
            target: {type:'METHOD',class:'net.minecraft.world.level.block.HalfTransparentBlock',methodName:'m_6104_',methodDesc:'(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z'},
            transformer: function(method) {
                var next=new LabelNode();var list=new InsnList();
                list.add(new VarInsnNode(Opcodes.ALOAD,1));list.add(new VarInsnNode(Opcodes.ALOAD,2));
                list.add(new MethodInsnNode(Opcodes.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/gameplay/FrozenHooks','cullIceFace','(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)Z',false));
                list.add(new JumpInsnNode(Opcodes.IFEQ,next));list.add(new InsnNode(Opcodes.ICONST_1));list.add(new InsnNode(Opcodes.IRETURN));list.add(next);
                method.instructions.insert(list);return method;
            }
        }
    };
}
