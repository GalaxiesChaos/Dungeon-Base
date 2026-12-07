# Skill tree nodes

Package: `me.chaos.dun_base.skilltree.node`

A `Node` is one unlockable entry of the skill tree with a display `name`, a unique `id`
(`Identifier`) and a `cost`. Each node type knows how to apply and remove its bonus.

| Node | Effect of `apply(entity)` | `remove(entity)` |
|------|---------------------------|------------------|
| `AttributeNode` | Adds a permanent attribute modifier (id = node id) via `DungeonAttributes` | Removes the modifier |
| `EffectNode` | Grants an `Effect` via `ActiveEffects` | Revokes the effect |

```java
Node tough = new AttributeNode("Tough", DungeonBase.id("tough"), 1, DungeonAttribute.HEALTH, 4);
Node vamp  = new EffectNode("Vampirism", DungeonBase.id("vampirism_node"), 3, ModEffects.VAMPIRISM);

tough.apply(player);
vamp.apply(player);
```

Both bonuses are saved with the entity (permanent modifiers / persistent effect attachment), so
`apply` only has to be called when a node is unlocked, not on every login.

Not implemented yet: the tree structure itself (parents/requirements), skill points and saving
which nodes a player unlocked.
