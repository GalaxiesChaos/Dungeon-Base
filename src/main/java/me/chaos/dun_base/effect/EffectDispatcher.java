package me.chaos.dun_base.effect;

import me.chaos.dun_base.DungeonBase;
import me.chaos.dun_base.event.DungeonEvent;
import me.chaos.dun_base.event.DungeonEvents;
import me.chaos.dun_base.event.EventContext;
import me.chaos.dun_base.event.EventPriority;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashSet;
import java.util.Set;

/**
 * Connects events to effects: listens to every {@link DungeonEvent} (also ones registered later)
 * and runs the matching effects of the event's subject.
 * <p>
 * For each effect of the subject whose trigger is the fired event:
 * cooldown ready → condition true → action runs → cooldown starts.
 * <p>
 * An effect never re-triggers itself on the same entity while its action is running
 * (e.g. an "on attack: deal extra damage" effect does not loop forever).
 */
public final class EffectDispatcher {
	private static final ThreadLocal<Set<Running>> RUNNING = ThreadLocal.withInitial(HashSet::new);
	private static boolean initialized;

	private EffectDispatcher() {
	}

	public static synchronized void init() {
		if (initialized) return;
		initialized = true;
		ActiveEffects.init();
		DungeonEvents.onRegister(EffectDispatcher::hook);
	}

	private static <C extends EventContext> void hook(DungeonEvent<C> event) {
		event.register(EventPriority.NORMAL, ctx -> dispatch(event, ctx));
	}

	private static <C extends EventContext> void dispatch(DungeonEvent<C> event, C ctx) {
		LivingEntity subject = ctx.subject();
		Set<Identifier> ids = ActiveEffects.ids(subject);
		if (ids.isEmpty()) return;

		for (Identifier id : ids) {
			Effect<?> raw = EffectRegistry.get(id).orElse(null);
			if (raw == null || raw.trigger() != event) continue;
			@SuppressWarnings("unchecked") // trigger == event, so the context types match
			Effect<C> effect = (Effect<C>) raw;
			run(effect, ctx);
		}
	}

	private static <C extends EventContext> void run(Effect<C> effect, C ctx) {
		LivingEntity subject = ctx.subject();
		Running key = new Running(effect.id(), subject.getId());
		Set<Running> running = RUNNING.get();
		if (running.contains(key)) return;

		int tick = ctx.serverTick();
		if (ActiveEffects.remainingCooldown(subject, effect, tick) > 0) return;

		running.add(key);
		try {
			if (!effect.test(ctx)) return;
			effect.apply(ctx);
			ActiveEffects.startCooldown(subject, effect, tick);
		} catch (RuntimeException e) {
			DungeonBase.LOGGER.error("Effect {} failed for {}", effect.id(), subject, e);
		} finally {
			running.remove(key);
		}
	}

	private record Running(Identifier effect, int entityId) {
	}
}
