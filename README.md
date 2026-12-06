# Infinity What: Ars Nouveau Additions

简体中文 | [English](#english)

> **当前分支对应 Minecraft 1.19.2 / Forge。**（`main` 与 `1.20.1-NeoForge` 见各自分支。）

Infinity What 的可选 **Ars Nouveau（新生魔艺）** 联动附属。它把 Ars Nouveau 里重复出现的魔源生产、魔源布线、仪式读条、法术解锁、附魔/灌注等待和使魔绑定，做成可配置的方块与物品。

本体 `infwhat` 不依赖 Ars Nouveau，只有本附属需要。魔源网络的图、缓冲、结算、扫描与持久化由 [Topolib](https://github.com/chencheng2488-del/Bandybus-Topolib) 承担。

## 功能

- **魔源之泉 `source_well`**：持续向半径内的 `ISourceTile` 注入 Source；可调速率、半径、六面开关和红石控制。专用服务器默认关闭，管理员显式开启。
- **魔源信标 `source_beacon` / 魔源锚点 `source_anchor`**：用频道无线传输 Source，替代“中继 + 罐子 + 视线”的布线；按实际抽取量守恒，源不足时降额，不复制。跨维度默认关闭。
- **频道链接器 `channel_linker`**：配对信标与锚点，支持断开与频道管理。
- **全知法书 `omniscient_spellbook`**：右键解锁全部雕文/法术，或直接获得全法术法书；默认关闭，可配置是否消耗。
- **强化仪式火盆 `better_ritual_brazier`**：保留原版火盆全部功能，右键设置 1–100 倍速，可分别开启“免魔源”“免材料”；高倍率有重复结算/粒子风暴风险提示。
- **火盆升级 `ritual_brazier_upgrade`**：手持升级物品右键原版火盆，原地转换，正在进行的仪式不中断。
- **奥术加速器 `arcane_accelerator`**：半径 3 内加速仪式火盆、附魔装置和灌注室；1x–20x，服务器硬上限，多台不叠加。
- **使魔契约 `familiar_pact`**：GUI 列出全部已注册使魔，显示名称、注册 ID 与模型预览，确认后解锁。
- **无限魔力之环 `mana_ring`**：为玩家补充魔力的 QoL 物品，可配置回复速率。
- **服务器治理**：专用服务器开关、维度黑名单、倍率/速率上限，所有功能独立配置。

> 炮塔核心已移出本附属；荒野护符留给 Infinity What 本体下一版。

## 多版本计划

多版本可行性、优先级和执行步骤见
**[docs/PORTING_RESEARCH.md](docs/PORTING_RESEARCH.md)**（推荐顺序：1.20.1 NeoForge →
1.19.2 Forge → 1.21.1 NeoForge → 1.18.2 Forge）。

## 支持的版本

| 分支 | Minecraft | 加载器 | Ars Nouveau | Infinity What | Topolib | Java |
|---|---|---|---|---|---|---|
| `1.19.2-Forge` | 1.19.2 | Forge 43.5.2 | 3.22.3+ | 2.2.0+ | 1.0.0+ | 17 |\n| `1.20.1-NeoForge` | 1.20.1 | NeoForge 47.1.106 | 4.12.7+ | 2.2.0+ | 1.0.0+ | 17 |\n| `main` | 1.20.1 | Forge 47.4.10 | 4.12.7+ | 2.2.0+ | 1.0.0+ | 17 |

## 依赖

必需：

- **Infinity What** `infwhat` >= 2.2.0
- **Ars Nouveau** >= 4.12
- **GeckoLib** >= 4.4
- **Topolib** >= 1.0.0
- **Curios**（附属显式依赖；Ars Nouveau 本身也依赖）

本附属是客户端 + 服务端模组，两边需要同一个 jar。

## 安装

1. 安装 Minecraft 1.20.1 + Forge 47.x。
2. 将 **Infinity What 本体**、**Ars Nouveau**、**GeckoLib**、**Curios**、**Topolib** 和本附属放入 `mods/`。
3. 启动游戏。首次启动生成 `config/infwhat_ars.toml`。

Topolib 依赖（JitPack）：

```groovy
repositories { maven { url 'https://jitpack.io' } }
dependencies {
    modImplementation 'com.github.chencheng2488-del.Bandybus-Topolib:topolib-forge-1.20.1:v1.0.2'
}
```

## 配置

配置文件：`config/infwhat_ars.toml`。主要段落：

```toml
[source_well]           # 魔源之泉开关、专用服务器开关、速率/上限/半径、维度黑名单
[wireless]              # 无线网络开关、单频道上限、损耗、跨维度、端点数
[omniscient_spellbook]  # 全知法书开关、是否消耗
[better_brazier]        # 强化火盆开关、最高倍率、免魔源/免材料、升级是否消耗
[arcane_accelerator]    # 奥术加速器开关、最高倍率、半径
[mana_ring]             # 魔力之环开关、回复速率
[familiar_pact]         # 使魔契约开关、是否消耗、允许的使魔列表
```

所有“跳过”类功能默认关闭或低倍率；专用服务器默认不启用高倍率。

## 构建

```text
./gradlew build
```

Java 17。产物：`build/libs/Infwhat_Ars_Additions-1.19.2-Forge-<version>.jar`。

## 状态

- 1.20.1 Forge 功能完成；生产 Forge 服务器实测通过（Ars 4.12.7，Topolib 事件审计 `settlements=837`、`nodes=32`）。
- Mana Ring Curios 自测通过：`curios_capability=true`、`ring_slot=mana_ring`、`mana delta=100/tick`。
- 尚未发布到 CurseForge / Modrinth。

## 许可

Apache License 2.0。

---

## English

Optional **Ars Nouveau** add-on for **Infinity What** on **Minecraft 1.20.1 Forge**. It turns the repetitive parts of Ars Nouveau — source production, source routing, ritual waiting, glyph knowledge, enchanting/imbuement waiting and familiar binding — into configurable blocks and items. The Source network is powered by **Topolib** (graph, buffering, settlement, scanning, persistence).

### Features

- **Source Well** — generates Source for nearby `ISourceTile`s; configurable rate, radius, sides and redstone.
- **Source Beacon / Anchor** — wireless Source transfer over channels; conservation-preserving, no duplication; cross-dimension disabled by default.
- **Channel Linker** — pairs beacon/anchor endpoints.
- **Omniscient Spellbook** — unlocks all glyphs/spells; disabled by default.
- **Better Ritual Brazier** — vanilla brazier behavior plus a configurable 1–100x speed multiplier and optional free source/materials.
- **Ritual Brazier Upgrade** — converts a vanilla brazier in place without interrupting an active ritual.
- **Arcane Accelerator** — speeds up braziers, Enchanting Apparatus and Imbuement Chamber in a 3-block radius; 1x–20x, server-capped, no stacking.
- **Familiar Pact** — GUI listing registered familiars with model preview and explicit confirmation.
- **Mana Ring** — QoL mana regeneration ring.
- **Server governance** — dedicated-server switches, dimension blacklist, rate/multiplier caps.

### Requirements

```text
Minecraft       1.20.1
Forge           47.x
Ars Nouveau     4.12+
Infinity What   2.2.0+
Topolib         1.0.0+
GeckoLib        4.4+
Curios          (Ars Nouveau prerequisite)
```

### Installation

1. Install Minecraft 1.20.1 + Forge 47.x.
2. Put **Infinity What**, **Ars Nouveau**, **GeckoLib**, **Curios**, **Topolib** and this add-on into `mods/`.
3. Launch the game. The config is generated at `config/infwhat_ars.toml`.

Topolib from JitPack:

```groovy
repositories { maven { url 'https://jitpack.io' } }
dependencies {
    modImplementation 'com.github.chencheng2488-del.Bandybus-Topolib:topolib-forge-1.20.1:v1.0.2'
}
```

### Building

```text
./gradlew build
```

Java 17. Output: `build/libs/Infwhat_Ars_Additions-1.19.2-Forge-<version>.jar`.

### Status

- Feature-complete for 1.20.1 Forge; verified on a production Forge server with Ars Nouveau 4.12.7.
- Not yet published on CurseForge/Modrinth.

### License

Apache License 2.0.
