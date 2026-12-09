package me.chaos.dun_base.SkillTree.TreeNodes;

import me.chaos.dun_base.SkillTree.NodeSet.Node;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public abstract class TreeNode {
    Node node;
    boolean unlocked = false;

    public TreeNode(Node node){
        this.node = node;
    }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }
    public boolean isUnlocked(){
        return unlocked;
    }

    abstract void TryUnlock(Player player);
    abstract boolean canUnlock();

    public void reset(Player player){
        unlocked = false;
        node.reset((ServerPlayer) player);
    }
}
