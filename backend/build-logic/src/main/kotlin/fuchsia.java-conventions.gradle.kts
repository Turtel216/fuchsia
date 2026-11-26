import net.ltgt.gradle.errorprone.errorprone
import org.gradle.api.tasks.testing.logging.TestExceptionFormat

// Shared conventions for every Java project in the build: toolchain, compiler strictness,
// null-safety analysis, formatting and test execution.

plugins {
    java
    id("net.ltgt.errorprone")
    id("com.diffplug.spotless")
}

val catalog = versionCatalogs.named("libs")

fun library(alias: String) = catalog.findLibrary(alias).get()

fun version(alias: String) = catalog.findVersion(alias).get().requiredVersion

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(version("java"))
    }
}

dependencies {
    implementation(library("jspecify"))
    errorprone(library("errorprone-core"))
    errorprone(library("nullaway"))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-parameters", "-Xlint:all,-processing", "-Werror"))
    options.errorprone {
        disableWarningsInGeneratedCode = true
        error("NullAway")
        option("NullAway:OnlyNullMarked", "true")
        option("NullAway:JSpecifyMode", "true")
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        events("skipped", "failed")
        exceptionFormat = TestExceptionFormat.FULL
    }
}

spotless {
    java {
        palantirJavaFormat(version("palantir-java-format")).formatJavadoc(true)
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
}
