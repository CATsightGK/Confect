package io.github.catsightgk.confect.event;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.entity.BasicCandyZombieEntity;
import io.github.catsightgk.confect.entity.CandyFishEntity;
import io.github.catsightgk.confect.entity.CottonCandySheepEntity;
import io.github.catsightgk.confect.entity.EasterChickenEntity;
import io.github.catsightgk.confect.entity.GummyBearEntity;
import io.github.catsightgk.confect.entity.GummyMouseEntity;
import io.github.catsightgk.confect.entity.NessieEntity;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.world.CCDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements.Type;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation;
import net.minecraftforge.event.entity.living.MobSpawnEvent.FinalizeSpawn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.ForgeRegistries;

@EventBusSubscriber(modid = Confect.MODID, bus = Bus.FORGE)
public final class CCSpawnRuleEvents {
    private CCSpawnRuleEvents() {}

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawn event) {
        if (event.getSpawnType() != null) {
            if (isDungeonLevel(event.getLevel().getLevel())
                    && isNaturalWorldSpawn(event.getSpawnType())) {
                event.setSpawnCancelled(true);
            } else {
                if (isNaturalWorldSpawn(event.getSpawnType())) {
                    if (isCandyWorld(event.getLevel().getLevel())) {
                        if (!canNaturalCandyMobSpawn(event)) {
                            event.setSpawnCancelled(true);
                        }

                        return;
                    }

                    ResourceLocation id =
                            ForgeRegistries.ENTITY_TYPES.getKey(event.getEntity().getType());
                    if (id != null && Confect.MODID.equals(id.getNamespace())) {
                        event.setSpawnCancelled(true);
                    }
                }
            }
        }
    }

    private static boolean canNaturalCandyMobSpawn(FinalizeSpawn event) {
        EntityType<?> type = event.getEntity().getType();
        if (type != CCEntityTypes.CANDY_PIG.get()
                && type != CCEntityTypes.WAFFLE_SHEEP.get()
                && type != CCEntityTypes.SUGUARD.get()
                && type != CCEntityTypes.PINGOUIN.get()
                && type != CCEntityTypes.GUMMY_BUNNY.get()
                && type != CCEntityTypes.CANDY_WOLF.get()
                && type != CCEntityTypes.COTTON_CANDY_SHEEP.get()
                && type != CCEntityTypes.EASTER_CHICKEN.get()
                && type != CCEntityTypes.GUMMY_MOUSE.get()
                && type != CCEntityTypes.GUMMY_BEAR.get()
                && type != CCEntityTypes.JELLY_QUEEN.get()
                && type != CCEntityTypes.CARAMEL_BEE.get()
                && type != CCEntityTypes.BOSS_BEETLE.get()
                && type != CCEntityTypes.CANDY_CREEPER.get()
                && type != CCEntityTypes.COTTON_CANDY_SPIDER.get()
                && type != CCEntityTypes.MAGE_SUGUARD.get()
                && type != CCEntityTypes.CANDY_FISH.get()
                && type != CCEntityTypes.NESSIE.get()) {
            return false;
        } else {
            ResourceLocation biomeId =
                    event.getLevel()
                            .getBiome(event.getEntity().blockPosition())
                            .unwrapKey()
                            .map(key -> key.location())
                            .orElse(null);
            if (biomeId != null && Confect.MODID.equals(biomeId.getNamespace())) {
                String path = biomeId.getPath();
                if (type == CCEntityTypes.SUGUARD.get()) {
                    if (event.getEntity() instanceof BasicCandyZombieEntity suguard) {
                        suguard.setChocolateForestSuguard("chocolate_forest".equals(path));
                    }

                    if (!"sugar_enchanted_forest".equals(path) && !"caramel_forest".equals(path)) {
                        int brightness =
                                event.getLevel()
                                        .getLevel()
                                        .getMaxLocalRawBrightness(
                                                event.getEntity().blockPosition());

                        return switch (path) {
                            case "sugar_plains",
                                            "hard_candy_plains",
                                            "sugar_forest",
                                            "sugar_cold_forest",
                                            "sugar_mountains",
                                            "ice_cream_plains",
                                            "ice_cream_sky_mountains",
                                            "sugar_hell_mountains",
                                            "cotton_candy_plains",
                                            "chocolate_forest",
                                            "gummy_swamp",
                                            "sugar_oceans",
                                            "sugar_river",
                                            "confect_dungeon" ->
                                    brightness <= 7;
                            default -> false;
                        };
                    } else {
                        return true;
                    }
                } else if (type == CCEntityTypes.MAGE_SUGUARD.get()) {
                    int brightness =
                            event.getLevel()
                                    .getLevel()
                                    .getMaxLocalRawBrightness(event.getEntity().blockPosition());
                    return "sugar_enchanted_forest".equals(path) && brightness <= 7;
                } else if (type == CCEntityTypes.CANDY_CREEPER.get()
                        || type == CCEntityTypes.COTTON_CANDY_SPIDER.get()) {
                    int brightness =
                            event.getLevel()
                                    .getLevel()
                                    .getMaxLocalRawBrightness(event.getEntity().blockPosition());
                    return brightness <= 7;
                } else if (type == CCEntityTypes.CARAMEL_BEE.get()) {
                    if ("gummy_swamp".equals(path)) {
                        return false;
                    } else {
                        int brightness =
                                event.getLevel()
                                        .getLevel()
                                        .getMaxLocalRawBrightness(
                                                event.getEntity().blockPosition());
                        return brightness <= 7;
                    }
                } else if (type == CCEntityTypes.CANDY_FISH.get()) {
                    return "sugar_oceans".equals(path) || "sugar_river".equals(path);
                } else if (type == CCEntityTypes.NESSIE.get()) {
                    return "sugar_oceans".equals(path);
                } else if (type == CCEntityTypes.BOSS_BEETLE.get()) {
                    return event.getSpawnType() == MobSpawnType.STRUCTURE;
                } else if (type == CCEntityTypes.PINGOUIN.get()) {
                    return "ice_cream_plains".equals(path)
                            || "ice_cream_sky_mountains".equals(path);
                } else if (type == CCEntityTypes.COTTON_CANDY_SHEEP.get()) {
                    return isCottonCandySheepBiome(path);
                } else if (type == CCEntityTypes.EASTER_CHICKEN.get()) {
                    return "chocolate_forest".equals(path);
                } else if (type == CCEntityTypes.GUMMY_MOUSE.get()
                        || type == CCEntityTypes.GUMMY_BEAR.get()) {
                    return "gummy_swamp".equals(path);
                } else if (type == CCEntityTypes.CANDY_WOLF.get()) {
                    return "caramel_forest".equals(path) || "sugar_cold_forest".equals(path);
                } else if (type == CCEntityTypes.JELLY_QUEEN.get()) {
                    return event.getSpawnType() == MobSpawnType.CHUNK_GENERATION;
                } else if (type == CCEntityTypes.CANDY_PIG.get()) {
                    return isCandyPigBiome(path);
                } else if (type == CCEntityTypes.GUMMY_BUNNY.get()) {
                    return isGummyBunnyBiome(path);
                } else if (type == CCEntityTypes.WAFFLE_SHEEP.get()) {
                    return isWaffleSheepBiome(path);
                } else {
                    return switch (path) {
                        case "sugar_plains",
                                        "hard_candy_plains",
                                        "sugar_forest",
                                        "sugar_cold_forest",
                                        "sugar_enchanted_forest",
                                        "sugar_mountains",
                                        "ice_cream_plains",
                                        "ice_cream_sky_mountains",
                                        "caramel_forest" ->
                                true;
                        default -> false;
                    };
                }
            } else {
                return false;
            }
        }
    }

    private static boolean isCandyPigBiome(String path) {
        return switch (path) {
            case "sugar_plains",
                            "hard_candy_plains",
                            "sugar_forest",
                            "sugar_cold_forest",
                            "sugar_enchanted_forest",
                            "sugar_mountains",
                            "caramel_forest" ->
                    true;
            default -> false;
        };
    }

    private static boolean isCottonCandySheepBiome(String path) {
        return switch (path) {
            case "cotton_candy_plains",
                            "sugar_plains",
                            "hard_candy_plains",
                            "sugar_forest",
                            "sugar_cold_forest",
                            "sugar_enchanted_forest",
                            "sugar_mountains",
                            "sugar_hell_mountains",
                            "ice_cream_plains",
                            "ice_cream_sky_mountains",
                            "caramel_forest",
                            "chocolate_forest",
                            "gummy_swamp" ->
                    true;
            default -> false;
        };
    }

    private static boolean isGummyBunnyBiome(String path) {
        return switch (path) {
            case "sugar_plains",
                            "hard_candy_plains",
                            "sugar_forest",
                            "sugar_cold_forest",
                            "sugar_enchanted_forest",
                            "sugar_mountains",
                            "caramel_forest",
                            "chocolate_forest",
                            "gummy_swamp" ->
                    true;
            default -> false;
        };
    }

    private static boolean isWaffleSheepBiome(String path) {
        return switch (path) {
            case "sugar_plains", "hard_candy_plains", "sugar_cold_forest", "sugar_mountains" ->
                    true;
            default -> false;
        };
    }

    private static boolean isNaturalWorldSpawn(MobSpawnType spawnType) {
        return spawnType == MobSpawnType.NATURAL
                || spawnType == MobSpawnType.CHUNK_GENERATION
                || spawnType == MobSpawnType.PATROL
                || spawnType == MobSpawnType.REINFORCEMENT
                || spawnType == MobSpawnType.STRUCTURE;
    }

    private static boolean isDungeonLevel(Level level) {
        return CCDimensions.isDungeon(level);
    }

    private static boolean isCandyWorld(Level level) {
        return CCDimensions.isCandyWorld(level);
    }

    private static boolean canSpawnOnCandySurface(
            EntityType<? extends Mob> type,
            LevelAccessor level,
            MobSpawnType reason,
            BlockPos pos,
            RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        if (isCandyLeafSurface(below)) {
            return false;
        } else if (!isCandySpawnSurface(below)) {
            return below.isValidSpawn(level, pos.below(), type);
        } else {
            BlockState state = level.getBlockState(pos);
            BlockState above = level.getBlockState(pos.above());
            return state.getCollisionShape(level, pos).isEmpty()
                    && above.getCollisionShape(level, pos.above()).isEmpty()
                    && level.getFluidState(pos).isEmpty()
                    && level.getFluidState(pos.above()).isEmpty();
        }
    }

    private static boolean canHostileCandyMobSpawn(
            EntityType<? extends Mob> type,
            LevelAccessor level,
            MobSpawnType reason,
            BlockPos pos,
            RandomSource random) {
        return level.getLevelData().getDifficulty() != Difficulty.PEACEFUL
                && level.getMaxLocalRawBrightness(pos) <= 7
                && canSpawnOnCandySurface(type, level, reason, pos, random);
    }

    private static boolean canCaramelBeeSpawn(
            EntityType<? extends Mob> type,
            LevelAccessor level,
            MobSpawnType reason,
            BlockPos pos,
            RandomSource random) {
        return level.getLevelData().getDifficulty() != Difficulty.PEACEFUL
                && level.getBlockState(pos).isAir()
                && !level.getFluidState(pos).is(FluidTags.WATER);
    }

    private static boolean canNessieSpawn(
            EntityType<? extends Mob> type,
            LevelAccessor level,
            MobSpawnType reason,
            BlockPos pos,
            RandomSource random) {
        if (pos.getY() <= 45 || pos.getY() >= 63 || !level.getFluidState(pos).is(FluidTags.WATER)) {
            return false;
        } else if (level instanceof ServerLevel serverLevel) {
            int nearby =
                    serverLevel
                            .getEntitiesOfClass(NessieEntity.class, new AABB(pos).inflate(32.0))
                            .size();
            return nearby <= 2;
        } else {
            return true;
        }
    }

    private static boolean isCandySpawnSurface(BlockState state) {
        return state.is((Block) CCBlocks.PUDDING.get())
                || state.is((Block) CCBlocks.FLOUR.get())
                || state.is((Block) CCBlocks.CANDY_GRASS_BLOCK.get())
                || state.is((Block) CCBlocks.DARK_CANDY_GRASS_BLOCK.get())
                || state.is((Block) CCBlocks.SUGAR_SAND.get())
                || state.is((Block) CCBlocks.CRYSTALLIZED_SUGAR.get())
                || state.is((Block) CCBlocks.CHOCOLATE_COVERED_WHITE_BROWNIE.get())
                || isGummySpawnSurface(state)
                || state.is((Block) CCBlocks.ICE_CREAM.get())
                || state.is((Block) CCBlocks.STRAWBERRY_ICE_CREAM.get())
                || state.is((Block) CCBlocks.MINT_ICE_CREAM.get())
                || state.is((Block) CCBlocks.BLUEBERRY_ICE_CREAM.get())
                || state.is((Block) CCBlocks.CHOCOLATE_ICE_CREAM.get())
                || state.is((Block) CCBlocks.BANANA_ICE_CREAM.get())
                || state.is((Block) CCBlocks.MARSHMALLOW_PLANKS.get())
                || state.is((Block) CCBlocks.MARSHMALLOW_LOG.get())
                || state.is((Block) CCBlocks.MARSHMALLOW_LOG_DARK.get())
                || state.is((Block) CCBlocks.MARSHMALLOW_LOG_LIGHT.get());
    }

    private static boolean isGummySpawnSurface(BlockState state) {
        return state.is((Block) CCBlocks.RED_GUMMY_BLOCK.get())
                || state.is((Block) CCBlocks.ORANGE_GUMMY_BLOCK.get())
                || state.is((Block) CCBlocks.YELLOW_GUMMY_BLOCK.get())
                || state.is((Block) CCBlocks.WHITE_GUMMY_BLOCK.get())
                || state.is((Block) CCBlocks.GREEN_GUMMY_BLOCK.get())
                || state.is((Block) CCBlocks.RED_HARDENED_GUMMY_BLOCK.get())
                || state.is((Block) CCBlocks.ORANGE_HARDENED_GUMMY_BLOCK.get())
                || state.is((Block) CCBlocks.YELLOW_HARDENED_GUMMY_BLOCK.get())
                || state.is((Block) CCBlocks.WHITE_HARDENED_GUMMY_BLOCK.get())
                || state.is((Block) CCBlocks.GREEN_HARDENED_GUMMY_BLOCK.get())
                || state.is((Block) CCBlocks.RED_GUMMY_WORM_BLOCK.get())
                || state.is((Block) CCBlocks.ORANGE_GUMMY_WORM_BLOCK.get())
                || state.is((Block) CCBlocks.YELLOW_GUMMY_WORM_BLOCK.get())
                || state.is((Block) CCBlocks.WHITE_GUMMY_WORM_BLOCK.get())
                || state.is((Block) CCBlocks.GREEN_GUMMY_WORM_BLOCK.get());
    }

    private static boolean isCandyLeafSurface(BlockState state) {
        return state.is((Block) CCBlocks.CANDY_LEAVES.get())
                || state.is((Block) CCBlocks.CANDY_LEAVES_DARK.get())
                || state.is((Block) CCBlocks.CANDY_LEAVES_LIGHT.get())
                || state.is((Block) CCBlocks.CANDY_LEAVES_CHERRY.get())
                || state.is((Block) CCBlocks.CANDY_LEAVES_ENCHANT.get())
                || state.is((Block) CCBlocks.MILK_CHOCOLATE_LEAVES.get())
                || state.is((Block) CCBlocks.WHITE_CHOCOLATE_LEAVES.get())
                || state.is((Block) CCBlocks.DARK_CHOCOLATE_LEAVES.get())
                || state.is((Block) CCBlocks.COTTON_CANDY_BLOCK.get());
    }

    @EventBusSubscriber(modid = Confect.MODID, bus = Bus.MOD)
    public static final class ModEvents {
        private ModEvents() {}

        @SubscribeEvent
        public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
            event.register(
                    CCEntityTypes.CANDY_PIG.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canSpawnOnCandySurface,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.WAFFLE_SHEEP.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canSpawnOnCandySurface,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.CANDY_WOLF.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canSpawnOnCandySurface,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.GUMMY_BUNNY.get(),
                    Type.NO_RESTRICTIONS,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canSpawnOnCandySurface,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.COTTON_CANDY_SHEEP.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CottonCandySheepEntity::canSpawn,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.EASTER_CHICKEN.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    EasterChickenEntity::canSpawn,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.GUMMY_MOUSE.get(),
                    Type.NO_RESTRICTIONS,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    GummyMouseEntity::canSpawn,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.GUMMY_BEAR.get(),
                    Type.NO_RESTRICTIONS,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    GummyBearEntity::canSpawn,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.PINGOUIN.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canSpawnOnCandySurface,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.SUGUARD.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canSpawnOnCandySurface,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.MAGE_SUGUARD.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canHostileCandyMobSpawn,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.CANDY_CREEPER.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canSpawnOnCandySurface,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.COTTON_CANDY_SPIDER.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canSpawnOnCandySurface,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.JELLY_QUEEN.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canSpawnOnCandySurface,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.NOUGAT_GOLEM.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canSpawnOnCandySurface,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.BEETLE.get(),
                    Type.ON_GROUND,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canSpawnOnCandySurface,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.CARAMEL_BEE.get(),
                    Type.NO_RESTRICTIONS,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canCaramelBeeSpawn,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.CANDY_FISH.get(),
                    Type.IN_WATER,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CandyFishEntity::canSpawn,
                    Operation.REPLACE);
            event.register(
                    CCEntityTypes.NESSIE.get(),
                    Type.IN_WATER,
                    Types.MOTION_BLOCKING_NO_LEAVES,
                    CCSpawnRuleEvents::canNessieSpawn,
                    Operation.REPLACE);
        }
    }
}
