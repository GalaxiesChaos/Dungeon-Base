package me.chaos.dun_base.Events;

import me.chaos.dun_base.Events.EventDataFolder.EventData;

/**
 * Base class for every event fired through the {@link EventHandler}.
 * <p>
 * Subclasses carry the event's data as fields. An event that may be canceled
 * overrides {@link #isCancelable()} to return {@code true}.
 */
public abstract class Event {
    private boolean canceled = false;

    /** Whether listeners may cancel this event. Defaults to {@code false}. */
    public boolean isCancelable() {
        return false;
    }

    public boolean isCanceled() {
        return canceled;
    }

    /**
     * Cancels (or un-cancels) this event.
     *
     * @throws UnsupportedOperationException if this event is not cancelable
     */
    public void setCanceled(boolean cancel) {
        if (!isCancelable()) {
            throw new UnsupportedOperationException(
                    "Attempted to cancel non-cancelable event " + getClass().getSimpleName());
        }
        this.canceled = cancel;
    }

    public abstract EventData getData();
}
