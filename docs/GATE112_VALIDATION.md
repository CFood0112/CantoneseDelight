# Gate 11.2 — Wok Recipes & Final Parameters

2026-10-27 · `0.1.0-gate11.2` · `dev/v1-implementation`。

**结论：八道正式Recipe、冻结参数和探索修正完成；Fabric/NeoForge定向验证、正式批次新JVM恢复、clean build及release JAR检查全部通过。停止，不进入下一Gate。**

沿用Gate11.1状态机及v2存档结构，没有第三阶段/QTE/GUI/Menu/HUD/Renderer/查看器集成，也没有修改Clay Pot、Steamer、Roasting Oven。没有新增配方外食材或通用面条。

## 八道正式配方

每项原料各1件，阶段内为完整无序匹配，阶段间严格区分。每锅输出对应成品1个。

| 成品ID / 菜名 | Stage1 | Stage2 |
|---|---|---|
| `beef_chow_fun` 干炒牛河 | 牛肉 | 河粉、葱、豆芽、酱油、盐、糖 |
| `shrimp_scrambled_eggs` 滑蛋虾仁 | 虾仁 | 鸡蛋、葱、盐 |
| `pineapple_sweet_and_sour_pork` 菠萝咕噜肉 | 猪肉、鸡蛋、淀粉 | 菠萝、彩椒、盐、糖、白醋、FD番茄酱 |
| `soy_sauce_shrimp` 豉油皇大虾 | 虾 | 葱、姜、蒜、酱油、糖、蚝油 |
| `soy_sauce_fried_noodles` 豉油皇炒面 | FD raw_pasta、FD onion、豆芽 | 葱、酱油、蚝油 |
| `ginger_scallion_beef` 姜葱炒牛肉 | 牛肉 | 葱、姜、酱油、蚝油、盐 |
| `shrimp_paste_water_spinach` 虾酱炒通菜 | 通菜、蒜 | 虾酱 |
| `fermented_bean_curd_water_spinach` 腐乳炒通菜 | 通菜、蒜 | 腐乳 |

所有成品namespace为`cantonesedelight`。牛肉/猪肉/鸡蛋/糖固定为`minecraft:beef`、`minecraft:porkchop`、`minecraft:egg`、`minecraft:sugar`。FD原料固定为两端锁定JAR真实存在的`farmersdelight:raw_pasta`、`farmersdelight:onion`、`farmersdelight:tomato_sauce`。其余为现有项目食材ID；虾仁是`peeled_shrimp`，河粉是`rice_noodles`。没有新注册第三方兼容标签或通用面条。

新增专用`wok_cooking` RecipeType/Serializer，JSON仅含`stage_one`、`stage_two`、`result`及type。每阶段用原生Ingredient列表做完整无序匹配，不把两个阶段合并匹配。正式参数由既有WokRuntime入口提供，不在八份JSON重复覆盖时长/油量。

“牛肉”第一阶段允许干炒牛河/姜葱炒牛肉两个候选；“通菜+蒜”允许虾酱/腐乳通菜两个候选。第一阶段只检查是否至少有一个有效候选，第二阶段必须唯一完整匹配才锁定Recipe和成品。八道自身无冲突；测试注入重复完整配方时安全拒绝开始Stage2，不扣耐久、不消费原料。

## 正式参数与耐久

| 参数 | 冻结值 |
|---|---:|
| 1瓶cooking_oil | 4 charges |
| 每批成功料理耗油 | 1 charge |
| 最大储油 | 8 charges |
| Stage1有效热源计时 | 160 ticks /8秒 |
| Stage2有效热源计时 | 160 ticks /8秒 |
| DONE安全窗口 | 300 ticks /15秒 |
| OVERCOOKING窗口 | 200 ticks /10秒 |
| 每次有效锅铲翻炒 | 请求1点原版耐久伤害 |

Stage1达到160后停留并无限等第一次有效翻炒。Stage2准备期计时0且不超时。两次有效翻炒各自只生效一次：第一次开放Stage2准备，第二次匹配/锁定Stage2并开始160tick；无第三次要求。早于Stage1计时完成、错误组合、重复点击、空手或其他物品都不会额外推进或扣锅铲耐久。

耐久使用现有原版`hurtAndBreak(1, player, handSlot)`路径，普通未附魔生存锅铲每次精确扣1；保留原版创造/附魔/破损语义，最后1点耐久可完成这次有效动作后正常损坏。没有修改锅铲基础最大耐久或添加新的战斗属性。

合法热源/暂停规则沿用11.1：只有有效热源时累计服务器tick，丢热暂停全部烹饪/过火计时；不改阶段、不重置、不做离线补算。批次开始时冻结正式参数，保留已有存档快照语义。

## 探索投料与撤回

- IDLE和Stage2准备接收任意普通非空ItemStack，包括钻石、泥土、铁剑等，不再查FoodProperties或`cooking_ingredients`。
- 每次加入仍消耗手中1件，并保留组件和实际加入顺序。专用锅铲/油瓶分别走翻炒/加油操作，不作为普通投料。
- 错误/缺失/多余组合保留原料和准备状态，没有错误提示、自动退料或配方候选拒绝行为。
- 错误Stage1不启动、不预扣油。正确Stage1已预留的1charge在错误Stage2期间保持预留，错误Stage2不会再扣油或耐久。
- IDLE潜行空手LIFO取最后一件；Stage2准备同样LIFO，但只能撤回`StageOneIngredientCount`之后尚未锁定的后缀。已处理的Stage1前缀不能取出。
- STAGE_1和正式开始后的STAGE_2都锁定投料/退料。没有新增容量上限。

## 已正式确认的拆锅与容器规则

| 阶段 | 拆锅结算 |
|---|---|
| IDLE | 全部原料原样返还 |
| STAGE_1 | 原料返还，ReservedOil退回 |
| STAGE_2准备 | 两阶段当前原料返还，包括错误普通物品；ReservedOil退回 |
| STAGE_2已启动 | 原料返还，ReservedOil退回；不产半成品 |
| DONE /OVERCOOKING | 只返尚未领取的成品 |
| BURNT | 只返1个burnt_mess |

剩余油量+退回的ReservedOil随唯一掉落Wok保存。重放置仅恢复油，不恢复原料/批次/计时/成品。既有11.1拆锅代码未重写。

进入DONE时按已冻结的原生remainder队列返容器一次，随后清队列；取菜、拆锅、重载不重复返还。八菜按表顺序的实际玻璃瓶数为 **1/0/1/2/2/2/0/0**；菠萝咕噜肉另返FD番茄酱定义的 **1个Bowl**。加油时的空瓶单独立即返还，不计入这些料理原料容器数。

## 双端定向验证

所有测试直接使用正式生产provider、八份正式Recipe JSON和完整160/160/300/200参数，没有安装缩短参数或audit-only假菜谱作为主流程。

| 验证 | Fabric | NeoForge |
|---|---|---|
| 正式4/1/8参数、油瓶消耗/返瓶、满油拒绝整瓶 | 通过 | 通过 |
| Stage1精确159不可翻炒、160可翻炒、长期等待不失败 | 通过 | 通过 |
| Stage2准备不超时，159未完成、160进入DONE | 通过 | 通过 |
| DONE299/300与OVERCOOKING199/200边界 | 通过 | 通过 |
| 每次有效翻炒1耐久，无效/过早/重复0；最后耐久正常损坏 | 通过 | 通过 |
| 任意非食品错误物品可投，错误Stage1不耗油/不吞物 | 通过 | 通过 |
| 错误Stage2不启动、不追加耗油/耐久，可撤回纠正 | 通过 | 通过 |
| 两准备阶段LIFO、组件保留、第二阶段不可越过前缀 | 通过 | 通过 |
| 活动阶段锁定退料；未新增容量限制 | 通过 | 通过 |
| 八道正式菜按正序/逆序各完成一次并领取1份 | 通过 | 通过 |
| 整阶段交换/单个原料错放阶段不匹配 | 通过 | 通过 |
| 64组跨配方阶段组合，仅合法共享第一阶段组合可匹配 | 通过 | 通过 |
| 八道自身唯一结果；额外注入重复配方安全拒绝 | 通过 | 通过 |
| 专用网络Codec往返保留两个阶段和输出 | 通过 | 通过 |
| 每锅共1charge、原生Glass Bottle/Bowl只返一次 | 通过 | 通过 |
| DONE/过火可收成品，BURNT只收黑糊糊；丢热暂停 | 通过 | 通过 |
| 七种拆锅情形含错误Stage2物品、返油/重放置守恒 | 通过 | 通过 |
| 八道正式批次在Stage1/Stage2中途关服、新JVM加载 | 通过 | 通过 |
| 精确80tick、原料顺序、阶段分界、油量/标记/参数快照保留 | 通过 | 通过 |
| 新JVM恢复后继续成菜及只领取/返容器一次 | 通过 | 通过 |
| common编译、两端clean build、五份锁定依赖SHA | 通过 | 通过 |
| release无audit/test/第三方类泄漏、Java21 bytecode65 | 通过 | 通过 |

测试只对Wok，复用了之前的交互夹具辅助函数，没有运行Gate10或更早全套，也没有重跑11.1的短参数合成配方流程。测试中的重复Recipe仅短暂注入RecipeManager并在finally恢复；不写生产资源。区块保持加载仅在审计代码中使用，结束时解除；生产代码无Force Load。未进行真实客户端视觉验收。

本地日志：`.tools/gate112-recipes.log`、`.tools/gate112-reload.log`、`.tools/gate112-release-build.log`、`.tools/gate112-release-check.log`。成功标记：两端`GATE112 RECIPES AND SAVE SUCCESS`与`GATE112 NEW JVM RELOAD SUCCESS`。

```powershell
./tools/Prepare-Gate112AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate112Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate112Audit -Pgate112Reload :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy clean :common:compileJava :fabric:build :neoforge:build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

## 剩余Owner事项与数量

实际检查发现八个成品ID此前仅在Manifest中列名，**并未注册，也没有现有FoodProperties/Buff**。本轮按原ID补齐8个普通Item、三语言和基础模型，不凭空填写营养/饱和/增益。因此八菜可以加工取得，但当前不可食用。已有所有其他菜品FoodProperties/Buff未改。

仍需Owner决定：

1. 八道Wok菜的正式FoodProperties/Buff。
2. Wok及wok_spatula的生存合成；本轮未获配方冻结，未自行新增。

五种Grocer调味料的后续来源仍按既有项目计划处理；其中白醋、蚝油、虾酱影响部分Wok配方的完整Survival链。本轮油量/阶段时间/等待规则/耐久/拆锅已全部冻结，不再列为待决。

当前 **74 Item（68独立+6 BlockItem）、19 Block、7 BE、1 Entity、6 Recipe Type/Serializer、3 Menu、55 Recipe**。新增8成品+1Type/Serializer+8Recipe；没有新增食材、Block、BE或Menu。完整V1 planned manifest保持75 Item。

## 正式包与文件范围

| JAR | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate11.2.jar` | `376ed20c62649f16428b46c604507cdb2750d68bc30f5e8655641eff9a986dba` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate11.2.jar` | `68289328a4d7178c0288d303b798cdf32361010927f5819830053fc7f27a7d53` |

新增WokRecipe.java、8条`recipe/wok_cooking/*.json`、8个Item模型、Gate112Audit.java、Prepare-Gate112AuditServers.ps1及本记录；更新ModRecipes/ModItems、WokRuntime/WokParameters、WokBlockEntity的投料/退料与有效翻炒耐久、三语言、审计分发/Gradle开关/版本及项目文档。

未重构状态机；BatchParameters/ReservedOil/Result/Remainders等存档字段及WokBlock拆除逻辑保持。旧机器生产代码及既有47条Recipe无修改。没有新增依赖或第三方美术，模型使用现有Vanilla开发占位资源。

工作保留于当前开发分支；本轮未要求Commit/Push，因此未提交或推送，也未合并main。Gate11.0/11.1已验收但未提交的工作继续保留。完成后停止，等待下一条指令。
