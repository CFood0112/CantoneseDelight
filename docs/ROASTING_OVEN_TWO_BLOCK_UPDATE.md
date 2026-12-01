# 挂炉两格结构与模型更新记录

日期：2026-11-08（Asia/Hong_Kong）。本次 Owner 明确要求用两格高挂炉覆盖旧 §7.1 的单方块限制，并立即接入放置、碰撞和拆除逻辑。

## 已完成的改动

- 新增同一 Block ID 下的 `half=lower|upper` 状态，仍只消耗一个挂炉物品。放置检查上方可替换、实体碰撞及世界高度上限。
- 两半各占一格碰撞空间；只有下半格有 Block Entity、库存和 ticker。上半格交互定位到下半格，双方朝向、LIT 同步，只有下部火室发出方块光。
- 生存拆除任一半会移除整炉，只掉落一个炉体及一次库存；创造模式不掉炉体，库存仍按容器拆除处理。掉落表另加 `half=lower` 条件。
- 旧单格存档在上方可替换且无实体阻挡时补齐上半格；上方被占用时不覆盖，不推进配方、不消耗燃料。清空后可继续恢复。
- 三通道、七槽、1200 tick 配方、共享燃料、余热和禁自动化保持原规则。
- 模型为 16×32×16。挂钩缩短至约 2.2 单位：左右两只靠炉口，中间一只在内侧且位置更低；各自由横杆悬挂。
- 炉体引用 `minecraft:block/bricks`。Blockbench 预览副本保存于 `models/blockbench/textures/minecraft_bricks.png`；游戏资源不另打包原版砖块 PNG。
- 世界模型按 Y=16 拆成上下两个局部模型，避免上下格重复绘制和跨区块渲染问题。库存物品使用完整模型及缩小的展示变换。
- 新增 `TwoBlockOvenAudit` 和独立运行目录配置，覆盖放置、两侧菜单、阻挡、破坏、旧存档修复、烹饪和磁盘重启；双端专项验证已通过。

## 验证结果（2026-11-08）

**本次挂炉两格更新：PASS。此结论仅覆盖本次增量，不关闭项目整体 RB-02 美术阻塞，也不表示 V1 Release Ready。**

| 检查 | Fabric | NeoForge |
| --- | --- | --- |
| common / loader 编译 | PASS | PASS |
| 实际 BlockItem 四朝向放置、两格占位、碰撞、仅下半 BE | PASS | PASS |
| 空手交互两半均打开同一下半格菜单、菜单有效、pick-block | PASS | PASS |
| 上格固体 / 实体阻挡、世界高度上限，失败不扣物品 | PASS | PASS |
| 三通道 1200 tick、共享燃料、上下 LIT 同步、下半发光 | PASS | PASS |
| 生存 / 创造实际玩家拆任一半，整炉消失且库存仅掉一次 | PASS | PASS |
| 替换上半保留替换方块，旧单格受阻暂停 / 安全补齐 | PASS | PASS |
| 新 JVM 重启保存两半、朝向、七槽、进度、余热，恢复工作 | PASS | PASS |
| 客户端实际烘焙 16 个状态及完整物品，无 missingno | PASS | PASS |
| 各世界模型顶点 Y 在 0–1，完整物品 Y 在 0–2 | PASS | PASS |
| 无审计开关 remapJar，产物不含审计类 / mixin | PASS | PASS |

Blockbench MCP 复查：已打开最新 lit 源模型，61 Cuboid、3 Group、8 Texture，saved=true，validate_project diagnostics=[]。本轮仅两张 viewport 图：3/4 和正面；确认短钩为炉口两只、内侧一只且内钩较低，原版砖块预览正常。未使用 Computer Use。

静态资源核对：两套完整源模型均等于运行时上下半模型的组合；没有 Cube 跨越 Y=16；16 个 blockstate 变体齐全；所有面贴图引用和 UV 有效；世界、物品及源模型的粒子均为 minecraft:block/bricks。两个源模型均为 61 Cuboid，整体 [0,0,0]–[16,32,16]。

历史阻塞已解除：上次自动审批服务用量限制导致未能编译；本次已正常执行。修复了审计夹具的游戏模式 API、延迟检查前提前关服、NeoForge 测试玩家缺少网络 Channel 三项问题。客户端最初缺少官方资源索引，已通过现有系统代理补齐并通过检查。以上均保留失败后修正再执行的事实，不把测试源码当作通过证据。

范围限制：客户端本轮自动验证的是实际资源加载、模型烘焙及几何边界；菜单交互和放置/拆除行为在真实服务端世界使用测试玩家验证。未新增人工游玩或多人网络 GUI 验收，不将其描述为已完成；三通道 GUI 协议未改动。

## 证据

- [Fabric 服务端](audit/two_block_oven/fabric-server.log) / [磁盘重启](audit/two_block_oven/fabric-restart.log) / [客户端资源](audit/two_block_oven/fabric-client.log)
- [NeoForge 服务端](audit/two_block_oven/neoforge-server.log) / [磁盘重启](audit/two_block_oven/neoforge-restart.log) / [客户端资源](audit/two_block_oven/neoforge-client.log)
- [无审计产物检查及 SHA-256](audit/two_block_oven/production_artifacts.json)
- 回归入口：common/src/audit/java/dev/cfood/cantonesedelight/audit/TwoBlockOvenAudit.java、TwoBlockOvenClientAudit.java；仅带 gate1Audit 参数编入。

## 复现命令

```powershell
./tools/gradle21.ps1 --offline -Pgate1Audit -PtwoBlockOvenAudit :common:compileJava :fabric:compileJava :neoforge:compileJava
./tools/gradle21.ps1 --offline -Pgate1Audit -PtwoBlockOvenAudit :fabric:runServer
./tools/gradle21.ps1 --offline -Pgate1Audit -PtwoBlockOvenAudit -PtwoBlockOvenReload :fabric:runServer
./tools/gradle21.ps1 --offline -Pgate1Audit -PtwoBlockOvenAudit :neoforge:runServer
./tools/gradle21.ps1 --offline -Pgate1Audit -PtwoBlockOvenAudit -PtwoBlockOvenReload :neoforge:runServer
./tools/gradle21.ps1 --offline -Pgate1Audit -PtwoBlockOvenClientAudit :fabric:runClient
./tools/gradle21.ps1 --offline -Pgate1Audit -PtwoBlockOvenClientAudit :neoforge:runClient
./tools/gradle21.ps1 --offline :fabric:remapJar :neoforge:remapJar
```

独立测试目录 fabric/run/oven-two-block-audit、neoforge/run/oven-two-block-audit 使用已有审计 EULA，端口 25653/25654。第一次运行需已缓存 Minecraft assets；如缺失，可使用 tools/gradle21.ps1 -UseSystemProxy 去掉 --offline 下载官方资源。正式构建不带任何审计参数。
