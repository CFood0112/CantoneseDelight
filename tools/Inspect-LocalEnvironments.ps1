param([string]$Root = (Split-Path $PSScriptRoot -Parent))
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$result = foreach ($dir in Get-ChildItem -LiteralPath $Root -Directory -Filter '1.21.1-*') {
    $manifestFile = Get-ChildItem -LiteralPath $dir.FullName -File -Filter '*.json' | Select-Object -First 1
    $manifest = Get-Content -LiteralPath $manifestFile.FullName -Raw | ConvertFrom-Json
    $mods = foreach ($file in Get-ChildItem -LiteralPath (Join-Path $dir.FullName 'mods') -Filter '*.jar') {
        $zip = [IO.Compression.ZipFile]::OpenRead($file.FullName)
        try {
            $metadata = @{}
            foreach ($name in @('fabric.mod.json', 'META-INF/neoforge.mods.toml')) {
                $entry = $zip.GetEntry($name)
                if ($entry) {
                    $reader = [IO.StreamReader]::new($entry.Open())
                    try { $metadata[$name] = $reader.ReadToEnd() } finally { $reader.Dispose() }
                }
            }
            [ordered]@{file=$file.Name; sha256=(Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash.ToLower(); metadata=$metadata}
        } finally { $zip.Dispose() }
    }
    [ordered]@{directory=$dir.Name; minecraft=$manifest.clientVersion; java=$manifest.javaVersion; mainClass=$manifest.mainClass; mods=@($mods)}
}
$result | ConvertTo-Json -Depth 8
