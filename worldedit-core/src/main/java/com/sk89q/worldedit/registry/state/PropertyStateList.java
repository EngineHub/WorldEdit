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

import com.google.common.base.Verify;
import com.google.common.collect.ImmutableList;
import com.google.errorprone.annotations.Immutable;
import it.unimi.dsi.fastutil.objects.AbstractObjectList;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import static com.google.common.base.Preconditions.checkElementIndex;

/**
 * A specialized list for looking up states from a property holder.
 *
 * @param <S> the state type
 */
@Immutable
// Using AbstractObjectList over AbstractList since we don't need the modCount functionality
public abstract class PropertyStateList<S extends PropertyState<S>> extends AbstractObjectList<S> {

    public static <S extends PropertyState<S>> PropertyStateList<S> create(
        Collection<? extends Property<?>> properties,
        BiFunction<Map<Property<?>, Object>, Integer, S> stateFactory
    ) {
        if (properties.isEmpty()) {
            return new Singleton<>(stateFactory.apply(Map.of(), 0));
        }
        return new Indexed<>(properties, stateFactory);
    }

    /**
     * Calculates the index for a complete set of property values.
     *
     * @param state the property values
     * @return the state index
     */
    public abstract int calculateIndex(Map<Property<?>, ?> state);

    /**
     * Updates an index by changing one property.
     *
     * @return the updated index, or {@code -1} if the update is invalid
     */
    public abstract int updateIndexOrInvalid(int currentIndex, Property<?> property, Object oldValue, Object newValue);

    @Immutable
    static final class Singleton<S extends PropertyState<S>> extends PropertyStateList<S> {
        // Suppress Immutable: Properly annotating BlockState etc with Immutable is for the future
        @SuppressWarnings("Immutable")
        private final S state;

        private Singleton(S state) {
            this.state = state;
        }

        @Override
        public S get(int index) {
            checkElementIndex(index, 1);
            return state;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public int calculateIndex(Map<Property<?>, ?> state) {
            if (!state.isEmpty()) {
                throw new IllegalArgumentException("No properties expected for singleton state");
            }
            return 0;
        }

        @Override
        public int updateIndexOrInvalid(int currentIndex, Property<?> property, Object oldValue, Object newValue) {
            return -1;
        }
    }

    @Immutable
    static final class Indexed<S extends PropertyState<S>> extends PropertyStateList<S> {
        /**
         * Pre-calculated information about a property.
         *
         * @param property the property
         * @param values the possible values, as an immutable list with reference equality semantics
         * @param stride the stride for this property in the state index calculation, i.e.
         *     how many states are represented by earlier properties in the list that we must skip for each index increment
         */
        @Immutable
        // Suppress Immutable: Properly annotating Property<?> with Immutable is for the future
        @SuppressWarnings("Immutable")
        private record PropertyEntry(
                Property<?> property,
                ImmutableList<?> values,
                int stride
        ) {
            int getOffsetForValueOrInvalid(Object value) {
                int valueIndex = values.indexOf(value);
                return valueIndex == -1 ? -1 : valueIndex * stride;
            }
        }

        /*
        This class assembles all block states into a single array.
        The order of the states is such that all the first property's values are iterated first,
        then the second property's values, and so on.
        This allows for fast index calculation by multiplying the value index by the stride for each property.
        For example, given [color: [red, green], shape: [cube, sphere, pyramid]]:
        The states would be ordered as:
        0: color=red, shape=cube (0 + 0*2)
        1: color=green, shape=cube (1 + 0*2)
        2: color=red, shape=sphere (0 + 1*2)
        3: color=green, shape=sphere (1 + 1*2)
        4: color=red, shape=pyramid (0 + 2*2)
        5: color=green, shape=pyramid (1 + 2*2)
         */

        @SuppressWarnings("Immutable")
        private final ImmutableList<PropertyEntry> propertyEntries;
        @SuppressWarnings("Immutable")
        private final ImmutableList<S> states;

        private Indexed(
            Collection<? extends Property<?>> properties,
            BiFunction<Map<Property<?>, Object>, Integer, S> stateFactory
        ) {
            ImmutableList.Builder<PropertyEntry> entries =
                ImmutableList.builderWithExpectedSize(properties.size());
            int totalStates = 1;
            for (Property<?> property : properties) {
                ImmutableList<?> values = ImmutableList.copyOf(property.values());
                entries.add(new PropertyEntry(property, values, totalStates));
                totalStates = Math.multiplyExact(totalStates, values.size());
            }
            this.propertyEntries = entries.build();
            this.states = createStates(totalStates, stateFactory);
        }

        private ImmutableList<S> createStates(
            int totalStates,
            BiFunction<Map<Property<?>, Object>, Integer, S> stateFactory
        ) {
            int[] propertyValueCounts = new int[propertyEntries.size()];
            // We can share the properties array across all states since it will never differ
            Property<?>[] properties = new Property<?>[propertyEntries.size()];
            // Values array caches the current values for each property
            Object[] values = new Object[propertyEntries.size()];
            for (int i = 0; i < properties.length; i++) {
                PropertyEntry entry = propertyEntries.get(i);
                properties[i] = entry.property;
                values[i] = entry.values.getFirst();
            }

            // Create the state property object
            ImmutableList.Builder<S> statesBuilder = ImmutableList.builderWithExpectedSize(totalStates);
            for (int i = 0; i < totalStates; i++) {
                Map<Property<?>, Object> stateValues = Object2ObjectMaps.unmodifiable(
                    // No need to clone propsArray, but we need a new valuesArray each time
                    new Object2ObjectArrayMap<>(properties, values.clone())
                );
                statesBuilder.add(stateFactory.apply(stateValues, i));
                if (i + 1 < totalStates) {
                    prepareNextValueInSlot(propertyValueCounts, values, 0);
                }
            }
            return statesBuilder.build();
        }

        private void prepareNextValueInSlot(int[] valueCounts, Object[] values, int index) {
            PropertyEntry entry = propertyEntries.get(index);
            valueCounts[index]++;
            if (valueCounts[index] >= entry.values.size()) {
                // Reset this property and increment the next one
                valueCounts[index] = 0;
                values[index] = entry.values.getFirst();
                Verify.verify(index + 1 < valueCounts.length, "Tried to increment past last property");
                prepareNextValueInSlot(valueCounts, values, index + 1);
            } else {
                values[index] = entry.values.get(valueCounts[index]);
            }
        }

        @Override
        public S get(int index) {
            return states.get(index);
        }

        @Override
        public int size() {
            return states.size();
        }

        @Override
        public int calculateIndex(Map<Property<?>, ?> state) {
            if (state.size() != propertyEntries.size()) {
                throw new IllegalArgumentException(getDetailedPropertyMismatchException(state));
            }
            int index = 0;
            for (PropertyEntry entry : propertyEntries) {
                Object value = state.get(entry.property);
                if (value == null) {
                    if (!state.containsKey(entry.property)) {
                        throw new IllegalArgumentException(getDetailedPropertyMismatchException(state));
                    }
                    throw new IllegalArgumentException("Null value for property " + entry.property.name());
                }
                int offset = entry.getOffsetForValueOrInvalid(value);
                if (offset == -1) {
                    throw new IllegalArgumentException(
                        "Invalid value for property " + entry.property.name() + ": " + value
                    );
                }
                index += offset;
            }
            return index;
        }

        private String getDetailedPropertyMismatchException(Map<Property<?>, ?> state) {
            // Spend some time computing the incorrect properties for better error messages
            Set<Property<?>> missingProperties = propertyEntries.stream()
                .map(entry -> entry.property)
                .filter(property -> !state.containsKey(property))
                .collect(Collectors.toSet());
            Set<Property<?>> extraProperties = state.keySet().stream()
                .filter(property ->
                    propertyEntries.stream().noneMatch(entry -> entry.property == property)
                )
                .collect(Collectors.toSet());
            StringBuilder errorMessage = new StringBuilder("State has incorrect number of properties.");
            if (!missingProperties.isEmpty()) {
                errorMessage.append(" Missing properties: ").append(missingProperties).append(".");
            }
            if (!extraProperties.isEmpty()) {
                errorMessage.append(" Extra properties: ").append(extraProperties).append(".");
            }
            return errorMessage.toString();
        }

        @Override
        public int updateIndexOrInvalid(int currentIndex, Property<?> property, Object oldValue, Object newValue) {
            if (currentIndex < 0 || currentIndex >= size()) {
                return -1;
            }
            for (PropertyEntry entry : propertyEntries) {
                if (entry.property == property) {
                    int oldOffset = entry.getOffsetForValueOrInvalid(oldValue);
                    int newOffset = entry.getOffsetForValueOrInvalid(newValue);
                    if (oldOffset == -1 || newOffset == -1) {
                        return -1;
                    }
                    return currentIndex - oldOffset + newOffset;
                }
            }
            return -1;
        }
    }
}
