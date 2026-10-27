# Gate 11.0 — Wok Foundation

2026-10-27 · `0.1.0-gate11.0` · `dev/v1-implementation`。

本轮只建立炒锅基础方块、BlockEntity、预留状态和持久化。没有实现投料、翻炒操作、热源判定、油量转换/消耗、菜谱匹配、成品/烧焦计时或八道菜。未进入Gate11.1。

## 注册与世界方块

- 新增 `wok` Block、对应BlockItem及BlockEntityType，全部在common实现；Fabric/NeoForge没有复制玩法代码。
- `wok_spatula` 和 `burnt_mess` 早已注册，本轮保留原ID、属性及资源，没有重复注册。锅铲仍为现有基础耐久物品；黑糊糊保留原有食用属性，Wok尚不能产出。
- 炒锅支持普通BlockItem放置、铁镐破坏掉1个炒锅、移除BE及重新放置；模型使用Vanilla炼药锅材质，补齐blockstate、block/item模型、掉落、镐tag与en_us/zh_cn/zh_hk。
- 未增加生存合成。本轮可以通过创造栏或 `/give @s cantonesedelight:wok` 测试放置/破坏。普通放置保持空锅IDLE。
- 当前66 Item（60独立+6 BlockItem）、19 Block、7 BE、1 Entity、5 Recipe Type/Serializer、3 Menu、47 Recipe。只增加1 Item/Block/BE，未新增Wok Recipe Type或Menu。

## 保存的数据

| NBT字段 | 用途 | 新放置默认值 |
|---|---|---|
| `WokDataVersion` | 本Wok数据格式版本 | 1 |
| `Phase` | IDLE、STAGE_1、STAGE_2、DONE、OVERCOOKING、BURNT | IDLE |
| `PhaseElapsedTicks` | 当前阶段有效计时，long | 0 |
| `PhaseDurationTicks` | 当前阶段时长预留，long；0表示未指定 | 0 |
| `OilCharges` | 整数油量储备 | 0 |
| `StageOneStirred` / `StageTwoStirred` | 各阶段一次主动翻炒的完成标记 | false /false |
| `Ingredients` | 按加入顺序保存的ItemStack列表，保留数量/组件 | 空 |
| `StageOneIngredientCount` | 有序列表中属于阶段1的前缀长度 | 0 |
| `Recipe` | 可空的最终配方ID，允许第一阶段未锁定 | 不写入/null |

没有玩家可调用的填充/推进方法，也没有ticker。阶段定义不驱动转换；两个翻炒标记不会自动完成。时间未读世界时间或墙钟，不做离线补算；没有指定油量上限、原料容量、烹饪时间或操作窗口。原料getter返回副本，避免外部修改内部状态。

当前仅BE保存阶段，未在BlockState建立重复的阶段来源；没有动态渲染需要，因此尚未新增网络同步或Renderer。也没有Container、MenuProvider、GUI、HUD或通用烹饪框架。后续按阶段加入真实交互时再实现服务器推进及必要世界视觉同步。

## 双端定向验收

| 检查 | Fabric | NeoForge |
|---|---|---|
| common编译及平台build | 通过 | 通过 |
| Item/Block/BE链接、数量；原锅铲/黑糊糊ID复用 | 通过 | 通过 |
| 真实BlockItem放置，耗1且创建Wok BE | 通过 | 通过 |
| 生存玩家铁镐破坏，掉1炒锅且移除BE | 通过 | 通过 |
| 空锅默认状态及原生BE NBT工厂重建 | 通过 | 通过 |
| 六种阶段、原料顺序/数量/自定义组件及阶段分界保存 | 通过 | 通过 |
| 翻炒标记、油量、可空/非空Recipe ID保存 | 通过 | 通过 |
| long计时样本超过32位范围，无截断 | 通过 | 通过 |
| 正常保存关服后，新进程从真实世界磁盘重新加载上述数据 | 通过 | 通过 |
| 无ticker、Container/Menu；配方/Menu数量未增加 | 通过 | 通过 |
| 无审计参数正式构建、五份锁定依赖SHA、release纯净检查 | 通过 | 通过 |
| 正式包Wok模型/blockstate/掉落JSON存在且可解析 | 通过 | 通过 |

状态与计时样本由隔离审计代码写入，用于测试序列化，不是可玩的烹饪批次或正式平衡参数。未运行Wok玩法测试、Gate10/历史全量回归或真实客户端视觉验收。两端使用专门的 `run/gate110-audit` 世界，不修改用户游戏存档。

首次存档重载发现：缺失Recipe字段经空字符串解析后没有保留null。已修正为先判断空字符串，补充默认空锅NBT重建检查，并重跑两端保存/磁盘重载通过。审计编译时的EntityBlock接口类型和PowerShell空variant键解析方式也已修正；没有为这些检查扩展玩法。

本地证据（不提交Git）：`.tools/gate110-initial-build.log`、`gate110-foundation.log`、`gate110-reload.log`、`gate110-release-build.log`、`gate110-release-check.log`。最终两端均记录 `GATE110 FOUNDATION SAVE SUCCESS` 与 `GATE110 DISK RELOAD SUCCESS`。

```powershell
./tools/Prepare-Gate110AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate110Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate110Audit -Pgate110Reload :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy clean :common:compileJava :fabric:build :neoforge:build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

## 正式包

| 文件 | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate11.0.jar` | `b59d91af5dc854063d2090c4f47ca63a67be4faff020b4f58526abf20fb5a763` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate11.0.jar` | `b6352ec921c765f762e5ff6db81fee48b1a5817a6134e3a9d90ce2d1784adebd` |

Java21 bytecode65，无audit/test入口或第三方类/JAR泄漏，无新增依赖。

## 文件与下一阶段边界

新增：

- `common/src/main/java/dev/cfood/cantonesedelight/block/WokBlock.java`
- `common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokBlockEntity.java`
- `common/src/main/resources/assets/cantonesedelight/blockstates/wok.json`
- `common/src/main/resources/assets/cantonesedelight/models/block/wok.json`
- `common/src/main/resources/assets/cantonesedelight/models/item/wok.json`
- `common/src/main/resources/data/cantonesedelight/loot_table/blocks/wok.json`
- `common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate110Audit.java`
- `tools/Prepare-Gate110AuditServers.ps1`
- 本验收记录。

修改：ModBlocks/ModItems/ModBlockEntities；三语言及pickaxe tag；build.gradle、gradle.properties、Gate1Audit分发；README、权威规格、实施状态、Survival、风险和冲突记录。

Clay Pot、Roasting Oven和其他既有系统生产类及全部既有Recipe JSON无修改。未发现影响下一阶段状态机的架构冲突。未来仍须实施实际服务器状态转换、热源暂停、一次翻炒限制、批次返容器及拆除结算、完成/烧焦反馈；本轮不会默认这些行为已经通过验收。完成后停止，等待Gate11.1批准。
