# Gate 11.1 — Wok Core Gameplay Validation

2026-10-27 · `0.1.0-gate11.1` · 当前分支 `dev/v1-implementation`。

**结论：服务器核心机制、Fabric/NeoForge 定向验收、新 JVM 恢复及正式构建均通过。停止在 Gate 11.1。**

本轮沿用Gate11.0的WokBlockEntity结构，接入世界交互、两阶段烹饪、热源暂停、油量、取菜/烧焦和拆锅结算。没有八道正式菜谱、正式菜品产出表或最终平衡值，没有GUI/Menu/数字HUD/Renderer/配方查看器集成。没有修改Clay Pot、Steamer、Roasting Oven，也没有运行这些系统的完整历史回归。

## 1. Owner 已确认的分阶段投料

Owner选择 **B：保留分阶段投料**，替代“烹饪开始后始终禁止投料”的旧表述。

```text
IDLE：加入Stage 1原料，允许潜行空手后进先出退料
→ 第一阶段匹配 + 合法热源 + 足够油量
→ STAGE_1：锁定普通投料/退料，累计有效计时
→ 计时满足后，第一次有效锅铲翻炒
→ STAGE_2准备：开放第二阶段投料，计时停在0
→ 第二阶段完整有效，第二次有效锅铲翻炒
→ STAGE_2烹饪：锁定普通投料，累计有效计时
→ DONE：允许空手取菜，安全窗口只在有效热源下推进
→ OVERCOOKING：仍可取成品，有效热源下继续计时
→ BURNT：只可取1个burnt_mess，不再变化
```

沿用同一个STAGE_2枚举，`StageTwoStirred=false`代表投料准备，true代表正式烹饪。第一次翻炒设置StageOneStirred并开放准备窗口；第二次设置StageTwoStirred、冻结第二阶段原料和产出，开始第二阶段计时。第二次操作本身不会直接完成料理，也不要求第三次有效翻炒。

第一阶段时间满足前不接受有效翻炒；时间满足后停在该阶段等待锅铲，不自动越过。第二阶段准备期没有自行添加超时或翻炒窗口，普通物品/空手均不能替代锅铲。重复锅铲操作不再推进、扣油或结算；一次交互最多处理当前阶段。锅铲不新增耐久消耗。

## 2. 投料、退料和服务器权威

- 仅服务端、主手、非旁观者、当前仍在世界中的BE处理交互；旧BE引用和副手不重复插入。
- 每次成功加入消耗手中1件，原生ItemStack组件及实际顺序保留；没有擅自设置容量上限。
- 使用FoodProperties或既有宽泛`cooking_ingredients`标签分类，加入时不按菜谱候选过滤。无关物品拒绝且不消耗。
- IDLE潜行空手后进先出返还原始ItemStack，不将瓶装原料提前变成空瓶。
- STAGE_1及已启动STAGE_2拒绝普通投料和退料；STAGE_2准备期只开放加入第二阶段材料，已开始的批次仍不可退料。
- `StageOneIngredientCount`在第一阶段开始时冻结，原料列表前缀属于第一阶段，后续部分属于第二阶段；没有把“保存插入顺序”改成“同阶段内必须按固定顺序匹配”。

## 3. 热源与油量

热源为正下方已加载位置的Vanilla campfire标签或FD现有`heat_sources`标签，若方块具有LIT属性则必须点燃。锁定两端FD Stove及原版营火已实际验证。查询先检查区块已加载，生产代码不Force Load。

无热时不推进第一/第二阶段计时、DONE安全窗口或OVERCOOKING计时；当前阶段、有效计时和翻炒标记保持。恢复热源后继续。仅服务器BE ticker累计，不读世界时间/墙钟、不离线补算。

油源仅既有`cantonesedelight:cooking_oil`。配置存在且余量容得下一整瓶时，消耗1瓶、增加整数charge，并立即返1个Glass Bottle；背包放不下则在锅旁掉落。未配置、油满或整瓶会溢出时均拒绝且不耗瓶。加油只在IDLE允许。

有效第一阶段开始时检查油量，并把本批用量从储备转为`ReservedOil`。没有热/油、第一阶段不完整或错误时不预扣。成功完成第二阶段时消耗该预留量；未完成拆锅暂退回预留量。各阶段不会重复扣油。

## 4. 尚未冻结的参数与正式包边界

`WokParameters`集中表达每瓶charge、每批charge、最大储备、两个阶段时长、安全窗口和过火时长。`WokRuntime.configure`是仅服务端线程可安装的Wok专用参数/匹配入口；没有增加通用Cooking Framework。

**正式包没有默认参数，也没有安装正式或占位菜谱提供者。** 因而当前普通正式包可体验投料/退料，但不会接受油瓶或启动完整炒菜。它安全保留油瓶原物，不偷偷采用测试数值。完整状态机是在两端运行时通过audit-only配置实际调用生产代码验证，不代表八道菜已经可玩。

审计专用值（只存在`src/audit`，绝非正式平衡）：每瓶4 charge、每批1、最大8；Stage1/Stage2为4/5 tick；安全/过火为3/2 tick。合成测试样本为阶段1胡萝卜+酱油、阶段2马铃薯+糖，结果2烤马铃薯，仅用于检测结果与瓶子守恒；没有注册Recipe JSON或正式菜品。测试还会改变运行时参数，验证已开始批次使用自己的存档快照。

Gate11.2仍需Owner决定/确认：

1. 每瓶转换量、每批正式耗油量、最大油量；旧规格单份1 charge及4/8建议没有被作为当前正式默认配置开启。
2. 两阶段正式时长、是否存在额外翻炒窗口及其数值；目前第一阶段达到计时条件后等待主动翻炒，第二阶段准备期不超时。
3. DONE安全窗口和OVERCOOKING时长；旧15秒/10秒建议未写成正式默认值。
4. 是否采用本轮最小安全拆锅规则和余油随锅保留方式（见下一节）。
5. 锅铲烹饪耐久规则如要变更需另行冻结；本轮不加消耗。没有决定容量上限。

## 5. 结算、拆锅与容器守恒

| 拆除时状态 | 本轮最小安全行为（中断/余油规则待Owner最终确认） |
|---|---|
| IDLE有原料 | 原料及其组件全部返还 |
| STAGE_1 | 原料原样返还，预留油量退回；进度丢失 |
| STAGE_2准备 | 已加入的两阶段原料原样返还，预留油量退回 |
| STAGE_2已启动 | 两阶段原料原样返还，预留油量退回；不产半成品 |
| DONE | 仅返未领取成品，不再返原料 |
| OVERCOOKING | 仅返未领取成品，不再返原料 |
| BURNT | 仅返1个`burnt_mess`，不返成品或原料 |

每次正常生存拆除仍只掉1个Wok。剩余油量加未完成批次的预留油，以`WokOilCharges` CustomData随这个Wok物品保留；重新放置恢复油量，但不携带原料、旧进度或成品。不会凭空补出整瓶油，也不复制已返的玻璃瓶。爆炸等原版掉落规则不被改写。

第二阶段有效翻炒时冻结成品、Recipe ID和原生stack-aware remainder；进入DONE时消费原料，先清除返还队列和切换状态，再在锅旁生成容器一次。拆锅/重载/重复取菜不会再次返容器。结果领取前先清批次状态，重复交互不能复制。拆除设置一次性释放标记，旧BE不能向新锅写入。

## 6. Gate11.0 架构调整

保留IDLE/STAGE_1/STAGE_2/DONE/OVERCOOKING/BURNT、两个翻炒标记、long计时、OilCharges、有序Ingredients、StageOneIngredientCount和可空Recipe。没有重构基础架构。

为满足真实结算及跨JVM恢复，追加四组必要数据：

- `BatchParameters`：本批时长/资源参数快照，避免运行配置变化改变已开始批次。
- `ReservedOil`：已预留但尚未最终消耗的charge。
- `Result`：第二阶段匹配后冻结的成品ItemStack。
- `Remainders`：冻结的容器返还队列，完成后清空。

`WokDataVersion`升为2；v1原字段兼容读取。旧基础测试数据若没有有效批次快照会保持惰性，不凭空补菜谱或成品，可拆锅返原料。没有新增BlockState阶段副本或客户端结算。反馈通过原版声音和服务端粒子事件实现。

## 7. Fabric / NeoForge 定向验收

| 验证 | Fabric | NeoForge |
|---|---|---|
| IDLE主手耗1、顺序及组件保存；副手/无关物品不误投 | 通过 | 通过 |
| IDLE LIFO完整退料、重复空手不复制、无擅设容量 | 通过 | 通过 |
| 第一阶段及第二阶段启动后锁定，第二阶段准备可加料 | 通过 | 通过 |
| 未配置/无油/无热不启动；满油不耗瓶 | 通过 | 通过 |
| 正式食用油来源、空瓶返还及满背包掉落 | 通过 | 通过 |
| 熄灭/移除热源暂停，FD Stove有效，恢复继续 | 通过 | 通过 |
| `/time`跳变不推进，无热时各阶段快照不变 | 通过 | 通过 |
| 空手/普通物品/过早锅铲不能完成Stage1 | 通过 | 通过 |
| 第一次有效翻炒只开放准备，Stage1不重复推进 | 通过 | 通过 |
| Stage2原料完整才接受第二次翻炒，随后锁定 | 通过 | 通过 |
| 一次操作不跨两阶段，重复点击无额外进度/耗油/耐久 | 通过 | 通过 |
| 第二阶段时间+翻炒均满足才DONE | 通过 | 通过 |
| DONE安全期及OVERCOOKING按有效热源计时、BURNT稳定 | 通过 | 通过 |
| DONE/OVERCOOKING可取成品，BURNT只取一次黑糊糊 | 通过 | 通过 |
| 7种拆除情形守恒、容器不重放、余油随锅恢复 | 通过 | 通过 |
| 当前参数变化不修改已开始批次的阶段时长 | 通过 | 通过 |
| 关服后新JVM恢复IDLE、Stage1、Stage2准备/烹饪、DONE、OVERCOOKING、BURNT | 通过 | 通过 |
| 重载后原料顺序/组件、分界、油量、两标记和精确计时保留 | 通过 | 通过 |
| 重载后继续加工/取菜仅结算一次、返瓶不重复 | 通过 | 通过 |
| common编译、两端clean build、锁定依赖和正式JAR检查 | 通过 | 通过 |

中途状态由真实生产交互及ticker建立。长等待用短audit参数，服务器正常关服保存后通过新进程重开专用世界；重载检查不是仅NBT round-trip。测试区块只由审计代码临时保持加载，生产代码不Force Load。未执行Gate10及更早的完整套件，也未执行真实客户端视觉验收。

最初测试夹具在切换空手时覆盖了玩家刚收到的物品，已修正为选取真实空手槽；启动瞬间查询掉落实体曾早于测试区块进入可追踪状态，改为等待测试区块就绪后验证。修正后完整双端核心和新JVM检查通过，没有因此修改已有系统。

证据（本地忽略目录）：`.tools/gate111-core.log`、`.tools/gate111-reload.log`、`.tools/gate111-release-build.log`、`.tools/gate111-release-check.log`。成功标记为两端`GATE111 CORE AND SAVE SUCCESS`及`GATE111 NEW JVM RELOAD SUCCESS`。

复现：

```powershell
./tools/Prepare-Gate111AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate111Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate111Audit -Pgate111Reload :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy clean :common:compileJava :fabric:build :neoforge:build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

## 8. 正式包与文件

| 正式JAR | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate11.1.jar` | `5247b6b437dd9024759410f0386d83a9cbb4abaece900b7dab24723ce5ca0255` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate11.1.jar` | `523c0e8593fc37deed40fc8e76cb653db01045cda88235678c6fabca9c171c09` |

无audit/test类或测试入口、第三方类/JAR泄漏；Java21 bytecode65。无新增依赖，五份锁定第三方制品SHA不变。当前仍66 Item/19 Block/7 BE/1 Entity/5 Recipe Type及Serializer/3 Menu/47 Recipe。

Gate11.1新增：

- `common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokHeat.java`
- `common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokParameters.java`
- `common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokRuntime.java`
- `common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate111Audit.java`
- `tools/Prepare-Gate111AuditServers.ps1`
- 本文。

修改：WokBlock/WokBlockEntity、审计分发Gate1Audit、Gradle审计开关及版本、权威规格、实施状态、Survival、风险/冲突、README。既有机器生产代码、既有47条Recipe、锅铲和黑糊糊的食用/工具属性无修改。Gate11.0已验收但未提交的文件继续保留在当前工作区，没有被重置。

本轮未要求Commit/Push，修改保留在当前开发分支工作区，未合并main。停止等待Gate11.2批准及Owner参数/拆锅规则决定。
