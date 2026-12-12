# 回合 3　旧档恢复、独立服、网络与双端一致性

**冻结判断**　两端独立服均完成启动和数据探针。维持回合 2 的两条条件性 P0，本轮未确认新的 P0 或 P1。双端注册与内置配方一致；当前代码不能保证字段不完整的旧厨具批次无损恢复。截图里的蒸笼悬空可以由模型坐标精确解释。单格多层是**待实施**的存储格式与交互改造，本轮没有迁移任何存档。

## 证据与适用范围

- 当前三模块的 627 个 `src/` 文件与临时项目逐文件比对，内容和路径集合相同。用当前构建脚本在临时目录分别执行 `:fabric:runServer`、`:neoforge:runServer`，参数为 `-Pgate1Audit -Pgate140Audit --offline --dependency-verification lenient --console=plain`。两端各用自己的临时世界、回环地址和动态端口。Gradle 9.5.0、Java 21、MC 1.21.1。宽松校验沿用 01 的诊断条件，严格发布构建的结论仍见 `audit/01-build-and-jar.md:33`。
- 实测原始证据在 `%TEMP%/cd-gameplay-1796167651383/`。Fabric 的 `r3-fabric.log:1042–1043,1063`、NeoForge 的 `r3-neoforge.log:1033–1034,1054` 分别记录食谱书通过、注册/配方通过和构建成功。读取两份 `project/<loader>/run/gate140-audit/gate140-runtime.json`，逐字段比较并保留数组顺序，唯一不同的字段为 `platform`。探针入口见 `Q/Gate140Audit.java:38–80`、`Q/Gate131Audit.java:40–67`。
- 另以 ZIP 逐条读取工作区两端 `build/libs/cantonesedelight-<loader>-0.1.0-gate13.1.jar` 的非目录资源，并与当前源码资源比对。截图是用户的实机观察；本轮没有双客户端联机、真实第三方管道、畸形包或历史玩家世界的升级实测。下文的旧档场景表示从读档、交互、结算代码可追踪的条件，不能据此推算已受影响的世界数量。
- 路径前缀均相对于仓库根目录。**J** = `common/src/main/java/dev/cfood/cantonesedelight`，**Q** = `common/src/audit/java/dev/cfood/cantonesedelight/audit`，**R** = `common/src/main/resources`；**F** = `fabric/src/main/java/dev/cfood/cantonesedelight/fabric`，**N** = `neoforge/src/main/java/dev/cfood/cantonesedelight/neoforge`。下列路径前缀可直接按此展开。原版行号取本机 1.21.1 Mojang 映射包的 LineNumberTable，库源码行号取文中指定版本源码包。

## P0 / P1

| 等级 | 复核项与场景 | 证据及最小修复 |
|---|---|---|
| P0，延续 02-01 | Fabric 独立服安装使用无方向库存视图的自动化时，锁定蒸笼输入的源库存与转移结果可能不守恒。普通玩家打开 GUI 或原版六面漏斗未发现这一现象。固定版本代码确认，未接实物管道。 | `J/block/entity/SteamerBlockEntity.java:56–69,88–103`、`gradle/verification-metadata.xml:1381–1388`；Fabric Transfer 5.4.4+7b3d111d19 的 `ItemStorage.java:126–142`、`InventorySlotWrapper.java:57–69,97–100`。从 BE 移除公共库存入口，让 GUI 使用私有视图，或为含 null 的查询提供覆盖 fallback 的空存储。 |
| P0，延续 02-02 | 双端旧档加载，砂煲处于 READY，成品有效，Servings 缺失、错型归零或非正。服务端领取逻辑不能结束这个批次，可重复发餐。02 检查过的 14 个既有砂煲里没有 READY/0 样本。 | `J/block/entity/ClayPotBlockEntity.java:45–49,100–104`、`J/recipe/ClayPotRecipe.java:19–21`、`audit/02-gameplay-concurrency.md:11`。在读取和交付前同时校验阶段、成品和正份数，先扣减并写入终态，再交付。份数无法证明时停止发餐。 |
| P1 | 本轮没有确认多人异常、严重双端分歧、持续泄漏或卡顿达到此级别。 | 两端独立服数据成功记录见上。未进行 TPS 压测或长期堆内存采样。 |

## P2　旧存档及状态恢复

| 对象 | 单人或独立服旧档加载后的行为 | 最小修复或兼容边界 |
|---|---|---|
| 炒锅 | `J/block/entity/WokBlockEntity.java:58–68,104–131,174–202`、`J/block/entity/WokParameters.java:17–19`。旧批次缺 BatchParameters 或其字段无效时，读入 null，运行中停滞。DONE 原本已清原料，若只剩合法 Result，领取受阻，破坏又走返原料分支，可能损失这道成品。WokDataVersion 虽写入，读取仍按字段判断。 | 区分未结算原料与已结算成品。有可证明的终态只允许一次领取；不完整进行中批次保全真实投入与已预扣油。只给明确的旧格式补时间参数。 |
| 砂煲 | `J/block/entity/ClayPotBlockEntity.java:67–83,98–104`。合法快照同时保存阶段、时长、进度、水、结果、余料、份数、锅巴标志。旧 COOKING/PAUSED 若缺时长，受热后可立即清原料并进入 READY；缺有效成品时不能保证回收。READY 零份的更严重后果单列 P0。 | 加载后按阶段整体复核；只有完整批次可消耗投入，终态保留已经验证的剩余份数，不能用原配方总份数重置已领取的批次。 |
| 发酵坛 | `J/block/entity/FermentationCrockBlockEntity.java:39–56,87–111`。未知阶段回 OPEN，旧投入列表逐件读，不按现行 8 格上限截断。SEALED 缺剩余时间相当于 0，下次 tick 即清原料和水；若 Result 同时缺失，坛内没有可交付成品。只缺时间而结果有效则是提前完成。 | SEALED 校验时间与结果。无法恢复可信批次时解封，保留所有可读原料及水，停止自动结算。 |
| 榨油器 | `J/block/entity/ManualOilPressBlockEntity.java:73–81,94–99,119–138`。四个可见格与托管原料、瓶、预期油粕分开存。旧档若保留 Processing 和托管，丢失 Oil/Meal，空产物可通过容量检查，最终清托管；若丢失 Processing 而托管仍在，拆除也不会退托管。 | 以能证明的一组投入与产出恢复批次。遇到矛盾则停止，保留或一次性返还实际托管。合法的无粕配方需单独允许。 |
| 蒸笼 | `J/block/entity/SteamerBlockEntity.java:53–70,110–118`。每层保存 Items、锁、结果、余料、水和计时。无效锁退回未锁且保留可解析槽位，但丢失进度；合法锁若唯独缺 Remainders，完成后可能少还容器。反过来，锁、结果、时长等仍可读而实际输入不完整时，完成逻辑信任快照，不能证明物料守恒。 | 增加 schema 与逐层一致性检查。保住已落地的结果；未完成批次保留实际槽位，缺少可信关联时暂停。改造和轮转标脏见下节。 |
| 单格旧挂炉、混合炉道 | `J/block/RoastingOvenBlock.java:50–76`、`J/block/entity/RoastingOvenBlockEntity.java:40–67,99–107`。下半是唯一库存所有者，安全的可替换上格才补上；被阻或达高度上限时先暂停，保留燃料和槽位。短数组按 3 道补零；每道记录时长和进度，没记配方 ID。若旧档一道输入已换，仍匹配另一条同耗时配方，可能继承旧进度。孤立上半无 ticker，通常要下方邻块更新才会自清。 | 保存炉道配方或输入标识，无法证明同批时只重置该道进度。区块加载后对孤立上半安排一次校验，避免额外掉落。 |
| 晾晒腊肠 | `J/block/entity/HangingCantoneseSausageBlockEntity.java:18–29`。终态 AGE=3 不再 tick。未熟 AGE=1/2 的旧格若缺 DryingTicks，干燥天气下一次 tick 可将外观和进度退回首阶段。 | 字段缺失时以已保存 AGE 的阶段下界恢复。当前格式继续以精确 tick 为准。 |
| 种植／野生高作物 | `J/block/PlantHalves.java:21–43`、`J/block/DelightCropBlock.java:39–59`、`J/block/WildCropBlock.java:32–40`。下半可在更新时补上半；顶部越界、有实体方块或非空气流体时不会覆盖邻格。单独留下的上半没有自己的修复 tick，旧区块无邻块通知时代理格可能持续存在。 | 首次加载或安排的一次性结构校验中，校验上半所属下半，清理孤立代理且不触发作物二次掉落。保留被阻的合法下半。 |

### 实体、玩家及旧菜单

- 鹅只额外保存 `Domestic`。`J/entity/GooseEntity.java:123–124` 先交给父类，再读布尔并清警戒状态。旧字段缺失或不兼容时表现为野生，旧驯养身份在无其他依据时不能推回。若有已知旧键，按旧 schema 映射；没有来源的身份保留现有默认。杂货商是原版 Villager 的职业；`J/registry/ModVillagers.java:19–32`、原版 `AbstractVillager.java:181–189` 用 MerchantOffers 的 Codec 和 resultOrPartial 读报价。完整报价按物品保留原次数，缺项才从已解锁职业等级补齐；不可解析的历史交易价格、耗尽次数无法由重新生成报价恢复。见 `J/world/GrocerTrades.java:56–68`。修复已知版本漂移时迁移有效报价的 uses、需求及特殊价格。
- `J/world/AcquisitionTrades.java:34–49` 确有旧农民交易分支，匹配产物、数量、绿宝石价格、第二成本、最大次数、经验及倍率，仅清理与当前该村民选品不符的匹配项。第三方恰有完全相同签名时无法区分来源。多人/旧档需兼容该类交易时，可持久化迁移版本和报价来源，避免每次读取都重新辨认。
- 三个生产菜单 ID 分别为 `steamer_menu`、`roasting_oven_menu`、`oil_press_menu`，服务端打开、客户端工厂均能对应。`J/registry/ModMenus.java:10–13`、`J/client/ClientSetup.java:12`、`N/CantoneseDelightNeoForgeClient.java:19–23`。扫描三模块生产目录没有找到第四个旧 Menu、旧 Screen 注册、独立的旧 Packet 或失去打开入口的菜单 ID。食谱书是另一个纯客户端 Screen。界面实例、游标和 BE 的存储各有所有者：机器格从上述 BE 恢复，玩家背包／光标结算走原版容器关闭流程；没有从废弃菜单 ID 读取一份旧库存的恢复器。未经提供的历史版本 ID 对照表或旧菜单专属 NBT，不能保证可迁移。复核路径为打开机器后正常退出、重进、再打开同一位置；异常关服未实测。
- 生产源码未登记自定义 DataComponentType、AttachmentType 或玩家食谱解锁能力。炒锅机身掉落使用原版 CUSTOM_DATA 存油，见 `J/block/WokBlock.java:52–61`；物品、药水和食物其余数据由原版组件解析。机器使用 `ContainerHelper.loadAllItems` 或 `ItemStack.parse/parseOptional`；不识别的物品 ID、错类型列表、越界槽位可能被略过或变空，读取成功不能证明旧投入全在。见原版 `ContainerHelper.java:53–61`、`J/block/entity/ClayPotBlockEntity.java:102–104`。对**已知**更名建立 ID/槽位映射，在覆盖旧数据前保存无法识别的原始记录。
- 原版玩家 `ServerRecipeBook.java:94–119` 读取已知与待提示配方列表，非法标识和 RecipeManager 中不存在的标识被记录并略过。旧配方改名不会自动转移解锁。两端发布资源没有模组自己的 advancement 文件，亦未找到自定义 awardRecipes 路径；内置菜谱书通过 `J/client/CookbookScreen.java:26`、`J/cookbook/CookbookContent.java:43` 从当前配方生成。正式书的浏览页不落玩家 NBT，重开按当前目录构建。若要求原版配方书在取得原料时自动发现某条合成，应给该配方配解锁 advancement；机器菜谱和说明页按其各自入口验收。

## P2　蒸笼悬空与单格多层改造

### 当前几何与验收基准

用户实机截图显示层与层之间看得见天空。当前 `J/block/SteamerBlock.java:23–46`、`J/block/entity/SteamerBlockEntity.java:38–41` 使用相邻整数 Y 构塔。`R/assets/cantonesedelight/blockstates/steamer.json:3–7` 对有上层的格使用开盖模型，顶层使用带盖模型。逐个解析 `R/assets/cantonesedelight/models/block/steamer_open.json:1` 的 77 个元素，Y 范围为 0–3.84；`R/assets/cantonesedelight/models/block/steamer.json:1` 的 353 个元素为 0–5.65。模型里涉及的旋转均绕 Y 轴。相邻层底面相距 16，因此**每处可见净空约 12.16 模型像素**。对应 outline 高度在 `J/block/ModelInteractionShapes.java:18–21`。单人或多人按现有规则堆两至三层即可观察。定级 P2（边界与模型），建议优先随存储设计处理。

按现有两种模型拼装的一个可验证方案是在同一格先放 N−1 个无盖层，层距 3.84，顶层仅保留一个盖子。对应总高 5.65、9.49、13.33，均小于 16；最终贴合程度以资源烘焙、选框和碰撞实测为准。**排除多格模型负 Y 偏移**：它会保留分离的 BE、点击坐标、邻块剔除与级联掉落，并不能处理迁移和自动化。

### 改动清单（设计评估）

| 改动点 | 当前文件与行号 | 实施及验收要求 |
|---|---|---|
| 放置、叠层、支持、交互、掉落入口、粒子 | `J/block/SteamerBlock.java:23–69`；`J/registry/ModBlocks.java:15`、`J/registry/ModItems.java:39` | 增加 LAYERS 1..3，默认 1；旧 COVERED 改由层数与模型决定。持蒸笼的叠加与普通打开区分，检查可替换原位、碰撞、层数上限、创造/生存扣物。保留失热暂停；去掉逐格找根、破坏上方级联与上下扫描粒子。单格结构状态变更时也要关闭过时菜单。可在 Block 处理既有普通 BlockItem 的放置，注册 ID 可保留。 |
| 单 BE、旧读取、同步 | `J/block/entity/SteamerBlockEntity.java:25–118`；`J/block/entity/SteamerWater.java:1`、`J/registry/ModBlockEntities.java:12` | 根保存共享水槽、水量、轮转游标及带版本的 1–3 个层记录，每层六输入、一输出、每槽余料、锁、Recipe、Result、Progress、Duration。只有根 tick。层数与 BE 记录数矛盾时暂停；增删层只处理指定层。菜单用私有 Container 适配器，BE 自身移除 WorldlyContainer/Container 暴露，从根源收口 02-01；或显式覆盖 Fabric 的有向和无向 provider。保留 SteamerWater 判水、容量与容器余物，BE 类型 ID 可沿用。 |
| 轮转标脏 | `J/block/entity/SteamerBlockEntity.java:75–83,110–115` | 仅当成功分配稀缺水或设计规定的分配事件发生时推进 NextLayer，和水、层进度一起 setChanged；改变层数时归一化游标并标脏。重载比较下一份水分给哪层。单 BE 本身不会自动修复 02-10。 |
| 菜单与网络 | `J/menu/SteamerMenu.java:23–47,49–109`、`J/block/SteamerBlock.java:49–56`、`J/client/SteamerScreen.java:9–18`、`J/registry/ModMenus.java:11` | TowerInventory/TowerData 改为同一 BE 的分层投影。可沿用打开包“根位置＋层数”、7N+1 个机器槽、36 个玩家槽、5N+1 个同步值（进度和时长各拆高低 16 位）。stillValid 检查同世界同 BE、距离及结构修订号，防止减层又加回相同数量的旧菜单复用。收放层时关闭并按新拓扑重开；保留结果只取、锁槽、Shift 单份规则。客户端行列布局用 layerCount，可保持线格式和 Screen 工厂；无需发明 C2S 包。粒子若需区分活跃层数，可同步计数或掩码。 |
| 模型、选框、战利品 | `models/blockbench/steamer.bbmodel:1`、`models/blockbench/steamer.json:1`、`models/blockbench/steamer_open.json:1`，以及上述两个运行时方块模型、blockstate、`tools/Sync-BlockbenchAssets.cjs:22–36`、`tools/Sync-ModelInteractions.cjs:49`、`J/block/ModelInteractionShapes.java:18–21`、`R/data/cantonesedelight/loot_table/blocks/steamer.json:5–14` | 生成 1/2/3 层资源，或从现有开盖/带盖源生成三份组合模型；在生成源和运行时资源同时体现。按 LAYERS 切换模型、碰撞及选框。物品模型 `R/assets/cantonesedelight/models/item/steamer.json:2` 可继续指向一层。现掉落表固定给 1 个机身，需改为按层返回和相应爆炸策略；容器物品由唯一 BE 释放一次。若支持只取顶层，只退该层并避免整块掉落；创造拆除、爆炸和迁移分别验收。 |
| 断言与夹具 | `Q/ModelBehaviorAudit.java:99–101`、`Q/OutlineShapeAudit.java:16–20`、`Q/Gate9Audit.java:47,75–83,120,137–143,172`、`Q/Gate9ClientFixture.java:25–28`、`Q/Gate9ClientAudit.java:34–36` | ModelBehavior 现在只检查选框非空和 Y 不越界，现有悬空塔也能通过。改验每个层数单格、一个 BE、上方空气，outline/碰撞与同层模型实际高度相合，顶部命中与每次加层的物品数正确。保留简化选框边数断言。Gate9 中所有按 above(i) 建塔、删上层、旧菜单失效、掉落计数的夹具需改；客户端逐状态烘焙三种模型，复核实际界面关闭和上下层点击。 |
| 仅需回归的契约 | `Q/Gate91QuickAudit.java:33–35`、`Q/Gate131Audit.java:54`、`R/data/cantonesedelight/recipe/crafting/steamer.json:7`、`R/assets/cantonesedelight/lang/zh_cn.json:94–96` | 保留单个机身合成、四道蒸菜、蒸蛋原料水瓶与机器水槽区分、三层共享水说明。现有配方、图标、纹理、三种语言及两端客户端注册无需随存储布局改 ID。若增设拆层手势，要补对应的操作说明。 |

### 已有 2–3 格旧塔如何升级

只加 LAYERS 默认值，旧塔的每个方块位置仍分别存在；旧格式在单格新代码下可能变成多个独立单层，上方悬空或失去热源。直接删除高格还会经过 `J/block/SteamerBlock.java:57–66` 的库存掉落与连拆；先拷贝库存再走普通拆除可能重复交付，先清块再校验可能丢失物品。没有代码证据表明旧塔本身必然导致整个世界崩溃。目前版本尚无此改造，这些属于升级设计风险。

1. 保留方块、物品、BE 注册 ID 及旧字段读取器。用持久化 schema 识别新旧，不能单凭 LAYERS=1 或缺 COVERED 推定已经迁移。最稳妥的是先发布能读取两种格式的版本；旧塔在可靠转换前保留可恢复的旧状态。
2. 服务端待同一柱的 2–3 个旧 BE 均可读取后，从底到顶快照。它们在同一水平区块，但可跨 16 格 section。校验边界、根和各层身份，保存**每层全部八槽**，包括高层旧水槽里的桶/瓶、各自 Water、NextLayer、已完成输出、锁定批次及余料。共享水超上限或出现无法映射的有效槽时保留迁移余项供一次领取，不能截断或凭空合并。
3. 根与来源位置写入同一持久恢复记录，保存原始快照和转换阶段；暂停加工、自动化、菜单转移。先构造并核对新层记录与持有的实物，再以迁移专用路径撤销来源，抑制普通 onRemove、连拆和掉落。根和已完成标记可在中途重启后幂等恢复，不能把已经退回的物品再退一次。若无法确认整列边界（含四层以上异常柱、缺 BE、混合新旧单位），维持旧读路径并保留原始数据。
4. 新增临时世界往返用例：2/3 层、跨 section、各层烹煮进度不同、上层遗留水和瓶、成品未领、满库存、迁移中断重启两次、玩家仍开菜单及迁移后爆炸。核对机身数量、实际栈与组件、托管、余料、水和逐层进度。以上为未来实现验收条件，本次未运行不存在的迁移器。

## 独立服务端与网络校验

### 物理端隔离

Fabric 的 main/client 入口分列于 `fabric/src/main/resources/fabric.mod.json:8–10`；`F/CantoneseDelightFabric.java:8–20` 注册燃料、公共初始化和战利品，`F/CantoneseDelightFabricClient.java:6–10` 才装载 renderer、模型和 Screen。NeoForge 的公共入口为 `N/CantoneseDelightNeoForge.java:6–10`；`N/CantoneseDelightNeoForgeClient.java:9–23` 使用 Dist.CLIENT 和 MOD 总线标注，模型、BER、鹅渲染和三项菜单屏幕均在该类中。公共钓鱼监听 `N/FishingLootEvents.java:10–19` 使用游戏事件且没有客户端类型。总线参数的 API 弃用见 01，当前双端启动均成功。

食谱书的共享物品类只持有空实现 Runnable，服务端 use 只返回物品结果，见 `J/item/CantoneseCookbookItem.java:10–17`。安装回调和 Minecraft.getInstance().setScreen 发生在 `J/client/ClientSetup.java:7–12`，书上点击和翻页在 `J/client/CookbookScreen.java:26–39`。机器菜单由服务端玩家打开，入口见 `J/block/ManualOilPressBlock.java:42–51`、`J/block/RoastingOvenBlock.java:79–86`、`J/block/SteamerBlock.java:49–54`。其余厨具的直接交互、公共声音事件、粒子类型、客户端预测用的数值方法均无实例化 Screen、renderer、客户端粒子引擎或声音引擎的路径。搜索生产入口、类型引用和九个 Mixin，再以双端独立服启动验证；没有发现服务端触发客户端类加载的阻塞。

### C2S 与权限边界

三模块生产源中没有模组自定义 C2S Payload/Packet 声明、接收注册或处理器。没有客户端提交菜品成品、价格、扣料数量、远端机器坐标或已解锁页的自定义协议。实际输入仍有下列原版入口，不能把“零个自定义包”解读为游戏不走网络。

| 功能 | 服务端依据、线程、距离与物品来源 |
|---|---|
| 方块右键、厨具投入/领取、压柄 | 原版 `ServerGamePacketListenerImpl.java:1126–1160` 调整到服务端线程，从玩家当前 ServerLevel、手及服务端实际栈出发，检查目标可交互范围、命中位置、建造高度和 mayInteract，再调用方块。包没有任意维度选择；该链没有为每个操作单列区块已加载或领地权限断言。蒸笼在 `J/block/entity/SteamerBlockEntity.java:38–46` 对拓扑/热源还有 hasChunkAt。压柄重查 BE、当前压柄高度、旁观者和服务端配方/库存，见 `J/block/ManualOilPressBlock.java:35–46`、`J/block/entity/ManualOilPressBlockEntity.java:46–64`。其余机器的配方和结算均来自服务器。 |
| 机器菜单点击、Shift、关闭 | 原版 `ServerGamePacketListenerImpl.java:1687–1738` 在主线程检查当前菜单、会话 ID、有效性及槽并执行服务器槽操作，客户端预测栈用于同步。榨油器/挂炉的 BE 身份和距离见 `J/menu/ManualOilPressMenu.java:29`、`J/menu/RoastingOvenMenu.java:36`、原版 `Container.java:80–94`；蒸笼额外比较真实塔、位置和距离平方 ≤64，见 `J/menu/SteamerMenu.java:60–85`。方块已换或 BE 不再有效后不会按旧窗口写回。一经打开，点击阶段依赖会话有效性；没有额外逐击调用第三方领地权限 API。原版 `AbstractContainerMenu.java:558` 处理关闭时携带栈。 |
| 食谱书、原版配方书 | 手持物品使用走原版 `ServerGamePacketListenerImpl.java:1187`，自定义书翻页、类别和说明按钮只变动本地视图。原版已读提示、配方书设置、放入配方分别走原版 `ServerGamePacketListenerImpl.java:514,520,1741`；设置/提示不涉及远程方块。模组的 3 个机器菜单均无供客户端直接完成菜谱的按钮处理器。 |
| 杂货商 | 实体互动取玩家当前维度中的实体并作距离检查，原版 `ServerGamePacketListenerImpl.java:1596`、`Villager.java:332–372` 约束已有交易者。原版选报价 `ServerGamePacketListenerImpl.java:756–766` 切回主线程，检查当前 MerchantMenu 和仍有效的交易玩家，`MerchantMenu.java:77,190–215` 处理会话与索引；每次选择没有另带维度、区块或独立授权参数。实际拿产物走服务端报价与两格付款校验，见 `MerchantResultSlot.java:49–60`、`MerchantOffer.java:187–204`。补货/使用次数走原版村民。本模组仅追加报价 `J/mixin/GrocerTradesMixin.java:12–14`。 |
| 容易误算成 C2S 的数据 | `J/block/SteamerBlock.java:50` 的位置与层数由服务端写给打开菜单的客户端；`J/menu/SteamerMenu.java:23–31` 限定层数。榨油器 `J/block/entity/ManualOilPressBlockEntity.java:89–93` 返回 ClientboundBlockEntityDataPacket，传动画所需状态。这两条均为 S2C。 |

**P2，菜单的维度保护依赖外部关闭。** `J/menu/SteamerMenu.java:60–74` 用打开时的 Level 验证旧塔，再用玩家当前坐标计算距离，没有比较两个 Level。挂炉和榨油器分别在 `J/block/entity/RoastingOvenBlockEntity.java:91`、`J/block/entity/ManualOilPressBlockEntity.java:115` 委托原版 `Container.java:80–94`；该方法从 BE 自己的世界查身份，再以玩家到 BlockPos 的几何距离判定。多人或独立服的回归场景是开着机器时被传送到另一维度的相同坐标附近；若原会话尚存，单靠这些谓词无法将之判为失效。本轮没有观察到跨维转移物品。最小修复为在服务器菜单验证开头比较玩家当前 Level 与库存所属 Level。

### 静态集合与生命周期

`J/registry/ModItems.java:20`、`J/registry/ModBlocks.java:20` 是固定注册名到供应器的映射；`J/world/GrocerTrades.java:14,27–40,56–68` 保存销售规格和工厂，不保存每个商人或交易玩家。配方书当前页面/条目存于 Screen 实例；客户端 opener 为无捕获安装回调。`J/block/entity/WokRuntime.java:19–32` 的服务器覆盖表是 WeakHashMap，生产读取的临时 Setup 虽捕获 server，却不写回该表。仓内 configure 调用来自 `Q/Gate111Audit.java:34`；未发现生产路径按登录玩家、世界或区块无限追加的静态引用。生产匹配从当前 server 的 RecipeManager 读取，数据包重载后没有一份持久配方列表需要清空。若将带强引用 server 的闭包作为未来的覆盖值写入，弱键本身不能打断此引用，届时宜在停服时主动移除。现状没有据此计 P1。

## 双端逐项对账

| 类别 | 当前磁盘／运行结果 | 差异和边界 |
|---|---|---|
| 注册、实体、配置 | 实服 ID 集逐项相同：75 物品、20 方块、7 BE、1 实体（鹅）、6 自定义 RecipeType、6 对应 Serializer、3 Menu、1 职业、1 POI。杂货商是职业。7 个功能方块物品，14 个 BlockItem 子类物品。入口见 `J/CantoneseDelight.java:17–26`。 | 未发现单端缺项；生产源码无独立的两套用户配置 schema。炒锅默认值同源 `J/block/entity/WokParameters.java:4–10`，交易条件同源 `J/world/GrocerTrades.java:27–40`。包内 42 个有 FOOD 组件的物品，其营养、饱和度、效果等探针导出字段一致；这个数包括食材。 |
| 配方、22 道菜与食谱 | 实服逐 ID 比较 58 份完整配方数据。炒锅 8、砂煲 6、蒸 4、挂炉 4，即 22 道；榨油 3、发酵 2、FD 锅 5、切配 8、工作台有序 8/无序 6、熔炉 2、烟熏 1、营火 1。书内 28 项由 22 道及 6 项加工说明组成。 `Q/Gate131Audit.java:40–67` 对照原料、产物数量、切份、配方引用与三语显示键；`Q/Gate140Audit.java:44–55` 核实依赖注册及标签。 | 两端通过；没有发现菜谱断链、阶段或数值漂移。菜肴一般由配方产出，不能用“一道菜必须一张独立战利品表”判断缺失。 |
| 资源、战利品 | 发布包共同的 474 份 assets/data 全部逐字节相等，并分别与当前工作区对应源文件吻合。两端各有 20 张方块表、1 张鹅实体表；核对表内本模组物品名均在已注册集合。参见 `R/data/cantonesedelight/loot_table/entities/goose.json:1`、`R/data/cantonesedelight/loot_table/blocks/steamer.json:1`。 | NeoForge 唯一新增的 assets/data 文件是下项堆肥 data map。钓鱼修改属于代码注册，见后列。 |
| 堆肥 | `neoforge/src/main/resources/data/neoforge/data_maps/item/compostables.json:2–4` 列一项 soybean_meal，chance 0.65。Fabric 经 `F/CantoneseDelightFabric.java:10` 调用 `J/CantoneseDelight.java:26`，唯一写入同一物品、0.65F；NeoForge 入口也调用公共初始化。 | 默认物品与概率完全一致。NeoForge 多一个 data map 供数据包覆盖；登记同一物品的概率不会在每次堆肥时额外执行第二次随机抽取。 |
| Tag | 两包均有 18 份标签文件，包括 c 的 3 份、minecraft 的 5 份及本模组的 10 份，无旧 forge: 引用；外部刀具标签 c:tools/knife 在实服食谱书验证中有可用选项。 | 下方 P3 记录一个仍走兼容别名的生鱼标签；当前两端均有别名桥接。 |
| 声音、本地化 | `J/registry/ModSounds.java:10–16` 的 12 个事件对应 `R/assets/cantonesedelight/sounds.json:1`，24 个 OGG 引用可解析。en_us 与 zh_cn 各 236 个键，键集相同、无空值，比较 %s/%d 等格式占位符未见差异，音效字幕键可解析。 | 注册和资源一致。未把占位图标或音质听感列为缺陷。界面字面量见 P3。 |
| 平台挂炉燃料 | `F/CantoneseDelightFabric.java:9` 按 Item 查询 FuelRegistry；`N/CantoneseDelightNeoForge.java:9` 对实际栈询问 SMELTING 的燃时。两端取余物的 hook 也各自走宿主 API；公共层 `J/recipe/RoastingFuel.java:8–12` 固定以一个燃料计算余物。 | **P2，第三方兼容。** 单人或独立服装按栈组件决定燃时的扩展时，Fabric 此查询不读取组件，NeoForge 可读取。未发现内置 58 条配方数值漂移。最小修复为定义共同支持的燃料语义，支持栈级覆盖时两端使用等价查询并回归同 Item 不同组件。 |
| 钓鱼加载事件 | `F/CantoneseDelightFabric.java:11–20` 修改第一个符合的 builder；`N/FishingLootEvents.java:12–19` 在 LOWEST 对已构造池追加，同用 `J/world/FishingCandidates.java:12–32` 去重、虾/鲈鱼权重各 10。池不可识别时两端都跳过。 | **P2，模组联动。** 独立服重载时若上游已冻结命中的池，NeoForge 第 18 行显式抛异常；本次默认独立服没有触发，未证明会崩服。最小修复为在可写构建阶段添加，或对冻结池保留原表并按重载记录一次。 |

### 自动化能力逐机对照

NeoForge 本模组没有 `RegisterCapabilitiesEvent` 的 IItemHandler 注册。核对 NeoForge 21.1.265 源码 `net/neoforged/neoforge/capabilities/CapabilityHooks.java:62–99`，内置适配按具体方块/BE 类型登记，未把任意模组 Container 自动包装为 ItemHandler.BLOCK。下表针对默认依赖；直接读取原版 Container 或由第三方自行适配是另一条访问路径。

| 机器 | NeoForge 能力查询 | Fabric Transfer / 设计依据 |
|---|---|---|
| 蒸笼 | 未注册，含 null；原版六面也不给槽位。 | `J/block/entity/SteamerBlockEntity.java:88–103`、`Q/Gate9Audit.java:172`。带面不开放；默认无方向包装能读整份库存，违背锁槽，见 P0。 |
| 挂炉 | 未注册；原版六面的槽列表为空。 | `J/block/entity/RoastingOvenBlockEntity.java:78–95`。Fabric 无方向包装仍能抵达炉道，容量/回滚与其单件入槽及重置进度不匹配。 |
| 榨油器 | 未注册，纯能力管道得不到该机库存；普通 Container／原版漏斗仍可访问。 | `J/block/entity/ManualOilPressBlockEntity.java:19,102–116`。Fabric 默认包装普通 Container；锁料拒写、结果槽限制可能使模拟或回滚失真。 |
| 炒锅、砂煲、发酵坛、晾晒腊肠 | 均无能力注册。 | 四类都直接继承 BlockEntity，并非公开 Container。见 `J/block/entity/WokBlockEntity.java:21`、`J/block/entity/ClayPotBlockEntity.java:24`、`J/block/entity/FermentationCrockBlockEntity.java:23`、`J/block/entity/HangingCantoneseSausageBlockEntity.java:13`。它们依靠各自交互；杂货架是职业工作点，不是第八个机器库存。 |

**P2（延续 02-03）**：独立服对挂炉或榨油器进行管道模拟、提交或回滚时，两端 API 暴露不等。库链见 `audit/02-gameplay-concurrency.md:49` 的 03 项及 `InventorySlotWrapper.java:111–129`。最小修复为逐机声明支持的面、槽、容量、锁及事务行为；禁用的厨房容器向两端的能力查询提供一致结果。若榨油器要支持自动化，只为认可的槽实现可撤销的转移，并核对模拟前后进度和各槽数量。

### 全部九个 Mixin、AT/AW 与重映射警告

两端元数据均指向 `R/cantonesedelight.mixins.json:2–6`。九项全在 common 的 mixins 数组，目标均是公共游戏类，无需要移到 client 数组的类。逐项检索没有 @Overwrite、@Redirect。对两个发布 JAR 逐类读取常量池。Fabric 的 getOffers、getSettings、registerBlockStates、turnBottleIntoItem、serverTick 分别映为 method_8264、method_16616、method_43990、method_7725、method_31651，三个 loot 字段分别为 field_953、field_943、field_987；NeoForge 保留以上 Mojang 名称。注入点和目标语义相同。

| 声明（位于 J/mixin/） | 目标与注入语义 |
|---|---|
| `J/mixin/VillagerTradesMixin.java:11–15` | AbstractVillager.getOffers 的 RETURN，按职业补充获取途径交易。 |
| `J/mixin/GrocerTradesMixin.java:10–14` | 同一方法 RETURN，按职业追加杂货商库存。两者均在公共代码中执行。 |
| `J/mixin/VillageFarmTemplateMixin.java:12–18` | SinglePoolElement.getSettings 的 RETURN，配合 @Shadow 的 template 识别村庄农田。 |
| `J/mixin/PoiTypesInvoker.java:10–14` | 调用 PoiTypes.registerBlockStates，为职业工作站建立状态映射。 |
| `J/mixin/LootPoolAccess.java:11–14` | LootPool.entries 读及 @Mutable 写；NeoForge 的钓鱼回调另受池冻结时机影响。 |
| `J/mixin/LootTableAccess.java:9–12` | 读取 LootTable.pools。 |
| `J/mixin/LootItemAccess.java:9–12` | 读取 LootItem.item。 |
| `J/mixin/BottleItemMixin.java:14–23` | BottleItem.turnBottleIntoItem 的可取消 HEAD，特定装瓶路径提前返回。 |
| `J/mixin/SaltFurnaceMixin.java:17–42` | AbstractFurnaceBlockEntity.serverTick 的 HEAD/RETURN，核对指定盐配方和输入输出差量才返瓶。@Unique 计数在炉实例上。 |

**01 的警告已定位到依赖。** `%TEMP%/cd-v1-audit-1796131359397b/build-5.log:213,218` 在 NeoForge 依赖 remap 阶段输出同一 selector。本次在锁定二进制 `architectury-neoforge-13.0.11.jar!/dev/architectury/mixin/forge/MixinMinecraft.class` 的常量池找到完全相同的字串；同版本源码包 `dev/architectury/mixin/forge/MixinMinecraft.java:38` 明写 `@At(value="INVOKE", target="{1}(Ljava/lang/String;)V", …, remap=false)`，外层目标为 Minecraft.destroy。依赖固定记录见 `gradle/verification-metadata.xml:460`。本模组九项中没有该目标。若需清理告警，应跟踪 Architectury 与 remapper 的组合，修改本模组注入没有依据。两端均未提供或声明自有 accesstransformer.cfg、*.accesswidener；所需访问走上述 accessor/invoker。两端 validateAccessWidener 均为 NO-SOURCE，见 `audit/01-build-and-jar.md:75`。

## P3　兼容别名、界面与日志

| 项 | 场景与证据 | 最小修复 |
|---|---|---|
| 生鱼使用旧复数标签 | 单人或独立服按统一食物标签查询。模组把海鲈鱼加入 `R/data/c/tags/item/foods/raw_fishes.json:4`。锁定 Fabric convention tags v2 2.12.0 的 `ConventionalItemTags.java:204–206,702`、NeoForge 21.1.265 的 `net/neoforged/neoforge/common/Tags.java:530–532` 都以 **c:foods/raw_fish** 为正式名。两端依赖 JAR 的 `data/c/tags/item/foods/raw_fish.json:8` 都选择性引用旧复数，当前仍能解析。 | 将当前贡献写到单数标准标签。若承诺兼容只查旧名的整合包，可同时保留旧入口，避免循环互引。 |
| 食谱书关闭按钮的文本 | 单人客户端打开书，`J/client/CookbookScreen.java:39` 的按钮文本为 Component.literal("×")。作为视觉符号可用，朗读无法取得“关闭”的语言文案。 | 保留图形，给按钮提供可翻译的关闭/朗读标签。 |
| 旧的空目录入口 | 单人食谱书生产入口 `J/client/CookbookScreen.java:26` 用带 RecipeManager 的重载；`J/cookbook/CookbookContent.java:34,41–43` 仍发布一个已弃用的无参 release()，只返回空书。现有调用位于 `Q/Gate130Audit.java:28`、`Q/Gate130ClientAudit.java:54`。 | 在淘汰旧探针时一起移除，或把演示空目录留在审计源集中。当前不会令实际开书为空。 |
| 损坏数据包可能反复打印同一个条目错误 | 单人/联机客户端，非默认包使某菜谱书条目无法构造，开书重建目录并逐次记录异常，见 `J/cookbook/FormalCookbookContent.java:39`、`J/client/CookbookScreen.java:26`。生产源码未查到 System.out.println；普通初始化 `J/CantoneseDelight.java:29`、钓鱼未命中 `J/world/FishingCandidates.java:32` 均不在常规逐 tick 打印路径。 | 在同一次数据包加载周期按条目去重，重载后允许再次诊断。 |
