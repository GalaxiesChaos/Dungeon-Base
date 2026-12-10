package me.chaos.dun_base.SkillTree.TreeNodes;

import me.chaos.dun_base.GenericDungeonExeption;
import me.chaos.dun_base.PlayerDataFolder.PlayerData;
import me.chaos.dun_base.SkillTree.NodeSet.Node;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class BaseNode extends TreeNode{

    public BaseNode(Node node) {
        super(node);
    }

    @Override
    void TryUnlock(Player player) {
        PlayerData data = player.getAttached(PlayerData.PLAYERDATA_Attachment);
        if (data == null) throw new GenericDungeonExeption("PlayerData for Player: " + player.getName() + "is Null",
                "An unexpected Error Occured", player);

        if (node.getCost() <= data.getSkillPoints()){
            setUnlocked(true);
            node.onUnlock((ServerPlayer) player);
        }
            else throw new GenericDungeonExeption("Error 0", "You don't have enough Skillpoints", player);
    }

    @Override
    public boolean canUnlock() {
        return true;
    }
}
