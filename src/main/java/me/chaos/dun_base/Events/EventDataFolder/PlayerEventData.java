package me.chaos.dun_base.Events.EventDataFolder;

import net.minecraft.server.level.ServerPlayer;

public  abstract  class PlayerEventData implements EventData {
    ServerPlayer player;

    public PlayerEventData(ServerPlayer eventPlayer){
        player = eventPlayer;
    }

    public ServerPlayer getPlayer() {
        return player;
    }



}
