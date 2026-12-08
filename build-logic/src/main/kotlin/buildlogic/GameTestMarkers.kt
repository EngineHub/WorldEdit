package buildlogic

import org.gradle.api.GradleException
import org.gradle.api.Task
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import java.io.File

/**
 * Stands for the memory and processor that a running game takes.
 */
abstract class GameServer : BuildService<BuildServiceParameters.None>

/**
 * For a task that runs the game tests. It fails unless the game wrote the files, as exit codes are not enough: a run
 * in which the tests were never registered counts as a success. Only one such task runs at a time.
 */
fun Task.gameTestRun(vararg markers: File) {
    usesService(project.gradle.sharedServices.registerIfAbsent("gameServer", GameServer::class.java) {
        maxParallelUsages.set(1)
    })
    val files = markers.toList()
    doFirst {
        // Nothing left over from an earlier run may count
        files.forEach {
            it.delete()
            it.parentFile.mkdirs()
        }
    }
    doLast {
        val missing = files.filterNot { it.isFile }
        if (missing.isNotEmpty()) {
            throw GradleException("The game tests did not run to a pass; see the game's log (missing: $missing)")
        }
    }
}
