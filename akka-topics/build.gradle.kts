subprojects {
    base {
        archivesName.set("${parent?.name}-${project.name}")
    }

    plugins.withId("maven-publish") {
        configure<PublishingExtension> {
            publications {
                withType<MavenPublication> {
                    artifactId = "${parent?.name}-${project.name}"
                }
            }
        }
    }
}