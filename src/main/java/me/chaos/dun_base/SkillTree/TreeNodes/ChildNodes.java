package me.chaos.dun_base.SkillTree.TreeNodes;

import me.chaos.dun_base.GenericDungeonExeption;
import me.chaos.dun_base.PlayerDataFolder.PlayerData;
import me.chaos.dun_base.SkillTree.NodeSet.Node;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class ChildNodes extends TreeNode {
    private final List<TreeNode> parents;

    public ChildNodes(Node node, List<TreeNode> Parents){
        super(node);
        this.parents = Parents;
    }


    @Override
    void TryUnlock(Player player) {
        if(!canUnlock()) throw new GenericDungeonExeption("Error 0",
                "You haven't unlocked all Parents yet", player);
        PlayerData data = player.getAttached(PlayerData.PLAYERDATA_Attachment);
        if (data == null) throw new GenericDungeonExeption("PlayerData for Player: " + player.getName() + "is Null",
                "An unexpected Error Occured", player);
        if(!(data.getSkillPoints() >= node.getCost())) throw new GenericDungeonExeption("Error 0",
                "You don't have enough Skillpoints", player);

        node.onUnlock((ServerPlayer) player);
    }

    @Override
    boolean canUnlock() {
        boolean unlockable = true;

        for(TreeNode node : parents){
            if (!node.isUnlocked()){
                unlockable = false;
                break;
            }
        }

        return unlockable;
    }
}
