# Gate 6 — Cantonese Sausage Drying

2026-10-26；`0.1.0-gate6`；`dev/v1-implementation`。本阶段只增加广式腊肠自然风干，不进入后续 Gate。

## 玩家实际操作

手持 `raw_cantonese_sausage` 对能支撑悬挂中心的方块底面使用，挂上一个单位并消耗一个原料。不限木材，石头、铁块等合理支撑同样有效。顶面、侧面、占用、无有效上方支撑或目标已有水（源水/流水）的放置不成功、不扣原料、不替换水。已有腊肠胚沿用原 ID、物品模型与名称，使用原版 `ItemNameBlockItem` 放置流程；`hanging_cantonese_sausage` 仅存在于 Block 和 BE 注册表，没有同名 Item 注册项或独立可获得 BlockItem。

成熟后右键或 Survival 破坏，移除悬挂单位并掉落 **1 个 `cantonese_sausage`**，不返腊肠胚。未成熟 Survival 拆除，返 **1 个 `raw_cantonese_sausage`**，丢失全部进度。重新放置从 0 开始；掉落物没有 BlockEntityData。上方支撑被移除时按同一成熟规则掉落。满背包不会吞成品，掉落物留在世界中；重复旧位置交互不会再给物品。成熟后可一直悬挂，无腐坏、失败品或继续变化。创造模式选取方块也按成熟状态给原料或成品。

## 初始数值与视觉

| 有效服务器 tick | AGE | 基础开发外观 |
|---|---:|---|
| 0–15999 | 0 | 新鲜，粉色陶瓦材质 |
| 16000–31999 | 1 | 开始风干，红色陶瓦 |
| 32000–47999 | 2 | 明显风干，红色羊毛纹理 |
| 48000 | 3 | 成熟，深棕陶瓦 |

1 原料 → 1 成品，**48000 有效 tick = 2 Minecraft Days**，持续有效且 20 TPS 时约现实 40 分钟。四套原生方块模型复用 Vanilla 材质，不引入最终美术、BER、动画库、GUI、专用晾晒架、Recipe Type 或其他肉类。

## 有效条件与保存方案

- 只在正常服务器 BlockEntity ticker 中加 1。读取世界级 `isRaining / isThundering` 标志；任一为真立即暂停。屋顶、室内、看不看天空、biome 是否会下雨均不绕过全局规则；天气恢复后继续。
- 原位水浸使用标准 Waterlogged。禁止直接放进已有水；已经挂好的腊肠可之后被水浸没，用原版水桶灌入/抽出水会暂停/继续；没有冲掉原料、腐坏、重置或自定义 Fluid。
- 四档 AGE 不能保存阶段内 tick。实施前已说明替代方案：48001 种进度 BlockState 状态过多；scheduled delay 不能证明期间天气有效；区块级关联存储更复杂。因此按所有者允许的必要最小方案增加 **1 个技术 BE**，只保存 NBT int `DryingTicks`，范围 0–48000，无库存、Menu、独立计时框架或短整数进度同步。AGE 本身通过原生方块更新同步模型。
- Chunk 不再正常 ticking 就不推进；卸载、磁盘重载、停服/新 JVM 重启均保留实际整数进度。没有读取世界/日/墙钟时间差，没有离线补算或生产代码 chunk ticket。睡觉或 `/time` 只跳过日时，不增加有效 tick。
- 与旧规格的差异已同步：§4.12 单列技术 BE，§11 的含糊“空气暴露”不再增加室内或邻接空气限制。其余系统仍未实现。

## 针对性验证与证据

本次只运行 Gate 6 专项两端 Dedicated Server、重启和实际网络客户端测试。相关公共注册检查确认仍有 **42 Item IDs / 15 Blocks / 3 BE / 2 Recipe Types & Serializers / 1 Menu / 22 Recipes**；油机和发酵坛的 BE 仍可正常创建。没有重新执行 Gate 2–5 全套。

| 项目 | Fabric | NeoForge |
|---|---|---|
| 原料实际放置、准确扣 1、无独立 Hanging Item、失败不扣料 | 通过 | 通过 |
| 15999/16000、31999/32000、47999/48000 阶段边界 | 通过 | 通过 |
| 雨、独立雷暴标志、屋顶和封闭室内暂停/晴天恢复 | 通过 | 通过 |
| 拒绝已有水的位置；已有腊肠水浸暂停、抽水恢复不清进度 | 通过（收尾定向） | 通过（收尾定向） |
| 未熟拆原料、重挂归零；成熟只掉成品；支撑移除安全掉落 | 通过 | 通过 |
| 满背包成品世界掉落、重复旧交互不复制、成熟不变 | 通过 | 通过 |
| 整数 40001 的 NBT 往返、阶段内剩余时间正确 | 通过 | 通过 |
| 实际远处 chunk 卸载、40 server tick 无变化、磁盘重载继续 | 通过 | 通过 |
| 跳过 100 个世界日无离线补算，重载仅真实 tick 推进 | 通过 | 通过 |
| 新 JVM 启动前精确恢复 40001/AGE2、17007/AGE1 水浸、48000/AGE3 | 通过 | 通过 |
| 重启后 7998 tick 不成熟，第 7999 tick 才完成 | 通过 | 通过 |
| 真实客户端进入世界、8 个模型/4 种材质、实际联网放置与成熟收取 | 通过，exit 0 | 通过，exit 0 |
| 创造模式按 AGE 选取原料/成品，原 Item 名称与模型保留 | 通过 | 通过 |
| 正式 build、5 个锁定依赖校验、Java 21、无 audit/第三方类泄漏 | 通过 | 通过 |

48000 tick 边界通过调用正式 BE 的同一 tick 方法加速检验；不是声称真实等待 40 分钟。另有正常服务器 ticker 的真实推进、卸载和重载检查。睡觉检查采用相同的“日时跳到次日”效果，未模拟玩家实际躺床动作。

首轮服务器日志 `.tools/gate6-server-console.log` 包含两端 `GATE6 SERVER AUDIT SUCCESS`；新 JVM 日志 `.tools/gate6-reload-console.log` 包含两端 `GATE6 DISK RESTART SUCCESS`，Gradle exit 0。测试 world 为独立 `run/gate6-audit/gate6-acceptance`，种子 8675309，仅本机端口 Fabric 25587 / NeoForge 25588，复用之前已接受的测试 EULA。审计夹具临时 chunk tickets 在退出前撤销，未进入正式源集。

实际客户端使用 `.tools/gate6-client-fabric/` 与 `.tools/gate6-client-neoforge/` 隔离副本、已有 Loader/API/FD 和共享游戏资源，不下载新环境、不读取账号凭据或改手动测试存档。夹具展示四个 AGE（含水浸共 8 模型），客户端走正常放置和方块收取包；服务端仅在隔离测试中把刚放置的 0 进度夹具设为 47999，下一有效 tick 正常成熟。拾取阶段按原版随机掉落位置把测试玩家定位到横梁旁，再由原生碰撞拾取，不向背包直接写成品。

初期测试夹具问题已修正：光照线程延迟不再影响实体屋顶断言；截图等待实际进入世界；拾取定位避免横梁碰撞和原版掉落随机位移。生产风干代码无需为此增加特殊行为。

最终两端客户端和专服分别记录 `GATE6 CLIENT NETWORK SUCCESS ... bakedVariants=8 stageTextures=4 rawRemaining=1 cooked=1`、`GATE6 NETWORK CLIENT SERVER SUCCESS` 与 exit 0。最终日志为 `.tools/gate6-verified-{fabric,neoforge}-{client,server}.log`；four-stages / mature 截图已目视检查并归档到 `.tools/gate6-evidence/`，同目录保存测试包与原始日志。测试包已经移出隔离客户端 mods；用户原运行目录中未注入 Gate 6 audit 包。

正式 `clean build verifyPinnedModArtifacts` 与 `tools/Verify-ReleaseJars.ps1` 通过；手动入口两端 `-CheckOnly` 通过，选取当前 Gate 6 正式包。依赖版本沿用 Gate 1，没有新增依赖或第三方 JAR 入库。

| 正式包 | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate6.jar`（含放置收尾） | `1415ee2b22b221a49349eeb84d7a9ef7a182c9d3e1e1c30b624cd8bb7195c90e` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate6.jar`（含放置收尾） | `1fe6a7e729312c95a77536c6030ee40259a7df69d8d8cf2639925edcb84137c0` |

## 重复运行

Gate 6 收尾（Gate 7 前）仅运行 `-Pgate1Audit -Pgate6Audit -Pgate6PlacementAudit :fabric:runServer :neoforge:runServer`：两端均记录 `GATE6 PLACEMENT FINISH SUCCESS`，见 `.tools/gate6-placement-finish.log`。源水/流水原状保留且不扣原料；石头/铁块/木板底面均可挂；123 tick 后灌水等待 100 tick 仍为 123，抽水再 7 tick 为 130。未重跑 Gate 2–6 全量回归。以下完整套件保留为此前主体验收的复现入口。

```powershell
./tools/Prepare-Gate6AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate6Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate6Audit -Pgate6Reload :fabric:runServer :neoforge:runServer build
# 实际客户端专项测试：先启动某一 Loader 的专服，在另一终端连接。
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate6Audit -Pgate6ClientServer :fabric:runServer
./tools/Start-LocalClient.ps1 -Environment '.tools/gate6-client-fabric' -ModJar 'fabric/build/libs/cantonesedelight-fabric-0.1.0-gate6.jar' -Gate6Audit -AuditServerPort 25587
# NeoForge 对应 :neoforge:runServer、.tools/gate6-client-neoforge、25588。
```

客户端目录需先具备原来的版本 JSON/JAR、依赖 mods 与 options；不要把含 audit 的包用于手动游戏。注入的测试包应移出 mods，再运行正式 `clean build verifyPinnedModArtifacts` 和 `tools/Verify-ReleaseJars.ps1`。手动入口 `tools/Start-ManualClient.ps1` 已改为读取 `mod_version`，自动选正式 Gate 6 包，不再固定 Gate 5 文件名。

## 修改范围与后续

新增专用 Block、单字段 BE、四档模型/BlockState/loot；原料 Item 改为原 ID 的 ItemNameBlockItem；新增 Block/BE 注册和方块名称翻译，没有增加 Item ID、Recipe、菜单或第三方依赖。新增本阶段隔离审计/准备入口，旧 Gate 5 注册数量断言同步以保持以后可用；规格、冲突、风险、实施计划、Survival 清单、README 与版本记录同步。

没有需要所有者决定的新 Gameplay 冲突。后续 Gate 待批准；本阶段不实现其他炊具、鹅、商人、食谱书或其他肉类风干，不合并 main。
