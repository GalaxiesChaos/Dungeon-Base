package me.chaos.dun_base.attribute;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.Optional;
import java.util.function.ToDoubleFunction;

/**
 * Helpers to read and write {@link DungeonAttribute}s on entities through their vanilla mapping.
 * All values passed in and returned are in Dungeon units; conversion happens via the mapping.
 */
public final class DungeonAttributes {
	private DungeonAttributes() {
	}

	/** The vanilla attribute instance on this entity, if the attribute is mapped and the entity has it. */
	public static Optional<AttributeInstance> instance(LivingEntity entity, DungeonAttribute attribute) {
		return attribute.vanilla().map(entity::getAttribute);
	}

	/** Final value (base + modifiers), converted back into Dungeon units. */
	public static double getValue(LivingEntity entity, DungeonAttribute attribute) {
		return read(entity, attribute, AttributeInstance::getValue);
	}

	/** Base value, converted back into Dungeon units. */
	public static double getBaseValue(LivingEntity entity, DungeonAttribute attribute) {
		return read(entity, attribute, AttributeInstance::getBaseValue);
	}

	/**
	 * Sets the base value on the mapped vanilla attribute.
	 *
	 * @return false if the attribute is unmapped or the entity does not have it
	 */
	public static boolean setBaseValue(LivingEntity entity, DungeonAttribute attribute, double value) {
		Optional<AttributeMapping> mapping = attribute.mapping();
		if (mapping.isEmpty()) return false;
		AttributeInstance instance = entity.getAttribute(mapping.get().target());
		if (instance == null) return false;
		instance.setBaseValue(mapping.get().toVanilla(value));
		clampHealth(entity, attribute);
		return true;
	}

	/**
	 * Adds or replaces a modifier on the mapped vanilla attribute.
	 * For {@link AttributeModifier.Operation#ADD_VALUE} the amount is converted to vanilla units
	 * (exact for linear mappings such as {@code direct}/{@code scaled}; for non-linear custom mappings
	 * this is only an approximation); multiplier operations are unit-less and passed through as-is.
	 *
	 * @param permanent permanent modifiers are saved with the entity, transient ones are not
	 */
	public static boolean addModifier(LivingEntity entity, DungeonAttribute attribute, Identifier id,
									  double amount, AttributeModifier.Operation operation, boolean permanent) {
		Optional<AttributeMapping> mapping = attribute.mapping();
		if (mapping.isEmpty()) return false;
		AttributeInstance instance = entity.getAttribute(mapping.get().target());
		if (instance == null) return false;

		double vanillaAmount = operation == AttributeModifier.Operation.ADD_VALUE
				? mapping.get().toVanilla(amount) - mapping.get().toVanilla(0)
				: amount;
		AttributeModifier modifier = new AttributeModifier(id, vanillaAmount, operation);
		if (permanent) {
			instance.addOrReplacePermanentModifier(modifier);
		} else {
			instance.addOrUpdateTransientModifier(modifier);
		}
		clampHealth(entity, attribute);
		return true;
	}

	public static boolean removeModifier(LivingEntity entity, DungeonAttribute attribute, Identifier id) {
		boolean removed = instance(entity, attribute).map(i -> i.removeModifier(id)).orElse(false);
		if (removed) clampHealth(entity, attribute);
		return removed;
	}

	private static double read(LivingEntity entity, DungeonAttribute attribute,
							   ToDoubleFunction<AttributeInstance> getter) {
		Optional<AttributeMapping> mapping = attribute.mapping();
		if (mapping.isEmpty()) return attribute.defaultValue();
		AttributeInstance instance = entity.getAttribute(mapping.get().target());
		if (instance == null) return attribute.defaultValue();
		return mapping.get().fromVanilla(getter.applyAsDouble(instance));
	}

	/** Keep current health within the new max when max health shrinks. */
	private static void clampHealth(LivingEntity entity, DungeonAttribute attribute) {
		if (attribute == DungeonAttribute.HEALTH && entity.getHealth() > entity.getMaxHealth()) {
			entity.setHealth(entity.getMaxHealth());
		}
	}
}
