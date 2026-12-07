package me.chaos.dun_base.effect;

import net.minecraft.resources.Identifier;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * All known {@link Effect}s by id. Entities only store effect ids (see {@link ActiveEffects}),
 * so an effect must be registered here before it can be granted or triggered.
 */
public final class EffectRegistry {
	private static final Map<Identifier, Effect<?>> EFFECTS = new ConcurrentHashMap<>();

	private EffectRegistry() {
	}

	/** @throws IllegalArgumentException if an effect with the same id is already registered */
	public static <E extends Effect<?>> E register(E effect) {
		if (EFFECTS.putIfAbsent(effect.id(), effect) != null) {
			throw new IllegalArgumentException("Duplicate effect id: " + effect.id());
		}
		return effect;
	}

	public static Optional<Effect<?>> get(Identifier id) {
		return Optional.ofNullable(EFFECTS.get(id));
	}

	public static boolean contains(Identifier id) {
		return EFFECTS.containsKey(id);
	}

	public static Collection<Effect<?>> all() {
		return List.copyOf(EFFECTS.values());
	}
}
