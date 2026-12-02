[ProjectExpansionNeo+](README.md) › **简体中文** / [English](README.en.md)

# 等价交换Neo+扩展（ProjectExpansionNeo+）

<a href="https://github.com/SpacJoy/ProjectExpansionNeo-plus/releases"><img src="https://img.shields.io/github/v/release/SpacJoy/ProjectExpansionNeo-plus?logo=github&label=Latest%20Release" alt="Latest Release"></a>
<a href="https://github.com/SpacJoy/ProjectExpansionNeo-plus/blob/26.3/LICENSE"><img src="https://img.shields.io/github/license/SpacJoy/ProjectExpansionNeo-plus?label=License" alt="License"></a>
<a href="https://github.com/deepseek-ai/deepseek-harness"><img src="https://img.shields.io/badge/powered_by-dsh-4D6BFE?style=flat-square&logo=deepseek&logoColor=white" alt="powered by dsh"></a>

**等价交换Neo+扩展**（英文名 **ProjectExpansionNeo+**）是面向 **Minecraft 26.3 / Fabric** 的 [ProjectEF Neo +](https://github.com/SpacJoy/ProjectEF-plus) 扩展，
由 Project Expansion 的 NeoForge 版本迁移而来，为 EMC 的生产、存储与自动化提供更多选择。

> **前置模组：[ProjectEF Neo +](https://github.com/SpacJoy/ProjectEF-plus)**
> 本模组是 ProjectEF Neo + 的扩展，缺少 ProjectEF Neo + 无法启动。
> 本分支需要 [ProjectEF Neo +](https://github.com/SpacJoy/ProjectEF-plus/releases) 中适用于 26.3 的完整 JAR，
> 不是 `-api.jar` 或 `-sources.jar`。

> **当前分支面向 Minecraft 26.3。**
> 由 [SpacJoy](https://github.com/SpacJoy/ProjectExpansionNeo-plus) 从 [wchiway/ProjectExpansionNeo](https://github.com/wchiway/ProjectExpansionNeo) fork 后移植。
> 与 1.21.1 分支的差异见下方「本分支改动」。

快速跳转：[版本一览](#版本一览) · [主要内容](#主要内容) · [安装](#安装) · [命令](#命令) · [配置](#配置) · [本分支改动](#本分支改动)

## 版本一览

| 分支 | Minecraft | 版本 | Fabric Loader | Fabric API | Java | 状态 |
| --- | --- | --- | --- | --- | --- | --- |
| `26.3` | 26.3 | 1.2.3 | 0.19.5+ | 0.165.0+26.3 | 25 | 活跃开发 |
| `mc1.21.1` | 1.21.1 | 1.2.x | 0.16.9+ | 0.116.14+1.21.1 | 21 | 维护 |

模组 ID 始终是 `projectexpansion`，跨版本不随分支改变。

## 主要内容

扩展按 ProjectEF 的 EMC 体系铺开，核心是四类东西：

### EMC 生产

- **能量收集器**（Energy Collector）MK 1–16，暴露在光照下产出 EMC，可用物质升级器原地升阶。
- **能量之花**（Power Flower）MK 1–16，不依赖光照，按刻定时产出，叠加致密太阳有额外倍率。
- **致密太阳**（Compact Sun）：置于特定方块上方或下方时放大产出，默认 10 倍，开启价格补偿后按能量之花与太阳的 EMC 差价换算。

### EMC 传输

- **反物质继电器**（Relay）MK 1–16，每秒传输一次 EMC，附带随等级增长的额外加成。
- **EMC 链接器**（EMC Link）MK 1–16，可在 EMC、物品与流体之间转换，支持设定导出物品，右键可当贩卖机用（`limitEmcLinkVendor` 控制是否按等级限制）。

### EMC 存储与自动化

- **终极之星**（Magnum / Colossal / Gargantuan × 六级），EMC 存储的核心阶梯。
- **转化接口**（Transmutation Interface）：向应用能源等兼容模组暴露转化空间，可读写。
- **能量凝聚器 MK3**（Condenser MK3）：五合一凝聚器，除底面外每个面都是独立凝聚器，有专属输入、处理与锁定槽，底面统一输出。

### 工具与收纳

- **炼金书**（基础 / 高级 / 大师 / 奥术）：消耗 EMC 记录并传送到坐标，高级减 50% 消耗，大师减 80%，奥术免费，支持跨维度。
- **知识共享之书**：把自己的转化知识传授给别人，避免重复刷 EMC。
- **高级炼金箱**：16 种颜色的炼金袋形态收纳，潜行手持同类炼金袋右键可改颜色。
- **奥术便携转化桌**（Arcane Transmutation Tablet）：集成便携工作台的顶级便携转化桌，默认按 `K` 打开。
- **物质升级器**：右键原地升级收集器、能量之花与继电器，需已习得下一阶配方并支付 EMC 差价。
- **无限燃料 / 无限牛排**：直接从 EMC 账户扣费，永不消耗。

## 安装

本分支使用 Minecraft 26.3、Java 25 和 Fabric Loader 0.19.5 或更高版本，
并在实例的 `mods/` 目录中放入：

- Fabric API 0.165.0+26.3。
- **[ProjectEF Neo +](https://github.com/SpacJoy/ProjectEF-plus) 1.4.8 或更高**，即
  [ProjectEF 1.4.8 Release 页](https://github.com/SpacJoy/ProjectEF-plus/releases/tag/1.4.8) 中适用于 Minecraft 26.3 的完整 JAR。
  这是硬性前置，缺少它 ProjectExpansionNeo+ 不会加载。
- `ProjectExpansionNeo-26.3-1.2.3.jar`。

选择普通的 ProjectEF Neo + JAR，例如 `ProjectEF-26.3-PE1.4.8.jar`，**不要**下载 `-api.jar` 或 `-sources.jar` 作为游戏模组安装。
ProjectEF Neo + 内嵌提供 Forge Config API Port 和权限库，无需单独安装。
同理，本模组的 `-sources.jar` 也不要放进 `mods/`。

1.21.1 分支则需要 Minecraft 1.21.1、Java 21 和 Fabric Loader 0.16.9 或更高版本，以及
[ProjectEF 1.21.1 JAR](https://github.com/wchiway/ProjectEF/releases)。

### 版本对应关系

| 本模组 | 需要的 ProjectEF Neo + | Minecraft |
| --- | --- | --- |
| 1.2.3 | 1.3.4+ | 26.3 |

`fabric.mod.json` 里声明的下限是 `projecte >= 1.3.4`；上面写的 1.4.8 是本分支当前测试过的版本，用更新的 ProjectEF Neo + 一般也没问题。

## 命令

所有命令挂在 `/px` 下，`/projectexpansion` 与 `/pex` 是同一棵命令树的别名。
权限节点前缀为 `projectexpansion.command.`，默认 fallback 等级见下表（`ALL` = 所有人，`GAMEMASTERS` = OP 2）。
装了 `fabric-permissions-api` 的服务端（LuckPerms 等）可以按节点细粒度覆盖。

| 命令 | 作用 | 默认权限 |
| --- | --- | --- |
| `/px emc get <玩家>` | 查看玩家当前 EMC | OP 2 |
| `/px emc add <玩家> <数值>` | 增加 EMC，传负数等于 remove | OP 2 |
| `/px emc remove <玩家> <数值>` | 扣除 EMC，结果不允许为负 | OP 2 |
| `/px emc set <玩家> <数值>` | 直接设置 EMC | OP 2 |
| `/px emc test <玩家> <数值>` | 判断 EMC 是否不低于该值，够返回成功 | OP 2 |
| `/px knowledge learn <玩家> <物品>` | 让玩家习得某物品的转化知识 | OP 2 |
| `/px knowledge unlearn <玩家> <物品>` | 移除玩家的转化知识 | OP 2 |
| `/px knowledge test <玩家> <物品>` | 判断玩家是否已习得 | OP 2 |
| `/px knowledge clear <玩家>` | 清空玩家的全部转化知识 | OP 2 |
| `/px book player <玩家> <add\|clear\|dump\|list\|reindex\|remove> …` | 操作**玩家绑定**的炼金书坐标 | OP 2 |
| `/px book hand <add\|clear\|dump\|list\|reindex\|remove> …` | 操作**主手**那本炼金书的坐标 | OP 2 |
| `/px setowner <坐标> <玩家>` | 把方块（收集器、继电器等）的所有者改成指定玩家 | OP 2 |
| `/px reloademc` | 重载 EMC 映射表，需 `enableReloadEMCCommand` 开启 | OP 2 |
| `/px dumpfuelmap` | 打印燃料映射表（EMC、差值、百分比、序号） | 所有人 |
| `/px wiki` | 输出可点击的 Wiki 链接 | 所有人 |

炼金书的坐标子命令具体用法：

- `add <坐标> <维度> <名称>` —— 添加一个传送点，名称是贪婪字符串，不能重名。
- `remove <名称>` —— 删除指定传送点，内置的返回点不允许删。
- `list` —— 列出全部传送点，坐标与维度是可点击的命令建议。
- `dump` —— 导出成 JSON 并复制到剪贴板，便于备份或迁移。
- `clear` —— 清空全部传送点。
- `reindex` —— 重建内部索引，坐标数据异常时用。

`/px book hand` 系列要求主手拿着炼金书；若那本书是「绑定至玩家」模式，命令会提示改用 `/px book player <玩家> …`。
玩家被命令改动时会不会收到提示，由 `notifyCommandChanges` 控制。

## 配置

配置走 TOML，路径是 `config/projectexpansion/`：

- `client.toml` —— 客户端。`formatEMC`、`fullNumberNames`、`emcDisplay`、`emcDisplayPosition`、`enableLearnedTooltip`、`alchemicalCollectionSound`、`searchType`。
- `server.toml` —— 服务端。`tickDelay`、各类倍率（`collectorMultiplier`、`powerflowerMultiplier`、`relayBonusMultiplier`、`relayTransferMultiplier`、`emcLinkItemLimitMultiplier`、`emcLinkFluidLimitMultiplier`、`emcLinkEMCLimitMultiplier`）、`compactSunBonus`、`sunMultiplierPriceCompensation`、`infiniteFuelCost`、`infiniteSteakCost`、`villagerTradeEmcFill` 系列、`editOthersAlchemicalBooks`、`enableReloadEMCCommand` 等。

`tickDelay` 是模组操作的间隔（单位：刻，默认 20），调大能减轻卡顿，但会让 EMC 产出因取整略微减少。
服务端配置在单人存档里需要开启「对局域网开放」并允许作弊才能改。

## 可选集成

| 模组 | 集成内容 |
| --- | --- |
| JEI | 奥术便携转化桌的配方转移 |
| EMI | 同上 |
| Jade | 方块 EMC / 速率等信息 |
| WTHIT | 同上 |
| Trinkets | 提供专用转化终端槽位，替代原 Curios 集成 |
| Fast Trading | 允许用 EMC 支付村民交易材料（`villagerTradeEmcFillFastTrading`） |

本 Fabric 版本不包含 TOP 集成。

## 本分支改动

### 一、移植到 Minecraft 26.3

底层约定与 ProjectEF 26.3 一致：

| 项目 | 1.21.1 | 26.3 |
| --- | --- | --- |
| 物品模型入口 | `assets/<ns>/models/item/*.json` | `assets/<ns>/items/*.json` |
| 饰品槽图标 | 任意图集 | 必须在 `textures/gui/sprites/` 下 |
| GUI 分层 | 按绘制顺序 | `GuiRenderState` 包围盒树，需要置顶时调 `nextStratum()` |
| 方块物品翻译键 | `block.<ns>.<path>` | `item.<ns>.<path>`，需调 `useBlockDescriptionPrefix()` 切回 |
| access widener | `*.accesswidener` | `*.classtweaker` |
| 构建 | Loom 1.10.x / JDK 21 | Loom 1.18.2 / JDK 25 |

配方 JSON 里引用物品改成字符串，不再是 `{"item": "..."}` 对象。

### 二、本分支独有的行为修复

- **奥术转换桌的数量文字**改在物品图标之后单独分层绘制，不再被图标盖住。
- **EMC 单位**跟随 ProjectEF 的「EMC 单位」设置：设为中文就是 兆 / 京 / 垓，设为英文就是 Trillion / Quadrillion，左上角 HUD、奥术转换桌与各类提示文字同步生效；设为自动时按游戏语言显示（中文为 兆 / 京 / 垓 等中文数量级，不是 Quintillion 这类英文后缀）。该同步需要 ProjectEF 1.4 及以上，更早的前置只是按语言显示。
- **EMC 每秒速率**之前显示成实际值的两倍，现已改为两次采样取平均。
- **堆叠上限**改用 `getMaxStackSize()`，不再直接读 `MAX_STACK_SIZE`，兼容 Stackable 这类堆叠模组。
- **村民交易用 EMC 支付材料**：携带转化桌或奥术便携转化桌选中交易时，缺失的支付物直接按 EMC 购买，不必背包里备齐；`villagerTradeEmcFillRequiresKnowledge` 决定买的东西是否必须先习得。
- **删除失效的 Curios 数据**：上游 1.21.1 树里仍留着 `data/curios/` 文件，但模组实际用 Trinkets，这些死文件已清除，项链和戒指标签改为直接列物品 ID。

### 三、未移植

- **EMI** 没有 26.3 版本，集成源码保留在树里但排除在编译之外。

## 兼容性说明

模组 ID 保持为 `projectexpansion`，存档与数据组件沿用上游格式。
旧版 NeoForge 存档跨加载器迁移尚未验证。
与 ProjectEF Neo + 的联动全部走其公开 API，不改动其内部实现。

## 反馈问题

- [Issues](https://github.com/SpacJoy/ProjectExpansionNeo-plus/issues) —— 崩溃、报错、行为异常
- [上游 Wiki](https://github.com/wchiway/ProjectExpansionNeo/wiki) —— 玩法说明（游戏内 `/px wiki` 也是这个地址）

反馈崩溃时请附上 `crash-reports/` 里的完整日志与 `mods/` 目录截图，只贴最后几行通常定位不到原因。

## 开发

构建、开发环境、资源生成和测试说明见 [开发指南](DEV.md)。

```
./gradlew build                              # 产物在 build/libs/
./gradlew runClient                          # 启动开发客户端
./gradlew build -Pprojectef_jar=<本地 jar>   # 用本地构建的 ProjectEF 代替 GitHub Release
```

## 项目来源

- [上游 Project Expansion](https://github.com/DonovanDMC/ProjectExpansion) —— 原始 NeoForge 模组
- [wchiway/ProjectEF](https://github.com/wchiway/ProjectEF) —— 上游 ProjectEF（1.21.1 分支）
- [SpacJoy/ProjectEF-plus](https://github.com/SpacJoy/ProjectEF-plus) —— 本分支依赖的 26.3 版 ProjectEF
- [本分支仓库（Minecraft 26.3）](https://github.com/SpacJoy/ProjectExpansionNeo-plus)

本项目保留上游代码、资源与作者署名，采用 [MIT 许可证](LICENSE)。
这是非官方扩展，不由 ProjectE 原项目提供支持。
