package me.chaos.dun_base.attribute;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;

import java.util.Objects;
import java.util.function.DoubleUnaryOperator;

/**
 * Describes how one {@link DungeonAttribute} is translated into a vanilla Minecraft attribute.
 *
 * @param target   the vanilla attribute, e.g. {@code Attributes.MAX_HEALTH}
 * @param toVanilla converts a Dungeon value into the vanilla value (e.g. 100% speed -> 0.1)
 * @param fromVanilla the inverse of {@code toVanilla}
 */
public record AttributeMapping(Holder<Attribute> target, DoubleUnaryOperator toVanilla, DoubleUnaryOperator fromVanilla) {

	public AttributeMapping {
		Objects.requireNonNull(target, "target");
		Objects.requireNonNull(toVanilla, "toVanilla");
		Objects.requireNonNull(fromVanilla, "fromVanilla");
	}

	/** 1:1 mapping: the Dungeon value is the vanilla value. */
	public static AttributeMapping direct(Holder<Attribute> target) {
		return new AttributeMapping(target, DoubleUnaryOperator.identity(), DoubleUnaryOperator.identity());
	}

	/** Linear mapping: {@code vanilla = dungeon * factor}. */
	public static AttributeMapping scaled(Holder<Attribute> target, double factor) {
		if (factor == 0) throw new IllegalArgumentException("factor must not be 0");
		return new AttributeMapping(target, v -> v * factor, v -> v / factor);
	}

	/** Fully custom conversion in both directions. */
	public static AttributeMapping custom(Holder<Attribute> target, DoubleUnaryOperator toVanilla, DoubleUnaryOperator fromVanilla) {
		return new AttributeMapping(target, toVanilla, fromVanilla);
	}

	public double toVanilla(double dungeonValue) {
		return toVanilla.applyAsDouble(dungeonValue);
	}

	public double fromVanilla(double vanillaValue) {
		return fromVanilla.applyAsDouble(vanillaValue);
	}
}
