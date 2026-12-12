# 粤菜乐事 Cantonese Delight ｜ AntiGravity 接手指南

> 交接日期 2026-12-12。代码基线 [09e1db9](https://github.com/CFood0112/CantoneseDelight/commit/09e1db9bc7d3f1f3be319753fe5315c32c72e718)，分支 `dev/v1-implementation`。本文单独提交。文中“已验证”指该基线对应的历史验收。后续如变更模型、依赖或代码，按影响面重新取证。

## 1. 进场先看这一页

粤菜乐事是面向 Minecraft Java 1.21.1 的 Fabric / NeoForge 双加载器模组，基于 Architectury 与农夫乐事生态。从采集、种植、养鹅、捕鱼和交易取得原料，经切配、榨油、发酵、晾晒，再用炒锅、蒸笼、砂煲、挂炉加工。食谱书为玩家解释这些链路。玩家会在联机服务器共同操作同一台机器，也会使用漏斗和模组管道。一次烹饪实际消耗、余物、可取成品、拆机掉落的守恒是玩法验收核心。

**当前交接点**　V1 尚未公开发布。负责人已确认批次 1 和 2。批次 3A 已完成并推送，上一轮停在等待 diff 复核。推送记录用于同步代码，不等同于发布签署。3B 美术、听审与批次 4 严格构建仍开放。Gate14.1 真实双人验收也待最终记录。负责人将单独分派部分工作，请先明确认领文件、验收范围与交付方式。本文描述全项目，实际授权以本次派工为准。

| 你被分到的工作 | 从哪里开始 | 交回什么 |
|---|---|---|
| 图标或职业纹理 | §7、附录 A 和资源根目录 | ID、实际 PNG、物品模型指向、三种背景/游戏内对比、需负责人选择的版本 |
| 蒸笼或活动模型 | §4、§7、§9 | 模型源、导出件、1–3 层截图、轮廓与碰撞、端点断言和双端日志 |
| 声音或粒子 | §7、附录 C | 每事件听审记录、文件与声明、字幕、实际触发与多人重叠表现 |
| 玩法问题 | §3–6、§9–10、附录 B | 复现世界条件、文件行号、实物账、针对性回归、剩余风险 |
| 构建与发布 | §8–11 | 冷热缓存严格日志、依赖核验依据、两端发布包、哈希、真实服验收 |

### 证据与文档的使用顺序

1. 负责人的最新明确决定优先。遇到冲突先贴出具体 ID、文件或决策，再确认是否变更产品契约。
2. 以实际要交付的 Git 修订、工作树差异、两端打包结果为准。先读 [冻结总审计](../audit/CODE_FREEZE_AUDIT.md) 和 [批次 2 复核](../audit/BATCH_2_VERIFICATION.md)。总审计记录修复前的问题，不能把所有条目直接当成今日未修清单。
3. 原始证据分见 [01 构建](../audit/01-build-and-jar.md)、[02 玩法](../audit/02-gameplay-concurrency.md)、[03 存档与隔离](../audit/03-legacy-net-parity.md)、[04 双端与资源](../audit/04-parity-assets-jar.md)。其中行号针对当时版本，当前用类名、方法或注册 ID 再定位。
4. [V1 规格](CANTONESE_DELIGHT_V1_SPEC.md)、[生存来源](SURVIVAL_ACQUISITION.md)、[历史美术清单](GATE14A0_FINAL_ART_INVENTORY.md) 与各 Gate 文档解释设计过程。README 的多格蒸笼、早期注册总数、旧图标统计已经过时。原审计的 236 个语言键、9 个生产 Mixin 已分别变为 235 和 10。
5. 旧验收报告中的 D 盘链接只在原机有效。Git 包含代码和报告，独立服世界、缓存、临时日志、release JAR 按下文复现。不要把本机路径写进运行时代码。

### 第一轮只读检查

```powershell
git remote -v
git status --short --branch
git fetch origin dev/v1-implementation
git rev-parse HEAD
git rev-parse origin/dev/v1-implementation
git merge-base --is-ancestor 09e1db9 HEAD
git log -5 --oneline
git diff --stat
git diff --cached --stat
Get-Content gradle.properties
Get-Content fabric/gradle.properties,neoforge/gradle.properties
java -version
node --version
```

祖先检查退出码 0 表示包含该基线。若另一人同时工作，建议在新目录执行 `git worktree add -b handoff/任务名 D:\cd-work\任务名 origin/dev/v1-implementation`，替换任务名。共享树有未提交修改时先对账，避免覆盖别人的图标、模型、生成类或依赖校验文件。交回时给出分支和提交哈希，按负责人要求合并。远端为 [CFood0112/CantoneseDelight](https://github.com/CFood0112/CantoneseDelight)。

## 2. 技术基线与目录地图

| 项目 | 当前值 | 核对入口 |
|---|---|---|
| MC / Java / Wrapper | 1.21.1 / JDK 21 / Gradle 9.5.0 | gradle.properties、gradle/wrapper/gradle-wrapper.properties |
| 模组 ID / Java 包 | cantonesedelight / dev.cfood.cantonesedelight | CantoneseDelight.java |
| 归档版本 | 0.1.0-gate13.1 | mod_version 仍是历史命名，进度以交接修订为准 |
| Architectury | 13.0.11 | 根属性及子模块依赖 |
| Fabric | Loader 0.20.1、API 0.116.17+1.21.1 | fabric/build.gradle、fabric.mod.json |
| NeoForge | 21.1.265 | neoforge/build.gradle、META-INF/neoforge.mods.toml |
| 农夫乐事 | Fabric Refabricated 版本 ID wbVXT4Ua，NeoForge 版本 ID XTVZDOol | Modrinth 工件 ID，大小写敏感 |
| 本机环境 | PowerShell、JDK 21、Node.js、D 盘隔离验证 | 之前使用 Corretto 21.0.5，其他电脑按本地 JDK 21 配置 |

下文 J 指 `common/src/main/java/dev/cfood/cantonesedelight`，A 指 `common/src/main/resources/assets/cantonesedelight`，D 指 `common/src/main/resources/data`，T 指 `common/src/audit/java/dev/cfood/cantonesedelight/audit`。资源相对路径中的 D 与 Windows D 盘分开理解。

| 路径 | 职责及修改时应一起看的文件 |
|---|---|
| J/CantoneseDelight.java、J/registry | 初始化声音、方块、物品、创造栏、职业、实体、BE、配方、菜单，配置豆粕堆肥、自然获取和鹅生成。注册 ID 变动会影响数据包、资源和存档。 |
| J/block、J/block/entity | 交互入口、上下格、选框、碰撞、库存、进度、存盘和拆除。BlockState 用于有限外观状态，BE 持有细粒度物料与时间。 |
| J/menu、J/client | 服务端菜单校验、槽位、快捷移动，对应 Screen、实体及活动部件渲染。公共初始化路径避免引用客户端专属类。 |
| J/recipe、J/cookbook | 配方输入、匹配、Codec、网络序列化、实际配方到食谱说明的转换。改原料或产物需同步检查展示。 |
| J/entity、J/world | GooseEntity、GooseSpawning、NaturalAcquisition、AcquisitionTrades、GrocerTrades、FishingCandidates、LoadedChunks。 |
| J/mixin、common/src/main/resources/cantonesedelight.mixins.json | 村民交易和职业、农田模板、钓鱼表访问、瓶子、熔炉制盐、成对方块采掘。新增注入要核对两个加载器的运行语义。 |
| fabric/src/main、neoforge/src/main | 初始化、物品传输、燃料、钓鱼与区块事件，分别核对客户端入口与物理端隔离。平台的 gradle.properties 必须随副本带走。 |
| common/src/audit、fabric/src/audit、neoforge/src/audit | 真实服探针、测试专用 Mixin、客户端测试夹具。生产构建必须隔离这些入口。 |
| A/blockstates、models、textures、lang、sounds.json、sounds | 游戏直接读取的客户端资源。方块模型、物品 parent、独立渲染器、动态职业纹理都可能引用资源。 |
| D/cantonesedelight、D/c、两端 src/main/resources/data | 1.21.1 单数 recipe、loot_table、tags/item 等。平台数据映射单独核验，避免给共用内容重复注册。 |
| tools、models、art、sounds、docs/audit | 工具输入、制作源、导出与证据。原始工程、预览、Undo、备份、评审页留在生产资源集外。 |

## 3. 已完成的批次和开放事项

| 批次 | 追踪号 | 结果与后续注意 |
|---|---|---|
| 1 | CD-P0-01、02，CD-P2-03、04、10、11、16 | 单格蒸笼、私有槽访问、砂煲份数、机器自动化与槽位守恒、游标及各层存盘保护。负责人已确认。 |
| 2 | CD-P2-05–09、12–15、17–23，CD-P3-01–04、06、09、10 | 结构边界、性能、异常 NBT、加载器契约、菜单、交易、日志与 API。12 组 × 2 端通过，另跑双端 Gate9。 |
| 3A | CD-P3-07、08、11、12、13 | 标准鱼标签、朗读、工具模型迁移、56 个无采样 PNG 与 2 个语言别名清理。已推送，等待负责人复核。 |
| 3B | RB-02、CD-P2-24 | 35 个占位物品、1 个代理物品、12 组声音、蒸笼定稿、僵尸职业纹理和实际视觉听感。按分派拆开完成。 |
| 4 | CD-P2-01、02，CD-P3-05 | 严格依赖、自生成归档可重复性、Task.project、上游映射告警。排在程序与资源收尾之后。 |
| Gate14.1 | 最终游戏验收 | 两个加载器分别完成生产独立服、真实双人、画面、声音、重启、交易与感染治愈。 |

批次 2 的历史实测为 100 tick 空砂煲配方查询 100 → 0，三层空蒸笼 300 → 0，榨油器 140 tick 含输出受阻的同步次数 141 → 3，固定种子、不可达目标的 1200 次水岸评估完整寻路总数 79 → 43、单次峰值 8 → 2。前值来自 Fabric 仪器化基线，后值两端相同。它们是特定工况的调用计数，不能换算为整服 TPS 或帧率。javac 诊断 21 → 2，余下是 SteamerBlockEntity 调用 setBlockState 的弃用提示。

## 4. 七种方块实体的玩法与不可破坏的约束

### 4.1 蒸笼 SteamerBlock / SteamerBlockEntity / SteamerMenu

- 已锁定一个坐标、一个 BE、`layers=1..3`，每层独立输入、输出、锁与进度，共用水。新增层数时核对服务端打开菜单写入的 BlockPos 和 VarInt 层数、客户端读序、行数与旧菜单失效。旧文件所写“点击任意一格塔”已经过时。
- 每层原料槽 0–5，成品 6，只有第一层承担共享注水槽 7。SteamerWater 容量 7200，水桶 3600，纯净水瓶 1200。含水配方原料与共享水槽是两个用途。按实际容器处理返还物，尤其注意带组件的药水。
- BE 本身避免公开可供无方向存储自动包装的容器，菜单使用私有适配器。上锁时断开先前可写栈引用，读取锁料返回副本，禁止取走和覆盖。检查 Shift、漏斗、Fabric null 方向和持有旧引用四条路径。
- 存盘根字段 Layers、Water、NextLayer。每层按实际物料与 Reserved、Recipe、Duration、Progress、Result 校验。缺锁定证据时保留实槽并停止不可信结算。游标取模，稀缺水分配和重载后下一次获水顺序一起验。
- 只支持整组拆除。机身由按层战利品结算，真实内容物只掉一次。潜行右键拆顶层未纳入 V1。旧测试世界采用方案 A，无旧多格塔读取、扫描、合箱或迁移。禁止用多格模型负 Y 偏移重现旧塔。
- 当前外形高度基准为 5.65、9.49、13.33 像素，换算方块高度除以 16。需保留一个盖子、相邻篮筐连续、外形与选框和碰撞一致。定稿会改变几何时同步更新生成源、Java 形状、粒子与探针，先解释预期差异。
- 入口检查 J/block/SteamerBlock.java、J/block/entity/SteamerBlockEntity.java、SteamerWater.java、J/menu/SteamerMenu.java、A/blockstates/steamer.json、A/models/block/steamer*.json、D/cantonesedelight/loot_table/blocks/steamer.json。回归 Gate9、Gate9Reload、ModelBehavior、Outline。

### 4.2 砂煲 ClayPotBlockEntity

纯世界交互，配方可指定水量、时长、多份结果与锅巴。准备态允许符合大类的食材，配方匹配发生在加工阶段。避免在添加原料时泄露配方答案。未匹配输入在同一配方代次复用结果。暂停期间重复 tick 不应每次标脏。材料、水或配方重载后再检验。

COOKING / PAUSED 对照 Recipe、Duration、Progress、Inputs、LockedInputs、Remainders、Result、Servings。发现错型、负进度、缺结果或余物冲突时不得清空投入生成成品。READY 要有正份数、实际成品且无冲突原料，领取先扣后发。最后一份与锅巴是不同结算节点。测试多份、零份、负数、取一份后重启、刚完成时拆机、余瓶已返后再拆，确保不重复生成容器。回归 Gate10 与 Reload。

### 4.3 炒锅 WokBlockEntity / WokRuntime / WokParameters

正式参数每瓶 4 次油量，上限 8，每批 1 次。第一阶段 160 tick，翻炒，补第二阶段并再翻炒，第二阶段 160 tick。成品安全窗 300 tick，随后过火窗 200 tick。按 20 TPS 对应 8 秒、8 秒、15 秒、10 秒。配方必须区分前后两组，组内排列可变。多份配方可共享第一阶段，例如牛肉。错误准备料允许后进先出，阶段边界已经锁定的部分不可取回。有效翻炒才消耗锅铲耐久。

中断时核对 ReservedOil、OilCharges、原料、锅物品上的 WokOilCharges、返瓶与碗。投入、成品、烧焦结果应互斥。DONE / OVERCOOKING 已有可信成品且原料已清时，即使批次参数缺失也要能单次领取或拆出。计时错型、配方和搅拌标记冲突按阶段保全物料。回归 Gate112 和 Gate10 中的 SingleBlockRecoveryAudit。

### 4.4 发酵坛 FermentationCrockBlockEntity

OPEN 接收食物或烹饪材料标签，允许试错，设有 8 个准备投入上限。水瓶与水桶注水后返容器，开坛前可用空瓶回收水。空手封坛需要唯一完整匹配。SEALED 在服务端有效 tick 递减，不用离线时钟补算。提前解封返还投入并保留注入水。READY 按产物领取，酱油需要玻璃瓶，普通成品检查每次可取数量。

封存检查 Inputs、SealedInputs、Water、RemainingTicks 和 Result。缺失结果或计时不可信时应停止倒计时并保留原料。对缺投入快照的记录注意第一次服务端验证和首次 tick 前再次保存。回归 Gate4、Gate10，准备态范围另看 Gate1401Audit。

### 4.5 榨油器 ManualOilPressBlockEntity

| 项目 | 规则 |
|---|---|
| 油料 | 仅大豆、南瓜籽、西瓜籽。Codec 同时限制单项和混合候选。第四种数据包油料明确排除。 |
| 槽位 | 0 原料，1 空玻璃瓶，2 油，3 副产物。每压最多 5 瓶，受完整份数、空瓶、两输出槽余量限制。 |
| 托管 | 开始时分离 BatchSource 与 BatchBottle。Oil、Meal 属于待结算产物。缺标记或批次不可信时一次性归还可识别的实物。合法种子配方无粕。 |
| 自动化 | 各面列出四槽，实际插取受槽过滤和工作锁控制。加工中可取已有产物，漏斗遇余料继续找下一槽。无方向查询按向上视图进入。 |
| 网络与动画 | 服务端掌握进度，起止、首次封顶受阻及每 80 tick 纠偏。客户端在 tick 间插值。受阻后不应反复发送同值，腾空后一次结算。 |

验证先用 28 大豆、8 瓶启动，满 5 份时托管 20 大豆与 5 瓶，槽内余 8 和 3。50 tick 打断应收回总计 28 和 8。另一轮走满 100 tick 核对 5 油、10 粕及余料。再做种子、输出满、处理过程中塞满输出、先模拟再回滚、先重载再拆机。回归 OilPressBatchAudit、MachineStorageAudit、BatchTwoPerformanceAudit、ModelBehaviorAudit。

### 4.6 挂炉 RoastingOvenBlockEntity 与双格作物

挂炉下格拥有库存与 BE，上格为交互代理。原料 0–2，对应输出 3–5，燃料 6。每道记录配方 ID、输入及组件、目标时间和进度。换成同耗时另一配方也必须验证身份。未知、短数组或矛盾数据只重置受影响道的时间，保留真实物品。稳定燃料契约为同物品默认栈燃时及默认容器余物，验证命名熔岩桶和普通熔岩桶。挂炉禁用自动化。整只烧味经农夫乐事砧板切份后食用。

上格采掘沿 PairedBlockBreakMixin → PairedBlocks.owner → 下格原生结算，爆炸回调传递原爆炸与收集器。两半同时进入爆炸范围仍须一次掉落。配套方块移除时静默清理。加载区块按同列校验孤立上格，放置、上限、顶格占用都要验证。作物看 PlantHalves、DelightCropBlock、WildCropBlock、PlantGeometry。成熟空心菜修复双格后提前退出，世界生成时 LoadedChunks 要尊重 WorldGenRegion 的可访问半径，强取 FULL 曾造成真实新世界生成异常。

### 4.7 悬挂腊肠

HangingCantoneseSausageBlockEntity 单字段 DryingTicks，累计 48000 有效 tick，AGE 0–3，每 16000 tick 一段。全局下雨、雷暴、含水或水流体暂停，成熟早退。AGE=2 缺字段应至少恢复 32000。不要用现实时间补算。测双人末刻采收、成熟前断支撑、两次重启与中途变天。入口 Gate6 和 SingleBlockRecoveryAudit。

## 5. 实体、村民、食谱书和加载器差异

- 鹅是本模组注册的实体类型，杂货商是村民职业和 POI。ModEntities 注册 goose 尺寸 0.8 × 1.15，眼高 0.95。看 GooseEntity 的幼鹅、家养、护幼、预警、还击和水岸目标，以及 GooseSpawning 的自然生成。护幼存在性检查首个命中即停，单次水岸评估最多两次完整寻路。回归 Gate7，再观察密集鹅群在岸边是否持续失败或聚堆。
- 杂货架是工作站。GrocerTrades 先索引已有商品再补缺项。重开保留同一报价对象，原版处理需求、库存、补货和玩家绑定。AcquisitionTrades 的农民旧报价按精确签名筛选，第三方改价或不同条件的报价需保留。验证 Gate121 的 farmerFilter、成交、满库存、售罄、重开、补货和 NBT 读回。
- 食谱书看 CantoneseCookbookItem、CookbookScreen、CookbookContent、FormalCookbookContent。按当前配方生成展示，损坏数据按重载代次与条目去重日志。关闭按钮的真实消息是 cookbook.cantonesedelight.close，视觉标签仍为 ×。en_us、zh_cn、zh_hk 一起改。3A 完成绑定和文本验证，尚待开朗读器人工确认。
- 三台菜单在 stillValid 先比较玩家 Level 和机器 Level，再检查区块、身份、距离和必要的拓扑。不可把客户端发来的槽位、菜品、价格、产量当作服务器已确认结果。改 Screen 时测试独立服入口不加载客户端类。物理端隔离还要看 Fabric 客户端入口与 NeoForge 的 Dist.CLIENT。
- Fabric 在 CantoneseDelightFabric 中对挂炉显式返回空存储，榨油器使用 InventoryStorage，区块加载注册结构检查，钓鱼走 LootTableEvents.MODIFY。NeoForge 的 PressHandler 包装 SidedInvWrapper，对外复制可读栈，避免暴露直接 setStackInSlot。FishingLootEvents 遇冻结目标池保留原表、按表去重告警。正常和冻结路径要分开测。
- 生产 Mixin 共 10 个，清单在 common/src/main/resources/cantonesedelight.mixins.json。VillagerTradesMixin、GrocerTradesMixin、PoiTypesInvoker、VillageFarmTemplateMixin 关联世界与村民。LootPoolAccess、LootTableAccess、LootItemAccess 用于战利品访问。BottleItemMixin、SaltFurnaceMixin、PairedBlockBreakMixin 分别检查取水、制盐和采掘。测试配置 cantonesedelight-gate1-audit.mixins.json 仅应见于探针构建。

## 6. 杂货商九项原始报价

以下为 GrocerTrades.APPROVED_TERMS 的基础数据。价格乘数均为 0.05，实际需求会改变价格。晋级保留已解锁商品，等级 4、5 无新增专属条目。

| 等级 | 商品 ID | 绿宝石 | 件数 | 最大次数 | 村民经验 |
|---|---|---:|---:|---:|---:|
| 1 | salt | 1 | 4 | 16 | 1 |
| 1 | white_vinegar | 1 | 1 | 12 | 1 |
| 1 | soy_sauce | 2 | 1 | 12 | 1 |
| 2 | oyster_sauce | 2 | 1 | 10 | 5 |
| 2 | fermented_bean_curd | 2 | 1 | 10 | 5 |
| 2 | cantonese_cookbook | 6 | 1 | 4 | 10 |
| 3 | maltose | 2 | 1 | 8 | 10 |
| 3 | shrimp_paste | 3 | 1 | 8 | 10 |
| 3 | five_spice_powder | 2 | 1 | 8 | 10 |

## 7. 批次 3B 接手路径

### 7.1 图标与僵尸职业

附录 A 从当前物品模型 layer0 读取。35 个物品共用三张占位 PNG，另有一个直接指向原版图。改一个商品时给它独立路径并只改该商品模型。直接覆盖共享占位会同时改变整组。完成一组后反查所有 parent、layer0、覆盖模型与代码引用，剩余消费者归零后再讨论删除。保持物品 ID、描述键、食物数值、配方和掉落行为。核对原尺寸、透明边缘、亮暗背景、物品栏、手持、地上掉落、商人报价及食谱书缩略图。保留交付源，预览、撤销历史和备份放在生产集外。

僵尸杂货商目标为 A/textures/entity/zombie_villager/profession/grocer.png。对照正常 villager/profession/grocer.png、实际僵尸村民 UV、帽层及职业等级覆盖检查。职业纹理由运行时拼路径，普通模型闭环检查无法覆盖它。保留两套职业翻译名称。测试成年杂货商正常、感染、治愈三个状态，在两端检查正背侧面、资源重载和日志。留存同一视角截图。负责人未签认前保持 CD-P2-24 开放。

### 7.2 模型和资源生成

- 涉及 models/ 时先读 [模型目录规则](../models/AGENTS.md)。新建 Blockbench 材质还要在 .bbmodel 旁的 textures/ 保留持久 PNG，炒锅使用 models/blockbench/textures/。保留已有面映射、UV 和材质身份。
- 3A 已把压柄端点移到 [工具输入](../tools/inputs/manual_oil_press_pressed.json)。游戏用 body、handle、shaft 等实际模型。工具读取端点衡量活动件，不应把 pressed 样本复制回生产包。
- [Sync-ModelInteractions.cjs](../tools/Sync-ModelInteractions.cjs) 会写模型、代理和 Java 几何。先在第二个可丢弃副本执行，再比较生成差异。成熟作物字典会复制给上格代理，清理时要一并核对野生、成熟、代理。旧纹理生成器可能恢复历史资产。避免无目的重生成整套资源。
- [Verify-ModelInteractions.cjs](../tools/Verify-ModelInteractions.cjs) 检查 8 个活动件两端、48 个生长状态的下格和上格代理、三种蒸笼结构。手动检查斜视、仰视、背面、切换视角与碰撞。校验输出相同时仍需检查新资源实际进入生产包。
- 3A 删除 48 个六种作物 stage0–7 的旧 PNG，另删 oven_brick、steamer_lid_weave_dense、placeholder_spatula，以及 garlic_dry_tip、ginger_bud、ginger_dry_tip、ginger_vein、water_spinach_vein_v3。保留同名仍在用的模型 JSON。旧复数 raw_fishes 已改为 D/c/tags/item/foods/raw_fish.json。榨油器与发酵坛沿用 block 键，两个旧 item 别名已清掉。

### 7.3 声音

从附录 C 的 12 个事件、23 段 OGG 开始。根目录 Start-Sound-Review.cmd 可进入原项目听审工作流。逐事件记录变体、响度、爆音、尾音、循环接缝、游戏内距离、字幕、同时触发和与原版环境声的相对音量。多人测试确认附近玩家收到一次应有反馈。保存采样来源和授权说明，检查 A/sounds/CREDITS.txt。音效包字节比对通过只证明打包，人工签认另记。建议记录“事件 / 变体 / 触发动作 / 距离 / 单次与重复 / 修改意见 / 签认人和日期”。

## 8. 在 D 盘复现隔离验证

### 8.1 建立与提交一致的副本

在 Windows PowerShell 7 从预期仓库根目录运行。下例取 HEAD 已提交内容。若验证开发中的未提交文件，改用该工作树的独立文件副本，核对 diff 与哈希。不要误拿旧 HEAD 给新修改签字。历史机器曾因多个 Gradle JVM 和测试世界并行导致 C 盘写满，因此把 TEMP、TMP、Gradle 用户目录和新世界一起放在 D 盘，串行执行。示例目录按本机可用盘符调整。

```powershell
$ErrorActionPreference = 'Stop'
$repo = (Get-Location).Path
$run = Join-Path 'D:\cd-verify' ([guid]::NewGuid().ToString('N'))
$project = Join-Path $run 'project'
$logs = Join-Path $run 'logs'
$env:TEMP = Join-Path $run 'tmp'
$env:TMP = $env:TEMP
$env:GRADLE_USER_HOME = 'D:\cd-verify\gradle-home'
New-Item -ItemType Directory -Force -Path $run,$logs,$env:TEMP,$env:GRADLE_USER_HOME | Out-Null
git rev-parse HEAD | Set-Content (Join-Path $logs 'revision.txt')
git archive --format=zip --output="$run\source.zip" HEAD
if ($LASTEXITCODE -ne 0) { throw '源码导出失败' }
Expand-Archive -LiteralPath "$run\source.zip" -DestinationPath $project
Set-Location $project
foreach ($file in 'gradlew.bat','gradle/wrapper/gradle-wrapper.jar','fabric/gradle.properties','neoforge/gradle.properties','tools/inputs/manual_oil_press_pressed.json') {
    if (!(Test-Path -LiteralPath $file)) { throw "副本缺文件 $file" }
}
java -version
& .\gradlew.bat --version
```

原机可按需使用已填充的 `D:\cd-batch2-freeze-20261203\gradle-home`，新机器首次需联网解析锁定版本。离线参数只用于已缓存完整的中间验证。权限不足先选允许写入的工作盘。git archive 不带 .git、未跟踪内容和被忽略的本地世界。若需复用本机已确认的测试 EULA，仅从本人获准使用的目录复制对应文件，不要打包任何真实世界、凭据或用户配置。

### 8.2 探针世界与命令

先检查根 build.gradle 中 runDir、T/Gate1Audit.java 的模式分派和对应平台审计入口。下例在上节同一个 PowerShell 会话中使用。服务器运营者接受 Minecraft EULA 后，才可以调用仓库 [Prepare-AuditServers.ps1](../tools/Prepare-AuditServers.ps1) 的 -AcceptMinecraftEula 选项建立两个基础测试目录。下面函数要求已有接受记录，并只写新模式目录。每轮完整验收用全新副本。Reload 在同一副本紧跟本平台基线运行，保留 level-name、区块和世界。

```powershell
$modeDirs = @{
    gate140Audit='gate140-audit'
    modelBehaviorAudit='model-behavior-audit'
    soundParticleAudit='sound-particle-audit'
    twoBlockOvenAudit='oven-two-block-audit'
    oilPressBatchAudit='oil-batch-audit'
    outlineAudit='oil-batch-audit'
    gate9Audit='gate9-audit'
    gate10Audit='gate10-audit'
    gate112Audit='gate112-audit'
    gate121Audit='gate121-audit'
    gate4Audit='gate3-audit'
    gate6Audit='gate6-audit'
    gate7Audit='gate7-audit'
}
function Invoke-CantoneseProbe([string]$Mode, [string]$ReloadFlag = '') {
    if (!$modeDirs.ContainsKey($Mode)) { throw "未配置的探针 $Mode" }
    foreach ($side in 'fabric','neoforge') {
        $dir = Join-Path $project "$side/run/$($modeDirs[$Mode])"
        $eula = Join-Path $project "$side/run/server-audit/eula.txt"
        if (!(Test-Path $eula) -or !(Select-String -LiteralPath $eula -Pattern '^eula=true$' -Quiet)) {
            throw "请先核对 $side 本地测试服 EULA"
        }
        $props = Join-Path $dir 'server.properties'
        if ($ReloadFlag -and !(Test-Path "$dir/$Mode/level.dat")) { throw '缺少本次基线世界' }
        New-Item -ItemType Directory -Force -Path $dir | Out-Null
        Copy-Item -LiteralPath $eula -Destination $dir -Force
        $world = if ($Mode -eq 'gate4Audit') { 'minecraft:normal' } else { 'minecraft:flat' }
        @('server-ip=127.0.0.1','server-port=0',"level-name=$Mode",'level-seed=8675309',
          "level-type=$world",'generate-structures=true','view-distance=2','simulation-distance=2',
          'spawn-protection=0') | Set-Content -LiteralPath $props -Encoding ascii
        $flags = @('-Pgate1Audit',"-P$Mode")
        if ($ReloadFlag) { $flags += "-P$ReloadFlag" }
        $name = if ($ReloadFlag) { $ReloadFlag } else { $Mode }
        $log = Join-Path $logs "$side-$name.log"
        & .\gradlew.bat (':' + $side + ':runServer') @flags --dependency-verification lenient --console=plain *> $log
        if ($LASTEXITCODE -ne 0) { throw "失败，查看 $log" }
        Select-String -Path $log -Pattern 'SUCCESS|GATE1 FAIL|FAILED|Exception|BUILD SUCCESSFUL'
    }
}
Invoke-CantoneseProbe gate140Audit
Invoke-CantoneseProbe modelBehaviorAudit
Invoke-CantoneseProbe modelBehaviorAudit modelBehaviorReload
Invoke-CantoneseProbe soundParticleAudit
node tools/Verify-ModelInteractions.cjs
if ($LASTEXITCODE -ne 0) { throw '模型几何校验失败' }
```

以上是整理后的复现模板。历史跑测使用各批次自己的世界路径和临时命令。具体回归只选受影响的行，若完整发布验收则按冻结审计逐组覆盖。模式正常自行停服，日志中还需有对应业务成功标记与断言。出现进程退出但夹具失败时保留完整日志，先读首个业务异常。切勿将探针世界用于双人游玩。

### 8.3 单独生成生产包

```powershell
& .\gradlew.bat clean :fabric:build :neoforge:build --dependency-verification lenient --rerun-tasks --console=plain
if ($LASTEXITCODE -ne 0) { throw '生产包构建失败' }
New-Item -ItemType Directory -Force -Path 'docs/audit/model_integration','docs/audit/sound_particles' | Out-Null
& .\tools\Verify-ReleaseJars.ps1
& .\tools\Verify-ImportedModelJars.ps1
& .\tools\Verify-SoundJars.ps1
Get-ChildItem fabric/build/libs,neoforge/build/libs -Filter '*.jar' |
    Where-Object Name -NotMatch 'sources|dev' | Get-FileHash -Algorithm SHA256
```

探针用 -Pgate1Audit 触发附加源码、Fabric 审计入口和 NeoForge 审计 Mixin。生产命令完全省略此属性，连 `-Pgate1Audit=false` 也不能使用，因为构建逻辑检查属性存在性。两个资源校验脚本会写 docs/audit 下的 JSON，留在隔离副本。若开发机缺 Wrapper、依赖或工具，优先核对 git ls-files、两端 gradle.properties 和本地缓存。此前漏复制 neoforge/gradle.properties 会出现找不到 neoForge() 的错误。

## 9. 回归选择与历史结果

| 改动 | 模式，均需两个平台 | 要从日志或现场看到什么 |
|---|---|---|
| 注册、Tag、配方、书、三语 | gate140Audit | GATE140 DATA AUDIT SUCCESS，58 配方、75/20/7/1/6/6/3/1/1、missingRegistryTranslations=0，单数标签可查海鲈鱼 |
| 蒸笼 | gate9Audit，随后 gate9Audit gate9Reload | 放置、配方、层数、稀缺水、菜单失效、拆除、实际存盘与新 JVM |
| 砂煲和单块防御 | gate10Audit，随后 gate10Audit gate10Reload | READY 正份数、原料返还、三菜单跨维度、SingleBlockRecoveryAudit 的七种夹具 |
| 挂炉双格 | twoBlockOvenAudit，随后 twoBlockOvenAudit twoBlockOvenReload | 原玩家工具、爆炸上下文、炉道身份、燃料组件、上格和落盘状态 |
| 模型与作物 | modelBehaviorAudit，随后 modelBehaviorAudit modelBehaviorReload；outlineAudit | 压柄真实加工、1–3 层形状、成熟补格、孤立代理无掉落清除 |
| 榨油与性能 | oilPressBatchAudit | 无效油料、事务、漏斗、满输出、BATCH2 MEASURE 计数 |
| 炒锅 | gate112Audit | 8 道菜、两阶段组合、翻炒耐久、窗口、拆机及保存 |
| 发酵与自然获取 | gate4Audit | 含旧 Gate3、Gate2 链路，真实野生作物和村庄、海水制盐、发酵和卸载。需正常地形与结构 |
| 晾晒、鹅、杂货商 | gate6Audit、gate7Audit、gate121Audit | 有效干燥时间、行为、交易去重、售罄和补货、旧农民报价 |
| 声音粒子 | soundParticleAudit 加真实客户端 | 正确触发与字幕，另附客户端人工记录 |

批次 3A 的实际历史结果如下，便于检查下一轮差异。Fabric 和 NeoForge 的 Gate140 分别 39 秒和 24 秒，ModelBehavior 分别 23 秒和 25 秒。离线 lenient 生产重建 19 秒。脚本三项均通过，每端核验 83 个方块模型及 67 个直接材质，另对全部 158 模型追溯 parent 和变量。耗时只反映原机热缓存。

| 项目 | Fabric | NeoForge |
|---|---:|---:|
| 文件大小，字节 | 1,172,604 | 1,185,914 |
| 非目录条目 | 555 | 558 |
| assets / data | 310 / 109 | 310 / 110 |
| JSON / 模型 / PNG / OGG | 293 / 158 / 104 / 23 | 293 / 158 / 104 / 23 |
| 三语各键数 | 235 | 235 |

- Fabric 历史 SHA-256 为 `db527dbe77b8d2432ce3782cdffa9f6154b8ececd2e965205ea512ed937fe153`。
- NeoForge 历史 SHA-256 为 `8ff96e810dc12b870ab20e03aa137eb1f50685d0696759476a2abdb4d35b9c98`。
- 原机历史目录为 `D:\cd-batch3a-freeze-20261204\logs` 和其旁的 project。历史对比为 56 张废图、工具 pressed 模型、重复文件、JSON 解析错误和未解析材质均 0。保留的 127 个 PNG / OGG 逐字节与批次 2 相同。后续新美术应按实际变更解释计数与哈希，不能为匹配旧数字而漏打包。

## 10. 最后一道实际游玩验收 Gate14.1

给 Fabric 与 NeoForge 各开一份记录，使用对应加载器和依赖的生产 JAR。两位真实玩家 A/B 分开登录同一测试服。保留世界种子、难度、模组列表、客户端资源包与光影状态。计数时把背包、鼠标携带栈、机器实槽、托管、地面掉落、已退容器和已消费物分列。加工预测结果、显示副本和托管映射不可重复记账。

| 场景 | 执行动作 | 通过条件 |
|---|---|---|
| 独立服和资源 | 启动、加入、切维度、资源重载、退出再进 | 无物理端加载失败，注册、标签、食谱书、三语和渲染正常 |
| 共同操作 | A、B 同时放料、取最后一份，交替 Shift 转移和关闭 | 只结算一次，无重复余物，双方看到的库存最终相同 |
| 蒸笼 | 一层加至三层，旧菜单保持开启，少量水同时开工，停服再进，拆整组 | 旧窗口失效，下一层获水正确，机身数与层数相同，实物只返一次 |
| 菜单失效 | B 拆机或替换同位置方块，A 留在菜单，再试跨维度同坐标 | A 无法修改消失的 BE 或另一台机器，携带物正确返还 |
| 砂煲与炒锅 | 最后一份争抢、锅巴、暂停、过火临界点、返瓶后拆机 | 份数和阶段单向结算，预扣油、空瓶和炒锅物品对账正确 |
| 发酵与晾晒 | 封坛退料、装瓶、天气变化、区块卸载、成熟一刻争抢 | 保留可退物，按有效时间推进，重进无额外产物 |
| 成对方块 | 上下格分别生存、创造、爆炸、顶格阻挡，作物追加骨粉和右键 | 上下格无残留，原工具和掉落条件正确，无重复收获 |
| 榨油和管道 | 从各面放料，模拟、回滚、提交；封顶后腾空，切视角与重连 | 受阻无重复产出，漏斗跳过锁料，压柄与轴不跳位 |
| 杂货商 | 两人抢开、成交、缺货、补货、保存重载、感染与治愈 | 同时只有一个交易玩家，库存和需求保留，三种状态无缺图 |
| 视听与朗读 | 开启朗读，三语切换，近远距离、多人重复触发声音 | 关闭按钮读出含义，字幕对应正确，逐条留人工结论 |

### 缺陷记录与交付模板

每条使用“版本与 SHA / 加载器 / 单人、双人、独立服或异常存档 / 前置物料 / 精确动作 / 期望 / 实际 / 重新加载后结果 / 文件路径与行号 / 证据 / 最小修改 / 回归结果”。P0 对应崩服、坏档、刷物品、独立服启动失败，P1 对应严重并发、性能、泄漏或双端严重差异，P2 对应边界和自动化，P3 对应卫生、冗余和日志。历史已知 RB-02 项按美术清单记录，出现加载失败等实际故障时另记影响。

交回时提供基线和新 SHA、git diff --stat、变更文件和意图、未解决项、各命令退出码与业务成功标记、截图或听审、需要负责人决定的具体问题。把临时路径与可共享证据区分清楚。涉及美术时注明谁确认了哪一版。若只接手部分资产，列出仍在共享原贴图的其他 ID，避免下一位误删。

## 11. 批次 4 发布前的技术债

1. 根 build.gradle 的 ProcessResources 中 filesMatching 使用 project.version，历史位置 182 行。配置期捕获值，任务期使用已声明输入。检查两种元数据的版本展开、生产与审计分离，复查 --warning-mode all。
2. 严格依赖验证历史为 47 件缺值和 2 件 Loom 本地生成件漂移。以当前干净环境产生的明细重新对账。按坐标、仓库、版本、发布来源和摘要分别验证。对生成 JAR 先比较条目清单、每项字节、顺序和时间戳。保留独立证据，避免把本地偶然生成的所有哈希批量加入信任列表。
3. 历史 NeoForge 重映射 selector 警告见 03 报告，指向 Architectury 13.0.11 的 MixinMinecraft.java。用实际依赖版本复查后单独记录，避免为消除上游提示而盲改本模组注入点。
4. 使用新的隔离项目与空 Gradle 用户目录跑冷缓存，然后复用该目录跑热缓存。两次都使用下列命令并分别保存日志、JAR 与摘要。冷缓存需要可访问锁定依赖的环境。两轮通过后，拿同一对包跑 §10，附审批结果。

```powershell
$env:GRADLE_USER_HOME = Join-Path $run 'strict-new-home'
foreach ($pass in 'cold','warm') {
    $out = Join-Path $run $pass
    New-Item -ItemType Directory -Force -Path $out | Out-Null
    & .\gradlew.bat clean :fabric:build :neoforge:build --no-build-cache --rerun-tasks --warning-mode all --console=plain *> "$out/build.log"
    if ($LASTEXITCODE -ne 0) { throw "严格构建失败 $pass" }
    & .\tools\Verify-ReleaseJars.ps1
    & .\tools\Verify-ImportedModelJars.ps1
    & .\tools\Verify-SoundJars.ps1
    Get-ChildItem fabric/build/libs,neoforge/build/libs -Filter '*.jar' |
        Where-Object Name -NotMatch 'sources|dev' | Copy-Item -Destination $out
    Get-ChildItem $out -Filter '*.jar' | Get-FileHash -Algorithm SHA256 |
        Export-Csv "$out/sha256.csv" -NoTypeInformation
}
```

该段仅是未来收尾步骤。当前尚无这一版默认严格冷、热缓存双通过的签署证据。

## 附录 A · 3B 逐物品接手表

共 36 个模型，按当前 layer0 分类。每行可独立分派。先查 A/models/item/<ID>.json，拟交付独立路径 A/textures/item/<ID>.png。如当前分支已经有人交稿，先对照最新模型和实际像素。以下状态取自 09e1db9。

| 中文名 | 物品 ID | 当前 layer0 |
|---|---|---|
| 《食神食谱》 | `cantonese_cookbook` | `cantonesedelight:item/placeholder_book` |
| 食用油 | `cooking_oil` | `cantonesedelight:item/placeholder_bottle` |
| 麦芽糖 | `maltose` | `cantonesedelight:item/placeholder_bottle` |
| 蚝油 | `oyster_sauce` | `cantonesedelight:item/placeholder_bottle` |
| 海水瓶 | `seawater_bottle` | `cantonesedelight:item/placeholder_bottle` |
| 豆浆 | `soy_milk` | `cantonesedelight:item/placeholder_bottle` |
| 酱油 | `soy_sauce` | `cantonesedelight:item/placeholder_bottle` |
| 白醋 | `white_vinegar` | `cantonesedelight:item/placeholder_bottle` |
| 豆芽 | `bean_sprouts` | `cantonesedelight:item/placeholder_ingredient` |
| 甜椒 | `bell_pepper` | `cantonesedelight:item/placeholder_ingredient` |
| 一坨黑糊糊 | `burnt_mess` | `cantonesedelight:item/placeholder_ingredient` |
| 腐乳 | `fermented_bean_curd` | `cantonesedelight:item/placeholder_ingredient` |
| 五香粉 | `five_spice_powder` | `cantonesedelight:item/placeholder_ingredient` |
| 蒜 | `garlic` | `cantonesedelight:item/placeholder_ingredient` |
| 姜 | `ginger` | `cantonesedelight:item/placeholder_ingredient` |
| 猪肉馅 | `minced_pork` | `cantonesedelight:item/placeholder_ingredient` |
| 虾仁 | `peeled_shrimp` | `cantonesedelight:item/placeholder_ingredient` |
| 菠萝 | `pineapple` | `cantonesedelight:item/placeholder_ingredient` |
| 腊肠胚 | `raw_cantonese_sausage` | `cantonesedelight:item/placeholder_ingredient` |
| 叉烧生坯 | `raw_char_siu` | `cantonesedelight:item/placeholder_ingredient` |
| 脆皮烧肉生坯 | `raw_crispy_roast_pork` | `cantonesedelight:item/placeholder_ingredient` |
| 整只生鹅 | `raw_goose` | `cantonesedelight:item/placeholder_ingredient` |
| 烧鸡生坯 | `raw_roast_chicken` | `cantonesedelight:item/placeholder_ingredient` |
| 烧鹅生坯 | `raw_roast_goose` | `cantonesedelight:item/placeholder_ingredient` |
| 河粉 | `rice_noodles` | `cantonesedelight:item/placeholder_ingredient` |
| 盐 | `salt` | `cantonesedelight:item/placeholder_ingredient` |
| 葱 | `scallion` | `cantonesedelight:item/placeholder_ingredient` |
| 虾酱 | `shrimp_paste` | `cantonesedelight:item/placeholder_ingredient` |
| 虾 | `shrimp` | `cantonesedelight:item/placeholder_ingredient` |
| 酱醅 | `soy_sauce_mash` | `cantonesedelight:item/placeholder_ingredient` |
| 豆粕 | `soybean_meal` | `cantonesedelight:item/placeholder_ingredient` |
| 黄豆 | `soybean` | `cantonesedelight:item/placeholder_ingredient` |
| 淀粉 | `starch` | `cantonesedelight:item/placeholder_ingredient` |
| 豆腐 | `tofu` | `cantonesedelight:item/placeholder_ingredient` |
| 粉丝 | `vermicelli` | `cantonesedelight:item/placeholder_ingredient` |
| 生鹅肉 | `raw_goose_meat` | `minecraft:item/chicken` |

## 附录 B · 58 条内置配方逐条索引

文件列相对 D/cantonesedelight/recipe，去掉 .json 并在前面加 cantonesedelight: 即为配方 ID。右列紧凑展示原文件除 type 外的字段，保留同一原料多次出现、图案空格、工具标签、时间、份数及特殊水瓶。查找菜名时按结果 ID 搜索。22 道成菜的机器分布为炒锅 8、砂煲 6、蒸笼 4、挂炉 4。烧味整件与切份另有加工关系。58 包含基础加工、合成、烹饪和切配。

### cantonesedelight:clay_pot_cooking（6）

- [clay_pot_cooking/cantonese_sausage_claypot_rice.json](../common/src/main/resources/data/cantonesedelight/recipe/clay_pot_cooking/cantonese_sausage_claypot_rice.json)
  ```json
  {"ingredients":[{"item":"farmersdelight:rice"},{"item":"cantonesedelight:cantonese_sausage"},{"item":"cantonesedelight:soy_sauce"},{"item":"minecraft:sugar"},{"item":"cantonesedelight:oyster_sauce"}],"water_requirement":1,"cooking_time":500,"servings":1,"crispy_rice":true,"result":{"id":"cantonesedelight:cantonese_sausage_claypot_rice","count":1}}
  ```
- [clay_pot_cooking/fermented_bean_curd_chicken.json](../common/src/main/resources/data/cantonesedelight/recipe/clay_pot_cooking/fermented_bean_curd_chicken.json)
  ```json
  {"ingredients":[{"item":"minecraft:chicken"},{"item":"cantonesedelight:scallion"},{"item":"cantonesedelight:ginger"},{"item":"cantonesedelight:garlic"},{"item":"cantonesedelight:fermented_bean_curd"},{"item":"cantonesedelight:soy_sauce"},{"item":"minecraft:sugar"}],"water_requirement":0,"cooking_time":400,"servings":1,"crispy_rice":false,"result":{"id":"cantonesedelight:fermented_bean_curd_chicken","count":1}}
  ```
- [clay_pot_cooking/garlic_vermicelli_shrimp_claypot.json](../common/src/main/resources/data/cantonesedelight/recipe/clay_pot_cooking/garlic_vermicelli_shrimp_claypot.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:vermicelli"},{"item":"cantonesedelight:shrimp"},{"item":"cantonesedelight:garlic"},{"item":"cantonesedelight:scallion"},{"item":"cantonesedelight:soy_sauce"},{"item":"cantonesedelight:salt"}],"water_requirement":1,"cooking_time":400,"servings":1,"crispy_rice":false,"result":{"id":"cantonesedelight:garlic_vermicelli_shrimp_claypot","count":1}}
  ```
- [clay_pot_cooking/hakka_stuffed_tofu_claypot.json](../common/src/main/resources/data/cantonesedelight/recipe/clay_pot_cooking/hakka_stuffed_tofu_claypot.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:tofu"},{"item":"cantonesedelight:minced_pork"},{"item":"cantonesedelight:scallion"},{"item":"cantonesedelight:salt"},{"item":"cantonesedelight:soy_sauce"}],"water_requirement":0,"cooking_time":400,"servings":1,"crispy_rice":false,"result":{"id":"cantonesedelight:hakka_stuffed_tofu_claypot","count":1}}
  ```
- [clay_pot_cooking/shrimp_congee.json](../common/src/main/resources/data/cantonesedelight/recipe/clay_pot_cooking/shrimp_congee.json)
  ```json
  {"ingredients":[{"item":"farmersdelight:rice"},{"item":"cantonesedelight:shrimp"},{"item":"cantonesedelight:ginger"},{"item":"cantonesedelight:scallion"},{"item":"cantonesedelight:salt"}],"water_requirement":3,"cooking_time":600,"servings":3,"crispy_rice":false,"result":{"id":"cantonesedelight:shrimp_congee","count":1}}
  ```
- [clay_pot_cooking/sizzling_chicken_claypot.json](../common/src/main/resources/data/cantonesedelight/recipe/clay_pot_cooking/sizzling_chicken_claypot.json)
  ```json
  {"ingredients":[{"item":"minecraft:chicken"},{"item":"cantonesedelight:scallion"},{"item":"cantonesedelight:ginger"},{"item":"cantonesedelight:garlic"},{"item":"cantonesedelight:soy_sauce"},{"item":"minecraft:sugar"},{"item":"cantonesedelight:salt"},{"item":"cantonesedelight:oyster_sauce"}],"water_requirement":0,"cooking_time":400,"servings":1,"crispy_rice":false,"result":{"id":"cantonesedelight:sizzling_chicken_claypot","count":1}}
  ```

### cantonesedelight:fermenting（2）

- [fermenting/fermented_bean_curd.json](../common/src/main/resources/data/cantonesedelight/recipe/fermenting/fermented_bean_curd.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:tofu"},{"item":"cantonesedelight:salt"}],"water":0,"fermentation_time":72000,"result":{"id":"cantonesedelight:fermented_bean_curd","count":4}}
  ```
- [fermenting/soy_sauce.json](../common/src/main/resources/data/cantonesedelight/recipe/fermenting/soy_sauce.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:soy_sauce_mash"}],"water":1,"fermentation_time":120000,"result":{"id":"cantonesedelight:soy_sauce","count":8}}
  ```

### cantonesedelight:oil_pressing（3）

- [oil_pressing/melon_seeds.json](../common/src/main/resources/data/cantonesedelight/recipe/oil_pressing/melon_seeds.json)
  ```json
  {"ingredient":{"item":"minecraft:melon_seeds"},"ingredient_count":8,"processing_time":100,"oil_result":{"id":"cantonesedelight:cooking_oil","count":1}}
  ```
- [oil_pressing/pumpkin_seeds.json](../common/src/main/resources/data/cantonesedelight/recipe/oil_pressing/pumpkin_seeds.json)
  ```json
  {"ingredient":{"item":"minecraft:pumpkin_seeds"},"ingredient_count":8,"processing_time":100,"oil_result":{"id":"cantonesedelight:cooking_oil","count":1}}
  ```
- [oil_pressing/soybean.json](../common/src/main/resources/data/cantonesedelight/recipe/oil_pressing/soybean.json)
  ```json
  {"ingredient":{"item":"cantonesedelight:soybean"},"ingredient_count":4,"processing_time":100,"oil_result":{"id":"cantonesedelight:cooking_oil","count":1},"byproduct":{"id":"cantonesedelight:soybean_meal","count":2}}
  ```

### cantonesedelight:roasting（4）

- [roasting/char_siu.json](../common/src/main/resources/data/cantonesedelight/recipe/roasting/char_siu.json)
  ```json
  {"ingredient":{"item":"cantonesedelight:raw_char_siu"},"result":{"id":"cantonesedelight:char_siu","count":1},"cooking_time":1200}
  ```
- [roasting/crispy_roast_pork.json](../common/src/main/resources/data/cantonesedelight/recipe/roasting/crispy_roast_pork.json)
  ```json
  {"ingredient":{"item":"cantonesedelight:raw_crispy_roast_pork"},"result":{"id":"cantonesedelight:crispy_roast_pork","count":1},"cooking_time":1200}
  ```
- [roasting/roast_chicken.json](../common/src/main/resources/data/cantonesedelight/recipe/roasting/roast_chicken.json)
  ```json
  {"ingredient":{"item":"cantonesedelight:raw_roast_chicken"},"result":{"id":"cantonesedelight:roast_chicken","count":1},"cooking_time":1200}
  ```
- [roasting/roast_goose.json](../common/src/main/resources/data/cantonesedelight/recipe/roasting/roast_goose.json)
  ```json
  {"ingredient":{"item":"cantonesedelight:raw_roast_goose"},"result":{"id":"cantonesedelight:roast_goose","count":1},"cooking_time":1200}
  ```

### cantonesedelight:steaming（4）

- [steaming/steamed_egg_custard.json](../common/src/main/resources/data/cantonesedelight/recipe/steaming/steamed_egg_custard.json)
  ```json
  {"ingredients":[{"item":"minecraft:egg"},{"water_bottle":true},{"item":"cantonesedelight:salt"}],"cooking_time":600,"result":{"id":"cantonesedelight:steamed_egg_custard","count":1}}
  ```
- [steaming/steamed_garlic_vermicelli_shrimp.json](../common/src/main/resources/data/cantonesedelight/recipe/steaming/steamed_garlic_vermicelli_shrimp.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:shrimp"},{"item":"cantonesedelight:vermicelli"},{"item":"cantonesedelight:garlic"},{"item":"cantonesedelight:scallion"},{"item":"cantonesedelight:soy_sauce"},{"item":"cantonesedelight:oyster_sauce"}],"cooking_time":900,"result":{"id":"cantonesedelight:steamed_garlic_vermicelli_shrimp","count":1}}
  ```
- [steaming/steamed_sea_bass.json](../common/src/main/resources/data/cantonesedelight/recipe/steaming/steamed_sea_bass.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:sea_bass"},{"item":"cantonesedelight:ginger"},{"item":"cantonesedelight:scallion"},{"item":"cantonesedelight:soy_sauce"}],"cooking_time":800,"result":{"id":"cantonesedelight:steamed_sea_bass","count":1}}
  ```
- [steaming/stuffed_bell_pepper.json](../common/src/main/resources/data/cantonesedelight/recipe/steaming/stuffed_bell_pepper.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:bell_pepper"},{"item":"cantonesedelight:minced_pork"},{"item":"cantonesedelight:soy_sauce"},{"item":"cantonesedelight:oyster_sauce"}],"cooking_time":700,"result":{"id":"cantonesedelight:stuffed_bell_pepper","count":1}}
  ```

### cantonesedelight:wok_cooking（8）

- [wok_cooking/beef_chow_fun.json](../common/src/main/resources/data/cantonesedelight/recipe/wok_cooking/beef_chow_fun.json)
  ```json
  {"stage_one":[{"item":"minecraft:beef"}],"stage_two":[{"item":"cantonesedelight:rice_noodles"},{"item":"cantonesedelight:scallion"},{"item":"cantonesedelight:bean_sprouts"},{"item":"cantonesedelight:soy_sauce"},{"item":"cantonesedelight:salt"},{"item":"minecraft:sugar"}],"result":{"id":"cantonesedelight:beef_chow_fun","count":1}}
  ```
- [wok_cooking/fermented_bean_curd_water_spinach.json](../common/src/main/resources/data/cantonesedelight/recipe/wok_cooking/fermented_bean_curd_water_spinach.json)
  ```json
  {"stage_one":[{"item":"cantonesedelight:water_spinach"},{"item":"cantonesedelight:garlic"}],"stage_two":[{"item":"cantonesedelight:fermented_bean_curd"}],"result":{"id":"cantonesedelight:fermented_bean_curd_water_spinach","count":1}}
  ```
- [wok_cooking/ginger_scallion_beef.json](../common/src/main/resources/data/cantonesedelight/recipe/wok_cooking/ginger_scallion_beef.json)
  ```json
  {"stage_one":[{"item":"minecraft:beef"}],"stage_two":[{"item":"cantonesedelight:scallion"},{"item":"cantonesedelight:ginger"},{"item":"cantonesedelight:soy_sauce"},{"item":"cantonesedelight:oyster_sauce"},{"item":"cantonesedelight:salt"}],"result":{"id":"cantonesedelight:ginger_scallion_beef","count":1}}
  ```
- [wok_cooking/pineapple_sweet_and_sour_pork.json](../common/src/main/resources/data/cantonesedelight/recipe/wok_cooking/pineapple_sweet_and_sour_pork.json)
  ```json
  {"stage_one":[{"item":"minecraft:porkchop"},{"item":"minecraft:egg"},{"item":"cantonesedelight:starch"}],"stage_two":[{"item":"cantonesedelight:pineapple"},{"item":"cantonesedelight:bell_pepper"},{"item":"cantonesedelight:salt"},{"item":"minecraft:sugar"},{"item":"cantonesedelight:white_vinegar"},{"item":"farmersdelight:tomato_sauce"}],"result":{"id":"cantonesedelight:pineapple_sweet_and_sour_pork","count":1}}
  ```
- [wok_cooking/shrimp_paste_water_spinach.json](../common/src/main/resources/data/cantonesedelight/recipe/wok_cooking/shrimp_paste_water_spinach.json)
  ```json
  {"stage_one":[{"item":"cantonesedelight:water_spinach"},{"item":"cantonesedelight:garlic"}],"stage_two":[{"item":"cantonesedelight:shrimp_paste"}],"result":{"id":"cantonesedelight:shrimp_paste_water_spinach","count":1}}
  ```
- [wok_cooking/shrimp_scrambled_eggs.json](../common/src/main/resources/data/cantonesedelight/recipe/wok_cooking/shrimp_scrambled_eggs.json)
  ```json
  {"stage_one":[{"item":"cantonesedelight:peeled_shrimp"}],"stage_two":[{"item":"minecraft:egg"},{"item":"cantonesedelight:scallion"},{"item":"cantonesedelight:salt"}],"result":{"id":"cantonesedelight:shrimp_scrambled_eggs","count":1}}
  ```
- [wok_cooking/soy_sauce_fried_noodles.json](../common/src/main/resources/data/cantonesedelight/recipe/wok_cooking/soy_sauce_fried_noodles.json)
  ```json
  {"stage_one":[{"item":"farmersdelight:raw_pasta"},{"item":"farmersdelight:onion"},{"item":"cantonesedelight:bean_sprouts"}],"stage_two":[{"item":"cantonesedelight:scallion"},{"item":"cantonesedelight:soy_sauce"},{"item":"cantonesedelight:oyster_sauce"}],"result":{"id":"cantonesedelight:soy_sauce_fried_noodles","count":1}}
  ```
- [wok_cooking/soy_sauce_shrimp.json](../common/src/main/resources/data/cantonesedelight/recipe/wok_cooking/soy_sauce_shrimp.json)
  ```json
  {"stage_one":[{"item":"cantonesedelight:shrimp"}],"stage_two":[{"item":"cantonesedelight:scallion"},{"item":"cantonesedelight:ginger"},{"item":"cantonesedelight:garlic"},{"item":"cantonesedelight:soy_sauce"},{"item":"minecraft:sugar"},{"item":"cantonesedelight:oyster_sauce"}],"result":{"id":"cantonesedelight:soy_sauce_shrimp","count":1}}
  ```

### farmersdelight:cooking（5）

- [cooking/rice_noodles.json](../common/src/main/resources/data/cantonesedelight/recipe/cooking/rice_noodles.json)
  ```json
  {"ingredients":[{"item":"farmersdelight:rice"},{"item":"minecraft:water_bucket"}],"result":{"id":"cantonesedelight:rice_noodles","count":1},"cookingtime":200,"experience":0.1}
  ```
- [cooking/salt.json](../common/src/main/resources/data/cantonesedelight/recipe/cooking/salt.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:seawater_bottle"}],"result":{"id":"cantonesedelight:salt","count":2},"cookingtime":100,"experience":0.1}
  ```
- [cooking/soy_milk.json](../common/src/main/resources/data/cantonesedelight/recipe/cooking/soy_milk.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:soybean"},{"item":"minecraft:water_bucket"}],"result":{"id":"cantonesedelight:soy_milk","count":1},"cookingtime":200,"experience":0.1,"container":{"id":"minecraft:glass_bottle","count":1}}
  ```
- [cooking/tofu.json](../common/src/main/resources/data/cantonesedelight/recipe/cooking/tofu.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:soy_milk"}],"result":{"id":"cantonesedelight:tofu","count":1},"cookingtime":200,"experience":0.1}
  ```
- [cooking/vermicelli.json](../common/src/main/resources/data/cantonesedelight/recipe/cooking/vermicelli.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:starch"},{"item":"minecraft:water_bucket"}],"result":{"id":"cantonesedelight:vermicelli","count":1},"cookingtime":200,"experience":0.1}
  ```

### farmersdelight:cutting（8）

- [cutting/bacon.json](../common/src/main/resources/data/cantonesedelight/recipe/cutting/bacon.json)
  ```json
  {"ingredients":[{"item":"farmersdelight:bacon"}],"tool":{"tag":"c:tools/knife"},"result":[{"item":{"id":"cantonesedelight:minced_pork","count":2}}]}
  ```
- [cutting/char_siu.json](../common/src/main/resources/data/cantonesedelight/recipe/cutting/char_siu.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:char_siu"}],"tool":{"tag":"c:tools/knife"},"result":[{"item":{"id":"cantonesedelight:char_siu_portion","count":3}}]}
  ```
- [cutting/crispy_roast_pork.json](../common/src/main/resources/data/cantonesedelight/recipe/cutting/crispy_roast_pork.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:crispy_roast_pork"}],"tool":{"tag":"c:tools/knife"},"result":[{"item":{"id":"cantonesedelight:crispy_roast_pork_portion","count":3}}]}
  ```
- [cutting/peeled_shrimp.json](../common/src/main/resources/data/cantonesedelight/recipe/cutting/peeled_shrimp.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:shrimp"}],"tool":{"tag":"c:tools/knife"},"result":[{"item":{"id":"cantonesedelight:peeled_shrimp","count":1}}]}
  ```
- [cutting/raw_goose.json](../common/src/main/resources/data/cantonesedelight/recipe/cutting/raw_goose.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:raw_goose"}],"tool":{"tag":"c:tools/knife"},"result":[{"item":{"id":"cantonesedelight:raw_goose_meat","count":3}}]}
  ```
- [cutting/roast_chicken.json](../common/src/main/resources/data/cantonesedelight/recipe/cutting/roast_chicken.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:roast_chicken"}],"tool":{"tag":"c:tools/knife"},"result":[{"item":{"id":"cantonesedelight:roast_chicken_portion","count":3}}]}
  ```
- [cutting/roast_goose.json](../common/src/main/resources/data/cantonesedelight/recipe/cutting/roast_goose.json)
  ```json
  {"ingredients":[{"item":"cantonesedelight:roast_goose"}],"tool":{"tag":"c:tools/knife"},"result":[{"item":{"id":"cantonesedelight:roast_goose_portion","count":3}}]}
  ```
- [cutting/starch.json](../common/src/main/resources/data/cantonesedelight/recipe/cutting/starch.json)
  ```json
  {"ingredients":[{"item":"minecraft:potato"}],"tool":{"tag":"c:tools/knife"},"result":[{"item":{"id":"cantonesedelight:starch","count":1}}]}
  ```

### minecraft:campfire_cooking（1）

- [campfire_cooking/cooked_goose_meat.json](../common/src/main/resources/data/cantonesedelight/recipe/campfire_cooking/cooked_goose_meat.json)
  ```json
  {"category":"food","ingredient":{"item":"cantonesedelight:raw_goose_meat"},"result":{"id":"cantonesedelight:cooked_goose_meat","count":1},"experience":0.35,"cookingtime":600}
  ```

### minecraft:crafting_shaped（8）

- [crafting/clay_pot.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/clay_pot.json)
  ```json
  {"pattern":["B B","B B","BBB"],"key":{"B":{"item":"minecraft:brick"}},"result":{"id":"cantonesedelight:clay_pot","count":1}}
  ```
- [crafting/fermentation_crock.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/fermentation_crock.json)
  ```json
  {"category":"misc","pattern":["T T","T T","TTT"],"key":{"T":{"item":"minecraft:terracotta"}},"result":{"id":"cantonesedelight:fermentation_crock","count":1}}
  ```
- [crafting/grocery_shelf.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/grocery_shelf.json)
  ```json
  {"pattern":["PPP","S S","PPP"],"key":{"P":{"tag":"minecraft:planks"},"S":{"item":"minecraft:stick"}},"result":{"id":"cantonesedelight:grocery_shelf","count":1}}
  ```
- [crafting/manual_oil_press.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/manual_oil_press.json)
  ```json
  {"category":"misc","pattern":["ISI","PBP","PPP"],"key":{"I":{"item":"minecraft:iron_ingot"},"S":{"item":"minecraft:stick"},"P":{"tag":"minecraft:planks"},"B":{"item":"minecraft:barrel"}},"result":{"id":"cantonesedelight:manual_oil_press","count":1}}
  ```
- [crafting/roasting_oven.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/roasting_oven.json)
  ```json
  {"pattern":["BBB","IFI","BBB"],"key":{"B":{"item":"minecraft:bricks"},"I":{"item":"minecraft:iron_bars"},"F":{"item":"minecraft:furnace"}},"result":{"id":"cantonesedelight:roasting_oven","count":1}}
  ```
- [crafting/steamer.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/steamer.json)
  ```json
  {"pattern":["BSB","B B","BSB"],"key":{"B":{"item":"minecraft:bamboo"},"S":{"item":"minecraft:string"}},"result":{"id":"cantonesedelight:steamer","count":1}}
  ```
- [crafting/wok_spatula.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/wok_spatula.json)
  ```json
  {"pattern":[" I "," S "," S "],"key":{"I":{"item":"minecraft:iron_ingot"},"S":{"item":"minecraft:stick"}},"result":{"id":"cantonesedelight:wok_spatula","count":1}}
  ```
- [crafting/wok.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/wok.json)
  ```json
  {"pattern":["I I","IIS","III"],"key":{"I":{"item":"minecraft:iron_ingot"},"S":{"item":"minecraft:stick"}},"result":{"id":"cantonesedelight:wok","count":1}}
  ```

### minecraft:crafting_shapeless（6）

- [crafting/raw_cantonese_sausage.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/raw_cantonese_sausage.json)
  ```json
  {"category":"misc","ingredients":[{"item":"cantonesedelight:minced_pork"},{"item":"minecraft:sugar"},{"item":"cantonesedelight:salt"}],"result":{"id":"cantonesedelight:raw_cantonese_sausage","count":1}}
  ```
- [crafting/raw_char_siu.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/raw_char_siu.json)
  ```json
  {"category":"misc","ingredients":[{"item":"minecraft:porkchop"},{"item":"cantonesedelight:five_spice_powder"},{"item":"minecraft:sugar"},{"item":"cantonesedelight:salt"},{"item":"cantonesedelight:soy_sauce"},{"item":"cantonesedelight:oyster_sauce"},{"item":"cantonesedelight:fermented_bean_curd"},{"item":"cantonesedelight:maltose"}],"result":{"id":"cantonesedelight:raw_char_siu","count":1}}
  ```
- [crafting/raw_crispy_roast_pork.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/raw_crispy_roast_pork.json)
  ```json
  {"category":"misc","ingredients":[{"item":"minecraft:porkchop"},{"item":"cantonesedelight:five_spice_powder"},{"item":"minecraft:sugar"},{"item":"cantonesedelight:salt"},{"item":"cantonesedelight:soy_sauce"},{"item":"cantonesedelight:oyster_sauce"},{"item":"cantonesedelight:white_vinegar"}],"result":{"id":"cantonesedelight:raw_crispy_roast_pork","count":1}}
  ```
- [crafting/raw_roast_chicken.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/raw_roast_chicken.json)
  ```json
  {"category":"misc","ingredients":[{"item":"minecraft:chicken"},{"item":"cantonesedelight:five_spice_powder"},{"item":"minecraft:sugar"},{"item":"cantonesedelight:salt"},{"item":"cantonesedelight:soy_sauce"},{"item":"cantonesedelight:oyster_sauce"},{"item":"cantonesedelight:maltose"}],"result":{"id":"cantonesedelight:raw_roast_chicken","count":1}}
  ```
- [crafting/raw_roast_goose.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/raw_roast_goose.json)
  ```json
  {"category":"misc","ingredients":[{"item":"cantonesedelight:raw_goose"},{"item":"cantonesedelight:five_spice_powder"},{"item":"minecraft:sugar"},{"item":"cantonesedelight:salt"},{"item":"cantonesedelight:soy_sauce"},{"item":"cantonesedelight:oyster_sauce"},{"item":"cantonesedelight:maltose"},{"item":"cantonesedelight:white_vinegar"}],"result":{"id":"cantonesedelight:raw_roast_goose","count":1}}
  ```
- [crafting/soy_sauce_mash.json](../common/src/main/resources/data/cantonesedelight/recipe/crafting/soy_sauce_mash.json)
  ```json
  {"category":"misc","ingredients":[{"item":"cantonesedelight:soybean"},{"item":"minecraft:wheat"},{"item":"cantonesedelight:salt"}],"result":{"id":"cantonesedelight:soy_sauce_mash","count":1}}
  ```

### minecraft:smelting（2）

- [smelting/cooked_goose_meat.json](../common/src/main/resources/data/cantonesedelight/recipe/smelting/cooked_goose_meat.json)
  ```json
  {"category":"food","ingredient":{"item":"cantonesedelight:raw_goose_meat"},"result":{"id":"cantonesedelight:cooked_goose_meat","count":1},"experience":0.35,"cookingtime":200}
  ```
- [smelting/salt.json](../common/src/main/resources/data/cantonesedelight/recipe/smelting/salt.json)
  ```json
  {"category":"misc","ingredient":{"item":"cantonesedelight:seawater_bottle"},"result":{"id":"cantonesedelight:salt","count":1},"experience":0.1,"cookingtime":200}
  ```

### minecraft:smoking（1）

- [smoking/cooked_goose_meat.json](../common/src/main/resources/data/cantonesedelight/recipe/smoking/cooked_goose_meat.json)
  ```json
  {"category":"food","ingredient":{"item":"cantonesedelight:raw_goose_meat"},"result":{"id":"cantonesedelight:cooked_goose_meat","count":1},"experience":0.35,"cookingtime":100}
  ```

## 附录 C · 声音逐事件听审表

声音条目相对于 A/sounds，省略命名空间和 .ogg。每项处于待人工签认状态。中文来自 zh_cn 对应字幕键。

| 事件 | 简中字幕 | 声音变体 | 人工结论 |
|---|---|---|---|
| `block.wok.sizzle` | 炒锅滋滋作响 | wok/sizzle_1、wok/sizzle_2、wok/sizzle_3 | 待签认 |
| `block.wok.stir` | 锅铲翻炒 | wok/stir_1、wok/stir_2、wok/stir_3 | 待签认 |
| `block.wok.stage_ready` | 炒锅等待翻炒 | wok/stage_ready | 待签认 |
| `block.wok.dish_ready` | 菜肴完成 | wok/dish_ready | 待签认 |
| `block.wok.overcook` | 菜肴过火冒烟 | wok/overcook_1、wok/overcook_2 | 待签认 |
| `block.wok.burnt` | 菜肴烧焦 | wok/burnt | 待签认 |
| `entity.grocer.work` | 杂货商整理货物 | grocer/work_1、grocer/work_2 | 待签认 |
| `entity.goose.ambient` | 鹅鸣叫 | goose/ambient_1、goose/ambient_2、goose/ambient_3 | 待签认 |
| `entity.goose.warning` | 鹅发出警告 | goose/warning_1、goose/warning_2 | 待签认 |
| `entity.goose.attack` | 鹅愤怒鸣叫 | goose/attack_1、goose/attack_2 | 待签认 |
| `entity.goose.hurt` | 鹅受伤 | goose/hurt_1、goose/hurt_2 | 待签认 |
| `entity.goose.death` | 鹅死亡 | goose/death | 待签认 |
