package me.chaos.dun_base.event.context;

import me.chaos.dun_base.event.EventContext;
import net.minecraft.server.level.ServerPlayer;

/** The subject (the new player instance) respawned. */
public class RespawnContext extends EventContext {
	private final boolean fromEndPortal;

	public RespawnContext(ServerPlayer player, boolean fromEndPortal) {
		super(player);
		this.fromEndPortal = fromEndPortal;
	}

	public ServerPlayer player() {
		return (ServerPlayer) subject();
	}

	/** True when returning from the End after defeating the dragon (the player did not die). */
	public boolean fromEndPortal() {
		return fromEndPortal;
	}
}
