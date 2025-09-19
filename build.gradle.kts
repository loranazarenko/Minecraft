plugins {
    kotlin("jvm") version "2.0.21"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "com.veinsmelt"
version = "1.0.0"

kotlin {
    jvmToolchain(21)
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    implementation(kotlin("stdlib"))
    testImplementation("org.slf4j:slf4j-simple:2.0.9")
    testImplementation(group = "com.github.seeseemelk", name = "MockBukkit-v1.20", version = "3.88.1")
    testImplementation(group = "org.junit.jupiter", name = "junit-jupiter-api", version = "5.13.4")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.13.4")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
}
tasks.test {
    useJUnitPlatform()
}

tasks.processResources {
    expand(mapOf("version" to project.version))
}

tasks.shadowJar {
    configurations = listOf(project.configurations.runtimeClasspath.get())
    archiveClassifier.set("")
}

tasks.register<Copy>("deploy") {
    dependsOn("jar")
    from(tasks.jar.get().outputs.files.singleFile)
    into(projectDir.resolve("run/plugins"))
}




