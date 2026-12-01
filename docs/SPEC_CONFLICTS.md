# Gate 0 — Gameplay Spec 冲突与歧义

> Gate14A.0（2026-10-28）：Owner撤销“开发美术/声音可作V1非阻塞Known Issue”的旧裁定，明确重分类为**RB-02 Final Art & Visual Assets / Release Blocker**。这不推翻旧Gate功能验收事实；只提升当前发布标准。RB-01保持CLOSED；Gate14.1暂停。当前美术需替换/打磨/签核的内容见 [完整清单](GATE14A0_FINAL_ART_INVENTORY.md)，不借审计改变玩法、数值或Recipe。

> Gate14.0.1（2026-10-28）：**RB-01 CLOSED**。按Owner明确批准的FoodProperties OR既有cooking_ingredients接受普通材料，不依赖真实Recipe候选；水只受既有单charge容量约束。错误组合保持准备/可撤回，唯一完整原料+水匹配才封坛且失败无配方提示。未改两配方/时间/产量/容器/密封状态/存档结构，双端定向与新JVM验证通过。无新玩法歧义或Owner TBD；[Gate14.0.1](GATE1401_VALIDATION.md)。下方RB-01开放记录为修正前历史。

> Gate14.0（2026-10-28）：确认现存跨Gate冲突RB-01：规格§2.1/§9.7要求后续迁移，但生产发酵坛仍用实际候选过滤投料/加水及缺料提示；两端空坛拒收胡萝卜已复现。其余已关闭Gate参数/菜谱/份数/交易与当前数据一致。旧锅铲战斗愿景按最终Gate112/113保持既有属性的要求记录为Stale，不借审计增加武器功能。旧C-02–05/C-07“未决”结论不能直接重开，逐项历史裁定见 [Gate14.0](GATE140_RELEASE_AUDIT.md)。本轮只记录，不改变Gameplay。

> Gate13.1：未发现未解决的正式权威/生产Recipe冲突。发现旧§15.3行文示意曾写先虾酱后通菜，但Gate13.0的§15.0已明确示意不是阶段权威，Gate11.2生产JSON/§5.4/Validation始终一致为通菜+蒜→虾酱。记录并清理过时示意顺序，不改Gameplay，不将其录为配方，也无需新的Owner玩法选择。正式来源按生产Recipe优先逐条核对；缺失/无法读取的source会停止对应条目而不猜测，本轮28条全部通过。无Cookbook Owner TBD。见 [Gate13.1](GATE131_VALIDATION.md)。下方为历史记录。

> Gate13.0：不改变Cookbook正式ID/stack1/Grocer获取，仅将普通Item换成Dedicated-safe只读使用类。权威目的“完整指南”是最终内容目标，本轮按Owner明确范围保留五分类为空，不自动扫描58条Recipe，不设解锁。旧规格§15.3写作风格示例不直接转作正式阶段数据；13.1编辑资料须以当前机器Recipe为玩法权威。测试条目全部审计隔离，正式生产零条目；无新增Gameplay设计冲突或需要Owner选择的基础架构问题。见 [Gate13.0](GATE130_VALIDATION.md)。下方为历史记录。

> Gate12.1：Owner已冻结九商品具体销售参数及货架合成，覆盖12.0空正式表与Cookbook早期建议。Expert/Master无新增商品、无批量折扣、无买回是正式V1范围，不再TBD。基础价冻结但原版需求/声望/折扣继续动态调整实际价格，不能把动态价格当成参数冲突。原版按级抽2条被12.0已建立的Grocer专用全部追加路径绕过，达到等级9核心商品稳定存在，无其他职业变化。无Grocer Owner TBD。见 [Gate12.1](GATE121_VALIDATION.md)。下方为历史记录。

> Gate12.0：当前75计划Item中此前缺少的是货架BlockItem，Cookbook并未缺失；本轮仅加grocery_shelf，九商品无重复。三等级各3种商品若直接交给Vanilla候选池可能只抽2种；框架按权威关键商品稳定可得原则预留Grocer专用已达等级完整追加，正式参数为空，不生成任何价格条目。Fabric实际名称键entity.minecraft.villager.grocer、NeoForge为entity.minecraft.villager.cantonesedelight.grocer，三语言均覆盖；仍是同一职业ID。旧规格Cookbook12–16绿宝石只是历史建议，不是已批准定价。Gate12.1前还需明确货架Survival来源。见 [Gate12.0](GATE120_VALIDATION.md)。下方为历史记录。

> Gate11.3：八菜食品属性及Wok/锅铲合成全部获Owner冻结，Gate11.2两项TBD已关闭，无剩余Wok Owner TBD。Owner逐菜表为5道有Vanilla Buff、3道无；按明确逐菜表执行，验证条目“四道/四道”视为计数笔误。Wok有序图实际7铁+1棍，锅铲1铁+2棍；沿用Vanilla有序镜像/平移规则，无无序替代。未来Grocer调味料获取是既有后续范围，不阻塞Gate11关闭。见 [Gate11.3](GATE113_VALIDATION.md)。下方为历史记录。

> Gate11.2：Owner明确冻结新8道阶段表，覆盖旧§5.4中大虾/炒面/姜葱牛肉/两种通菜的早期分阶段顺序；统一使用最新表且不保留并行旧配方。任意普通物品投料、Stage2后缀LIFO与两次有效翻炒各1耐久覆盖11.1对应规则；油量/时间/拆锅已正式确定。发现Owner所称“8道菜现有FoodProperties/Buff”实际尚不存在，八个ID只有manifest声明；本轮补齐原ID注册并保留无FoodProperties状态，不自行定义食品平衡。仍需Owner冻结八菜食品属性以及Wok/锅铲合成。见 [Gate11.2](GATE112_VALIDATION.md)。

> Gate11.1：已向Owner报告“开始后全部禁止投料”与原§5.1冲突；Owner最终选择B，Stage1烹饪锁料，第一次翻炒后开放Stage2投料，第二次有效锅铲后再次锁料。两个阶段各一次有效翻炒，没有第三次要求。未完成拆锅暂返原料+预留油，完成/过火返成品，烧焦返黑糊糊，余油随单个Wok保留；该最小安全中断/余油规则仍待Owner最终确认。油量、时长、窗口和工具耐久正式平衡留Gate11.2，正式包未安装测试参数或占位菜谱。见 [Gate11.1](GATE111_VALIDATION.md)。

> Gate11.0（2026-10-27）：未发现阻碍两阶段主动翻炒设计的架构冲突。wok_spatula/burnt_mess已经存在，沿用原ID及属性，不重复注册。阶段与翻炒标记只是存档预留；原料顺序被保留，但没有擅自改变权威规格“同阶段内无序、阶段顺序有意义”的匹配规则。旧规格的油量/烧焦窗口建议不作为本轮已冻结数值，不实现完整流程或八道菜。未来每阶段一次主动翻炒仍为必要条件。见 [Gate11.0](GATE110_VALIDATION.md)。

> Gate10.1（2026-10-27）：Owner明确六道砂煲菜使用现有FD Comfort，加各自指定的单一Vanilla效果；这只适用于砂煲菜，不改变烧味份装及蒸菜的Nourishment。锅巴无效果。7 Brick有序配方输出为现有cantonesedelight:clay_pot（Owner文字输出省略路径，按明确砂煲上下文执行）。五项TBD全部关闭，无新待决玩法冲突。见 [Gate10.1](GATE101_VALIDATION.md)。下方旧TBD为历史记录。

> Gate10：Owner更新全局探索原则：GUI可允许任意物品，无GUI世界厨具可按广义料理原料粗分类，但绝不能以实际Recipe候选过滤。Clay Pot实施FoodProperties OR独立宽泛tag；Steamer任意输入保持，Wok/Crock仅更新未来规格/迁移说明、不改代码。锅巴旧临时2饥饿值不是本阶段冻结值，按Owner明确TBD撤去FoodProperties。六菜食物值/效果、锅巴食物值/效果、砂煲合成均保留TBD。READY米饭拆除返未取米饭及其保证锅巴；已返容器不重放，水不变回瓶桶。没有新增需要Owner决定的冲突，详见 [Gate10](GATE10_VALIDATION.md)。

> Gate 9.1：两个蒸笼 Owner TBD 均已关闭，食品属性/效果见权威§8.9。合成图为6竹子而文字原写4，已询问 Owner 并最终选择按图有序 `BSB / B B / BSB`，即6 Bamboo+2 String→1，不保留4竹子方案。无未解决的新Gameplay冲突；蒸笼主体及既有系统未改。原先“通过后继续下一Gate”的不完整指令已被补充指令明确替换为“完成Gate9.1后停止”。

> Gate 9：Owner 冻结蒸笼共享水 1200/3600/7200、每实际推进层每 tick 耗 1、水瓶是蒸水蛋额外原料、任意待加工原料可进入、唯一完整匹配才开始、暂停保持锁定、结构变更关闭 GUI、拆主层水丢失。发现“插底/合塔会改变水归属甚至突破容量”的未定义边界后已询问；Owner 最终选择 **只允许顶部叠层，禁止插底及合塔**，实现为放置失败且不耗物/水。没有水迁移/合并机制。仍只保留两个原定 Owner TBD：四菜 Nutrition/Saturation/Buff；蒸笼 Survival 合成。发酵坛探索一致性另排小调整，本 Gate 不改代码。详见 [Gate 9](GATE9_VALIDATION.md)。

> Gate 8.1：Owner 明确把四个既有可食挂炉成品改为不可食整件中间品，并新增四个最终份装 ID；原 12/10/10/8 数值已从当前规格取消。全链统一为 `Raw Roast Item → Roasting Oven → Whole Cooked Roast → Cutting Board → 3 Portions`。§4.2 四份装仍代表原四菜，整件另列中间品；完整 V1 75 Item /22 菜肴，本阶段 53 Item /35 Recipe。份装营养、倍率、Nourishment 与 Vanilla 效果为本轮冻结值，覆盖 §22 一般可调规则。两端技术验证无新 Gameplay 冲突，无需 Owner 新决策；不改挂炉、Goose、普通鹅肉或下一 Gate。

> Gate 8：本轮 Owner 明确把旧 §7“无 GUI、四挂位、世界收取”改为“GUI、三通道七槽、全部菜单操作”。权威 §7、Menu manifest 和验收条目已统一替换。四种生坯及原配料不变。燃料余热暂停、单次 Shift 仅一生坯、容器余留物与单通道堵塞均按本轮规定实现；没有需要 Owner 决策的新 Gameplay 冲突。商人调味料仍留后续 Gate，不以新配方绕过。没有进入下一 Gate。

> Gate 7 post-adjustment：所有者明确允许 generic 生/熟鹅肉两项，替代早期笼统“不分割”的理解；不增加胸/腿/骨/内脏等细分。`raw_goose` 为整只处理好的生鹅，保留原烧鹅生坯用途；1 整鹅不可逆切 3 生鹅肉，成年鹅不直接掉肉块。食品仅 Chicken/Cooked Chicken 级别，特色烧鹅仍属后续阶段；无待决冲突。

> Gate 7 更新：所有者明确 domestic/bred 可用单一布尔值而不引入 Owner UUID；因此 §12.5 原来“只对繁殖者更温和”的建议改为对所有玩家稍宽容，幼体保护和被攻击反击仍生效。生成初值统一 2–4、权重 6，具体状态阈值记入 §12.10。没有待决定 Gameplay 冲突。Gate 6 收尾已经拒绝源水/流水目标，允许既有悬挂被水淹后暂停；支撑没有木材白名单。

> Gate 6 更新：C-02 按所有者本轮要求收敛。四档 AGE 仅负责视觉；技术性最小 BE 保存整数有效 tick，避免丢失阶段内进度。不新增 Item ID、GUI、Recipe Type 或通用系统。全局天气和水为完整有效条件，不额外要求看天空或邻接空气；旧 §11 的含糊空气暴露项已同步。其他未实现系统不在本 Gate 扩展。

> Gate 5 更新：本阶段无待所有者决定的 Gameplay 冲突。机身开 GUI、上方实体把手启动；菜单打开与否不影响进行中的批次。油源严格限定三种；具体 4/8/8 投入、1 瓶油、黄豆 2 豆粕、100 tick 和 65% 堆肥为平衡初值，见权威规格 §10.7。NeoForge API 差异以 Loader 原生事件/数据映射解决，没有改变玩法。Gate 6 未批准。

> Gate 4（2026-10-26）：所有者已冻结早开返原料、有效 tick 计时、酱油空瓶逐份取出等规则。§9.7 记录本阶段交互与平衡初值，§16 记录取水/盐路线。熔炉 C-03 通过双端窄适配解决；发酵相关 C-04 通过上述规则收敛。水作为独立 charge，在早开时保留；空瓶可回收该水，既不凭空补容器也不扣留已返容器。其他后续系统歧义仍保留；Gate 5 未批准。

> Gate 3.1 所有者修正：彩椒限定空手摘果；虾/海鲈鱼进入原 fish 单次候选池；菠萝/海产保证、可种植作物为每 Farmer 最多两项的稳定随机便利交易。已同步权威规格并通过双端回归；没有覆盖钓鱼表、FD 交易或进入 Gate 4。

> Gate 3 更新：所有者明确批准葱/通菜 Knife 再生收获、彩椒摘果，替代旧规格的统一破坏收获规则；权威规格 §13.5 已同步。C-06 的缺水骨粉与耕地退化问题已在两端实现并验证。其余大型系统的未决项仍保留，见 [Gate 3 验收](GATE3_VALIDATION.md)。

> Gate 2（2026-10-26）：三种切板输入再次通过两端五种刀具预检查；新加工配方未发现竞争匹配。四种烧味生坯按 §18 完整配料实现。Cooking Pot 的水以原版水桶输入并返桶，豆浆使用 FD 容器槽装瓶、豆腐返玻璃瓶；没有增加凝固剂或改动 FD 交互。后续 C-02–07 不因基础加工通过而自动关闭。

> 2026-10-26 更新：所有者已批准 C-01 使用二次加工链，当前方案为 `minecraft:porkchop → farmersdelight:bacon → cantonesedelight:minced_pork`。C-03 的窄 Mixin 可行性已验证，正式海水瓶全生命周期仍待实现。Gate 1 历史证据见 [GATE1_VALIDATION.md](GATE1_VALIDATION.md)。

初审日期：2026-10-25；修订日期：2026-10-26。C-01 已按所有者明确决定同步修改权威规格并实施；其余技术约束与未决交互未因此改变。

## C-01 — 已批准解决：培根二次加工为猪肉馅

所有者于 2026-10-26 决定：保留 `farmersdelight:cutting/porkchop` 的 `minecraft:porkchop + knife → 2 farmersdelight:bacon`，新增独立 `cantonesedelight:cutting/bacon`：`1 farmersdelight:bacon + knife → 2 cantonesedelight:minced_pork`。规格 §17.1 已同步更新，取消先前同输入加工设想。

实施前已检查锁定的 FD Fabric 3.3.6 与 NeoForge 1.3.4 JAR：每份包含 106 条 Cutting Board JSON（含条件配方）；两端运行时各加载 105 条，并对 5 种已注册刀具逐配方测试，培根输入均无匹配。无需覆盖、Cleaver、Shift 选择或交互修改。运行验收和数量守恒证据见 [MINCED_PORK_AMENDMENT.md](MINCED_PORK_AMENDMENT.md)。

## C-02 — Gate 6 已收敛：四档 AGE 与精确有效时间

§4.12 不要求腊肠 BE，§11 以 AGE 0–3、约两天有效晴天加载时间表达成熟。仅四个 AGE 无法保存每一阶段内精确进度；长 scheduled delay 也不能表示整个间隔均处于晴天，世界时间差会造成离线追赶。random tick 能给平均时长，但不保证每根两天，且受 randomTickSpeed、模拟距离影响。

Gate 6 所有者允许必要的最小技术方案，并要求先说明原因和替代方式。实施前已说明：48001 种进度 BlockState 会导致大量状态，区块关联存储更复杂，scheduled delay 不能证明间隔内天气；采用单一 `DryingTicks` int 的专用 BE。权威规格 §4.12 / §11 已同步；没有库存、GUI 或通用 drying recipe type。实际验证边界见 [Gate 6 验收](GATE6_VALIDATION.md)，不再把本系统列为未决的“无 BE”要求。

## C-03 — 兼容性缺口，不是玩法不可实现：熔炉返瓶

§16 已明确警告原版熔炉不自动应用普通合成余留物。单条 smelting JSON 不足以实现盐+瓶双结果。拟验证仅针对 seawater_bottle 的结算 hook/Mixin，并保证两个 Loader、漏斗和满槽行为一致。若没有可靠窄适配，报告并停下；不能移除熔炉路线、吞瓶或用新机器替代。

## C-04 — 容器义务与可撤销输入的交互歧义

§5.5/6.6 允许开煮前撤销最后一项；§5.8/20 要求返容器。若插入时就把调料瓶还给玩家，撤销再返完整瓶装调料，会复制瓶。建议插入只保存完整 ItemStack，锁定/消费时才返余留物，撤销返原堆栈。油/水资源添加与可撤销配料分别处理。还需决定在两阶段间、破坏处理中锅具时返回哪些投入与余留物；不能以吞物品消除歧义。

## C-05 — “正常加载”与实际 tick 范围

§9/11 禁止强制加载与离线补算，但 Minecraft 的 chunk 驻留、block ticking、entity ticking 并不等价。建议以服务器正常 block-ticking 区域为有效进度范围；不能承诺只要磁盘 chunk 被读入就推进。睡觉、/time 修改不等于有效处理时间。需 Gate 1 验证并向所有者报告范围差异。

## C-06 — 已关闭：骨粉与通菜缺水暂停

Gate 3 明确：缺水时 Bone Meal 不生效。实现为拒绝 bone meal target，不消耗骨粉；同时阻止 random tick / growCrops / performBonemeal 推进。已有通菜允许下方耕地干化为泥土后继续存活，食材种植入口仍只接受耕地。有湿润耕地或土层/上一层、水平半径 4 格内的水时恢复生长。两端验证缺水暂停、不弹出、恢复水后自然生长和骨粉恢复，见 Gate 3 证据。没有灌溉或湿度新系统。

## C-07 — 其他需固定的交互边界（NV-13）

- 炒锅第二次锅铲启动后玩家离开或切换物品，如何收取“每成品一次”耐久；不在服务端保存失效手持引用。
- 蒸笼边界已由 Gate 9 Owner 冻结：增减层关闭所有受影响 GUI；仅顶部叠层，不插底/合塔、不迁移水；三层以上禁放不耗物。拆主层的储水直接丢失，不返瓶桶。蒸水蛋必须额外占一个真实水瓶原料槽，与共享蒸汽水分别守恒，返玻璃瓶。
- 食物成品是否带可返碗组件需统一；多份粥无需外加碗不能无意成为无限净产碗来源。
- 海水按 ocean biome 判定意味着海洋内玩家放置的水也可能有效；原版没有海水流体身份。不能声称能区分所有天然海水与搬运水。
- 发酵提前开坛 §9.5 用 may 表述，建议返原投入并清进度；封口动作、回收水与瓶、破坏输出都须明确。

## 未发现冲突的已核查项

22 菜肴与 8+6+4+4 分组一致；独立 items 22+12+15+5+4+4=62，加 7 BlockItems=69；blocks 7+6+6+1=20。四种生坯配方最多八项，不超过 3×3 crafting 容量。蒸笼单层最多六项配料（蒜蓉粉丝蒸虾为六项），不需扩槽。FD 番茄酱返碗符合“返还实际定义容器”，不应改成瓶。TBD 时长/数量/价格不属于必须改写 Gameplay 的冲突。

结论：C-01 和 C-06 已解决；C-02–05、C-07 的后续系统事项仍需对应验证或细节决定，禁止将它们悄悄转成 Gameplay 简化。
