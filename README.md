<div align="center">

<img src="common/src/main/resources/assets/cantonesedelight/icon.png" alt="Cantonese Delight Icon" width="128" height="128" />

# Cantonese Delight · 粤菜乐事

**把广府大排档的镬气、茶楼的蒸笼香、烧腊档的红亮烧鹅与街头煲仔饭，带进 Minecraft 1.21.1。**

*Bring authentic Cantonese wok hei, layered bamboo steamers, hanging siu mei roasting ovens, and sizzling clay pot rice to Minecraft 1.21.1.*

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square)](https://www.minecraft.net/)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20NeoForge-3B82F6?style=flat-square)](https://github.com/CFood0112/CantoneseDelight)
[![Farmer's Delight](https://img.shields.io/badge/Addon-Farmer's%20Delight-D97706?style=flat-square)](https://modrinth.com/mod/farmers-delight-refabricated)
[![JEI](https://img.shields.io/badge/Compat-JEI%20%7C%20Jade%20Optional-8B5CF6?style=flat-square)](https://www.curseforge.com/minecraft/mc-mods/jade)
[![Version](https://img.shields.io/badge/Release-v1.2.0-DC2626?style=flat-square)](CHANGELOG.md)
[![License](https://img.shields.io/badge/License-MIT-4B5563?style=flat-square)](LICENSE)

[中文介绍](#中文介绍) · [English Overview](#english-overview) · [安装与依赖](#安装与依赖) · [更新日志](CHANGELOG.md)

</div>

---

## 中文介绍

**粤菜乐事（Cantonese Delight）** 是一款面向 **Minecraft 1.21.1（Fabric / NeoForge 双端一致）** 的 **农夫乐事（Farmer's Delight）** 附属模组。它以「真实、有烟火气的厨具互动」为核心，用 6 种原创广式厨具、28 道经典粤菜、新生物「鹅」、新村民职业「杂货商」与成长型《食神食谱》，还原地道岭南饮食文化。

### 核心特色

#### 1. 六大原创广式厨具（拒绝枯燥合成表）
| 厨具 | 玩法亮点 |
| :--- | :--- |
| **铁炒锅 & 锅铲** | 置于营火或农夫乐事炉灶上方，倒油起锅（锅底油面可视化）、分段下料；食材会真实铺在锅内，听见滋滋声后挥铲翻炒并伴随抛锅动画。锅铲支持**时运**（概率炒出双份菜）与**火焰附加**（无炉灶自带镬气）等特色附魔。 |
| **瓦罉砂煲** | 纯世界交互、无 GUI，支持四向朝向与红石比较器输出。按类投料、明火焖煮，出锅支持多份盛取，赋予农夫乐事 *Comfort* 与特色增益。 |
| **竹制蒸笼** | **单格 1–3 层叠加**：手持蒸笼右键顶面即可原地加层（最多 3 层），底层共享注水槽，每层独立蒸汽计时，内置侧边菜谱栏与一键自动填料。 |
| **双格烧腊挂炉** | 两格高砖炉结构，内置 3 条独立铁钩炉道；挂入生胚后可在世界中直观看到烤制过程。整只烧味出炉后需在农夫乐事砧板上用厨刀斩件成 3 份例牌享用。 |
| **瓦缸发酵坛** | 纯世界交互，投入原料封坛静候，自然酿造**广式酱油**与**腐乳**。 |
| **手动榨油器** | 投入黄豆、南瓜种子或西瓜种子与空瓶，按下压柄批量压榨**食用油**（黄豆还附产可喂鹅的**豆粕**）。 |

#### 2. 28 道地道广府名菜

![二十八道岭南名菜](docs/screenshots/28_cantonese_dishes_showcase.png)

- **猛火小炒（9 道）**：干炒牛河、滑蛋虾仁、菠萝咕噜肉、豉油皇大虾、豉油皇炒面、姜葱炒牛肉、虾酱炒通菜、腐乳炒通菜、清炒芥兰
- **暖胃砂煲（6 道）**：啫啫鸡煲、客家酿豆腐煲、腊味煲仔饭、腐乳焖鸡煲、鲜虾粥、蒜蓉粉丝虾煲
- **清鲜蒸点（4 道）**：清蒸海鲈鱼、酿甜椒、蒜蓉粉丝蒸虾、嫩滑蒸水蛋
- **明炉烧味 & 碟头饭（9 道）**：广式烧鹅、脆皮烧鸡、脆皮烧肉、蜜汁叉烧（整件 + 斩件例牌），以及**烧鹅饭、脆皮烧肉饭、烧鸡饭、黯然销魂饭、烧味双拼饭**（6 种组合完整继承双份增益）

#### 3. 生态、农产与市井烟火
- **七种岭南风味作物**：黄豆（嫩采得豆芽、熟采得黄豆）、葱、姜、蒜、空心菜、甜椒、**芥兰**。
- **赶海与制盐**：海边取海水瓶经熔炉或煮锅熬盐；河海垂钓新增**虾**与**海鲈鱼**。
- **新生物「鹅」与鹅蛋**：栖息于河岸与沼泽，会预警、护幼、协防、啄食残料并产下可投掷/可烹饪的**鹅蛋**（支持煎蛋、蒸水蛋等）。
- **悬挂腊肠**：将腊肠生胚悬于屋檐或方块底面自然风干熟成（遇雨或浸水暂停）。
- **新村民职业「杂货商」**：以 4 向**杂货架**为工作站，供应基础广式调味料、《残破的食谱》与泛黄食谱残页（探险宝箱亦有低概率产出残页）。

#### 4. 《食神食谱》、便签 HUD 与推荐联动
- **渐进式学菜与自由探索**：不锁配方，既可通过杂货商与探险收集「泛黄食谱残页」研读，也能照着口诀亲手做菜自动领悟；学齐名菜后《残破的食谱》自动蜕变为附魔金辉《食神食谱》并解锁个人**厨艺记录**页。
- **食谱便签钉选 HUD**：在详情页固定便签，游戏内及容器界面左上角悬浮岭南宣纸清单并实时标绿勾 `✓`，彻底告别做菜中途反复翻书。
- **重构的 22 节点独立进度页**：按厨具与成长路线排布，内含趣味彩蛋与双终极挑战。
- **完整三语 & 强烈推荐搭配 Jade / JEI**：内置 `zh_cn` / `zh_hk` / `en_us` 完整词条；安装 **Jade** 可直接准星查看全部 7 类设备（6 大厨具与悬挂腊肠）的实时进度、油量/水量与状态，安装 **JEI** 自动展示全部厨具配方（未安装均零报错独立运行）。

---

### 游戏截图（Showcase）

| 岭南粤菜院落与鹅塘农田 | 炒锅、砂煲、1–3 层蒸笼与烧腊挂炉 |
| :---: | :---: |
| ![岭南粤菜院落](docs/screenshots/01_courtyard_overview.png) | ![炒锅砂煲蒸笼与挂炉](docs/screenshots/02_wok_claypot_steamer.png) |

| 发酵坛三态、手动榨油器与杂货商 | 《食神食谱》界面 |
| :---: | :---: |
| ![发酵坛与杂货商](docs/screenshots/03_fermentation_crock_grocer.png) | ![食神食谱界面](docs/screenshots/04_cookbook_ui.png) |

---

### 安装与依赖

请前往 [Releases](https://github.com/CFood0112/CantoneseDelight/releases) 下载对应加载器的 `cantonesedelight-<loader>-1.2.0.jar` 并放入 `.minecraft/mods` 目录：

| 加载器 | Minecraft | 前置依赖（必需） | 推荐搭配（可选） |
| :--- | :--- | :--- | :--- |
| **Fabric** | `1.21.1` | Fabric Loader `>=0.20.1` · Fabric API `>=0.116.17+1.21.1` · Architectury API `>=13.0.11` · **Farmer's Delight Refabricated** (`>=1.21.1-3.3.6`) | **Jade** (`1.21.1`) · **JEI** (`1.21.1`) |
| **NeoForge** | `1.21.1` | NeoForge `>=21.1.265` · Architectury API `>=13.0.11` · **Farmer's Delight** (`>=1.3.4`) | **Jade** (`1.21.1`) · **JEI** (`1.21.1`) |

---

## English Overview

**Cantonese Delight** is a **Farmer's Delight** addon for **Minecraft 1.21.1** (dual-loader parity across **Fabric** and **NeoForge**). It brings the lively craft of Cantonese cuisine into Minecraft with tactile, world-interactive cookware rather than plain crafting grids:

- **6 Signature Kitchen Appliances**:
  - **Wok & Spatula**: Oil the wok over heat, add ingredients in two stages, watch them toss in the pan when you stir-fry, and plate right on time.
  - **Clay Pot**: GUI-free simmering for rich, multi-serving Cantonese pot dishes.
  - **1–3 Layer Single-Block Steamer**: Stack up to 3 bamboo tiers inside a single block space with a shared bottom water reservoir.
  - **Two-Block Roasting Oven**: 3 visible hanging iron hooks for roasting whole Siu Mei meats, ready to carve on a Farmer's Delight cutting board.
  - **Fermentation Crock & Manual Oil Press**: Brew soy sauce and fermented bean curd, or press cooking oil from soybeans and seeds.
- **28 Classic Cantonese Dishes**: Stir-fries (Beef Chow Fun, Pineapple Sweet & Sour Pork, Stir-Fried Chinese Kale, etc.), Clay Pot Rice & Braises, Steamed Sea Bass & Egg Custard, Siu Mei roasts, plus 5 Cantonese Siu Mei Rice Bowls (including *Sorrowful Soul Rice* and dynamic dual-buff *Double Siu Mei Rice*).
- **Living Ingredients**: 7 crops (soybeans/sprouts, scallion, ginger, garlic, water spinach, bell pepper, Chinese kale), sea-salt evaporation, shrimp & sea bass fishing, hanging air-dried Cantonese sausages, protective **Geese & Goose Eggs**, and the **Grocer** villager.
- **Progressive Cookbook, Pinned HUD, Advancements & Optional Jade / JEI**: Progress from a *Tattered Cookbook* via torn pages or hands-on cooking into the enchanted *God of Cookery's Cookbook* with personal culinary stats and a compact pinned-recipe HUD. Full optional **Jade** and **JEI** integrations work cleanly on both Fabric and NeoForge.
- **Languages**: `en_us`, `zh_cn`, and `zh_hk`.

---

## 许可协议 · License

本项目采用 [MIT License](LICENSE) 开源协议；欢迎自由收录至整合包、二次开发或提交 PR。音效素材来源与署名详见 `common/src/main/resources/assets/cantonesedelight/sounds/credits.txt`。

---

<details>
<summary><strong>开发者构建指南（点击展开）</strong></summary>

### 环境要求与生产构建
- **JDK**: Java 21（构建验证使用 Amazon Corretto `21.0.5`）
- **架构**: Architectury `13.0.11` · Fabric (`0.20.1` / API `0.116.17+1.21.1`) · NeoForge (`21.1.265`) · Gradle `9.5.0`
- **构建产物（分发时请排除 `-dev` 与 `-sources`）**:
  - `fabric/build/libs/cantonesedelight-fabric-1.2.0.jar`
  - `neoforge/build/libs/cantonesedelight-neoforge-1.2.0.jar`

```bash
# 设置 JAVA_HOME 指向 JDK 21 后执行严格生产构建
./gradlew clean :fabric:build :neoforge:build --warning-mode all --console=plain
```

</details>
