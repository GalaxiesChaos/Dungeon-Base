package me.chaos.dun_base.event.context;

import me.chaos.dun_base.event.Cancellable;
import me.chaos.dun_base.event.EventContext;
import net.minecraft.world.entity.LivingEntity;

/** The subject is about to regain health. The amount can be changed or the heal cancelled. */
public class HealContext extends EventContext implements Cancellable {
	private final float originalAmount;
	private float amount;
	private boolean cancelled;

	public HealContext(LivingEntity subject, float amount) {
		super(subject);
		this.originalAmount = amount;
		this.amount = amount;
	}

	public float originalAmount() {
		return originalAmount;
	}

	public float amount() {
		return amount;
	}

	public void setAmount(float amount) {
		this.amount = Math.max(0, amount);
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
