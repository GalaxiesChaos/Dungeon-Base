package me.chaos.dun_base.attribute;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Central table of {@link DungeonAttribute} -> vanilla attribute mappings.
 * <p>
 * Starts out with every attribute's {@link DungeonAttribute#defaultMapping()} and can be changed
 * at runtime, for example:
 * <pre>{@code
 * AttributeMappings.map(DungeonAttribute.HEALTH, Attributes.MAX_HEALTH);
 * AttributeMappings.map(DungeonAttribute.REACH, AttributeMapping.scaled(Attributes.ENTITY_INTERACTION_RANGE, 0.5));
 * AttributeMappings.unmap(DungeonAttribute.SIZE);
 * }</pre>
 */
public final class AttributeMappings {
	private static final Map<DungeonAttribute, AttributeMapping> MAPPINGS = new EnumMap<>(DungeonAttribute.class);

	static {
		resetToDefaults();
	}

	private AttributeMappings() {
	}

	/** Map an attribute 1:1 onto a vanilla attribute. */
	public static void map(DungeonAttribute attribute, Holder<Attribute> vanilla) {
		map(attribute, AttributeMapping.direct(vanilla));
	}

	/** Map an attribute onto a vanilla attribute using a custom conversion. */
	public static synchronized void map(DungeonAttribute attribute, AttributeMapping mapping) {
		MAPPINGS.put(attribute, mapping);
	}

	/** Remove the mapping; the attribute then has no effect on vanilla stats. */
	public static synchronized void unmap(DungeonAttribute attribute) {
		MAPPINGS.remove(attribute);
	}

	public static synchronized Optional<AttributeMapping> get(DungeonAttribute attribute) {
		return Optional.ofNullable(MAPPINGS.get(attribute));
	}

	public static boolean isMapped(DungeonAttribute attribute) {
		return get(attribute).isPresent();
	}

	/** Reverse lookup: which Dungeon attribute (if any) drives the given vanilla attribute. */
	public static synchronized Optional<DungeonAttribute> fromVanilla(Holder<Attribute> vanilla) {
		for (Map.Entry<DungeonAttribute, AttributeMapping> entry : MAPPINGS.entrySet()) {
			if (entry.getValue().target().equals(vanilla)) return Optional.of(entry.getKey());
		}
		return Optional.empty();
	}

	public static synchronized Map<DungeonAttribute, AttributeMapping> all() {
		return Collections.unmodifiableMap(new EnumMap<>(MAPPINGS));
	}

	public static synchronized void resetToDefaults() {
		MAPPINGS.clear();
		for (DungeonAttribute attribute : DungeonAttribute.values()) {
			attribute.defaultMapping().ifPresent(m -> MAPPINGS.put(attribute, m));
		}
	}
}
