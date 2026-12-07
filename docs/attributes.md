# Attribute system

Package: `me.chaos.dun_base.attribute`

Dungeon-Base has its own attributes (`DungeonAttribute`) which are stored on top of vanilla
Minecraft attributes. Each Dungeon attribute can be *mapped* to a vanilla attribute; the mapping
converts between Dungeon units and vanilla units.

| Type | Purpose |
|------|---------|
| `DungeonAttribute` | Enum of all attributes: id, default value, default mapping. |
| `AttributeMapping` | How one attribute maps to a vanilla one (`direct`, `scaled`, `custom`). |
| `AttributeMappings` | Runtime table of mappings — change, remove, reset. |
| `DungeonAttributes` | Read/write attribute values and modifiers on entities (in Dungeon units). |

## Attributes

| Attribute | Id | Default | Vanilla attribute |
|-----------|----|--------:|-------------------|
| `HEALTH` | `health` | 20 | `max_health` |
| `DEFENSE` | `defense` | 0 | `armor` |
| `TOUGHNESS` | `toughness` | 0 | `armor_toughness` |
| `STRENGTH` | `strength` | 1 | `attack_damage` |
| `ATTACK_SPEED` | `attack_speed` | 4 | `attack_speed` |
| `REACH` | `reach` | 3 | `entity_interaction_range` |
| `SIZE` | `size` | 1 | `scale` |

## Usage

```java
double strength = DungeonAttributes.getValue(player, DungeonAttribute.STRENGTH);
DungeonAttributes.setBaseValue(player, DungeonAttribute.HEALTH, 30);

// permanent +5 defense (saved with the entity), id makes it removable/replaceable
DungeonAttributes.addModifier(player, DungeonAttribute.DEFENSE, DungeonBase.id("iron_skin"),
        5, AttributeModifier.Operation.ADD_VALUE, true);
DungeonAttributes.removeModifier(player, DungeonAttribute.DEFENSE, DungeonBase.id("iron_skin"));

// change mappings at runtime
AttributeMappings.map(DungeonAttribute.REACH, AttributeMapping.scaled(Attributes.ENTITY_INTERACTION_RANGE, 0.5));
AttributeMappings.unmap(DungeonAttribute.SIZE);
AttributeMappings.resetToDefaults();
```

Notes:

- All values passed in and returned are in **Dungeon units**.
- Reading an unmapped attribute (or one the entity doesn't have) returns its default value;
  writing returns `false`.
- `ADD_VALUE` modifiers are converted to vanilla units; this is exact for `direct`/`scaled`
  mappings and approximate for non-linear `custom` mappings. Multiplier operations are passed
  through unchanged.
- Lowering `HEALTH` clamps the current health to the new maximum.
- Changing a mapping does not migrate modifiers already applied to entities.
