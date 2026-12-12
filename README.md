# Cantonese Delight / 粤菜乐事

Minecraft **1.21.1** · Architectury `13.0.11` · **Fabric** (`0.20.1` / API `0.116.17+1.21.1`) + **NeoForge** (`21.1.265`) · Farmer's Delight addon (`wbVXT4Ua` / `XTVZDOol`) · Java 21.

> **当前项目状态（基线 `09e1db9` / 交接 `8be4b37`，2026-12-12）**：V1 **尚未公开发布**。
> - **已完成并确认**：代码冻结**批次 1**（关闭全部 2 项 P0、单坐标单 BE 1–3 层蒸笼、砂煲 READY 守恒、榨油器/挂炉自动化边界）与**批次 2**（双格采掘/爆炸上下文、空厨具缓存与性能优化、7 种单块异常 NBT 恢复、三菜单跨维校验、挂炉燃料与冻结鱼池双端收口、API 弃用清理）。
> - **已完成并推送（待负责人 diff 复核）**：**批次 3A**（海鲈鱼迁至单数标签 `c:foods/raw_fish`、食谱书关闭按钮三语朗读键、压柄端点样本迁入 `tools/inputs/`、清理 56 张无运行时采样 PNG 及三语各 2 个冗余 item 键）。
> - **仍待处理**：**批次 3B**（`RB-02` 36 项物品图标替换、蒸笼 1–3 层模型定稿、12 组音效人工听审签认，以及 `CD-P2-24` 僵尸杂货商职业纹理）、**批次 4**（`processResources` 弃用修复、冷/热缓存默认严格依赖校验构建与上游映射告警记录）以及 **Gate14.1** 正式双端双人独立服验收。
> - **接手与验证权威入口**：[AntiGravity 交接指南](docs/ANTIGRAVITY_HANDOFF.md) · [冻结总审计](audit/CODE_FREEZE_AUDIT.md) · [批次 2 复核记录](audit/BATCH_2_VERIFICATION.md) · [V1 规格书](docs/CANTONESE_DELIGHT_V1_SPEC.md)。

---

## 当前内容与资源基线

Fabric 与 NeoForge 两端注册与默认数值完全对齐（当前归档版本 `mod_version=0.1.0-gate13.1` 为历史命名，实际进度以 `dev/v1-implementation` 提交为准）：

| 项目 | 当前基线 |
|---|---|
| 注册统计 | **75 物品**、**20 方块**、**7 方块实体**、**1 实体**（鹅 `goose`）、**1 村民职业**（杂货商 `grocer`）、**1 POI**（杂货架 `grocery_shelf`）、**3 菜单**、**6 自定义配方类型/序列化器** |
| 内置配方 | **58 条**（含 **22 道成菜**：炒锅 8、砂煲 6、蒸笼 4、挂炉 4；另含农夫乐事煮锅/砧板、发酵、榨油、熔炉/烟熏/营火及合成配方） |
| 生产 Mixin | **10 个**（定义于 `common/src/main/resources/cantonesedelight.mixins.json`） |
| 本地化 | `en_us`、`zh_cn`、`zh_hk` 三语完整对齐，各 **281 键** |
| 进度成就 | 独立「粤菜乐事」进度页，共 **12 条**（1 根 + 11 项轻量里程碑与彩蛋，含「无师自通」「贪火大忌」「惹鹅干什么？」「食神」） |
| 客户端资源 | 20 份 blockstate、158 份模型、138 张 PNG（68 个二维物品全部具备独立 16×16 图标，已清理 3 张零消费者 `placeholder_*.png`；含 `villager` 与 `zombie_villager` 杂货商职业贴图）、12 个声音事件 / 23 段 OGG（含 `CREDITS.txt`） |
| 3B 待收口美术 | 68 个物品图标与杂货商/僵尸杂货商贴图（`CD-P2-24`）待负责人最终签认 + 蒸笼模型定稿 + 12 组音效人工听审 |
| 旧存档策略 | **方案 A 已锁定**：V1 未公开发布，不保留旧多格蒸笼塔迁移代码；当前单块格式具备完整异常 NBT 防护与实物保全 |

---

## 核心玩法与机器说明

- **蒸笼（Steamer）**：单坐标、单方块实体，支持 `layers=1..3` 层。手持蒸笼右键已有蒸笼顶面即可原地加层（最多 3 层），无需占用上方方块；每层独立原料槽 0–5、成品槽 6 与锁定进度，第一层承担共享注水槽 7（容量 `7200`，水桶 `3600`，纯净水瓶 `1200`）。使用私有菜单适配器，层数变化或拆机立即关闭旧窗口；V1 仅支持整组拆除，机身按层数掉落且实物只结算一次。
- **砂煲（Clay Pot）**：七块红砖 U 形合成，纯世界交互。准备态接收大类合法食材且不泄露配方；支持多份出餐与锅巴（`crispy_rice`），领取先扣份后交付。六道砂煲菜附带农夫乐事 `Comfort` 与指定原版效果。
- **炒锅（Wok）与锅铲（Wok Spatula）**：`I I / IIS / III`（7 铁锭 + 1 木棍）合成炒锅，竖排 1 铁锭 + 2 木棍合成锅铲（耐久 `256`）。置于点燃营火或农夫乐事炉灶上方使用，每瓶食用油提供 4 次油量、上限 8、每批消耗 1；两阶段加工时长 `160 / 160` tick，成品安全窗 `300` tick，过火警告窗 `200` tick，过火后烧焦为 `burnt_mess`。八道炒锅菜附带农夫乐事 `Nourishment` 与指定原版效果。
- **发酵坛（Fermentation Crock）**：七块陶瓦 U 形合成，纯世界交互，无热源与 GUI。准备态接受带 `FoodProperties` 或 `cantonesedelight:cooking_ingredients` 标签的物品（上限 8 件），仅唯一完整匹配时可空手封坛；按服务端有效 tick 推进（酱油 `120000` tick / 8 份需空瓶分装，腐乳 `72000` tick / 4 份空手收取），离线与区块卸载不补算。
- **手动榨油器（Manual Oil Press）**：`ISI / PBP / PPP` 合成。右键机身打开四槽菜单（0 原料、1 空玻璃瓶、2 食用油、3 副产物），右键上方压柄启动一批加工。V1 严格限定三种油料：**黄豆**（4 个 → 1 油 + 2 豆粕）、**南瓜种子**（8 个 → 1 油）、**西瓜种子**（8 个 → 1 油）；单次按压最多加工 **5 瓶**，每批 `100` 有效 tick，开工时按整份托管原料与空瓶，支持漏斗/管道跳过锁料提取已有成品。
- **挂炉（Roasting Oven）**：两格高结构（下格拥有库存与 BE，上格为交互与采掘代理；破坏上格保留原玩家工具/爆炸上下文并统一由下格结算）。三炉道独立记录配方与输入身份，每件生坯烤制 `1200` tick（60 秒），两端按物品默认栈燃时与默认容器余物结算燃料；禁用漏斗/管道自动化。整件烧味需经农夫乐事砧板搭配 `c:tools/knife` 切为 3 份 `_portion` 后食用。
- **悬挂腊肠（Hanging Cantonese Sausage）**：将腊肠胚挂于支撑方块底面自然风干，累计 `48000` 有效 tick（AGE 0–3，每 `16000` tick 进一段）；下雨、雷暴或含水时暂停，离线不补算。
- **六种作物、海产与制盐**：黄豆（AGE 3–4 产豆芽、AGE 7 产黄豆）、葱、姜、蒜、空心菜（可存于普通泥土、缺水仅停长不弹掉）、甜椒（空手右键采摘）；海边水源用玻璃瓶取海水瓶，经熔炉（200 tick → 1 盐）或农夫乐事煮锅（100 tick → 2 盐）制盐并返瓶；河/海钓鱼向原版鱼池追加虾与海鲈鱼（权重各 10，海鲈鱼贡献至标准 `c:foods/raw_fish`）。
- **鹅（Goose）与普通鹅肉**：生成于淡水河岸/沼泽（权重 6，2–4 只），成年鹅具备预警、护幼与局部还击行为；可用黄豆、豆粕及种子繁殖，掉落整只生鹅与羽毛。整只生鹅可腌制为烧鹅生坯，或在砧板切为 3 份 `raw_goose_meat` 经熔炉/烟熏炉/营火烤熟。
- **杂货商（Grocer）与《食神食谱》**：木板与木棍合成杂货架（`grocery_shelf`）作为工作站，杂货商 1–3 级提供 9 项基础调味料与食谱书报价；右键《食神食谱》可查看动态生成的 29 条正式条目（炒锅 8 / 砂煲 6 / 蒸笼 4 / 挂炉 4 / 食材与加工 6 + 压轴「烹饪大忌」），每道菜配有独立厨艺笔记，三语完整并具备关闭按钮朗读标签。玩家不持有食谱书也可自由摸索做菜，并可在独立的**「粤菜乐事」进度页**中自然记录 12 条轻量成就与彩蛋（含「无师自通」「惹鹅干什么？」「贪火大忌」「食神」等，不锁配方与流程）。

---

## 构建、手动客户端与测试入口

### 1. 本地客户端与音效评审启动器（Windows）

- **启动手动客户端**：双击根目录 `Start-Fabric-Client.cmd`、`Start-NeoForge-Client.cmd` 或 `Start-Client.cmd`（也可运行 `./tools/Start-ManualClient.ps1 -Loader Fabric|NeoForge`）。脚本会自动将最新构建的正式 JAR 复制到本地测试环境，使用离线测试身份且不读取启动器账户凭据；修改代码或资源后请先重新构建。
- **音效听审**：双击根目录 `Start-Sound-Review.cmd` 进入 12 组音效 / 23 段 OGG 的本地试听工作流。
- **物品图标辅助台**：根目录另提供 `Start-Item-Icon-Console.cmd`。

### 2. JDK 21 与 Gradle 构建

项目要求 **Java 21 JDK**（历史验证使用 Amazon Corretto `21.0.5`）。请在本机设置 `JAVA_HOME` / `JAVA21_HOME` 指向 JDK 21，不要把本机路径写入源码。

> **隔离与参数约束**：
> - 构建、探针世界、Gradle 缓存与临时目录建议放在 **D 盘隔离副本**并串行执行，避免 C 盘写满或污染工作树（复制副本时须保留 `fabric/gradle.properties`、`neoforge/gradle.properties` 等文件）。
> - 批次 4 完成前，默认严格依赖校验（`gradle/verification-metadata.xml`）尚有待核验项；中间诊断构建请附加 `--dependency-verification lenient`。
> - 生产发布包**禁止**附带 `-Pgate1Audit`（连 `-Pgate1Audit=false` 也不可使用，构建脚本检查属性存在性）。

```powershell
$env:JAVA21_HOME = 'C:/path/to/jdk-21'
# 中间诊断生产构建（批次 4 之前使用 lenient；批次 4 收尾将移除该参数并验证冷/热缓存）
./tools/gradle21.ps1 clean :fabric:build :neoforge:build --dependency-verification lenient --rerun-tasks --console=plain

# 发布包与资源校验（建议在隔离副本运行）
./tools/Verify-ReleaseJars.ps1
./tools/Verify-ImportedModelJars.ps1
./tools/Verify-SoundJars.ps1
node tools/Verify-ModelInteractions.cjs
```

Linux/macOS 可在设置 `JAVA_HOME` 为 JDK 21 后直接调用 `./gradlew`。安装或分发时排除 `-dev` 与 `-sources` 工件：

- `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate13.1.jar`
- `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate13.1.jar`

### 3. 服务端探针回归

所有审计源码位于 `src/audit/`，仅在传入 `-Pgate1Audit` 时编入，绝不进入生产包。运营者接受 Minecraft EULA 后，可调用 `tools/Prepare-AuditServers.ps1 -AcceptMinecraftEula` 准备独立测试服目录，并按改动影响面在双端执行对应探针（完整 D 盘隔离模板、13 组探针目录映射及日志断言清单见 [docs/ANTIGRAVITY_HANDOFF.md](docs/ANTIGRAVITY_HANDOFF.md) §8–9）：

- 数据/注册/标签/配方/三语：`gate140Audit`
- 蒸笼：`gate9Audit` + `gate9Reload`
- 砂煲与 7 种单块异常恢复：`gate10Audit` + `gate10Reload`
- 挂炉双格与燃料：`twoBlockOvenAudit` + `twoBlockOvenReload`
- 模型行为与轮廓：`modelBehaviorAudit` + `modelBehaviorReload`、`outlineAudit`
- 榨油批次与性能：`oilPressBatchAudit`
- 炒锅 / 发酵与自然获取 / 腊肠 / 鹅 / 杂货商 / 声效粒子：`gate112Audit`、`gate4Audit`、`gate6Audit`、`gate7Audit`、`gate121Audit`、`soundParticleAudit`

---

## 历史审计与里程碑文档索引

以下文档保留各阶段的历史设计与验证记录；如与最新实现存在口径差异，以 [docs/ANTIGRAVITY_HANDOFF.md](docs/ANTIGRAVITY_HANDOFF.md) 及当前源码为准：

- **接手与冻结审计**：[AntiGravity 交接指南](docs/ANTIGRAVITY_HANDOFF.md) · [冻结总审计](audit/CODE_FREEZE_AUDIT.md) · [批次 2 复核](audit/BATCH_2_VERIFICATION.md) · [01 构建与 JAR](audit/01-build-and-jar.md) · [02 玩法与并发](audit/02-gameplay-concurrency.md) · [03 旧字段与网络](audit/03-legacy-net-parity.md) · [04 双端与资源](audit/04-parity-assets-jar.md)
- **规格与美术资产清单**：[V1 规格书](docs/CANTONESE_DELIGHT_V1_SPEC.md) · [生存获取途径](docs/SURVIVAL_ACQUISITION.md) · [历史美术清点 (Gate14A.0)](docs/GATE14A0_FINAL_ART_INVENTORY.md) · [物品图标绘制清单](docs/ITEM_ICON_DRAWING_LIST.md)
- **专项更新记录**：[音效与粒子更新](docs/SOUND_PARTICLE_UPDATE.md) · [挂炉两格更新](docs/ROASTING_OVEN_TWO_BLOCK_UPDATE.md) · [挂炉渲染修复](docs/ROASTING_OVEN_RENDER_FIX.md) · [模型资源导入](docs/MODEL_RESOURCE_IMPORT.md) · [模型行为适配](docs/MODEL_BEHAVIOR_ADAPTATION.md) · [榨油批次更新](docs/OIL_PRESS_BATCH_UPDATE.md)
- **早期 Gate 验证档案**：[Gate 1](docs/GATE1_VALIDATION.md) · [猪肉馅修订](docs/MINCED_PORK_AMENDMENT.md) · [Gate 2](docs/GATE2_VALIDATION.md) · [Gate 3](docs/GATE3_VALIDATION.md) · [Gate 4](docs/GATE4_VALIDATION.md) · [Gate 5](docs/GATE5_VALIDATION.md) · [Gate 6](docs/GATE6_VALIDATION.md) · [Gate 7](docs/GATE7_VALIDATION.md) · [Gate 8](docs/GATE8_VALIDATION.md) · [Gate 8.1](docs/GATE81_VALIDATION.md) · [Gate 9](docs/GATE9_VALIDATION.md) · [Gate 10](docs/GATE10_VALIDATION.md) · [Gate 10.1](docs/GATE101_VALIDATION.md) · [Gate 11.2](docs/GATE112_VALIDATION.md) · [Gate 11.3](docs/GATE113_VALIDATION.md) · [Gate 12.1](docs/GATE121_VALIDATION.md) · [Gate 13.0](docs/GATE130_VALIDATION.md) · [Gate 13.1](docs/GATE131_VALIDATION.md) · [Gate 14.0 审计](docs/GATE140_RELEASE_AUDIT.md) · [Gate 14.0.1](docs/GATE1401_VALIDATION.md)
