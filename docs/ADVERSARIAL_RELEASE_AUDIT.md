# V1 Adversarial Release Audit — 2026-10-28

范围：当前工作区（包括尚未提交的 Gate14.0.1），不是旧发布 JAR。只读静态审查；未执行本轮双端专服、多人客户端、崩溃注入或新世界通关。历史 PASS 是历史证据，不是本轮测试结果。没有修改生产代码、资源、Recipe 或 Gate 状态。

## Confirmed Bugs

### ARA-01 — 同时长配方替换继承旧烧制进度

- Severity：MEDIUM；数据包变更触发，不是已证明的默认生存复制，不列 RELEASE BLOCKER。
- Affected system：Roasting Oven，两 Loader 共享实现。
- Exact condition：某 lane 已有非零进度；管理员替换该输入匹配的 roasting 配方，保持 cooking_time 相同但改变 result，然后 reload 或保存停服后以新数据包启动。
- Expected：已有加工不得静默成为另一产物的部分完成加工；应冻结该批结果，或者明确使变更后的配方重新计时。
- Actual：旧 progress 保留，剩余 tick 完成新 result。保存前合法，恢复后仍合法，但最终产物改变。
- Root cause：`RoastingOvenBlockEntity.java:53–64` 每 tick 查询 live Recipe，仅在 cookingTime 不同时重置；`saveAdditional:95` 只保存库存、进度、时长及燃料，没有配方身份或结果。
- Reproduction path：原 roast_goose 配方运行 1199/1200 tick，撤热或停服；同 ID 配方 result 改为 char_siu、时长仍为1200；重载后供热一次，得到 char_siu。也可先删除配方使加工暂停，再加入同时间新结果。此路径为代码推演，本轮未实际启动服务器复现。
- Suggested minimal fix：为 lane 保存加工身份及结果快照；或保存配方语义指纹，改变时重置进度。只存 Recipe ID 不足以识别同 ID 内容替换。修复前需明确烧味炉的数据包迁移政策。

## High-Risk Suspicions

1. **无界准备库存的资源耗尽（HIGH 风险候选，未证明崩服）**：Wok 与 Crock 每次投入都追加独立 ItemStack，保存逐项序列化；炒锅每个有热 tick 还复制原料列表。Owner 明确炒锅无容量上限，不能把容量设计本身判成违规。最小验证：隔离存档分档投入大量带组件材料，测 tick、save、重新进入区块和拆除耗时；不得直接在正式世界做压力测试。实际失效阈值和是否构成可用拒绝服务路径尚未确认。
2. **旧菜单及快速包交错（HIGH 风险候选）**：蒸笼主动验证 topology 和 BE 身份；油压/烧味炉主要依赖 Container.stillValidBlockEntity 与原版网络调度。最小验证：双客户端同时 Shift/热键交换/拖拽；另一人拆块并同位置重放；在移除前后发送已有菜单点击，核对玩家、掉落实体、机器三者总量。本轮没有证据证明可利用 stale session。
3. **异常/缺字段存档（MEDIUM）**：ClayPot 的 READY + Servings=0 会在领取后递减到负数，无法由 ==0 退出；Crock SEALED 缺 Result 可完成为空；OilPress Processing 缺 escrow/result 缺少联合校验。这些能由损坏或手工 NBT 构造，但未找到当前合法生产状态自然保存成这些组合的路径，所以不冒充自然生存漏洞。最小验证：删除单字段加载，确认应拒绝、隔离还是安全恢复，特别禁止凭默认值补产物。
4. **掉落 fallback 的环境损失（MEDIUM）**：Wok 的相邻落物位置只检查空方块，没有 ClayPot 那样排除下方热源；四周受阻时也会退回热列。最小验证：满背包领取及含瓶配方完成，周围分别设置营火/火/熔岩与堵塞，观察实体实际运动及最终数量。代码证明选点保护不同，尚未证明特定布局必然烧毁。
5. **钓鱼 Loader 条件差异（MEDIUM，兼容范围）**：Fabric 修改仅 source.isBuiltin；NeoForge 事件实现无同等显式筛选，并在找不到 cod/salmon pool 时抛异常。最终行为还取决于锁定 NeoForge 事件是否派发数据包覆盖表，不能单凭源码条件差异判为已复现 drift。最小验证：分别覆盖鱼表为保留/删除 cod+salmon 的表，双端 reload 后比对表与错误处理。

## False Alarms / Verified Safe

以下是代码路径结论，不是本轮多人实测 PASS。

| BE | 逆向检查与结果 |
|---|---|
| Fermentation Crock | OPEN 错料/多料不启动；空手封坛唯一完整匹配；SEALED 保存结果与剩余时间，reload 不再匹配；提前开坛清结果并返原料，水保留；READY 酱油每份扣自备瓶，拆坛不凭空返瓶装液体。第 N 次有效 tick 结束 N tick 批次。 |
| Manual Oil Press | 启动前验证两个输出容量，然后 escrow 原料/瓶；两个输出同时可容纳才结算；未完成拆除返 escrow，完成拆除只返库存。100 tick 无额外第101 tick。种子配方不需要空豆粕槽。 |
| Roasting Oven | 三 lane 共耗一个 burn tick；无有效加工保留余热；取出原料清进度；输出槽禁止投入、每槽一件。数据重载例外见 ARA-01。 |
| Steamer | 底层唯一 ticker 分配水；开始锁原料并断开旧引用；锁定 getItem 返回副本；输出/余留物快照完成时一次替换。拆层返原料而非快照输出；菜单固定拓扑，身份变化使会话失效。 |
| Clay Pot | IDLE→COOKING/PAUSED→READY→可选锅巴；8件上限；启动时扣水但保留原料用于中断恢复；完成先清余留物队列，剩余粥份/锅巴单独持久化。拆锅不退已耗水，符合当前资源语义，不是自动退款漏洞。 |
| Wok | Stage1 满160等待，Stage2准备不计时；第二次有效锅铲才锁定菜品；重复/过早翻炒不扣耐久；DONE清原料及预留油，领取先 reset；拆除用 contentsReleased 防重复，未完成油跟随掉落锅，不凭空产满油瓶。 |
| Hanging Sausage | 48000计数夹紧，16000/32000/48000映射年龄；雨雷/浸水暂停；无离线补时。正常保存的 AGE 与计数能恢复，手工修改不一致字段不等于自然存档漏洞。 |

两玩家的普通服务器操作是依次执行的事件，不能把同 tick 等同并行写内存。已读领取路径会在同一次调用内减少库存或清批次，未发现普通顺序 A领取→B领取能双发同一份。领取→拆除与拆除→重新查 BE 的正常路径同理；实际 packet 拦截边界仍待上面的最小多人验证。

满背包 give 使用 Inventory.add 后的剩余堆栈掉落，未发现把已部分加入的原始全量再掉一次。正常停服/卸载不同于进程突然终止；本轮不宣称玩家存档、区块与实体存档有跨文件事务性。

### Recipe / snapshot 边界

六种 serializer 共用 registry-aware codec 网络路径。Oil 原料计数1..64、time1..32767；Clay 原料1..8、水0..3、份1..64且单份结果；Steaming 原料1..6、结果1；Roasting 结果1；生产时间都为正。生产数据未见0/负数/超容量输出。

- 发酵在封坛、榨油在启动、蒸笼/砂锅在开工后使用持久化结果快照。
- Wok Stage1冻结时间/油参数，Stage2确认前使用 live 配方；因为牛肉等 Stage1 同时属于多个菜品，Stage1不能固定唯一最终菜谱。这符合当前正式规格，不能当作 snapshot 遗漏。Stage2开始后结果/余留物冻结。
- 烧味炉保持 live，存在 ARA-01；不能把其他机器已有 snapshot 测试推广到烧味炉。
- Cookbook 从已加载指定配方生成展示，但文案包含固定正式玩法；不保证任意第三方修改份数/容器后所有 prose 自适应。水蛋的严格水瓶 predicate 与普通 Ingredient 展示应分开理解。

### Cross-system / Survival 逻辑复核

关键机器材料均来自 Vanilla 木石、铁、陶土/砖、竹线；没有必须先烹饪才能制造厨具的循环。Grocer 的货架只需木板/木棍；新手交易可用原版绿宝石推进，学徒/老手库存提供正式调味料，不依赖先做成品菜。12/16等使用次数是补货库存而非永久世界资源上限。

黄豆→油/豆浆→豆腐→腐乳与酱醅→酱油存在独立输入；盐有海水加热与交易路线；土豆→淀粉→粉丝、FD米→河粉；猪肉→FD培根→肉馅→腊肠不依赖腊肠菜。鹅的整鹅烧味与切成普通鹅肉是两条消费分支，不能同时使用同一整鹅；整烧味再切3份，没有反向配方。虾/鲈鱼存在 Fisherman 保证商品兜底。以上没有发现关键生产链必然闭环。

这不是“任意种子/任意出生范围保证获得全部75物品”的证明：自然生物、群系及初始村民依然是外部生存前提，鹅生成概率、完整作物 loot/worldgen 和上游 FD 本轮没有做穷尽运行验证。不得用旧75可达清单替代这些限制。

### Historical drift

Gate14.0.1 已去除 Crock recipe候选拒收，读取的当前实现符合迁移。Gate11.1 的临时参数/未批准措辞由11.2及当前规格明确取代；炒锅无容量限制是明确保留。Gate14.0.1 文末“剩余Blocker0”早于 RB-02 新定义，应结合当前 Gate14.0顶部 Owner更新阅读，不能作为发布放行。本轮未关闭任何历史阻塞。

## Architecture Observations

1. 共用 BE/菜单/配方显著减少 Loader 状态机漂移，但燃料/余留物、loot事件是实际平台边界；Fabric按Item取燃料，NeoForge按Stack取燃料，对第三方组件燃料不能假设一致。
2. 持久化普遍按字段 clamp，缺少跨字段状态不变量验证；正常 V1 自产 NBT 可推演，不代表损坏/迁移数据可安全恢复。应围绕具体组合补保护，不需要重构全部状态机。
3. 历史验证覆盖精确时长和局部新JVM恢复较好，但不能代替同一世界多机器、双玩家、数据包变更与客户端旧菜单的组合测试。

## 结论与证据边界

Confirmed Bugs：1项 MEDIUM；新 Confirmed RELEASE BLOCKER：0项。没有确认当前正式配方下可直接生存触发的复制路径；这不是“已证明所有守恒安全”。未运行本轮动态验证，也未穷尽全仓库逐文件，因此本报告不能标记完整发布验证 PASS 或 Gate14.1完成。

除RB-02美术之外，本轮已审查范围内当前V1没有发现新的Confirmed Release Blocker，数量为0。RB-02保持OPEN；完成报告后停止，不自动修复。
