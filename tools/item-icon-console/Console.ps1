param([string]$Root = (Split-Path (Split-Path $PSScriptRoot)), [switch]$Library, [switch]$SmokeTest)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$Root = [IO.Path]::GetFullPath($Root)
$script:assets = Join-Path $Root 'common/src/main/resources/assets/cantonesedelight'
$script:data = Join-Path $Root 'local/item-icon-console'
New-Item -ItemType Directory -Force $data | Out-Null
if (!$Library) { $script:sessionLock=[IO.File]::Open("$data/session.lock",'OpenOrCreate','ReadWrite','None') }
Add-Type -AssemblyName System.IO.Compression.FileSystem
$script:vanillaJar=Join-Path $env:USERPROFILE '.gradle/caches/fabric-loom/1.21.1/minecraft-client.jar'
$script:vanillaCache=@{}
function Get-VanillaBytes($id) {
    $ref=(Get-Model $id).textures.layer0
    if ($vanillaCache.ContainsKey($ref)) { return ,$vanillaCache[$ref] }
    if (!(Test-Path $vanillaJar)) { throw 'Vanilla预览不可用：本机缺少Minecraft 1.21.1 client缓存' }
    $zip=[IO.Compression.ZipFile]::OpenRead($vanillaJar)
    try { $entry=$zip.GetEntry('assets/minecraft/textures/'+(Get-Model $id).textures.layer0.Split(':')[1]+'.png')
        if (!$entry) { throw '无效Vanilla texture引用' }
        $stream=$entry.Open(); $mem=[IO.MemoryStream]::new()
        try { $stream.CopyTo($mem); $vanillaCache[$ref]=$mem.ToArray(); return ,$vanillaCache[$ref] } finally { $stream.Dispose(); $mem.Dispose() }
    } finally { $zip.Dispose() }
}
function Write-Atomic($Path, [byte[]]$Bytes) {
    $tmp = "$Path.$([guid]::NewGuid()).tmp"
    [IO.File]::WriteAllBytes($tmp, $Bytes)
    try { if (Test-Path $Path) { [IO.File]::Replace($tmp,$Path,"$tmp.old"); Remove-Item -LiteralPath "$tmp.old" } else { [IO.File]::Move($tmp,$Path) } }
    finally { if (Test-Path $tmp) { Remove-Item -LiteralPath $tmp } }
}
function Save-State {
    Write-Atomic (Join-Path $data 'state.json') ([Text.Encoding]::UTF8.GetBytes((ConvertTo-Json -Depth 20 -InputObject $script:state)))
}
$script:state = @{ items=@{}; models=@{}; history=@() }
if (Test-Path "$data/state.json") {
    $loaded = Get-Content "$data/state.json" -Raw -Encoding UTF8 | ConvertFrom-Json
    foreach ($p in $loaded.items.PSObject.Properties) { $script:state.items[$p.Name] = $p.Value }
    foreach ($p in $loaded.models.PSObject.Properties) { $script:state.models[$p.Name] = $p.Value }
    $script:state.history = @($loaded.history)
}
function Get-Category($r) {
    $id=$r.ID
    if ($r.Parent -like 'cantonesedelight:block/*') { return 'BlockItem' }
    if ($id -eq 'wok_spatula') { return 'Tool' }; if ($id -eq 'cantonese_cookbook') { return 'Cookbook' }
    if ($r.ResolvedTextures -like '*placeholder_bottle*' -or $id -in @('cooking_oil','maltose','oyster_sauce','seawater_bottle','soy_milk','soy_sauce','white_vinegar')) { return 'Bottle' }
    if ($id -like 'raw_*') { return 'Raw Preparation' }; if ($id -like '*_portion') { return 'Portion' }
    if ($id -in @('roast_goose','roast_chicken','char_siu','crispy_roast_pork')) { return 'Whole Roast' }
    if ($id -in @('salt','five_spice_powder','shrimp_paste','fermented_bean_curd')) { return 'Condiment' }
    if ($r.Group -like 'Vanilla*') { return 'Finished Dish' }; return 'Ingredient'
}
function Get-Series($id) {
    $s=@()
    foreach ($family in @('roast_goose','roast_chicken','char_siu','crispy_roast_pork')) { if ($id -like "*$family*") { $s += "$family : raw → cooked / whole → portion" } }
    if ($id -like '*sausage*') { $s+='Cantonese sausage chain : raw → cooked' }
    if ($id -match 'soy|tofu|bean_curd') { $s+='soybean chain' }
    if ($id -in @('soybean','scallion','ginger','garlic','water_spinach','bell_pepper')) { $s+='crop → ingredient' }
    if ($id -in @('cooking_oil','maltose','oyster_sauce','seawater_bottle','soy_milk','soy_sauce','white_vinegar')) { $s+='bottle condiment family' }
    if ($id -match 'goose_meat') { $s+='raw → cooked' }; return $s -join '; '
}
$script:rows = @(Import-Csv (Join-Path $Root 'docs/audit/gate14a0/ITEM_ICONS.csv') -Encoding UTF8)
if ($rows.Count -ne 75 -or @($rows.ID | Select-Object -Unique).Count -ne 75) { throw 'Inventory must contain 75 unique Items.' }
function Get-Item($id) {
    $r=@($rows | Where-Object ID -eq $id)
    if ($r.Count -ne 1 -or $id -notmatch '^[a-z0-9_]+$') { throw 'Unknown or ambiguous Registry ID' }; return $r[0]
}
function Get-Model($id) {
    $r=Get-Item $id
    if ((Get-Category $r) -eq 'BlockItem') { throw 'BLOCK MODEL / 暂不处理' }
    $p=Join-Path $assets "models/item/$id.json"
    if (!(Test-Path $p)) { throw '缺失model' }
    $m=Get-Content $p -Raw | ConvertFrom-Json
    if ($m.parent -notin @('minecraft:item/generated','minecraft:item/handheld') -or !$m.textures.layer0 -or @($m.textures.PSObject.Properties).Count -ne 1 -or $m.overrides) { throw '无效或非唯一model texture引用，需要人工检查' }
    if ($m.textures.layer0 -notmatch '^(cantonesedelight|minecraft):item/[a-z0-9_]+$') { throw '无效texture引用' }
    return $m
}
function Get-Texture($id) {
    $m=Get-Model $id
    if ($m.textures.layer0 -like 'minecraft:*') { return $null }
    return Join-Path $assets ('textures/'+$m.textures.layer0.Split(':')[1]+'.png')
}
function Read-Png([byte[]]$bytes) {
    if ($bytes.Length -lt 33 -or [BitConverter]::ToString($bytes[0..7]) -ne '89-50-4E-47-0D-0A-1A-0A') { throw '非PNG或损坏PNG' }
    [IconPng]::Check($bytes)
    $stream=[IO.MemoryStream]::new($bytes,$false)
    try { $img=[Drawing.Image]::FromStream($stream,$true,$true)
        try { if ($img.Width -ne 16 -or $img.Height -ne 16) { throw "尺寸必须精确16×16，收到 $($img.Width)×$($img.Height)；不自动Resize" }; return [Drawing.Bitmap]::new($img) } finally { $img.Dispose() }
    } finally { $stream.Dispose() }
}
Add-Type -TypeDefinition @'
public static class IconPng {
 public static void Check(byte[] b) {
  int p=8; bool end=false;
  while(p<b.Length) {
   if(b.Length-p<12) throw new System.Exception("PNG truncated chunk");
   uint n=((uint)b[p]<<24)|((uint)b[p+1]<<16)|((uint)b[p+2]<<8)|b[p+3];
   if(n>int.MaxValue || n>b.Length-p-12) throw new System.Exception("PNG invalid chunk length");
   uint crc=0xffffffff;
   for(int i=p+4;i<p+8+(int)n;i++) { crc^=b[i]; for(int k=0;k<8;k++) crc=(crc&1)!=0 ? (crc>>1)^0xedb88320 : crc>>1; }
   int q=p+8+(int)n; uint expected=((uint)b[q]<<24)|((uint)b[q+1]<<16)|((uint)b[q+2]<<8)|b[q+3];
   if((crc^0xffffffff)!=expected) throw new System.Exception("PNG CRC mismatch / corrupted PNG");
   string type=System.Text.Encoding.ASCII.GetString(b,p+4,4); p=q+4;
   if(type=="acTL") throw new System.Exception("Animated PNG is not supported");
   if(type=="IEND") { end=true; break; }
  }
  if(!end || p!=b.Length) throw new System.Exception("PNG missing IEND or trailing data");
 }
}
'@
function Get-Status($r) {
    if ((Get-Category $r) -eq 'BlockItem') { return 'BLOCK MODEL / 暂不处理' }
    if ($state.items.ContainsKey($r.ID)) { return $state.items[$r.ID].status }; return $r.Classification
}
function Get-Validation($id) {
    try { $m=Get-Model $id; $p=Get-Texture $id
        if (!$p) { $image=Read-Png (Get-VanillaBytes $id); $image.Dispose(); return 'Vanilla代理食物图标' }
        if (!(Test-Path $p)) { return '缺失texture' }
        $img=Read-Png ([IO.File]::ReadAllBytes($p)); $img.Dispose()
        if ($m.textures.layer0 -like '*placeholder_*') { return 'placeholder_* 开发图' }; return 'PASS · 16×16 PNG / model有效'
    } catch { return $_.Exception.Message }
}
function Restore-Entry($e) {
    foreach ($f in $e.files) {
        $path=Join-Path $Root $f.path
        if ($f.existed) { Write-Atomic $path ([IO.File]::ReadAllBytes((Join-Path $data $f.backup))) }
        elseif (Test-Path $path) { Remove-Item -LiteralPath $path }
    }
}
# Recover an interrupted transaction before accepting another submission.
. "$PSScriptRoot/ModelSubmission.ps1"
function Restore-Status($e) {
    $bucket=$state.items; if ($e.kind -eq 'BLOCK_MODEL') { $bucket=$state.models }
    if ($e.previous) { $bucket[$e.id]=$e.previous } else { $bucket.Remove($e.id) }
}
foreach ($e in @($state.history | Where-Object phase -eq 'PREPARED')) { Restore-Entry $e; Restore-Status $e; $e.phase='RECOVERED'; Save-State }
function Submit-Icon($id,$source) {
    $m=Get-Model $id
    if ([IO.Path]::GetExtension($source) -ine '.png') { throw '只接受PNG文件' }
    $bytes=[IO.File]::ReadAllBytes($source); $img=Read-Png $bytes; $img.Dispose()
    $target=Join-Path $assets "textures/item/$id.png"
    # Canonical target must not already be referenced by another item.
    foreach ($r in $rows) { if ($r.ID -ne $id -and (Get-Category $r) -ne 'BlockItem') { $other=Get-Model $r.ID; if ($other.textures.layer0 -eq "cantonesedelight:item/$id") { throw '目标被其他Item共享；拒绝覆盖' } } }
    $modelPath=Join-Path $assets "models/item/$id.json"
    $key=[guid]::NewGuid().ToString(); New-Item -ItemType Directory "$data/$key" | Out-Null
    $files=@(); foreach ($path in @($target,$modelPath)) {
        $relative=$path.Substring($Root.Length+1); $backup="$key/$([IO.Path]::GetFileName($path)).bak"
        $exists=Test-Path $path; if ($exists) { [IO.File]::Copy($path,"$data/$backup") }
        $files+=@{path=$relative;backup=$backup;existed=$exists;after=''}
    }
    $previous=$null; if ($state.items.ContainsKey($id)) { $previous=$state.items[$id] }
    $e=@{id=$id;time=[DateTimeOffset]::Now.ToString('o');phase='PREPARED';files=$files;previous=$previous}
    $state.history+= $e; Save-State
    try {
        Write-Atomic $target $bytes
        $m.textures.layer0="cantonesedelight:item/$id"
        Write-Atomic $modelPath ([Text.Encoding]::UTF8.GetBytes(($m | ConvertTo-Json -Depth 20)))
        foreach ($f in $files) { $f.after=(Get-FileHash (Join-Path $Root $f.path) -Algorithm SHA256).Hash }
        $state.items[$id]=@{status='READY FOR REVIEW';review='PENDING · Owner确认后才是FINAL';submitted=$e.time}
        $e.phase='COMMITTED'; Save-State
    } catch { Restore-Entry $e; $e.phase='ROLLED BACK'; if ($previous) { $state.items[$id]=$previous } else { $state.items.Remove($id) }; Save-State; throw }
}
function Undo-Last {
    $e=@($state.history | Where-Object phase -eq 'COMMITTED') | Select-Object -Last 1
    if (!$e) { throw '没有可以撤销的提交' }
    foreach ($f in $e.files) { $p=Join-Path $Root $f.path; if (!(Test-Path $p) -or (Get-FileHash $p -Algorithm SHA256).Hash -ne $f.after) { throw '提交后文件已被外部修改，拒绝覆盖。请先人工核对。' } }
    $e.phase='PREPARED'; Save-State; Restore-Entry $e
    Restore-Status $e
    $e.phase='UNDONE'; Save-State
}
function Get-Preview($id,$size) {
    $canvas=[Drawing.Bitmap]::new($size,$size); $g=[Drawing.Graphics]::FromImage($canvas)
    try { $p=Get-Texture $id; if (!$p -or (Test-Path $p)) {
        if ($p) { $img=Read-Png ([IO.File]::ReadAllBytes($p)) } else { $img=Read-Png (Get-VanillaBytes $id) }
        try { $g.InterpolationMode=[Drawing.Drawing2D.InterpolationMode]::NearestNeighbor; $g.PixelOffsetMode=[Drawing.Drawing2D.PixelOffsetMode]::Half; $g.DrawImage($img,[Drawing.Rectangle]::new(0,0,$size,$size),0,0,16,16,[Drawing.GraphicsUnit]::Pixel) } finally { $img.Dispose() }
    } } catch {} finally { $g.Dispose() }; return ,$canvas
}
function Export-Sheet($selected,$path) {
    $width=1000; $height=[Math]::Max(180,[Math]::Ceiling($selected.Count/5)*180)
    $bmp=[Drawing.Bitmap]::new($width,$height); $g=[Drawing.Graphics]::FromImage($bmp); $font=[Drawing.Font]::new('Microsoft YaHei',9)
    try { $g.Clear([Drawing.Color]::White); $n=0
        foreach ($r in $selected) { $x=($n%5)*200; $y=[Math]::Floor($n/5)*180; $icon=Get-Preview $r.ID 64
            try { $g.DrawImageUnscaled($icon,$x+8,$y+8) } finally { $icon.Dispose() }
            $g.DrawString("$($r.Name)`n$($r.ID)`n$(Get-Status $r)",$font,[Drawing.Brushes]::Black,[Drawing.RectangleF]::new($x+8,$y+76,190,100)); $n++
        }; $bmp.Save($path,[Drawing.Imaging.ImageFormat]::Png)
    } finally { $font.Dispose(); $g.Dispose(); $bmp.Dispose() }
}
if ($Library) { return }
Add-Type -AssemblyName System.Windows.Forms
[Windows.Forms.Application]::EnableVisualStyles()
$form=[Windows.Forms.Form]::new(); $form.Text='Cantonese Delight Item Icon Submission Console · Gate14A.0.5'; $form.Size=[Drawing.Size]::new(1450,900)
$bar=[Windows.Forms.FlowLayoutPanel]::new(); $bar.Dock='Top'; $bar.Height=72
$status=[Windows.Forms.ComboBox]::new(); $status.DropDownStyle='DropDownList'; $status.Width=160; $status.Items.AddRange(@('ALL','PLACEHOLDER','NEEDS POLISH','SUBMITTED','READY FOR REVIEW','FINAL')); $status.SelectedIndex=0
$category=[Windows.Forms.ComboBox]::new(); $category.DropDownStyle='DropDownList'; $category.Width=160; $category.Items.AddRange(@('ALL','Ingredient','Condiment','Bottle','Raw Preparation','Whole Roast','Portion','Finished Dish','Tool','Cookbook')); $category.SelectedIndex=0
$bar.Controls.AddRange(@($status,$category))
$tabs=[Windows.Forms.TabControl]::new(); $tabs.Dock='Fill'
$work=[Windows.Forms.TabPage]::new('Item工作台'); $overview=[Windows.Forms.TabPage]::new('Overview'); $tabs.TabPages.AddRange(@($work,$overview))
$modelTab=[Windows.Forms.TabPage]::new('Model Submission'); $tabs.TabPages.Add($modelTab)
$modelPanel=[Windows.Forms.FlowLayoutPanel]::new(); $modelPanel.Dock='Fill'; $modelPanel.AutoScroll=$true; $modelPanel.FlowDirection='TopDown'; $modelPanel.WrapContents=$false; $modelTab.Controls.Add($modelPanel)
$list=[Windows.Forms.FlowLayoutPanel]::new(); $list.Dock='Fill'; $list.AutoScroll=$true; $list.FlowDirection='TopDown'; $list.WrapContents=$false; $work.Controls.Add($list)
$grid=[Windows.Forms.FlowLayoutPanel]::new(); $grid.Dock='Fill'; $grid.AutoScroll=$true; $overview.Controls.Add($grid)
$info=[Windows.Forms.Label]::new(); $info.Dock='Bottom'; $info.Height=45
$form.Controls.AddRange(@($tabs,$bar,$info))
function Show-Error($err) { [Windows.Forms.MessageBox]::Show([string]$err,'操作结果') | Out-Null }
function Refresh-Console {
    Refresh-Models
    $script:rows=@(Import-Csv (Join-Path $Root 'docs/audit/gate14a0/ITEM_ICONS.csv') -Encoding UTF8)
    foreach ($panel in @($list,$grid)) { foreach ($c in @($panel.Controls)) { foreach ($p in @($c.Controls)) { if ($p -is [Windows.Forms.PictureBox] -and $p.Image) { $p.Image.Dispose() } }; $c.Dispose() }; $panel.Controls.Clear() }
    $script:selected=@($rows | Where-Object { (Get-Category $_) -ne 'BlockItem' -and ($category.Text -eq 'ALL' -or (Get-Category $_) -eq $category.Text) -and ($status.Text -eq 'ALL' -or (Get-Status $_) -eq $status.Text -or ($status.Text -eq 'SUBMITTED' -and $state.items.ContainsKey($_.ID))) })
    foreach ($r in $selected) {
        $id=$r.ID; $block=(Get-Category $r) -eq 'BlockItem'
        $row=[Windows.Forms.FlowLayoutPanel]::new(); $row.Size=[Drawing.Size]::new(1370,112)
        foreach ($size in @(16,64)) { $pic=[Windows.Forms.PictureBox]::new(); $pic.Size=[Drawing.Size]::new($size,$size); $pic.Image=Get-Preview $id $size; $row.Controls.Add($pic) }
        $label=[Windows.Forms.Label]::new(); $label.Size=[Drawing.Size]::new(340,105); $label.Text="$($r.Name) | $id`n$(Get-Category $r) | $(Get-Status $r)`n$(Get-Series $id)"; $row.Controls.Add($label)
        $drop=[Windows.Forms.Button]::new(); $drop.Size=[Drawing.Size]::new(145,80); $drop.Text='拖入PNG / 点击选择'; $drop.Tag=$id; $drop.AllowDrop=!$block; $drop.Enabled=!$block
        $drop.Add_DragEnter({ if ($_.Data.GetDataPresent([Windows.Forms.DataFormats]::FileDrop)) { $_.Effect='Copy' } })
        $drop.Add_DragDrop({ try { $paths=@($_.Data.GetData([Windows.Forms.DataFormats]::FileDrop)); if ($paths.Count -ne 1) { throw '每次只允许一个PNG' }; Submit-Icon $this.Tag $paths[0]; Refresh-Console } catch { Show-Error $_ } })
        $drop.Add_Click({ $d=[Windows.Forms.OpenFileDialog]::new(); $d.Filter='PNG|*.png'; if ($d.ShowDialog() -eq 'OK') { try { Submit-Icon $this.Tag $d.FileName; Refresh-Console } catch { Show-Error $_ } }; $d.Dispose() }); $row.Controls.Add($drop)
        $v=[Windows.Forms.Label]::new(); $v.Size=[Drawing.Size]::new(320,100); $review='PENDING'; if ($state.items.ContainsKey($id)) { $review=$state.items[$id].review }; $v.Text="Validation: $(Get-Validation $id)`nReview: $review"; $row.Controls.Add($v)
        $confirm=[Windows.Forms.Button]::new(); $confirm.Text='Owner确认FINAL'; $confirm.Tag=$id; $confirm.Width=140; $confirm.Enabled=(!$block -and (Get-Validation $id) -like 'PASS*')
        $confirm.Add_Click({ if ([Windows.Forms.MessageBox]::Show('确认此图标已经通过人工美术评审？','Owner FINAL','YesNo') -eq 'Yes') { $state.items[$this.Tag]=@{status='FINAL';review='Owner approved'}; Save-State; Refresh-Console } }); $row.Controls.Add($confirm)
        $list.Controls.Add($row)
        $card=[Windows.Forms.Panel]::new(); $card.Size=[Drawing.Size]::new(220,175); $p=[Windows.Forms.PictureBox]::new(); $p.Size=[Drawing.Size]::new(64,64); $p.Image=Get-Preview $id 64; $card.Controls.Add($p)
        $l=[Windows.Forms.Label]::new(); $l.Top=66; $l.Size=[Drawing.Size]::new(215,105); $l.Text="$($r.Name)`n$id`n$(Get-Status $r)"; $card.Controls.Add($l); $grid.Controls.Add($card)
    }
    $last=$state.history | Select-Object -Last 1
    $info.Text="68 Item图标（Block模型请到Model Submission）；当前 $($selected.Count)项。最近：$($last.id) $($last.time) $($last.phase)`n$(@($last.files | ForEach-Object path) -join ' ; ')"
}
foreach ($text in @('刷新 / 同步清单','Undo Last Submission','Export Contact Sheet','Git状态')) {
    $b=[Windows.Forms.Button]::new(); $b.Text=$text; $b.AutoSize=$true
    $b.Add_Click({ try { switch ($this.Text) {
        'Undo Last Submission' { Undo-Last; Refresh-Console }
        'Export Contact Sheet' { $d=[Windows.Forms.SaveFileDialog]::new(); $d.Filter='PNG|*.png'; $d.FileName='item-contact-sheet.png'; if ($d.ShowDialog() -eq 'OK') { Export-Sheet $selected $d.FileName }; $d.Dispose() }
        'Git状态' { $result=& git -c "safe.directory=$Root" -C $Root status --short 2>&1; Show-Error ($result -join "`n") }
        default { Refresh-Console }
    } } catch { Show-Error $_ } }); $bar.Controls.Add($b)
}
$status.Add_SelectedIndexChanged({ Refresh-Console }); $category.Add_SelectedIndexChanged({ Refresh-Console })
Refresh-Console
if ($SmokeTest) { $form.Add_Shown({ Show-ModelScreenshotWindow 'wok'; $form.Close() }) }
[Windows.Forms.Application]::Run($form)
if ($sessionLock) { $sessionLock.Dispose() }
