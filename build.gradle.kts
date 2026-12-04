// Top-level build file where you can add configuration options common to all sub-projects/modules.

import io.gitlab.arturbosch.detekt.Detekt
import org.jlleitschuh.gradle.ktlint.reporter.ReporterType

buildscript {
    val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
    extra.set("TRANSLATIONS_ONLY", System.getenv("TRANSLATIONS_ONLY")?.trim())
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath(libs.findLibrary("kotlin-gradle-plugin").get())
        classpath(libs.findLibrary("ksp-gradle-plugin").get())
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
}

subprojects {
    buildscript {
        repositories {
            google()
            mavenCentral()
        }
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

// When true, detekt, ktlint and Android Lint fail the build. The findings are written to build/reports either way.
val strictQuality = providers.gradleProperty("tenseven.strictQuality").map(String::toBoolean).orElse(false)

// Read here: the version catalog accessor is not available inside the project block.
val ktlintEngineVersion = libs.versions.ktlint.engine.get()

// The gates cover the app. termlib/ is a vendored copy of ConnectBot's termlib and keeps upstream's style, so that
// later upstream changes can be merged in; its TenSeven changes are small and marked "TenSeven:".
project(":app") {
    pluginManager.apply("io.gitlab.arturbosch.detekt")
    pluginManager.apply("org.jlleitschuh.gradle.ktlint")

    extensions.configure<io.gitlab.arturbosch.detekt.extensions.DetektExtension> {
        buildUponDefaultConfig = true
        config.setFrom(
            rootProject.file("config/detekt.yml"),
            rootProject.file("config/detekt-tenseven.yml"),
        )
        // Findings in the ConnectBot code this app is forked from. New code may not add to it; shrink it as that
        // code is touched. Regenerate only to remove entries: ./gradlew :app:detektBaseline
        baseline = rootProject.file("config/detekt-baseline.xml")
        ignoreFailures = !strictQuality.get()
        parallel = true
    }

    extensions.configure<org.jlleitschuh.gradle.ktlint.KtlintExtension> {
        version.set(ktlintEngineVersion)
        android.set(true)
        ignoreFailures.set(!strictQuality.get())
        outputToConsole.set(true)
        reporters {
            reporter(ReporterType.CHECKSTYLE)
            reporter(ReporterType.SARIF)
        }
    }

    // Jetpack Compose rules, as ConnectBot's own ktlint setup used.
    dependencies.add("ktlintRuleset", "io.nlopez.compose.rules:ktlint:0.5.9")

    tasks.withType<Detekt>().configureEach {
        reports {
            xml.required.set(true)
            html.required.set(true)
            sarif.required.set(true)
            txt.required.set(false)
        }
    }
}
