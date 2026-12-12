# V1 最终代码与资源回归审计

2026-12-13 · Minecraft 1.21.1 · `test_github_connection` · `ab23fdf1b04a5c9c843008233889dacb750bc30b`

## 结论

- 负责人已通过美术验收，按当前 D 版炒锅、开合盖砂煲、单格 1–3 层蒸笼定稿。此前图标、职业贴图和音效按交接记录关闭。此结论更新 `audit/CODE_FREEZE_AUDIT.md:7` 的进度，不重复列旧占位项。
- 本次未确认 P0 或 P1。**暂缓正式发布**。默认严格校验仍阻断双端构建。诊断包可继续测试；Gate14.1 双人实机验收仍独立保留。美术确认不代替联网验收。
- 现有两份测试包与从远端同一提交导出的诊断包 SHA-256 逐端相同。当前代码、资源、脚本及配置在审计中未修改，也未合并主分支。仅生成本报告。
- 证据范围为静态审查、服务端探针、归档和本机缓存实测。未进行真实双客户端、光影、帧率、带外部管道整合包或恶意数据包测试。下表“静态”均为代码推导和复核步骤，不表示已在客户端复现。

## 发现与修复顺序

路径按仓库根解析。下文 J/ 指 `common/src/main/java/dev/cfood/cantonesedelight/`，R/ 指 `common/src/main/resources/`，T/ 指 `common/src/audit/java/dev/cfood/cantonesedelight/audit/`。L/ 指 `D:/cd-verify/final-ab23fdf/retry/`。日志是本机证据。

### P2（5 项）

1. **CD-P2-01 · 双端 · 严格构建阻断，实测。** `gradle/verification-metadata.xml:4,681,853,1078,1445,1453,1461`、`fabric/build.gradle:11`、`D:/cd-verify/final-ab23fdf/strict.log:10–11`。单人或独立服制包时，默认严格策略在 common 的 mappings 配置停止，后续模块尚未进入发布任务。诊断构建的完整失败集合与旧报告不同，见下节。批次 4 应按来源验证上游文件及生成流程，禁止直接把失败清单全部加入信任。
2. **CD-P2-02 · 双端 · 构建弃用，实测。** `build.gradle:182`、`L/build.log:234,260`。执行 processResources 时访问 Task.project，Gradle 提示 10 将失败。配置阶段捕获版本并声明任务输入，执行期只用该值，再以全警告模式复核。
3. **FR-P2-03 · 双端客户端 · 翻炒收尾跳角，静态。** `J/client/WokRenderer.java:15,45–46,62–73,81`、`J/block/entity/WokBlockEntity.java:286–289`。单人或联机用非对称食材翻一次，观察末段慢放。第 0 个食材在 9.8 tick 起固定增加 90°，到 12 tick 离开 tossing 分支，又立刻回到基础 yaw。建议从上一次落点插值到本次目标角，保证动画末帧与静态角相同，覆盖连续翻炒。
4. **FR-P2-04 · 双端服务端 · 感谢消息去重的容量边界，静态及本机字节码。** `J/world/CookeryCompletion.java:22–34`、`T/CompletionAudit.java:43–68`。独立服普通两名模拟玩家的重授已通过。特殊情况为玩家已有 1024 个实体标签，最后一项完成时 addTag 返回 false，仍会广播；撤回再获可重复发送。已用 javap 核对 1.21.1 映射 JAR 中 Entity.addTag 的 1024 上限。建议改用按玩家持久化的完成标志或加写入失败回退，保留正常玩家首次广播。
5. **FR-P2-05 · Common · 砂煲异常正份数仍可能多发，静态。** `J/block/entity/ClayPotBlockEntity.java:46–59,117,130–135,141–158`、`R/data/cantonesedelight/recipe/clay_pot_cooking/cantonese_sausage_claypot_rice.json:22,26`。旧档测试副本中，若 READY 空输入、成品有效但剩余份数字段损坏且超过该配方总数，读取只钳至 0–64，validReady 只要求正数；单份饭也可能按多份取出或拆机掉落。没有发现普通玩家可直接写入该值或无限领取的路径，原先非正份数 P0 保持关闭。建议新批次保存可信总份数上限，兼容已有快照时只在可核实的配方身份和成品下收敛，冲突时保留实物并诊断。补 1 份饭、已取部分的 3 份粥、重载和拆机回归。

### P3（5 项）

1. **FR-P3-01 · 双端 · 成就文案和取物条件。** `R/data/cantonesedelight/advancement/wok_hei.json:20–28`、`R/data/cantonesedelight/advancement/cookbook_in_hand.json:20–25`、`R/assets/cantonesedelight/lang/zh_cn.json:8,26`、`R/assets/cantonesedelight/lang/zh_hk.json:8,26`。多人直接获赠炒菜或书也满足背包触发，描述却写亲手炒、向杂货商购买。建议先把描述改成取得，若要求本人动作则改服务端判定。另按 `J/block/entity/WokBlockEntity.java:83–85,204–215`，“自学成才”检查的是取菜者当时是否带书，没有记录烹饪全程。
2. **FR-P3-02 · 双端客户端 · 渲染热路径，静态。** `J/client/WokRenderer.java:25–40`、`J/block/entity/WokBlockEntity.java:60–63`、`J/client/RoastingOvenRenderer.java:29–40,52–65`。单人密集摆放并朝向或背对厨具对比。炒锅逐帧复制原料列表和栈，空炉也取光照并建立变换，挂炉声明离屏渲染。建议先判空；按同步或事件刷新只读渲染快照，保留挂炉上半格可见性后再缩小渲染范围。未实测卡顿，不升 P1。
3. **FR-P3-03 · 双端资源 · 仅生成脚本消费的空蒸层。** `tools/Sync-ModelInteractions.cjs:50,90`、`tools/Verify-ModelInteractions.cjs:25,33`、`R/assets/cantonesedelight/blockstates/steamer.json:3–11`、`J/block/SteamerBlock.java:32–35`。发布包里仍有 models/block/steamer_open.json。正常放置只引用三个带盖模型，碰撞读生成后的 Java 常量。可移到 tools/inputs 并同步生成、校验脚本，保留创作源。榨油器两个活动部件有 BER 消费，不删。
4. **FR-P3-04 · Fabric · 鹅的启动日志。** `J/registry/ModEntities.java:13`、`L/gate140Audit.log:249`。独立服启动报 No data fixer registered for cantonesedelight:goose，五次新世界探针各出现一次，实体行为探针通过。建议核实平台注册和映射接口，若无需迁移则记录兼容说明，勿全局屏蔽错误。
5. **CD-P3-05 · 构建工具 · 重映射告警。** `L/build.log:92,97`、`fabric/build.gradle:11–12`。双端诊断构建时出现 Fabric 两个 tag API 的 package-info 重复输入及 selector 未完全限定。最终两包未发现重复 ZIP 条目。此次日志不足以确认 selector 所属的具体模组；批次 4 以拆分依赖重映射定位后再处理，不凭此改自有 Mixin。

## 构建、依赖与产物

Java 21。将提交用 git archive 展开到 `D:/cd-verify/final-ab23fdf/project`，使用已有缓存 `D:/cd-batch2-freeze-20261203/gradle-home`。项目目录全新，依赖缓存非冷启动。未操作玩家世界。

1. `node tools/Verify-ModelInteractions.cjs` 通过。16 种朝向与手柄组合、六个厨具模型的边界、16×16 贴图、重叠与 UV 校验，5 个砂煲变体、蒸笼三档仅一盖、榨油器 8 项及作物断言通过。
2. `.\gradlew.bat clean :fabric:build :neoforge:build --offline --console=plain` 严格失败。随后离线宽松构建及首轮探针在 Loom 重建缓存时无法取得 mappings，未计为通过。
3. 恢复配置的仓库访问，执行 `.\gradlew.bat clean :fabric:build :neoforge:build --dependency-verification lenient --stacktrace --console=plain --warning-mode all`，用时 1m13s，见 `L/build.log:533`。未开启 gate1Audit。下列 SHA-256 也与已安装测试包逐一相符。
4. 对新包分别执行 tools/ 下的 Verify-ReleaseJars.ps1、Verify-ImportedModelJars.ps1、Verify-SoundJars.ps1，全部通过。导入模型脚本每端核对 86 个方块模型和 69 张纹理，声音脚本每端 28 文件。记录见 L/Verify-*.log。

|0.1.0-gate13.1 生产任务输出|字节|SHA-256|
|---|---:|---|
|cantonesedelight-fabric-0.1.0-gate13.1.jar|1113184|`cfd7fba89d0e0cd0e6b672c09c01280a2a7e42f816880d2a3208cb94acc69fae`|
|cantonesedelight-neoforge-0.1.0-gate13.1.jar|1127240|`6b4287ee85807bb069409ca6fefc36c20fe008151a952a3af9e39ce702238269`|

### 严格校验差异

`L/build.log:11–12,26,38–40` 及 `D:/cd-verify/final-ab23fdf/project/build/reports/dependency-verification/at-1797111156523/dependency-verification-report.html:37,56,63,82,101,120`。按坐标和文件名去重，诊断阶段合计 53 项。

- 缺 2 个校验值，均为 net.fabricmc:intermediary:1.21.1 的 v2.jar 和 POM。
- 51 个 SHA-256 不符，包括 47 个 Fabric API 子模块、mappings-layered+hash.40545.jar、minecraft-merged-e7795f1124、minecraft-merged-5c87a6c9d7 和 NeoForge 21.1.265 合并件。例，layered 映射预期 `fe2c50972904dc5a69099ab0c6cb059e2d77399039486dea4febe9f7f1d61210`，实得 `b46fdeff377a0e7a4250419347d0d85dff16bd46104bbd25f2c07f5d0dff4a2a`。
- 在 C、D 盘 Gradle 缓存和项目 .gradle/loom-cache 按完整预期及实际散列配对，用 Python zipfile 比较每对非目录条目名和解压字节，51 对均无内容差异。47 个子模块中 46 个预期散列还与 Fabric API 0.116.17+1.21.1 主包内嵌件相同，gametest 核对的是 C、D 两份本机文件。此结果不能证明供应来源。先独立校验 Maven 上游，再复核本地生成过程与可重复性，最后最小化更新元数据并用空缓存跑默认严格构建。
- `L/build.log:92,97` 涉及 fabric-convention-tags-v2 与 fabric-tag-api-v1，以及 `{1}(Ljava/lang/String;)V is not fully qualified.`，计入 CD-P3-05。

## 资源和代码交叉检查

- Fabric 有 fabric.mod.json，NeoForge 有 META-INF/neoforge.mods.toml。两包均有 cantonesedelight.mixins.json，未见独立 refmap、AT 或 AW 文件。无重复 ZIP 条目，各 308 个 JSON 无语法错误或重复键。assets/data 共有的 470 个文件字节一致，NeoForge 额外的 `neoforge/src/main/resources/data/neoforge/data_maps/item/compostables.json:3`与 Fabric `J/CantoneseDelight.java:26`豆粕概率均为 0.65。
- 每端 20 份方块状态、161 个模型（86 方块、75 物品）、140 张 PNG（137 张模型采样及 3 张鹅和职业皮肤）、12 个声音事件、23 个 OGG。文件头及本命名空间内方块模型路径、父模型、面与粒子变量、贴图、声音和字幕引用检查未发现断链。不能替代客户端烘焙。榨油器活动件引用见 `J/client/ManualOilPressRenderer.java:14–15`。
- 58 份配方、21 张战利品表、12 项进度、29 条食谱书内容。归一化 _portion 后 22 道菜与 god_of_cookery 的 22 个食用条件吻合。en_us、zh_cn、zh_hk 各 238 键，键集一致，无空值或格式占位符冲突。
- Common 主源码非客户端路径未见直接导入 net.minecraft.client。Fabric 的 fabric.mod.json:9 分入口，NeoForge 客户端订阅类受 Dist.CLIENT 限制。复核 `J/item/CantoneseCookbookItem.java:11–18`、炒锅与挂炉渲染矩阵配对，未发现新增自定义 C2S 或长期持有玩家、世界的新增缓存。

## 独立服回归

`.\gradlew.bat :fabric:runServer :neoforge:runServer -Pgate1Audit -P<模式> --no-parallel --dependency-verification lenient --offline --console=plain`。重启行保留基础模式并追加 Reload 参数。下表为 L/ 下日志成功行号，7 轮共 14 次独立服启动通过。

|日志（.log）|Fabric|NeoForge|覆盖|
|---|---:|---:|---|
|gate140Audit|1135|2140|注册、食谱书、进度、感谢广播，含 Gate131（1134/2139）|
|soundParticleAudit|488|845|8 配方，翻炒、保温、待加料、成品持续声音、取走停止、热源暂停、烟雾|
|gate112Audit|690|1248|炒锅流程|
|gate112Reload|481|833|gate112Audit + gate112Reload，新 JVM 读盘|
|twoBlockOvenAudit|441|743|两格挂炉|
|twoBlockOvenReload|284|439|twoBlockOvenAudit + twoBlockOvenReload，新 JVM 读盘|
|gate7Audit|459|786|鹅行为、繁殖、掉落、自然生成与寻路|

`L/gate140Audit.log:289–310,1297–1315` 两个模拟玩家分别以 self_taught_chef 和 god_of_cookery 收尾，未提前广播，正常撤回重授未重复。另见 `L/gate140Audit.log:256,1261` 两端均报 No key layers in MapLike[{}]。测试服 `D:/cd-verify/final-ab23fdf/project/fabric/run/gate140-audit/server.properties:22,29` 为 flat 且 generator-settings={}。建议另用完整超平坦参数对照，现有证据不足以归因蒸笼，作为环境观察不计代码缺陷。

另复核相同测试包对应的前轮记录，本轮未重跑以下四项。根目录 `D:/cd-verify/kitchen-voxel-20261213/`，outlineAudit.log:380,629、modelBehaviorAudit.log:598,1067、gate9Audit.log:605,1078、gate10Audit.log:457,782 均有双端成功标记。

## 发布前顺序

1. 优先处理砂煲异常份数、翻炒落点和感谢广播持久化边界，复跑对应探针。确认成就描述与实际玩法一致，按风险安排 P3。
2. 批次 4 处理构建弃用、依赖来源与严格校验。干净缓存重建、复跑三组发布脚本并记录最终散列。
3. Gate14.1 用最终包分别连两端独立服。双人同时操作各厨具和交易、开菜单拆机、蒸笼分水重载与整组掉落、挂炉和高作物上下格破坏、榨油器管道与动画、杂货商感染治愈、三语食谱与全成就广播，核实听感及客户端渲染。沿用方案 A，不恢复旧塔迁移。

