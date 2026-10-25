param([switch]$AcceptMinecraftEula)
$ErrorActionPreference = 'Stop'
if (-not $AcceptMinecraftEula) { throw 'Review https://aka.ms/MinecraftEULA, then pass -AcceptMinecraftEula to prepare these local test servers.' }
$repo = Split-Path $PSScriptRoot -Parent
foreach ($side in @('fabric', 'neoforge')) {
    $dir = Join-Path $repo "$side/run/server-audit"
    New-Item -ItemType Directory -Path $dir -Force | Out-Null
    $port = if ($side -eq 'fabric') { 25575 } else { 25576 }
    # Creates only generated test configuration; existing worlds and other properties are preserved.
    $eula = Join-Path $dir 'eula.txt'
    if (-not (Test-Path -LiteralPath $eula)) { [IO.File]::WriteAllText($eula, "eula=true`n") }
    $properties = Join-Path $dir 'server.properties'
    if (-not (Test-Path -LiteralPath $properties)) {
        [IO.File]::WriteAllText($properties, "server-ip=127.0.0.1`nserver-port=$port`nlevel-name=gate1-audit`nlevel-type=minecraft:flat`ngenerate-structures=false`nonline-mode=true`nview-distance=2`nsimulation-distance=2`nmax-players=1`n")
    }
    Write-Output "Prepared $side local audit server on 127.0.0.1:$port"
}
