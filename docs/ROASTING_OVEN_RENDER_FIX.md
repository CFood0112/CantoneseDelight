# 挂炉移动视角表面异常修复

日期：2026-11-09（Asia/Hong_Kong）。Owner反馈炉内工作发光正常，但移动观察时表面异常，要求检查渲染层。

## 原因与修正

挂炉客户端原本使用不透明solid层；未注册到translucent。问题来自上一轮资源同步回归：完整两格源模型61个Cuboid被直接写到roasting_oven及roasting_oven_lit，而上格blockstate仍引用33个Cuboid的roasting_oven_upper。下格错误绘制Y=0–32，上格再绘制Y=16–32，导致上半33个Cuboid重叠，产生深度竞争和跨格渲染边界问题。

tools/Sync-BlockbenchAssets.cjs已增加挂炉专用派生规则：

- 下格28个Cuboid，局部Y=0–16；未点燃和点燃各一份。
- 上格33个Cuboid，坐标及旋转origin减去16，局部Y=0–16；两种点亮状态共用同一上格模型。
- 炉体物品仍用完整61个Cuboid及既有display缩放。
- 严格检查没有Cube跨Y=16、lit/unlit上半几何相同；上下半回移组合与原完整模型逐元素一致，不改UV或PNG。
- 重复执行同步脚本实际变更文件为0，避免未来导入再次覆盖分半模型。

未改生产Java、LIT状态、下半13级发光、炉内点燃纹理、方块状态映射、配方、库存或碰撞。所有源bbmodel/源JSON不变。本次无需改成透明/半透明渲染层。

## 验证边界

静态组合验证：unlit/lit均28+33=61，世界两半全部局部Y=0–16；物品完整几何未变。实际客户端审计已补充挂炉世界顶点Y必须在0–1的断言，并按Loader原生API检查solid层，覆盖16种朝向/上下半/点亮状态。旧的全量资源检查只验证有限顶点和缺图，没有捕获这次越界，现已补上。

Fabric与NeoForge实际客户端均PASS：20方块/94状态/75物品，80513烘焙面；挂炉全部16状态的世界顶点均在所属单格范围，且通过各Loader原生solid层检查。相比错误版本82097面，少了1584面，正好是上半33个Cuboid的198面乘以8个下格朝向/点亮组合。

证据：[Fabric](audit/model_integration/oven-render-fabric.log)、[NeoForge](audit/model_integration/oven-render-neoforge.log)。无审计开关clean build、五项依赖hash与双端release guard均PASS；正式JAR模型/贴图逐项与生产资源SHA相同，结果见[打包验证](audit/model_integration/production_assets.json)。本次不把自动资源烘焙写成已完成玩家移动视角的人工复测；修复后需要退出旧客户端，用根目录一键脚本重新启动以安装新JAR。
