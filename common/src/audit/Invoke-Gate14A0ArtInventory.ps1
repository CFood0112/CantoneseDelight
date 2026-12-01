param([string]$Root=(Get-Location).Path)
$ErrorActionPreference='Stop'
Set-Location $Root
$assets='common/src/main/resources/assets/cantonesedelight'
$out='docs/audit/gate14a0'
New-Item -ItemType Directory -Force $out|Out-Null
$lang=Get-Content "$assets/lang/zh_cn.json" -Raw|ConvertFrom-Json -AsHashtable
$registry=Import-Csv docs/audit/gate140/registry.csv
function ModelTextures([string]$model){
 if(!$model.StartsWith('cantonesedelight:')){return @{}}
 $p="$assets/models/$($model.Split(':')[1]).json";$j=Get-Content $p -Raw|ConvertFrom-Json -AsHashtable
 $result=@{};if($j.parent){$result=ModelTextures $j.parent};if($j.textures){foreach($key in $j.textures.Keys){$result[$key]=$j.textures[$key]}};return $result
}
function ResolvedTextures([string]$model){$map=ModelTextures $model;@($map.Values|Where-Object{!$_.StartsWith('#')}|Sort-Object -Unique)}
$polishBlocks=@('fermentation_crock','manual_oil_press','clay_pot','wok','grocery_shelf')
$items=@();$blocks=@();$rows=[Collections.Generic.List[object]]::new()
function Row($asset,$type,$state,$class,$action,$evidence){$rows.Add([pscustomobject]@{Asset=$asset;Type=$type;'Current State'=$state;Classification=$class;'V1 Action'=$action;Evidence=$evidence})}
foreach($id in @($registry|Where-Object Kind -eq 'Item'|Select-Object -ExpandProperty ID|Sort-Object)){
 $model="item/$id";$j=Get-Content "$assets/models/$model.json" -Raw|ConvertFrom-Json -AsHashtable
 $resolved=ResolvedTextures "cantonesedelight:$model";$name=$lang["item.cantonesedelight.$id"];if(!$name){$name=$lang["block.cantonesedelight.$id"]}
 if($j.textures -and $j.textures.layer0 -like '*placeholder*'){$class='PLACEHOLDER';$action='REPLACE';$state="显式共享占位图：$($j.textures.layer0)";$group='Explicit placeholder (40)'}
 elseif($j.textures -and $j.textures.layer0 -like 'minecraft:*'){$class='PLACEHOLDER';$action='REPLACE';$state="原版食物图标代理：$($j.textures.layer0)，不作为有意最终复用批准";$group='Vanilla food proxy (28)'}
 else{$group='Functional BlockItem (7)';$class=if($id -in $polishBlocks){'NEEDS POLISH'}else{'PLACEHOLDER'};$action=if($class -eq 'PLACEHOLDER'){'REPLACE'}else{'POLISH'};$state="继承未定稿方块模型 $($j.parent)；随正式方块模型复核，不强制另画PNG"}
 $evidence="common/src/main/resources/assets/cantonesedelight/models/$model.json"
 $items+=[pscustomobject]@{ID=$id;Name=$name;Group=$group;ItemModel=$evidence;Parent=$j.parent;ResolvedTextures=($resolved -join '; ');Classification=$class;V1Action=$action;Reason=$state}
 Row "item:$id ($name)" 'Item Icon' $state $class $action $evidence
}
$blockNotes=@{
 fermentation_crock='3个6-cuboid坛模型，开口/棕盖/绿盖；陶瓦平铺作临时材质。无独立连续开盖动画（非原规格必需）。轮廓可作草稿，材质/盖边/ready视觉需正式化。';
 manual_oil_press='body4、idle/pressed6 cuboids；木板/木桶/铁块。真实世界BER移动把手+伸缩轴，现有progress/duration平滑回升可保留机制；模型UV/比例/材质需定稿。';
 roasting_oven='原版orientable整立方体，bricks+smoker_top/front/_on代理；无独有挂炉外形。门无交互/动画是冻结非目标，不新增。';
 steamer='单个14×16×14实心长方体，barrel_side+bamboo_mosaic；不是定稿蒸笼结构。1–3层拓扑/顶部蒸汽已有，不新增盖子玩法。';
 clay_pot='开盖7/合盖9 cuboids，brown_terracotta全材质；cooking/paused/ready同盖模型，锅巴后回开盖。容器/盖沿/把手材质和形体需定稿。';
 wok='8 cuboids锅体/边沿/把手，cauldron_side代理；仅一套静态外形，无食材内容renderer。保留世界内/无GUI设计，正式锅体/金属材质需完成。';
 grocery_shelf='10 cuboids货架与摆件，oak/spruce_planks+white/brown_terracotta；已有可读轮廓，但摆件是简块，材质/商品识别未定稿；始终无BE/Menu/储物GUI。';
 hanging_cantonese_sausage='AGE0–3复用4-cuboid挂串，pink/red terracotta、red wool、brown terracotta+绳brown wool。当前靠换色表现，须正式肉/脂肪/绳结纹理；无BlockItem，raw_cantonese_sausage负责放置。'
}
foreach($id in @($registry|Where-Object Kind -eq 'Block'|Select-Object -ExpandProperty ID|Sort-Object)){
 $bs="$assets/blockstates/$id.json";$raw=Get-Content $bs -Raw
 $models=@([regex]::Matches($raw,'"model"\s*:\s*"([^"]+)"')|ForEach-Object{$_.Groups[1].Value}|Sort-Object -Unique)
 $textures=@($models|ForEach-Object{ResolvedTextures $_}|Sort-Object -Unique)
 $isPolish=$id -in $polishBlocks;$class=if($isPolish){'NEEDS POLISH'}else{'PLACEHOLDER'};$action=if($isPolish){'POLISH'}else{'REPLACE'}
 if($blockNotes.ContainsKey($id)){$note=$blockNotes[$id]}
 elseif($id.StartsWith('wild_')){$note='minecraft:block/cross；复用对应作物stage7开发图，无专用野生植株造型；当前通用竖茎+几片叶/色块，需随该种作物正式化。'}
 else{$note='AGE0–7共8模型/8张16x16开发图，parent=minecraft:block/crop；通用直茎、横叶和小色块区分种类。需真实可辨的生长阶段形象。'}
 $item=if($id -in @('fermentation_crock','manual_oil_press','roasting_oven','steamer','clay_pot','wok','grocery_shelf')){"models/item/$id.json"}elseif($id -eq 'hanging_cantonese_sausage'){'无独立BlockItem；models/item/raw_cantonese_sausage.json'}elseif($id.EndsWith('_crop')){"无独立BlockItem；食材图标 models/item/$($id.Replace('_crop','')).json"}else{'无BlockItem（设计如此）'}
 $moving=if($id -eq 'manual_oil_press'){'ManualOilPressRenderer：移动handle/伸缩shaft；progress/duration驱动'}elseif($id -eq 'hanging_cantonese_sausage'){'AGE4档静态换色，无连续动画需求'}elseif($id.EndsWith('_crop')){'AGE8档静态切换，无连续动画需求'}else{'静态模型/BlockState；无复杂动画要求'}
 $blocks+=[pscustomobject]@{ID=$id;BlockModels=($models -join '; ');ItemModel=$item;Textures=($textures -join '; ');MovingParts=$moving;DevelopmentModel='YES';VanillaTextureUse=$(if(@($textures|Where-Object{$_ -like 'minecraft:*'}).Count){'YES — 当前材质为开发替代，不自动FINAL'}else{'NO — 当前为本项目开发阶段纹理'});Classification=$class;V1Action=$action;Notes=$note}
 Row "block:$id" 'Block / Machine' "$note Item: $item Moving: $moving" $class $action ($bs+'; '+($models -join '; '))
}
$extra=@(
 @('goose:model','Goose','GooseModel.java明确development art；8个ModelPart、方块长颈/喙/脚；不是定稿网格/UV。','PLACEHOLDER','REPLACE','common/src/main/java/dev/cfood/cantonesedelight/client/GooseModel.java'),
 @('goose:texture','Goose','GooseRenderer使用minecraft:textures/block/white_wool.png；部件染橙/黑，无自有鹅实体贴图。','PLACEHOLDER','REPLACE','common/src/main/java/dev/cfood/cantonesedelight/client/GooseRenderer.java'),
 @('goose:baby-adult-presentation','Goose','幼体仅整体scale0.4/成年0.8，同一长颈模型/纹理；没有独立幼鹅比例。比例是否足够需要正式美术审阅，不增加新实体或AI。','NEEDS POLISH','POLISH','common/src/main/java/dev/cfood/cantonesedelight/client/GooseRenderer.java'),
 @('goose:locomotion-animation','Goose','头看向/两腿正弦交替；无专门水面划水/游泳姿态、步态过渡；动画代码可作基础但不是定稿。','NEEDS POLISH','POLISH','common/src/main/java/dev/cfood/cantonesedelight/client/GooseModel.java'),
 @('goose:warning-attack-animation','Goose','WARNING展开翅膀正弦摆动，ATTACK翅膀固定角+低头；无专门啄击/展翅过渡。保留现有状态触发，视觉需要打磨。','NEEDS POLISH','POLISH','common/src/main/java/dev/cfood/cantonesedelight/client/GooseModel.java'),
 @('goose:voice-set','Goose / Sound','ambient/hurt/death用PARROT；warning=GOAT_AMBIENT、attack=FOX_AGGRO，调音高；不是鹅的最终声音。无sounds.json或自有ogg。','PLACEHOLDER','REPLACE','common/src/main/java/dev/cfood/cantonesedelight/entity/GooseEntity.java'),
 @('grocer:profession-overlay','Entity Texture','textures/entity/villager/profession/grocer.png为简绿围裙色块开发纹理，尚非定稿职业服饰；原版村民底模/生物群系服饰可保留。','PLACEHOLDER','REPLACE','common/src/main/resources/assets/cantonesedelight/textures/entity/villager/profession/grocer.png'),
 @('ui:cookbook-paper','UI','自有代码绘制双页纸/书脊/边框，未复制FD。当前简纸面可读，但没有Owner最终视觉签核；不因没有PNG强制重做，Owner可评审后决定精修幅度。','NEEDS POLISH','OWNER REVIEW','common/src/main/java/dev/cfood/cantonesedelight/client/CookbookScreen.java'),
 @('ui:cookbook-buttons','UI','自有PaperButton纯色矩形与文本/×；Back/Prev/Next可读，缺定稿hover/disabled/书签或翻页图形风格，是否保留简约方案待Owner视觉评审。','NEEDS POLISH','OWNER REVIEW','common/src/main/java/dev/cfood/cantonesedelight/client/CookbookScreen.java'),
 @('ui:oil-press-panel-slots','UI','GuiGraphics.fill纯色背景+方槽；标签/布局有效，缺最终材质/机器身份与槽位视觉语言。无自有GUI纹理。','NEEDS POLISH','POLISH','common/src/main/java/dev/cfood/cantonesedelight/client/ManualOilPressScreen.java'),
 @('ui:oil-press-progress-arrow','UI','代码矩形+三角箭头与裁切进度；功能可保留，像素样式尚待最终签核，不强制新增资源文件。','NEEDS POLISH','OWNER REVIEW','common/src/main/java/dev/cfood/cantonesedelight/client/ManualOilPressScreen.java'),
 @('ui:roasting-oven-panel-slots','UI','纯色206高背景+3通道方槽/文字；没有最终挂炉主题视觉；菜单槽数和玩法不能随美术改变。','NEEDS POLISH','POLISH','common/src/main/java/dev/cfood/cantonesedelight/client/RoastingOvenScreen.java'),
 @('ui:roasting-oven-arrows-fuel','UI','三条代码三角进度箭头，共享燃料纯色矩形条；燃料外观不是正式火焰/热量图形。','NEEDS POLISH','POLISH','common/src/main/java/dev/cfood/cantonesedelight/client/RoastingOvenScreen.java'),
 @('ui:steamer-panel-slots','UI','动态1–3层纯色面板+方槽；不是最终竹纸蒸笼界面，层数/水耗/菜单结构不改。','NEEDS POLISH','POLISH','common/src/main/java/dev/cfood/cantonesedelight/client/SteamerScreen.java'),
 @('ui:steamer-arrows-water','UI','代码箭头+共享水长矩形条，缺定稿图形和表面风格；只评视觉，不引入mB/HUD。','NEEDS POLISH','POLISH','common/src/main/java/dev/cfood/cantonesedelight/client/SteamerScreen.java'),
 @('ui:vanilla-font-tooltip-item-rendering','UI Shared','原版字体/文本渲染、标准tooltip、item renderer/数量、玩家库存显示为有意原生复用；无须重做字体/通用提示框（模组内图标另列）。','REUSES VANILLA INTENTIONALLY','KEEP','common/src/main/java/dev/cfood/cantonesedelight/client/CookbookScreen.java; *Screen.java'),
 @('sound:crop-picking','Sound','SWEET_BERRY_BUSH_PICK_BERRIES作为摘果/收叶反馈，语义合理，可保留原生采收声。','REUSES VANILLA INTENTIONALLY','KEEP','common/src/main/java/dev/cfood/cantonesedelight/block/DelightCropBlock.java'),
 @('sound:water-bottle-bucket','Sound','Clay Pot/Wok资源操作使用BUCKET_EMPTY/BOTTLE_EMPTY，通用原版容器动作声可保留。Crock当前没有自定义取水/封盖声，非已冻结必需新声音。','REUSES VANILLA INTENTIONALLY','KEEP','common/src/main/java/dev/cfood/cantonesedelight/block/entity/ClayPotBlockEntity.java; WokBlockEntity.java'),
 @('sound:ingredient-insert','Sound','ITEM_PICKUP作投料轻提示，通用原版物品交互音可保留，不替代炒制/鹅叫主体音效。','REUSES VANILLA INTENTIONALLY','KEEP','common/src/main/java/dev/cfood/cantonesedelight/block/entity/ClayPotBlockEntity.java; WokBlockEntity.java'),
 @('sound:wok-spatula','Sound','两次有效翻炒用ANVIL_HIT；有金属碰撞语义，但强铁砧识别感是否适合正式厨房需Owner听审，不能自动当最终声。','NEEDS POLISH','OWNER REVIEW','common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokBlockEntity.java'),
 @('sound:wok-stage-done','Sound','阶段到点用NOTE_BLOCK_PLING，DONE用EXPERIENCE_ORB_PICKUP；功能提示有效，游戏奖励音是否保留待Owner听审。','NEEDS POLISH','OWNER REVIEW','common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokBlockEntity.java'),
 @('sound:wok-burn','Sound','过火FIRE_AMBIENT、烧焦FIRE_EXTINGUISH作短状态反馈；原生火/熄火音用途明确，可保留，触发时机不变。','REUSES VANILLA INTENTIONALLY','KEEP','common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokBlockEntity.java'),
 @('sound:grocer-work','Sound','Grocer工作用VILLAGER_WORK_LIBRARIAN；来自原生职业代理，无杂货整理独有声，是否作为通用木架工作声保留待Owner。','NEEDS POLISH','OWNER REVIEW','common/src/main/java/dev/cfood/cantonesedelight/registry/ModVillagers.java'),
 @('fx:steamer-steam','Particle','原版CLOUD从塔顶冒出，按活跃层增强；现有触发满足已冻结反馈，可保留原粒子，无需自定义ParticleType。','REUSES VANILLA INTENTIONALLY','KEEP','common/src/main/java/dev/cfood/cantonesedelight/block/SteamerBlock.java'),
 @('fx:clay-pot-steam','Particle','COOKING时原版CLOUD于锅上方低速上升；用途明确，可保留原粒子。','REUSES VANILLA INTENTIONALLY','KEEP','common/src/main/java/dev/cfood/cantonesedelight/block/ClayPotBlock.java'),
 @('fx:wok-feedback','Particle','feedback事件发5个CLOUD或SMOKE；普通阶段没有持续轻蒸汽，OVERCOOKING只有入态烟团，持续警示视觉较弱。原版粒子可留，节奏/密度需Polish；不改160/300等计时。','NEEDS POLISH','POLISH','common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokBlockEntity.java; block/WokBlock.java'),
 @('sound:wok-active-sizzle-gap','Missing Sound Feedback','规格§5.9要求cooking sizzling；当前只有投料/翻炒/状态切换事件声，没有持续/周期炒制滋啦声。明确列缺项，后续补视听接线，不改变Recipe或阶段规则。','PLACEHOLDER','POLISH','docs/CANTONESE_DELIGHT_V1_SPEC.md §5.9; common/src/main/java/dev/cfood/cantonesedelight/block/entity/WokBlockEntity.java')
)
foreach($entry in $extra){Row @entry}
$items|Export-Csv "$out/ITEM_ICONS.csv" -NoTypeInformation -Encoding utf8
$blocks|Export-Csv "$out/BLOCKS_AND_MACHINES.csv" -NoTypeInformation -Encoding utf8
$rows|Export-Csv "$out/ASSET_MATRIX.csv" -NoTypeInformation -Encoding utf8
$stats=[ordered]@{LogicalRows=$rows.Count;Final=@($rows|Where-Object Classification -eq 'FINAL').Count;Placeholder=@($rows|Where-Object Classification -eq 'PLACEHOLDER').Count;NeedsPolish=@($rows|Where-Object Classification -eq 'NEEDS POLISH').Count;IntentionalVanillaReuse=@($rows|Where-Object Classification -eq 'REUSES VANILLA INTENTIONALLY').Count;OwnerReviewAction=@($rows|Where-Object 'V1 Action' -eq 'OWNER REVIEW').Count;ItemCount=$items.Count;BlockCount=$blocks.Count;ExplicitPlaceholderItems=@($items|Where-Object Group -like 'Explicit*').Count;VanillaFoodProxyItems=@($items|Where-Object Group -like 'Vanilla*').Count;FunctionalBlockItems=@($items|Where-Object Group -like 'Functional*').Count;Actions=@($rows|Group-Object 'V1 Action'|Select-Object Name,Count)}
$stats|ConvertTo-Json -Depth 5|Set-Content "$out/COUNTS.json"
$md=[Collections.Generic.List[string]]::new();$md.Add('# Gate14A.0 — 完整美术资产清单');$md.Add('');$md.Add('2026-10-28。证据盘点，不代表Owner最终视觉批准；无FINAL项表示尚无当前严格标准下的定稿签核。统计按逻辑资产单元，不按源文件数量；同一材质在Item与世界展示中的两个使用面会分别列出。');$md.Add('');$md.Add('| Asset | Type | Current State | Classification | V1 Action |');$md.Add('| --- | --- | --- | --- | --- |');foreach($row in $rows){$md.Add("| $($row.Asset) | $($row.Type) | $($row.'Current State'.Replace('|','/')) | $($row.Classification) | $($row.'V1 Action') |")};$md|Set-Content "$out/ASSET_MATRIX.md"
$stats|ConvertTo-Json -Depth 5
