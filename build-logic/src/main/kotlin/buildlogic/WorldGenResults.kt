package buildlogic

import org.gradle.api.GradleException
import java.io.File

/**
 * Reads the results of the world generation checks, for platforms where the game's exit code cannot be relied on to
 * say that every check ran. See `ResultFiles` in `worldgen-tests`.
 */
fun checkWorldGenResults(directory: File) {
    val expected = directory.resolve("expected.txt")
    if (!expected.isFile) {
        throw GradleException("The world generation checks did not start; see the game's log")
    }
    val statuses = expected.readLines().filter { it.isNotBlank() }.associateWith { name ->
        val result = directory.resolve("$name.txt")
        if (result.isFile) result.readLines() else listOf("MISSING")
    }
    statuses.forEach { (name, lines) ->
        println("${lines.first().padEnd(10)} $name")
        if (lines.first() == "FAIL" || lines.first() == "SKIP") {
            lines.drop(1).filter { it.isNotBlank() }.forEach { println("    $it") }
        }
    }
    val bad = statuses.filterValues { it.first() == "FAIL" || it.first() == "MISSING" }.keys
    if (bad.isNotEmpty()) {
        throw GradleException("World generation checks failed or did not finish: $bad. Details are in $directory")
    }
    if (statuses.values.none { it.first() == "PASS" }) {
        throw GradleException("No world generation check passed")
    }
}
