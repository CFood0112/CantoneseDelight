# V1 代码冻结前审计 · 01 构建与发布 JAR

构建于 2026-12-01 执行，报告于 2026-12-02 完成（香港时间）。证据来自当前工作区、Gradle 实际输出和本轮生成的归档。下文源码位置均相对于仓库根目录。

## 工作区与构建输入

- 根项目 `CantoneseDelight` 在 `settings.gradle:11–12` 声明三个子项目。`common` 有 78 个生产 Java 源文件，负责通用逻辑、Mixin、assets 和 data。`fabric` 有 2 个生产 Java 源文件，`neoforge` 有 3 个。根目录的两个 `1.21.1-*` 是本地实例。
- `gradle.properties:5–14` 锁定 Minecraft **1.21.1** 和模组版本 **0.1.0-gate13.1**。`gradle/wrapper/gradle-wrapper.properties:3–4` 指定 Gradle **9.5.0** 及分发包 SHA-256。`build.gradle:2–8` 指定 Architectury Plugin **3.5.170**、Architectury Loom **1.17.493** 和 Gradle 运行时 Java 21。`build.gradle:63–76` 指定 Java 21 字节码和 Mojang 官方映射。本轮使用 Amazon Corretto **21.0.5**。
- 双端均使用 Architectury API **13.0.11**。Fabric 使用 Loader **0.20.1**、Fabric API **0.116.17+1.21.1**、Farmer’s Delight Refabricated **1.21.1-3.3.6+refabricated**（Modrinth `wbVXT4Ua`）。NeoForge 使用 **21.1.265**、Farmer’s Delight **1.3.4**（Modrinth `XTVZDOol`）。构建坐标见 `fabric/build.gradle:10–15`、`neoforge/build.gradle:10–14`。加载器约束见 `fabric/src/main/resources/fabric.mod.json:11–17`、`neoforge/src/main/resources/META-INF/neoforge.mods.toml:12–35`。五个外部模组 JAR 的本地 SHA-256 均与 `build.gradle:39–43` 一致。
- 开始时 `git --no-optional-locks status --short --branch --untracked-files=all` 仅显示分支 `dev/v1-implementation`。从实际磁盘复制项目，校验三个模块全部 `src/`、构建脚本、Gradle 属性、Wrapper 和验证元数据，共 **640 个文件**，逐字节一致。按相对路径排序，对「路径 UTF-8 + NUL + 文件 SHA-256 的 32 个字节」串联后取 SHA-256，结果为 `3798f326c8cd0f7735b732b20a787d6f372e3caf02ca68cd97fd65551073f1c0`。
- 构建使用独立临时项目和 Gradle 用户目录，预置本机依赖和 Loom 映射缓存。项目没有带入旧的 `build/` 或发布 JAR。每次指定 `--rerun-tasks --no-build-cache --no-daemon --warning-mode all --console=plain --continue`，用临时 init 脚本为 JavaCompile 添加 `-Xlint:deprecation`。不传 `-Pgate1Audit`，生产与审计入口的开关见 `build.gradle:78–81`、`build.gradle:178–196`。

## 冻结结论与实际构建

**默认严格发布构建失败。** Gradle 联网解析依赖时，在执行 Java 编译前因缺少校验值退出。改用 `--dependency-verification lenient` 留存全部诊断后，`:fabric:build` 和 `:neoforge:build` 均成功，19 个可执行任务全部实际执行，耗时 3 分 14 秒。两端均生成正式文件名的 remap JAR，编译错误 0。下文 JAR 核查针对这两件新产物。**本专项确认 P0 为 0、P1 为 0。默认严格构建仍是冻结阻塞项。**

| 轮次及条件 | 退出码 | 实际结果 |
|---|---:|---|
| 1 · 离线、默认严格校验 | 1 | 25 秒。复制的缓存无法解析 `architectury-plugin:architectury-plugin.gradle.plugin:3.5.170`，见 `build.gradle:2`、`build-1.log:19`。 |
| 2 · 联网、默认严格校验 | 1 | 39 秒。根项目 classpath 的 `junit-bom-5.7.1.module` 缺 SHA-256，见 `build-2.log:8–11`。 |
| 3 · 严格校验，仅对上一项改用已锁定的 POM | 1 | 1 分 22 秒。通过根项目配置后，NeoForge 配置阶段报告 `junit-bom-5.10.0.module`、`junit-bom-5.10.1.module` 缺校验值，见 `build-3.log:12–16`。 |
| 4 · 严格校验，三项 JUnit BOM 均使用已锁定的 POM | 1 | 20 秒。Loom 在前次中止后重建缓存，报告 `intermediary-1.21.1-v2.jar` 和对应 POM 缺校验值，见 `build-4.log:10–20`。 |
| 5 · 联网、lenient，仅加弃用诊断 | 0 | `build-5.log:224`、`build-5.log:289`、`build-5.log:315` 进入 common、Fabric、NeoForge 编译；两端执行 jar、remapJar、assemble、build。最终成功见 `build-5.log:392–397`。两端 test 均为 `NO-SOURCE`。 |

可在隔离的磁盘副本中用 Java 21 复现发布入口。以下是本轮两端共用的命令。第 1 轮另加 `--offline`，第 3、4 轮另载临时仓库选择脚本，第 5 轮另加 `--dependency-verification lenient`。后者只用于检查可编译性及包内容。

```powershell
.\gradlew.bat :fabric:build :neoforge:build --rerun-tasks --no-build-cache --no-daemon --warning-mode all --console=plain --continue --init-script ..\deprecation.init.gradle
```

五份原始日志、init 脚本和生成目录均在 `%TEMP%\cd-v1-audit-1796131359397b\`。本报告引用的 `build-N.log:行号` 均相对于该目录。`build-5.log` 的 SHA-256 为 `d79eea98493b413e81f68b2c2e0b209998d09c048434a8a1c3774146b141c13e`。本报告下面列出全部校验与警告类别，临时目录清理后仍可据此定位。

### P2 · 默认严格校验阻断双端发布自动化

- **证据。** `gradle/verification-metadata.xml:4` 开启元数据校验，`gradle/verification-metadata.xml:2042–2060` 为相关 JUnit BOM 登记了 POM。第 2 轮实际请求了 `.module`。第 5 轮最终诊断的 **47 件**包含 **45 件缺校验值、2 件本地生成 JAR 的 SHA-256 不符**（`build-5.log:317–364`）。合并前四轮并按工件去重后为 **47 件缺校验值、2 件不符**，缺项逐件列于附表。
- **映射差异。** `gradle/verification-metadata.xml:681` 的本机缓存命中锁定值 `fe2c50972904dc5a69099ab0c6cb059e2d77399039486dea4febe9f7f1d61210`；本轮校验记录为 `660153baf14c93ba284ca2bb8221d9c6717f8e5241eccc4ddd8ab7a534dcbbd8`。与原缓存比对本轮磁盘上再次生成的映射 JAR，唯一文件 `mappings/mappings.tiny` 的内容均为 `e2ccb07abfc7f4a045c638fa746f36be44240fcca3346974c9a0894037342fe7`，ZIP 头的时间字段发生变化。`gradle/verification-metadata.xml:1461` 的 NeoForge 开发用 merged Minecraft JAR 从锁定值 `b93ab94fbd8e8727ab43b609f0e8253388446d63fc2d1cb786290e6988922a8a` 变为 `71afe6ce02630427b56723a3f6473d2012eb55801125bba2ca2d4d8c81fd8e43`。10,564 个文件逐项解压后的 SHA-256 全部相同，归档顺序和条目时间变化。
- **复现路径。** 为单人客户端或独立服务端制作发布包，使用当前源码、独立 Gradle 用户目录并让 Gradle 重新解析插件，按上方命令运行默认严格构建。Loom 缓存重建可继续暴露映射和构建工具的校验问题。故障出现在生成可部署 JAR 之前。单人、联机、独立服和旧档加载均未执行。
- **最小修复。** 从发布源独立确认附表实际使用的外部工件并补录对应校验值。对两件本地生成物，优先固定生成归档的顺序和时间，或将校验边界移到已验证的输入与稳定的条目内容。之后用空缓存和热缓存分别跑通默认严格构建。保留外部依赖的严格校验。

## 编译与资源处理诊断

### P3 · Java API 弃用与待移除警告

共 **18 条**。common 报 16 条，其中 14 条为区块加载检查、2 条为菜单工厂。Fabric 模块自身 0 条，NeoForge 模块自身 2 条。表中的行号对应磁盘源码，日志列为 `build-5.log` 行号。

| 源码位置 | 次数 | 日志行 | API |
|---|---:|---|---|
| `common/src/main/java/dev/cfood/cantonesedelight/block/DelightCropBlock.java:58` | 1 | 225 | `LevelReader.hasChunkAt(BlockPos)` |
| `common/src/main/java/dev/cfood/cantonesedelight/block/entity/ClayPotBlockEntity.java:41` | 1 | 228 | `LevelReader.hasChunkAt(BlockPos)` |
| `common/src/main/java/dev/cfood/cantonesedelight/block/entity/ClayPotBlockEntity.java:89` | 1 | 231 | `LevelReader.hasChunkAt(BlockPos)` |
| `common/src/main/java/dev/cfood/cantonesedelight/block/entity/SteamerBlockEntity.java:38` | 1 | 234 | `LevelReader.hasChunkAt(BlockPos)` |
| `common/src/main/java/dev/cfood/cantonesedelight/block/entity/SteamerBlockEntity.java:45` | 1 | 237 | `LevelReader.hasChunkAt(BlockPos)` |
| `common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokBlockEntity.java:162` | 2 | 240、243 | `LevelReader.hasChunkAt(BlockPos)` |
| `common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokHeat.java:17` | 1 | 246 | `LevelReader.hasChunkAt(BlockPos)` |
| `common/src/main/java/dev/cfood/cantonesedelight/block/HangingCantoneseSausageBlock.java:32` | 1 | 249 | `LevelReader.hasChunkAt(BlockPos)` |
| `common/src/main/java/dev/cfood/cantonesedelight/block/SteamerBlock.java:47` | 1 | 252 | `LevelReader.hasChunkAt(BlockPos)` |
| `common/src/main/java/dev/cfood/cantonesedelight/entity/GooseEntity.java:117` | 1 | 255 | `LevelReader.hasChunkAt(BlockPos)` |
| `common/src/main/java/dev/cfood/cantonesedelight/entity/GooseEntity.java:152` | 1 | 258 | `LevelReader.hasChunkAt(BlockPos)` |
| `common/src/main/java/dev/cfood/cantonesedelight/registry/ModMenus.java:12` | 1 | 261 | `MenuRegistry.of(SimpleMenuTypeFactory)`，待移除 |
| `common/src/main/java/dev/cfood/cantonesedelight/registry/ModMenus.java:13` | 1 | 266 | `MenuRegistry.of(SimpleMenuTypeFactory)`，待移除 |
| `common/src/main/java/dev/cfood/cantonesedelight/world/GooseSpawning.java:27` | 1 | 271 | `LevelReader.hasChunkAt(BlockPos)` |
| `common/src/main/java/dev/cfood/cantonesedelight/world/Seawater.java:11` | 1 | 274 | `LevelReader.hasChunkAt(BlockPos)` |
| `neoforge/src/main/java/dev/cfood/cantonesedelight/neoforge/CantoneseDelightNeoForgeClient.java:9` | 2 | 368、371 | `EventBusSubscriber.bus()` 与 `EventBusSubscriber.Bus`，均待移除 |

- **复现路径。** 为单人或独立服编译 common 即可复现前 16 条，编译 NeoForge 客户端入口类可复现后 2 条，使用上文的 `-Xlint:deprecation`。同一行的两个调用或两个被移除的符号分别计数。
- **最小修复。** 区块检查应保留“未加载直接返回、不会同步载入区块”的行为，并回归区块边界。菜单改用本版建议的 `MenuType` 构造方式，保留原功能标志。NeoForge 客户端订阅注解移除显式 `bus=...`，保留 `Dist.CLIENT` 和事件类型。依赖源码中 Architectury `MenuRegistry.java:100` 与 FML `EventBusSubscriber.java:68` 分别给出了迁移说明。

### 其余构建输出

| 记录 | 复现路径与证据 | 最小处理 |
|---|---|---|
| P2 · Gradle 10 将拒绝的任务 API，1 条 | 为单人或独立服打包时，`:fabric:processResources` 在执行阶段读取 `Task.project`。源码 `build.gradle:182`，输出 `build-5.log:291–295`。两端共用该闭包。 | 在配置阶段捕获版本字符串，在 `filesMatching` 中传给 `expand`。 |
| P3 · unchecked 提示，1 处 | 双端 common 编译见 `build-5.log:277–278`。用 `javac --release 21 -Xlint:unchecked` 单独复核返回 0，唯一告警在 `common/src/main/java/dev/cfood/cantonesedelight/registry/ModItems.java:133`，创建了泛型 varargs 数组。 | 选择不会建立泛型数组的物品注册重载，同时保留延迟解析物品的时机。 |
| P3 · 重映射输出，2 次相同消息 | 在为独立服或单人客户端重新生成 NeoForge 构建依赖时，`build-5.log:213`、`build-5.log:218` 输出 `{1}(Ljava/lang/String;)V is not fully qualified.`。紧邻 `mojang -> named` 的依赖重映射；日志未给出类名或所属模组。生产 Mixin 清单见 `common/src/main/resources/cantonesedelight.mixins.json:5`。 | 用重映射详细日志确认发出消息的输入和 selector 后，只调整对应声明或依赖版本。 |
| 资源、refmap 与缓存通知 | 双端 `processResources` 成功；运行中未观察到 JSON、资源缺失或 refmap 读取失败警告。Gradle 的资源处理弃用项已单列。两端 `validateAccessWidener` 均为 `NO-SOURCE`（`build-5.log:305`、`build-5.log:387`）。`build-5.log:23–24` 为上次中止后 Loom 重建缓存的通知，另有 Mojang 官方映射许可横幅。 | 资源另按下表比对源文件和解析归档；缓存通知已随重建结束。 |

## 双端发布 JAR 核查

`fabric/build.gradle:15–20` 和 `neoforge/build.gradle:14–19` 将各自变换后的 common 内容合入平台 JAR，并设置 `DuplicatesStrategy.EXCLUDE`。本表仅统计本轮隔离项目的 `fabric/build/libs/` 和 `neoforge/build/libs/` 中下列普通 JAR。两个 ZIP 都通过全条目 CRC 检查及仓库 `tools/Verify-ReleaseJars.ps1:5–28` 的发布校验。

| 实测 | Fabric | NeoForge |
|---|---:|---:|
| 文件 | `cantonesedelight-fabric-0.1.0-gate13.1.jar` | `cantonesedelight-neoforge-0.1.0-gate13.1.jar` |
| 字节数 | 1,182,070 | 1,193,406 |
| SHA-256 | `4523410dca959e0568f5623ca58ac1b5fa2669b68afea6ede314aa9c06e06a17` | `bdc9b63ee952b48cc0966ecd7becf169310c4d314e70dc3eaf0fcec3085bb6a8` |
| ZIP 条目（文件 + 目录） | 673（606 + 67） | 678（608 + 70） |
| `.class`（均为 Java 21，主版本 65） | 129 | 130 |
| `assets/` / `data/` 文件 | 365 / 109 | 365 / 110 |
| 预期生产资源实到 / 预期 | 476 / 476 | 477 / 477 |
| JSON 解析成功 / 总数 | 292 / 292 | 292 / 292 |
| 重复路径 / 美术工具或文档残留 / 缺失的预期资源 | 0 / 0 / 0 | 0 / 0 / 0 |

- **元数据与入口。** Fabric 含一份 `fabric.mod.json`，其中 main、client 入口均有对应 class。NeoForge 含一份 `META-INF/neoforge.mods.toml`，对应 `@Mod` 类存在。两端版本占位符均展开为 `0.1.0-gate13.1`。生产源资源与包内容逐项比对，只有加载器元数据经过构建处理；按占位符展开后解析，JSON / TOML 语义与源码相同。两包额外的非 class 文件均只有 `META-INF/MANIFEST.MF`。见 `fabric/src/main/resources/fabric.mod.json:4`、`:9`、`neoforge/src/main/resources/META-INF/neoforge.mods.toml:5–11`、`neoforge/src/main/java/dev/cfood/cantonesedelight/neoforge/CantoneseDelightNeoForge.java:6`、`build.gradle:178–183`。
- **Mixin、AT/AW、refmap。** 两包各有一份 `cantonesedelight.mixins.json`，包含声明的 9 个 Mixin 类。用 Java 21 `javap -p -v` 读取本轮 JAR 中的 9 个类，确认 Fabric 成品注解使用 intermediary 名称，NeoForge 对应注解使用 Mojang 名称，例如 `BottleItemMixin` 的 `method_7725` / `turnBottleIntoItem`，`SaltFurnaceMixin` 的 `method_31651` / `serverTick`。两端生产配置均未声明独立 refmap、AT 或 AW，包内也无此类文件。见 `fabric/src/main/resources/fabric.mod.json:10`、`neoforge/src/main/resources/META-INF/neoforge.mods.toml:11`、`common/src/main/resources/cantonesedelight.mixins.json:2–6`、`common/src/main/java/dev/cfood/cantonesedelight/mixin/BottleItemMixin.java:18`、`common/src/main/java/dev/cfood/cantonesedelight/mixin/SaltFurnaceMixin.java:21`。
- **资源。** 各包含 20 份 blockstate、3 份语言文件、157 份模型、160 张纹理、23 个 Ogg、1 份音效定义和 1 份音效署名。两端都有 21 份战利品表、58 份配方、18 份标签和 12 份 worldgen。NeoForge 多出的 1 份是 `neoforge/src/main/resources/data/neoforge/data_maps/item/compostables.json:4` 定义的堆肥映射。所有包内 JSON 严格解析且无重复对象键；对本模组命名空间内的模型、纹理、音频等直接引用，485 个去重的「引用文件、目标」组合涉及 209 个目标，包内均有对应文件。
- **污染与重复。** common 与各端生产资源源路径重叠均为 0。检查 ZIP 中央目录的原名及大小写、斜线归一化后的名称，均无重复。未发现截图、接触表、临时备份、Undo 状态、docs、audit 测试入口或第三方 class。核对的实际工具输出包括 `tools/item-icon-console/Console.ps1:30` 的状态文件、`:143` 的备份、`:229` 的接触表及 `tools/item-icon-console/ModelSubmission.ps1:145` 的截图路径。包内文本署名来自生产资源 `common/src/main/resources/assets/cantonesedelight/sounds/CREDITS.txt:1`。
- **运行边界。** 本轮执行构建与 JAR 静态校验，未启动游戏、连接联机服务器或加载旧档。P0/P1 仅统计本专项已证实的问题。RB-02 的图标占位与音效听审未重复列项。

## 附表 · 实际缺少校验值的外部工件

以下是第 2 至第 5 轮 Gradle 依赖验证 HTML 按坐标和文件名去重后的 **47 件**；两件内容已核对的本地生成 JAR 单列于上面的冻结阻塞。HTML 位于临时项目的 `build/reports/dependency-verification/at-*/dependency-verification-report.html`，第 2、3、4 轮首条缺项分别见其第 37 行；第 5 轮汇总同时见 `build-5.log:317–364`。

| 坐标 | 文件 |
|---|---|
| `com.github.jponge:lzma-java:1.3` | `lzma-java-1.3.jar`、`lzma-java-1.3.pom` |
| `com.nothome:javaxdelta:2.0.1` | `javaxdelta-2.0.1.jar`、`javaxdelta-2.0.1.pom` |
| `net.fabricmc:intermediary:1.21.1` | `intermediary-1.21.1-v2.jar`、`intermediary-1.21.1.pom` |
| `net.neoforged.accesstransformers:at-cli:10.0.2` | `at-cli-10.0.2.jar`、`at-cli-10.0.2.module` |
| `net.neoforged.fancymodloader:loader:4.0.45` | `loader-4.0.45-sources.jar` |
| `net.neoforged.installertools:binarypatcher:2.1.2` | `binarypatcher-2.1.2-fatjar.jar`、`binarypatcher-2.1.2.module` |
| `net.neoforged.installertools:cli-utils:2.1.2` | `cli-utils-2.1.2.jar`、`cli-utils-2.1.2.module` |
| `net.neoforged.installertools:installertools:2.1.2` | `installertools-2.1.2-fatjar.jar`、`installertools-2.1.2.module` |
| `net.neoforged:AutoRenamingTool:2.0.3` | `AutoRenamingTool-2.0.3-all.jar`、`AutoRenamingTool-2.0.3.module` |
| `net.neoforged:accesstransformers:10.0.2` | `accesstransformers-10.0.2.jar`、`accesstransformers-10.0.2.module` |
| `net.neoforged:mergetool:2.0.3` | `mergetool-2.0.3-fatjar.jar`、`mergetool-2.0.3.module` |
| `net.neoforged:srgutils:1.0.0` | `srgutils-1.0.0.jar`、`srgutils-1.0.0.module` |
| `net.sf.jopt-simple:jopt-simple:6.0-alpha-3` | `jopt-simple-6.0-alpha-3.jar`、`jopt-simple-6.0-alpha-3.pom` |
| `org.apache.logging.log4j:log4j-api:2.12.4` | `log4j-api-2.12.4.pom` |
| `org.apache.logging.log4j:log4j-api:2.17.1` | `log4j-api-2.17.1.jar`、`log4j-api-2.17.1.pom` |
| `org.apache.logging.log4j:log4j-bom:2.17.1` | `log4j-bom-2.17.1.pom` |
| `org.apache.logging.log4j:log4j-core:2.12.4` | `log4j-core-2.12.4.pom` |
| `org.apache.logging.log4j:log4j-core:2.17.1` | `log4j-core-2.17.1.jar`、`log4j-core-2.17.1.pom` |
| `org.apache.logging.log4j:log4j:2.12.4` | `log4j-2.12.4.pom` |
| `org.apache.logging.log4j:log4j:2.17.1` | `log4j-2.17.1.pom` |
| `org.apache.logging:logging-parent:3` | `logging-parent-3.pom` |
| `org.junit:junit-bom:5.10.0` | `junit-bom-5.10.0.module` |
| `org.junit:junit-bom:5.10.1` | `junit-bom-5.10.1.module` |
| `org.junit:junit-bom:5.7.1` | `junit-bom-5.7.1.module` |
| `org.junit:junit-bom:5.9.3` | `junit-bom-5.9.3.module` |
| `org.ow2.asm:asm-commons:9.7` | `asm-commons-9.7.jar`、`asm-commons-9.7.pom` |
| `org.ow2.asm:asm-tree:9.7` | `asm-tree-9.7.jar`、`asm-tree-9.7.pom` |
| `org.ow2.asm:asm:9.9.1` | `asm-9.9.1.jar`、`asm-9.9.1.pom` |
| `trove:trove:1.0.2` | `trove-1.0.2.jar`、`trove-1.0.2.pom` |
