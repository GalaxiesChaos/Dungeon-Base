package me.chaos.dun_base.skilltree.node;

import me.chaos.dun_base.effect.ActiveEffects;
import me.chaos.dun_base.effect.Effect;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import java.util.Objects;

/** Node that grants an {@link Effect} (see {@link ActiveEffects}). */
public class EffectNode extends Node {
	private final Effect<?> effect;

	public EffectNode(String name, Identifier id, int cost, Effect<?> effect) {
		super(name, id, cost);
		this.effect = Objects.requireNonNull(effect, "effect");
	}

	public Effect<?> effect() {
		return effect;
	}

	@Override
	public void apply(LivingEntity entity) {
		ActiveEffects.grant(entity, effect);
	}

	@Override
	public void remove(LivingEntity entity) {
		ActiveEffects.revoke(entity, effect);
	}
}
