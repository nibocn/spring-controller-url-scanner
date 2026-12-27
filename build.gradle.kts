import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.tasks.VerifyPluginTask.FailureLevel

plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.18.1"
}

group = "me.nibo"
version = "0.3.2"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    intellijPlatform {
        intellijIdeaCommunity("2024.1.7")
        bundledPlugin("com.intellij.java")
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

tasks.test {
    useJUnitPlatform()
}

intellijPlatform {
    pluginConfiguration {
        id = "me.nibo.spring-url-scanner"
        name = "Spring URL Scanner"
        version = project.version.toString()
        description = """
            Spring URL Scanner finds Spring MVC controller endpoints and OpenFeign client mappings in Java projects.

            <p>It scans project sources and dependency JARs, combines class-level and method-level mappings, and presents HTTP method, URL, controller/client type, handler, and source location in an IntelliJ IDEA tool window.</p>

            <p>The scanner runs locally inside the IDE. It does not upload source code, collect telemetry, or contact external services.</p>
        """.trimIndent()
        changeNotes = """
            <p><b>English</b></p>
            Fix deprecated <code>FileSaverDescriptor</code> API usage across IntelliJ IDEA versions.
            <ul>
                <li>Replace direct usage of the deprecated extension constructor with a compatibility adapter layer.</li>
                <li>Keep IntelliJ IDEA 2024.1+ compatibility while automatically preferring the modern <code>withExtensionFilter</code> API on 2025.1+ and newer releases, eliminating Plugin Verifier deprecated API warnings.</li>
                <li>Add strict multi-version verification gates, GitHub Actions CI, and tag-based release automation.</li>
            </ul>
            <p><b>中文</b></p>
            修复 <code>FileSaverDescriptor</code> 跨版本过时 API 告警。
            <ul>
                <li>移除对过时带扩展名构造器的直接引用，新增兼容适配层统一收口。</li>
                <li>在保持 IntelliJ IDEA 2024.1+ 兼容的同时，2025.1+ 及最新版本自动优先使用 <code>withExtensionFilter</code> 新 API，消除 Plugin Verifier 过时 API 告警。</li>
                <li>补充多版本严格校验门禁、GitHub Actions CI 与标签自动发布工作流。</li>
            </ul>
        """.trimIndent()

        ideaVersion {
            sinceBuild = "241"
            untilBuild = provider { null }
        }

        vendor {
            name = "NiBo"
            email = "nibocn@gmail.com"
        }
    }

    signing {
        certificateChain = providers.environmentVariable("CERTIFICATE_CHAIN")
        privateKey = providers.environmentVariable("PRIVATE_KEY")
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }

    publishing {
        token = providers.environmentVariable("JETBRAINS_PUBLISH_TOKEN")
        channels = listOf("default")
    }

    pluginVerification {
        failureLevel = listOf(
            FailureLevel.INVALID_PLUGIN,
            FailureLevel.MISSING_DEPENDENCIES,
            FailureLevel.COMPATIBILITY_PROBLEMS,
            FailureLevel.DEPRECATED_API_USAGES,
            FailureLevel.SCHEDULED_FOR_REMOVAL_API_USAGES,
            FailureLevel.INTERNAL_API_USAGES,
            FailureLevel.OVERRIDE_ONLY_API_USAGES,
            FailureLevel.NON_EXTENDABLE_API_USAGES,
        )

        ides {
            val localVerifierIdes = providers.gradleProperty("localVerifierIdes").orNull
            if (localVerifierIdes != null) {
                val versions = localVerifierIdes
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                require(versions.isNotEmpty()) {
                    "localVerifierIdes must specify at least one IDE version (e.g. -PlocalVerifierIdes=2024.1.7,2025.1.7.2)"
                }
                versions.forEach { version ->
                    create(IntelliJPlatformType.IntellijIdeaCommunity, version)
                }
            } else {
                create(IntelliJPlatformType.IntellijIdeaCommunity, "2024.1.7")
                recommended()
            }
        }
    }
}
