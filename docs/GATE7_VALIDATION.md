# Gate 7 — Goose

> 当前更新：Gate 7 post-adjustment，`0.1.0-gate7.1`。新增普通生/熟鹅肉，**1 Raw Goose → 3 Raw Goose Meat**。整鹅掉落与原烧鹅生坯不变，Goose AI/生成/繁殖/水陆/Domestic 不改；最新增量验证和正式包见文末。下面主体验收记录保留为历史。

2026-10-26；版本 `0.1.0-gate7`；分支 `dev/v1-implementation`。先完成 Gate 6 收尾，再只实现 Goose，未进入 Gate 8。

## Gate 6 收尾

单独提交 `739b8f5 fix: reject initial sausage placement in water`。两端 `-Pgate6PlacementAudit` 定向验证通过：已有源水/流水位置拒绝放置、不扣原料、不替换水；木板、石头、铁块底面均可挂，沿用 `Block.canSupportCenter` 而非木材白名单；已挂腊肠 123 tick 后灌水等 100 tick 仍为 123，抽水后 7 tick 正确变为 130。正式双包 build 与无 audit 泄漏检查通过，详见 [Gate 6 验收](GATE6_VALIDATION.md)。没有跑 Gate 2–6 全量回归。

## 自然生成

注册唯一 `cantonesedelight:goose` Entity Type，分类 Creature。`cantonesedelight:has_goose` 以 `replace:false` 列出 8 类 biome：river、swamp、mangrove_swamp、plains、sunflower_plains、forest、birch_forest、meadow。湖泊不是独立 Vanilla biome，使用上述陆地 biome 的淡水岸边条件覆盖。

初始权重 **6**，目标群体 **2–4**，原版 AgeableMob 群体带 15% 幼体机会。上限/地形/放置失败可能使实际群体不足目标数，沿用原版生物生成行为。追加通过 Architectury `BiomeModifications.addProperties(...addSpawn...)`，没有删除或替换 Vanilla/其他 Mod Entry，没有自制循环刷怪器或修改动物 cap。

实际候选点仅主世界，非 Ocean biome，光照 >8，站在 Dirt 类、沙、砂砾或泥地，候选本身不在水中，并在水平 ±5 格方形、垂直 ±2 格范围有水。局部搜索只读取已加载 chunk；不会主动加载邻区。Nether / End、海洋深水和无水内陆拒绝生成。旧区域在符合原版 cap/生成条件时也可生成，新 chunk 的生物群体生成同样可用。

## 行为与平衡初值

Goose 直接继承 Vanilla Animal，未继承 Chicken 或 TamableAnimal。没有鹅蛋、Owner UUID、驯服、坐下、宠物跟随、骑乘或背包。生命 **10 HP**，攻击属性 **2 HP**；真实无护甲目标测试掉 2 HP，仍遵守原版难度/护甲/玩家出生保护。Attack Knockback 属性 0.2，原版攻击结算提供轻微击退。

| 参数 | 野生成鹅 | 玩家繁殖成鹅 | 附近有幼鹅的成鹅 |
|---|---:|---:|---:|
| 警告距离 | 3 格 | 2 格 | 5 格 |
| 警告后继续靠近的等待 | 40 tick | 60 tick | 20 tick |
| 进入攻击的接近距离 | 1.75 格 | 1.25 格 | 2.5 格 |

CALM 游荡、小群靠拢、水边寻路和诱食。玩家检测每 10 tick，仅局部范围且须看得见；WARNING 面向玩家、停下普通游荡、发声、展翅。退到警告半径 +0.75 格外或被遮挡会恢复 CALM。没有幼鹅且未被激怒时，手持合法食物可正常接近/诱食；食物不会取消已发生的攻击或关闭幼鹅保护。

主动攻击成鹅会立即反击，并一次查询 **10 格内成年鹅**响应；不递归传播。伤害幼鹅也会通知附近成年鹅；Baby 自身只逃避/跟随，不主动攻击。保护检测每 20 tick 查询 6 格内幼鹅，不扫描整个 biome。

追逐至多 **200 tick**。玩家离鹅超过 12 格、鹅离本次起点超过 12 格、目标死亡/Creative/Spectator，或连续 40 tick 不可见时结束。当前目标反复打它不会延长同一轮追逐。恢复 CALM 后有 200 tick 普通接近宽限；再次主动攻击仍会触发反击。

## 水陆、繁殖和持久化

- 单一原版 `AmphibiousPathNavigation`，将水/水边寻路成本设为可通行；无需导航切换。水中增加小型服务端浮力，使身体在水面附近而非沉底。只在碰岸壁且导航目标为陆地时补小幅上浮，解决初期 NeoForge 卡在岸边的问题。
- Calm 状态的水/岸目标只做最多 24 次附近候选检查；群体靠拢只查 8 格内邻居，没有迁徙或首领框架。幼鹅沿用 FollowParentGoal。
- `goose_food` 包含黄豆、豆粕、小麦种子、南瓜种子、西瓜种子、甜菜种子。六种食物都通过实际 TemptGoal 跟随，以及两成鹅消耗 2 份食物进入 Love、产 1 幼鹅的测试。没有新饲料 Recipe。
- 原版 BreedGoal / Animal 生育流程；父母进入 **6000 tick** 冷却，幼鹅初始年龄 **-24000 tick**，正常长大，也沿用原版食物加速成长方式。冷却期间再喂不会立即再繁殖。
- 繁殖出生只多存一个 `Domestic` 布尔值。对所有玩家的普通靠近稍宽容，仍保护幼鹅、被攻击反击；不绑定繁殖者 UUID。年龄、健康、Love/冷却等走原版 Animal 存档，瞬时警告/攻击目标与计时不保存，加载后回 Calm。

原版 Animal 的繁殖归属统计字段（如 LoveCause）仍沿用原版；它不作为主人身份，也不参与本模组的亲和度、仇恨或指令逻辑。本模组没有增加 Owner 字段。

## 掉落、声音与开发资源

成年每只 **1 `raw_goose` + 0–2 Vanilla Feather**，幼鹅两者均为 0，不掉鹅蛋。通过真实死亡/原版 LootTable 结算，不是仅解析 JSON。沿用 Vanilla Animal 经验行为。原有烧鹅生坯配方未改动；主体验收时未加入分割肉，后续仅按文末 post-adjustment 增加普通生/熟鹅肉，不新增烧鹅/烧炉 Recipe。

原生 GooseModel/GooseRenderer：长颈、白身、橙嘴脚、黑眼，复用 Vanilla white wool 材质并以顶点着色制作开发外观；幼体半尺寸，Warning 展翅，Attack 颈部略前倾。没有新增位图、动画库、复杂 Renderer 框架或第三方类。Fabric 使用公开 EntityRendererRegistry，NeoForge 使用原生 RegisterRenderers 事件。

临时声音：普通 Parrot Ambient；Warning 高音 Goat Ambient；Attack Fox Aggro；Hurt/Death Parrot Hurt/Death。声音和美术均可留待后续 Polish。

## 双端专项验收

| 验证 | Fabric | NeoForge |
|---|---|---|
| 唯一 Goose、42 Item/22 Recipe 保持，无 Egg/宠物继承 | 通过 | 通过 |
| CALM→WARNING→ATTACK，先警告再近身攻击 | 通过 | 通过 |
| 退开结束警告、12 格离开结束攻击、200 tick 固定上限 | 通过 | 通过 |
| 主动攻击反击、10 格成年响应、19 格外不被递归激怒 | 通过 | 通过 |
| 幼鹅不攻击，附近成年保护增强；Domestic 更温和仍反击 | 通过 | 通过 |
| Creative / Spectator 目标排除；真实无护甲目标掉 2 HP | 通过 | 通过 |
| 8 类正确 biome 追加、权重 6、群体 2–4，原牛猪羊鸡 Entry 保留 | 通过 | 通过 |
| 真实 Vanilla chunk-generation 自然生成路径，非 summon | 通过 | 通过 |
| 实际入水、60 tick 保持水面且健康/空气正常、重新上岸 | 通过 | 通过 |
| 六食物真实诱食 Goal、原版两亲繁殖/冷却/幼体长大 | 通过 | 通过 |
| 12 成年 +12 幼鹅实际死亡掉落边界，无 Egg | 通过 | 通过 |
| 新 JVM 读取年龄、健康、冷却、Domestic，仇恨不恢复 | 通过 | 通过 |
| 实际联网客户端成年/幼体模型、材质、Domestic/AGE 同步 | 通过 | 通过 |
| 客户端实际接近/继续逼近/逃离，观察三态和恢复 Calm | 通过，exit 0 | 通过，exit 0 |
| 正式 Java 21 build、五个锁定依赖校验、无 audit/第三方类泄漏 | 通过 | 通过 |

自然生成夹具位于实际 birch_forest，使用原版 `NaturalSpawner.spawnMobsForChunkGeneration`，仍经过地形、生成注册谓词、碰撞和 finalizeSpawn。固定随机源下两端各 **241 次控制 roll 共生成 7 只，单次最多 4 只**。测试不是 `/summon`，但也不宣称完成长期野外概率统计或大养殖场性能压力；生产代码仍完全由 Vanilla 正常生成/cap 驱动。兼容性通过追加 API 和实际保留 Vanilla Entry 证明，未声称测试所有第三方组合。

行为阈值/繁殖/死亡部分在隔离服务器中直接调用正式方法，水陆物理、六食物跟随与真实客户端行为使用正常服务器 ticking。幼鹅成长测试把年龄置 -1 再调用正常 age step 验证成人边界，不声称真实等待 20 分钟。

重启夹具通过原版 entity-region 存储：Domestic 成鹅冷却 6000、幼鹅年龄 -12345/健康 7、野生成鹅正常成年。新 JVM 加载后检查保存值加减正常已加载 entity.tickCount，避免把正常成长误判为丢失。攻击中的成鹅重启后回 Calm；Domestic 不丢、不变成驯服状态。

两端联网截图已目视检查：calm / warning / attack / escaped / baby。使用已有本地环境的隔离副本、离线开发身份、localhost 25589/25590；未读取账号信息或改用户存档。测试过程中的 fake players / 临时 tickets / 固定位置 / 加速与 NoAI 夹具均只在 audit 源集。

## 证据、复现与正式包

日志在忽略目录 `.tools/`：

- `gate6-placement-finish.log` / `gate6-placement-finish-build.log`
- `gate7-server-console.log`：两端 `GATE7 SERVER AUDIT SUCCESS`
- `gate7-reload-console.log`：两端 `GATE7 DISK RESTART SUCCESS`
- `gate7-food-follow.log`：两端 `GATE7 FOOD FOLLOW SUCCESS`
- `gate7-client-{fabric,neoforge}-server.log`：`GATE7 NETWORK CLIENT SERVER SUCCESS`
- `gate7-client-{fabric,neoforge}-launch.log` 及隔离客户端 stdout：`GATE7 CLIENT NETWORK SUCCESS`、exit 0

```powershell
./tools/Prepare-Gate7AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate7Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate7Audit -Pgate7Reload :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate7Audit -Pgate7FoodAudit :fabric:runServer :neoforge:runServer build
# 客户端专项：先起一种 Loader 的服务，在另一终端连接匹配的隔离环境。
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate7Audit -Pgate7ClientServer :fabric:runServer
./tools/Start-LocalClient.ps1 -Environment '.tools/gate7-client-fabric' -ModJar 'fabric/build/libs/cantonesedelight-fabric-0.1.0-gate7.jar' -Gate7Audit -AuditServerPort 25589
# NeoForge 对应 :neoforge:runServer、.tools/gate7-client-neoforge、25590。
```

隔离客户端需先复制已有版本 JSON/JAR、依赖 mods 与 options。收尾将测试包移出 mods、归档 `.tools/gate7-evidence/`，再以不带 audit 参数的 `clean build verifyPinnedModArtifacts` 和 `tools/Verify-ReleaseJars.ps1` 重建正式双包。没有第三方 JAR、存档或审计类入库/泄漏。

以上收尾已完成：正式双包 build、5 个依赖 hash、Java 21 与无 audit/第三方类泄漏检查均通过；两个手动入口 `-CheckOnly` 通过且自动选当前 Gate 7。正式构建日志 `.tools/gate7-release-build.log`；依赖版本仍沿用 Gate 1，未新增库。两个隔离客户端/专服均已正常退出，审计包已移出 mods。

| 正式包 | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate7.jar` | `b9acf938ef86c2033b6579ef7b40d6f88dd5770bb2febbc18728770dfb8e79eb` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate7.jar` | `40a32aa187b74b2a243a058c12882aabe3da56f2ae87eeb36d13b7650da967a6` |

新增 Mod Entity 没有旧版存档可迁移，Vanilla 启动日志会提示没有注册专属 DataFixer；本次实际新 JVM 存档验收通过，不为消除此提示修改全局 Vanilla schema。将来若改变 Entity ID/NBT 结构或跨 Minecraft 版本，需要单独设计迁移。大群体性能、最终音效/美术和全部第三方组合留待对应 Polish，不是本 Gate 未决 Gameplay 决定。

## 修改范围、下一阶段

新增 Goose Entity/注册/属性/生成谓词、一个追加 biome tag、六食物 tag、成年/幼体 loot、客户端原生模型/Renderer 与名称；新增 Gate 7 专项验证、准备与可选客户端入口；版本和规格/计划/风险/Survival/README 同步。仍为 42 Item /15 Block /3 BE /1 Entity /2 Recipe Type 与 Serializer /1 Menu /22 own Recipe。依赖沿用 Gate 1。

建议 Gate 8 独立聚焦 Roasting Oven：先冻结挂槽/共享燃料/容器与拆卸守恒，再按已经冻结的四种烧味生坯实施烧制；这只是建议，当前不实现、不开始 Gate 8。没有需要所有者选择的新 Gameplay 冲突，不合并 main。

## Gate 7 post-adjustment — ordinary goose meat

版本 `0.1.0-gate7.1`。只新增 `raw_goose_meat`（生鹅肉）与 `cooked_goose_meat`（熟鹅肉）；现有 `raw_goose` 改显示名为 Whole Raw Goose / 整只生鹅，以区分整鸟与分割肉，原属性、实体掉落和烧鹅生坯用途不变。没有修改 GooseEntity、GooseSpawning、Goose loot、繁殖食物或原烧鹅生坯 Recipe 文件。

**1 Raw Goose → 3 Raw Goose Meat**

| 路径 | 投入/产出 | 时间 | Recipe XP |
|---|---|---:|---:|
| FD Cutting Board | 1 整鹅 + `c:tools/knife` → 3 生鹅肉 | 原生切板交互 | 原生默认 |
| Furnace | 1 生鹅肉 → 1 熟鹅肉 | 200 tick / 10 秒 | 0.35 |
| Smoker | 1 生鹅肉 → 1 熟鹅肉 | 100 tick / 5 秒 | 0.35 |
| Campfire | 1 生鹅肉 → 1 熟鹅肉 | 600 tick / 30 秒 | 0.35 |

时间以 20 TPS 为基准。经验发放保持 Vanilla：熔炉/烟熏炉积累 Recipe XP，营火不会额外发放经验。没有定制烹饪系统、容器、反向拼整鹅配方、骨/羽毛/内脏副产品。成年实体仍掉 1 整鹅和现有 0–2 羽毛，绝不直接掉分割肉。

食物直接复用 Vanilla FoodProperties：生肉 nutrition 2、实际 saturation 1.2，30% 概率 Hunger I /600 tick；熟肉 nutrition 6、saturation 7.2，无效果。不是 1.2/7.2 的 saturationModifier：相应原版 modifier 为 0.3/0.6。熟肉只对齐普通 Cooked Chicken，不带特色菜增益；特色烧鹅的实现/平衡留在后续批准范围，没有在本次改动中调整。

模型复用 Vanilla raw/cooked chicken 图标作为开发占位，没有新增第三方美术或依赖。en_us/zh_cn/zh_hk 已区分整鹅与生熟肉。共用数据位于 common；canonical tags `c:foods/raw_meat` / `c:foods/cooked_meat` 以 `replace:false` 追加，名称已核对两端锁定 API，未采用旧的 plural typo 别名。

本次只运行 `-Pgate1Audit -PgooseMeatAudit` 的增量专服：两端各真实死亡 3 次确认整鹅=1、分割肉=0；枚举当前 Knife tag 的 5 种刀具，逐个检查唯一 FD Recipe lookup、Shears 拒绝、两次切板分别耗 1 整鹅、总产 3/6 生鹅肉、刀具保留且损耗 1/2 耐久、全部 ItemEntity 均为目标肉而无副产品。没有新 API hook 或硬编码生产刀具 ID。

原烧鹅生坯按冻结的 8 配料实际走 ResultSlot，消耗 1 整鹅、产原生坯，4 个调味瓶余留物守恒；分割肉不能替代整鹅。全部加载 Recipe 中没有产 `raw_goose` 的 Recipe，因此不存在分割肉逆向还原。熔炉/烟熏炉实际加工堆叠输入，分别验证第 199/99 tick 无产物、第 200/100 tick 出 1、下一周期出第 2，原料和结果准确；营火实际插入耗 1，第 599 tick 无结果，第 600 tick 出 1，余下手持输入保留。

日志 `.tools/goose-meat-post-server.log` 两端均有 `GOOSE MEAT POST AUDIT SUCCESS`、exit 0。资源专用客户端仅检查整鹅与两种新肉的 3 个 baked models/纹理及三语言数据，不执行原 Gate 2–7 Gameplay 套件。旧审计只同步 Item/Recipe 总数断言（44/26），没有执行完整回归。

当前总数：44 Item（42 独立 Item ID +2 功能 BlockItem）/15 Block/3 BE/1 Entity/2 Recipe Type 与 Serializer/1 Menu/26 own Recipes。增加的 4 条为 1 切板 +3 Vanilla 烹饪，无新 Recipe Type。手动入口按 mod_version 自动选择 7.1。

两端资源客户端均记录 `GOOSE MEAT CLIENT RESOURCES SUCCESS ... checkedItems=3 languages=3`、exit 0，日志 `.tools/goose-meat-client-{fabric,neoforge}-launch.log`，原始 stdout 与测试包已归档 `.tools/goose-meat-post-evidence/`；注入 audit 包已移出隔离客户端 mods。

正式不带 audit 参数的 `clean build verifyPinnedModArtifacts`、`tools/Verify-ReleaseJars.ps1` 全部通过，五个锁定依赖 hash 不变、Java 21、无 audit/test 或第三方类/嵌套 JAR 泄漏；两端手动入口 `-CheckOnly` 通过。日志 `.tools/goose-meat-post-release-build.log`。没有新增依赖、实体行为或后续 Gate 内容。

| 正式 post-adjustment 包 | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate7.1.jar` | `6c96264f71c97fae2d0df2ab389f1306bb93226f418298131a64a3d8ea1c01c9` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate7.1.jar` | `8d40b6966681b7c515148f3cbed9e4025d0d2cd3013c2ced79352721f889f306` |

本次文件分组：

- 注册/版本：`registry/ModItems.java`、`gradle.properties`。
- Recipe：`cutting/raw_goose.json`、`smelting/cooked_goose_meat.json`、`smoking/cooked_goose_meat.json`、`campfire_cooking/cooked_goose_meat.json`，均位于 common 数据目录。
- 资源：两种新肉的 Item Model，en_us/zh_cn/zh_hk，`c:foods/raw_meat` / `c:foods/cooked_meat` Tag；没有新贴图二进制。
- 增量验证：`GooseMeatAudit.java`、`GooseMeatClientAudit.java`、原审计分发入口、旧清单数量断言、`build.gradle`、`Prepare-GooseMeatAuditServers.ps1`、`Start-LocalClient.ps1` 可选开关。
- 文档：权威规格 §4/§12.11、本验收记录、Survival 清单、实施计划、冲突/风险记录、README。

`GooseEntity.java`、`GooseSpawning.java`、实体 loot、goose_food 与原 `crafting/raw_roast_goose.json` 的 Git diff 均为空。Gate 8 未开始。
