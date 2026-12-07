package me.chaos.dun_base.Events;

/**
 * Callback invoked when an event of type {@code E} is posted.
 */
@FunctionalInterface
public interface EventListener<E extends Event> {
    void onEvent(E event);
}
