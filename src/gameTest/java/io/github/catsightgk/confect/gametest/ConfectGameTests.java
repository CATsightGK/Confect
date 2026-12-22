package io.github.catsightgk.confect.gametest;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.block.MintPlantBlock;
import io.github.catsightgk.confect.item.ForkItem;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.world.CCDimensions;
import io.github.catsightgk.confect.world.levelgen.CandyBiomeSource;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

@GameTestHolder(Confect.MODID)
@PrefixGameTestTemplate(false)
public final class ConfectGameTests {
    private ConfectGameTests() {}

    @GameTest(template = "empty")
    public static void mintSurvivalAndWaterRestoration(GameTestHelper helper) {
        BlockPos center = helper.absolutePos(new BlockPos(4, 2, 4));
        var level = helper.getLevel();
        BlockState mint = CCBlocks.MINT.get().defaultBlockState();
        level.setBlock(
                center.below(), CCBlocks.FLOUR.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(center, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(center.above(), Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            level.setBlock(
                    center.relative(direction),
                    Blocks.WATER.defaultBlockState(),
                    Block.UPDATE_CLIENTS);
        }
        helper.assertTrue(mint.canSurvive(level, center), "Mint must survive underwater on flour");
        helper.assertTrue(
                mint.getBlock() instanceof MintPlantBlock,
                "Mint must use its dedicated block class");
        level.setBlock(center, mint, Block.UPDATE_CLIENTS);
        level.setBlock(center.below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
        helper.assertTrue(!mint.canSurvive(level, center), "Mint must reject a stone bed");
        BlockState replacement =
                mint.updateShape(
                        Direction.DOWN,
                        Blocks.STONE.defaultBlockState(),
                        level,
                        center,
                        center.below());
        helper.assertTrue(replacement.is(Blocks.WATER), "An unsupported mint must restore water");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void mintDropsOnlyWithShears(GameTestHelper helper) {
        BlockPos center = helper.absolutePos(new BlockPos(4, 2, 4));
        BlockState mint = CCBlocks.MINT.get().defaultBlockState();
        var level = helper.getLevel();
        List<ItemStack> drops =
                Block.getDrops(mint, level, center, null, null, new ItemStack(Items.SHEARS));
        helper.assertTrue(
                drops.size() == 1 && drops.get(0).is(CCBlocks.MINT.get().asItem()),
                "Shears must harvest mint");
        helper.assertTrue(
                Block.getDrops(mint, level, center, null, null, ItemStack.EMPTY).isEmpty(),
                "Bare hands must not harvest mint");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void recipesAndDimensionsLoad(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        helper.assertTrue(
                server.getLevel(CCDimensions.CANDY_WORLD) != null, "Candy world must load");
        helper.assertTrue(
                server.getLevel(CCDimensions.JELLY_DUNGEON) != null, "Jelly dungeon must load");
        helper.assertTrue(
                server.getLevel(CCDimensions.SUGUARD_DUNGEON) != null, "Suguard dungeon must load");
        var recipe =
                helper.getLevel()
                        .getRecipeManager()
                        .byKey(ResourceLocation.fromNamespaceAndPath(Confect.MODID, "mint_block"));
        helper.assertTrue(
                recipe.isPresent() && recipe.get().getIngredients().size() == 4,
                "Mint block must require four mint plants");
        helper.assertTrue(
                CCItems.CANDY_CORN.get().isEdible(), "Candy corn must retain its food properties");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void entityFactoriesRemainValid(GameTestHelper helper) {
        for (var entry : CCEntityTypes.ENTITY_TYPES.getEntries()) {
            helper.assertTrue(
                    entry.get().create(helper.getLevel()) != null,
                    "Entity factory failed for " + entry.getId());
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void forkNbtRemainsReadable(GameTestHelper helper) {
        ItemStack fork = new ItemStack(CCItems.FORK.get());
        fork.getOrCreateTag().putString(ForkItem.HELD_BLOCK_TAG, "confect:mint_block");
        ItemStack loaded = ItemStack.of(fork.save(new CompoundTag()));
        helper.assertTrue(
                ForkItem.getHeldBlockState(loaded).is(CCBlocks.MINT_BLOCK.get()),
                "Fork held-block data must survive serialization");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void candyBiomeSamplingIsStable(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(CCDimensions.CANDY_WORLD);
        var source = (CandyBiomeSource) level.getChunkSource().getGenerator().getBiomeSource();
        var biomes = source.possibleBiomes().stream().toList();
        var first = new CandyBiomeSource(biomes);
        var second = new CandyBiomeSource(biomes);
        first.setWorldSeed(987654321L);
        second.setWorldSeed(987654321L);
        for (int x = -64; x <= 64; x += 16) {
            for (int z = -64; z <= 64; z += 16) {
                helper.assertTrue(
                        first.getNoiseBiome(x, 0, z, null)
                                .equals(second.getNoiseBiome(x, 0, z, null)),
                        "Biome sampling must be deterministic across independent sources");
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void allRegisteredBlocksHaveStatesAndItems(GameTestHelper helper) {
        for (var entry : CCBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            helper.assertTrue(
                    block.defaultBlockState().getBlock() == block,
                    "Invalid default state for " + entry.getId());
            if (ForgeRegistries.ITEMS.containsKey(entry.getId())) {
                helper.assertTrue(
                        ForgeRegistries.ITEMS.containsValue(block.asItem()),
                        "Unregistered block item for " + entry.getId());
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void underwaterPlantsHandleBucketInteractions(GameTestHelper helper) {
        BlockPos center = helper.absolutePos(new BlockPos(4, 2, 4));
        for (Block plant :
                List.of(
                        CCBlocks.MINT.get(),
                        CCBlocks.BANANA_SEAWEED.get(),
                        CCBlocks.ROPE_LICORICE.get())) {
            var container = (LiquidBlockContainer) plant;
            helper.assertTrue(
                    !container.canPlaceLiquid(
                            helper.getLevel(), center, plant.defaultBlockState(), Fluids.WATER),
                    "An underwater plant already contains source water");
            helper.assertTrue(
                    !container.placeLiquid(
                            helper.getLevel(),
                            center,
                            plant.defaultBlockState(),
                            Fluids.WATER.getSource(false)),
                    "Bucket use must not require an absent waterlogged property");
        }
        helper.succeed();
    }
}
