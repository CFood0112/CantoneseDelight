# Gate 3 — Crops / Natural Acquisition 验收

日期：2026-10-26；版本 `0.1.0-gate3`；分支 `dev/v1-implementation`。本阶段按所有者粘贴的 Gate 3 授权实施，完成后停止，不进入 Gate 4。

## 本轮交付

- 六种食材本身变为可种植物品；没有独立 Seeds，也没有豆芽作物、菠萝作物或鱼实体。
- 注册规格中的 6 个 Crop Block + 6 个 Wild Crop Block；仍为原来的 40 个 Item，没有新 BlockItem / BE / Entity / Menu / Recipe Type。
- 三类收获：整株破坏、Knife 割取再生、彩椒摘果再生；通菜水环境暂停与恢复。
- 六种野生植物的追加世界生成；原版村庄农田少量追加黄豆、葱、蒜。
- Farmer 7 种、Fisherman 2 种按等级保证追加的兜底交易；正常钓鱼追加虾/海鲈鱼。
- 48 个作物 AGE 模型、6 个野生模型、48 张基础阶段纹理、12 个方块名称、blockstates、loot、biome tags、configured/placed features。美术为简单可用的开发资源。
- 同步权威规格 §13.5，删除旧“全作物仅破坏收获”的规则。既有猪肉链保持 `raw pork → farmersdelight:bacon → minced_pork`。

## 六种作物的实际行为

所有作物 AGE 0–7，直接使用对应食材在耕地上种植；自然生长和骨粉沿用 Vanilla CropBlock。成熟整株破坏初始掉 2–3 份对应食材，普通未成熟阶段掉 1 份种植食材，黄豆豆芽阶段例外。

| 作物 | 收获与回退 | 骨粉/环境 |
|---|---|---|
| 黄豆 | AGE 3–4 破坏掉 1 豆芽、植株消失，不同时返黄豆；AGE 7 破坏掉黄豆并重种 | 骨粉可跳过豆芽窗口 |
| 葱 | 成熟持 `c:tools/knife` 右键，落出 2 葱；保留植株，AGE 7→3；普通破坏也可收获 | 正常生长/骨粉 |
| 姜 | 破坏整株收获，需重新种植；没有 Knife 保根收获 | 正常生长/骨粉 |
| 蒜 | 破坏整株收获，需重新种植；没有 Knife 保根收获 | 正常生长/骨粉 |
| 通菜 | 成熟持 Knife 右键落出 2 通菜，AGE 7→3；保留植株；普通破坏仍可收获 | 有湿润耕地，或土层/上一层水平半径 4 内有水才生长；缺水暂停、不弹出、不消耗骨粉；恢复水后继续成长 |
| 彩椒 | 成熟空手右键落出 2 彩椒，AGE 7→4；普通持物或 Knife 也可摘果，不消耗持物/刀耐久 | 骨粉仍为生长操作；成熟时持骨粉不误摘果 |

Knife 仅对成熟葱/通菜做割取，必须匹配实际 `c:tools/knife` Tag。每次有效割取扣 1 耐久；在服务端先回退 AGE 再产出，所以重复点击未成熟状态不会再次掉物。掉落物直接放入世界，满背包不会吞掉；没有新增 Shift 交互。

通菜已有植株可存活在耕地干化后的 Dirt 上，避免因 soil 更新被弹出；重新种植入口仍只接受 FarmBlock。水检测不主动加载邻区，不做湿度、灌溉或死亡系统。

## 野生生成与村庄

Wild Crop 静态无 AGE，破坏掉 1–2 份对应可种植食材。Biome feature 使用 Architectury 的追加接口和本模组 biome tag；没有覆盖任何 Vanilla/Mod biome JSON。六个 configured feature + 六个 placed feature 为数据条目，复用原版 feature 类型，没有额外自定义 Feature/Processor 注册。

| 野生植物 | 配置生成范围 | 实际自然生成样本（种子 8675309） |
|---|---|---|
| wild_soybeans | plains、sunflower_plains、forest、flower_forest、birch_forest | forest `(4,63,4)` |
| wild_scallions | plains、sunflower_plains、meadow | plains `(-204,72,221)` |
| wild_ginger | jungle、sparse_jungle、bamboo_jungle、flower_forest | Fabric jungle `(381,109,-671)`；NeoForge jungle `(356,71,-648)` |
| wild_garlic | plains、forest、birch_forest、flower_forest | forest `(23,65,-3)` |
| wild_water_spinach | river、swamp、mangrove_swamp，以及 plains/forest/birch_forest/jungle/sparse_jungle 的满足水条件岸边 | forest 水边 `(-4,63,4)`，已验证附近真实水 |
| wild_bell_peppers | savanna、savanna_plateau、jungle、sparse_jungle、bamboo_jungle | savanna_plateau `(-271,120,-124)` |

普通野生作物使用 1/8 chunk 的随机植物簇机会；通菜采用 1/4 chunk、16 个逐点地表/存活条件检查，避免从河面统一随机散布而难以落到岸边。均为可调初值，跨 biome 边界有少量自然散布是正常现象。样本来自真实新 chunk 的 feature decoration，没有调用测试代码手工放置野生群落。

村庄仅在 `minecraft:village/...farm...` 模板的现有 processor 后追加原版 RuleProcessor，不改写结构池、模板 NBT 或 biome。只匹配当前仍为 Vanilla wheat/carrot/potato/beetroot 的位置；其他 Mod 已换成的作物不匹配。黄豆/葱/蒜三条 2% 顺序候选规则，总替换概率约 `1 - 0.98³ = 5.88%`，初始 AGE 1。不会回填旧村庄或普通玩家农田。

两端自然生成的村庄样本一致：`(-304,0,-320)` 发现 1 株本模组作物、保留 29 株 Vanilla 作物；`(4192,0,48)` 发现 5 株，累计观察到黄豆/葱/蒜三种，累计保留 118 株 Vanilla 作物。坐标 Y=0 为原版 locate 返回值，不代表农田实际高度。

## 交易与钓鱼

| 职业 / 等级 | 保证追加商品 | 初始价格 |
|---|---|---|
| Farmer 新手 | soybean、scallion | 各 2 emerald → 1 |
| Farmer 学徒 | ginger | 2 emerald → 1 |
| Farmer 学徒 | pineapple | 3 emerald → 2 |
| Farmer 老手 | garlic、water_spinach | 各 2 emerald → 1 |
| Farmer 专家 | bell_pepper | 2 emerald → 1 |
| Fisherman 新手 | shrimp | 2 emerald → 2 |
| Fisherman 学徒 | sea_bass | 3 emerald → 2 |

每条初始 12 次库存，价格/数量/等级是平衡初值。食材采购定位为首次种植和便利兜底；成熟作物可多产或再生，持续种植更合适。菠萝没有种植路线，学徒 Farmer 是其主要稳定来源。

一个服务端限定的窄 Mixin 在实际 Villager offer list 读取后追加已达到等级但尚缺的商品；保留原有列表，按结果 Item 防重复。已有存档村民也可补齐，不要求更换 NPC。原版随机抽取池与 FD listing 未被覆盖，因此不会让这些关键商品去竞争原来的两个随机名额。没有更改 POI、职业分配或补货算法。

钓鱼使用 Architectury LootEvent 向内建 `minecraft:gameplay/fishing/fish` **添加**一个独立奖励 pool：鱼类结果 15% 机会额外 1 虾或海鲈鱼，各半。不删除原条目，不替换 fishing loot table；用户数据包显式覆写表时遵循 API 的 builtin 语义。原有其他 Mod pool/entry 留在原表中。

两端相同的 4,000 次真实根表 `minecraft:gameplay/fishing` 结算：虾 250、海鲈鱼 254，同时仍获得 cod 2040、salmon 858，以及 pufferfish、tropical_fish、junk、treasure 等原产物。测试使用真实 FishingHook/rod loot 参数；本阶段没有用实体来代表新鱼类。

## Survival 闭环与明确未做项

全部 40 Item 的逐项状态见 [SURVIVAL_ACQUISITION.md](SURVIVAL_ACQUISITION.md)：17 项已有直接/加工来源，23 项尚未闭环。盐目前没有来源，因此已有酱醅/腊肠胚/烧味生坯配方不等于这些物品已可完整生存制作。raw_goose、发酵/榨油/晾晒产物、Grocer 调料及书、锅巴/黑糊糊/锅铲等仍按后续范围处理。

没有实现 Wok、Clay Pot、Roasting Oven、Steamer、Fermentation Crock、Manual Oil Press、Sausage Drying、Goose、Grocer、Cookbook UI、Salt production、22 道菜新厨具配方或 Pineapple Crop。没有为补齐获取表而偷偷引入替代原料。

## 双端验证结果

| 验收 | Fabric | NeoForge |
|---|---|---|
| Java 21 干净构建正式 JAR / 原制品 hash | 通过 | 通过 |
| Dedicated Server 启动、12 Block / 40 Item / 13 Recipe | 通过 | 通过 |
| 六种食材真实种植、自然 randomTick、骨粉、成熟破坏 | 通过 | 通过 |
| 豆芽阶段、两种 Knife 再生、彩椒空手/普通持物/Knife 摘果 | 通过 | 通过 |
| 错误工具拒绝、重复点击不重复产出、两轮再生 | 通过 | 通过 |
| 通菜缺水、Dirt 存活、不耗骨粉、恢复水后自然/骨粉生长 | 通过 | 通过 |
| 六种 AGE NBT 及实际停服/重启后 AGE 1–6 | 通过 | 通过 |
| 六种 Wild Crop 真实自然生成与破坏掉落 | 通过 | 通过 |
| 三种自然村庄农田作物、其他作物保留 | 通过 | 通过 |
| 达级保证交易、旧列表补齐、实际升级/补货方法、NBT 重载 | 通过 | 通过 |
| 原版与 FD 随机交易保留 | 通过 | 通过 |
| 根钓鱼 Loot 获得新海产并保留原产物 | 通过 | 通过 |
| 全部 64 biome 的 feature 注入范围精确符合本模组 opt-in tags | 通过 | 通过 |
| Gate 2 十三配方与容器守恒回归 | 通过 | 通过 |
| Client 启动至标题，40 Item + 48 Crop AGE + 6 Wild 模型/纹理/语言 | 通过，退出码 0 | 通过，退出码 0 |
| 平台实际 cutout 渲染层 | 通过 | 通过 |
| 正式包无 audit/第三方类，Java 21 字节码 | 通过 | 通过 |

隔离测试调用实际 planting、CropBlock randomTick、BoneMealItem、block interaction、破坏 loot、Villager 晋级/补货方法和 LootTable API；世界生成使用普通地形与真实结构。不是只检查 JSON。停服重启为两个独立 JVM 启动，不只是在内存序列化状态。客户端本轮验证至标题和资源烘焙完成；没有长时间人工村庄游玩、不同种子概率统计或多人联机压力测试。

为支持正常地形世界，旧切板/煮锅测试夹具统一移至 `(16,300,16)`；远处新生成 chunk 的落物尚未进入跟踪索引时，在自然位置核对真实 loot，再在已加载的同类型方块上验证实际破坏落物。测试区明确加载相邻 chunk，满足 NeoForge Vanilla 作物 hook 的已加载区域条件。NeoForge 透明渲染检查读取模型的实际 render-type 集合，不能套用旧 Vanilla 单层查询。没有为了通过测试改动收获玩法。

日志标记：`GATE3 CONTENT AUDIT SUCCESS`（两端约 01:52）、`GATE3 DISK RELOAD SUCCESS`（约 01:54）、`GATE3 CLIENT RESOURCES SUCCESS ... cropStates=48 wildStates=6 cutout=true`（约 01:59）。完整本地日志/测试包保留在被 Git 忽略的 `.tools/gate3-evidence/`。注入本地安装的自有审计 JAR 已移出；不提交任何第三方 JAR 或完整游戏目录。

## 复现、制品与风险

```powershell
./tools/Prepare-Gate3AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate3Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate3Audit -Pgate3Reload :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit build
# tools/Start-LocalClient.ps1 分别启动现有两端安装；完成后移出注入审计 JAR。
./tools/gradle21.ps1 -UseSystemProxy clean build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

依赖版本、Maven 坐标及 verification metadata 未更换，仍为 [Gate 1 锁定版本](GATE1_VALIDATION.md)。正式输出：

- `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate3.jar`，SHA-256 `a44a0d299f9c8889168b772fb4df011d99a794d6ebb67dd6745bdbe568e15959`。
- `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate3.jar`，SHA-256 `2de47814ff52107d6b2aa2991d7b19ff55c49ee6fda0232e245698bdbaec61a9`。

NV-10 / C-06 按本阶段范围关闭；NV-12 的 Farmer/Fisherman/Fishing 部分已验证，Grocer/POI/海水仍未做。世界生成只作用于新区域；额外数据包、交易/收获类 Mod 或依赖升级后应重测。价格、产量与生成稀有度仍为初值，无需现在更改 Gameplay 决策。

建议 Gate 4 优先做 Salt production 的完整瓶容器链，再做 Fermentation Crock，使酱醅、酱油、腐乳逐步形成生存链；榨油和晾晒可继续分阶段验收。该建议不是授权，本轮没有开始。

本阶段修改：作物/野生 Block 注册与交互、六个种植食材类型、追加 biome/loot/村庄农田/交易接入、两端客户端 cutout 初始化、基础阶段资源和 loot/worldgen/tag 数据、隔离验收及脚本、版本/metadata、规格/README/计划/风险/冲突与本报告和 Survival 清单。

Git 提交使用 `feat: add Gate 3 crops and survival acquisition`；仅推送 `origin/dev/v1-implementation`，不合并 main。最终 SHA 和推送结果见本轮交付回复与 Git 日志。Gate 3 完成后停止，等待批准。
