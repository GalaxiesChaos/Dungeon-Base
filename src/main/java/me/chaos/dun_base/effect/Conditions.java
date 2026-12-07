package me.chaos.dun_base.effect;

import me.chaos.dun_base.attribute.DungeonAttribute;
import me.chaos.dun_base.attribute.DungeonAttributes;
import me.chaos.dun_base.event.EventContext;
import me.chaos.dun_base.event.context.DamageContext;
import me.chaos.dun_base.event.context.HasDamageSource;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Ready-made {@link Condition}s. Combine them with {@link Condition#and}, {@link Condition#or}, {@link Condition#negate}. */
public final class Conditions {
	private Conditions() {
	}

	// ---- general -------------------------------------------------------------------------

	/** Random roll, {@code probability} between 0 and 1. */
	public static <C extends EventContext> Condition<C> chance(double probability) {
		return ctx -> ctx.subject().getRandom().nextDouble() < probability;
	}

	/** True every {@code ticks} server ticks. Mainly for {@code TICK} effects (20 ticks = 1 second). */
	public static <C extends EventContext> Condition<C> everyTicks(int ticks) {
		if (ticks <= 0) throw new IllegalArgumentException("ticks must be > 0");
		return ctx -> ctx.serverTick() % ticks == 0;
	}

	public static <C extends EventContext> Condition<C> isPlayer(EffectTarget who) {
		return ctx -> who.resolve(ctx).map(e -> e instanceof Player).orElse(false);
	}

	public static <C extends EventContext> Condition<C> isSneaking(EffectTarget who) {
		return ctx -> who.resolve(ctx).map(LivingEntity::isShiftKeyDown).orElse(false);
	}

	/** True if the event has a second entity at all. */
	public static <C extends EventContext> Condition<C> hasTarget() {
		return ctx -> ctx.target().isPresent();
	}

	/** Current health / max health is below {@code fraction} (0..1). */
	public static <C extends EventContext> Condition<C> healthBelow(EffectTarget who, float fraction) {
		return ctx -> who.resolve(ctx).map(e -> e.getHealth() < e.getMaxHealth() * fraction).orElse(false);
	}

	/** Current health / max health is at or above {@code fraction} (0..1). */
	public static <C extends EventContext> Condition<C> healthAtLeast(EffectTarget who, float fraction) {
		return ctx -> who.resolve(ctx).map(e -> e.getHealth() >= e.getMaxHealth() * fraction).orElse(false);
	}

	/** The Dungeon attribute value (in Dungeon units) is at least {@code value}. */
	public static <C extends EventContext> Condition<C> attributeAtLeast(EffectTarget who, DungeonAttribute attribute, double value) {
		return ctx -> who.resolve(ctx).map(e -> DungeonAttributes.getValue(e, attribute) >= value).orElse(false);
	}

	// ---- damage --------------------------------------------------------------------------

	/** The damage source has the given damage type tag, e.g. {@link DamageTypeTags#IS_FIRE}. */
	public static <C extends EventContext & HasDamageSource> Condition<C> damageType(TagKey<DamageType> tag) {
		return ctx -> ctx.source().is(tag);
	}

	/** The damage source is exactly the given damage type, e.g. {@code DamageTypes.FALL}. */
	public static <C extends EventContext & HasDamageSource> Condition<C> damageType(ResourceKey<DamageType> type) {
		return ctx -> ctx.source().is(type);
	}

	public static <C extends EventContext & HasDamageSource> Condition<C> isProjectile() {
		return damageType(DamageTypeTags.IS_PROJECTILE);
	}

	/** Direct melee/contact hit: the entity that dealt the damage is the attacker itself (no projectile). */
	public static <C extends EventContext & HasDamageSource> Condition<C> isDirect() {
		return ctx -> ctx.source().getEntity() != null && ctx.source().getEntity() == ctx.source().getDirectEntity();
	}

	/** The (current, possibly already modified) damage amount is at least {@code amount}. */
	public static Condition<DamageContext> damageAtLeast(float amount) {
		return ctx -> ctx.amount() >= amount;
	}
}
