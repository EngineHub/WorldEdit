import buildlogic.gameTestRun
import io.papermc.paperweight.userdev.PaperweightUserDependenciesExtension
import java.time.Duration

// A plugin that runs the game tests on a real Paper server. It is not published or bundled.
plugins {
    id("buildlogic.adapter-mojmap")
    id("xyz.jpenilla.run-paper") version "3.1.0"
}

dependencies {
    // The same server as the newest adapter
    the<PaperweightUserDependenciesExtension>().paperDevBundle("26.3.build.190-stable")
}

sourceSets.named("main") {
    java.srcDir(rootProject.file("gametests/src/java"))
    resources.srcDir(rootProject.file("gametests/src/resources"))
}

val worldEditJar = project(":worldedit-bukkit").tasks.named<Jar>("shadowJar").flatMap { it.archiveFile }

val serverFiles = layout.projectDirectory.dir("server")

tasks.register("runGameTest") {
    group = "verification"
    description = "Runs the game tests on a Paper server"
    dependsOn("runDevBundleServer")
}

tasks.named<xyz.jpenilla.runpaper.task.RunServer>("runDevBundleServer") {
    runDirectory.set(project.layout.buildDirectory.dir("paper-gametest"))
    pluginJars(worldEditJar)
    pluginJars(tasks.named<Jar>("jar").flatMap { it.archiveFile })

    val templates = serverFiles.asFile
    val testData = rootProject.file("gametests/src/resources/data")
    val directory = layout.buildDirectory.dir("paper-gametest").get().asFile
    val registered = directory.resolve("markers/registered")
    val passed = directory.resolve("markers/passed")
    // Some tests take minutes, all of it in a few very long ticks
    systemProperty("disable.watchdog", "true")
    systemProperty("com.mojang.eula.agree", "true")
    systemProperty("worldedit.gametest.marker", registered.absolutePath)
    systemProperty("worldedit.gametest.passed", passed.absolutePath)
    timeout.set(Duration.ofMinutes(30))

    gameTestRun(registered, passed)
    doFirst {
        directory.resolve("world").deleteRecursively()
        directory.mkdirs()
        templates.listFiles()!!.forEach { it.copyTo(directory.resolve(it.name), overwrite = true) }
        // The test area is a structure, which Paper only reads from a data pack
        val dataPack = directory.resolve("world/datapacks/worldedit-gametest")
        testData.copyRecursively(dataPack.resolve("data"))
        dataPack.resolve("pack.mcmeta").writeText(
            """{"pack": {"description": "WorldEdit game tests", "min_format": 121, "max_format": 121}}"""
        )
    }
}
