param([string[]]$Cases=@("B","C"))
$ErrorActionPreference='Stop'
$env:JAVA_HOME='C:\Users\CFood\.jdks\corretto-21.0.5'
$env:GRADLE_USER_HOME='C:\Users\CFood\.gradle'
foreach($case in $Cases) {
 $entries=if($case -eq 'B'){'[{"type":"minecraft:item","name":"minecraft:stick"}]'}else{'[{"type":"minecraft:item","name":"minecraft:salmon"},{"type":"minecraft:item","name":"minecraft:cod"},{"type":"minecraft:item","name":"minecraft:stick"}]'}
 $pool='{"rolls":1,"entries":'+$entries+'}'
 $json=if($case -eq 'C'){'{"type":"minecraft:fishing","pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":"minecraft:bone"}]},'+$pool+']}'}else{'{"type":"minecraft:fishing","pools":['+$pool+']}'}
 foreach($side in 'fabric','neoforge'){
  $dir="$side/run/gate14ax3-audit/gate14ax3-isolated/datapacks/redteam-fishing"
  New-Item -ItemType Directory -Force "$dir/data/minecraft/loot_table/gameplay/fishing" | Out-Null
  '{"pack":{"pack_format":48,"description":"Isolated red-team fishing fixture"}}' | Set-Content "$dir/pack.mcmeta"
  $json | Set-Content "$dir/data/minecraft/loot_table/gameplay/fishing/fish.json"
 }
 & ./.tools/gradle-9.5.0/bin/gradle.bat --offline -Pgate1Audit -Pgate14ax3Audit :fabric:runServer :neoforge:runServer *> ".tools/gate14ax3-$case.log"
 if($LASTEXITCODE -ne 0){throw "Case $case failed; inspect log"}
}


