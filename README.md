# Dungeon-Base

Fabric mod (Minecraft 26.3) providing the base systems for dungeon gameplay.

## Documentation

- [Attributes](docs/attributes.md) — Dungeon attributes and their mapping to vanilla attributes
- [Events](docs/events.md) — typed server-side gameplay events (damage, kill, death, heal, tick, ...)
- [Effects](docs/effects.md) — passive abilities: *trigger event + condition → action*
- [Skill tree nodes](docs/skill-tree.md) — attribute and effect nodes

## Package overview

```
me.chaos.dun_base
├── attribute        Dungeon attributes, vanilla mappings, entity helpers
├── event            DungeonEvent, DungeonEvents, priorities, Fabric/mixin hooks
│   └── context      Context classes passed to event listeners
├── effect           Effect, Condition, EffectAction, Conditions, EffectActions, ActiveEffects
├── skilltree.node   Node, AttributeNode, EffectNode
└── mixin            LivingEntity damage & heal hooks
```

## Setup

For setup instructions, please see the [Fabric Documentation page](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up) related to the IDE that you are using.

Build with `./gradlew build`.

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.
