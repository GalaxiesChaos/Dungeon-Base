package me.chaos.dun_base.event.context;

import me.chaos.dun_base.event.EventContext;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Damage that <b>has been</b> applied. Read-only.
 * <p>
 * Used by {@link me.chaos.dun_base.event.DungeonEvents#AFTER_ATTACK} (subject = attacker)
 * and {@link me.chaos.dun_base.event.DungeonEvents#AFTER_HURT} (subject = victim).
 */
public class DamageResultContext extends EventContext implements HasDamageSource {
	private final @Nullable LivingEntity attacker;
	private final LivingEntity victim;
	private final DamageSource source;
	private final float baseAmount;
	private final float damageTaken;
	private final boolean blocked;

	public DamageResultContext(LivingEntity subject, @Nullable LivingEntity attacker, LivingEntity victim,
							   DamageSource source, float baseAmount, float damageTaken, boolean blocked) {
		super(subject);
		this.attacker = attacker;
		this.victim = victim;
		this.source = source;
		this.baseAmount = baseAmount;
		this.damageTaken = damageTaken;
		this.blocked = blocked;
	}

	public Optional<LivingEntity> attacker() {
		return Optional.ofNullable(attacker);
	}

	public LivingEntity victim() {
		return victim;
	}

	public DamageSource source() {
		return source;
	}

	public boolean isSubjectVictim() {
		return subject() == victim;
	}

	@Override
	public Optional<LivingEntity> target() {
		return isSubjectVictim() ? attacker() : Optional.of(victim);
	}

	/** Damage before armor, enchantments and absorption. */
	public float baseAmount() {
		return baseAmount;
	}

	/** Health actually lost by the victim. */
	public float damageTaken() {
		return damageTaken;
	}

	/** True if the damage was blocked by a shield. */
	public boolean blocked() {
		return blocked;
	}
}
