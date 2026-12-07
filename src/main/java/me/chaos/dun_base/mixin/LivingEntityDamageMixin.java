package me.chaos.dun_base.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.chaos.dun_base.event.DungeonEventHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

/** Fires {@code BEFORE_ATTACK} / {@code BEFORE_HURT} so listeners can change or cancel incoming damage. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {
	@WrapMethod(method = "hurtServer")
	private boolean dungeonBase$fireDamageEvents(ServerLevel level, DamageSource source, float amount, Operation<Boolean> original) {
		float modified = DungeonEventHooks.fireBeforeDamage((LivingEntity) (Object) this, source, amount);
		if (modified < 0) return false;
		return original.call(level, source, modified);
	}
}
