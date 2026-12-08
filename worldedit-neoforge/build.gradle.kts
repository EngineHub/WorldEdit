import buildlogic.addEngineHubRepository
import buildlogic.checkWorldGenResults
import buildlogic.internalVersion
import buildlogic.withCuiProtocolDependsOnCommonRule
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import net.neoforged.gradle.dsl.common.runs.run.Run

plugins {
    alias(libs.plugins.neogradle.userdev)
    id("buildlogic.platform")
}

platform {
    kind = buildlogic.WorldEditKind.Mod
}

val minecraftVersion = libs.versions.neoforge.minecraft.get()
val nextMajorMinecraftVersion: String = minecraftVersion.split('.').let { (useless, major) ->
    "$useless.${major.toInt() + 1}"
}

val apiClasspath = configurations.resolvable("apiClasspath") {
    extendsFrom(configurations.api.get())
}

jarJar.disableDefaultSources()

repositories {
    addEngineHubRepository()
    maven {
        name = "FabricMC"
        url = uri("https://maven.fabricmc.net/")
    }
    mavenCentral()
}

configurations {
    val coreResourcesScope = dependencyScope("coreResourcesScope")
    resolvable("coreResourcesResolvable") {
        extendsFrom(coreResourcesScope.get())
        attributes {
            // Attributes are related to how `expose-resources` works, see that plugin file for details.
            attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category::class, Category.VERIFICATION))
            attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling::class, Bundling.EXTERNAL))
            attribute(VerificationType.VERIFICATION_TYPE_ATTRIBUTE, objects.named(VerificationType::class, "resources"))
        }
    }
}

withCuiProtocolDependsOnCommonRule(libs.cuiProtocol.neoforge.get().module)

dependencies {
    api(project(":worldedit-core"))
    api(project(":worldedit-core-mc"))

    implementation(libs.neoforge)
    implementation(libs.cuiProtocol.neoforge)
    jarJar(libs.cuiProtocol.neoforge) {
        attributes {
            attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling::class, Bundling.SHADOWED))
        }
    }

    "coreResourcesScope"(project(":worldedit-core"))
    "coreResourcesScope"(project(":worldedit-core-mc"))
}

// World generation checks that every platform runs
val gametest = sourceSets.create("gametest") {
    java.srcDir(rootProject.file("worldgen-tests/src/java"))
    // Only to compile against: the server loads the jar that is released, not these classes
    compileClasspath += sourceSets["main"].output + sourceSets["main"].compileClasspath
}
dependencies {
    "gametestImplementation"(libs.neoforge)
}
val worldGenRunDirectory = layout.buildDirectory.dir("run/gameTest")
val worldGenResults = worldGenRunDirectory.map { it.dir("results") }

runs {
    val runConfig = Action<Run> {
        workingDirectory(project.file("run").canonicalPath)
        modSources(sourceSets["main"])
        dependencies {
            runtime(apiClasspath.get())
        }
    }
    register("client").configure(runConfig)
    register("server").configure(runConfig)
    register("gameTestServer").configure {
        workingDirectory(worldGenRunDirectory.get().asFile.canonicalPath)
        modSources.add("worldedit_gametest", gametest)
        systemProperties.put("worldgentest.results", worldGenResults.get().asFile.absolutePath)
    }
}

configure<BasePluginExtension> {
    archivesName.set("${archivesName.get()}-mc$minecraftVersion")
}

configure<PublishingExtension> {
    publications.named<MavenPublication>("maven") {
        artifactId = the<BasePluginExtension>().archivesName.get()
        from(components["java"])
    }
}

tasks.named<Copy>("processResources") {
    // this will ensure that this task is redone when the versions change.
    val properties = mapOf(
        "version" to internalVersion,
        "neoVersion" to libs.neoforge.get().version,
        "minecraftVersion" to minecraftVersion,
        "nextMajorMinecraftVersion" to nextMajorMinecraftVersion
    )
    properties.forEach { (key, value) ->
        inputs.property(key, value)
    }

    filesMatching("META-INF/neoforge.mods.toml") {
        expand(properties.mapValues {
            when (val v = it.value) {
                is Provider<*> -> v.get()
                else -> v
            }
        })
    }

    // copy from -core resources as well
    from(configurations.named("coreResourcesResolvable"))
}

tasks.named<ShadowJar>("shadowJar") {
    archiveClassifier = "dist-slim"
    relocate("org.antlr.v4", "com.sk89q.worldedit.antlr4")
    relocate("net.royawesome.jlibnoise", "com.sk89q.worldedit.jlibnoise")
    dependencies {
        include(dependency("org.antlr:antlr4-runtime"))
        include(dependency("org.mozilla:rhino-runtime"))
        include(dependency("com.sk89q.lib:jlibnoise"))
    }
    minimize {
        exclude(dependency("org.mozilla:rhino-runtime"))
    }
}

tasks.jarJar {
    archiveClassifier = "dist"
    val shadowJar = tasks.shadowJar.get()
    dependsOn(shadowJar)
    manifest.inheritFrom(shadowJar.manifest)
    from(project.zipTree(shadowJar.archiveFile).matching {
        exclude("META-INF/MANIFEST.MF")
    })
}

tasks.matching { it.name == "runGameTestServer" }.configureEach {
    val results = worldGenResults.get().asFile
    val world = worldGenRunDirectory.get().asFile.resolve("gametestworld")
    val mods = worldGenRunDirectory.get().asFile.resolve("mods")
    // The jar that is released for NeoForge, which is also the one for Fabric
    dependsOn(":worldedit-mod:jar")
    // Named exactly, so that a jar left over from another version cannot be tested by mistake
    val releasedJar = rootProject.file("worldedit-mod/build/distributions/worldedit-mod-${project.version}-dist.jar")

    // NeoGradle also puts the development classes of WorldEdit and its libraries on the run. They would replace the released jar (and
    // do not load, as they end up in different class loaders), so take them off again.
    val developmentClasses = listOf("worldedit-neoforge/build/classes/java/main", "worldedit-neoforge/build/resources/main",
        "worldedit-core-mc/build", "worldedit-core/build", "worldedit-libs")
        .map { rootProject.file(it).toPath() }
    // The released jar has the CUI protocol inside it as well
    fun isDevelopmentClasses(file: File) =
        developmentClasses.any { file.toPath().startsWith(it) } || file.name.startsWith("worldeditcui-protocol-")
    doFirst {
        this as JavaExec
        classpath = classpath.filter { !isDevelopmentClasses(it) }
        environment("MOD_CLASSES", environment["MOD_CLASSES"].toString().split(File.pathSeparator)
            .filter { !isDevelopmentClasses(File(it.substringAfter("%%"))) }
            .joinToString(File.pathSeparator))

        mods.deleteRecursively()
        mods.mkdirs()
        releasedJar.copyTo(mods.resolve(releasedJar.name))
        // Nothing left over from an earlier run may count
        results.deleteRecursively()
        world.deleteRecursively()
    }
    doLast {
        checkWorldGenResults(results)
    }
}

tasks.register("runGameTest") {
    group = "verification"
    description = "Runs the world generation checks on a NeoForge server"
    dependsOn("runGameTestServer")
}
