# 更新日志

## 0.3.2 - 2026-12-27

### 中文

- 移除对 `FileSaverDescriptor` 过时带扩展名构造器的直接引用，新增 `compat` 兼容适配层。
- 在保持 IntelliJ IDEA 2024.1+ 兼容的同时，2025.1+ 及最新版本自动优先使用 `withExtensionFilter` 新 API，消除 Plugin Verifier 过时 API 告警。
- 补充多版本严格校验门禁、GitHub Actions CI 与标签自动发布工作流。

### English

- Replaced direct usage of the deprecated `FileSaverDescriptor` extension constructor with a `compat` adapter layer.
- Kept compatibility with IntelliJ IDEA 2024.1+ while automatically preferring the modern `withExtensionFilter` API on 2025.1+ and newer releases, eliminating deprecated API warnings in Plugin Verifier.
- Added strict multi-version verification gates, GitHub Actions CI, and tag-based release automation.

## 0.3.1 - 2026-11-16

### 中文

- 修复工程源码与依赖 JAR 存在相同全限定类名时，JAR 中旧类优先被扫描的问题。
- 现在优先扫描工程源码中的 Controller，因此可以识别源码中新增的接口映射，例如新增加的导出接口。

### English

- Fixed an issue where a Controller class from a dependency JAR could be scanned before an identically qualified class in the project source.
- The scanner now prefers project source Controllers, so newly added endpoint mappings, such as export endpoints, are detected correctly.

## 0.3.0 - 2026-08-20

- 将插件最低兼容版本调整为 IntelliJ IDEA 2024.1+。
- 构建基线切换到 IntelliJ IDEA Community 2024.1.7。
- Java 编译目标调整为 Java 17，以兼容 IntelliJ IDEA 2024.1 的运行时。

## 0.2.0 - 2026-08-20

- 系统复制快捷键默认复制当前选中的单元格内容。
- 右键菜单支持复制当前单元格或复制整行接口信息。
- 整行复制内容使用带表头的 TSV 格式，方便粘贴到文本、表格或工单中。
- 扫描过程中显示加载动画和状态提示。
- 新增 `Export All`，可将全部扫描结果导出为 CSV 文件。
- 自动发布 Token 环境变量改为 `JETBRAINS_PUBLISH_TOKEN`。

## 0.1.0 - 2026-08-19

首个面向 JetBrains Marketplace 发布准备的版本。

- 从项目源码和依赖 JAR 中扫描 Spring MVC Controller 映射。
- 识别常见 Spring 映射注解，包括 `@RequestMapping`、`@GetMapping`、`@PostMapping`、`@PutMapping`、`@DeleteMapping` 和 `@PatchMapping`。
- 自动合并类级别和方法级别路径。
- 可选扫描 OpenFeign 客户端接口。
- 展示接口类型、HTTP 方法、URL、Controller/Client 类、处理方法和来源位置。
- 支持过滤扫描结果，并跳转到源码或反编译类。
