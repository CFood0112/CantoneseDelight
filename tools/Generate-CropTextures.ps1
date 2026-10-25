$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Drawing
$folder=Join-Path (Split-Path $PSScriptRoot -Parent) 'common/src/main/resources/assets/cantonesedelight/textures/block'
[IO.Directory]::CreateDirectory($folder) | Out-Null
$crops=@('soybean','scallion','ginger','garlic','water_spinach','bell_pepper')
for($kind=0;$kind -lt $crops.Count;$kind++){
    for($age=0;$age -le 7;$age++){
        $image=[Drawing.Bitmap]::new(16,16)
        try{
            $height=3+$age
            for($y=15-$height;$y -le 15;$y++){
                $image.SetPixel(7,$y,[Drawing.Color]::FromArgb(255,55,105+($kind*9),45))
                $image.SetPixel(8,$y,[Drawing.Color]::FromArgb(255,70,125+($kind*8),50))
                if(($y+$kind)%3 -eq 0){for($leaf=1;$leaf -le [Math]::Min(4,1+[int]($age/2));$leaf++){
                    $image.SetPixel(7-$leaf,$y,[Drawing.Color]::FromArgb(255,65,145,55))
                    $image.SetPixel(8+$leaf,$y-1,[Drawing.Color]::FromArgb(255,85,160,60))
                }}
            }
            if($age -ge 5){
                $rgb=switch($kind){0{@(185,185,70)}1{@(185,220,155)}2{@(195,150,85)}3{@(225,215,190)}4{@(80,175,80)}5{@(220,65,40)}}
                $fruit=[Drawing.Color]::FromArgb(255,$rgb[0],$rgb[1],$rgb[2])
                $fy=if($kind -eq 2 -or $kind -eq 3){14}else{10}
                foreach($fx in @(4,10)){for($dy=0;$dy -lt 2;$dy++){for($dx=0;$dx -lt 2;$dx++){$image.SetPixel($fx+$dx,$fy+$dy,$fruit)}}}
            }
            $image.Save((Join-Path $folder "$($crops[$kind])_stage$age.png"),[Drawing.Imaging.ImageFormat]::Png)
        }finally{$image.Dispose()}
    }
}
