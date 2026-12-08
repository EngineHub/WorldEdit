Testing
=======

You need the Java version named in `gradle/gradle-daemon-jvm.properties`, with `JAVA_HOME` pointing at it. If
Gradle says it is "unable to download toolchain", install that version yourself (on Windows, for example,
`winget install EclipseAdoptium.Temurin.25.JDK`).

On Windows `cmd`, use `gradlew` instead of `./gradlew`.

## Run the tests

| What | Command |
|---|---|
| Unit tests (no Minecraft) | `./gradlew :worldedit-core:test` |
| Game tests (headless Minecraft) | `./gradlew :worldedit-fabric:runGameTest` |
| Client game tests (opens a window) | `./gradlew :worldedit-fabric:runClientGameTest` |

These decide pass or fail.

## Look at a game test in the game

1. `./gradlew :worldedit-fabric:runClient`
2. Create a throwaway world: Creative, Superflat, **Allow Commands: On**.
3. Type one of Minecraft's `/test` commands (Tab completes test names):

| Command | What it does |
|---|---|
| `/test run worldedit-gametest:command_game_test_paste` | Run one test |
| `/test run worldedit-gametest:*` | Run all of them |
| `/test runfailed` | Rerun the failures |
| `/test clearall` | Remove nearby test areas |

A green beacon is a pass, red is a fail, with the reason in chat. Command tests leave their blocks behind (fly up to
see them). Some other tests, such as tree generation, clear their area before finishing, so there is nothing to see.

Tests are loaded when the game starts, so restart it after changing one. This runs in your own world, so use it to
debug, not to decide whether a test passes.

To just play with your change, use steps 1 and 2.

## Add a command

If it changes blocks, add a method to `CommandGameTest` (in `worldedit-fabric/src/gametest`):

```java
@GameTest
@CommandTest("//set glass")
public void set(GameTestHelper helper) {
    CommandRules.forEachSelected(pos -> helper.assertBlockPresent(Blocks.GLASS, pos));
}
```

- The body checks that the command did the right thing. Write real assertions: this part is up to you.
- You get checks for undo, redo, the global mask and the block limit for free.
- Use `setup = {...}` for commands that must run first.
- The command must change more than two blocks, so the block limit check means something.
- The starting scene is described at the top of `CommandGameTest`.

Then run it with `/test run worldedit-gametest:command_game_test_<method_name_in_snake_case>`.

A command that changes no blocks goes in `commands-without-tests.txt` instead; test it separately if it changes
something else, such as biomes or entities. Without either, `runGameTest` fails and names the command.

## Updating Minecraft

Once WorldEdit compiles against the new version, run the game tests, and the world generation checks on the other
platforms:

| Platform | Command |
|---|---|
| Fabric | `./gradlew :worldedit-fabric:runGameTest` (part of all the game tests) |
| NeoForge | `./gradlew :worldedit-neoforge:runGameTest` |
| Paper | `./gradlew :worldedit-bukkit:gametest:runPaperGameTest` |

The checks are the same code on all three, in `worldgen-tests`. They generate every structure, feature and tree the
game has, undo each one, and try `//regen`. Spigot is not covered (WorldEdit refuses `//regen` there since 26.1).

- Something "was not generated" or "was not fully undone": WorldEdit's handling of that generator probably needs
  updating. If the new thing merely needs surroundings the check does not have, add one to `Habitat`, or add it to
  the list of ids that do not generate.
- Known bugs are listed at the top of the check classes and reported by the `...Strict` checks, which do not fail
  the run.
- If a platform cannot do a check, add it to `SKIPPED`, with the reason, in that platform's runner:
  `WorldGenGameTest` (Fabric), `WorldGenGameTestMod` (NeoForge) or `WorldGenTestPlugin` (Paper).
- A new check goes in `WorldGenChecks`, and needs a method in `WorldGenGameTest`.

On NeoForge and Paper each run starts a server of its own. Run on Fabric in your own world with `/test`, the checks
overwrite terrain thousands of blocks from where you stand.

## Add another kind of test

- Core logic: a unit test in `worldedit-core/src/test`.
- Behaviour that needs real Minecraft: a `@GameTest` method in `worldedit-fabric/src/gametest`, with the class
  listed under `fabric-gametest` in `src/gametest/resources/fabric.mod.json` (see `SetCuboidGameTest`).
