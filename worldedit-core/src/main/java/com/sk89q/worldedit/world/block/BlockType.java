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

package com.sk89q.worldedit.world.block;

import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extension.platform.Capability;
import com.sk89q.worldedit.registry.NamespacedRegistry;
import com.sk89q.worldedit.registry.state.AbstractPropertyType;
import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.registry.state.PropertyStateList;
import com.sk89q.worldedit.util.concurrency.LazyReference;
import com.sk89q.worldedit.util.formatting.text.Component;
import com.sk89q.worldedit.world.item.ItemType;
import com.sk89q.worldedit.world.item.ItemTypes;
import com.sk89q.worldedit.world.registry.BlockMaterial;
import com.sk89q.worldedit.world.registry.LegacyMapper;

import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nullable;

public class BlockType extends AbstractPropertyType<BlockState> {

    public static final NamespacedRegistry<BlockType> REGISTRY = new NamespacedRegistry<>("block type", "block_type", "minecraft", true);

    private final Function<BlockState, BlockState> applyDefaultValues;
    @SuppressWarnings("this-escape")
    private final LazyReference<FuzzyBlockState> emptyFuzzy
        = LazyReference.from(() -> new FuzzyBlockState(this));
    @SuppressWarnings("this-escape")
    private final LazyReference<BlockMaterial> blockMaterial
        = LazyReference.from(() -> WorldEdit.getInstance().getPlatformManager()
        .queryCapability(Capability.GAME_HOOKS).getRegistries().getBlockRegistry().getMaterial(getDefaultState()));
    @SuppressWarnings("this-escape")
    private final LazyReference<Integer> legacyId = LazyReference.from(() -> computeLegacy(0));
    @SuppressWarnings("this-escape")
    private final LazyReference<Integer> legacyData = LazyReference.from(() -> computeLegacy(1));

    public BlockType(String id) {
        this(id, null);
    }

    public BlockType(String id, Function<BlockState, BlockState> applyDefaultValues) {
        super(id);
        this.applyDefaultValues = applyDefaultValues;
    }

    @Override
    protected Map<String, ? extends Property<?>> getRegisteredProperties() {
        return WorldEdit.getInstance().getPlatformManager()
            .queryCapability(Capability.GAME_HOOKS).getRegistries().getBlockRegistry().getProperties(this);
    }

    @Override
    protected BlockState createState(Map<Property<?>, Object> values, int stateListIndex) {
        return new BlockState(this, values, stateListIndex);
    }

    @Override
    protected BlockState computeDefaultState(BlockState firstState) {
        return applyDefaultValues == null ? firstState : applyDefaultValues.apply(firstState);
    }

    @Override
    protected PropertyStateList<BlockState> getInternalStateList() {
        return super.getInternalStateList();
    }

    public Component getRichName() {
        return WorldEdit.getInstance().getPlatformManager().queryCapability(Capability.GAME_HOOKS)
            .getRegistries().getBlockRegistry().getRichName(this);
    }

    public FuzzyBlockState getFuzzyMatcher() {
        return emptyFuzzy.getValue();
    }

    /**
     * Gets whether this block type has an item representation.
     *
     * @return If it has an item
     */
    public boolean hasItemType() {
        return getItemType() != null;
    }

    /**
     * Gets the item representation of this block type, if it exists.
     *
     * @return The item representation
     */
    @Nullable
    public ItemType getItemType() {
        return ItemTypes.get(id());
    }

    /**
     * Get the material for this BlockType.
     *
     * @return The material
     */
    public BlockMaterial getMaterial() {
        return blockMaterial.getValue();
    }

    /**
     * Gets the legacy ID. Needed for legacy reasons.
     *
     * <p>
     * DO NOT USE THIS.
     * </p>
     *
     * @return legacy id or 0, if unknown
     * @deprecated Legacy only, do not use.
     */
    @Deprecated
    public int getLegacyId() {
        return legacyId.getValue();
    }

    /**
     * Gets the legacy data. Needed for legacy reasons.
     *
     * <p>
     * DO NOT USE THIS.
     * </p>
     *
     * @return legacy data or 0, if unknown
     * @deprecated Legacy only, do not use.
     */
    @Deprecated
    public int getLegacyData() {
        return legacyData.getValue();
    }

    private int computeLegacy(int index) {
        int[] legacy = LegacyMapper.getInstance().getLegacyFromBlock(this.getDefaultState());
        return legacy != null ? legacy[index] : 0;
    }

    @Override
    public int hashCode() {
        return id().hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof BlockType blockType && id().equals(blockType.id());
    }
}
