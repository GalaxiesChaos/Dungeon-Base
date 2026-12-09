package me.chaos.dun_base.SkillTree.NodeSet;

import me.chaos.dun_base.attribute.AttributeHandler;
import me.chaos.dun_base.attribute.AttributeType;
import net.minecraft.server.level.ServerPlayer;

public class AttributeNode extends Node{
    AttributeType type;
    int value;


    public AttributeNode(String Name, String ID, int Cost, AttributeType attribute, int value) {
        super(Name, ID, Cost);
        this.type = attribute;
        this.value = value;
    }

    public void onUnlock(ServerPlayer player){
        AttributeHandler.addToAttribute(player,type,value);
    }

    public void reset(ServerPlayer player){
        AttributeHandler.reduceModifier(player,type,-value);
    }
}