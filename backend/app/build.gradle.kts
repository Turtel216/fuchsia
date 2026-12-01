import org.springframework.boot.gradle.tasks.run.BootRun

plugins {
    id("fuchsia.java-conventions")
    alias(libs.plugins.spring.boot)
}

springBoot {
    mainClass = "app.fuchsia.FuchsiaApplication"
}

dependencies {
    val platforms = listOf(platform(libs.spring.boot.bom), platform(libs.spring.modulith.bom))
    platforms.forEach {
        implementation(it)
        annotationProcessor(it)
    }

    annotationProcessor(libs.spring.boot.configuration.processor)

    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.data.jdbc)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.session.jdbc)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.flyway)
    implementation(libs.spring.modulith.starter.core)
    implementation(libs.springdoc.openapi.webmvc.api)
    runtimeOnly(libs.bouncycastle.provider)
    runtimeOnly(libs.flyway.database.postgresql)
    implementation(libs.postgresql)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.boot.starter.security.test)
    testImplementation(libs.spring.modulith.starter.test)
    testImplementation(libs.spring.modulith.docs)
    testImplementation(libs.testcontainers.postgresql)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// The same artifact runs in two roles; each run task pins one of them against the local dev database.
tasks.bootRun {
    description = "Runs the application in the API role."
    args("--spring.profiles.active=api,dev")
}

tasks.register<BootRun>("bootRunWorker") {
    description = "Runs the application in the worker role."
    group = ApplicationPlugin.APPLICATION_GROUP
    mainClass = springBoot.mainClass
    classpath = sourceSets.main.get().runtimeClasspath
    args("--spring.profiles.active=worker,dev")
}

// The OpenAPI specification is generated from the running application and committed, so API changes show up in
// review. The test suite fails when the committed file is stale; updateOpenApi regenerates it.
val openApiSpecification: File = rootProject.file("openapi/openapi.yaml")
val openApiContractTest = "app.fuchsia.shared.openapi.OpenApiContractTests"

tasks.test {
    inputs.files(openApiSpecification).withPropertyName("openApiSpecification")
    systemProperty("fuchsia.openapi.specification", openApiSpecification.absolutePath)
}

tasks.register<Test>("updateOpenApi") {
    description = "Regenerates the committed OpenAPI specification."
    group = "documentation"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    filter { includeTestsMatching(openApiContractTest) }
    systemProperty("fuchsia.openapi.specification", openApiSpecification.absolutePath)
    systemProperty("fuchsia.openapi.update", "true")
    outputs.upToDateWhen { false }
}
