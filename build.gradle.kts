plugins {
    id("java")
    id("application")
}

group = "progmeth_2026_1"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

// JavaFX jars are platform-specific, so pick the classifier for this OS.
val javafxVersion = "25"
val javafxPlatform: String = run {
    val os = System.getProperty("os.name").lowercase()
    val arch = System.getProperty("os.arch").lowercase()
    when {
        os.contains("win") -> "win"
        os.contains("mac") -> if (arch == "aarch64") "mac-aarch64" else "mac"
        else -> if (arch == "aarch64") "linux-aarch64" else "linux"
    }
}

dependencies {
    for (module in listOf("base", "graphics", "controls", "media")) {
        implementation("org.openjfx:javafx-$module:$javafxVersion:$javafxPlatform")
    }

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    // Launcher does not extend Application, so JavaFX works from the classpath and from the jar.
    mainClass = "application.Launcher"
}

tasks.test {
    useJUnitPlatform()
}

// Build a single runnable jar that includes JavaFX: ./gradlew jar -> build/libs/
tasks.jar {
    manifest {
        attributes["Main-Class"] = "application.Launcher"
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "module-info.class")
}
