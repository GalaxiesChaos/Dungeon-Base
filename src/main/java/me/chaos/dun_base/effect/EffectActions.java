package me.chaos.dun_base.effect;

import me.chaos.dun_base.event.Cancellable;
import me.chaos.dun_base.event.EventContext;
import me.chaos.dun_base.event.context.DamageContext;
import me.chaos.dun_base.event.context.DamageResultContext;
import me.chaos.dun_base.event.context.DeathContext;
import me.chaos.dun_base.event.context.HealContext;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/** Ready-made {@link EffectAction}s. Chain them with {@link EffectAction#andThen}. */
public final class EffectActions {
	private EffectActions() {
	}

	// ---- general -------------------------------------------------------------------------

	public static <C extends EventContext> EffectAction<C> heal(EffectTarget who, float amount) {
		return ctx -> who.resolve(ctx).ifPresent(e -> e.heal(amount));
	}

	/**
	 * Deals extra damage. Damage to another entity is credited to the subject (counts as its attack,
	 * so it triggers its {@code BEFORE_ATTACK} effects — but never the effect that caused it).
	 */
	public static <C extends EventContext> EffectAction<C> damage(EffectTarget who, float amount) {
		return ctx -> who.resolve(ctx).ifPresent(e -> {
			DamageSource source = e == ctx.subject()
					? ctx.level().damageSources().magic()
					: ctx.level().damageSources().mobAttack(ctx.subject());
			e.hurtServer(ctx.level(), source, amount);
		});
	}

	/** Gives a potion effect, e.g. {@code mobEffect(TARGET, MobEffects.SLOWNESS, 60, 0)}. */
	public static <C extends EventContext> EffectAction<C> mobEffect(EffectTarget who, Holder<MobEffect> effect,
																	  int durationTicks, int amplifier) {
		return ctx -> who.resolve(ctx).ifPresent(e ->
				e.addEffect(new MobEffectInstance(effect, durationTicks, amplifier), ctx.subject()));
	}

	public static <C extends EventContext> EffectAction<C> ignite(EffectTarget who, float seconds) {
		return ctx -> who.resolve(ctx).ifPresent(e -> e.igniteForSeconds(seconds));
	}

	/** Cancels the event (damage, heal, death, ...). */
	public static <C extends EventContext & Cancellable> EffectAction<C> cancel() {
		return Cancellable::cancel;
	}

	// ---- damage / heal / death -----------------------------------------------------------

	public static EffectAction<DamageContext> multiplyDamage(float factor) {
		return ctx -> ctx.multiplyAmount(factor);
	}

	public static EffectAction<DamageContext> addDamage(float amount) {
		return ctx -> ctx.addAmount(amount);
	}

	public static EffectAction<HealContext> multiplyHeal(float factor) {
		return ctx -> ctx.multiplyAmount(factor);
	}

	/** Heals the attacker by {@code fraction} of the health the victim actually lost. Use with {@code AFTER_ATTACK}. */
	public static EffectAction<DamageResultContext> lifesteal(float fraction) {
		return ctx -> {
			if (ctx.isSubjectVictim()) return;
			LivingEntity attacker = ctx.subject();
			float amount = ctx.damageTaken() * fraction;
			if (amount > 0) attacker.heal(amount);
		};
	}

	/** Prevents the death and sets the subject's health to {@code health}. Use with {@code DEATH}. */
	public static EffectAction<DeathContext> preventDeath(float health) {
		return ctx -> {
			ctx.cancel();
			ctx.subject().setHealth(Math.max(1, health));
		};
	}
}
