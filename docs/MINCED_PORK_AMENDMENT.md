# 猪肉馅二次加工 — 所有者批准与验证记录

日期：2026-10-26，Asia/Hong_Kong。该项为 Gate 1 后单独授权的定向实现，不代表其他 Gate 2 功能已获批准。

## 最终规则

```text
minecraft:porkchop + knife + FD Cutting Board
  → 2 farmersdelight:bacon                  # 保留 FD 原配方

1 farmersdelight:bacon + knife + FD Cutting Board
  → 2 cantonesedelight:minced_pork          # 新增二次加工
```

新增配方 ID 为 `cantonesedelight:cutting/bacon`，类型复用 `farmersdelight:cutting`，工具条件为已核实的 `c:tools/knife`。不会覆盖 FD namespace 内任何资源；不新增 Cleaver、不修改切板类/交互、不增加 Shift 选择。每次正常加工的初始产量为 2；保留 FD 既有刀具行为。

## 实施前的冲突检查

使用本项目锁定的实际 JAR，未改动上游文件或切换版本：

| Loader | Farmer's Delight | JAR 中 Cutting Board JSON | 运行时加载的 Cutting Board 配方 | 已注册刀具 |
|---|---|---:|---:|---:|
| Fabric 0.20.1 | Refabricated 1.21.1-3.3.6+refabricated | 106（含条件配方） | 105 | 5 |
| NeoForge 21.1.265 | 1.3.4 | 106（含条件配方） | 105 | 5 |

静态遍历每份 JAR 的全部 `farmersdelight:cutting` JSON，未发现显式培根输入；唯一带 tag 的普通原料配方是 dough tag，不能仅凭文本检查排除 tag 重合。因此在实际服务器加载 registry/tag 后，进一步对全部 105 条配方逐一调用真实 `matches`，使用培根配合燧石、铁、钻石、下界合金和金刀，共 525 个组合/Loader。

实施前日志：

```text
00:25:39 BACON PREFLIGHT SUCCESS platform=fabric cuttingRecipes=105 taggedKnives=5
00:25:53 BACON PREFLIGHT SUCCESS platform=neoforge cuttingRecipes=105 taggedKnives=5
BUILD SUCCESSFUL in 30s
```

结果：两端匹配数均为 0，满足所有者要求的实施前检查条件。

## 实现范围

- 仅新增一个正式物品：`cantonesedelight:minced_pork`。当前为普通加工原料，不额外指定食用效果或其他用途。
- 新增一条 common 数据配方，两 Loader 共用；没有新增 RecipeType/Serializer。
- 添加英文、简体中文、香港繁体名称及物品模型。模型暂引用锁定 FD 已存在的 `farmersdelight:item/minced_beef` 纹理；未复制第三方图片，专用猪肉馅美术仍可后续替换。
- 更新权威规格 §17.1、实施计划、C-01、NV-03、README 和 Gate 1 历史说明，统一为猪肉→FD 培根→猪肉馅。

## 实施后的运行验收

测试命令：

```powershell
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -PmincedPorkAudit :fabric:runServer :neoforge:runServer --console=plain
```

两端均通过：

1. 五种已注册刀具各自只有一条培根匹配：`cantonesedelight:cutting/bacon`；实际 RecipeManager lookup 返回该配方。
2. 新配方结果明确为 2 个肉馅，且不匹配生猪肉；剪刀、木剑和空手不匹配。
3. 使用真正 FD CuttingBoard Block Entity 处理生猪肉，仍产出 2 片 FD 培根。
4. 在有效支撑面上调用 FD 方块原有交互，将两片培根整叠放入，数量守恒。
5. 错误工具保留板上原料；每次真实 `processStoredItemUsingTool` 只取走 1 片培根。重复加工触发缓存查找，两次实际生成 4 个肉馅，板上库存最终清空。
6. 注册表中的 Cantonese Delight 物品只有本次批准的 `minced_pork`。

```text
00:36:51 MINCED PORK AUDIT SUCCESS platform=fabric knives=5
00:37:05 MINCED PORK AUDIT SUCCESS platform=neoforge knives=5
BUILD SUCCESSFUL in 28s
```

测试夹具最初错误地假设切板只接收一个物品，已根据实际 JAR 修正。当前锁定 FD 的真实行为是整叠放入、逐个加工；没有为迎合测试而修改正式交互。

正式 `clean build verifyPinnedModArtifacts` 构建通过（27 个任务实际执行），两端 `Verify-ReleaseJars.ps1` 均通过：Java 21 项目字节码、无 audit 类或测试 Mixin、无第三方 Mod 打包。正式 JAR 都包含同一条新增配方和本次物品模型/语言文件。

| 正式 JAR | SHA-256 |
|---|---|
| Fabric | `89ebc867be1c0074b3ca567532e35e7300373604dad705d4d4588a9147bc6500` |
| NeoForge | `09c03562fe2f53ff38454e07b19ba62c0b4de316ce148651d06045fa31558c64` |

## 状态与边界

C-01 / NV-03 对当前锁定两版本的冲突检查与批准方案验收已关闭。新增其他模组/数据包或更新 FD 后，应重新检查相同输入条件；不承诺未知数据包不会新增竞争配方。

完整 Gate 2、其他原料、正式菜品、炊具、作物和生物系统仍等待后续授权。
