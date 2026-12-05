package me.chaos.dun_base.SkillTree.NodeSet;

import me.chaos.dun_base.attribute.DungeonAttributes;

public class AttributeNode extends Node{
    DungeonAttributes Attribute;

    public AttributeNode(String Name, String ID, int Cost, DungeonAttributes attribute) {
        super(Name, ID, Cost);
        this.Attribute = attribute;
    }
}
