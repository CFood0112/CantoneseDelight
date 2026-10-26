# Gate 9 — 蒸笼 / Steamer 验收

> Gate 9.1 更新：原两个 Owner TBD 已关闭。四菜现为可食用成品，使用 Owner 冻结营养及 Nourishment/指定一级增益；蒸笼现按 `BSB / B B / BSB`（6竹子+2线）合成。当前58 Item /40 Recipe；详见 [Gate 9.1 快速验收](GATE91_VALIDATION.md)。本篇原机器证据、数量表和 hash 保留为 Gate 9 历史快照，机器逻辑未变；Gate 9.1 没有重跑本篇长流程。

2026-10-26 · `0.1.0-gate9` · `dev/v1-implementation`。本轮只实现 Steamer，未进入下一 Gate；挂炉、烧味份装、Goose、发酵坛等既有系统逻辑没有回改。

## 已实现范围

`cantonesedelight:steamer`：一方块一层，最多三层，无独立底座/锅盖/水锅。Owner 后续已明确：**仅从顶部叠层，禁止插底及合塔**。第四层、在已有塔下方插层、连接两塔，均在 BlockItem 放置检查阶段拒绝，物品不消耗，既有水/库存不变。普通方块或标准热源支持初次放置；外部热源移走后现有塔保留并暂停，拆蒸笼层本身才触发上层级联掉落。

每层一个 BE，保存六个单件原料槽、一个单件只取成品槽、批次 recipe ID / progress / duration / result / remainder 快照。最底层是主层，拥有共享水与唯一共享水容器槽。1/2/3 层分别有 **8/15/22 个机器槽**，加36个玩家槽。

点击任何一层均从实际世界结构定位同一主层，打开整塔同一 GUI。开菜单时固定实际层数和 BE 身份，增减层直接关闭相关 GUI，手动重新打开；不会在旧会话中改变槽位索引。实际客户端已验证底层、中层、顶层点击与动态尺寸。屏幕只有原料/成品槽、独立箭头、一个水槽和水量条，不显示水量数字、mB、热源、压力、温度或蒸汽文字。

顶层根据全塔实际工作的层数发出轻量 Vanilla cloud 粒子。没有 BER、工业流体 API、自动管道、自动输出、额外蒸菜、过蒸或腐坏机制。所有面的自动化槽数组为空，实际上下漏斗均不能输入/抽取。

## 料理探索与输入锁

未开始加工时，六个原料槽允许任意 Item：泥土、钻石、错误材料与调味料同样能正常放入。没有候选 Recipe 过滤、红叉、缺材料或正确性提示、自动弹出。错误/不完整/不唯一组合不启动、不耗蒸汽水、不推进、不锁定。

普通 Shift-click 不判断配方，从底层起、每层从左到右寻找空且未锁定的原料槽，**每次实际点击只移动1件**。原版 QUICK_MOVE 会循环调用快移，本菜单以每次 `clicked` 为界限限制一次移动，不以每 tick 限制多次独立点击。

开始条件：完整且唯一无序匹配、共享水大于0、主层下方有效热源、本层输出为空。开始复制原始输入，保存批次配方/结果/容器快照并锁定六槽。被锁输入的 `getItem` 返回副本，开始前借出的旧引用也已脱离，set/remove/removeNoUpdate 和原生 PICKUP/QUICK_MOVE/SWAP/THROW/QUICK_CRAFT 均不能改动。暂停继续锁定。

完成才一次性消耗原材料，将其容器余留物优先放回对应原输入槽，并产出一个成品。本轮四 Recipe 的余留物均是单件空玻璃瓶，完全放回原槽；没有新增空容器输出槽。防御性处理多件异常第三方余留物时，原槽保留一件，其余安全落物，不能删除；这不是成品自动输出。破坏未完成层返其原始输入，不另返结果快照，避免复制。

全局料理探索原则已写入权威规格 §2.1；未来 Wok、Clay Pot 的“错误材料拒绝”旧说法已替换。**Fermentation Crock 本轮代码不改**，文档明确记录其 Gate 4 候选过滤为当前 legacy 行为，之后另做小型一致性调整。挂炉专用生坯、榨油器专用油源/空瓶仍为例外。

## 水、热源与并行

| 内部规则 | 实际实现 |
|---|---|
| 普通原版水瓶 | 1200 水量，返1空玻璃瓶 |
| 原版水桶 | 3600 水量，返1空桶 |
| 储水上限 | 7200；GUI 只显示比例条 |
| 容量不足 | 原填满容器保留、不消耗、不部分加水 |
| 无效水源 | 毒药等其他药水、牛奶/岩浆桶、非法物品不作为水源消耗 |
| 耗水 | 每个真正推进的层每 tick 用1；1/2/3 活跃层分别用1/2/3 |
| 暂停 | 缺水或缺热，保留当前 recipe/progress/duration/输入锁 |

水容器槽自身限制一件，成功加水后在该槽留下空容器供玩家取回。Shift 水瓶/水桶先尝试可完整接收且空着的共享槽，否则按普通原料路径处理；玩家可手动把料理水瓶放入六个输入槽。**共享蒸汽用水不替代蒸水蛋原料水瓶**。

只检查最底层正下方，不向上层或隔块寻找热。使用当前两端 FD `heat_sources` tag 与 Vanilla campfires；有 `lit` 属性的来源必须点燃。定向实际验证普通营火、灵魂营火、FD Stove 的点燃/熄灭。普通石头不工作，移除外部热源为 AIR 也只暂停而不毁掉批次。没有 FD heat-conductor 穿透或强制区块加载。

主层每个实际服务器 BE tick 统一处理整塔，其他层 ticker 不重复推进。水够时每有效层等速推进一次；最后水量不足全部推进时以轮换起点分配剩余单位，不让某一高度长期优先。完成/堵塞/错误/暂停层不耗水。三层同 tick 完成分别原子结算；晚加入的层独立从0开始。

## 四条正式 Steaming Recipe

| Result（1件） | 无序原料（各1件） | 时间 |
|---|---|---:|
| `steamed_sea_bass` | 鲈鱼、姜、葱、酱油 | 800 tick /40秒 |
| `stuffed_bell_pepper` | 彩椒、猪肉馅、酱油、蚝油 | 700 tick /35秒 |
| `steamed_garlic_vermicelli_shrimp` | 虾、粉丝、蒜、葱、酱油、蚝油 | 900 tick /45秒 |
| `steamed_egg_custard` | 原版鸡蛋、普通原版水瓶、盐 | 600 tick /30秒 |

注册一个 `steaming` Type 与同名 Serializer。JSON 只有 `type`、`ingredients`、`cooking_time`、`result`；没有重复水/热/层数。普通输入是 Item/Tag Ingredient，`{"water_bottle":true}` 是本 Recipe Codec 内的严格 PotionContents 条件，没有新增跨 Loader Ingredient 注册。普通药水、空内容、效果/颜色不同的 PotionContents 不会冒充原版水瓶。配方匹配用完整数量和无序一一分配，额外物品或缺物均不匹配。

## 存档与拆塔

每层 NBT：`Items`（含原组件）、`Locked`、`Recipe`、`Progress`、`Duration`、`Result`、`Remainders`。主层另用 `Water`、水容器库存和 `NextLayer` 轮换索引。progress/duration 是完整 int，GUI 拆高低半字同步，不能落入 short 截断。锁定批次使用结果/余留物快照，RecipeManager reload 或删除 Recipe 不改变已开始批次。

只有真实服务器 block ticking 推进；没有世界/墙钟时间戳或离线补算。实际 chunk unload 等待40个 server tick 后不耗水、不推进，磁盘重载精确恢复，再正常 ticking 继续。新 JVM 重启精确恢复三层123/234/345进度、各自总时长/配方/锁、7197共享水、未能完整加入的水桶与容器快照，恢复热后正常完成并返瓶。时间跳跃不能补进度。

拆顶层只掉该层；拆中层掉该层及上方；拆主层整塔掉落。被移除层逐层掉库存和方块各一次，不掉额外结果/进度。未受影响下层 BE 身份、输入与已累计进度不变。主层已倒入的水丢失，不生成额外水瓶/桶；水槽中尚未消耗的原容器仍作为原库存返还。没有悬空上层或水迁移机制。

## 双端分级验证

| 专项 | Fabric | NeoForge |
|---|---|---|
| 原生 Item 放置1/2/3层，第四层拒绝不耗物 | 通过 | 通过 |
| Owner 顶部叠层：插底/合塔均拒绝且库存、水不变 | 通过 | 通过 |
| 四 Recipe 唯一无序匹配、置换排列、Codec往返 | 通过 | 通过 |
| 599/600、699/700、799/800、899/900边界 | 通过 | 通过 |
| 错误/不完整/重复匹配不锁、不耗水、无进度 | 通过 | 通过 |
| 水瓶/桶、1200/3600/7200边界、容量不足、假水源 | 通过 | 通过 |
| 1/2/3层耗水比例、混合/错峰、完成后耗水下降 | 通过 | 通过 |
| 缺热/缺水暂停与恢复；三层同tick完成 | 通过 | 通过 |
| 原生点击/快移/热键/拖拽/丢弃/直接容器及旧引用锁定 | 通过 | 通过 |
| 瓶桶返还、输出禁放、满背包成品留槽 | 通过 | 通过 |
| 上层增减不清下层进度，顶/中/底拆除守恒 | 通过 | 通过 |
| 实际上下漏斗都不输入/抽取 | 通过 | 通过 |
| RecipeManager变更不改已锁快照 | 通过 | 通过 |
| 真实chunk卸载/磁盘重载/恢复 | 通过 | 通过 |
| 新JVM停服重启，水槽/批次/余留物恢复 | 通过 | 通过 |
| 真实联网1/2/3层GUI、任意层打开、增减层关闭旧GUI | 通过 | 通过 |
| 真实网络泥土/钻石快移，每次1件，不泄露配方 | 通过 | 通过 |
| 真实网络三菜加工、独立箭头、热/水暂停锁、取出及4空瓶 | 通过 | 通过 |
| Gate8/8.1原四挂炉Recipe定向1199/1200整件输出回归 | 通过 | 通过 |
| 正式build、锁定依赖、发布包检查 | 通过 | 通过 |

专服长计时边界加速调用同一生产 ticker；卸载和新 JVM 是独立真实运行，不以普通 NBT round-trip 替代。联网测试真实运行600/800/900 tick的混合配方；审计夹具暂时换掉热源并将 reserve 置0来制造暂停，再补完整水桶，正式机器无调试入口。1/2/3层截图已人工检查，三层 GUI 无溢出且仅一条水量条。Owner 顶部限定之后只新增放置/漏斗定向验证，未重复无关 GUI 或旧 Gate 全套。

没有发现双端 Gameplay 差异。Fabric 使用 Architectury Screen factory，NeoForge 沿用其原生 RegisterMenuScreensEvent；菜单 opening data 由 Architectury extended menu 处理，无自定义客户端结算。当前只验证单个真实客户端分别连接两端，不宣称多人压力或所有第三方模组组合测试。

本地证据 `.tools/gate9-evidence/` 不进 Git：`gate9-final-servers.log`、`gate9-top-only-servers.log`、`gate9-final-restarts.log`、双端 GUI 专服与客户端日志、每端5张截图。所有最终专项均成功退出；常见既有 Goose DataFixer、Vanilla sound/shader 与 deprecated 提示不是本轮新增蒸笼错误。

## 正式包与注册清点

`clean build verifyPinnedModArtifacts` 无 audit 参数通过，`Verify-ReleaseJars.ps1` 通过；审计 JAR 已从隔离客户端 mods 移出。五份依赖 SHA 不变，没有新增第三方库、资源包或平台专属公共代码泄漏。

| 正式包 | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate9.jar` | `aa365d346df60391554798c52357e1b20e090c836a4503a267facd5d6a307aa6` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate9.jar` | `a194f5e4ad2338f8288428cfc1751ae928fdaa5bf87d95be50cebc225bf4436c` |

正式包无 audit/test 类、临时 Recipe、测试 metadata、嵌入第三方类/JAR，所有 class 均为 Java21 bytecode65。共用 JSON/模型引用 Vanilla 开发纹理，没有第三方美术。

| 注册/Recipe | Gate8.1 | Gate9 | 变化 |
|---|---:|---:|---:|
| Item总数 | 53 | **58** | +4结果Item、+1 BlockItem |
| 独立Item /功能BlockItem | 50 /3 | **54 /4** | +4 /+1 |
| Block | 16 | **17** | +1 |
| BlockEntityType | 4 | **5** | +1 |
| EntityType | 1 | **1** | 0 |
| RecipeType /Serializer | 3 /3 | **4 /4** | +1 /+1 |
| MenuType | 2 | **3** | +1 |
| 自有Recipe | 35 | **39** | +4 steaming，无新合成 |

## 原 Owner TBD（Gate 9.1 已关闭）

1. **四道蒸菜 Nutrition /Saturation /Buff**：已按 Gate 9.1 冻结表实现，正常饥饿条件下可食用，只有现有 FD Nourishment 与指定 Vanilla 一级效果。
2. **Steamer生存合成**：已按 Owner 对冲突的最终选择实现有序 `BSB / B B / BSB`，6 Bamboo+2 String→1。清蒸鲈鱼、蒸水蛋的 Survival 链现已具备；含蚝油两菜仍受后续 Grocer 调味料来源限制，不再是食物属性或蒸笼合成 TBD。

插底/合塔问题已由 Owner 选择顶部限定解决，没有其他新增待决 Gameplay 冲突。发酵坛料理探索一致性是明确的后续小调整，不在本 Gate 偷做。

## 手动测试与复现

```powershell
./tools/Start-ManualClient.ps1 -Loader Fabric
# 或 -Loader NeoForge
```

用开启指令的新测试世界：

```text
/give @s cantonesedelight:steamer 3
/give @s minecraft:water_bucket 2
/give @s minecraft:egg 3
/give @s cantonesedelight:salt 3
/give @s minecraft:potion[minecraft:potion_contents={potion:"minecraft:water"}] 3
```

先放一个点燃营火，再在上方放蒸笼；按住Shift右键从顶部叠至三层，普通右键任意层开GUI。先在共享水槽加入水桶，再将鸡蛋/真实水瓶/盐各1件放在某层六输入槽里，30秒后出1蒸水蛋并在原水瓶槽留下空瓶。Gate 9.1 后产物可正常食用；冻结食品数值见新验收表。泥土/钻石可用来确认错误组合静默保留；无热/缺水时批次暂停且锁定。

隔离专项复现（已有接受EULA的测试环境）：

```powershell
./tools/Prepare-Gate9AuditServers.ps1
./tools/gradle21.ps1 -Pgate1Audit -Pgate9Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -Pgate1Audit -Pgate9Audit -Pgate9Reload :fabric:runServer :neoforge:runServer
```

GUI 专服另加 `-Pgate9ClientServer`，端口25597/25598；客户端 `Start-LocalClient.ps1 -Gate9Audit -AuditServerPort …`。这些脚本只用于一次性测试世界，正式包必须无 audit 参数重建。

## 实际文件分组

- 生产代码：`block/SteamerBlock.java`、`block/entity/SteamerBlockEntity.java`、`SteamerWater.java`、`recipe/SteamingRecipe.java`、`menu/SteamerMenu.java`、`client/SteamerScreen.java`。
- 注册/客户端：`ModBlocks`、`ModBlockEntities`、`ModItems`、`ModRecipes`、`ModMenus`、`ClientSetup`、NeoForge原生Screen注册，版本properties。
- 共用资源：四个 `recipe/steaming/*.json`，steamer loot/blockstate/block model，五个item model，三种语言、axe tag。没有 Steamer Crafting JSON。
- 验证：`Gate9Audit`、`Gate9ClientAudit`、`Gate9ClientFixture`、原审计分发入口、build可选开关、`Prepare-Gate9AuditServers.ps1`、`Start-LocalClient.ps1`。
- 文档：本记录、权威规格（含全局探索/Wok/ClayPot/legacy Crock迁移注记）、实施计划、Survival、风险/冲突、README。

冻结的 Roasting Block/BE/Menu/Screen/Fuel/Recipe、四条roasting JSON、烧味份装/斩件、Goose与Fermentation Crock代码均无Git diff。本阶段停止在 Gate9，不合并main，不进入下一Gate。
