# Gate 0 — Repository Audit / 实施计划

> 2026-11-08 挂炉两格更新：Owner 已要求两格占位、碰撞、上下半交互及拆除。代码与模型已保存，Fabric / NeoForge 服务端、磁盘重启、客户端资源及无审计构建专项检查均 **PASS**；项目整体 Release Ready 状态仍按既有 RB-02 记录。见 [更新记录](ROASTING_OVEN_TWO_BLOCK_UPDATE.md)。


> Gate14A.0（2026-10-28）：**Final Art Asset Inventory完成；RB-02 Final Art & Visual Assets OPEN / Release Blocker**。Owner重新冻结：placeholder/development-quality art不得进入V1，旧KI-01撤销非阻塞资格。全部75Item/20Block已盘点，40显式占位+28Vanilla食物代理，另7BlockItem随机器模型；122逻辑资产表含Goose/UI/声音反馈。RB-01保持CLOSED。Gate14.1 Final Integration Regression **PAUSED**，等待美术阻塞关闭和Owner后续批准；本轮仅盘点，无资源制作/Gameplay变更。见 [美术清单](GATE14A0_FINAL_ART_INVENTORY.md)。

> Gate14.0.1（2026-10-28）：**RB-01 CLOSED / PASS**。发酵坛普通投料改为FOOD或现有cooking_ingredients tag，加水只判单charge容量；Recipe仅封坛完整匹配时查询。错误/缺失/多余/冲突静默OPEN、可退料、不耗存水。双端定向发酵及容器、错误准备NBT/新JVM恢复、clean build/pins/release guard通过；时间120000/72000和产量8/4不变。见 [验证报告](GATE1401_VALIDATION.md)。只关闭RB-01，尚未进入14.1。

> Gate14.0（2026-10-28）：**AUDIT PASS / 总审计完成，非Release Ready**。双端逐项Manifest/运行时ID一致，75 Item获取链可达，58Recipe加载；clean build/Java21/pins/release guard通过，正式JAR与Gate13.1相同。唯一确认发布阻塞RB-01：发酵坛仍使用旧候选过滤，未完成规格§2.1探索一致性迁移；本轮仅复现并记录，不改玩法。5组整合NEEDS TEST、4项非阻塞Known Issue建议及历史TBD清单见 [Gate14.0总审计](GATE140_RELEASE_AUDIT.md)。当前停止待Owner审核，不自动进入14.1。下方为历史记录。

> Gate13.1 当前状态（2026-10-27）：**Gate 13 CLOSED / PASS**。28正式条目：Wok8/Clay6/Steam4/Oven4/关键加工6；按白名单从当前已加载Recipe读取Ingredient/结果等，仅展示。原料兼容Tag保留，group短注/操作页和代表物tooltip为最小适配，不重写Screen。虾粥3份/锅巴补充/整件烧味→3份斩件正确；六加工条目内含豆浆豆腐及培根肉馅链，未扩百科。三语言、双端数据/稳定排序/Dedicated、每端一次真实中文内容客户端及build/pins/release检查通过。无Cookbook Owner TBD；旧示意文案已按早已冻结的阶段权威清理。13.0+13.1统一提交并Push当前开发分支，停止不进入下一Gate。见 [Gate13.1](GATE131_VALIDATION.md)。下方为历史记录。

> Gate13.0 当前状态（2026-10-27）：Cookbook UI Foundation / PASS。现有ID/stack1/6绿宝石学徒获取不变，右键客户端只读Screen；common Item的Runnable由现有ClientSetup接入，无新Menu/网络/BE/Recipe/解锁。五分类正式内容全空，审计源仅用于测试分页/详情，未写正式菜谱。展示模型Category/Entry/IngredientGroup/IngredientNote可供13.1填译文/资料，无需重写Screen。双端真实本地客户端三语言+Scale2/3、鼠标导航/ESC/手持槽切换、服务端守恒及Dedicated启动/售书通过；正式clean build/pins/JAR检查通过。注册75/20/7/1/6/3/1/1、Recipe58不变。见 [Gate13.0](GATE130_VALIDATION.md)。停止不进13.1。下方为历史记录。

> Gate12.1 当前状态（2026-10-27）：**Gate 12 CLOSED / PASS**。九条正式Grocer销售参数全部冻结，multiplier0.05；等级1–5稳定3/6/9/9/9条，Expert/Master无新增/折扣/买回是V1正式决定。6任意木板+2木棍唯一有序货架合成；白醋/蚝油/虾酱及其他商人调味料获取缺口关闭，旧料理/机器配方不变。75 Item/20 Block/58 Recipe/1 Profession/1 POI。双端原版菜单实际交易、stock保持/售罄/补货/需求/冷却、合成及build/pins/release通过；不重跑12.0自然AI或旧Gate。无Grocer Owner TBD，12.0+12.1统一提交并Push开发分支后停止。见 [Gate12.1](GATE121_VALIDATION.md)。下方为历史记录。

> Gate12.0 当前状态（2026-10-27）：Grocer Foundation / PASS。新增grocery_shelf Block/BlockItem、独占POI和grocer职业，common注册与原版村民AI，两端自然认领及未交易失业已验证。九商品（含Cookbook）均复用已有注册，五级框架及SaleTerms入口已建立，正式approvedTerms为空，不售卖测试价商品。75 Item/20 Block/1 Profession/1 POI，57 Recipe及7 BE/3 Menu等不变。后续Owner需冻结价/量/库存/XP/倍率、批量/买回及工作站Survival来源；本轮停止不进12.1。见 [Gate12.0](GATE120_VALIDATION.md)。下方为历史记录。

> Gate11.3 当前状态（2026-10-27）：**Gate 11 CLOSED / PASS**。八道菜正式FoodProperties/Nourishment及指定Vanilla增益、两条唯一有序厨具合成已完成；没有Wok Owner TBD。74 Item/57 Recipe，其余注册数量不变。两端世界创建前定向检查、clean build、锁定依赖与release检查通过；状态机/参数/8Recipe/存档结构不改。Gate11.0–11.3累计成果统一提交当前开发分支，不合并main、不进入下一Gate。见 [Gate11.3](GATE113_VALIDATION.md)。下方为历史记录。

> Gate11.2 当前状态（2026-10-27）：正式4/1/8油量、160/160两阶段、300/200完成窗口已接入；新增wok_cooking类型/Serializer与8条正式数据，直接复用FD raw_pasta/onion/tomato_sauce。可投料阶段接收任意普通ItemStack，Stage2准备LIFO仅撤回第二阶段后缀；有效翻炒各请求1点原版耐久，无效/重复0。拆锅规则已正式确认并沿用。当前74 Item/19 Block/7 BE/1 Entity/6 Type及Serializer/3 Menu/55 Recipe。八个成品此前只在manifest列名、未注册或定义FoodProperties，因此按原ID补注册而未擅填营养/Buff；食品值与Wok/锅铲生存合成仍待Owner。两端正式配方专项、新JVM恢复与正式包检查通过，见 [Gate11.2](GATE112_VALIDATION.md)。停止，不进入下一Gate；下方为历史状态。

> Gate11.1 当前状态（2026-10-27）：Owner选择B保留分阶段投料。沿用Gate11.0 BE，第一阶段计时+首次翻炒开放第二阶段准备，第二次有效锅铲锁料并启动Stage2计时；完成后DONE/OVERCOOKING/BURNT。热源有效tick、LIFO、整数油量/空瓶、结果/返还快照与各阶段拆锅守恒已通过两端定向测试及真实新JVM重载。只追加必要批次字段，不改旧机器。正式包没有默认平衡参数或菜谱提供者，因此不自动接受油瓶/启动批次；机制由audit-only参数和合成样本实际验证，八道菜未加入。66 Item/47 Recipe不变。详见 [Gate11.1](GATE111_VALIDATION.md)。停止，不进入11.2；所有下方记录为历史。

> Gate11.0 当前状态（2026-10-27）：只建立Wok Block/BlockItem/BE及存档基础；锅铲、黑糊糊沿用已有注册。新增1 Item/Block/BE，当前66 Item /19 Block /7 BE /1 Entity /5 Type及Serializer /3 Menu /47 Recipe。预留阶段、两次翻炒、long计时、油量、原料顺序与阶段分界及可空Recipe ID；无ticker/交互/配方匹配/GUI，无玩法数值。本轮中等级别验证仅注册、放置、破坏、基础保存重载和必要构建，不跑Clay Pot或未实现炒菜。见 [Gate11.0](GATE110_VALIDATION.md)。停止，不进入11.1；以下为历史阶段记录。

> Gate10.1 当前状态（2026-10-27）：六菜及锅巴FoodProperties/Effects、7 Brick有序砂煲合成全部冻结完成，五项Owner TBD关闭。65 Item /47 Recipe，其余18 Block/6 BE/1 Entity/5 Type及Serializer/3 Menu不变。只做双端世界创建前定向数据检查、必要build及release JAR检查；六条砂煲加工JSON和核心逻辑无修改，粥仍3份。详情见 [Gate10.1](GATE101_VALIDATION.md)。本轮停止，不开始Wok，不合并main。下方阶段记录均为历史快照。

> Gate10 历史状态：只实现无GUI Clay Pot。8个单件位置、广义料理原料分类、LIFO、0–3独立水、一次性扣水、唯一无序配方、锁定/失热暂停、份装粥和一次锅巴、完成返容器及各状态拆除守恒。当前 **65 Item（60独立+5 BlockItem）/18 Block/6 BE/1 Entity/5 Recipe Type及Serializer/3 Menu/46 Recipe**。六菜 Nutrition/Saturation/Effect、锅巴FoodProperties/Effect、砂煲生存合成仍Owner TBD；旧锅巴临时属性已移除。本轮复用已验证热源逻辑，未改Steamer/Wok/Crock生产代码、未跑历史全套。见 [Gate10](GATE10_VALIDATION.md)。本阶段完成后停止，不开始Wok、不合并main。

> Gate 9.1 当前状态：四蒸菜 FoodProperties/效果和蒸笼合成已获 Owner 冻结，两个 TBD 关闭。复用 Gate 8.1 的 RoastPortionItem 食用实现，不另建效果架构；按最终选择有序6 Bamboo+2 String→1 Steamer。当前58 Item /40 Recipe，其余17 Block/5 BE/1 Entity/4 Type及Serializer/3 Menu不变。只做世界加载前的数据断言与正式build/release检查，未运行GUI、服务器长流程、并行/水/热/拆塔/存档/卸载/重启或旧Gate回归。见 [Gate 9.1](GATE91_VALIDATION.md)。完成后停止，不进入下一Gate；下方旧记录中的TBD为历史状态。

> Gate 9 当前状态：只实现 Steamer。每方块一层、仅从顶部叠放、最多三层，禁止插底/合塔；底层保存共享水，层层独立库存与配方快照，真实 tick 并行加工。1/2/3 层 GUI 捕获固定拓扑，增减层安全关闭。任意未加工原料可进入，完整唯一匹配才自动锁定开始。当前 **58 Item（54 独立 +4 BlockItems）/17 Block/5 BE/1 Entity/4 Recipe Type & Serializer/3 Menu/39 Recipe**。四菜营养/饱和/增益与蒸笼生存合成仍为 **Owner TBD**；没有自行填写。见 [Gate 9](GATE9_VALIDATION.md)。全局料理探索原则现适用于未来 Wok/Clay Pot/Steamer/Crock，发酵坛代码本轮保持 Gate 4 实现，另排一致性调整。没有进入下一 Gate。

> Gate 8.1 当前状态：`Raw Roast Item → Roasting Oven → Whole Cooked Roast → Cutting Board → 3 Portions`。四整件 ID 不变但取消 FoodProperties；新增四份装食品、四条 FD Knife 斩件 Recipe，严格应用 §7.8 冻结营养及现有 FD Nourishment / 指定 Vanilla 一级增益。当前 **53 Item（50 独立 + 3 BlockItem）/16 Block/4 BE/1 Entity/3 Recipe Type & Serializer/2 Menu/35 Recipe**。本轮只做增量和挂炉原输出最小检查，不改挂炉/Goose/普通鹅肉，也未进入下一 Gate。见 [Gate 8.1](GATE81_VALIDATION.md)。下方旧 Gate 条目是历史快照。

> Gate 8 当前状态：所有者批准专用 GUI 单方块挂炉，替代旧“无 GUI / 四挂位”设计。三条独立单件通道、一个共享燃料槽、四条 1200 tick `roasting` Recipe；现有四种生坯配料、Goose 和普通鹅肉冻结不改。当前 49 Item（46 独立 + 3 BlockItem）/16 Block/4 BE/1 Entity/3 Recipe Type & Serializer/2 Menu/31 Recipe。仅做本系统增量验收，见 [Gate 8](GATE8_VALIDATION.md)。下方各旧 Gate 的“待批准”是历史快照，不表示当前状态；下一 Gate 仍须批准。

> Gate 7 post-adjustment：`0.1.0-gate7.1` 新增普通生/熟鹅肉：1 Raw Goose → 3 Raw Goose Meat，三种 Vanilla 烹饪。整鹅仍供原烧鹅生坯；实体系统不改。当前 44 Item /26 Recipe，其余注册数不变；只运行增量验收。见 [Gate 7 验收末节](GATE7_VALIDATION.md)。Gate 8 仍待批准。

> Gate 7 更新（2026-10-26）：先以 `739b8f5` 完成 Gate 6 水中禁放／已挂后水浸暂停／任意合理材质底面支撑，再仅实现 Goose。新增 1 Entity Type，仍为 42 Item / 15 Block / 3 BE / 2 Recipe Type & Serializer / 1 Menu / 22 Recipe。自然生成、有限领地 AI、幼体保护、繁殖/domestic、浮力与上岸、掉落和客户端模型见 [Gate 7 验收](GATE7_VALIDATION.md)。Gate 8 待批准；建议下一阶段单独做 Roasting Oven，不在本 Gate 提前实现。

> Gate 6 更新（2026-10-26）：仅实现广式腊肠自然风干。原料 Item ID 放置技术性悬挂方块，无独立悬挂 Item；最小 BE 保存 48000 tick 的阶段内进度，四档 AGE 模型，全局雨/雷与水浸暂停、未熟拆回原料且清进度、成熟只收成品。当前 42 Item / 15 Block / 3 BE / 2 Recipe Type & Serializer / 1 Menu / 22 Recipe。见 [Gate 6 验收](GATE6_VALIDATION.md)。后续 Gate 未批准；以下旧 Gate 状态保留为历史。

> Gate 5 更新（2026-10-26）：已按所有者批准完成手动榨油器、GUI、三种油源与豆粕堆肥。当前 42 Item / 14 Block / 2 BE / 2 Recipe Type & Serializer / 1 Menu / 22 Recipe。见 [Gate 5 验收](GATE5_VALIDATION.md)；Gate 6 尚未批准。下方旧 Gate 状态为历史记录。

> Gate 4 更新（2026-10-26）：所有者已批准 Salt / Fermentation。当前为 40 独立 Item + 发酵坛 BlockItem、13 Block、1 BE、18 Recipe、1 Recipe Type / Serializer。盐、酱油、腐乳与腊肠胚的 Survival 链已补齐，见 [Gate 4 验收](GATE4_VALIDATION.md)。Gate 5 未批准；下方旧 Gate 状态均为历史记录，不能代替本段当前状态。依赖版本未变。

> Gate 3 更新（2026-10-26）：所有者已批准 Crops / Natural Acquisition，见 [Gate 3 验收](GATE3_VALIDATION.md) 和 [Survival 来源清单](SURVIVAL_ACQUISITION.md)。六种作物及野生植物、村庄农田、菠萝/海产保证与可种植作物随机便利交易与追加钓鱼 Loot 已实施；Gate 4 未批准。40 Item / 13 Recipe 基础沿用 Gate 2。以下正文保留 Gate 0 历史快照；实际锁定版本以 [GATE1_VALIDATION.md](GATE1_VALIDATION.md) 为准。

> 猪肉馅固定为 `minecraft:porkchop → farmersdelight:bacon → cantonesedelight:minced_pork`，每片培根初始产 2 个肉馅；禁止覆盖 FD 培根配方。Gate 2 再次对两端锁定 JAR 的运行时配方核查，不采用任何直接猪肉加工为肉馅的替代链。

日期：2026-10-25。分支：`dev/v1-implementation`，从 `main` 的 `a5d4850e9d992ca385c53f93423e10c441357175` 创建。
权威：`CANTONESE_DELIGHT_V1_SPEC.md` 第 0–26 节已完整阅读。本文是技术方案，不修改 Gameplay 基线。Gate 1 尚未批准。

## 1. 仓库实际状态

审计起点仅有 `.gitignore`、`docs/CANTONESE_DELIGHT_V1_SPEC.md` 两个受版本控制文件；远端为 `https://github.com/CFood0112/CantoneseDelight.git`。没有 Java 源码、Gradle Wrapper、settings/build 文件、版本目录、Loader 元数据、资源、测试、CI 或依赖锁。没有可运行的双 Loader 架构，不能运行构建或游戏验收。

本阶段结束结构：

```text
Cantonese_Delight/
├─ .gitignore
└─ docs/
   ├─ CANTONESE_DELIGHT_V1_SPEC.md
   ├─ IMPLEMENTATION_PLAN.md
   ├─ TECHNICAL_RISKS.md
   └─ SPEC_CONFLICTS.md
```

`.gitignore` 实测问题：`git check-ignore` 命中 `gradle/wrapper/gradle-wrapper.jar`（后面的 `*.jar` 覆盖前面的例外），也命中 `common/src/generated/resources/example.json`（`generated/` 过宽）。留待批准 Gate 1 后修正。本阶段不修改该文件。

## 2. 版本证据与边界

“上游源码版本”不等于“本项目依赖”，分支 HEAD 不等于已发布 JAR。以下来源均于审计日读取；不承诺最新版本。

| 组件 | 已确认事实 | 本项目状态 |
|---|---|---|
| Minecraft | 规格目标 1.21.1；两份 FD 源码均声明 1.21.1 | 未配置、未启动 |
| Java | 本机 PATH 的 java/javac 为 Microsoft OpenJDK 25.0.3；NeoForge 1.21.1 官方要求 JDK 21、64 位 | 未配置 Java 21 toolchain；未排查所有安装目录 |
| Architectury API | 官方发布项目 API 返回 13.0.11 的 Fabric/NeoForge 两种 1.21.1 版本（亦有 13.0.8） | 候选 13.0.11，未解析/锁定 |
| Architectury Gradle Plugin / Loom / Gradle | 仓库均不存在 | 精确兼容组合 NEEDS VERIFICATION（NV-01） |
| NeoForge | FD 固定源码声明 21.1.219，要求范围 `[21.1.219,)` | 候选 21.1.219，未锁定 |
| FD NeoForge | `vectorwing/FarmersDelight` 的 `1.21` 分支，提交 `dd8b9b0bfec916a2da88a6d64e3a37f4a02c3259`；声明 1.3.4 | 未添加依赖 |
| FD Fabric | `MehVahdJukaar/FarmersDelightRefabricated` 的 `fabric/1.21.1-3.4.0` 分支，提交 `eec29d68a62eb966c844c18a17796fd692ef9e9d`；声明 1.21.1-3.4.0 | 未添加依赖，不与 NeoForge 版本号混同 |
| Fabric Loader / API | 上述 Fabric 源码声明 0.19.2 / 0.116.11+1.21.1；元数据要求 Loader >=0.19 | 候选值，未锁定 |
| Mappings | NeoForge FD 使用 Parchment 1.21:2024.07.28；Fabric FD 使用 1.21.1:2024.11.17 | 本项目未选择；建议共用 Mojang mappings，按需一致叠加 Parchment |

需要获取正式发布制品、POM/模组元数据和校验和，核实传递依赖；不能把 FD 自身的 JEI/EMI/REI/Cloth 开发依赖全部复制为本项目硬依赖。Java 25 的存在不证明 Java 21 工具链可用，也不证明选定 Gradle 支持用 Java 25 启动。

## 3. Farmer's Delight API / Registry 审计

以下结论对应上述固定提交，而非未安装的本项目运行环境。

| 接口/内容 | 源码证据和实现建议 |
|---|---|
| 复用食材 | 两端 `ModItems` 均有 `farmersdelight:rice`、`raw_pasta`、`onion`、`tomato_sauce`；番茄酱 remainder 是 `minecraft:bowl`，不是玻璃瓶 |
| 配方 | NeoForge `ModRecipeTypes` 注册 `farmersdelight:cooking`、`cutting`；Fabric 同名注册需随制品运行核验，见 NV-02 |
| 热源 | 两端 `HeatableBlockEntity.isHeated(Level, BlockPos)` 检查 HEAT_SOURCES、LIT，并可跨一格 HEAT_CONDUCTORS；`requiresDirectHeat()` 默认 false。实际 Stove/营火 tag 成员、是否接受传热方块还需验证；不要只检查方块 ID 而忽略熄灭状态 |
| Cooking Pot | NeoForge 六输入槽、内部 meal 槽、容器槽、输出槽。`CookingPotRecipe` 使用 MapCodec/StreamCodec；字段包括 ingredients/result/container/cookingtime/experience/recipe_book_tab。container 表示成品装盛需求，不是额外副产物 |
| 返还容器 | NeoForge 使用 getCraftingRemainingItem 与硬编码 override map；Fabric 使用 getRecipeRemainder 与 CraftRemainderOverride data map。两端 Cooking Pot 均有弹出输入余留物的逻辑，不能认为所有语义完全一致 |
| Cutting Board | NeoForge codec 仅一个输入 Ingredient，tool 独立，最多四种结果。Fabric 切菜板使用 cached recipe lookup；不提供已验证的同条件配方选择交互 |
| 工具条件 | 两端上游猪肉配方 JSON 不同：NeoForge 有 `farmersdelight:item_ability`/`type`，Fabric 有 `fabric:any`、`fabric:type`。不能跨 Loader 原样复制特殊 Ingredient JSON。已观察到双方都使用 `c:tools/knife`，可作为简单方案候选，需完整工具覆盖验证 |
| 猪肉二次加工 | 保留 FD 猪肉切培根原配方；新增 `farmersdelight:bacon + knife → 2 cantonesedelight:minced_pork`。两端已完成无重合预检查，见 C-01 |

## 4. 建议架构（尚未创建）

`common` 放游戏规则、纯状态机、配方 codec、存档、通用数据；`fabric` / `neoforge` 放启动、事件、交易、世界生成/掉落接入、平台燃料和 remainder 适配。客户端 screen/renderer 必须与专服加载路径隔离。通过 registry ID、Vanilla 类型与很薄的桥接访问 FD；禁止 common 直接依赖 NeoForge ItemStackHandler 等专属类型。相同 Java 包名不代表两端 FD 二进制兼容。

仅注册规格清单内容：完整 V1 仍为 22 菜肴；含 Gate 7.1 两种普通鹅肉和 Gate 8.1 四份装后，68 独立物品 + 7 功能 BlockItem = 75 item entries；20 blocks、7 BE types（含 Gate 6 技术风干时钟）、1 entity、6 recipe types/serializers、3 menus（含挂炉 menu）、1 profession、1 POI。烧味最终菜肴用四份装 ID，原四整件归加工中间品，不增加菜肴种类。技术必需的声音、数据组件、伤害类型、粒子等注册须单独列账。作物食物本身可承担种植用途，不新增种子物品。

服务端负责物品扣除、结果产出和进度；客户端只请求交互和显示。交互包验证距离、方块、菜单会话、槽位与数量。只累计实际有效 tick，持久化剩余进度，不用世界时间差补算卸载时间。配方重载时重新核验缓存，已锁定批次采用明确一致的存档策略。

## 5. 机制到技术方案的映射

| 规格 | 拟议实现 | 关键验收 |
|---|---|---|
| §3–4、18 菜单/中间物 | 数据驱动注册清单、普通合成和逐 Loader FD 配方；烤制生坯最多八项材料可放普通 3×3 合成 | 22 道、ID 和排除清单一致；瓶碗守恒 |
| §5 炒锅 | 未来无GUI世界厨具可用广义料理原料分类，不能查询具体配方候选决定接受；阶段输入多重集合+插入历史；完整阶段锅铲触发，Stage1统一时长，阶段二再确定配方；DONE→警告→BURNT只在有热时计时 | 八份阶段表；错误食材组合保留且不提示/推进/耗资源/锁定；暂停取消守恒；本Gate不实现 |
| §6 砂煲 | Gate10无GUI BE；FoodProperties OR宽泛cooking_ingredients tag，不以候选配方过滤；8单件/LIFO；无序唯一匹配；水0–3且开始扣一次；快照/锁定/份数/锅巴 | 400/500/600边界，三份粥/一次锅巴，完成掉落native余留物，状态拆除/卸载/重启精确守恒；食品和合成TBD |
| §7 挂炉 | 单 BE、GUI 七槽：三生坯/三对应成品/共享燃料；三条独立计时；各端标准燃料接口 | 每 tick 只扣一次热量；空闲余热暂停；原版点击/Shift 限单件；拆机守恒；卸载和新 JVM 恢复；无漏斗/过熟/世界投料 |
| §8 蒸笼 | 每层 BE 保存六单件输入/一单件输出及 recipe/result/remainder/progress 快照；底层共享水和直属热源；最多三层、仅顶部叠放；菜单捕获固定拓扑 | 任意层同一界面；1/2/3 层分别8/15/22机器槽；结构变更关闭再手动重开；任意探索输入、无序唯一匹配、锁定与暂停、比例耗水、拆塔守恒、卸载/新 JVM、双端网络GUI，见 Gate 9 |
| §9 发酵坛 | 封口才锁定批次；server BE ticker 累计有效时间；完成后按剩余批量取出；酱油以空瓶换成品 | 3/5 日建议值分别 72000/120000 tick；卸载/重启/睡觉不追赶；提前打开规则见 NV-13 |
| §10 榨油器 | 四槽 menu，模型把手触发一次；输入及输出容量预留/锁定；无流体 API | 黄豆双产物，瓜子仅油；运行中不能改批次；破坏返输入；堵塞不开始 |
| §11 腊肠 | AGE blockstate 表示外观；优先无 BE 的小步 scheduled tick+持久化技术进度方案评估；random tick 方案仅可作为概率平均时长候选 | 雨/雷全局暂停（屋顶无效）；水/通风检查；无离线追赶；拆未熟清进度；精确性取舍见 C-02 |
| §12 鹅 | Animal 类基础+组合 Goal/导航，CALM/WARNING/ATTACK；有界群体响应、幼体保护、追逐超时和游泳行为 | 两 Loader 相同 AI；多人距离退场、繁殖、幼鹅、泳行；不继承鸡下蛋机制，无驯服命令 |
| §13 作物 | 六种 CropBlock 风格实现；大豆 AGE 分段 loot；食物种植；通菜环境检查覆盖自然成长与骨粉；野生静态 feature | 普通破坏采收；中期豆芽移除植物；干旱暂停且不因耕地退化弹出；不生成菠萝作物 |
| §14 交易/获取 | 平台交易注入、职业/POI 注册；关键货物确保可售，不能仅塞进随机二选池；fishing loot 分平台接入 | 农夫/渔夫/杂货商职责；职业补货、工作站识别、关键调料和食谱可靠可得 |
| §15 食谱 | 独立客户端书屏，无 MenuType；从已验证配方生成烹饪说明/图标 | 获取后完整；不锁烹饪；不主动向 viewer 暴露炒锅顺序 |
| §16 盐/海水 | 玻璃瓶交互按水体+海洋 biome 判定；Cooking Pot 复用输入余留物；熔炉仅 sea-water recipe 的窄适配候选 | 河湖不采海水；熔炉产盐+瓶原子结算；漏斗/满槽/重启不吞瓶、复制瓶 |
| §17、19–21 基础加工 | 淀粉、虾仁切板；肉馅按猪肉→FD 培根→肉馅二次切板；粉丝/河粉/豆浆/豆腐 Cooking Pot；豆粕喂养/堆肥后续实现；菠萝兼容可选 | 每片培根产 2 肉馅；不覆盖 FD；Cooking Pot 水桶返桶，豆浆由容器槽空瓶装盛，豆浆加工豆腐返瓶 |

## 6. Gate 1 建议范围与出门条件

必须得到批准才开始。建议 Gate 1 仅做“可重复构建的双 Loader 空骨架与依赖兼容性验证”，不一次性注册全部 Gameplay 内容。

1. 明确并锁定 Java 21、Gradle Wrapper、Architectury Plugin/Loom/API、Minecraft、双 Loader、双 FD 与传递依赖，记录发布 URL、制品 hash 和 mappings。
2. 创建 common/fabric/neoforge 最小启动工程和元数据，修复两项 gitignore 问题；验证干净检出能构建两个 JAR。
3. 分别验证客户端与专服启动；运行 registry/recipe/tag 只读断言、配方 codec round-trip。不要使用一端成功代替另一端。
4. 经批准可在隔离测试夹具中验证熔炉返瓶、FD 配方冲突选择与两端 remainder；测试夹具不进入正式发布内容。
5. Gate 1 通过标准：四种启动组合证据、精确依赖清单、制品可复现、无 common 平台类泄漏、关键 NV 项有结果。C-01 现已由所有者决定并单独授权实施，其他设计事项仍按各 Gate 审批。

后续仅为路线建议：数据内容/基础加工 → 作物和获取 → 发酵/榨油/晾晒/盐 → 挂炉/砂煲/炒锅/蒸笼 → 鹅 → 杂货商/食谱 → 跨端、多人与持久化验收。每个系统逐条回溯规格 §25，不将本计划视作后续阶段授权。

## 7. 来源索引

- [NeoForge Java 21 要求](https://docs.neoforged.net/docs/1.21.1/gettingstarted/)
- [Architectury 1.21.1 发布查询](https://api.modrinth.com/v2/project/architectury-api/version?game_versions=%5B%221.21.1%22%5D)
- [NeoForge FD 固定源码](https://github.com/vectorwing/FarmersDelight/tree/dd8b9b0bfec916a2da88a6d64e3a37f4a02c3259)
- [Fabric FD 固定源码](https://github.com/MehVahdJukaar/FarmersDelightRefabricated/tree/eec29d68a62eb966c844c18a17796fd692ef9e9d)

两份固定源码下核查路径：`gradle.properties`；`src/main/java/vectorwing/farmersdelight/common/registry/ModItems.java`；`common/block/entity/HeatableBlockEntity.java`、`CookingPotBlockEntity.java`、`CuttingBoardBlockEntity.java`（后三项相对同一 Java 包）；`src/generated/resources/data/farmersdelight/recipe/cutting/porkchop.json`。额外核查 NeoForge `common/crafting/CookingPotRecipe.java`、`CuttingBoardRecipe.java`、`common/registry/ModRecipeTypes.java`；Fabric `src/main/resources/fabric.mod.json`。需以 Gate 1 最终锁定 JAR 对照这些源码，避免分支源码与发布制品漂移。
