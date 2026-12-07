package me.chaos.dun_base.Events.EventTypes;

import me.chaos.dun_base.Events.Event;
import me.chaos.dun_base.Events.EventDataFolder.EventData;
import me.chaos.dun_base.Events.EventDataFolder.DataTypes.PlayerTickData;
import net.minecraft.server.level.ServerPlayer;

/**
 * Fired at the start of every server-side player tick.
 * Canceling it skips that player's tick.
 */
public class PlayerTickEvent extends Event {
    private final ServerPlayer player;

    public PlayerTickEvent(ServerPlayer player) {
        this.player = player;
    }

    public ServerPlayer getPlayer() {
        return player;
    }

    @Override
    public boolean isCancelable() {
        return true;
    }

    @Override
    public EventData getData() {
        return new PlayerTickData(player);
    }
}
