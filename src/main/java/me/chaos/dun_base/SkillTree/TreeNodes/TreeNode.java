package me.chaos.dun_base.SkillTree.TreeNodes;

import me.chaos.dun_base.SkillTree.NodeSet.Node;

public abstract class TreeNode {
    Node node;

    abstract void TryUnlock();
    abstract void canUnlock();
}
