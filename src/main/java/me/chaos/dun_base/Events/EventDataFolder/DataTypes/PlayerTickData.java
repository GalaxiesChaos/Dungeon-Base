package me.chaos.dun_base.Events.EventDataFolder.DataTypes;

import me.chaos.dun_base.Events.EventDataFolder.PlayerEventData;
import net.minecraft.server.level.ServerPlayer;

public class PlayerTickData extends PlayerEventData {


    public PlayerTickData(ServerPlayer eventPlayer) {
        super(eventPlayer);
    }
}
