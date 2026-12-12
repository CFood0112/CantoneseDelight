# 阶段 4　双端一致性、资源与发布产物

> **历史审计快照说明（更新于 2026-12-12，基线 `09e1db9` / 交接 `8be4b37`）**：下文正文保留 2026-12-02 冻结前的原始取证快照，不直接篡改历史记录；文中以下结论与计数已被后续决策及批次 1 / 2 / 3A 更新（最新状态以 [ANTIGRAVITY_HANDOFF.md](../docs/ANTIGRAVITY_HANDOFF.md) 为准）：
> - **旧存档策略已变更**：文末“最终修复路线图”第 2 条所述的**方案 B**（旧多格蒸笼塔兼容与幂等迁移）已被负责人决策**方案 A** 覆盖——V1 未公开，不保留旧多格蒸笼塔读取/迁移，仅做当前单块格式异常 NBT 防护（见 [CODE_FREEZE_AUDIT.md](CODE_FREEZE_AUDIT.md)）。
> - **已完成修正（批次 1、2 已确认；批次 3A 已推送待复核）**：生产 Mixin 已由 9 个增至 **10 个**（新增 `PairedBlockBreakMixin`）；挂炉燃料契约、NeoForge 冻结鱼池保护、蒸笼/榨油器/挂炉库存自动化、榨油器仅限三种油料契约、食谱书日志去重与空目录迁出均已在批次 1–2 收口；海鲈鱼已迁至单数 `c:foods/raw_fish`，食谱书关闭按钮已补三语朗读键，`manual_oil_press_pressed.json` 已迁入 `tools/inputs/`，56 张无运行时采样 PNG 及三语各 2 个冗余 item 键已清理（当前三语各 **235 键**，资源为 158 模型 / 104 PNG / 23 OGG）。
> - **当前仍开放**：`CD-P2-24` 僵尸杂货商职业纹理缺失、`RB-02` 36 项物品图标 / 蒸笼定稿 / 12 组音效听审，以及默认严格构建依赖校验（批次 4）。

**结论。** 两端 75 个物品、20 个方块、58 条内置配方均逐 ID 对上。两份 release JAR 结构校验通过。发现一处实际缺图：成年杂货商僵尸化后的职业覆盖层，两包皆缺。它影响客户端显示，列 P2。发布流水线仍有一项阻断：默认 Gradle 严格依赖校验。游戏机制另有回合 2 的两条条件性 P0，不能凭 JAR 校验通过解除。

## 审计依据

- 2026-12-02，按用户允许的“检查最新 release JAR”方式执行。对工作区 `fabric/build/libs/`、`neoforge/build/libs/` 的普通 JAR 使用 `jar tf`、ZIP 中央目录与 CRC 检查。两包 SHA-256 分别与 01 隔离全量构建的新产物相同。重新读取 01 隔离副本的三模块对应源码资源与当前磁盘比较，当前文件未发现内容差异。本轮没有重新编译或登录游戏。
- 重新读取阶段 3 两台独立服务端的实际导出 `%TEMP%/cd-gameplay-1796167651383/project/<loader>/run/gate140-audit/gate140-runtime.json`，保留列表顺序做整份结构比较，只有 platform 字段不同。原始成功行分别见该临时目录的 `r3-fabric.log:1043` 与 `r3-neoforge.log:1034`。探针核查的注册项、配方引用、食品数值见 `Q/Gate140Audit.java:38–80`；菜谱条目和显示内容见 `Q/Gate131Audit.java:40–67`。
- 本轮实际执行 `tools/Verify-ReleaseJars.ps1`、`node tools/Verify-ModelInteractions.cjs` 均通过。另用 Python 标准库逐条解析 ZIP、JSON、模型父子和纹理引用，用 Pillow 校验全部 PNG。用本机 MC 1.21.1 的 `javap -p -c -l` 及职业图层的常量池查验动态路径。下列客户端场景有代码和资源证据，未声称亲眼看到紫黑纹理；第三方燃料、管道、冻结池也没有装包复测。
- 本文路径前缀相对仓库根。**J** = `common/src/main/java/dev/cfood/cantonesedelight`，**Q** = `common/src/audit/java/dev/cfood/cantonesedelight/audit`，**A** = `common/src/main/resources/assets/cantonesedelight`，**D** = `common/src/main/resources/data`，**F** = `fabric/src/main/java/dev/cfood/cantonesedelight/fabric`，**N** = `neoforge/src/main/java/dev/cfood/cantonesedelight/neoforge`。MC 类行号为本地 1.21.1 命名 JAR 的行号表。已知 RB-02 图标和音效听审未重复列为问题。

## 功能、配置与事件对账

| 项 | 共同结果或实际差别 | 定性、场景与处置 |
|---|---|---|
| 注册 | 两端 Item 75、Block 20、BlockEntity 7、Entity 1、职业 1、POI 1、菜单 3、自定义配方类型/序列化器各 6。共用 `J/CantoneseDelight.java:17–28`。鹅是实体；杂货商是原版村民职业；货架是 POI。 | ID 集无单端缺失。实际类型列于附录。 |
| 附魔、效果、配置、指令 | 生产源码和数据目录均未找到自注册附魔、状态效果、命令或加载器专属玩家配置。使用既有原版效果及 FD 的 nourishment、comfort，见 `J/item/DelightFoodItem.java:12–21`、`J/registry/ModItems.java:49–52`。两端导出的 42 个可食用物品数值记录相同。 | 默认参数同源。例：炒锅每瓶 4、每批 1、上限 8，时间 160/160/300/200 tick；蒸笼水量 7200，水桶/水瓶 3600/1200；榨油每批至多 5 瓶；腊肠干燥 48000 tick。见 `J/block/entity/WokParameters.java:4–10`、`J/block/entity/SteamerWater.java:9–11`、`J/block/entity/ManualOilPressBlockEntity.java:20`、`J/block/entity/HangingCantoneseSausageBlockEntity.java:14`。 |
| 世界、实体、交易、菜单 | 六种野生作物按生物群系 Tag 插入放置特征；鹅生成权重 6、群体 2–4；杂货商的 POI、报价及职业等级配置共用。三个服务端菜单与客户端屏幕均配对。 | 无单端缺项。见 `J/world/NaturalAcquisition.java:12–18`、`J/world/GooseSpawning.java:17–24`、`J/registry/ModEntities.java:12–14`、`J/registry/ModVillagers.java:16–32`、`J/world/GrocerTrades.java:27–40`、`J/registry/ModMenus.java:10–13`。 |
| 客户端生命周期 | Fabric 客户端入口注册鹅 renderer、压柄和轴模型、BER、三屏；NeoForge 用 Dist.CLIENT 的模型、渲染器和菜单事件。见 `F/CantoneseDelightFabricClient.java:6–10`、`J/client/ClientSetup.java:7–12`、`N/CantoneseDelightNeoForgeClient.java:9–23`。 | 合理的加载器差异，同一行为有两种接入点。 |
| 堆肥 | 两端公共 SETUP 都按 0.65F 写入 soybean_meal，NeoForge 另带一份只含该 ID、chance=0.65 的数据映射。见 `J/CantoneseDelight.java:26`、`neoforge/src/main/resources/data/neoforge/data_maps/item/compostables.json:2–4`。 | 合理的平台能力。默认同物同概率；NeoForge 有数据包覆盖入口。 |
| 挂炉燃料 | Fabric 按 Item 查 FuelRegistry，NeoForge 按实际 ItemStack 查 SMELTING 燃时，两端余物分别交给平台钩子。见 `F/CantoneseDelightFabric.java:9`、`N/CantoneseDelightNeoForge.java:9`、`J/recipe/RoastingFuel.java:8–12`。 | **P2 条件性行为差异**。单人或联机加载同物品按组件赋不同燃时的扩展时，Fabric 此入口看不到组件。最小修复是确定共同燃料语义，提供等价的栈级查询或明确限制，并用同 ID 两种组件回归。 |
| 钓鱼加载／重载 | Fabric 改 builder，NeoForge 在 LOWEST 修改已构造池，两者共用鱼池识别、去重、虾/鲈鱼权重各 10。NeoForge 对已冻结的目标池显式抛异常。见 `F/CantoneseDelightFabric.java:11–20`、`N/FishingLootEvents.java:12–19`、`J/world/FishingCandidates.java:12–32`。 | 接入点合理，**P2 联动差异**。独立服重载时若第三方更早冻结目标池，NeoForge 进入异常分支。最小修复是改在可写阶段追加，或保留冻结的原表、每次重载给一次诊断。默认服未触发。 |
| 库存自动化 | Fabric 对蒸笼、挂炉、榨油器提供默认库存包装；NeoForge 没有为这些 BE 注册 IItemHandler。普通漏斗的 Container 路径需另看，炒锅、砂煲、发酵坛、腊肠也没有公共库存。 | **疑似漏同步，已确认接口行为不等**。独立服扩展通过 Fabric 无方向存储访问锁定蒸笼时可破坏物品守恒（既有 P0-01）；榨油器/挂炉的模拟或回滚另有 P2-03。见 `J/block/entity/SteamerBlockEntity.java:88–103`、`J/block/entity/RoastingOvenBlockEntity.java:78–95`、`J/block/entity/ManualOilPressBlockEntity.java:102–115`，固定库适配器见 `audit/02-gameplay-concurrency.md:25–32`、`audit/02-gameplay-concurrency.md:49`。按机器统一含无方向在内的公开契约，蒸笼改私有菜单适配器。 |

### Mixin 与访问放宽

两包各含 `common/src/main/resources/cantonesedelight.mixins.json:2–6` 的同九类。公共生产源码只有一套；Fabric 静态映射、NeoForge Mojang 名称。按类核对如下。

| 声明 | 注入、取消条件、作用；双端结论 |
|---|---|
| `J/mixin/VillagerTradesMixin.java:13–15`、`J/mixin/GrocerTradesMixin.java:12–14` | 同为 AbstractVillager.getOffers RETURN，均不取消。前者对 Villager 调获取途径报价维护，后者对 Villager 调杂货商职业报价补全，各自 helper 判职业及逻辑端。Fabric method_8264。 |
| `J/mixin/VillageFarmTemplateMixin.java:14–18` | SinglePoolElement.getSettings RETURN；读取 @Shadow template，对 minecraft 村庄且路径含 farm 的模板追加处理器，无取消。Fabric method_16616。 |
| `J/mixin/BottleItemMixin.java:18–26` | turnBottleIntoItem 的可取消 HEAD。filled 为药水、命中方块并满足已加载的海洋水源条件才替代返回；其他分支继续原版。两端同用 `J/world/Seawater.java:10–13`。Fabric method_7725。 |
| `J/mixin/SaltFurnaceMixin.java:21–44` | serverTick HEAD 记录指定熔炉/海水瓶/盐配方，RETURN 确认入料减一且成盐加一后返瓶。无取消。Fabric method_31651。 |
| `J/mixin/PoiTypesInvoker.java:10–14` | 调用 registerBlockStates；Fabric method_43990。 |
| `J/mixin/LootPoolAccess.java:11–14`、`J/mixin/LootTableAccess.java:9–12`、`J/mixin/LootItemAccess.java:9–12` | 分别访问 entries（含 @Mutable 写）、pools、item；Fabric 字段 field_953、field_943、field_987。Accessor 本身无端差；上层钓鱼事件的写入时机差异见上表。 |

没有 @Overwrite、@Redirect，也没有某端单独放宽的成员。两端均未声明或携带自有 AT、AW、独立 refmap。Fabric MANIFEST 标明静态 Mixin remap。01 的 `{1}(Ljava/lang/String;)V` 来自 Architectury NeoForge 13.0.11 的 `dev/architectury/mixin/forge/MixinMinecraft.java:38`；固定依赖见 `gradle/verification-metadata.xml:460`。

## 资源与数据路径

| 从什么入口查 | 本次查到的结果 |
|---|---|
| 注册 ID → 资源 | 20/20 方块有同名 blockstate 和 block loot，75/75 物品有同名 item model，1/1 自有实体有实体掉落表。BlockItem 只在物品注册集中计一次；BE、职业、POI、菜单不要求独立 item model。MC 1.21.1 两包采用 `loot_table/` 与 `recipe/` 单数目录。 |
| Blockstate → 模型 → 纹理 | 20 份 blockstate 共 142 个 variant，包括 6 种种植作物的 48 个下半与 48 个上半、6 种野生作物各两半、挂炉 16 个朝向/上下/明暗组合。忽略某些属性是允许的，例如蒸笼模型按 covered 选，steaming 控制表现。以注册物品、方块变体和代码注册 BER 零件为根，157 个模型中有 156 个可达。沿父模型合并材质后，检查 65,082 个面纹理引用（含继承重复计数），无未绑定变量；5 个外部直接模型/纹理目标在本机 MC client JAR 均存在。160 张 PNG 均通过 Pillow 校验。动态职业纹理另见下方 P2。 |
| 配方、掉落与世界生成 | 58 条配方两端运行导出逐项相同。核对自有物品、序列化器 ID，21 张掉落表内自有物品/方块名均已注册。22 道菜按炒锅 8、砂煲 6、蒸笼 4、挂炉 4 与正式菜谱书对账。6 份 placed feature 对应 6 份 configured feature；各自野生方块、群系 Tag 和注册入口可追踪，7 份自有群系 Tag 中的原版群系/标签路径均在 MC 数据中解析。证据 `Q/Gate140Audit.java:44–55`、`Q/Gate131Audit.java:40–67`、`J/world/NaturalAcquisition.java:12–18`、`D/cantonesedelight/worldgen/configured_feature/wild_soybeans.json:7–14`。 |
| Tag、音频 | 共 18 个 Tag 文件（c 3、minecraft 5、本模组 10）；本模组命名空间的成员按 Item/Block/POI 对照。12 个声音事件、12 套字幕键、23 个实际 OGG 全部有引用，另有一份 CREDITS.txt。见 `J/registry/ModSounds.java:10–16`、`A/sounds.json:1`。 |
| JSON | 每包各 292 份 JSON，逐条解析并检查重复对象键，通过。对应 assets/data 共同的 474 个文件逐字节相同，NeoForge 只多堆肥 data map。 |

### P2　两端缺少僵尸杂货商职业纹理

- **证据与场景。** `J/registry/ModVillagers.java:20` 注册 grocer。单人或联机，成年杂货商在允许转化的难度下被僵尸感染，原版 `Zombie.java:435–450` 将 VillagerData 复制给 ZombieVillager。`ZombieVillagerRenderer.java:14–20` 选择 zombie_villager 图层，`VillagerProfessionLayer.java:68–81` 按职业命名空间和类型拼纹理路径。两包都只提供 `A/textures/entity/villager/profession/grocer.png`，缺 `assets/cantonesedelight/textures/entity/zombie_villager/profession/grocer.png`。这是原版代码动态拼出的资源路径，普通 JSON 引用检查无法发现。没有观察到服务端崩溃。
- **最小修复。** 添加适配僵尸村民模型 UV 的职业覆盖纹理。两端客户端分别检查成年正常杂货商、僵尸化、治愈三种状态；以客户端资源加载日志及职业层实际显示为验收。

### P3　发布包中的孤立资源

| 实际消费者 | 单人客户端加载默认资源包时的证据 | 最小修复 |
|---|---|---|
| 1 个模型仅供开发工具消费 | `A/models/block/manual_oil_press_pressed.json:1` 不在运行时引用图内。实际方块使用 `A/blockstates/manual_oil_press.json:3–8` 的 body；BER 按 `J/client/ManualOilPressRenderer.java:14–15` 注册 handle/shaft。几何端点脚本确实读取 pressed 模型，见 `tools/Verify-ModelInteractions.cjs:2–14`、`tools/Sync-ModelInteractions.cjs:43–47`。 | 将端点样本移入工具输入目录并更新脚本，或发布时精确排除这一文件，保留源文件供断言使用。 |
| 51 张无当前运行时材质引用的 PNG | `textures/block/{bell_pepper,garlic,ginger,scallion,soybean,water_spinach}_stage{0..7}.png` 共 48 张，另有 block/oven_brick、block/steamer_lid_weave_dense、item/placeholder_spatula。追踪了模型、独立 BER 模型及两张动态实体贴图；例如同名大豆模型实际引用 vein/leaf，见 `A/models/block/soybean_stage0.json:2–6`；其余参照 `A/models/block/roasting_oven.json:4–8`、`A/models/block/steamer.json:4–9`、`A/models/item/wok_spatula.json:2–5`。 | 确认无对外资源包路径兼容承诺后，按引用清单从发布资源集排除，原稿可留美术目录。此处统计的是未使用文件，与正在显示的 RB-02 占位图分开。 |
| 5 张只出现在材质字典 | garlic_dry_tip、ginger_bud、ginger_dry_tip、ginger_vein、water_spinach_vein_v3 有材质声明；沿有效 face、粒子和物品图层回查没有实际采样。参见 `A/models/block/garlic_upper_proxy.json:7`、`A/models/block/ginger_upper_proxy.json:4`、`A/models/block/ginger_stage7.json:9`、`A/models/block/ginger_upper_proxy.json:9`、`A/models/block/water_spinach_stage7.json:5`。上半代理还会从成熟模型复制整个纹理字典，见 `tools/Sync-ModelInteractions.cjs:29`。 | 与美术核实后先收窄材质声明，再排除确认未采样的文件。勿直接删掉仍被字典声明的贴图，以免资源烘焙产生缺图警告。 |

这 56 张 PNG 加一份工具模型在 Fabric ZIP 中占未压缩数据 146,913 字节、压缩数据 46,313 字节（不含 ZIP 文件头）。不属于启动或打包阻断。

### Tag 规范与硬编码材料

- 当前包未找到旧 `forge:` 资源引用；通用输入使用 `c:`，原版、FD 和模组自有专用标签各保留自己的命名空间。**P3**：`D/c/tags/item/foods/raw_fishes.json:4` 将海鲈鱼贡献到旧复数名；锁定的 Fabric Convention Tags v2 `ConventionalItemTags.java:204–206,702` 与 NeoForge 21.1.265 `Tags.java:530–532` 均以 `c:foods/raw_fish` 为正式名，两个依赖的单数 JSON 当前都桥接旧名。单人或独立服用标准生鱼标签筛选时，现版本依赖此桥接。最小修复为直接贡献到单数标签，保留旧名时避免相互循环引用。
- 内置 58 条配方的 JSON 中，`tag` 字段为 8 次 `c:tools/knife` 和 2 次 `minecraft:planks`；另有按 ID 指定的原版竹、线、砖、铁锭、肉蛋、种子等。例见 `D/cantonesedelight/recipe/crafting/steamer.json:3–7`、`D/cantonesedelight/recipe/crafting/grocery_shelf.json:3–5`、`D/cantonesedelight/recipe/cutting/roast_goose.json:1`。这些 JSON 可由数据包替换，精确原料没有造成双端默认配方漂移。
- **P2 扩展边界**：独立服新增一条合法的第四种油料配方，`J/recipe/OilPressingRecipe.java:13–23` 接受通用 Ingredient，但 `J/block/entity/ManualOilPressBlockEntity.java:45–54,108–114` 先只放行大豆、南瓜籽、西瓜籽，无法仅凭新增配方投入第四种原料。两个加载器行为相同。V1 一瓶对应一份油的守恒约束已写入代码。若要开放数据包原料，最小修复为让输入过滤查询可匹配配方或专用 Tag，继续校验瓶数、成品及余料；若坚持三种原料，明确序列化器可用范围。
- 其余已核对的精确判定有明确用途：`J/block/entity/SteamerWater.java:9–16` 区分普通水瓶组件和容器余物；`J/mixin/SaltFurnaceMixin.java:24–29` 限定普通熔炉与指定盐配方；`J/world/FishingCandidates.java:14–20` 以鳕鱼/鲑鱼两项识别原版鱼池；`J/world/VillageFarmCrops.java:13–17` 仅替换原版村田四类作物；`J/world/GooseSpawning.java:19–23` 同用 DIRT 标签及沙/砾石/泥巴精确项；`J/block/DelightCropBlock.java:63` 单独允许空心菜在普通泥土存活。扩展地表、鱼池、作物时需有针对性的 Tag/匹配器。热源与海水已分别用热源、流体和群系 Tag，见 `J/block/entity/WokHeat.java:14–21`、`J/world/Seawater.java:10–13`。
- `D/cantonesedelight/tags/item/bottled_ingredients.json:3–10` 有七项且成员有效，在生产 Java／内置数据未找到消费该 Tag 的引用；有对应的可读标签名称。Tag 可供外部数据包查询，仅凭仓内无调用不能判定应删除。相邻的 cooking_ingredients 与 goose_food 均有实际代码消费者，见 `J/block/entity/FermentationCrockBlockEntity.java:24`、`J/entity/GooseEntity.java:30`。

## 本地化与发布卫生

| 项 | 证据、场景、处置 |
|---|---|
| 三种语言 | en_us、zh_cn、zh_hk 各 236 键，三者的键集完全相同，无重复键或空值。唯一使用 % 占位符的键是 cookbook.cantonesedelight.page，三者都是两个顺序相同的 %s；调用处 `J/client/CookbookScreen.java:105` 依次传当前页和总页数。检查了注册表描述名、声音字幕、运行食谱条目、动态类别名、机器槽位名与按钮，未发现已知生产界面缺键。 |
| P3 · 两个额外的 item 键 | 单人查看榨油器和发酵坛物品名，两者在 `J/registry/ModItems.java:53–54` 均是普通 BlockItem，原版 `BlockItem.java:179` 委托 Block 的描述名。三语各自第 159、168 行仍定义 item.cantonesedelight.manual_oil_press 和 item.cantonesedelight.fermentation_crock，见 `A/lang/en_us.json:158–159,167–168`、`A/lang/zh_cn.json:158–159,167–168`、`A/lang/zh_hk.json:158–159,167–168`。未找到生产入口使用这两个 item 键；确认无外部调用再同步移除或标记兼容别名。 |
| 两个杂货商名称 | `A/lang/en_us.json:120,122` 及两份中文的同位置分别提供简短和带命名空间的职业名键。原版 `Villager.java:770` 使用职业 path，NeoForge 21.1.265 userdev 的 `patches/net/minecraft/world/entity/npc/Villager.java.patch:16–19` 对非原版职业加入 namespace。两端资源包保留两键合理。 |
| P3 · 硬编码关闭按钮 | 单人打开菜谱书，`J/client/CookbookScreen.java:39` 唯一玩家界面 Component.literal 是“×”。视觉符号可保留，给朗读/辅助功能提供可翻译的“关闭”标签。 |
| 日志及遗留代码 | 三模块生产 Java 无 System.out.println/System.err 调试输出。INFO 只有公共初始化 `J/CantoneseDelight.java:29` 和找不到可识别鱼池时的加载提示 `J/world/FishingCandidates.java:32`，均非逐 tick。**P3**：单人或联机客户端使用缺配方的数据包反复开书时，`J/cookbook/FormalCookbookContent.java:39` 每次构建可重复记录异常；可按数据包加载周期、条目去重。 |
| 审计代码与作弊开关 | 未发现生产入口注册调试指令、环境变量作弊开关或按玩家身份绕过处理的分支。审计源集与元数据入口仅在 Gradle 项目属性 gate1Audit 开启时合入，见 `build.gradle:78–81,178–196`；本轮两包均没有审计类或入口。**P3**：无参 `J/cookbook/CookbookContent.java:34,41–43` 仍提供空旧目录，调用方为 `Q/Gate130Audit.java:28`、`Q/Gate130ClientAudit.java:54`，单人实际开书使用带上下文重载。清理旧夹具时一并迁出。炒锅 `J/block/entity/WokRuntime.java:19–26` 的覆盖 API 只有审计源码调用，未发现生产网络／指令可触发它。 |

## JAR 实测与冻结阻断

| 检查 | Fabric | NeoForge |
|---|---|---|
| 输入文件 | `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate13.1.jar` | `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate13.1.jar` |
| SHA-256 | `4523410dca959e0568f5623ca58ac1b5fa2669b68afea6ede314aa9c06e06a17` | `bdc9b63ee952b48cc0966ecd7becf169310c4d314e70dc3eaf0fcec3085bb6a8` |
| 条目／文件／Java 21 class | 673 / 606 / 129 | 678 / 608 / 130 |
| META-INF 与根元数据 | MANIFEST.MF、根 fabric.mod.json | MANIFEST.MF、META-INF/neoforge.mods.toml |
| assets、data 文件数 | 365、109 | 365、110 |
| 内嵌 JAR／非本模组 class／重复路径／CRC 失败 | 0 / 0 / 0 / 0 | 0 / 0 / 0 / 0 |

实际目录含 `assets/cantonesedelight/{blockstates,lang,models,sounds,textures}/`，`data/{c,cantonesedelight,minecraft}/`，`dev/cfood/cantonesedelight/` 和根 Mixin JSON；NeoForge 增 `data/neoforge/data_maps/item/`。两个加载器元数据各一份，声明的入口/依赖与构建一致，见 `fabric/src/main/resources/fabric.mod.json:8–17`、`neoforge/src/main/resources/META-INF/neoforge.mods.toml:6–35`。构建只把对应平台变换后的 common 合并，FD、Architectury 等是外置必需依赖，见 `fabric/build.gradle:10–20`、`neoforge/build.gradle:10–19`。没有 src/audit、截图预览、Undo、备份、文档、嵌套依赖或对方加载器元数据。音频目录内署名文本有明确用途。

**仍阻断默认打包**（沿用 01 分级 P2）。为单人发布或部署独立服从严格模式构建，01 实际在编译前中止，原始 `%TEMP%/cd-v1-audit-1796131359397b/build-2.log:9–10,21` 指出 junit-bom-5.7.1.module 验证失败。当前 `gradle/verification-metadata.xml:4` 与该次隔离副本 SHA-256 仍同为 `032214a6d91698c77e19c5374a3e39d2a975ffb2b34f94e3b723fb1538f20184`；缺条目和本地生成件哈希差异清单在 `audit/01-build-and-jar.md:33–38`。现有 JAR 可通过结构检查；尚无“当前输入以默认严格模式双端成功”的结果。最小修复及安排见路线图最后一批。

## 最终修复路线图

1. **优先批次，在美术最终定稿之前实施蒸笼单格多层。** 确认采用 LAYERS=1..3、单 BlockEntity、私有菜单适配器。一起交付叠放与旧菜单失效、1–3 层模型与选框/碰撞、按层数结算机身的战利品表、一次性库存掉落及新探针。公开 API 的六面和无方向查询均不得取得锁定原料（P0-01）；轮转游标只在有效分配时推进，并与水和进度一起标脏（P2-10）。双端复核输入扣减、输出增量与重载后下一层的分水顺序；不采用多格负 Y 偏移。具体文件见 `audit/03-legacy-net-parity.md:47–66`。
2. **旧档口径选择 B，保留旧测试世界兼容。** 已有双端测试区块，且用户未授权放弃其中物品与批次，因此在本路线图选择保留。旧三格塔幂等迁移与第一批共同验收：保留旧 ID/读取器，逐层快照槽、余料、水和进度；只在来源完整时提交；静默撤销旧上格避免级联掉落；重复启动不重发物品，异常柱保留可恢复记录。另修砂煲 READY 的正份校验（P0-02）及其余厨具缺字段恢复。回归要求两种加载器、两次重启、迁移中断、旧上层遗留瓶/桶和已完成未领取的菜。参考 `audit/03-legacy-net-parity.md:63–69`。
3. **功能与资源收口。** 先解决其余机器事务／菜单边界和有实际消费差异的平台事件；补僵尸杂货商职业层并验证感染/治愈；随后定稿美术、复查三种语言和标准 Tag，再从最终发布集清除已证实无消费者的文件。通过双端的注册、配方、模型引用、几何和发行包检查。
4. **全部代码修复完成后的收尾批次，统一刷新 Gradle 严格校验元数据。** 按 01 工件清单逐一核验来源和校验值，先处理本地生成件不稳定的原因，再更新 verification-metadata.xml；在干净隔离目录用默认严格模式运行两端完整 build，对新 release JAR 重做本报告的检查。只有该轮严格构建通过才能销掉打包阻断。

## 附录　两端相同的注册 ID

下列 ID 均属 `cantonesedelight`，按运行时导出逐项比较。每个物品和方块已分别按本名检查对应模型及方块资源。

**Item（75）**

- `bean_sprouts`、`beef_chow_fun`、`bell_pepper`、`burnt_mess`、`cantonese_cookbook`、`cantonese_sausage`、`cantonese_sausage_claypot_rice`、`char_siu`、`char_siu_portion`、`clay_pot`、`cooked_goose_meat`、`cooking_oil`
- `crispy_rice`、`crispy_roast_pork`、`crispy_roast_pork_portion`、`fermentation_crock`、`fermented_bean_curd`、`fermented_bean_curd_chicken`、`fermented_bean_curd_water_spinach`、`five_spice_powder`、`garlic`、`garlic_vermicelli_shrimp_claypot`、`ginger`、`ginger_scallion_beef`
- `grocery_shelf`、`hakka_stuffed_tofu_claypot`、`maltose`、`manual_oil_press`、`minced_pork`、`oyster_sauce`、`peeled_shrimp`、`pineapple`、`pineapple_sweet_and_sour_pork`、`raw_cantonese_sausage`、`raw_char_siu`、`raw_crispy_roast_pork`
- `raw_goose`、`raw_goose_meat`、`raw_roast_chicken`、`raw_roast_goose`、`rice_noodles`、`roast_chicken`、`roast_chicken_portion`、`roast_goose`、`roast_goose_portion`、`roasting_oven`、`salt`、`scallion`
- `sea_bass`、`seawater_bottle`、`shrimp`、`shrimp_congee`、`shrimp_paste`、`shrimp_paste_water_spinach`、`shrimp_scrambled_eggs`、`sizzling_chicken_claypot`、`soy_milk`、`soy_sauce`、`soy_sauce_fried_noodles`、`soy_sauce_mash`
- `soy_sauce_shrimp`、`soybean`、`soybean_meal`、`starch`、`steamed_egg_custard`、`steamed_garlic_vermicelli_shrimp`、`steamed_sea_bass`、`steamer`、`stuffed_bell_pepper`、`tofu`、`vermicelli`、`water_spinach`
- `white_vinegar`、`wok`、`wok_spatula`

**Block（20）**

- `bell_pepper_crop`、`clay_pot`、`fermentation_crock`、`garlic_crop`、`ginger_crop`、`grocery_shelf`、`hanging_cantonese_sausage`、`manual_oil_press`、`roasting_oven`、`scallion_crop`、`soybean_crop`、`steamer`
- `water_spinach_crop`、`wild_bell_peppers`、`wild_garlic`、`wild_ginger`、`wild_scallions`、`wild_soybeans`、`wild_water_spinach`、`wok`

**BlockEntity（7）**

- `clay_pot`、`fermentation_crock`、`hanging_cantonese_sausage`、`manual_oil_press`、`roasting_oven`、`steamer`、`wok`

**Entity（1）**

- `goose`

**RecipeType（6）**

- `clay_pot_cooking`、`fermenting`、`oil_pressing`、`roasting`、`steaming`、`wok_cooking`

**Serializer（6）**

- `clay_pot_cooking`、`fermenting`、`oil_pressing`、`roasting`、`steaming`、`wok_cooking`

**Menu（3）**

- `oil_press_menu`、`roasting_oven_menu`、`steamer_menu`

**Profession（1）**

- `grocer`

**POI（1）**

- `grocery_shelf`
