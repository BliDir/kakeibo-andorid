plugins {
    id("org.jetbrains.kotlin.jvm")
}

group = "com.kakeibo"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}
