# JetBrains Marketplace 发布检查清单

## 项目元信息

- 插件 ID：`me.nibo.spring-url-scanner`
- 展示名称：`Spring URL Scanner`
- Java 包名空间：`me.nibo.springurlscanner`
- 开发者/厂商：`NiBo`
- 许可证：MIT
- 源码地址：`https://github.com/nibocn/spring-controller-url-scanner`
- 当前版本：`0.3.1`
- 最低兼容版本：`241` / IntelliJ IDEA 2024.1+

## 构建命令

```bash
./gradlew test
./gradlew verifyPluginProjectConfiguration
./gradlew verifyPluginStructure
# 本地快速校验已缓存版本
./gradlew verifyPlugin -PlocalVerifierIdes=2024.1.7,2025.1.7.2,2025.2.6.6 --offline
# 全量校验（CI 默认执行 2024.1.7 + recommended()）
./gradlew verifyPlugin
./gradlew buildPlugin
```

> 说明：`build.gradle.kts` 已将 `2024.1.7` 与 JetBrains `recommended()` 纳入 `pluginVerification`，并将 `DEPRECATED_API_USAGES`、`SCHEDULED_FOR_REMOVAL_API_USAGES`、`INTERNAL_API_USAGES` 等设为失败门禁。详细约定见 [compatibility-guide.md](compatibility-guide.md)。

插件 ZIP 包会生成在：

```text
build/distributions/
```

## Marketplace 上传准备

- 创建或选择 JetBrains Marketplace 的开发者/厂商资料。
- 接受 JetBrains Marketplace Developer Agreement。
- 如果按 MIT 许可证发布，Marketplace 页面可填写公开源码地址：`https://github.com/nibocn/spring-controller-url-scanner`。
- 选择准确的标签，例如：`Spring`、`Java`、`Tools`、`Navigation`。
- 上传截图，当前已准备：
  - `docs/marketplace/screenshots/tool-window-menu.png`
  - `docs/marketplace/screenshots/scan-results.png`
- 插件介绍文案已准备在 `docs/marketplace-listing.md`，包含英文和中文两个版本。
- 在插件页面明确说明：扫描在本地 IDE 内完成，不上传源码，不收集遥测数据。
- 确认 GitHub Actions CI（`.github/workflows/ci.yml`）在目标发布提交上全部通过。
- 确认 `verifyPlugin` 在固定低版本 `2024.1.7` 及 JetBrains `recommended()` 高版本上均为通过状态（0 compatibility problems / 0 deprecated API usages）。
- 首次上传建议手动完成；后续版本可以推送 `v<version>` 标签（例如 `v0.3.2`）触发 `.github/workflows/release.yml` 自动创建 GitHub Release 并上传插件 ZIP。若已在 GitHub Secrets 中配置 `JETBRAINS_PUBLISH_TOKEN`（及可选签名 Secrets：`CERTIFICATE_CHAIN`、`PRIVATE_KEY`、`PRIVATE_KEY_PASSWORD`），会自动执行 `./gradlew publishPlugin`；未配置时自动跳过 Marketplace 上传。

## 可选签名配置

IntelliJ Platform Gradle Plugin 默认可以从以下环境变量读取签名和发布配置：

```bash
export JETBRAINS_PUBLISH_TOKEN='...'
export PRIVATE_KEY='...'
export PRIVATE_KEY_PASSWORD='...'
export CERTIFICATE_CHAIN='...'
```

不要将签名密钥或发布 Token 提交到 Git 仓库。
