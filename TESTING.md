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
| Game tests on Fabric (headless Minecraft) | `./gradlew :worldedit-fabric:runGameTest` |
| Game tests on NeoForge | `./gradlew :worldedit-neoforge:runGameTest` |
| Game tests on Paper | `./gradlew :worldedit-bukkit:runGameTest` |
| Game tests on all three | `./gradlew runGameTest --continue` |
| Client game tests (Fabric, opens a window) | `./gradlew :worldedit-fabric:runClientGameTest` |

These decide pass or fail. The game tests are the same on all three platforms; they are in `gametests/`. Spigot is
not covered. `./gradlew build` runs them on Fabric only; CI runs that, and has jobs of its own for NeoForge and Paper.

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

If it changes blocks, add a method to `CommandGameTest` (in `gametests/`):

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

## Platform differences

Each platform has a class that registers the tests: `FabricGameTests`, `NeoForgeGameTests` and `PaperGameTests`.
When a test fails on one platform only:

- If the test assumes something about one platform, fix the test.
- If it is a bug or a real difference in WorldEdit or the platform, add the test to `knownFailures()` in that class,
  with the reason. It still runs but does not fail the run, and the log says so when it starts passing.
- If the platform cannot run it at all, add it to `skipped()` instead, with the reason.

Tests are listed there by their name without `worldedit-gametest:`. A name that matches no test is an error.

## Updating Minecraft

Once WorldEdit compiles against the new version, run the game tests on all three platforms. The `world_gen` tests
generate every structure, feature and tree the game has, undo each one, and try `//regen`.

- Something "was not generated" or "was not fully undone": WorldEdit's handling of that generator probably needs
  updating. If the new thing merely needs surroundings the test does not have, add one to `Habitat`, or add it to
  the list of ids that do not generate.
- Known bugs are listed at the top of the check classes and reported by the `...Strict` tests, which do not fail
  the run.
- A new world generation test goes in `WorldGenChecks`, and needs a method in `WorldGenGameTest`.

Run in your own world with `/test`, these overwrite terrain thousands of blocks from where you stand.

## Add another kind of test

- Core logic: a unit test in `worldedit-core/src/test`.
- Behaviour that needs real Minecraft: a `@GameTest` method in `gametests/`, with a new class listed in `GameTests`
  (see `SetCuboidGameTest`). Use only Minecraft and platform-neutral WorldEdit classes there; get the world with
  `Adapt.world`.
