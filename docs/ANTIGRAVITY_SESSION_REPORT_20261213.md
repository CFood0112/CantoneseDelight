# Cantonese Delight · Antigravity 开发阶段工作报告与 Codex 交接清单

- **日期**：2026-12-13（UTC+8）
- **基线提交**：`dev/v1-implementation` 交接基线 `8be4b37`（代码基线 `09e1db9`）
- **当前工作树位置**：`C:\Users\CFood\.gemini\antigravity\worktrees\Cantonese_Delight\test_github_connection`（分支 `test_github_connection`）
- **Git 状态**：所有代码、数据、美术与音效改动均保留在本 worktree 的**未提交工作树**中（按负责人约定未 `git commit` / 未 `git push`）。桌面主目录 `C:\Users\CFood\Desktop\work\mcmod\Cantonese_Delight` 未改动任何受版本控制的源码，仅同步了 `.gitignore` 忽略目录中的最新测试 JAR（`{fabric,neoforge}/build/libs/`、`1.21.1-*\mods\cantonesedelight-local-test.jar`）以及 A/B 试听页（`local/sound-review/`）。
- **目标平台**：Minecraft `1.21.1` · Architectury `13.0.11` · Fabric `0.20.1`（API `0.116.17+1.21.1`）+ NeoForge `21.1.265` · Java 21（Corretto `21.0.5`）。

---

## 一、本次会话已完成事项总览

所有注册数量与冻结玩法核心契约保持不变：**75 物品、20 方块、7 方块实体、1 实体（`goose`）、1 村民职业（`grocer`）、1 POI（`grocery_shelf`）、3 菜单、6 自定义配方类型/序列化器、58 条内置配方、10 个生产 Mixin、方案 A 存档策略**。

### 1. 文档同步
- `README.md`：更新至当前基线（含 29 条食谱、12 条独立成就、281 键三语对齐、138 张 PNG / 68 独立物品图标 / `CD-P2-24` 僵尸杂货商贴图、构建与探针说明）。
- `audit/CODE_FREEZE_AUDIT.md`、`audit/04-parity-assets-jar.md`：仅在顶部增加当前状态横幅，完整保留历史审计正文。

### 2. 《食神食谱》内容、外观与交互重构
- **29 条动态食谱内容**（`FormalCookbookContent.java`）：
  - 为全部 22 道成菜撰写独立且贴合真实配方顺序的广式厨艺笔记（`cookbook.cantonesedelight.dish.<id>`），替代旧通用模板句。
  - 新增第 29 条压轴条目「**烹饪大忌**」（`culinary_taboo`，展示 `burnt_mess`：「火候既到，便应出锅。贪火者，得一坨黑糊糊。」）。
  - 按负责人实机反馈，**移除所有「操作说明」纯文本段落页**与右页冗余说明文字。
- **简洁双页布局**（`CookbookScreen.java`）：
  - 左页仅展示：菜名、成品图标、制作方式与广式做法描述。
  - 右页纯粹展示：分组标题与食材图标/数量/名称列表（每页最多 6 项，自动跳过空水料组）。
- **外部附魔流光与封面定稿**（`CantoneseCookbookItem.java`、`textures/item/cantonese_cookbook.png`）：
  - 覆写 `isFoil(ItemStack) = true` 开启游戏内原版附魔书动态紫光流光。
  - 封面按负责人审阅定稿为**方案 C**（端正立式 3/4 精装附魔古籍 + `7×8` 楷体金「食」字 + 紫金包边与红丝带书签）。
- **三语对齐**：`en_us.json`、`zh_cn.json`、`zh_hk.json` 完整对称各 **281 键**（同步修正 `zh_hk` 个别用词如 `臘腸胚`、`空瓶`）。

### 3. 轻量独立「粤菜乐事」成就界面（12 条）
- 新增 12 份原版数据包进度（`common/src/main/resources/data/cantonesedelight/advancement/*.json`），不新增注册项、不新增 Mixin、不锁配方流程：
  - `root`（`minecraft:tick` 根触发，进入世界打开 `L` 立即可见独立的「粤菜乐事」Tab，不并入农夫乐事，红陶背景 + 炒锅图标）
  - 11 条轻量里程碑与彩蛋：`first_seasonings`、`sausage_master`、`cookbook_in_hand`、`wok_hei`、`self_taught_chef`（无师自通：背包与鼠标携带槽均不持《食神食谱》时在炒锅成功取出非烧焦菜肴，于 `WokBlockEntity.java` 服务端授予）、`burnt_taboo`、`cantonese_steam`、`crispy_rice_essence`、`siu_mei_chop`、`dont_provoke_goose`、`god_of_cookery`（品尝全部 22 道成菜）。

### 4. 批次 3B 物品图标（`RB-02`）与杂货商/僵尸杂货商贴图（`CD-P2-24`）
- **全部 68 项二维物品**：全部替换为独立 `16×16` RGBA 贴图（`semiAlpha = 0`），对应 36 份旧占位/原版代理物品模型 `models/item/*.json` 已改为 `cantonesedelight:item/<id>`，并删除 3 张零消费者 `placeholder_{book,bottle,ingredient}.png`。
  - 已按负责人三轮审阅与 3 张实拍图完成定制：保留原版喜欢的 `shrimp`、`wok_spatula`、`raw_char_siu`、`char_siu`、`beef_chow_fun`、`cantonese_sausage_claypot_rice`；`five_spice_powder` 改为原版 `salt` 粉末质感；修正 `crispy_roast_pork` / `raw_crispy_roast_pork` 2:1 透视；按实拍重绘 `water_spinach`、挂炉吊烧鹅轮廓（`roast_goose` / `raw_roast_goose` / `raw_goose`）及统一斜长白瓷碟四款烧味例牌（`char_siu_portion` / `roast_goose_portion` / `roast_chicken_portion` / `crispy_roast_pork_portion`）。
  - 所有可复现像素生成脚本位于生产资源外的 `art/icon-workbench/batch-3b/`（已验证不进入发布 JAR）。
- **杂货商与僵尸杂货商（`CD-P2-24`）**：
  - 按 MC 1.21.1 `VillagerModel` / `ZombieVillagerModel` 真实 `64×64` 坐标重绘 `textures/entity/villager/profession/grocer.png`（岭南玉绿马甲 + 米麻围裙 + 束腰带 + 账签口袋 + 头巾），并新增破损污渍版 `textures/entity/zombie_villager/profession/grocer.png`。
  - 当前 `textures/` 总计 **138 张 PNG**（`block` 67 + `item` 68 + `entity` 3）。

### 5. 批次 3B 全套 12 组（23 段）音效重制（v2 · 负责人听审确认通过）
- 重写 `tools/Generate-SoundAssets.cjs` 并重新生成全部 23 段单声道 `44100 Hz` Ogg Vorbis 音效（零削波、零静音、保留 3 份 CC0 鹅录音来源与 `CREDITS.txt`）：
  - 彻底去除 `wok/sizzle` 的 `2100 Hz` 电子正弦波和刺耳 `8.4 kHz` 白噪，重构为双频温润热花生油床 + 随机热油星爆裂；
  - 彻底去除 `wok/stir_1..3`、`wok/stage_ready`、`wok/dish_ready` 中的所有电子正弦铃声，改为纯厨房拟音（铁铲刮弧摩擦 + `<7 ms` 油阻尼铁磕 + 抛镬油花 / 爆油渐亮高潮 / 瓷盘轻落与锅气蒸腾）；
  - 拉开 `wok/overcook`（`4.4 Hz` 紧迫脉冲干烟 + 尖锐干焦爆裂）与正常 `sizzle` 的听觉区分度；
  - 重做 `wok/burnt`（焦脆噗响 + 下坠黑烟嘶鸣 + 焦炭闷响）、`grocer/work_1..2`（木架/木屉 + 陶瓷酱油瓶 + 牛皮纸袋沙沙声），以及全部 10 段鹅叫（呼吸共振峰嘶嘶声、攻击羽翼扑扇、平滑下滑受伤/死亡音高曲线）。
- 交互式旧版 v1 / 新版 v2 A/B 对比听审页保存在本地 `local/sound-review/ab-compare.html`。

### 6. 实机游玩体验增强与交互修复（6 项）
1. **挂炉世界内挂肉渲染**：
   - `RoastingOvenBlockEntity.java` 补齐 `displayItem(lane)`、`getUpdateTag`/`getUpdatePacket` 与槽位变化 `sendBlockUpdated` 同步。
   - 新增 `common/.../client/RoastingOvenRenderer.java`（双端注册于 `CantoneseDelightFabricClient` 与 `CantoneseDelightNeoForgeClient`），精准挂在 `roasting_oven_upper.json` 已建模的三枚铁钩（`hook_bend_5.1`、`hook_bend_8`、`hook_bend_10.9`）上，支持四方向旋转、上格光照与点燃暖光，生胚挂入即见、烤熟自动切换为熟烧味展示。
2. **炒锅世界内食材铺陈 + 翻炒抛起翻转动画 + 翻炒音量修复**：
   - `WokBlockEntity.java` 补齐 `getUpdateTag`/`getUpdatePacket`、`sendBlockUpdated` 与 `level.blockEvent(..., 1, 0)` / `triggerEvent` 翻炒视觉事件；提升炒锅音效音量（`WOK_STIR` `0.45F -> 0.95F`、`SIZZLE` `0.32F -> 0.55F`、`OVERCOOK` `0.45F -> 0.78F`、`STAGE_READY/DISH_READY/BURNT` `0.90F`），压过营火/炉灶底噪；并允许锅内有食材时随时用锅铲翻动播放音效与动画（8 tick 节流，不消耗耐久、不改原有阶段推进逻辑）。
   - 新增 `common/.../client/WokRenderer.java`（双端注册），将最多 16 件原料以黄金角自然平铺于弧形锅底，翻炒时各食材错峰沿抛物线跃起空中翻转 `360°` 后落回重新排布；成菜与烧焦态直接在锅中展示成品或黑糊糊。
3. **炒锅放置朝向**：
   - `WokBlock.java` 与 `blockstates/wok.json` 新增 `FACING`（`north/east/south/west`）四方向放置与旋转碰撞选框，双耳自动对齐玩家左右两侧。
4. **手动榨油器 `1×1×1` 碰撞箱与选框**：
   - `ManualOilPressBlock.java` 的 `getShape` 与 `getCollisionShape` 改为干净的 `Shapes.block()`（12 边整格选框，消除原多盒乱线）；`isHandle` 适配为点击顶面（`Direction.UP`）或上半区（`y >= 10/16`）触发压柄开工，下半区打开四槽菜单；压柄下压动画（`ManualOilPressRenderer`）完整保留。
5. **一坨黑糊糊（`BurntMessItem.java`）附魔流光 + 随机食用效果**：
   - 新增 `isFoil(ItemStack) = true` 与 `alwaysEdible()`，食用后服务端按 `level.random` 抽取 6 档权重效果（30% 炭火呛喉、22% 眼前一黑、20% 闹肚子、15% 镬气上头、8% 以毒攻毒抗火急迫、5% 黑化食神彩蛋）。
6. **审计源集同步维护**（仅 `common/src/audit/`，不进入生产包）：
   - 更新 `Gate7Audit.java`（`p.tick()` 解除出生保护验证鹅攻击进度）、`Gate112Audit.java`（验证 `self_taught_chef` 三态）、`Gate131Audit.java`（29 条食谱与 12 条成就校验）、`OutlineShapeAudit.java` & `ModelBehaviorAudit.java`（适配炒锅旋转与榨油器 `1×1×1`）、`SoundParticleAudit.java`（修复批次 2 遗留的合成炒锅 NBT 夹具）。

---

## 二、真实执行验证结果（D 盘隔离环境）

所有验证均在 `D:\cd-verify\playtest-fixes-20261213` 下使用 Java 21（Corretto `21.0.5`）与 `D:\cd-batch2-freeze-20261203\gradle-home` 实测通过：

| 验证项 | Fabric | NeoForge | 备注 |
|---|---|---|---|
| `gate140Audit`（含 `Gate131Audit`） | PASS | PASS | `entries=29`、`recipes=58`、`registry=75/20/7/1/6/6/3/1/1`、`missingRegistryTranslations=0` |
| `gate112Audit`（炒锅 8 菜/存盘/无师自通） | PASS | PASS | 含最新 `WokBlockEntity` 同步与随时翻炒逻辑 |
| `soundParticleAudit` | PASS | PASS | 含最新 v2 音效与音量调整 |
| `outlineAudit` | PASS | PASS | 炒锅四向旋转 + 榨油器 `1×1×1` + 压柄/菜单分区 |
| `oilPressBatchAudit` | PASS | PASS | 榨油器事务与 `Gate5Audit` 通过 |
| `modelBehaviorAudit` + `modelBehaviorReload` | PASS | PASS | 双格作物、1–3 层蒸笼与榨油器通过 |
| `twoBlockOvenAudit` | PASS | PASS | 挂炉双格、燃料、同步与落盘通过 |
| `gate121Audit` & `gate7Audit` | PASS | PASS | 杂货商交易与鹅攻击触发 `dont_provoke_goose` 通过 |
| `Verify-ModelInteractions.cjs` | PASS | PASS | 全部移动件、48 作物与 1–3 层蒸笼几何一致 |
| 清洁生产包（无 `-Pgate1Audit`）+ `Verify-ReleaseJars` / `ImportedModelJars` / `SoundJars` | PASS | PASS | 138 PNG、23 OGG、0 占位图、0 审计类泄露 |

- **最新已验证并同步至客户端的正式 JAR SHA-256**：
  - Fabric：`d5bee900795c5dbfdcfaa5c9df4f1507922994c45a4a0e5b92f882aca414ccdd`
  - NeoForge：`438362124c908fdb4dff6f60397fc2019fea0e97ca43a07bda8b8d71199fee50`

---

## 三、待交接给 Codex 的后续工作与注意事项

### 建议交接任务清单

1. **Blockbench 厨具模型像素密度简化（负责人已明确提出方向）**
   - **现状实测**：当前三件厨具模型显著过细，与原版 MC / 农夫乐事的 `16×16` 体素密度脱节：
     - `models/block/wok.json`：`215` 块，全部 `< 1 px`（最小边 `0.120 px`）；
     - `models/block/clay_pot.json` / `clay_pot_closed.json`：`235` / `448` 块，全部 `< 1 px`（最小边 `0.050 px`）；
     - `models/block/steamer.json` / `steamer_2.json` / `steamer_3.json`：`353` / `430` / `507` 块，全部 `< 1 px`（最小边 `0.042 px`），且盖子贴图 `textures/block/steamer_lid_weave_smooth.png` 为 **`512×512`**（原版方块的 32 倍密度）。
     - （对比参考：`roasting_oven.json` 为 `28` 块、`16×16` 贴图，融洽度明显更高。）
   - **Codex 改造时必须同步维护的约束**：
     - 蒸笼必须保持单坐标单 BE `layers=1..3` 架构（禁止回退多格塔或负 Y 偏移）；若 1–3 层高度基准不再是 `5.65 / 9.49 / 13.33 px`，必须同步更新 `ModelInteractionShapes.java`、`SteamerBlock.java`、`OutlineShapeAudit.java`、`ModelBehaviorAudit.java` 与 `tools/Verify-ModelInteractions.cjs`。
     - 炒锅简化后保持双耳沿 X 轴对称（`facing=north/south` 时双耳在左右），并核对 `WokRenderer.java` 的锅底渲染高度（当前 `baseY = 1.30/16`、成菜 `2.25/16`）与 `WokBlock.java` 旋转选框。
     - 将 `steamer_lid_weave_smooth.png` 同步降为 `16×16`（或 `32×32` 以内）原版体素风竹编贴图，避免高分辨率纹理违和。

2. **批次 4 构建收尾（在所有代码与模型定稿后最后执行）**
   - `CD-P2-02`：修复根 `build.gradle:182` `processResources` 中的 `Task.project` Gradle 10 弃用告警。
   - `CD-P2-01`：逐项核验并刷新 `gradle/verification-metadata.xml`（包含 47 件缺值及两件 Loom 本地产物可重复性），在全新冷缓存与热缓存下**不带 `--dependency-verification lenient`、不带 `-Pgate1Audit`** 完成双端严格构建。
   - `CD-P3-05`：核对并记录上游 Architectury `13.0.11` 在 NeoForge 下的 selector 重映射告警。

3. **最终实机联机验收（Gate14.1）与 Git 合并提交**
   - 负责人实机复测本次新增的锅内渲染/翻炒动画、挂炉挂肉、杂货商/僵尸杂货商感染治愈与食谱书关闭按钮朗读；
   - 将当前 worktree `test_github_connection` 的未提交改动按清晰边界整理 commit 并合入 `dev/v1-implementation`（注意：**先确认分支与工作区，切勿把桌面主目录的旧文件覆盖掉本 worktree 的成果**）；
   - 按 `docs/ANTIGRAVITY_HANDOFF.md` §10 完成 Fabric 与 NeoForge 双端双人独立服最终验收。

### 给 Codex 的防踩坑提醒（请勿回退或覆盖）
1. **不要覆写本次已定稿资产**：68 项 `textures/item/*.png`（含方案 C `cantonese_cookbook.png`）、`villager/profession/grocer.png`、`zombie_villager/profession/grocer.png`、`sounds/*.ogg`（v2 零铃声版）以及 12 份 `data/cantonesedelight/advancement/*.json` 均已按负责人确认或听审通过。
2. **保留本次新增客户端渲染与交互**：`RoastingOvenRenderer.java`、`WokRenderer.java`、`WokBlock` 四向 `FACING`、`ManualOilPressBlock` `1×1×1` 选框与上半区压柄判定、`BurntMessItem` 附魔流光 + 随机效果、`CookbookScreen` 无操作说明双页布局。
3. **构建与环境硬约束**：本机默认 `java` 为 JDK 25，构建必须显式指定 `JAVA_HOME=C:\Users\CFood\.jdks\corretto-21.0.5`；生产构建**绝不能传入 `-Pgate1Audit`**（即使 `=false` 也会触发审计源集编入）；日常快速调优只需增量编 `:fabric:build :neoforge:build`（约 25 秒），仅在改核心逻辑或封版前集中跑 D 盘服务端探针。
