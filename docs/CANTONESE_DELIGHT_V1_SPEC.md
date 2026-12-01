 > Gate14A.X.3 Owner update (2026-10-28): Wok ordinary ingredients max16, Crock max8; resource charges excluded. Legacy excess inputs must not be truncated. Fishing uses the same cod+salmon pool recognition on both Loaders, including datapack tables; append without replacing entries when recognized, otherwise log and skip without failure. See GATE14AX3_VALIDATION.md.

# Cantonese Delight V1 — Authoritative Gameplay Specification

> **Status:** Gameplay design baseline for implementation  
> **Target:** Minecraft 1.21.1 · Architectury · Fabric + NeoForge · Farmer's Delight addon  
> **Design freeze date:** 2026-10-25  
> **Namespace:** `cantonesedelight`

## 0. Authority and implementation rule

**This document is the authoritative gameplay specification for Cantonese Delight V1. Implementation must not alter gameplay behavior for technical convenience.**

If any requirement conflicts with Minecraft 1.21.1, Farmer's Delight, Architectury, Fabric, NeoForge, mappings, APIs, or an existing project constraint, the implementation agent must **report the conflict before changing the gameplay design**.

The document separates two kinds of decisions:

- **Frozen gameplay rule:** must be preserved unless the project owner explicitly changes it.
- **Balancing parameter / TBD:** values such as exact ticks, output counts, emerald prices, probabilities and attack damage may be tuned without changing the underlying mechanic.

The implementation agent may choose class hierarchies, inventory abstractions, networking, codecs, data components, renderer architecture and platform bridges. Those are implementation details, not gameplay authority.

---

# 1. V1 scope

Cantonese Delight V1 contains **22 finished dishes** across four new cooking systems:

- Wok / 炒锅 — 8 dishes
- Clay Pot / 砂煲 — 6 dishes
- Roasting Oven / 挂炉 — 4 dishes
- Steamer / 蒸笼 — 4 dishes

V1 also contains:

- 6 growable crops
- 1 new mob: Goose / 鹅
- Fermentation Crock / 发酵坛
- Manual Oil Press / 手动榨油器
- Natural Cantonese sausage drying
- Sea-salt production
- A Grocer villager profession
- A purchasable in-game cookbook: **《食神食谱》**

V1 intentionally reuses Vanilla and Farmer's Delight systems wherever reasonable.

## 1.1 Explicitly out of scope

Do **not** re-add the following to V1 unless explicitly requested later:

- 炒时蔬
- 韭黄
- 豆豉
- 扇贝
- 豉汁蒸排骨
- 炖汤 category
- 甜品 category
- A Cantonese Delight-specific generic noodle item
- Growable pineapple
- Shrimp entity
- Sea bass entity
- Goose egg system
- 盐卤 / nigari item
- Shrimp shells
- Sea bass fillets
- Mandatory drying rack / drying machine
- A generic drying Recipe Type
- Generic Wok compatibility for arbitrary Vanilla / FD / third-party ingredients
- Wok recipe-viewer integration that reveals stage order
- Industrial-style steamer water gauges, mB readouts, pressure or temperature UI
- Chunk forcing / chunk loader behavior
- Offline catch-up for fermentation or drying
- Rain-proof sausage drying under a roof

---

# 2. Core design principles

1. **Reuse before duplication.** If Vanilla or Farmer's Delight already provides a suitable abstraction, reuse it.
2. **No single-use realism items unless they materially improve gameplay.** Avoid item-chain inflation.
3. **New systems should feel different from one another.**
   - Wok = order + active stirring + timing
   - Clay Pot = water amount + slow cooking
   - Roasting Oven = prepared blanks + shared-fuel batch roasting
   - Steamer = multi-layer parallel cooking + shared water/heat
   - Fermentation Crock = sealing + long loaded-chunk time
   - Oil Press = load + manual lever start + dual output
4. **Failure should be playful, not punitive.** Only the Wok has a deliberate overcooking failure in V1.
5. **World feedback over industrial telemetry.** Use models, particles, sounds and simple progress arrows instead of numeric dashboards.
6. **No forced chunk loading.** Long processes progress only while their chunks are normally loaded.
7. **V1 is deliberately bounded.** Do not build generic future-proof frameworks unless current V1 content requires them.

## 2.1 Global cooking exploration principle — Owner revision, Gate 10

Gate11.2 Wok-specific override: Wok now accepts arbitrary ordinary ItemStacks (including non-foods) during IDLE and Stage2 preparation, with no food/tag/candidate filter. Its existing oil/spatula controls remain distinct. This exception does not change Clay Pot or other cookware implementations.

GUI cooking equipment may accept arbitrary items (Steamer includes dirt/diamonds). No-GUI world-interaction cookware may restrict preparation to broad **cooking materials**, using FoodProperties and coarse data tags, but **must never use actual Recipe membership or candidate viability to decide acceptance**. Legitimate but incorrect ingredients remain withdrawable with no progress, cooking-resource cost or input lock; no red cross, missing/correct ingredient hints or automatic ejection. Non-food materials such as dirt/diamonds/tools may be rejected by coarse classification in world cookware. Existing deliberate stage/start actions remain where specified.

Steamer keeps its accepted arbitrary-input GUI behavior. Clay Pot implements broad cooking-material preparation in Gate10; Wok follows its Gate11.2 override above. Gate14.0.1 closes RB-01: Fermentation Crock preparation accepts FoodProperties OR the existing cantonesedelight:cooking_ingredients tag, independently of recipe candidates. Wrong/missing/extra preparations remain editable and silent; actual recipe matching is used only by empty-hand sealing. Dedicated roast-blank slots and Oil Press source/bottle slots remain explicit exceptions.

---

# 3. Authoritative dish list

The following 22 dishes are the V1 menu baseline from the latest spreadsheet. Where later design decisions override spreadsheet wording, the override is noted.

## 3.1 Wok — 8 dishes

| Dish | Ingredients | Seasonings |
|---|---|---|
| 干炒牛河 | 河粉、牛肉、葱、豆芽 | 酱油、盐、糖 |
| 滑蛋虾仁 | 虾仁、鸡蛋、葱 | 盐 |
| 菠萝咕噜肉 | 猪肉、菠萝、彩椒、鸡蛋、淀粉 | 盐、糖、白醋、番茄酱 |
| 豉油皇大虾 | 虾、葱、姜、蒜 | 酱油、糖、蚝油 |
| 豉油皇炒面 | **Farmer's Delight existing raw pasta / noodle abstraction**、洋葱、葱、豆芽 | 酱油、蚝油 |
| 姜葱炒牛肉 | 牛肉、葱、姜 | 酱油、蚝油、盐 |
| 虾酱炒通菜 | 通菜、蒜 | 虾酱 |
| 腐乳炒通菜 | 通菜、蒜 | 腐乳 |

**Override:** The spreadsheet's generic “面条” does **not** become a new Cantonese Delight item. Reuse Farmer's Delight's existing raw pasta/noodle item. The exact upstream registry ID must be verified against the target FD dependency during implementation.

## 3.2 Clay Pot — 6 dishes

| Dish | Ingredients | Seasonings |
|---|---|---|
| 啫啫鸡煲 | 鸡肉、葱、姜、蒜 | 酱油、糖、盐、蚝油 |
| 客家酿豆腐煲 | 豆腐、猪肉馅、葱 | 盐、酱油 |
| 腊味煲仔饭 | FD 米、广式腊肠、水 | 酱油、糖、蚝油 |
| 腐乳焖鸡 | 鸡肉、葱、姜、蒜 | 腐乳、酱油、糖 |
| 鲜虾砂锅粥 | FD 米、虾、姜、葱 | 盐 |
| 蒜蓉粉丝虾煲 | 粉丝、虾、蒜、葱 | 酱油、盐 |

**Override:** “米” means Farmer's Delight rice; do not add a duplicate rice item.

## 3.3 Roasting Oven — 4 dishes

| Dish | Base ingredient | Seasonings used to create the raw roasting blank |
|---|---|---|
| 烧鹅 | 生鹅 | 五香粉、糖、盐、酱油、蚝油、麦芽糖、白醋 |
| 烧鸡 | 原版鸡肉 | 五香粉、糖、盐、酱油、蚝油、麦芽糖 |
| 脆皮烧肉 | 原版猪肉 | 五香粉、糖、盐、酱油、蚝油、白醋 |
| 叉烧 | 原版猪肉 | 五香粉、糖、盐、酱油、蚝油、腐乳、麦芽糖 |

The Roasting Oven receives **prepared raw blanks**, not loose seasonings.
Gate 8.1: its four outputs are **non-edible whole cooked intermediates**. Each must be cut with a tagged knife on FD's Cutting Board into three final edible portions; those portions represent the same four menu dishes, not four extra dish types.

## 3.4 Steamer — 4 dishes

| Dish | Ingredients | Seasonings |
|---|---|---|
| 清蒸鲈鱼 | 鲈鱼、姜、葱 | 酱油 |
| 酿彩椒 | 彩椒、猪肉馅 | 酱油、蚝油 |
| 蒜蓉粉丝蒸虾 | 虾、粉丝、蒜、葱 | 酱油、蚝油 |
| 蒸水蛋 | 鸡蛋、水 | 盐 |

---

# 4. Registry and content manifest

## 4.1 Naming rules

- Namespace: `cantonesedelight`
- Registry paths: `snake_case`
- Prefer clear English over unnecessary transliteration.
- Registry IDs should be treated as stable once publicly released.

## 4.2 Finished dish item IDs — 22

### Wok

```text
cantonesedelight:beef_chow_fun
cantonesedelight:shrimp_scrambled_eggs
cantonesedelight:pineapple_sweet_and_sour_pork
cantonesedelight:soy_sauce_shrimp
cantonesedelight:soy_sauce_fried_noodles
cantonesedelight:ginger_scallion_beef
cantonesedelight:shrimp_paste_water_spinach
cantonesedelight:fermented_bean_curd_water_spinach
```

### Clay Pot

```text
cantonesedelight:sizzling_chicken_claypot
cantonesedelight:hakka_stuffed_tofu_claypot
cantonesedelight:cantonese_sausage_claypot_rice
cantonesedelight:fermented_bean_curd_chicken
cantonesedelight:shrimp_congee
cantonesedelight:garlic_vermicelli_shrimp_claypot
```

### Roasting Oven

```text
cantonesedelight:roast_goose_portion
cantonesedelight:roast_chicken_portion
cantonesedelight:crispy_roast_pork_portion
cantonesedelight:char_siu_portion
```

### Steamer

```text
cantonesedelight:steamed_sea_bass
cantonesedelight:stuffed_bell_pepper
cantonesedelight:steamed_garlic_vermicelli_shrimp
cantonesedelight:steamed_egg_custard
```

## 4.3 Crop and base ingredient items — 12

```text
cantonesedelight:soybean
cantonesedelight:bean_sprouts
cantonesedelight:scallion
cantonesedelight:ginger
cantonesedelight:garlic
cantonesedelight:water_spinach
cantonesedelight:bell_pepper
cantonesedelight:pineapple
cantonesedelight:shrimp
cantonesedelight:peeled_shrimp
cantonesedelight:sea_bass
cantonesedelight:raw_goose
```

## 4.4 Processed ingredient items — 17 (Gate 7 post-adjustment adds two)

```text
cantonesedelight:rice_noodles
cantonesedelight:vermicelli
cantonesedelight:starch
cantonesedelight:minced_pork
cantonesedelight:soy_milk
cantonesedelight:tofu
cantonesedelight:soy_sauce_mash
cantonesedelight:fermented_bean_curd
cantonesedelight:soy_sauce
cantonesedelight:cooking_oil
cantonesedelight:soybean_meal
cantonesedelight:salt
cantonesedelight:raw_cantonese_sausage
cantonesedelight:cantonese_sausage
cantonesedelight:raw_goose_meat
cantonesedelight:cooked_goose_meat
cantonesedelight:seawater_bottle
```

## 4.5 Merchant/special seasoning items — 5

```text
cantonesedelight:oyster_sauce
cantonesedelight:shrimp_paste
cantonesedelight:five_spice_powder
cantonesedelight:white_vinegar
cantonesedelight:maltose
```

## 4.6 Roasting blanks — 4

```text
cantonesedelight:raw_roast_goose
cantonesedelight:raw_roast_chicken
cantonesedelight:raw_crispy_roast_pork
cantonesedelight:raw_char_siu
```

All roasting blanks are non-edible intermediate items.

### 4.6a Whole cooked roasting intermediates — 4

```text
cantonesedelight:roast_goose
cantonesedelight:roast_chicken
cantonesedelight:crispy_roast_pork
cantonesedelight:char_siu
```

These existing oven result IDs remain stable. Gate 8.1 removes their FoodProperties and moves the four final dish IDs to the `_portion` items in §4.2. Whole names: Whole Roast Goose / 整只烧鹅 / 原隻燒鵝; Whole Roast Chicken / 整只烧鸡 / 原隻燒雞; Whole Crispy Roast Pork / 整块脆皮烧肉 / 原塊脆皮燒肉; Whole Char Siu / 整条叉烧 / 原條叉燒. They have no food effects or cooked-meat food tag.

## 4.7 Other special items — 4

```text
cantonesedelight:wok_spatula
cantonesedelight:cantonese_cookbook
cantonesedelight:crispy_rice
cantonesedelight:burnt_mess
```

Display name of `cantonese_cookbook`: **《食神食谱》**.

## 4.8 Functional blocks — 7

```text
cantonesedelight:wok
cantonesedelight:clay_pot
cantonesedelight:roasting_oven
cantonesedelight:steamer
cantonesedelight:fermentation_crock
cantonesedelight:manual_oil_press
cantonesedelight:grocery_shelf
```

These seven have corresponding BlockItems.

## 4.9 Crop blocks — 6

```text
cantonesedelight:soybean_crop
cantonesedelight:scallion_crop
cantonesedelight:ginger_crop
cantonesedelight:garlic_crop
cantonesedelight:water_spinach_crop
cantonesedelight:bell_pepper_crop
```

There is no `bean_sprouts_crop`. Bean sprouts are harvested from an intermediate soybean growth stage.

## 4.10 Wild crop blocks — 6

```text
cantonesedelight:wild_soybeans
cantonesedelight:wild_scallions
cantonesedelight:wild_ginger
cantonesedelight:wild_garlic
cantonesedelight:wild_water_spinach
cantonesedelight:wild_bell_peppers
```

These are static wild discovery plants, not full farmland crops. They do not require BlockItems.

## 4.11 Drying block — 1

```text
cantonesedelight:hanging_cantonese_sausage
```

No separately registered hanging-sausage BlockItem. The existing `raw_cantonese_sausage` item ID places this block using Vanilla ItemNameBlockItem placement; there is no `hanging_cantonese_sausage` Item registry entry.

## 4.12 Block Entity Types — 7 (including one Gate 6 technical clock)

```text
cantonesedelight:wok
cantonesedelight:clay_pot
cantonesedelight:roasting_oven
cantonesedelight:steamer
cantonesedelight:fermentation_crock
cantonesedelight:manual_oil_press
cantonesedelight:hanging_cantonese_sausage
```

No Block Entity is required for crops, wild crops or Grocery Shelf. Gate 6 adds a minimal hanging-sausage BlockEntity solely to persist exact effective drying ticks within AGE stages. It has no inventory, GUI or generic drying framework. The owner-approved Gate 6 precision/unload/restart requirements supersede the earlier no-BE assumption.

## 4.13 Entity Type — 1

```text
cantonesedelight:goose
```

## 4.14 Custom Recipe Types and Serializers — 6 + 6

```text
cantonesedelight:wok_cooking
cantonesedelight:clay_pot_cooking
cantonesedelight:roasting
cantonesedelight:steaming
cantonesedelight:fermenting
cantonesedelight:oil_pressing
```

Use the same path names for the corresponding Recipe Serializers.

## 4.15 Menu Types — 3

```text
cantonesedelight:steamer_menu
cantonesedelight:oil_press_menu
cantonesedelight:roasting_oven_menu
```

The cookbook uses a reading screen, not a container MenuType.

## 4.16 Villager Profession and POI

```text
cantonesedelight:grocer
cantonesedelight:grocery_shelf
```

## 4.17 Full V1 planned count baseline

At this design freeze:

- Independent items: **68** (including two Gate 7 post-adjustment goose-meat items and four Gate 8.1 portion items)
- Functional BlockItems: **7**
- Total Item registry entries: **75**
- Blocks: **20**
- Block Entity Types: **7**, including the separately reported technical hanging-sausage clock added in Gate 6
- Entity Types: **1**
- Recipe Types: **6**
- Recipe Serializers: **6**
- Menu Types: **3**
- Villager Professions: **1**
- POI Types: **1**

Counts are a baseline. If implementation discovers an unavoidable technical-only registration object, report it separately rather than silently changing gameplay content.

---

# 5. Wok / 炒锅 — Frozen Gameplay Spec

## 5.0 Wok implementation status

**Gate11 CLOSED / PASS — Gate11.3 current release (2026-10-27):** production `wok_cooking` RecipeType/Serializer and the eight recipes in §5.4 are active through the existing WokRuntime provider. Owner-frozen parameters: **4 charges/bottle,1 charge/batch,max8; Stage1=160 ticks,Stage2=160 ticks,DONE=300 ticks,OVERCOOKING=200 ticks**. Stage1 at160 waits indefinitely for the first effective stir; Stage2 preparation has no timeout. Every effective stir requests1 point of normal Vanilla tool damage; invalid/early/repeated actions request no damage. The previous batch-removal/oil-retention policy is Owner-approved.

Ordinary ItemStacks of any kind may be inserted during IDLE or Stage2 preparation, regardless of FoodProperties/tags/recipe membership. The spatula and cooking-oil bottle retain their dedicated stir/refill interactions. Invalid combinations remain silent, retain their inputs and cannot start the corresponding stage. An invalid Stage2 does not consume any additional oil beyond the existing Stage1 reservation. Sneak-empty-hand LIFO withdrawal works in IDLE and for the Stage2 suffix only; it cannot cross `StageOneIngredientCount` or withdraw during active cooking. Gate14A.X.3: ordinary ingredients are capped at16 total across both stages. At capacity, reject silently before consuming the held item. Water/oil remain separate. Legacy over-capacity inputs load intact and remain withdrawable/removable; new insertion resumes only below16.

Gate11.2 registered the eight planned result IDs; Gate11.3 makes all eight normally edible with Owner-frozen nutrition and existing FD Nourishment through DelightFoodItem, as specified in §5.11. Wok and spatula have the unique shaped Survival recipes in §5.12. No Wok Owner TBD remains. No duplicate ingredient/noodle item is created. Current counts: **74 Items (68 independent +6 BlockItems),19 Blocks,7 BEs,1 Entity,6 Recipe Types/Serializers,3 Menus,57 Recipes**; full planned V1 counts are unchanged. At Gate11.3 only three dishes had complete Survival chains; Gate12.1 now supplies the remaining seasonings through formal Grocer sales without changing Wok gameplay.

Eight formal recipes, frozen timings, exploration corrections, exact durability boundaries, all break states and real new-JVM batch recovery have dedicated two-loader verification; see `GATE112_VALIDATION.md`. The Gate11.1 state machine and version2 persistence shape are retained. Historical implementation notes below describe previous releases, not current defaults or permissions.

### Gate11.1 historical core boundary

**Gate11.1 Owner correction (2026-10-27): preserve staged insertion, option B.** Ordinary insertion is allowed in IDLE for stage1, locked while stage1 cooks, opened once after the first successful stir for stage2 preparation, and locked again after the second successful stir starts stage2. The earlier Gate11.1 phrase forbidding all insertion after cooking starts is superseded. Same-stage matching remains unordered; insertion order and `StageOneIngredientCount` are preserved.

Gate11.1 implements the common server interaction/state machine, direct-below heat pause, integer oil handling, LIFO pre-start withdrawal and safe settlement. Actual transitions require explicit Wok parameters and a stage matcher supplied through `WokRuntime`; **the release includes no production recipe provider or default balance values**. The audit installs test values and a synthetic Vanilla-item recipe only in audit sources. In the unconfigured release, ingredients can be inserted/withdrawn, but oil insertion is refused without consuming the bottle and no batch starts. This prevents provisional numbers or a placeholder recipe becoming formal gameplay. No eight Wok dishes or new RecipeType/Menu are registered; current counts remain66 Items/19 Blocks/7 BEs/1 Entity/5 Types and Serializers/3 Menus/47 Recipes.

Persistence extends version1 additively to version2: retain every Gate11.0 field, and add frozen `BatchParameters`, `ReservedOil`, `Result` and `Remainders`. Stage2 preparation uses existing `Phase=STAGE_2` plus `StageTwoStirred=false`; there is no replacement state architecture or new preparation enum. Final Recipe ID remains null until stage2 is validated. Old foundation data without a valid batch snapshot stays inert and can safely return its raw inputs on breaking; it does not invent a recipe/result. No world-time/offline advancement.

**Temporary minimal-safe break policy, pending Owner confirmation:** IDLE returns original ordered inputs; unfinished STAGE_1 or STAGE_2 (including preparation) returns original inputs with components and refunds the reserved oil charge. DONE/OVERCOOKING returns only its completed result; BURNT returns only1 `burnt_mess`. Ingredients are consumed and native remainder bottles returned exactly once on entering DONE. Remaining oil (plus unfinished reserved oil) is retained as `WokOilCharges` custom data on the single dropped Wok and restored on placement; inputs/progress/results are not carried. No extra full oil bottle is minted. These interruption/oil-retention policies must be confirmed for the final release.

Gate11.1 does not choose final charge conversion/capacity/cost, cooking durations, stir windows, safe/overcook durations or spatula durability cost. Earlier suggested values below are **not runtime defaults**. No GUI, Menu, HUD, renderer, viewer integration or generic cooking framework. See `GATE111_VALIDATION.md`; stop after11.1, do not enter11.2.

### Gate11.0 historical foundation boundary

Gate11.0 implements only the Wok foundation: one `wok` Block/BlockItem/BlockEntity in common, basic model/localization/loot, placement, breaking and persistent state storage. Existing `wok_spatula` and `burnt_mess` registrations, properties and resources are reused without duplicate IDs or behavior changes. Current actual registry counts are **66 Items (60 independent +6 BlockItems),19 Blocks,7 BE types,1 Entity,5 Recipe Types/Serializers,3 Menus,47 own Recipes**. Full V1 planned counts remain unchanged; older implementation counts elsewhere are historical snapshots.

The Wok BE stores `WokDataVersion=1`, `Phase` (IDLE/STAGE_1/STAGE_2/DONE/OVERCOOKING/BURNT), long `PhaseElapsedTicks`/`PhaseDurationTicks`, integer `OilCharges`, `StageOneStirred`/`StageTwoStirred`, ordered component-preserving `Ingredients`, `StageOneIngredientCount` (stage-one prefix boundary), and nullable `Recipe`. Initial values are IDLE, empty ingredients/no recipe, false stir markers and zero counters. Duration0 means unspecified. No capacity, oil conversion/cost or cooking/stir/overcook window has been selected.

Each future stage requires one deliberate spatula action; the stored markers reserve this requirement without implementing transitions or deciding the exact future input/action window. The final recipe may remain unresolved during stage1. Ingredient insertion order is retained without changing §5.4's rule that order within a stage does not determine matching.

Gate11.0 has **no ticker, ingredient/oil insertion or withdrawal handler, stage transition, heat detection, recipe matching, Wok recipe type/data, result creation, Menu/Container/GUI/HUD or recipe-viewer integration**. Default placed Woks stay empty/IDLE. The mechanism and suggested balance values below describe later approved work, not implemented Gate11.0 behavior. Foundation breaking yields the Wok item; batch removal/remainder/result policies will be implemented with actual cooking. No Wok Survival crafting recipe is introduced in this foundation stage. Clay Pot and other completed gameplay code is unchanged.

Only foundation registration, actual placement/breaking and storage checks were run duringGate11.0, including normal disk save/reload. Gate11.1 is now approved only for the core mechanism described above.

## 5.1 Player loop

```text
Place Wok over valid heat
→ add cooking oil reserve
→ add Stage 1 ingredients
→ valid Stage 1 + heat + oil starts Stage 1 cooking and locks insertion
→ Stage 1 time completes; use Wok Spatula once to complete Stage 1
→ open Stage 2 preparation (timer paused; its own unlocked suffix can be withdrawn LIFO)
→ add Stage 2 ingredients
→ use Wok Spatula a second time to validate/lock Stage 2 and start its timer
→ Stage 2 time completes; dish reaches DONE
→ take it out before it burns
```

The Wok has **no GUI**.

## 5.2 Heat

Initial valid heat sources should include Farmer's Delight Stove and suitable Vanilla lit campfire-type heat sources. Exact upstream heat-detection APIs/tags are implementation details to verify.

- No heat: no progress.
- Heat disappears during cooking: pause, do not reset.

## 5.3 Cooking oil

Cooking oil is a **Wok resource**, not an ingredient repeated in every Wok recipe JSON.

- `cooking_oil` is bottled in a Vanilla glass bottle.
- Adding oil returns the empty glass bottle.
- One completed dish consumes one oil charge.
- Owner-frozen Gate11.2 balance: 1 bottle = 4 charges; maximum reserve = 8 charges; one batch consumes1 charge.
- Reserve the batch charge at valid Stage1 start; spend it on completion, refund it on unfinished breaking. No further charge for a wrong Stage2 or repeated stir.
- Cancelling before cooking starts must not consume the oil charge.

## 5.4 Two-stage recipe model

Stage order matters. Item order **within the same stage does not**.

The Wok should not assume “main ingredient first.” Each recipe defines its own culinary sequence.

### Frozen stage table

| Dish | Stage 1 | Stage 2 |
|---|---|---|
| 干炒牛河 | 牛肉 | 河粉、葱、豆芽、酱油、盐、糖 |
| 滑蛋虾仁 | 虾仁 | 鸡蛋、葱、盐 |
| 菠萝咕噜肉 | 猪肉、鸡蛋、淀粉 | 菠萝、彩椒、盐、糖、白醋、番茄酱 |
| 豉油皇大虾 | 虾 | 葱、姜、蒜、酱油、糖、蚝油 |
| 豉油皇炒面 | farmersdelight:raw_pasta、farmersdelight:onion、豆芽 | 葱、酱油、蚝油 |
| 姜葱炒牛肉 | 牛肉 | 葱、姜、酱油、蚝油、盐 |
| 虾酱炒通菜 | 通菜、蒜 | 虾酱 |
| 腐乳炒通菜 | 通菜、蒜 | 腐乳 |

Each listed ingredient is1 item and each result is1 dish. Beef/pork/egg/sugar are minecraft:beef/porkchop/egg/sugar. Tomato sauce is exactly farmersdelight:tomato_sauce; noodle and onion are exactly the FD IDs above, without third-party tags. Both stages last160 effective heated ticks. Shared first stages (beef; water_spinach+garlic) deliberately keep both candidates. The final unique recipe is resolved when the second valid stir locks Stage2; no premature first-stage dish selection. Each stage is a complete unordered multiset; items cannot cross stage boundaries. Ambiguous full recipes safely refuse starting Stage2.

## 5.5 Ingredient acceptance and cancellation

- Gate11.2 Wok accepts any ordinary ItemStack in its insertion phases, including non-foods such as dirt/diamonds/tools, without FoodProperties or cooking_ingredients filtering. Spatula and oil keep their dedicated controls. This overrides the previous Wok-only broad-material classification; Clay Pot and other completed systems are unchanged.
- Invalid/incomplete stage combinations remain in the Wok without hints, resource cost, progress or locking. Preserve the existing stage/start actions and shared Stage-1 candidate design; validate cooking internally rather than leak it through insertion.
- Before active cooking, **sneak + empty hand** removes the most recently inserted item.
- During active cooking, inputs cannot be removed. Stage2 preparation permits new items and LIFO withdrawal of its unlocked suffix only; Stage1's prefix stays locked. Stage1 and formally started Stage2 reject ordinary insertion/withdrawal.
- Wrong experimentation should not immediately destroy ingredients.

## 5.6 Wok Spatula

`cantonesedelight:wok_spatula`

- First effective spatula action completes the timed Stage 1 and opens Stage 2 preparation. The second validates/locks Stage 2 ingredients and starts its cooking timer. Time and the independent stage stir flag are both required; no third effective stir is required.
- One deliberate interaction per stage; no click-spam minigame.
- Fun low-damage, faster-attack melee tool/weapon with light knockback flavor.
- Gate11.2: each genuinely effective stir requests1 durability through the existing Vanilla hurtAndBreak path (2 effective actions per successful batch). Invalid, early or repeated clicks cost0. Existing creative/enchantment/tool-break behavior remains native.
- Metal clang / stir-fry sound feedback is desirable.

## 5.7 Burnt food easter egg / failure

The Wok is the **only V1 core cookware with an overcooking failure**.

After a dish finishes, if the Wok remains on valid heat for too long:

```text
DONE
→ safe pickup window
→ OVERCOOKING (black smoke / warning feedback)
→ BURNT
```

Burnt result:

```text
cantonesedelight:burnt_mess
```

Display name: **一坨黑糊糊**.

Owner-frozen Gate11.2 timing:

- 300 effective heated ticks /15 seconds safe pickup window
- then200 effective heated ticks /10 seconds warning/overcook window
- then burnt

These values require another Owner decision to change. Stage1 waits indefinitely after reaching160 until its valid stir; Stage2 preparation never times out.

Eating `burnt_mess` should be intentionally bad but funny:

- very low hunger restoration
- very low saturation
- short Hunger effect
- about 1 point of direct damage (half a heart)

Do not add poison/blindness stacks unless explicitly requested later.

If the heat source is removed, overcooking stops.

## 5.8 Container remainders

Bottled seasonings consumed by cooking must return glass bottles. If inventory insertion fails, drop the remainder next to the Wok rather than deleting it.

## 5.9 World feedback

2026-11-09 sound/particle production revision: custom short Wok sizzle/stir/stage/ready/overcook/burnt events and paced Vanilla steam/smoke now implement the feedback below. Original timings/oil/yields remain frozen. Goose and Grocer custom sounds are also present as a listening-review revision; see [sound/particle update](SOUND_PARTICLE_UPDATE.md). Technical validation does not replace Owner listening/visual approval.

No numeric HUD is required.

- Cooking: sizzling sound + light steam/oil-smoke particles
- Nearly burnt: noticeable black smoke / changed audio
- Burnt: short obvious smoke/sound event
- Complete: visibly calmer than active cooking

## 5.10 Wok recipe-viewer policy

V1 should **not** actively integrate Wok stage-order recipes into JEI/REI/EMI-style recipe viewing if that would trivially reveal the exploration puzzle. The cookbook is the intended in-game guide.

## 5.11 Wok food balance — Gate11.3 Owner frozen

| Item | Nutrition | Saturation modifier | Actual saturation | FD Nourishment ticks | Vanilla effect / ticks |
|---|---|---|---|---|---|
| `beef_chow_fun` | 7 | 0.8 | 11.2 | 6000 | Speed I /600 |
| `shrimp_scrambled_eggs` | 5 | 0.8 | 8.0 | 4800 | Regeneration I /100 |
| `pineapple_sweet_and_sour_pork` | 7 | 0.8 | 11.2 | 6000 | Strength I /400 |
| `soy_sauce_shrimp` | 6 | 0.8 | 9.6 | 4800 | Haste I /600 |
| `soy_sauce_fried_noodles` | 6 | 0.8 | 9.6 | 6000 | none |
| `ginger_scallion_beef` | 6 | 0.8 | 9.6 | 4800 | Strength I /400 |
| `shrimp_paste_water_spinach` | 4 | 0.7 | 5.6 | 3600 | none |
| `fermented_bean_curd_water_spinach` | 4 | 0.7 | 5.6 | 3600 | none |

All eight require normal hunger, with no always-eat, Comfort, custom effects or extra buffs. Vanilla effects have amplifier0 and probability100%; use the existing FD Nourishment, not a new registration. The Owner's per-dish table contains five dishes with Vanilla buffs and three without; this explicit table takes precedence over the accompanying four/four verification count. Shared DelightFoodItem consumption remains the sole FD-effect path. Other existing food properties/effects remain unchanged.

## 5.12 Wok and spatula Survival crafting — Gate11.3 Owner frozen

One shaped Wok recipe: `I I / IIS / III`, I=`minecraft:iron_ingot`, S=`minecraft:stick`; consumes7 iron ingots and1 stick, produces1 `cantonesedelight:wok`.

One shaped spatula recipe: ` I  /  S  /  S ` (one vertical iron/stick/stick column); consumes1 iron ingot and2 sticks, produces1 `cantonesedelight:wok_spatula`. Standard Vanilla shaped matching permits horizontal mirroring of the Wok and horizontal shifting of the spatula column. There are no shapeless alternatives. Spatula remains max durability256, stack1; each effective stir requests1 normal Vanilla damage as already frozen in Gate11.2.

---

# 6. Clay Pot / 砂煲 — Frozen Gameplay Spec

## 6.1 Player loop

```text
Place ingredients in world-interaction Clay Pot
→ add water if required
→ valid heat automatically starts cooking
→ wait
→ take finished dish
```

No GUI. No staged ingredient order. No Wok Spatula.

Eight internal positions, each one item. Main-hand right-click inserts one broad cooking ingredient into the next position; sneak + empty hand withdraws the last insertion before cooking. The ninth item fails without consumption. Classification is FoodProperties OR `cantonesedelight:cooking_ingredients`, independent of pot contents or recipe candidates. The data tag includes existing `c:foods`, `c:crops/grain`, `c:foods/dough`, `c:foods/pasta` and broad Vanilla/project ingredients, not just the six recipes' union. Carrot, potato, apple, beef and egg are accepted; dirt, diamond, cobblestone, pickaxes, swords and torches are rejected. Invalid food-only combinations remain silently inert and withdrawable.

## 6.2 Water model

Water is a Clay Pot resource, not a normal ingredient slot.

- Maximum reserve is exactly3. Plain Vanilla water bottle adds1 when not full and immediately returns glass; water bucket tops reserve up to3 and immediately returns an empty bucket. Full reserve consumes neither. Water occupies no ingredient position. Other potion contents, milk and lava do not supply water.
- The player does not see numeric mB values.
- Extra water does not invalidate a recipe; only the required amount is consumed.
- Debit the recipe's required water **once on actual start**, only after complete unique matching and heat/water checks. No continuous steaming-water cost and no heat-loss refund. Unused reserve survives normal collection; breaking never reconstructs it into bottles/buckets. Water insertion, like ingredient insertion, is available only while IDLE.

Frozen initial water requirements:

| Dish | Water requirement |
|---|---:|
| 啫啫鸡煲 | 0 |
| 客家酿豆腐煲 | 0 |
| 腐乳焖鸡 | 0 |
| 腊味煲仔饭 | 1 |
| 蒜蓉粉丝虾煲 | 1 |
| 鲜虾砂锅粥 | 3 |

The numeric charge scale is an internal abstraction and may be implemented differently if gameplay behavior stays equivalent.

## 6.3 Cooking behavior

- Ingredients + sufficient water + heat = automatic start.
- Heat loss pauses, does not reset.
- No overcooking/burning failure in V1.
- Completion may remain indefinitely until collected.
- On start, snapshot recipe/result/remainders/duration/servings/crispy flag and lock inputs. Heat loss preserves them in PAUSED. READY/remaining congee/unclaimed crispy rice reject new ingredients.

Gate10 exact recipe timings and servings are fixed in §6.8 below.

## 6.4 Multi-serving congee

`shrimp_congee` is a multi-serving dish.

Suggested initial balance: **3 servings per pot**.

Each interaction takes one serving until the pot is empty. A separate empty bowl requirement is **not** required in V1 unless explicitly changed later.

## 6.5 Crispy rice / 锅巴

`cantonese_sausage_claypot_rice` deterministically produces:

```text
cantonesedelight:crispy_rice
```

After taking the claypot rice, crispy rice remains at the bottom. A subsequent interaction collects the crispy rice and clears the pot.

This is a reward, not a failure state.

## 6.6 Ingredient cancellation

Before active cooking, sneak + empty hand removes the most recently added ingredient. Allow broad cooking materials per §2.1 even if no formal recipe could use them. Wrong/incomplete/extra/ambiguous combinations remain inert and withdrawable, with no resource consumption, lock, progress or recipe hints. Cooking/paused inputs cannot be cancelled or changed.

## 6.7 Recipe data requirements

Clay Pot recipes use `cantonesedelight:clay_pot_cooking` and need:

- ingredients
- water requirement
- cooking time
- servings
- crispy-rice flag
- result

## 6.8 Gate10 exact recipes and persistence

Every ingredient below is one item; matching is complete, unique and unordered. Missing or extra items do not match. Result stack count is1; `servings` determines the claim count.

| Result | Ingredients | Water | cooking_time | servings | crispy_rice |
|---|---|---:|---:|---:|---|
| `sizzling_chicken_claypot` | minecraft:chicken, scallion, ginger, garlic, soy_sauce, minecraft:sugar, salt, oyster_sauce | 0 | 400 | 1 | false |
| `hakka_stuffed_tofu_claypot` | tofu, minced_pork, scallion, salt, soy_sauce | 0 | 400 | 1 | false |
| `cantonese_sausage_claypot_rice` | farmersdelight:rice, cantonese_sausage, soy_sauce, minecraft:sugar, oyster_sauce | 1 | 500 | 1 | true |
| `fermented_bean_curd_chicken` | minecraft:chicken, scallion, ginger, garlic, fermented_bean_curd, soy_sauce, minecraft:sugar | 0 | 400 | 1 | false |
| `shrimp_congee` | farmersdelight:rice, shrimp, ginger, scallion, salt | 3 | 600 | 3 | false |
| `garlic_vermicelli_shrimp_claypot` | vermicelli, shrimp, garlic, scallion, soy_sauce, salt | 1 | 400 | 1 | false |

Recipe JSON fields: `ingredients`, `water_requirement`, `cooking_time`, `servings`, `crispy_rice`, `result`, plus `type`. Reuse the existing directly-below heat rule already verified for Steamer; no shared heat behavior changes.

States: IDLE, COOKING, PAUSED, READY, CRISPY_RICE_READY. Save eight original item positions/order, water, recipe ID, progress/duration, result/remainder snapshots, remaining servings and crispy flag. Only actual loaded server BE ticks advance; no world-time catchup or force-loading.

At completion consume originals, switch READY and clear the remainder queue before safely dropping native bottle/container returns once near the pot, outside the heat column when an already-loaded free adjacent position is available. Ready/reloaded/restarted pots do not emit those containers again. Water source containers are returned immediately when filling.

Empty-hand right-click takes one serving. Congee permits exactly3 claims without an empty bowl. Taking rice yields one rice result and transitions to CRISPY_RICE_READY; next empty-hand click yields exactly1 crispy rice and resets the batch. No spoilage or overcooking.

Breaking IDLE returns stored inputs; COOKING/PAUSED returns originals and loses progress/spent water; READY returns remaining servings; rice READY also returns its guaranteed unclaimed crispy rice entitlement; CRISPY_RICE_READY returns one remaining crispy rice. Already-emitted remainders never drop again. All stored water is lost on breaking without container reconstruction. No GUI, Container automation, pipes, external Fluid API, auto-filling or auto-collection.

Gate10.1 closes all five former Owner TBDs. The following food values are Owner-frozen. All six dishes require normal hunger (no always-eat). Each grants exactly the existing Farmer's Delight `farmersdelight:comfort` plus the single Vanilla effect below, guaranteed (100%), amplifier0. No Nourishment, extra buffs or custom effect registration. Reuse the existing consumption path, minimally generalized to select one existing FD effect; roast portions and steamed dishes retain Nourishment.

| Item | Nutrition | Saturation modifier | Actual saturation | Comfort ticks | Vanilla effect / ticks |
|---|---:|---:|---:|---:|---|
| `sizzling_chicken_claypot` | 6 | 0.8 | 9.6 | 4800 | Strength I /400 |
| `hakka_stuffed_tofu_claypot` | 5 | 0.8 | 8.0 | 4800 | Resistance I /400 |
| `cantonese_sausage_claypot_rice` | 7 | 0.8 | 11.2 | 6000 | Haste I /900 |
| `fermented_bean_curd_chicken` | 6 | 0.8 | 9.6 | 4800 | Fire Resistance /600 |
| `shrimp_congee` (per serving; still3 servings) | 3 | 0.6 | 3.6 | 2400 | Regeneration I /100 |
| `garlic_vermicelli_shrimp_claypot` | 5 | 0.8 | 8.0 | 4800 | Speed I /600 |

`crispy_rice`: nutrition2, saturation modifier0.6 (actual2.4), normal hunger; no Comfort, Nourishment, Vanilla/custom effects or always-eat. Its fixed extra-reward state machine is unchanged.

Clay Pot Survival crafting is shaped **`B B / B B / BBB`**, B=`minecraft:brick`: **7 Brick →1 `cantonesedelight:clay_pot`**. No alternate shapeless/temporary recipe or new intermediary. The Owner's abbreviated output namespace refers to this existing Clay Pot item.

Current Gate10.1 counts: **65 Item (60 independent +5 BlockItems),18 Blocks,6 BE types,1 Entity,5 Recipe Types/Serializers,3 Menus,47 own Recipes**. Six original Clay Pot recipe JSONs, all servings, water, heat and machine/persistence logic are unchanged. These replace historical implementation snapshots below without changing the full planned V1 manifest. At Gate10.1 four Clay Pot dishes had complete Survival chains; Gate12.1 formal Grocer oyster-sauce sales now close the remaining dish/crispy-rice ingredient gaps.

---

# 7. Roasting Oven / 挂炉 — Frozen Gameplay Spec

## 7.1 Core behavior

Owner revision (2026-11-08): the Roasting Oven is a **two-cell-tall appliance with one dedicated GUI**. This supersedes the Gate 8 single-block visual/placement constraint. Lower and upper cells share one Block ID; only the lower cell owns the inventory and ticker. Clicking either half opens that same menu. Placement must reserve both cells; removal of either half removes the pair without duplicate item/inventory drops. Legacy lower-only ovens may fill a safely replaceable upper cell; obstructed legacy ovens pause without overwriting blocks or consuming fuel. The targeted two-block implementation, both-loader server/restart/client-resource regressions, and audit-free builds are **PASS** (2026-11-08); see [two-block update record](ROASTING_OVEN_TWO_BLOCK_UPDATE.md).
Its seven slots are **3 single-item raw slots, 3 corresponding single-item extraction-only output slots, and 1 shared fuel slot**.
Each lane accepts any valid roasting recipe. One, two, or three lanes can process independently, including mixed recipes and staggered starts.

## 7.2 Allowed inputs

V1 accepts only:

```text
raw_roast_goose
raw_roast_chicken
raw_crispy_roast_pork
raw_char_siu
```

The oven does not accept ordinary raw meat plus loose seasonings.

## 7.3 Fuel

Use normal valid fuel behavior; do not introduce a custom charcoal/fuel item.

- One shared fuel source drives all occupied roasting slots.
- One, two, or three eligible lanes consume only **one shared burn tick per server tick**.
- Consume fuel only when an eligible lane needs heat. Preserve remaining heat while empty, invalid, output-blocked, or finished.
- Preserve standard fuel container remainders, including empty buckets.
- Fuel exhaustion pauses all active slots without resetting them.

## 7.4 Visual progress

Three GUI progress arrows track independent progress; one shared fuel indicator shows remaining heat.
All four data-driven `roasting` recipes initially take **1200 ticks** and yield exactly one corresponding finished roast.
`LIT` indicates actual processing; retained heat alone does not light the oven. No world food renderer is required.

## 7.5 Removal

- Right-click opens the GUI. All insertion and extraction use the GUI; there is no second world-item interaction workflow.
- Finished output is extraction-only, one item per lane. Occupied output pauses only its corresponding lane.
- Unfinished blanks can be removed normally in the GUI.
- Removing an unfinished blank resets its roasting progress.
- Shift-click a blank: move exactly one item into the first empty raw slot per click. Fuel stacks normally in the shared fuel slot; outputs move to player inventory. Unrelated items do not enter machine slots.

## 7.6 No overcooking

Finished roast remains stable indefinitely. No burnt-roast failure in V1.

## 7.7 Door behavior

No door gameplay, hopper automation, pipes, general multiblock framework, half-cooked items, auto-ejection, or new roast types. The two-cell appliance introduced by the 2026-11-08 Owner revision is the sole structural exception.
Persist all seven inventories, three full-width progress/duration counters, remaining and total fuel time. Advance only during real server block ticking; no world-time or offline catch-up.
Breaking drops inventory exactly once, with no progress or consumed-heat refund. Reinserted raw blanks start from zero.

## 7.8 Gate 8 / 8.1 roasting chain

`raw_roast_goose → roast_goose`, `raw_roast_chicken → roast_chicken`, `raw_crispy_roast_pork → crispy_roast_pork`, `raw_char_siu → char_siu`: each consumes one blank, yields one roast, and takes 1200 effective ticks. Existing blank crafting ingredients remain frozen and unchanged.
Oven crafting: `BBB / IFI / BBB`, B = Vanilla bricks block, I = iron bars, F = furnace, output one oven.
Gate 8.1 replaces the original whole-food balance: **all four whole outputs have no FoodProperties, cannot be eaten and grant no effects**. The oven recipes, time, GUI, shared fuel, persistence and automation policy remain unchanged.

`Raw Roast Item → Roasting Oven → Whole Cooked Roast → Cutting Board + c:tools/knife → 3 Portions`

Each cut consumes exactly one whole item and yields exactly three matching `_portion` items; normal FD knife durability applies. No byproducts, reverse recipes or portions accepted as roasting blanks. No new cutting interaction, recipe type, tool or dependency.

| Final item | English / zh_cn / zh_hk | Nutrition | Saturation modifier / actual | Existing FD Nourishment | Vanilla buff (amplifier 0) |
|---|---|---:|---|---|---|
| `roast_goose_portion` | Roast Goose Portion / 例牌烧鹅 / 例牌燒鵝 | 6 | 0.8 / 9.6 | 6000 tick / 5 min | Resistance I, 600 tick / 30 sec |
| `roast_chicken_portion` | Roast Chicken Portion / 例牌烧鸡 / 例牌燒雞 | 5 | 0.8 / 8.0 | 3600 tick / 3 min | Speed I, 600 tick / 30 sec |
| `crispy_roast_pork_portion` | Crispy Roast Pork / 脆皮烧肉 / 脆皮燒肉 | 5 | 0.8 / 8.0 | 3600 tick / 3 min | Strength I, 400 tick / 20 sec |
| `char_siu_portion` | Char Siu / 叉烧 / 叉燒 | 4 | 0.8 / 6.4 | 3600 tick / 3 min | Haste I, 900 tick / 45 sec |

These Gate 8.1 values are frozen. Effects apply after normal consumption, with no random effects, Comfort, regeneration, higher amplifiers or extra buffs. Reuse `farmersdelight:nourishment`; no new effect registration. `c:foods/cooked_meat` (`replace:false`) contains the portions and unchanged ordinary cooked goose meat, not the whole intermediates. Ordinary raw/cooked goose meat retains its Gate 7.1 properties and tags.

Gate 8.1 historical registry snapshot: 53 Item IDs (50 independent +3 functional BlockItems), 16 Blocks, 4 BlockEntity types, 1 Entity type, 3 Recipe Types/Serializers, 2 Menu types, 35 own Recipes. Current Gate10 counts are in §6.8; the full V1 manifest above includes future systems and does not authorize them.

---

# 8. Steamer / 蒸笼 — Frozen Gameplay Spec

## 8.1 Physical stack

- One Steamer block represents one layer.
- Maximum stack height: **3 layers**.
- Owner follow-up decision: **extend towers from the top only**. Do not insert a layer below an existing tower or join two towers. Such item placement fails without consuming the steamer or changing either tower's water/inventory. There is no shared-water migration/merging mechanic.
- No separate base block, lid item or dedicated water-pot item.
- The top layer may automatically render a lid.
- Upper layers must be directly supported by the layer below.
- Removing a supporting lower layer should not leave floating upper layers; preserve/return their contents safely.
- Ordinary blocks may support initial placement; no active heat is required to place. A lit FD Stove or lit normal/soul campfire directly below the bottom layer supplies heat; use the current FD heat-sources tag for its other standard sources. No conductors, gaps or heat checks under upper layers.
- Removing/extinguishing the external heat source pauses existing batches; it does not discard them. Removing a steamer layer itself drops that layer and unsupported layers above. Lower layers retain their state.
- Fourth-layer item placement fails without consumption. Breaking the bottom discards stored water without creating water containers; each removed layer drops its own inventory exactly once and loses progress.

## 8.2 One shared dynamic GUI

**All layers in one stack share one GUI.** Clicking any layer opens the same tower interface.

The GUI dynamically expands by current layer count:

### 1 layer

- 6 ingredient input slots
- 1 output slot
- 1 progress arrow

### 2 layers

- two independent copies of the above layer section

### 3 layers

- three independent copies of the above layer section

The whole tower has **one shared water-container input slot**, shown once.

Each raw/output Slot has maximum size 1; outputs are extraction-only. The menu captures the actual 1/2/3-layer topology on opening. Any structural change safely closes all affected open menus; reopen at the new size rather than resizing a live session. Any layer opens the same bottom-owned interface.

Idle raw slots accept arbitrary items per §2.1. Ordinary Shift-click ignores recipe membership, moving exactly one item into the first empty unlocked input, bottom layer first and then left-to-right. Water bottles/buckets first try the shared water slot when a complete charge fits; otherwise normal raw-slot placement remains possible. Finished outputs Shift to inventory; if full they remain in the output slot and never auto-drop.

Each layer still owns:

- its own six ingredient slots
- its own result slot
- its own recipe
- its own cooking progress

## 8.3 Shared resources

All layers share:

- heat source
- water reserve
- steam system

Water may be supplied from the shared water slot using Vanilla water bottles / water buckets; empty containers are returned.

The bottom BE owns the shared reserve and water slot. Internal units are **1200 per plain Vanilla water bottle**, **3600 per water bucket**, maximum **7200**. Accept only a complete container charge when all of it fits. If it cannot fit, leave the filled container untouched; no partial fill or waste. The emptied glass bottle/bucket remains in the same shared slot for extraction. Other fluids, ordinary potions and effect-bearing potion contents are not water sources.

Do not display:

- numeric water amount
- mB
- temperature
- pressure
- explicit heat-source text
- steam-status text

## 8.4 Water consumption

Water is continuously consumed while layers are actively steaming.

Exactly **one unit per actually advancing layer per server tick**: one/two/three active layers cost one/two/three units. Finished, invalid, output-blocked and paused layers do not consume. With sufficient water all eligible layers advance once, independent of height; a rotating starting index allocates the final scarce water units without a permanently preferred layer.

If water runs out:

```text
STEAMING → PAUSED
```

Refilling water resumes previous progress.

Loss of heat behaves the same way.

## 8.5 Independent parallel cooking

All layers cook independently. A completed layer does not block other layers. Layer position does not change cooking speed or recipe validity.

There is no “lower layer gets more steam” simulation in V1.

## 8.6 Start and finish behavior

- Valid ingredients + shared water + shared heat = automatic start.
- No start button, no lid-closing minigame.
- Finished dishes do not oversteam or spoil.
- Start only on a complete unique unordered recipe match and empty local output. Wrong/incomplete/ambiguous combinations remain inert and unlocked, without hints.
- Starting snapshots the recipe ID, duration, result and container returns, and locks that layer's six original inputs. Working and paused inputs cannot be altered by ordinary clicks, Shift, hotbar swap, drag, throw or Container methods. Direct locked stack access returns copies.
- Heat/water loss preserves the locked batch and progress. On completion consume the originals, return containers to their consumed input slots and create exactly one output. Other layers continue independently.
- Each BE persists its own inventory, recipe and batch snapshots, progress and duration; the bottom also persists water and its water container. Only real server block ticks count. Unload, restart, sleep and time commands do not grant catch-up; no forced loading.

## 8.7 World feedback

- Steam should visually emerge primarily from the top of the stack.
- More active layers may make the steam slightly more noticeable.
- No industrial telemetry is required.

## 8.8 Recipe data

Steaming recipes require:

- ingredients
- cooking time
- result

Water, heat and layer position are handled by the Steamer system, not repeated in each recipe.

## 8.9 Gate 9 recipes / Gate 9.1 frozen food and crafting

| Result (one) | Unordered ingredient items (one each) | `cooking_time` |
|---|---|---:|
| `steamed_sea_bass` | sea_bass, ginger, scallion, soy_sauce | 800 ticks |
| `stuffed_bell_pepper` | bell_pepper, minced_pork, soy_sauce, oyster_sauce | 700 ticks |
| `steamed_garlic_vermicelli_shrimp` | shrimp, vermicelli, garlic, scallion, soy_sauce, oyster_sauce | 900 ticks |
| `steamed_egg_custard` | minecraft:egg, plain Vanilla water bottle, salt | 600 ticks |

Recipe JSON fields: `ingredients`, `cooking_time`, `result`, plus `type`. Ordinary ingredient entries use item/tag predicates; local `{"water_bottle":true}` strictly matches plain Vanilla water-bottle contents without adding an Ingredient registry. **Custard's water bottle is a real recipe ingredient, additional to shared steaming water**, and returns a glass bottle to its original slot. Soy sauce/oyster sauce likewise return their defined bottles. No extra empty-container output slot.

Gate 9.1 closes both former Owner TBDs. All four results are normally edible and require ordinary hunger; do not add always-eat. Reuse the Gate 8.1 consumption class and existing FD `farmersdelight:nourishment`; no new effect registration, Comfort or extra buffs. Every effect is guaranteed, amplifier **0**.

| Item | Nutrition | Saturation modifier / actual | Nourishment | Vanilla effect |
|---|---:|---|---|---|
| `steamed_sea_bass` | 5 | 0.8 /8.0 | 3600 tick /3 min | Water Breathing I, 1200 tick /60 sec |
| `stuffed_bell_pepper` | 5 | 0.7 /7.0 | 3600 tick /3 min | Absorption I, 600 tick /30 sec |
| `steamed_garlic_vermicelli_shrimp` | 6 | 0.8 /9.6 | 3600 tick /3 min | Luck I, 1800 tick /90 sec |
| `steamed_egg_custard` | 4 | 0.8 /6.4 | 4800 tick /4 min | Regeneration I, 200 tick /10 sec |

Steamer shaped crafting is **`BSB / B B / BSB`**, B=`minecraft:bamboo`, S=`minecraft:string`, output one `cantonesedelight:steamer`. Owner explicitly resolved the diagram/text mismatch in favor of the diagram: **6 Bamboo +2 String**, replacing the earlier 4-Bamboo draft. No bamboo-strip intermediary.

These values are Owner-frozen. Existing four steaming JSON/time/result IDs and machine behavior are unchanged. Gate9.1 historical counts: **58 Item (54 independent +4 BlockItems),17 Blocks,5 BE types,1 Entity,4 Recipe Types/Serializers,3 Menus,40 own Recipes**. Current Gate10 counts are in §6.8. Full V1 manifest counts remain unchanged.

---

# 9. Fermentation Crock / 发酵坛 — Frozen Gameplay Spec

## 9.1 No GUI

World-interaction flow:

```text
insert ingredients
→ add water if required
→ seal crock
→ wait while chunk is loaded
→ fermentation completes
→ open/collect
```

Visual state should clearly distinguish open/unsealed and sealed.

## 9.2 V1 recipes

### Soy sauce

```text
soybean + wheat + salt
→ soy_sauce_mash

soy_sauce_mash + water
→ Fermentation Crock
→ soy_sauce batch
```

### Fermented bean curd

```text
tofu + salt
→ Fermentation Crock
→ fermented_bean_curd batch
```

Do not add nigari, koji, mold starter, red yeast rice or other realism-only ingredients in V1.

## 9.3 Long fermentation and chunk rule

Fermentation should be **long**, measured in multiple Minecraft days of **loaded-chunk time**.

Starting balance target:

- fermented bean curd: ~3 Minecraft days
- soy sauce: ~5 Minecraft days

These exact times are tunable, but the long-duration character is frozen.

**No forced chunk loading. No offline catch-up.**

- Chunk loaded: progress advances.
- Chunk unloaded: progress pauses.
- Chunk loaded again: resume from saved progress.

## 9.4 Batch output

Fermentation produces batches. It should not take several Minecraft days to yield only one tiny unit.

Exact output counts are balancing parameters.

Soy sauce should be bottled with Vanilla glass bottles from the completed crock. Fermented bean curd may be collected as a batch without repeated bottle interaction.

## 9.5 Early opening

Opening an unfinished crock returns its original solid ingredients and resets fermentation progress. Water remains in the open crock because its container has already been returned; an empty glass bottle can recover that water. Do not create half-fermented failure items in V1.

## 9.6 Completion

Completed fermentation remains stable indefinitely. No spoilage system.

## 9.7 Gate 4 accepted balance / Gate14.0.1 exploration consistency

Gate14.0.1 replaces legacy candidate-filtered preparation with the §2.1 broad cooking-material rule. All Gate4 recipe inputs, water requirements, times, yields, container handling, sealed/ready behavior and persistence remain unchanged. See GATE1401_VALIDATION.md; the prior RB-01 audit reproduction is historical.

- Craft one crock with seven terracotta in a U shape. No GUI, heat, external fluid API or chunk tickets.
- Open: add one cooking material per right-click if it has FoodProperties OR belongs to cantonesedelight:cooking_ingredients. No recipe-candidate query is used for admission. Incorrect combinations remain in the open crock and can be withdrawn LIFO with sneak + empty hand, preserving components. Obvious non-food materials are silently rejected. Water is a separate charge, not an ingredient slot.
- One water potion or water bucket supplies one water charge and immediately returns its glass bottle/bucket. Only plain water potions qualify. Admission checks only the existing one-charge capacity, not partial recipe viability; a second charge is silently rejected without consumption. Extra water does not change the zero-water bean-curd recipe: the open crock's water must be recovered using one supplied empty glass bottle before that recipe can seal.
- Empty hand seals exactly one matching complete recipe. Missing/incorrect/extra/ambiguous combinations silently remain OPEN with no fermentation progress, water use, input lock or output; no invalid/incomplete/conflict hint is shown. Sealed batches reject additional inputs; empty hand opens them early and refunds solids, retaining water and clearing progress.
- Initial soy sauce batch: **1 soy_sauce_mash + 1 water charge → 8 soy_sauce**, **120,000 server block-entity ticks** (5 Minecraft days at 20 TPS).
- Initial bean curd batch: **1 tofu + 1 salt → 4 fermented_bean_curd**, **72,000 server block-entity ticks** (3 Minecraft days at 20 TPS), no extra water. Output reduced from 8 to 4 by the owner's post-Gate-4 balance decision; soy sauce stays at 8.
- Ready soy sauce: each right-click with glass bottles consumes exactly one empty bottle and collects exactly one serving; remaining servings stay in the crock. Ready bean curd: empty hand collects up to four servings per interaction. Full inventories use the freed hand slot or world drops.
- Open / sealed / ready use visibly different block models (open mouth / brown lid / green lid). No BlockEntityRenderer or custom GUI.
- The locked output/count and remaining progress are saved with the original inputs and water. Recipe reloads cannot silently change an already sealed batch. Only normal server BE ticking decrements an `int` counter; world-time jumps, sleep, chunk unload and offline time do not add progress.
- Breaking an open/sealed crock drops its solid inputs; breaking ready bean curd drops its remaining solid servings. Decanted water and unbottled soy sauce are lost on breaking; no empty bottle or bottled sauce is invented. Collect liquid before breaking the crock. The crock itself drops normally with an appropriate tool.
- This Gate adds only the two specified fermentation recipes. No other fermentation foods or machines.

---

# 10. Manual Oil Press / 手动榨油器 — Frozen Gameplay Spec

## 10.1 GUI

The Oil Press has one simple GUI:

- 1 oil-source input slot
- 1 glass-bottle input slot
- 1 cooking-oil output slot
- 1 byproduct output slot
- 1 simple progress arrow

Do not display pressure, RPM, energy, mB or numeric percentages.

## 10.2 Manual world start

The GUI prepares the batch, but the player starts pressing by interacting with the world model's lever/handle.

One interaction starts one full cycle, processing up to five recipe portions at once (owner update 2026-11-13). No repeated clicking minigame or automatic next cycle.

## 10.3 V1 oil sources

V1 supports only these three sources (Gate 5 owner approval):

- soybean
- pumpkin seeds
- melon seeds

Do not add automatic third-party oil-source compatibility in V1 unless explicitly requested later.

## 10.4 Outputs

Soybean pressing yields:

- `cooking_oil`
- `soybean_meal`

Pumpkin/melon seed recipes may yield only cooking oil. Do not add seed-cake items merely for symmetry.

`soybean_meal` has real uses:

- feed/breed geese
- composting

## 10.5 Container simplification

The press does **not** need an internal fluid tank. A valid batch requires the necessary oil source plus a glass bottle; completion directly yields a bottled `cooking_oil` item.

This avoids unnecessary fluid APIs and storage UI.

## 10.6 Progress and interruption

- Suggested cycle: 4–6 seconds; tunable.
- Output slot blockage prevents start.
- Once started, the batch is locked until completion.
- Chunk unload pauses and later resumes normal Block Entity progress; no chunk forcing.
- Breaking the block before completion returns inputs; processing progress is not preserved as a portable state.
- Finished output remains stable indefinitely.

## 10.7 Per-bottle balance and implementation (batch update 2026-11-13)

The table below defines one recipe portion. One handle press reserves the largest whole number of portions from 1 to 5 allowed by source quantity, glass bottles, oil output space and required byproduct output space. A batch still takes 100 effective ticks, not 100 ticks per bottle. Five soybean portions consume 20 soybeans + 5 bottles and yield 5 oils + 10 meal; five seed portions consume 40 seeds + 5 bottles and yield 5 oils. Partial batches are allowed, but never partial recipe portions. Existing in-progress one-portion saves finish as originally reserved.

| Source | Source count | Glass bottles | Output | Byproduct | Time |
|---|---:|---:|---|---|---:|
| `soybean` | 4 | 1 | 1 bottled `cooking_oil` | 2 `soybean_meal` | 100 effective server ticks |
| `minecraft:pumpkin_seeds` | 8 | 1 | 1 bottled `cooking_oil` | none | 100 effective server ticks |
| `minecraft:melon_seeds` | 8 | 1 | 1 bottled `cooking_oil` | none | 100 effective server ticks |

- Craft one press with two iron ingots, one stick, five planks and one barrel: `ISI / PBP / PPP` (I iron, S stick, P planks, B barrel).
- Right-click the body to open the four-slot GUI. Right-click the upper horizontal handle to start exactly one batch. The handle quickly drops to its lowest position at start, then rises smoothly with the existing batch progress/duration and reaches its initial position at completion. This is visual only: 100-tick processing, locking, settlement and persistence are unchanged. Processing is independent of whether a menu remains open; the player may reopen it to watch progress or another player may start the handle while a viewer's menu stays open.
- At start, the server validates the three-source whitelist, ingredient amount, one empty glass bottle, a unique recipe and both needed output capacities. A full unused byproduct slot does not block seed recipes with no byproduct.
- Exactly one batch's original ingredients and glass bottles move into server-only escrow; spare input stacks remain visible but both input slots are locked until settlement. Normal clicks, shift-merge, swaps, throws and container removals cannot access the reserved batch. No automatic next batch.
- Completion checks both output capacities again and commits oil/byproduct together. If an external change unexpectedly blocks output mid-batch, retain the complete escrow and wait; never settle only one product.
- Unloading or restarting preserves progress, input escrow, unused inputs, processing flag and output snapshots. No world/wall-time catch-up and no chunk forcing. Breaking an unfinished machine drops escrow and unused inputs, losing only progress; breaking after completion drops stored outputs, without returning already consumed inputs.
- Soybean meal has **65%** Vanilla Composter probability. Fabric uses the Vanilla compostability table; NeoForge uses its native `compostables` data map. `cantonesedelight:goose_food` includes soybean meal as data preparation only; no Goose implementation in Gate 5.
- Register only `oil_pressing` Type / Serializer and `oil_press_menu` Menu Type for this system. JSON carries source ingredient/count, time, bottled oil result and optional counted byproduct. One bottle yields exactly one bottled oil; no extra container type or fluid.
- Screen layout remains four machine slots plus player inventory and one progress arrow. No fuel, water, energy, fluid gauge, numerical percentage or GUI start button. The server alone consumes, progresses and settles; the client receives Vanilla slot/data synchronization.

---

# 11. Cantonese sausage natural drying — Frozen Gameplay Spec

## 11.1 Chain

```text
minced_pork + sugar + salt
→ raw_cantonese_sausage
→ place/hang in world
→ hanging_cantonese_sausage
→ natural drying
→ cantonese_sausage
```

No drying machine is required.

## 11.2 Placement

`raw_cantonese_sausage` is the player's inventory item. Placing it creates `hanging_cantonese_sausage` in a suitable hanging position.

Gate 6 final amendment: use it on the underside of any block that reasonably supports the hanging center (wood, stone, metal and other suitable blocks; no material whitelist). One input places one hanging unit. Top/side, unsupported/occupied, or existing source/flowing-water placement fails without consuming it or replacing water. Removing the support drops the same raw-or-mature result as removing the sausage. No rack is needed.

No separate hanging-sausage BlockItem.

A future drying rack may be decorative/QoL only; it is not required for V1 and must never be a mandatory gate unless the design changes.

## 11.3 Growth state

Use block state aging, conceptually:

```text
AGE 0 → AGE 1 → AGE 2 → AGE 3 mature
```

Do not register separate half-dried inventory items.

## 11.4 Drying conditions

Drying progresses only when all conditions are satisfied:

1. World/weather is **not raining**.
2. The sausage is not submerged / waterlogged / actively in water.
3. Its chunk is normally server-ticking.

Gate 6 freezes these as the complete validity checks: no additional sky, roof, indoor or neighboring-air exposure restriction. Direct placement into existing water is forbidden. A previously hung sausage can subsequently become waterlogged; filling/draining with a Vanilla water bucket pauses/resumes the same stored progress.

**Important rain rule:** if the world is in rain/thunder weather, drying pauses **regardless of roof, sky visibility or indoor placement**.

Weather returning to clear resumes previous progress; it does not reset.

## 11.5 Duration

Starting balance target: roughly **2 Minecraft days of effective loaded, valid drying time**. Exact duration is tunable.

Gate 6 initial implementation: **48000 effective server ticks** (40 minutes at 20 TPS with continuously valid conditions). AGE 0 is 0–15999, AGE 1 is 16000–31999, AGE 2 is 32000–47999, AGE 3 is 48000/completed. A minimal technical BE saves one NBT int `DryingTicks`; no short-integer menu sync, scheduled-delay accounting, world/day-time difference or offline catch-up. Random tick speed and daylight cycle do not determine progress. Rain/thunder uses the world's weather flags, even during visual weather transitions and in a dry biome.

## 11.6 Harvest

- Mature: collect `cantonese_sausage`.
- Unfinished: removing it returns `raw_cantonese_sausage` and loses drying progress.
- No rot, mold or over-drying failure in V1.

Gate 6 collection: mature right-click or Survival breaking removes the hanging unit and drops exactly **one** `cantonese_sausage`; immature Survival breaking/support loss drops exactly **one** `raw_cantonese_sausage`. Nothing copies BE progress onto the item. Drops remain in the world if inventory is full. Mature units can remain hanging indefinitely without further changes.

---

# 12. Goose / 鹅 — Frozen Gameplay Spec

## 12.1 Identity

The Goose is a **neutral but territorial animal**, not a passive chicken clone and not a hostile monster.

Core personality:

- water-affine
- social/group behavior
- warning behavior before aggression
- territorial attacks
- stronger protection around goslings
- nearby adults may join retaliation
- breedable
- not truly tameable

## 12.2 Behavioral states

Conceptual states:

```text
CALM → WARNING → ATTACK
```

### Calm
Normal wandering, grouping and water-seeking.

### Warning
At close player proximity, an adult goose may face the player, vocalize, spread wings / posture and approach slightly.

If the player backs away, it should de-escalate.

### Attack
Continuing to invade its space or attacking the goose can trigger pursuit and peck/body-check attacks.

## 12.3 Aggression character

- Normal warning range should be close, not ten blocks away.
- Adults near goslings become more protective and easier to trigger.
- Attacking one adult may aggro nearby adults within a bounded local radius.
- Pursuit must end after the player escapes sufficiently; geese must not chase like zombies across huge distances.

Exact radii and timers are balancing parameters.

## 12.4 Combat

- Low damage; threat comes from annoyance and group pressure, not lethal DPS.
- Suggested baseline: ~1–2 damage.
- Light knockback is desirable.

## 12.5 Breeding and food

Preferred food/breeding items:

- soybean
- soybean_meal

Vanilla seeds may also attract/breed geese for intuitive compatibility.

Gate 7: player-bred offspring records one persistent `Domestic` boolean, making normal territorial intrusion slightly less sensitive for all players. It does not identify a breeder/owner, grant taming or enable sit/follow/pet commands. Both wild and domestic geese retaliate when attacked and protect nearby goslings.

## 12.6 Generation

Natural groups should favor open, water-adjacent environments such as river/lake edges, plains near water and swamp edges.

Gate 7 initial group size: **2–4**, sometimes with goslings through Vanilla AgeableMob group behavior. Spawn weight is **6**, appended to the Creature list. The `cantonesedelight:has_goose` biome tag initially includes river, swamp, mangrove swamp, plains, sunflower plains, forest, birch forest and meadow. Actual spawn positions must be bright dry shore land in the Overworld with water within five horizontal blocks (square) and two vertical blocks. Lakes are covered by these land biomes plus the water check. Ocean biomes, underwater positions, Nether and End are rejected; no existing spawn entries are replaced.

## 12.7 Water behavior

The Goose should swim properly, seek nearby water reasonably, and not behave like a land mob sinking to the bottom.

## 12.8 Drops

Adult goose drops:

- `raw_goose`
- optional Vanilla feathers

Do not add goose breast/leg/wing/fat/liver item fragmentation. The Gate 7 post-adjustment explicitly permits only the two generic raw/cooked goose-meat items described in §12.11; `raw_goose` remains the whole prepared raw bird, not divided meat.

No goose egg system in V1.

Gate 7 balance: each adult drops **1 `raw_goose`** and **0–2 Vanilla feathers**; babies drop neither meat nor feathers. Fire does not create a new roasted item/recipe. Standard Animal experience and breeding behavior are reused.

## 12.9 Optional polish

Optional advancement ideas, not core blockers:

- **“惹鹅干什么？”** — first time attacked by a goose; description: “它已经警告过你了。”
- Group-aggro advancement may be added later if desired.

## 12.10 Gate 7 implementation and initial parameters

Goose extends Vanilla `Animal`, not Chicken or TamableAnimal. It has no egg timer, owner, tame flag, commands, riding or inventory. Health starts at 10 HP, attack attribute at 2 HP with small Vanilla knockback (attribute 0.2); ordinary difficulty/armor rules still apply.

| Rule | Wild adult | Domestic adult | Adult protecting a baby |
|---|---:|---:|---:|
| Warning range | 3 blocks | 2 blocks | 5 blocks |
| Warning duration before closer intrusion can attack | 40 ticks | 60 ticks | 20 ticks |
| Attack proximity after warning | 1.75 blocks | 1.25 blocks | 2.5 blocks |

The protection check only searches babies within 6 blocks, at most once per 20 ticks. Calm player detection runs every 10 ticks with line of sight. Warning faces the player, stops wandering, vocalizes and spreads wings. Backing beyond warning range + 0.75 or breaking line of sight ends warning. Holding legal food allows normal approach/tempting for an unprovoked adult without nearby goslings; food does not cancel an existing attack or disable protection.

Attacking an adult immediately provokes it and adults within **10 blocks** in one local query; propagation is not recursive. Hurting a gosling alerts nearby adults, but the gosling never attacks. Each pursuit lasts at most **200 ticks** and ends when player/Goose escapes **12 blocks** from its respective pursuit bounds, when the target is dead/creative/spectator, or after 40 ticks without line of sight. Repeated hits by the current target do not extend that pursuit. After de-escalation there is a 200-tick ordinary-intrusion grace period; a new explicit attack still provokes retaliation.

Food uses `cantonesedelight:goose_food`: soybean, soybean meal, wheat seeds, pumpkin seeds, melon seeds and beetroot seeds. Vanilla TemptGoal, BreedGoal and FollowParentGoal provide attraction, two-parent breeding and gosling following. Parents receive 6000-tick cooldown; babies start at -24000 age ticks and grow normally. The custom `Domestic` flag plus Vanilla age/health/cooldown data persists; warning/attack targets and timers do not persist and restart calm. No owner UUID is introduced.

One Vanilla `AmphibiousPathNavigation` handles land/water, with water path cost relaxed, server-side surface buoyancy and a small shore-collision lift only for dry navigation targets. Bounded local water/shore seeking and cohesion goals favor water and nearby companions without a migration or leader system. Development art is a code-native long-neck white model with orange bill/feet and black eyes, using Vanilla wool material; babies are half size. The 2026-11-09 listening-review revision replaces the temporary parrot/goat/fox proxies with custom mono goose calls for ambient, warning, attack, hurt and death; AI and behavior timings remain unchanged. No new animation/sound library is required.

## 12.11 Gate 7 post-adjustment — ordinary goose meat

`raw_goose` means one whole prepared raw goose (display: Whole Raw Goose / 整只生鹅). Adult Goose still drops exactly one whole `raw_goose` and the existing 0–2 feathers, never `raw_goose_meat`. Entity AI, spawning, breeding, water behavior, Domestic and drop quantities are unchanged.

**1 Raw Goose → 3 Raw Goose Meat**

Farmer's Delight Cutting Board: one `raw_goose` + `c:tools/knife` → exactly three `raw_goose_meat`; no chance, bones, feathers, offal or other byproduct. Normal FD knife durability applies; no custom tool interaction or fixed knife IDs. This is irreversible: no recipe assembles meat back into a whole goose. Keeping the whole bird remains necessary for the existing frozen eight-ingredient `raw_roast_goose` recipe; that recipe and the whole item's existing properties remain unchanged.

`raw_goose_meat` (生鹅肉) and `cooked_goose_meat` (熟鹅肉) are ordinary food items. Their FoodProperties reuse Vanilla Chicken and Cooked Chicken exactly: raw nutrition 2, saturation 1.2 and 30% Hunger I for 600 ticks; cooked nutrition 6, saturation 7.2, no special effects. These are plain poultry, with no specialty-roast buffs or dish mechanics. Future specialty roast remains the higher-value meal tier; this adjustment does not define or modify its recipe or food balance.

One meat cooks into one cooked meat through Vanilla smelting (200 ticks), smoking (100 ticks) or campfire cooking (600 ticks), each with recipe experience 0.35. Experience delivery follows Vanilla: furnaces/smokers accumulate recipe XP, campfires do not separately award XP. No special cooking system or container behavior is added. Common food classification uses canonical `c:foods/raw_meat` and `c:foods/cooked_meat`, appending only the new items.

---

# 13. Crops — Frozen Gameplay Spec

## 13.1 New growable crops

- soybean
- scallion
- ginger
- garlic
- water spinach
- bell pepper

All should remain recognizably Minecraft-like. No seasons, soil fertility, temperature simulation or crop death system.

All six support bone meal.

## 13.2 Soybean and bean sprouts

Soybean uses the soybean item itself as planting material. No separate soybean seed item.

Growth concept:

```text
seedling
→ young plant
→ bean-sprout harvest stage
→ podding stage
→ mature soybean
```

At the designated intermediate stage:

- harvesting yields `bean_sprouts`
- the crop is removed and must be replanted

At maturity:

- harvesting yields soybeans
- soybeans can be replanted

This creates a real choice between early bean-sprout harvest and mature soybean production.

## 13.3 Scallion, ginger, garlic, bell pepper

Each food item itself serves as planting material. Do not add separate seed items unless implementation proves absolutely necessary and the design owner approves it.

## 13.4 Water spinach

Water spinach is the only other crop with a meaningful environmental rule.

- It requires wet farmland / nearby water to continue growing.
- If the water condition is not met, it should stop growing rather than die or pop off.

Exact water-radius detection is an implementation detail.

## 13.5 Harvest model

Gate 3 owner amendment (2026-10-26): harvest behavior is deliberately different across the six crops. Soybean, ginger and garlic use whole-plant break-and-replant harvesting. Mature scallion and water spinach can be right-clicked with `c:tools/knife`, yielding produce while retaining the plant and returning it to an intermediate AGE (initial value: 3 of 7), never AGE 0. Mature bell pepper supports empty-hand fruit picking, retaining the plant at a pre-fruiting AGE (initial value: 4 of 7); Gate 3.1 owner correction: only an empty main hand may trigger fruit picking; ordinary held items and knives must not pick it. Bone meal retains its growth interaction. Normal breaking still uses crop loot rules. This amendment replaces the former break-only rule.

Soybean's bean-sprout harvest window initially uses AGE 3–4; breaking then drops bean sprouts and removes the plant, while AGE 7 yields soybeans. Bone meal may skip the intermediate window. Water spinach growth requires moist farmland or water within a simple four-block horizontal radius, at the soil level or the block above. Dry plants remain in place even if farmland dries into dirt; both random growth and bone meal pause until water returns. Initial planting still requires farmland. There is no separate seed item or bean-sprout crop.

## 13.6 Wild acquisition

Wild crop blocks provide first discovery sources.

Suggested environments:

- soybean — plains / forest-ish areas
- scallion — plains / village-adjacent areas
- ginger — warmer forests / jungle direction
- garlic — plains / forest
- water spinach — riverbanks / swamps / water edges
- bell pepper — warmer regions

These biome choices are balancing/worldgen guidance, not an excuse to make any crop so rare that progression stalls.

Farmer villagers provide a fallback source.

Gate 3 implementation record: wild crops are static discovery blocks using additive biome features; wet wild water spinach may also appear on suitable plains/forest/jungle riverbanks. Existing biome definitions are not replaced. New Vanilla village farm templates receive a small additive crop-replacement rule (approximately 5.88% of eligible Vanilla crop positions, shared between soybean/scallion/garlic); other mod crop states are left alone. Existing chunks are not retrofitted.

---

# 14. Villager trade division — Frozen Gameplay Spec

## 14.1 Farmer

Vanilla Farmer handles crop/plant products and farming fallback, including:

- pineapple
- soybean
- scallion
- ginger
- garlic
- water spinach
- bell pepper

These trades should complement, not replace, wild discovery and farming.

Gate 3.1 baseline: pineapple is guaranteed from Apprentice Farmer; the six growable crops are random conveniences, retaining original Vanilla/FD trades. Each Farmer has two independent 50% opportunities: choose one of soybean/scallion/ginger, and choose one of garlic/water spinach/bell pepper. This gives zero to two crop offers per Farmer, stable by UUID across reopening/restock/save/load. Chosen items retain unlock tiers: soybean/scallion Novice, ginger Apprentice, garlic/water spinach Journeyman, bell pepper Expert. Crop starters cost 2 emeralds per item; pineapple costs 3 emeralds for 2. Stock is initially 12. Exact legacy all-guaranteed crop offers migrate to this limited selection. These balance values may be tuned.

**Pineapple is not growable in V1**, so Farmer trade is a primary stable acquisition route.

## 14.2 Fisherman

Vanilla Fisherman handles:

- shrimp
- sea bass

Fishing remains another acquisition route.

Gate 3 baseline: Novice Fisherman sells 2 shrimp for 2 emeralds; Apprentice sells 2 sea bass for 3 emeralds, initially 12 uses each. Both seafood trades are guaranteed at their reached tiers. Fishing appends shrimp and sea bass as ordinary weighted candidates in the existing one-roll fish pool (initial weight 10 each), retaining all existing entries/weights/functions/conditions and not replacing the table. No extra bonus pool or second aquatic result is added. Both remain items, with no fish entities.

## 14.3 Grocer

### Gate12.1 current implementation — Gate 12 CLOSED / PASS (2026-10-27)

`grocery_shelf` Block/BlockItem and `grocer` Profession with its exclusive shelf POI are registered in common for both Loaders. The shelf is a normal decorative/workstation Block with no BE, Container or Menu. Vanilla villagers acquire the shelf using the normal POI/job-site AI; removing the workstation follows Vanilla profession rules. No other profession or existing Farmer/Fisherman trade logic is modified.

All nine products below already existed, including the plain `cantonese_cookbook` Item and its model/three-language texts. No Cookbook Item was duplicated or newly registered by Grocer. Gate13.0 now adds only the read-only Screen foundation in §15, with ID/stack/sale unchanged. The previously missing planned Item was the shelf BlockItem, not Cookbook. Current actual counts match the planned registry baseline: **75 Item (68 independent +7 BlockItem),20 Block,7 BE,1 Entity,6 Recipe Types/Serializers,3 Menus,1 Profession,1 POI**; **58 Recipes**, including the unique shaped shelf recipe added in Gate12.1.

GrocerTrades centrally defines the five tiers and the nine exact product IDs. Gate12.1 enables the Owner-frozen sale terms below, all with priceMultiplier0.05. The Grocer-only append hook retains every reached-tier product rather than Vanilla's two-random-candidates selection: Novice3, Apprentice6, Journeyman9, Expert9, Master9. Reopening preserves the original MerchantOffer, uses and demand. Normal Vanilla restock, demand, reputation and discount mechanisms are not overridden. Base prices below can therefore change through those Vanilla mechanisms.

Salt, soy sauce and fermented bean curd keep their existing production routes; sales are convenience options. Shelf crafting and reached-tier Grocer purchases now close white-vinegar/oyster-sauce/shrimp-paste Survival gaps, including dependent Wok/Clay Pot dishes. Maltose/five-spice-powder/Cookbook also have formal sale sources. Grocer adds no extra seasoning production chain; the separate Gate13.0 read-only Cookbook UI is described in §15.

Gate12.0 previously verified shelf placement/break/drop, POI mapping and ordinary unemployed-villager natural acquisition/loss on both Loaders. Gate12.1 verifies formal terms/levels, Vanilla merchant transactions and stock/restock/demand/cooldown, unique plank-tag crafting, registry counts and release builds/pins/guards. No old machine suite or broad profession AI rerun is needed. See `GATE120_VALIDATION.md` and `GATE121_VALIDATION.md`. No Grocer Owner TBD remains. Stop after Gate12; no next Gate.

New profession:

```text
cantonesedelight:grocer
```

Workstation:

```text
cantonesedelight:grocery_shelf
```

Grocer sells seasonings and the cookbook, including:

- salt
- white vinegar
- oyster sauce
- soy sauce
- fermented bean curd
- maltose
- shrimp paste
- five-spice powder
- 《食神食谱》

Soy sauce and fermented bean curd may be purchased for convenience, but self-production via fermentation should be more economical for sustained use.

### Owner-frozen V1 product tiers and sale terms

| Tier | Core goods |
|---|---|
| Novice | salt, white vinegar, soy sauce |
| Apprentice | oyster sauce, fermented bean curd, **《食神食谱》** |
| Journeyman | maltose, shrimp paste, five-spice powder |
| Expert | No additions; retains all previous nine |
| Master | No additions; retains all previous nine |

| Tier | Product | Emeralds | Output count | maxUses | XP |
|---|---|---|---|---|---|
| Novice | `salt` | 1 | 4 | 16 | 1 |
| Novice | `white_vinegar` | 1 | 1 | 12 | 1 |
| Novice | `soy_sauce` | 2 | 1 | 12 | 1 |
| Apprentice | `oyster_sauce` | 2 | 1 | 10 | 5 |
| Apprentice | `fermented_bean_curd` | 2 | 1 | 10 | 5 |
| Apprentice | `cantonese_cookbook` | 6 | 1 | 4 | 10 |
| Journeyman | `maltose` | 2 | 1 | 8 | 10 |
| Journeyman | `shrimp_paste` | 3 | 1 | 8 | 10 |
| Journeyman | `five_spice_powder` | 2 | 1 | 8 | 10 |

Uniform priceMultiplier=0.05. These are formal base terms, not test parameters. Expert/Master introduce no new offers, bulk discounts or buybacks in V1; this is a final scope decision, not TBD. Future economy expansion requires a separate optimization-version design. No extra goods or currency.

Important seasonings at a reached tier should not be hidden behind frustrating random-roll trade availability.

## 14.4 Grocery Shelf

V1 Grocery Shelf is a workstation/decorative block. No storage GUI is required.

Gate12.0: ordinary oak-like shelf Block with a basic three-shelf model using Vanilla wood/terracotta textures; axe mining tag appends to existing entries, normal self loot, no complex interactions or GUI. POI holds one worker with normal range1. A common invoker supplies missing Vanilla state-index entries at setup; Loader-populated identical entries are retained, conflicting entries are rejected. Additive `acquirable_job_site`/`village` POI tags never replace Vanilla values. Grocer's only held/acquirable workstation is this POI.

Gate12.1 unique shaped Survival recipe: `PPP / S S / PPP`, P=`#minecraft:planks`, S=`minecraft:stick`;6 tagged planks+2 sticks→1 `cantonesedelight:grocery_shelf`. Vanilla shaped mirroring is allowed, mixed tagged wood types are allowed, no shapeless or second recipe. All other machine/dish/seasoning recipes remain unchanged.

---

# 15. 《食神食谱》 / Cantonese Cookbook — Frozen Gameplay Spec

## 15.0 Gate13.1 current implementation — Gate 13 CLOSED / PASS

Right-click the existing `cantonesedelight:cantonese_cookbook` to open a read-only client Screen. Registry ID, stack1 and the Gate12.1 Grocer sale are retained. Item use neither consumes nor changes the stack/components, creates no world state and does not keep a reference to the held slot. The Screen remains usable after selecting another slot.

Common CantoneseCookbookItem only stores an initially no-op Runnable and invokes it on the client side. Existing ClientSetup (already called by both Loader client entry points) installs the Screen opener. The item has no reference to Minecraft client classes. Dedicated Server neither installs nor invokes the client opener; no ExpectPlatform layer, Menu/Container, new networking, server synchronization or unlock state is added.

The original Gate13.0 pixel-paper UI offers Home, five categories (Wok, Clay Pot, Steamer, Roasting Oven, Ingredients & Processing), paginated entry lists and reusable detail pages. Gate13.1 only adds optional short group notes and note-only operation pages: ingredient groups show five items per page, or four when a note is present. Translated result/title/method, counted ingredient icons, short notes, mouse navigation, Back, Previous/Next and ESC remain. Compatible Ingredient/tag alternatives are retained; a representative item is explicitly identified as one valid example in its tooltip. The UI is not rewritten, and view state remains client-only and non-pausing.

CookbookContent remains display-only: Category, Entry, IngredientGroup and IngredientNote (existing Ingredient + positive display count). Entry stores translation keys, a defensively copied result stack, method/description keys, immutable groups and source Recipe IDs. FormalCookbookContent explicitly selects named production recipes from the current loaded RecipeManager; custom Recipe accessors supply stage ingredients/results/servings/water, and existing serializers expose FD tool/container/result fields. There is no full58-recipe scan, new matcher, execution, discovery, achievement or unlock system. A missing/unreadable source omits that entry with an error instead of guessing a recipe. Actual machine Recipes remain gameplay authority; §15.3 is only a style illustration.

The formal catalog has **28 entries in fixed order: Wok8 /Clay Pot6 /Steamer4 /Roasting Oven4 /Ingredients & Processing6**. Wok follows §5.4 order; Clay Pot follows the6 frozen dish order; Steamer is sea bass, stuffed bell pepper, garlic-vermicelli shrimp, egg custard; Oven is goose, chicken, crispy roast pork, char siu. Processing is salt, cooking oil, soy sauce, fermented bean curd, Cantonese sausage, Grocer. The latter embeds tofu/soy-milk and pork→FD bacon→mince chains rather than creating an encyclopedia. Crispy Rice is only an extra in the claypot-rice entry. Shrimp congee shows3 servings. Each oven entry includes raw-blank crafting, raw blank→whole roast, then Cutting Board + compatible tagged Knife→3 portions; whole and portions are not separate oven recipes.

Instructions describe the current playable machines. Wok text explains Stage1 heat/first stir→Stage2 input/second stir→finish/collect, oil/heat/spatula and burning, without separate oil/tick recipe parameters. Clay Pot displays actual water/servings and its crispy-rice supplement. Steamer displays its four actual recipes, including component-correct plain water for custard separately from shared steaming water. Processing covers both salt routes, all3 oil sources,8 bottled soy sauce,4 fermented bean curd, existing drying conditions and actual Grocer tiers; existing production routes are never described as Grocer-exclusive.

Gate13.0 fixtures remain only in src/audit and are excluded from clean release JARs; Gate13.1 tests use formal content only. UI paper/buttons use original GuiGraphics shapes, existing item icons and Vanilla fonts; no FD GUI copies, third-party art/font or dependencies. All formal entry/method/group/operation labels are translated in en_us/zh_cn/zh_hk, reusing existing dish-title keys. Short descriptions remain summaries, not long scrollable chapters.

Gate13.0's two-scale/three-language foundation matrix remains accepted. Gate13.1 verifies all28 entries, ingredients/stages/results/counts/valid sources, translations and stable ordering on both Dedicated Servers, then one real zh_cn client per Loader: Home/five categories, a formal entry per category, two-stage Wok, long ingredient pages, roast post-processing, Back/Previous/Next/ESC and screenshots. No old machine suite is rerun. See `GATE130_VALIDATION.md` and `GATE131_VALIDATION.md`. Counts remain75 Item/20 Block/7 BE/1 Entity/6 RecipeType+Serializer/3 Menu/1 Profession/1 POI/58 Recipe. No Cookbook Owner TBD remains. Stop afterGate13.

Registry ID:

```text
cantonesedelight:cantonese_cookbook
```

Display name: **《食神食谱》**.

## 15.1 Acquisition

- Purchased from Grocer at a mid-early profession tier (baseline: Apprentice).
- Not free at spawn.
- Not rare dungeon loot.
- No fragment/page collection system.
- Gate12.1 frozen Apprentice sale:6 emeralds→1 Cookbook, maxUses4, XP10, priceMultiplier0.05; item remains stack1. The earlier12–16 emerald suggestion is superseded. Gate13.0 adds the read-only Cookbook UI foundation; formal entry content remains for Gate13.1 and is not implemented by the sale.

## 15.2 Purpose

The cookbook is a **complete guide once acquired**, not a separate unlock tree.

Players may cook without owning it and can discover recipes themselves.

It teaches the gameplay language of each system:

- Wok: stage order
- Clay Pot: water amount / special results
- Roasting Oven: how to prepare raw blanks
- Steamer: multi-layer operation
- Fermentation: prepare, seal, wait
- Oil Press: load oil source + bottle, operate lever
- Sausage drying: hang, clear weather, air, wait

## 15.3 Writing style

Prefer culinary guidance + iconography over technical language such as “Stage 1 JSON array.”

Writing-style illustration only (not an ingredient/stage sequence):

> 蒜香与虾酱交织，出锅时让通菜保持爽脆。

The earlier illustrative sentence placed shrimp paste before water spinach. It was already excluded as stage authority by Gate13.0 and contradicted the Gate11.2-frozen production order. Gate13.1 removes that obsolete sequence; the actual entry uses water_spinach+garlic in Stage1 and shrimp_paste in Stage2, as agreed by §5.4, production JSON and GATE112_VALIDATION. No Gameplay is changed and no unresolved source conflict remains.

The Wok chapter may include the joke/warning that leaving a finished dish over heat too long produces **一坨黑糊糊**.

## 15.4 UI

A custom book-like reading screen is allowed. It is not a container and does not require its own MenuType.

---

# 16. Salt and seawater — Frozen Gameplay Spec

## 16.1 Seawater acquisition

Use a Vanilla glass bottle on valid ocean seawater to obtain:

```text
cantonesedelight:seawater_bottle
```

River/lake water should not count as seawater.

Gate 4 uses the water source block position's Vanilla `minecraft:is_ocean` biome tag, including deep/frozen ocean variants. Source-only raycast, normal interaction permission, and `hasChunkAt` guard are required. Water moved into an ocean biome qualifies; there is no separate seawater fluid or ocean-origin tracking. Ordinary river/swamp/plains water continues to produce Vanilla water bottles.

`seawater_bottle` is an ingredient, not a drinkable beverage mechanic.

## 16.2 Salt routes

Three routes exist:

### Furnace — early/basic route

```text
seawater_bottle → Furnace → small salt output + returned glass bottle
```

### Farmer's Delight Cooking Pot — efficient route

```text
seawater_bottle → Cooking Pot → better/batch salt output + returned glass bottle
```

### Grocer — convenience route

Buy salt directly.

The Cooking Pot should be more efficient than the Furnace. Suggested initial ratio:

- Furnace: 1 seawater bottle → 1 salt, 200 ticks (plus normal fuel), and one returned glass bottle.
- Cooking Pot: 1 seawater bottle → 2 salt, 100 ticks with normal FD heat, and one native ingredient glass remainder. No extra empty vessel is required for salt.

Exact output is tunable.

## 16.3 Technical implementation warning

A Vanilla furnace recipe does not automatically behave like a normal crafting-container remainder recipe. **The furnace route must still return the glass bottle.**

Codex must verify a clean cross-loader implementation. If this requirement is technically problematic, report the conflict rather than silently consuming bottles.

---

# 17. Basic ingredient processing — Frozen Gameplay Spec

Reuse Vanilla/FD systems. Do not create new machines for these.

## 17.1 Cutting Board

```text
potato + knife → starch
farmersdelight:bacon + knife → 2 cantonesedelight:minced_pork
shrimp + knife → peeled_shrimp
```

Do not create potato mash, shrimp shells, fish mince, meat grinders, etc.

**Owner-approved amendment — 2026-10-26:** Minced pork uses the two-step chain
`minecraft:porkchop → farmersdelight:bacon → cantonesedelight:minced_pork`.
Keep Farmer's Delight's existing raw-pork-to-bacon Cutting Board recipe unchanged.
The new Cutting Board recipe consumes one FD bacon and initially yields two minced pork.
Use existing knife interaction; do not add a Cleaver, Shift selection, recipe overrides or alternate board controls.
Check both locked FD versions for overlapping bacon + knife recipes before implementation;
report any actual API or lookup conflict before changing this approved chain.

## 17.2 Cooking Pot

```text
starch + water → vermicelli
FD rice + water → rice_noodles
soybean + water + bottle/container logic → soy_milk
soy_milk → tofu
```

Real tofu coagulation/pressing is abstracted. Do not add nigari or gypsum.

`soy_milk` visually uses a normal Vanilla glass bottle and returns a glass bottle when consumed/processed as appropriate.

Gate 2 implementation record (2026-10-26): these four Cooking Pot recipes use one output per batch and an initial cooking time of 200 ticks. `water` is supplied as one Vanilla water bucket per batch, returning its empty bucket. Soy milk requires one empty glass bottle in the existing FD container slot; processing that bottled soy milk into tofu returns one glass bottle. No new coagulating ingredient is added. These are implementation/balance details, not new cookware mechanics.

## 17.3 No custom noodle item

The Wok dish 豉油皇炒面 uses Farmer's Delight's existing raw pasta/noodle abstraction. Do not register `cantonesedelight:noodles`.

## 17.4 Bean sprouts

Bean sprouts come from soybean crop growth, not from a soybean + water crafting recipe.

---

# 18. Pre-processing intermediates — Frozen Gameplay Spec

Use normal crafting/mixing for simple seasoning/preparation. Do not create extra machines.

## 18.1 Soy sauce mash

```text
soybean + wheat + salt → soy_sauce_mash
```

Then ferment with water.

## 18.2 Cantonese sausage blank

```text
minced_pork + sugar + salt → raw_cantonese_sausage
```

Then hang in the world to dry.

## 18.3 Roast goose blank

```text
raw_goose + five_spice_powder + sugar + salt + soy_sauce + oyster_sauce + maltose + white_vinegar
→ raw_roast_goose
```

## 18.4 Roast chicken blank

```text
chicken + five_spice_powder + sugar + salt + soy_sauce + oyster_sauce + maltose
→ raw_roast_chicken
```

## 18.5 Crispy roast pork blank

```text
pork + five_spice_powder + sugar + salt + soy_sauce + oyster_sauce + white_vinegar
→ raw_crispy_roast_pork
```

## 18.6 Char siu blank

```text
pork + five_spice_powder + sugar + salt + soy_sauce + oyster_sauce + fermented_bean_curd + maltose
→ raw_char_siu
```

Bottled seasoning containers must be returned by these crafting processes.

---

# 19. Soybean production tree

The soybean is a central V1 resource and should remain worth farming.

```text
Soybean crop
├─ intermediate harvest → bean_sprouts
├─ mature soybean + water → soy_milk → tofu → fermented_bean_curd
├─ soybean + wheat + salt → soy_sauce_mash → fermentation → soy_sauce
└─ soybean → Manual Oil Press → cooking_oil + soybean_meal
```

`soybean_meal` feeds/helps breed geese and is compostable.

---

# 20. Container/remainder consistency

The mod should apply consistent container behavior:

- soy sauce bottle consumed → return glass bottle where appropriate
- white vinegar bottle consumed → return glass bottle
- oyster sauce / maltose if represented as bottled items → return their defined container
- cooking oil added to Wok → return glass bottle
- seawater processing → return glass bottle
- soy milk consumption/processing → return glass bottle
- Steamer / Clay Pot water bottles → return glass bottle
- Oil Press bottle input becomes bottled cooking oil rather than disappearing

If a returned container cannot enter the player's inventory, safely drop it in the world rather than deleting it.

Exact item-component implementation is technical, but container preservation is a gameplay requirement.

---

# 21. Third-party compatibility policy for V1

V1 deliberately avoids broad generic compatibility systems that increase implementation complexity.

### Do not build in V1

- generic Wok vegetable/meat compatibility
- generic third-party oil-source recognition
- generic drying framework

### Pineapple compatibility

A lightweight pineapple-tag compatibility may be supported **only if a stable public/common tag is verified for the exact 1.21.1 ecosystem**. Do not guess tag names and do not add a hard dependency on another pineapple mod merely for compatibility.

This is non-blocking: Cantonese Delight must work standalone with its Farmer-sold pineapple.

---

# 22. Balancing parameters — explicitly tunable

The following are not gameplay-authority values and may be tuned during playtesting:

Exception: Gate8.1 portion values in §7.8, Gate9.1 steamed-food values in §8.9, Gate10.1 Clay Pot food values in §6.8, and Gate11.2 Wok oil/timing/effective-stir durability plus Gate11.3 Wok food/crafting values in §5 are Owner-frozen. Do not tune those without a further Owner decision. Wok dish FoodProperties/Buffs and cookware crafting are frozen in §5.11–5.12; no Wok Owner TBD remains. Gate12.1 Grocer base sale terms, no Expert/Master additions/bulk/buybacks, and shelf crafting in §14 are also Owner-frozen; no Grocer Owner TBD remains.

- food hunger/saturation values
- cooking times in ticks
- Wok oil charges per bottle / maximum reserve
- Wok burn safe-window durations
- `burnt_mess` exact Hunger duration
- Clay Pot serving count
- fermentation output batch counts
- exact 3-day / 5-day fermentation timings
- oil pressing input quantities and cycle time
- sausage drying duration
- goose aggression radii, chase duration, damage and knockback
- crop drop counts and growth speeds
- wild crop generation frequency
- villager emerald prices, stock and XP
- fishing loot probabilities
- Farmer/Fisherman trade quantities
- salt output counts

Changing these values is allowed without redesigning the mechanic.

---

# 23. Implementation non-goals

Codex should not spend V1 scope on:

- elaborate fluid capability systems where a charge/container abstraction is enough
- custom technology-style energy networks
- separate classes/items for every visual intermediate state
- custom container UI for systems intentionally designed as world interactions
- premature cross-mod abstraction layers
- body-part meat fragmentation
- advanced food spoilage
- temperature/humidity simulation
- recipes or dishes that are not in the authoritative 22-dish list

---

# 24. Recommended implementation order (non-normative)

This section is a suggested build sequence, not gameplay authority.

### Phase A — project skeleton and dependency verification

1. Confirm Minecraft 1.21.1 Architectury project structure.
2. Confirm Fabric + NeoForge targets.
3. Pin Farmer's Delight dependency per loader.
4. Verify exact upstream registry IDs/API surfaces for rice, raw pasta/noodles, tomato sauce, Stove heat detection, Cutting Board and Cooking Pot recipe integration.

### Phase B — registries and data-only content

1. Register items/blocks/entities/recipe types/menu types/profession/POI.
2. Add lang entries and placeholder assets.
3. Add normal crafting and FD-reused recipes.

### Phase C — crops, wild crops and basic acquisition

1. Six crops.
2. Soybean intermediate bean-sprout harvest.
3. Water spinach water condition.
4. Wild crops/worldgen.
5. Fishing loot for shrimp/sea bass.
6. Farmer/Fisherman trades.

### Phase D — core processing systems

1. Fermentation Crock.
2. Manual Oil Press + GUI.
3. Sausage drying.
4. Salt routes.

### Phase E — cooking systems

Suggested order from simpler to more complex:

1. Roasting Oven
2. Clay Pot
3. Wok
4. Steamer + dynamic tower GUI

### Phase F — Goose

Implement AI, spawning, breeding, drops and aggression behavior.

### Phase G — Grocer and cookbook

Implement trades and the cookbook screen/content.

### Phase H — polish and acceptance

- particles/sounds/models/animations
- recipe/data validation
- container remainder tests
- chunk unload/reload tests
- Fabric/NeoForge parity
- multiplayer/server-authority tests
- balance pass

---

# 25. Acceptance checklist

**Current release-quality rule — Owner revision, Gate14A.0 (2026-10-28):** Placeholder/development-quality art and temporary identity resources must not ship in the formal V1 release. KI-01 is superseded by RB-02 Final Art & Visual Assets, an open Release Blocker. RB-01 remains closed by Gate14.0.1. Final integration regression (Gate14.1) is paused until art-blocker closure and further Owner approval. See GATE14A0_FINAL_ART_INVENTORY.md; prior Gate functional/resource-loading PASS records remain historical facts and are not final-art approval. This rule changes release acceptance only, not gameplay, recipes or balance.

V1 should not be considered gameplay-complete until all of the following are true:

- [ ] Exactly the authoritative 22 finished dishes are implemented.
- [ ] No deleted legacy dish has silently returned.
- [ ] Wok has two-stage cooking, spatula activation, oil reserve and burnt-mess overcooking.
- [ ] Wok Stage 1/Stage 2 assignments match this document.
- [ ] Clay Pot supports dry/low-water/high-water recipes, congee servings and guaranteed crispy rice.
- [x] Roasting Oven has three independent GUI roasting lanes sharing one fuel system; each raw/output slot holds one item, and idle heat pauses (Gate 8).
- [ ] Steamer supports 1–3 physical layers and one shared dynamic GUI displaying every layer.
- [ ] Steamer layers have independent progress but shared water/heat.
- [ ] Fermentation only progresses in normally loaded chunks; no force-load/offline catch-up exists.
- [ ] Soy sauce and fermented bean curd take multiple Minecraft days by default.
- [ ] Oil Press uses a simple GUI plus manual world lever start.
- [ ] Sausage drying pauses globally whenever it is raining, even under a roof.
- [ ] Sausage drying does not use a mandatory machine.
- [ ] Goose is territorial, social, protective, breedable and not tameable as a pet.
- [ ] Soybean intermediate growth can be harvested as bean sprouts.
- [ ] Water spinach requires nearby water to grow.
- [x] Farmer handles pineapple/crops; Fisherman handles shrimp/sea bass; Grocer handles seasonings/cookbook acquisition (Cookbook functionality remains separate).
- [x] Grocer sells soy sauce and fermented bean curd at Owner-frozen convenience prices; original self-production remains.
- [x] Salt can come from Furnace, Cooking Pot or Grocer.
- [ ] Furnace seawater route returns the glass bottle.
- [ ] No Cantonese Delight duplicate generic noodle item exists.
- [ ] Glass/container remainders are preserved consistently.
- [ ] No forced chunk loading is introduced.
- [ ] Fabric and NeoForge behavior is functionally equivalent.

---

# 26. Final implementation instruction to Codex

> Treat this file as the authoritative V1 gameplay specification. Do not simplify, expand or reinterpret gameplay behavior merely because another implementation is easier. You may choose the technical architecture. If a specification requirement is incompatible with Minecraft 1.21.1, Farmer's Delight, Architectury, Fabric or NeoForge, report the conflict and propose options before altering gameplay. Do not add out-of-scope content without explicit approval.
