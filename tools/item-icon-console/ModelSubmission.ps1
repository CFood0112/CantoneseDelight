# Block model submission: independent state, shared transaction journal/Undo.
function Get-BlockModelNames {
    return @(Get-ChildItem -LiteralPath "$assets/models/block" -Filter '*.json' -File | Sort-Object Name | ForEach-Object BaseName)
}
function Get-BlockModelTarget($name) {
    if ($name -notmatch '^[a-z0-9_]+$' -or $name -cnotin (Get-BlockModelNames)) { throw '未知模型资产名称：请选择已有的block model行' }
    return Join-Path $assets "models/block/$name.json"
}
function Test-ResourceName($value) {
    return ($value -is [string] -and $value -match '^(?:[a-z0-9_.-]+:)?[a-z0-9_./-]+$' -and $value -notmatch '(^|/)\.\.(/|$)')
}
function Test-Vector($v,$length) {
    if ($v -isnot [array] -or $v.Count -ne $length) { return $false }
    foreach ($n in $v) { if ($n -isnot [ValueType] -or $n -is [bool] -or [double]::IsNaN([double]$n) -or [double]::IsInfinity([double]$n)) { return $false } }
    return $true
}
function Read-BlockModel([byte[]]$bytes) {
    $text=[Text.UTF8Encoding]::new($false,$true).GetString($bytes).TrimStart([char]0xfeff)
    try { $m=ConvertFrom-Json -InputObject $text -ErrorAction Stop } catch { throw "无效JSON：$($_.Exception.Message)" }
    if ($m -isnot [pscustomobject] -or $text.TrimStart()[0] -ne '{') { throw '模型必须是JSON对象' }
    if ($m.PSObject.Properties.Name -contains 'parent' -and !(Test-ResourceName $m.parent)) { throw 'parent必须是有效资源名称' }
    $hasElements=$m.PSObject.Properties.Name -contains 'elements'
    if (!$m.parent -and (!$hasElements -or $m.elements.Count -eq 0)) { throw '不是Java模型：需要parent或非空elements，拒绝普通JSON' }
    foreach ($bad in @('variants','multipart','minecraft:geometry','geometry')) { if ($m.PSObject.Properties.Name -contains $bad) { throw '不接受blockstate或Bedrock模型JSON' } }
    if ($m.PSObject.Properties.Name -contains 'textures') {
        if ($m.textures -isnot [pscustomobject]) { throw 'textures必须是对象' }
        foreach ($p in $m.textures.PSObject.Properties) { if (!(Test-ResourceName $p.Value) -and !($p.Value -is [string] -and $p.Value -match '^#[a-zA-Z0-9_]+$')) { throw "无效texture引用：$($p.Name)" } }
    }
    if ($hasElements) {
        if ($m.elements -isnot [array]) { throw 'elements必须是数组' }
        foreach ($e in $m.elements) {
            if ($e -isnot [pscustomobject] -or !(Test-Vector $e.from 3) -or !(Test-Vector $e.to 3)) { throw '每个element需要三个数值的from/to' }
            foreach ($n in @($e.from)+@($e.to)) { if ($n -lt -16 -or $n -gt 32) { throw 'element坐标必须在Java模型范围-16到32之间' } }
            if ($e.faces -isnot [pscustomobject] -or @($e.faces.PSObject.Properties).Count -eq 0) { throw 'element需要有效faces对象' }
            foreach ($face in $e.faces.PSObject.Properties) {
                if ($face.Name -notin @('north','south','east','west','up','down') -or $face.Value -isnot [pscustomobject]) { throw '无效face方向或结构' }
                $f=$face.Value
                if (!(Test-ResourceName $f.texture) -and !($f.texture -is [string] -and $f.texture -match '^#[a-zA-Z0-9_]+$')) { throw 'face缺失或无效texture引用' }
                if ($f.PSObject.Properties.Name -contains 'uv' -and !(Test-Vector $f.uv 4)) { throw 'face uv必须含四个数值' }
                if ($f.PSObject.Properties.Name -contains 'rotation' -and $f.rotation -notin @(0,90,180,270)) { throw 'face rotation必须是0/90/180/270' }
            }
        }
    }
    return $m
}
function Normalize-ModelTexture($ref) {
    if ($ref.StartsWith('#')) { return $ref }
    if (!(Test-ResourceName $ref)) { throw "无效纹理名称：$ref" }
    if ($ref.Contains(':')) { $parts=$ref.Split(':'); $ns=$parts[0]; $path=$parts[1] }
    else { $ns='cantonesedelight'; $path=$ref }
    if ($ns -eq 'cantonesedelight' -and !$path.StartsWith('block/')) { $path="block/$path" }
    if ($path.StartsWith('/') -or $path -match '(^|/)\.{1,2}(/|$)') { throw "不安全的纹理路径：$ref" }
    return "${ns}:$path"
}
function Resolve-ModelTexture($model,$ref,$seen=@()) {
    if (!$ref.StartsWith('#')) { return Normalize-ModelTexture $ref }
    $key=$ref.Substring(1)
    if ($key -in $seen) { throw "纹理引用循环：$ref" }
    $property=$model.textures.PSObject.Properties[$key]
    if (!$property) { throw "缺少纹理变量：$ref（暂不解析父模型继承变量）" }
    return Resolve-ModelTexture $model $property.Value (@($seen)+$key)
}
function Read-ModelPng([byte[]]$bytes) {
    if ($bytes.Length -lt 33 -or [BitConverter]::ToString($bytes[0..7]) -ne '89-50-4E-47-0D-0A-1A-0A') { throw '模型纹理不是有效PNG' }
    [IconPng]::Check($bytes)
    $stream=[IO.MemoryStream]::new($bytes,$false)
    try { $img=[Drawing.Image]::FromStream($stream,$true,$true); try { if ($img.Width -lt 1 -or $img.Height -lt 1) { throw '无效PNG尺寸' } } finally { $img.Dispose() } } finally { $stream.Dispose() }
}
function Get-ModelSubmissionPlan($name,[string[]]$sources,[switch]$AllowMissing) {
    $target=Get-BlockModelTarget $name
    if (!$sources -or $sources.Count -eq 0) { throw '请选择一个JSON和/或模型PNG纹理' }
    $json=@($sources | Where-Object { [IO.Path]::GetExtension($_) -ieq '.json' })
    $png=@($sources | Where-Object { [IO.Path]::GetExtension($_) -ieq '.png' })
    if ($json.Count -gt 1 -or $json.Count+$png.Count -ne $sources.Count) { throw '只接受至多一个JSON及多张PNG' }
    $bytes=[IO.File]::ReadAllBytes($target); if ($json.Count) { $bytes=[IO.File]::ReadAllBytes($json[0]) }
    $model=Read-BlockModel $bytes; $changed=$false
    foreach ($p in $model.textures.PSObject.Properties) { $normalized=Normalize-ModelTexture $p.Value; if ($normalized -cne $p.Value) { $p.Value=$normalized; $changed=$true } }
    foreach ($e in $model.elements) { foreach ($f in $e.faces.PSObject.Properties) { $normalized=Normalize-ModelTexture $f.Value.texture; if ($normalized -cne $f.Value.texture) { $f.Value.texture=$normalized; $changed=$true } } }
    $refs=@(); foreach ($p in $model.textures.PSObject.Properties) { $refs+=Resolve-ModelTexture $model $p.Value }
    foreach ($e in $model.elements) { foreach ($f in $e.faces.PSObject.Properties) { $refs+=Resolve-ModelTexture $model $f.Value.texture } }
    $refs=@($refs | Select-Object -Unique)
    $writes=@(); if ($json.Count -or $changed) { if ($changed) { $bytes=[Text.Encoding]::UTF8.GetBytes(($model | ConvertTo-Json -Depth 100)) }; $writes+=@{target=$target;bytes=$bytes} }
    $provided=@{}
    foreach ($file in $png) {
        $base=[IO.Path]::GetFileNameWithoutExtension($file)
        $matches=@($refs | Where-Object { $_ -clike 'cantonesedelight:block/*' -and [IO.Path]::GetFileName($_) -ceq $base })
        if ($matches.Count -ne 1) { throw "PNG无法唯一对应JSON中的本模组block纹理：$base" }
        $ref=$matches[0]; if ($provided.ContainsKey($ref)) { throw "重复提交纹理：$ref" }
        $pngBytes=[IO.File]::ReadAllBytes($file); Read-ModelPng $pngBytes
        $provided[$ref]=$true
        $writes+=@{target=(Join-Path $assets ('textures/'+$ref.Split(':')[1]+'.png'));bytes=$pngBytes}
    }
    $missing=@()
    foreach ($ref in $refs) {
        if ($ref -clike 'cantonesedelight:*' -and !$provided.ContainsKey($ref)) {
            $path=Join-Path $assets ('textures/'+$ref.Split(':')[1]+'.png')
            if (!(Test-Path -LiteralPath $path)) { $missing+=$ref } else { Read-ModelPng ([IO.File]::ReadAllBytes($path)) }
        }
    }
    if ($missing.Count -and !$AllowMissing) { throw "缺少纹理：$($missing -join ', ')；请通过纹理PNG入口补交" }
    return ,$writes
}
function Submit-BlockModel($name,[string[]]$source) {
    $writes=Get-ModelSubmissionPlan $name $source
    $key=[guid]::NewGuid().ToString(); New-Item -ItemType Directory "$data/$key" | Out-Null
    $files=@(); $index=0
    foreach ($w in $writes) {
        $exists=Test-Path -LiteralPath $w.target; $backup="$key/$index.bak"; $index++
        if ($exists) { [IO.File]::Copy($w.target,"$data/$backup") }
        $files+=@{path=$w.target.Substring($Root.Length+1);backup=$backup;existed=$exists;after=''}
    }
    $previous=$null; if ($state.models.ContainsKey($name)) { $previous=$state.models[$name] }
    $e=@{kind='BLOCK_MODEL';id=$name;time=[DateTimeOffset]::Now.ToString('o');phase='PREPARED';previous=$previous;files=$files}
    $state.history+=$e; Save-State
    try {
        foreach ($w in $writes) { New-Item -ItemType Directory -Force ([IO.Path]::GetDirectoryName($w.target)) | Out-Null; Write-Atomic $w.target $w.bytes }
        foreach ($f in $files) { $f.after=(Get-FileHash (Join-Path $Root $f.path) -Algorithm SHA256).Hash }
        $state.models[$name]=@{status='READY FOR REVIEW';validation='PASS · Java model + local textures';submitted=$e.time}
        $e.phase='COMMITTED'; Save-State
    } catch { Restore-Entry $e; Restore-Status $e; $e.phase='ROLLED BACK'; Save-State; throw }
}
function Get-PendingModelPath($name) {
    $null=Get-BlockModelTarget $name
    return Join-Path $data "pending-$name.json"
}
function Submit-ModelJson($name,[string[]]$sources) {
    if ($sources.Count -ne 1 -or [IO.Path]::GetExtension($sources[0]) -ine '.json') { throw '模型JSON入口只接受一个.json文件；PNG请使用右侧入口' }
    $pending=Get-PendingModelPath $name
    # Validate structure, references and existing textures before staging anything.
    $null=Get-ModelSubmissionPlan $name $sources -AllowMissing
    $missing=$false
    try { $null=Get-ModelSubmissionPlan $name $sources } catch { if ($_.Exception.Message -like '缺少纹理：*') { $missing=$true } else { throw } }
    if ($missing) { Write-Atomic $pending ([IO.File]::ReadAllBytes($sources[0])) }
    else { Submit-BlockModel $name $sources; if (Test-Path $pending) { Remove-Item -LiteralPath $pending } }
}
function Submit-ModelTextures($name,[string[]]$sources) {
    if (!$sources -or @($sources | Where-Object { [IO.Path]::GetExtension($_) -ine '.png' }).Count) { throw '纹理PNG入口只接受一张或多张.png文件；JSON请使用左侧入口' }
    $pending=Get-PendingModelPath $name
    $batch=@($sources); if (Test-Path $pending) { $batch=@($pending)+$batch }
    Submit-BlockModel $name $batch
    if (Test-Path $pending) { Remove-Item -LiteralPath $pending }
}
function Get-ModelScreenshotPath($name) {
    $null=Get-BlockModelTarget $name
    return Join-Path $data "screenshots/$name.image"
}
function Import-ModelScreenshot($name,$source) {
    $path=Get-ModelScreenshotPath $name
    if ([IO.Path]::GetExtension($source) -notin @('.png','.jpg','.jpeg','.bmp')) { throw '截图只接受PNG、JPG或BMP' }
    if ((Get-ItemProperty -LiteralPath $source).Length -gt 20MB) { throw '截图不能超过20MB' }
    $bytes=[IO.File]::ReadAllBytes($source); $stream=[IO.MemoryStream]::new($bytes,$false)
    try {
        $image=[Drawing.Image]::FromStream($stream,$true,$true)
        try { if ($image.Width -gt 8192 -or $image.Height -gt 8192 -or [long]$image.Width*$image.Height -gt 32MB) { throw '截图尺寸过大：每边最多8192，最多3200万像素' } } finally { $image.Dispose() }
    } finally { $stream.Dispose() }
    New-Item -ItemType Directory -Force ([IO.Path]::GetDirectoryName($path)) | Out-Null
    Write-Atomic $path $bytes
}
function Get-ModelScreenshot($name,$size) {
    $path=Get-ModelScreenshotPath $name
    if (!(Test-Path $path)) { return $null }
    $stream=$null; $image=$null; $bmp=$null; $g=$null
    try {
        $stream=[IO.MemoryStream]::new([IO.File]::ReadAllBytes($path),$false)
        $image=[Drawing.Image]::FromStream($stream,$true,$true)
        $bmp=[Drawing.Bitmap]::new($size,$size); $g=[Drawing.Graphics]::FromImage($bmp)
        $scale=[Math]::Min($size/$image.Width,$size/$image.Height)
        $w=[Math]::Max(1,[int]($image.Width*$scale)); $h=[Math]::Max(1,[int]($image.Height*$scale))
        $g.InterpolationMode=[Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
        $g.PixelOffsetMode=[Drawing.Drawing2D.PixelOffsetMode]::Half
        $g.DrawImage($image,[Drawing.Rectangle]::new([int](($size-$w)/2),[int](($size-$h)/2),$w,$h),0,0,$image.Width,$image.Height,[Drawing.GraphicsUnit]::Pixel)
        return ,$bmp
    } catch { if ($bmp) { $bmp.Dispose() }; return $null }
    finally { if ($g) { $g.Dispose() }; if ($image) { $image.Dispose() }; if ($stream) { $stream.Dispose() } }
}
function Show-ModelScreenshotWindow($name) {
    $dialog=[Windows.Forms.Form]::new(); $dialog.Text="模型截图 · $name"; $dialog.ClientSize=[Drawing.Size]::new(520,610); $dialog.StartPosition='CenterParent'; $dialog.AllowDrop=$true
    $picture=[Windows.Forms.PictureBox]::new(); $picture.Location=[Drawing.Point]::new(10,10); $picture.Size=[Drawing.Size]::new(500,500); $picture.Image=Get-ModelScreenshot $name 500
    $hint=[Windows.Forms.Label]::new(); $hint.Location=[Drawing.Point]::new(10,515); $hint.Size=[Drawing.Size]::new(500,40); $hint.Text='拖入一张截图，或点击导入。PNG / JPG / BMP，最多20MB。仅作手动参考图，不随模型自动更新。'
    $pick=[Windows.Forms.Button]::new(); $pick.Text='导入截图'; $pick.Location=[Drawing.Point]::new(10,565); $pick.Width=140
    $remove=[Windows.Forms.Button]::new(); $remove.Text='移除截图'; $remove.Location=[Drawing.Point]::new(165,565); $remove.Width=140
    $dialog.Tag=$name
    $pick.Add_Click({ $file=[Windows.Forms.OpenFileDialog]::new(); $file.Filter='截图|*.png;*.jpg;*.jpeg;*.bmp'; try { if ($file.ShowDialog() -eq 'OK') { Import-ModelScreenshot $dialog.Tag $file.FileName; if ($picture.Image) { $picture.Image.Dispose() }; $picture.Image=Get-ModelScreenshot $dialog.Tag 500 } } catch { Show-Error $_ } finally { $file.Dispose() } })
    $dialog.Add_DragEnter({ if ($_.Data.GetDataPresent([Windows.Forms.DataFormats]::FileDrop)) { $_.Effect='Copy' } })
    $dialog.Add_DragDrop({ try { $files=@($_.Data.GetData([Windows.Forms.DataFormats]::FileDrop)); if ($files.Count -ne 1) { throw '每次只导入一张截图' }; Import-ModelScreenshot $this.Tag $files[0]; if ($picture.Image) { $picture.Image.Dispose() }; $picture.Image=Get-ModelScreenshot $this.Tag 500 } catch { Show-Error $_ } })
    $remove.Add_Click({ $path=Get-ModelScreenshotPath $dialog.Tag; if (Test-Path $path) { Remove-Item -LiteralPath $path }; if ($picture.Image) { $picture.Image.Dispose(); $picture.Image=$null } })
    $dialog.Controls.AddRange(@($picture,$hint,$pick,$remove))
    if ($SmokeTest) { $dialog.Add_Shown({ $this.Close() }) }
    try { $null=$dialog.ShowDialog($form) } finally { if ($picture.Image) { $picture.Image.Dispose() }; $dialog.Dispose() }
    Refresh-Models
}
function Refresh-Models {
    foreach ($c in @($modelPanel.Controls)) { foreach ($child in @($c.Controls)) { if ($child -is [Windows.Forms.PictureBox] -and $child.Image) { $child.Image.Dispose() } }; $c.Dispose() }; $modelPanel.Controls.Clear()
    $hint=[Windows.Forms.Label]::new(); $hint.Size=[Drawing.Size]::new(1300,45); $hint.Text='先拖JSON到模型入口，再拖多张PNG到纹理入口。缺图JSON暂存本地，补齐后整批写入；生产模型保持完整。顶部Undo撤销最近一次正式提交。'; $modelPanel.Controls.Add($hint)
    foreach ($name in Get-BlockModelNames) {
        $row=[Windows.Forms.FlowLayoutPanel]::new(); $row.Size=[Drawing.Size]::new(1330,90)
        $thumb=[Windows.Forms.PictureBox]::new(); $thumb.Size=[Drawing.Size]::new(80,80); $thumb.Image=Get-ModelScreenshot $name 80; $thumb.Tag=$name; $thumb.Cursor=[Windows.Forms.Cursors]::Hand
        $thumb.Add_Click({ Show-ModelScreenshotWindow $this.Tag }); $row.Controls.Add($thumb)
        $shot=[Windows.Forms.Button]::new(); $shot.Text='模型截图'; $shot.Size=[Drawing.Size]::new(90,60); $shot.Tag=$name; $shot.Add_Click({ Show-ModelScreenshotWindow $this.Tag }); $row.Controls.Add($shot)
        $label=[Windows.Forms.Label]::new(); $label.Size=[Drawing.Size]::new(650,85)
        $s='NOT SUBMITTED'; if ($state.models.ContainsKey($name)) { $s=$state.models[$name].status }
        $check=''; $jsonPath=Get-BlockModelTarget $name; $pending=Get-PendingModelPath $name
        if (Test-Path $pending) { $jsonPath=$pending; $s='WAITING FOR TEXTURES（JSON已暂存）' }
        try { $null=Get-ModelSubmissionPlan $name @($jsonPath); $check='PASS · 模型与本地纹理' } catch { $check=$_.Exception.Message }
        $label.Text="$name | Model状态：$s`nassets/cantonesedelight/models/block/$name.json`nValidation：$check"; $row.Controls.Add($label)
        foreach ($mode in @('JSON','PNG')) {
            $button=[Windows.Forms.Button]::new(); $button.Text="拖入$mode / 点击选择"; $button.Size=[Drawing.Size]::new(220,60); $button.Tag=@{name=$name;mode=$mode}; $button.AllowDrop=$true
            $button.Add_DragEnter({ if ($_.Data.GetDataPresent([Windows.Forms.DataFormats]::FileDrop)) { $_.Effect='Copy' } })
            $button.Add_DragDrop({ try { $paths=@($_.Data.GetData([Windows.Forms.DataFormats]::FileDrop)); if ($this.Tag.mode -eq 'JSON') { Submit-ModelJson $this.Tag.name $paths } else { Submit-ModelTextures $this.Tag.name $paths }; Refresh-Console } catch { Show-Error $_ } })
            $button.Add_Click({ $d=[Windows.Forms.OpenFileDialog]::new(); $d.Filter='模型JSON|*.json'; $d.Multiselect=$false; if ($this.Tag.mode -eq 'PNG') { $d.Filter='模型纹理PNG|*.png'; $d.Multiselect=$true }; if ($d.ShowDialog() -eq 'OK') { try { if ($this.Tag.mode -eq 'JSON') { Submit-ModelJson $this.Tag.name $d.FileNames } else { Submit-ModelTextures $this.Tag.name $d.FileNames }; Refresh-Console } catch { Show-Error $_ } }; $d.Dispose() })
            $row.Controls.Add($button)
        }
        $modelPanel.Controls.Add($row)
    }
}
