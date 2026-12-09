package me.chaos.dun_base.SkillTree.TreeNodes;

import me.chaos.dun_base.SkillTree.NodeSet.Node;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class ChildNodes extends TreeNode {
    private List<TreeNode> parents;

    public ChildNodes(Node node, List<TreeNode> Parents){
        super(node);
        this.parents = Parents;
    }


    @Override
    void TryUnlock(Player player) {

    }

    @Override
    boolean canUnlock() {
        boolean unlockable = true;

        for(TreeNode node : parents){
            if (!unlocked){
                unlockable = false;
                break;
            }
        }

        return unlockable;
    }
}
