# Gate14.0 审计证据索引

基线 `f1ee4861634719526731ba42938ba17e96e8908d`，2026-10-27执行，2026-10-28完成报告。总结果与边界见 [GATE140_RELEASE_AUDIT](../../GATE140_RELEASE_AUDIT.md)。这些是审计清单，不是新玩法数据或发行资源。

| 文件 | 内容 |
|---|---|
| registry.csv | 权威Manifest逐项与Fabric/NeoForge实际注册对照，120行；Item75、Block20等 |
| registry-summary.json | 各表Planned/Implemented/Missing/Unexpected/Duplicate，全部精确一致 |
| survival.csv | 全部75 Item分类与代码/Recipe获取依据，无Creative-only项 |
| recipes.csv | 全58生产Recipe的ID、Type、引用Item/Tag、加载结果；两端数据一致 |
| static-summary.json | 模型/纹理引用、226键三语言、跟踪文件/ignore及扫描汇总 |
| data-release-summary.json | 335本模组data引用；内部Tag名称缺项；双端正式JAR内容扫描与SHA |
| keyword-inventory.csv | 基线所有跟踪文本中143个指定关键词命中行，逐行分类/理由；不是143个缺陷 |

120 Registry行＝75 Item＋20 Block＋7 BE＋1 Entity＋6 RecipeType＋6 Serializer＋3 Menu＋1 Profession＋1 POI。未把Recipe实例58计入120行，另表列出。内部Tag名称缺失不等于当前正式UI缺翻译键。

原始日志、runtime JSON、世界和截图不进入Git。各服务器导出在`fabric/run/gate140-audit/gate140-runtime.json`及NeoForge对应路径；本机日志在`.tools/gate140-*`。报告记录已有局部Gate证据与本轮实际执行，未运行最终整合客户端或历史完整Gameplay套件。

本轮审计脚本在`common/src/audit/`；Gradle只在`-Pgate1Audit`时编译审计Java。运行步骤在总报告。清单是基线快照；后续修正或新版本应生成新快照，不能用旧PASS替代重新验证。
