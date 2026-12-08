/*
 * WorldEdit, a Minecraft world manipulation toolkit
 * Copyright (C) sk89q <http://www.sk89q.com>
 * Copyright (C) WorldEdit team and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.sk89q.worldedit.neoforge.gametest;

import com.sk89q.worldedit.neoforge.NeoForgeAdapter;
import com.sk89q.worldedit.worldgentest.CheckRun;
import com.sk89q.worldedit.worldgentest.ResultFiles;
import com.sk89q.worldedit.worldgentest.WorldGenChecks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Makes a GameTest of each of the world generation checks shared by all platforms, which are in
 * {@code worldgen-tests}.
 */
@Mod(WorldGenGameTestMod.MOD_ID)
public class WorldGenGameTestMod {

    static final String MOD_ID = "worldedit_gametest";

    // Checks that NeoForge cannot do, with the reason
    private static final Map<String, String> SKIPPED = Map.of();

    private final Path results = Path.of(System.getProperty("worldgentest.results"));

    /**
     * Create the test mod.
     *
     * @param modBus the event bus of the mod
     */
    public WorldGenGameTestMod(IEventBus modBus) {
        ResultFiles.writeExpected(results);

        DeferredRegister<Consumer<GameTestHelper>> functions = DeferredRegister.create(Registries.TEST_FUNCTION, MOD_ID);
        for (WorldGenChecks.Check check : WorldGenChecks.all()) {
            functions.register(path(check), () -> helper -> run(helper, check));
        }
        functions.register(modBus);

        modBus.addListener(RegisterGameTestsEvent.class, WorldGenGameTestMod::registerTests);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
            Identifier.fromNamespaceAndPath(MOD_ID, "default"));
        for (WorldGenChecks.Check check : WorldGenChecks.all()) {
            Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, path(check));
            event.registerTest(id,
                data -> new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id), data),
                new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 1200, 0, check.required()));
        }
    }

    /**
     * Identifiers are lower case, so {@code structuresStrict} becomes {@code structures_strict}.
     */
    private static String path(WorldGenChecks.Check check) {
        return check.name().replaceAll("([A-Z])", "_$1").toLowerCase(Locale.ROOT);
    }

    private void run(GameTestHelper helper, WorldGenChecks.Check check) {
        if (SKIPPED.containsKey(check.name())) {
            ResultFiles.writeSkipped(results, check, SKIPPED.get(check.name()));
            helper.succeed();
            return;
        }
        ServerLevel level = helper.getLevel();
        CheckRun run = new CheckRun(check, NeoForgeAdapter.get().fromNativeWorld(level), level,
            helper.absolutePos(BlockPos.ZERO));
        helper.onEachTick(() -> {
            if (run.tick()) {
                ResultFiles.write(results, check, run.problems());
                helper.assertTrue(run.problems().isEmpty(), String.join("\n", run.problems()));
                helper.succeed();
            }
        });
    }
}
