# Gate 13.1 — Cookbook Formal Content

2026-10-27 · `dev/v1-implementation` · `0.1.0-gate13.1`

**Gate 13 CLOSED / PASS**。正式28条内容、三语言和必要的小幅展示适配完成，无Cookbook Owner TBD。13.0+13.1作为完整Cookbook成果提交，不合并main、不进入下一Gate。

## 五分类最终清单

| 分类 | 数量 | 固定条目顺序 |
|---|---|---|
| Wok | 8 | 干炒牛河、滑蛋虾仁、菠萝咕噜肉、豉油皇大虾、豉油皇炒面、姜葱炒牛肉、虾酱炒通菜、腐乳炒通菜 |
| Clay Pot | 6 | 啫啫鸡煲、客家酿豆腐煲、腊味煲仔饭、腐乳焖鸡、鲜虾砂锅粥、蒜蓉粉丝虾煲 |
| Steamer | 4 | 清蒸鲈鱼、酿彩椒、蒜蓉粉丝蒸虾、蒸水蛋（名称沿用实际Item三语言） |
| Roasting Oven | 4 | 烧鹅、烧鸡、脆皮烧肉、叉烧；每条整合生坯/整件/斩件，不另开份装烧制配方 |
| Ingredients & Processing | 6 | 海水制盐、食用油、酱油发酵、腐乳制作、广式腊肠制作、杂货商与调味料 |

所有排序使用显式List，不依赖HashMap遍历。两端数据检查确认重建内容后的ID顺序一致。

## 来源与展示边界

FormalCookbookContent是展示适配器，按明确白名单读取**当前已加载RecipeManager**中的指定ID，不扫描并无筛选展示58条Recipe。Wok/ClayPot/Steaming/Roasting/OilPressing/Fermenting使用现有Recipe getter；FD工具/成品/容器等通过现有Serializer Codec读取，保留原Ingredient表达。没有调用生产Recipe.matches、创建RecipeType、执行料理或复制匹配逻辑。每Entry保存source Recipe ID列表用于核对；缺失/无法读取的来源会停止该条目并报错，而不是猜测或改Gameplay。本轮两端全部28条来源正常，没有被跳过的正式条目。

CookbookContent的上下文工厂接收现有RecipeManager/Registry lookup；Screen沿用原有内容注入，仅默认数据源改为正式工厂。无额外网络同步，利用游戏原有已加载/同步Recipe；Dedicated可直接构建并核对数据，无client-only依赖。

### Wok8

| Entry ID后缀 | 实际source Recipe |
|---|---|
| `beef_chow_fun` | `wok_cooking/beef_chow_fun` |
| `shrimp_scrambled_eggs` | `wok_cooking/shrimp_scrambled_eggs` |
| `pineapple_sweet_and_sour_pork` | `wok_cooking/pineapple_sweet_and_sour_pork` |
| `soy_sauce_shrimp` | `wok_cooking/soy_sauce_shrimp` |
| `soy_sauce_fried_noodles` | `wok_cooking/soy_sauce_fried_noodles` |
| `ginger_scallion_beef` | `wok_cooking/ginger_scallion_beef` |
| `shrimp_paste_water_spinach` | `wok_cooking/shrimp_paste_water_spinach` |
| `fermented_bean_curd_water_spinach` | `wok_cooking/fermented_bean_curd_water_spinach` |

每条Stage1/Stage2 Ingredient及结果1完全来自对应Recipe；不增加油量/计时字段。统一说明真实流程：Stage1投料加热→达到时间后锅铲→Stage2投料→再次锅铲启动→完成后空手及时收取。需要油/合法热源/锅铲，继续放热源会烧焦。豉油皇炒面仍使用当前FD raw_pasta/onion/bean_sprouts，不改成通用noodle。

### Clay Pot6

直接读取六条`clay_pot_cooking/<item>`：`sizzling_chicken_claypot`、`hakka_stuffed_tofu_claypot`、`cantonese_sausage_claypot_rice`、`fermented_bean_curd_chicken`、`shrimp_congee`、`garlic_vermicelli_shrimp_claypot`。

原料、需水量和份数从现有Recipe读取。虾粥结果图标显示3份，说明空手逐份取用；其他主料理1份。锅巴只在煲仔饭条目作为额外奖励说明/图标出现，不计第7道Recipe。说明按实际机器：配齐且有热源自动开始，失热暂停，开始前LIFO，完成空手收取；需水量单列，不能误当额外普通Recipe Ingredient。

### Steamer真实4条

- `steaming/steamed_sea_bass` → `steamed_sea_bass` ×1。
- `steaming/stuffed_bell_pepper` → `stuffed_bell_pepper` ×1。
- `steaming/steamed_garlic_vermicelli_shrimp` → 同ID ×1。
- `steaming/steamed_egg_custard` → `steamed_egg_custard` ×1。

逐项读取真实Input/Result。水蛋特殊`water_bottle=true`展示具有Potions.WATER组件的水瓶，不把任意药水当水；额外说明它是原料，不代替蒸笼本身储水。公共说明水/有效热源、多层独立烹调并共用储水，没有改变Recipe条件。

### Roasting Oven真实4条

四条分别以`roasting/roast_goose`、`roast_chicken`、`crispy_roast_pork`、`char_siu`为主来源。每条还引用对应`crafting/raw_*`（叉烧为raw_char_siu）和`cutting/<whole>`。

页面依次展示现行生坯合成全部原料、挂炉生坯投入、整件结果1、FD切板+`c:tools/knife`斩件和操作说明。最终结果图标为对应`*_portion` ×3。刀具保持Tag表达，不硬编码某把刀；界面可以显示一个合法代表并提示兼容替代。整件与份装只是同一道烧味的连续步骤，分类仅4条。

### Ingredients & Processing6

| 条目 | 核对的真实链 |
|---|---|
| Salt | Ocean biome水源玻璃瓶取海水；`smelting/salt`每瓶1盐、`cooking/salt`每瓶2盐，两者返玻璃瓶；Grocer是便利渠道 |
| Cooking Oil | 三条oil_pressing：4黄豆或8南瓜种子或8西瓜种子+1空瓶→1瓶油；仅黄豆另出2豆粕；实际把手一次启动，无燃料/水 |
| Soy Sauce | `crafting/soy_sauce_mash`→1酱醅；酱醅+水发酵，120000有效tick→8份，需空瓶逐份/分批装瓶；非唯一靠Grocer |
| Fermented Bean Curd | 真实FD豆浆Recipe（含空瓶成品容器）→豆浆煮豆腐、返空瓶→豆腐+盐，无额外水，72000有效tick→4腐乳 |
| Cantonese Sausage | FD生猪肉切2培根→本模组培根切2肉馅→现有肉馅+糖+盐合成腊肠胚→实际挂晾48000有效晴天加载tick；全球雨/雷及水浸暂停、未熟拆除返原料丢进度 |
| Grocer | 货架6木板Tag+2棍；新手白醋、学徒蚝油、老手麦芽糖/虾酱/五香粉；盐/酱油/腐乳额外便利购买，原生产保留；Expert/Master不新增 |

没有增加百科类条目。豆浆/豆腐、培根/肉馅这些必需中间链嵌在获批腐乳/腊肠条目内；没有新增调味料生产、食品、Recipe或Grocer商品。

## 文档差异处理

发现旧§15.3风格示例曾写先虾酱爆香、再通菜；它与生产Wok及Gate11.2冻结阶段不同。但Gate13.0已在§15.0明确旧风格例句不是阶段资料权威；真正有效的生产JSON、§5.4及GATE112_VALIDATION三者一致。本轮没有把该例句录成配方，记录并清理其过时阶段顺序，正式条目使用通菜+蒜为Stage1、虾酱为Stage2。没有更改Gameplay，也没有重新选择玩法。**无未解决的正式权威/Recipe冲突或暂停待Owner的条目。**

## 三语言与必要展示适配

复用22道既有Item标题的三语言键；新增100个正式通用/条目/方法/组/短说明键，每语言共117个Cookbook键。en_us/zh_cn/zh_hk全部被正式Entry实际引用的键均非空。

Screen只追加可选组短注、纯操作说明页、含注组每页4原料（无注仍5），以及代表Ingredient的兼容替代提示；没有重写导航、增加搜索/解锁/网络/Menu。原始Ingredient/Tag与数量保留，图标栈复制后绘制，水瓶组件正确。文本简短，操作步骤单独分组，不挤在左页摘要区。

## 定向双端结果

| 项目 | Fabric | NeoForge |
|---|---|---|
| 28条/五分类8,6,4,4,6，固定与重复构建顺序 | PASS | PASS |
| Wok8阶段Ingredient、结果1与实际Recipe一致 | PASS | PASS |
| Clay6原料/水/份数，虾粥3，锅巴仅煲仔饭补充 | PASS | PASS |
| Steamer真实4条及水瓶Potion组件，Result1 | PASS | PASS |
| Roast真实4条，生坯/整件/斩件及3份结果、Knife Tag | PASS | PASS |
| 获批6加工链、实际数量/关键water/时间/商品层级 | PASS | PASS |
| 所有Item/Recipe来源存在、兼容Tag不折叠成单个ID | PASS | PASS |
| 三语言实际使用键完整，无空键 | PASS | PASS |
| Dedicated正常启动并构建/核对全部正式资料 | PASS | PASS |
| 每端一次真实客户端、zh_cn、五分类各至少一条正式详情 | PASS | PASS |
| 两阶段Wok、长原料分页、烧味后处理、Grocer木板Tag | PASS | PASS |
| Back/Previous/Next/ESC，实际截图无严重遮挡/越界 | PASS | PASS |
| Cookbook不消耗，配套服务器检查背包组件保持 | PASS | PASS |
| Registry不变、Recipe58，无新增Menu/BE | PASS | PASS |
| clean build、5项依赖SHA、Java21、release guard | PASS | PASS |
| 正式包117键/语言、正式内容类、58 Recipe，无audit泄漏 | PASS | PASS |

没有执行Wok/ClayPot/Steamer/Oven Gameplay套件或13.0完整缩放/三语言图形矩阵。本次只在1280×800、GUI Scale3实际渲染中文正式内容；三语言完整性由数据断言覆盖。截图中可能出现原版教程通知，它不遮挡料理原料/正文；书页本身无布局越界。

初次common编译只遇到通用Serializer的Java泛型捕获适配，改为窄范围raw Codec读取后通过；没有API/玩法变更。最终两端正式数据与客户端均首次功能执行通过，无未解决失败。

## 日志、复现与正式包

```powershell
./tools/Prepare-Gate131AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate131Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate131Audit :fabric:build :neoforge:build
```

真实客户端对应服务器另开终端：`-Pgate1Audit -Pgate131Audit -Pgate131ClientServer :fabric:runServer :neoforge:runServer`，两端按顺序READY等待客户端。用已有本地版本文件建立`.tools/gate131-client-fabric`/`gate131-client-neoforge`隔离副本，使用Start-LocalClient加`-Gate131Audit`及端口25633/25634，审计JAR副本为`.tools/gate131-<loader>-audit.jar`。不复制用户存档，不改原游戏mods，不提交第三方JAR。

证据：`.tools/gate131-data.log`、`gate131-client-servers.log`（双端FORMAL DATA /DEDICATED /CLIENT SERVER SUCCESS）；`.tools/gate131-client-*/audit-client.stdout.log`与`gate131-*-client-launch.log`（双端真实CLIENT SUCCESS/退出0）；同目录screenshots内`gate131-*-list-*.png`、`detail-*-page*.png`、`grocer-plank-tag.png`。

正式构建：

```powershell
./tools/gradle21.ps1 -UseSystemProxy clean :common:compileJava :fabric:build :neoforge:build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

日志`.tools/gate131-release-build.log`、`gate131-release-check.log`、`gate131-release-content-check.log`。

| 正式JAR | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate13.1.jar` | `8eb49041c58869d73e0222d9ce2f5c7b51bf11bbca84d1047d9ab8e44d4c8f39` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate13.1.jar` | `c227159be954afe0bcfc5ab69ca451d9fde35f33bd91770cc359bca8122c32cc` |

数量保持75 Item/20 Block/7 BE/1 Entity/6 RecipeType与Serializer/3 Menu/1 Profession/1 POI/58 Recipe。Cookbook Entry ID仅展示资料ID，不是新注册Item或Recipe。Git基线比较全部58条Recipe、Grocer及机器代码均无修改；ModItems累计差异仅13.0已批准的Book Item使用类，不改FoodProperties/Buff。

13.1新增FormalCookbookContent、Gate131Audit/ClientAudit、Prepare-Gate131AuditServers及本记录；更新展示模型/Screen小幅适配、三语言、版本、审计接线/启动工具、权威规格/README/实施/冲突/风险/Survival记录。与13.0已验收的Item/UI基础合为`feat: complete Cantonese Cookbook`提交并Push `dev/v1-implementation`；实际commit见最终回报。无Cookbook Owner TBD，完成后停止。
