$ErrorActionPreference='Stop'
$repo=Split-Path (Split-Path $PSScriptRoot)
$fixture=Join-Path $repo ('local/icon-fixture-'+[guid]::NewGuid())
New-Item -ItemType Directory -Force "$fixture/common/src/main/resources/assets", "$fixture/docs/audit/gate14a0" | Out-Null
Copy-Item "$repo/common/src/main/resources/assets/cantonesedelight" "$fixture/common/src/main/resources/assets" -Recurse
Copy-Item "$repo/docs/audit/gate14a0/ITEM_ICONS.csv" "$fixture/docs/audit/gate14a0"
# Exercise missing-texture scenarios even after Owner has submitted production Wok textures.
foreach ($texture in @('wok_iron','wok_rim','wok_handles','wok_fine_iron')) {
    $fixtureTexture=Join-Path $fixture "common/src/main/resources/assets/cantonesedelight/textures/block/$texture.png"
    if (Test-Path $fixtureTexture) { Remove-Item -LiteralPath $fixtureTexture }
}
. "$PSScriptRoot/Console.ps1" -Root $fixture -Library
function Assert($condition,$message) { if (!$condition) { throw "FAIL: $message" }; Write-Output "PASS: $message" }
Assert ($rows.Count -eq 75) '75 Items'
Assert (@($rows | Where-Object { (Get-Category $_) -eq 'BlockItem' }).Count -eq 7) '7 BlockItems / 68 icons'
$valid="$fixture/valid.png"; $bmp=[Drawing.Bitmap]::new(16,16); $bmp.SetPixel(0,0,[Drawing.Color]::Red); $bmp.Save($valid,[Drawing.Imaging.ImageFormat]::Png); $bmp.Dispose()
$original=[IO.File]::ReadAllBytes("$assets/models/item/soybean.json")
$bhash=(Get-FileHash "$assets/models/item/garlic.json").Hash
Submit-Icon 'soybean' $valid
Assert ((Get-Validation 'soybean') -like 'PASS*') 'valid PNG submitted with valid model reference'
Assert ((Get-FileHash "$assets/models/item/garlic.json").Hash -eq $bhash) 'Item A never overwrites B'
$preview=Get-Preview 'soybean' 64
Assert ($preview.GetPixel(0,0).R -eq 255 -and $preview.GetPixel(3,3).R -eq 255 -and $preview.GetPixel(4,4).A -eq 0) 'preview refreshed / nearest neighbor pixel boundaries'
$preview.Dispose()
$before=(Get-FileHash "$assets/textures/item/soybean.png").Hash
foreach ($size in @(32,64,1024)) {
    $bad="$fixture/bad.png"; $bmp=[Drawing.Bitmap]::new($size,$size); $bmp.Save($bad,[Drawing.Imaging.ImageFormat]::Png); $bmp.Dispose()
    $rejected=$false; try { Submit-Icon 'soybean' $bad } catch { $rejected=$true }
    Assert ($rejected -and (Get-FileHash "$assets/textures/item/soybean.png").Hash -eq $before) "reject ${size}x${size}, unchanged"
}
[IO.File]::WriteAllText("$fixture/bad.png",'broken'); $rejected=$false; try { Submit-Icon 'soybean' "$fixture/bad.png" } catch { $rejected=$true }; Assert $rejected 'corrupt PNG rejected'
Copy-Item $valid "$fixture/bad.txt"; $rejected=$false; try { Submit-Icon 'soybean' "$fixture/bad.txt" } catch { $rejected=$true }; Assert $rejected 'non PNG extension rejected'
. "$PSScriptRoot/Console.ps1" -Root $fixture -Library
Assert ($state.items['soybean'].status -eq 'READY FOR REVIEW') 'restart preserves worksheet and review state'
Export-Sheet @((Get-Item 'soybean')) "$fixture/sheet.png"
$sheet=[Drawing.Bitmap]::new("$fixture/sheet.png")
Assert ($sheet.GetPixel(8,8).R -eq 255 -and $sheet.GetPixel(11,11).R -eq 255 -and $sheet.GetPixel(12,12).ToArgb() -eq [Drawing.Color]::White.ToArgb()) 'contact sheet nearest neighbor'
$sheet.Dispose()
Undo-Last
Assert ([Convert]::ToBase64String([IO.File]::ReadAllBytes("$assets/models/item/soybean.json")) -eq [Convert]::ToBase64String($original)) 'Undo restores original model bytes'
Assert (!(Test-Path "$assets/textures/item/soybean.png")) 'Undo removes newly created texture'
$oldWok=[IO.File]::ReadAllBytes("$assets/models/block/wok.json")
$other=(Get-FileHash "$assets/models/block/steamer.json").Hash
$candidate="$fixture/unrelated-name.json"
[IO.File]::WriteAllText($candidate,'{"parent":"minecraft:block/cube_all","textures":{"all":"minecraft:block/stone"}}')
Submit-BlockModel 'wok' $candidate
Assert ((Get-FileHash "$assets/models/block/wok.json").Hash -eq (Get-FileHash $candidate).Hash) 'model target bound to selected asset, not filename'
Assert ((Get-FileHash "$assets/models/block/steamer.json").Hash -eq $other -and !$state.items.ContainsKey('wok')) 'model submission isolated from other models and icon state'
. "$PSScriptRoot/Console.ps1" -Root $fixture -Library
Assert ($state.models.wok.status -eq 'READY FOR REVIEW') 'model status persists after reload'
Undo-Last
Assert ([Convert]::ToBase64String([IO.File]::ReadAllBytes("$assets/models/block/wok.json")) -eq [Convert]::ToBase64String($oldWok)) 'model Undo restores exact original bytes after reload'
foreach ($invalid in @('{','{"hello":"world"}','[]','{"variants":{},"parent":"minecraft:block/cube"}','{"elements":[{"from":[0,0],"to":[16,16,16]}]}','{"parent":42}','{"parent":"../outside"}')) {
    [IO.File]::WriteAllText($candidate,$invalid)
    $rejected=$false; try { Submit-BlockModel 'wok' $candidate } catch { $rejected=$true }
    Assert ($rejected -and [Convert]::ToBase64String([IO.File]::ReadAllBytes("$assets/models/block/wok.json")) -eq [Convert]::ToBase64String($oldWok)) "invalid model rejected without writes: $invalid"
}
foreach ($name in Get-BlockModelNames) { $null=Read-BlockModel ([IO.File]::ReadAllBytes((Get-BlockModelTarget $name))) }
Assert $true 'all existing block models pass basic validator'
$wokJson=Join-Path $repo 'models/blockbench/wok.json'
$wokPng=@('wok_iron','wok_rim','wok_handles','wok_fine_iron') | ForEach-Object { Join-Path $repo "models/blockbench/textures/$_.png" }
$rejected=$false
try { Submit-BlockModel 'wok' @($wokJson) } catch { $rejected=$_.Exception.Message -like '*缺少纹理*' -and $_.Exception.Message -like '*wok_fine_iron*' }
Assert $rejected 'Wok missing textures listed before writes'
Assert ([Convert]::ToBase64String([IO.File]::ReadAllBytes("$assets/models/block/wok.json")) -eq [Convert]::ToBase64String($oldWok)) 'missing textures do not modify target'
Submit-BlockModel 'wok' (@($wokJson)+$wokPng)
$submitted=Read-BlockModel ([IO.File]::ReadAllBytes("$assets/models/block/wok.json"))
Assert ($submitted.format_version -eq '26.3' -and $submitted.textures.'3' -eq 'cantonesedelight:block/wok_iron') 'real Blockbench Wok format_version accepted and texture references normalized'
foreach ($file in $wokPng) {
    Assert ((Get-FileHash $file).Hash -eq (Get-FileHash (Join-Path $assets ('textures/block/'+[IO.Path]::GetFileName($file)))).Hash) "Wok PNG copied unchanged: $file"
}
Submit-BlockModel 'wok' @($wokPng[0])
Undo-Last
. "$PSScriptRoot/Console.ps1" -Root $fixture -Library
Undo-Last
Assert ([Convert]::ToBase64String([IO.File]::ReadAllBytes("$assets/models/block/wok.json")) -eq [Convert]::ToBase64String($oldWok)) 'Wok batch Undo restores original model after reload'
Assert (!(Test-Path "$assets/textures/block/wok_iron.png")) 'Wok batch Undo removes newly submitted PNGs'
$badPng=Join-Path $fixture 'wok_iron.png'; [IO.File]::WriteAllText($badPng,'broken PNG')
$rejected=$false; try { Submit-BlockModel 'wok' (@($wokJson,$badPng)+@($wokPng[1..3])) } catch { $rejected=$true }
Assert ($rejected -and !(Test-Path "$assets/textures/block/wok_rim.png")) 'corrupt model PNG rejects entire batch'
foreach ($bad in @('{"parent":"minecraft:block/cube","multipart":[]}','{"parent":"minecraft:block/cube","minecraft:geometry":[]}')) {
    $rejected=$false; try { $null=Read-BlockModel ([Text.Encoding]::UTF8.GetBytes($bad)) } catch { $rejected=$true }; Assert $rejected 'blockstate and Bedrock geometry remain rejected'
}
Submit-ModelJson 'wok' @($wokJson)
Assert ((Test-Path (Get-PendingModelPath 'wok')) -and [Convert]::ToBase64String([IO.File]::ReadAllBytes("$assets/models/block/wok.json")) -eq [Convert]::ToBase64String($oldWok)) 'JSON entrance stages missing-texture model without changing production copy'
. "$PSScriptRoot/Console.ps1" -Root $fixture -Library
Assert (Test-Path (Get-PendingModelPath 'wok')) 'pending JSON survives restart'
$rejected=$false; try { Submit-ModelTextures 'wok' @($wokPng[0]) } catch { $rejected=$_.Exception.Message -like '*wok_rim*' }
Assert ($rejected -and (Test-Path (Get-PendingModelPath 'wok'))) 'incomplete PNG batch lists missing names and retains pending JSON'
Submit-ModelTextures 'wok' $wokPng
Assert (!(Test-Path (Get-PendingModelPath 'wok')) -and $state.models.wok.status -eq 'READY FOR REVIEW') 'separate PNG entrance commits pending JSON and textures together'
Undo-Last
Assert ([Convert]::ToBase64String([IO.File]::ReadAllBytes("$assets/models/block/wok.json")) -eq [Convert]::ToBase64String($oldWok) -and !(Test-Path "$assets/textures/block/wok_iron.png")) 'separate entrances retain batch Undo'
Assert ($null -eq (Get-ModelScreenshot 'wok' 80)) 'model without screenshot stays blank'
$journalCount=$state.history.Count
Import-ModelScreenshot 'wok' $valid
$thumb=Get-ModelScreenshot 'wok' 80
Assert ($thumb.Width -eq 80 -and $thumb.Height -eq 80 -and $thumb.GetPixel(0,0).R -eq 255) 'screenshot import creates model thumbnail'
$thumb.Dispose()
$savedHash=(Get-FileHash (Get-ModelScreenshotPath 'wok')).Hash
$rejected=$false; try { Import-ModelScreenshot 'wok' $badPng } catch { $rejected=$true }
Assert ($rejected -and (Get-FileHash (Get-ModelScreenshotPath 'wok')).Hash -eq $savedHash) 'corrupt screenshot preserves previous image'
. "$PSScriptRoot/Console.ps1" -Root $fixture -Library
$thumb=Get-ModelScreenshot 'wok' 80
Assert ($null -ne $thumb -and $state.history.Count -eq $journalCount) 'screenshot survives restart independently of submission history'
$thumb.Dispose()
Assert ($null -eq (Get-ModelScreenshot 'steamer' 80)) 'screenshot is bound to selected model'
Assert ([Convert]::ToBase64String([IO.File]::ReadAllBytes("$assets/models/block/wok.json")) -eq [Convert]::ToBase64String($oldWok)) 'screenshot import does not change model resources'
Write-Output "Fixture retained for inspection: $fixture"
