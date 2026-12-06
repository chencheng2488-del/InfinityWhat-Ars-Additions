# Infinity What: Ars Nouveau Additions

Optional **Ars Nouveau** add-on for **Infinity What** on **Minecraft 1.20.1 Forge**.
It turns the repetitive parts of Ars Nouveau — source production, source routing,
ritual waiting, glyph knowledge and familiar binding — into configurable quality-of-life
blocks and items.

**Infinity What**与**Ars Nouveau（新生魔艺）** 的联动附属，依赖 **Infinity What** 本体。
目标是把魔源生产、魔源布线、仪式读条、法术解锁、附魔/灌注等待和使魔绑定这些重复流程
变成可跳过的“轮椅”；所有跳过类功能默认关闭或低倍率，服务器可整体禁用。

## Features

| Feature | What it does |
|---|---|
| **Source Well** | Generates Source for adjacent/radius `ISourceTile`s; configurable rate, radius, sides and redstone control. |
| **Source Beacon / Anchor** | Wireless Source transfer over channels; conservation-preserving — the anchor can only send what the beacon actually extracted. |
| **Channel Linker** | Pairs beacon/anchor endpoints. |
| **Omniscient Spellbook** | Unlocks all glyphs/spells (disabled by default; permission/config gated). |
| **Better Ritual Brazier** | Keeps all vanilla brazier behavior, adds a configurable speed multiplier (1–100), optional free source/materials, and a warning tooltip. |
| **Ritual Brazier Upgrade** | Converts a vanilla brazier in place without interrupting an active ritual. |
| **Arcane Accelerator** | Speeds up braziers, Enchanting Apparatus and Imbuement Chamber in a 3-block radius (1x–20x, server-capped, no stacking). |
| **Familiar Pact** | GUI listing all registered familiars, with model preview and explicit confirm before unlocking. |
| **Mana Ring** | QoL ring for players who run out of mana. |

The Source network is powered by **[Topolib](https://github.com/chencheng2488-del/Bandybus-Topolib)**:
graph topology, buffering, settlement, scanning and persistence live there, not in this add-on.

## Requirements

```text
Minecraft       1.20.1
Forge           47.x
Ars Nouveau     4.12+
Infinity What   2.2.0+
Topolib         1.0.0+
GeckoLib        4.4+
```

## Installation

1. Install Minecraft Forge 1.20.1.
2. Put **Infinity What**, **Ars Nouveau**, **GeckoLib**, **Topolib** and this add-on into `mods/`.
3. Launch the game. The add-on is client + server; both sides need the same jar.

Topolib dependency (JitPack):

```groovy
repositories { maven { url 'https://jitpack.io' } }
dependencies {
    modImplementation 'com.github.chencheng2488-del.Bandybus-Topolib:topolib-forge-1.20.1:v1.0.2'
}
```

## Building

```text
./gradlew build
```

Java 17. The build produces `build/libs/Infwhat_Ars_Additions-1.20.1-Forge-<version>.jar`.

## Status

- Forge 1.20.1, feature-complete for the current scope.
- Tested against a production Forge server with Ars Nouveau 4.12.7; Topolib event audit
  reports `settlements=837`, `nodes=32`.
- Not yet published on CurseForge/Modrinth.

## License

Apache License 2.0.
