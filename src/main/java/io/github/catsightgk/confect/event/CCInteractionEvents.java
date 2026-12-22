package io.github.catsightgk.confect.event;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.block.LegacySaplingBlock;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.registry.CCMobEffects;
import io.github.catsightgk.confect.world.CCDimensions;
import io.github.catsightgk.confect.world.levelgen.feature.CottonCandyTreeFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.event.level.SleepFinishedTimeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(modid = Confect.MODID, bus = Bus.FORGE)
public final class CCInteractionEvents {
    private static final TagKey<Block> CANDY_WORLD_BEDS =
            TagKey.create(
                    Registries.BLOCK,
                    ResourceLocation.fromNamespaceAndPath(Confect.MODID, "candy_world_beds"));

    private CCInteractionEvents() {}

    @SubscribeEvent
    public static void onRightClickBlock(RightClickBlock event) {
        applyCloyingCakePenalty(event);
        if (!CCDungeonProtectionEvents.isProtectedDungeonInteraction(
                event.getLevel(), event.getEntity())) {
            if (tryRejectVanillaBed(event)) {
                event.setCancellationResult(
                        InteractionResult.sidedSuccess(event.getLevel().isClientSide));
                event.setCanceled(true);
            } else {
                if (tryTillCandySoil(event) || tryGrowCandySapling(event)) {
                    event.setCancellationResult(
                            InteractionResult.sidedSuccess(event.getLevel().isClientSide));
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onSpawnEggInteractEntity(EntityInteractSpecific event) {
        if (event.getItemStack().getItem() instanceof ForgeSpawnEggItem) {
            event.setCancellationResult(
                    InteractionResult.sidedSuccess(event.getLevel().isClientSide));
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onSleepFinished(SleepFinishedTimeEvent event) {
        ServerLevel level = (ServerLevel) event.getLevel();
        if (CCDimensions.isCandyWorld(level)) {
            ServerLevel overworld = level.getServer().overworld();
            long dayTime = overworld.getDayTime();
            long nextMorning = dayTime - Math.floorMod(dayTime, 24000L) + 24000L;
            overworld.setDayTime(nextMorning);
            event.setTimeAddition(nextMorning);
        }
    }

    private static void applyCloyingCakePenalty(RightClickBlock event) {
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockState state = level.getBlockState(event.getPos());
        if (!level.isClientSide
                && player.hasEffect(CCMobEffects.CLOYING.get())
                && player.canEat(false)
                && state.getBlock() instanceof CakeBlock) {
            if (state.getValue(CakeBlock.BITES) != 0
                    || !event.getItemStack().is(ItemTags.CANDLES)) {
                player.hurt(player.damageSources().magic(), 0.5F);
            }
        }
    }

    private static boolean tryRejectVanillaBed(RightClickBlock event) {
        Level level = event.getLevel();
        BlockState state = level.getBlockState(event.getPos());
        if (!CCDimensions.isCandyWorld(level) || !(state.getBlock() instanceof BedBlock)) {
            return false;
        } else if (state.is(CANDY_WORLD_BEDS)) {
            return false;
        } else {
            if (!level.isClientSide) {
                event.getEntity()
                        .displayClientMessage(
                                Component.translatable("message.confect.vanilla_bed_unresponsive"),
                                true);
            }

            return true;
        }
    }

    private static boolean tryTillCandySoil(RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof HoeItem)) {
            return false;
        } else {
            Level level = event.getLevel();
            BlockPos pos = event.getPos();
            BlockState state = level.getBlockState(pos);
            if (!state.is(CCBlocks.PUDDING.get()) && !state.is(CCBlocks.FLOUR.get())) {
                return false;
            } else if (!level.getBlockState(pos.above()).isAir()) {
                return false;
            } else {
                if (!level.isClientSide) {
                    level.setBlock(pos, CCBlocks.CANDY_FARMLAND.get().defaultBlockState(), 11);
                    level.playSound(
                            null, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                    stack.hurtAndBreak(
                            1,
                            event.getEntity(),
                            player -> player.broadcastBreakEvent(event.getHand()));
                }

                return true;
            }
        }
    }

    private static boolean tryGrowCandySapling(RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(CCItems.NOUGAT_POWDER.get())) {
            return false;
        } else {
            Level level = event.getLevel();
            BlockPos pos = event.getPos();
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof LegacySaplingBlock) {
                return false;
            } else if (!state.is(CCBlocks.COTTON_CANDY_SAPLING.get())) {
                return false;
            } else {
                if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
                    level.removeBlock(pos, false);
                    if (!CottonCandyTreeFeature.generate(serverLevel, level.random, pos)) {
                        level.setBlock(pos, state, 4);
                        return false;
                    }

                    if (!event.getEntity().getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                }

                return true;
            }
        }
    }
}
