# Gate 5 — Manual Oil Press / Cooking Oil / Soybean Meal

2026-10-26；`0.1.0-gate5`；开发分支 `dev/v1-implementation`。手动榨油器、油与豆粕 Survival 链已完成。Gate 6 未开始。

## 实际操作和数值

机身右键打开 GUI，只有四个机器槽（油源、空瓶、瓶装油输出、副产物输出）与一个进度箭头，另附玩家背包。放好材料后，右键世界中的上方横向把手启动一次完整批次；不需连点、不自动接下一批。把手启动时快速下压至最低位置，随后按现有批次进度平滑回升，完成时恢复初始位置；可以重新打开 GUI 查看加工，另一位玩家也可在观看者保持 GUI 时启动把手。GUI 中没有额外启动按钮。

| 油源 | 每批原料 | 空玻璃瓶 | 瓶装油 | 豆粕 | 时间 |
|---|---:|---:|---:|---:|---|
| 黄豆 | 4 | 1 | 1 | 2 | 100 有效服务器 tick |
| 南瓜种子 | 8 | 1 | 1 | 0 | 100 有效服务器 tick |
| 西瓜种子 | 8 | 1 | 1 | 0 | 100 有效服务器 tick |

100 tick 在 20 TPS 下约 5 秒。没有 Fuel / Water / Energy / Fluid Tank / mB 字段，也没有其他油源或第三方种子 tag 扫描。机器合成 `ISI / PBP / PPP`：2 铁锭、1 木棍、5 木板、1 木桶，产 1 台。

豆粕可进入原版堆肥器，概率 **65%**。`cantonesedelight:goose_food` 包含豆粕，只准备饲料数据，不生成鹅或增加额外食谱。烹调用油沿用已有普通瓶装 Item 和空玻璃瓶 crafting remainder，没有新瓶种、油 Fluid 或 Wok Charge。

## 服务端批次与容器守恒

- 启动前检查合法油源、足量原料、一空瓶、唯一匹配 Recipe，以及两个实际需要的输出容量。油槽满、黄豆副产物空间不足都不扣输入；种子无副产物，因此已有满豆粕槽不妨碍种子压榨。
- 启动时把本批原始 ItemStack 与一玻璃瓶转入 BE 私有锁定存储；额外投入留在两个输入槽，但加工期间也不能拿取/替换。原始物品组件保留，提前拆机能返原物品。
- Slot 的放入/拿取限制及 BE 输入方法共同检查 Processing；Shift 快速转移额外拦截 Vanilla 在已占槽上的 merge 路径，避免只靠 `mayPlace` 仍能合并进锁定输入。
- 满进度再次检查两个输出槽，一次结算油与副产物，再清锁定批次。若外部改动导致中途堵塞，保留原料/空瓶和满进度等待空间，不单独发其中一项，不重复扣料。
- 没有客户端结算包：实体把手交互走原版服务端方块交互，菜单仅使用原生 Slot / ContainerData 同步；服务器负责全部消费、计数与产出。
- 菜单会检查距离与原 BE 是否仍存在。关闭菜单不影响服务器加工。加工前后、两个观看者和重复包均不能启动第二批。

## 生命周期

NBT 保存四槽库存、锁定油源、锁定原瓶、结果快照、Progress、Duration 和 Processing。每个正常服务端 BE tick 前进 1，无任何离线/世界时间差值计算、生产代码强制加载或新增基础网络框架。

| 场景 | 结果 |
|---|---|
| Chunk 不再正常 ticking / unload | 暂停，保留整个批次 |
| Chunk 磁盘重载 | 原进度与原瓶恢复，重新 ticking 后继续 |
| Server 正常停止并新 JVM 重启 | 精确恢复第 37/100 tick 与锁定批次；再 62 tick 无输出，第 63 tick 完成 |
| 未启动就重启 | 原槽材料保留，不自动开始 |
| 完成后重启 | 1 油 + 2 豆粕保留，锁定批次为空，不退已消费原料 |
| 加工中拆机 | 原料、原玻璃瓶和未使用投入全部掉落；进度丢失；无半成品 |
| 完成后拆机 | 只掉已有库存/输出，不额外退回已消费输入 |

真实 unload 验证为隔离远处夹具临时延长 **1000 tick**，使新生成 chunk 有足够时间进入 ticking、卸载、等待并重载；其正常正式 Recipe 仍为 100 tick，另有 99/100 边界测试。审计短暂添加并撤销测试 ticket；正式模组没有 ticket 代码。卸载后等 40 个服务器 tick 进度不变，跳过 10 个世界日也不补算，重载后只按实际 tick 继续。

## 双 Loader 差异

1. **堆肥**：Fabric 使用原版 `COMPOSTABLES`；锁定 NeoForge 的实际堆肥器从 `neoforge:compostables` Data Map 读取。NeoForge 专属 `data/neoforge/data_maps/item/compostables.json` 只追加本模组豆粕、`replace:false`、`chance:0.65`。两端实际原版 Composter 加入/消耗与满槽行为均通过。
2. **Screen 注册**：Fabric 在客户端初始化通过 Architectury 注册；NeoForge 在原生 `RegisterMenuScreensEvent` 注册。不能在 NeoForge 的 Client Setup 阶段再延迟挂事件监听。修正后实际连接、打开 Screen 与全部操作通过。
3. **同步**：保留统一菜单与服务端 Container 实现；进度数据取值不超过 32767，兼容 Fabric 原生短整数数据包与 NeoForge 扩展。没有为了共用代码改玩法或引入依赖。

目前锁定 Architectury 的 `MenuRegistry.of` 可用但标记弃用，未来升级时需复核；本 Gate 无需改版本。菜单同步参考 [NeoForge 1.21.1 官方文档](https://docs.neoforged.net/docs/1.21.1/gui/menus/)，实际行为以本地锁定 JAR 编译和网络运行证据为准。

## 验收结果

| 验证 | Fabric | NeoForge |
|---|---|---|
| 独立 Dedicated Server、注册/配方加载 | 通过 | 通过 |
| 三油源投入、99/100 tick 边界、准确耗一空瓶 | 通过 | 通过 |
| 无瓶、少原料、满油槽、黄豆副产物不足不启动 | 通过 | 通过 |
| 满副产物槽的无副产物种子流程 | 通过 | 通过 |
| 重复启动、两个玩家启动、手动点击/Shift/交换/丢弃/直接容器移除锁定 | 通过 | 通过 |
| 半程 12/24 箭头数据、锁定状态和双输出同步 | 通过 | 通过 |
| 外部中途堵塞不部分结算；解除后只结算一次 | 通过 | 通过 |
| 加工时 Recipe 移除/重载不改锁定结果 | 通过 | 通过 |
| 含自定义名称空瓶的 NBT 保存；中途/完成拆机 | 通过 | 通过 |
| 真实区块卸载/磁盘重载、新 JVM 重启 | 通过 | 通过 |
| 豆粕实际 Vanilla Composter 交互、满堆肥器不吞物 | 通过 | 通过 |
| JSON 与网络 Codec，含无副产物 Recipe | 通过 | 通过 |
| 真实客户端连专服、机身开 Screen、GUI Shift 装料 | 通过 | 通过 |
| 关闭 GUI 点实体把手、再开 GUI 观察进度/锁定与回弹 | 通过 | 通过 |
| GUI 实际取 1 油 + 2 豆粕、无剩余空瓶或黄豆 | 通过，exit 0 | 通过，exit 0 |
| 正式双 JAR / Java 21 / 无 audit 或第三方类泄漏 | 通过 | 通过 |

GUI 测试是两端现有客户端实际连接同 Loader 的本机 Dedicated Server，走正常打开菜单、槽点击与方块交互数据包，不是只实例化 Screen。保留 loaded / progress / finished 三张真实截图，已目视检查布局与进度显示。审计使用开发身份与 localhost-only/offline 测试服务，不读取用户账号文件；没有改现有 Gate 3/4 服务器的认证设置。

共享注册触及数量断言，因此旧审计的清单数量同步为当前 **42 Item / 14 Block / 2 BE / 2 Recipe Type 与 Serializer / 1 Menu / 22 own Recipe**。本轮只补充现有腐乳 4 份的定向状态/存档检查及酱油 8 份配方核对，未执行 Gate 2/3/4 完整回归。

## 重复验证与证据

```powershell
./tools/Prepare-Gate5AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate5Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate5Audit -Pgate5Reload :fabric:runServer :neoforge:runServer build
```

两端均需 `GATE5 SERVER AUDIT SUCCESS`、`GATE5 DISK RESTART AUDIT SUCCESS` 与退出码 0。GUI 测试分别启动：

```powershell
# 服务端运行后，在另一终端运行相应客户端；两端依次执行。
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate5Audit -Pgate5UiServer :fabric:runServer
./tools/Start-LocalClient.ps1 -Environment '1.21.1-Fabric 0.20.1' -ModJar 'fabric/build/libs/cantonesedelight-fabric-0.1.0-gate5.jar' -Gate5Audit -AuditServerPort 25585
# NeoForge 对应 :neoforge:runServer，环境 1.21.1-NeoForge_21.1.265，端口 25586。
```

GUI 两端均需 `GATE5 CLIENT NETWORK GUI SUCCESS ... outputOil=1 outputMeal=2` 与 `GATE5 NETWORK UI SERVER SUCCESS`。真实截图、最终客户端日志/审计 JAR、专服/重启/GUI 日志归档在忽略目录 `.tools/gate5-evidence/`。两套运行环境已移出注入的审计 JAR。没有提交存档、第三方 JAR 或完整运行目录。

正式构建重新执行不带 audit 参数的 `clean build verifyPinnedModArtifacts` 和 `tools/Verify-ReleaseJars.ps1`，均通过；5 个锁定第三方制品哈希一致。依赖完全沿用 Gate 1，无新增库。

| 正式包 | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate5.jar`（含把手动画修正） | `f22f0e16ab898ce9bd081ad6c43f155d38fa66ea9ac73c9ba7b75691f68cb7f1` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate5.jar`（含把手动画修正） | `c674409501e5db542e990710a4fe1ebf4a1b91dfe1b3c907c6572df532458aea` |

## 修改范围与后续

### Gate 5 把手视觉修正（2026-10-26）

旧实现是 `processing` 切换两套静态模型。现改为静态机身 + 原生 `ManualOilPressRenderer` 绘制横把手与伸缩压杆；物品栏图标保留完整的静态抬起模型。Fabric 客户端初始化、NeoForge 原生 RegisterRenderers 事件分别注册 Renderer，不增加库。

服务端仅在启动、推进和完成时，通过原生 BlockEntity update packet 同步现有 `Processing / Progress / Duration` 三个值给正在追踪该区块的客户端，首次区块加载也发送当前快照，不发送库存或锁定批次内容。客户端只暂存前后两帧 tick 的高度，并用 partial tick 插值：高度由 `progress / duration` 得出，横把手在原模型最低 Y=10 到初始 Y=14 间移动，压杆随之伸缩。启动快速下压；完成精确回到最高点；无离线预测或独立 Gameplay 计时。存档字段、服务端推进/结算、Recipe、100 tick 时长、交互判定与碰撞保持原规则。

本次仅跑两端实际客户端连接专服的一批黄豆 GUI/动画定向验证，没有重新运行 Gate 2–4 或 Gate 5 全套。Fabric、NeoForge 都通过：Renderer 注册、关 GUI 时服务端进度同步、100 tick 时长、启动低位、中途和临近完成的递增高度、partial tick 连续插值、完成高度恰为 1，以及重新打开 GUI 后的输入锁定、输出 1 油 + 2 豆粕与准确耗 1 瓶。两端均记录 72 个动画样本，`GATE5 HANDLE ANIMATION SUCCESS`、`GATE5 CLIENT NETWORK GUI SUCCESS`、`GATE5 NETWORK UI SERVER SUCCESS` 和 exit 0。

隔离客户端在 `.tools/gate5-animation-fabric/` 与 `.tools/gate5-animation-neoforge/`，没有替换用户手动客户端的运行文件。early / middle / late 三阶段世界截图已目视检查；客户端日志在这些目录内，专服与启动日志在 `.tools/gate5-animation-*-server.log` / `*-client.log`。随后重建不带 audit 参数的正式双包并检查无 audit 泄漏。上述原始 Gate 5 全套结果保留作为历史验收记录。

新增油机 Block/BE/Menu/Screen、Type/Serializer、三条压榨与一条机器合成 Recipe、两种把手模型/loot/标签/三语言、NeoForge 堆肥数据映射；增加专用服务器/真实 GUI 审计、准备脚本与客户端可选审计开关；版本、注册清单、规格/规划/风险/Survival/README 同步。没有实现鹅、晾晒、Wok、其他炊具、商人、食谱书或 22 道菜。

无待所有者决定的 Gameplay/API 冲突。建议 Gate 6 聚焦 **Cantonese Sausage Drying**：用已有腊肠胚验证自然晾晒、雨淋/遮挡和有效加载时间，补齐腊肠 Survival 链；仍需所有者批准。当前只 Commit/Push 开发分支，不合并 main，不开始 Gate 6。
