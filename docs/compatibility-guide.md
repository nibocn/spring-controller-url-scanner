# 跨版本兼容指南（IntelliJ IDEA 2024.1+）

本文说明 `Spring URL Scanner` 在单包架构下同时兼容低版本（2024.1 ~ 2024.3）与高版本（2025.x / 2026.x+）的设计方案、开发约定与演进边界。

## 兼容策略

- **最低兼容版本**：`sinceBuild = "241"`（IntelliJ IDEA 2024.1.7 编译基线，Java 17）
- **向上开放兼容**：`untilBuild = provider { null }`
- **架构选择**：单包发布 + `me.nibo.springurlscanner.compat` 适配层
- **核心原则**：高版本优先走新 API，低版本自动回退；通过 `MethodHandles` 静态缓存避免热路径开销与字节码过时引用告警。

## 为什么需要字节码隔离

JetBrains Plugin Verifier 通过静态扫描 `.class` 字节码检测 `DEPRECATED_API_USAGES` 与兼容性问题。即使在代码中写了运行时版本分支，只要源码直接调用了过时构造器或方法，高版本校验仍会报告告警（甚至在未来版本移除后导致 `NoSuchMethodError`）。

## 当前已收口的兼容适配

| 适配类 | 涉及 Platform API | 高版本路径（2025.1+） | 低版本回退（2024.1 ~ 2024.3） |
| :--- | :--- | :--- | :--- |
| `FileSaverDescriptorCompat` | `com.intellij.openapi.fileChooser.FileSaverDescriptor` | 2 参构造 `FileSaverDescriptor(title, description)` + `withExtensionFilter(...)` | 3 参/varargs 构造 `FileSaverDescriptor(title, description, String...)` |

## 新增兼容适配的标准模板

后续开发或修复 Bug 时，如果遇到跨版本差异 API，按以下步骤处理：

1. 在 `src/main/java/me/nibo/springurlscanner/compat/` 新增 `<ApiName>Compat.java`。
2. 在内部 `Resolver<T>` 中使用 `MethodHandles.publicLookup()` 解析目标构造器/方法（变参方法与构造器建议调用 `.asFixedArity()`），并在 `static final` 字段中缓存。
3. 执行顺序严格为：**现代非过时 API → 旧版兼容 API → 安全降级或明确异常**。
4. 在 `src/test/java/me/nibo/springurlscanner/compat/<ApiName>CompatTest.java` 使用桩类覆盖：
   - 新旧 API 共存时必须优先走新 API；
   - 仅旧 API 存在时正确回退；
   - 关键边界参数与真实 SDK 调用冒烟。
5. 业务代码仅调用 `<ApiName>Compat`，并同步更新本文上方表格。

## 自动化验证门禁

[build.gradle.kts](../build.gradle.kts) 已配置严格 `pluginVerification` 门禁：

- **校验矩阵**：固定最低基线 `2024.1.7` + JetBrains `recommended()` 推荐版本（涵盖最新正式版/高版本）。
- **失败级别 (`failureLevel`)**：
  - `INVALID_PLUGIN`
  - `MISSING_DEPENDENCIES`
  - `COMPATIBILITY_PROBLEMS`
  - `DEPRECATED_API_USAGES`
  - `SCHEDULED_FOR_REMOVAL_API_USAGES`
  - `INTERNAL_API_USAGES`
  - `OVERRIDE_ONLY_API_USAGES`
  - `NON_EXTENDABLE_API_USAGES`

GitHub Actions 工作流（[.github/workflows/ci.yml](../.github/workflows/ci.yml)）会在每次 `push main` 和 `pull_request` 自动执行单测、结构校验、多版本 Verifier 检查与打包构建。

## 本地验证命令

```bash
./gradlew test
./gradlew verifyPluginProjectConfiguration verifyPluginStructure
# 本地快速校验已缓存版本（避免重复拉取 recommended() 全量 IDE，版本按 IntellijIdeaCommunity 解析）
./gradlew verifyPlugin -PlocalVerifierIdes=2024.1.7,2025.1.7.2,2025.2.6.6 --offline
# CI / 全量校验（默认校验 2024.1.7 + recommended()）
./gradlew verifyPlugin
./gradlew buildPlugin
```

## 何时演进到多包分轨发布

当未来出现以下情形之一，且轻量 `compat` 层不再适合维护时，再考虑拆分多版本分支/多构建产物分别上传 Marketplace：

1. 目标高版本强制要求升级运行时到 Java 21+，而低版本仍停留在 Java 17；
2. 出现无法通过单个轻量适配类隔离的底层架构重写（例如 PSI/K2 大规模不兼容变动）；
3. `compat` 包适配类数量显著膨胀，维护成本超过双轨构建发布成本。
