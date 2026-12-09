package me.chaos.dun_base.SkillTree.NodeSet;

import me.chaos.dun_base.Identfier;
import net.minecraft.server.level.ServerPlayer;

public abstract class Node {
    String Name;
    Identfier ID;
    int Cost;

    public Node(String Name, String ID, int Cost){
        this.Name = Name;
        this.ID = new Identfier("Node", ID);
        this.Cost = Cost;
    }

    public abstract void onUnlock(ServerPlayer player);
    public abstract void reset(ServerPlayer player);

    public int getCost(){
        return Cost;
    }

}
