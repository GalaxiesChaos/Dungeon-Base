package me.chaos.dun_base.Events;

/**
 * Order in which listeners are called. {@link #HIGHEST} runs first,
 * {@link #MONITOR} runs last and should only observe the outcome, not change it.
 */
public enum EventPriority {
    HIGHEST,
    HIGH,
    NORMAL,
    LOW,
    LOWEST,
    MONITOR
}
