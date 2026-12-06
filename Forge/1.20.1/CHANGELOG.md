## 1.1.1 — 2026-12-06

### Changed

- 升级到 Topolib `1.0.0`（JitPack tag `v1.0.2`；`topolib-forge-1.20.1`）。
- `mods.toml` 的 Topolib 依赖下限改为 `[1.0.0,)`。
- 通过 Topolib 1.0.0 真实生产服务器回归：事件审计 `settlements=837`、`nodes=32`。
## 1.1.0 — 2026-11-29

### Added

- `/infwhatars events`：查看 Topolib 事件计数与最近结算（Ars 作为事件 API 的消费者）。
- 可选的节点过滤入口：
  - 配置项 `source_wireless.showAdvancedFilter`，默认 `false`；
  - 开启后，魔源信标/锚点界面显示「过滤」按钮，打开 Topolib 高级过滤页。
- 依赖 Topolib `0.2.0-beta.0`。

### Changed

- Ars 节点界面的过滤入口默认隐藏，普通玩家界面保持原样。
- `mods.toml` 的 Topolib 依赖收紧为 `[0.2.0-beta.0,)`。

### Notes

- 过滤是高级/调试功能，不是普通玩家流程；默认不显示。
- 已有过滤规则在隐藏按钮后仍然生效；需要清空时先临时开启配置。
- 事件审计只读，不改变网络行为。
