param([switch]$UseSystemProxy, [Parameter(ValueFromRemainingArguments=$true)][string[]]$GradleArgs)
$ErrorActionPreference = 'Stop'
$repo = Split-Path $PSScriptRoot -Parent
$jdk = $env:JAVA21_HOME
if (-not $jdk -and $env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME/release")) {
    if ((Get-Content "$env:JAVA_HOME/release" -Raw) -match 'JAVA_VERSION="21\.') { $jdk = $env:JAVA_HOME }
}
if (-not $jdk) {
    $candidate = Join-Path $env:USERPROFILE '.jdks/corretto-21.0.5'
    if (Test-Path "$candidate/bin/javac.exe") { $jdk = $candidate }
}
if (-not $jdk -or -not (Test-Path "$jdk/bin/javac.exe")) {
    throw 'Set JAVA21_HOME to a Java 21 JDK (tested: Amazon Corretto 21.0.5).'
}
if ((Get-Content "$jdk/release" -Raw) -notmatch 'JAVA_VERSION="21\.') { throw 'Java 21 is required.' }
$env:JAVA_HOME = $jdk
if ($UseSystemProxy) {
    $proxy = Get-ItemProperty 'HKCU:/Software/Microsoft/Windows/CurrentVersion/Internet Settings' -ErrorAction Stop
    if (-not $proxy.ProxyEnable -or $proxy.ProxyServer -notmatch '^([^:;=]+):(\d+)$') {
        throw 'A single HTTP system proxy host:port is required for -UseSystemProxy.'
    }
    $proxyHostName = $Matches[1]
    $proxyPortNumber = $Matches[2]
    $GradleArgs += @("-Dhttps.proxyHost=$proxyHostName", "-Dhttps.proxyPort=$proxyPortNumber", "-Dhttp.proxyHost=$proxyHostName", "-Dhttp.proxyPort=$proxyPortNumber")
    $env:JAVA_OPTS = "$env:JAVA_OPTS -Dhttps.proxyHost=$proxyHostName -Dhttps.proxyPort=$proxyPortNumber -Dhttp.proxyHost=$proxyHostName -Dhttp.proxyPort=$proxyPortNumber"
}
Push-Location $repo
try { & "$repo/gradlew.bat" @GradleArgs; $result = $LASTEXITCODE } finally { Pop-Location }
exit $result
