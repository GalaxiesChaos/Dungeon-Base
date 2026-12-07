package me.chaos.dun_base.Events;

import me.chaos.dun_base.Identfier;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central registry of all event types, keyed by their {@link Identfier}.
 */
public final class EventHandler {
    private static final Map<Identfier, EventHolder<?>> EVENT_MAP = new ConcurrentHashMap<>();

    private EventHandler() {
    }

    /**
     * Registers a new event type.
     *
     * @throws IllegalStateException if an event with this id already exists
     */
    public static <E extends Event> EventHolder<E> register(Identfier id, Class<E> eventClass) {
        EventHolder<E> holder = new EventHolder<>(id, eventClass);
        if (EVENT_MAP.putIfAbsent(id, holder) != null) {
            throw new IllegalStateException("Duplicate event id: " + id);
        }
        return holder;
    }

    /** Returns the holder for this id, or {@code null} if no such event is registered. */
    public static EventHolder<?> get(Identfier id) {
        return EVENT_MAP.get(id);
    }

    /**
     * Returns the holder for this id, checked against the expected event class.
     *
     * @throws IllegalArgumentException if no event with this id exists or its class differs
     */
    @SuppressWarnings("unchecked")
    public static <E extends Event> EventHolder<E> get(Identfier id, Class<E> eventClass) {
        EventHolder<?> holder = EVENT_MAP.get(id);
        if (holder == null) {
            throw new IllegalArgumentException("Unknown event id: " + id);
        }
        if (holder.getEventClass() != eventClass) {
            throw new IllegalArgumentException("Event " + id + " is of type "
                    + holder.getEventClass().getSimpleName() + ", not " + eventClass.getSimpleName());
        }
        return (EventHolder<E>) holder;
    }

    public static Collection<EventHolder<?>> all() {
        return Collections.unmodifiableCollection(EVENT_MAP.values());
    }
}
