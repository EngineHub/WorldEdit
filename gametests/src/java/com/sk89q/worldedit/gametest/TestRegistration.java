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

package com.sk89q.worldedit.gametest;

import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestEnvironments;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Adds the tests to a running server, for platforms without a supported way to do so with code. Test instances
 * are normally loaded from data packs, so this has to reopen their registry.
 */
public final class TestRegistration {

    private TestRegistration() {
    }

    /**
     * Add every test to the server.
     *
     * @param server the server
     * @return the registered tests
     */
    @SuppressWarnings("unchecked")
    public static List<Holder.Reference<GameTestInstance>> register(MinecraftServer server) {
        MappedRegistry<GameTestInstance> registry = (MappedRegistry<GameTestInstance>) server.registryAccess()
            .lookupOrThrow(Registries.TEST_INSTANCE);
        Holder<TestEnvironmentDefinition<?>> environment = server.registryAccess()
            .lookupOrThrow(Registries.TEST_ENVIRONMENT).getOrThrow(GameTestEnvironments.DEFAULT_KEY);
        List<Holder.Reference<GameTestInstance>> registered = new ArrayList<>();
        try {
            Field frozen = MappedRegistry.class.getDeclaredField("frozen");
            frozen.setAccessible(true);
            // A method, as the type of the field behind it has changed between versions
            Method bindTags = Holder.Reference.class.getDeclaredMethod("bindTags", Collection.class);
            bindTags.setAccessible(true);
            Method bindValue = Holder.Reference.class.getDeclaredMethod("bindValue", Object.class);
            bindValue.setAccessible(true);

            frozen.set(registry, false);
            try {
                for (GameTests.TestCase test : GameTests.all()) {
                    GameTestInstance instance = instance(test, environment);
                    Holder.Reference<GameTestInstance> holder = registry.register(
                        ResourceKey.create(Registries.TEST_INSTANCE, test.id()), instance, RegistrationInfo.BUILT_IN);
                    bindTags.invoke(holder, List.of());
                    bindValue.invoke(holder, instance);
                    registered.add(holder);
                }
            } finally {
                frozen.set(registry, true);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Minecraft's registries have changed", e);
        }
        return registered;
    }

    // Clients are sent the tests, so they have to be of a kind that Minecraft knows how to send
    private static GameTestInstance instance(GameTests.TestCase test,
                                             Holder<TestEnvironmentDefinition<?>> environment) {
        TestData<Holder<TestEnvironmentDefinition<?>>> data =
            new TestData<>(environment, GameTests.STRUCTURE, test.maxTicks(), 0, test.required());
        return new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, test.id()), data) {
            @Override
            public void run(GameTestHelper helper) {
                test.body().accept(helper);
            }
        };
    }
}
