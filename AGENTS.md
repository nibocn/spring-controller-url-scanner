# AGENTS.md

本文件定义 `Spring URL Scanner` 仓库的跨版本兼容与开发验证约束，适用于后续功能开发、缺陷修复与 AI 协作。

## 兼容基线

- **最低兼容版本**：`sinceBuild = "241"`（IntelliJ IDEA 2024.1+）
- **向上开放兼容**：`untilBuild = provider { null }`（支持 2025.x / 2026.x 及后续最新版本）
- **字节码与语言基线**：Java 17（禁止引入 JDK 21+ 独有语法或 API）
- **发布形态**：单插件 ZIP 包 + `me.nibo.springurlscanner.compat` 统一兼容适配层

## 跨版本 API 开发规则

1. **禁止在业务代码里直接调用已过时或存在版本签名差异的 Platform API**。
2. 遇到低版本与高版本签名/行为不一致的 API 时，统一收口到 `src/main/java/me/nibo/springurlscanner/compat/` 下的 `*Compat` 类：
   - **高版本优先**：优先探测并调用现代非过时 API，低版本自动回退旧 API。
   - **一次解析 + 静态缓存**：使用 `MethodHandles.publicLookup()` 在类加载阶段一次性解析并缓存为 `static final MethodHandle`，避免热路径反射查找开销。
   - **消除过时字节码引用**：不要在源码中留下对已过时构造器/方法的直接调用指令。
   - **可测试设计**：通过包级 `Resolver` 或等效接缝为高版本路径、低版本回退路径编写单元测试（参考 `FileSaverDescriptorCompatTest`）。
3. **禁止绕过校验门禁**：不得为消除报错而从 `build.gradle.kts` 移除 `FailureLevel.DEPRECATED_API_USAGES` 等门禁项。
4. 详见 [docs/compatibility-guide.md](docs/compatibility-guide.md)。

## 提交/发布前必跑检查

```bash
./gradlew test
./gradlew verifyPluginProjectConfiguration verifyPluginStructure
# 本地快速校验已缓存版本（不拉取 recommended() 全量 IDE）
./gradlew verifyPlugin -PlocalVerifierIdes=2024.1.7,2025.1.7.2,2025.2.6.6 --offline
# CI / 全量校验（不传 localVerifierIdes，默认校验 2024.1.7 + recommended()）
./gradlew verifyPlugin
./gradlew buildPlugin
```

若改动涉及 `pluginVerification`、`build.gradle.kts` 或 `compat/` 层，必须确认固定基线 `2024.1.7` 与 JetBrains `recommended()` 最新版本全部通过且 0 deprecated API usages。

## 发布变更记录规范

发布新版本添加变更历史时，必须同时准备**中文和英文**两份内容并保持语义一致：

- `CHANGELOG.md`：按版本包含 `### 中文` 和 `### English` 两部分（参考 `0.3.1` 条目格式）。
- JetBrains 插件市场说明（`build.gradle.kts` 中的 `intellijPlatform.pluginConfiguration.changeNotes`）：包含 `<p><b>English</b></p>` 和 `<p><b>中文</b></p>` 两部分。
