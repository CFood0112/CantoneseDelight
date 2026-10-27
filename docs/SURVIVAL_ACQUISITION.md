# 当前 Survival 获取清单 — Gate13.1 Cookbook Formal Content

2026-10-27；对应 `0.1.0-gate13.1`。**Gate 12 CLOSED / PASS**。货架有序合成及九种正式交易已冻结，1–5级显示3/6/9/9/9条，Expert/Master无新增、无批量折扣、无买回。白醋/蚝油/虾酱以及麦芽糖/五香粉现有Grocer来源，解除既有料理/烧味的调味料获取缺口；不新增生产链。盐/酱油/腐乳保留生产并可便利购买。全部75个注册Item现在具备获取路线；获取不等于全部功能完成，Cookbook右键只读书籍现有28条正式资料，五分类8/6/4/4/6，无解锁/发现系统。本轮只校核正式资料和客户端展示、Dedicated与注册/配方计数；不改获取链或旧机器。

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
| Grocer Trade | 货架6任意木板+2木棍；新手盐/白醋/酱油，学徒蚝油/腐乳/食谱，老手麦芽糖/虾酱/五香粉；达到等级保证全部此前商品 |
| 基础加工 | 沿用 Gate 2 切板/煮锅/普通合成；逐项核对前置材料 |
| 海水 / 盐 | 海洋 biome 水源玻璃瓶取水；熔炉每瓶 1 盐 / 200 tick，FD 煮锅每瓶 2 盐 / 100 tick；两者都返空瓶 |
| 发酵 | 酱醅 + 水 → 8 酱油 / 120000 tick；豆腐 + 盐 → 4 腐乳 / 72000 tick；仅正常加载 ticking 累计 |
| 手动榨油 | 4 黄豆 / 8 南瓜种子 / 8 西瓜种子 + 1 空瓶 → 1 瓶烹调用油；黄豆另产 2 豆粕；手动把手启动，每批 100 tick |
| 自然风干 | 1 腊肠胚挂在方块底面，48000 有效晴天/非水浸服务器 tick → 1 广式腊肠；雨/雷、水浸、卸载暂停，内部阶段进度保存 |
| Goose | 主世界八类淡水岸边 biome、小群体 2–4；成年掉 1 整只生鹅及 0–2 羽毛，幼鹅无肉/羽毛；黄豆、豆粕及四种原版种子可繁殖 |
| 普通鹅肉 | 1 Raw Goose → 3 Raw Goose Meat（FD 切板 + 合法 Knife）；分割肉经熔炉/烟熏炉/营火 1:1 煮熟，无逆向整鹅配方 |

## 全部 68 个独立 Item + 7 个功能 BlockItem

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
| `raw_goose` | 有获取链 | 成年 Goose 死亡掉 1 整只处理好的生鹅；可保留供烧鹅生坯，或不可逆地切成 3 生鹅肉 |
| `raw_goose_meat` | 有获取链 | 1 整只生鹅 + Knife + FD Cutting Board → 3；鹅死亡不直接掉此物 |
| `cooked_goose_meat` | 有获取链 | 1 生鹅肉经熔炉 200 tick / 烟熏炉 100 tick / 营火 600 tick → 1；普通熟鸡肉级食物 |
| `rice_noodles` | 有获取链 | 基础加工：FD rice + water bucket → FD Cooking Pot；沿用 FD 自带米的获取 |
| `vermicelli` | 有获取链 | 基础加工：starch + water bucket → FD Cooking Pot |
| `starch` | 有获取链 | 基础加工：Vanilla potato + Knife + FD Cutting Board |
| `minced_pork` | 有获取链 | 基础加工：Vanilla porkchop → FD bacon → 2 minced_pork；不覆盖 FD |
| `soy_milk` | 有获取链 | 基础加工：soybean + water bucket + 容器槽 glass bottle → FD Cooking Pot |
| `tofu` | 有获取链 | 基础加工：soy_milk → FD Cooking Pot；返玻璃瓶 |
| `soy_sauce_mash` | 有获取链 | 黄豆 + 小麦 + 海盐，普通合成 |
| `fermented_bean_curd` | 有获取链 | 豆腐+盐→发酵坛，每批4份/3天有效tick；另Grocer学徒2绿宝石→1，maxUses10/XP5 |
| `soy_sauce` | 有获取链 | 酱醅+水→发酵坛，每批8份/5天有效tick；玻璃瓶装瓶；另Grocer新手2绿宝石→1，maxUses12/XP1 |
| `cooking_oil` | 有获取链 | 手动榨油器：4 黄豆 / 8 南瓜种子 / 8 西瓜种子 + 1 空瓶，产 1 瓶油 |
| `soybean_meal` | 有获取链 | 每次黄豆压榨产 2；65% 概率堆肥；Goose 食物/繁殖 tag 已生效 |
| `salt` | 有获取链 | 海水瓶熔炉 / FD Cooking Pot；Grocer新手1绿宝石→4，maxUses16/XP1 |
| `seawater_bottle` | 有获取链 | 空瓶对 `minecraft:is_ocean` biome 内水源取水 |
| `raw_cantonese_sausage` | 有获取链 | 肉馅 + 糖 + 盐，普通合成 |
| `cantonese_sausage` | 有获取链 | 腊肠胚挂晾 48000 有效 tick，成熟右键或破坏只掉 1 成品；未熟拆除返 1 腊肠胚并清进度 |
| `oyster_sauce` | 有获取链 | Grocer学徒2绿宝石→1，maxUses10/XP5；无新增生产链 |
| `shrimp_paste` | 有获取链 | Grocer老手3绿宝石→1，maxUses8/XP10；无新增生产链 |
| `five_spice_powder` | 有获取链 | Grocer老手2绿宝石→1，maxUses8/XP10 |
| `white_vinegar` | 有获取链 | Grocer新手1绿宝石→1，maxUses12/XP1；无新增生产链 |
| `maltose` | 有获取链 | Grocer老手2绿宝石→1，maxUses8/XP10 |
| `raw_roast_goose` | 有获取链 | 既有整鹅生坯合成；五香粉/蚝油/麦芽糖/白醋均已有Grocer来源，配方不变 |
| `raw_roast_chicken` | 有获取链 | 既有整鸡生坯合成；五香粉/蚝油/麦芽糖等已有Grocer来源，配方不变 |
| `raw_crispy_roast_pork` | 有获取链 | 既有生坯合成；五香粉/蚝油/白醋已有Grocer来源，配方不变 |
| `raw_char_siu` | 有获取链 | 既有生坯合成；五香粉/蚝油/麦芽糖已有Grocer来源，盐/酱油/腐乳保留生产，配方不变 |
| `crispy_rice` | 有获取链 | 煲仔饭取走后空手再取1个；2/0.6，实际饱和2.4，无任何效果 |
| `burnt_mess` | 有获取链 | 既有正式Wok料理继续加热至BURNT产生；厨具生存合成已在Gate11.3完成，本轮纠正旧清单遗留缺口文字，玩法未改 |
| `cantonese_cookbook` | 有获取链 | Grocer学徒6绿宝石→1，maxUses4/XP10；原ID/stack1；右键只读Screen，28条正式资料，无解锁 |
| `grocery_shelf` | 有获取链 | 唯一有序 `PPP / S S / PPP`，P=#minecraft:planks，S=stick；6任意木板+2木棍→1；Grocer唯一工作站，无储物 |
| `wok_spatula` | 有获取链 | 有序竖列铁锭/木棍/木棍，1铁+2棍→1；256耐久，每次有效翻炒请求1原版耐久 |
| `wok` | 有获取链 | 有序 `I I / IIS / III`，7铁+1棍→1；4/1/8油量、160/160烹饪、300/200窗口 |
| `beef_chow_fun` | 有获取链 | 正式Wok→1；7/0.8、Nourishment6000tick、速度I600tick |
| `shrimp_scrambled_eggs` | 有获取链 | 正式Wok→1；5/0.8、Nourishment4800tick、恢复I100tick |
| `pineapple_sweet_and_sour_pork` | 有获取链 | 正式Wok→1；7/0.8、Nourishment6000tick、力量I400tick；固定FD tomato_sauce |
| `soy_sauce_shrimp` | 有获取链 | 正式Wok→1；6/0.8、Nourishment4800tick、急迫I600tick |
| `soy_sauce_fried_noodles` | 有获取链 | 固定FD raw_pasta+onion；正式Wok→1；6/0.8、Nourishment6000tick，无Vanilla增益 |
| `ginger_scallion_beef` | 有获取链 | 正式Wok→1；6/0.8、Nourishment4800tick、力量I400tick |
| `shrimp_paste_water_spinach` | 有获取链 | 正式Wok→1；4/0.7、Nourishment3600tick，无Vanilla增益 |
| `fermented_bean_curd_water_spinach` | 有获取链 | 正式Wok→1；4/0.7、Nourishment3600tick，无Vanilla增益 |
| `fermentation_crock` | 有获取链 | 7 个原版 terracotta 按 U 形普通合成 |
| `manual_oil_press` | 有获取链 | 2 铁锭 + 1 木棍 + 5 木板 + 1 木桶，普通合成 |
| `roasting_oven` | 有获取链 | 6 砖块 + 2 铁栏杆 + 1 熔炉；GUI 三通道共享原版燃料 |
| `roast_goose` | 有获取链 | 挂炉 1200 tick → 1 整只熟制烧鹅；不可食用，须斩件 |
| `roast_chicken` | 有获取链 | 挂炉 1200 tick → 1 整只熟制烧鸡；不可食用，须斩件 |
| `crispy_roast_pork` | 有获取链 | 挂炉 1200 tick → 1 整块熟制烧肉；不可食用，须切件 |
| `char_siu` | 有获取链 | 挂炉 1200 tick → 1 整条熟制叉烧；不可食用，须切片 |
| `roast_goose_portion` | 有获取链 | 1 整只烧鹅 + FD Knife 切板 → 3；食用 6/9.6、滋养 5 分钟、抗性 I 30 秒 |
| `roast_chicken_portion` | 有获取链 | 1 整只烧鸡 + FD Knife 切板 → 3；食用 5/8.0、滋养 3 分钟、速度 I 30 秒 |
| `crispy_roast_pork_portion` | 有获取链 | 1 整块脆皮烧肉 + FD Knife 切板 → 3；食用 5/8.0、滋养 3 分钟、力量 I 20 秒 |
| `char_siu_portion` | 有获取链 | 1 整条叉烧 + FD Knife 切板 → 3；食用 4/6.4、滋养 3 分钟、急迫 I 45 秒 |
| `steamer` | 有获取链 | 有序 `BSB / B B / BSB`，B=竹子、S=线；6竹子+2线→1 |
| `steamed_sea_bass` | 有获取链 | 鲈鱼+姜+葱+酱油，800 tick；5/8.0、滋养3分钟、水下呼吸I60秒 |
| `stuffed_bell_pepper` | 有获取链 | 彩椒+猪肉馅+酱油+蚝油，700 tick；5/7.0、滋养3分钟、伤害吸收I30秒 |
| `steamed_garlic_vermicelli_shrimp` | 有获取链 | 虾+粉丝+蒜+葱+酱油+蚝油，900 tick；6/9.6、滋养3分钟、幸运I90秒 |
| `steamed_egg_custard` | 有获取链 | 鸡蛋+真实原版水瓶+盐，600 tick；4/6.4、滋养4分钟、生命恢复I10秒 |
| `clay_pot` | 有获取链 | 有序 `B B / B B / BBB`，B=minecraft:brick；7 Brick→1 |
| `sizzling_chicken_claypot` | 有获取链 | 8原料，水0，400tick，1份；6/0.8（饱和9.6）、Comfort4800tick、力量I400tick |
| `hakka_stuffed_tofu_claypot` | 有获取链 | 豆腐+肉馅+葱+盐+酱油，水0，400tick，1份；5/0.8（饱和8.0）、Comfort4800tick、抗性I400tick |
| `cantonese_sausage_claypot_rice` | 有获取链 | FD米+腊肠+酱油+糖+蚝油，水1，500tick，1份后再取1锅巴；7/0.8（饱和11.2）、Comfort6000tick、急迫I900tick |
| `fermented_bean_curd_chicken` | 有获取链 | 鸡肉+葱+姜+蒜+腐乳+酱油+糖，水0，400tick，1份；6/0.8（饱和9.6）、Comfort4800tick、抗火600tick |
| `shrimp_congee` | 有获取链 | FD米+虾+姜+葱+盐，水3，600tick，精确3份且不另要碗；每份3/0.6（饱和3.6）、Comfort2400tick、生命恢复I100tick |
| `garlic_vermicelli_shrimp_claypot` | 有获取链 | 粉丝+虾+蒜+葱+酱油+盐，水1，400tick，1份；5/0.8（饱和8.0）、Comfort4800tick、速度I600tick |

68 个独立Item+7个功能BlockItem共75项均有获取路线。当前 **75 Item /58 Recipe /20 Block /1 Profession /1 POI**。Gate12.1增加的货架合成保留；Gate13.0/13.1不新增Recipe或任何获取路线，全部58条配方不变。九条Grocer销售的priceMultiplier统一0.05；表内为基础价格，原版需求/声望/折扣和补货机制仍正常生效。无Grocer Owner TBD；Expert/Master不增加交易是V1正式范围决定。

植物/村庄世界生成只影响新 chunk/新村庄，不回填旧区域。Goose 同时进入原版新 chunk 生物生成与正常 Creature 生成名单，受原版动物数量上限、地形和水边条件约束；旧区域符合条件且有 cap 空间时也可正常生成。菠萝和海产的村民交易保持稳定兜底，六种可种植作物的交易只是随机便利来源。Gate 7 未实现 Grocer、大型炊具或 Wok 用油 Charge。
