$ErrorActionPreference='Stop'
$f=Get-Content fabric/run/gate140-audit/gate140-runtime.json -Raw|ConvertFrom-Json -AsHashtable
$known=[Collections.Generic.HashSet[string]]::new();foreach($kind in $f.registries.Values){foreach($id in $kind){[void]$known.Add($id)}}
$issues=[Collections.Generic.List[string]]::new();$checks=0
foreach($file in Get-ChildItem common/src/main/resources/data,fabric/src/main/resources/data,neoforge/src/main/resources/data -Recurse -Filter '*.json' -ErrorAction SilentlyContinue){
 $raw=Get-Content $file.FullName -Raw;$null=$raw|ConvertFrom-Json -AsHashtable
 foreach($match in [regex]::Matches($raw,'"(#?cantonesedelight:[a-z0-9_/]+)"')){
  $id=$match.Groups[1].Value;$checks++;if($id.StartsWith('#')){ $path=$id.Substring('#cantonesedelight:'.Length);$found=@(Get-ChildItem common/src/main/resources/data/cantonesedelight/tags -Recurse -Filter '*.json'|Where-Object{$_.FullName.Replace('\','/').EndsWith("/$path.json")}).Count -gt 0
  }else{$path=$id.Substring('cantonesedelight:'.Length);$found=$known.Contains($id)-or(Test-Path "common/src/main/resources/data/cantonesedelight/worldgen/configured_feature/$path.json")-or(Test-Path "common/src/main/resources/data/cantonesedelight/worldgen/placed_feature/$path.json")}
  if(!$found){$issues.Add("$($file.Name): $id")}
 }
}
# Verify all twenty blocks have loot data; crops/wild/hanging intentionally have no independent BlockItem.
foreach($id in $f.registries.Block){$p=$id.Split(':')[1];if(!(Test-Path "common/src/main/resources/data/cantonesedelight/loot_table/blocks/$p.json")){$issues.Add("Missing loot table $p")}}
$tagMissing=@();foreach($file in Get-ChildItem common/src/main/resources/data/cantonesedelight/tags/item -Filter '*.json'){$key="tag.item.cantonesedelight.$($file.BaseName)";foreach($lang in 'en_us','zh_cn','zh_hk'){$j=Get-Content "common/src/main/resources/assets/cantonesedelight/lang/$lang.json" -Raw|ConvertFrom-Json -AsHashtable;if(!$j.Contains($key)){$tagMissing+="$lang/$key"}}}
Add-Type -AssemblyName System.IO.Compression.FileSystem
$release=@();foreach($side in 'fabric','neoforge'){
 $path="$side/build/libs/cantonesedelight-$side-0.1.0-gate13.1.jar";$zip=[IO.Compression.ZipFile]::OpenRead((Join-Path (Get-Location) $path));$bad=@();$foreign=@();$r=0
 try{foreach($entry in $zip.Entries){if($entry.FullName -match '^data/cantonesedelight/recipe/.*\.json$'){$r++};if($entry.FullName -match '^assets/(?!cantonesedelight/)[^/]+'){$foreign+=$entry.FullName};if($entry.FullName -match '\.(class|json|toml|properties)$'){$stream=$entry.Open();$ms=[IO.MemoryStream]::new();try{$stream.CopyTo($ms);$text=[Text.Encoding]::UTF8.GetString($ms.ToArray());if($text -match '(?i)[A-Z]:[\\/](Users|工具箱)[\\/]|gate1[0-9]*audit:|dev/cfood/cantonesedelight/audit/'){$bad+=$entry.FullName}}finally{$stream.Dispose();$ms.Dispose()}}}}
 finally{$zip.Dispose()}
 $release+=@{Side=$side;Recipes=$r;ForeignAssets=$foreign;LocalPathOrAuditLeaks=$bad;SHA256=(Get-FileHash $path -Algorithm SHA256).Hash.ToLower()}
}
[ordered]@{OwnDataReferencesChecked=$checks;DataProblems=@($issues);MissingOptionalTagTranslations=$tagMissing;Release=$release}|ConvertTo-Json -Depth 8|Tee-Object .tools/gate140/data-release-summary.json

