package me.chaos.dun_base.event.context;

import net.minecraft.world.damagesource.DamageSource;

/**
 * Implemented by every context that carries a {@link DamageSource}
 * ({@link DamageContext}, {@link DamageResultContext}, {@link KillContext}, {@link DeathContext}),
 * so damage conditions like {@code Conditions.damageType(...)} work with all of them.
 */
public interface HasDamageSource {
	DamageSource source();
}
