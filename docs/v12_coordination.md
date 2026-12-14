# v1.2 分工与接力说明（dsh ↔ codex）

> 目的：避免两个工作树在不同分支上同时改同一批文件，产生无法合并的冲突。

## 一、当前分支状态

| 项 | 值 |
| :--- | :--- |
| 主线开发分支 | `dev/v1.2`（由 dsh 持续提交） |
| 基线 | `ac89ae7`（v1.1.0，远端 `dev/v1.1`） |
| 远端 | `origin` = https://github.com/CFood0112/CantoneseDelight.git |

## 二、归属划分

| 阶段 | 归属 | 涉及文件 |
| :--- | :--- | :--- |
| Phase 1 菜式/双拼/食谱/成就/标签 | **dsh** | `ModItems`、`ModDataComponents`、`SiuMeiRiceItem`、`SiuMeiDoubleRiceRecipe`、`FormalCookbookContent`、`CookbookStudy`、`ModCreativeTabs`、`advancement/*`、`recipe/*`、`lang/*` |
| Phase 2 锅铲工具化 | **dsh** | `WokSpatulaItem`、`ModItems`、`WokBlockEntity`（点火/时运判定） |
| Phase 3 交互/红石/渲染/粒子/音效 | **codex** | `WokBlockEntity`（音效/环境粒子）、`WokRenderer`、`*Block`（比较器）、`ModSounds`、`sounds.json`、全部 `assets/.../particle`/音效素材 |
| Phase 4 食谱便签/厨艺记录/Jade/鹅 | **dsh** | `PinnedRecipeHud`、`CookbookScreen`、新增统计与 Jade 兼容包、`GooseEntity` |

## 三、高危重叠文件（必须约定 owner）

| 文件 | 风险 | 约定 |
| :--- | :--- | :--- |
| `block/entity/WokBlockEntity.java` | Phase 2 与 Phase 3 都要改 | **codex 接手后，dsh 不再改动该文件的音效/粒子/环境小节**；dsh 只在 Phase 2 期间追加点火与时运字段，并在提交信息里标注 `wok:phase2` 便于 codex rebase |
| `assets/cantonesedelight/lang/*.json` | 双方都要加键 | 只允许**追加**，不得重排或改已有行；合并时取并集 |
| `registry/ModItems.java` | Phase 2 加锅铲类 | codex 不碰该文件 |

## 四、codex 开工命令

```powershell
# 不要直接签出 dev/v1.2（它已被 dsh 的工作树占用）
git -C C:\Users\CFood\Desktop\work\mcmod\Cantonese_Delight worktree add `
    -b codex/phase3 D:\cd-verify\codex-phase3 dev/v1.2
```

- 构建设置：`GRADLE_USER_HOME` 指向自备目录，`--offline`，`:fabric:build :neoforge:build`。
- 完成后先 rebase 到最新 `dev/v1.2`，再提 PR 或请 dsh 合并。

## 五、必须遵守的验收红线

1. Fabric / NeoForge 行为 100% 一致，业务代码优先写在 `common/`。
2. `en_us.json` / `zh_cn.json` / `zh_hk.json` 键数必须相等（当前 293），UTF-8 无 BOM。
3. 旧存档：原 22 道菜仍是《残破的食谱》蜕变门槛（`CookbookStudy.TRANSFIGURATION_SIZE = 22`），不得改动。
4. 提交前跑双端离线构建，`BUILD SUCCESSFUL` 才允许推送。
