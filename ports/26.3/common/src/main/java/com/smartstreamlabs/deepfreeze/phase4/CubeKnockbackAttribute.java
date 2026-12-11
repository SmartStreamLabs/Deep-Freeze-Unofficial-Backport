package com.smartstreamlabs.deepfreeze.phase4;

import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.util.Mth;
import com.smartstreamlabs.deepfreeze.compat.PortReflection;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Consumer;

/** Final-release resistance permits -2..1. Scope that range to this entity's
 * existing attribute instance; other mobs and the registry remain untouched.
 * Recompute only on an attribute mutation, with native modifier operations.
 */
public final class CubeKnockbackAttribute extends AttributeInstance {
    private static final Field INSTANCES=PortReflection.findField(AttributeMap.class,"attributes");
    private boolean stale=true;private double cached;
    private CubeKnockbackAttribute(Consumer<AttributeInstance> changed){super(Attributes.KNOCKBACK_RESISTANCE,changed);}
    public static void install(AttributeMap attributes){
        AttributeInstance previous=attributes.getInstance(Attributes.KNOCKBACK_RESISTANCE);
        CubeKnockbackAttribute replacement=new CubeKnockbackAttribute(value->{if(value.getAttribute().value().isClientSyncable())attributes.getAttributesToSync().add(value);});
        replacement.replaceFrom(previous);
        try{@SuppressWarnings("unchecked") Map<net.minecraft.core.Holder<Attribute>,AttributeInstance> values=(Map<net.minecraft.core.Holder<Attribute>,AttributeInstance>)INSTANCES.get(attributes);values.put(Attributes.KNOCKBACK_RESISTANCE,replacement);attributes.getAttributesToSync().remove(previous);}catch(IllegalAccessException e){throw new IllegalStateException("Cannot adapt Sulfur Cube resistance range",e);}
    }
    @Override protected void setDirty(){stale=true;super.setDirty();}
    @Override public double getValue(){
        if(stale){var modifiers=getModifiers();double additive=getBaseValue();for(var m:modifiers)if(m.operation()==AttributeModifier.Operation.ADD_VALUE)additive+=m.amount();double result=additive;for(var m:modifiers)if(m.operation()==AttributeModifier.Operation.ADD_MULTIPLIED_BASE)result+=additive*m.amount();for(var m:modifiers)if(m.operation()==AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)result*=1+m.amount();cached=Double.isNaN(result)?-2:Mth.clamp(result,-2,1);stale=false;}
        return cached;
    }
}
