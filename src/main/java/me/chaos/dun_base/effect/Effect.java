package me.chaos.dun_base.effect;

import me.chaos.dun_base.event.DungeonEvent;
import me.chaos.dun_base.event.EventContext;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A passive ability: "when <i>trigger</i> happens and <i>condition</i> holds, do <i>action</i>".
 * <p>
 * Effects are defined once, registered in {@link EffectRegistry}, and then granted to entities with
 * {@link ActiveEffects#grant}. Whenever the trigger event fires for an entity that has the effect,
 * the {@link EffectDispatcher} checks the cooldown and condition and runs the action.
 *
 * <pre>{@code
 * public static final Effect<DamageResultContext> VAMPIRISM = Effect.builder(DungeonBase.id("vampirism"), DungeonEvents.AFTER_ATTACK)
 *         .condition(Conditions.chance(0.25))
 *         .action(EffectActions.lifesteal(0.2f))
 *         .cooldown(40)
 *         .register();
 * }</pre>
 *
 * @param <C> context type of the trigger event
 */
public final class Effect<C extends EventContext> {
	private final Identifier id;
	private final DungeonEvent<C> trigger;
	private final Condition<? super C> condition;
	private final EffectAction<? super C> action;
	private final int cooldownTicks;

	private Effect(Identifier id, DungeonEvent<C> trigger, Condition<? super C> condition,
				   EffectAction<? super C> action, int cooldownTicks) {
		this.id = id;
		this.trigger = trigger;
		this.condition = condition;
		this.action = action;
		this.cooldownTicks = cooldownTicks;
	}

	public static <C extends EventContext> Builder<C> builder(Identifier id, DungeonEvent<C> trigger) {
		return new Builder<>(id, trigger);
	}

	public Identifier id() {
		return id;
	}

	public DungeonEvent<C> trigger() {
		return trigger;
	}

	/** Minimum ticks between two activations on the same entity (0 = no cooldown). */
	public int cooldownTicks() {
		return cooldownTicks;
	}

	public boolean test(C context) {
		return condition.test(context);
	}

	public void apply(C context) {
		action.apply(context);
	}

	public String translationKey() {
		return "effect." + id.getNamespace() + "." + id.getPath().replace('/', '.');
	}

	@Override
	public String toString() {
		return "Effect[" + id + " on " + trigger.id() + "]";
	}

	public static final class Builder<C extends EventContext> {
		private final Identifier id;
		private final DungeonEvent<C> trigger;
		private final List<Condition<? super C>> conditions = new ArrayList<>();
		private final List<EffectAction<? super C>> actions = new ArrayList<>();
		private int cooldownTicks;

		private Builder(Identifier id, DungeonEvent<C> trigger) {
			this.id = Objects.requireNonNull(id, "id");
			this.trigger = Objects.requireNonNull(trigger, "trigger");
		}

		/** Adds a condition. Multiple conditions must <b>all</b> be true. */
		public Builder<C> condition(Condition<? super C> condition) {
			conditions.add(Objects.requireNonNull(condition, "condition"));
			return this;
		}

		/** Adds an action. Multiple actions run in the order they were added. */
		public Builder<C> action(EffectAction<? super C> action) {
			actions.add(Objects.requireNonNull(action, "action"));
			return this;
		}

		public Builder<C> cooldown(int ticks) {
			if (ticks < 0) throw new IllegalArgumentException("cooldown must be >= 0");
			this.cooldownTicks = ticks;
			return this;
		}

		public Effect<C> build() {
			if (actions.isEmpty()) throw new IllegalStateException("Effect " + id + " has no action");
			List<EffectAction<? super C>> actionList = List.copyOf(actions);
			EffectAction<C> combined = ctx -> {
				for (EffectAction<? super C> a : actionList) a.apply(ctx);
			};
			return new Effect<>(id, trigger, Condition.allOf(conditions), combined, cooldownTicks);
		}

		/** Builds and registers the effect in {@link EffectRegistry}. */
		public Effect<C> register() {
			return EffectRegistry.register(build());
		}
	}
}
