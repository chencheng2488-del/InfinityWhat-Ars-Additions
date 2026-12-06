# 多版本可行性研究报告

> 日期：2026-12-06
> 当前基线：`main` = 1.20.1 Forge，附属 `1.1.1`，Topolib `1.0.0`。
> 结论：**优先做 1.20.1 NeoForge，其次 1.19.2 Forge，再评估 1.21.1 NeoForge；
> 1.18.2 Forge 最后；1.19.3/1.19.4、1.21 按需；Fabric / 1.16.5 / 1.12.2 不可行**
> （Ars Nouveau 上游没有这些版本/加载器）。

## 1. 上游支持范围（事实）

### Ars Nouveau

数据来源：Modrinth `ars-nouveau` 项目/版本 API，2026-12-06。

| MC | 加载器 | Ars 最新版本 | 说明 |
|---|---|---|---|
| 1.18.2 | Forge | 2.9.0 | 老 API，GeckoLib 3.x 世代 |
| 1.19.2 | Forge | 3.22.3 | 1.19.x 的主力版本 |
| 1.19.3 / 1.19.4 | Forge | 3.17.12（复用 1.19.2 包） | 过渡版本，需求低 |
| 1.20.1 | Forge / NeoForge | 4.12.7 | **当前基线**；同一版本同时列了 Forge + NeoForge |
| 1.21 / 1.21.1 | NeoForge | 5.14.0 | 新 API、NeoForge 21.1、Java 21 |

Ars 没有 Fabric、1.16.5、1.12.2 版本，因此本附属**不做 Fabric / 1.16.5 / 1.12.2**。

### Infinity What 本体

数据来源：`Infinity-What` 仓库分支列表。

已有匹配分支：

```text
1.18.2-Forge
1.19.2-Forge
1.20.1-Forge
1.20.1-NeoForge
1.21.1-NeoForge
```

### Topolib

数据来源：`docs/status/VERSION_MATRIX.md`、`v1.0.2` JitPack。

| MC / 加载器 | Topolib | 备注 |
|---|---|---|
| 1.18.2 Forge | ✅ | 包名 `com.bandybus.topolib.forge.v1_18_2.*` |
| 1.19.2 Forge | ✅ | 包名 `com.bandybus.topolib.forge.v1_19_2.*` |
| 1.20.1 Forge | ✅ | 当前基线，`com.bandybus.topolib.forge.*` |
| 1.20.1 NeoForge | ✅ | 复用 1.20.1 MC 层；包名/事件按 NeoForge |
| 1.21.1 NeoForge | ✅ | `com.bandybus.topolib.neoforge.*`，消费者待接 |

## 2. 代码耦合度（当前 1.20.1 Forge）

扫描 `Forge/1.20.1/src/main/java`：

```text
Java 文件        59
Java 行数        6,581
Ars import       45 条（13 个包）
Topolib import   40 条（api 20 / forge 9 / core 7 / mc 3 / graph 1）
Infinity What    只作为 mod 依赖，无代码 import
Mixin            0（没有对 Ars 内部状态的 mixin）
GeckoLib         无直接 import（依赖仍保留，供 Ars 模型链路使用）
```

Ars import 分布：

```text
common.block                 20
api.source                    5
setup.registry                4
api.familiar                  4
common.capability             3
api.registry                  3
common.entity / network      2 + 2
client.particle              2
api.ritual / util / event / spell  各 1
```

判断：

- **没有 mixin** 是最大的利好；移植主要是 API 编译适配，不是逆向补丁。
- Ars 的 `common.block` / `setup.registry` 占比最高，说明方块与注册层是主要改动面。
- Topolib 的公共 API（`api.*`、`core.*`）跨版本稳定；差异集中在加载器包名
  （`forge` / `forge.v1_18_2` / `forge.v1_19_2` / `neoforge`）和少量事件/屏幕类。
- 本体不被 import，Infinity What 只要求“装上前置”，不会形成版本耦合。

## 3. 候选版本评估

评分：需求 1–5；改动量 1（小）–5（大）；优先级 P0 最高。

| 目标 | 需求 | 改动量 | 复用率 | 主要工作 | 结论 |
|---|---:|---:|---:|---|---|
| **1.20.1 NeoForge** | 4 | 1 | ~90% | 同 MC、同 Ars 4.12.7，只换加载器：`net.minecraftforge`→`net.neoforged`、事件总线、菜单/网络注册、Topolib 包名 | **P0，先做** |
| **1.19.2 Forge** | 4 | 3 | ~60% | Ars 3.22 API、Forge 43、Topolib `v1_19_2` 包名、GUI/注册 | **P1** |
| **1.21.1 NeoForge** | 5 | 4 | ~45% | Ars 5.14 API、NeoForge 21.1、Java 21、Data Component / Payload、GUI、Topolib `neoforge` 包 | **P2，需求高但工作量大** |
| **1.18.2 Forge** | 2 | 4 | ~40% | Ars 2.9 老 API、GeckoLib 3、Forge 40、Topolib `v1_18_2` 包名 | **P3，最后** |
| 1.19.3 / 1.19.4 | 1 | 2 | 复用 1.19.2 | 基本是 1.19.2 的版本号/依赖调整 | 有明确请求再做 |
| 1.21 | 2 | 3.5 | 复用 1.21.1 | 在 1.21.1 分支上改版本门 | 1.21.1 稳定后再看 |
| 1.16.5 / 1.12.2 / Fabric | 0 | — | — | 上游 Ars 无版本/加载器 | **不可行** |

### 为什么 1.20.1 NeoForge 最划算

- Ars 4.12.7 同时提供 Forge 和 NeoForge 版本，MC/API 完全一致；
- Infinity What 有 `1.20.1-NeoForge` 分支；
- Topolib 1.20.1 NeoForge 已验收；
- 主要改动是加载器命名空间、事件总线、注册/网络，不碰 Ars 数据模型；
- 可以作为“加载器适配模板”，为 1.21.1 积累 NeoForge 经验。

### 为什么 1.21.1 不先做

- Ars 5.14 的 Source/Ritual/法术注册 API 与 4.x 差异大；
- NeoForge 21.1 的 payload、Data Component、注册事件和 GUI 都要重写；
- 预计 15–22 人日，失败成本高于 1.20.1 NeoForge；
- 但它是当前主流新版本，需求最高，放在 P2 而不是放弃。

## 4. 分版本技术影响

### 4.1 1.20.1 NeoForge（P0）

- `net.minecraftforge.*` → `net.neoforged.*`；`@Mod` 构造注入 `IEventBus`；
- `ForgeConfigSpec` → `ModConfigSpec`（1.20.1 NeoForge 仍可用兼容层，按目标确认）；
- 网络：SimpleChannel → NeoForge `PayloadRegistrar` / `CustomPacketPayload`；
- 菜单/屏幕：`IForgeMenuType` → `IMenuTypeExtension` / `MenuType` 注册；
- `mods.toml` → `neoforge.mods.toml`（1.20.1 NeoForge 兼容读取，仍建议迁移）；
- Topolib 从 `com.bandybus.topolib.forge` → `com.bandybus.topolib.neoforge`；
- Ars 4.12.7 的类/方法保持不变，GUI 逻辑可原样复用。

### 4.2 1.19.2 Forge（P1）

- Forge 43 / Java 17；注册 API 与 1.20.1 接近；
- Ars 3.22：`Source`/`Ritual`/`Familiar` 注册与 4.x 有差异，需要逐类对照；
- Topolib 包名变为 `com.bandybus.topolib.forge.v1_19_2.*`（机械替换 + API 对照）；
- GUI/菜单/网络按 1.19.2 的 Forge 版本调整；
- 无 mixin，风险集中在 Ars 3.x 的数据模型。

### 4.3 1.18.2 Forge（P3）

- Ars 2.9：更老的 Source/Ritual API，部分类可能不存在；
- GeckoLib 3.x 的模型/渲染接口与 4.x 不同；
- Forge 40 的注册/事件与 1.19+ 有差异；
- Topolib 包名 `forge.v1_18_2.*`；
- 需要重新验证方块实体/屏幕，工作量接近一次小重写。

### 4.4 1.21.1 NeoForge（P2）

- Java 21；NeoForge 21.1 的注册、payload、Data Component、Attachment；
- Ars 5.14：Source/Ritual/Spell/Familiar API 大改，GUI 与 registry 变动；
- Curios 换 NeoForge 版本；
- Topolib `com.bandybus.topolib.neoforge.*`；
- 需要重新设计网络包与部分物品数据（`ItemStack` NBT → Data Component）。

## 5. 推荐执行顺序

```text
P0  1.20.1-NeoForge     ← 先做，验证加载器适配模板
P1  1.19.2-Forge        ← 老版本模组包需求
P2  1.21.1-NeoForge     ← 新版本主线，工作量大
P3  1.18.2-Forge        ← 有余力再做
按需  1.19.3/1.19.4、1.21
不做  Fabric、1.16.5、1.12.2（上游不存在）
```

## 6. 如何执行

### 6.1 分支与发布策略

每个目标一个**独立完整分支**，与 `InfinityWhat-Botania-Additions` 的做法一致：

```text
main                 1.20.1 Forge（当前）
1.20.1-NeoForge
1.19.2-Forge
1.21.1-NeoForge
1.18.2-Forge
```

- 每个分支独立 `build.gradle` / `gradle.properties` / `mods.toml`；
- tag：`v1.1.x-1.20.1-neoforge`、`v1.1.x-1.19.2-forge`；
- 先不抽 common 模块；等 3 个分支稳定后再评估共享代码，避免过早抽象。

### 6.2 单分支执行步骤

#### 阶段 0：分支与基线（0.5–1 天）

1. 从 `main` 建分支：`git switch -c 1.20.1-NeoForge`。
2. 改 `gradle.properties`：MC/加载器/Ars/Topolib/GeckoLib/Curios 版本。
3. 改 `build.gradle` 插件（NeoGradle/ModDevGradle/ForgeGradle）与 Java 版本。
4. 改 `settings.gradle` 的 `rootProject.name` / 仓库。
5. 先让空壳 `./gradlew build` 通过。

#### 阶段 1：加载器适配（1–3 天）

- `mods.toml` → 目标加载器格式；
- 主类/事件总线/配置注册；
- 方块/物品/方块实体/菜单/网络注册；
- 客户端初始化与屏幕注册；
- 通过 `runServer` 启动到 `Done`。

#### 阶段 2：Topolib 接线（1–2 天）

- 替换 import 到目标版本包；
- `TopolibApi` / `NodeRegistration` / `TopolibServer` / `EndpointScreen` / `EndpointMenu`；
- `Converters` / `StorageResolver` 按目标 MC 层调整；
- 用 Topolib 自带自测/消费者样例做 API 对照；
- 启动日志确认 `Topolib loaded ... nodes from save`。

#### 阶段 3：Ars 数据/API（2–5 天，按版本）

- `Source` 类型、`ISourceTile`、缓冲/结算；
- 仪式火盆/强化火盆/升级物品；
- 全知法书、使魔契约、魔力之环；
- 逐个修编译错误，再跑 Ars 交互。

#### 阶段 4：方块/物品/界面/资源（2–4 天）

- Block/BlockItem/BlockEntity/Menu/Screen 注册；
- 模型、贴图、语言、配方/标签/战利品表；
- GeckoLib 模型（如目标版本需要）。

#### 阶段 5：配置与服务器治理（0.5–1 天）

- 专用服务器开关、维度黑名单、倍率/速率上限；
- 与 1.20.1 的默认值保持一致。

#### 阶段 6：验收（1–2 天）

必须全部满足：

```text
[ ] ./gradlew build 成功
[ ] 生产/独立服务器启动到 Done，无 missing dependency
[ ] /infwhatars events 有输出（事件总线真的接上）
[ ] 魔源之泉/信标/锚点可传输，守恒
[ ] 强化火盆/加速器可改变读条
[ ] 真实客户端能打开界面并回包
[ ] 停服重启后 Topolib 节点/过滤仍在
[ ] 没有 mixin/反射访问 Ars 内部（当前为 0）
```

#### 阶段 7：发布（0.5 天）

- README 版本表 + 构建说明；
- GitHub Release jar；
- tag 命名 `<modver>-<mc>-<loader>`。

### 6.3 各分支预估

| 分支 | 预估人日 | 主要不确定性 |
|---|---:|---|
| 1.20.1-NeoForge | 5–8 | 网络/菜单注册、NeoForge 兼容层 |
| 1.19.2-Forge | 10–15 | Ars 3.22 API、Topolib 版本化包 |
| 1.21.1-NeoForge | 15–22 | Ars 5.14、Data Component/Payload |
| 1.18.2-Forge | 12–18 | Ars 2.9、GeckoLib 3 |

## 7. 风险与对策

| 风险 | 影响 | 对策 |
|---|---|---|
| Ars API 断裂 | 编译/运行失败 | 每个分支先跑 `compileJava`，按 Ars 源码/javadoc 逐类对照；不做“猜 API” |
| Topolib 包名/API 差异 | 大量 import 错误 | 先做机械包名替换，再按 `TopolibApi` 方法表对照；Topolib 侧先跑消费者编译 |
| NeoForge 网络/组件重写 | 1.21.1 工期拉长 | 单独排期；先做 1.20.1 NeoForge 积累经验 |
| GeckoLib 3/4 差异 | 模型/渲染不显示 | 1.18.2 分支优先确认模型 API，必要时退化为简单 BER |
| Infinity What 分支不稳定 | 运行期缺前置 | 固定分支 commit；发布前用该分支真实服务端验收 |
| 老版本需求低 | 投入浪费 | P3 最后做；先发 1.20.1 NeoForge 收集反馈 |

## 8. 立即可执行的第一批任务

1. 建 `1.20.1-NeoForge` 分支，复制 `main`。
2. 改构建：NeoForge 47.1.x + Java 17；Ars 4.12.7（NeoForge）；Topolib 1.20.1 NeoForge；Infinity What 1.20.1 NeoForge。
3. 跑通空壳 `build` + `runServer`。
4. 替换加载器 import/注册/网络，跑通 `Topolib loaded` 日志。
5. 接回 Ars 方块/界面，跑 `/infwhatars events`。
6. 生产服务器 + 真实客户端验收，发 `v1.1.x-1.20.1-neoforge`。

## 9. 数据来源

- Modrinth API：`project/ars-nouveau`、`project/ars-nouveau/version`（2026-12-06）
- GitHub：`Infinity-What` 分支列表、本仓库源码扫描
- Topolib：`docs/status/VERSION_MATRIX.md`、`v1.0.2` JitPack 模块
- 本仓库：`Forge/1.20.1/src/main` 统计（59 文件 / 6,581 行 / 45 Ars import / 0 mixin）
