# Cantonese Delight V1 代码冻结审计

> **历史审计快照说明（更新于 2026-12-12，基线 `09e1db9` / 交接 `8be4b37`）**：下文正文保留代码冻结前的原始总审计记录，不直接篡改历史证据；截至当前交接基线，各批次处置进度已更新如下（最新权威说明见 [ANTIGRAVITY_HANDOFF.md](../docs/ANTIGRAVITY_HANDOFF.md)）：
> - **批次 1（已完成并经负责人确认）**：关闭全部 2 项 P0（`CD-P0-01/02`）及 `CD-P2-03/04/10/11/16`；单格 1–3 层蒸笼落地，V1 锁定**仅整组拆除**（不开放潜行右键拆顶层）。
> - **批次 2（已完成并经负责人确认）**：关闭 `CD-P2-05–09/12–15/17–23` 及 `CD-P3-01–04/06/09/10`，详见 [BATCH_2_VERIFICATION.md](BATCH_2_VERIFICATION.md)；V1 锁定榨油器**仅支持大豆、南瓜籽、西瓜籽三种油料**。
> - **批次 3A（已完成并推送，待负责人 diff 复核）**：关闭 `CD-P3-07/08/11/12/13`；生产 Mixin 数量已由 9 个增至 **10 个**（新增 `PairedBlockBreakMixin`），三语语言键已由 236 键更新为 **235 键**。
> - **当前仍开放**：批次 3B（`RB-02` 36 项物品图标替换、蒸笼定稿、12 组音效听审与 `CD-P2-24` 僵尸杂货商职业纹理）、批次 4（`CD-P2-01/02`、`CD-P3-05` 及冷/热缓存严格构建）和 Gate14.1 真实双人独立服验收。

## 1. 代码冻结就绪度结论

**暂缓冻结。** 2 条条件性 P0 尚未关闭，正式发布的默认严格构建仍受阻，双真实客户端并发验收尚缺。当前发布包的结构与资源检查已通过；其中仍有一处僵尸杂货商职业纹理缺失。审计基线为 Minecraft 1.21.1、Fabric Loader 0.20.1、NeoForge 21.1.265、Java 21。

| 去重口径 | P0 | P1 | P2 | P3 | 总计 |
|---|---:|---:|---:|---:|---:|
| 第 2 节有唯一编号、来源和处置批次的发现 | 2 | 0 | 24 | 13 | **39** |

同一问题跨报告或跨加载器仅计一次。不同机器可独立发生的异常批次结算分别计数。14 次同类区块检查弃用合为一项，56 张无运行时采样的 PNG 合为一项；外部依赖已定位的重映射告警保留一项 P3 跟踪。第四种油料保留为一项 P2 扩展边界，允许以确认产品契约结案。RB-02 的 35 个占位图标、1 个代理图标、12 组音效人工听审计入批次 3 的交付量，不叠加问题数。

| 评估面 | 证据与冻结判断 |
|---|---|
| 独立服务端启动 | 两端独立服均在隔离目录通过 Gate140、Gate131 数据检查。03 第 9 行给出两份日志成功行；02 另有区块重载、挂炉与榨油器探针。使用宽松校验的开发运行能证明这些入口可启动，生产 release JAR 的干净环境双端启动仍需在批次 4 验收。 |
| 多人并发 | 正常右键、槽操作和交易由服务端裁决，未确认 P1 竞态、持续泄漏或严重端差。固定版本代码确认的两条 P0 分别依赖 Fabric 无方向库存访问和砂煲异常 READY。此前用的是探针角色，未完成两名真实玩家、真实事务管道和负载对照。 |
| 单块异常字段 | **方案 A 已锁定。** V1 尚未公开，旧测试存档无向前兼容要求。旧版 2–3 格蒸笼塔的跨区块自动合箱、兼容读取、迁移恢复代码及相应用例全部排除。新格式单块仍须防崩、防刷、防静默吞物；无法判定所有权时暂停结算，保留实际存在的物品或可恢复记录。03 的旧塔迁移设计和 04 的方案 B 均已被本决定覆盖。 |
| 双端一致性及发布 | 75 个物品、20 个方块、7 个 BE、1 种实体、3 个菜单、58 条配方与 22 道菜的联动已对齐；42 个食物组件记录和 9 个 Mixin 语义对齐。尚有自动化视图、扩展燃料和冻结钓鱼池的行为差异。两份 JAR 共有的 474 个资源逐字节相同、无重复打包。音频按 04 的实际文件口径为 23 个 OGG，另有 1 份署名文件，12 个事件与听审组另计。 |

来源为 [01 构建与发布 JAR](01-build-and-jar.md)、[02 玩法与并发](02-gameplay-concurrency.md)、[03 旧字段、网络与双端一致性](03-legacy-net-parity.md)、[04 资源及发布产物](04-parity-assets-jar.md)。本次仅综合既有证据并核对验证入口；下面的修复、命令和勾选项均为待执行事项。

## 2. 去重后的总问题编号清单

行内路径相对于仓库根；来源数字对应以上四份报告。Common 表示在共享实现修复、双端回归；Both 表示涉及两端适配、构建或产物。P2 的 03–10 沿用 02 的尾号，便于核对原任务。单人、多人、独立服等字样给出触发场景；只有第 1 节及原报告明确为实测的项目才已有实测记录。

### P0（2）

| 编号与问题 | 来源／影响端／批次 | 触发场景 | 证据（路径:行号） | 最小修复 |
|---|---|---|---|---|
| **CD-P0-01** 锁定蒸笼的无方向库存不守恒 | 02、03、04／Fabric／1 | 独立服兼容组件经 Fabric 无方向视图搬运，源槽可能未扣而接收方已获物。固定库代码确认，普通六面漏斗未见此路径。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/SteamerBlockEntity.java:56`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/SteamerBlockEntity.java:88`、`gradle/verification-metadata.xml:1381` | 单 BE 不公开 Container，GUI 使用私有库存适配器；确认六面及无方向查询都不能回落到通用包装。 |
| **CD-P0-02** 砂煲异常 READY 可重复领餐 | 02、03／Common／1 | 单人或独立服读入有成品但剩余份数缺失、错型或非正的 READY 后领餐。已查 14 个样本未见 READY/0。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/ClayPotBlockEntity.java:45`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/ClayPotBlockEntity.java:104` | 加载和领取均要求成品有效且份数为正；先扣份、归一化终态、标脏，再交付。矛盾状态停止交付并保全可核实实物。 |

### P1（0）

没有已确认项。双真实客户端和实物管道验证仍列入 Gate14.1。

### P2（24）

| 编号与问题 | 来源／影响端／批次 | 触发场景 | 证据（路径:行号） | 最小修复 |
|---|---|---|---|---|
| **CD-P2-01** 默认严格依赖校验阻断发布 | 01、04／Both／4 | 为独立服或单人发布，用干净缓存严格构建。各轮合并为 47 件缺校验值、另 2 件本机生成 JAR 哈希漂移。 | `gradle/verification-metadata.xml:4`、`gradle/verification-metadata.xml:681`、`gradle/verification-metadata.xml:1461` | 独立核验外部工件；固定本地归档顺序/时间，或在经验证输入与稳定内容处建立校验边界。最后统一刷新元数据。 |
| **CD-P2-02** processResources 读取 Task.project | 01／Both／4 | 双端打包执行资源展开时触发弃用，Gradle 10 升级存在阻断风险。 | `build.gradle:182` | 配置阶段截取版本值，任务执行阶段仅使用该输入。 |
| **CD-P2-03** 库存事务模拟或回滚改变物品或进度 | 02、03、04／Fabric／1 | 独立服管道试放/试取或取消事务；榨油器可能少产物，挂炉可能丢炉道进度，空闲蒸笼也有批量拒写边界。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/ManualOilPressBlockEntity.java:102`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/RoastingOvenBlockEntity.java:78`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/SteamerBlockEntity.java:91` | 蒸笼/挂炉关闭不支持的访问；榨油器实现按槽容量、许可和完整回滚，核对 NeoForge 对应视图。 |
| **CD-P2-04** 漏斗遇锁定余料提前结束搜槽 | 02／Common／1 | 单人或独立服，榨油器工作中输入槽有余料，后续输出槽已有成品。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/ManualOilPressBlockEntity.java:102` | 按槽预判可提取性，跳过锁定输入，允许继续扫描油和粕。 |
| **CD-P2-05** 拆上半丢失工具／爆炸上下文 | 02、03／Common／2 | 单人生存拆或独立服炸挂炉、高作物上半，下半被二次普通破坏，掉率或工具判定随方向变化。 | `common/src/main/java/dev/cfood/cantonesedelight/block/RoastingOvenBlock.java:87`、`common/src/main/java/dev/cfood/cantonesedelight/block/PlantHalves.java:38`、`common/src/main/resources/data/cantonesedelight/loot_table/blocks/roasting_oven.json:14` | 下半作为唯一结算者，传入原玩家、工具、爆炸半径，伴块静默清理。 |
| **CD-P2-06** 空厨具重复匹配或反复标脏 | 02／Common／2 | 单人或独立服大量空锅受热、持续暂停或投入不匹配，同一状态重复查配方。未测得 TPS 退化。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/ClayPotBlockEntity.java:67`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/SteamerBlockEntity.java:54`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokBlockEntity.java:104`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/RoastingOvenBlockEntity.java:55` | 空输入早退；复用当 tick 的匹配，配方重载时失效，仅真实状态和需持久化数据改变时标脏。 |
| **CD-P2-07** 榨油器持续请求客户端更新 | 02／Common／2 | 多人跟踪运行或输出受阻的榨油器，封顶进度仍可重复通知。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/ManualOilPressBlockEntity.java:73`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/ManualOilPressBlockEntity.java:89` | 同步起止、受阻和必要纠偏，客户端插值；封顶同值停止发送。 |
| **CD-P2-08** 密集鹅群查询和寻路成本 | 02／Common／2 | 单人或独立服圈养高密度鹅群，按周期查询幼鹅、多次评估水岸路径。 | `common/src/main/java/dev/cfood/cantonesedelight/entity/GooseEntity.java:76`、`common/src/main/java/dev/cfood/cantonesedelight/entity/GooseEntity.java:148` | 存在性查询提前停止，对单次目标评估设寻路预算。 |
| **CD-P2-09** 成熟空心菜仍扫描附近水源 | 02／Common／2 | 单人或独立服成熟空心菜处于干土，随机 tick 一次可查 162 格。 | `common/src/main/java/dev/cfood/cantonesedelight/block/DelightCropBlock.java:39`、`common/src/main/java/dev/cfood/cantonesedelight/block/DelightCropBlock.java:63` | 保留必要双格修复，成熟株跳过生长及找水。 |
| **CD-P2-10** 蒸笼空转游标改变未标脏 | 02、03、04／Common／1 | 单人区块卸载重载，余水只够一层时，下一份水的优先层可能回退。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/SteamerBlockEntity.java:75`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/SteamerBlockEntity.java:110` | 有效分水时推进游标，与根水量及层进度一起标脏；空转不改，增减层时归一化。 |
| **CD-P2-11** 蒸笼多格堆叠悬空 | 03、04／Common／1 | 单人实机堆叠 2–3 层，开盖层高 3.84 像素、上下格底面间隔 16，净空约 12.16 像素。 | `common/src/main/java/dev/cfood/cantonesedelight/block/SteamerBlock.java:31`、`common/src/main/java/dev/cfood/cantonesedelight/block/ModelInteractionShapes.java:18`、`common/src/main/resources/assets/cantonesedelight/blockstates/steamer.json:3` | 采用 LAYERS=1..3、单 BE、私有菜单适配器，绑定模型、选框、碰撞、掉落与探针。批 1 交付可验收几何，批 3 定稿。 |
| **CD-P2-12** 炒锅缺批次参数会失去可领取成品 | 03／Common／2 | 单块 NBT 异常后重载，DONE 有效成品仍在、原料已清，正常领取和拆除走不到正确结果。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokBlockEntity.java:63`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokBlockEntity.java:179`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokParameters.java:17` | 区分实存成品与未结算投入；可证明的成品仅领一次，其余保全实物和可核实的预扣油。 |
| **CD-P2-13** 砂煲进行中快照不完整仍可结算 | 03／Common／2 | 单人加载缺时间或结果的 COOKING/PAUSED，受热后可能清空原料。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/ClayPotBlockEntity.java:72`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/ClayPotBlockEntity.java:102` | 进度、时长、结果、余料和份数按阶段整组校验，无法证明时暂停并保留投入。终态刷物另列 P0。 |
| **CD-P2-14** 发酵坛残缺 SEALED 消耗投入 | 03／Common／2 | 单块重载，缺 RemainingTicks 导致提前成熟，兼缺 Result 时可损失原料和水。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/FermentationCrockBlockEntity.java:87`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/FermentationCrockBlockEntity.java:106` | 校验封存状态；不完整时停止计时、解封保留可识别原料和水。 |
| **CD-P2-15** 榨油托管与批次标记缺乏联合校验 | 03／Common／2 | 独立服重载，托管仍在而产出或 Processing 丢失，结算/拆机可能吞掉托管。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/ManualOilPressBlockEntity.java:73`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/ManualOilPressBlockEntity.java:94`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/ManualOilPressBlockEntity.java:136` | 按实际预扣原料、瓶和可信结果恢复或一次性返还；允许合法无粕配方。 |
| **CD-P2-16** 蒸笼单层锁、余物、实际投入可能矛盾 | 03／Common／1 | 单人加载锁定层，缺余物可能少返容器，缺原料仍有结果快照可能不当结算。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/SteamerBlockEntity.java:63`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/SteamerBlockEntity.java:114` | 只对新单 BE 的各层做一致性校验；保存实槽、已完成输出，矛盾批次暂停，禁止凭空补发。 |
| **CD-P2-17** 挂炉可继承另一份同耗时配方的进度 | 03／Common／2 | 单块加载后，炉道当前输入与进度记录不同源而目标时长相同。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/RoastingOvenBlockEntity.java:55`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/RoastingOvenBlockEntity.java:103` | 存炉道配方/输入身份；短数组、越界进度归一化，无法证明同批则保留槽物并重置该道时间。 |
| **CD-P2-18** 腊肠缺 DryingTicks 会倒退 | 03／Common／2 | 单块重载，AGE 1/2 仍在，缺干燥计数，下一次有效 tick 可退回首阶段。 | `common/src/main/java/dev/cfood/cantonesedelight/block/entity/HangingCantoneseSausageBlockEntity.java:18`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/HangingCantoneseSausageBlockEntity.java:29` | 缺字段按阶段下界恢复，精确计数限幅，不重复发放成熟掉落。 |
| **CD-P2-19** 挂炉或高作物残缺上半可长期残留 | 03／Common／2 | 独立服加载当前格式的异常结构，上半失去下半且没有邻块通知。 | `common/src/main/java/dev/cfood/cantonesedelight/block/RoastingOvenBlock.java:50`、`common/src/main/java/dev/cfood/cantonesedelight/block/PlantHalves.java:27`、`common/src/main/java/dev/cfood/cantonesedelight/block/WildCropBlock.java:35` | 安排一次局部结构核验，孤立上半无额外掉落；下半补齐时尊重占位和高度界限。 |
| **CD-P2-20** 三个机器菜单缺同维度显式校验 | 03／Common／2 | 多人跨维传送到相近坐标，若原窗口仍存，仅距离和旧 BE 身份不足以判失效；未观察到实际跨维取物。 | `common/src/main/java/dev/cfood/cantonesedelight/menu/SteamerMenu.java:60`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/ManualOilPressBlockEntity.java:115`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/RoastingOvenBlockEntity.java:91` | 服务端 stillValid 先比较玩家 Level 和 BE Level，再验距离、实例、拓扑并关闭失效会话。 |
| **CD-P2-21** 挂炉的扩展燃料可能双端异值 | 03、04／Both／2 | 独立服使用随栈组件改变燃时的扩展，Fabric 按 Item，NeoForge 按栈查。 | `fabric/src/main/java/dev/cfood/cantonesedelight/fabric/CantoneseDelightFabric.java:9`、`neoforge/src/main/java/dev/cfood/cantonesedelight/neoforge/CantoneseDelightNeoForge.java:9` | 约定共同燃料语义，按同 ID 不同组件验证两端燃时、余物。 |
| **CD-P2-22** 钓鱼重载遇已冻结池抛异常 | 03、04／NeoForge／2 | 独立服数据重载，第三方先冻结命中的鱼池。默认环境未触发。 | `neoforge/src/main/java/dev/cfood/cantonesedelight/neoforge/FishingLootEvents.java:18` | 可写阶段添加，或保留冻结池并每次重载记录一次；正常路径不重复加权。 |
| **CD-P2-23** 榨油配方接受的原料范围大于机器入口 | 04／Common／2 | 独立服数据包增加第四种油料，配方可解析但机器拒收。 | `common/src/main/java/dev/cfood/cantonesedelight/recipe/OilPressingRecipe.java:13`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/ManualOilPressBlockEntity.java:45` | 待拍板；开放则按有效配方或专用标签过滤并维持一瓶一份油，否则明确三种原料是 V1 契约。 |
| **CD-P2-24** 僵尸杂货商缺动态职业纹理 | 04／Common／3 | 单人或联机中成年杂货商感染后，客户端请求 zombie_villager/profession/grocer.png，两包均缺。 | `common/src/main/java/dev/cfood/cantonesedelight/registry/ModVillagers.java:20`、`audit/04-parity-assets-jar.md:52` | 补对应 UV 职业纹理，两端验证感染和治愈前后外观、日志。 |

### P3（13）

| 编号与问题 | 来源／影响端／批次 | 触发场景 | 证据（路径:行号） | 最小修复 |
|---|---|---|---|---|
| **CD-P3-01** 区块存在性检查 API 弃用 | 01／Common／2 | 双端构建有 14 次 hasChunkAt 弃用，逐调用点见 01 表。 | `common/src/main/java/dev/cfood/cantonesedelight/block/DelightCropBlock.java:58`、`common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokHeat.java:17`、`audit/01-build-and-jar.md:48` | 替换为当前可用的无加载检查；区块边缘不触发同步加载。 |
| **CD-P3-02** 两处菜单工厂待移除 | 01／Common／2 | 双端编译挂炉、榨油菜单工厂出现待移除警告。 | `common/src/main/java/dev/cfood/cantonesedelight/registry/ModMenus.java:12`、`common/src/main/java/dev/cfood/cantonesedelight/registry/ModMenus.java:13` | 更换等价菜单构造方式，保留 ID、feature flags 和屏幕配对。 |
| **CD-P3-03** 客户端订阅注解两符号待移除 | 01、03／NeoForge／2 | NeoForge 编译客户端事件入口时告警。 | `neoforge/src/main/java/dev/cfood/cantonesedelight/neoforge/CantoneseDelightNeoForgeClient.java:9` | 移除显式旧 bus 参数，保留 Dist.CLIENT，验证独立服隔离及客户端注册。 |
| **CD-P3-04** 物品注册泛型 varargs 的 unchecked 提示 | 01／Common／2 | 双端编译，单独开启 unchecked 诊断可定位。 | `common/src/main/java/dev/cfood/cantonesedelight/registry/ModItems.java:133` | 用等价且不创建泛型数组的注册重载，保留延迟解析。 |
| **CD-P3-05** 外部依赖 selector 重映射告警 | 01、03、04／NeoForge／4 | 为独立服重新生成 NeoForge 依赖映射，日志同一 selector 出现两次；已定位 Architectury 13.0.11 的 MixinMinecraft.java:38。 | `gradle/verification-metadata.xml:460`、`audit/03-legacy-net-parity.md:138` | 收尾核对依赖组合，记录上游告警或采用已验证修复版本；本模组九个 Mixin 无相应改动。 |
| **CD-P3-06** 杂货商为已有商品构造临时报价 | 02／Common／2 | 单人/联机反复开成熟杂货商或重算报价。 | `common/src/main/java/dev/cfood/cantonesedelight/world/GrocerTrades.java:62`、`common/src/main/java/dev/cfood/cantonesedelight/mixin/GrocerTradesMixin.java:12` | 先索引已有商品，仅补缺，保留已售次数、需求、价格及补货状态。 |
| **CD-P3-07** 海鲈鱼贡献到旧复数 Tag | 03、04／Common／3 | 单人、独立服按统一标签选生鱼，当前依靠兼容桥解析。 | `common/src/main/resources/data/c/tags/item/foods/raw_fishes.json:4` | 直接贡献到 c:foods/raw_fish，避免新旧标签互引。 |
| **CD-P3-08** 菜谱书关闭按钮缺可朗读名称 | 03、04／Common／3 | 单人客户端开启朗读，关闭按钮只给出 ×。 | `common/src/main/java/dev/cfood/cantonesedelight/client/CookbookScreen.java:39` | 保留图形，提供三语可读关闭标签。 |
| **CD-P3-09** 数据包缺配方时开书重复打印异常 | 03、04／Common／2 | 单人或联机客户端反复打开受影响的书。 | `common/src/main/java/dev/cfood/cantonesedelight/cookbook/FormalCookbookContent.java:39`、`common/src/main/java/dev/cfood/cantonesedelight/client/CookbookScreen.java:26` | 按加载周期及条目去重日志，重载后允许再次记录。 |
| **CD-P3-10** 弃用的无参食谱目录留在生产 API | 03、04／Common／2 | 单人生产书用有上下文重载，旧审计夹具调用空目录方法。 | `common/src/main/java/dev/cfood/cantonesedelight/cookbook/CookbookContent.java:34`、`common/src/main/java/dev/cfood/cantonesedelight/cookbook/CookbookContent.java:42` | 同步更新旧夹具，将空目录迁入审计源集。 |
| **CD-P3-11** 打包了仅供工具读取的压柄端点模型 | 04／Both／3 | 检查两端发布包，游戏渲染用 body/handle/shaft，脚本用 pressed 作端点参照。 | `common/src/main/resources/assets/cantonesedelight/models/block/manual_oil_press_pressed.json:1`、`tools/Verify-ModelInteractions.cjs:4` | 把样本迁至工具输入，更新同步与校验脚本后从发布集移除。 |
| **CD-P3-12** 发布集含 56 张无运行时采样的 PNG | 04／Both／3 | 两端默认资源包中 51 张无材质引用，另 5 张仅列在材质字典；明细见 04 卫生表。 | `common/src/main/resources/assets/cantonesedelight/models/block/soybean_stage0.json:4`、`common/src/main/resources/assets/cantonesedelight/models/block/ginger_stage7.json:9`、`tools/Sync-ModelInteractions.cjs:29` | 51 张从发布集清理；先清理余下 5 张的字典声明，再排除文件并重验烘焙。 |
| **CD-P3-13** 三份语言文件各有两个冗余 item 键 | 04／Common／3 | 单人查看榨油器、发酵坛；普通 BlockItem 显示 block 键。 | `common/src/main/java/dev/cfood/cantonesedelight/registry/ModItems.java:53`、`common/src/main/resources/assets/cantonesedelight/lang/en_us.json:159`、`common/src/main/resources/assets/cantonesedelight/lang/zh_cn.json:168`、`common/src/main/resources/assets/cantonesedelight/lang/zh_hk.json:168` | 同步移除三语中两个 item 别名，保留实际 block 键和杂货商跨加载器所需的两种职业键。 |

03 另记录历史报价、鹅 Domestic 缺失、原版配方书更名与旧菜单数据的兼容边界。方案 A 不要求还原不可证明的旧身份、报价或解锁，也不据此增加缺陷数。当前生效的农民旧报价筛选与第三方完全同签名时有归属歧义，作为批次 2 交易回归观察项（`common/src/main/java/dev/cfood/cantonesedelight/world/AcquisitionTrades.java:34`）。当前包无自定义 C2S 交易、无 AT/AW/独立 refmap 是已核对的设计现状。

## 3. 四批次执行计划与待我拍板项

四批串行。批次 1 必须先于美术定稿；批次 2 完成玩法及平台代码收口；批次 3 使用最终模型/资源重验；批次 4 统一处理构建与校验元数据。每一批保留同一修订的 Fabric、NeoForge 各自的成功日志；失败项修复后重跑对应入口。

**命令使用约定。** 以下为修复获准后的 PowerShell 命令，从该批代码的**隔离工作副本**根目录运行，具备 JDK 21 和项目依赖；探针使用独立测试世界及已接受的测试服 EULA。每个模式单独起一个 JVM；带 Reload 的命令仅复用刚由同平台同模式创建的世界。不要在玩家世界运行夹具。批次 1–3 的 lenient 与 01/03 的诊断口径一致；它只供中间验证，不能签署发布。批次 4 完全移除该参数。既有入口见 `build.gradle:78–98`、`build.gradle:147–175`、`common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate1Audit.java:50`。

```powershell
# 在批次 1–3 的 PowerShell 会话中定义一次
function Build-CDDiagnostic {
    & .\gradlew.bat :fabric:build :neoforge:build --dependency-verification lenient --warning-mode all
    if ($LASTEXITCODE -ne 0) { throw "双端诊断构建失败" }
}
function Invoke-CDProbe([string]$Mode, [string[]]$Extra = @()) {
    foreach ($side in 'fabric','neoforge') {
        & .\gradlew.bat (':' + $side + ':runServer') -Pgate1Audit ('-P' + $Mode) @Extra --dependency-verification lenient --console=plain
        if ($LASTEXITCODE -ne 0) { throw "$side $Mode 运行失败" }
    }
}
```

除了退出码，每个探针还需在该次日志看到相应模式的成功标记及预期断言，检查 FAIL/FAILED 和服务端异常。某些夹具失败时也会自行停服。下列现有命令不会自动获得新增覆盖；批次里写明的新场景须接入对应探针或按第 4 节实际游玩。

### 批次 1 · 结构与 P0 清零，美术定稿之前

- **蒸笼。** 改 `SteamerBlock`、`SteamerBlockEntity`、`SteamerMenu` 和选框生成逻辑。一个坐标、一个 BE、1–3 个独立层记录、一个共享水槽及私有菜单适配器；同步位置、层数、各层锁和进度。菜单校验实例和拓扑修订，层数改变关闭旧窗口；验证现有 Screen 的动态行布局。连同 blockstate、1–3 层模型、选框/碰撞、粒子高度、按层数掉机身与内容物一次结算一起改。只在有效分水时推进并持久化游标。排除多格模型负 Y 偏移。用 Gate9、Gate9ClientFixture、Gate9ClientAudit、ModelBehaviorAudit 与 OutlineShapeAudit 更新建塔方式、命中高度及守恒断言。文件起点见 03 第 49–59 行。
- **砂煲。** 封住 READY 非正份数的读档与领取入口。已有可信实物保全，先扣后发，覆盖 0、1、多份、最后一份以及锅巴阶段。
- **榨油器与挂炉。** 在原版漏斗路径和平台事务路径分别验证；保持挂炉禁用自动化的既有设计。榨油器明确槽 0/1 投入、2/3 产出、锁料与实际容量；模拟/撤销还原同一份物品和进度。普通漏斗遇工作中余料要继续搜可取成品。涉及两机 BE、必要的平台存储/能力注册与回归夹具。
- **通过条件。** CD-P0-01/02、CD-P2-03/04/10/11/16 有双端通过证据。把锁槽/无方向守恒、事务模拟与回滚、漏斗跳槽、新单格几何与游标重载、砂煲异常份数分别加入对应模式；仅通过老断言不足以关单。

```powershell
Build-CDDiagnostic
Invoke-CDProbe gate9Audit
Invoke-CDProbe gate9Audit @('-Pgate9Reload')
Invoke-CDProbe gate10Audit
Invoke-CDProbe gate10Audit @('-Pgate10Reload')
Invoke-CDProbe oilPressBatchAudit
Invoke-CDProbe twoBlockOvenAudit
Invoke-CDProbe modelBehaviorAudit
Invoke-CDProbe outlineAudit
node tools/Verify-ModelInteractions.cjs
```

### 批次 2 · 边界、性能与双端收口，代码冻结之前

- 修复上半格掉落原始上下文、三菜单世界身份、无效配方匹配/标脏、榨油器同步、鹅寻路及成熟空心菜找水。对挂炉/作物的残缺结构安排有界核验。为挂炉扩展燃料、NeoForge 冻结目标池建立双端对照。根据产品决定收口榨油器第四种油料。
- 对炒锅、砂煲、发酵坛、榨油器、挂炉、腊肠逐机补异常单块 NBT 用例；也回归批 1 的单 BE 蒸笼。覆盖缺键、数值非正／越界、错类型、阶段和实物冲突。可确认的进行中批次按实际进度继续；矛盾批次停止、保留可识别物品及托管、提供一次性恢复，不能仅为通过校验清空物品。做一次加载、再保存重载、最后拆机，比较投入/结果/容器余物。
- 处理 common 与 NeoForge 待移除 API、其余同类编译提示、杂货商冗余报价及食谱书旧入口/重复日志。按相同夹具记录修复前后空机器匹配或更新次数、跟踪客户端更新及鹅寻路开销。此前未取得足以定为 P1 的性能测量值。

```powershell
Build-CDDiagnostic
Invoke-CDProbe twoBlockOvenAudit
Invoke-CDProbe twoBlockOvenAudit @('-PtwoBlockOvenReload')
Invoke-CDProbe modelBehaviorAudit
Invoke-CDProbe modelBehaviorAudit @('-PmodelBehaviorReload')
Invoke-CDProbe gate10Audit
Invoke-CDProbe gate112Audit
Invoke-CDProbe gate4Audit
Invoke-CDProbe oilPressBatchAudit
Invoke-CDProbe gate6Audit
Invoke-CDProbe gate7Audit
Invoke-CDProbe gate121Audit
Invoke-CDProbe gate140Audit
```

挂炉掉落/燃料可扩展 TwoBlockOvenAudit，缺字段案例并入各机器模式。三菜单跨维、冻结池保护和实服性能须有对应新断言或真实运行日志，不能从通用注册探针推断通过。

### 批次 3 · 美术定稿与资源卫生，关闭 RB-02

- 定稿单格蒸笼三种层数；替换 35 个占位图标及 1 个原版代理图标，完成人工听审 12 组音效。补齐 `assets/cantonesedelight/textures/entity/zombie_villager/profession/grocer.png`。处理标准单数生鱼标签、关闭按钮的三语朗读文本。
- 51 张无材质引用的 PNG 直接清理发布输入；另 5 张先清材质字典，再排除。工具专用的压柄终点样本移到工具输入位置并更新验证脚本，保留几何断言。三语各移除相同的两个冗余 item 键。复核剩余资源的引用、三语键集/占位符和归档目录；按最新模型输入更新探针清单。
- Verify-SoundJars 与 Verify-ImportedModelJars 会写各自的验证产物，故以下验证在隔离副本执行。声音文件与声明匹配只能证明资源完整，听感需人工签认。

```powershell
Invoke-CDProbe gate140Audit
Invoke-CDProbe soundParticleAudit
Invoke-CDProbe modelBehaviorAudit
node tools/Verify-ModelInteractions.cjs
# 单独生成无 gate1Audit 的生产包，避免把探针输出混入资源抽检
& .\gradlew.bat clean :fabric:build :neoforge:build --dependency-verification lenient --rerun-tasks
if ($LASTEXITCODE -ne 0) { throw "资源验收包生成失败" }
& .\tools\Verify-ImportedModelJars.ps1
& .\tools\Verify-SoundJars.ps1
& .\tools\Verify-ReleaseJars.ps1
```

### 批次 4 · 构建流水线解阻，发布签署

- 所有代码修复完成后处理 `build.gradle:182`，统一核验并刷新 `gradle/verification-metadata.xml`。47 件缺值按 01 附表核验来源；两件 Loom 本地产物逐项比较归档内容并处理可重复性。01 已验证历史漂移发生于条目时间或顺序；不批量信任未经核验的新哈希。
- 下列命令从**无 .gradle、无 build、无运行夹具的干净项目副本**执行；用户目录也新建。第一次验证冷缓存，随后复用该目录验热缓存。使用可解析所锁定依赖的仓库环境，不开 gate1Audit 或 lenient。两次均通过后在生产服装载该组 release JAR 并完成第 4 节。留存两个 JAR 的 SHA-256 和严格构建日志。

```powershell
$env:GRADLE_USER_HOME = Join-Path ([IO.Path]::GetTempPath()) ('cd-freeze-gradle-' + [guid]::NewGuid())
foreach ($pass in 'cold','warm') {
    & .\gradlew.bat clean :fabric:build :neoforge:build --no-build-cache --rerun-tasks --warning-mode all --console=plain
    if ($LASTEXITCODE -ne 0) { throw "严格构建失败 $pass" }
    & .\tools\Verify-ReleaseJars.ps1
}
& .\tools\Verify-ImportedModelJars.ps1
& .\tools\Verify-SoundJars.ps1
```

### 仍需负责人拍板的设计小项

| 项目 | 建议及替代选项 |
|---|---|
| 批 1 · 蒸笼是否可潜行右键只拆顶层？ | 建议 V1 仅支持整组拆除，按层数返机身。若开放只拆顶层，建议仅空闲顶层可拆，已有实物只交付一次，并立即关闭旧菜单；已锁定的层拒绝拆取。 |
| 批 2 · 榨油器是否支持数据包新增第四种油料？ | 建议 V1 保持大豆、南瓜籽、西瓜籽三种，记录扩展边界。若开放，入口随有效配方或专用 Tag 判定，两端保持瓶数、油量与副产物守恒。 |

以上两项不影响确认方案 A、单格蒸笼结构及四批顺序。已经锁定的范围无需再作设计选择。

## 4. 定制版 Gate14.1 真实游玩验收清单

**环境和记录。** Fabric、NeoForge 各用其原生加载器、对应 Farmer’s Delight/Architectury 等必需依赖、同一候选版本的正式 JAR 和新建测试世界。每端使用两名真实玩家 A、B 同时登录。每项分别登记“加载器／构建哈希／世界与坐标／动作前后 A、B 背包、机器槽、掉落实体与进度／结论／日志或截图”。下面均待实测。区块重载与重启只使用当前格式的新世界和人为构造的**单块**异常夹具。

| 勾选 | 实际游玩动作 | 通过条件 |
|---|---|---|
| □ 两端启动、加入、重启 | 各独立服从空世界启动，两人加入并打开食谱书及三个机器菜单；保存、正常停服，重启同一新世界并重连。 | 无客户端类加载异常、Mixin 应用失败、资源加载异常或审计入口；两人看到相同的服务器库存/进度。 |
| □ 炒锅、砂煲、发酵坛 | 两人交错投入、翻炒/领菜、取同一最后一份、封坛/解封/装瓶；一人操作时另一人拆机，再以满背包重复。 | 只结算一次，余瓶/碗与实物守恒；砂煲无非正份数发放。单块异常夹具另核对缺字段暂停和实物保全。 |
| □ 蒸笼叠放与形状 | 把 1 层依次叠成 2、3 层，尝试第 4 层；转视角观察、逐高度瞄准，检查上方格可用。两人开同一菜单，其中一人改变层数或拆除。 | 始终只占一格、一个 BE；无悬空层，模型与选框/碰撞吻合。机身数量、可见槽与真实层数相符；已过时窗口关闭。若批准单拆顶层，按第 3 节核验拒拆锁层及单次退物。 |
| □ 蒸笼锁槽与分水重载 | 不同层装不同食材，水只够部分层；记录下一受水层，比较连续运行与保存退出再进入的同初态；空转后再补水。两人同时 Shift、取成品；接六面漏斗及支持无方向查询的 Fabric 存储组件。 | 公共接口不能取得锁定原料；各层独立、共享水守恒、游标不因空转／读盘回退。普通拆除按层数和实际内容物各结算一次，爆炸按约定的战利品概率。 |
| □ 挂炉和高作物两格结构 | 生存玩家分别从上、下格使用有效工具、无效工具；再测试爆炸、创造拆除。高作物另测成熟采收、骨粉、顶格受阻；挂炉在打开菜单时由另一人拆上半。 | 只由所有者结算，原工具／爆炸上下文保留；库存单次掉落，无孤立代理或重复采收；被占位置不遭覆盖。 |
| □ 榨油器、挂炉自动化与动画 | 两人交错放料/瓶/燃料、压柄、Shift 和取产物；让榨油器同时有锁定余料和可取成品，逐面接漏斗，实际管道分别试算、取消、提交。观察压柄/轴起停、受阻、重连及视角切换。 | 挂炉保持禁入的面/无方向不可操作；榨油器按已声明的面和槽搬运，漏斗不会卡在锁料。试算/取消后两侧库存、进度原样，提交后精确增减；显示与命中贴合，满输出不重复结算。 |
| □ 腊肠与菜谱书 | 两人同时采收同一成熟腊肠；晾晒中卸载/重启并检查雨天或含水暂停。两人独立翻菜谱页，检查蒸笼说明、自定义食物及关闭按钮朗读。 | 成熟物只得一次，阶段符合有效晾晒时间；浏览不改服务器库存或他人页码，三种语言均可读。 |
| □ 菜单失效 | 三台带菜单的机器分别在打开期间被破坏、爆炸或卸载；再使打开者跨维度到相近坐标。 | 旧菜单失效，之后操作不能改旧机器、替换机或异维机器；携带栈只返还一次。 |
| □ 杂货商并发、感染与治愈 | A 交易时 B 同时打开；A 关闭后 B 接手，交易到缺货，核对合法补货、需求和计次。以允许转化的难度在可控环境让成年杂货商感染，再治愈。 | 同时只绑定一个交易玩家，按服务端报价扣款计次；两端感染后均显示僵尸职业纹理，治愈后职业层正常，无缺图日志。 |
| □ 异常单块与双端收尾 | 对第 3 节列出的各机器分别装载测试夹具，两次重载后领/拆并对账；对两端核对相同内置菜、标签、燃料契约和正常/冻结鱼池重载场景。逐组听审音效，检查 36 个最终图标。 | 无崩服、无无限发物、无静默吞物；默认配方及数值对齐。所有条件性问题均有通过证据或负责人所选契约；RB-02 有人工签认。 |

冻结签署时附上每端的真实双人记录、两次严格构建结果、最终产物哈希及未决项处置。本次交付止于报告，代码修改待负责人确认。
