# 1.18.2 Forge 自测

日期：2026-12-06

## 构建

```text
./gradlew clean build
BUILD SUCCESSFUL
build/libs/Infwhat_Ars_Additions-1.18.2-Forge-1.2.0.jar
```

## 环境

```text
Forge 1.18.2-40.3.12 / Java 17
Ars Nouveau 2.9.0.280
Curios 1.18.2-5.0.9.2
GeckoLib 1.18-3.0.57
Patchouli 1.18.2-71.1
Topolib topolib-forge-1.18.2
Infinity What 1.18.2-forge 2.2.0
```

## 生产服务端

```text
[Server thread/INFO] [minecraft/DedicatedServer]: Done (11.676s)!
[TopolibSetup]: [topolib] registered 7 node types
RCON infwhatars events -> settlements=0 networks=0 links=0
```

## 真实客户端

`D:\xrk\versions\1.18.2-Forge_40.3.12`，Java 17，LWJGL 3.2.2。

```text
[Render thread/INFO] [minecraft/ConnectScreen]: Connecting to 127.0.0.1, 25601
[Netty Client IO #0/INFO] [ne.mi.ne.NetworkHooks/]: Connected to a modded server.
[Render thread/INFO] [InfinityWhatArs/]: [SELFTEST] gui_open familiar_pact
[Render thread/INFO] [InfinityWhatArs/]: [SELFTEST] screenshot_saved
```

截图：`docs/client-gui-familiar-pact-1.18.2-forge.png`

Ars 2.9 只有 Bookwyrm / Drygmy / Starbuncle 三个 familiar，界面和模型正常显示。

## 功能处理

- `RitualBrazierBlock(String)` 会提前抢注 registry name，1.18.2 改为
  基于 `ModBlock(Properties)` 重建同等行为（ritual 启动、红石、掉落、免费物品、面板）。
- 免费物品：`tryBurnFreeItem` + 方块 use 调用。
- 升级模板战利品：1.18.2 `GlobalLootModifierSerializer`，未删功能。
- 配方里的 `gilded_sourcestone_large_bricks` / `sourcestone` 在 2.9 不存在，
  改为 `ars_nouveau:source_gem`。
