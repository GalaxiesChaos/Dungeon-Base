package me.chaos.dun_base.event;

import me.chaos.dun_base.DungeonBase;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A typed event that listeners can subscribe to and that can be fired with a context.
 * <p>
 * All built-in events live in {@link DungeonEvents}. Addons can create their own with
 * {@link DungeonEvents#register(Identifier, Class)}; they work with the effect system the same way.
 *
 * <pre>{@code
 * DungeonEvents.BEFORE_ATTACK.register(ctx -> ctx.multiplyAmount(1.5f));
 * DungeonEvents.DEATH.register(EventPriority.HIGH, ctx -> { if (lucky) ctx.cancel(); });
 * }</pre>
 *
 * A listener that throws is logged and skipped; it never breaks the remaining listeners
 * or the vanilla code that fired the event.
 *
 * @param <C> the context type passed to listeners
 */
public final class DungeonEvent<C extends EventContext> {
	private final Identifier id;
	private final Class<C> contextType;
	/** Sorted by priority; copy-on-write so listeners may (un)register while the event fires. */
	private final List<Registration<C>> listeners = new CopyOnWriteArrayList<>();

	DungeonEvent(Identifier id, Class<C> contextType) {
		this.id = Objects.requireNonNull(id, "id");
		this.contextType = Objects.requireNonNull(contextType, "contextType");
	}

	public Identifier id() {
		return id;
	}

	public Class<C> contextType() {
		return contextType;
	}

	/** Registers a listener with {@link EventPriority#NORMAL}. */
	public EventListener<C> register(EventListener<C> listener) {
		return register(EventPriority.NORMAL, listener);
	}

	/**
	 * Registers a listener. Listeners with the same priority are called in registration order.
	 *
	 * @return the listener, so it can later be passed to {@link #unregister}
	 */
	public synchronized EventListener<C> register(EventPriority priority, EventListener<C> listener) {
		Objects.requireNonNull(priority, "priority");
		Objects.requireNonNull(listener, "listener");
		List<Registration<C>> sorted = new ArrayList<>(listeners);
		sorted.add(new Registration<>(priority, listener));
		sorted.sort(Comparator.comparing(Registration::priority)); // stable sort keeps registration order
		listeners.clear();
		listeners.addAll(sorted);
		return listener;
	}

	public synchronized boolean unregister(EventListener<C> listener) {
		return listeners.removeIf(r -> r.listener() == listener);
	}

	public boolean hasListeners() {
		return !listeners.isEmpty();
	}

	/**
	 * Calls all listeners with the given context.
	 * If the context is {@link Cancellable} and gets cancelled, only {@link EventPriority#MONITOR}
	 * listeners are called afterwards.
	 *
	 * @return the same context, for convenient chaining ({@code fire(ctx).isCancelled()})
	 */
	public C fire(C context) {
		Cancellable cancellable = context instanceof Cancellable c ? c : null;
		for (Registration<C> registration : listeners) {
			if (cancellable != null && cancellable.isCancelled() && registration.priority() != EventPriority.MONITOR) {
				continue;
			}
			try {
				registration.listener().handle(context);
			} catch (RuntimeException e) {
				DungeonBase.LOGGER.error("Listener for event {} threw an exception", id, e);
			}
		}
		return context;
	}

	@Override
	public String toString() {
		return "DungeonEvent[" + id + "]";
	}

	private record Registration<C extends EventContext>(EventPriority priority, EventListener<C> listener) {
	}
}
