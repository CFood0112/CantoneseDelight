param(
    [Parameter(Mandatory=$true)][string]$Environment,
    [Parameter(Mandatory=$true)][string]$ModJar,
    [string]$MinecraftRoot = 'D:/工具箱/.minecraft',
    [string]$JavaHome = $env:JAVA21_HOME,
    [switch]$Gate5Audit,
    [switch]$Gate6Audit,
    [switch]$Gate7Audit,
    [switch]$GooseMeatAudit,
    [switch]$Gate8Audit,
    [switch]$Gate81Audit,
    [switch]$Gate9Audit,
    [switch]$Gate10Audit,
    [switch]$Gate130Audit,
    [switch]$Gate131Audit,
    [int]$AuditServerPort = 25585
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$repo = Split-Path $PSScriptRoot -Parent
$game = (Resolve-Path -LiteralPath (Join-Path $repo $Environment)).Path
if (-not $game.StartsWith($repo + [IO.Path]::DirectorySeparatorChar)) { throw 'Environment must be inside the repository.' }
if (-not $JavaHome) { $JavaHome = Join-Path $env:USERPROFILE '.jdks/corretto-21.0.5' }
if ((Get-Content "$JavaHome/release" -Raw) -notmatch 'JAVA_VERSION="21\.') { throw 'Java 21 required.' }
$manifestFile = Get-ChildItem -LiteralPath $game -Filter '*.json' -File | Select-Object -First 1
$manifest = Get-Content -LiteralPath $manifestFile.FullName -Raw | ConvertFrom-Json
$nativeDir = Join-Path $game 'audit-natives'
New-Item -ItemType Directory -Path $nativeDir -Force | Out-Null
$cp = [Collections.Generic.List[string]]::new()
foreach ($lib in $manifest.libraries) {
    $allowed = $true
    if ($lib.rules) {
        $allowed = $false
        foreach ($rule in $lib.rules) {
            $matches = (-not $rule.os -or (-not $rule.os.name -or $rule.os.name -eq 'windows'))
            if ($rule.os.arch -and $rule.os.arch -notin @('amd64', 'x86_64')) { $matches = $false }
            if ($rule.os.version -and [Environment]::OSVersion.Version.ToString() -notmatch $rule.os.version) { $matches = $false }
            if ($rule.features) { $matches = $false }
            if ($matches) { $allowed = $rule.action -eq 'allow' }
        }
    }
    if (-not $allowed) { continue }
    $artifact = $lib.downloads.artifact
    if ($artifact) {
        $path = Join-Path "$MinecraftRoot/libraries" $artifact.path
    } else {
        $parts = $lib.name.Split(':')
        $classifier = if ($parts.Length -gt 3) { '-' + $parts[3] } else { '' }
        $relative = $parts[0].Replace('.','/') + '/' + $parts[1] + '/' + $parts[2] + '/' + $parts[1] + '-' + $parts[2] + $classifier + '.jar'
        $path = Join-Path "$MinecraftRoot/libraries" $relative
    }
    if (-not (Test-Path -LiteralPath $path)) { throw "Missing local library: $($lib.name) ($path)" }
    if (-not $cp.Contains($path)) { $cp.Add($path) }
    # Modern LWJGL natives are classpath JARs; extract only DLLs into this test environment.
    if ($lib.name -match 'natives-windows') {
        $zip = [IO.Compression.ZipFile]::OpenRead($path)
        try {
            foreach ($entry in $zip.Entries | Where-Object { $_.Name -like '*.dll' }) {
                [IO.Compression.ZipFileExtensions]::ExtractToFile($entry, (Join-Path $nativeDir $entry.Name), $true)
            }
        } finally { $zip.Dispose() }
    }
}
$cp.Add((Join-Path $game ($manifest.id + '.jar')))
$destination = Join-Path $game 'mods/cantonesedelight-gate1-audit.jar'
if (Test-Path -LiteralPath $destination) { throw 'Previous audit JAR exists; review/remove it before launching another.' }
Copy-Item -LiteralPath (Resolve-Path -LiteralPath $ModJar).Path -Destination $destination
$values = @{
    auth_player_name='Gate1Audit'; version_name=$manifest.id; game_directory=$game;
    assets_root="$MinecraftRoot/assets"; assets_index_name=$manifest.assets;
    auth_uuid='00000000000040008000000000000001'; auth_access_token='0';
    clientid='0'; auth_xuid='0'; user_type='legacy'; version_type='release'
    natives_directory=$nativeDir; launcher_name='CantoneseDelightGate1'; launcher_version='1';
    classpath=($cp -join ';'); library_directory="$MinecraftRoot/libraries"; classpath_separator=';'
}
$jvm = [Collections.Generic.List[string]]::new()
$jvm.Add('-Xmx2G')
$jvm.Add('-Dfile.encoding=UTF-8')
$jvm.Add('-Dcantonesedelight.gate1Audit=true')
if($Gate5Audit){$jvm.Add('-Dcantonesedelight.gate5ClientAudit=true');$jvm.Add("-Dcantonesedelight.auditServerPort=$AuditServerPort")}
if($Gate6Audit){$jvm.Add('-Dcantonesedelight.gate6ClientAudit=true');$jvm.Add("-Dcantonesedelight.auditServerPort=$AuditServerPort")}
if($Gate7Audit){$jvm.Add('-Dcantonesedelight.gate7ClientAudit=true');$jvm.Add("-Dcantonesedelight.auditServerPort=$AuditServerPort")}
if($GooseMeatAudit){$jvm.Add('-Dcantonesedelight.gooseMeatClientAudit=true')}
if($Gate8Audit){$jvm.Add('-Dcantonesedelight.gate8ClientAudit=true');$jvm.Add("-Dcantonesedelight.auditServerPort=$AuditServerPort")}
if($Gate81Audit){$jvm.Add('-Dcantonesedelight.gate81ClientAudit=true');$jvm.Add("-Dcantonesedelight.auditServerPort=$AuditServerPort")}
if($Gate9Audit){$jvm.Add('-Dcantonesedelight.gate9ClientAudit=true');$jvm.Add("-Dcantonesedelight.auditServerPort=$AuditServerPort")}
if($Gate10Audit){$jvm.Add('-Dcantonesedelight.gate10ClientAudit=true');$jvm.Add("-Dcantonesedelight.auditServerPort=$AuditServerPort")}
if($Gate130Audit){$jvm.Add('-Dcantonesedelight.gate130ClientAudit=true');$jvm.Add("-Dcantonesedelight.auditServerPort=$AuditServerPort")}
if($Gate131Audit){$jvm.Add('-Dcantonesedelight.gate131ClientAudit=true');$jvm.Add("-Dcantonesedelight.auditServerPort=$AuditServerPort")}
foreach ($arg in $manifest.arguments.jvm) {
    if ($arg -isnot [string]) { continue }
    foreach ($key in $values.Keys) { $arg = $arg.Replace('${' + $key + '}', $values[$key]) }
    $jvm.Add($arg)
}
$jvm.Add($manifest.mainClass)
$gameArgs = [Collections.Generic.List[string]]::new()
foreach ($arg in $manifest.arguments.game) {
    if ($arg -isnot [string]) { continue }
    foreach ($key in $values.Keys) { $arg = $arg.Replace('${' + $key + '}', $values[$key]) }
    $gameArgs.Add($arg)
}
if($Gate130Audit -or $Gate131Audit){$gameArgs.Add('--width');$gameArgs.Add('1280');$gameArgs.Add('--height');$gameArgs.Add('800')}
$quoted = foreach ($arg in ($jvm.ToArray() + $gameArgs.ToArray())) { '"' + $arg.Replace('"','\"') + '"' }
$process = Start-Process -FilePath "$JavaHome/bin/java.exe" -ArgumentList $quoted -WorkingDirectory $game -WindowStyle Hidden -RedirectStandardOutput "$game/audit-client.stdout.log" -RedirectStandardError "$game/audit-client.stderr.log" -PassThru
Write-Output "Client PID=$($process.Id); environment=$Environment; injected=$destination"
Write-Output 'Uses a development/offline identity; does not read or transmit launcher account credentials.'
$process.WaitForExit()
Write-Output "Client exit code=$($process.ExitCode)"
exit $process.ExitCode
