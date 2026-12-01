# Cantonese Delight / 粤菜乐事

> 2026-11-09 音效与粒子第一版：新增12个声音事件、23段单声道Ogg及三语言字幕；炒锅滋啦/翻炒/过火反馈、鹅叫与Grocer工作声已接入。双端服务端反馈包/正式配方和客户端原生音频解码检查通过，仍待Owner听审与粒子视觉确认。双击根目录 `Start-Sound-Review.cmd` 试听。[更新记录](docs/SOUND_PARTICLE_UPDATE.md)

> 2026-11-09 挂炉渲染修复：纠正批量导入完整模型覆盖下半格的回归，恢复28下半+33上半，避免上半重复绘制。保持solid层、炉内点亮材质与发光参数；两端实际客户端通过新增边界/渲染层检查。[修复记录](docs/ROASTING_OVEN_RENDER_FIX.md)

> 2026-11-09 模型资源归位：Owner通过六种作物生长验收；71份正式模型与72张实际引用的自制PNG已同步生产assets。Fabric / NeoForge实际客户端均通过20方块、94状态、75物品的资源烘焙检查。高作物两格逻辑、榨油器动态部件及新尺寸碰撞框仍待后续行为接入，RB-02保持OPEN。[导入记录](docs/MODEL_RESOURCE_IMPORT.md)

> 2026-11-08 挂炉两格更新：Owner 已要求两格占位、碰撞、上下半交互及拆除。代码与模型已保存，Fabric / NeoForge 服务端、磁盘重启、客户端资源及无审计构建专项检查均 **PASS**；项目整体 Release Ready 状态仍按既有 RB-02 记录。见 [更新记录](docs/ROASTING_OVEN_TWO_BLOCK_UPDATE.md)。


Minecraft 1.21.1 · Architectury · Fabric + NeoForge · Farmer's Delight addon.
Current release status: **RB-02 Final Art & Visual Assets OPEN / BLOCKED** (Owner revision, 2026-10-28). Placeholder/development-quality art and temporary identity assets cannot ship in V1. **RB-01 remains CLOSED; Gate14.1 Final Integration Regression is PAUSED pending art-blocker closure.** Gate14A.0 inventories all75 Item icons,20 Blocks,Goose,Grocer clothing,UI,sounds/particles:40 explicit shared placeholders plus28 Vanilla food proxies require replacement; seven BlockItem previews follow their unfinished models. No assets/gameplay were changed. [Art inventory and batches](docs/GATE14A0_FINAL_ART_INVENTORY.md) · [Full asset matrix](docs/audit/gate14a0/ASSET_MATRIX.md). Wait for Owner production-order decision; V1 is not Release Ready.
Last gameplay fix: **RB-01 CLOSED / Gate 14.0.1 PASS** (2026-10-28). Fermentation Crock preparation now accepts FoodProperties OR the existing cooking ingredient tag, with no recipe-candidate admission checks. Only complete unique recipes seal; incorrect preparations remain silent, editable and water-preserving. Both Loader targeted tests, actual new-JVM wrong-preparation recovery, clean builds/pins/release guards pass. Recipe times120000/72000, yields8/4 and all58 recipe JSONs remain unchanged. At completion of that fix, the then-confirmed gameplay blocker count became0; the later Owner art standard above introduces RB-02 and pauses final integration. [Fix validation](docs/GATE1401_VALIDATION.md) · [Historical release audit](docs/GATE140_RELEASE_AUDIT.md). Stop before Gate14.1.

Last completed feature milestone: **Gate 13 CLOSED / PASS — Cantonese Cookbook Formal Content**. Right-click the existing stack1 Cookbook for28 formal entries: **Wok8 /Clay Pot6 /Steamer4 /Roasting Oven4 /Ingredients & Processing6**. A curated adapter reads named current production Recipes; no recipe matching/execution, full58-recipe scan or unlock system. Ingredients/tags, component-correct water bottles, servings and roast portions follow the actual sources. The existing Screen only gains short group notes and compatible-ingredient hints. All three languages are complete; both real zh_cn clients pass five categories/formal details/long pages/navigation, and Dedicated/data checks, clean builds/pins/release guards pass. No Cookbook Owner TBD remains. Current **75 Items,20 blocks,7 BEs,1 Entity,6 Recipe Types/Serializers,3 menus,1 Profession,1 POI,58 recipes**. Grocer/item/food/machine/gameplay Recipe data remain unchanged. [Gate13.1 validation](docs/GATE131_VALIDATION.md) · [Gate13.0 foundation](docs/GATE130_VALIDATION.md). Stop after Gate13.

Previous milestone: **Gate 11 CLOSED / PASS — Gate11.3 Wok Finalization**. Eight production Wok dishes now use Owner-frozen FoodProperties, existing FD Nourishment and only their approved Vanilla buffs. Craft one Wok with `I I / IIS / III` (7 iron ingots +1 stick); craft one spatula with a vertical iron/stick/stick column (1 iron ingot +2 sticks). Spatula durability remains256. The existing two-stage machine, 4/1/8 oil, 160/160/300/200 timings, exploration, break and persistence rules are retained. Current **74 Item IDs,19 blocks,7 BEs,1 Entity,6 Recipe Types/Serializers,3 menus,57 recipes**. Gate12.1 now closes the remaining seasoning sources, so all eight Wok dishes have Survival chains. No Wok Owner TBD remains. [Gate11.3 validation](docs/GATE113_VALIDATION.md) · [Gate11.2 gameplay validation](docs/GATE112_VALIDATION.md) · [Authoritative spec](docs/CANTONESE_DELIGHT_V1_SPEC.md) · [Survival sources](docs/SURVIVAL_ACQUISITION.md). Stop before the next Gate.

All five Clay Pot Owner TBDs are closed: six normally edible dishes each grant existing FD Comfort plus one approved Vanilla effect; crispy rice is plain 2 nutrition /0.6 saturation modifier. Craft one Clay Pot with seven minecraft:brick in B B / B B / BBB. Gate12.1 Grocer oyster sauce closes the remaining Clay Pot and crispy-rice Survival ingredient gaps. Gate10.1 historical validation: Both Gate10.1 data-only pre-world probes and release builds/checks pass; machine logic and its six recipe JSONs are unchanged. GUI cookware may accept arbitrary items; world cookware may classify broad ingredients but never consult actual recipes for acceptance. Crock consistency migration is now complete in Gate14.0.1.

Wok manual entry: use `/give @s cantonesedelight:wok` and `/give @s cantonesedelight:wok_spatula` in a command-enabled local test world. Place above a lit campfire/FD stove, add cooking_oil and the Stage1 ingredients from the validation table, wait8 seconds, stir once, add Stage2 ingredients, stir again and wait8 seconds. Collect empty-handed within15 seconds of DONE or during the following10-second warning period. Wrong ordinary items can be inserted and withdrawn LIFO while preparing. Wok and spatula now have the shaped Survival recipes above. Current build version: `0.1.0-gate13.1`.

Both former Steamer Owner TBDs are closed. For the four steamed dishes, normal hunger is required to eat; there is no always-eat, Comfort or custom effect. Shift-right-click to stack on top; click any layer to open the shared GUI. Inserting below existing towers or joining towers remains prohibited. All four steamed dishes now have ingredient acquisition chains through the existing routes and Gate12.1 Grocer oyster sauce.

Manual Gate 8 test: `./tools/Start-ManualClient.ps1 -Loader Fabric` (or `NeoForge`), then use a new command-enabled test world. Give yourself `cantonesedelight:roasting_oven`, any of the four `raw_roast_*` / `raw_char_siu` blanks and Vanilla fuel. Use the GUI; each blank Shift-click moves one item and takes 60 seconds of active processing. See the Gate 8 report for exact IDs, restart tests and release hashes. Gate12.1 Grocer seasoning sales now close the roast-blank ingredient gaps.

Gate 8.1: put a whole roast on FD's Cutting Board and use any legal tagged knife to receive exactly three matching `_portion` items. Only portions can be eaten; whole items have no FoodProperties. For effect testing, eat while hungry. Ordinary goose meat and its earlier processing chain remain unchanged.

## Build

Windows手动客户端：双击根目录 `Start-Fabric-Client.cmd` 或 `Start-NeoForge-Client.cmd` 直接启动；`Start-Client.cmd`提供两端选择菜单。启动器使用最近一次构建的正式JAR并自动复制到对应本地测试环境，保持游戏打开，错误时保留控制台。不会自动重新构建；修改代码或资源后先执行下方构建命令。沿用 `tools/Start-ManualClient.ps1` 的Java21、原有本地依赖及离线测试身份，不读取启动器账户凭据。

Use a **Java 21 JDK** for Gradle and compilation (tested: Amazon Corretto 21.0.5.11.1). Set `JAVA_HOME` / `JAVA21_HOME` locally; no machine-specific JDK path is checked in.

```powershell
$env:JAVA21_HOME = 'C:/path/to/jdk-21'
./tools/gradle21.ps1 clean build verifyPinnedModArtifacts
```

On Linux/macOS set `JAVA_HOME` to JDK 21 and run `./gradlew clean build verifyPinnedModArtifacts`. Windows users with an existing single HTTP system proxy can pass `-UseSystemProxy` to `tools/gradle21.ps1`; this does not change or save system settings.

Outputs (exclude `-dev` / `-sources` files when installing):

- `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate13.1.jar`
- `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate13.1.jar`

Dependencies are resolved by explicit Maven coordinates. Do not vendor Minecraft, Loader, API or FD JARs. User-provided `1.21.1-*/` installations, `.tools/`, build caches and game run directories are ignored.

## Isolated Gate 1 probes

For interactive local testing with the production JAR and existing game libraries, run `./tools/Start-ManualClient.ps1 -Loader Fabric` or `-Loader NeoForge`. Use a new creative world with commands enabled. The script uses an offline `CantoneseTester` identity and leaves the game open; it does not read launcher credentials. `-CheckOnly` verifies local classpath files without starting Minecraft or installing the mod. Set `-MinecraftRoot` if the launcher libraries/assets live elsewhere. Windows PowerShell 5.1 is supported. Client logs are `manual-client.stdout.log` and `manual-client.stderr.log` inside the selected local environment.

`src/audit/` is included **only** with `-Pgate1Audit`. That build is a test artifact, not a distributable. The probes add no gameplay registrations beyond the separately approved main content. Temporary honey-bottle/sugar recipes and a gated furnace Mixin test technical behavior, then restore the recipe manager. Use only disposable test worlds: probes operate at `(0, 100, 0)` and `(8, 100, 8)` and clean up nearby test item entities.

After reviewing and accepting the Minecraft EULA:

```powershell
./tools/Prepare-AuditServers.ps1 -AcceptMinecraftEula
./tools/gradle21.ps1 -Pgate1Audit :fabric:runServer :neoforge:runServer
```

Success requires both `GATE1 SERVER AUDIT SUCCESS` log markers and exit code 0. Client probes built with `-Pgate1Audit build` can be tested against existing installations using `tools/Start-LocalClient.ps1`; supply `-Environment`, `-ModJar`, and optionally `-MinecraftRoot` / `-JavaHome`. They use a development identity without reading account files, dismiss initial accessibility onboarding in memory, verify the title screen, and exit. Move the injected `mods/cantonesedelight-gate1-audit.jar` out afterwards.

Always rebuild **without** `-Pgate1Audit` before distribution. Gate 1 evidence, known limitations and dependency versions are recorded in [the validation report](docs/GATE1_VALIDATION.md).

The separately approved bacon-to-minced-pork chain and its two-Loader verification are recorded in [the amendment](docs/MINCED_PORK_AMENDMENT.md). To repeat that focused runtime check, use `-Pgate1Audit -PmincedPorkAudit :fabric:runServer :neoforge:runServer`; `-Pgate1Audit -PbaconPreflight` checks upstream recipes while excluding this mod's approved recipe.

## Gate 2 verification

Run `./tools/gradle21.ps1 -Pgate1Audit -Pgate2Audit :fabric:runServer :neoforge:runServer` in disposable worlds. Both `GATE2 CONTENT AUDIT SUCCESS` markers and exit code 0 are required. `-Pgate2Preflight` checks the three cutting inputs against upstream recipes before adding new recipes. The shared cutting/cooking fixtures now operate at `(16,300,16)` to support normal-terrain worlds, restore blocks and recipes, and remove test-created drops. They invoke real FD block entities, cached cutting lookup and vanilla crafting ResultSlot; the temporary bowl fixture never ships.

Audit client builds check all current item models, textures and translation keys after reaching the title screen. Always run `clean build verifyPinnedModArtifacts` without audit properties afterwards, followed by `./tools/Verify-ReleaseJars.ps1`. No audit classes or third-party JARs belong in release artifacts.

Cooking Pot water is one water bucket per batch (the empty bucket is returned). Soy milk requires an empty glass bottle in FD's container slot. Cooking tofu from soy milk returns the ingredient's glass bottle as a world drop, following FD behavior. Each pot recipe cooks for an initial 200 ticks and yields one item; balance values remain tunable.

## Gate 3 verification

Plant each of the six crop food items directly on farmland. Soybeans yield sprouts at AGE 3–4 or soybeans at AGE 7 when broken. Ginger and garlic are whole-plant harvests. Mature scallion/water spinach can be cut with any `c:tools/knife` (two produce, AGE 7→3, one durability). Mature bell pepper yields two fruit only on empty-main-hand right-click (AGE 7→4). Knives and other held items do not pick it; bone meal retains growth behavior. Dry spinach pauses without popping off, even if farmland becomes dirt; new planting still needs farmland.

Wild plants and village crops occur in newly generated chunks. Pineapple and both seafood trades remain guaranteed at their tiers. Each Farmer has two stable 50% crop convenience draws (soybean/scallion/ginger; garlic/water spinach/bell pepper), selecting at most one crop from each group. UUID-based choices persist across reopening, restock and save/load; exact legacy crop offers migrate to the limited selection, retaining Vanilla/FD offers. Fishing appends shrimp and sea bass (weight 10 each) to the existing one-roll fish candidate pool, retaining its original entries, functions and conditions. It adds no bonus pool. Pineapple is sold by Apprentice Farmers, never planted.

```powershell
./tools/Prepare-Gate3AuditServers.ps1
./tools/gradle21.ps1 -Pgate1Audit -Pgate3Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -Pgate1Audit -Pgate3Audit -Pgate3Reload :fabric:runServer :neoforge:runServer
```

The normal-terrain disposable audit worlds use seed `8675309`. The first pass tests actual crops, trades, root fishing loot and new-chunk/village generation, then leaves six AGE fixtures for a real stop/restart check. Both passes must exit 0 with `GATE3 CONTENT AUDIT SUCCESS` / `GATE3 DISK RELOAD SUCCESS`. Crop tests use `(16,300,16)` and persistence fixtures `(32+3*i,300,32)`; never run in a valued world. Audit clients verify 48 growth-state models plus six wild models and platform-appropriate cutout layers. Rebuild without audit properties before distribution.

## Gate 4: salt and fermentation

Use glass bottles on ocean-biome water sources for seawater. Each bottle gives one salt in a furnace (200 ticks with fuel) or two in FD's Cooking Pot (100 ticks with heat); each returns one glass bottle as a world drop. Hopper output extracts salt; collect dropped bottles above the furnace separately.

Craft the crock with seven terracotta in a U shape. Insert valid ingredients one at a time, add plain water if required, and use an empty hand to seal. Sneak with an empty hand withdraws the last solid ingredient before sealing. Soy sauce uses one mash and one water charge for eight servings after 120000 effective BE ticks; bean curd uses one tofu and one salt for four servings after 72000 ticks. No heat or GUI. Water potion/bucket input returns its original container immediately.

Empty hand opens an unfinished batch early, refunds solids and resets progress; water remains recoverable using an empty glass bottle. Ready sauce requires one empty bottle per serving; ready bean curd is collected four at a time with an empty hand. Collect liquids before breaking a crock: unbottled liquid is not converted into free glass containers. Chunk unload, offline time and day-time jumps add no progress.

```powershell
./tools/Prepare-Gate3AuditServers.ps1
./tools/gradle21.ps1 -Pgate1Audit -Pgate4Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -Pgate1Audit -Pgate4Audit -Pgate4Reload :fabric:runServer :neoforge:runServer build
```

Require two `GATE4 SERVER AUDIT SUCCESS` and two `GATE4 DISK RESTART AUDIT SUCCESS` markers. The first pass includes Gate 2/3 regression and genuine ticking/unload tests; the second checks a new JVM's saved batches, water, partial output, furnace state and container/codec boundaries. Audit clients also check three crock models. See [the Gate 4 report](docs/GATE4_VALIDATION.md) for balance, test limits and its production build verification.

## Gate 5: manual oil press

Craft the press with `ISI / PBP / PPP`: iron ingots, stick, planks and a barrel. Right-click the body for its four-slot GUI. Load source and empty glass bottles, then right-click the physical upper handle to start one batch. The handle quickly drops, then smoothly rises with batch progress and reaches its starting position at completion. The machine continues with the GUI closed or reopened. No fuel, water, fluid tank or automatic power.

Each batch takes 100 effective server ticks (5 seconds at 20 TPS): four soybeans produce one bottled cooking oil and two soybean meal; eight pumpkin seeds or eight melon seeds produce one bottled oil with no byproduct. Every batch consumes one glass bottle. Soybean meal composts at 65%; its `cantonesedelight:goose_food` tag prepares for later Goose implementation only.

Inputs enter a locked server batch at start. Both output capacities must fit; settlement commits both products together. Chunk unload/restart pauses and preserves progress. Breaking unfinished equipment returns the original batch and unused inputs, with no partial products; finished equipment drops its stored results. There is no automatic next batch or offline catch-up.

```powershell
./tools/Prepare-Gate5AuditServers.ps1
./tools/gradle21.ps1 -Pgate1Audit -Pgate5Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -Pgate1Audit -Pgate5Audit -Pgate5Reload :fabric:runServer :neoforge:runServer build
```

Both `GATE5 SERVER AUDIT SUCCESS` and `GATE5 DISK RESTART AUDIT SUCCESS` markers are required per Loader. Dedicated GUI audit servers use `-Pgate5UiServer` with `-Pgate1Audit -Pgate5Audit`; connect the matching existing client using `Start-LocalClient.ps1 -Gate5Audit -AuditServerPort 25585` (Fabric) or `25586` (NeoForge). These isolated localhost-only servers use development identities and temporary gameplay fixtures. Both real network GUI clients must report `GATE5 CLIENT NETWORK GUI SUCCESS`. Move injected audit JARs out and rebuild without audit properties before release. Full Gate 2/3/4 suites are not needed for this stage; the targeted tests cover shared registrations and the accepted four-serving bean-curd balance.

## Gate 6: natural sausage drying

Use a raw Cantonese sausage on the underside of any suitable supporting block, including stone or metal as well as wood. Direct placement into existing source/flowing water is rejected without consumption. One raw item places one hanging unit. AGE changes at 16000, 32000 and 48000 effective ticks. Rain or thunder pauses every hanging sausage, including roofs, indoors and dry biomes. A sausage flooded after placement retains its block and progress; drain the water to resume. No sky or extra air-neighbor check, heat or offline catch-up.

Right-click a mature unit or break it to drop one finished sausage. Breaking an immature unit or removing its support drops one raw sausage with no retained progress. Drops stay in the world when inventory is full. The finished unit can hang indefinitely.

For manual testing, run `./tools/Start-ManualClient.ps1 -Loader Fabric` or `-Loader NeoForge`; the entry follows `mod_version` automatically. In a new creative world with commands enabled, use `/give @s cantonesedelight:raw_cantonese_sausage 4`, build a beam with space below, and use the raw item on its underside. Mature collection returns the finished item. `/time` cannot accelerate drying; `/weather rain` pauses it.

```powershell
./tools/Prepare-Gate6AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate6Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate6Audit -Pgate6Reload :fabric:runServer :neoforge:runServer build
```

Require `GATE6 SERVER AUDIT SUCCESS` and `GATE6 DISK RESTART SUCCESS` per Loader. Actual client tests use `-Pgate6ClientServer` plus `-Pgate1Audit -Pgate6Audit`; connect an isolated local client with `Start-LocalClient.ps1 -Gate6Audit -AuditServerPort 25587` (Fabric) or `25588` (NeoForge), supplying its environment and matching audit JAR. Require `GATE6 CLIENT NETWORK SUCCESS` and `GATE6 NETWORK CLIENT SERVER SUCCESS`. Rebuild without audit properties before manual play or distribution.

## Gate 7: Goose

Goose favors river/swamp and freshwater banks in eight selected Overworld biome types. Weight 6, target group 2–4; shore checks reject dry sites, underwater/ocean, Nether and End. Spawns append through Architectury without replacing existing lists. Adults have 10 HP, 2 HP attack damage and slight knockback. Wild adults warn inside 3 blocks; staying closer than 1.75 blocks for 40 ticks triggers attack. Domestic adults tolerate closer approach; adults near goslings are more protective. One local 10-block retaliation query alerts adults, never recursively. Pursuit ends within 200 ticks / 12 blocks; escaping clears it.

Soybeans, soybean meal, wheat/pumpkin/melon/beetroot seeds attract and breed geese. Vanilla two-parent breeding produces a baby with a single `Domestic` flag, not an owner or pet. Age, health and breeding cooldown save normally; aggression does not persist. One amphibious navigator, buoyancy and small shore assistance handle water and land. Adults drop one raw goose and 0–2 feathers; babies drop neither. No eggs, taming, commands, riding or storage.

Manual test: use the existing `Start-ManualClient.ps1 -Loader Fabric` / `NeoForge` entry. In a fresh test world with commands, `/summon cantonesedelight:goose ~ ~ ~` and `/give @s cantonesedelight:soybean 16`. Test territorial behavior in Survival with an empty hand; Creative/Spectator players are ignored. Legal held food can calm ordinary approach, but does not cancel provoked attacks or baby protection. A nearby pond allows swimming/shore testing. Development art and Vanilla sounds are temporary.

```powershell
./tools/Prepare-Gate7AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate7Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate7Audit -Pgate7Reload :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate7Audit -Pgate7FoodAudit :fabric:runServer :neoforge:runServer build
```

Require `GATE7 SERVER AUDIT SUCCESS`, `GATE7 DISK RESTART SUCCESS` and `GATE7 FOOD FOLLOW SUCCESS` per Loader. Actual client tests add `-Pgate7ClientServer`; the matching isolated client uses `Start-LocalClient.ps1 -Gate7Audit -AuditServerPort 25589` (Fabric) / `25590` (NeoForge), supplying environment and audit JAR. Require `GATE7 CLIENT NETWORK SUCCESS` / `GATE7 NETWORK CLIENT SERVER SUCCESS`. Rebuild without audit properties for manual play or release. Do not run fixtures in valued worlds.

### Gate 7 post-adjustment: ordinary goose meat

Keep `raw_goose` whole for the existing roast blank, or irreversibly cut one into three `raw_goose_meat` using `c:tools/knife`. Normal FD knife wear, no byproducts. Adult Goose still drops one whole raw bird, never divided meat. Each meat cooks 1:1 through Furnace (200 ticks), Smoker (100 ticks), or Campfire (600 ticks); recipe XP 0.35 follows Vanilla delivery. Raw/cooked foods use Vanilla Chicken/Cooked Chicken properties, with temporary Vanilla poultry icons. No new dependency or special cooking system.

```powershell
./tools/Prepare-GooseMeatAuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -PgooseMeatAudit :fabric:runServer :neoforge:runServer build
```

This runs only the incremental death/cutting/old roast-blank/three-cooking checks, not old Gate suites. Require two `GOOSE MEAT POST AUDIT SUCCESS` markers and exit 0. Resource-only clients use `Start-LocalClient.ps1 -GooseMeatAudit` with matching isolated environment/audit JAR. Rebuild formally without audit properties afterwards; the normal manual launcher selects the current `mod_version` automatically.
