param([string]$Root=(Get-Location).Path)
$ErrorActionPreference='Stop'
Set-Location $Root
$evidence='.tools/gate140'
New-Item -ItemType Directory -Force $evidence | Out-Null
$f=Get-Content fabric/run/gate140-audit/gate140-runtime.json -Raw | ConvertFrom-Json -AsHashtable
$n=Get-Content neoforge/run/gate140-audit/gate140-runtime.json -Raw | ConvertFrom-Json -AsHashtable
$spec=Get-Content docs/CANTONESE_DELIGHT_V1_SPEC.md -Raw
function SectionIds([string]$start,[string]$end){$slice=$spec.Substring($spec.IndexOf($start));$slice=$slice.Substring(0,$slice.IndexOf($end));@([regex]::Matches($slice,'(?m)^cantonesedelight:([a-z0-9_]+)\s*$')|ForEach-Object{$_.Groups[1].Value})}
$functional=SectionIds '## 4.8 ' '## 4.9 '
$planned=[ordered]@{Item=@((SectionIds '## 4.2 ' '## 4.8 ')+$functional);Block=@((SectionIds '## 4.8 ' '## 4.12 '));BlockEntity=@((SectionIds '## 4.12 ' '## 4.13 '));Entity=@((SectionIds '## 4.13 ' '## 4.14 '));RecipeType=@((SectionIds '## 4.14 ' '## 4.15 '));Serializer=@((SectionIds '## 4.14 ' '## 4.15 '));Menu=@((SectionIds '## 4.15 ' '## 4.16 '));Profession=@('grocer');POI=@('grocery_shelf')}
$rows=@();$summary=@()
foreach($kind in $planned.Keys){
 $actual=@($f.registries[$kind]|ForEach-Object{$_ -replace '^cantonesedelight:',''})
 $other=@($n.registries[$kind]|ForEach-Object{$_ -replace '^cantonesedelight:',''})
 if(Compare-Object $actual $other){throw "Loader registry difference $kind"}
 $missing=@($planned[$kind]|Where-Object{$_ -notin $actual});$unexpected=@($actual|Where-Object{$_ -notin $planned[$kind]})
 $duplicates=@($planned[$kind]|Group-Object|Where-Object Count -gt 1)
 $summary+=[ordered]@{Kind=$kind;Planned=$planned[$kind].Count;Implemented=$actual.Count;Missing=$missing;Unexpected=$unexpected;Duplicate=$duplicates}
 foreach($id in @($planned[$kind]+$actual|Sort-Object -Unique)){$rows+=[pscustomobject]@{Kind=$kind;ID=$id;Planned=($id -in $planned[$kind]);Fabric=($id -in $actual);NeoForge=($id -in $other)}}
}
$rows|Export-Csv "$evidence/registry.csv" -NoTypeInformation -Encoding utf8
$summary|ConvertTo-Json -Depth 8|Set-Content "$evidence/registry-summary.json"
$assets='common/src/main/resources/assets/cantonesedelight'
$langs=@{};foreach($lang in 'en_us','zh_cn','zh_hk'){$langs[$lang]=Get-Content "$assets/lang/$lang.json" -Raw|ConvertFrom-Json -AsHashtable}
$problems=[Collections.Generic.List[string]]::new()
foreach($lang in 'zh_cn','zh_hk'){foreach($key in $langs.en_us.Keys){if(!$langs[$lang].Contains($key)){$problems.Add("Missing translation $lang $key")}};foreach($key in $langs[$lang].Keys){if(!$langs.en_us.Contains($key)){$problems.Add("Extra translation $lang $key")}}}
foreach($lang in $langs.Keys){foreach($p in $langs[$lang].GetEnumerator()){if([string]::IsNullOrWhiteSpace($p.Value)){$problems.Add("Blank $lang $($p.Key)")}}}
$paths=[Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
Get-ChildItem common/src/main/resources -Recurse -File|ForEach-Object{[void]$paths.Add([IO.Path]::GetRelativePath((Join-Path $Root 'common/src/main/resources'),$_.FullName).Replace('\','/'))}
Add-Type -AssemblyName System.IO.Compression.FileSystem
$mc=Get-ChildItem .gradle/loom-cache/minecraftMaven -Recurse -Filter '*.jar'|Select-Object -First 1
$zip=[IO.Compression.ZipFile]::OpenRead($mc.FullName);try{foreach($entry in $zip.Entries){[void]$paths.Add($entry.FullName)}}finally{$zip.Dispose()}
function RefCheck([string]$ref,[string]$folder,[string]$ext,[string]$source){if($ref.StartsWith('#')-or $ref.StartsWith('minecraft:builtin/')){return};$parts=$ref.Split(':',2);if($parts.Count -eq 1){$parts=@('minecraft',$ref)};$p="assets/$($parts[0])/$folder/$($parts[1])$ext";if(!$paths.Contains($p)){$problems.Add("Missing reference $source -> $p")}}
foreach($id in $planned.Item){if(!(Test-Path "$assets/models/item/$id.json")){$problems.Add("Missing item model $id")}}
foreach($id in $planned.Block){if(!(Test-Path "$assets/blockstates/$id.json")){$problems.Add("Missing blockstate $id")}}
$refs=0
Get-ChildItem "$assets/models" -Recurse -Filter '*.json'|ForEach-Object{
 $j=Get-Content $_.FullName -Raw|ConvertFrom-Json -AsHashtable
 if($j.parent){RefCheck $j.parent models '.json' $_.Name;$refs++}
 if($j.textures){foreach($value in $j.textures.Values){RefCheck $value textures '.png' $_.Name;$refs++}}
}
Get-ChildItem "$assets/blockstates" -Filter '*.json'|ForEach-Object{foreach($m in [regex]::Matches((Get-Content $_.FullName -Raw),'"model"\s*:\s*"([^"]+)"')){RefCheck $m.Groups[1].Value models '.json' $_.Name;$refs++}}
# Literal UI keys, plus registry keys checked in actual server. Dynamic cookbook keys checked by Gate131Audit.
$code=(Get-ChildItem common/src/main/java,fabric/src/main/java,neoforge/src/main/java -Recurse -Filter '*.java'|ForEach-Object{Get-Content $_.FullName -Raw}) -join "`n"
$keys=@([regex]::Matches($code,'(?:translatable|translation)\("([^"+]+)"\)')|ForEach-Object{$_.Groups[1].Value}|Where-Object{$_ -like '*cantonesedelight*' -or $_ -like 'entity.minecraft.villager*'}|Sort-Object -Unique)
foreach($key in $keys){foreach($lang in $langs.Keys){if(!$langs[$lang].Contains($key)){$problems.Add("Missing literal UI key $lang $key")}}}
$recipes=@();foreach($id in ($f.recipes.Keys|Sort-Object)){
 $r=$f.recipes[$id];$other=$n.recipes[$id]
 if(($r.data|ConvertTo-Json -Depth 30 -Compress) -ne ($other.data|ConvertTo-Json -Depth 30 -Compress)) {throw "Loader recipe mismatch $id"}
 $recipes+=[pscustomobject]@{ID=$id;Type=$r.type;ReferencedItems=($r.items -join ', ');Tags=($r.tags -join ', ');Status='PASS'}
}
$recipes|Export-Csv "$evidence/recipes.csv" -NoTypeInformation -Encoding utf8
# Every tracked textual keyword hit is retained, including historical docs and audit-only fixtures.
$tracked=@(git -c "safe.directory=$($Root.Replace('\','/'))" ls-files)
$hits=@();foreach($file in $tracked|Where-Object{$_ -match '\.(md|java|json|gradle|properties|ps1|toml)$'}){
 $line=0;foreach($text in Get-Content -LiteralPath $file){$line++;if($text -match '(?i)TODO|FIXME|TBD|placeholder|temporary|audit-only|test-only|future|unsupported|not implemented'){
 $scope=if($file -match '/src/audit/|^tools/'){ 'Audit/dev tooling' }elseif($file -match '/src/main/'){ 'Production' }else{'Documentation/build'}
 $hits+=[pscustomobject]@{File=$file;Line=$line;Scope=$scope;Text=$text.Trim()}
 }}
}
$hits|Export-Csv "$evidence/keyword-hits.csv" -NoTypeInformation -Encoding utf8
$badTracked=@($tracked|Where-Object{$_ -match '(^|/)(\.tools|run|runs|logs|saves|screenshots|mods|config|\.gradle|\.idea)/|\.log$|\.jar$' -and $_ -ne 'gradle/wrapper/gradle-wrapper.jar'})
$absolute=@();foreach($file in $tracked|Where-Object{$_ -match '\.(md|java|json|gradle|properties|ps1|toml)$'}){foreach($match in Select-String -LiteralPath $file -Pattern '(?i)[A-Z]:[\\/]Users[\\/]|D:[\\/]工具箱'){$absolute+=[pscustomobject]@{File=$file;Line=$match.LineNumber;Text=$match.Line.Trim()}}}
$absolute|Export-Csv "$evidence/local-path-hits.csv" -NoTypeInformation -Encoding utf8
[ordered]@{Registry=$summary;ResourceProblems=@($problems);ResourceReferencesChecked=$refs;LanguageCounts=@($langs.Keys|Sort-Object|ForEach-Object{"$_=$($langs[$_].Count)"});Recipes=$recipes.Count;KeywordHits=$hits.Count;KeywordScope=@($hits|Group-Object Scope|Select-Object Name,Count);TrackedRuntimeFiles=$badTracked;LocalPathHits=$absolute.Count;AllBlockItemSubclasses=$f.allBlockItemSubclasses;FunctionalBlockItems=$f.functionalBlockItems}|ConvertTo-Json -Depth 12|Set-Content "$evidence/static-summary.json"
Get-Content "$evidence/static-summary.json"

