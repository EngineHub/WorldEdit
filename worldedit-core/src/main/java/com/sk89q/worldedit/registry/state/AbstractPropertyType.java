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

import com.sk89q.worldedit.registry.Keyed;
import com.sk89q.worldedit.util.concurrency.LazyReference;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.google.common.base.Preconditions.checkArgument;

/**
 * Base implementation for a type with a set of properties and canonical states.
 *
 * @param <S> the state type
 */
public abstract class AbstractPropertyType<S extends PropertyState<S>> implements Keyed {

    private final String id;
    @SuppressWarnings("this-escape")
    private final LazyReference<Map<String, ? extends Property<?>>> properties =
        LazyReference.from(this::computeProperties);
    @SuppressWarnings("this-escape")
    private final LazyReference<PropertyStateList<S>> internalStateList =
        LazyReference.from(() -> PropertyStateList.create(getProperties(), this::createState));
    @SuppressWarnings("this-escape")
    private final LazyReference<S> defaultState =
        LazyReference.from(() -> computeDefaultState(getInternalStateList().getFirst()));

    protected AbstractPropertyType(String id) {
        if (!id.contains(":")) {
            id = "minecraft:" + id;
        }
        this.id = id;
    }

    private Map<String, ? extends Property<?>> computeProperties() {
        Map<String, ? extends Property<?>> properties = getRegisteredProperties();
        String[] propertyNames = properties.keySet().toArray(new String[0]);
        Arrays.sort(propertyNames);
        Object[] orderedProperties = new Object[propertyNames.length];
        for (int i = 0; i < propertyNames.length; i++) {
            orderedProperties[i] = properties.get(propertyNames[i]);
        }
        return Object2ObjectMaps.unmodifiable(new Object2ObjectArrayMap<>(
            propertyNames, orderedProperties
        ));
    }

    protected abstract Map<String, ? extends Property<?>> getRegisteredProperties();

    protected abstract S createState(Map<Property<?>, Object> values, int stateListIndex);

    protected S computeDefaultState(S firstState) {
        return firstState;
    }

    @Override
    public String id() {
        return id;
    }

    protected PropertyStateList<S> getInternalStateList() {
        return internalStateList.getValue();
    }

    /**
     * Gets the properties of this type by name.
     *
     * @return the property map
     */
    public Map<String, ? extends Property<?>> getPropertyMap() {
        return properties.getValue();
    }

    /**
     * Gets the properties of this type.
     *
     * @return the properties
     */
    public List<? extends Property<?>> getProperties() {
        return List.copyOf(getPropertyMap().values());
    }

    /**
     * Gets a property by name.
     *
     * @param name the property name
     * @return the property
     */
    public <V> Property<V> getProperty(String name) {
        @SuppressWarnings("unchecked")
        Property<V> property = (Property<V>) getPropertyMap().get(name);
        checkArgument(property != null, "%s has no property named %s", this, name);
        return property;
    }

    /**
     * Gets the default state of this type.
     *
     * @return the default state
     */
    public S getDefaultState() {
        return defaultState.getValue();
    }

    /**
     * Gets all possible states for this type.
     *
     * @return all possible states
     */
    public List<S> getAllStates() {
        return getInternalStateList();
    }

    /**
     * Gets the state with the given properties and values.
     *
     * @param values the property values
     * @return the state
     */
    public S getState(Map<Property<?>, Object> values) {
        return getInternalStateList().get(getInternalStateList().calculateIndex(values));
    }

    @Override
    public String toString() {
        return id;
    }
}
