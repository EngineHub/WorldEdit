import buildlogic.checkWorldGenResults
import io.papermc.paperweight.userdev.PaperweightUserDependenciesExtension
import java.time.Duration

// A plugin that runs the world generation checks on a real Paper server. It is not published or bundled.
plugins {
    id("buildlogic.adapter-mojmap")
    id("xyz.jpenilla.run-paper") version "3.1.0"
}

dependencies {
    // The same server as the newest adapter
    the<PaperweightUserDependenciesExtension>().paperDevBundle("26.3.build.190-stable")
}

sourceSets.named("main") {
    java.srcDir(rootProject.file("worldgen-tests/src/java"))
}

val worldEditJar = project(":worldedit-bukkit").tasks.named<Jar>("shadowJar").flatMap { it.archiveFile }

val serverFiles = layout.projectDirectory.dir("server")

tasks.register("runPaperGameTest") {
    group = "verification"
    description = "Runs the world generation checks on a Paper server"
    dependsOn("runDevBundleServer")
}

tasks.named<xyz.jpenilla.runpaper.task.RunServer>("runDevBundleServer") {
    runDirectory.set(project.layout.buildDirectory.dir("paper-gametest"))
    pluginJars(worldEditJar)
    pluginJars(tasks.named<Jar>("jar").flatMap { it.archiveFile })

    val templates = serverFiles.asFile
    val directory = layout.buildDirectory.dir("paper-gametest").get().asFile
    val results = directory.resolve("results")
    // The checks take minutes, all of it in a few very long ticks
    systemProperty("disable.watchdog", "true")
    systemProperty("com.mojang.eula.agree", "true")
    systemProperty("worldgentest.results", results.absolutePath)
    timeout.set(Duration.ofMinutes(30))

    doFirst {
        // Nothing left over from an earlier run may count
        results.deleteRecursively()
        directory.resolve("world").deleteRecursively()
        directory.mkdirs()
        templates.listFiles()!!.forEach { it.copyTo(directory.resolve(it.name), overwrite = true) }
    }
    doLast {
        checkWorldGenResults(results)
    }
}
