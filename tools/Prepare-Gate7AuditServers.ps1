$ErrorActionPreference='Stop'
$repo=Split-Path $PSScriptRoot -Parent
foreach($side in @('fabric','neoforge')){
    $prior=Join-Path $repo "$side/run/server-audit/eula.txt"
    if(-not(Test-Path -LiteralPath $prior)-or(Get-Content -LiteralPath $prior -Raw)-notmatch 'eula=true'){throw 'Existing accepted EULA audit environment required.'}
    $folder=Join-Path $repo "$side/run/gate7-audit"
    New-Item -ItemType Directory -Path $folder -Force | Out-Null
    Copy-Item -LiteralPath $prior -Destination (Join-Path $folder 'eula.txt')
    $port=if($side -eq 'fabric'){25589}else{25590}
    $properties=Join-Path $folder 'server.properties'
    if(-not(Test-Path -LiteralPath $properties)){
        [IO.File]::WriteAllText($properties,"server-ip=127.0.0.1`nserver-port=$port`nlevel-name=gate7-acceptance`nlevel-seed=8675309`nlevel-type=minecraft\:normal`ngenerate-structures=false`nonline-mode=false`nview-distance=2`nsimulation-distance=2`nmax-players=1`nmax-tick-time=-1`nspawn-protection=0`ndifficulty=normal`n")
    }
}
