# 声音与粒子第一版

日期：2026-11-09（Asia/Hong_Kong）。Owner授权开始制作声音/粒子，承接RB-02视听待办。本轮是听审版本，不自动关闭美术阻塞或将音效标记FINAL。

## 制作与接入

- 新增12个注册SoundEvent、23段44.1kHz单声道Ogg Vorbis及en_us/zh_cn/zh_hk字幕。
- 炒锅：3个滋啦变体、3个锅铲碰锅/刮擦变体、阶段提示、完成提示、2个过火干裂声、烧焦短事件。
- 鹅：3个普通叫声、各2个警告/攻击/受伤变体及1个死亡声。由三段明确CC0的真实鹅叫剪辑、滤波、淡入淡出和轻微变调生成；警告混入原创气声。不是鹦鹉/山羊/狐狸改名。来源与许可见[sounds/source/SOURCES.md](../sounds/source/SOURCES.md)，生产sounds/CREDITS.txt也保留署名/来源。
- Grocer：2个轻量货物整理/罐碰声，替换图书管理员工作声；不修改职业或AI。
- 厨房音效为工具脚本中的原创程序化设计；源鹅叫MP3在sounds/source，生成脚本在tools/Generate-SoundAssets.cjs。FFmpeg仅在忽略的.tools/audio-tooling内，用于编码，不进入JAR。
- 合理的原版采收、瓶/桶、普通投料声继续保留；没有给全部机器额外添加工作loop，也未引入粒子库或新ParticleType。

## 炒锅反馈节奏

所有周期反馈由服务端发出，附近客户端各自接收一次；不在客户端再叠加同一套声音/粒子。新增ambienceTicks仅为内存展示计数，不保存、不参与配方进度。

| 状态 | 声音 | 粒子 |
|---|---|---|
| 活跃STAGE_1、已翻炒启动的STAGE_2 | 每24tick一段短滋啦，音量0.32，轻微随机音高 | 每8tick一粒轻CLOUD |
| 等待第一次翻炒、第二阶段备料、停火、IDLE、缺少有效快照的旧批次 | 不产生周期音效 | 不产生周期粒子 |
| DONE | 仅入态完成提示，无持续烹饪声 | 每48tick最多一粒轻蒸汽，比烹饪安静 |
| OVERCOOKING | 每24tick干裂声，音量0.45；入态只播一次 | 每6tick两粒SMOKE，持续且明显比烹饪浓 |
| BURNT | 仅入态短烧焦声和一团烟 | 不无限循环 |

已有SoundEvent单次播放会自然结束，停火后不再发新周期包；当前短片段最长约1.1秒，不宣称已在客户端逐声道强制截断。翻炒只有原先合法交互才播放，错误配方不会因为本轮而新获得成功提示。

粒子锚点改为贴合新模型：Wok约Y+0.23、砂煲Y+0.47、蒸笼塔顶模型Y+0.36。蒸笼仍只从塔顶发汽，活跃层数仍影响密度；砂煲只有COOKING发汽。没有改堆叠、热源判定、工作时长、油耗、产量、收获或鹅AI。

## 试听

双击根目录 **Start-Sound-Review.cmd**，浏览器打开本地逐项试听页，可播放全部23段或单独试听。无自动播放、无联网页面脚本，不改游戏配置。页面播放的是音频文件自身；游戏音量还受距离、BLOCKS/NEUTRAL音量及代码增益影响。需要游戏内再评审相对音量、实际粒子密度和音色，不将技术通过当作Owner听审通过。

音频文件清单、时长、声道、解码后peak/RMS与SHA：[audio_manifest.json](audit/sound_particles/audio_manifest.json)。全部文件经FFmpeg解码检查，单声道、非静音、无削波；原生Minecraft解码及实际服务端包测试另行记录。

## 验证与交付状态

服务端审计调用真实Wok ticker，并用连接观察器记录实际声音/粒子包，检查48tick内烹饪2声/6粒子包、停火冻结且静音、两处翻炒等待静音、第二阶段启动反馈、完成较安静、过火2声/8烟包、烧焦事件只播一次；随后回归八道正式生产配方。客户端审计用Minecraft 1.21.1原生JOrbisAudioStream解码23段音频，并检查12事件实际注册、资源加载和三语言字幕。

| 实际检查 | Fabric | NeoForge |
|---|---|---|
| 真实Wok声音/粒子数据包节奏、停火/等待静音、完成较安静、过火持续烟、烧焦一次 | PASS | PASS |
| 缺少有效快照的旧批次保持暂停且静音 | PASS | PASS |
| 八道正式生产配方、两阶段时长/油耗/产量/容器返还 | PASS | PASS |
| 12事件注册/资源加载，23段原生JOrbis完整解码、mono/44100，三语言字幕 | PASS | PASS |
| 无审计开关clean build、依赖hash及release guard | PASS | PASS |
| 正式JAR内23段Ogg、定义、署名、三语言共28文件逐字节匹配 | PASS | PASS |
| 既有74份生产模型、72张贴图打包回归（含修复的挂炉分半） | PASS | PASS |

证据：[服务端包与配方](audit/sound_particles/servers.log)、[客户端解码](audit/sound_particles/clients.log)、[正式音频打包](audit/sound_particles/production_jars.json)、[release guard](audit/sound_particles/release-guard.log)。试听页23个音频路径均已核对存在。

初次审计编译使用了旧版本解码器类名，已改为1.21.1实际的JOrbisAudioStream；NeoForge首轮测试观察器遇到getPlayers只读视图，已通过仅审计启用的PlayerList accessor修复，之后双端完整复跑通过。这些是测试入口修正，未为使测试通过而更改玩家列表的生产实现。

审计只在gate1Audit开关下编入，正式构建不带该开关；它不等于已进行人工听审、真实双客户端多人网络试听或粒子截图评审。RB-02保持OPEN，等待Owner对这版音色、相对音量及游戏内粒子表现反馈。当前一键客户端启动器会安装新的正式JAR；正在运行的旧客户端需正常退出再启动。
