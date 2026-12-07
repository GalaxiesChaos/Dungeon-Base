package me.chaos.dun_base.event.context;

import me.chaos.dun_base.event.EventContext;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

/** The subject killed another entity ({@link #victim()}). */
public class KillContext extends EventContext implements HasDamageSource {
	private final LivingEntity victim;
	private final DamageSource source;

	public KillContext(LivingEntity killer, LivingEntity victim, DamageSource source) {
		super(killer);
		this.victim = victim;
		this.source = source;
	}

	public LivingEntity victim() {
		return victim;
	}

	public DamageSource source() {
		return source;
	}

	@Override
	public Optional<LivingEntity> target() {
		return Optional.of(victim);
	}
}
