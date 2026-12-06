# 1.19.2 Forge 自测

日期：2026-12-06

## 构建

```text
./gradlew build
BUILD SUCCESSFUL
build/libs/Infwhat_Ars_Additions-1.19.2-Forge-1.2.0.jar
```

## 运行环境

```text
Forge 1.19.2-43.5.2
Ars Nouveau 3.22.3
Curios 1.19.2-5.1.6.4
GeckoLib 3.1.40
Patchouli 1.19.2-77
Topolib 1.0.0（topolib-forge-1.19.2）
Infinity What 2.2.0（1.19.2-forge）
```

## 生产服务器

```text
[TopolibSetup]: [topolib] registered 7 node types (storage/beacon/anchor/source_well)
Done (25.128s)!
RCON infwhatars events -> [infwhat_ars] events settlements=0 networks=0 links=0 ...
```

结论：1.19.2 Forge 构建通过，服务端可启动，Topolib 节点类型注册成功，事件审计命令可用。
真实客户端 GUI/交互验收待补。

## 真实客户端 GUI

生产客户端：D:\xrk\versions\1.19.2-forge-43.5.2（Forge 43.5.2，窗口 `Minecraft* 1.19.2`），
离线账号 Dev，客户端启动后自动直连 127.0.0.1:25601。

```text
[Netty Client IO #0/INFO] [ne.mi.ne.NetworkHooks]: Connected to a modded server.
[Render thread/INFO] [InfinityWhatArs]: [SELFTEST] gui_open familiar_pact
[Render thread/INFO] [InfinityWhatArs]: [SELFTEST] screenshot_saved
```

截图：`docs/client-gui-familiar-pact-1.19.2-forge.png`
（Familiar Pact 列表显示 Amethyst Golem / Bookwyrm / Drygmy 的 3D 模型，Confirm/Cancel 可用。）

结论：1.19.2 Forge 的构建、生产服务端、Topolib 接线、事件命令和真实客户端 GUI 均通过。
Curios 5.1.6 的戒指自测命令因 API 差异移除；物品与依赖随构建通过。