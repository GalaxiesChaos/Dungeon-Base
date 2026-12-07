package me.chaos.dun_base.SkillTree.NodeSet;

import me.chaos.dun_base.Effects.Effects;

public class EffectNode extends Node{
    Effects effect;
    public EffectNode(String Name, String ID, int Cost) {
        super(Name, ID, Cost);
    }
}
