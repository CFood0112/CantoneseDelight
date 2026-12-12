# 批次 2 复核记录

双端分别在独立服务端运行。源码位于原仓库，验收世界与原始日志位于 D 盘隔离副本。

## 逐编号改动

| 编号 | 实现 |
|---|---|
| CD-P2-05 | 上半格采掘交给下半格结算，保留玩家和工具。爆炸传递原爆炸对象及掉落收集器。 |
| CD-P2-06 | 空砂煲、炒锅和蒸层跳过无效匹配。按输入和配方代次缓存失败匹配，挂炉复用炉道匹配。砂煲仅在进入暂停时标脏。 |
| CD-P2-07 | 榨油器同步批次起止、首次受阻及 80 tick 纠偏，客户端在相邻 tick 间插值。 |
| CD-P2-08 | 幼鹅查询首个命中即停，每次水岸评估最多发起两次完整寻路。 |
| CD-P2-09 | 成熟空心菜修复上下格后提前返回，跳过找水和生长。 |
| CD-P2-12 | 炒锅缺参数时保留可证实的终态成品，异常进行态返还实际原料及有界预扣油。 |
| CD-P2-13 | 砂煲联合校验计时、份数、结果、投入与容器余物，残缺批次保留实物。 |
| CD-P2-14 | 发酵坛封存异常时解封，保存可识别原料与水。 |
| CD-P2-15 | 榨油器联合校验托管与产出，异常时一次性归还托管，覆盖恢复 tick 前后拆机。 |
| CD-P2-17 | 挂炉按炉道记录配方 ID 与实际输入组件，身份不符时仅清该道进度。 |
| CD-P2-18 | 腊肠从 AGE 下界恢复缺失的干燥计数。 |
| CD-P2-19 | 装载或放置时安排孤立上格核验，限本区块，无掉落清理。 |
| CD-P2-20 | 蒸笼、挂炉、榨油器在坐标距离检查之前验证玩家与机器同世界。 |
| CD-P2-21 | 挂炉按物品默认栈求燃时，按默认物品容器结算余物，两端验证普通与带组件熔岩桶。 |
| CD-P2-22 | NeoForge 保留已冻结的目标鱼池，同一重载表重复回调只记录一次。 |
| CD-P2-23 | 三种合法油料共用准入检查，配方编解码拒绝第四种及混入第四种的候选。 |
| CD-P3-01 | 14 处区块检查改为无加载查询，真实世界生成时查询 WorldGenRegion 可访问范围。 |
| CD-P3-02 | ModMenus 替换待移除工厂。 |
| CD-P3-03 | 删除 NeoForge 客户端注解已弃用的 bus 参数，保留物理端限制。 |
| CD-P3-04 | 创造栏物品注册消除泛型可变参数数组警告。 |
| CD-P3-06 | 杂货商先索引已有商品再生成缺项，保留既有报价对象与库存。农民旧报价筛选另做回归。 |
| CD-P3-09 | 食谱书按配方加载代次与缺失条目去重记录解析错误。 |
| CD-P3-10 | 无参 CookbookContent.release() 移出生产接口，空目录测试夹具归探针所有。 |

## 命令与实测结果

诊断构建使用 :fabric:build :neoforge:build --offline --dependency-verification lenient --warning-mode all，临时 init script 开启 -Xlint:deprecation 和 -Xlint:unchecked。构建成功。21 条 javac 诊断降为 2 条，均为批次 1 蒸笼调用 BlockEntity.setBlockState 的弃用警告。严格校验仍按批次 4 处理。

| runServer 参数（均加 -Pgate1Audit） | Fabric | NeoForge |
|---|---|---|
| -PtwoBlockOvenAudit | [通过 · 20s](D:/cd-batch2-freeze-20261203/logs/fabric-twoBlockOvenAudit.log) | [通过 · 22s](D:/cd-batch2-freeze-20261203/logs/neoforge-twoBlockOvenAudit.log) |
| -PtwoBlockOvenAudit -PtwoBlockOvenReload | [通过 · 19s](D:/cd-batch2-freeze-20261203/logs/fabric-twoBlockOvenReload.log) | [通过 · 21s](D:/cd-batch2-freeze-20261203/logs/neoforge-twoBlockOvenReload.log) |
| -PmodelBehaviorAudit | [通过 · 22s](D:/cd-batch2-freeze-20261203/logs/fabric-modelBehaviorAudit.log) | [通过 · 24s](D:/cd-batch2-freeze-20261203/logs/neoforge-modelBehaviorAudit.log) |
| -PmodelBehaviorAudit -PmodelBehaviorReload | [通过 · 20s](D:/cd-batch2-freeze-20261203/logs/fabric-modelBehaviorReload.log) | [通过 · 23s](D:/cd-batch2-freeze-20261203/logs/neoforge-modelBehaviorReload.log) |
| -Pgate10Audit | [通过 · 44s](D:/cd-batch2-freeze-20261203/logs/fabric-gate10Audit.log) | [通过 · 29s](D:/cd-batch2-freeze-20261203/logs/neoforge-gate10Audit.log) |
| -Pgate112Audit | [通过 · 22s](D:/cd-batch2-freeze-20261203/logs/fabric-gate112Audit.log) | [通过 · 24s](D:/cd-batch2-freeze-20261203/logs/neoforge-gate112Audit.log) |
| -Pgate4Audit | [通过 · 53s](D:/cd-batch2-freeze-20261203/logs/fabric-gate4Audit.log) | [通过 · 57s](D:/cd-batch2-freeze-20261203/logs/neoforge-gate4Audit.log) |
| -PoilPressBatchAudit | [通过 · 20s](D:/cd-batch2-freeze-20261203/logs/fabric-oilPressBatchAudit.log) | [通过 · 22s](D:/cd-batch2-freeze-20261203/logs/neoforge-oilPressBatchAudit.log) |
| -Pgate6Audit | [通过 · 25s](D:/cd-batch2-freeze-20261203/logs/fabric-gate6Audit.log) | [通过 · 27s](D:/cd-batch2-freeze-20261203/logs/neoforge-gate6Audit.log) |
| -Pgate7Audit | [通过 · 30s](D:/cd-batch2-freeze-20261203/logs/fabric-gate7Audit.log) | [通过 · 32s](D:/cd-batch2-freeze-20261203/logs/neoforge-gate7Audit.log) |
| -Pgate121Audit | [通过 · 21s](D:/cd-batch2-freeze-20261203/logs/fabric-gate121Audit.log) | [通过 · 22s](D:/cd-batch2-freeze-20261203/logs/neoforge-gate121Audit.log) |
| -Pgate140Audit | [通过 · 20s](D:/cd-batch2-freeze-20261203/logs/fabric-gate140Audit.log) | [通过 · 22s](D:/cd-batch2-freeze-20261203/logs/neoforge-gate140Audit.log) |
| -Pgate9Audit | [通过 · 25s](D:/cd-batch2-freeze-20261203/logs/fabric-gate9Audit.log) | [通过 · 28s](D:/cd-batch2-freeze-20261203/logs/neoforge-gate9Audit.log) |

## 新增断言与性能对照

- 同一上格通过玩家和爆炸分别破坏时，仅请求一次下格掉落，工具、玩家、原点或爆炸衰减半径匹配。另用无邻居通知的区块数据和新 JVM 验证三类孤立上格清理。
- 三菜单拒绝相同坐标的异维度玩家。七种单块以异常字段载入、重存、重载、拆除，核对投入、产出或机身数量。其中杂货交易检验旧报价筛选、存量交易、价格及补货。
- 重复冻结鱼池回调保留原表，含组件的燃料与基础燃料结算一致。序列化器拒绝混入第四种原料。
- 空砂煲、三层空蒸笼各测 100 tick，配方查询 100 → 0、300 → 0。榨油处理及受阻共 140 tick，同步 141 → 3。固定随机种子、不可达目标的 1200 次水岸评估，总寻路 79 → 43，单次峰值 8 → 2。前值取自 Fabric 仪器化基线，修复后两端结果相同。

## 本批源码与探针文件

下列路径相对于仓库根目录。

- common/src/audit/java/dev/cfood/cantonesedelight/audit/BatchTwoHarvestAudit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/BatchTwoPerformanceAudit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate10Audit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate112Audit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate121Audit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate130Audit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate130ClientAudit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate2Audit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate2ContentAudit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate3Audit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate6Audit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate7Audit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/mixin/HarvestContextProbe.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/mixin/PressSyncProbe.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/mixin/RecipeScanProbe.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/ModelBehaviorAudit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/OilPressBatchAudit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/SingleBlockRecoveryAudit.java
- common/src/audit/java/dev/cfood/cantonesedelight/audit/TwoBlockOvenAudit.java
- common/src/audit/resources/cantonesedelight-gate1-audit.mixins.json
- common/src/main/java/dev/cfood/cantonesedelight/block/DelightCropBlock.java
- common/src/main/java/dev/cfood/cantonesedelight/block/entity/ClayPotBlockEntity.java
- common/src/main/java/dev/cfood/cantonesedelight/block/entity/FermentationCrockBlockEntity.java
- common/src/main/java/dev/cfood/cantonesedelight/block/entity/HangingCantoneseSausageBlockEntity.java
- common/src/main/java/dev/cfood/cantonesedelight/block/entity/ManualOilPressBlockEntity.java
- common/src/main/java/dev/cfood/cantonesedelight/block/entity/RoastingOvenBlockEntity.java
- common/src/main/java/dev/cfood/cantonesedelight/block/entity/SteamerBlockEntity.java
- common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokBlockEntity.java
- common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokHeat.java
- common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokRuntime.java
- common/src/main/java/dev/cfood/cantonesedelight/block/HangingCantoneseSausageBlock.java
- common/src/main/java/dev/cfood/cantonesedelight/block/PairedBlocks.java
- common/src/main/java/dev/cfood/cantonesedelight/block/RoastingOvenBlock.java
- common/src/main/java/dev/cfood/cantonesedelight/block/SteamerBlock.java
- common/src/main/java/dev/cfood/cantonesedelight/block/WildCropBlock.java
- common/src/main/java/dev/cfood/cantonesedelight/cookbook/CookbookContent.java
- common/src/main/java/dev/cfood/cantonesedelight/cookbook/FormalCookbookContent.java
- common/src/main/java/dev/cfood/cantonesedelight/entity/GooseEntity.java
- common/src/main/java/dev/cfood/cantonesedelight/menu/ManualOilPressMenu.java
- common/src/main/java/dev/cfood/cantonesedelight/menu/RoastingOvenMenu.java
- common/src/main/java/dev/cfood/cantonesedelight/menu/SteamerMenu.java
- common/src/main/java/dev/cfood/cantonesedelight/mixin/PairedBlockBreakMixin.java
- common/src/main/java/dev/cfood/cantonesedelight/recipe/OilPressingRecipe.java
- common/src/main/java/dev/cfood/cantonesedelight/recipe/RoastingFuel.java
- common/src/main/java/dev/cfood/cantonesedelight/registry/ModItems.java
- common/src/main/java/dev/cfood/cantonesedelight/registry/ModMenus.java
- common/src/main/java/dev/cfood/cantonesedelight/world/GooseSpawning.java
- common/src/main/java/dev/cfood/cantonesedelight/world/GrocerTrades.java
- common/src/main/java/dev/cfood/cantonesedelight/world/LoadedChunks.java
- common/src/main/java/dev/cfood/cantonesedelight/world/Seawater.java
- common/src/main/resources/cantonesedelight.mixins.json
- fabric/src/main/java/dev/cfood/cantonesedelight/fabric/CantoneseDelightFabric.java
- neoforge/src/audit/java/dev/cfood/cantonesedelight/audit/neoforge/Gate1NeoForge.java
- neoforge/src/main/java/dev/cfood/cantonesedelight/neoforge/CantoneseDelightNeoForge.java
- neoforge/src/main/java/dev/cfood/cantonesedelight/neoforge/CantoneseDelightNeoForgeClient.java
- neoforge/src/main/java/dev/cfood/cantonesedelight/neoforge/FishingLootEvents.java
