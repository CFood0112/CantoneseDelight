# Gate 0 — Technical Risks / 验证登记簿

> Gate14A.0（2026-10-28）：按Owner新发布标准，旧KI-01重新分类为**RB-02 Final Art & Visual Assets / OPEN**，开发美术和代理鹅叫不能作为非阻塞问题放入V1。122逻辑资产逐项盘点：FINAL0/PLACEHOLDER90/NEEDS POLISH25/有意Vanilla复用7；Owner Review动作6包含在Needs Polish内。Wok炒制声缺项及粒子节奏也已记录，未擅自补。RB-01仍CLOSED，14.1暂停。旧Gate功能/加载通过不等于新标准下美术定稿通过；[当前清单](GATE14A0_FINAL_ART_INVENTORY.md)。

> Gate14.0.1（2026-10-28）：**RB-01 CLOSED**。广义料理分类与完整封坛匹配分离，去掉普通投料/加水候选过滤和invalid/incomplete/conflict提示；双端定向容器/错误准备退料/NBT及新JVM恢复通过。75Item/58Recipe不变，三语言各223键（仅删3个Crock旧提示）。当前确认发布阻塞0，Gate14.0的5组最终整合NEEDS TEST及其他Known Issues保留；不宣称Release Ready。见 [Gate14.0.1](GATE1401_VALIDATION.md)。下方为历史审计证据。

> Gate14.0（2026-10-28）：当前发布风险以 [总审计与Release Matrix](GATE140_RELEASE_AUDIT.md) 为准。1项确认阻塞RB-01（Crock探索候选过滤），5组最终整合NEEDS TEST；既有NV表是Gate0/后续历史快照，不代表仍有同名Owner参数待决。所有75Item已接通Survival，58Recipe/226键×3语言/资源引用/双端构建与专服数据通过；内部cooking_ingredients Tag名称及开发美术列非阻塞Known Issue建议，不在审计中修复。生产文件未修改。

> Gate13.1：正式条目按明确名单读取当前RecipeManager，custom类型直接用getter，FD tool/container/result使用既有serializer编码读取，无新匹配或执行。兼容Ingredient/Tag保持原表达，水蛋水瓶保留Potion组件；Knife/木板显示代表物并提示可用其他兼容物。Entry附source IDs，缺失source时单条停止并记录，不回退测试内容；两端数据确认28齐全。可选组短注/操作页使长说明不截断，含注原料每页4条。每端一次真实中文客户端五分类/正式条目/长页/返回与截图通过，未跑旧机器；58Recipe及注册不变。无新增依赖/网络/Menu或Owner阻塞。见 [Gate13.1](GATE131_VALIDATION.md)。下方为历史记录。

> Gate13.0：common物品仅引用Runnable，无client-only类型；两端已有ClientSetup安装Screen回调，Dedicated真实启动/使用不会触发客户端。无Menu/新增协议/服务器状态，切换持物仍可读。Recipe/机器/交易实现不改。首次实际截图发现1.21.1 Screen.render默认背景blur在正文后触发，已用该Screen的空renderBackground覆盖消除，并重跑双端最终客户端/截图，文字清晰。Scale2/3、三语言、空分类与audit-only分页/详情/数量、ESC、inventory/玩家/world不变、多人tick均通过；release排除样例。短说明为简短摘要，无长文滚动或搜索，后续正式内容应核对Recipe权威。见 [Gate13.0](GATE130_VALIDATION.md)。下方为历史记录。

> Gate12.1：只填正式SaleTerms和增加1条货架有序Recipe，不改12.0职业/POI、追加钩子、旧机器或食品。双端真实MerchantMenu输出shift-click验证九商品扣绿宝石/产物/uses/XP；重新打开保留同一MerchantOffer。蚝油10次售罄，Vanilla shouldRestock/restock恢复库存、保留需求涨价及冷却，Vanilla NBT往返保留uses/需求；未新增补货/需求/声望代码。任意11种Vanilla木板及混合木板、缺/多/错图案验证通过，75/20/58/1/1计数及正式包/pins通过。无未解决Grocer技术阻塞或Owner TBD。见 [Gate12.1](GATE121_VALIDATION.md)。下方为历史记录。

> Gate12.0：DeferredRegister共用注册POI/Profession，在SETUP仅为尚未存在的货架BlockState索引调用Vanilla绑定；已存在且一致的Loader映射保留，冲突拒绝。追加acquirable_job_site/village标签；真实无职业村民双端认领/失业通过。交易参数集中且正式为空，audit-only临时参数仅在审计源通过反射安装并finally恢复；共同getOffers钩子只处理Grocer、去重且保留stock对象，不改Farmer/Fisherman。双端build、锁定依赖、release guard通过，无阻塞12.1的API冲突。正式交易与工作站生存获取尚未获Owner冻结；不宣称调味料生存闭环。见 [Gate12.0](GATE120_VALIDATION.md)。下方为历史记录。

> Gate11.3：复用DelightFoodItem；共用注册方法仅将Vanilla effect改为可选，旧14道共用路径食品的营养/饱和/FD及Vanilla效果双端定向断言保持。全部既有Item注册声明与11.2逐字对比不变；无状态机/参数/存档/阶段配方变动。8个新食品和两条合成、74/57计数、clean build、5项依赖锁定与release无audit/第三方泄漏检查通过。无新增Wok技术阻塞或Owner TBD；五菜的未来调味料来源仍属既有Survival缺口。见 [Gate11.3](GATE113_VALIDATION.md)。下方为历史记录。

> Gate11.2：WokRuntime默认正式provider实时读取RecipeManager；Stage1 any-match允许合法共享前缀，Stage2唯一完整匹配才启动，避免提前选错菜。专用WokRecipe双无序阶段Codec/网络往返通过，两端固定raw_pasta/onion/tomato_sauce实际存在；未加第三方noodle标签。测试覆盖8道正反顺序实际生产、64组跨菜阶段组合、错阶段、注入重复Recipe安全拒绝、160/300/200边界、原版耐久和FD玻璃瓶/碗。BatchParameters仍按已有v2快照保存，两端新JVM继续正式配方通过。没有状态机重构、旧机器回归或新增依赖。见 [Gate11.2](GATE112_VALIDATION.md)。

> Gate11.1：沿用既有阶段/标记区分Stage2准备与烹饪，按服务端交互一次最多操作当前阶段，副手/旁观者/失效BE拒绝。批次参数、预留油、成品和原生remainder队列追加持久化；完成清队列后发放，拆除一次释放，余油附在唯一Wok掉落物并重放置恢复。正式参数/配方提供者缺省，不带审计值入正式包。两端中高强度Wok专项及真实新JVM多阶段重载通过，历史系统未跑全量。初次审计空手槽覆盖物品及启动期实体追踪时序问题仅修正测试夹具；最终返瓶/拆锅守恒通过。详见 [Gate11.1](GATE111_VALIDATION.md)。

> Gate11.0（2026-10-27）：Wok单独common实现，未复用/重构砂煲状态机。单一BE持有状态，无重复BlockState阶段源；两个翻炒标记与两阶段原料分界保存但不运行流程。long计时不依赖世界时间，duration0代表未定义；原料使用原生ItemStack序列化保留组件，getter返回副本，Recipe可空以支持第一阶段暂不锁定最终配方。无Container/Menu/外部库存接口或ticker。两端验证实际BlockItem放置、玩家破坏及磁盘重载；后续真实交互、批次拆除、容器返还、热源暂停和状态推进仍需各自专项验证，不以本轮存档测试替代。见 [Gate11.0](GATE110_VALIDATION.md)。

> Gate10.1（2026-10-27）：原RoastPortionItem最小通用化为DelightFoodItem，仅参数化一个既有FD效果key/时长，食用回调路径不变；旧烧味/蒸菜保持Nourishment，新砂煲菜仅Comfort。双端实际加载注册/RecipeManager后、任何世界创建前断言精确食品配置、无额外Buff、自有Recipe47和7 Brick正确/错误图案；worlds=0/ticks=0。正式clean build、五依赖SHA及包纯净检查通过；没有机器/网络/存档变更，无新依赖。没有重跑GUI、专服长流程、卸载/重启或历史全量。见 [Gate10.1](GATE101_VALIDATION.md)。

> Gate10：FoodProperties与实际存在于两端FD制品的c:foods、c:crops/grain、c:foods/dough、c:foods/pasta，加项目宽泛cooking_ingredients tag，独立于六Recipe候选。已验证胡萝卜等非Recipe食物可进、石头/钻石/工具拒绝、额外食物静默不启动。FD rice实际ID为farmersdelight:rice，未新增自有米。批次保存原输入/结果/remainder/份数/锅巴；完成先清返还队列再掉落，真实新JVM对暂停瓶装批次及READY已返瓶实体分别验证无重复。默认不实现Container或Fluid接口，复用现有热源函数，不扩大Steamer回归。新增系统其余守恒/客户端/持久化证据见 [Gate10](GATE10_VALIDATION.md)。

> Gate 9.1：沿用 Gate8.1 的消费类（源码未改）施加现有FD Nourishment；FoodProperties仅含一个100% Vanilla一级效果。双端在世界加载前断言营养/饱和、非always-eat、效果类型/amplifier/时间、共享类的Nourishment配置、无自定义Effect注册、四条Steaming指向/时间及有序合成。检查后立即退出，worlds=0/ticks=0；未重跑机器、GUI、专服长流程或历史Gate。首次探针 System.exit 触发启动期 shutdown-hook 等待，仅修正审计退出逻辑为无世界数据需保存时直接退出，未改生产代码或扩大功能验证。见 [Gate9.1](GATE91_VALIDATION.md)。

> Gate 9：NV-07 蒸笼主体部分通过双端专项。动态菜单使用 Architectury extended opening data 传 root/层数，服务端捕获 BE 身份和位置，结构变化关闭会话；progress/duration 拆半字避免 short 截断，锁定含暂停。开始复制输入并对锁定 getter 返回副本，阻止旧引用/直接容器操作绕过锁。完成把瓶桶返原输入槽；真实水瓶用本 Recipe Codec 的 `water_bottle:true` 严格区分 PotionContents，不增加 Ingredient 注册。当前配方/结果/余留物按批次快照保存，RecipeManager reload 不改已锁批次；真实 chunk unload 和新 JVM恢复通过。Owner 排除了插底/合塔，消除水主层迁移/超容量冲突。四菜食物属性和蒸笼合成保留 TBD，见 [Gate 9](GATE9_VALIDATION.md)。

> Gate 8.1：两端锁定 FD JAR 均提供现有 `farmersdelight:nourishment`。份装 Item 正常食用完成后在服务端解析该 Holder 并施加效果，避免 common 编译依赖任一 FD 平台类及注册先后问题；指定 Vanilla 效果由标准 FoodProperties 100% 应用。未注册新 Effect，未恢复 Comfort。四种食品实际食用回调的营养/饱和度、Nourishment 与指定一级增益精确 tick、仅两效果，四种斩件 × 当前五种合法刀具的唯一匹配/耗一产三/刀具耐久/无副产物，以及双端真实联网食用同步已定向验证。机器四 Recipe 与 1199/1200 输出边界不变；没有重跑旧 Gate 全量。见 [Gate 8.1](GATE81_VALIDATION.md)。

> Gate 8：挂炉燃料接口采用 Fabric FuelRegistry / NeoForge ItemStack.getBurnTime(SMELTING)，各端 stack-aware remainder；煤 1600、岩浆桶 20000，空桶留燃料槽。若未来数据包引入“可堆叠且燃烧留下不同容器”的燃料，单槽无法同时保存原燃料和容器时安全拒绝点火，不吞物。三进度及余热全 int 保存，GUI 拆高低半字避免 signed-short 截断；原版 QUICK_MOVE 会循环调用，菜单按一次实际 clicked 限一个生坯。无 Hopper 面槽或额外物品 capability。NV-13/14 仅关闭本挂炉的 GUI/守恒/实际卸载/新 JVM 项，未来系统不自动关闭。精确证据见 [Gate 8](GATE8_VALIDATION.md)。

> Gate 7 post-adjustment：五种实际合法刀具对整鹅新切板 Recipe 唯一匹配、正常耐久、耗一产三且无副产品；原烧鹅 ResultSlot 与返瓶、三种 Vanilla 烹饪、无逆向 Recipe 和整鹅死亡掉落均完成增量双端验证。公共食物 tag 采用当前 canonical singular `raw_meat/cooked_meat`（两端 API 已核对）。没有改 Goose AI 或引入新依赖，未重新执行 Gate 2–7 全量回归。

> Gate 7 更新：NV-11 的本阶段 Goose 行为、有限群仇恨/追逐、幼鹅不攻击、六食物诱食/繁殖、实际原版自然群体生成、双端水陆导航与掉落已通过定向专服验证。NV-14 的本实体年龄/冷却/domestic 新 JVM 恢复与客户端同步也通过。单一两栖导航加最小浮力/岸壁辅助解决 NeoForge 岸边停滞；没有扩展宠物、鸡蛋或通用群体框架。见 [Gate 7 验收](GATE7_VALIDATION.md)。

> Gate 6 更新：仅新增一个技术 Block 与一个整数计时 BE，不增加库存、网络包或菜单。C-02 的无 BE 假设由本轮精确计时要求替代，处理原因已先说明；天气直接读全局标志，避免屋顶/干旱 biome/天气过渡误推进。NV-14 仅关闭本风干系统的整数进度、卸载与重启部分，NV-16 腊肠 Survival 链补齐；未来机器仍需独立验证。详细证据与边界见 [Gate 6 验收](GATE6_VALIDATION.md)。

> Gate 5 更新：双产物原子结算、输入 escrow/菜单锁定（含 Vanilla Shift merge）、短整数安全的 100 tick 进度、原物品组件保存/拆机、真实区块卸载和 JVM 重启均已验证。NeoForge 实际堆肥依赖其数据映射、Screen 使用原生注册事件；两端已通过真实联网 GUI 测试。NV-05/13/14 仅关闭本系统相关部分，不自动关闭未来机器。见 [Gate 5 验收](GATE5_VALIDATION.md)。

> Gate 4（2026-10-26）：NV-04 的正式海水瓶熔炉生命周期、NV-12 的海洋取水判定、NV-13 的发酵封坛/早开/取瓶、水与容器行为，以及 NV-14 的发酵长计数/卸载/重启部分已完成验证，见 [Gate 4 验收](GATE4_VALIDATION.md)。NV-05 的本阶段玻璃瓶/水桶/FD 输入 remainder 已验证，其余大型系统容器与网络项目不自动关闭。原表保留 Gate 0 历史状态，以最新 Gate 报告为准。

> Gate 3.1：钓鱼改为同一候选池追加。Fabric 使用公开 builder API；NeoForge 在加载事件冻结前使用仅追加 entries 的窄访问适配。兼容夹具验证其他 Mod 条目/池、原权重/条件/函数保留及幂等；4000 次实际根表结算没有新增第二份水产。六种 Farmer 作物不再整体保证，Wild/Farming 主获取链不变。

> Gate 3：NV-10 六种作物及野生获取已完成双端实际验证；NV-12 的 Farmer/Fisherman 与钓鱼部分、NV-13 的通菜缺水骨粉边界已验证。Grocer/POI/海水判断、大型系统与经济闭环未自动关闭。证据见 [GATE3_VALIDATION.md](GATE3_VALIDATION.md)；当前完整获取缺口见 [Survival 来源](SURVIVAL_ACQUISITION.md)。

> Gate 2 状态见 [GATE2_VALIDATION.md](GATE2_VALIDATION.md)：40 项注册、13 条基础配方、切板数量/耐久、Cooking Pot 输入瓶/桶余留物、装瓶、满输出、普通合成满背包和饮用返瓶均按实际两端版本验证。FD meal 内部容量至少 64，不能用豆浆物品堆叠上限 16 代表它。其余系统风险仍保留；海水制盐未在本 Gate 实现。

> Gate 1 更新：下表是 Gate 0 初始状态，并非目前所有项目仍未验证。NV-01/02 的 Gate 1 基础验证已完成；NV-03/04/05/08/09/14 的部分技术问题已有运行证据。完整关闭边界、剩余问题和来源见 [GATE1_VALIDATION.md](GATE1_VALIDATION.md)。Gameplay 决策与后续系统验收没有自动关闭。

> 2026-10-26：NV-03 的 Gameplay 决定已明确，改为猪肉→FD 培根→肉馅；预检查确认两端 FD 均没有培根+刀的竞争配方。该项验收以 [定向修改记录](MINCED_PORK_AMENDMENT.md) 为准。

初审日期：2026-10-25。关联：[实施计划](IMPLEMENTATION_PLAN.md)、[规格冲突](SPEC_CONFLICTS.md)。Gate 0 初审仅有静态证据；后续 Gate 1 及 2026-10-26 定向实施的实际验证状态见顶部更新及对应报告。“源码已确认”不等于“项目运行通过”，NV-03 当前已由双端运行验收关闭。

## 风险与全部待验证项

| ID / 优先级 | NEEDS VERIFICATION 内容 | 验证方式及通过标准 | 最迟关闭阶段 |
|---|---|---|---|
| NV-01 / P0 | Java 21 toolchain、Gradle/Architectury Plugin/Loom/API/mappings/双 Loader/FD 精确制品与传递依赖 | 锁定 release 坐标、来源、hash；检查 metadata/POM；干净环境构建双 JAR，双客户端+双专服启动；修复 gitignore Wrapper/生成资源忽略问题。13.0.11 等为候选，不是已测试组合 | Gate 1 |
| NV-02 / P0 | FD 源码与所选发布 JAR 一致性、registry/serializer/tag/工具条件 | 两 Loader 运行时枚举 rice/raw_pasta/onion/tomato_sauce/stove、cooking/cutting、knife tag、heat tags；加载实际最小配方，验证网络同步和数据重载。不得假设同包名同 ABI | Gate 1 |
| NV-03 / 已关闭 | 猪肉→FD 培根→肉馅（C-01） | 两端均保留 FD 猪肉配方；培根+五种刀唯一匹配，每次消耗 1 培根产 2 肉馅，实际切板交互与缓存查找验收通过 | 2026-10-26 定向实施 |
| NV-04 / P0 | 熔炉返瓶（C-03） | 查锁定版本 AbstractFurnaceBlockEntity 及两 Loader hook；隔离测试单个/堆叠海水、满输出、漏斗、燃料耗尽、拆块、存档恢复；每消费一海水瓶准确增加盐和一空瓶，无重复结算，普通熔炼不受影响 | Gate 1 技术可行性；玩法验收复测 |
| NV-05 / P1 | 所有容器的守恒与 Cooking Pot 容器语义 | 分别验证合成、FD 输入余留物/成品容器、豆奶、酱油取瓶、水桶、油、番茄酱碗；满背包落物；取消/破坏/重入不重复；水药水 Ingredient 不能误收其他药水 | 基础加工实现前 |
| NV-06 / P1 | 晾晒无 BE 的有效时间持久化（C-02）及 chunk tick 边界（C-05） | 比较短 scheduled tick/细粒度 blockstate 与概率方案；跨雨雷、屋顶、进水、卸载、重启、/time、睡觉、randomTickSpeed 测试；保存有效进度、不补算离线、不加载邻区。若误差/架构改变需报告 | 晾晒实现前 |
| NV-07 / Gate 9 主体已关闭 | 蒸笼动态槽位、拓扑和共享资源 | 双端1/2/3层GUI、实际结构关闭、任意输入/原版快移锁、比例耗水、瓶桶/拆塔守恒、真实卸载/新JVM通过；仅顶部叠层，不支持插底/合塔。拆底储水按Owner要求丢失，不返容器。未宣称多人压力或所有第三方组合测试 | 后续可补多人压力；Food/合成仍Owner TBD |
| NV-08 / 挂炉部分已关闭 | 热源、燃料与计时等价 | Gate 8 三条挂炉通道共享每 tick 一次燃料递减、标准燃料/空桶、余热暂停已验证。未来其他炊具仍须分别检查 Stove、普通/灵魂营火和传热方块支持范围 | 各未来炊具实现前 |
| NV-09 / P1 | Recipe codec、数量匹配和数据重载 | 1.21.1 MapCodec/StreamCodec 往返；8 个炒锅两阶段每种排列、重复/缺失/多余输入、标签重叠、未完整阶段拒绝启动；已锁批次遇 /reload/删除 recipe 有明确策略 | 配方系统实现前 |
| NV-10 / 已关闭 | 作物骨粉、耕地退化与掉落 | Gate 3 两端完成六种种植/自然生长/骨粉/破坏、豆芽阶段、Knife/摘果、缺水不弹出/不耗骨粉/恢复成长、真实停服重启 AGE、六种野生自然生成及交易兜底；没有新增种子 Item | Gate 3 |
| NV-11 / Gate 7 主体已关闭 | Goose AI 和生成 | 双端状态转换、10 格非递归成年响应、幼体保护、200 tick/12 格追逐结束、创意/旁观排除、六食物繁殖与诱食、原版自然群体生成、入水/浮力/上岸、成年/幼体实际掉落通过。未声称完成大型养殖场压力或所有第三方模组组合测试 | 后续 Polish 可补大群体压力 |
| NV-12 / P1 | 交易、POI、钓鱼、海洋水判断 | 交易升阶随机抽样不能隐藏关键商品；职业分配/补货/丢工作站；双端 loot 接入不覆盖其他 mod；河湖/海岸/ocean 放置水边界；菠萝和虾鱼稳定获得 | 获取系统实现前 |
| NV-13 / P1 | 未冻结交互细节（C-04、C-06、C-07） | 明确阶段间取消、容器返还时点、锅铲耐久、封坛动作/早开、破坏回收、水迁移、粥成品碗语义、蒸水蛋水语义；记录决策并对库存守恒做状态转换验证 | 各受影响系统前 |
| NV-14 / P1 | 网络、存档与客户端隔离 | 专服加载不引用 renderer/screen；拒绝越距/旧会话/伪造数量；存档读取注册上下文与数据组件；多人并发、卸载/重启精确恢复；发酵长计数不落入短整型同步溢出 | Gate 1 架构验证及各系统验收 |
| NV-15 / P2 | 食谱、viewer 和可选菠萝 tag | 书屏完整但不解锁玩法；无主动 Wok 顺序展示插件；核查第三方 viewer 自动行为，不能保证外部 mod 永不显示 JSON；菠萝仅在确有稳定公共 1.21.1 tag 时添加，可不做 | 食谱/兼容验收 |
| NV-16 / P1 | 内容清单、附加技术注册、合成和经济闭环 | 对规格全部 IDs/counts、22 dishes 与禁止项做数据清点；所有材料有获取路径；新 sounds/components 等技术注册单列；自制酱油/腐乳优于长期购买；盐锅路线更高效、没有瓶碗循环增殖 | 每次数据审查及 V1 验收 |

## 最高风险解释

1. 仓库尚无构建基础。当前不能声称双 Loader 可用，也不能把本机 Java 25 自动等同目标 Java 21。
2. FD 两个移植分支具有不同扩展 API：NeoForge 的 remainder 方法/override map 与 Fabric 的 remainder/data map 不同；特殊 Ingredient JSON 结构也不同。需要有界平台桥接或分 Loader 数据生成。
3. 猪肉馅现采用所有者批准的二次加工链；已经排除上游培根+刀重合。后续数据包若新增同条件配方仍需重新审查，不能依赖 recipe ID 排序解决。
4. 熔炉多结果、蒸笼拓扑变更、可取消瓶装输入是物品丢失/复制高风险点。每次消费与返还需要单一服务端事务边界。
5. 长计时必须按有效运行累计。以时间戳相减、长间隔补算、跨未加载区扫描都可能违反规格。避免给发酵 72000/120000 tick 直接使用仅传输低 16 位的菜单字段。

## 本阶段实际检查及限制

- 完整阅读规格 0–26 节；盘点已跟踪/未跟踪文件、分支、源码/构建文件缺失；成功从 main 创建并切换指定分支。
- `java -version` / `javac -version` 确认 PATH 为 25.0.3；未安装或更改任何 JDK。
- `git check-ignore` 复现 Wrapper JAR 和 generated/resources 被忽略；仅记录、不修改。
- 读取固定 SHA 的两端上游版本、ModItems、猪肉切板 JSON、HeatableBlockEntity、CookingPot 容器逻辑；读取 NeoForge 配方 codec，Fabric metadata 与切板查找路径。来源见 IMPLEMENTATION_PLAN.md。
- 没有 Gradle 文件，故未执行 build/test/runClient/runServer；不声称有运行通过结果。未创建正式代码、资源或玩法配方，未进入 Gate 1。
- 审计文档是待审阅工作区文件；本轮没有额外 commit 或 push 请求，未自行提交/推送。
