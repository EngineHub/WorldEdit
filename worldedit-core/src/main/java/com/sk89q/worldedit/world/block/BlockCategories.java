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

/**
 * Stores a list of common {@link BlockCategory BlockCategories}.
 *
 * @see BlockCategory
 */
@SuppressWarnings("unused")
public final class BlockCategories {
    public static final BlockCategory ACACIA_LOGS = get("minecraft:acacia_logs");
    public static final BlockCategory AIR = get("minecraft:air");
    public static final BlockCategory ALL_HANGING_SIGNS = get("minecraft:all_hanging_signs");
    public static final BlockCategory ALL_SIGNS = get("minecraft:all_signs");
    public static final BlockCategory ANCIENT_CITY_REPLACEABLE = get("minecraft:ancient_city_replaceable");
    public static final BlockCategory ANIMALS_SPAWNABLE_ON = get("minecraft:animals_spawnable_on");
    public static final BlockCategory ANVIL = get("minecraft:anvil");
    public static final BlockCategory ARMADILLO_SPAWNABLE_ON = get("minecraft:armadillo_spawnable_on");
    public static final BlockCategory AXOLOTLS_SPAWNABLE_ON = get("minecraft:axolotls_spawnable_on");
    public static final BlockCategory AZALEA_GROWS_ON = get("minecraft:azalea_grows_on");
    public static final BlockCategory AZALEA_ROOT_REPLACEABLE = get("minecraft:azalea_root_replaceable");
    public static final BlockCategory BADLANDS_TERRACOTTA = get("minecraft:badlands_terracotta");
    public static final BlockCategory BAMBOO_BLOCKS = get("minecraft:bamboo_blocks");
    @Deprecated public static final BlockCategory BAMBOO_PLANTABLE_ON = get("minecraft:bamboo_plantable_on");
    public static final BlockCategory BANNERS = get("minecraft:banners");
    public static final BlockCategory BARS = get("minecraft:bars");
    public static final BlockCategory BASE_STONE_NETHER = get("minecraft:base_stone_nether");
    public static final BlockCategory BASE_STONE_OVERWORLD = get("minecraft:base_stone_overworld");
    public static final BlockCategory BATS_SPAWNABLE_ON = get("minecraft:bats_spawnable_on");
    public static final BlockCategory BEACON_BASE_BLOCKS = get("minecraft:beacon_base_blocks");
    public static final BlockCategory BEDS = get("minecraft:beds");
    public static final BlockCategory BEE_ATTRACTIVE = get("minecraft:bee_attractive");
    public static final BlockCategory BEE_GROWABLES = get("minecraft:bee_growables");
    public static final BlockCategory BEEHIVES = get("minecraft:beehives");
    public static final BlockCategory BENEATH_BAMBOO_PODZOL_REPLACEABLE = get("minecraft:beneath_bamboo_podzol_replaceable");
    public static final BlockCategory BENEATH_TREE_PODZOL_REPLACEABLE = get("minecraft:beneath_tree_podzol_replaceable");
    @Deprecated public static final BlockCategory BIG_DRIPLEAF_PLACEABLE = get("minecraft:big_dripleaf_placeable");
    public static final BlockCategory BIRCH_LOGS = get("minecraft:birch_logs");
    public static final BlockCategory BLOCKS_DOLPHIN_JUMP = get("minecraft:blocks_dolphin_jump");
    public static final BlockCategory BLOCKS_FLUID_FLOW = get("minecraft:blocks_fluid_flow");
    public static final BlockCategory BLOCKS_LAVA_FIRE_SPREAD = get("minecraft:blocks_lava_fire_spread");
    public static final BlockCategory BLOCKS_MOTION = get("minecraft:blocks_motion");
    public static final BlockCategory BLOCKS_MOTION_IN_HEIGHTMAP = get("minecraft:blocks_motion_in_heightmap");
    public static final BlockCategory BLOCKS_MOTION_IN_HEIGHTMAP_NO_LEAVES = get("minecraft:blocks_motion_in_heightmap_no_leaves");
    public static final BlockCategory BLOCKS_MOTION_NO_LEAVES = get("minecraft:blocks_motion_no_leaves");
    public static final BlockCategory BLOCKS_WIND_CHARGE_EXPLOSIONS = get("minecraft:blocks_wind_charge_explosions");
    public static final BlockCategory BUTTONS = get("minecraft:buttons");
    public static final BlockCategory CAMEL_SAND_STEP_SOUND_BLOCKS = get("minecraft:camel_sand_step_sound_blocks");
    public static final BlockCategory CAMELS_SPAWNABLE_ON = get("minecraft:camels_spawnable_on");
    public static final BlockCategory CAMPFIRES = get("minecraft:campfires");
    public static final BlockCategory CAN_GLIDE_THROUGH = get("minecraft:can_glide_through");
    public static final BlockCategory CANDLE_CAKES = get("minecraft:candle_cakes");
    public static final BlockCategory CANDLES = get("minecraft:candles");
    public static final BlockCategory CANNOT_PLACE_BASALT_PILLAR_ON = get("minecraft:cannot_place_basalt_pillar_on");
    public static final BlockCategory CANNOT_REPLACE_BELOW_TREE_TRUNK = get("minecraft:cannot_replace_below_tree_trunk");
    public static final BlockCategory CANNOT_SUPPORT_KELP = get("minecraft:cannot_support_kelp");
    public static final BlockCategory CANNOT_SUPPORT_SEAGRASS = get("minecraft:cannot_support_seagrass");
    public static final BlockCategory CANNOT_SUPPORT_SNOW_LAYER = get("minecraft:cannot_support_snow_layer");
    @Deprecated public static final BlockCategory CARPETS = get("minecraft:carpets");
    public static final BlockCategory CAT_DOES_NOT_TELEPORT_TO = get("minecraft:cat_does_not_teleport_to");
    public static final BlockCategory CATS_CAN_LIE_ON = get("minecraft:cats_can_lie_on");
    public static final BlockCategory CATS_CAN_SIT_ON = get("minecraft:cats_can_sit_on");
    public static final BlockCategory CAULDRONS = get("minecraft:cauldrons");
    public static final BlockCategory CAUSES_CONTINUOUS_GEYSER_ERUPTIONS = get("minecraft:causes_continuous_geyser_eruptions");
    public static final BlockCategory CAUSES_PERIODIC_GEYSER_ERUPTIONS = get("minecraft:causes_periodic_geyser_eruptions");
    public static final BlockCategory CAUSES_SUFFOCATION = get("minecraft:causes_suffocation");
    public static final BlockCategory CAVE_VINES = get("minecraft:cave_vines");
    public static final BlockCategory CEILING_HANGING_SIGNS = get("minecraft:ceiling_hanging_signs");
    public static final BlockCategory CHAINS = get("minecraft:chains");
    public static final BlockCategory CHERRY_LOGS = get("minecraft:cherry_logs");
    public static final BlockCategory CLIMBABLE = get("minecraft:climbable");
    public static final BlockCategory COAL_ORES = get("minecraft:coal_ores");
    public static final BlockCategory COMBINATION_STEP_SOUND_BLOCKS = get("minecraft:combination_step_sound_blocks");
    public static final BlockCategory COMPLETES_FIND_TREE_TUTORIAL = get("minecraft:completes_find_tree_tutorial");
    public static final BlockCategory CONCRETE = get("minecraft:concrete");
    @Deprecated public static final BlockCategory CONCRETE_POWDER = get("minecraft:concrete_powder");
    public static final BlockCategory CONCRETE_POWDERS = get("minecraft:concrete_powders");
    public static final BlockCategory CONCRETE_SLABS = get("minecraft:concrete_slabs");
    public static final BlockCategory CONCRETE_STAIRS = get("minecraft:concrete_stairs");
    public static final BlockCategory CONDUIT_EFFECT_BLOCK = get("minecraft:conduit_effect_block");
    @Deprecated public static final BlockCategory CONVERTABLE_TO_MUD = get("minecraft:convertable_to_mud");
    public static final BlockCategory CONVERTIBLE_TO_MUD = get("minecraft:convertible_to_mud");
    public static final BlockCategory COPPER = get("minecraft:copper");
    public static final BlockCategory COPPER_CHESTS = get("minecraft:copper_chests");
    public static final BlockCategory COPPER_GOLEM_STATUES = get("minecraft:copper_golem_statues");
    public static final BlockCategory COPPER_ORES = get("minecraft:copper_ores");
    public static final BlockCategory CORAL_BLOCKS = get("minecraft:coral_blocks");
    public static final BlockCategory CORAL_PLANTS = get("minecraft:coral_plants");
    public static final BlockCategory CORALS = get("minecraft:corals");
    public static final BlockCategory CRIMSON_STEMS = get("minecraft:crimson_stems");
    public static final BlockCategory CROPS = get("minecraft:crops");
    public static final BlockCategory CRYSTAL_SOUND_BLOCKS = get("minecraft:crystal_sound_blocks");
    public static final BlockCategory CUSHION_USES_COLLISION_SHAPE = get("minecraft:cushion_uses_collision_shape");
    public static final BlockCategory DAMPENS_VIBRATIONS = get("minecraft:dampens_vibrations");
    public static final BlockCategory DANGEROUS_FOR_TELEPORTATION = get("minecraft:dangerous_for_teleportation");
    public static final BlockCategory DARK_OAK_LOGS = get("minecraft:dark_oak_logs");
    @Deprecated public static final BlockCategory DEAD_BUSH_MAY_PLACE_ON = get("minecraft:dead_bush_may_place_on");
    public static final BlockCategory DEEPSLATE_ORE_REPLACEABLES = get("minecraft:deepslate_ore_replaceables");
    public static final BlockCategory DEFAULT_IMMUNE_TO = get("minecraft:default_immune_to");
    public static final BlockCategory DIAMOND_ORES = get("minecraft:diamond_ores");
    public static final BlockCategory DIRT = get("minecraft:dirt");
    @Deprecated public static final BlockCategory DIRT_LIKE = get("minecraft:dirt_like");
    public static final BlockCategory DOES_NOT_BLOCK_HOPPERS = get("minecraft:does_not_block_hoppers");
    public static final BlockCategory DOORS = get("minecraft:doors");
    public static final BlockCategory DRAGON_IMMUNE = get("minecraft:dragon_immune");
    public static final BlockCategory DRAGON_TRANSPARENT = get("minecraft:dragon_transparent");
    public static final BlockCategory DRIPSTONE_REPLACEABLE_BLOCKS = get("minecraft:dripstone_replaceable_blocks");
    @Deprecated public static final BlockCategory DRY_VEGETATION_MAY_PLACE_ON = get("minecraft:dry_vegetation_may_place_on");
    public static final BlockCategory EDIBLE_FOR_SHEEP = get("minecraft:edible_for_sheep");
    public static final BlockCategory EMERALD_ORES = get("minecraft:emerald_ores");
    public static final BlockCategory ENABLES_BUBBLE_COLUMN_DRAG_DOWN = get("minecraft:enables_bubble_column_drag_down");
    public static final BlockCategory ENABLES_BUBBLE_COLUMN_PUSH_UP = get("minecraft:enables_bubble_column_push_up");
    public static final BlockCategory ENCHANTMENT_POWER_PROVIDER = get("minecraft:enchantment_power_provider");
    public static final BlockCategory ENCHANTMENT_POWER_TRANSMITTER = get("minecraft:enchantment_power_transmitter");
    public static final BlockCategory ENDERMAN_DOES_NOT_TELEPORT_TO = get("minecraft:enderman_does_not_teleport_to");
    public static final BlockCategory ENDERMAN_HOLDABLE = get("minecraft:enderman_holdable");
    public static final BlockCategory ENTITIES_CAN_TELEPORT_TO = get("minecraft:entities_can_teleport_to");
    public static final BlockCategory FACE_OCCLUDING_ICE_BLOCKS = get("minecraft:face_occluding_ice_blocks");
    public static final BlockCategory FALL_DAMAGE_RESETTING = get("minecraft:fall_damage_resetting");
    public static final BlockCategory FEATURES_CANNOT_REPLACE = get("minecraft:features_cannot_replace");
    public static final BlockCategory FENCE_GATES = get("minecraft:fence_gates");
    public static final BlockCategory FENCES = get("minecraft:fences");
    public static final BlockCategory FIRE = get("minecraft:fire");
    public static final BlockCategory FLOWER_POTS = get("minecraft:flower_pots");
    public static final BlockCategory FLOWERS = get("minecraft:flowers");
    public static final BlockCategory FOREST_ROCK_CAN_PLACE_ON = get("minecraft:forest_rock_can_place_on");
    public static final BlockCategory FOX_IMMUNE_TO = get("minecraft:fox_immune_to");
    public static final BlockCategory FOXES_SPAWNABLE_ON = get("minecraft:foxes_spawnable_on");
    public static final BlockCategory FROG_PREFER_JUMP_TO = get("minecraft:frog_prefer_jump_to");
    public static final BlockCategory FROGS_SPAWNABLE_ON = get("minecraft:frogs_spawnable_on");
    public static final BlockCategory GEODE_INVALID_BLOCKS = get("minecraft:geode_invalid_blocks");
    public static final BlockCategory GLAZED_TERRACOTTA = get("minecraft:glazed_terracotta");
    public static final BlockCategory GOATS_SPAWNABLE_ON = get("minecraft:goats_spawnable_on");
    public static final BlockCategory GOLD_ORES = get("minecraft:gold_ores");
    public static final BlockCategory GRASS_BLOCKS = get("minecraft:grass_blocks");
    public static final BlockCategory GROWS_CROPS = get("minecraft:grows_crops");
    public static final BlockCategory GUARDED_BY_PIGLINS = get("minecraft:guarded_by_piglins");
    public static final BlockCategory HAPPY_GHAST_AVOIDS = get("minecraft:happy_ghast_avoids");
    public static final BlockCategory HEIGHT_SPECIFIC_ORE_REPLACEABLES = get("minecraft:height_specific_ore_replaceables");
    public static final BlockCategory HOGLIN_REPELLENTS = get("minecraft:hoglin_repellents");
    public static final BlockCategory HUGE_BROWN_MUSHROOM_CAN_PLACE_ON = get("minecraft:huge_brown_mushroom_can_place_on");
    public static final BlockCategory HUGE_RED_MUSHROOM_CAN_PLACE_ON = get("minecraft:huge_red_mushroom_can_place_on");
    public static final BlockCategory ICE = get("minecraft:ice");
    public static final BlockCategory ICE_CAVE_ORE_REPLACEABLES = get("minecraft:ice_cave_ore_replaceables");
    public static final BlockCategory ICE_CREVASSE_REPLACEABLES = get("minecraft:ice_crevasse_replaceables");
    public static final BlockCategory ICE_MELTS_WHEN_DESTROYED_ABOVE = get("minecraft:ice_melts_when_destroyed_above");
    public static final BlockCategory ICE_SPIKE_REPLACEABLE = get("minecraft:ice_spike_replaceable");
    public static final BlockCategory IMPERMEABLE = get("minecraft:impermeable");
    public static final BlockCategory INCORRECT_FOR_COPPER_TOOL = get("minecraft:incorrect_for_copper_tool");
    public static final BlockCategory INCORRECT_FOR_DIAMOND_TOOL = get("minecraft:incorrect_for_diamond_tool");
    public static final BlockCategory INCORRECT_FOR_GOLD_TOOL = get("minecraft:incorrect_for_gold_tool");
    public static final BlockCategory INCORRECT_FOR_IRON_TOOL = get("minecraft:incorrect_for_iron_tool");
    public static final BlockCategory INCORRECT_FOR_NETHERITE_TOOL = get("minecraft:incorrect_for_netherite_tool");
    public static final BlockCategory INCORRECT_FOR_STONE_TOOL = get("minecraft:incorrect_for_stone_tool");
    public static final BlockCategory INCORRECT_FOR_WOODEN_TOOL = get("minecraft:incorrect_for_wooden_tool");
    public static final BlockCategory INFINIBURN_END = get("minecraft:infiniburn_end");
    public static final BlockCategory INFINIBURN_NETHER = get("minecraft:infiniburn_nether");
    public static final BlockCategory INFINIBURN_OVERWORLD = get("minecraft:infiniburn_overworld");
    public static final BlockCategory INSIDE_STEP_SOUND_BLOCKS = get("minecraft:inside_step_sound_blocks");
    public static final BlockCategory INVALID_SPAWN_INSIDE = get("minecraft:invalid_spawn_inside");
    public static final BlockCategory IRON_ORES = get("minecraft:iron_ores");
    public static final BlockCategory JUKEBOX_CONTAINERS = get("minecraft:jukebox_containers");
    public static final BlockCategory JUNGLE_LOGS = get("minecraft:jungle_logs");
    public static final BlockCategory LANTERNS = get("minecraft:lanterns");
    public static final BlockCategory LAPIS_ORES = get("minecraft:lapis_ores");
    public static final BlockCategory LARGE_ICICLE_REPLACEABLE = get("minecraft:large_icicle_replaceable");
    public static final BlockCategory LAVA_POOL_STONE_CANNOT_REPLACE = get("minecraft:lava_pool_stone_cannot_replace");
    @Deprecated public static final BlockCategory LAVA_POOL_STONE_REPLACEABLES = get("minecraft:lava_pool_stone_replaceables");
    public static final BlockCategory LEAVES = get("minecraft:leaves");
    public static final BlockCategory LIGHTNING_RODS = get("minecraft:lightning_rods");
    public static final BlockCategory LOGS = get("minecraft:logs");
    public static final BlockCategory LOGS_THAT_BURN = get("minecraft:logs_that_burn");
    public static final BlockCategory LUSH_GROUND_REPLACEABLE = get("minecraft:lush_ground_replaceable");
    public static final BlockCategory MAINTAINS_FARMLAND = get("minecraft:maintains_farmland");
    public static final BlockCategory MANGROVE_LOGS = get("minecraft:mangrove_logs");
    public static final BlockCategory MANGROVE_LOGS_CAN_GROW_THROUGH = get("minecraft:mangrove_logs_can_grow_through");
    public static final BlockCategory MANGROVE_ROOTS_CAN_GROW_THROUGH = get("minecraft:mangrove_roots_can_grow_through");
    public static final BlockCategory MELTS_ICICLE_ABOVE = get("minecraft:melts_icicle_above");
    public static final BlockCategory MINEABLE_AXE = get("minecraft:mineable/axe");
    public static final BlockCategory MINEABLE_HOE = get("minecraft:mineable/hoe");
    public static final BlockCategory MINEABLE_PICKAXE = get("minecraft:mineable/pickaxe");
    public static final BlockCategory MINEABLE_SHOVEL = get("minecraft:mineable/shovel");
    public static final BlockCategory MOB_INTERACTABLE_DOORS = get("minecraft:mob_interactable_doors");
    public static final BlockCategory MOOSHROOMS_SPAWNABLE_ON = get("minecraft:mooshrooms_spawnable_on");
    public static final BlockCategory MOSS_BLOCKS = get("minecraft:moss_blocks");
    public static final BlockCategory MOSS_REPLACEABLE = get("minecraft:moss_replaceable");
    public static final BlockCategory MUD = get("minecraft:mud");
    @Deprecated public static final BlockCategory MUSHROOM_GROW_BLOCK = get("minecraft:mushroom_grow_block");
    public static final BlockCategory NEEDS_DIAMOND_TOOL = get("minecraft:needs_diamond_tool");
    public static final BlockCategory NEEDS_IRON_TOOL = get("minecraft:needs_iron_tool");
    public static final BlockCategory NEEDS_STONE_TOOL = get("minecraft:needs_stone_tool");
    @Deprecated public static final BlockCategory NETHER_CARVER_REPLACEABLES = get("minecraft:nether_carver_replaceables");
    public static final BlockCategory NETHER_PORTAL_FRAME = get("minecraft:nether_portal_frame");
    @Deprecated public static final BlockCategory NON_FLAMMABLE_WOOD = get("minecraft:non_flammable_wood");
    public static final BlockCategory NYLIUM = get("minecraft:nylium");
    public static final BlockCategory OAK_LOGS = get("minecraft:oak_logs");
    public static final BlockCategory OCCLUDES_VIBRATION_SIGNALS = get("minecraft:occludes_vibration_signals");
    public static final BlockCategory ORES = get("minecraft:ores");
    public static final BlockCategory OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT = get("minecraft:overrides_mushroom_light_requirement");
    @Deprecated public static final BlockCategory OVERWORLD_CARVER_REPLACEABLES = get("minecraft:overworld_carver_replaceables");
    public static final BlockCategory OVERWORLD_NATURAL_LOGS = get("minecraft:overworld_natural_logs");
    public static final BlockCategory PALE_OAK_LOGS = get("minecraft:pale_oak_logs");
    public static final BlockCategory PARROTS_SPAWNABLE_ON = get("minecraft:parrots_spawnable_on");
    public static final BlockCategory PATHFINDING_AVOID_IN_AIR = get("minecraft:pathfinding/avoid_in_air");
    public static final BlockCategory PATHFINDING_DAMAGE_CAUTIOUS = get("minecraft:pathfinding/damage_cautious");
    public static final BlockCategory PATHFINDING_DAMAGING = get("minecraft:pathfinding/damaging");
    public static final BlockCategory PATHFINDING_DROP_DOWN = get("minecraft:pathfinding/drop_down");
    public static final BlockCategory PATHFINDING_LEAVES = get("minecraft:pathfinding/leaves");
    public static final BlockCategory PATHFINDING_OPEN = get("minecraft:pathfinding/open");
    public static final BlockCategory PATHFINDING_POWDER_SNOW = get("minecraft:pathfinding/powder_snow");
    public static final BlockCategory PATHFINDING_RAILS = get("minecraft:pathfinding/rails");
    public static final BlockCategory PATHFINDING_STICKY = get("minecraft:pathfinding/sticky");
    public static final BlockCategory PIGLIN_REPELLENTS = get("minecraft:piglin_repellents");
    public static final BlockCategory PLANKS = get("minecraft:planks");
    @Deprecated public static final BlockCategory PLAYS_AMBIENT_DESERT_BLOCK_SOUNDS = get("minecraft:plays_ambient_desert_block_sounds");
    public static final BlockCategory POLAR_BEAR_IMMUNE_TO = get("minecraft:polar_bear_immune_to");
    public static final BlockCategory POLAR_BEARS_SPAWNABLE_ON_ALTERNATE = get("minecraft:polar_bears_spawnable_on_alternate");
    public static final BlockCategory POPLAR_LOGS = get("minecraft:poplar_logs");
    public static final BlockCategory PORTALS = get("minecraft:portals");
    public static final BlockCategory PRESSURE_PLATES = get("minecraft:pressure_plates");
    public static final BlockCategory PREVENT_MOB_SPAWNING_INSIDE = get("minecraft:prevent_mob_spawning_inside");
    public static final BlockCategory PREVENTS_NEARBY_LEAF_DECAY = get("minecraft:prevents_nearby_leaf_decay");
    public static final BlockCategory RABBITS_SPAWNABLE_ON = get("minecraft:rabbits_spawnable_on");
    public static final BlockCategory RAILS = get("minecraft:rails");
    public static final BlockCategory REDSTONE_ORES = get("minecraft:redstone_ores");
    public static final BlockCategory REPLACEABLE = get("minecraft:replaceable");
    public static final BlockCategory REPLACEABLE_BY_MUSHROOMS = get("minecraft:replaceable_by_mushrooms");
    public static final BlockCategory REPLACEABLE_BY_TREES = get("minecraft:replaceable_by_trees");
    @Deprecated public static final BlockCategory REPLACEABLE_PLANTS = get("minecraft:replaceable_plants");
    public static final BlockCategory REQUIRED_FOR_POPLAR_LEAF_AMBIENCE = get("minecraft:required_for_poplar_leaf_ambience");
    public static final BlockCategory SAND = get("minecraft:sand");
    public static final BlockCategory SAPLINGS = get("minecraft:saplings");
    public static final BlockCategory SCULK_GROWTH_INHIBITORS = get("minecraft:sculk_growth_inhibitors");
    public static final BlockCategory SCULK_REPLACEABLE = get("minecraft:sculk_replaceable");
    public static final BlockCategory SCULK_REPLACEABLE_WORLD_GEN = get("minecraft:sculk_replaceable_world_gen");
    public static final BlockCategory SHEARS_EXTREME_BREAKING_SPEED = get("minecraft:shears_extreme_breaking_speed");
    public static final BlockCategory SHEARS_MAJOR_BREAKING_SPEED = get("minecraft:shears_major_breaking_speed");
    public static final BlockCategory SHEARS_MINOR_BREAKING_SPEED = get("minecraft:shears_minor_breaking_speed");
    public static final BlockCategory SHULKER_BOXES = get("minecraft:shulker_boxes");
    public static final BlockCategory SHULKER_DOES_NOT_TELEPORT_TO = get("minecraft:shulker_does_not_teleport_to");
    public static final BlockCategory SIGNS = get("minecraft:signs");
    public static final BlockCategory SKULLS = get("minecraft:skulls");
    public static final BlockCategory SLABS = get("minecraft:slabs");
    @Deprecated public static final BlockCategory SMALL_DRIPLEAF_PLACEABLE = get("minecraft:small_dripleaf_placeable");
    public static final BlockCategory SMALL_FLOWERS = get("minecraft:small_flowers");
    public static final BlockCategory SMELTS_TO_GLASS = get("minecraft:smelts_to_glass");
    public static final BlockCategory SNAPS_GOAT_HORN = get("minecraft:snaps_goat_horn");
    public static final BlockCategory SNIFFER_DIGGABLE_BLOCK = get("minecraft:sniffer_diggable_block");
    public static final BlockCategory SNIFFER_EGG_HATCH_BOOST = get("minecraft:sniffer_egg_hatch_boost");
    public static final BlockCategory SNOW = get("minecraft:snow");
    public static final BlockCategory SNOW_GOLEM_IMMUNE_TO = get("minecraft:snow_golem_immune_to");
    @Deprecated public static final BlockCategory SNOW_LAYER_CAN_SURVIVE_ON = get("minecraft:snow_layer_can_survive_on");
    @Deprecated public static final BlockCategory SNOW_LAYER_CANNOT_SURVIVE_ON = get("minecraft:snow_layer_cannot_survive_on");
    public static final BlockCategory SOUL_FIRE_BASE_BLOCKS = get("minecraft:soul_fire_base_blocks");
    public static final BlockCategory SOUL_SPEED_BLOCKS = get("minecraft:soul_speed_blocks");
    public static final BlockCategory SPEEDS_UP_ZOMBIE_VILLAGER_CURING = get("minecraft:speeds_up_zombie_villager_curing");
    public static final BlockCategory SPELEOTHEMS = get("minecraft:speleothems");
    public static final BlockCategory SPRUCE_LOGS = get("minecraft:spruce_logs");
    public static final BlockCategory STAIRS = get("minecraft:stairs");
    public static final BlockCategory STANDING_SIGNS = get("minecraft:standing_signs");
    public static final BlockCategory STONE_BRICKS = get("minecraft:stone_bricks");
    public static final BlockCategory STONE_BUTTONS = get("minecraft:stone_buttons");
    public static final BlockCategory STONE_ORE_REPLACEABLES = get("minecraft:stone_ore_replaceables");
    public static final BlockCategory STONE_PRESSURE_PLATES = get("minecraft:stone_pressure_plates");
    public static final BlockCategory STRAY_IMMUNE_TO = get("minecraft:stray_immune_to");
    public static final BlockCategory STRIDER_WARM_BLOCKS = get("minecraft:strider_warm_blocks");
    public static final BlockCategory SUBSTRATE_OVERWORLD = get("minecraft:substrate_overworld");
    public static final BlockCategory SULFUR_SPIKE_REPLACEABLE_BLOCKS = get("minecraft:sulfur_spike_replaceable_blocks");
    public static final BlockCategory SUPPORT_OVERRIDE_CACTUS_FLOWER = get("minecraft:support_override_cactus_flower");
    public static final BlockCategory SUPPORT_OVERRIDE_SNOW_LAYER = get("minecraft:support_override_snow_layer");
    public static final BlockCategory SUPPORTS_AZALEA = get("minecraft:supports_azalea");
    public static final BlockCategory SUPPORTS_BAMBOO = get("minecraft:supports_bamboo");
    public static final BlockCategory SUPPORTS_BIG_DRIPLEAF = get("minecraft:supports_big_dripleaf");
    public static final BlockCategory SUPPORTS_CACTUS = get("minecraft:supports_cactus");
    public static final BlockCategory SUPPORTS_CHORUS_FLOWER = get("minecraft:supports_chorus_flower");
    public static final BlockCategory SUPPORTS_CHORUS_PLANT = get("minecraft:supports_chorus_plant");
    public static final BlockCategory SUPPORTS_COCOA = get("minecraft:supports_cocoa");
    public static final BlockCategory SUPPORTS_CRIMSON_FUNGUS = get("minecraft:supports_crimson_fungus");
    public static final BlockCategory SUPPORTS_CRIMSON_ROOTS = get("minecraft:supports_crimson_roots");
    public static final BlockCategory SUPPORTS_CROPS = get("minecraft:supports_crops");
    public static final BlockCategory SUPPORTS_DRY_VEGETATION = get("minecraft:supports_dry_vegetation");
    public static final BlockCategory SUPPORTS_FROGSPAWN = get("minecraft:supports_frogspawn");
    public static final BlockCategory SUPPORTS_HANGING_MANGROVE_PROPAGULE = get("minecraft:supports_hanging_mangrove_propagule");
    public static final BlockCategory SUPPORTS_LILY_PAD = get("minecraft:supports_lily_pad");
    public static final BlockCategory SUPPORTS_MANGROVE_PROPAGULE = get("minecraft:supports_mangrove_propagule");
    public static final BlockCategory SUPPORTS_MELON_STEM = get("minecraft:supports_melon_stem");
    public static final BlockCategory SUPPORTS_MELON_STEM_FRUIT = get("minecraft:supports_melon_stem_fruit");
    public static final BlockCategory SUPPORTS_NETHER_SPROUTS = get("minecraft:supports_nether_sprouts");
    public static final BlockCategory SUPPORTS_NETHER_WART = get("minecraft:supports_nether_wart");
    public static final BlockCategory SUPPORTS_PUMPKIN_STEM = get("minecraft:supports_pumpkin_stem");
    public static final BlockCategory SUPPORTS_PUMPKIN_STEM_FRUIT = get("minecraft:supports_pumpkin_stem_fruit");
    public static final BlockCategory SUPPORTS_SMALL_DRIPLEAF = get("minecraft:supports_small_dripleaf");
    public static final BlockCategory SUPPORTS_STEM_CROPS = get("minecraft:supports_stem_crops");
    public static final BlockCategory SUPPORTS_STEM_FRUIT = get("minecraft:supports_stem_fruit");
    public static final BlockCategory SUPPORTS_SUGAR_CANE = get("minecraft:supports_sugar_cane");
    public static final BlockCategory SUPPORTS_SUGAR_CANE_ADJACENTLY = get("minecraft:supports_sugar_cane_adjacently");
    public static final BlockCategory SUPPORTS_VEGETATION = get("minecraft:supports_vegetation");
    public static final BlockCategory SUPPORTS_WARPED_FUNGUS = get("minecraft:supports_warped_fungus");
    public static final BlockCategory SUPPORTS_WARPED_ROOTS = get("minecraft:supports_warped_roots");
    public static final BlockCategory SUPPORTS_WITHER_ROSE = get("minecraft:supports_wither_rose");
    public static final BlockCategory SUPPRESSES_BOUNCE = get("minecraft:suppresses_bounce");
    public static final BlockCategory SWORD_EFFICIENT = get("minecraft:sword_efficient");
    public static final BlockCategory SWORD_INSTANTLY_MINES = get("minecraft:sword_instantly_mines");
    @Deprecated public static final BlockCategory TALL_FLOWERS = get("minecraft:tall_flowers");
    public static final BlockCategory TERRACOTTA = get("minecraft:terracotta");
    public static final BlockCategory TRAIL_RUINS_REPLACEABLE = get("minecraft:trail_ruins_replaceable");
    public static final BlockCategory TRAPDOORS = get("minecraft:trapdoors");
    public static final BlockCategory TRIGGERS_AMBIENT_DESERT_DRY_VEGETATION_BLOCK_SOUNDS = get("minecraft:triggers_ambient_desert_dry_vegetation_block_sounds");
    public static final BlockCategory TRIGGERS_AMBIENT_DESERT_SAND_BLOCK_SOUNDS = get("minecraft:triggers_ambient_desert_sand_block_sounds");
    public static final BlockCategory TRIGGERS_AMBIENT_DRIED_GHAST_BLOCK_SOUNDS = get("minecraft:triggers_ambient_dried_ghast_block_sounds");
    public static final BlockCategory TRIGGERS_AMBIENT_ICE_BLOCK_SOUNDS = get("minecraft:triggers_ambient_ice_block_sounds");
    public static final BlockCategory TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS = get("minecraft:triggers_ambient_ice_crystal_sounds");
    public static final BlockCategory TURNS_INTO_DIRT_PATH = get("minecraft:turns_into_dirt_path");
    public static final BlockCategory TURNS_INTO_FARMLAND = get("minecraft:turns_into_farmland");
    public static final BlockCategory UNCARVABLE = get("minecraft:uncarvable");
    public static final BlockCategory UNDERWATER_BONEMEALS = get("minecraft:underwater_bonemeals");
    public static final BlockCategory UNSTABLE_BOTTOM_CENTER = get("minecraft:unstable_bottom_center");
    public static final BlockCategory VALID_SPAWN = get("minecraft:valid_spawn");
    public static final BlockCategory VIBRATION_RESONATORS = get("minecraft:vibration_resonators");
    public static final BlockCategory VILLAGER_BABIES_CAN_JUMP_ON_BED = get("minecraft:villager_babies_can_jump_on_bed");
    public static final BlockCategory VILLAGERS_CAN_SLEEP_ON_BED = get("minecraft:villagers_can_sleep_on_bed");
    public static final BlockCategory WALL_CORALS = get("minecraft:wall_corals");
    public static final BlockCategory WALL_HANGING_SIGNS = get("minecraft:wall_hanging_signs");
    public static final BlockCategory WALL_POST_OVERRIDE = get("minecraft:wall_post_override");
    public static final BlockCategory WALL_SIDE_SHAPE_OVERRIDE = get("minecraft:wall_side_shape_override");
    public static final BlockCategory WALL_SIGNS = get("minecraft:wall_signs");
    public static final BlockCategory WALLS = get("minecraft:walls");
    public static final BlockCategory WARPED_STEMS = get("minecraft:warped_stems");
    public static final BlockCategory WART_BLOCKS = get("minecraft:wart_blocks");
    public static final BlockCategory WASHED_AWAY_BY_FLUIDS = get("minecraft:washed_away_by_fluids");
    public static final BlockCategory WITHER_IMMUNE = get("minecraft:wither_immune");
    public static final BlockCategory WITHER_IMMUNE_TO = get("minecraft:wither_immune_to");
    public static final BlockCategory WITHER_SKELETON_IMMUNE_TO = get("minecraft:wither_skeleton_immune_to");
    public static final BlockCategory WITHER_SUMMON_BASE_BLOCKS = get("minecraft:wither_summon_base_blocks");
    public static final BlockCategory WOLVES_SPAWNABLE_ON = get("minecraft:wolves_spawnable_on");
    public static final BlockCategory WOODEN_BUTTONS = get("minecraft:wooden_buttons");
    public static final BlockCategory WOODEN_DOORS = get("minecraft:wooden_doors");
    public static final BlockCategory WOODEN_FENCES = get("minecraft:wooden_fences");
    public static final BlockCategory WOODEN_PRESSURE_PLATES = get("minecraft:wooden_pressure_plates");
    public static final BlockCategory WOODEN_SHELVES = get("minecraft:wooden_shelves");
    public static final BlockCategory WOODEN_SLABS = get("minecraft:wooden_slabs");
    public static final BlockCategory WOODEN_STAIRS = get("minecraft:wooden_stairs");
    public static final BlockCategory WOODEN_TRAPDOORS = get("minecraft:wooden_trapdoors");
    public static final BlockCategory WOOL = get("minecraft:wool");
    public static final BlockCategory WOOL_CARPETS = get("minecraft:wool_carpets");
    public static final BlockCategory WOOL_SLABS = get("minecraft:wool_slabs");
    public static final BlockCategory WOOL_STAIRS = get("minecraft:wool_stairs");

    private BlockCategories() {
    }

    /**
     * Gets the {@link BlockCategory} associated with the given id.
     */
    public static BlockCategory get(String id) {
        BlockCategory entry = BlockCategory.REGISTRY.get(id);
        if (entry == null) {
            return new BlockCategory(id);
        }
        return entry;
    }
}
