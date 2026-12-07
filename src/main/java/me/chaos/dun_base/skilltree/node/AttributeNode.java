package me.chaos.dun_base.skilltree.node;

import me.chaos.dun_base.attribute.DungeonAttribute;
import me.chaos.dun_base.attribute.DungeonAttributes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.Objects;

/** Node that adds a permanent modifier to a {@link DungeonAttribute}. The modifier id is the node id. */
public class AttributeNode extends Node {
	private final DungeonAttribute attribute;
	private final double amount;
	private final AttributeModifier.Operation operation;

	public AttributeNode(String name, Identifier id, int cost, DungeonAttribute attribute,
						 double amount, AttributeModifier.Operation operation) {
		super(name, id, cost);
		this.attribute = Objects.requireNonNull(attribute, "attribute");
		this.amount = amount;
		this.operation = Objects.requireNonNull(operation, "operation");
	}

	/** Flat bonus ({@link AttributeModifier.Operation#ADD_VALUE}). */
	public AttributeNode(String name, Identifier id, int cost, DungeonAttribute attribute, double amount) {
		this(name, id, cost, attribute, amount, AttributeModifier.Operation.ADD_VALUE);
	}

	public DungeonAttribute attribute() {
		return attribute;
	}

	public double amount() {
		return amount;
	}

	public AttributeModifier.Operation operation() {
		return operation;
	}

	@Override
	public void apply(LivingEntity entity) {
		DungeonAttributes.addModifier(entity, attribute, id(), amount, operation, true);
	}

	@Override
	public void remove(LivingEntity entity) {
		DungeonAttributes.removeModifier(entity, attribute, id());
	}
}
