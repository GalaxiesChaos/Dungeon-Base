package me.chaos.dun_base.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.chaos.dun_base.event.DungeonEvents;
import me.chaos.dun_base.event.context.HealContext;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

/** Fires {@code HEAL} so listeners can change or cancel healing. Server side only. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityHealMixin {
	@WrapMethod(method = "heal")
	private void dungeonBase$fireHealEvent(float amount, Operation<Void> original) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.level().isClientSide() || amount <= 0 || !DungeonEvents.HEAL.hasListeners()) {
			original.call(amount);
			return;
		}
		HealContext ctx = DungeonEvents.HEAL.fire(new HealContext(self, amount));
		if (!ctx.isCancelled() && ctx.amount() > 0) original.call(ctx.amount());
	}
}
