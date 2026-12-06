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
