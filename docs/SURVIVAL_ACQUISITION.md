# 当前 Survival 获取清单 — Gate 3

2026-10-26；对应 `0.1.0-gate3.1`。全部 Item 的 namespace 为 `cantonesedelight`。本表区分“拥有配方”和“配方全部原料已有生存来源”，不把两者混为一谈。

## 获取类别

| 类别 | 当前内容 |
|---|---|
| Farming | 六种食材直接种耕地；黄豆中期可收豆芽；成熟普通破坏按作物掉落处理 |
| Knife Harvest | 成熟葱、通菜，任意 `c:tools/knife`；保留植株并退 AGE 3 |
| Fruit Picking | 成熟彩椒仅空手右键；保留植株并退 AGE 4 |
| Wild Crop | 六种静态野生植物；掉对应可种植食材 |
| Village Farmland | 新生成的原版村庄农田中低概率出现黄豆、葱、蒜 |
| Farmer Trade | 菠萝学徒保证；六种可种植作物按 UUID 稳定随机，每个 Farmer 最多 2 种，不挤掉 Vanilla/FD 交易 |
| Fishing | 正常钓鱼 fish 池追加虾/海鲈鱼加权候选，不加 Bonus Pool，不替换原表 |
| Fisherman Trade | 新手虾、学徒海鲈鱼 |
| 基础加工 | 沿用 Gate 2 切板/煮锅/普通合成；逐项核对前置材料 |

## 全部 40 个已注册 Item

| Item ID | 当前 Survival 状态 | 来源或缺口 |
|---|---|---|
| `soybean` | 有获取链 | Farming：成熟整株收获；Wild Crop；Village Farmland；Farmer Trade（随机，新手） |
| `bean_sprouts` | 有获取链 | Farming：黄豆 AGE 3–4 破坏收获，植株消失 |
| `scallion` | 有获取链 | Farming：破坏/重种；Knife Harvest；Wild Crop；Village Farmland；Farmer Trade（随机，新手） |
| `ginger` | 有获取链 | Farming：成熟整株收获；Wild Crop；Farmer Trade（随机，学徒） |
| `garlic` | 有获取链 | Farming：成熟整株收获；Wild Crop；Village Farmland；Farmer Trade（随机，老手） |
| `water_spinach` | 有获取链 | Farming：破坏/重种；Knife Harvest；Wild Crop（水边）；Farmer Trade（随机，老手） |
| `bell_pepper` | 有获取链 | Farming：破坏/重种；Fruit Picking；Wild Crop；Farmer Trade（随机，专家） |
| `pineapple` | 有获取链 | Farmer Trade（学徒），不种植、无野生菠萝 |
| `shrimp` | 有获取链 | Fishing；Fisherman Trade（新手） |
| `peeled_shrimp` | 有获取链 | 基础加工：shrimp + Knife + FD Cutting Board |
| `sea_bass` | 有获取链 | Fishing；Fisherman Trade（学徒） |
| `raw_goose` | 本阶段尚未闭环 | Goose 未实现；不以鸡肉替代 |
| `rice_noodles` | 有获取链 | 基础加工：FD rice + water bucket → FD Cooking Pot；沿用 FD 自带米的获取 |
| `vermicelli` | 有获取链 | 基础加工：starch + water bucket → FD Cooking Pot |
| `starch` | 有获取链 | 基础加工：Vanilla potato + Knife + FD Cutting Board |
| `minced_pork` | 有获取链 | 基础加工：Vanilla porkchop → FD bacon → 2 minced_pork；不覆盖 FD |
| `soy_milk` | 有获取链 | 基础加工：soybean + water bucket + 容器槽 glass bottle → FD Cooking Pot |
| `tofu` | 有获取链 | 基础加工：soy_milk → FD Cooking Pot；返玻璃瓶 |
| `soy_sauce_mash` | 本阶段尚未闭环 | 配方已有，但 Salt 尚无 Survival 来源，链未闭合 |
| `fermented_bean_curd` | 本阶段尚未闭环 | 发酵坛 / Grocer 未实现 |
| `soy_sauce` | 本阶段尚未闭环 | 发酵坛 / Grocer 未实现 |
| `cooking_oil` | 本阶段尚未闭环 | Manual Oil Press 未实现 |
| `soybean_meal` | 本阶段尚未闭环 | Manual Oil Press 未实现 |
| `salt` | 本阶段尚未闭环 | Salt production / Grocer 未实现 |
| `seawater_bottle` | 本阶段尚未闭环 | 海水装瓶与制盐生命周期未实现 |
| `raw_cantonese_sausage` | 本阶段尚未闭环 | 配方已有，但 Salt 无来源，链未闭合 |
| `cantonese_sausage` | 本阶段尚未闭环 | 晾晒未实现；原料还受 Salt 获取缺口限制 |
| `oyster_sauce` | 本阶段尚未闭环 | Grocer 未实现 |
| `shrimp_paste` | 本阶段尚未闭环 | Grocer 未实现 |
| `five_spice_powder` | 本阶段尚未闭环 | Grocer 未实现 |
| `white_vinegar` | 本阶段尚未闭环 | Grocer 未实现 |
| `maltose` | 本阶段尚未闭环 | Grocer 未实现 |
| `raw_roast_goose` | 本阶段尚未闭环 | 配方已有；raw_goose、盐和多种调味料无来源 |
| `raw_roast_chicken` | 本阶段尚未闭环 | 配方已有；盐和多种调味料无来源 |
| `raw_crispy_roast_pork` | 本阶段尚未闭环 | 配方已有；盐和多种调味料无来源 |
| `raw_char_siu` | 本阶段尚未闭环 | 配方已有；盐、调味料及腐乳无来源 |
| `crispy_rice` | 本阶段尚未闭环 | Clay Pot 未实现 |
| `burnt_mess` | 本阶段尚未闭环 | Wok 生产路径未实现 |
| `cantonese_cookbook` | 本阶段尚未闭环 | Grocer 获取未实现；无 Cookbook UI |
| `wok_spatula` | 本阶段尚未闭环 | 本 Gate 未增加工具合成，仍只有基础物品 |

17 项已有直接或基础加工获取链；23 项保留为后续系统内容或因缺前置材料而未闭环。尤其 Salt 尚未实现，所以黄豆已有来源并不等于酱醅、腊肠胚和烧味生坯现在已经能在纯 Survival 完成。普通 Vanilla 材料和 FD 自带米、刀、煮锅等沿用依赖模组的既有玩法。

新世界生成只影响新 chunk/新村庄，不回填旧区域。旧世界可探索新区域；菠萝和海产的村民交易保持稳定兜底，六种可种植作物的交易只是随机便利来源。没有为了补齐本表而实现 Goose、Grocer、Salt、发酵、榨油或晾晒。
