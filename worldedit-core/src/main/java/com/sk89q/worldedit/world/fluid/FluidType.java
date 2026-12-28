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

package com.sk89q.worldedit.world.fluid;

import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extension.platform.Capability;
import com.sk89q.worldedit.registry.NamespacedRegistry;
import com.sk89q.worldedit.registry.state.AbstractPropertyType;
import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.registry.state.PropertyStateList;

import java.util.Map;

/**
 * Minecraft now has a 'fluid' system. This is a stub class to represent what it may be in the future.
 */
public final class FluidType extends AbstractPropertyType<FluidState> {

    public static final NamespacedRegistry<FluidType> REGISTRY = new NamespacedRegistry<>("fluid type", "fluid_type", "minecraft");

    public FluidType(String id) {
        super(id);
    }

    @Override
    protected Map<String, ? extends Property<?>> getRegisteredProperties() {
        return WorldEdit.getInstance().getPlatformManager()
            .queryCapability(Capability.GAME_HOOKS).getRegistries().getFluidRegistry().getProperties(this);
    }

    @Override
    protected FluidState createState(Map<Property<?>, Object> values, int stateListIndex) {
        return new FluidState(this, values, stateListIndex);
    }

    @Override
    protected PropertyStateList<FluidState> getInternalStateList() {
        return super.getInternalStateList();
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof FluidType fluidType && id().equals(fluidType.id());
    }

    @Override
    public int hashCode() {
        return id().hashCode();
    }
}
