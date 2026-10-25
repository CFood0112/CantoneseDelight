# Gate 1 — 双 Loader 基础工程与依赖验证

> 历史记录说明：本文“无 Gameplay 注册 / 权威规格未修改”等描述对应 Gate 1 完成时的提交。随后所有者于 2026-10-26 单独批准猪肉→FD 培根→肉馅加工链；当前代码和规格已随该定向授权更新，见 [修改记录](MINCED_PORK_AMENDMENT.md)。

审计日期：2026-10-25 至 2026-10-26，Asia/Hong_Kong。分支 `dev/v1-implementation`。范围为已获批准的基础工程、依赖和隔离验证；权威规格文件未修改。Gate 2 尚未批准。

## 最终版本基线

| 组件 | 锁定值 / 实际验证值 |
|---|---|
| Minecraft | 1.21.1 |
| Java | 构建启动与编译强制 Java 21，release 21；实际使用本机 Amazon Corretto 21.0.5.11.1。可移植配置锁 major，不把本机绝对路径或 JDK 二进制写入仓库 |
| Gradle Wrapper | 9.5.0，官方 bin ZIP SHA-256 `553c78f50dafcd54d65b9a444649057857469edf836431389695608536d6b746` |
| Architectury Plugin | 3.5.170 |
| Architectury Loom | 1.17.493 |
| Architectury API | 13.0.11，common / fabric / neoforge 对应制品 |
| Mappings | Minecraft 1.21.1 官方 Mojang mappings；未叠加 Parchment。客户端 mappings SHA-1 `2244b6f072256667bcd9a73df124d6c58de77992`，服务端 `03f8985492bda0afc0898465341eb0acef35f570` |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.116.17+1.21.1 |
| NeoForge | 21.1.265；其 FML 为 4.0.45，NeoForm 为 1.21.1-20240808.144430 |
| FD Fabric | 1.21.1-3.3.6+refabricated；`maven.modrinth:farmers-delight-refabricated:wbVXT4Ua` |
| FD NeoForge | 1.3.4；`maven.modrinth:farmers-delight:XTVZDOol` |

上述 Gradle 版本均为确定值，没有动态 `+` 或 SNAPSHOT 选择器（Fabric API 版本里的 `+1.21.1` 是固定版本字符串的一部分）。`gradle/verification-metadata.xml` 保存实际解析的构建、游戏库与运行依赖 SHA-256（包括 metadata）；`verifyPinnedModArtifacts` 单独检查五个关键 Mod 制品。Loom 本地生成的 `remapped.*` 派生产物不做外部制品哈希校验，其原始下载 JAR 仍须通过校验。Modrinth version ID 为固定发布坐标，项目没有使用本地第三方 JAR 的 files()/flatDir 依赖。校验记录由本轮官方仓库解析生成，不等同第三方签名认证。

本地基线盘点、全部 Mod 哈希和与 Gate 0 候选的版本差异详见 [GATE1_LOCAL_ENVIRONMENT.md](GATE1_LOCAL_ENVIRONMENT.md)。Fabric FD、NeoForge FD 和 Fabric API 与本地文件逐字节一致；Architectury Maven 与本地同版本的 ZIP 封装不同，但解压后所有条目名称/内容一致，已记录不同文件级哈希。

## 工程与边界

- `common`：唯一公共启动类，只记录初始化日志；没有游戏内容注册，也没有客户端或 Loader 专属引用。
- `fabric`：Fabric 入口与 metadata，Gradle 获取 Fabric API / Architectury / FD。
- `neoforge`：NeoForge 入口与 metadata，`loom.platform=neoforge`，Gradle 获取 Architectury / FD。
- `src/audit/`：仅通过 `-Pgate1Audit` 加入编译。包含服务器断言、客户端标题画面断言、隔离熔炉 Mixin。正式构建不包含这些类、配置和 entrypoint。
- 普通构建不注册任何 Cantonese Delight item/block/entity/recipe/menu。独立运行时断言确认 item namespace 为空。
- 当前没有 `@ExpectPlatform` 桥接，关闭未使用的自动 injectables，避免随机桥接类名影响输出；将来需要桥接时必须重新验证配置。
- `.gitignore` 已修复 Wrapper JAR 例外顺序、取消广泛 `generated/` 忽略，整体忽略用户的两个 `1.21.1-*/` 安装、`.tools/`、构建输出和 run 目录。第三方 Mod、Minecraft、完整游戏目录与账户文件未加入 Git。

## 四种启动证据

客户端测试实际使用用户提供的运行目录和其中原有 Mod，libraries/assets 复用本机 `D:/工具箱/.minecraft`。使用不读取账户文件的开发身份，验证资源加载后真实 `TitleScreen`、overlay 已关闭，持续 40 个 client tick，再主动退出。首次辅助功能引导由隔离夹具在内存中关闭，未写回用户设置。

服务端使用 Gradle Dedicated Server launch target，并绑定 `127.0.0.1:25575` / `25576`；不是集成单人世界。独立 `gate1-audit` 世界位于各模块忽略的 run 目录。先达到 `Done`，再执行断言，保存世界并以退出码 0 退出。

| 环境 | 最终证据（香港时间） | 结果 |
|---|---|---|
| Fabric Client | 23:56:45 `GATE1 CLIENT TITLE SCREEN SUCCESS platform=fabric` | 启动成功，退出 0 |
| NeoForge Client | 23:57:01 `GATE1 CLIENT TITLE SCREEN SUCCESS platform=neoforge` | 启动成功，退出 0 |
| Fabric Dedicated Server | 23:56:01 `Done` 与 `GATE1 SERVER AUDIT SUCCESS platform=fabric` | 启动/断言成功 |
| NeoForge Dedicated Server | 23:56:14 `Done` 与 `GATE1 SERVER AUDIT SUCCESS platform=neoforge` | 启动/断言成功 |

包含两端服务器任务的最终命令返回 `BUILD SUCCESSFUL in 29s`、退出 0。客户端/服务器日志保存在忽略的本地运行目录，未提交完整环境日志。测试 JAR 在验证后从用户 mods 目录移出，保存在忽略的 `.tools/` 中。

## FD Registry / Recipe / Tag 与技术测试

两端均实测通过：

1. item registry：`farmersdelight:rice`、`raw_pasta`、`onion`、`tomato_sauce`、`iron_knife`。
2. block registry：`farmersdelight:stove`、`cooking_pot`、`cutting_board`。
3. recipe type / serializer：`farmersdelight:cooking`、`cutting`，各抽样一次 JSON codec encode/decode 往返保留结果类型。
4. tags：Stove 和普通营火属于 `farmersdelight:heat_sources`；漏斗属于 `heat_conductors`；FD 铁刀属于 `c:tools/knife`。此处验证标签，不将所有热源交互/熄灭状态测试标成完成。
5. 容器：FD 番茄酱定义返碗；原版蜂蜜瓶定义返玻璃瓶。隔离临时 Cooking Pot 配方实际消费一瓶蜂蜜后，准确生成一个空瓶 ItemEntity。两端 API 签名仍有差异，不能直接共享 NeoForge 的 ItemStackHandler。
6. 切板冲突：实际猪肉配方产两片培根。通过真实 CuttingBoardRecipe codec 创建临时糖产物副本，两个配方都接受相同猪肉+刀；隔离 RecipeManager 一次 lookup 只返回一个，观察结果为 FD 培根配方。没有给生产 recipe manager 安装肉馅配方，没有改变 FD 培根或 Gameplay Spec；一次选中不证明所有重载/排序下都固定选中。
7. 熔炉技术可行性：临时内存配方 `honey_bottle → sugar`，处理两个堆叠瓶装输入。原版 baseline 空瓶 0；仅 audit 构建的 gated `serverTick` Mixin 启用后空瓶 2、产物 2，两端相同。关闭 hook 后不介入。该结果证明窄适配可行，**不等于海水瓶正式功能已实现或通过漏斗、满槽、拆块、存档等全生命周期验收**。

临时配方随后恢复，scratch block 状态恢复；测试只在新建隔离世界中运行。Mixin、临时配方和 `gate1audit` namespace 不是正式内容。

## NEEDS VERIFICATION 关闭边界

| Gate 0 项目 | Gate 1 后状态 |
|---|---|
| NV-01 | 关闭：基础工具链/精确版本/构建/四种启动与独立干净检出复现全部通过；原有两个 gitignore 问题已修复 |
| NV-02 | 关闭本轮关键 FD Registry / Recipe / Tag 与 JAR 一致性验证；未来新增 API 调用另行测试 |
| NV-03 | Gate 1 时完成冲突复现；2026-10-26 所有者已批准培根二次加工方案，后续验收见定向修改记录 |
| NV-04 | 双端窄 hook 的技术可行性已验证；正式海水瓶生命周期保持待验证 |
| NV-05 | FD/原版基线返还行为已验证；Cantonese Delight 自有容器与取消/破坏/多人守恒尚未实现 |
| NV-08 | 关键热源标签已验证；点燃/熄灭、传热边界、共享燃料行为保留 |
| NV-09 | FD 样本 JSON codec 往返通过；自有配方匹配、网络 codec、reload 保留 |
| NV-14 | 当前骨架的专服加载和客户端入口通过；后续 Gameplay 网络、存档、并发保留 |
| NV-06/07/10/11/12/13/15/16 | 后续系统或设计验证，仍开放 |

## 新发现的问题与处理

- Loom 1.10.455 实际不支持本地 FD 3.3.6 的 `classTweaker v2` / enum extension；已升级固定到 1.17.493。官方 Fabric 文档说明 enum extension 要求 Loom 1.16+，不能沿用 Gate 0 的旧工具链假设。未降级或编辑用户 FD JAR。
- Architectury 分发渠道 ZIP 封装差异已逐 entry 校验并记录，正式依赖锁官方 Maven 哈希。
- NeoForge 开发模块不允许 common 和 platform 的审计类共享完全相同的 Java package；已将 NeoForge 审计入口移到子包。正式入口原本已分包。
- 用户 NeoForge manifest 列出重复 library；自建测试 launcher 必须去重 classpath，否则 BootstrapLauncher 在 mod 初始化前报 Duplicate key。已修正脚本，没有编辑用户 manifest。
- 初版测试在 server thread 的 stopped 回调直接 `System.exit` 会与 JVM shutdown hook 等待形成退出阻塞；改由独立线程等待 server thread 结束后退出，最终两个专服任务均正常退出。
- Gradle 当前存在面向 Gradle 10 的弃用提示，锁定 9.5.0 下构建通过；不能未经验证升级 Gradle 10。NeoForge dev log 的 URI/union scheme、generated 临时 mod 差异等提示未阻止本轮启动。
- 独立检出发现 Loom 的 `remapped.*` 本地派生产物无法按原工作目录哈希校验；已仅对该生成组设置 trust exception，继续验证原始 Maven/Modrinth JAR 和 metadata。没有禁用依赖校验或宽泛信任外部下载组；修正后干净检出通过。

## 构建复现记录

普通 `clean build verifyPinnedModArtifacts` 已通过，依赖校验启用；`Verify-ReleaseJars.ps1` 确认两端正式 JAR 包含 common 启动类、所有项目 class 为 Java 21、没有 audit 或第三方类。

独立 Git clone 位于忽略的 `.tools/clean-checkout`，从提交 `709b35d` 创建，再 fast-forward 至 `dff6968`（后者仅修正生成制品的校验范围）。clone 中没有用户本地游戏目录，没有复制原工作区 `.gradle` / build 输出。

在该检出目录使用已提交 Wrapper 执行：

```powershell
./tools/gradle21.ps1 -UseSystemProxy clean build verifyPinnedModArtifacts --no-build-cache --console=plain
./tools/Verify-ReleaseJars.ps1
```

结果：`BUILD SUCCESSFUL in 10s`，26 个任务中 24 个实际执行、2 个 up-to-date，没有 FROM-CACHE 任务；两端正式包内容验证通过。复用的是用户级 Maven/Minecraft 下载缓存，不是原工作区构建产物，也没有把本地第三方 JAR 当成依赖。

| 最终 JAR | 原工作区与独立检出共同 SHA-256 |
|---|---|
| cantonesedelight-fabric-0.1.0-gate1.jar | `7075be2b04f1ee2a8a02bffec7e002c987ee993b09a6951259ddbdd5f974b712` |
| cantonesedelight-neoforge-0.1.0-gate1.jar | `1b12941ea6e0b430b7436ead4eba86cd82391df5b988c60f4592b1ad3d187fbf` |

本轮在两条独立目录路径下得到逐字节一致的两个 JAR；没有声称已覆盖所有操作系统/JDK 补丁版本的位级重现。

## 文件与提交记录

- `0f0d4f2` — `docs: record Gate 0 repository audit`：保存已获审核的三份 Gate 0 文档。
- `709b35d` — `build: establish Gate 1 dual-loader bootstrap`：三模块、入口/metadata、固定依赖、Wrapper、校验清单、隔离测试与脚本、README、gitignore/gitattributes、本地环境与阶段验证文档。
- `dff6968` — `build: verify original artifacts across clean checkouts`：仅修正 Loom 本地派生制品的验证范围。
- 最终验证文档另以 `docs: finalize Gate 1 validation evidence` 提交；可通过 `git log -1` 获取该文档提交的 hash。

Gate 1 工程提交含 39 个文件变更，完整清单可用 `git show --stat 709b35d` 查看；本轮最终文档提交只更新本报告。Git 跟踪的唯一 JAR 是标准 Gradle Wrapper；Minecraft、FD、Architectury、Fabric API 等第三方游戏 JAR、测试世界、运行日志、临时 clone 与账户配置均未提交。权威规格与 `main` 保持一致。本轮仅创建本地提交，未推送开发分支。

## Gate 2 建议（等待批准）

建议 Gate 2 为 Registry / 数据内容基线：肉馅策略已由所有者单独确定并授权；其他成品碗/瓶和可撤销投入语义仍需确认。随后按批准清单实现物品注册、双语名称、占位资产、普通合成与无冲突 FD 基础加工数据，加入数据清单和配方加载验收。大型炊具、蒸笼拓扑、作物、鹅等留待相应独立 Gate。此建议不是进入 Gate 2 的授权。

## 外部一手资料

- [Fabric Class Tweaker enum extension 要求](https://docs.fabricmc.net/develop/class-tweakers/enum-extension)
- [Architectury Loom 1.17 发布说明](https://github.com/architectury/architectury-loom/releases/tag/1.17)
- [Loom 固定 POM](https://maven.architectury.dev/dev/architectury/architectury-loom/1.17.493/architectury-loom-1.17.493.pom)
- [FD Fabric 固定发布记录](https://api.modrinth.com/v2/version/wbVXT4Ua)
- [FD NeoForge 固定发布记录](https://api.modrinth.com/v2/version/XTVZDOol)
