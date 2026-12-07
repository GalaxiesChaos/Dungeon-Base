package me.chaos.dun_base.event.context;

import me.chaos.dun_base.event.EventContext;
import net.minecraft.world.entity.LivingEntity;

/**
 * Fired once per server tick for every player.
 * Use {@link #isEvery(int)} (or {@code Conditions.everyTicks}) to run logic less often.
 */
public class TickContext extends EventContext {
	public TickContext(LivingEntity subject) {
		super(subject);
	}

	/** True on every {@code interval}-th server tick (20 ticks = 1 second). */
	public boolean isEvery(int interval) {
		return interval <= 1 || serverTick() % interval == 0;
	}
}
