plugins {
    kotlin("jvm") version "2.4.21"
}

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("tools.aqua:z3-turnkey:5.3.3")
    implementation(kotlin("reflect"))

    implementation(platform("org.junit:junit-bom:6.1.3"))
    implementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

sourceSets {
    main {
        kotlin.setSrcDirs(listOf("src"))
        kotlin.exclude("**/*Test.kt")
    }
    test {
        kotlin.setSrcDirs(listOf("src"))
        kotlin.include("**/*Test.kt")
    }
}

tasks.test {
    useJUnitPlatform()
}

// improve Day error print in console
tasks.withType<JavaExec> {
    isIgnoreExitValue = true
}
