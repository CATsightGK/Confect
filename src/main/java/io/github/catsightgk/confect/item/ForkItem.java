package io.github.catsightgk.confect.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.block.DungeonTeleporterBlock;
import io.github.catsightgk.confect.client.extension.ForkItemClientExtensions;
import io.github.catsightgk.confect.entity.projectile.ThrownForkBlockEntity;
import io.github.catsightgk.confect.entity.projectile.ThrownForkEntity;
import io.github.catsightgk.confect.inventory.tooltip.ForkHeldBlockTooltip;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCCriteriaTriggers;
import io.github.catsightgk.confect.registry.CCEnchantments;
import io.github.catsightgk.confect.world.CCDimensions;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

public class ForkItem extends TieredItem {
    public static final String HELD_BLOCK_TAG = "CandyForkBlock";
    private static final String HELD_BLOCK_STATE_TAG = "CandyForkBlockState";
    private static final String EAT_BITES_TAG = "CandyForkEatBites";
    private static final String EAT_ANIMATION_TAG = "CandyForkEatAnimation";
    private static final String PENDING_BLOCK_TAG = "CandyForkPendingBlock";
    private static final int BITES_TO_EAT = 4;
    private static final int THROW_CHARGE_TICKS = 10;
    private static final int HELD_BLOCK_DURABILITY_COST = 3;
    public static final int EAT_ANIMATION_TICKS = 12;
    public static final TagKey<Block> FORK_EDIBLE =
            BlockTags.create(ResourceLocation.fromNamespaceAndPath(Confect.MODID, "fork_edible"));
    private final Multimap<Attribute, AttributeModifier> defaultModifiers;

    public ForkItem(
            Tier tier,
            float attackDamageModifier,
            float attackSpeedModifier,
            Properties properties) {
        super(tier, properties);
        this.defaultModifiers =
                ImmutableMultimap.<Attribute, AttributeModifier>builder()
                        .put(
                                Attributes.ATTACK_DAMAGE,
                                new AttributeModifier(
                                        BASE_ATTACK_DAMAGE_UUID,
                                        "Weapon modifier",
                                        (double) attackDamageModifier,
                                        Operation.ADDITION))
                        .put(
                                Attributes.ATTACK_SPEED,
                                new AttributeModifier(
                                        BASE_ATTACK_SPEED_UUID,
                                        "Weapon modifier",
                                        (double) attackSpeedModifier,
                                        Operation.ADDITION))
                        .build();
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND
                ? this.defaultModifiers
                : super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new ForkItemClientExtensions());
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        if (!player.isShiftKeyDown()) {
            return false;
        } else {
            Level level = player.level();
            BlockState state = level.getBlockState(pos);
            if (isForkProtected(level, pos, state)) {
                return true;
            } else if (!canForkEat(stack, state)) {
                return false;
            } else if (!hasHeldBlock(stack) && !player.getCooldowns().isOnCooldown(this)) {
                pickUpBlock(stack, level, pos, player, state);
                return true;
            } else {
                return true;
            }
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        Level level = context.getLevel();
        if (player == null) {
            return InteractionResult.PASS;
        } else if (isEatAnimationPlaying(stack)) {
            return InteractionResult.FAIL;
        } else if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
            return InteractionResult.FAIL;
        } else {
            BlockPos pos = context.getClickedPos();
            BlockState state = level.getBlockState(pos);
            if (beginForkingBlock(stack, level, pos, player, context.getHand(), state)) {
                return InteractionResult.sidedSuccess(level.isClientSide);
            } else {
                clearPendingBlock(stack);
                player.startUsingItem(context.getHand());
                return InteractionResult.CONSUME;
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isEatAnimationPlaying(stack)) {
            return InteractionResultHolder.fail(stack);
        } else if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
            return InteractionResultHolder.fail(stack);
        } else {
            clearPendingBlock(stack);
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player) {
            if (!isEatAnimationPlaying(stack)) {
                int usedTicks = this.getUseDuration(stack) - timeLeft;
                InteractionHand hand = entity.getUsedItemHand();
                if (hasHeldBlock(stack)) {
                    clearPendingBlock(stack);
                    if (usedTicks < 10) {
                        startEatAnimation(stack);
                        if (!level.isClientSide) {
                            eatOneBite(stack, player, hand);
                        }
                    } else if (!level.isClientSide) {
                        throwHeldBlock(stack, player, hand);
                    }
                } else if (usedTicks < 10) {
                    BlockPos pendingPos = getPendingBlock(stack);
                    if (!level.isClientSide && pendingPos != null) {
                        BlockState pendingState = level.getBlockState(pendingPos);
                        tryPickUpBlock(stack, level, pendingPos, player, pendingState);
                    }

                    clearPendingBlock(stack);
                } else {
                    clearPendingBlock(stack);
                    if (!level.isClientSide) {
                        ItemStack thrownStack = stack.copy();
                        thrownStack.setCount(1);
                        stack.hurtAndBreak(1, player, living -> living.broadcastBreakEvent(hand));
                        ThrownForkEntity fork = new ThrownForkEntity(level, player, thrownStack);
                        fork.shootFromRotation(
                                player, player.getXRot(), player.getYRot(), 0.0F, 2.5F, 1.0F);
                        if (player.getAbilities().instabuild) {
                            fork.pickup = Pickup.CREATIVE_ONLY;
                        }

                        if (level.addFreshEntity(fork)
                                && player instanceof ServerPlayer serverPlayer) {
                            CCCriteriaTriggers.THROW_FORK.trigger(serverPlayer);
                        }

                        level.playSound(
                                null,
                                fork,
                                SoundEvents.TRIDENT_THROW,
                                SoundSource.PLAYERS,
                                1.0F,
                                1.0F);
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                    }
                }
            }
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable("tooltip.confect.fork.pick_up")
                        .withStyle(ChatFormatting.GRAY));
        tooltip.add(
                Component.translatable("tooltip.confect.fork.use").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return this.getTier().getEnchantmentValue();
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        if (enchantment == CCEnchantments.HONEY_SOURCE.get()) {
            return true;
        } else if (enchantment == CCEnchantments.DEVOURING.get()) {
            return true;
        } else if (enchantment == CCEnchantments.GLUTTONY.get()) {
            return false;
        } else {
            Boolean configured = CCToolProperties.configuredEnchantmentRule(stack, enchantment);
            return configured != null
                    ? configured
                    : enchantment == Enchantments.UNBREAKING || enchantment == Enchantments.MENDING;
        }
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        BlockState state = getHeldBlockState(stack);
        return state.isAir() ? Optional.empty() : Optional.of(new ForkHeldBlockTooltip(state));
    }

    @Override
    public void inventoryTick(
            ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("CandyForkEatAnimation")) {
            int remaining = tag.getInt("CandyForkEatAnimation") - 1;
            if (remaining > 0) {
                tag.putInt("CandyForkEatAnimation", remaining);
            } else {
                tag.remove("CandyForkEatAnimation");
                if (tag.isEmpty()) {
                    stack.setTag(null);
                }
            }
        }
    }

    public static boolean hasHeldBlock(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains("CandyForkBlock");
    }

    public static BlockState getHeldBlockState(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("CandyForkBlock")) {
            return Blocks.AIR.defaultBlockState();
        } else if (tag.contains("CandyForkBlockState", 10)) {
            return NbtUtils.readBlockState(
                    BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("CandyForkBlockState"));
        } else {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString("CandyForkBlock"));
            return id == null
                    ? Blocks.AIR.defaultBlockState()
                    : BuiltInRegistries.BLOCK
                            .getOptional(id)
                            .map(Block::defaultBlockState)
                            .orElse(Blocks.AIR.defaultBlockState());
        }
    }

    public static float getEatProgress(ItemStack stack) {
        return Math.min(1.0F, getEatBites(stack) / 4.0F);
    }

    public static int getEatAnimationTicks(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : Math.max(0, tag.getInt("CandyForkEatAnimation"));
    }

    public static boolean isEatAnimationPlaying(ItemStack stack) {
        return getEatAnimationTicks(stack) > 0;
    }

    public static boolean tryPickUpBlock(
            ItemStack stack, Level level, BlockPos pos, Player player, BlockState state) {
        if (stack.getDamageValue() < stack.getMaxDamage() - 1
                && player.isShiftKeyDown()
                && !hasHeldBlock(stack)
                && player.mayBuild()
                && !player.getCooldowns().isOnCooldown(stack.getItem())
                && canForkEat(stack, state)
                && !isForkProtected(level, pos, state)) {
            if (!level.isClientSide) {
                pickUpBlock(stack, level, pos, player, state);
            }

            return true;
        } else {
            return false;
        }
    }

    public static boolean beginForkingBlock(
            ItemStack stack,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockState state) {
        if (!isEatAnimationPlaying(stack)
                && stack.getDamageValue() < stack.getMaxDamage() - 1
                && player.isShiftKeyDown()
                && !hasHeldBlock(stack)
                && player.mayBuild()
                && !player.getCooldowns().isOnCooldown(stack.getItem())
                && canForkEat(stack, state)
                && !isForkProtected(level, pos, state)) {
            stack.getOrCreateTag().putLong("CandyForkPendingBlock", pos.asLong());
            player.startUsingItem(hand);
            return true;
        } else {
            return false;
        }
    }

    private static boolean isForkProtected(Level level, BlockPos pos, BlockState state) {
        return CCDimensions.isDungeon(level)
                || DungeonTeleporterBlock.isProtectedSupport(level, pos)
                || state.getDestroySpeed(level, pos) < 0.0F;
    }

    private static void eatOneBite(ItemStack stack, Player player, InteractionHand hand) {
        int bites = getEatBites(stack) + 1;
        stack.getOrCreateTag().putInt("CandyForkEatBites", bites);
        player.level()
                .playSound(
                        null,
                        player.blockPosition(),
                        SoundEvents.GENERIC_EAT,
                        SoundSource.PLAYERS,
                        0.45F,
                        0.9F + player.getRandom().nextFloat() * 0.2F);
        spawnHeldBlockParticles(stack, player, hand, 10);
        if (bites >= 4) {
            finishEating(stack, player, hand);
        }
    }

    private static void startEatAnimation(ItemStack stack) {
        stack.getOrCreateTag().putInt("CandyForkEatAnimation", 12);
    }

    private static void throwHeldBlock(ItemStack stack, Player player, InteractionHand hand) {
        BlockState state = getHeldBlockState(stack);
        boolean shattersOnImpact = getEatBites(stack) > 0;
        clearHeldBlock(stack);
        if (!state.isAir()) {
            ThrownForkBlockEntity projectile =
                    new ThrownForkBlockEntity(player.level(), player, state, shattersOnImpact);
            projectile.shootFromRotation(
                    player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 0.25F);
            player.level().addFreshEntity(projectile);
            player.level()
                    .playSound(
                            null,
                            projectile,
                            SoundEvents.TRIDENT_THROW,
                            SoundSource.PLAYERS,
                            0.8F,
                            1.15F);
            if (!player.getAbilities().instabuild) {
                stack.hurtAndBreak(3, player, living -> living.broadcastBreakEvent(hand));
            }
        }
    }

    private static void finishEating(ItemStack stack, Player player, InteractionHand hand) {
        if (player.level() instanceof ServerLevel) {
            spawnHeldBlockParticles(stack, player, hand, 18);
            player.getFoodData().eat(1, 0.0F);
            int devouringLevel =
                    EnchantmentHelper.getItemEnchantmentLevel(
                            CCEnchantments.DEVOURING.get(), stack);
            if (devouringLevel > 0) {
                player.heal(2.0F + Math.min(3, devouringLevel));
            }

            if (player instanceof ServerPlayer serverPlayer) {
                CCCriteriaTriggers.EAT_BLOCK.trigger(serverPlayer);
            }

            player.level()
                    .playSound(
                            null,
                            player.blockPosition(),
                            SoundEvents.PLAYER_BURP,
                            SoundSource.PLAYERS,
                            0.5F,
                            0.9F + player.getRandom().nextFloat() * 0.1F);
            if (!player.getAbilities().instabuild) {
                stack.hurtAndBreak(3, player, living -> living.broadcastBreakEvent(hand));
            }
        }

        clearHeldBlock(stack);
        player.getCooldowns().addCooldown(stack.getItem(), 8);
    }

    private static void spawnHeldBlockParticles(
            ItemStack stack, Player player, InteractionHand hand, int count) {
        BlockState state = getHeldBlockState(stack);
        if (!state.isAir() && player.level() instanceof ServerLevel serverLevel) {
            Vec3 viewDirection = player.getViewVector(1.0F);
            Vec3 horizontalRight = new Vec3(viewDirection.z, 0.0, -viewDirection.x);
            if (horizontalRight.lengthSqr() > 1.0E-6) {
                horizontalRight = horizontalRight.normalize();
            }

            HumanoidArm usedArm =
                    hand == InteractionHand.MAIN_HAND
                            ? player.getMainArm()
                            : player.getMainArm().getOpposite();
            double handSide = usedArm == HumanoidArm.RIGHT ? 1.0 : -1.0;
            Vec3 particlePos =
                    player.getEyePosition()
                            .add(viewDirection.scale(0.42))
                            .add(horizontalRight.scale(0.08 * handSide))
                            .add(0.0, -0.12, 0.0);
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, state),
                    particlePos.x,
                    particlePos.y,
                    particlePos.z,
                    count,
                    0.12,
                    0.06,
                    0.12,
                    0.025);
        }
    }

    private static boolean canForkEat(ItemStack stack, BlockState state) {
        if (state.isAir()) {
            return false;
        } else if (EnchantmentHelper.getItemEnchantmentLevel(CCEnchantments.GLUTTONY.get(), stack)
                > 0) {
            return true;
        } else if (!state.is(CCBlocks.JAW_BREAKER_BLOCK.get())
                && !state.is(CCBlocks.JAW_BREAKER_LIGHT.get())) {
            ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            return blockId != null && Confect.MODID.equals(blockId.getNamespace())
                    ? true
                    : state.is(FORK_EDIBLE);
        } else {
            return false;
        }
    }

    private static void pickUpBlock(
            ItemStack stack, Level level, BlockPos pos, Player player, BlockState state) {
        if (!level.isClientSide && level instanceof ServerLevel serverLevel && player.mayBuild()) {
            storeHeldBlock(stack, state);
            resetEatBites(stack);
            removeForkedBlock(serverLevel, pos, player, state);
            level.playSound(
                    null,
                    pos,
                    state.getSoundType(level, pos, player).getBreakSound(),
                    SoundSource.BLOCKS,
                    0.6F,
                    1.15F);
            player.getCooldowns().addCooldown(stack.getItem(), 4);
        }
    }

    private static void removeForkedBlock(
            ServerLevel level, BlockPos pos, Player player, BlockState state) {
        dropBlockEntityContents(level, pos);
        if (state.getBlock() instanceof DoorBlock) {
            BlockPos lowerPos =
                    state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
            BlockPos upperPos = lowerPos.above();
            BlockState lowerState = level.getBlockState(lowerPos);
            BlockState upperState = level.getBlockState(upperPos);
            emitForkBreak(level, lowerPos, player, lowerState);
            emitForkBreak(level, upperPos, player, upperState);
            level.removeBlock(upperPos, false);
            level.removeBlock(lowerPos, false);
        } else {
            emitForkBreak(level, pos, player, state);
            level.removeBlock(pos, false);
        }
    }

    private static void dropBlockEntityContents(ServerLevel level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity != null) {
            if (blockEntity instanceof Container container) {
                for (int slot = 0; slot < container.getContainerSize(); slot++) {
                    ItemStack removed = container.removeItemNoUpdate(slot);
                    if (!removed.isEmpty()) {
                        Containers.dropItemStack(
                                level,
                                pos.getX() + 0.5,
                                pos.getY() + 0.5,
                                pos.getZ() + 0.5,
                                removed);
                    }
                }

                container.setChanged();
            } else {
                blockEntity
                        .getCapability(ForgeCapabilities.ITEM_HANDLER)
                        .ifPresent(
                                handler -> {
                                    for (int slotx = 0; slotx < handler.getSlots(); slotx++) {
                                        ItemStack removedx =
                                                handler.extractItem(
                                                        slotx, Integer.MAX_VALUE, false);
                                        if (!removedx.isEmpty()) {
                                            Containers.dropItemStack(
                                                    level,
                                                    pos.getX() + 0.5,
                                                    pos.getY() + 0.5,
                                                    pos.getZ() + 0.5,
                                                    removedx);
                                        }
                                    }
                                });
            }
        }
    }

    private static void emitForkBreak(
            ServerLevel level, BlockPos pos, Player player, BlockState state) {
        if (!state.isAir()) {
            level.levelEvent(2001, pos, Block.getId(state));
            level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
        }
    }

    private static void storeHeldBlock(ItemStack stack, BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        stack.getOrCreateTag().putString("CandyForkBlock", id.toString());
        stack.getOrCreateTag().put("CandyForkBlockState", NbtUtils.writeBlockState(state));
    }

    public static void clearHeldBlock(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.remove("CandyForkBlock");
            tag.remove("CandyForkBlockState");
            tag.remove("CandyForkEatBites");
            if (tag.isEmpty()) {
                stack.setTag(null);
            }
        }
    }

    private static BlockPos getPendingBlock(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains("CandyForkPendingBlock")
                ? BlockPos.of(tag.getLong("CandyForkPendingBlock"))
                : null;
    }

    private static void clearPendingBlock(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.remove("CandyForkPendingBlock");
            if (tag.isEmpty()) {
                stack.setTag(null);
            }
        }
    }

    private static void resetEatBites(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.putInt("CandyForkEatBites", 0);
        }
    }

    private static int getEatBites(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : tag.getInt("CandyForkEatBites");
    }
}
