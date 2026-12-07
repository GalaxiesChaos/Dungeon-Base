package me.chaos.dun_base.event;

import me.chaos.dun_base.event.context.*;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Bridges vanilla / Fabric API callbacks into {@link DungeonEvents}.
 * <p>
 * Sources:
 * <ul>
 *     <li>{@code BEFORE_ATTACK}, {@code BEFORE_HURT} — {@code LivingEntityDamageMixin} (wraps {@code LivingEntity#hurtServer})</li>
 *     <li>{@code HEAL} — {@code LivingEntityHealMixin} (wraps {@code LivingEntity#heal})</li>
 *     <li>{@code AFTER_ATTACK}, {@code AFTER_HURT} — {@link ServerLivingEntityEvents#AFTER_DAMAGE}</li>
 *     <li>{@code DEATH} — {@link ServerLivingEntityEvents#ALLOW_DEATH}</li>
 *     <li>{@code KILL} — {@link ServerEntityCombatEvents#AFTER_KILLED_OTHER_ENTITY}</li>
 *     <li>{@code TICK} — {@link ServerTickEvents#END_LEVEL_TICK}</li>
 *     <li>{@code BLOCK_BREAK} — {@link PlayerBlockBreakEvents#AFTER}</li>
 *     <li>{@code RESPAWN} — {@link ServerPlayerEvents#AFTER_RESPAWN}</li>
 * </ul>
 */
public final class DungeonEventHooks {
	private static boolean registered;

	private DungeonEventHooks() {
	}

	public static synchronized void register() {
		if (registered) return;
		registered = true;

		ServerLivingEntityEvents.AFTER_DAMAGE.register((victim, source, baseAmount, damageTaken, blocked) -> {
			LivingEntity attacker = attackerOf(source);
			if (attacker != null && DungeonEvents.AFTER_ATTACK.hasListeners()) {
				DungeonEvents.AFTER_ATTACK.fire(new DamageResultContext(attacker, attacker, victim, source, baseAmount, damageTaken, blocked));
			}
			DungeonEvents.AFTER_HURT.fire(new DamageResultContext(victim, attacker, victim, source, baseAmount, damageTaken, blocked));
		});

		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) ->
				!DungeonEvents.DEATH.fire(new DeathContext(entity, source, amount)).isCancelled());

		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((level, killer, killed, source) -> {
			if (killer instanceof LivingEntity living) {
				DungeonEvents.KILL.fire(new KillContext(living, killed, source));
			}
		});

		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (!DungeonEvents.TICK.hasListeners()) return;
			// copy: listeners may teleport/kill players, which modifies the list
			for (ServerPlayer player : List.copyOf(level.players())) {
				if (player.isAlive()) DungeonEvents.TICK.fire(new TickContext(player));
			}
		});

		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!level.isClientSide()) DungeonEvents.BLOCK_BREAK.fire(new BlockBreakContext(player, pos, state));
		});

		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
				DungeonEvents.RESPAWN.fire(new RespawnContext(newPlayer, alive)));
	}

	/**
	 * Fires {@code BEFORE_ATTACK} (if there is a living attacker) and then {@code BEFORE_HURT}.
	 * Called from the damage mixin.
	 *
	 * @return the final damage amount, or a negative value if the damage was cancelled
	 */
	public static float fireBeforeDamage(LivingEntity victim, DamageSource source, float amount) {
		LivingEntity attacker = attackerOf(source);
		if (attacker != null) {
			DamageContext attack = DungeonEvents.BEFORE_ATTACK.fire(new DamageContext(attacker, attacker, victim, source, amount));
			if (attack.isCancelled()) return -1;
			amount = attack.amount();
		}
		DamageContext hurt = DungeonEvents.BEFORE_HURT.fire(new DamageContext(victim, attacker, victim, source, amount));
		return hurt.isCancelled() ? -1 : hurt.amount();
	}

	/** The living entity responsible for the damage, e.g. the shooter of an arrow. */
	public static @Nullable LivingEntity attackerOf(DamageSource source) {
		return source.getEntity() instanceof LivingEntity living ? living : null;
	}
}
