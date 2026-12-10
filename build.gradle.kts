import java.util.Locale

plugins {
    id("java")
    id("application")
    id("jacoco")
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.spotless)
}

group = "org.example"
version = "1.0-SNAPSHOT"

application {
    mainClass.set("com.sw.cyberscape.Launcher")
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

repositories {
    mavenCentral()
}

val javafxClassifier =
    run {
        val os = System.getProperty("os.name").lowercase()
        val arch = System.getProperty("os.arch").lowercase()
        when {
            os.contains("win") -> "win"
            os.contains("mac") && arch.contains("aarch64") -> "mac-aarch64"
            os.contains("mac") -> "mac"
            arch.contains("aarch64") -> "linux-aarch64"
            else -> "linux"
        }
    }

dependencies {
    for (library in libs.bundles.javafx.get()) {
        implementation(variantOf(provider { library }) { classifier(javafxClassifier) })
    }
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlin.logging.jvm)
    implementation(libs.logback.classic)
    testImplementation(platform(libs.junit.bom))
    testImplementation(platform(libs.kotest.bom))
    testImplementation(libs.bundles.testing)
    testRuntimeOnly(libs.junit.platform.launcher)
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

val jacocoXmlReport = layout.buildDirectory.file("reports/jacoco/test/jacocoTestReport.xml")

tasks.test {
    useJUnitPlatform()
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required = true
        xml.outputLocation = jacocoXmlReport
        html.required = true
    }
}

// Prints the line coverage from the JaCoCo XML report so GitLab's `coverage`
// keyword can pick it up from the job log.
tasks.register("jacocoCoverageSummary") {
    group = "verification"
    description = "Prints the line coverage percentage from the JaCoCo report."
    dependsOn(tasks.jacocoTestReport)
    inputs.file(jacocoXmlReport)
    doLast {
        val lineCounter =
            Regex("""<counter type="LINE" missed="(\d+)" covered="(\d+)"/>""")
                .findAll(jacocoXmlReport.get().asFile.readText())
                .last()
        val missed = lineCounter.groupValues[1].toDouble()
        val covered = lineCounter.groupValues[2].toDouble()
        val percentage = if (covered + missed == 0.0) 0.0 else covered / (covered + missed) * 100
        println("Line coverage: ${String.format(Locale.ROOT, "%.2f", percentage)}%")
    }
}

spotless {
    kotlin {
        target("**/*.kt")
        ktlint()
    }
    kotlinGradle {
        target("**/*.gradle.kts")
        ktlint()
    }
}

fun JavaExec.useJavaFxModulePath() {
    doFirst {
        val javaFx = classpath.filter { it.name.contains(javafxClassifier) }
        classpath = classpath.filter { !it.name.startsWith("javafx-") }
        jvmArgs(
            "--module-path",
            javaFx.asPath,
            "--add-modules",
            "javafx.controls",
            "--enable-native-access=ALL-UNNAMED,javafx.graphics",
        )
    }
}

tasks.named<JavaExec>("run") {
    useJavaFxModulePath()
}
