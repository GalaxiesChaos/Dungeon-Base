package me.chaos.dun_base.effect;

import me.chaos.dun_base.event.EventContext;

import java.util.Objects;

/**
 * What an {@link Effect} does when it fires (the "TriggerEffect").
 * Ready-made actions are in {@link EffectActions}.
 *
 * @param <C> the context type this action works with
 */
@FunctionalInterface
public interface EffectAction<C extends EventContext> {
	void apply(C context);

	default EffectAction<C> andThen(EffectAction<? super C> next) {
		Objects.requireNonNull(next, "next");
		return ctx -> {
			apply(ctx);
			next.apply(ctx);
		};
	}
}
