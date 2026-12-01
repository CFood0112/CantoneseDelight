param([string]$Root=(Get-Location).Path)
$ErrorActionPreference='Stop'
foreach($side in 'fabric','neoforge'){
 $prior=Join-Path $Root "$side/run/server-audit/eula.txt"
 if(!(Test-Path -LiteralPath $prior) -or (Get-Content -LiteralPath $prior -Raw) -notmatch 'eula=true'){throw 'Existing Owner-accepted local audit EULA required.'}
 $folder=Join-Path $Root "$side/run/gate1401-audit"
 New-Item -ItemType Directory -Force $folder|Out-Null
 Copy-Item -LiteralPath $prior -Destination "$folder/eula.txt"
 if(!(Test-Path -LiteralPath "$folder/server.properties")){
 $port=if($side -eq 'fabric'){25643}else{25644}
 "server-ip=127.0.0.1`nserver-port=$port`nlevel-name=gate1401-crock`nlevel-seed=14011401`nonline-mode=false`nview-distance=2`nsimulation-distance=2`nmax-tick-time=-1"|Set-Content "$folder/server.properties"
 }
}

