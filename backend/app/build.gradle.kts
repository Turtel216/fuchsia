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
    implementation(libs.spring.boot.starter.jdbc)
    implementation(libs.spring.boot.starter.flyway)
    implementation(libs.spring.modulith.starter.core)
    runtimeOnly(libs.flyway.database.postgresql)
    runtimeOnly(libs.postgresql)

    testImplementation(libs.spring.boot.starter.test)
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
