# Event system

Package: `me.chaos.dun_base.event`

The event system turns things that happen in the game (damage, kills, ticks, ...) into typed
Java events that any code can listen to. It is the foundation of the [effect system](effects.md).

All events fire **only on the logical server**.

## Core types

| Type | Purpose |
|------|---------|
| `DungeonEvent<C>` | One event. Listeners subscribe with `register(...)`, the event is fired with `fire(ctx)`. |
| `EventContext` | Base class of the data passed to listeners. Has a `subject()` and an optional `target()`. |
| `Cancellable` | Implemented by contexts whose action can be prevented (`cancel()`). |
| `EventPriority` | `HIGHEST` → `HIGH` → `NORMAL` → `LOW` → `LOWEST` → `MONITOR`. |
| `DungeonEvents` | All built-in events plus a registry (`byId`, `all`, `register`). |
| `DungeonEventHooks` | Bridges vanilla / Fabric API callbacks into `DungeonEvents`. |

### Subject and target

Every context has a **subject**: the entity the event is about, and whose effects are triggered.
If a second entity is involved, it is the **target**.

| Event | Subject | Target |
|-------|---------|--------|
| `BEFORE_ATTACK` / `AFTER_ATTACK` | attacker | victim |
| `BEFORE_HURT` / `AFTER_HURT` | victim | attacker (if living) |
| `KILL` | killer | killed entity |
| `DEATH` | dying entity | killer (if living) |
| `HEAL`, `TICK`, `BLOCK_BREAK`, `RESPAWN` | the entity/player | – |

This is what lets generic conditions and actions (`EffectTarget.SELF` / `EffectTarget.TARGET`)
work with any event.

## Built-in events

| Event | Context | Cancellable | Modifiable | Fired from |
|-------|---------|:-----------:|------------|------------|
| `BEFORE_ATTACK` | `DamageContext` | ✔ | damage amount | `LivingEntityDamageMixin` (`LivingEntity#hurtServer`) |
| `BEFORE_HURT` | `DamageContext` | ✔ | damage amount | `LivingEntityDamageMixin` |
| `AFTER_ATTACK` | `DamageResultContext` | – | – | Fabric `ServerLivingEntityEvents.AFTER_DAMAGE` |
| `AFTER_HURT` | `DamageResultContext` | – | – | Fabric `ServerLivingEntityEvents.AFTER_DAMAGE` |
| `KILL` | `KillContext` | – | – | Fabric `ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY` |
| `DEATH` | `DeathContext` | ✔ | – | Fabric `ServerLivingEntityEvents.ALLOW_DEATH` |
| `HEAL` | `HealContext` | ✔ | heal amount | `LivingEntityHealMixin` (`LivingEntity#heal`) |
| `TICK` | `TickContext` | – | – | Fabric `ServerTickEvents.END_LEVEL_TICK` (players only) |
| `BLOCK_BREAK` | `BlockBreakContext` | – | – | Fabric `PlayerBlockBreakEvents.AFTER` |
| `RESPAWN` | `RespawnContext` | – | – | Fabric `ServerPlayerEvents.AFTER_RESPAWN` |

Notes:

- **Damage order:** `BEFORE_ATTACK` (attacker) runs first, its resulting amount is passed into
  `BEFORE_HURT` (victim). Cancelling either cancels the damage. The amount is the *raw* damage,
  before armor, enchantments and resistance; `AFTER_*` reports both the base amount and the health
  actually lost (`damageTaken()`).
- **Attacker** is `DamageSource#getEntity()`, so the shooter of an arrow counts as the attacker.
- **`DEATH`:** when you cancel it, give the entity health back (e.g. `setHealth(1)`), otherwise it
  stays at 0 HP. `EffectActions.preventDeath(health)` does both.
- **`TICK`** fires every tick for every living player. Use `TickContext#isEvery(n)` or
  `Conditions.everyTicks(n)` for slower intervals; keep tick listeners cheap.

## Usage

### Listening

```java
// +50 % damage for every attack by a sneaking player
DungeonEvents.BEFORE_ATTACK.register(ctx -> {
    if (ctx.subject().isShiftKeyDown()) ctx.multiplyAmount(1.5f);
});

// Make players immune to fall damage, runs before NORMAL listeners
DungeonEvents.BEFORE_HURT.register(EventPriority.HIGH, ctx -> {
    if (ctx.source().is(DamageTypes.FALL)) ctx.cancel();
});

// Unregister later
EventListener<TickContext> listener = DungeonEvents.TICK.register(ctx -> { ... });
DungeonEvents.TICK.unregister(listener);
```

### Rules for listeners

- Listeners are called in priority order; same priority → registration order.
- Once a `Cancellable` context is cancelled, the remaining listeners are skipped **except** `MONITOR`.
- `MONITOR` listeners should only observe (logging, statistics), never modify.
- An exception in a listener is logged and the next listener still runs — a broken listener can't
  crash the server or break vanilla behaviour.
- Listeners may (un)register other listeners while an event is firing.

### Custom events

Addons can add their own events; they automatically work with effects as well.

```java
public class ManaContext extends EventContext {
    private final int spent;
    public ManaContext(LivingEntity subject, int spent) { super(subject); this.spent = spent; }
    public int spent() { return spent; }
}

public static final DungeonEvent<ManaContext> MANA_SPENT =
        DungeonEvents.register(DungeonBase.id("mana_spent"), ManaContext.class);

// wherever mana is spent:
MANA_SPENT.fire(new ManaContext(player, 10));
```

If the event can be prevented, implement `Cancellable` in the context and check
`fire(ctx).isCancelled()`. If it carries a `DamageSource`, implement `HasDamageSource` so the
damage conditions work with it.
