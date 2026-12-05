package me.chaos.dun_base.SkillTree.NodeSet;

import java.util.List;

public abstract class Node {
    String Name;
    String ID;
    int Cost;

    public Node(String Name, String ID, int Cost){
        this.Name = Name;
        this.ID = ID;
        this.Cost = Cost;
    }

}
