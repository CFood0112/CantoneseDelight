$ErrorActionPreference = 'Stop'
# Deterministic development icons, deliberately simple and shared by item categories.
Add-Type -AssemblyName System.Drawing
$target = Join-Path (Split-Path $PSScriptRoot -Parent) 'common/src/main/resources/assets/cantonesedelight/textures/item'
[IO.Directory]::CreateDirectory($target) | Out-Null
foreach ($kind in @('ingredient', 'bottle', 'book', 'spatula')) {
    $bitmap = [Drawing.Bitmap]::new(16, 16)
    try {
        for ($y = 1; $y -lt 15; $y++) {
            for ($x = 1; $x -lt 15; $x++) {
                $inside = switch ($kind) {
                    'ingredient' { ([Math]::Abs($x - 7) + [Math]::Abs($y - 8)) -le 6 }
                    'bottle' { ($y -ge 6 -and $x -ge 4 -and $x -le 11) -or ($y -ge 2 -and $y -le 5 -and $x -ge 6 -and $x -le 9) }
                    'book' { $x -ge 3 -and $x -le 12 -and $y -ge 3 -and $y -le 13 }
                    'spatula' { ($x -ge 5 -and $x -le 10 -and $y -le 7) -or ($x -ge 7 -and $x -le 8 -and $y -gt 7) }
                }
                if ($inside) {
                    $shade = if (($x + $y) % 3 -eq 0) { 30 } else { 0 }
                    $rgb = switch ($kind) { 'ingredient' { @(190,150,80) } 'bottle' { @(110,180,205) } 'book' { @(160,65,45) } 'spatula' { @(145,150,155) } }
                    $bitmap.SetPixel($x, $y, [Drawing.Color]::FromArgb(255, $rgb[0]+$shade, $rgb[1]+$shade, $rgb[2]+$shade))
                }
            }
        }
        $bitmap.Save((Join-Path $target "placeholder_$kind.png"), [Drawing.Imaging.ImageFormat]::Png)
    } finally { $bitmap.Dispose() }
}
