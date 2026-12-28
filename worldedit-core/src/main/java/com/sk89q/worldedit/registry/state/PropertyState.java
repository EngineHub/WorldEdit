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

import java.util.Map;

/**
 * A state composed of properties and values.
 *
 * @param <S> the state implementation
 */
public interface PropertyState<S extends PropertyState<S>> {

    /**
     * Returns a state with the given property and value applied.
     *
     * @param property the property
     * @param value the value
     * @return the modified state, or this state if it could not be applied
     */
    <V> S with(Property<V> property, V value);

    /**
     * Gets the value for a property.
     *
     * @param property the property
     * @return the value
     */
    <V> V getState(Property<V> property);

    /**
     * Gets an immutable map of the state properties.
     *
     * @return the properties
     */
    Map<Property<?>, Object> getStates();
}
