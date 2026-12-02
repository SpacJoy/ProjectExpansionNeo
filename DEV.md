# 等价交换Neo+扩展开发指南

本文件介绍构建、开发与验证流程。模组功能和安装说明见 [中文 README](README.md) / [English README](README.en.md)。

## 开发环境

需要 JDK 21。项目使用 Fabric Loom、Mojang 官方映射和 Parchment，
具体版本与依赖配置以 [gradle.properties](gradle.properties) 和 [build.gradle](build.gradle) 为准。

当前构建配置：

| 组件 | 版本 |
| --- | --- |
| Minecraft | 1.21.1 |
| Java | 21 |
| Fabric Loader | 0.16.14 |
| Fabric API | 0.116.14+1.21.1 |
| Fabric Loom | 1.10.5 |
| ProjectEF Neo + | 1.3.1（GitHub Release） |

普通构建使用已跟踪的生成资源，不需要 Node.js；重新生成资源时才需要 Bash、Node.js 和 npm。

## 构建

默认由 Gradle 从 [ProjectEF 的 GitHub Releases](https://github.com/wchiway/ProjectEF/releases/latest)
下载前置模组，不需要检出或构建同级 `ProjectE` 项目。
当前使用最新 Release **1.3.1** 的完整包 `ProjectEF-1.21.1-PE1.3.1.jar`，不是 `-api.jar` 或 `-sources.jar`。

直接在本项目根目录执行：

```sh
./gradlew build
```

Release 版本由 `gradle.properties` 中的 `projectef_version` 固定，避免同一份源码的依赖随时间变化。
后续升级时，先检查最新 Release 是否仍适用于 Minecraft 1.21.1 / Fabric，再更新该属性。
下载和重映射缓存均保存在项目内；首次构建需要联网，依赖缓存完整后可使用 `./gradlew build --offline`。

仅在本地调试前置模组时，可显式覆盖默认 Release 依赖：

```sh
./gradlew build -Pprojectef_jar=/path/to/ProjectEF.jar
```

本指南中的命令均从项目根目录执行；Windows 将 `./gradlew` 替换为 `gradlew.bat`。
可安装的产物位于 `build/libs/ProjectExpansionNeo-1.21.1-1.1.1.jar`，
`-sources.jar` 为源码包。文件名中的版本由 `gradle.properties` 决定。

两个 Wrapper 启动脚本都将 `GRADLE_USER_HOME` 固定为项目内的 **`.gradle_home/`**。
IDE 或直接调用 Wrapper 主类时，也应指定相同的 Gradle 用户目录。

ProjectEF Neo + 的发布 JAR 内嵌提供 Forge Config API Port 和权限库。
Loom 的开发环境重映射无法完整暴露前置 JAR 的内嵌库，因此本项目在构建脚本中单独声明相应开发依赖。

## 运行与验证

| 命令 | 用途 |
| --- | --- |
| `./gradlew compileJava` | 编译 Java 源码 |
| `./gradlew build` | 构建发布 JAR 和源码包 |
| `./gradlew runClient` | 启动开发客户端 |
| `./gradlew runServer` | 启动开发服务端 |
| `./gradlew -Pgametest -Precipe_viewer=none runGameTestServer` | 运行无界面 GameTest |
| `./gradlew -Pgametest runClientSmoke` | 运行客户端初始化和物品模型检查 |

`recipe_viewer` 可选 `jei`（默认）、`emi` 或 `none`。例如：

```sh
./gradlew runClient -Precipe_viewer=emi
```

测试模组位于 `src/testmod/`，仅在指定 `-Pgametest` 时启用，不进入发布 JAR。

- GameTest 覆盖收集器库存的嵌套事务、EMC 链接的大整数结算与回滚、
  流体单位及额度恢复、无限燃料在熔炉／高炉／烟熏炉及 ProjectEF 暗物质／红物质熔炉中的放入、持续计费、暂停和存档恢复，
  以及奥术转换终端的主手、副手和无手持打开。
  报告为 `build/gametest-results.xml`。
- `runClientSmoke` 使用独立的 `build/client-smoke/` 目录，
  检查客户端初始化、按键绑定和本模组全部已注册物品的模型，然后自动退出。

### 已有验证记录

2026-09-29：修复奥术转换终端打开时使用未绑定菜单引用的问题后，编译、构建及全部 6 项 GameTest 通过，
包含主手、副手和无手持打开的回归验证。此次未手动验证客户端界面或 Trinkets 槽位的完整交互。
此前已通过 JEI 开发配置下的客户端启动和 174 个物品模型检查。
可选集成的完整游戏内交互仍需结合实际整合包验证；
此前测试环境没有可用的语音朗读库和音频设备，声音与朗读未验证。

Java 修改至少执行编译；涉及事务、燃料、注册或网络的修改按需运行 GameTest。
编译通过不能代替游戏内行为验证。纯文档修改无需启动游戏。

## GitHub Release 发布

发布工作流位于 [`.github/workflows/release.yml`](.github/workflows/release.yml)，
与同级 ProjectEF 的 Release 工作流同构：一个作业里完成构建、生成正文、创建 Release，逻辑全在 workflow 的 bash 步骤内，
没有需要单独维护的 Node 辅助脚本。

### 配置与触发

- 在仓库 **Settings → Secrets and variables → Actions** 中设置 Secret `DEEPSEEK_API_KEY`，启用中文 AI 更新日志。
  调用 [DeepSeek Chat Completions](https://api-docs.deepseek.com/)（`POST https://api.deepseek.com/chat/completions`），模型写死为 `deepseek-v4-flash`。
  设置密钥后，工作流会把当前版本的更新素材（CHANGELOG 版本节或提交标题）发送到 DeepSeek；不会发送源代码、差异或密钥内容。
- tag 使用 `<minecraft_version>-<mod_version>` 格式，例如 `26.3-1.2.3`，与构建产物文件名一致。
  同时兼容 `1.2.3` 和 `v1.2.3`，不支持预发布后缀；每次版本只选择一种 tag 格式。
- 推送匹配格式的 tag 会自动触发。也可以在 Actions 的 **Release → Run workflow** 中，
  将 `version` 填为**已存在**的 tag。工作流不会创建 tag；目标 tag 必须包含本工作流。
- 发布前先更新 `gradle.properties` 的 `mod_version`，并在 `CHANGELOG.md` 补上对应版本节。
  工作流会核对 tag 与 `gradle.properties` 推导出的版本是否一致，不一致时停止发布。

### 发布流程

1. 检出目标 tag（dispatch 时按输入解析），使用 Java 25、项目 Gradle Wrapper 和 `.gradle_home/` 缓存。
   Java 25 由 `gradle/gradle-daemon-jvm.properties` 声明，Gradle 本身与编译工具链都要求 25，两处必须一致。
2. 执行完整 `build`，并校验 `build/libs/ProjectExpansionNeo-<mc>-<mod>.jar` 存在；失败则不发布。
3. 更新日志素材按以下顺序取：手写 `release-notes/<tag>.md` 优先；否则从 `CHANGELOG.md` 抽出当前版本那一节
   （去掉 `Full Changelog` 行，Release 页面自带对比链接）；都没有时退回上一个 tag 以来的提交列表。
4. 有密钥且用的不是手写稿时交给 DeepSeek 整理成面向玩家的中文列表；请求失败或响应异常时回退到原始素材，不阻断发布。
5. 组装正文：AI 摘要 + 安装说明（Java 25 / Fabric Loader / Fabric API / ProjectEF Neo + 前置）+ 产物说明表。
   产物表由 `build/libs` 实际文件驱动，主 jar 置顶，源码 jar 标注「玩家不要下载」。
6. 用 `softprops/action-gh-release` 创建 Release 并上传 `ProjectExpansionNeo-*.jar`。

如果同一发布已经成功，重跑会因 Release 已存在而失败；修改已发布内容需单独人工处理。
已发布 tag 固定了当时的源码；只更新分支后重跑旧 tag，仍会执行旧版工作流。
不要为修复说明而移动已发布 tag；应审核后单独更新 Release 正文。

只检查工作流语法、不构建也不创建 Release：

```sh
actionlint .github/workflows/release.yml
```

本地修改工作流不会自动推送 tag、触发远端 Actions 或创建 Release。

## 资源生成

生成器和模板位于 `src/main/generation/`，生成结果位于 `src/generated/resources/`。
修改生成器或模板后执行：

```sh
./gradlew data
```

该任务调用 `scripts/generate-assets.sh`，使用 `npm ci` 按锁文件安装依赖，
并将 npm 下载缓存保存在 `.gradle_home/npm/`。
修改生成资源时应同步提交生成器或模板与生成结果；普通构建不会自动运行生成器。

## 代码与资源布局

Java 包根目录为 `src/main/java/cool/furry/mc/neoforge/projectexpansion/`。
包名中的 `neoforge` 是历史命名，本项目使用 Fabric 加载器。

| 路径 | 用途 |
| --- | --- |
| Java 包下的 `registries/` | 注册表、数据组件与能力 |
| Java 包下的 `block/`、`item/` | 方块、方块实体与物品 |
| Java 包下的 `platform/` | Fabric 库存、流体和 EMC 事务等平台适配 |
| Java 包下的 `events/`、`commands/`、`net/` | 回调、命令与网络 |
| Java 包下的 `client/`、`gui/`、`rendering/` | 客户端界面与渲染 |
| Java 包下的 `integrations/`、`mixin/` | 可选模组集成与运行时钩子 |
| Java 包下的 `config/`、`capability/`、`util/` | 配置、传送书数据与公共逻辑 |
| `src/main/resources/` | Fabric 元数据、访问权限与静态资源 |
| `src/main/generation/` | TypeScript 资源生成器与模板 |
| `src/generated/resources/` | 已跟踪的生成资源 |
| `src/testmod/` | 独立测试模组 |

## 维护约定

- 中文名使用“等价交换Neo+扩展”，英文显示名使用 `ProjectExpansionNeo+`，发布 JAR 名称仍是 `ProjectExpansionNeo-<mc>-<mod>.jar`（`build.gradle` 的 `archivesName` 不含加号）；模组 ID 保持 `projectexpansion`，
  前置 ProjectEF Neo + 的模组 ID 为 `projecte`。
- 修改注册 ID、数据组件、持久化数据或网络格式时，同时检查写入和读取位置。
- Fabric Transfer API 的模拟与嵌套事务必须能回滚；EMC 保留 `BigInteger` 精度，
  流体使用 Fabric droplets（每桶 81,000）。
- 可选集成需要检查模组加载条件，并保持客户端与服务端的类加载隔离。
- 修改 Gradle 任务时保持配置缓存可用：提前捕获所需值，避免在任务执行闭包中访问 `project`。
- 无限燃料按实际工作 tick 持续结算，仍然不消耗物品，也**不注册进原版燃料表**，
  避免其他模组的机器把它当作普通燃料烧掉且不扣费。
  每 tick 的成本为 `infiniteFuelCost / infiniteFuelBurnTime` EMC；高炉和烟熏炉按原版行为使用一半周期（最短 1 tick）。
  ProjectEF 暗物质／红物质熔炉沿用完整周期，不额外乘等级倍率。
  默认每 1600 个工作 tick 合计消耗 128 EMC：普通和物质熔炉约每 12～13 tick 扣 1 EMC，高炉／烟熏炉约每 6～7 tick 扣 1 EMC。
  整数扣款多付的不足 1 EMC 零头存在物品的 `fuel_credit` 数据组件中；移动或重载继续使用，不能靠重插重置结算。
  没有有效输入、输出堵塞或取出无限燃料后不再扣费；无法支付下一个 tick、未绑定或绑定玩家离线时不再供能。
  余额为 0 时可用完已经支付的少量零头，不会透支。
  `FurnaceFuelMixin` 和 `MatterFurnaceFuelMixin` 仅在熔炉的工作 tick 内支付并提供 1 tick 的燃烧时长，
  普通时长查询和加载不扣费；`SlotPredicatesMixin` 保留 ProjectEF 燃料槽支持。
  已存在的旧版预付燃烧时长（包括正常燃料的余火）自然结束后才进入新模式，避免重复扣费或清空正常余火。
  这些 mixin 直接依赖 ProjectEF 内部方法名（`getItemBurnTime`、`tickServer`、`SlotPredicates.FURNACE_FUEL`），
  升级 `projectef_version` 后必须重新核对并运行 GameTest。
- 不提交 `.gradle_home/`、`.gradle/`、`build/`、`run/` 和 `node_modules/`。
- 旧 `buildSrc/` 与发布脚本未接入 Fabric 构建，不作为本项目的常规构建入口。
