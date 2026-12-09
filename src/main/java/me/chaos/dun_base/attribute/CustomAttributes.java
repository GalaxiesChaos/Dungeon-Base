package me.chaos.dun_base.attribute;


import me.chaos.dun_base.*;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

public class CustomAttributes {
    private static Holder<Attribute> register(
            String Name, double defaultValue, double min, double max, boolean sync){
        Identifier id = Main.id(Name);
        Attribute attribute = new RangedAttribute(
                id.toLanguageKey(),
                defaultValue,
                min,
                max
        ).setSyncable(sync);
        return Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, id, attribute);
    }

    public static void init(){}

    public static final Holder<Attribute> DEFENSE = register(
            "Defense",
            0.0,
            0.0,
            Double.MAX_VALUE,
            true
    );



}
