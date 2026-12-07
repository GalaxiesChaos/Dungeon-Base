package me.chaos.dun_base.Events;

import me.chaos.dun_base.DungeonBase;
import me.chaos.dun_base.Events.EventTypes.PlayerTickEvent;
import me.chaos.dun_base.Identfier;

/**
 * All events this mod fires. Listen with e.g.
 * <pre>{@code ModEvents.PLAYER_TICK.register(event -> ...);}</pre>
 */
public final class ModEvents {
    public static final EventHolder<PlayerTickEvent> PLAYER_TICK =
            EventHandler.register(new Identfier(DungeonBase.MOD_ID, "player_tick"), PlayerTickEvent.class);

    private ModEvents() {
    }

    /** Loads this class so every event above is registered. Call once from the mod initializer. */
    public static void init() {
        DungeonBase.LOGGER.info("Registered {} events", EventHandler.all().size());
    }
}
