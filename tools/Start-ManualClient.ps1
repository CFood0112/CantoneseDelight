param(
    [Parameter(Mandatory=$true)][ValidateSet('Fabric','NeoForge')][string]$Loader,
    [string]$Environment,
    [string]$MinecraftRoot,
    [string]$JavaHome = $env:JAVA21_HOME,
    [switch]$KeepWindow,
    [switch]$CheckOnly
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$repo = Split-Path $PSScriptRoot -Parent
# Keep this script ASCII so Windows PowerShell 5.1 can read it without a BOM.
if (-not $MinecraftRoot) { $MinecraftRoot = 'D:/' + [char]0x5DE5 + [char]0x5177 + [char]0x7BB1 + '/.minecraft' }
if (-not (Test-Path -LiteralPath (Join-Path $MinecraftRoot 'libraries'))) {
    throw "Minecraft libraries directory not found: $MinecraftRoot. Supply -MinecraftRoot with your launcher game root."
}
$MinecraftRoot = (Resolve-Path -LiteralPath $MinecraftRoot).Path
if (-not $Environment) {
    $Environment = if ($Loader -eq 'Fabric') { '1.21.1-Fabric 0.20.1' } else { '1.21.1-NeoForge_21.1.265' }
}
$game = (Resolve-Path -LiteralPath (Join-Path $repo $Environment)).Path
if (-not $game.StartsWith($repo + [IO.Path]::DirectorySeparatorChar)) { throw 'Environment must be inside the repository.' }
if (-not $JavaHome) { $JavaHome = Join-Path $env:USERPROFILE '.jdks/corretto-21.0.5' }
if ((Get-Content "$JavaHome/release" -Raw) -notmatch 'JAVA_VERSION="21\.') { throw 'Java 21 required.' }
$modVersion=((Get-Content -LiteralPath (Join-Path $repo 'gradle.properties') | Where-Object {$_ -match '^mod_version='}) -split '=',2)[1].Trim()
$side=$Loader.ToLowerInvariant()
$jar=Join-Path $repo "$side/build/libs/cantonesedelight-$side-$modVersion.jar"
if (-not (Test-Path -LiteralPath $jar)) { throw "Production JAR not found: $jar. Run a clean build first." }
$manifestFile = Get-ChildItem -LiteralPath $game -Filter '*.json' -File | Select-Object -First 1
$manifest = Get-Content -LiteralPath $manifestFile.FullName -Raw -Encoding UTF8 | ConvertFrom-Json
$nativeDir = Join-Path $game 'manual-natives'
New-Item -ItemType Directory -Path $nativeDir -Force | Out-Null
$cp = [Collections.Generic.List[string]]::new()
foreach ($lib in $manifest.libraries) {
    $allowed = $true
    if ($lib.rules) {
        $allowed = $false
        foreach ($rule in $lib.rules) {
            $matches = (-not $rule.os -or (-not $rule.os.name -or $rule.os.name -eq 'windows'))
            if ($rule.os.arch -and $rule.os.arch -notin @('amd64','x86_64')) { $matches = $false }
            if ($rule.os.version -and [Environment]::OSVersion.Version.ToString() -notmatch $rule.os.version) { $matches = $false }
            if ($rule.features) { $matches = $false }
            if ($matches) { $allowed = $rule.action -eq 'allow' }
        }
    }
    if (-not $allowed) { continue }
    $artifact = $lib.downloads.artifact
    if ($artifact) { $path = Join-Path "$MinecraftRoot/libraries" $artifact.path }
    else {
        $parts = $lib.name.Split(':'); $classifier = if ($parts.Length -gt 3) { '-' + $parts[3] } else { '' }
        $relative = $parts[0].Replace('.','/') + '/' + $parts[1] + '/' + $parts[2] + '/' + $parts[1] + '-' + $parts[2] + $classifier + '.jar'
        $path = Join-Path "$MinecraftRoot/libraries" $relative
    }
    if (-not (Test-Path -LiteralPath $path)) { throw "Missing local library: $($lib.name). Checked: $path" }
    if (-not $cp.Contains($path)) { $cp.Add($path) }
    if ($lib.name -match 'natives-windows') {
        $zip = [IO.Compression.ZipFile]::OpenRead($path)
        try { foreach ($entry in $zip.Entries | Where-Object { $_.Name -like '*.dll' }) { [IO.Compression.ZipFileExtensions]::ExtractToFile($entry, (Join-Path $nativeDir $entry.Name), $true) } }
        finally { $zip.Dispose() }
    }
}
$cp.Add((Join-Path $game ($manifest.id + '.jar')))
foreach ($path in $cp) { if (-not (Test-Path -LiteralPath $path)) { throw "Missing classpath file: $path" } }
$releaseZip = [IO.Compression.ZipFile]::OpenRead($jar)
try {
    if ($releaseZip.Entries.FullName -match '/audit/') { throw 'Audit classes found in JAR. Rebuild without audit properties before manual testing.' }
} finally { $releaseZip.Dispose() }
if ($CheckOnly) { Write-Output "Preflight OK: $Loader; $($cp.Count) classpath files; Minecraft root: $MinecraftRoot"; return }
$mods = Join-Path $game 'mods'; New-Item -ItemType Directory -Path $mods -Force | Out-Null
$installed = Join-Path $mods 'cantonesedelight-local-test.jar'
Copy-Item -LiteralPath $jar -Destination $installed -Force
$values = @{ auth_player_name='CantoneseTester'; version_name=$manifest.id; game_directory=$game; assets_root="$MinecraftRoot/assets"; assets_index_name=$manifest.assets; auth_uuid='00000000000040008000000000000002'; auth_access_token='0'; clientid='0'; auth_xuid='0'; user_type='legacy'; version_type='release'; natives_directory=$nativeDir; launcher_name='CantoneseDelightManual'; launcher_version='1'; classpath=($cp -join ';'); library_directory="$MinecraftRoot/libraries"; classpath_separator=';' }
$args = [Collections.Generic.List[string]]::new(); $args.Add('-Xmx4G'); $args.Add('-Dfile.encoding=UTF-8')
foreach ($arg0 in $manifest.arguments.jvm) { if ($arg0 -is [string]) { $arg=$arg0; foreach ($key in $values.Keys) { $arg=$arg.Replace('${'+$key+'}',$values[$key]) }; $args.Add($arg) } }
$args.Add($manifest.mainClass)
foreach ($arg0 in $manifest.arguments.game) { if ($arg0 -is [string]) { $arg=$arg0; foreach ($key in $values.Keys) { $arg=$arg.Replace('${'+$key+'}',$values[$key]) }; $args.Add($arg) } }
$quoted = foreach ($arg in $args) { '"' + $arg.Replace('"','\"') + '"' }
Write-Output "Starting $Loader manual client with $installed"
Write-Output 'Offline development identity only; launcher account credentials are not read.'
$p = Start-Process -FilePath "$JavaHome/bin/java.exe" -ArgumentList $quoted -WorkingDirectory $game -WindowStyle Normal -RedirectStandardOutput "$game/manual-client.stdout.log" -RedirectStandardError "$game/manual-client.stderr.log" -PassThru
Write-Output "Client PID=$($p.Id); close the game normally when finished."
$p.WaitForExit()
exit $p.ExitCode
