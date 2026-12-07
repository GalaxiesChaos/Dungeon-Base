package me.chaos.dun_base.effect;

import me.chaos.dun_base.event.EventContext;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

/** Who an {@link EffectAction} is applied to. */
public enum EffectTarget {
	/** The entity that owns the effect ({@link EventContext#subject()}). */
	SELF,
	/** The other entity of the event ({@link EventContext#target()}), e.g. the victim of an attack. */
	TARGET;

	public Optional<LivingEntity> resolve(EventContext context) {
		return switch (this) {
			case SELF -> Optional.of(context.subject());
			case TARGET -> context.target();
		};
	}
}
