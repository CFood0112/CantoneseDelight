# Gate 11.3 — Wok Finalization

2026-10-27 · `dev/v1-implementation` · `0.1.0-gate11.3`

**Gate 11 CLOSED / PASS**。Gate11.2两项Owner TBD（八菜食品属性、厨具生存合成）全部关闭，无新增Wok Owner TBD。本次只接食品属性、2条合成和定向验证；Gate11.0–11.3作为同一个完整成果提交。没有进入下一Gate或合并main。

## 八道最终食物

| Item | Nutrition | Saturation Modifier | 实际Saturation | Nourishment ticks | Vanilla Buff /ticks |
|---|---|---|---|---|---|
| `beef_chow_fun` | 7 | 0.8 | 11.2 | 6000 | Speed I /600 |
| `shrimp_scrambled_eggs` | 5 | 0.8 | 8.0 | 4800 | Regeneration I /100 |
| `pineapple_sweet_and_sour_pork` | 7 | 0.8 | 11.2 | 6000 | Strength I /400 |
| `soy_sauce_shrimp` | 6 | 0.8 | 9.6 | 4800 | Haste I /600 |
| `soy_sauce_fried_noodles` | 6 | 0.8 | 9.6 | 6000 | 无 |
| `ginger_scallion_beef` | 6 | 0.8 | 9.6 | 4800 | Strength I /400 |
| `shrimp_paste_water_spinach` | 4 | 0.7 | 5.6 | 3600 | 无 |
| `fermented_bean_curd_water_spinach` | 4 | 0.7 | 5.6 | 3600 | 无 |

全部正常饥饿时食用，不always-eat；现有FD Nourishment、amplifier0。表中Vanilla增益均100%、amplifier0，无Comfort、自定义或额外Effect。Owner逐菜表实际为5道带Vanilla增益、3道不带，已按表执行；验收文字“四道/四道”为计数笔误，不另造增益。

沿用DelightFoodItem食用完成逻辑；仅令ModItems共用注册方法支持Vanilla effect为空，原非空路径不变。既有14道共用消费路径食品的营养/饱和/FD种类时长/Vanilla种类时长概率均追加定向保护；全部其他既有Item注册声明与11.2文件快照逐字比较一致。DelightFoodItem、其他食品类和所有机器逻辑均未修改。

## 唯一正式生存合成

Wok：`I I / IIS / III`，I=`minecraft:iron_ingot`，S=`minecraft:stick`；7铁锭+1木棍→1 Wok。

Wok Spatula：` I  /  S  /  S `，竖列1铁锭+2木棍→1锅铲。均为Vanilla shaped recipe，无shapeless或第二套替代配方；支持原版正常镜像/横向平移。锅铲仍256耐久、stack1，有效翻炒请求1点原版伤害的代码不变。

Wok/锅铲及干炒牛河、滑蛋虾仁、腐乳炒通菜现有完整Survival链；另外五菜的白醋/蚝油/虾酱仍属未来已规划Grocer来源，本轮未补来源，不是新的Wok Owner TBD。

## 双Loader定向验证

| 项目 | Fabric | NeoForge |
|---|---|---|
| 八菜Nutrition/实际Saturation精确，正常饥饿 | PASS | PASS |
| 复用FD Nourishment的种类、时长，无Comfort或新自定义Effect | PASS | PASS |
| 5道指定Vanilla增益：类型/时长/amplifier0/概率100%；其余3道零增益 | PASS | PASS |
| 既有14道共用路径食品属性/效果保持 | PASS | PASS |
| 两条唯一有序Recipe加载，正确图案各输出1 | PASS | PASS |
| 逐个去掉所需铁/木棍、填入额外物品、相同总数错误图案均拒绝 | PASS | PASS |
| 原版有序镜像匹配、无无序替代 | PASS | PASS |
| 锅铲256耐久/stack1/无Food属性保持 | PASS | PASS |
| 八道Wok Recipe仍加载，原阶段原料及成品1不变 | PASS | PASS |
| 74 Item /57 Recipe | PASS | PASS |
| clean build /common编译 | PASS | PASS |
| 5项第三方坐标SHA锁定、Java21、release无audit/第三方泄漏 | PASS | PASS |
| release实际包含57 Recipe、8 Wok Recipe、2条新有序合成 | PASS | PASS |

Gate113QuickAudit在RecipeManager加载后、世界创建前检查，双端标记`GATE113 QUICK SUCCESS ... worlds=0 ticks=0 items=74 recipes=57`。没有执行Wok状态机全套、跨JVM批次恢复、GUI、旧Gate机器或历史全量套件。Gate11.0/11.1/11.2已通过的状态机及持久化记录继续见对应Validation。

正式4/1/8油量、160/160/300/200时间、翻炒/错误投料/LIFO/拆锅规则、8条加工JSON、BE及存档结构均未在11.3改动。

执行：

```powershell
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate113Quick :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy clean :common:compileJava :fabric:build :neoforge:build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

隔离检查目录为两端`run/gate113-quick`，复用已有接受EULA副本，未创建世界。本地日志：`.tools/gate113-quick.log`、`.tools/gate113-release-build.log`、`.tools/gate113-release-check.log`，不提交运行目录或第三方JAR。

## 计数与正式包

74 Item（68独立+6 BlockItem）、19 Block、7 BE、1 Entity、6 Recipe Type/Serializer、3 Menu、57 Recipe。比11.2仅增加2 Recipe，不增加Item/Effect/依赖。

| 正式包 | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate11.3.jar` | `c6dbeb407695e14fd318b37b81ddab0d175f0671143de3d248d6fc47e71b92f1` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate11.3.jar` | `71fad521ac6bca19a75f5acabee65ba0522ec454f1dbc83551ba806ddd270590` |

## 文件范围

11.3：ModItems的8食品和可选Vanilla效果；`recipe/crafting/wok.json`、`wok_spatula.json`；版本；Gate113QuickAudit与两端audit启动钩子、Gradle audit开关；本记录、权威规格、实施计划、Survival清单、README和冲突/风险记录。

累计11.0–11.2：Wok Block/BE/热源/参数/运行时、RecipeType/Serializer与8条阶段Recipe、相应注册/模型/语言/战利品/采掘tag、Gate110/111/112审计及隔离环境准备脚本、各Gate Validation。共同构成Gate11完整成果。

Git提交以`feat: finalize Wok gameplay, recipes and survival crafting`汇总Gate11.0–11.3。开发分支推送状态及实际commit见最终交付回报；不合并main。
