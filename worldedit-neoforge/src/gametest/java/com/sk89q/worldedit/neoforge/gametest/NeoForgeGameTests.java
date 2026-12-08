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

import com.sk89q.worldedit.entity.Player;
import com.sk89q.worldedit.gametest.GameTests;
import com.sk89q.worldedit.gametest.TestPlatform;
import com.sk89q.worldedit.neoforge.NeoForgeAdapter;
import com.sk89q.worldedit.world.World;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Registers the game tests shared by all platforms, which are in {@code gametests}, on NeoForge.
 */
@Mod(NeoForgeGameTests.MOD_ID)
public class NeoForgeGameTests implements TestPlatform {

    static final String MOD_ID = "worldedit_gametest";

    private final List<GameTests.TestCase> tests;

    /**
     * Create the test mod.
     *
     * @param modBus the event bus of the mod
     */
    public NeoForgeGameTests(IEventBus modBus) {
        TestPlatform.set(this);
        this.tests = GameTests.all();

        DeferredRegister<Consumer<GameTestHelper>> functions = DeferredRegister.create(Registries.TEST_FUNCTION, MOD_ID);
        for (GameTests.TestCase test : tests) {
            functions.register(test.id().getPath(), test::body);
        }
        functions.register(modBus);

        modBus.addListener(RegisterGameTestsEvent.class, this::registerTests);
    }

    @Override
    public World world(ServerLevel level) {
        return NeoForgeAdapter.get().fromNativeWorld(level);
    }

    @Override
    public Player player(ServerPlayer player) {
        return NeoForgeAdapter.get().fromNativePlayer(player);
    }

    @Override
    public Map<String, String> skipped() {
        return Map.of();
    }

    @Override
    public Map<String, String> knownFailures() {
        return Map.of();
    }

    private void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
            Identifier.fromNamespaceAndPath(MOD_ID, "default"));
        for (GameTests.TestCase test : tests) {
            ResourceKey<Consumer<GameTestHelper>> function = ResourceKey.create(Registries.TEST_FUNCTION,
                Identifier.fromNamespaceAndPath(MOD_ID, test.id().getPath()));
            event.registerTest(test.id(), data -> new FunctionGameTestInstance(function, data),
                new TestData<>(environment, GameTests.STRUCTURE, test.maxTicks(), 0, test.required()));
        }
    }
}
