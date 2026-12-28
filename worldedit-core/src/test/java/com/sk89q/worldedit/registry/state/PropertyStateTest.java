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

package com.sk89q.worldedit.registry.state;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PropertyStateTest {

    private static final BooleanProperty FIRST = new BooleanProperty(
        "first", List.of(false, true)
    );
    private static final BooleanProperty SECOND = new BooleanProperty(
        "second", List.of(false, true)
    );

    @Test
    void generatesAndUpdatesCanonicalStates() {
        TestType type = new TestType(Map.of(FIRST.name(), FIRST, SECOND.name(), SECOND));

        assertEquals(PropertyStateList.Indexed.class, type.stateList().getClass());
        assertEquals(4, type.getAllStates().size());
        TestState state = type.getState(Map.of(FIRST, true, SECOND, false));
        assertSame(type.getAllStates().get(1), state);
        assertSame(type.getAllStates().get(3), state.with(SECOND, true));
        assertSame(state, state.with(FIRST, true));
        assertSame(state, state.with(new BooleanProperty("unknown", List.of(true)), true));
    }

    @Test
    void rejectsIncompleteAndInvalidStateMaps() {
        TestType type = new TestType(Map.of(FIRST.name(), FIRST, SECOND.name(), SECOND));

        IllegalArgumentException missing = assertThrows(
            IllegalArgumentException.class, () -> type.getState(Map.of(FIRST, true))
        );
        assertTrue(missing.getMessage().contains("Missing properties"));
        assertTrue(missing.getMessage().contains(SECOND.toString()));
        Map<Property<?>, Object> nullValue = new HashMap<>();
        nullValue.put(FIRST, null);
        nullValue.put(SECOND, false);
        assertThrows(
            IllegalArgumentException.class,
            () -> type.getState(nullValue)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> type.getState(Map.of(FIRST, true, SECOND, 1))
        );
    }

    @Test
    void createsSingletonStateWhenThereAreNoProperties() {
        TestType type = new TestType(Map.of());

        assertEquals(PropertyStateList.Singleton.class, type.stateList().getClass());
        assertEquals(1, type.getAllStates().size());
        assertSame(type.getDefaultState(), type.getState(Map.of()));
        assertThrows(
            IllegalArgumentException.class,
            () -> type.getState(Map.of(FIRST, false))
        );
    }

    private static final class TestType extends AbstractPropertyType<TestState> {
        private final Map<String, ? extends Property<?>> properties;

        private TestType(Map<String, ? extends Property<?>> properties) {
            super("worldedit:test");
            this.properties = properties;
        }

        @Override
        protected Map<String, ? extends Property<?>> getRegisteredProperties() {
            return properties;
        }

        @Override
        protected TestState createState(Map<Property<?>, Object> values, int stateListIndex) {
            return new TestState(this, values, stateListIndex);
        }

        private PropertyStateList<TestState> stateList() {
            return getInternalStateList();
        }
    }

    private static final class TestState extends AbstractPropertyState<TestType, TestState> {
        private final TestType type;

        private TestState(TestType type, Map<Property<?>, Object> values, int stateListIndex) {
            super(type, values, stateListIndex);
            this.type = type;
        }

        @Override
        protected PropertyStateList<TestState> getStateList() {
            return type.stateList();
        }
    }
}
