param([string]$Root = (Split-Path $PSScriptRoot -Parent))
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$modVersion = ((Get-Content (Join-Path $Root 'gradle.properties') | Where-Object { $_ -match '^mod_version=' }) -split '=', 2)[1]
foreach ($side in @('fabric', 'neoforge')) {
    $path = Join-Path $Root "$side/build/libs/cantonesedelight-$side-$modVersion.jar"
    $zip = [IO.Compression.ZipFile]::OpenRead($path)
    try {
        $names = @($zip.Entries.FullName)
        if ($names | Where-Object { $_ -match '/audit/|gate1-audit\.mixins|^(net/minecraft/|vectorwing/|dev/architectury/|META-INF/jars/)' }) {
            throw "$side release contains audit or bundled third-party classes/resources."
        }
        if ('dev/cfood/cantonesedelight/CantoneseDelight.class' -notin $names) { throw "$side is missing common bootstrap." }
        $metadataName = if ($side -eq 'fabric') { 'fabric.mod.json' } else { 'META-INF/neoforge.mods.toml' }
        $entry = $zip.GetEntry($metadataName)
        if (-not $entry) { throw "$side Loader metadata missing." }
        $reader = [IO.StreamReader]::new($entry.Open())
        try { if ($reader.ReadToEnd() -match 'Gate1Fabric|gate1-audit|audit\.mixin') { throw "$side release declares audit hooks." } } finally { $reader.Dispose() }
        foreach ($entry in $zip.Entries | Where-Object {$_.FullName -like '*.class'}) {
            $stream = $entry.Open()
            try {
                $header = [byte[]]::new(8)
                if ($stream.Read($header, 0, 8) -ne 8 -or ($header[6] * 256 + $header[7]) -ne 65) {
                    throw "Expected Java 21 bytecode: $($entry.FullName)"
                }
            } finally { $stream.Dispose() }
        }
        Write-Output "RELEASE PASS $side SHA256=$((Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash.ToLower())"
    } finally { $zip.Dispose() }
}
