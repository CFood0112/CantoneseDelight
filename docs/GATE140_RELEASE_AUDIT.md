> Gate14A.X.3更新：Wok16/Crock8及RT-01/02/03定向修复完成；见 [验证报告](GATE14AX3_VALIDATION.md)。RB-02仍OPEN；Gate14.1仍暂停。下方历史审计事实保留。

# Gate 14.0 — V1 Release Audit / Blocker Inventory

> 当前Release状态（Owner更新，2026-10-28）：**RB-01 CLOSED；RB-02 Final Art & Visual Assets OPEN / Release Blocker；Gate14.1 Final Integration Regression PAUSED**。旧KI-01不再接受进入V1；见 [美术资产总清单](GATE14A0_FINAL_ART_INVENTORY.md) 与 [RB-01关闭验证](GATE1401_VALIDATION.md)。本文下方及CSV/JSON是修正前审计事实，原Known Issue分级/旧JAR哈希不作为当前发布放行结论。

执行证据日期：2026-10-27；报告完成：2026-10-28（Asia/Hong_Kong）。审计基线：`f1ee4861634719526731ba42938ba17e96e8908d`（Gate 13 CLOSED），分支 `dev/v1-implementation`，版本仍为 `0.1.0-gate13.1`。

**Gate 14.0 AUDIT PASS**：总审计及缺口清单完成；未发现必须重做架构的阻塞。**已确认 V1 Release Blocker 1 项；不代表 V1 Release Ready，不代表 Gate14.1 全量回归通过。** 本轮未修改任何生产 Java、资源、Recipe、食品数值、Cookbook 内容或机器逻辑，未增加注册、合并 main 或发布。审计文件留工作区待 Owner 审阅，未自行 Commit/Push。

## 当前Release Matrix修订（不改历史功能验收）

| Area | Status | Evidence | Blocker | Next Action |
|---|---|---|---|---|
| Fermentation exploration | PASS | Gate14.0.1双端定向及新JVM | RB-01 CLOSED | 保持既有修正 |
| Final Art & Visual Assets | BLOCKED | Gate14A.0完整122行盘点 | RB-02 OPEN | Owner决定制作批次；完成资源定稿 |
| Resources / presentation | BLOCKED | 40显式placeholder+28图标代理、开发Block/实体资源 | RB-02 | 替换/Polish/正式视觉验收 |
| Goose presentation / sounds | BLOCKED | 开发网格、白羊毛与PARROT/GOAT/FOX代理 | RB-02 | 正式模型/贴图/动作/声音 |
| UI final art | BLOCKED | 3开发面板，Cookbook纸面/控件待视觉签核 | RB-02 | Polish或Owner正式审阅，不重构UI |
| Gate14.1 Final Integration Regression | NEEDS TEST | Owner要求暂停，未执行最终整合 | 等待RB-02关闭 | 暂停，等待Owner下一步批准 |

下方是Gate14.0当时的审计记录；旧KI-01“非阻塞”由本次Owner新标准明确取代。
## 1. 结论与发布阻塞（完整列表：1 项）

### RB-01 — Fermentation Crock 探索规则迁移未完成（BLOCKED）

- **权威依据**：规格 §2.1 明确禁止用实际 Recipe 候选判断是否接收世界厨具原料；§9.7 明确将 Gate4 候选过滤标为 legacy，需后续一致性调整。README 的 `Crock consistency migration is a later separate task` 尚未落实。这不是 Gate4 容器/进度测试失效，也不是新增玩法要求。
- **生产现状**：`FermentationCrockBlockEntity.interact` 对普通原料使用 `recipes().noneMatch(r -> r.accepts(candidate,water))` 拒收；加水也检查当前候选；空手封坛失败显示 `incomplete/conflict`，无效投料显示 `invalid`。这会通过交互结果暴露配方可行性，与后续全局探索规则不一致。
- **本轮最小复现**：Fabric / NeoForge 各在实际服务器放置空 OPEN 发酵坛，持 1 个原版胡萝卜调用实际交互。胡萝卜有 FoodProperties，但投入被拒绝、仍留手上，坛内为空；对应生产路径发出 invalid 提示。两端均复现，无需运行发酵长流程。
- **影响**：两种既有发酵配方仍可加工，物品可达性仍成立；但不能据此宣布 V1 玩法规则全部一致。
- **后续动作（本轮未实施）**：单独批准最小探索一致性修正；广义料理原料的准备/撤回与实际配方判断分离，不用候选作为接收提示，错误组合不启动、不耗资源、不锁料；保留有效配方、水/瓶桶守恒、封坛/早开/保存逻辑。修正后只补双端对应交互及必要持久化/容器检查，再纳入 Gate14.1。
- **关闭标准**：不合法粗分类物品与“合法但错误的料理材料”分清；后者可准备/撤回，不通过拒收/缺料提示泄露匹配；两种正式发酵链和原始投入/水容器守恒无回归。

没有发现第二项已证实的发布阻塞；下文未测项目不得冒充已通过，也不因为没有全量测试就凭空登记缺陷。

## 2. Registry / Manifest：逐项比对，不只看总数

以权威规格 §4.2–4.17 的当前名单为 Planned，从两端实际 BuiltInRegistries 导出 Implemented。完整 **120 行跨注册表 ID** 对照：[registry.csv](audit/gate140/registry.csv)，统计：[registry-summary.json](audit/gate140/registry-summary.json)。

| Registry | Planned | Fabric | NeoForge | Missing | Unexpected | Duplicate / obsolete ID |
|---|---:|---:|---:|---:|---:|---:|
| Item | 75 | 75 | 75 | 0 | 0 | 0 |
| Block | 20 | 20 | 20 | 0 | 0 | 0 |
| BlockEntity | 7 | 7 | 7 | 0 | 0 | 0 |
| Entity | 1 | 1 | 1 | 0 | 0 | 0 |
| Recipe Type | 6 | 6 | 6 | 0 | 0 | 0 |
| Recipe Serializer | 6 | 6 | 6 | 0 | 0 | 0 |
| Menu | 3 | 3 | 3 | 0 | 0 | 0 |
| Profession | 1 | 1 | 1 | 0 | 0 | 0 |
| POI | 1 | 1 | 1 | 0 | 0 | 0 |

75 项由当前 68 独立食材/食物/工具 ID +7 功能方块 Item 构成，完整覆盖当前 Manifest。旧 Gate2 的62独立/69总数属于历史：后来批准的两种普通鹅肉、四种烧味份装已经进入当前 §4，不能误算 Unexpected。

**BlockItem 口径**：七种功能 BlockItem 为 crock/oil press/oven/steamer/clay pot/wok/shelf。若按 Java `instanceof BlockItem` 统计是14，因为六种可种植食材及 `raw_cantonese_sausage` 使用 ItemNameBlockItem 子类；这些沿用独立食材 ID，不增加 Item 数量。没有独立 hanging-sausage、crop 或 wild-crop Item ID。13个技术植物/悬挂 Block 因而无需独立 item model。

另有6 configured features、6 placed features，属于六种野生植物的既有数据注册支撑，不是新增 Item/Block/Recipe。不存在自定义 MobEffect。

## 3. Survival 可达性：全部75项

逐 Item 分类与依据：[survival.csv](audit/gate140/survival.csv)。列出 Direct survival source / Crafted / Processed / Mob/Fishing / Villager trade / By-product；**Creative-only / unreachable = 0**。

方法不是照抄 Survival 文档：从当前生产代码/loot 建立自然获取与交易边，读取58条真实Recipe的输入、输出和副产物，迭代检查本模组原料前置闭环；另加入机器代码产生的腊肠、锅巴、烧焦物边。FD/Vanilla 输入以锁定版本既有生存内容为外部前置：FD米/洋葱作物、raw_pasta/番茄酱/培根加工、原版作物/肉/矿物/水/燃料/碗瓶桶及合法Knife。工具、热源、机器先后及下面特殊要求再由代码核对。**这是路线/数据审计，不是本轮实际从零通关或长时间平衡实测；后者列 NT-01。**

| 链 | 生产证据 / 结论 |
|---|---|
| 六种可种作物 | CropKind、NaturalAcquisition、6组 configured/placed feature、wild/crop loot；种植物本身作为种植材料。豆芽来自黄豆 AGE3–4，非独立种子。葱/通菜 Knife 再生，彩椒仅空手摘果；原有Gate3最终修正未变 |
| 村庄 / Farmer | VillageFarmCrops仅追加原版农田处理；菠萝学徒保证。六作物按UUID两组各50%选一种，最终0–2种随机便利交易，不要求每个Farmer拥有全部六种 |
| Fishing / Fisherman | 原 fish 池虾/鲈鱼权重各10，保留原 entry，不增第二个bonus池；Fisherman新手虾/学徒鲈鱼保证兜底。现有兼容边界见 KI-03 |
| Goose | GooseSpawning主世界淡水岸边8个biome、小群2–4；成年loot为1 raw_goose、0–2 feather，幼体无肉/羽毛；切板整鹅→3生鹅肉，不改变整鹅烧味用途 |
| 海水 / 盐 | BottleItemMixin/Seawater：已加载 ocean biome 水源；无独立流体。熔炉1瓶→1盐，SaltFurnaceMixin结算只对指定配方并落1空瓶；FD煮锅1瓶→2盐并返瓶；Grocer额外便利渠道 |
| 豆制品 / 发酵 | 黄豆+水桶→FD豆浆（容器槽空瓶）；豆浆→豆腐返瓶；酱醅+水→8酱油/120000有效tick，取成品需8瓶可分批；豆腐+盐→4腐乳/72000有效tick。路径可达，但探索交互受RB-01阻塞 |
| 食用油 | OilPress三条：4黄豆 /8南瓜籽 /8西瓜籽 +1空瓶→1油；只有黄豆产2豆粕；100tick。机器自身可合成，豆粕可喂鹅/堆肥 |
| 腊肠 | 原猪肉→FD培根→肉馅；肉馅+糖+盐→胚；底面悬挂48000有效晴天/非水浸tick→腊肠；雨雷/水/卸载暂停；无新机器/配方类型 |
| 七种功能方块 | crock7terracotta；oil press铁/棍/木板/木桶；oven砖块/铁栏杆/熔炉；steamer6竹+2线；clay pot7砖；wok7铁+1棍；shelf6木板tag+2棍。七条生产crafting全部加载 |
| 锅铲 / Cookbook | 锅铲1铁+2棍；Cookbook Grocer学徒6绿宝石购买、stack1、只读28条正式资料。不是缺失功能或获取缺口 |
| Grocer关键调味 | 白醋新手、蚝油学徒、虾酱/麦芽糖/五香粉老手；保证逐级3/6/9/9/9条，货架可合成。盐/酱油/腐乳仍有自产路线，Expert/Master无新增不是TBD |
| 四烧味 / 四蒸菜 / 六砂煲 / 八Wok | 所有本模组前置材料已接通；58Recipe输入闭环；Wok油、锅铲、合法热源、机器及调味料均可生存获取。整件烧味只作为中间物→切板3份；锅巴是煲仔饭额外1份，不是第23道菜；burnt_mess由Wok过火结算 |

## 4. Recipe / Data / Resource

逐条58Recipe清单、实际Type、引用Item/Tag及加载结果：[recipes.csv](audit/gate140/recipes.csv)。两端读取58个生产资源与58个已加载Recipe一一对应，ID无重复；serializer/type均注册；输入/结果Item存在，引用Ingredient Tag非空；结果非空；无完全重复JSON，未发现同路径旧ID/孤立配方。本轮不把“无完全重复JSON”夸大为任意第三方配方组合绝无重叠。

| 生产类别 | 数量 |
|---|---:|
| crafting | 14 |
| cutting | 8 |
| FD cooking | 5 |
| smelting / smoking / campfire | 2 / 1 / 1 |
| fermenting / oil_pressing | 2 / 3 |
| roasting / steaming | 4 / 4 |
| clay_pot_cooking / wok_cooking | 6 / 8 |
| 合计 | 58 |

资源检查结果：[static-summary.json](audit/gate140/static-summary.json)、[data-release-summary.json](audit/gate140/data-release-summary.json)。

- 75 Item模型齐全；20 BlockState齐全，引用的block model/parent/texture解析存在；386个模型/纹理引用检查通过（Vanilla引用通过当前本地Minecraft JAR核对，不复制到发行包）。
- 20 Block loot及1 Goose loot存在；335个本模组data引用核对无不存在的ID；21个loot表、tag、worldgen数据随真实服务器加载无解析/缺依赖错误。实体渲染引用原版white_wool、榨油器把手引用iron_block，均为既有允许资源引用。
- mining标签按七种功能方块工具类别；植物不要求镐斧，悬挂物无独立BlockItem。POI追加acquirable_job_site/village，不替换整张标签；Grocery Shelf仍无BE/Menu。
- 钓鱼由两端钩子追加，村民交易由共同代码/专用mixin处理，不因没有本模组整张fishing/villager JSON而误报缺失。
- 三语言均226键、集合相同、无空文本；运行时所有Item/Block描述键齐全；Grocer两端不同Vanilla职业键已同时覆盖；Menu标题、机器提示、Cookbook117键及动态正式条目键齐全。当前官方UI未发现raw translation key或删除内容的可见名称。
- 一个内部Tag的人类可读名称缺失，见KI-02；它不是当前Cookbook/菜单缺键，不掩盖记录。技术模型的多余状态条件/所有资源重载渲染行为尚须NT-03真实整合客户端确认，本轮不冒充做过新客户端矩阵。

## 5. Cross-system consistency

| 对照 | 结果 / 证据 |
|---|---|
| Cookbook ↔ Recipe | 重用Gate131的纯数据verify，不执行机器；8/6/4/4/6稳定顺序，共28条、source ID存在、Ingredient/Tag/数量/分阶段与当前Recipe一致；未改任何正式条目 |
| Wok Stage划分 / 参数 | 实际两阶段getter与JSON对应；4/1/8油、160/160/300/200时长、第二次有效锅铲启动Stage2等沿用Gate112；本轮不重跑状态机 |
| Clay Pot | 6条主菜；shrimp_congee servings3；煲仔饭唯一crispy_rice机制。锅巴不独立占Recipe，不改份数 |
| Steamer | 4条；蒸水蛋使用water_bottle:true且实际PotionContents=water，单独配料与共享水分开；Cookbook没有变成“随便一瓶药水” |
| Roasting | 4 raw blank→4 whole，4切板配方每件→3份；全件不可食用、份装可食用；Book未重复建两套烧制条目 |
| Nutrition / Buff | 两端运行时导出22道最终食品+crispy_rice，对照Gate81/91/101/113冻结值：营养/实际饱和、FD类型/时长、Vanilla类型/时长/amplifier0/概率1、无always-eat均通过。Wok按逐菜表为5道有Vanilla buff、3道无；早期“四/四”计数笔误已在Gate113关闭 |
| Grocer / Survival | 九销售与等级冻结；白醋/蚝油/虾酱供应料理；自产盐/酱油/腐乳保留。无价格或库存新TBD |
| Farmer / Fisherman | 当前UUID随机作物与三关键保证商品符合Gate3最终修正；旧“全部作物每人保证”的设计不再适用 |
| Crock探索 | **RB-01**：当前可运行不等于已满足后来的全局探索规则 |
| 锅铲战斗措辞 | 规格§5.6仍有低伤/快攻/轻击退愿景；生产为普通Item+256耐久，Gate112/113明确保持既有属性且验收锁定有效翻炒耐久。按本轮优先级，以生产+最后Validation为准，记为ST-05旧措辞，不借审计新增武器功能或自行定数值 |

## 6. NEEDS TEST（完整列表：5组，留 Gate14.1/14.2）

1. **NT-01 新世界连贯Survival流程**：当前基线同一世界从作物/钓鱼/鹅/村民开始，合成厨具，取得调味料，产出22成品/份装并读Book；验证的是系统串联、经济推进和发现体验，不是本轮重新证明每个旧Gate函数。
2. **NT-02 多人并发与机器组合**：两玩家同锅/同塔/同输出，GUI锁与旧会话、漏斗/满槽/拆块的跨系统容器守恒，热源共享；旧单系统证据保留，尚未做最终整合矩阵。
3. **NT-03 最终生产JAR真实客户端整合**：Fabric/NeoForge装同一候选生产包，三语言/GUI scale、全模型及BlockState、粒子/声音/Book长条目、网络会话；本轮只有资源/数据检查，不重跑Gate13客户端，更不声称完成全局图形验收。
4. **NT-04 全系统共存存档恢复**：备份现有开发存档副本，七BE各有内容/进度、Goose年龄Domestic/村民库存、已种植物同时存在；跨停止/新JVM/卸载/加载及data reload。各Gate已有局部恢复证据，本轮未跑最终混合世界迁移；跨Loader搬世界/任意早期pre-V1存档兼容不作无证据承诺。
5. **NT-05 发布候选干净安装与复现**：正式版本号/元数据/发行说明确定后，在无开发run污染的新安装确认仅必需依赖、完整客户端/专服启动、生产资源重载、JAR hash/内容及README安装步骤。当前本地clean+依赖hash已PASS，不等于全新离线缓存或最终发布制品认证。

RB-01修复后的定向复验属于阻塞关闭条件，另列而不把已证实缺陷淡化成NEEDS TEST。

## 7. Accepted Known Issues（4项；审计建议的非阻塞分级，供Owner审核；本轮不修）

- **KI-01 开发美术/声音**：40个基础Item模型仍指向本项目placeholder纹理；Goose和部分机器使用既有开发模型/原版声音或纹理引用。文件都在，非紫黑缺失资源；前Gate已允许开发美术。本轮不主观重制，正式宣传应如实说明仍为开发美术。
- **KI-02 内部Tag名称**：`tag.item.cantonesedelight.cooking_ingredients` 在三语言均无文本；标准官方UI不直接展示该Tag名称，Cookbook显示Ingredient代表物+兼容提示，所以不造成当前玩家UI raw key。Fabric开发日志有untranslated-tag警告；recipe viewer生态展示可见原Tag名，属于非阻塞本地化补项。`goose_food`/`bottled_ingredients`已有键。
- **KI-03 有界兼容而非任意整合包保证**：钓鱼追加识别cod+salmon原池，不能承诺完全替换原鱼池的第三方数据包；检测失败拒绝覆盖，Fabric只处理builtin表。交易补丁只处理本模组商品/原有签名。锁定Vanilla+FD基线正常，第三方重写loot/同ID数据不在当前承诺。新野生植物/村庄农田不回填旧chunk。
- **KI-04 开发工具/日志边界**：Gradle9.5存在未来Gradle10弃用提示；运行日志有NeoForge legacy-tag/开发classpath警告、localhost离线模式提示，未见数据加载错误。Start-LocalClient有可覆盖的历史共享库默认路径，另两处文档记载本机库来源；这些不是可移植Gradle依赖、不是账号文件、未进release。未来整理可移植手动测试入口，审计不顺手修工具。

## 8. Future / M7（不阻塞V1）

- 最终美术/独立鹅音效/动画polish及大型养殖场压力优化。
- 可选、先验证公共Tag的菠萝兼容和其他明确另行批准的模组兼容；不擅自引入通用油籽/肉菜兼容。
- Grocer经济扩展、Expert/Master批量或买回；V1正式决定不提供，不能重开成TBD。
- Cookbook搜索/收藏/解锁、Recipe Viewer、装饰晾架、通用Cooking/Drying框架不属于本轮或现有V1必需范围；有需求必须另行设计。

## 9. TODO/TBD全仓库清单与Stale

在基线所有Git跟踪的md/java/json/gradle/properties/ps1/toml文本搜索指定十组关键词，保留每个匹配行及分类：[keyword-inventory.csv](audit/gate140/keyword-inventory.csv)。共143个**命中行**：Production40（全部placeholder模型）、Audit/dev tooling24、Documentation/build79。分类75 Accepted（含有意隔离的审计夹具，不表示75个缺陷）、3 Future/M7、2 Release Blocker命中（同一个RB-01）、63 Stale/历史或已关闭说明。另补不包含关键词的范围偏差（如锅铲战斗措辞）见下表。未自动删TODO。

| Stale记录 | 当前裁定 / 后续文档整理 |
|---|---|
| ST-01 Gate2 Manifest的62独立、raw_goose旧生鹅肉名、Book无UI、加工以后实现 | 历史Gate2快照；当前权威§4/75逐ID表和Gate131优先，不作为待实现清单 |
| ST-02 SPEC_CONFLICTS末尾69总Item及C-02–05/C-07未决结论 | Gate0历史，后续Gate4/6/9/10/11等已定交互/持久化；在当前摘要明确历史边界，不重开Owner决策 |
| ST-03 TECHNICAL_RISKS旧NV表（如NV-07食品/合成仍TBD） | Gate91/101/113/121/131都已有最终关闭报告；旧NEEDS VERIFICATION表不能直接当发布缺口 |
| ST-04 规格旧Gate11.0/11.1无ticker/无正式参数、pending break policy、74/57历史计数；§25大量未勾选 | 明确日期/历史段落保留；最后Validation及本轮运行时结果优先。§25应在最终集成阶段按证据更新，不在14.0全打勾 |
| ST-05 §5.6锅铲低伤/快攻/轻击退愿景 | 最后已关闭Gate冻结现有普通Item属性；旧愿景未成为生产属性，本轮不实施。当前发行说明不应宣传额外战斗能力 |
| ST-06 Survival结尾“Gate7未实现Grocer/Wok”、Book获取段仍回顾13.0 | 历史叙述而非当前缺口；当前Book有28条正式内容，Grocer调味料已闭环 |
| ST-07 README与规格每Gate的“停止/下一Gate未授权” | 对当时任务有效的历史边界；当前Owner只批准14.0，不代表禁止读取旧系统或已自动批准14.1 |
| ST-08 §22广义“可调”列表包含后来Owner冻结的产量/时间 | 具体后置Owner冻结与最终Validation优先；不能据旧概括调整腐乳4、粥3、Wok正式参数等 |

**当前未冻结的Gameplay价格/份数/时长/Owner TBD：0。** RB-01是已经明确规则的待实施迁移，不是需要重新选玩法的空白。Owner只需审阅问题分级，并批准修正/后续14.1排程；本轮不自行实施。如果Owner要改变既有冻结规则或扩大兼容/存档承诺，需新指令，不能由审计推断。

## 10. Release Matrix

PASS只表示本列证据覆盖的审计层次；旧Gate验收为历史证据，不声称本轮执行过完整Gameplay。最终整合未测项按NT编号保留。

| Area | Status | Evidence | Blocker | Next Action |
|---|---|---|---|---|
| Core Registry | PASS | 当前双端120行ID与Manifest逐项相等 | 无 | 候选包保持计数 |
| Crops / acquisition | PASS | CropKind/worldgen/loot/交易代码；Gate3最终报告 | 无 | NT-01新世界串联 |
| Fishing | PASS | 两端钩子追加同一fish池；Gate3修正；数据加载 | 无（KI-03兼容边界） | NT-01，不扩大兼容 |
| Villager acquisition | PASS | UUID随机0–2作物、关键三商品保证；最终交易代码 | 无 | NT-01/02 |
| Fermentation | BLOCKED | Gate4链可达；本轮两端胡萝卜拒收复现 | RB-01 | Owner批准最小一致性修正 |
| Oil Press | PASS | 3Recipe真实输入/结果、100tick/保存代码；Gate5 | 无 | NT-01/02/04 |
| Sausage drying | PASS | 悬挂/loot/48000有效tick及最终Gate6规则 | 无 | NT-01/04 |
| Goose | PASS | 生成/成年loot/food tag；Gate7/7.1最终规则 | 无 | NT-01/04 |
| Roasting Oven | PASS | 4烧制+4切板→3份；Gate8/8.1 | 无 | NT-01/03/04 |
| Steamer | PASS | 4Recipe、water_bottle、Gate9/9.1 | 无 | NT-02/03/04 |
| Clay Pot | PASS | 6Recipe、粥3份/锅巴、Gate10/10.1 | 无 | NT-01/02/04 |
| Wok | PASS | 8Recipe阶段、22食品核对、Gate11最终 | 无 | NT-01/02/04 |
| Grocer | PASS | 正式9商品、shelf recipe、Gate12最终 | 无 | NT-01/02 |
| Cookbook | PASS | 本轮28条运行时对照；Gate13真实客户端证据 | 无 | NT-03最终包 |
| Survival completeness | PASS | 全75获取图；0 unreachable；所有机器有crafting | 无 | NT-01实际连贯生存 |
| Translation | KNOWN ISSUE | 226键×3、当前UI齐全；内部Tag名称缺1组 | 无，KI-02 | 可后续补Tag名，不挡当前UI |
| Resources | KNOWN ISSUE | 386引用/335data引用/模型loot齐全；开发美术 | 无，KI-01 | NT-03；美术polish另排 |
| Save compatibility | NEEDS TEST | 7BE保存、GooseDomestic、原Gate局部新JVM证据 | 未确认新缺陷 | NT-04最终混合存档 |
| Fabric | PASS | Java21 clean build/pins/服务器数据成功 | 无 | NT-03/05 |
| NeoForge | PASS | Java21 clean build/pins/服务器数据成功 | 无 | NT-03/05 |
| Dedicated Server | PASS | 本轮两端Done→数据探针→正常保存退出，exit0 | 无 | NT-02/04/05完整整合 |
| Release JAR | PASS | 无audit/第三方类资源/本地路径；58Recipe；SHA等于基线 | 无 | NT-05正式候选 |
| Documentation | KNOWN ISSUE | Stale清单及全关键词台账；当前问题不被旧PASS遮盖 | RB-01在实现，非靠改文档关闭 | 保留历史；后续更新当前摘要 |
| Git hygiene | PASS | 基线干净且dev分支；无误跟踪运行目录/JAR；ignore验证 | 无 | 审计改动待Owner审阅 |

## 11. 构建、专服、Git及证据

实际执行（PowerShell7 / Java21；所有审计世界均隔离localhost，复用已有Owner接受的EULA）：

```powershell
./common/src/audit/Prepare-Gate140Servers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate140Audit :fabric:runServer :neoforge:runServer
./common/src/audit/Invoke-Gate140Inventory.ps1
./common/src/audit/Invoke-Gate140Survival.ps1
./tools/gradle21.ps1 -UseSystemProxy clean :common:compileJava :fabric:build :neoforge:build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
./common/src/audit/Invoke-Gate140DataGuard.ps1
```

两端专服均有 `GATE140 DATA AUDIT SUCCESS`，共58Recipe；该标记表示审计采集成功，**不表示RB-01修复**。22食品+锅巴两端断言通过。build exit0，5个精确锁定模组制品SHA通过；Minecraft1.21.1、Java21、Gradle9.5.0、ArchitecturyPlugin3.5.170/Loom1.17.493/API13.0.11、FabricLoader0.20.1/API0.116.17、NeoForge21.1.265、FD Fabric3.3.6+refabricated/NeoForge1.3.4保持不变。

| 正式JAR（未改版本） | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate13.1.jar` | `8eb49041c58869d73e0222d9ce2f5c7b51bf11bbca84d1047d9ab8e44d4c8f39` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate13.1.jar` | `c227159be954afe0bcfc5ab69ca451d9fde35f33bd91770cc359bca8122c32cc` |

与Gate13.1原SHA完全相同。release守卫检查Java21 class65、生产metadata、不含audit/test类/fixture资源/嵌套第三方JAR；补充扫描无第三方assets误打包、无本地用户绝对路径。资源引用Vanilla路径不等于复制其素材。

Git：审计开始工作区干净，HEAD/origin为Gate13提交；当前仍dev分支。本轮改动仅审计Java/PowerShell、build.gradle两行审计参数接线、Gate1Audit一行入口及文档；生产src/main零改动。Git没有跟踪.tools/run/saves/logs/screenshots/第三方JAR，唯一受跟踪JAR为GradleWrapper；开发美术PNG是正式资源，不误报成截图。check-ignore实际验证日志、双端run/eula/JSON、本地游戏mods、screenshots路径被排除。未读取账号文件。

本机原始证据（忽略、不提交）：`.tools/gate140-servers.log`、`gate140-build.log`、`gate140-release-guard.log`、`fabric/run/gate140-audit/gate140-runtime.json`、NeoForge对应文件及`.tools/gate140/`扫描结果。可审阅的无环境依赖清单在`docs/audit/gate140/`。

## 12. 是否可以进入 Gate14.1

**无架构性阻塞，可以在Owner审核后推进下一阶段；建议先批准RB-01定向修正，再对修正后的同一候选包执行Gate14.1全量整合。** 也可先安排不受RB-01影响的测试准备，但当前构建不能被判为最终V1通过。没有自动开始14.1/14.2，也没有发布。下一步是Owner审阅这份“还缺什么”的清单。


