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
import java.util.Objects;

/**
 * Base implementation for an immutable state composed of properties and values.
 *
 * @param <T> the type that owns the state
 * @param <S> the state implementation
 */
public abstract class AbstractPropertyState<T, S extends AbstractPropertyState<T, S>> implements PropertyState<S> {

    private final T type;
    private final Map<Property<?>, Object> values;
    private final int stateListIndex;

    protected AbstractPropertyState(T type, Map<Property<?>, Object> values, int stateListIndex) {
        this.type = Objects.requireNonNull(type);
        this.values = Objects.requireNonNull(values);
        this.stateListIndex = stateListIndex;
    }

    protected abstract PropertyStateList<S> getStateList();

    protected T getPropertyType() {
        return type;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <V> S with(Property<V> property, V value) {
        Object currentValue = values.get(property);
        if (Objects.equals(currentValue, value)) {
            return (S) this;
        }
        int newIndex = getStateList().updateIndexOrInvalid(
            stateListIndex, property, currentValue, value
        );
        return newIndex == -1 ? (S) this : getStateList().get(newIndex);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <V> V getState(Property<V> property) {
        return (V) values.get(property);
    }

    @Override
    public Map<Property<?>, Object> getStates() {
        return values;
    }
}
