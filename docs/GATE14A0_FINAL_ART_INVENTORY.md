# Gate 14A.0 — Final Art Asset Inventory

2026-10-28（Asia/Hong_Kong）。分支：`dev/v1-implementation`。范围：当前工作区生产资源与渲染代码，承接Gate14.0.1的RB-01修正。**本轮仅盘点，没有制作/替换任何正式美术或声音，也没有启动Gate14.1。**

## 当前Release状态

- **RB-01 Fermentation Crock：CLOSED**，保持Gate14.0.1验证结论。
- **RB-02 Final Art & Visual Assets：OPEN / Release Blocker**。Owner明确：placeholder和development-quality art不得进入V1正式发布；旧KI-01不再按非阻塞Known Issue处理。范围包括对应的开发声音及已明确缺失的必要视听反馈。
- **Gate14.1 Final Integration Regression：PAUSED**，等待该美术阻塞关闭后再由Owner批准。
- 不宣称V1 Release Ready。旧Gate的功能/资源加载PASS仍然成立，但不构成当前正式美术验收；本轮不改写历史Validation。

## 交付与统计口径

完整可读表：[ASSET_MATRIX.md](audit/gate14a0/ASSET_MATRIX.md)；完整带证据路径总表：[ASSET_MATRIX.csv](audit/gate14a0/ASSET_MATRIX.csv)。

- [75 Item逐项清单](audit/gate14a0/ITEM_ICONS.csv)：ID、中文名、模型、parent、实际纹理、分类、动作、理由。
- [20 Block / Machine逐项清单](audit/gate14a0/BLOCKS_AND_MACHINES.csv)：block model、item model、全部状态纹理、moving part、开发模型/Vanilla替代标记、所需动作。
- [统计JSON](audit/gate14a0/COUNTS.json)。生成脚本：`common/src/audit/Invoke-Gate14A0ArtInventory.ps1`，不进入正式包。

| 分类 | 数量 |
|---|---:|
| FINAL | 0 |
| PLACEHOLDER | 90 |
| NEEDS POLISH | 25 |
| REUSES VANILLA INTENTIONALLY | 7 |
| 总逻辑资产单元 | 122 |
| 其中 V1 Action = OWNER REVIEW | 6 |

**Owner Review是动作，不是第五种资产分类；6项包含在25项Needs Polish内，不能再相加。** 动作统计：KEEP7、REPLACE89、POLISH20、OWNER REVIEW6。

122项按75 Item展示面+20 Block展示面+6 Goose组件+1 Grocer服饰+9 UI组件+11声音/粒子反馈单元统计。是制作/评审工单口径，**不是122个独立文件、不是90个不同PNG，也不是90个不同游戏内容**。BlockItem及其世界模型共享同一套文件，两个展示面分别列出但可一次制作同时关闭。缺失的Wok炒制声被明确列为一个未完成反馈单元。

FINAL=0表示本次检查没有足够证据将任何本项目专属美术直接认定为满足新标准的定稿。并非原版字体等7项有意复用不能发布，也不表示代码绘制UI天然不合格；UI有可读基础，但仍待正式视觉签核。任何Owner Review尚未裁定时，不把它自动转为FINAL。

分类依据：显式placeholder路径、原Gate对开发资源的明确记录、实际PNG视觉、JSON几何/材质、渲染/声音调用以及已有真实截图。**不是因为文件存在就判FINAL。** 本轮查看已有纹理和历史截图，没有新启动客户端或运行Gameplay回归。声音依据实际SoundEvent身份及既有“临时声音”记录分类，未冒充完成全套听审。

## 1. 全部75个Item的结论

| 当前来源 | Item数 | 本轮判定 |
|---|---:|---|
| 4张明确命名placeholder的共享图 | 40 | PLACEHOLDER / REPLACE |
| 原版食物图标代理本模组食物/肉 | 28 | PLACEHOLDER / REPLACE；不是已批准的有意最终复用 |
| 七种功能BlockItem继承方块模型 | 7 | 2 PLACEHOLDER、5 NEEDS POLISH；随最终方块模型复核 |
| 合计 | 75 | 70 PLACEHOLDER、5 NEEDS POLISH |

**必须完成68个独立Item ID的正式图标表现**；不要求一定制作68张独立PNG，允许合理共享/图集，但玩家应能区分食材、瓶内物、整件烧味和份装。另七种BlockItem可以继续从正式方块模型生成图标，不强制增加七张2D图片。FoodProperties/配方/ID/堆叠规则不在美术任务中改变。

### Gate14.0所说的40个placeholder，精确名单

`placeholder_ingredient.png`，31项：

`bean_sprouts`、`bell_pepper`、`burnt_mess`、`cantonese_sausage`、`crispy_rice`、`fermented_bean_curd`、`five_spice_powder`、`garlic`、`ginger`、`minced_pork`、`peeled_shrimp`、`pineapple`、`raw_cantonese_sausage`、`raw_char_siu`、`raw_crispy_roast_pork`、`raw_goose`、`raw_roast_chicken`、`raw_roast_goose`、`rice_noodles`、`salt`、`scallion`、`sea_bass`、`shrimp`、`shrimp_paste`、`soy_sauce_mash`、`soybean`、`soybean_meal`、`starch`、`tofu`、`vermicelli`、`water_spinach`。

`placeholder_bottle.png`，7项：`cooking_oil`、`maltose`、`oyster_sauce`、`seawater_bottle`、`soy_milk`、`soy_sauce`、`white_vinegar`。

`placeholder_book.png`，1项：`cantonese_cookbook`。

`placeholder_spatula.png`，1项：`wok_spatula`。

实际画面分别是统一黄色小块、统一蓝瓶、红色矩形书、灰色铲形，未体现31种原料或7种瓶内物的身份。

### 另28个隐藏在Vanilla引用中的代理图标

| Vanilla图标 | 当前本模组Item ID | 数量 |
|---|---|---:|
| chicken | raw_goose_meat | 1 |
| cooked_chicken | cooked_goose_meat、roast_chicken、roast_chicken_portion、roast_goose、roast_goose_portion | 5 |
| cooked_porkchop | char_siu、char_siu_portion、crispy_roast_pork、crispy_roast_pork_portion | 4 |
| cooked_cod | steamed_garlic_vermicelli_shrimp、steamed_sea_bass | 2 |
| beetroot_soup | stuffed_bell_pepper | 1 |
| rabbit_stew | cantonese_sausage_claypot_rice、fermented_bean_curd_chicken、garlic_vermicelli_shrimp_claypot、hakka_stuffed_tofu_claypot、sizzling_chicken_claypot | 5 |
| mushroom_stew | beef_chow_fun、fermented_bean_curd_water_spinach、ginger_scallion_beef、pineapple_sweet_and_sour_pork、shrimp_congee、shrimp_paste_water_spinach、shrimp_scrambled_eggs、soy_sauce_fried_noodles、soy_sauce_shrimp、steamed_egg_custard | 10 |

这些引用在游戏加载上合法，但例如干炒牛河显示蘑菇汤、整只鹅和一份烧鸡显示同一熟鸡肉，属于开发代理。不能因namespace=minecraft就将其标为最终有意复用。

## 2. 20个Block与对应Item展示

完整20行及具体文件路径在BLOCKS_AND_MACHINES.csv；20个世界展示面为15 PLACEHOLDER、5 NEEDS POLISH。

| Block / 组 | Model / Texture现状 | Item model | Moving part / State | 判定与V1动作 |
|---|---|---|---|---|
| Fermentation Crock | open/sealed/ready各6-cuboid，terracotta/brown/lime_terracotta代理材质 | 继承open模型 | 盖子静态切换，无连续开盖动画要求 | NEEDS POLISH / POLISH；正式坛身、盖沿/材质与ready视觉 |
| Manual Oil Press | body4、idle/pressed6 cuboids；oak_planks/barrel_side/iron_block | 继承idle模型，库存中静态 | BER把手移动/轴伸缩已有，真实progress/duration平滑回升 | NEEDS POLISH / POLISH；几何/UV/材质定稿；保留既有动画机制 |
| Roasting Oven | 原版orientable立方体，bricks+smoker_top/front/on | 继承未点亮模型 | LIT切换smoker门面；无门玩法是冻结范围 | PLACEHOLDER / REPLACE；需可辨识挂炉外形与材质 |
| Steamer | 单14×16×14长方体；barrel_side+bamboo_mosaic | 继承同模型 | 1–3层叠放，顶部粒子已有；模型只有一个实心箱体 | PLACEHOLDER / REPLACE；正式竹蒸笼造型与表面 |
| Clay Pot | 开7/合9 cuboids，全部brown_terracotta | 继承开盖模型 | idle/锅巴后开盖，cooking/paused/ready合盖 | NEEDS POLISH / POLISH；砂煲形体、盖沿/把手与陶质细节 |
| Wok | 8 cuboids锅体/沿/把手，cauldron_side代理 | 继承同模型 | 静态；无食材renderer，世界交互保持 | NEEDS POLISH / POLISH；锅体比例/金属/把手正式化 |
| Grocery Shelf | 10 cuboids架子与简块罐子，oak/spruce木板+白/棕陶瓦 | 继承同模型 | 普通静态方块；无BE/Menu是正式设计 | NEEDS POLISH / POLISH；货架与商品摆件可读性/材质 |
| Hanging Sausage | 4个AGE模型；4-cuboid挂串换pink/red terracotta、red wool、brown terracotta，brown_wool绳 | 无独立BlockItem；胚Item负责放置且图标也占位 | 4档换色，没有连续摆动要求 | PLACEHOLDER / REPLACE；肉/脂肪/表皮/绳结及四档状态 |
| soybean_crop / scallion_crop / ginger_crop / garlic_crop / water_spinach_crop / bell_pepper_crop | 每种8张16×16开发图、8个crop父模型；同类竖茎横叶+几颗色块 | 无独立BlockItem；各食材图标另列 | AGE0–7；不改作物成长/收获规则 | 六项均PLACEHOLDER / REPLACE |
| wild_soybeans / wild_scallions / wild_ginger / wild_garlic / wild_water_spinach / wild_bell_peppers | cross父模型复用相应stage7开发图 | 无BlockItem（设计如此） | 静态野生植株 | 六项均PLACEHOLDER / REPLACE；可共享最终作物材质，但当前图不能保留 |

整个block目录有71个模型JSON：48作物阶段、6野生、4悬挂、3坛、3榨油器、2挂炉、2砂煲、1蒸笼、1炒锅、1货架。block纹理目录的48张都是六种作物开发阶段图。其余机器没有专属PNG，而是直接引用Vanilla材质。

**不是禁止木架永远使用木板材质**：合理的局部木/陶/金属复用可在最终模型审阅中保留。但当前整体被声明或呈现为开发替代，不能用“继续引用Vanilla所以算FINAL”关闭阻塞，也不为了本轮把资源替换成另一种原版贴图。

## 3. Goose与Grocer

Goose六组件清单：

- **Model：PLACEHOLDER / REPLACE。** `GooseModel`注释明确development art，8个ModelPart、简单cuboid长颈/身体/翅/脚/喙/眼；没有定稿网格与UV。
- **Texture：PLACEHOLDER / REPLACE。** 没有鹅自有纹理，使用`minecraft:textures/block/white_wool.png`，喙/脚染橙、眼染黑。不是最终鹅羽毛贴图。
- **Baby/adult：NEEDS POLISH / POLISH。** 幼体0.4、成年0.8整体缩放同一模型，幼体长颈与成体同形；需正式模型比例评审，不引入新实体/AI。
- **Locomotion：NEEDS POLISH / POLISH。** 有头部朝向与两腿正弦步态；没有专门水面划水/游泳姿态或过渡。
- **Warning/attack：NEEDS POLISH / POLISH。** 已有警告展翅摆动/攻击固定翅角和低头，可沿用状态触发，但动作表现尚为基础方案；不改仇恨/伤害/AI。
- **Sound：PLACEHOLDER / REPLACE。** 普通/受伤/死亡使用PARROT，警告用GOAT_AMBIENT，攻击用FOX_AGGRO，并调音高。这是其他动物声音代理，需正式鹅叫资源。

**Grocer服饰也必须列入**：`textures/entity/villager/profession/grocer.png`是简绿色围裙色块的开发纹理，PLACEHOLDER / REPLACE。原版村民底模/biome服饰及交易界面仍为合理原生复用，不增加新职业/实体。

## 4. UI

本轮查看Cookbook正式中文长条目截图、榨油器进度、挂炉三通道与蒸笼三层截图，并核对当前Screen代码。截图来自已通过Gate，不是本轮重新执行GUI测试；美术资源未因14.0.1改变。

| UI组件 | 现状 | 分类 | V1 Action |
|---|---|---|---|
| Cookbook纸面/书脊/边框 | 自有代码绘制双页纸，布局可读，简洁纸风；没有最终视觉签核 | NEEDS POLISH | OWNER REVIEW |
| Cookbook PaperButton/翻页/关闭 | 纯色边框+文本/×，可读但缺最终控件风格签核 | NEEDS POLISH | OWNER REVIEW |
| Oil Press面板/槽位 | 纯色填充+方槽/文字，无最终材质与主题细节 | NEEDS POLISH | POLISH |
| Oil Press进度箭头 | 代码矩形/三角+裁切，无最终像素风格签核 | NEEDS POLISH | OWNER REVIEW |
| Roasting Oven面板/槽位 | 纯色三通道面板，功能通过不等于正式风格通过 | NEEDS POLISH | POLISH |
| Roasting Oven箭头/燃料 | 三条三角箭头、燃料橙矩形 | NEEDS POLISH | POLISH |
| Steamer面板/槽位 | 动态层数纯色面板，缺最终竹/纸主题细节 | NEEDS POLISH | POLISH |
| Steamer箭头/水条 | 代码箭头+蓝长条，需统一最终视觉 | NEEDS POLISH | POLISH |
| 原版字体/tooltip/item renderer/数量 | 原生标准UI基础设施；本模组图标仍按75清单处理 | REUSES VANILLA INTENTIONALLY | KEEP |

没有专用GUI PNG并不天然是缺陷；可以继续使用代码绘制正式UI。Owner可决定当前简纸质Cookbook是否经小修即可定稿，不要求重写Screen或把原生字体全部换掉。发酵坛/砂煲/Wok不新增GUI；Grocery Shelf没有存储界面；挂炉没有门动画，这些是冻结设计而非缺失资产。

## 5. Sounds / Particles：现有与缺项

- **本项目自定义正式SoundEvent/`sounds.json`/OGG：0。自定义ParticleType/粒子纹理：0。** 当前全为Vanilla事件/粒子；这不要求V1把所有通用交互声和蒸汽粒子重做。
- 必须替换：Goose的PARROT/GOAT/FOX代理叫声（已计Goose组件，不重复计数）。
- 需要Owner听审的三项：Wok翻炒ANVIL_HIT；阶段/完成NOTE_BLOCK_PLING、EXPERIENCE_ORB_PICKUP；Grocer工作VILLAGER_WORK_LIBRARIAN。它们不自动获得最终批准，也不在本轮引入新声音。
- 可保留：采收SWEET_BERRY_BUSH_PICK_BERRIES；容器BUCKET_EMPTY/BOTTLE_EMPTY；普通投料ITEM_PICKUP；过火/烧焦FIRE_AMBIENT/FIRE_EXTINGUISH；原版CLOUD用于蒸笼塔顶和砂煲蒸汽。保留事件只说明原资源用途合理，后续不擅改玩法触发条件。
- **明确缺项：Wok炒制持续/周期滋啦声。** 规格§5.9明确要求cooking sizzling，但当前仅在投料/翻炒/状态切换播放事件声，无活动烹饪循环声。总表以PLACEHOLDER（未完成反馈单元）/POLISH列出，纳入RB-02后续视听收尾，不在本轮补。
- **Wok粒子需要Polish**：当前每次feedback发5个CLOUD/SMOKE；普通烹饪无持续轻蒸汽，OVERCOOKING仅入态烟团，长警示阶段不够持续。原版粒子可继续使用，后续只整理表现节奏，不修改160/160/300/200或阶段转换。
- 蒸笼顶部CLOUD按活跃层增加，已满足明确的顶部蒸汽方向；砂煲COOKING时CLOUD用途合理。没有定制粒子本身不是缺陷。
- Crock/Oil Press/Oven没有额外专用工作loop/完成叮声的实现，但当前冻结规格未强制它们有这套声音。本轮不把所有沉默设备自动升级为新需求；若Owner希望增加，另行明确，不能借本清单扩展Gameplay。

## 6. 所有V1前必做事项

1. **图标**：40个显式placeholder与28个Vanilla食物代理，完整ID清单见上节与75项CSV；七BlockItem随正式世界模型复核。最终应无正式Item继续指向四张`placeholder_*`图；不能只改文件名。
2. **世界方块**：重做蒸笼/挂炉代理模型；定稿其他五种厨具/工作站的形体、UV、表面与状态；六种作物48阶段图、六野生展示和悬挂腊肠4档必须脱离当前开发形象。最终野生/种植仍可合理共享最终素材，无强制新增独立种子/BlockItem。
3. **实体**：鹅模型/自有贴图/叫声与动画定稿；Grocer职业服饰替换开发纹理。
4. **UI**：三个机器面板的正式风格及提示图形打磨；Cookbook纸面/控件/榨油器箭头先Owner视觉审核，不能以旧功能PASS替代。
5. **声音/粒子**：完成Wok明确缺失的炒制声及活动/过火反馈表现，评审三项代理声音；保留合理的原版通用音/粒子，无需全面重做引擎资源。

上述都属于一个汇总阻塞RB-02，不是122个Release Blocker。每个REPLACE/POLISH/OWNER REVIEW单元需要最终资源/表现或明确的正式认可后才能关闭；不能继续以“开发图允许”放行。

## 7. 可以合理保留的Vanilla复用

当前总表明确KEEP的7个逻辑单元：原版字体/tooltip/item渲染；采收声；水/瓶/桶动作声；普通物品插入声；过火/熄火反馈声；蒸笼CLOUD；砂煲CLOUD。

另外可作为最终实现基础保留：原版Item generated/handheld、crop/cross等模型父模板、原版村民底模/通用Merchant UI、真正的原版物品（空瓶/桶/碗/种子/羽毛等）及FD物品在Book中的正常原图。这些不是本模组独有美术代理；不把基础引擎/外部真实物品逐个重复计入122行。

当前68独立Item上的原版食物图标、鹅白羊毛、挂炉smoker门脸、蒸笼barrel贴面不在这一KEEP清单。机器局部木板/金属材质是否作为最终设计保留，须随着整体模型定稿评审，不能只把素材namespace当作通过条件。

## 8. 建议制作批次（仅建议，未执行）

1. **Item Icons**：先确定统一像素密度/轮廓/容器/整件与份装语言；完成40基础图标与28肉/菜图标，减少Book/GUI全屏同图误认。七机器图标留由最终block model生成。
2. **Machines / Blocks**：七机器与BlockItem；六作物及其野生展示、腊肠四阶段。同批检查方向、盖状态、上下堆叠、破坏粒子/材质；复用榨油器已有动画计时。
3. **Goose / Villager**：正式鹅网格/UV/纹理、幼成比例/动作与声音方向；Grocer服饰。保持AI、繁殖、Domestic、掉落全部不变。
4. **UI**：先Owner看Cookbook简纸方案，再统一三个机器面板、进度/水/燃料图形。无需重做导航/Menu架构。
5. **Sounds / Polish**：鹅叫定稿录制/授权资源、三项待听审音效、Wok sizzle/粒子节奏及整套材质/音量一致性；完成视觉与听审证据后关闭RB-02。

顺序由Owner决定，也可先做一套机器/一张食物作为风格样板。未自动开始任何批次。

## 9. 证据、文件与验证边界

静态盘点：75个item model、20个blockstate、71个block model、53张本项目PNG（4共享placeholder+48作物阶段+1Grocer）、客户端Screen/Renderer/GooseModel、实际SoundEvent/粒子调用。总表带源路径，可追溯父模型纹理与各状态。

视觉复核：本轮只拼接已有图片作审计接触表`.tools/gate14a0/existing-textures-contact.png`（不属于游戏资源，不入正式包）；查看现有Gate7成年/幼体截图、Gate13.1中文Book、Gate5/8/9 GUI截图。没有下载、生成或替换正式资源；没有修改历史Validation。现有截图的功能测试结论没有被重写成最终美术通过。

完整性复核：75 Item与20 Block名单逐项对照当前Registry，无缺失/额外项；122个逻辑ID无重复，Classification与V1 Action均限制在指定枚举。全部222个现有生产assets文件逐字节SHA与Gate14.0.1正式JAR核对一致，确认本轮没有替换图标、模型、纹理或语言资源；报告证据与资产表不进入生产assets。

本轮仅新增本报告、三个CSV/Markdown/统计清单与隔离盘点脚本，更新README/实施/风险/冲突以及Gate14报告**当前状态摘要**。生产Java/资源/Recipe/平衡相对Gate14.0.1没有进一步修改；未执行构建或历史回归，因为本轮没有生产修改。Registry保持75 Item/20 Block/7 BE/1 Entity/6 Type与Serializer/3 Menu/1 Profession/1 POI/58 Recipe。

完成Gate14A.0盘点后停止；Gate14.1继续暂停，等待Owner决定制作顺序及后续批准。当前工作区含之前尚未提交的审计/修正，本轮未Commit/Push、未合并main或发布。
