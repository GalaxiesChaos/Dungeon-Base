package me.chaos.dun_base.event;

/**
 * Callback for a {@link DungeonEvent}.
 *
 * @param <C> the context type of the event
 */
@FunctionalInterface
public interface EventListener<C extends EventContext> {
	void handle(C context);
}
