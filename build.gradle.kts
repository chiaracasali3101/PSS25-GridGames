plugins {
    java
    application
    jacoco
    id("com.gradleup.shadow") version "9.6.1"
    id("org.danilopianini.gradle-java-qa") version "1.166.0"
}

repositories {
    mavenCentral()
}

// JavaFX per tutte le piattaforme, così il fat-jar parte su Windows, Linux e macOS
val javaFxVersion = "25"
val javaFxModules = listOf("base", "controls", "graphics")
// una sola versione per Mac può stare nel jar: "mac-aarch64" (chip Apple), non "mac" (Intel)
val supportedPlatforms = listOf("linux", "mac-aarch64", "win")

dependencies {
    for (platform in supportedPlatforms) {
        for (module in javaFxModules) {
            implementation("org.openjfx:javafx-$module:$javaFxVersion:$platform")
        }
    }
    implementation("com.google.code.gson:gson:2.10.1")
    compileOnly("com.github.spotbugs:spotbugs-annotations:4.8.6")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

application {
    mainClass = "it.unibo.gridgames.Main"
}

jacoco {
    toolVersion = "0.8.13"
}

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport) // genera jacoco subito dopo i test
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required = true
        csv.required = false
        html.required = true
    }
}
