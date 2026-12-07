package me.chaos.dun_base.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

/**
 * Base class of all data passed to {@link DungeonEvent} listeners.
 * <p>
 * Every event has a <b>subject</b>: the entity the event is "about" and whose effects
 * get triggered by it. For example, in {@link DungeonEvents#BEFORE_ATTACK} the subject is the
 * attacker, in {@link DungeonEvents#BEFORE_HURT} it is the victim.
 * <p>
 * Events that involve a second entity expose it through {@link #target()}, which lets
 * generic conditions/actions work with "the other side" without knowing the concrete event.
 * <p>
 * Events are only fired on the logical server, so {@link #level()} is always a {@link ServerLevel}.
 */
public abstract class EventContext {
	private final LivingEntity subject;

	protected EventContext(LivingEntity subject) {
		this.subject = subject;
	}

	/** The entity this event is about; its effects are the ones that get triggered. */
	public LivingEntity subject() {
		return subject;
	}

	/** The other entity involved in the event (victim, attacker, killed entity, ...), if any. */
	public Optional<LivingEntity> target() {
		return Optional.empty();
	}

	public ServerLevel level() {
		return (ServerLevel) subject.level();
	}

	/** Current server tick, useful for cooldowns and intervals. */
	public int serverTick() {
		return level().getServer().getTickCount();
	}
}
