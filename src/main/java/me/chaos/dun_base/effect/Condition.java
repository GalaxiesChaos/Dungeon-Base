package me.chaos.dun_base.effect;

import me.chaos.dun_base.event.EventContext;

import java.util.List;
import java.util.Objects;

/**
 * Decides whether an {@link Effect} fires for a given event.
 * <p>
 * A condition written for a general context also works for more specific ones:
 * a {@code Condition<EventContext>} can be used for an effect on {@code BEFORE_ATTACK}.
 * Ready-made conditions are in {@link Conditions}.
 *
 * @param <C> the context type this condition can inspect
 */
@FunctionalInterface
public interface Condition<C extends EventContext> {
	boolean test(C context);

	default Condition<C> and(Condition<? super C> other) {
		Objects.requireNonNull(other, "other");
		return ctx -> test(ctx) && other.test(ctx);
	}

	default Condition<C> or(Condition<? super C> other) {
		Objects.requireNonNull(other, "other");
		return ctx -> test(ctx) || other.test(ctx);
	}

	default Condition<C> negate() {
		return ctx -> !test(ctx);
	}

	static <C extends EventContext> Condition<C> always() {
		return ctx -> true;
	}

	static <C extends EventContext> Condition<C> not(Condition<C> condition) {
		return condition.negate();
	}

	/** True if every condition is true (true for an empty list). */
	static <C extends EventContext> Condition<C> allOf(List<? extends Condition<? super C>> conditions) {
		List<? extends Condition<? super C>> copy = List.copyOf(conditions);
		return ctx -> {
			for (Condition<? super C> c : copy) if (!c.test(ctx)) return false;
			return true;
		};
	}

	/** True if at least one condition is true (false for an empty list). */
	static <C extends EventContext> Condition<C> anyOf(List<? extends Condition<? super C>> conditions) {
		List<? extends Condition<? super C>> copy = List.copyOf(conditions);
		return ctx -> {
			for (Condition<? super C> c : copy) if (c.test(ctx)) return true;
			return false;
		};
	}
}
