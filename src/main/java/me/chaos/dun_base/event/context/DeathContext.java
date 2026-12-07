package me.chaos.dun_base.event.context;

import me.chaos.dun_base.event.Cancellable;
import me.chaos.dun_base.event.EventContext;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

/**
 * The subject is about to die. Cancelling prevents the death; the listener that cancels
 * is responsible for giving the entity health back (otherwise it stays at 0 HP and dies
 * on the next hit), e.g. {@code ctx.subject().setHealth(1)}.
 */
public class DeathContext extends EventContext implements Cancellable, HasDamageSource {
	private final DamageSource source;
	private final float damage;
	private boolean cancelled;

	public DeathContext(LivingEntity subject, DamageSource source, float damage) {
		super(subject);
		this.source = source;
		this.damage = damage;
	}

	public DamageSource source() {
		return source;
	}

	/** The damage of the killing blow. */
	public float damage() {
		return damage;
	}

	/** The killer, if a living entity is responsible. */
	@Override
	public Optional<LivingEntity> target() {
		return source.getEntity() instanceof LivingEntity killer ? Optional.of(killer) : Optional.empty();
	}

	@Override
	public boolean isCancelled() {
		return cancelled;
	}

	@Override
	public void setCancelled(boolean cancelled) {
		this.cancelled = cancelled;
	}
}
