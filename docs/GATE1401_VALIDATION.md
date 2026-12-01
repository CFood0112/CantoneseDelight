# Gate 14.0.1 — Fermentation Crock Exploration Consistency Fix

2026-10-28（Asia/Hong_Kong）。分支 `dev/v1-implementation`，继续Gate14.0尚未提交的审计工作区。

**RB-01 CLOSED / Gate 14.0.1 PASS**

本轮仅修正发酵坛准备阶段的探索一致性，不进入Gate14.1。Recipe、水需求、时间、产量、密封批次、成品领取、容器与存档字段不变。没有改其他机器、Cookbook、食品平衡、Registry或Recipe JSON。

## 最终交互规则

普通投料允许条件为：`ItemStack.has(DataComponents.FOOD) || ItemStack.is(cantonesedelight:cooking_ingredients)`。复用现有正式tag，不新增分类体系。每次接受1个实际堆栈物品，保留其组件和投入顺序；明显非食材如钻石/铁剑/泥土/红石静默拒绝。

删除了两处候选过滤：

1. 普通投料不再构造candidate并查询`FermentingRecipe.accepts`决定是否接收。
2. 加水不再检查当前原料能否属于需水配方，只检查现有单charge容量；原版水瓶/水桶仍各提供1 charge并即时返原容器。满水时拒收额外水且不消耗容器。

真实Recipe仅在OPEN状态空手尝试封坛时，检查完整原料+水。唯一完整匹配才封坛；无匹配、缺失、多余、冲突均静默保持OPEN，不计时、不消耗已存水、不锁料、不产出。Sneak+空手仍LIFO退最后一项，保留组件。水可按原有规则使用自备空瓶回收。

因此豆腐+盐若额外加入了水，也只是无效准备；玩家可把水回收入自备空瓶后按既有water=0配方封坛。不是新增需水腐乳配方，也不因为豆腐候选而拒收水。

移除`invalid`、`incomplete`、`conflict`提示行为及三语言对应3个键。保留已封坛提示与成品取酱油需要瓶子的提示，它们描述实际状态/容器而非配方答案。三语言现在各223键（226−3），本轮没有改Cookbook正式内容或其他文本。

## 双Loader定向验证

采用隔离localhost Dedicated Server，在真实生产BE交互/原版库存中验证；未启动旧Gate全套测试，没有替换或缩短正式发酵Recipe时长。测试代码只在`src/audit`编译。

| 检查 | Fabric | NeoForge |
|---|---|---|
| 胡萝卜、土豆、牛肉、黄豆可投；每次只扣1个 | PASS | PASS |
| 盐/糖无FOOD但通过现有tag可投入 | PASS | PASS |
| 钻石、铁剑、泥土、红石静默拒绝、不消耗；毒药水不作水 | PASS | PASS |
| 错误组合留坛，空手封坛失败保持OPEN；200次实际BE ticker不推进、不耗存水、不产物 | PASS | PASS |
| 错误组合LIFO全退，原手中剩余量+返还量精确守恒 | PASS | PASS |
| 隔离移除全部发酵Recipe时，食材/tag材料/水仍可加入 | PASS | PASS |
| 有效配方多1糖不能封坛；可撤回糖；临时重复Recipe冲突也静默保留 | PASS | PASS |
| 玩家提示记录器：投料拒收/错误/缺失/多余/冲突均无配方提示 | PASS | PASS |
| 酱油缺水不封；水瓶返1瓶；第二水桶不消耗；原密封锁料/提前开坛保持 | PASS | PASS |
| 酱油第119999 tick尚未完成，第120000 tick产8；8个空瓶逐次领取精确8份 | PASS | PASS |
| 腐乳water0/time72000/result4不变；第71999 tick未完成，最后1tick完成，空手取4 | PASS | PASS |
| 错误准备NBT往返保存原料顺序、命名组件、水；仍可退料 | PASS | PASS |
| 密封酱油NBT往返保持119877剩余tick、原料、水及8份快照；提前开坛清进度返原料 | PASS | PASS |
| 满背包取酱油只扣1瓶、落1产物、留7份；随后拆坛不凭空瓶装剩余酱油 | PASS | PASS |
| 实际停服保存后新JVM恢复错误准备：命名胡萝卜/土豆/盐/糖顺序、水1、OPEN/0进度正确 | PASS | PASS |
| 新JVM恢复后仍不错误开工；全部LIFO撤回，水用自备瓶回收，无复制/吞物/提示 | PASS | PASS |
| clean common compile、两端build、5项依赖SHA及release guard | PASS | PASS |

正式配方在两端均精确2条；全模组仍75 Item/20 Block/7 BE/1 Entity/6 Type与Serializer/3 Menu/1 Profession/1 POI/58 Recipe。本轮未新增注册或Recipe。

## 执行与证据

```powershell
./common/src/audit/Prepare-Gate1401Servers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate1401Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate1401Audit -Pgate1401Reload :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy clean :common:compileJava :fabric:build :neoforge:build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

三个Gradle执行均exit0。两端分别记录`GATE1401 TARGETED SUCCESS`和`GATE1401 NEW JVM RELOAD SUCCESS`。本机忽略证据：`.tools/gate1401-targeted.log`、`gate1401-reload.log`、`gate1401-build.log`、`gate1401-release-guard.log`；实际隔离存档在各Loader的`run/gate1401-audit/`，不进入Git。

| 当前开发JAR（保留既有版本号，非正式发布） | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate13.1.jar` | `f37d4f403d8ca37090aae66c17fd39851d33855abccb565545757f8b0d9d7308` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate13.1.jar` | `270f6cd76e9d0f0359d5bd21f894ab28218aaa3f9d59907b6c50947568d026aa` |

Java21/class65；正式JAR无audit/test类、审计metadata或嵌套第三方类/JAR。58生产Recipe未修改，原生产状态保存字段/读写和ticker逐字不变。

## 文件与旧审计处理

- 生产：仅`FermentationCrockBlockEntity.java`的准备分类、加水及封坛失败提示分支；三语言只删除发酵坛3个过时提示键。
- 审计：新增`Gate1401Audit`、`Prepare-Gate1401Servers.ps1`及必要Gradle/入口参数接线。旧Gate4中两处候选拒收断言改为新规则，避免未来误测旧玩法；本轮未执行其完整套件。
- Gate140Audit的实时胡萝卜探针现在检查修正后行为；`docs/audit/gate140/`与原始Gate14.0报告保留修正前证据，仅在报告顶部追加后续关闭指引，不覆写历史清单。
- 文档：权威§2.1/§9.7、README/实施/风险/冲突当前摘要及本报告同步。Gate14.0其余Known Issues/Future/5组NEEDS TEST不在本轮扩展。

修正后已确认剩余Release Blocker为0；这仅关闭RB-01，不替代Gate14.1/14.2最终整合与候选验证，也不宣称V1 Release Ready。没有新Owner玩法决策。本轮未请求Commit/Push，工作区保持可审阅修改，未合并main。完成后停止，等待下一条指令。
