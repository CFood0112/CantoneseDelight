# Gate 2 — 基础注册与加工验收

日期：2026-10-26。分支：`dev/v1-implementation`。版本：`0.1.0-gate2`。按所有者批准范围完成基础内容；没有进入 Gate 3。

## 实际完成范围

- 40 个基础 Item，完整列表与当前属性见 [Item Manifest](GATE2_ITEM_MANIFEST.md)。22 道正式菜肴和功能 BlockItem 不在本 Gate 注册。
- 13 条正式配方：3 条 Cutting Board、4 条 FD Cooking Pot、6 条普通无序合成。
- `en_us`、`zh_cn`、`zh_hk` 全部 40 项名称；40 个模型、4 张共享 16×16 占位图；原版 Ingredients 创造模式分类可取物品。海鲈鱼加入 `c:foods/raw_fishes`；本模组瓶装原料 tag 明确列出 7 项。
- 豆浆有实际饮用与安全返瓶；一坨黑糊糊有低营养、100 tick Hunger 和 1 点伤害的初始属性。食谱书只有物品，没有 UI；锅铲只有基础物品与耐久初值，没有炒锅交互或专用战斗逻辑。
- 四种烧味生坯和腊肠胚不可食用。未来生产系统所需物品只先注册，不补造获取路线。

## 可实际使用的配方

全部 namespace 未写出时为 `cantonesedelight`。除培根加工产 2 肉馅外，以下每批初始产量均为 1。

| 加工方式 | 输入 | 输出 | 容器/工具 |
|---|---|---|---|
| Cutting Board | `minecraft:potato` | `starch` | `c:tools/knife`，每次扣 1 耐久 |
| Cutting Board | `shrimp` | `peeled_shrimp` | 同上 |
| Cutting Board | `farmersdelight:bacon` | 2 × `minced_pork` | 同上；FD 原猪肉→培根配方保留 |
| FD Cooking Pot | `starch` + `minecraft:water_bucket` | `vermicelli` | 返回空桶 |
| FD Cooking Pot | `farmersdelight:rice` + `minecraft:water_bucket` | `rice_noodles` | 返回空桶 |
| FD Cooking Pot | `soybean` + `minecraft:water_bucket` | `soy_milk` | 返回空桶；FD 容器槽需 1 玻璃瓶装盛 |
| FD Cooking Pot | `soy_milk` | `tofu` | 原料的玻璃瓶以 FD 原生方式落出 |
| 普通无序合成 | `soybean` + `minecraft:wheat` + `salt` | `soy_sauce_mash` | 无额外容器 |
| 普通无序合成 | `minced_pork` + `minecraft:sugar` + `salt` | `raw_cantonese_sausage` | 无额外容器 |
| 普通无序合成 | `raw_goose` + `five_spice_powder` + `minecraft:sugar` + `salt` + `soy_sauce` + `oyster_sauce` + `maltose` + `white_vinegar` | `raw_roast_goose` | 返回 4 玻璃瓶 |
| 普通无序合成 | `minecraft:chicken` + `five_spice_powder` + `minecraft:sugar` + `salt` + `soy_sauce` + `oyster_sauce` + `maltose` | `raw_roast_chicken` | 返回 3 玻璃瓶 |
| 普通无序合成 | `minecraft:porkchop` + `five_spice_powder` + `minecraft:sugar` + `salt` + `soy_sauce` + `oyster_sauce` + `white_vinegar` | `raw_crispy_roast_pork` | 返回 3 玻璃瓶 |
| 普通无序合成 | `minecraft:porkchop` + `five_spice_powder` + `minecraft:sugar` + `salt` + `soy_sauce` + `oyster_sauce` + `fermented_bean_curd` + `maltose` | `raw_char_siu` | 返回 3 玻璃瓶 |

煮锅需要 FD 热源；本 Gate 直接复用 FD 原交互与槽位，初始每批 200 tick、0.1 XP。没有加入凝固剂。Water 采用水桶，以避免仅按 potion ID 匹配而误收其他药水；没有添加水槽或修改 FD 行为。数值仍属于规格允许调整的平衡参数。

## 两端实际运行结果

| 验收 | Fabric | NeoForge |
|---|---|---|
| 干净构建正式 JAR | 通过 | 通过 |
| Client 启动至标题画面、资源加载完成 | 通过，退出码 0 | 通过，退出码 0 |
| 40 项 baked model / 纹理 / 语言 key | 通过 | 通过 |
| Dedicated Server 启动并完成审计 | 通过，退出码 0 | 通过，退出码 0 |
| 正式 40 Item / 13 Recipe 加载 | 通过 | 通过 |
| 三种切板实际加工及完整猪肉链 | 通过 | 通过 |
| 四种 Cooking Pot 实际加工 | 通过 | 通过 |
| 六种普通合成和冻结配料检查 | 通过 | 通过 |
| 数量、容器、Knife 耐久边界 | 通过 | 通过 |
| 已锁定依赖的 SHA-256 | 通过 | 通过 |
| 正式包无 audit / 第三方类打包、Java 21 字节码 | 通过 | 通过 |

预检查在加入淀粉/虾仁配方前先运行：两端实际 RecipeManager 对马铃薯、虾、FD 培根 × 5 种已加载 FD 刀逐项搜索，没有上游竞争配方。正式加入后，再检查切板唯一匹配、四条煮锅配料唯一匹配和六条 crafting 唯一匹配；没有覆盖 `farmersdelight` 数据。没有 Cleaver、Shift 选择或配方排序补丁。

实际验收调用 FD Cutting Board Block Entity（含原交互、缓存查找）、Cooking Pot Block Entity ticker、Vanilla RecipeManager 与 ResultSlot，不只是解析 JSON。客户端使用所有者现有 Fabric / NeoForge 安装和第三方 JAR；临时注入的自有审计 JAR 已移出 mods。没有复制/提交第三方运行环境。

运行时日志标记：两端均有 `GATE2 PREFLIGHT SUCCESS`、`GATE2 CONTENT AUDIT SUCCESS`；客户端均有 `GATE2 CLIENT RESOURCES SUCCESS ... items=40` 及标题成功标记。最终服务器运行约 01:01，客户端约 01:03（香港时间）。本机完整日志与审计 JAR 保留在被忽略的 `.tools/gate2-evidence/`，不提交游戏日志。

## 守恒与边界证据

- 三种切板加工都测试堆叠 2 份、错误工具拒绝、满背包落物、每次只消耗 1 份；铁刀保留且恰扣 2 耐久。原猪肉仍产 2 培根，2 培根产 4 肉馅。
- 无玻璃瓶时，豆浆停在 FD meal 缓冲，不生成瓶装成品；提供 1 瓶只装出 1 份。豆腐输入恰返 1 个玻璃瓶。
- 四条煮锅配方都验证 meal 与输出同时满时不消耗输入、不返多余容器；释放恰好一份容量后只消费一次。豆浆输出堵塞时不会提前扣空瓶，恢复后只按可用空瓶数转移成品。
- FD 内部 meal 容量为 `max(64, item max stack)`，与豆浆成品堆叠 16 不同。测试按实际容量执行，未修改上游逻辑。
- 六种普通合成分别测试原料堆叠 1 / 2、玩家背包全满：真实 ResultSlot 将空瓶留在空出的格子，或安全落出；总返瓶数等于消耗的瓶装调料数。缺少冻结配料不能合成。
- 豆浆饮用覆盖堆叠 1 / 2 × 背包空 / 满；只消费一份、只返一瓶，满背包可安全掉落。创造模式不消耗、不净产空瓶。饮用余留物与 crafting remainder 分开处理，避免双重返瓶。
- 锁定 FD 番茄酱的容器确为 Bowl；另用仅存内存的煮锅技术配方验证两份番茄酱确返两碗，随后恢复原 RecipeManager。这个糖产物夹具不在正式资源中。

这些测试覆盖本 Gate 的基础流程，不代表未来菜单的多人并发、自动化、取消/拆块和全部大型系统已验收。未进行长时间人工游玩或资源包兼容性保证；客户端本轮检查到标题及资源烘焙完成，服务端实际加工由隔离运行审计完成。

## 版本与风险状态

Java 21（本机 Corretto 21.0.5）、Gradle 9.5.0、Architectury Plugin 3.5.170 / Loom 1.17.493 / API 13.0.11、Minecraft 1.21.1 + Mojang mappings、Fabric Loader 0.20.1 / API 0.116.17+1.21.1、NeoForge 21.1.265。FD Fabric 1.21.1-3.3.6+refabricated（`wbVXT4Ua`）；FD NeoForge 1.3.4（`XTVZDOol`）。依赖版本和原始制品没有变化；来源与完整 hash 仍见 [Gate 1](GATE1_VALIDATION.md)。

- NV-03 保持关闭，并再次验证培根链。
- NV-05：本 Gate 的合成、饮用、煮锅输入余留物/输出容器和满槽边界已验证；未来炒锅、发酵、榨油器等尚未实现，不能整体宣称全部容器风险关闭。
- NV-09：13 条 JSON 的两端实际加载与基本匹配已验证；大型自定义 recipe codec、复杂状态机与锁定批次重载策略仍留后续。
- NV-16：40 个基础 Item、冻结生坯合成、资源 ID 对账完成；自然获取、交易、经济闭环与 22 道菜留后续。
- 新增注意点：FD 内部 meal 堆叠容量与普通 Item 不同；未来不能据成品堆叠量推算锅内上限。安装额外 datapack 或更换 FD 版本后，必须重新检查同条件配方冲突。
- 没有新增需要改玩法的冲突。未实现炒锅/砂煲/挂炉/蒸笼/发酵坛/榨油器/晾晒/作物/Worldgen/鹅/杂货商/交易/Cookbook UI/22 菜肴新厨具配方/Viewer integration。海水制盐及自然获取也没有在本 Gate 顺带实现。

## 复现与交付

```powershell
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate2Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit build
# 用 tools/Start-LocalClient.ps1 在两个现有安装测试审计包，随后移走注入的自有 JAR。
./tools/gradle21.ps1 -UseSystemProxy clean build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

复用 Gate 1 的隔离审计开关和 EULA 测试环境；审计构建不能分发。正式 JAR：

- Fabric：`fabric/build/libs/cantonesedelight-fabric-0.1.0-gate2.jar`；SHA-256 `f81a94abea3633b7ccb1378ae2d3af53565adf8d0104d97f65e734740754113e`。
- NeoForge：`neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate2.jar`；SHA-256 `a5365b15f7f598ead7e778cb6dde2e890945792c7aaeb48ccf4a1573d8b628b4`。

本阶段修改：common Item 注册与两个最小 Item 行为类、语言/模型/纹理/13 条配方及 tags、隔离双端测试与客户端资源检查、版本号和正式包检查工具、占位纹理生成工具、README/权威规格/计划/风险/冲突记录及本验收与 Item 清单。基础培根配方沿用此前获批实现。

Git 提交使用 `feat: add Gate 2 items and basic processing`，推送目标仅为 `origin/dev/v1-implementation`，不合并 main。提交 SHA 与推送最终结果以本轮交付回复及 Git 日志为准。

Gate 2 完成后停止；Gate 3 范围需由所有者另行批准。
