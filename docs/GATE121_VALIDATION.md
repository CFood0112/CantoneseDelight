# Gate 12.1 — Grocer Trades & Survival Finalization

2026-10-27 · `dev/v1-implementation` · `0.1.0-gate12.1`

**Gate 12 CLOSED / PASS**。九条销售、货架生存合成、Expert/Master V1范围全部获Owner冻结并验证，无Grocer Owner TBD。Gate12.0+12.1统一作为完整Grocer成果提交，不合并main，不进入下一Gate。

## 九条正式销售

全部priceMultiplier=0.05；表中为基础绿宝石价格，原版需求/声望/折扣仍会影响实际价格。

| 等级 | 商品 | Emeralds | 输出数 | maxUses | XP |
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

沿用12.0已达等级完整追加接口。1–5级精确3/6/9/9/9条；没有随机抽2条。Expert/Master不增加商品、不做批量折扣、不做买回，这是正式V1范围，未来扩展另行设计，不再列TBD。Cookbook仍为原有stack1普通Item，可购买但没有功能或GUI。

本轮生产代码仅把GrocerTrades的空approvedTerms填成上述9项不可变正式Map；不改追加钩子、职业/POI或任何补货/需求/声望逻辑。

## Grocery Shelf生存合成与闭环

唯一Vanilla shaped Recipe `cantonesedelight:crafting/grocery_shelf`：

```text
PPP
S S
PPP
```

P=`#minecraft:planks`、S=`minecraft:stick`；6任意标签木板+2木棍→1货架。正常镜像与不同木种混合可用；没有shapeless或第二条替代。

Survival路线：木板/木棍→货架→原版无职业村民认领成为Grocer→新手白醋、学徒蚝油、老手虾酱。麦芽糖/五香粉也有老手来源；依赖这些商品的既有Wok/Clay Pot及其他料理的原料缺口随之关闭，没有修改原料理或机器配方。盐继续海水加工、酱油/腐乳继续发酵，Grocer额外提供便利购买。

Survival清单全部75项现有获取路径，不等于所有功能都实现：例如Cookbook仅有获取及普通Item，功能/GUI仍未实现。顺带纠正清单旧`burnt_mess`仍写“缺Wok合成”的历史遗留，Wok/锅铲合成实际上Gate11.3已完成；本轮未改其玩法。

## 定向双Loader验收

| 项目 | Fabric | NeoForge |
|---|---|---|
| 唯一shaped shelf Recipe、输出1，无无序替代 | PASS | PASS |
| 全部11种Vanilla木板及混合木板、正常镜像 | PASS | PASS |
| 逐格缺材料、中心多材料、同数量错误图案均不匹配 | PASS | PASS |
| 新生成与逐级晋升村民均3/6/9/9/9条 | PASS | PASS |
| 九商品基础价/数量/maxUses/XP/0.05精确 | PASS | PASS |
| Expert/Master零新增、无绿宝石买回结果 | PASS | PASS |
| Cookbook plain stack1，实际可购1本 | PASS | PASS |
| 九商品分别经原版MerchantMenu输出槽Shift-click交易 | PASS | PASS |
| 正确扣绿宝石、给产物、uses+1及村民XP增加 | PASS | PASS |
| 关闭重开保留同一MerchantOffer和uses，不复制Offer | PASS | PASS |
| 蚝油实际买10次售罄，无第11份产物 | PASS | PASS |
| Vanilla shouldRestock/restock恢复库存、保留需求涨价 | PASS | PASS |
| 补货后重开不清需求；再次交易正常、补货冷却生效 | PASS | PASS |
| Vanilla NBT内存往返保留uses/需求，无新JVM或长期AI重跑 | PASS | PASS |
| Grocer钩子不改变Farmer/Fisherman原Offer集合 | PASS | PASS |
| 白醋/蚝油/虾酱有正式已达等级商品定义及可购买Offer | PASS | PASS |
| Shelf仍普通Block、BE/Menu注册计数不变 | PASS | PASS |
| 75 Item/20 Block/58 Recipe/1 Profession/1 POI | PASS | PASS |
| clean common编译、Fabric/NeoForge build | PASS | PASS |
| 已锁定5项第三方依赖、Java21、release无audit/第三方类泄漏 | PASS | PASS |
| release确含58 Recipe和精确货架配方、货架/职业/Cookbook资源 | PASS | PASS |

交易验证使用正式生产approvedTerms，没有安装测试价格。原版补货验证直接调用其公开资格检查和补货实现，检查真实售罄/需求/冷却；没有重跑完整村民工作日AI或新增补货规则。原版声望/折扣实现未修改，本轮不另跑治愈/声望长流程。

没有修改12.0职业/POI及认领/失业代码，因此不重跑自然认领大范围AI。没有运行Wok、Clay Pot或更早机器全套；原57条Recipe JSON与Git基线相比无改动，新增的第58条仅为货架合成。没有新增Item、货币、第三方依赖、调味料生产链或Cookbook功能。

复现：

```powershell
./tools/Prepare-Gate121AuditServers.ps1
./tools/gradle21.ps1 -UseSystemProxy -Pgate1Audit -Pgate121Audit :fabric:runServer :neoforge:runServer
./tools/gradle21.ps1 -UseSystemProxy clean :common:compileJava :fabric:build :neoforge:build verifyPinnedModArtifacts
./tools/Verify-ReleaseJars.ps1
```

隔离目录两端`run/gate121-audit`；复用已接受EULA副本，只测试Grocer交易/数据，无正式世界变更。日志`.tools/gate121-audit.log`包含双端`GATE121 TRADES AND CRAFTING SUCCESS`；构建、release和资源日志分别为`.tools/gate121-release-build.log`、`.tools/gate121-release-check.log`、`.tools/gate121-resource-check.log`。

## 计数、正式包、Git

75 Item（68独立+7 BlockItem）、20 Block、7 BE、1 Entity、6 Recipe Type/Serializer、3 Menu、1 Profession、1 POI、58 Recipe。相对12.0只新增1条货架合成。

| JAR | SHA-256 |
|---|---|
| `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate12.1.jar` | `660b740422407240272ce9f249a0cd83d02980263609958dd8a84aa3df3f1e02` |
| `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate12.1.jar` | `30fd8a88599ce217e23a8e59f46b00db3094c63672abe90da872ccdd07ab7409` |

12.1文件：GrocerTrades正式参数、`recipe/crafting/grocery_shelf.json`、Gate121Audit/审计分发/Gradle开关、Prepare-Gate121AuditServers、版本，以及权威规格/Survival/README/实施/风险/冲突和本记录。

累计12.0文件：货架Block/BlockItem、ModVillagers、POI Invoker、Grocer交易钩子、相应模型/战利品/标签/职业纹理/三语言、Gate120审计及记录等。两轮共同组成完整Grocer成果，以`feat: complete Grocer profession and survival trades`提交到`dev/v1-implementation`并推送origin；实际commit/push状态见最终回报。不合并main，完成后停止。
