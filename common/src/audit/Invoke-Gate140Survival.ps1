# Reachability is a least fixed point of current recipe inputs plus explicit production-code acquisition edges.
$f=Get-Content fabric/run/gate140-audit/gate140-runtime.json -Raw|ConvertFrom-Json -AsHashtable
$n=Get-Content neoforge/run/gate140-audit/gate140-runtime.json -Raw|ConvertFrom-Json -AsHashtable
$known=[Collections.Generic.HashSet[string]]::new();$routes=@{}
function AddRoute($id,$category,$source){[void]$known.Add("cantonesedelight:$id");if(!$routes.ContainsKey($id)){$routes[$id]=[Collections.Generic.List[string]]::new()};$line="$category — $source";if(!$routes[$id].Contains($line)){$routes[$id].Add($line)}}
foreach($id in 'soybean','scallion','ginger','garlic','water_spinach','bell_pepper'){AddRoute $id 'Direct survival source / Villager trade' 'CropKind + NaturalAcquisition wild features/loot; crop harvest; AcquisitionTrades random convenience (not guaranteed)'}
AddRoute bean_sprouts 'Direct survival source' 'soybean_crop loot AGE3–4; destroys plant'
AddRoute pineapple 'Villager trade' 'AcquisitionTrades guaranteed Apprentice Farmer'
foreach($id in 'shrimp','sea_bass'){AddRoute $id 'Mob/Fishing / Villager trade' 'FishingCandidates fish pool; guaranteed Fisherman novice/apprentice'}
AddRoute raw_goose 'Mob/Fishing' 'GooseSpawning + entities/goose adult-only loot, raw_goose1'
AddRoute seawater_bottle 'Direct survival source' 'Seawater.canCollect + BottleItemMixin; ocean water source + Vanilla glass bottle'
foreach($id in 'salt','white_vinegar','soy_sauce','oyster_sauce','fermented_bean_curd','cantonese_cookbook','maltose','shrimp_paste','five_spice_powder'){AddRoute $id 'Villager trade' 'GrocerTrades APPROVED_TERMS; crafted grocery_shelf/Vanilla villager/emerald prerequisites'}
function ItemRefs($node){if($node -is [Collections.IDictionary]){foreach($p in $node.GetEnumerator()){if(($p.Key -eq 'id' -or $p.Key -eq 'item') -and $p.Value -is [string]){$p.Value}elseif($p.Value -is [Collections.IDictionary] -or $p.Value -is [array]){ItemRefs $p.Value}}}elseif($node -is [array]){foreach($v in $node){ItemRefs $v}}}
$edges=@();foreach($rid in $f.recipes.Keys){$r=$f.recipes[$rid].data;$output=@(ItemRefs $r.result)+@(ItemRefs $r.oil_result)+@(ItemRefs $r.byproduct);$inputs=@();foreach($field in 'ingredients','ingredient','stage_one','stage_two','key','container','tool'){$inputs+=@(ItemRefs $r[$field])};$edges+=@{ID=$rid;Type=$r.type;Input=$inputs;Output=$output}}
# External inputs are audited Vanilla/FD survival primitives; Knife/planks tags nonempty on both servers.
# The small external chains (FD rice/raw_pasta/onion/tomato_sauce/bacon) retain FD's existing recipes/crops.
for($pass=0;$pass -lt 20;$pass++){
 $before=$known.Count
 foreach($e in $edges){if(@($e.Input|Where-Object{$_ -like 'cantonesedelight:*' -and !$known.Contains($_)}).Count -eq 0){foreach($out in $e.Output){if($out -like 'cantonesedelight:*'){AddRoute ($out -replace '^cantonesedelight:','') $(if($e.Type -like 'minecraft:crafting*'){'Crafted'}elseif($out -eq 'cantonesedelight:soybean_meal'){'By-product'}else{'Processed'}) $e.ID}}}}
 if($known.Contains('cantonesedelight:raw_cantonese_sausage')){AddRoute cantonese_sausage 'Processed' 'HangingCantoneseSausageBlockEntity + mature loot;48000 effective ticks'}
 if($known.Contains('cantonesedelight:cantonese_sausage_claypot_rice')){AddRoute crispy_rice 'By-product' 'ClayPotBlockEntity guaranteed extra after rice; one'}
 if($known.Contains('cantonesedelight:beef_chow_fun')){AddRoute burnt_mess 'By-product' 'WokRuntime DONE→OVERCOOKING→BURNT; no new recipe'}
 if($before -eq $known.Count){break}
}
$rows=@();foreach($id in $f.registries.Item){$short=$id -replace '^cantonesedelight:','';$rows+=[pscustomobject]@{Item=$short;Status=$(if($known.Contains($id)){'PASS'}else{'BLOCKED'});Route=$(if($routes.ContainsKey($short)){$routes[$short]-join ' ; '}else{'Creative-only / unreachable'})}}
$rows|Export-Csv .tools/gate140/survival.csv -NoTypeInformation -Encoding utf8
$expected=@(
 'roast_goose_portion,6,0.8,nourishment,6000,resistance,600', 'roast_chicken_portion,5,0.8,nourishment,3600,speed,600', 'crispy_roast_pork_portion,5,0.8,nourishment,3600,strength,400','char_siu_portion,4,0.8,nourishment,3600,haste,900',
 'steamed_sea_bass,5,0.8,nourishment,3600,water_breathing,1200','stuffed_bell_pepper,5,0.7,nourishment,3600,absorption,600','steamed_garlic_vermicelli_shrimp,6,0.8,nourishment,3600,luck,1800','steamed_egg_custard,4,0.8,nourishment,4800,regeneration,200',
 'sizzling_chicken_claypot,6,0.8,comfort,4800,strength,400','hakka_stuffed_tofu_claypot,5,0.8,comfort,4800,resistance,400','cantonese_sausage_claypot_rice,7,0.8,comfort,6000,haste,900','fermented_bean_curd_chicken,6,0.8,comfort,4800,fire_resistance,600','shrimp_congee,3,0.6,comfort,2400,regeneration,100','garlic_vermicelli_shrimp_claypot,5,0.8,comfort,4800,speed,600',
 'beef_chow_fun,7,0.8,nourishment,6000,speed,600','shrimp_scrambled_eggs,5,0.8,nourishment,4800,regeneration,100','pineapple_sweet_and_sour_pork,7,0.8,nourishment,6000,strength,400','soy_sauce_shrimp,6,0.8,nourishment,4800,haste,600','soy_sauce_fried_noodles,6,0.8,nourishment,6000,none,0','ginger_scallion_beef,6,0.8,nourishment,4800,strength,400','shrimp_paste_water_spinach,4,0.7,nourishment,3600,none,0','fermented_bean_curd_water_spinach,4,0.7,nourishment,3600,none,0')
foreach($runtime in $f,$n){foreach($line in $expected){$v=$line.Split(',');$food=$runtime.foods[$v[0]];if(!$food -or $food.nutrition -ne [int]$v[1] -or [Math]::Abs($food.saturation-([int]$v[1]*[double]$v[2]*2)) -gt .00001 -or $food.alwaysEat -or $food.fdEffect -ne "farmersdelight:$($v[3])" -or $food.fdTicks -ne [int]$v[4]){throw "Food mismatch $($runtime.platform) $line"};if($v[5] -eq 'none'){if($food.effects.Count -ne 0){throw "Extra effect $line"}}else{if($food.effects.Count -ne 1 -or $food.effects[0].id -ne "minecraft:$($v[5])" -or $food.effects[0].ticks -ne [int]$v[6] -or $food.effects[0].amplifier -ne 0 -or $food.effects[0].probability -ne 1){throw "Effect mismatch $line"}}};$crispy=$runtime.foods.crispy_rice;if($crispy.nutrition -ne 2 -or [Math]::Abs($crispy.saturation-2.4) -gt .00001 -or $crispy.effects.Count -ne 0 -or $crispy.fdEffect -or $crispy.alwaysEat){throw 'crispy mismatch'}}
"Reachability: $($rows.Count) items; unreachable=$(@($rows|Where-Object Status -eq 'BLOCKED').Count). Recipe edges=$($edges.Count). 22 frozen foods + crispy rice PASS on both runtimes." | Tee-Object .tools/gate140/survival-food-summary.txt

