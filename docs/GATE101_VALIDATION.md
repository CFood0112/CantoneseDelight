# Gate 10.1 — Clay Pot Food Balance + Crafting Validation

2026-10-27 · `0.1.0-gate10.1` · `dev/v1-implementation`。

本轮关闭Gate10的五项Owner TBD，只补食物属性/效果与一条砂煲合成。未改ClayPotBlock、ClayPotBlockEntity、ClayPotRecipe、六条clay_pot_cooking JSON或其他机器逻辑；鲜虾粥仍精确3份，锅巴仍为煲仔饭后的固定额外奖励。没有开始Wok，没有合并main。

## 最终食物值

| Item | Nutrition | Saturation Modifier | 实际Saturation | FD Comfort | Vanilla Effect |
|---|---:|---:|---:|---|---|
| `sizzling_chicken_claypot` | 6 | 0.8 | 9.6 | 4800tick /4min | Strength I，400tick /20s |
| `hakka_stuffed_tofu_claypot` | 5 | 0.8 | 8.0 | 4800tick /4min | Resistance I，400tick /20s |
| `cantonese_sausage_claypot_rice` | 7 | 0.8 | 11.2 | 6000tick /5min | Haste I，900tick /45s |
| `fermented_bean_curd_chicken` | 6 | 0.8 | 9.6 | 4800tick /4min | Fire Resistance，600tick /30s |
| `shrimp_congee`（每份，一锅3份） | 3 | 0.6 | 3.6 | 2400tick /2min | Regeneration I，100tick /5s |
| `garlic_vermicelli_shrimp_claypot` | 5 | 0.8 | 8.0 | 4800tick /4min | Speed I，600tick /30s |
| `crispy_rice` | 2 | 0.6 | 2.4 | 无 | 无 |

六菜均正常饥饿食用；效果保证100%、amplifier0。无always-eat、额外Nourishment、自定义Effect或未列Buff。锅巴使用普通Item，仅FoodProperties，无任何效果。原RoastPortionItem最小通用化为DelightFoodItem：同一食用完成回调在服务端解析一个既有FD效果Holder；新菜选择Comfort，旧烧味/蒸菜保持Nourishment。没有第二套食物消费架构或新依赖。

## 生存合成与数量

有序 `B B / B B / BBB`，B=`minecraft:brick`，7 Brick→1 `cantonesedelight:clay_pot`。仅一条正式Crafting Recipe，无无序/临时替代，无新中间物。Owner简写输出按既有砂煲Item执行。

当前65 Item（60独立+5 BlockItem）、18 Block、6 BE、1 Entity、5 Recipe Type/Serializer、3 Menu、47自有Recipe（46+1）。没有新增Registry ID。四道砂煲菜生存链已完整；啫啫鸡煲、腊肠煲仔饭及锅巴仍有未来Grocer蚝油来源缺口。本轮食品/砂煲合成均不再TBD。

## 快速验证结果

| 定向检查 | Fabric | NeoForge |
|---|---|---|
| 六菜精确Nutrition/实际Saturation/正常饥饿 | 通过 | 通过 |
| 唯一Vanilla效果类型、amplifier0、tick、100% | 通过 | 通过 |
| 现有FD Comfort Holder、精确时长、无Nourishment/自定义Effect | 通过 | 通过 |
| 锅巴2/0.6、无效果、无always-eat | 通过 | 通过 |
| 六条加工Recipe指向/结果count1、粥servings3 | 通过 | 通过 |
| 旧烧味/蒸菜仍选择Nourishment（共享消费类最小相关检查） | 通过 | 通过 |
| 65 Item /47自有Recipe | 通过 | 通过 |
| 唯一砂煲有序配方加载，正确图案输出1 | 通过 | 通过 |
| 缺砖、中心填砖、同数量错图案均不匹配 | 通过 | 通过 |
| 正式clean build及锁定依赖SHA | 通过 | 通过 |
| release JAR纯净/Java21检查 | 通过 | 通过 |

快速探针在实际Loader完成数据加载、世界创建前运行：两端均记录 `GATE101 QUICK SUCCESS ... worlds=0 ticks=0 recipes=47` 后退出。没有创建/恢复世界、运行GUI、专服长流程、8格/水/热/份装/锅巴状态机、chunk卸载、新JVM持久化或历史Gate套件。无失败项，无需扩大验证。审计源码仅在显式gate1Audit开关加入，正式包不包含。

复现：先创建每端 `run/gate101-quick` 并沿用本地已接受的EULA，随后执行：

```powershell
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate101Quick :fabric:runServer :neoforge:runServer --console=plain
./tools/gradle21.ps1 -UseSystemProxy clean build verifyPinnedModArtifacts --console=plain
./tools/Verify-ReleaseJars.ps1
```

本地日志（不进Git）：`.tools/gate101-quick.log`、`.tools/gate101-release-build.log`、`.tools/gate101-release-check.log`。构建沿用既有Gradle弃用提示，所有任务成功；五份锁定第三方制品SHA未变。

## 正式包SHA-256

| JAR | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate10.1.jar` | `a556d7d3a3f5368d86327f1c7c32cd1209270f2abdc2bd941e51af970cb6bd58` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate10.1.jar` | `3a29528ed4035a4a12e4492594d228b4c0e4c28f49811d682568ab5ae6ad9273` |

无audit/test类、测试metadata、第三方类/JAR泄漏；Java21 bytecode65。正式依赖和资源路径不变。

## 修改范围与停止

- 食物：ModItems、RoastPortionItem→DelightFoodItem；版本号。
- 数据：新增唯一crafting/clay_pot.json。
- 快速检查：Gate101QuickAudit、审计入口及Gradle隔离开关；旧Gate10数据断言及Gate9.1类引用做最小适配，未运行旧完整套件。
- 文档：权威规格、Gate10旧TBD关闭、本记录、实施状态、Survival清单、冲突/风险、README。

完成后提交并Push当前开发分支；停止等待Owner下一条指令，无待决Gameplay问题。
