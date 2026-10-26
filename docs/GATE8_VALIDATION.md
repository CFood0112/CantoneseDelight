# Gate 8 — Roasting Oven 验收

> Gate 8.1 post-adjustment 已替代本篇的初始食品定义：四个挂炉输出 ID/配方/1200 tick 与机器行为不变，但输出现在是不可食用整件中间品，切板后各产 3 份最终食品。当前数值、增益、Tag、53 Item /35 Recipe 和正式包见 [Gate 8.1 验收](GATE81_VALIDATION.md)。本篇其他机器验收与 hash 为 Gate 8 历史记录。

2026-10-26 · `0.1.0-gate8` · `dev/v1-implementation`。仅实现本轮授权挂炉；Gate 7/7.1 Goose、普通鹅肉、原四种生坯配料和其他既有系统保持冻结。没有进入下一 Gate。

## 实际内容与数据

单方块 `roasting_oven`，一个 BlockEntity、一个 `roasting_oven_menu`、一个 Screen；没有世界投料/收取、实际食物 BER、独立挂钩、门玩法或自动化。

| Ingredient（均 1） | Result（均 1） | `cooking_time` |
|---|---|---|
| `raw_roast_goose` | `roast_goose` | 1200 tick / 60 秒 |
| `raw_roast_chicken` | `roast_chicken` | 1200 tick / 60 秒 |
| `raw_crispy_roast_pork` | `crispy_roast_pork` | 1200 tick / 60 秒 |
| `raw_char_siu` | `char_siu` | 1200 tick / 60 秒 |

统一 `roasting` Type / Serializer，JSON 只有 `type`、`ingredient`、`result`、`cooking_time`；Codec 拒绝结果数量不为 1 或非正时间。BE 不按烧味种类写分支。匹配不唯一时暂停，避免任意选择冲突 Recipe。

新增挂炉合成 `BBB / IFI / BBB`：6 个原版砖块、2 个铁栏杆、1 个熔炉 → 1 挂炉。四种生坯的既有普通合成没有改动。

下表仅保留 **Gate 8 历史值，Gate 8.1 已全部取消**；不是当前整件或份装食品属性：

| 原整件成品 | 原饥饿恢复（已取消） | 原饱和度（已取消） |
|---|---:|---:|
| 烧鹅 | 12 | 19.2 |
| 烧鸡 | 10 | 16 |
| 脆皮烧肉 | 10 | 16 |
| 叉烧 | 8 | 12.8 |

当前四整件无 FoodProperties、不可直接食用，并已从 `c:foods/cooked_meat` 移除；该 Tag 改为包含四份装成品，普通生/熟鹅肉的属性和原 Tag 保持不变。详见 Gate 8.1 冻结数值，不沿用上表。

## GUI、槽位和共享燃料

服务端七槽：索引 `0–2` 生坯、`3–5` 对应成品、`6` 燃料。六个加工槽的 Slot max 都为 1，成品只能取出；燃料槽正常堆叠，仅接受当前 Loader 认可的燃料。任一生坯槽接受任一合法 Roasting Recipe，不限定物种。

三个进度独立。晚加入从零开始；单通道输出堵塞只暂停该通道。未完成生坯可通过菜单正常移除，立即清该通道进度，物品不携带加工状态。输出取走后通道可继续使用。

原版 `clicked(QUICK_MOVE)` 会重复调用快移：本菜单在一次 clicked 内限制生坯仅移动一次，到第一个空生坯槽。三槽满则不移动；燃料正常堆叠到燃料槽；成品 Shift 回背包；其他物品只在玩家背包区域移动。PICKUP 和热键 SWAP 同样受单件上限和输出禁放约束。

Fabric 使用 `FuelRegistry.INSTANCE`；NeoForge 使用 `ItemStack.getBurnTime(RecipeType.SMELTING)`。没有燃料白名单。煤 1600 tick、木棍 100、岩浆桶 20000。燃料容器分别用 Fabric stack-aware recipe remainder / NeoForge crafting remainder，岩浆桶消耗后空桶保留燃料槽，玩家可取回。

每个有效 server block tick，无论 1、2、3 个通道工作，均只减一份 burn tick。没有可加工通道时暂停余热；需要加工且余热为零才消耗一个燃料。熄火保留进度。`LIT` 仅表示实际加工，有余热但空闲/全堵/完成均熄灭。GUI 显示三条箭头和一份余热比例。

防御边界：未来若加入可堆叠且带容器余留物的第三方燃料，燃料槽无法同时容纳两类库存时拒绝点火，不吞容器；当前 Vanilla 容器燃料不受影响。未承诺所有第三方燃料组合兼容。

## 保存、拆除与边界

NBT 字段：`Items`（7 槽、含原 ItemStack 组件）、`Progress`（3 int）、`Duration`（3 int）、`BurnTime`、`TotalBurnTime`。没有世界时间/离线时间戳。仅正常服务端 BlockEntity tick 推进，不 force-load chunk。

GUI 的八个整数拆成 16 个高/低半字同步；有符号 short 传输后按无符号半字重建，已验证 `99999 / 200000` 燃料计数不会截断。无新增自定义网络包。

拆除经 `onRemove` 一次性掉落七槽库存，清空计时和热量。半熟生坯仍是原物品；新炉进度/余热为零。已转成余热的燃料不退还。所有面的 WorldlyContainer 可用槽位均为空，无 NeoForge 自动化 capability；实际漏斗不能输入或抽取。

## 专项验收

| 验证 | Fabric | NeoForge |
|---|---|---|
| 四 Recipe 唯一匹配、Codec 往返、1199 无输出 / 1200 完成 | 通过 | 通过 |
| 1/2/3 槽，同种/混合，晚加入独立进度 | 通过 | 通过 |
| 同速共享燃料、空闲/堵塞余热暂停、恢复、耗尽续烧 | 通过 | 通过 |
| 单通道堵塞不影响其他通道；移除并重新插入从零 | 通过 | 通过 |
| 原生 clicked Shift 每次一件、槽满停止、燃料/输出快移 | 通过 | 通过 |
| PICKUP / 热键 SWAP 限量和禁放；满背包输出不丢失 | 通过 | 通过 |
| 非燃料拒绝、岩浆桶保留空桶、全库存拆除一次守恒 | 通过 | 通过 |
| 实际漏斗不输入/输出、工作 LIT 与暂停/完成熄灭 | 通过 | 通过 |
| 实际区块卸载/40 server tick 等待/磁盘重载/继续 | 通过 | 通过 |
| 新 JVM 重启：七槽、三进度、燃料库存/余热恢复并完成 | 通过 | 通过 |
| 实际客户端模型、图标、语言、专用 GUI 与网络进度 | 通过 | 通过 |
| 真实客户端持生坯/持燃料/空手只打开 GUI，不世界投料 | 通过 | 通过 |
| 必要双端正式 build、锁定依赖、正式包泄漏检查 | 通过 | 通过 |

核心边界使用真实 Minecraft/Loader/菜单代码在隔离专服执行；长计时边界加速调用同一服务端 ticker。真实客户端联网测试正常等待 1200 tick，分时投入三件生坯，观察三条不同箭头，最终 Shift 取回三件成品。真实 unload 和新 JVM 重启分别验证，不用单纯 NBT round-trip 替代。

测试夹具修正：最初空手拆炉不会按 Vanilla 正确工具规则掉炉本体，改用铁镐；后来 NeoForge 模拟玩家开菜单因缺少实际 Channel 失败，该项移至真实客户端网络验证。没有为测试修改正式玩法。

没有重复 Gate 2–7.1 全量回归。既有 Goose DataFixer 诊断、Vanilla sound/shader 提示、当前 NeoForge/Gradle deprecated 警告不属于本轮新增挂炉错误。

## 复现与证据

已接受 EULA 的项目测试环境可用：

```powershell
./tools/Prepare-Gate8AuditServers.ps1
./tools/gradle21.ps1 -Pgate1Audit -Pgate8Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -Pgate1Audit -Pgate8Audit -Pgate8Reload :fabric:runServer :neoforge:runServer
```

两端隔离目录 `run/gate8-audit`，端口 25593/25594。先运行常规审计写重启夹具，再用新 Gradle/Java 子进程运行 reload。GUI 专服加 `-Pgate8ClientServer`；审计客户端用 `Start-LocalClient.ps1 -Gate8Audit -AuditServerPort …`。这些测试只适用一次性测试世界，不要给正式世界注入 audit 包。

本地证据在 `.tools/gate8-evidence/`（不进 Git）：Fabric/NeoForge 专项日志、两份新 JVM 重启日志、两端真实联网日志和空 GUI/三个不同进度/完成截图。正式包由 `clean build verifyPinnedModArtifacts` 无审计参数生成，再运行 `Verify-ReleaseJars.ps1`，审计 JAR 从测试客户端 mods 移出。五份锁定依赖 SHA 不变；没有新第三方依赖。

| 正式包 | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate8.jar` | `10d4bbcb011e009cbee3148747789de7a81ca53fc219bf2d4f92c647b6dd6fbb` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate8.jar` | `95180246bd4af841ffb038aa5b4d00adbd857ef5b7ead4cb08ea68f99184f84d` |

正式包没有 audit/test 类、测试元数据、临时配方、嵌入第三方类/JAR；Java bytecode 65。所有新增 JSON/模型与翻译由两端资源加载验证。两次无审计 clean build 的正式包 SHA 完全一致。

## 项目所有者手动测试入口

在项目根目录用 PowerShell 7 启动一个 Loader（启动另一个前先退出游戏）：

```powershell
./tools/Start-ManualClient.ps1 -Loader Fabric
# 或
./tools/Start-ManualClient.ps1 -Loader NeoForge
```

脚本使用现有本地版本环境和共享 libraries/assets，不下载第二套游戏。两端 `-CheckOnly` 已通过（Fabric 79 / NeoForge 107 个 classpath 文件）。建议新建开启指令的测试世界，避免缺少后续 Grocer 调味料阻碍本 Gate 验收：

```text
/give @s cantonesedelight:roasting_oven
/give @s cantonesedelight:raw_roast_goose 8
/give @s cantonesedelight:raw_roast_chicken 8
/give @s cantonesedelight:raw_crispy_roast_pork 8
/give @s cantonesedelight:raw_char_siu 8
/give @s minecraft:coal 8
```

放下挂炉、右键开 GUI；先 Shift 放一件，等数秒再放另两件，即可观察独立箭头。三件同烧仍只消耗一份热量。每条满 60 秒有效 ticking 后成品留在对应右侧槽，可 Shift 取回。移走未熟生坯再放回会从零开始；无可加工通道时保留余热且世界方块熄灭。桶类燃料测试可用岩浆桶，点燃后燃料槽留空桶。

## 注册清点、文件与范围

当前 **49 Item（46 独立 + 3 功能 BlockItem）/16 Block/4 BE/1 Entity/3 Recipe Type & Serializer/2 Menu/31 Recipe**。相对 Gate 7.1 新增 4 成品 Item + 1 挂炉 BlockItem、1 Block、1 BE、1 Type/Serializer、1 Menu、5 Recipe。完整 V1 manifest 的 22 菜肴、71 总 Item 不变；未来 Menu 总数按本轮授权增至 3。

实际文件分组：

- 核心：`block/RoastingOvenBlock.java`、`block/entity/RoastingOvenBlockEntity.java`、`menu/RoastingOvenMenu.java`、`client/RoastingOvenScreen.java`、`recipe/RoastingRecipe.java`、`recipe/RoastingFuel.java`。
- 注册/平台：`registry/ModBlocks.java`、`ModBlockEntities.java`、`ModItems.java`、`ModRecipes.java`、`ModMenus.java`，`client/ClientSetup.java`，Fabric/NeoForge 入口与 NeoForge Screen 原生注册，`gradle.properties`。
- 数据：`recipe/roasting/` 四 JSON、`recipe/crafting/roasting_oven.json`、挂炉 loot/blockstate/两个 block model/五个 item model、en_us/zh_cn/zh_hk、pickaxe 与 cooked_meat tags。
- 隔离验收：`Gate8Audit.java`、`Gate8ClientAudit.java`、三端审计分发入口、`build.gradle`、`Prepare-Gate8AuditServers.ps1`、`Start-LocalClient.ps1` 的可选 Gate 8 参数。
- 文档：本记录、权威规格、实施计划、技术风险、冲突记录、Survival 清单、README。

新 Gameplay Owner 冲突：**无**。现有 Grocer 调味料来源缺口仍在后续范围，因此挂炉可用不等于四菜的所有 Survival 前置已经闭环。没有改四种生坯、整鹅掉落、普通鹅肉、Goose 行为或其他现有系统；没有开始下一 Gate。
