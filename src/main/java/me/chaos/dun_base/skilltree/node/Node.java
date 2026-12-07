package me.chaos.dun_base.skilltree.node;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import java.util.Objects;

/**
 * A single unlockable node of the skill tree.
 * Subclasses define what unlocking does via {@link #apply} and how to undo it via {@link #remove}.
 */
public abstract class Node {
	private final String name;
	private final Identifier id;
	private final int cost;

	protected Node(String name, Identifier id, int cost) {
		if (cost < 0) throw new IllegalArgumentException("cost must be >= 0");
		this.name = Objects.requireNonNull(name, "name");
		this.id = Objects.requireNonNull(id, "id");
		this.cost = cost;
	}

	public String name() {
		return name;
	}

	public Identifier id() {
		return id;
	}

	public int cost() {
		return cost;
	}

	/** Applies the node's bonus to the entity (called when the node is unlocked or the entity is loaded). */
	public abstract void apply(LivingEntity entity);

	/** Removes the node's bonus again (called when the node is refunded). */
	public abstract void remove(LivingEntity entity);
}
