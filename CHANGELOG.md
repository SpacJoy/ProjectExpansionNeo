<!-- @format -->

# CHANGELOG

***

# V26.3-1.2.4 (2026-12-02)

**名字改了，文档也重写了一遍，游戏内和模组站上看到的东西终于对得上**
Full Changelog (相对于 26.3-1.2.3): [https://github.com/SpacJoy/ProjectExpansionNeo-plus/compare/26.3-1.2.3...26.3-1.2.4](https://github.com/SpacJoy/ProjectExpansionNeo-plus/compare/26.3-1.2.3...26.3-1.2.4)

## 🛠️ 其它

- 模组英文名改为 `ProjectExpansionNeo+`，与中文名「等价交换Neo+扩展」对齐。发布用的 JAR 文件名仍是 `ProjectExpansionNeo-<mc>-<mod>.jar`，不带加号。
- `fabric.mod.json` 补上作者 Space Joy 与仓库链接，描述从一句话扩成完整介绍，游戏内模组列表里能直接看到这个模组是干什么的。
- 删掉了 `/px wiki` 命令。它指向的 wiki 页面从来没建过内容，现在物品 tooltip 直接提示看 README；GitHub 上两个仓库的 wiki 标签页也一并关掉了。
- 仓库改名为 `SpacJoy/ProjectExpansionNeo-plus`，`build.gradle` 的前置依赖地址、README 与 CHANGELOG 里的链接、发版流水线的安装说明全部跟到新地址。前置仓库 `SpacJoy/ProjectEF-plus` 同样同步。
- README 中英双份重写：补齐版本一览、四组功能说明、14 条 `/px` 命令与权限、炼金书六个子命令、两个配置文件的可调项、可选联动表。物品名逐条对齐游戏内中文译名，修正了「终极之星」统称三线星之阶梯、「奥术转换桌」与「奥术转化台」混用、「能量凝聚器 MK3」空格等错误。
- 版本号升到 1.2.4

***

# V26.3-1.2.3 (2026-12-01)

**村民交易可以直接用 EMC 付材料，不用再把东西先凑进背包**
Full Changelog (相对于 26.3-1.2.2): [https://github.com/SpacJoy/ProjectExpansionNeo-plus/compare/26.3-1.2.2...26.3-1.2.3](https://github.com/SpacJoy/ProjectExpansionNeo-plus/compare/26.3-1.2.2...26.3-1.2.3)

## ✨ 新增

- **交易时自动用 EMC 补付款格**：背包里（或饰品槽里）带着便携式转化桌、奥术转化桌时，选中一项交易就会把付款格缺的材料按 EMC 单价买进来，价格从你的 EMC 余额里扣。原来得先把材料准备好、拿在手里或者塞进背包，现在只要 EMC 够、并且认识这件材料（开启了「交易需要知识」时），点一下交易项就行。
- **按住 Shift 点交易项直接填满付款格**：一次填到「堆叠上限」和「这项交易还能换几次 × 单次用量」两者中较小的那个数。剩余次数超过一堆时，付款格装到堆叠上限为止，剩下的次数再点几次即可。
- **Fast Trading 的自动交易也能用 EMC 付**：开着 Fast Trading 的自动循环时，材料不再必须真的在背包里。只对 Fast Trading 的 `DEFAULT` 自动填充模式生效——`STRICT` 模式走的是另一条填槽路径，压根不经过 EMC 填充。
- **转化桌装在饰品槽里同样生效**：ProjectExpansionNeo 自己定义的 `chest/transmutation_tablet` 饰品槽里的桌子，和背包里的同等对待，不用非得拿在手上。

## 🐛 修复

- **打开交易界面时 Fast Trading 按钮不会自己点亮了**：之前刚打开界面、还没选过任何交易时，按钮就对着第一项交易亮起来，一点就自动换第 0 项。原因是 Fast Trading 始终拿 `shopItem` 的初值 0 当作当前交易，而原版按钮只是因为付款格没材料才显灰。现在只有玩家真的点过某一项交易之后，EMC 支付才会介入。

## 🛠️ 其它

- 新增两个配置项：`villagerTradeEmcFill`（交易是否允许用 EMC 付材料）与 `villagerTradeEmcFillFastTrading`（是否允许 Fast Trading 使用它），默认都开。
- 发版流水线修了三处让它能在 26.3 线上跑起来的问题：CI 的 JDK 从 21 换成 25；Gradle daemon 的 JDK 要求改用 `gradle/gradle-daemon-jvm.properties`（不再写死本机路径）；ProjectEF 的依赖与安装链接指向真正发布了 26.3 产物的 `SpacJoy/ProjectEF-plus`。
- 版本号升到 1.2.3

***


# V26.3-1.2.2 (2026-11-12)

**奥术转换桌的合成产物恢复「点一下就丢出并自动补货」，隐藏按钮不再被原版底图盖住**\
Full Changelog (相对于 26.3-1.2.1): [https://github.com/SpacJoy/ProjectExpansionNeo-plus/compare/26.3-1.2.1...26.3-1.2.2](https://github.com/SpacJoy/ProjectExpansionNeo-plus/compare/26.3-1.2.1...26.3-1.2.2)

## 🐛 修复

- **点击合成产物会真的把产物取出来丢到地上，随后自动补货**：1.21.1 线的转换桌点一下产物就直接抛出来，移植到 26.3 时 `clicked` 只留了 `skipRefill` 的开关，那条显式丢弃产物的路径丢了，于是产物停在槽里既进不了背包也不掉出来。现在普通左键点结果槽且光标为空时，用 `ResultSlot#safeTake` 取走产物再 `player.drop`，`safeTake` 内部会走 `Slot#remove` 与 `ResultSlot#onTake`，所以合成格正常消耗、成就正常触发，`PXResultSlot#refillAfterTake` 也会照旧从转换桌扣 EMC 补下一批。Shift 点击维持原样：直接进背包、不丢出也不补货。
- **奥术转换桌的翻页箭头和左侧四个图标重新可见**：那些按钮的 message 是 `Component.empty()`，图标本来就烘焙在 GUI 贴图里，1.21.1 用 `addWidget` 只注册输入、不注册渲染。移植时改成了 `addRenderableWidget`，而 26.3 的 `Button$Plain#extractContents` 会先画原版按钮底图再画（空的）文字，于是灰底把贴图里的箭头盖掉了。现在这六个按钮退回 `addWidget`；搜索框仍走 `addRenderableWidget`，它需要正常绘制。


# V26.3-1.2.1 (2026-11-08)

**EMC 单位跟随 ProjectEF 的切换设置**\
Full Changelog (相对于 26.3-1.2.0): [https://github.com/SpacJoy/ProjectExpansionNeo-plus/compare/26.3-1.2.0...26.3-1.2.1](https://github.com/SpacJoy/ProjectExpansionNeo-plus/compare/26.3-1.2.0...26.3-1.2.1)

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
Full Changelog (相对于 1.21.1-1.1.1): [https://github.com/SpacJoy/ProjectExpansionNeo-plus/compare/1.21.1-1.1.1...26.3-1.2.0](https://github.com/SpacJoy/ProjectExpansionNeo-plus/compare/1.21.1-1.1.1...26.3-1.2.0)

## ✨ 移植到 Minecraft 26.3

- 底层约定随 ProjectEF 26.3 一起切换：物品模型入口改到 `assets/<ns>/items/*.json`、饰品槽图标必须落在 `textures/gui/sprites/`、GUI 改为 `GuiRenderState` 包围盒树、方块物品翻译键改用 `item.<ns>.<path>`、access widener 换成 `.classtweaker`、构建升到 Loom 1.18.2 / JDK 25；配方 JSON 里引用物品改成字符串
