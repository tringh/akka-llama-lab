group = "io.github.tringh.akkalab"
version = "0.0.1-SNAPSHOT"

subprojects {

    apply(plugin = "java")

    apply(plugin = "maven-publish")

    val scalaBinary = "2.13"

    configure<JavaPluginExtension> {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
    }

    repositories {
        maven {
            url = uri("https://repo.akka.io/${System.getenv("AKKA_TOKEN") 
                ?: project.findProperty("akka.repo.key")}/secure")
        }
        mavenCentral()
    }

    dependencies {
        "implementation"(platform("com.typesafe.akka:akka-bom_$scalaBinary:2.10.11"))
        "implementation"("com.typesafe.akka:akka-actor-typed_$scalaBinary")
        "testImplementation"("com.typesafe.akka:akka-actor-testkit-typed_$scalaBinary")
        "implementation"("ch.qos.logback:logback-classic:1.5.18")

        "testImplementation"(platform("org.junit:junit-bom:5.10.0"))
        "testImplementation"("org.junit.jupiter:junit-jupiter")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}