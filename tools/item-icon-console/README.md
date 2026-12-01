# Gate14A.0.5 Item Icon Submission Console

Item工作台与Overview现仅展示68个独立Item图标，隐藏7个BlockItem，并移除BlockItem类别筛选；原始75项清单保留，模型请到Model Submission管理。

## Model Submission 扩展

每行左侧显示80×80模型截图缩略图；没有截图时留白。点击 **模型截图** 按钮或左侧缩略图打开独立窗口，可选择或拖入一张PNG/JPG/BMP，也可移除截图。截图按比例显示，原文件字节保存在 `local/item-icon-console/screenshots/<模型名>.image`，不进入生产assets或Mod JAR；重启后保留。上限20MB、每边8192、约3200万像素。截图只是人工参考图，不随JSON/PNG提交自动更新，不影响模型状态和提交Undo记录。

沿用同一启动器，打开 **Model Submission** 页签。每行从现有 `models/block/*.json` 自动发现一个资产，提供两个独立入口：**JSON**只接受一个模型文件；**PNG**接受一张或多张纹理，均支持拖放或点击选择。先提交JSON，若缺图则暂存在 `local/item-icon-console/pending-<资产名>.json`，显示WAITING FOR TEXTURES及具体缺图名称，暂不修改生产模型。再通过PNG入口一次提交所缺纹理，补齐后整批提交暂存JSON与PNG。暂存跨重启保留；再次提交JSON可替换暂存稿。纹理已经齐备的JSON会直接提交。没有暂存JSON时，PNG入口按现有模型检查。模型目标由行内资产名称确定，不根据上传JSON文件名猜测；当前只允许替换已有模型名称。Undo针对已写入生产文件的提交，不撤销仅暂存的JSON。

基本校验包括UTF-8、JSON对象、Java模型parent或非空elements、引用格式、element坐标、faces/UV及面旋转角。variants/multipart拒绝为blockstate，minecraft:geometry等明确几何结构拒绝为Bedrock；format_version单独存在不拒绝。PNG检查签名、CRC和解码，不限制16×16，不缩放。所有本模组纹理必须在本批次提供或已存在，否则具体列出缺失名称。#变量支持别名解析与循环检查，暂不解析父模型继承变量；外部namespace纹理不检查文件存在性。此检查不包含游戏渲染、美术质量或完整Java schema，通过不代表FINAL。

JSON写入 `assets/cantonesedelight/models/block/<资产名>.json`，PNG按JSON引用映射到 `assets/cantonesedelight/textures/block/`。缺少namespace或block路径的本模组纹理引用会规范化为 `cantonesedelight:block/...`，必要时重写JSON；PNG原字节保存。PNG文件名须唯一匹配JSON纹理路径末段，拒绝无关、重复或有歧义的PNG。纹理可被其他模型共享，提交会替换该实际纹理文件。不自动改blockstate或item model。模型状态单独保存在state.json的models中，与items互不覆盖。顶部 **Undo Last Submission** 按共用时间顺序整批撤销JSON与PNG；备份、外部修改保护和中断恢复沿用现有机制，备份在 `local/item-icon-console/<UUID>/`。

Wok示例：将 `models/blockbench/wok.json` 拖到wok行的JSON入口，再将 `models/blockbench/textures/` 下的 `wok_iron.png`、`wok_rim.png`、`wok_handles.png`、`wok_fine_iron.png` 四张图拖到PNG入口。结果为生产assets目录下 `models/block/wok.json` 和 `textures/block/` 下四张同名PNG。实际Wok五文件已在临时项目副本回归，验证分开提交、暂存跨重启保留、format_version接受、规范化、缺图拒绝、PNG不变及跨重启整批Undo；测试没有替换生产美术。

扩展测试在临时副本验证目标绑定、其他模型与Item状态隔离、重启持久状态、原字节Undo、无效输入拒绝且目标不变，同时回归原图标流程；不使用生产资源进行替换测试。

双击项目根目录 `Start-Item-Icon-Console.cmd`。使用 Windows 自带 Windows PowerShell 5.1、WinForms、System.Drawing；无需安装 Python、Node 或第三方库。保持工具目录与项目目录的相对位置。

工作台每行显示中文名、Registry ID、类别、原尺寸及4倍像素预览、状态、Validation、Review、系列。拖入单个 PNG，或点击该行按钮选择文件。文件名不参与绑定。7个 BlockItem 禁止提交。本工具不处理方块模型预览。

提交前验证 PNG 签名、完整 chunk 和 CRC、解码、精确16×16、单层有效 Item model、唯一目标、无其他Item共享目标。拒绝动画PNG、非PNG、错误尺寸和损坏文件。不做Resize。新图写入 `textures/item/<registry-id>.png`，仅本Item模型 layer0 改指此目标；原有共享placeholder和Vanilla纹理不改。两文件分别原子写入，持久事务记录保障失败回滚及下次启动恢复。技术检查通过后为 READY FOR REVIEW，SUBMITTED筛选包含已有提交的项目。FINAL只能由Owner点击人工确认。

Undo Last Submission跨重启恢复最近一次尚未撤销的提交：恢复模型原始字节及旧纹理；目标原不存在则删除新纹理。若文件在提交后被外部修改，拒绝覆盖。单实例文件锁防止本工具并发写入。不要在工具提交过程中通过其他程序编辑同一资源。

Overview共用类别与状态筛选。Export Contact Sheet导出当前筛选结果PNG。预览以NearestNeighbor + Half像素偏移绘制，导出采用已放大的图像原样粘贴。空白图意味着资源不可用或BlockItem暂不处理，查看Validation原因。Vanilla代理图从本机 `%USERPROFILE%/.gradle/caches/fabric-loom/1.21.1/minecraft-client.jar` 只读读取；缓存不存在时显示不可用，仍可提交新图。

数据源为 `docs/audit/gate14a0/ITEM_ICONS.csv`，启动和刷新时重新读取，无75份手工副本。类别由现有model、classification与ID规则派生，系列只做关联提示，不代表设计决定。当前状态、持久提交记录和旧文件备份位于项目 `local/item-icon-console/`；每笔提交一个UUID备份子目录，`state.json`保存日志及Review。local已被Git忽略；工具和测试在tools目录，均不属于Gradle main resources，不进入Mod JAR。导出位置由Owner选择，建议保存在local目录。

Git状态按钮仅调用status，无commit。仓库已有其他Gate的未提交改动，工具不清理或提交这些修改。RB-02保持OPEN，本工具不进入Gate14.1。

验证：`powershell.exe -NoProfile -ExecutionPolicy Bypass -File tools/item-icon-console/Test-Console.ps1`。只在local下创建专用项目副本；验证75/68/7数量、正确提交、32/64/1024拒绝且原文件不变、损坏与非PNG拒绝、跨行隔离、预览刷新像素、重启持久状态、导出像素与Undo原字节。测试副本保留以便检查。断电恢复依赖备份和state.json仍可读取；不要手工删除备份。没有Minecraft的实时资源重载功能。
