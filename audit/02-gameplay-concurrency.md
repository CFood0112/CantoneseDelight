# 回合 2 · 核心玩法、并发、复杂方块与实体

2026-12-02，Minecraft 1.21.1，Fabric Loader 0.20.1 / NeoForge 21.1.265。**有两条条件性 P0，均为物品守恒问题。未确认 P1。** 第一条需要使用 Fabric 无方向库存接口的自动化；第二条需要已经不完整的砂煲存档。常规双人同时右键、正常新档、原版六面漏斗的结论见下文。

## 范围与证据

从当前磁盘逐字节核对三模块 `src/` 与临时测试副本，共 627 个文件。生产代码、平台依赖和资源定义作为静态证据。文中以 `J/` 表示 `common/src/main/java/dev/cfood/cantonesedelight/`，`D/` 表示 `common/src/main/resources/data/cantonesedelight/`，`A/` 表示 `common/src/audit/java/dev/cfood/cantonesedelight/audit/`。原版方法的源码行号来自本机 Minecraft 1.21.1 Mojang 命名 JAR 的 `javap -p -c -l` 行号表。所有“场景”均注明证据类型；测试服使用临时世界，未写入玩家存档。

- 读完仓库模型校验脚本后实际执行 `node tools/Verify-ModelInteractions.cjs`，通过 8 个活动零件及端点几何断言。另解析 48 个下半作物状态、48 个上半状态及 6 个野生上半映射，确认上半代理模型为空，只有下半绘制整株。见 `tools/Verify-ModelInteractions.cjs:5–22`。
- 在独立临时项目运行仓库自带探针。首次离线运行在解析 Architectury 插件时中止；联网运行沿用回合 1 的 `--dependency-verification lenient` 诊断条件。Fabric `:fabric:runServer -Pgate1Audit -PmodelBehaviorAudit` 实际通过，覆盖上下格、选框、成熟采收去重与压柄位置，见 `A/ModelBehaviorAudit.java:48–106`。原始日志目录为 `%TEMP%\cd-gameplay-1796167651383\`，见 `fabric-model-network.log:533`、`:553`。测试角色由探针构造，没有两名独立客户端同时登录。下述事务、交易和性能判断没有使用伪造包、光影客户端或 TPS 压测。
- 实际读取 Fabric、NeoForge 各自 `run/gate10-audit/gate10-acceptance/region/` 下 `r.0.0.mca` 与 `r.31.31.mca` 的测试区块 NBT。每端 7 个砂煲，均为 4 个 IDLE、1 个 COOKING、2 个 READY，两份 READY 的剩余份数分别是 3 和 1。位置锚点见 `A/Gate10Audit.java:30`。这些是仓库已有的测试存档。

**独立服实测结果。** Fabric 作物与活动部件首轮记录 284 条探针断言通过；重启同一临时世界后，3 条读盘断言通过（`fabric-reload.log:282,302`，`A/ModelBehaviorAudit.java:43–46`）。NeoForge 挂炉记录 129 条断言通过，包括上下半放置、打开同一库存、上下半分别由生存/创造角色拆除、机身与库存掉落、受阻旧结构停机与解除障碍后恢复（`neo-oven-retry.log:424,444`，`A/TwoBlockOvenAudit.java:55–96`）。该拆除探针使用钻石镐；它不覆盖下文的空手或爆炸差异。NeoForge 首次启动时临时副本被识别为 `NO-SOURCE`，缺少类与资源输出；重新从当前磁盘复制源码后成功。这次环境失败不计入模组问题。

**榨油器实测。** Fabric 独立服的 `:fabric:runServer -Pgate1Audit -PoilPressBatchAudit` 另通过 29 条批次断言。输出阻塞时两种产物一起等待，解除阻塞后只结算一次；批次中途做 NBT 往返再拆机，实际掉落合计 28 颗大豆、8 个玻璃瓶，没有油或豆粕。见 `A/OilPressBatchAudit.java:35–42`、`fabric-press.log:296–305`。该探针走机器的正常批次入口，不覆盖 Fabric 管道事务。

## P0 · 物品守恒

### 01　Fabric 无方向库存事务可以取出仍留在蒸笼里的锁定原料

**场景（独立服或单人，固定版本代码链）。** 正常开蒸后，有兼容组件通过 Fabric Transfer API 的无方向库存接口进行一次普通原料提取。调用方获得正的提取数量，而蒸笼仍持有原料，蒸制也可继续。仅靠两人打开 GUI，或从六面接普通漏斗，均未发现这条路径。未确认本仓自带玩家操作会调用该无方向接口，未接入第三方管道实测。

**证据。** `J/block/entity/SteamerBlockEntity.java:56–70` 在整个烹饪期间保留输入；`:88–94` 对锁定槽返回副本并拒绝写回；`:101–103` 禁止六面访问。固定版本见 `gradle/verification-metadata.xml:1381–1388`。在 fabric-transfer-api-v1 **5.4.4+7b3d111d19** 源码归档内：

| 包内文件与行号 | 调用行为 |
|---|---|
| `net/fabricmc/fabric/api/transfer/v1/item/ItemStorage.java:52–64,126–142`；`net/fabricmc/fabric/impl/transfer/item/InventoryStorageImpl.java:106–111` | BE 自动进入通用库存包装，null 方向取得整份库存。 |
| `net/fabricmc/fabric/impl/transfer/item/InventorySlotWrapper.java:57–69,97–100`；`net/fabricmc/fabric/api/transfer/v1/item/base/SingleStackStorage.java:129–143` | 包装器缩小读到的栈，调用槽 setter，然后返回提取数量；没有核对底层库存是否减少。 |
| `net/fabricmc/fabric/api/transfer/v1/storage/StorageUtil.java:86–100,104–111` | 常规移送按源报告量与接收量决定提交。通用包装器的快照也经同一 setter，不能修正这里的拒写。 |

**最小修复。** 保留 GUI 专用库存，为此 BE 显式提供始终不可转移的存储视图，覆盖六面及 null 方向并阻止默认 fallback。验收应同时检查接收侧增量、源侧减量和批次最终产出。

### 02　砂煲读取异常 READY 快照后可以重复领餐

**场景（旧档加载，代码确认；未发现实际受影响样本）。** 前置条件为 READY、成品有效，但剩余份数字段缺失或为零。正常空手取餐时，服务端先发成品，再将 0 减为 −1；结束条件仅判断减后等于 0，下一次交互仍可领餐。单人即可触发，不需要并发。当前合法配方和现行保存路径没有显示这种状态如何由正常游玩产生。

**证据。** `J/block/entity/ClayPotBlockEntity.java:45–49,100–104` 保留加载的 READY，将份数夹到 0–64；取餐前没有正数检查。`J/recipe/ClayPotRecipe.java:19–21` 将正常批次限制为 1–64 份。上述双端 14 个实际样本中没有 READY/0。**按异常状态下可重复发物的后果列 P0，不据此认定现有旧档已经损坏。**

**最小修复。** 加载与取餐两个入口都校验 READY ⇒ 成品有效且剩余份数大于零；不满足时停止发放并归一化阶段。合法批次先扣份数、更新终态，再交付该份成品。回归覆盖 0、1、多份以及锅巴阶段。

## P1

未确认正常双人操作造成的槽位竞态、跨端严重不一致、持续内存泄漏或已发生的服务端卡顿。下列热点的证据是调用频率、分配和搜索上界；未测得 MSPT 或网络带宽退化。

## P2 · 自动化、边界及性能

| 项 | 场景与实证 | 最小修复 |
|---|---|---|
| 03　Fabric 事务模拟或回滚可吞物、清进度 | 独立服，使用标准 Fabric 搬运接口。榨油器是普通 Container，`J/block/entity/ManualOilPressBlockEntity.java:102–114` 返回底层栈，却可拒绝回填较大的成品栈；工作时同时拒写 0/1 槽。包装器模拟提取后回滚，可留下减少的成品或余料。挂炉通过 null 方向访问时，`J/block/entity/RoastingOvenBlockEntity.java:78–90` 按对象身份重置进度并拒绝大于 1 的输入；包装器仍按通用容量报告接收成功。蒸笼空闲输入同有批量拒写边界，见 `J/block/entity/SteamerBlockEntity.java:91–99`。库证据另见上述 `InventorySlotWrapper.java:111–129`、`SingleStackStorage.java:104–121,150–159`、`StorageUtil.java:91,166–169`。属于固定版本源码确认，未接真实管道。 | 对不支持自动化的机器关闭公开包装；对支持的槽显式实现容量、提取许可和事务快照，模拟/回滚前后同时比对数量和烹饪进度。 |
| 04　普通漏斗在榨油时可能跳过可取成品 | 单人或独立服。榨油器留有锁定的可见余料，后续槽有成品。原版 `HopperBlockEntity.java:244–256` 对前面的非空槽尝试提取，`J/block/entity/ManualOilPressBlockEntity.java:102–107` 返回空栈，漏斗可把空返回视为成功并提前结束当次搜槽。原版失败回滚会恢复原对象数量，未据此认定刷物。 | 按槽声明提取许可，在试取之前跳过锁定输入；回归“有余料且有上批成品”。 |
| 05　破坏上半丢失原始掉落上下文 | 单人生存或独立服爆炸。挂炉上半本身不掉机身，却调用 `destroyBlock(lower,true)`，见 `J/block/RoastingOvenBlock.java:87–103`。该调用走普通无工具掉落，绕开下半由玩家采掘时的工具判定（`J/registry/ModBlocks.java:16` 复制 smoker 属性；`D/loot_table/blocks/roasting_oven.json:14–20`）。爆炸先移除上半时也丢失传给下半的爆炸半径；高作物及野生植株同理，见 `J/block/PlantHalves.java:38–43`、`D/loot_table/blocks/soybean_crop.json:8`。方向影响掉率，未找到双份机身。原版链为 `ServerPlayerGameMode.java:284–287`、`Level.java:308–310`。 | 让唯一掉落拥有者使用原玩家、工具或爆炸上下文结算一次，再静默清除伴块。 |
| 06　无状态变化的厨具仍反复匹配或标脏 | 单人或独立服。热源上空砂煲每 tick 尝试 6 条砂煲配方，停火后持续 PAUSED 也每 tick 标脏，见 `J/block/entity/ClayPotBlockEntity.java:67–83`。有水有热的空蒸笼每层尝试 4 条，最多 3 层，见 `J/block/entity/SteamerBlockEntity.java:54–56,72–83`。炒锅有油且首段不匹配时反复查 8 条，空热锅也先构造 Setup；见 `J/block/entity/WokBlockEntity.java:104–113`、`J/block/entity/WokRuntime.java:24–30`。挂炉反复检查最多 3 条炉道，还为 LIT 判断再次查同类 4 条；无燃料时也可匹配，见 `J/block/entity/RoastingOvenBlockEntity.java:35–40,55–73`。 | 空输入直接返回，只在输入、配方重载或必要状态变化时清匹配缓存；复用当 tick 的炉道结果，进入暂停时标脏一次。 |
| 07　榨油器逐 tick 通知所有跟踪客户端 | 多人或独立服，批次加工时 `J/block/entity/ManualOilPressBlockEntity.java:73–92` 每 tick 发起方块更新并提供进度包，即使无人打开菜单。内置配方为 100 tick，如 `D/recipe/oil_pressing/soybean.json:7`。若完成时输出受阻，封顶的相同进度仍重复通知。此为请求次数，实际发包可合并。 | 按起止时刻与耗时同步，客户端插值，必要时纠偏；进度封顶且未结算时不重复发送。 |
| 08　密集鹅群的幼鹅查询与水岸寻路 | 单人或独立服。每只成鹅每 20 tick 查询周边幼鹅并构建结果列表，圈养密度越高候选越多；水岸目标一次评估最多尝试 24 个位置，每个合格候选均可调用寻路。见 `J/entity/GooseEntity.java:76,148–161`、原版 `PathNavigation.java:207`。出生位置另有上限 605 格的找水检查，仅发生于出生判定，见 `J/world/GooseSpawning.java:19–27`。 | 幼鹅存在性查询命中即停；限制每次目标评估的完整寻路次数，把剩余候选延后。 |
| 09　成熟空心菜仍可反复找水 | 单人或独立服的大面积干地种植。下半即使成熟也启用随机 tick；在干土且未找到水时一次遍历 9×2×9＝162 个位置，见 `J/block/DelightCropBlock.java:39,54–69`。频率是随机 tick，未观察到每株每服务器 tick 全扫。 | 成熟株完成双格修复后跳过生长与找水，保留邻块变化时的结构修复。 |
| 10　空转蒸笼的轮转次序可能在重载后回退 | 旧档/区块重载。没有一层消耗水时也递增 nextLayer，却没有为这次改变单独标脏；它决定下次水量不足时优先哪层。见 `J/block/entity/SteamerBlockEntity.java:75–83,110–115`。影响稀缺水的分配顺序，已完成的食物不会据此再次结算。 | 仅在成功分配时推进轮转游标，与根层水量一同标脏。 |

**六面自动化的范围。** 炒锅、砂煲、发酵坛和挂肠均未实现机器物品容器；蒸笼与挂炉显式为每个方向返回空槽数组。榨油器未按面区分槽位，六面都沿普通容器逻辑：0 号槽接受支持的油料、1 号槽接受玻璃瓶、2/3 号槽拒绝外部放入，工作中拒绝从 0/1 号槽取走物品。原版漏斗卡在锁定余料与第三方事务回滚属于两条不同调用链。见 `J/block/entity/SteamerBlockEntity.java:99–104`、`J/block/entity/RoastingOvenBlockEntity.java:90–95`、`J/block/entity/ManualOilPressBlockEntity.java:102–115`。没有实机枚举第三方管道实现。

## P3 · 冗余工作

**11　杂货商已有全部商品时仍创建临时报价。** 单人或多人打开成熟杂货商、交易重算或补货时，`J/mixin/GrocerTradesMixin.java:12–14` 在 getOffers 返回时执行补缺；`J/world/GrocerTrades.java:52,62–67` 先构造报价和结果栈，再扫描现有商品。达到第三档后单次最多构造 9 个最终弃用的报价。最小修复是先索引已有商品 ID，只对缺项调用工厂，保留已有报价的 uses 和 demand。

## 逐项覆盖与排除依据

| 对象 | 服务端所有权、拆除、自动化、存档与交互 |
|---|---|
| 炒锅 | 主手、同世界、距离、BE 身份与已移除标志均受检查。投入用 split，取成品先清批再交付；中断归还投入，完成后只落结果，单次释放旗保护拆除。油量随单个锅物品保存。无容器、菜单或自定义管道。见 `J/block/WokBlock.java:39–61`、`J/block/entity/WokBlockEntity.java:55–85,119–131,174–202`。 |
| 砂煲 | 无菜单和库存接口。服务端处理放入、取回、逐份取餐和锅巴；阶段/进度改变时标脏。破坏时按 IDLE/烹饪/就绪阶段只退原料或剩余成品。见 `J/block/ClayPotBlock.java:30–33`、`J/block/entity/ClayPotBlockEntity.java:42–62,72–104`。异常 READY 单列 02。 |
| 蒸笼 | 塔高 1–3，根层供水，每层独立持有批次；上层检查不会再次推进同一塔。双人菜单引用同一组真实 BE；点击前核对塔长度、逐层实例及距离，拆层关闭失效菜单。Shift 每次至多送入 1 件，检查原槽/允许拾取，锁槽不允许 GUI 取出。拆塔只落所在层的实物；未结算结果不落。见 `J/menu/SteamerMenu.java:60–87`、`J/block/SteamerBlock.java:39–62`、`J/block/entity/SteamerBlockEntity.java:54–83,88–118`。六面槽为空，无方向例外见 01。 |
| 挂炉 | 顶部空间、世界顶界和实体占位在放置前检查；只有下半创建 BE 并 tick。旧单格炉遇实心顶暂停，安全位置可补上半；朝向/亮度向上同步，两半碰撞各占本格。破坏下半释放唯一库存，创造拆上半优先清下半。菜单 Shift 有单坯闸、进展检查和槽范围。6 面禁用。进度、燃料、槽位保存；推进时标脏；无燃料时重算 duration/reset 的分支没有独立标脏，重新匹配时可重算。见 `J/block/RoastingOvenBlock.java:35–77,87–103`、`J/block/entity/RoastingOvenBlockEntity.java:49–107`、`J/menu/RoastingOvenMenu.java:36–59`。 |
| 手动榨油器 | 服务端预扣最多 5 份，启批前检查配方唯一、瓶数和两个输出槽容量；结算完成同时清托管，二人再次启动受 processing 阻止。途中拆机只退可见槽和锁定的原料/瓶，未产出的油、粕不额外掉落。容器与菜单过滤锁槽，Shift 先查锁再合并，未见自循环。托管、进度、时长完整进 NBT。普通 Container 的适配边界见 03、04。见 `J/block/entity/ManualOilPressBlockEntity.java:46–81,94–138`、`J/menu/ManualOilPressMenu.java:18–43`、`J/block/ManualOilPressBlock.java:42–54`。 |
| 发酵坛 | 无 GUI 或库存接口；封坛时才查发酵配方。投入 split，封坛后一次只读一份服务端状态；开封取消先清批再退原料，装酱油消耗一瓶、扣一份。计时每 tick 标脏，写入 remaining/stage；拆坛时未装瓶的酱油不凭空产生玻璃瓶。见 `J/block/FermentationCrockBlock.java:31–45`、`J/block/entity/FermentationCrockBlockEntity.java:35–78,82–111`。 |
| 腊肠与食谱 | 生肠由工作台合成，悬挂物只在服务端有效晾晒 tick 积累到 48,000；雨、雷、含水则暂停，进度标脏存盘。成熟右键走同一次 destroyBlock/掉落表，未成熟与成熟分支互斥；失去顶面支撑时更新状态。无菜单、物品槽或额外离线结算。见 `D/recipe/crafting/raw_cantonese_sausage.json:2`、`D/loot_table/blocks/hanging_cantonese_sausage.json:3–6`、`J/block/HangingCantoneseSausageBlock.java:30–50`、`J/block/entity/HangingCantoneseSausageBlockEntity.java:18–29`。食谱书在客户端打开，按 recipe ID 构建展示，不负责领取物品（`J/item/CantoneseCookbookItem.java:14–17`、`J/cookbook/FormalCookbookContent.java:39–63`）。盐的返瓶需同一熔炉 tick 内输入减一且盐增一（`J/mixin/SaltFurnaceMixin.java:21–42`）。 |
| 通用菜单与装卸 | 正常容器点击在服务端线程处理并检查当前菜单仍有效，拆除/区块卸载后旧实例无法继续作为该位置有效库存。挂炉和榨油器委托 `Container.stillValidBlockEntity`，蒸笼另验整塔。原版 `ServerGamePacketListenerImpl.java:1693,1705`、`ServerPlayer.java:533–534`、`Container.java:80,90–94`；模组 `J/menu/ManualOilPressMenu.java:29`、`J/menu/RoastingOvenMenu.java:36`、`J/menu/SteamerMenu.java:60–75`。卸载依赖 BE 保存，单纯卸载不触发方块破坏掉落。未发现这条正常菜单路径上的双人重复结算。NeoForge `CapabilityHooks.java:75–99` 给指定原版 BE 安装能力；本项目没有为这两种机器显式注册通用 IItemHandler，不能将 Fabric 事务结论套到 NeoForge 所有管道。 |
| 高作物、活塞、水流 | 下半拥有生长与掉落，上半选框取当前作物、年龄、半格；碰撞沿用小麦/草的无碰撞属性。跨入高株阶段前检查上格及高度；骨粉会退到能容纳的年龄，高株上格不能覆盖已有流体或实心块。上格收获委托下格，先写回新龄再产物；残缺旧档上方被占时保留障碍，腾空后可修复。流体或活塞破坏作物时走半株清理；挂炉两半与榨油器为 EntityBlock，原版活塞判定不会搬走机器库存；水不能直接冲走这两种实心机器。见 `J/block/DelightCropBlock.java:36–52,65–109`、`J/block/WildCropBlock.java:27–47`、`J/block/PlantHalves.java:21–43`、`J/block/PlantGeometry.java:22–23`、`J/registry/ModBlocks.java:16–24`、原版 `PistonBaseBlock.java:300`。上半爆炸上下文另见 05。 |
| BER 与鹅模型 | 榨油器手柄和轴各有一对 push/pop；使用传入光照、overlay 和 cutout 缓冲，无显式全局渲染状态切换。压柄 partialTick 限幅后在上一采样与当前采样之间插值；重连首帧按服务端进度初始化。命中/选框用整 tick 的高度，运动中和渲染可有一采样间隔差，未证实光影或转视角错位。鹅的缩放在原版 LivingEntityRenderer 的 push/pop 范围内，头/腿/翼每帧重置。见 `J/client/ManualOilPressRenderer.java:18–26`、`J/block/ManualOilPressBlock.java:31–40`、`J/block/entity/ManualOilPressBlockEntity.java:28–32,126–133`、`J/client/GooseRenderer.java:12`、`J/client/GooseModel.java:23–30`。 |
| 鹅 | 服务端目标优先级为惊慌 0、互斥攻击/警告 1、繁殖 2、诱惑 3、跟亲 4、水岸 5、结群 6，再到闲逛与观察。繁殖沿用原版双亲冷却，幼体标记 Domestic。追逐限 200 tick，退出清除玩家、目标和起点，结束寻路清引用，未见长期静态实体集合。预警/进攻声音由状态切换触发，普通环境声受原版计时器管控；成年鹅掉 1 只原料鹅及 0–2 羽毛，幼鹅不命中两池。见 `J/entity/GooseEntity.java:53–105,120–161`、`D/loot_table/entities/goose.json:4–5`、原版 `Animal.java:115,211–233`、`Mob.java:305–319`。 |
| 杂货商 | 使用原版 Villager 和货架 POI，按已达三档补齐 9 种销售，既有报价保留使用次数及需求；每项上限 4–16 次。原版拒绝第二人打开正在交易的村民。C2S 选交易在服务端线程检查当前 MerchantMenu 和玩家绑定，再按服务端报价处理索引；取结果核对两格货款、库存并扣款计次。补货每日最多两次，第二次有 2,400 tick 时间条件。未发现模组自定义接收客户端报价、数量或成交结果的网络处理。见 `J/registry/ModVillagers.java:19–32`、`J/world/GrocerTrades.java:27–40,62–67`、`J/mixin/GrocerTradesMixin.java:12–14`；原版 `Villager.java:333–372,412–463`、`ServerGamePacketListenerImpl.java:756–764`、`MerchantMenu.java:77,190–215`、`MerchantContainer.java:107–116`、`MerchantResultSlot.java:58–60`、`MerchantOffer.java:187–204`。 |

**配方扫描口径。** 实际解析了全部 58 个生产配方 JSON。六种自定义类型分别为炒锅 8、砂煲 6、蒸笼 4、挂炉 4、发酵 2、榨油 3。其余交给原版与 Farmer’s Delight。常用路径按类型取列表，没有找到厨具每 tick 扫全 58 条的调用。炒锅阶段使用回溯分配（`J/recipe/WokRecipe.java:16,30–36`），两个阶段累计投料限制为 16（`J/block/entity/WokBlockEntity.java:84`）；当前内置首段最多 3 项。大数据包的重叠 ingredient 匹配成本不能由内置配方的结果外推。
