package me.chaos.dun_base.attribute;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.Optional;

/**
 * All attributes known to Dungeon-Base.
 * <p>
 * Each entry has a stable string id (for saving/commands/configs), a default value,
 * and optionally a default mapping onto a vanilla Minecraft attribute. The default
 * mapping is only the starting point: it can be changed at runtime through
 * {@link AttributeMappings}.
 */
public enum DungeonAttribute {
	// --- mapped onto vanilla attributes ---
	HEALTH("health", 20.0, AttributeMapping.direct(Attributes.MAX_HEALTH)),
	DEFENSE("defense", 0.0, AttributeMapping.direct(Attributes.ARMOR)),
	TOUGHNESS("toughness", 0.0, AttributeMapping.direct(Attributes.ARMOR_TOUGHNESS)),
	STRENGTH("strength", 1.0, AttributeMapping.direct(Attributes.ATTACK_DAMAGE)),
	ATTACK_SPEED("attack_speed", 4.0, AttributeMapping.direct(Attributes.ATTACK_SPEED)),
	// Speed is stored as a percentage (100 = vanilla walk speed 0.1).
	SPEED("speed", 100.0, AttributeMapping.scaled(Attributes.MOVEMENT_SPEED, 0.001)),
	KNOCKBACK_RESISTANCE("knockback_resistance", 0.0, AttributeMapping.direct(Attributes.KNOCKBACK_RESISTANCE)),
	LUCK("luck", 0.0, AttributeMapping.direct(Attributes.LUCK)),
	REACH("reach", 3.0, AttributeMapping.direct(Attributes.ENTITY_INTERACTION_RANGE)),
	SIZE("size", 1.0, AttributeMapping.direct(Attributes.SCALE)),

	// --- purely custom (no vanilla equivalent, unmapped by default) ---
	CRIT_CHANCE("crit_chance", 0.0, null),
	CRIT_DAMAGE("crit_damage", 50.0, null),
	MANA("mana", 100.0, null);

	private final String id;
	private final double defaultValue;
	private final AttributeMapping defaultMapping;

	DungeonAttribute(String id, double defaultValue, AttributeMapping defaultMapping) {
		this.id = id;
		this.defaultValue = defaultValue;
		this.defaultMapping = defaultMapping;
	}

	public String id() {
		return id;
	}

	public double defaultValue() {
		return defaultValue;
	}

	/** The mapping this attribute starts with, before any runtime changes. */
	public Optional<AttributeMapping> defaultMapping() {
		return Optional.ofNullable(defaultMapping);
	}

	/** The mapping currently in effect (see {@link AttributeMappings}). */
	public Optional<AttributeMapping> mapping() {
		return AttributeMappings.get(this);
	}

	/** Shortcut for the vanilla attribute this currently maps to, if any. */
	public Optional<Holder<Attribute>> vanilla() {
		return mapping().map(AttributeMapping::target);
	}

	public String translationKey() {
		return "attribute.dungeon-base." + id;
	}

	public static Optional<DungeonAttribute> byId(String id) {
		for (DungeonAttribute attribute : values()) {
			if (attribute.id.equals(id)) return Optional.of(attribute);
		}
		return Optional.empty();
	}
}
