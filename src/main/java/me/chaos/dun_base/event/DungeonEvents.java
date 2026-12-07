package me.chaos.dun_base.event;

import me.chaos.dun_base.DungeonBase;
import me.chaos.dun_base.event.context.*;
import net.minecraft.resources.Identifier;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * All built-in events, plus a registry so events can be looked up by id
 * (e.g. when effects are defined in configs) and addons can add their own.
 * <p>
 * Events are only fired on the logical server. See {@link DungeonEventHooks} for where each one comes from.
 */
public final class DungeonEvents {
	private static final Map<Identifier, DungeonEvent<?>> EVENTS = new LinkedHashMap<>();
	private static final List<RegistrationCallback> CALLBACKS = new CopyOnWriteArrayList<>();

	/** Subject is about to deal damage. Amount can be modified, damage cancelled. */
	public static final DungeonEvent<DamageContext> BEFORE_ATTACK = register(DungeonBase.id("before_attack"), DamageContext.class);
	/** Subject is about to take damage. Fired after {@link #BEFORE_ATTACK}, with the amount it produced. */
	public static final DungeonEvent<DamageContext> BEFORE_HURT = register(DungeonBase.id("before_hurt"), DamageContext.class);
	/** Subject dealt damage. */
	public static final DungeonEvent<DamageResultContext> AFTER_ATTACK = register(DungeonBase.id("after_attack"), DamageResultContext.class);
	/** Subject took damage. */
	public static final DungeonEvent<DamageResultContext> AFTER_HURT = register(DungeonBase.id("after_hurt"), DamageResultContext.class);
	/** Subject killed another living entity. */
	public static final DungeonEvent<KillContext> KILL = register(DungeonBase.id("kill"), KillContext.class);
	/** Subject is about to die. Cancellable. */
	public static final DungeonEvent<DeathContext> DEATH = register(DungeonBase.id("death"), DeathContext.class);
	/** Subject is about to heal. Amount can be modified, heal cancelled. */
	public static final DungeonEvent<HealContext> HEAL = register(DungeonBase.id("heal"), HealContext.class);
	/** Every server tick, for every player. */
	public static final DungeonEvent<TickContext> TICK = register(DungeonBase.id("tick"), TickContext.class);
	/** A player broke a block. */
	public static final DungeonEvent<BlockBreakContext> BLOCK_BREAK = register(DungeonBase.id("block_break"), BlockBreakContext.class);
	/** A player respawned. */
	public static final DungeonEvent<RespawnContext> RESPAWN = register(DungeonBase.id("respawn"), RespawnContext.class);

	private DungeonEvents() {
	}

	@FunctionalInterface
	public interface RegistrationCallback {
		<C extends EventContext> void onRegister(DungeonEvent<C> event);
	}

	/**
	 * Creates and registers a new event. Firing it is up to the caller.
	 *
	 * @throws IllegalArgumentException if the id is already taken
	 */
	public static synchronized <C extends EventContext> DungeonEvent<C> register(Identifier id, Class<C> contextType) {
		if (EVENTS.containsKey(id)) throw new IllegalArgumentException("Duplicate event id: " + id);
		DungeonEvent<C> event = new DungeonEvent<>(id, contextType);
		EVENTS.put(id, event);
		for (RegistrationCallback callback : CALLBACKS) callback.onRegister(event);
		return event;
	}

	/**
	 * Calls {@code callback} for every event that is already registered and every event registered later.
	 * Used by systems that need to listen to all events, like the effect dispatcher.
	 */
	public static synchronized void onRegister(RegistrationCallback callback) {
		CALLBACKS.add(callback);
		for (DungeonEvent<?> event : EVENTS.values()) callback.onRegister(event);
	}

	public static synchronized Optional<DungeonEvent<?>> byId(Identifier id) {
		return Optional.ofNullable(EVENTS.get(id));
	}

	public static synchronized Collection<DungeonEvent<?>> all() {
		return Collections.unmodifiableCollection(List.copyOf(EVENTS.values()));
	}
}
