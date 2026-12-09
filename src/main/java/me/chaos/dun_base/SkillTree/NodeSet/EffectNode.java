package me.chaos.dun_base.SkillTree.NodeSet;

import me.chaos.dun_base.Effects.PlayerEffects;
import me.chaos.dun_base.Events.Event;
import net.minecraft.server.level.ServerPlayer;

public class EffectNode<E extends Event> extends Node{
    PlayerEffects<E> effect;
    public EffectNode(String Name, String ID, int Cost, PlayerEffects<E> eff) {
        super(Name, ID, Cost);
        this.effect = eff;
    }

    @Override
    public void onUnlock(ServerPlayer unlocker){
        effect.add(unlocker);
    }

    public void reset(ServerPlayer player){
        effect.remove(player);
    }

}
