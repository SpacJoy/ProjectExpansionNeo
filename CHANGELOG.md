<!-- @format -->

# CHANGELOG

***

# V26.3-1.2.1 (2026-11-08)

**EMC 单位跟随 ProjectEF 的切换设置**\
Full Changelog (相对于 26.3-1.2.0): [https://github.com/SpacJoy/ProjectExpansionNeo/compare/26.3-1.2.0...26.3-1.2.1](https://github.com/SpacJoy/ProjectExpansionNeo/compare/26.3-1.2.0...26.3-1.2.1)

## 🐛 修复

- **EMC 数量级名称不再无视 ProjectEF 的「EMC 单位」设置**：ProjectEF 1.4 起可以在中文与英文数量级之间切换，它自己的转换桌、EMC 管理界面都跟着变了，但本模组印出来的单位词仍是语言文件里的那套。原因在渲染链路上不在 ProjectEF：本模组的 `EMCFormatterMixin` 把 ProjectEF 的 `EMCHelper.EMC_FORMATTER` 换成了 `EMCFormat.INSTANCE`，而 `TransmutationEMCFormatter` 对 10^12 以下的数字直接走这条格式化器，于是百万、十亿这些量级由本模组的 `NumberName.getName(false)` 决定——它只读 `emc.projectexpansion.postfix.N`，压根不看 `emcUnit`。中文客户端下把单位设成英文，百万级仍然是「百万」，更大才由 ProjectEF 的 `EmcUnits` 接管显示成「Trillion」，正是玩家看到的一小段中文、一大段英文。
  - 新增 `util/EmcUnitStyleSupport`：把 ProjectEF 的 `EmcUnitStyle` 与 `EmcUnits.ENGLISH/CHINESE` 两张表反射读出来，并把它们从「0 = 10^12」重排到本模组的「0 = 10^6」，前两格（百万/十亿、Million/Billion）由本模组补上——ProjectEF 的表从万亿起，没有这两项
  - `EMCFormat.NumberName.getName(boolean)` 的长名分支先问 `EmcUnitStyleSupport.longName(ordinal())`，拿到就返回；`AUTO`、越界、或前置版本里没有这套类时返回 `null`，继续走原来的语言键，行为与升级前完全一致
  - 走反射而不是直接 `import`：本模组编译依赖的是 ProjectEF 1.3.4，那两个类要到 1.4 才有，写死会让默认构建失败
  - 单点改一处即可覆盖左上角 HUD、奥术转换桌、各类 tooltip 与 JEI 里的 EMC 显示——它们全部收敛到 `EMCFormat.format(BigDecimal, FormatOptions)` 这一个出口
  - 短名（`M` / `B` / `T`）不受影响，Shift 查看原值等场景照旧

## 🛠️ 其它

- 版本号升到 1.2.1
- `README.md` / `README.en.md` 里的「EMC 单位」一条改写为跟随设置，并注明需要 ProjectEF 1.4 及以上

***

# V26.3-1.2.0 (2026-11-02)

**首个 26.3 版本**\
Full Changelog (相对于 1.21.1-1.1.1): [https://github.com/SpacJoy/ProjectExpansionNeo/compare/1.21.1-1.1.1...26.3-1.2.0](https://github.com/SpacJoy/ProjectExpansionNeo/compare/1.21.1-1.1.1...26.3-1.2.0)

## ✨ 移植到 Minecraft 26.3

- 底层约定随 ProjectEF 26.3 一起切换：物品模型入口改到 `assets/<ns>/items/*.json`、饰品槽图标必须落在 `textures/gui/sprites/`、GUI 改为 `GuiRenderState` 包围盒树、方块物品翻译键改用 `item.<ns>.<path>`、access widener 换成 `.classtweaker`、构建升到 Loom 1.18.2 / JDK 25；配方 JSON 里引用物品改成字符串
