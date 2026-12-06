# 1.21.1 NeoForge 自测

日期：2026-12-06

## 构建

```text
./gradlew build
BUILD SUCCESSFUL
build/libs/Infwhat_Ars_Additions-1.21.1-NeoForge-1.2.0.jar
```

## 环境

```text
NeoForge 21.1.268（Minecraft 1.21.1）
Ars Nouveau 5.14.0
Curios 9.6.1+1.21.1
GeckoLib 4.9.6
Topolib topolib-neoforge-1.21.1（1.0.0-rc.1）
Infinity What 1.21.1-neoforge 2.2.0
```

## 服务端

```text
[Server thread/INFO] [minecraft/DedicatedServer]: Done (5.579s)!
[TopolibSetup]: [topolib] registered 5 node types
[TopolibServer]: Topolib loaded 0 nodes from save
[TopolibEventAudit]: Topolib 事件审计已安装

RCON infwhatars events -> settlements=131
RCON topolib stats     -> 节点 3  网络 0  版本 4
```

## 真实客户端

生产客户端：D:\xrk\versions\neoforge-21.1.268，Java 21，单机世界 TestWorld。

```text
[Render thread/INFO] [InfinityWhatArs]: [SELFTEST] gui_open familiar_pact
[Render thread/INFO] [InfinityWhatArs]: [SELFTEST] screenshot_saved
```

截图：`docs/client-gui-familiar-pact-1.21.1-neoforge.png`

说明：Familiar Pact 界面、文字、按钮和 Amethyst Golem / Bookwyrm / Drygmy
的 3D 预览均已渲染。1.21.1 的 `renderEntityInInventoryFollowsMouse` 参数为
`(graphics, x1, y1, x2, y2, scale, yOffset, mouseX, mouseY, entity)`，
mouseX/mouseY 必须传绝对坐标，模型会跟随鼠标转动；传差值会变成反向。
