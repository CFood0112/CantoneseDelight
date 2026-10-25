# Gate 1 本地环境基线

盘点日：2026-10-25。读取用户预先提供的两个根目录运行环境，并检查 JAR 内元数据；没有把它们作为 Gradle files/flatDir 依赖，也不提交第三方 JAR。

| 环境 | 本地实际版本 | 与 Gate 0 候选的差异与选择 |
|---|---|---|
| Minecraft | 两端 1.21.1，manifest 要求 Java 21 | 一致 |
| Java | 现有 Amazon Corretto 21.0.5.11.1 JDK 可运行 | PATH 默认 25.0.3 不适用；构建/启动显式使用 Java 21 |
| Architectury | 两端 13.0.11 | 一致 |
| Fabric Loader | 0.20.1 | Gate 0 候选 0.19.2；采用本地版 |
| Fabric API | 0.116.17+1.21.1 | Gate 0 候选 0.116.11+1.21.1；采用本地版 |
| FD Refabricated | 1.21.1-3.3.6+refabricated | Gate 0 源码候选 3.4.0；采用本地 3.3.6，旧源码结论须重查 |
| NeoForge | 21.1.265 | Gate 0 候选 21.1.219；采用本地版，满足 FD >=21.1.219 |
| FD NeoForge | 1.3.4 | 一致 |

采用现有版本便于在用户环境直接检验；版本差异已在实施前向用户报告。正式 FD 坐标选 Modrinth Maven 的不可变 version ID：`maven.modrinth:farmers-delight-refabricated:wbVXT4Ua`、`maven.modrinth:farmers-delight:XTVZDOol`，后续必须核对解析 JAR 哈希。

| 本地 JAR | SHA-256 |
|---|---|
| FD Fabric 3.3.6 | c719a1e92f1e16f953265069afa9b5d52f2119b434e1f6e0ad4d7a1e449941dc |
| Architectury Fabric 13.0.11 | ab17d5c7d8d8c93cc713437ed426f0ff0d6f802a48fff0c579a9bd3aaa833efd |
| Fabric API 0.116.17 | 79ac44b40780acbd884b34c50be1e39af682847e5f5cb3b1fddeeaa768dce800 |
| FD NeoForge 1.3.4 | 139ad7696462c89c03eea463f805abffa552526c5dadaadae221dd9624cb197c |
| Architectury NeoForge 13.0.11 | 9cc92f2c09533fc5482c60f993bd891c655a0e32b637037cdcb7c2b23adedeeb |

本地目录 `1.21.1-Fabric 0.20.1/`、`1.21.1-NeoForge_21.1.265/` 整体忽略，包括 Minecraft JAR、mods、PCL 配置和未来运行日志。共享 libraries/assets 在 `D:/工具箱/.minecraft`，可作本机测试输入，不写入可移植构建依赖。

Architectury 发布渠道差异：Maven 的 Fabric JAR SHA-256 为 `659016af3d85f3cf68bafe0e28bc80036779ff3d346f8c632d1e738075745678`，NeoForge 为 `1295bfb3e23149904dd12da025319a9764fb2806dfd6f2f816753a61144cae46`。与本地文件分别逐条比较 ZIP entry 名称/内容哈希：512/512 和 482/482 项均一致，无缺失或内容变化；文件级差异来自 ZIP 封装。正式 Gradle 采用官方 Maven 制品并锁其哈希，本地客户端保留用户的原 JAR。差异已向用户报告，不把不同字节声称为相同 JAR。

可重复盘点命令：`pwsh -File tools/Inspect-LocalEnvironments.ps1`。该脚本仅输出 manifest 的版本字段与 mod metadata/hash，不读取账户或凭据文件。
