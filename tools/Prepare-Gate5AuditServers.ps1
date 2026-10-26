$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot -Parent
foreach($side in @('fabric','neoforge')){
    $prior=Join-Path $root "$side/run/server-audit/eula.txt"
    if(-not(Test-Path $prior)-or(Get-Content $prior -Raw)-notmatch 'eula=true'){throw 'Existing accepted EULA audit environment required.'}
    $folder=Join-Path $root "$side/run/gate5-audit"
    New-Item -ItemType Directory -Path $folder -Force | Out-Null
    Copy-Item -LiteralPath $prior -Destination (Join-Path $folder 'eula.txt')
    $port=if($side -eq 'fabric'){25585}else{25586}
    $properties=Join-Path $folder 'server.properties'
    if(-not(Test-Path $properties)){
        [IO.File]::WriteAllText($properties,"server-ip=127.0.0.1`nserver-port=$port`nlevel-name=gate5-acceptance`nlevel-seed=8675309`nlevel-type=minecraft\:normal`ngenerate-structures=false`nonline-mode=false`nview-distance=2`nsimulation-distance=2`nmax-players=1`nmax-tick-time=-1`nspawn-protection=0`n")
    }
}
