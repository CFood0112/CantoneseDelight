param([string]$Root=(Split-Path $PSScriptRoot -Parent))
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$base=Join-Path $Root 'common/src/main/resources/assets/cantonesedelight'
$paths=[Collections.Generic.List[string]]::new()
$textures=[Collections.Generic.HashSet[string]]::new()
foreach($file in Get-ChildItem -LiteralPath (Join-Path $base 'models/block') -Filter '*.json' -File){
    $paths.Add('models/block/'+$file.Name)
    $model=Get-Content -LiteralPath $file.FullName -Raw -Encoding UTF8|ConvertFrom-Json
    foreach($value in $model.textures.PSObject.Properties.Value){
        if($value -like 'cantonesedelight:*'){
            [void]$textures.Add('textures/'+$value.Split(':')[1]+'.png')
        }
    }
}
$models=$paths.Count
foreach($texture in $textures){$paths.Add($texture)}
$version=((Get-Content (Join-Path $Root 'gradle.properties')|Where-Object {$_ -match '^mod_version='}) -split '=',2)[1].Trim()
$records=@()
foreach($side in @('fabric','neoforge')){
    $jar=Join-Path $Root "$side/build/libs/cantonesedelight-$side-$version.jar"
    $zip=[IO.Compression.ZipFile]::OpenRead($jar)
    try{
        foreach($relative in $paths){
            $entry=$zip.GetEntry('assets/cantonesedelight/'+$relative)
            if(!$entry){throw "Missing packaged asset $side/$relative"}
            $stream=$entry.Open();$sha=[Security.Cryptography.SHA256]::Create()
            try{$actual=([BitConverter]::ToString($sha.ComputeHash($stream))).Replace('-','')}finally{$stream.Dispose();$sha.Dispose()}
            if($actual -ne (Get-FileHash -LiteralPath (Join-Path $base $relative)).Hash){throw "Packaged bytes differ $side/$relative"}
        }
        $records+=[ordered]@{loader=$side;jar=$jar;sha256=(Get-FileHash -LiteralPath $jar).Hash;models=$models;textures=$textures.Count;packaged_files_verified=$paths.Count;result='PASS'}
    }finally{$zip.Dispose()}
}
$records|ConvertTo-Json -Depth 5|Set-Content -LiteralPath (Join-Path $Root 'docs/audit/model_integration/production_assets.json') -Encoding UTF8
$records|ConvertTo-Json -Depth 5
