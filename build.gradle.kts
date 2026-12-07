repositories {
    mavenCentral()
}

plugins {
    kotlin("jvm") version "2.5.0"
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks {
    wrapper {
        gradleVersion = "9.9.3"
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation("tools.aqua:z3-turnkey:4.14.1")
}