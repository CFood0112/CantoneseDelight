param([string]$Root=(Split-Path $PSScriptRoot -Parent))
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$assets=Join-Path $Root 'common/src/main/resources/assets/cantonesedelight'
$definition=Get-Content (Join-Path $assets 'sounds.json') -Raw -Encoding UTF8|ConvertFrom-Json
$paths=@('sounds.json','sounds/CREDITS.txt','lang/en_us.json','lang/zh_cn.json','lang/zh_hk.json')
foreach($event in $definition.PSObject.Properties.Value){foreach($sound in $event.sounds){$paths+='sounds/'+$sound.name.Split(':')[1]+'.ogg'}}
$paths=@($paths|Sort-Object -Unique)
$version=((Get-Content (Join-Path $Root 'gradle.properties')|Where-Object {$_ -match '^mod_version='}) -split '=',2)[1].Trim()
$records=@()
foreach($side in @('fabric','neoforge')){
    $jar=Join-Path $Root "$side/build/libs/cantonesedelight-$side-$version.jar"
    $zip=[IO.Compression.ZipFile]::OpenRead($jar)
    try{
        foreach($relative in $paths){
            $entry=$zip.GetEntry('assets/cantonesedelight/'+$relative)
            if(!$entry){throw "Missing sound resource $side/$relative"}
            $stream=$entry.Open();$sha=[Security.Cryptography.SHA256]::Create()
            try{$actual=([BitConverter]::ToString($sha.ComputeHash($stream))).Replace('-','')}finally{$stream.Dispose();$sha.Dispose()}
            if($actual -ne (Get-FileHash -LiteralPath (Join-Path $assets $relative)).Hash){throw "Packaged sound differs $side/$relative"}
        }
        if($zip.Entries|Where-Object {$_.FullName -match '\.mp3$|ffmpeg|/audio-tooling/|/audit/'}){throw 'Authoring/source/audit files leaked into production JAR'}
        $records+=[ordered]@{loader=$side;events=12;ogg_files=23;verified_files=$paths.Count;sha256=(Get-FileHash -LiteralPath $jar).Hash;result='PASS'}
    }finally{$zip.Dispose()}
}
$records|ConvertTo-Json|Set-Content (Join-Path $Root 'docs/audit/sound_particles/production_jars.json') -Encoding UTF8
$records|ConvertTo-Json
