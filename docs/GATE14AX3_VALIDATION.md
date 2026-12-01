# Gate 14A.X.3 — Capacity / RT-01 / RT-02 / RT-03

2026-10-28，当前工作区。Owner授权实施；不进入Gate14.1。RB-02 Final Art & Visual Assets继续OPEN。

## 实现

- Wok普通材料总上限16，Crock8。在原有状态/类型判定之后、split(1)之前静默拒绝超量；不扣物品、不查Recipe候选。Wok按整份ingredients（两阶段合计）计数，油仍走独立入口；Crock水仍走独立入口。
- load/save未截断列表、未改NBT格式；旧超限全部保留。达到或超过上限不能新增，原规则撤回至低于上限后恢复新增，拆除仍返实际内容。
- Wok drop优先选择已加载、同高度为空、下方稳定承托且非熔岩/fire/cactus/magma的相邻位置；没有安全邻位则明确回退锅位置。不加载区块、不改变数量、结算或余留物逻辑。
- 两Loader均识别第一个同时有直接cod及salmon条目的pool。Fabric取消builtin限定；NeoForge先Optional识别，缺目标记录非致命日志并return。append继续保留原entries及顺序，并检查虾/鲈鱼已存在时不重复追加。完全重写表不强行改写。

## 双端定向验证

所有下列执行均使用 `-Pgate1Audit -Pgate14ax3Audit`，隔离目录 `fabric/run/gate14ax3-audit`、NeoForge对应目录。真实专服加载生产代码；探针调用生产交互/ticker/NBT API；不是两客户端多人网络验证。

| 检查 | Fabric | NeoForge |
|---|---|---|
| Wok第16件接受、第17件不扣；撤回再入 | PASS | PASS |
| Stage1三件+Stage2累计到16后拒绝第17件 | PASS | PASS |
| Crock第8件接受、第9件不扣；满8仍独立加水 | PASS | PASS |
| 旧Wok17/Crock9加载完整，拒绝新增，可撤回；Crock退至7重新加到8 | PASS | PASS |
| 八条正式Wok配方正序/逆序、精确160/160tick、单次产物/容器（含最大9件） | PASS | PASS |
| Crock错组合静默保留、LIFO/水回收，两条正式120000/72000tick、8/4产量 | PASS | PASS |
| 第一邻位下方lava、后续石地：拆除返料/完成输出/余留物选择安全位 | PASS | PASS |
| 满库存时完成真实配方，瓶/碗余留物数量正确；实体推进160tick存活 | PASS | PASS |
| 四周实心无安全位：fallback单件返料，重复release不复制 | PASS | PASS |
| Case A原版fish：启动及reload后追加虾/鲈鱼 | PASS | PASS |
| Case B单stick池无cod/salmon：启动/reload成功、原表保留、无额外虾/鲈鱼 | PASS | PASS |
| Case C前置bone池、后置salmon/cod/stick池：启动/reload成功，原条目顺序保留，后池追加两项 | PASS | PASS |

Case C两端最终pool逐项日志一致：`[bone]`、`[salmon,cod,stick,shrimp,sea_bass]`。Case B最终只有`[stick]`。Case A原版条目保留，追加两项。reload使用真实 `MinecraftServer.reloadResources`。

满背包边界说明：正常空手取菜本身腾出主手槽，单件正式产物可进入该槽，不能把它伪称为必然走fallback。测试实际覆盖满库存完成时余留物落地、拆除输出及共用drop路径；未用伪客户端声称多人网络已通过。ItemEntity存活探针直接推进实体tick，不是长时间自然落物压力测试。

## 回归与发布边界

生产Recipe JSON未改，仍58；注册定义未改（75 Item/20 Block/7 BE/6 Recipe Type等基线不变）。食品注册、营养、时长、Wok两次翻炒及正式Crock配方均未改。没有修改其他机器或人工损坏NBT处理。ARA-01与Multiplayer/stale-menu保留原状态。

审计类与夹具仅在src/audit或隔离run目录；生产构建必须不带gate1Audit，并先clean。本轮没有merge、发布或关闭RB-02。

## 证据

- `.tools/gate14ax3-A.log`、B/C对应日志：每端均有`14AX3 SUCCESS`，含逐项断言及最终pool列表。
- `common/src/audit/java/dev/cfood/cantonesedelight/audit/Gate14AX3Audit.java`：本轮定向探针；复用既有发酵及八道Wok配方测试函数，不启动历史Gate整套。
- `common/src/audit/Invoke-Gate14AX3Fishing.ps1`：B/C隔离数据包fixture与两端执行。
- `.tools/gate14ax3-build.log`、`.tools/gate14ax3-guard.log`：不带audit参数的clean生产构建/依赖hash/release guard结果。

## 结论

容量规则完成；RT-01、RT-02、RT-03修复完成。无新Confirmed Bug或Release Blocker。RB-02仍OPEN，Gate14.1未开始，不宣称V1 Release Ready。

Git diff范围：5个生产Java文件（两BE、共同FishingCandidates、两Loader入口）；审计入口/Gradle仅增加opt-in参数与隔离run路径；新增本轮审计Java/脚本、报告/证据并更新当前规格与Release状态。此前已有未提交Gate14.0/14.0.1、美术盘点及红队审计修改保留，不算作本轮新增功能。

生产验证结果：clean common compile、Fabric/NeoForge build、5项依赖SHA验证全部PASS；release guard两端PASS，Java21且正式JAR无audit/test类或夹具。Fabric SHA256=19946b279b8d8f523a306486cbca01fe5d5d0b5ae4094536498a2b38c4bf9bcf；NeoForge SHA256=46b52dff5a6135dbba91176f25f81ee318ced843ca4762d23275b7f0aeafe8bb。仅保留既有Gradle未来弃用提示。
