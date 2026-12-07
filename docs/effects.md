# Effect system

Package: `me.chaos.dun_base.effect`

An **effect** is a passive ability of the form

> **when** *trigger event* happens **and** *condition* holds **then** run *action*
> (at most once every *cooldown* ticks)

Effects are built on the [event system](events.md): the trigger is a `DungeonEvent`, and the
condition and action receive that event's context.

## Building blocks

| Type | Purpose |
|------|---------|
| `Effect<C>` | The effect definition (id, trigger, condition, action, cooldown). Created with `Effect.builder(...)`. |
| `Condition<C>` | `boolean test(C ctx)`. Combine with `and`, `or`, `negate`, `Condition.allOf/anyOf`. |
| `EffectAction<C>` | `void apply(C ctx)` — the "TriggerEffect". Chain with `andThen`. |
| `EffectTarget` | `SELF` (the subject) or `TARGET` (the other entity of the event). |
| `Conditions` | Ready-made conditions. |
| `EffectActions` | Ready-made actions. |
| `EffectRegistry` | All effects by id. An effect must be registered to be granted. |
| `ActiveEffects` | Which effects an entity has (grant / revoke / query, cooldowns). |
| `EffectDispatcher` | Glue: listens to all events and runs the matching effects of the subject. |

## Defining an effect

Define effects as constants and make sure the class is loaded during mod initialization.

```java
public final class ModEffects {
    /** 25 % chance on hit to heal for 20 % of the damage dealt. */
    public static final Effect<DamageResultContext> VAMPIRISM =
            Effect.builder(DungeonBase.id("vampirism"), DungeonEvents.AFTER_ATTACK)
                    .condition(Conditions.chance(0.25))
                    .action(EffectActions.lifesteal(0.2f))
                    .cooldown(40) // 2 seconds
                    .register();

    /** Projectiles deal +30 % damage. */
    public static final Effect<DamageContext> MARKSMAN =
            Effect.builder(DungeonBase.id("marksman"), DungeonEvents.BEFORE_ATTACK)
                    .condition(Conditions.isProjectile())
                    .action(EffectActions.multiplyDamage(1.3f))
                    .register();

    /** When hit below 30 % health: gain Resistance II for 5 s and slow the attacker. */
    public static final Effect<DamageResultContext> LAST_STAND =
            Effect.builder(DungeonBase.id("last_stand"), DungeonEvents.AFTER_HURT)
                    .condition(Conditions.healthBelow(EffectTarget.SELF, 0.3f))
                    .action(EffectActions.mobEffect(EffectTarget.SELF, MobEffects.RESISTANCE, 100, 1))
                    .action(EffectActions.mobEffect(EffectTarget.TARGET, MobEffects.SLOWNESS, 60, 0))
                    .cooldown(20 * 30)
                    .register();

    /** Survive a lethal hit once every 5 minutes. */
    public static final Effect<DeathContext> SECOND_WIND =
            Effect.builder(DungeonBase.id("second_wind"), DungeonEvents.DEATH)
                    .action(EffectActions.preventDeath(4))
                    .cooldown(20 * 60 * 5)
                    .register();

    /** Regenerate 1 HP every 5 seconds. */
    public static final Effect<TickContext> REGENERATION =
            Effect.builder(DungeonBase.id("regeneration"), DungeonEvents.TICK)
                    .condition(Conditions.everyTicks(100))
                    .action(EffectActions.heal(EffectTarget.SELF, 1))
                    .register();

    public static void init() {} // call from onInitialize() to load the class
}
```

Rules:

- Multiple `.condition(...)` calls are **AND**-combined. For OR use `a.or(b)` or `Condition.anyOf(...)`.
- Multiple `.action(...)` calls run in order.
- A condition/action written for a general context works for specific ones: every
  `Condition<EventContext>` can be used on any event. Damage conditions like `isProjectile()` work
  on every context implementing `HasDamageSource`. Using a condition on an event whose context
  doesn't fit (e.g. `damageAtLeast` on `TICK`) is a **compile error**.
- Custom logic is just a lambda:

  ```java
  .condition(ctx -> ctx.subject().isInWater())
  .action(ctx -> ctx.subject().sendSystemMessage(Component.literal("Proc!")))
  ```

## Granting effects

```java
ActiveEffects.grant(player, ModEffects.VAMPIRISM);
ActiveEffects.revoke(player, ModEffects.VAMPIRISM);
ActiveEffects.has(player, ModEffects.VAMPIRISM);
ActiveEffects.effects(player);                 // List<Effect<?>>
ActiveEffects.remainingCooldown(player, effect, tick);
```

- Granted effects are stored on the entity (Fabric data attachment `dungeon-base:effects`),
  **saved** with the world and **kept on death/respawn**.
- Cooldowns are not saved; they reset on relog/restart.
- Effects work on any `LivingEntity`, but `TICK` only fires for players.
- If an effect id is saved on an entity but no longer registered (e.g. removed in an update),
  it is ignored, not deleted.

## How an effect runs

For every fired event, `EffectDispatcher` (a `NORMAL` priority listener on every event) does:

1. take the event's **subject** and its granted effects,
2. keep those whose trigger is this event,
3. skip if on **cooldown**,
4. test the **condition**,
5. run the **action**, then start the cooldown.

Safety:

- An effect never re-triggers itself on the same entity while its action is running
  (e.g. "on attack: deal extra damage" does not loop endlessly).
- An exception inside a condition/action is logged; other effects still run.

## Built-in conditions (`Conditions`)

| Condition | Works on |
|-----------|----------|
| `chance(p)` | any |
| `everyTicks(n)` | any (meant for `TICK`) |
| `isPlayer(who)`, `isSneaking(who)` | any |
| `hasTarget()` | any |
| `healthBelow(who, fraction)`, `healthAtLeast(who, fraction)` | any |
| `attributeAtLeast(who, DungeonAttribute, value)` | any |
| `damageType(TagKey)`, `damageType(ResourceKey)`, `isProjectile()`, `isDirect()` | contexts with a damage source |
| `damageAtLeast(amount)` | `DamageContext` |

## Built-in actions (`EffectActions`)

| Action | Works on |
|--------|----------|
| `heal(who, amount)` | any |
| `damage(who, amount)` | any — damage to others is credited to the subject |
| `mobEffect(who, effect, ticks, amplifier)` | any |
| `ignite(who, seconds)` | any |
| `cancel()` | cancellable contexts |
| `multiplyDamage(f)`, `addDamage(x)` | `DamageContext` |
| `multiplyHeal(f)` | `HealContext` |
| `lifesteal(fraction)` | `DamageResultContext` (attacker side) |
| `preventDeath(health)` | `DeathContext` |
