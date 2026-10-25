# Gate 0 — Gameplay Spec 冲突与歧义

> Gate 1 更新：两个 Loader 的运行验证确认了 C-01 同条件配方重合，选择策略仍待所有者决定；C-03 的窄 Mixin 技术可行性已用隔离代理配方验证，正式海水瓶全生命周期尚未实现。权威 Gameplay 规格未改变。详见 [GATE1_VALIDATION.md](GATE1_VALIDATION.md)。

日期：2026-10-25。权威规格未修改。以下区分已确认上游冲突、技术约束张力、未决交互；任何选项均未实施。

## C-01 — 已确认：生猪肉切板配方与 FD 培根重合（阻塞该配方）

规格 §17.1：raw pork + knife → minced_pork。
两端已审计固定源码均存在 `farmersdelight:cutting/porkchop`：`minecraft:porkchop` + knife → 2 `farmersdelight:bacon`。证据：[NeoForge 配方](https://github.com/vectorwing/FarmersDelight/blob/dd8b9b0bfec916a2da88a6d64e3a37f4a02c3259/src/generated/resources/data/farmersdelight/recipe/cutting/porkchop.json)、[Fabric 配方](https://github.com/MehVahdJukaar/FarmersDelightRefabricated/blob/eec29d68a62eb966c844c18a17796fd692ef9e9d/src/generated/resources/data/farmersdelight/recipe/cutting/porkchop.json)。Fabric 切板 cached lookup 不证明有面向玩家的选择机制；不能声称另起 recipe ID 就能可靠解决同输入重合。

选项（需批准）：A 覆盖原配方会夺走 FD 培根路线；B 为肉馅增加明确选择动作/工具条件会补充玩法交互；C 改为另一食材或工序会修改 §17.1；D 同时产出两种物品会修改收益和平衡。建议先验证是否有可用、稳定的选择扩展点，再由所有者选方案；不默认覆盖、随机输出或靠 recipe ID 排序。

## C-02 — 技术约束张力：无 BE 晾晒与累计有效时间

§4.12 不要求腊肠 BE，§11 以 AGE 0–3、约两天有效晴天加载时间表达成熟。仅四个 AGE 无法保存每一阶段内精确进度；长 scheduled delay 也不能表示整个间隔均处于晴天，世界时间差会造成离线追赶。random tick 能给平均时长，但不保证每根两天，且受 randomTickSpeed、模拟距离影响。

候选：保留四个可见 AGE，添加技术性更细的 blockstate 进度并以短步 scheduled tick 累计；或采用 chunk 关联的持久化记录（复杂度更高）。不新增 BE/通用 drying recipe type。确切计时和卸载恢复 NEEDS VERIFICATION；若最终只能概率成熟或需要额外 BE，先报告再批准，不把它当作已解决。

## C-03 — 兼容性缺口，不是玩法不可实现：熔炉返瓶

§16 已明确警告原版熔炉不自动应用普通合成余留物。单条 smelting JSON 不足以实现盐+瓶双结果。拟验证仅针对 seawater_bottle 的结算 hook/Mixin，并保证两个 Loader、漏斗和满槽行为一致。若没有可靠窄适配，报告并停下；不能移除熔炉路线、吞瓶或用新机器替代。

## C-04 — 容器义务与可撤销输入的交互歧义

§5.5/6.6 允许开煮前撤销最后一项；§5.8/20 要求返容器。若插入时就把调料瓶还给玩家，撤销再返完整瓶装调料，会复制瓶。建议插入只保存完整 ItemStack，锁定/消费时才返余留物，撤销返原堆栈。油/水资源添加与可撤销配料分别处理。还需决定在两阶段间、破坏处理中锅具时返回哪些投入与余留物；不能以吞物品消除歧义。

## C-05 — “正常加载”与实际 tick 范围

§9/11 禁止强制加载与离线补算，但 Minecraft 的 chunk 驻留、block ticking、entity ticking 并不等价。建议以服务器正常 block-ticking 区域为有效进度范围；不能承诺只要磁盘 chunk 被读入就推进。睡觉、/time 修改不等于有效处理时间。需 Gate 1 验证并向所有者报告范围差异。

## C-06 — 骨粉与通菜缺水暂停

§13.1 全部支持骨粉；§13.4 缺水停止生长且不弹出。可同时满足：湿润时接受骨粉推进，缺水时不推进；骨粉是否消耗需固定。仅覆盖 randomTick 不够，干耕地变泥土可能破坏生存条件，也需要处理。此项是遗漏边界，不是已证明的不可实现冲突。

## C-07 — 其他需固定的交互边界（NV-13）

- 炒锅第二次锅铲启动后玩家离开或切换物品，如何收取“每成品一次”耐久；不在服务端保存失效手持引用。
- 蒸笼运行中增减层：所有观察者菜单安全重开、共享水迁移/退还；三层之上的放置拒绝。蒸水蛋表中的水按 §8 共享水资源理解，不重复占材料槽；若要求额外水配料须确认。
- 食物成品是否带可返碗组件需统一；多份粥无需外加碗不能无意成为无限净产碗来源。
- 海水按 ocean biome 判定意味着海洋内玩家放置的水也可能有效；原版没有海水流体身份。不能声称能区分所有天然海水与搬运水。
- 发酵提前开坛 §9.5 用 may 表述，建议返原投入并清进度；封口动作、回收水与瓶、破坏输出都须明确。

## 未发现冲突的已核查项

22 菜肴与 8+6+4+4 分组一致；独立 items 22+12+15+5+4+4=62，加 7 BlockItems=69；blocks 7+6+6+1=20。四种生坯配方最多八项，不超过 3×3 crafting 容量。蒸笼单层最多六项配料（蒜蓉粉丝蒸虾为六项），不需扩槽。FD 番茄酱返碗符合“返还实际定义容器”，不应改成瓶。TBD 时长/数量/价格不属于必须改写 Gameplay 的冲突。

结论：存在 C-01 的已确认上游玩法配方冲突；没有证据证明整个规格不可实现。C-02–07 需要验证或明确细节，禁止将它们悄悄转成 Gameplay 简化。
