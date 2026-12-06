# 1.20.1 NeoForge 自测

日期：2026-12-06

## 构建

```text
./gradlew build
BUILD SUCCESSFUL
build/libs/Infwhat_Ars_Additions-1.20.1-NeoForge-1.2.0.jar
```

## 运行环境

```text
NeoForge 47.1.106（1.20.1）
Ars Nouveau 4.12.7
Curios 5.14.1+1.20.1
GeckoLib 4.8.6
Topolib 1.0.0（topolib-neoforge-1.20.1）
Infinity What 2.2.0（1.20.1-neoforge）
```

## 生产服务器

```text
[Server thread/INFO] [minecraft/DedicatedServer]: Done (15.221s)!
[TopolibSetup]: [topolib] registered 7 node types (storage/beacon/anchor/source_well)
[TopolibServer]: Topolib loaded 0 nodes from save
[TopolibEventAudit]: Topolib 事件审计已安装
```

RCON：

```text
infwhatars events  -> [infwhat_ars] events settlements=127 networks=0 links=0 ...
infwhatars ringtest-> curios_capability=true
                      ring_slot=mana_ring count=1
                      mana_before=0.0 mana_after=100.0 delta=100.0 configured=true regen=100
topolib stats      -> 节点 15  网络 0  版本 16
```

结论：NeoForge 1.20.1 的服务端、Topolib 接线、Ars 事件和 Mana Ring Curios 戒指栏均通过。
真实客户端 GUI 验收待补。
