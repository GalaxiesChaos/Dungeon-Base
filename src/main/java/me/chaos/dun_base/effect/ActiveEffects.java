package me.chaos.dun_base.effect;

import com.mojang.serialization.Codec;
import me.chaos.dun_base.DungeonBase;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import java.util.*;

/**
 * Which effects an entity currently has, stored on the entity itself (Fabric data attachment).
 * <p>
 * The set of effect ids is <b>saved with the entity</b> and <b>kept on death</b>, so players keep
 * their effects across relogs and respawns. Cooldowns are not saved.
 * Ids whose effect is no longer registered are kept but ignored.
 */
public final class ActiveEffects {
	private static final Codec<Set<Identifier>> IDS_CODEC =
			Identifier.CODEC.listOf().xmap(Set::copyOf, List::copyOf);

	/** Granted effect ids. Values are immutable sets; always replace, never mutate. */
	static final AttachmentType<Set<Identifier>> EFFECTS = AttachmentRegistry.create(DungeonBase.id("effects"),
			builder -> builder.persistent(IDS_CODEC).copyOnDeath().initializer(Set::of));

	/** effect id -> server tick of the last activation. Transient. */
	static final AttachmentType<Map<Identifier, Integer>> COOLDOWNS =
			AttachmentRegistry.create(DungeonBase.id("effect_cooldowns"));

	private ActiveEffects() {
	}

	/** Forces class loading so the attachment types are registered during mod init. */
	public static void init() {
	}

	public static boolean grant(LivingEntity entity, Effect<?> effect) {
		return grant(entity, effect.id());
	}

	/**
	 * @return true if the effect was not present before
	 * @throws IllegalArgumentException if no effect with this id is registered
	 */
	public static boolean grant(LivingEntity entity, Identifier effectId) {
		if (!EffectRegistry.contains(effectId)) throw new IllegalArgumentException("Unknown effect: " + effectId);
		Set<Identifier> current = ids(entity);
		if (current.contains(effectId)) return false;
		Set<Identifier> updated = new HashSet<>(current);
		updated.add(effectId);
		entity.setAttached(EFFECTS, Set.copyOf(updated));
		return true;
	}

	public static boolean revoke(LivingEntity entity, Effect<?> effect) {
		return revoke(entity, effect.id());
	}

	/** @return true if the entity had the effect */
	public static boolean revoke(LivingEntity entity, Identifier effectId) {
		Set<Identifier> current = ids(entity);
		if (!current.contains(effectId)) return false;
		Set<Identifier> updated = new HashSet<>(current);
		updated.remove(effectId);
		if (updated.isEmpty()) {
			entity.removeAttached(EFFECTS);
		} else {
			entity.setAttached(EFFECTS, Set.copyOf(updated));
		}
		Map<Identifier, Integer> cooldowns = entity.getAttached(COOLDOWNS);
		if (cooldowns != null) cooldowns.remove(effectId);
		return true;
	}

	public static void clear(LivingEntity entity) {
		entity.removeAttached(EFFECTS);
		entity.removeAttached(COOLDOWNS);
	}

	public static boolean has(LivingEntity entity, Effect<?> effect) {
		return ids(entity).contains(effect.id());
	}

	/** Ids of all granted effects (including ones that are not registered anymore). */
	public static Set<Identifier> ids(LivingEntity entity) {
		Set<Identifier> ids = entity.getAttached(EFFECTS);
		return ids == null ? Set.of() : ids;
	}

	/** All granted effects that are currently registered. */
	public static List<Effect<?>> effects(LivingEntity entity) {
		List<Effect<?>> result = new ArrayList<>();
		for (Identifier id : ids(entity)) EffectRegistry.get(id).ifPresent(result::add);
		return result;
	}

	/** Remaining cooldown in ticks (0 = ready). */
	public static int remainingCooldown(LivingEntity entity, Effect<?> effect, int serverTick) {
		Map<Identifier, Integer> cooldowns = entity.getAttached(COOLDOWNS);
		if (cooldowns == null) return 0;
		Integer last = cooldowns.get(effect.id());
		if (last == null) return 0;
		return Math.max(0, last + effect.cooldownTicks() - serverTick);
	}

	static void startCooldown(LivingEntity entity, Effect<?> effect, int serverTick) {
		if (effect.cooldownTicks() <= 0) return;
		entity.getAttachedOrCreate(COOLDOWNS, HashMap::new).put(effect.id(), serverTick);
	}

	public static void resetCooldown(LivingEntity entity, Effect<?> effect) {
		Map<Identifier, Integer> cooldowns = entity.getAttached(COOLDOWNS);
		if (cooldowns != null) cooldowns.remove(effect.id());
	}
}
