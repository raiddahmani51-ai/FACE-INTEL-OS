plugins {
    id("org.jetbrains.kotlin.jvm") version "2.0.21"
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}

kotlin {
    jvmToolchain(17)

    sourceSets {
        main {
            kotlin.srcDir("../source/FACE-INTEL-OS-1.0.0/app/src/main/java")
            kotlin.include("com/faceintel/os/core/**")
        }
        test {
            kotlin.srcDir("../source/FACE-INTEL-OS-1.0.0/app/src/test/java")
            kotlin.include("com/faceintel/os/core/**")
        }
    }
}
