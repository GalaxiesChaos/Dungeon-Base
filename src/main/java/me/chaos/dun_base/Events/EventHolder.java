package me.chaos.dun_base.Events;

import me.chaos.dun_base.DungeonBase;
import me.chaos.dun_base.Identfier;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Holds every listener of one event type and dispatches events to them.
 * <p>
 * Obtain one through {@link EventHandler#register(Identfier, Class)} and keep it in a
 * static field (see {@link ModEvents}).
 */
public class EventHolder<E extends Event> {
    private final Identfier id;
    private final Class<E> eventClass;
    private final List<Subscription<E>> listeners = new CopyOnWriteArrayList<>();

    EventHolder(Identfier id, Class<E> eventClass) {
        this.id = id;
        this.eventClass = eventClass;
    }

    public Identfier getId() {
        return id;
    }

    public Class<E> getEventClass() {
        return eventClass;
    }

    /** Registers a listener with {@link EventPriority#NORMAL} priority. */
    public Subscription<E> register(EventListener<E> listener) {
        return register(EventPriority.NORMAL, false, listener);
    }

    public Subscription<E> register(EventPriority priority, EventListener<E> listener) {
        return register(priority, false, listener);
    }

    /**
     * Registers a listener.
     *
     * @param priority        when the listener runs relative to the others
     * @param receiveCanceled if {@code true}, the listener is still called after the event was canceled
     * @return a handle that can be passed to {@link #unregister(Subscription)}
     */
    public Subscription<E> register(EventPriority priority, boolean receiveCanceled, EventListener<E> listener) {
        Subscription<E> sub = new Subscription<>(listener, priority, receiveCanceled);
        synchronized (listeners) {
            // Insert after every listener of the same or higher priority, so the
            // list stays sorted and registration order is kept within a priority.
            int index = 0;
            while (index < listeners.size() && listeners.get(index).priority().compareTo(priority) <= 0) {
                index++;
            }
            listeners.add(index, sub);
        }
        return sub;
    }

    public boolean unregister(Subscription<E> subscription) {
        return listeners.remove(subscription);
    }

    public boolean hasListeners() {
        return !listeners.isEmpty();
    }

    /**
     * Calls every listener with the given event, in priority order. Once the event is
     * canceled, only listeners registered with {@code receiveCanceled} are called.
     * An exception thrown by one listener is logged and does not stop the others.
     *
     * @return the same event, so callers can check {@link Event#isCanceled()}
     */
    public E post(E event) {
        for (Subscription<E> sub : listeners) {
            if (event.isCanceled() && !sub.receiveCanceled()) continue;
            try {
                sub.listener().onEvent(event);
            } catch (Exception e) {
                DungeonBase.LOGGER.error("Listener for event {} threw an exception", id, e);
            }
        }
        return event;
    }

    public record Subscription<E extends Event>(EventListener<E> listener, EventPriority priority,
                                                boolean receiveCanceled) {
    }
}
