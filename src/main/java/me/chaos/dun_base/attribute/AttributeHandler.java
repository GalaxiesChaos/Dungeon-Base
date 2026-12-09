package me.chaos.dun_base.attribute;

import me.chaos.dun_base.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class AttributeHandler {
    private static AttributeInstance resolveAttribute(AttributeType type, ServerPlayer target){
        switch (type){
            case Health -> {
                return  target.getAttribute(Attributes.MAX_HEALTH);
            }

            case Strength -> {
                return  target.getAttribute(Attributes.ATTACK_DAMAGE);
            }

            case Defense -> {
                return target.getAttribute(CustomAttributes.DEFENSE);
            }
            case Speed -> {
                return target.getAttribute(Attributes.MOVEMENT_SPEED);
            }

            default -> {
                return null;
            }
        }
    }
    private static Identifier constructID(ServerPlayer target, AttributeType type,AttributeModifier.Operation ops){
        return Main.id(target.getUUID() + "_" + type + "_" + ops.name());
    }
    private static void addAttributeModifier(AttributeInstance inst, double value, AttributeModifier.Operation ops, Identifier id){
        AttributeModifier mod = new AttributeModifier(
                id,value,ops
        );
        inst.addOrReplacePermanentModifier(mod);
    }
    private static void removeAttributeModifier(ServerPlayer target, AttributeType type, AttributeModifier.Operation ops){
        Identifier ID = constructID(target, type, ops);
        AttributeInstance inst = resolveAttribute(type, target);
        if (inst == null) return;
       inst.removeModifier(ID);
    }

    public static void addToAttribute(ServerPlayer target, AttributeType type, double value){
        AttributeInstance attr = resolveAttribute(type,target);
        Identifier id = constructID(target, type,AttributeModifier.Operation.ADD_VALUE);


        if (attr != null) {
            AttributeModifier modifier = attr.getModifier(id);
            double val = modifier != null ? modifier.amount() : 0;

            addAttributeModifier(attr,val + value,AttributeModifier.Operation.ADD_VALUE,id);
        }
    }

    public static void reduceModifier(ServerPlayer target, AttributeType type, double value){
        addToAttribute(target, type, -value);
    }

    public static void addMulAttributeModifier(ServerPlayer target, AttributeType type, double value){
        AttributeInstance attr = resolveAttribute(type, target);
        AttributeModifier.Operation ops = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        Identifier ID = constructID(target,type,ops);

        if(attr != null){
            AttributeModifier mod = attr.getModifier(ID);
            double val = mod != null ? mod.amount() : 0 ;

            addAttributeModifier(attr,value + val, ops, ID);
        }
    }

    public static void reduceMulAttributeModifier(ServerPlayer target, AttributeType type, double value){
        addMulAttributeModifier(target, type, -value);
    }

    public static void removeAdditivAttributeModifier(ServerPlayer target, AttributeType type){
       removeAttributeModifier(target,type,AttributeModifier.Operation.ADD_VALUE);
    }

    public static void removeMulAttributeModifier(ServerPlayer target, AttributeType type){
        removeAttributeModifier(target,type,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

}
