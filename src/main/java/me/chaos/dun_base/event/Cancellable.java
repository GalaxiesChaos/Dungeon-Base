package me.chaos.dun_base.event;

/**
 * Implemented by event contexts whose underlying action can be prevented
 * (e.g. damage or death). Once cancelled, remaining listeners are skipped,
 * except for {@link EventPriority#MONITOR} listeners.
 */
public interface Cancellable {
	boolean isCancelled();

	void setCancelled(boolean cancelled);

	default void cancel() {
		setCancelled(true);
	}
}
