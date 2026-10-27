# Gate 12.0 — Grocer Foundation

2026-10-27 · `dev/v1-implementation` · `0.1.0-gate12.0`

**Gate12.0 Foundation / PASS**。只建立货架、独占职业/POI和交易参数入口。没有进入Gate12.1，正式交易价格及其他数值均未冻结。

## Grocery Shelf

- Block/BlockItem均为`cantonesedelight:grocery_shelf`，普通`Block`，不是EntityBlock，无BlockEntity、Container、Menu或储物GUI。
- 采用原版木材属性、2.5硬度，货架基础模型使用Vanilla木板/陶瓦纹理；普通放置消耗1，生存斧破坏掉自身1。无复杂交互。
- 补齐blockstate、block/item model、self-loot、追加斧采掘tag和en_us/zh_cn/zh_hk。原Steamer、Manual Oil Press斧标签保留。
- 本轮未指定工作站生存合成或其他来源，因此无新增Recipe；基础可通过创造栏或`/give @s cantonesedelight:grocery_shelf`测试。完整Grocer Survival路线前需要Owner明确工作站来源。

## Profession / POI

`cantonesedelight:grocer`职业只接受`cantonesedelight:grocery_shelf` POI；POI只包含该货架BlockState，1个工作位、有效范围1，使用正常工作站规则。common DeferredRegister注册，两端不复制职业业务逻辑。

在SETUP时检查Vanilla PoiTypes状态索引：Loader已经绑定且一致则保留；缺失则通过窄范围common Invoker调用Vanilla registerBlockStates；若与其他POI冲突则拒绝，不覆盖其他职业。`minecraft:acquirable_job_site`和`minecraft:village`标签均为追加，replace=false。

隔离世界实际放入货架、生成成年普通无职业村民，不注入JOB_SITE/POTENTIAL_JOB_SITE、不手动赋Grocer：两端均由原版AI自行认领货架并成为Grocer。未交易时拆除货架，原版AI删除工作记忆并恢复无职业。已交易锁职业等其他规则沿用Vanilla，本轮没有新增职业AI或改写该逻辑。工作声音暂复用Vanilla librarian，基础职业围裙为本项目生成的开发像素资源，无第三方美术依赖。

两端实际显示名键不同，三语言同时覆盖：

- Fabric：`entity.minecraft.villager.grocer`
- NeoForge：`entity.minecraft.villager.cantonesedelight.grocer`

两者职业注册ID均为`cantonesedelight:grocer`，不是两个职业。

## 九商品与交易框架

| Tier | 复用的现有正式Item ID |
|---|---|
| Novice | `salt`、`white_vinegar`、`soy_sauce` |
| Apprentice | `oyster_sauce`、`fermented_bean_curd`、`cantonese_cookbook` |
| Journeyman | `maltose`、`shrimp_paste`、`five_spice_powder` |
| Expert | 空层级，后续批量/便利交易待定 |
| Master | 空层级，后续买回/批量交易待定 |

上述九Item此前均已注册。Cookbook原本就是stack1普通Item，已有基础模型及三语言文本，本轮没有补注册，也没有实现功能/GUI。75 Item计划基线与Gate11的74项实装差额是Grocery Shelf BlockItem，而非Cookbook；本轮加货架后达到75。

GrocerTrades集中定义五Tier、九Product与SaleTerms（emeralds/count/maxUses/xp/priceMultiplier）。正式`approvedTerms()`为空；不存在默认价格、数量、stock、XP或倍率。Grocer专用getOffers追加钩子只处理该职业，未来按已达到等级提供全部获批商品、避免Vanilla候选池默认抽取2条造成核心商品缺失；重复打开不重复追加，也不重置原MerchantOffer的已用次数。Farmer/Fisherman已有获取交易代码与Mixin保持原样，新增钩子对它们直接返回。

审计源临时给九商品设置明确测试值（7绿宝石/1商品/3次/2XP/0.09倍率），验证实际Offer创建、1–5级3/6/9/9/9条、重复打开/已用次数和其他职业不受影响，finally恢复正式空表。这些数字只存在`src/audit`；真实自然认领测试中的Grocer仍无Offer，正式JAR不含该审计类或测试配置。

仍需Owner在后续冻结：每商品价格和数量、maxUses/库存次数、XP、price multiplier、Expert/Master具体批量/便利项，以及买回商品/数量/价格。没有擅自新增买回商品或销售商品。

盐的海水加工、酱油/腐乳发酵路线和所有旧机器/调味料Recipe不变。白醋、蚝油、虾酱等尚未因此获得完整Survival路线，留Gate12.1交易正式冻结后处理。

## 双端验证结果

| 定向项目 | Fabric | NeoForge |
|---|---|---|
| Shelf Block/BlockItem/普通放置消耗1 | PASS | PASS |
| 斧破坏、掉落恰好1、移除POI | PASS | PASS |
| 货架无BE/Menu，BE/Menu计数不变 | PASS | PASS |
| POI状态索引、acquirable tag、独占工作站 | PASS | PASS |
| 其他已注册职业不认领该货架，Grocer不认领其他POI | PASS | PASS |
| 普通无职业村民自然认领并成为Grocer | PASS | PASS |
| 未交易村民失去工作站后按Vanilla恢复无职业 | PASS | PASS |
| 实际职业翻译键、货架及Cookbook三语言 | PASS | PASS |
| 九商品复用、精确商品层级、空Expert/Master | PASS | PASS |
| 正式交易参数为空，实际Grocer无测试价Offer | PASS | PASS |
| audit-only参数的生成/已达等级完整追加/去重/stock保持 | PASS | PASS |
| Grocer追加钩子不影响Farmer/Fisherman原交易 | PASS | PASS |
| clean common编译、Fabric/NeoForge build | PASS | PASS |
| 五项锁定依赖、Java21、release无audit或第三方类泄漏 | PASS | PASS |
| release模型/POI tags/loot/Cookbook资源/三语言/57 Recipe | PASS | PASS |

首次审计编译发现夹具调用了protected Block接口，改为BlockState公开接口后通过；不需要变更产品行为。共享采掘tag经最终检查确认保留已有两项，只追加货架。最终检查无未解决失败。

本轮没有运行Wok状态机、旧机器历史套件、新JVM批次持久化或Client人工画面验收；Client所需资源做正式包存在性/JSON/三语言检查，实际职业及世界行为在两端服务器执行。

复现：

```powershell
./tools/Prepare-Gate120AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate120Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy clean :common:compileJava :fabric:build :neoforge:build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

隔离环境`fabric/run/gate120-audit`、`neoforge/run/gate120-audit`，复用已有接受EULA副本；仅测试世界临时强制加载1个chunk、清理/创建测试平台和村民，退出时解除强制加载。正式玩法不force-load。日志`.tools/gate120-audit.log`含双端`GATE120 FOUNDATION SUCCESS`；构建及正式包日志为`.tools/gate120-release-build.log`、`.tools/gate120-release-check.log`。运行目录、世界和第三方JAR均不提交。

## 数量与正式包

| Registry /数据 | Gate11.3 | Gate12.0 |
|---|---|---|
| Item | 74（68独立+6 BlockItem） | 75（68独立+7 BlockItem） |
| Block | 19 | 20 |
| Profession / POI | 0 /0 | 1 /1 |
| BE /Entity /Menu | 7 /1 /3 | 7 /1 /3 |
| Recipe Type /Serializer | 6 /6 | 6 /6 |
| Recipe | 57 | 57 |

| 正式包 | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate12.0.jar` | `cba5b5145df1e780ca0c913c8b564451a574b916f4a49816ae3559aa16c3da11` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate12.0.jar` | `aaeffd5d73c96e2917242a38e147054c2ee6e652f2e12e8d80ab097d16f84e62` |

## 文件与停止点

新增ModVillagers、GrocerTrades、PoiTypesInvoker、GrocerTradesMixin；增补common初始化、ModBlocks/ModItems；货架blockstate/model/item model/loot、职业开发纹理、两项POI tags、追加axe tag、三语言；Gate120Audit、审计分发/Gradle开关、Prepare-Gate120AuditServers；版本、权威规格、README、实施/风险/冲突/Survival记录及本报告。

无影响Gate12.1的未解决架构冲突。工作站来源和交易平衡/买回细节仍需Owner指令，正式框架已留入口。当前开发分支保留修改，本轮未要求Git提交/推送，未提交、未合并main。完成Gate12.0后停止，不进入Gate12.1。
