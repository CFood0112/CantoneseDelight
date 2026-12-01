# 正式模型与贴图归位

日期：2026-11-09（Asia/Hong_Kong）。Owner先通过六种作物生长验收，随后要求优先将所有已制作的正式模型和贴图通过控制台或直接放入生产资源目录。本轮采用直接文件导入，不使用GUI自动点击。

## 范围

- 71份模型：48生长阶段、6野生版、4档腊肠、砂煲开合2、发酵坛3、榨油器3、挂炉2、炒锅1、蒸笼1、货架1。
- 72张上述模型实际引用的自制PNG，全部从models/blockbench/textures复制或核对现有副本，字节不变。原版砖块等仍引用minecraft命名空间，不重打包原版图片。
- bbmodel和源JSON保留在models/blockbench；评审场景、标签贴图和未引用的旧纹理不打包进生产assets。
- 模型目标：common/src/main/resources/assets/cantonesedelight/models/block。
- 纹理目标：common/src/main/resources/assets/cantonesedelight/textures/block。
- 保留/补充minecraft:block/block父模型和已有生产display变换，以维持物品展示；将无命名空间的贴图路径规范化为cantonesedelight:block/...。普通模型elements、faces、UV和实际材质指派均保持源导出值；两格挂炉由完整源模型生成上下半，组合后与源几何/UV完全一致。
- 保留现有blockstates、挂炉上下半模型、蒸笼无盖模型及item parent引用。不修改注册、配方、掉落或玩法。

脚本tools/Sync-BlockbenchAssets.cjs在写入前全量检查PNG签名/CRC、面纹理绑定、Java旋转与坐标，并核对生产文件哈希。128个文件发生实际变更；替换前文件备份在.tools/asset-import下。可核对每文件before/after SHA、全部源模型elements哈希与备份位置：

- [导入清单](audit/model_integration/asset_import.json)

控制台Model Submission本来支持同类资源导入，但本轮没有修改local/item-icon-console/state.json，也没有代Owner将美术状态标记FINAL。重新打开/刷新控制台会读取生产资源；其提交历史仍只记录通过控制台执行的事务。若要回退本轮，依据导入清单逐文件核对当前after哈希后恢复before备份；原不存在的文件只在当前仍匹配after时删除，不能直接覆盖其他对话后续修改。

## 验证

静态预检：71份模型的Java坐标/旋转、面纹理索引/UV数值和72张PNG的签名/CRC通过；写入前完成全部预检和并发哈希检查。全量复核elements（包含faces和UV）与源导出一致，生产PNG与源PNG逐字节相同。

后续修正：Owner在游戏中发现挂炉移动视角时表面渲染异常。初版批量导入错误地用完整两格模型覆盖了下半格模型，上半格仍单独渲染，造成33个上半Cuboid重复。这一回归说明初版“保留已有挂炉上下半”的表述和只检查加载/缺图的审计不足。已修正同步脚本，挂炉按28下半+33上半生成，世界模型局部Y均在0–16，只有物品模型保留完整61。普通模型逐文件对比源elements；挂炉上下半回移后组合逐元素对比源elements。详见[渲染修复](ROASTING_OVEN_RENDER_FIX.md)。

首次Fabric真实烘焙检查捕获炒锅裸贴图名被解释为minecraft命名空间、导致missingno的问题。已按控制台相同规则补齐路径前缀，原图不变；不是驱动故障。第二次检查确认面贴图已恢复，但导出JSON遗漏particle仍导致粒子missingno，现已指定使用现有主体纹理。后续复测使用修正后的资源，失败记录保留在.tools/model-integration/fabric-client.log及fabric-client-fixed.log。两项修复均未改变模型面/UV或PNG。

本轮增加独立opt-in客户端资源审计，逐一检查20个已注册方块的所有94种状态、75个物品及82097个烘焙面。Fabric与NeoForge均PASS：无missing模型、missingno贴图或非有限顶点。它不进入世界、不截图、不模拟人工美术验收；不覆盖尚未更新的榨油器BER外观或高作物交互行为。

证据：[Fabric客户端](audit/model_integration/fabric-client.log)、[NeoForge客户端](audit/model_integration/neoforge-client.log)。无审计参数的clean build、五项依赖hash和双端release guard均PASS。两份正式JAR中的71模型/72PNG共143个资产逐项与生产目录SHA一致；[打包验证](audit/model_integration/production_assets.json)、[release guard](audit/model_integration/release-guard.log)。

## 七个BlockItem

这七项使用Minecraft实际渲染的3D物品模型，不是读取一张预先截图的图标PNG。物品JSON继承下面的方块模型；gui展示变换控制背包里的角度/位置/比例。六项继承minecraft:block/block的默认gui展示，挂炉使用已有独立完整模型与缩放。

| BlockItem | 物品parent | 当前形态 |
|---|---|---|
| wok | cantonesedelight:block/wok | 新双耳炒锅 |
| steamer | cantonesedelight:block/steamer | 含盖蒸笼 |
| clay_pot | cantonesedelight:block/clay_pot | 开盖砂煲 |
| fermentation_crock | cantonesedelight:block/fermentation_crock_open | 开口发酵坛 |
| grocery_shelf | cantonesedelight:block/grocery_shelf | 带商品摆件的货架 |
| manual_oil_press | cantonesedelight:block/manual_oil_press_idle | 新模型的静止抬起把手状态，不依赖世界BER |
| roasting_oven | cantonesedelight:block/roasting_oven_item | 完整两格炉，gui rotation=[30,225,0]、translation=[0,-3,0]、scale=[.45,.45,.45] |

七项均在双端真实客户端中通过模型/粒子/面贴图烘焙检查，但未据此宣称16像素背包尺寸的可读性、手持或物品框已获人工视觉签核。后续优先调整物品JSON的display.gui，不改变世界模型几何；ground/fixed/第一第三人称另行复核。

Blockbench MCP capture_screenshot已对打开的215-cuboid Wok实测成功：true_isometric_right、512×512，返回真实模型预览图像且未改项目或相机。此图用于评审，不是Minecraft实际GUI渲染的像素等价结果，也没有替换正式BlockItem引用。若确需平面PNG图标，可以另导出并改为item/generated+layer0；本轮未做该改动。图标控制台刻意只列68个独立二维物品，七个BlockItem在Model Submission管理模型，而不需要提交七张16×16PNG。

## 后续接入状态（2026-11-13 更新）

资源归位不等于新模型的行为适配完成：

- 已完成：按模型高度适配种植/野生作物上格占位、骨粉/生长阻挡、上下格采收和拆除联动，并通过双端服务端及磁盘恢复检查。
- 已完成：榨油器BER改为新模型的6个把手部件与2个轴部件，原材质/UV和动画时序保留，两个加载器附加模型烘焙通过。
- 已完成：炒锅、开合砂煲、三状态坛、蒸笼、腊肠、货架及榨油器按模型轮廓更新选取/碰撞范围。蒸笼方块间距不变。详见 [适配记录](MODEL_BEHAVIOR_ADAPTATION.md)。
- 鹅已接入新Java模型与专用贴图，待游戏内视觉验收；声音/粒子已有第一版接入。二维图标正式接入、Grocer/UI最终美术、声音听审、方块物品display验收及最终多人回归仍待收尾。RB-02仍OPEN，不宣称Release Ready。

复现：使用Java21，执行tools/gradle21.ps1 --offline -Pgate1Audit -PmodelImportClientAudit :fabric:runClient或对应:neoforge:runClient。审计源码仅在gate1Audit启用时编入；正式构建不得带审计开关。
