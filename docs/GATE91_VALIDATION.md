# Gate 9.1 — Food Balance + Steamer Crafting 快速验收

2026-10-26 · `0.1.0-gate9.1` · `dev/v1-implementation`。只完成本轮冻结的四道蒸菜 FoodProperties/效果与蒸笼合成，不重构 Gate9 主体，不开始下一 Gate。

## 冻结结果

| Item | Nutrition | Saturation Modifier /实际值 | 现有FD Nourishment | Vanilla一级效果 |
|---|---:|---|---|---|
| `steamed_sea_bass` | 5 | 0.8 /8.0 | 3600 tick /3分钟 | Water Breathing I，1200 tick /60秒 |
| `stuffed_bell_pepper` | 5 | 0.7 /7.0 | 3600 tick /3分钟 | Absorption I，600 tick /30秒 |
| `steamed_garlic_vermicelli_shrimp` | 6 | 0.8 /9.6 | 3600 tick /3分钟 | Luck I，1800 tick /90秒 |
| `steamed_egg_custard` | 4 | 0.8 /6.4 | 4800 tick /4分钟 | Regeneration I，200 tick /10秒 |

全部正常可食用，遵守饥饿条件，没有 always-eat。效果概率100%，amplifier0；没有Comfort、自定义Effect或额外Buff。

沿用 Gate8.1 已验证的 `RoastPortionItem` 消费类，该文件本轮没有修改。仅把注册工厂提取成可传饱和倍率的共用 `nourishingFood`；原烧味份装仍经原 `portion` 入口委托同一工厂、固定倍率0.8，原配置不变。Vanilla效果由标准FoodProperties施加，现有FD Nourishment由原消费类按配置时长施加，不新建第二套架构。

## 最终有序合成

```text
B S B
B   B
B S B
```

B=`minecraft:bamboo`，S=`minecraft:string`，输出1个 `cantonesedelight:steamer`。**实际消耗6 Bamboo+2 String**。此前文字说4竹子而图中有6竹子，经明确询问后 Owner 选择按图有序合成；4竹子无序草稿已替换，没有保留两套配方。没有竹条等中间物。

四条原 `recipe/steaming/*.json` 没有改动，结果仍对应原四Item ID，时间保持800/700/900/600 tick。当前 **58 Item /40自有Recipe**；其余17 Block /5 BE /1 Entity /4 RecipeType及Serializer /3 Menu不变。本轮没有新注册对象，只增加1条Vanilla shaped crafting Recipe。

## 必要快速检查

新增 `Gate91QuickAudit` 在Loader完成注册/配方加载、**任何世界加载之前**运行，然后立即退出。Fabric使用SERVER_STARTING，NeoForge使用ServerAboutToStartEvent。复用各端真实Item注册与RecipeManager，未手动重造注册来替代生产配置。

| 快速检查 | Fabric | NeoForge |
|---|---|---|
| 四菜Nutrition、实际Saturation、正常饥饿条件 | 通过 | 通过 |
| 精确Vanilla效果类型/amplifier0/时长/100%且仅一个配置 | 通过 | 通过 |
| 同一已验证消费类及Nourishment配置3600/3600/3600/4800 | 通过 | 通过 |
| 现有FD Nourishment存在，无新自定义Effect注册 | 通过 | 通过 |
| 四条Steaming结果ID/数量/时间不变 | 通过 | 通过 |
| 有序合成加载、正确8格组合→1 Steamer、缺竹子不匹配 | 通过 | 通过 |
| 58 Item /40自有Recipe | 通过 | 通过 |
| 必要build、依赖锁定、正式release JAR检查 | 通过 | 通过 |

配置检查读取实际FoodProperties和共用消费对象的Nourishment时长；Nourishment施加机制本轮源码不变，沿用Gate8.1已验证路径。本轮没有重新跑真实食用/GUI/三层并行/水耗/热源/拆塔/保存/卸载/新JVM恢复或Gate8/8.1全量回归。

两端快速日志均有 `GATE91 QUICK SUCCESS ... worlds=0 ticks=0 recipes=40`，且没有“Preparing level”阶段。虽然复用Loader的runServer启动器加载数据，但在世界创建与游戏ticking前退出，不执行Dedicated Server长流程。最初探针System.exit等待Minecraft shutdown hook，已仅修正测试退出机制；没有扩大Gameplay验收范围。

旧Gate9审计里“39 Recipe/四菜无FoodProperties/没有蒸笼合成”的过期断言已同步为当前状态，防止以后人工重跑时误报；本轮没有执行它们。

复现快速数据检查（一次性目录，沿用已接受EULA）：

```powershell
foreach ($side in @('fabric','neoforge')) {
  New-Item -ItemType Directory -Path "$side/run/gate91-quick" -Force | Out-Null
  Copy-Item "$side/run/server-audit/eula.txt" "$side/run/gate91-quick/eula.txt"
}
./tools/gradle21.ps1 -Pgate1Audit -Pgate91Quick :fabric:runServer :neoforge:runServer
```

正式构建必须取消audit参数：

```powershell
./tools/gradle21.ps1 -UseSystemProxy clean build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

## 正式包

| JAR | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate9.1.jar` | `56edffd1ac1059cf1f37291f747816425db26ad168befac47d5ca94d2563993d` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate9.1.jar` | `cec45904292c0627078afc3c3cecde69a134edfca5c860d0e73677d9e85f7398` |

Java21 bytecode65；正式包无audit/test类、测试入口/metadata、临时配方或嵌入第三方类/JAR。五份锁定依赖SHA不变，无新依赖。证据在不进Git的 `.tools/gate91-evidence/`：quick-final、release-build、release-check日志。

## 文档、Survival与停止状态

两个旧Owner TBD均已关闭，权威§8.9与§22、Gate9验收、实施计划、风险/冲突记录、Survival及README均已同步。清蒸鲈鱼与蒸水蛋的食用生存链已具备；另两道含蚝油的菜仍受后续Grocer来源限制，这是现有获取缺口，不是食品/合成TBD。

修改范围：`ModItems.java`、新增 `recipe/crafting/steamer.json`、版本properties；隔离 `Gate91QuickAudit` 和两端启动期分发、Gradle可选开关、旧Gate9断言维护；上述文档。本轮没有修改任何Steamer Block/BE/Menu/Screen/Water/SteamingRecipe生产逻辑、四条steaming JSON或共用Nourishment消费类。

无未解决的新增Owner Gameplay冲突。完成后Commit/Push开发分支，停止在Gate9.1，等待下一条指令；不合并main。
