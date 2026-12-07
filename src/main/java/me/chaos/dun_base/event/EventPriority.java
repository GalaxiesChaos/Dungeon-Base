package me.chaos.dun_base.event;

/**
 * Order in which listeners of a {@link DungeonEvent} are called.
 * <p>
 * Higher priorities run first. Use {@link #MONITOR} only to observe the final result
 * (logging, statistics) — monitor listeners should not modify the context.
 */
public enum EventPriority {
	HIGHEST,
	HIGH,
	NORMAL,
	LOW,
	LOWEST,
	/** Runs last and also sees cancelled events. Read-only by convention. */
	MONITOR
}
