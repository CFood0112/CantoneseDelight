# Gate 4 — Salt / Fermentation 验收

2026-10-26；版本 `0.1.0-gate4`；分支 `dev/v1-implementation`。本阶段仅盐生产与两种正式发酵，不进入 Gate 5。

## 主体验收后的腐乳平衡修正

所有者批准将腐乳新 Batch 从 8 改为 **4**，酱油保持 **8**；材料、72000 tick 时长、容器与发酵交互不变。仅修改正式 Recipe 数据，没有修改生产 Java 逻辑。已有封坛批次继续保留封坛时保存的结果快照，不追溯改写存档。

本次只运行两端腐乳定向测试：实际配方加载为 4、封坛锁定 4、NBT 恢复 4、完整 72000 ticker 调用后 Ready 为 4、空手一次取完、重复点击不复制、提前开坛返原料。Fabric / NeoForge 均出现 `GATE4 BEAN CURD FOCUSED AUDIT SUCCESS`，退出码 0。**未重跑 Client、完整 Dedicated Server 验收或 Gate 2/3 全套回归**；下方完整验收矩阵保留主体阶段证据。

```powershell
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate4Audit -PbeanCurdAudit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy clean build
./tools/Verify-ReleaseJars.ps1
```

正式双 Loader 构建与包检查通过；直接读取两个发布 JAR 的 Recipe JSON，均确认腐乳 4、酱油 8。当前正式包哈希已更新至下表。日志：忽略目录 `.tools/bean-curd-balance-audit.log` 与 `.tools/bean-curd-balance-build.log`。

## 实际内容与平衡初值

| 路线 | 输入 | 输出 / 时长 | 容器 |
|---|---|---|---|
| 海洋取水 | 空玻璃瓶，对水源取水 | 1 海水瓶 | 消耗 1 空瓶；不消耗水源 |
| 原版 Furnace | 1 海水瓶 + 普通燃料 | 1 盐 / 200 tick | 完成时掉出 1 空玻璃瓶 |
| FD Cooking Pot | 1 海水瓶 + FD 原生热源 | 2 盐 / 100 tick | FD 原生输入 remainder 掉出 1 空瓶 |
| 发酵坛：酱油 | 1 酱醅 + 1 Water Charge | 8 份 / 120000 有效 tick | 每供 1 空玻璃瓶，只能取 1 瓶酱油 |
| 发酵坛：腐乳 | 1 豆腐 + 1 盐 | 4 份 / 72000 有效 tick | 空手一次取完 4 份，不需瓶/碗/热源 |

有效 tick 按 20 TPS 对应约 5 / 3 个 Minecraft Day，服务器降速或区块暂停会延长现实等待时间。平衡数值写在 Recipe JSON 中，可后续调整。

发酵坛由 7 个 `minecraft:terracotta` 按 U 形合成。新增 `fermentation_crock` Block、BlockItem、BE，`fermenting` Type / Serializer、两条发酵 JSON、制盐两条 JSON 与坛子合成，共 **41 Item（40 独立 + 1 功能 BlockItem）、13 Block、1 BE、18 Recipe**。没有注册 Menu、Fluid、Entity 或其他机器。

## 海水和熔炉技术方案

海水判定使用**实际命中的水源位置**的原版 `minecraft:is_ocean` biome tag，而不是玩家站立位置。复用 `BottleItem` 已完成的水源 raycast、权限、音效与正常装瓶结果逻辑，仅将满足判定的水瓶结果改为海水瓶。`hasChunkAt` 先检查，源水和水 tag 检查均需通过；不新增或修改 Fluid。河流、沼泽、平原内湖水继续装成原版水瓶；搬入海洋 biome 的水可装海水瓶。

熔炉采用 Gate 1 已验证的 **`AbstractFurnaceBlockEntity.serverTick` 前后消费差量窄 Mixin**：

1. 只在普通 Furnace、海水瓶输入、当前匹配 ID 为 `cantonesedelight:smelting/salt` 时记录输入与盐输出数量。
2. 原版执行燃料、满槽、加工进度与消耗逻辑。
3. 返回时确认输入恰好少 1、盐输出恰好多 1，才在熔炉上方同步生成 1 个玻璃瓶 ItemEntity。
4. 没有新增槽位、待返瓶队列、重启补偿或第二套消耗逻辑。临时字段每次 tick 清零，不参与存档，不覆盖其他 Recipe。

盐从原生输出槽被漏斗取走。空瓶以世界掉落物返还，和本项目已验证的 FD 输入容器行为一致；需要收集上方掉落物来自动收瓶。测试使用实际输入/输出 Hopper，统计全部容器库存与世界空瓶，未把返瓶误当作盐输出槽内容。

## 发酵坛使用

1. **Open**：右键逐个加入当前仍有合法配方的材料，错误物品不消耗。Sneak + Empty Hand 撤回最后一个固体材料。
2. 水是独立的 0/1 Charge：普通水药水或水桶可加一份水，并立即返空瓶/空桶。拒绝非水药水、重复水量、腐乳材料组合中的额外水。Open 时可用空玻璃瓶取回已有水量。
3. 材料与水恰好匹配唯一配方时，空手封坛。重复配方拒绝封坛，不替所有者选择玩法。
4. **Sealed**：锁定原料、结果数量和配方时长。拒绝新材料。无需 Heat；只由正常服务器 BE ticker 每次扣 1。
5. 提前空手开坛：返还原始固体原料，进度归零、结果清空，回 Open。水保留，因为加水时容器已返；可用自己的空瓶回收，避免重复生成容器。
6. **Ready**：不腐坏、不继续变化。酱油需逐份供瓶；腐乳每批 4 份，空手一次取完。最后一份取完回 Open。满背包时使用释放的手持槽或正常掉落物，不删除成品。

视觉：开口 / 棕色盖子 / 绿色完成盖子。基础模型、英语/简中/繁中名称与提示均已提供，无复杂渲染器或 GUI。

拆坛规则：Open/Sealed 返固体投入；Ready 腐乳掉出未取的固体成品。水和未装瓶酱油在拆坛时流失，不能凭空生成玻璃容器；应先分装再搬坛。空坛正常掉落按工具/方块 loot 处理。这一边界已同步权威规格 §9.7。

## 计时与持久化

BE 用 NBT 保存投入顺序与 ItemStack 数据组件、Water、Stage、RemainingTicks、锁定成品及剩余数量；计数使用 `int`，没有短整数菜单同步。Recipe 在封坛时快照，后续数据重载不改已锁定批次。没有读取 day time、game time、系统时间来计算进度，也没有生产代码 chunk ticket / force load。

验收分成两种证据：

- 完整 120000 / 72000 次**实际生产 ticker 函数调用**加速验证，包括倒数第 1 tick 未完成、最后 1 tick 完成；不是声称现实等待了数小时。
- Dedicated Server 正常运行的实际 BE ticking、真实区块卸载并等待 40 个服务器 tick、真实磁盘重载和第二个 JVM 的服务器重启。隔离 audit 为掉落统计区及远处夹具短暂添加并撤销测试 ticket；生产模组没有此行为。重复运行前先清除上一轮熔炉并等待 20 个正常 tick 更新天空光照，避免旧实心方块的光照缓存干扰 Vanilla 作物放置。

服务器重启断言在首个正常 tick 前检查：封坛批次精确剩余 **119877 tick**、1 Water、1 原料、8 份锁定结果；Ready 酱油已取 1 后保留 **7 份**；Open 留有未完成豆腐；熔炉半程 `CookTime=100`、2 瓶未消费输入完整恢复。恢复熔炉状态转到已被实体管理器跟踪的测试区，再调用原生熔炉 ticker，确认剩余输入出 2 盐、2 空瓶；避免同步加载远处 chunk 尚未实体可见时漏统计掉落。

时间跳跃验收直接改变 day time / game time，模拟 `/time` 和跳夜的时钟效果；进度不随时钟增加。没有声称执行真实玩家上床操作或离线模拟五天。

## 双端验收项目

| 项目 | Fabric | NeoForge |
|---|---|---|
| Dedicated Server 启动与 Gate 2/3 全套核心回归 | 通过 | 通过 |
| Ocean / deep ocean / frozen ocean 实际取水；river / swamp / plains 保持原版水瓶 | 通过 | 通过 |
| 单瓶 / 双瓶输入、流动水拒绝、未加载位置拒绝 | 通过 | 通过 |
| Furnace 单瓶、16 堆叠、满输出、无燃料、短燃料耗尽、NBT 中途恢复 | 通过 | 通过 |
| 实际 Hopper 输入输出、拆熔炉、普通铁矿熔炼不受影响 | 通过 | 通过 |
| FD 煮锅 3 瓶 → 6 盐 + 3 空瓶、满槽不消耗与释放容量后准确结算 | 通过 | 通过 |
| 合法/错误材料、撤回、封坛、封坛后拒绝投入、早开返原料 | 通过 | 通过 |
| 5 日 / 3 日完整 tick 计时、无需热源、Ready 稳定、分批取出与满背包守恒 | 通过 | 通过 |
| 实际区块卸载暂停与重载恢复、时钟跳跃无追赶 | 通过 | 通过 |
| 第二个服务器 JVM 重启保持 Batch/Water/Remaining/Ready | 通过 | 通过 |
| JSON / 网络 Codec、非水药水拒绝、重复水拒绝、隔离冲突拒绝封坛 | 通过 | 通过 |
| Client 标题画面、41 Item 模型/语言、48 作物状态、6 野生状态、3 发酵坛模型 | 通过，exit 0 | 通过，exit 0 |
| 正式双 JAR、Java 21、无 audit / 第三方类泄漏 | 通过 | 通过 |

无正式 FD Recipe 冲突：保留 Gate 2 三条切板的两端五种刀具预检查；新盐煮锅只匹配本模组海水瓶，新发酵独立类型只有两个正式 recipe。隔离重复 Recipe 测试不进入正式包。

## 可重复验证命令与证据

沿用已接受 EULA 的 disposable Gate 3 普通世界，不在有价值的存档中运行：

```powershell
./tools/Prepare-Gate3AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate4Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate4Audit -Pgate4Reload :fabric:runServer :neoforge:runServer build
```

第一遍需两端 `GATE4 SERVER AUDIT SUCCESS ... realUnload=true`；第二遍需两端 `GATE4 DISK RESTART AUDIT SUCCESS`。夹具使用 `(16,300,16)` 附近、`(80+3*i,300,80)` 及 `(16000,200,16000)`。审计客户端通过现有本地两套运行环境启动；审计 JAR 验完移出 mods。之后不带 audit 参数 `clean build verifyPinnedModArtifacts`，再运行 `tools/Verify-ReleaseJars.ps1`。

原始完整日志与审计 JAR 留在忽略目录 `.tools/gate4-evidence/`，第三方 JAR、运行环境和存档不提交。两套本地环境的 `mods/` 中均已移出本轮注入的审计 JAR。正式构建重新执行 `clean build verifyPinnedModArtifacts` 成功，5 个第三方制品哈希仍一致；`Verify-ReleaseJars.ps1` 两端通过。

| 正式发布包 | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate4.jar` | `543f92887a40140264932e06e136e5cfda40dc7bc8f136f7734ad922403b4d0f` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate4.jar` | `50814990b87fbbff9a16b39a9c255bd7f53503eca7bb4db2d2d13578287bb160` |

依赖版本全部沿用 Gate 1：Java 21、MC 1.21.1、Gradle 9.5.0、Architectury Plugin 3.5.170 / Loom 1.17.493 / API 13.0.11、Fabric Loader 0.20.1 / API 0.116.17+1.21.1、NeoForge 21.1.265、官方 Mojang mappings、FD Fabric 1.21.1-3.3.6+refabricated 与 FD NeoForge 1.3.4。锁定 JAR 哈希仍由原验证任务核对，无新增依赖。

持久化/ticker 抽象参考 [Fabric Block Entity 文档](https://wiki.fabricmc.net/tutorial:blockentity)；具体签名与行为以本地锁定 1.21.1 JAR 的编译/运行证据为准。

## 关闭项目与下一阶段

- NV-04：关闭本阶段正式海水瓶 Furnace 的返瓶生命周期。
- NV-05：关闭本阶段水桶/水瓶/酱油取瓶和 FD 制盐输入 remainder；未来系统容器仍须独立验收。
- NV-12：关闭海洋 biome 取水判定部分；Grocer/POI 等留待后续。
- NV-13：关闭本阶段封坛、早开、逐份取出、水 Charge 与拆坛规则；不替代其他机器交互设计。
- NV-14：关闭本阶段 BE 存档、长计数、区块暂停与服务器重启部分；未来自定义 GUI/网络不自动关闭。

本阶段无需要所有者决定的配方/API 冲突。Batch 数量、时长、制盐效率是可调平衡初值。建议 Gate 5 聚焦 Manual Oil Press、Cooking Oil、Soybean Meal 的双产出与容器/存档验证，不同时引入其他炊具。此为建议，尚未实施；完成本阶段后停止等待批准。

修改分组：共享取水/熔炉窄 Mixin、发酵 Block/BE/Recipe 与注册；五条新 JSON、坛子模型/loot/tag/三语言；隔离 Gate 4 审计及现有回归注册数量适配；Gradle 审计开关和版本；README、权威规格、实施规划、风险/冲突登记和 Survival 清单。本阶段不修改 Loader 版本、FD JAR 或 Gate 3 的正式玩法实现。提交说明：`feat: add salt production and fermentation crock`，仅开发分支，不合并 `main`。
