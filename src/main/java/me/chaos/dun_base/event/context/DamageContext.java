package me.chaos.dun_base.event.context;

import me.chaos.dun_base.event.Cancellable;
import me.chaos.dun_base.event.EventContext;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Damage that is <b>about to be</b> applied. The amount can still be changed and the damage cancelled.
 * <p>
 * Used by {@link me.chaos.dun_base.event.DungeonEvents#BEFORE_ATTACK} (subject = attacker)
 * and {@link me.chaos.dun_base.event.DungeonEvents#BEFORE_HURT} (subject = victim).
 * The amount is the raw incoming damage, before armor, enchantments and effects are applied by vanilla.
 */
public class DamageContext extends EventContext implements Cancellable, HasDamageSource {
	private final @Nullable LivingEntity attacker;
	private final LivingEntity victim;
	private final DamageSource source;
	private final float originalAmount;
	private float amount;
	private boolean cancelled;

	public DamageContext(LivingEntity subject, @Nullable LivingEntity attacker, LivingEntity victim,
						 DamageSource source, float amount) {
		super(subject);
		this.attacker = attacker;
		this.victim = victim;
		this.source = source;
		this.originalAmount = amount;
		this.amount = amount;
	}

	/** The living entity responsible for the damage (also for projectiles), if any. */
	public Optional<LivingEntity> attacker() {
		return Optional.ofNullable(attacker);
	}

	public LivingEntity victim() {
		return victim;
	}

	public DamageSource source() {
		return source;
	}

	/** True if the subject is the one being damaged. */
	public boolean isSubjectVictim() {
		return subject() == victim;
	}

	@Override
	public Optional<LivingEntity> target() {
		return isSubjectVictim() ? attacker() : Optional.of(victim);
	}

	/** The amount before any listener changed it. */
	public float originalAmount() {
		return originalAmount;
	}

	public float amount() {
		return amount;
	}

	public void setAmount(float amount) {
		this.amount = Math.max(0, amount);
	}

	public void addAmount(float bonus) {
		setAmount(amount + bonus);
	}

	public void multiplyAmount(float factor) {
		setAmount(amount * factor);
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
