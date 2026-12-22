package io.github.catsightgk.confect.block.entity;

import io.github.catsightgk.confect.alchemy.AlchemyMixing;
import io.github.catsightgk.confect.registry.CCBlockEntities;
import io.github.catsightgk.confect.registry.CCBlocks;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class AlchemyTableBlockEntity extends BlockEntity {
    public static final int MAX_LIQUID_UNITS = 8;
    private AlchemyLiquidKind liquidKind = AlchemyLiquidKind.NONE;
    private boolean topFilled;
    private int liquidAmount;
    private boolean hasMixerPower;
    private boolean hasMixerSugar;
    private boolean hasAdvancedMixerSugar;
    private int mixerSugarCharges;
    private int brewTicks;
    private int sugarScanTicks;
    private NonNullList<ItemStack> ingredients = NonNullList.withSize(4, ItemStack.EMPTY);
    private float clientMixerAngle;
    private float clientMixerSpeed;
    private float clientFlowFrame;
    private float clientLastAnimationTime = Float.NaN;

    public AlchemyTableBlockEntity(BlockPos pos, BlockState state) {
        super(CCBlockEntities.ALCHEMY_TABLE.get(), pos, state);
    }

    public boolean isTopFilled() {
        return this.liquidKind != AlchemyLiquidKind.NONE && this.topFilled;
    }

    public static void serverTick(
            Level level, BlockPos pos, BlockState state, AlchemyTableBlockEntity blockEntity) {
        if (++blockEntity.sugarScanTicks >= 10) {
            blockEntity.sugarScanTicks = 0;
            blockEntity.updateMixerState();
        }

        blockEntity.tickBrewing();
    }

    private void tickBrewing() {
        if (this.level != null) {
            if (this.isTopFilled()
                    && this.getIngredientCount() >= 4
                    && this.isMixing()
                    && this.hasCraftableRecipe()) {
                if (this.mixerSugarCharges <= 0) {
                    this.pullMixerSugarFromFactory();
                }

                int requiredTicks = this.getRequiredBrewTicks();
                this.brewTicks++;
                if (this.brewTicks >= requiredTicks) {
                    this.finishBrew();
                }
            } else {
                this.resetBrewTicks();
            }
        }
    }

    public void setTopFilled(boolean topFilled) {
        this.topFilled = topFilled;
        if (topFilled && this.liquidKind == AlchemyLiquidKind.NONE) {
            this.liquidKind = AlchemyLiquidKind.GRENADINE;
        } else if (!topFilled && this.liquidAmount <= 0) {
            this.liquidKind = AlchemyLiquidKind.NONE;
        }

        this.sync();
    }

    public AlchemyLiquidKind getLiquidKind() {
        return this.liquidKind;
    }

    public int getLiquidAmount() {
        return this.liquidAmount;
    }

    public int getDisplayedSyrupUnits() {
        return this.liquidKind == AlchemyLiquidKind.NONE
                ? 0
                : Math.max(0, Math.min(8, this.liquidAmount + (this.topFilled ? 1 : 0)));
    }

    public float getLiquidFillFraction() {
        return this.getDisplayedSyrupUnits() / 8.0F;
    }

    public void setLiquidAmount(int liquidAmount) {
        this.liquidAmount = Math.max(0, Math.min(7, liquidAmount));
        if (this.liquidAmount <= 0 && !this.topFilled) {
            this.liquidKind = AlchemyLiquidKind.NONE;
        }

        this.sync();
    }

    public boolean canAddLiquid(AlchemyLiquidKind kind) {
        return kind != AlchemyLiquidKind.NONE
                && this.brewTicks == 0
                && this.mixerSugarCharges == 0
                && (this.liquidKind == AlchemyLiquidKind.NONE || this.liquidKind == kind)
                && this.getDisplayedSyrupUnits() < 8;
    }

    public boolean addLiquid(AlchemyLiquidKind kind) {
        if (this.level != null && !this.level.isClientSide && this.canAddLiquid(kind)) {
            if (this.liquidKind == AlchemyLiquidKind.NONE) {
                this.liquidKind = kind;
                this.topFilled = true;
                this.liquidAmount = 0;
            } else if (!this.topFilled) {
                this.topFilled = true;
            } else {
                this.liquidAmount = Math.min(7, this.liquidAmount + 1);
            }

            this.sync();
            return true;
        } else {
            return false;
        }
    }

    public ItemStack removeLiquidBucket() {
        if (this.level != null
                && !this.level.isClientSide
                && this.liquidKind != AlchemyLiquidKind.NONE
                && this.getIngredientCount() <= 0
                && this.brewTicks <= 0
                && this.mixerSugarCharges <= 0) {
            ItemStack bucket = this.liquidKind.bucket();
            if (this.liquidAmount > 0) {
                this.liquidAmount--;
            } else {
                this.topFilled = false;
                this.liquidKind = AlchemyLiquidKind.NONE;
            }

            this.sync();
            return bucket;
        } else {
            return ItemStack.EMPTY;
        }
    }

    public int getIngredientCount() {
        int count = 0;

        for (ItemStack ingredient : this.ingredients) {
            if (!ingredient.isEmpty()) {
                count++;
            }
        }

        return count;
    }

    public boolean hasMixerSugar() {
        return this.hasMixerSugar;
    }

    public int getBrewTicks() {
        return this.brewTicks;
    }

    public int getRequiredBrewTicks() {
        return AlchemyMixing.mixingTime(
                this.level, this.ingredientInputs(), this.liquidKind, this.mixerSugarCharges > 0);
    }

    public boolean isMixing() {
        return this.hasMixerPower && !this.isRedstonePaused();
    }

    public boolean isFastMixing() {
        return this.isMixing() && this.mixerSugarCharges > 0;
    }

    public boolean isSugarBoostedMixing() {
        return this.isMixing() && this.hasMixerSugar;
    }

    public boolean isAdvancedSugarBoostedMixing() {
        return this.isSugarBoostedMixing() && this.hasAdvancedMixerSugar;
    }

    public float getClientMixerAngle(float renderTime) {
        this.updateClientMixerAnimation(renderTime);
        return this.clientMixerAngle;
    }

    public float getClientMixerSpeed(float renderTime) {
        this.updateClientMixerAnimation(renderTime);
        return this.clientMixerSpeed;
    }

    public float getClientFlowFrame(float renderTime) {
        this.updateClientMixerAnimation(renderTime);
        return this.clientFlowFrame;
    }

    private void updateClientMixerAnimation(float renderTime) {
        if (this.level != null && this.level.isClientSide) {
            if (Float.isNaN(this.clientLastAnimationTime)) {
                this.clientLastAnimationTime = renderTime;
                this.clientMixerSpeed = 0.0F;
                this.clientMixerAngle = 0.0F;
            } else {
                float deltaTicks =
                        Math.max(0.0F, Math.min(4.0F, renderTime - this.clientLastAnimationTime));
                this.clientLastAnimationTime = renderTime;
                float targetSpeed = this.getTargetMixerSpeed();
                float acceleration = targetSpeed > this.clientMixerSpeed ? 5.2F : 3.4F;
                if (targetSpeed > 48.0F || this.clientMixerSpeed > 48.0F) {
                    acceleration = targetSpeed > this.clientMixerSpeed ? 7.6F : 4.8F;
                }

                this.clientMixerSpeed =
                        approach(this.clientMixerSpeed, targetSpeed, acceleration * deltaTicks);
                this.clientMixerAngle =
                        (this.clientMixerAngle + this.clientMixerSpeed * deltaTicks) % 360.0F;
                if (this.clientMixerSpeed > 0.01F) {
                    float flowSpeed = Math.min(this.clientMixerSpeed, 96.0F);
                    this.clientFlowFrame += flowSpeed * 0.0072F * deltaTicks;
                }
            }
        }
    }

    public float getTargetMixerSpeed() {
        if (!this.isMixing()) {
            return 0.0F;
        } else if (this.isAdvancedSugarBoostedMixing()) {
            return 84.0F;
        } else {
            return this.isSugarBoostedMixing() ? 60.0F : 32.0F;
        }
    }

    private static float approach(float value, float target, float step) {
        return value < target ? Math.min(target, value + step) : Math.max(target, value - step);
    }

    private boolean isRedstonePaused() {
        return this.level != null && this.level.hasNeighborSignal(this.worldPosition);
    }

    public List<ItemStack> getIngredientsForRender() {
        List<ItemStack> items = new ArrayList<>(this.ingredients.size());

        for (ItemStack ingredient : this.ingredients) {
            items.add(ingredient.copy());
        }

        return Collections.unmodifiableList(items);
    }

    public ItemStack removeLastIngredient() {
        if (this.level != null
                && !this.level.isClientSide
                && this.brewTicks <= 0
                && this.mixerSugarCharges <= 0) {
            for (int i = this.ingredients.size() - 1; i >= 0; i--) {
                ItemStack ingredient = this.ingredients.get(i);
                if (!ingredient.isEmpty()) {
                    ItemStack result = ingredient.copy();
                    this.ingredients.set(i, ItemStack.EMPTY);
                    this.sync();
                    return result;
                }
            }

            return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY;
        }
    }

    public boolean addManualMixerSugar(ItemStack stack) {
        if (this.level != null
                && !this.level.isClientSide
                && !stack.isEmpty()
                && stack.is(Items.SUGAR)
                && this.canAcceptManualMixerSugar()) {
            this.mixerSugarCharges = 1;
            this.hasMixerSugar = true;
            this.hasAdvancedMixerSugar = false;
            this.sync();
            return true;
        } else {
            return false;
        }
    }

    public boolean canAcceptManualMixerSugar() {
        if (this.level == null) {
            return false;
        } else {
            this.updateMixerState();
            return this.isTopFilled()
                    && this.getIngredientCount() >= 4
                    && this.mixerSugarCharges <= 0
                    && this.isMixing()
                    && this.hasCraftableRecipe();
        }
    }

    public boolean addIngredient(ItemStack stack) {
        if (this.level != null
                && !this.level.isClientSide
                && !stack.isEmpty()
                && this.isTopFilled()
                && AlchemyMixing.isValidIngredient(this.level, stack, this.liquidKind)) {
            for (int i = 0; i < this.ingredients.size(); i++) {
                if (this.ingredients.get(i).isEmpty()) {
                    this.ingredients.set(i, stack.copyWithCount(1));
                    this.sync();
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private boolean hasCraftableRecipe() {
        return this.getIngredientCount() < 4
                ? false
                : !AlchemyMixing.craft(this.level, this.ingredientInputs(), this.liquidKind)
                        .isEmpty();
    }

    private void finishBrew() {
        if (this.level != null) {
            ItemStack result =
                    AlchemyMixing.craft(this.level, this.ingredientInputs(), this.liquidKind);
            if (result.isEmpty()) {
                this.resetBrewTicks();
            } else {
                double x = this.worldPosition.getX() + 0.5;
                double y = this.worldPosition.getY() + 0.85;
                double z = this.worldPosition.getZ() + 0.5;
                ItemEntity itemEntity = new ItemEntity(this.level, x, y, z, result);
                itemEntity.setPickUpDelay(10);
                this.level.addFreshEntity(itemEntity);
                this.clearIngredients();
                this.mixerSugarCharges = 0;
                this.hasAdvancedMixerSugar = false;
                this.brewTicks = 0;
                this.setTopFilled(false);
                if (this.liquidAmount > 0) {
                    this.liquidAmount--;
                    this.setTopFilled(true);
                } else {
                    this.liquidKind = AlchemyLiquidKind.NONE;
                }

                this.sync();
            }
        }
    }

    private List<ItemStack> ingredientInputs() {
        List<ItemStack> inputs = new ArrayList<>(this.ingredients.size());

        for (ItemStack ingredient : this.ingredients) {
            if (!ingredient.isEmpty()) {
                inputs.add(ingredient.copyWithCount(1));
            }
        }

        return inputs;
    }

    private void resetBrewTicks() {
        if (this.brewTicks != 0) {
            this.brewTicks = 0;
            this.sync();
        }
    }

    private boolean pullMixerSugarFromFactory() {
        if (this.level == null) {
            return false;
        } else {
            for (Direction direction : Direction.values()) {
                if (this.level.getBlockEntity(this.worldPosition.relative(direction))
                        instanceof SugarFactoryBlockEntity factory) {
                    ItemStack output = factory.getItem(1);
                    if (output.is(Items.SUGAR)) {
                        factory.removeItem(1, 1);
                        factory.setChanged();
                        this.mixerSugarCharges = 1;
                        this.hasMixerSugar = true;
                        this.hasAdvancedMixerSugar = factory.isAdvancedFactory();
                        this.updateMixerState();
                        return true;
                    }
                }
            }

            this.hasMixerSugar = false;
            this.hasAdvancedMixerSugar = false;
            return false;
        }
    }

    private void updateMixerState() {
        AlchemyTableBlockEntity.MixerState state = this.scanMixerState();
        boolean sugarAvailable = this.mixerSugarCharges > 0 || state.hasSugar();
        boolean advancedSugar =
                this.mixerSugarCharges > 0 ? this.hasAdvancedMixerSugar : state.hasAdvancedSugar();
        if (state.hasPower() != this.hasMixerPower
                || sugarAvailable != this.hasMixerSugar
                || advancedSugar != this.hasAdvancedMixerSugar) {
            this.hasMixerPower = state.hasPower();
            this.hasMixerSugar = sugarAvailable;
            this.hasAdvancedMixerSugar = advancedSugar;
            this.sync();
        }
    }

    private AlchemyTableBlockEntity.MixerState scanMixerState() {
        if (this.level == null) {
            return new AlchemyTableBlockEntity.MixerState(false, false, false);
        } else {
            boolean power = false;
            boolean sugar = false;
            boolean advancedSugar = false;

            for (Direction direction : Direction.values()) {
                BlockPos neighborPos = this.worldPosition.relative(direction);
                BlockState neighborState = this.level.getBlockState(neighborPos);
                if (isMixerPowerSource(neighborState)) {
                    power = true;
                }

                if (this.level.getBlockEntity(neighborPos)
                                instanceof SugarFactoryBlockEntity factory
                        && factory.getItem(1).is(Items.SUGAR)) {
                    sugar = true;
                    if (factory.isAdvancedFactory()) {
                        advancedSugar = true;
                    }
                }
            }

            return new AlchemyTableBlockEntity.MixerState(power, sugar, advancedSugar);
        }
    }

    public static boolean isMixerPowerSource(BlockState state) {
        return state.is(CCBlocks.CANDY_CANE_BLOCK.get())
                || state.is(CCBlocks.SUGAR_FACTORY.get())
                || state.is(CCBlocks.ADVANCED_SUGAR_FACTORY.get())
                || state.is(CCBlocks.LICORICE_FURNACE.get())
                || state.is(CCBlocks.LICORICE_FURNACE_ON.get());
    }

    public void clearIngredients() {
        for (int i = 0; i < this.ingredients.size(); i++) {
            this.ingredients.set(i, ItemStack.EMPTY);
        }

        this.sync();
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.topFilled = tag.getBoolean("TopFilled");
        this.liquidAmount = tag.getInt("LiquidAmount");
        if (tag.contains("LiquidKind")) {
            this.liquidKind = AlchemyLiquidKind.byId(tag.getString("LiquidKind"));
        } else {
            this.liquidKind =
                    !this.topFilled && this.liquidAmount <= 0
                            ? AlchemyLiquidKind.NONE
                            : AlchemyLiquidKind.GRENADINE;
        }

        if (this.liquidKind == AlchemyLiquidKind.NONE) {
            this.topFilled = false;
            this.liquidAmount = 0;
        }

        this.hasMixerPower = tag.getBoolean("HasMixerPower");
        this.hasMixerSugar = tag.getBoolean("HasMixerSugar");
        this.hasAdvancedMixerSugar = tag.getBoolean("HasAdvancedMixerSugar");
        this.mixerSugarCharges = tag.getInt("MixerSugarCharges");
        this.brewTicks = tag.getInt("BrewTicks");
        this.ingredients = NonNullList.withSize(4, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.ingredients);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("LiquidKind", this.liquidKind.id());
        tag.putBoolean("TopFilled", this.topFilled);
        tag.putInt("LiquidAmount", this.liquidAmount);
        tag.putBoolean("HasMixerPower", this.hasMixerPower);
        tag.putBoolean("HasMixerSugar", this.hasMixerSugar);
        tag.putBoolean("HasAdvancedMixerSugar", this.hasAdvancedMixerSugar);
        tag.putInt("MixerSugarCharges", this.mixerSugarCharges);
        tag.putInt("BrewTicks", this.brewTicks);
        ContainerHelper.saveAllItems(tag, this.ingredients);
    }

    private void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(
                    this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
            this.level.getLightEngine().checkBlock(this.worldPosition);
        }
    }

    private record MixerState(boolean hasPower, boolean hasSugar, boolean hasAdvancedSugar) {}
}
