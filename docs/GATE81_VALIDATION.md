# Gate 8.1 — 烧味斩件与增益

2026-10-26 · `0.1.0-gate8.1` · `dev/v1-implementation`。这是 Gate 8 的定向 post-adjustment，没有开始下一 Gate。

## 当前加工链

`Raw Roast Item → Roasting Oven → Whole Cooked Roast → Cutting Board → 3 Portions`

原 `roast_goose`、`roast_chicken`、`crispy_roast_pork`、`char_siu` 保留原 ID 与挂炉结果身份，改为无 FoodProperties 的不可食整件中间品，不带任何食用效果。显示名为 Whole Roast Goose / 整只烧鹅、Whole Roast Chicken / 整只烧鸡、Whole Crispy Roast Pork / 整块脆皮烧肉、Whole Char Siu / 整条叉烧；zh_hk 对应原隻燒鵝、原隻燒雞、原塊脆皮燒肉、原條叉燒。

四条现有 `roasting` Recipe JSON 完全未改：原生坯 → 对应整件，1200 tick，数量 1。机器 Java、GUI、世界模型、三通道、共享燃料、存档、拆除与禁漏斗策略均未改。

## 四条新增斩件 Recipe

全部为 FD 原生 `farmersdelight:cutting`，工具条件 `c:tools/knife`，没有具体 Knife ID 或自定义交互。

| 文件（common 数据目录） | 消耗整件 | 唯一产出 |
|---|---|---|
| `recipe/cutting/roast_goose.json` | 1 `roast_goose` | 3 `roast_goose_portion` |
| `recipe/cutting/roast_chicken.json` | 1 `roast_chicken` | 3 `roast_chicken_portion` |
| `recipe/cutting/crispy_roast_pork.json` | 1 `crispy_roast_pork` | 3 `crispy_roast_pork_portion` |
| `recipe/cutting/char_siu.json` | 1 `char_siu` | 3 `char_siu_portion` |

刀具本体保留，每次正常损耗 1 耐久（可损耗刀具）；严格耗一产三，无概率/骨/羽毛/油脂/其他副产品。没有逆向合成，份装不匹配 Roasting Recipe。

## 冻结食品属性与效果

以下 Item ID 的 namespace 均为 `cantonesedelight`。四种饱和倍率均 **0.8**，效果 amplifier 均 **0（I 级）**，效果概率为 100%。

| ID / zh_cn | Nutrition | 实际 Saturation | 现有 FD Nourishment | 唯一 Vanilla 增益 |
|---|---:|---:|---|---|
| `roast_goose_portion` / 例牌烧鹅 | 6 | 9.6 | 6000 tick / 5 分钟 | Resistance I，600 tick / 30 秒 |
| `roast_chicken_portion` / 例牌烧鸡 | 5 | 8.0 | 3600 tick / 3 分钟 | Speed I，600 tick / 30 秒 |
| `crispy_roast_pork_portion` / 脆皮烧肉 | 5 | 8.0 | 3600 tick / 3 分钟 | Strength I，400 tick / 20 秒 |
| `char_siu_portion` / 叉烧 | 4 | 6.4 | 3600 tick / 3 分钟 | Haste I，900 tick / 45 秒 |

标准 FoodProperties 负责营养/饱和与指定 Vanilla 效果。小型 `RoastPortionItem` 在正常食用完成回调之后，仅在服务端通过 Holder 查找现有 `farmersdelight:nourishment`，施加对应时长；注册阶段不触碰 FD 平台类，避免加载顺序/二进制差异。没有新 Effect 注册、旧 Comfort、Regeneration、II 级或其他额外增益。

正常食用仍需饥饿；没有 always-eat 或新容器。已验证食用后只消耗 1 份，实际身上恰好存在指定的两个效果。普通生/熟鹅肉仍等于 Vanilla Chicken/Cooked Chicken 属性，原 Tag 不变。

`c:foods/cooked_meat` 保持 `replace:false`：移除四整件、加入四份装，保留 `cooked_goose_meat`。三个语言文件补齐八项名称；四个新模型引用 Vanilla 开发占位图标，没有嵌入第三方美术、修改世界模型或引入依赖。

## 增量验证结果

| 验证 | Fabric | NeoForge |
|---|---|---|
| 四整件无 FOOD、正常 use 返回 PASS、不可食且无效果 | 通过 | 通过 |
| 四份装 FoodProperties 营养/饱和、正常食用消耗 1 | 通过 | 通过 |
| 四种实际食用完成：精确 Nourishment/Vanilla 效果、时间、amplifier 0、仅两个效果 | 通过 | 通过 |
| 四条切板配方 × 当前 5 种合法刀具唯一匹配 | 通过 | 通过 |
| 每种连续切两次：严格耗一产三、刀具本体/耐久、无副产品 | 通过 | 通过 |
| 剪刀/斧/木棍拒绝；无份装到整件逆向 Recipe；份装不匹配挂炉 | 通过 | 通过 |
| 四整件移出 cooked_meat、四份装加入、普通鹅肉冻结 | 通过 | 通过 |
| 原四 Recipe 各自 1199 无结果 /1200 产 1 正确整件 | 通过 | 通过 |
| 真实联网挂炉 GUI 进度、整件输出、取出仍正常 | 通过 | 通过 |
| 实际长按食用例牌烧鹅后 Nourishment/抗性 I 网络同步 | 通过 | 通过 |
| 八项物品模型/图标、三个语言文件加载 | 通过 | 通过 |
| 正式 build、五份依赖 SHA 锁定、包泄漏/Java 21 检查 | 通过 | 通过 |

专服对四种食品逐一调用正常食用开始与 Vanilla 食用完成路径，立即断言精确数值/时长；初始 hunger 10、saturation 0，避免 Vanilla 饱和度上限截断观测。客户端另走真实长按食用，验证服务端增益包正确同步，不用直接客户端添加效果替代。

挂炉最小服务器检查使用既有服务端 ticker 跑完四条 1200 tick；GUI 联网夹具只在审计世界将起点置为 1080/1200，以缩短等待，正式 Recipe 和机器没有加速。没有重跑 Gate 2–7.1 或 Gate 8 全量套件，没有重测/改写既有 AI、燃料、卸载和重启机制。

本地证据：`.tools/gate81-evidence/`，包括 `gate81-servers.log`、双端 GUI 专服/客户端日志、Whole Output 与 Nourishment/Resistance 截图。双端客户端正常退出 0；专项服务器均有 `GATE81 AUDIT SUCCESS`。

复现（只用一次性测试世界）：

```powershell
./tools/Prepare-Gate81AuditServers.ps1
./tools/gradle21.ps1 -Pgate1Audit -Pgate81Audit :fabric:runServer :neoforge:runServer
```

联网专项专服另加 `-Pgate81ClientServer`，端口 Fabric 25595、NeoForge 25596。审计客户端使用 `Start-LocalClient.ps1 -Gate81Audit -AuditServerPort …`。审计包已从隔离客户端 mods 移出；正式包以无 audit 参数的 clean build 生成。

## 正式构建与范围检查

```powershell
./tools/gradle21.ps1 -UseSystemProxy clean build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

| 正式包 | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate8.1.jar` | `dadb3a82e96440581c2f5b72db1cef0f3f11926a6849078e9c6126457d4bc40c` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate8.1.jar` | `5a47fa3e9d8a036344142bd0d347863f582a3afcdeced0911dcec3d359add545` |

正式包无 audit/test 类、测试元数据、临时 Recipe、嵌入第三方类/JAR 或新增依赖；字节码 65。五份锁定依赖 SHA 与 Gate 8 一致。

当前 **53 Item（50 独立 +3 BlockItem）/16 Block/4 BE/1 Entity/3 Recipe Type & Serializer/2 Menu/35 Recipe**。本轮只增加 4 Item 和4 Cutting Recipe；完整 V1 manifest 为 68 独立 +7 功能 =75 Item，仍22菜。没有增加 Block、BE、Menu、Recipe Type/Serializer 或 Effect。

## 实际修改文件

- 物品：`registry/ModItems.java`、新增 `item/RoastPortionItem.java`、`gradle.properties`。
- 数据：上表四个切板 JSON；四个 `*_portion` Item Model；`en_us.json`、`zh_cn.json`、`zh_hk.json`；`data/c/tags/item/foods/cooked_meat.json`。
- 专项测试：新增 `Gate81Audit.java`、`Gate81ClientAudit.java`；`Gate1Audit.java` 与两端 Client 审计分发入口；`build.gradle`、`Prepare-Gate81AuditServers.ps1`、`Start-LocalClient.ps1` 可选开关。
- 文档：本篇、权威规格、Gate 8 validation 增补、实施计划、Survival 清单、风险/冲突记录、README。

Git diff 确认：挂炉 Block/BE/Menu/Screen/Fuel/Recipe 类、四条 roasting JSON、世界模型、Goose Entity/Spawning/掉落、普通鹅肉配方/模型/原始 Tag 文件均未修改。

新 Owner Gameplay 冲突：**无**。四种生坯仍缺后续 Grocer 调味料来源，增加斩件不代表所有 Survival 前置已闭环。停在 Gate 8.1，等待批准。
