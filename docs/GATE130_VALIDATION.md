# Gate 13.0 — Cantonese Cookbook UI Foundation

2026-10-27 · `dev/v1-implementation` · `0.1.0-gate13.0`

**Gate13.0 Foundation / PASS**。现有Cookbook右键打开只读纸书UI，五分类正式条目均空。未填正式菜谱库、未自动扫描58条Recipe、未做解锁/发现系统，未进入13.1。

## 物品打开与Dedicated隔离

原ID `cantonesedelight:cantonese_cookbook`、stack1、Grocer学徒6绿宝石→1 /maxUses4 /XP10 /multiplier0.05全部保留。仅将原Item工厂改为CantoneseCookbookItem，未新增任何注册。

Item.use在client侧调用一个Runnable，返回原ItemStack；不消耗、不改组件/NBT、不记录书页、不创建世界状态。Screen不持有真实手持栈或玩家槽引用，打开后可切换到其他物品继续读。

Runnable初始为空操作；现有两端client入口已经共用的ClientSetup.init负责安装打开CookbookScreen的回调。common Item没有Minecraft客户端类或Screen引用，无ExpectPlatform桥接、无额外Loader业务代码。两端真实Dedicated Server启动/use检查通过，并在服务器审计将回调设为一旦调用即抛错，确认服务端不会执行；正式物品class常量池也检查无`net/minecraft/client/`或`CookbookScreen`引用。

没有新增Container/Menu、BE、网络包/协议、服务器同步或持久化数据。只沿用原版物品使用路径；多人世界在Screen打开期间继续tick。

## 只读UI与展示模型

原创GuiGraphics像素纸页/书脊/按钮、项目既有书籍占位图标、Vanilla字体，无FD GUI复制、第三方字体/美术或新依赖。

- Home：Cantonese Cookbook /食神食谱、简短介绍、五分类入口。
- 分类：Wok、Clay Pot、Steamer、Roasting Oven、Ingredients & Processing。
- Entry List：名称按钮，每页5条，Previous/Next与返回Home；空分类有提示且翻页安全禁用。
- Entry Detail：菜名、复制的成品ItemStack图标、Cooking Method、Stage/Ingredient组标题、Ingredient图标/显示数量/原版物品名和tooltip、短说明。组内每页最多5项，长组可跨页，支持多个组。Back保留原列表页。
- 点击、返回、Previous/Next、ESC关闭；不增加搜索/收藏/动画/成就/解锁/拖拽/Recipe Viewer。

CookbookContent仅展示数据：

| 类型 | 内容 |
|---|---|
| Category | 固定五分类及翻译键 |
| Entry | ID、分类、标题键、防御复制结果栈、方式键、不可变分组列表、简短说明键 |
| IngredientGroup | 组/阶段标题键、不可变原料笔记列表 |
| IngredientNote | 现有Minecraft Ingredient（可表达Item/tag）+正数展示数量 |

没有第二套料理匹配或执行。正式release内容源为不可变空表，全部五分类零条目。13.1可填内容与翻译而不重写Screen；真实机器Recipe仍为玩法权威，编辑资料需核对真实Recipe。短说明保持简短，本基础未引入长文滚动/通用书籍框架。

为验证分页/详情，在`src/audit/Gate130ClientAudit`创建12条明确标注audit-only的内部条目，含跨页两阶段原料及数量4的图标；只传入该次审计Screen实例，不替换正式内容源。审计末尾再次通过正常物品右键，确认仍打开正式空分类。最终clean release检查确认无条目ID、示例文案或审计类泄漏。

三语言每种新增17个通用UI键：标题/介绍/目录/五分类/条目/空态/返回/上下页/页码/方式/空原料。没有翻译尚未加入的正式Recipe说明。

## 真实客户端专项结果

使用用户已有的`1.21.1-Fabric 0.20.1`、`1.21.1-NeoForge_21.1.265`运行文件和对应锁定FD/Architectury/API，在`.tools/gate130-client-fabric`与`.tools/gate130-client-neoforge`建立隔离副本；没有操作原游戏存档或覆盖原mods。测试JAR通过已有Start-LocalClient进入实际图形客户端，不是资源模拟或离屏假Screen。

用真实客户端gameMode.useItem调用原版使用路径；鼠标坐标点击实际Screen widgets、调用真实ESC按键处理，渲染多帧后截取Minecraft framebuffer。窗口1280×800，实际GUI Scale读回2与3；英文Scale2，简体与繁体Scale3。截图人工查看书页、正文、按钮、空态和审计详情，无越界或严重文字遮挡。

| 验收项目 | Fabric | NeoForge |
|---|---|---|
| 正常Cookbook右键→Home，原ID/stack1，物品与组件不变 | PASS | PASS |
| 五分类逐一点击进入正确空列表、Back返回 | PASS | PASS |
| 空分类提示、禁用翻页，不产生条目或物品 | PASS | PASS |
| audit-only列表Next/Previous及边界、点击条目详情 | PASS | PASS |
| audit-only详情方式/图标/组/数量/跨页、Back保留列表页 | PASS | PASS |
| ESC关闭，重新正常右键仍为正式空内容 | PASS | PASS |
| en_us /zh_cn /zh_hk资源完整，实际三语言界面渲染 | PASS | PASS |
| GUI Scale2/3，按钮边界/文字换行检查与实际截图 | PASS | PASS |
| 切到钻石槽后仍可读，未依赖手持书槽 | PASS | PASS |
| Screen不暂停，无ContainerMenu，实际多人tick继续 | PASS | PASS |
| 客户端及配套服务器逐槽背包/组件保持 | PASS | PASS |
| 配套服务器确认玩家health/food/XP/effects、测试区域方块保持 | PASS | PASS |
| Dedicated启动、服务器只读use、不加载client回调 | PASS | PASS |
| Grocer学徒原售书参数且实际MerchantMenu购买1本 | PASS | PASS |
| Registry计数/58 Recipe不变 | PASS | PASS |
| 最终clean build、Java21、五项依赖锁定、release guard | PASS | PASS |
| release含UI/model/common Item、无审计样例或第三方类泄漏 | PASS | PASS |

首次真实截图发现1.21.1 Screen.render会在正文后调用默认blur背景，导致正文模糊而按钮清晰。已为该Screen覆盖空renderBackground，保留自己的纸页/暗背景，重新构建并完成双端最终客户端验收和截图，问题关闭。最终截图前清理提示toast仅属于审计操作，正式UI不清除游戏通知。

没有运行Wok/Clay Pot/Steamer等完整Gameplay回归；原Grocer交易生产代码、全部58条Recipe、机器与存档结构都未修改。没有进行Cookbook正式条目内容验收，因为正式表按本Gate要求为空。

## 日志、截图与复现

本地证据（均在忽略的审计目录）：

- `.tools/gate130-audit-build-server.log`：两端初次Dedicated/data成功。
- `.tools/gate130-client-servers-final.log`：最终两端Dedicated/data及CLIENT SERVER SUCCESS，服务器状态守恒。
- `.tools/gate130-client-fabric/audit-client.stdout.log`、`gate130-client-neoforge/audit-client.stdout.log`：最终两端CLIENT SUCCESS，scales=2,3 /languages=en_us,zh_cn,zh_hk。
- `.tools/gate130-*-client-launch-final.log`：客户端退出码0。
- `.tools/gate130-client-*/screenshots/gate130-*-en_us-home-scale2.png`：英文Home。
- 同目录`*-zh_cn-home-scale3.png`、`*-zh_hk-empty.png`、`*-audit-only-list.png`、`*-audit-only-detail.png`：中文、空态及只在审计包存在的内容UI。
- `.tools/gate130-release-build.log`、`gate130-release-check.log`、`gate130-release-content-check.log`：正式包和样例隔离。

审计构建/Dedicated：

```powershell
./tools/Prepare-Gate130AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate130Audit :fabric:build :neoforge:build :fabric:runServer :neoforge:runServer
```

真实客户端测试在单独终端启动对应审计服务器：

```powershell
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate130Audit -Pgate130ClientServer :fabric:runServer :neoforge:runServer
```

在READY后，用已有Start-LocalClient和对应隔离环境/审计JAR加`-Gate130Audit -AuditServerPort 25631`（Fabric）或25632（NeoForge）运行；两台服务器顺序等待对应客户端。准备隔离副本时只复制现有版本manifest/JAR、第三方mods、options，不复制用户saves；脚本需现有共享libraries/assets的MinecraftRoot，未重新下载或提交第三方JAR。重复启动前仅删除隔离mods中的旧审计JAR。具体本轮审计包副本为`.tools/gate130-fabric-audit.jar`和`gate130-neoforge-audit.jar`，不可分发为正式包。

最终正式构建：

```powershell
./tools/gradle21.ps1 -UseSystemProxy clean :common:compileJava :fabric:build :neoforge:build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

手动测试正式包仍用`tools/Start-ManualClient.ps1 -Loader Fabric`或NeoForge；取得原Cookbook右键即可，正式分类应为空。

## 正式包与改动范围

| JAR | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate13.0.jar` | `9154495263098dea79361cd58307d920858888955269f09fac2fc00d9021143e` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate13.0.jar` | `ca9ac16b53ca939ea38a97994780d48e77133ba9acc168e96c6830fc10c8cb47` |

注册数量全部保持：75 Item、20 Block、7 BE、1 Entity、6 RecipeType/Serializer、3 Menu、1 Profession、1 POI、58 Recipe。

新增：CantoneseCookbookItem、CookbookContent、CookbookScreen、Gate130Audit/Gate130ClientAudit、Prepare-Gate130AuditServers及本记录。

修改：现有ModItems工厂/ClientSetup、三语言、版本、审计分发/两端audit客户端入口/Gradle开关、Start-LocalClient审计选项、权威规格/实施/风险/冲突/Survival/README。生产Loader入口和Grocer/机器/Recipe没有新增业务逻辑。

无阻碍Gate13.1增加正式内容的架构问题。下一轮仅需Owner批准后编辑正式展示资料和翻译，并核对当前玩法Recipe；本轮到此停止。本轮未要求Commit/Push，修改保留当前开发分支，未提交、未合并main。
