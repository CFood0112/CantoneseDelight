# Gate10 — Clay Pot / 砂煲核心验收

2026-10-26 · `0.1.0-gate10` · `dev/v1-implementation`。本阶段只实现砂煲核心，未开始Wok，不合并main。

## Gate10.1 收尾状态（2026-10-27）

五项 Owner TBD 全部关闭，六道菜、锅巴和7 Brick有序合成已完成双端快速数据验收。当前65 Item /47 Recipe，最新正式包SHA见 [Gate10.1 Validation](GATE101_VALIDATION.md)。以下核心验收、数量对照和Gate10 JAR哈希为历史证据，本轮没有重跑这些长流程。

## 核心行为

`cantonesedelight:clay_pot` 为单方块、无GUI手动厨具。8个内部位置各1件，主手右键加入下一个空位；第9件不消耗。加工前潜行+空手后进先出撤回。完整唯一无序Recipe+足够水+现有有效热源才自动开始；开始后快照并锁定原输入、Recipe ID、结果、总时长、余留物、份数和锅巴标志。失热进入PAUSED、恢复继续；不腐坏、不烧焦、不自动出菜。

状态为IDLE/COOKING/PAUSED/READY/CRISPY_RICE_READY。输入/加水仅在IDLE接收，READY、粥尚有份数或锅巴待取均不接新材料。普通菜空手取1份后空闲；鲜虾粥精确3次各取1份，不需要空碗；煲仔饭先取1米饭、再取1保证锅巴，不能生成更多。

## 广义料理原料

接受规则为 **FoodProperties OR `cantonesedelight:cooking_ingredients`**，函数只接收ItemStack，不接收锅内状态/Recipe候选。容量/加工锁另行处理，材料分类本身不依赖现有组合。

该宽泛自有Tag使用 `replace:false`，结合两端锁定FD制品中真实存在的：

- `c:foods`
- `c:crops/grain`
- `c:foods/dough`
- `c:foods/pasta`

另加入原版蛋、糖、麦、蘑菇、海带、甘蔗、瓜类种子、牛奶桶等料理材料，以及本项目作物、肉类、面粉/淀粉、豆制品、油盐、酱料、调味生坯/整件熟制食物等宽泛列表。不是六Recipe输入并集；胡萝卜、马铃薯、苹果、牛肉、鸡蛋和FD raw_pasta等非本机正式组合食材同样允许。牛奶可作料理材料，但不会作为水源。

钻石、泥土、圆石、镐、剑、火把实测拒绝且不耗物。合理但错误的食物组合、缺料、多余胡萝卜均静默保留，不提示错误/缺少什么/哪些正确，不耗水、不进度、不锁定。撤回多余食材后才可开始。

全局探索原则已更新：GUI料理设备可接任意Item；无GUI世界厨具可粗分料理材料，但不得按Recipe候选接受/拒绝。Steamer生产逻辑不变，Wok与Fermentation Crock仅更新未来规格/迁移说明；本阶段未改其生产代码。

## 水和热源

独立水量最大3，不占8个食材位置。普通Vanilla水瓶未满时+1、立即返玻璃瓶；水桶补至3、立即返空桶；满时保持原容器不消耗。药水/效果药水、牛奶、岩浆均不提供水。沿用现有严格水瓶PotionContents判断，不加Fluid API。

水仅在真正开始时按Recipe一次扣除。错误/不完整/水不足/无热不扣；额外水不破坏匹配；失热不退款，后续继续不再收费。正常取完保留未花水，拆除则内部水全部丢失、不还原瓶桶。

热源直接复用 `SteamerBlockEntity.heatSource` 的已验证判定并检查lit状态，不改共享函数。只读已加载位置，无强制加载。声音/粒子为Vanilla基础资源：加料/加水有声音，只有COOKING新增轻量cloud反馈，PAUSED不继续生成烹饪粒子；热源自己的Vanilla火/烟行为未改。

## 六条实际Recipe

所有原料各1件，无序完整匹配；`farmersdelight:rice` 是两端实际锁定JAR的米ID，没有新注册米。

| Result | 原料 | 水 | ticks | 份数 | 锅巴 |
|---|---|---:|---:|---:|---|
| `sizzling_chicken_claypot` | 原版生鸡肉、葱、姜、蒜、酱油、糖、盐、蚝油 | 0 | 400 | 1 | 否 |
| `hakka_stuffed_tofu_claypot` | 豆腐、肉馅、葱、盐、酱油 | 0 | 400 | 1 | 否 |
| `cantonese_sausage_claypot_rice` | FD米、腊肠、酱油、糖、蚝油 | 1 | 500 | 1 | 是 |
| `fermented_bean_curd_chicken` | 原版生鸡肉、葱、姜、蒜、腐乳、酱油、糖 | 0 | 400 | 1 | 否 |
| `shrimp_congee` | FD米、虾、姜、葱、盐 | 3 | 600 | 3 | 否 |
| `garlic_vermicelli_shrimp_claypot` | 粉丝、虾、蒜、葱、酱油、盐 | 1 | 400 | 1 | 否 |

自有Type/Serializer均为 `clay_pot_cooking`，JSON字段为ingredients/water_requirement/cooking_time/servings/crispy_rice/result加type。机器不按六菜Item ID分支；仅按快照份数和crispy标志结算。

## 容器和存档守恒

原始输入在COOKING/PAUSED期间保留并锁住；完成时消费，先转READY、清掉待返队列，再在附近生成本批次余留物。酱油/蚝油按各端原生stack-aware remainder返回，正常数量为2/1/2/1/0/1个玻璃瓶。无GUI不新增空容器输出槽。选择已加载的邻近空位置并避开热源柱；不随机把空瓶扔进下方营火。

保存字段：Inputs（顺序）、Water、Stage、Recipe、Progress、Duration、Servings、Crispy、Result、Remainders。progress/duration用int，不读世界/墙钟时间。完成后Remainders为空；READY、保存加载及新JVM均不重新完成或返瓶。

破坏：IDLE返当前原料；COOKING/PAUSED返原始输入，失去进度/已花水；READY返未取份数；READY米饭同时返其保证且未取的锅巴；CRISPY_RICE_READY只返剩余1锅巴。已掉出的容器不再生成，内部水不退款，新放砂煲从空状态开始。

不实现Container/WorldlyContainer，不注册item/fluid capability，无GUI/漏斗/管道/自动加水/自动取菜/自动输出。实际漏斗抽取测试通过；不会把附近原有落物被漏斗吸取误当成砂煲接入。

## 双端专项验收

| 验证 | Fabric | NeoForge |
|---|---|---|
| 8格单件、第9件拒绝、LIFO撤回 | 通过 | 通过 |
| 正式食材及非Recipe合理食物允许，非料理材料拒绝 | 通过 | 通过 |
| 无序匹配、缺料/额外食材静默、不受候选组合影响 | 通过 | 通过 |
| 水瓶+1/桶补3、满水不耗、即时容器守恒、其他液体不加水 | 通过 | 通过 |
| 0/1/3水量、额外水、开始扣一次、缺水/无热不扣 | 通过 | 通过 |
| 六条Recipe字段/Codec、399/400、499/500、599/600边界 | 通过 | 通过 |
| 开始锁定、失热暂停/恢复、暂停不可取回/加料 | 通过 | 通过 |
| 普通菜1份、粥3份且无第4份、米饭后1锅巴 | 通过 | 通过 |
| 完成返瓶一次、READY加载不重复、READY/锅巴禁新输入 | 通过 | 通过 |
| 各状态破坏库存/结果/容器守恒 | 通过 | 通过 |
| 真chunk unload40tick、磁盘重载、无时间补算、继续 | 通过 | 通过 |
| 新JVM恢复IDLE顺序、水、加工/暂停进度、剩余2份粥及锅巴 | 通过 | 通过 |
| 新JVM恢复含瓶暂停批次：余留物快照→完成只返2瓶 | 通过 | 通过 |
| 新JVM恢复已READY：原2瓶实体仍在，停留/取菜无重放 | 通过 | 通过 |
| Dedicated Server启动及专项完成 | 通过 | 通过 |
| 真Client右键投料、拒钻石、潜行LIFO、加水、暂停、3粥+1饭+1锅巴 | 通过 | 通过 |
| 五状态模型、六结果及三语言资源加载 | 通过 | 通过 |
| 正式build、锁定依赖及release JAR纯净检查 | 通过 | 通过 |

长边界用同一生产ticker加速调用；实际卸载/新JVM和真实网络世界交互另行运行，不以单纯NBT round-trip替代。客户端正常等待600/500tick并取菜，没有GUI结算捷径。初次截图被Vanilla失焦暂停菜单遮住，只调整隔离审计客户端pauseOnLostFocus重取清晰画面，未改生产代码。初次漏斗夹具吸走上一个拆除测试落物，清理场景后验证通过。

未运行Gate1–9.1完整历史套件，未重跑Steamer全套。两端未发现Gameplay差异；使用相同common逻辑、JSON、tag和既有平台remainder桥。没有Wok、Grocer、Cookbook或新交易。

本地证据 `.tools/gate10-evidence/` 不进Git：`gate10-servers.log`、`gate10-restarts.log`、`gate10-edges.log`、`gate10-bottle-restarts.log`、两端ui-final/客户端日志、每端3张世界截图，以及release构建/检查。最终进程均成功退出；旧Goose DataFixer/Vanilla shader/sound/deprecation提示仍属既有诊断。

## 数量与正式包

| 项目 | Gate9.1 | Gate10 |
|---|---:|---:|
| Item | 58 | **65（60独立+5 BlockItem）** |
| Block /BE | 17 /5 | **18 /6** |
| Entity | 1 | **1** |
| Recipe Type /Serializer | 4 /4 | **5 /5** |
| Menu | 3 | **3** |
| 自有Recipe | 40 | **46** |

新增6结果Item+1砂煲BlockItem、1Block、1BE、1Type/Serializer、6Recipe。既有crispy_rice仅撤下临时食物属性，不新注册。完整V1 planned manifest保持75 Item，不因本阶段重复计数。

| 正式JAR | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate10.jar` | `6b652ade913ed21b4e985476ba70c43f891644a63fca38671b3715f225cff711` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate10.jar` | `ec7d60260c206987be2c67e0638bda2c01bdfc782284655d984f80ad1fba1fa1` |

无audit/test类、测试metadata、临时Recipe、第三方类/JAR泄漏；Java21 bytecode65。五份锁定依赖SHA不变，无新第三方库。资源仅代码模型与Vanilla占位图标，没有引入第三方美术。

## 五项 Owner TBD — Gate10.1 全部关闭

1. 六菜Nutrition：6/5/7/6/3/5。
2. 六菜Saturation Modifier：0.8/0.8/0.8/0.8/0.6/0.8。
3. 六菜Effects：指定FD Comfort及单一Vanilla一级100%效果，类型/时长见 [Gate10.1](GATE101_VALIDATION.md)。无Nourishment/always-eat/额外效果。
4. crispy_rice：2/0.6、实际饱和2.4，无任何效果。
5. Clay Pot：有序 `B B / B B / BBB`，7个minecraft:brick→1砂煲。

六条加工Recipe及核心代码未修改，粥仍3份。四菜完整生存链；啫啫鸡煲、煲仔饭和锅巴仍有后续Grocer蚝油来源缺口。无新增待Owner决定的问题。

## 复现和文件

```powershell
./tools/Prepare-Gate10AuditServers.ps1
./tools/gradle21.ps1 -Pgate1Audit -Pgate10Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -Pgate1Audit -Pgate10Audit -Pgate10Reload :fabric:runServer :neoforge:runServer
# 额外食材与调味料瓶重启边界，按顺序
./tools/gradle21.ps1 -Pgate1Audit -Pgate10Audit -Pgate10Edges :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -Pgate1Audit -Pgate10Audit -Pgate10BottleReload :fabric:runServer :neoforge:runServer
```

GUI-free客户端专项专服另加 `-Pgate10ClientServer`，25603/25604端口；审计客户端用 `Start-LocalClient.ps1 -Gate10Audit` 和对应端口。仅用一次性测试世界。审计包已移出测试mods；正式包用无audit参数 `clean build verifyPinnedModArtifacts` 重建，再执行 `Verify-ReleaseJars.ps1`。

手动入口：`./tools/Start-ManualClient.ps1 -Loader Fabric` 或NeoForge。新建可用指令的测试世界，`/give @s cantonesedelight:clay_pot`，在点燃营火上方放置；按表提供原料和水，空手取菜/潜行空手撤回。Gate10.1后六菜及锅巴均可在正常饥饿条件下食用，砂煲也可按7 Brick配方生存合成。

文件分组：ClayPotBlock/ClayPotBlockEntity/ClayPotRecipe；注册/版本；6Recipe+宽泛tag+blockstate/2block模型/7item模型/loot/3语言/pickaxe tag；Gate10Audit/ClientAudit/ClientFixture、审计分发与脚本开关；本记录/权威规格/实施计划/风险冲突/Survival/README。冻结的Steamer、Roasting、Crock和Goose生产代码均无diff。

完成后Commit/Push开发分支，停止Gate10，不开始Wok，不合并main。
