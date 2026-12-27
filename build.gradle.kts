import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.tasks.VerifyPluginTask.FailureLevel

plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.18.1"
}

group = "me.nibo"
version = "0.3.1"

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
            Fix duplicate Controller class scanning.
            <ul>
                <li>Prefer project source classes when the same fully qualified class is also present in a dependency JAR.</li>
                <li>Detect newly added Controller mappings from the project source instead of stale mappings from the duplicate JAR class.</li>
            </ul>
            <p><b>中文</b></p>
            修复重复 Controller 类的扫描问题。
            <ul>
                <li>当工程源码与依赖 JAR 中存在相同全限定类名时，优先使用工程源码。</li>
                <li>正确识别工程源码中新增加的接口映射，避免被 JAR 中同名旧类的映射遮蔽。</li>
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
