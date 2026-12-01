# V1 Red-Team Follow-up — 2026-10-28

仅审计与容量建议；不实施容量、不修复、不改变正式Recipe/Gameplay、不进入Gate14.1。新测试入口 `RedTeamAudit` 仅在 `-Pgate1Audit -PredteamAudit` 下编译/运行，专用目录为两端 `run/redteam-audit/redteam-isolated`。未生成正式发布JAR。当前工作区已有此前未提交修改，本轮没有把这些修改归为本轮实现。

## 1. 容量设计（数值待Owner批准）

| Wok Recipe | Stage1 | Stage2 | 总实际Item |
|---|---:|---:|---:|
| beef_chow_fun | 1 | 6 | 7 |
| fermented_bean_curd_water_spinach | 2 | 1 | 3 |
| ginger_scallion_beef | 1 | 5 | 6 |
| pineapple_sweet_and_sour_pork | 3 | 6 | **9** |
| shrimp_paste_water_spinach | 2 | 1 | 3 |
| shrimp_scrambled_eggs | 1 | 3 | 4 |
| soy_sauce_fried_noodles | 3 | 3 | 6 |
| soy_sauce_shrimp | 1 | 6 | 7 |

八条生产JSON各元素表示一件；没有单项count>1，matcher也要求每个实际堆栈count==1。两个阶段数量相加，不把Stage2当另一份容量。

| Crock Recipe | 普通Item | 独立水charge |
|---|---:|---:|
| soy_sauce | 1酱醅 | 1 |
| fermented_bean_curd | 1豆腐+1盐=**2** | 0 |

两机器每次 `held.split(1)`，保留组件与次序，不合并同类堆栈；分别存为NBT `Ingredients` / `Inputs` ListTag。Wok另存StageOneIngredientCount。潜行空手LIFO撤回；Wok Stage2仅退后缀，Stage1锁定部分不能撤回；Crock OPEN可退末项。错误探索保持原料、静默、不启动，Crock的水独立保存。

| 机器 | 仅满足正式Recipe的硬下限 | 推荐V1总容量 | 相对最大配方探索余量 |
|---|---:|---:|---:|
| Wok | 9 | **16** | +7件 |
| Crock | 2 | **8** | +6件 |

硬下限没有额外探索余量，不能完整满足本轮体验目标；若至少留一件错误输入，则分别至少10/3。推荐16/8限制每个BE列表增长，又允许混放、撤回试错；这些是设计建议，不是测得的性能阈值。Crock8还覆盖当前serializer允许的最大8项配方，但不是根据实时Recipe候选动态改变容量。

建议统一规则：普通材料总件数到固定上限时，在split前拒绝，不扣手中物、不提示配方答案；油/水仍走独立原规则；撤回不受容量拒绝影响；Wok Stage2按整个列表计算16。未来更长配方需要独立兼容检查，不能声称任意第三方配方永远适用。

旧存档已超过上限时，建议保留全部原件、禁止继续新增、允许原规则撤回/拆除，绝不截断或删料；活动批次不追溯截断。该迁移政策也交Owner决定。本轮未实现。

## 2. Multiplayer / Stale Menu — NEEDS MANUAL TEST

正式机器Menu只有Oil Press、Oven、Steamer；Cookbook是只读Screen，无机器物品槽。源码保护已复查：前两者依赖BE身份有效性；蒸笼额外固定拓扑、旧BE身份及点击前校验。但本轮没有两个真实客户端和真实网络包交错证据，不能标CLEARED。

最小手测矩阵：每台A开GUI，B拆除并同位置重放，A继续旧菜单；两人同时Shift、hotbar swap、double click、拖拽、快速重复点击；领取与拆除交换顺序。每步记玩家/鼠标携带/旧新机器/掉落实体中的总数与组件，尤其油瓶、双产物、蒸笼余留瓶。预期旧菜单关闭/拒绝、新BE不受旧会话写入、没有重复领取。此组没有发现已证实Bug，也没有完成动态排除。

## 3. 人工异常NBT — ACCEPTABLE EDGE CASE

双Loader实际服务器调用生产load/tick/interact/break/save API，结果一致。不是手写状态机模拟；但只是NBT往返与隔离世界测试，没有另一次新JVM逐字段恢复矩阵。

| 注入状态 | 实际结果 |
|---|---|
| ClayPot READY、Servings0、有Result | 3次空手领取后仍READY、Servings=-3；save保存-3，reload clamp回0。tick不退出READY；break份数循环不返主菜，无crash。可重复领取属于损坏数据下复制。 |
| Crock SEALED、RemainingTicks1、保留原料但缺Result | tick完成READY、inputs清空、结果为空；空手交互恢复OPEN，不凭默认值生成正式产物；break/save无crash。原料会丢失。 |
| Oil Processing=true、Duration1、只有Oil无escrow | tick生成1油，processing=false；人工状态下凭快照生成无输入产物。 |
| Oil Processing=true、有escrow但无Oil/Meal | tick清escrow、无产物；输入消失。 |
| Oil Processing=false、仍带escrow/结果 | tick不加工；escrow仍在保存数据，break按processing=false不返escrow。 |

**未找到正常玩家生产路径能产生上述字段组合。** 合法完成/领取对份数与阶段同步；合法榨油启动同步设置escrow和结果。因此不升级V1 Release风险。缺字段容错若要修复需单独授权，不能通过默认补齐正式结果“修复”。本轮确认的是损坏状态行为，不是正常存档自然复制。

## 4. Drop Hazard — CONFIRMED，MEDIUM

新问题 RT-01：Wok fallback在有安全位置时仍选择危险落点。

- 条件：锅位(16,300,16)，北邻同高度为空气、北邻下方(16,299,15)为熔岩；其他三侧同高度空气、下方石地，区块已加载。锅内准备一件胡萝卜，然后调用真实拆除释放方法。
- Expected：存在安全候选时不优先把物品投到熔岩上方。
- Actual：双端生成在(16.5,300.65,15.5)，初速度(0,.05,0)；执行生产ItemEntity.tick，160次内removed=true，末位置约(16.5,299.15487,15.5)。1件返还物变0件。不是已经没有安全选择的布局。
- Root cause：`WokBlockEntity.drop`按水平顺序只检查 `isEmptyBlock(next)`，未检查脚下危险或比较后续安全位置。
- 最小修复建议：只在已加载邻位中优先筛选无危险落脚处，保留无法找到安全点时的明确fallback；不改变菜品/资源数。本轮未修复。

动态范围：直接调用真实释放与ItemEntity tick，未以自然服务器时钟等待160 tick。石地对照存活，营火对照存活；悬空fire对照因没有可靠支撑而掉至更低处，**不作为fire安全证据**。相同drop方法也被满背包领取与余留物调用，但本轮没有逐一动态覆盖这些入口，不能把公共方法证据写成全矩阵PASS。

普通领取无需fallback时、四周实心、支撑稳定的fire、四周堵死仅余危险位、满背包及容器返还逐入口仍为 **NEEDS MANUAL TEST**。完全无安全落点导致的自然环境损失原则上可接受；RT-01特指已有安全候选却选熔岩。

## 5. Fishing Loader差异 — CONFIRMED

使用真实数据包覆盖 `minecraft:gameplay/fishing/fish`，pack_format48；实际调用服务器reloadResources，不是只调用注入方法。

| Case | Fabric | NeoForge |
|---|---|---|
| A 原版表 | reload成功，shrimp/bass均true | reload成功，shrimp/bass均true |
| B 覆盖为单stick池，删除cod/salmon | 启动/reload成功，最终stick保留，无虾/鲈鱼 | 启动阶段FishingCandidates.primaryPool抛异常，无法加载数据包启动 |
| C 前置bone池；后置salmon/cod/stick池 | reload成功，识别原鱼池但虾/鲈鱼false | reload成功，识别后置鱼池，虾/鲈鱼true |

RT-02，**HIGH**：合法覆盖鱼表在NeoForge引发异常，导致服务器无法正常启动；Fabric可加载同表。根因NeoForge对事件表无匹配时抛异常；Fabric对非builtin表跳过。已完成启动失败实测；另以C启动成功后在运行中写入B再调用reloadResources：Fabric成功并保留stick池，NeoForge future异常，重载失败，审计入口记录REDTEAM FAILED。该轮Gradle非零退出是预期缺陷捕获，不是编译失败。建议最小调整为找不到目标池时保留表并诊断，而非抛出中止异常；是否统一覆盖表注入策略由Owner决定，不重构任意兼容框架。

RT-03，**MEDIUM**：可识别的覆盖表C在两端候选不同，是真实跨Loader玩法差异。单独决定两端都尊重覆盖表，或都在可识别池追加；不能擅自选择。源码append保留原entries；本轮C候选探针没有逐项断言原池全部内容，因此不把它扩大为任意第三方loot全量保真证明。

## 6. 证据、分类和Owner决定

日志：`.tools/redteam-run.log`（初始双端NBT）、`redteam-A.log`（双端reload与掉落）、`redteam-B.log`（B启动差异）、`redteam-C.log`（C双端reload）、`redteam-B-reload.log`（运行中覆盖B）。原始世界/日志忽略，不进入正式资源。

结果分类：容量现状CONFIRMED、数值待批准；多人NEEDS MANUAL TEST；人工损坏NBT ACCEPTABLE EDGE CASE；有安全候选的Wok熔岩选点CONFIRMED；Fishing差异CONFIRMED。Case A仅就本次fish候选reload检查CLEARED，不代表所有loot兼容通过。

新增正常/合法数据包路径Confirmed Bugs：RT-01 MEDIUM、RT-02 HIGH、RT-03 MEDIUM。上轮ARA-01不重复计算。**新Confirmed Release Blocker为0**：两个钓鱼问题需要第三方覆盖数据包，Wok损失需要特定危险布局且非全局存档破坏；不能因HIGH自动称Blocker。Owner若把此类合法覆盖数据包兼容列为V1硬发布门槛，应重新裁定RT-02。

Owner需决定：(1) Wok16/Crock8是否批准；(2) 旧超限内容只读新增、保留撤回的迁移方案；(3) 是否另行授权RT-01/02/03最小修复以及统一钓鱼覆盖表政策。没有自动实施，也没有宣称Release Ready；RB-02仍OPEN。

