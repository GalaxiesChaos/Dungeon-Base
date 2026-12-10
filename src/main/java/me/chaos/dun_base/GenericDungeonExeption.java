package me.chaos.dun_base;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public class GenericDungeonExeption extends RuntimeException {
    public GenericDungeonExeption(String LogMsg, String PlayerMsg, Player player) {
        super(LogMsg);
        player.sendSystemMessage(Component.literal(PlayerMsg));
    }
}
