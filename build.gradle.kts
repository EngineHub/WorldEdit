plugins {
    jacoco
    id("buildlogic.common")
}

// TODO Clean this up & move it into Crankcase
fun RepositoryHandler.includeConfigurateFromPaperProxy() {
    configureEach {
        val paperProxy = this as? org.gradle.api.artifacts.repositories.MavenArtifactRepository
        if (paperProxy?.url?.toString()?.trimEnd('/')
            == "https://repo.enginehub.org/internal/papermc-proxy") {
            paperProxy.mavenContent {
                includeGroup("org.geysermc.configurate")
            }
        }
    }
}

allprojects {
    repositories.includeConfigurateFromPaperProxy()
    buildscript.repositories.includeConfigurateFromPaperProxy()
}

val totalReport = tasks.register<JacocoReport>("jacocoTotalReport") {
    for (proj in subprojects) {
        proj.apply(plugin = "jacoco")
        proj.plugins.withId("java") {
            executionData(
                    fileTree(proj.layout.buildDirectory).include("**/jacoco/*.exec")
            )
            sourceSets(proj.the<JavaPluginExtension>().sourceSets["main"])
            reports {
                xml.required.set(true)
                xml.outputLocation.set(rootProject.layout.buildDirectory.file("reports/jacoco/report.xml"))
                html.required.set(true)
            }
            dependsOn(proj.tasks.named("test"))
        }
    }
}
afterEvaluate {
    totalReport.configure {
        classDirectories.setFrom(classDirectories.files.map {
            fileTree(it).apply {
                exclude("**/*AutoValue_*")
                exclude("**/*Registration.*")
            }
        })
    }
}
