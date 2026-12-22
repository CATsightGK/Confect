package io.github.catsightgk.confect.block.entity;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.block.SugarFactoryBlock;
import io.github.catsightgk.confect.menu.SugarFactoryMenu;
import io.github.catsightgk.confect.recipe.SugarFactoryRecipe;
import io.github.catsightgk.confect.registry.CCBlockEntities;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCItemTags;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.registry.CCRecipeTypes;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

public class SugarFactoryBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    private static final int[] SLOTS = new int[] {0, 1};
    private static final int DEFAULT_PROCESS_TIME = 240;
    private final ContainerData data =
            new ContainerData() {
                @Override
                public int get(int index) {
                    return index == 0
                            ? SugarFactoryBlockEntity.this.progress
                            : SugarFactoryBlockEntity.this.processTime;
                }

                @Override
                public void set(int index, int value) {
                    if (index == 0) {
                        SugarFactoryBlockEntity.this.progress = value;
                    }
                }

                @Override
                public int getCount() {
                    return 2;
                }
            };
    private NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
    private int progress;
    private int processTime = 240;
    private int pendingGlassBottles;
    private List<SugarFactoryRecipe> cachedRecipes = List.of();
    private ItemStack cachedInput = ItemStack.EMPTY;
    private SugarFactoryBlockEntity.ProcessRecipe cachedProcessRecipe;
    private boolean cachedAdvanced;
    private boolean hasCachedProcessRecipe;

    public SugarFactoryBlockEntity(BlockPos pos, BlockState state) {
        super(CCBlockEntities.SUGAR_FACTORY.get(), pos, state);
    }

    public static void serverTick(
            Level level, BlockPos pos, BlockState state, SugarFactoryBlockEntity blockEntity) {
        ItemStack input = blockEntity.items.get(0);
        List<SugarFactoryRecipe> recipes =
                level.getRecipeManager().getAllRecipesFor(CCRecipeTypes.SUGAR_FACTORY_TYPE.get());
        SugarFactoryBlockEntity.ProcessRecipe recipe = blockEntity.getProcessRecipe(recipes, input);
        ItemStack result = recipe == null ? ItemStack.EMPTY : recipe.result();
        blockEntity.processTime = recipe == null ? 240 : recipe.processingTime();
        boolean changed = false;
        if (recipe != null && blockEntity.canPlaceResult(result)) {
            blockEntity.progress = blockEntity.progress + (blockEntity.isAdvanced() ? 2 : 1);
            if (blockEntity.progress >= blockEntity.processTime) {
                blockEntity.craft(result, recipe.inputCount());
                blockEntity.progress = 0;
                changed = true;
            }
        } else if (blockEntity.progress != 0) {
            blockEntity.progress = 0;
            changed = true;
        }

        if (changed) {
            setChanged(level, pos, state);
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(
                this.isAdvanced()
                        ? "container.confect.advanced_sugar_factory"
                        : "container.confect.sugar_factory");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new SugarFactoryMenu(id, inventory, this, this.data, this.isAdvanced());
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = ContainerHelper.removeItem(this.items, slot, amount);
        if (!stack.isEmpty()) {
            if (slot == 0) {
                this.releasePendingGlassBottles();
            }

            this.setChanged();
        }

        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = ContainerHelper.takeItem(this.items, slot);
        if (slot == 0) {
            this.releasePendingGlassBottles();
        }

        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        if (slot == 0 && stack.isEmpty()) {
            this.releasePendingGlassBottles();
        }

        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }

        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return this.level != null
                && this.level.getBlockEntity(this.worldPosition) == this
                && player.distanceToSqr(
                                this.worldPosition.getX() + 0.5,
                                this.worldPosition.getY() + 0.5,
                                this.worldPosition.getZ() + 0.5)
                        <= 64.0;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == 0
                && (this.acceptsCustomInput(stack)
                        || !getFallbackResult(stack, this.isAdvanced()).isEmpty());
    }

    @Override
    public void clearContent() {
        this.items.clear();
        this.pendingGlassBottles = 0;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return this.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return slot == 1;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items);
        this.progress = tag.getInt("Progress");
        this.pendingGlassBottles = tag.getInt("PendingGlassBottles");
        this.releasePendingGlassBottles();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, this.items);
        tag.putInt("Progress", this.progress);
        tag.putInt("PendingGlassBottles", this.pendingGlassBottles);
    }

    private boolean isAdvanced() {
        return this.getBlockState().getBlock() instanceof SugarFactoryBlock sugarFactoryBlock
                && sugarFactoryBlock.isAdvanced();
    }

    public boolean isAdvancedFactory() {
        return this.isAdvanced();
    }

    public int getProgress() {
        return this.progress;
    }

    public int getProcessTime() {
        return this.processTime;
    }

    public ItemStack getExpectedResult() {
        if (this.level == null) {
            return ItemStack.EMPTY;
        } else {
            List<SugarFactoryRecipe> recipes =
                    this.level
                            .getRecipeManager()
                            .getAllRecipesFor(CCRecipeTypes.SUGAR_FACTORY_TYPE.get());
            SugarFactoryBlockEntity.ProcessRecipe recipe =
                    this.getProcessRecipe(recipes, this.items.get(0));
            return recipe == null ? ItemStack.EMPTY : recipe.result().copy();
        }
    }

    public static List<SugarFactoryBlockEntity.DisplayRecipe> getDisplayRecipes(Level level) {
        List<SugarFactoryBlockEntity.DisplayRecipe> recipes = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        List<SugarFactoryRecipe> customRecipes =
                level == null
                        ? List.of()
                        : level.getRecipeManager()
                                .getAllRecipesFor(CCRecipeTypes.SUGAR_FACTORY_TYPE.get());
        if (level != null) {
            for (SugarFactoryRecipe recipe : customRecipes) {
                ItemStack[] candidates = recipe.ingredient().getItems();
                if (candidates.length != 0) {
                    ItemStack input = candidates[0].copy();
                    input.setCount(recipe.ingredientCount());
                    ItemStack output = recipe.resultForNetwork();
                    String key =
                            idText(ForgeRegistries.ITEMS.getKey(input.getItem()), input)
                                    + "->"
                                    + idText(ForgeRegistries.ITEMS.getKey(output.getItem()), output)
                                    + ":"
                                    + recipe.normalFactory()
                                    + ":"
                                    + recipe.advancedFactory();
                    if (seen.add(key)) {
                        recipes.add(
                                new SugarFactoryBlockEntity.DisplayRecipe(
                                        input,
                                        output,
                                        recipe.normalFactory(),
                                        recipe.advancedFactory(),
                                        recipe.getId()));
                    }
                }
            }
        }

        Set<Item> inputs = new LinkedHashSet<>();
        inputs.add(Items.STICK);
        addVanillaSugarInputs(inputs);
        ForgeRegistries.ITEMS.getValues().stream()
                .filter(SugarFactoryBlockEntity::isConfectItem)
                .forEach(inputs::add);

        for (Item item : inputs) {
            ItemStack input = new ItemStack(item);
            ItemStack normalResult =
                    customRecipes.stream()
                                    .anyMatch(
                                            recipex ->
                                                    recipex.normalFactory()
                                                            && recipex.acceptsItem(input))
                            ? ItemStack.EMPTY
                            : getFallbackResult(input, false);
            ItemStack advancedResult =
                    customRecipes.stream()
                                    .anyMatch(
                                            recipex ->
                                                    recipex.advancedFactory()
                                                            && recipex.acceptsItem(input))
                            ? ItemStack.EMPTY
                            : getFallbackResult(input, true);
            if (!normalResult.isEmpty()
                    && !advancedResult.isEmpty()
                    && ItemStack.isSameItemSameTags(normalResult, advancedResult)) {
                addDisplayRecipe(recipes, seen, input, normalResult, true, true);
            } else {
                if (!normalResult.isEmpty()) {
                    addDisplayRecipe(recipes, seen, input, normalResult, true, false);
                }

                if (!advancedResult.isEmpty()) {
                    addDisplayRecipe(recipes, seen, input, advancedResult, false, true);
                }
            }
        }

        return List.copyOf(recipes);
    }

    private static void addDisplayRecipe(
            List<SugarFactoryBlockEntity.DisplayRecipe> recipes,
            Set<String> seen,
            ItemStack input,
            ItemStack output,
            boolean normalFactory,
            boolean advancedFactory) {
        ResourceLocation inputId = ForgeRegistries.ITEMS.getKey(input.getItem());
        ResourceLocation outputId = ForgeRegistries.ITEMS.getKey(output.getItem());
        String key =
                idText(inputId, input)
                        + "->"
                        + idText(outputId, output)
                        + ":"
                        + normalFactory
                        + ":"
                        + advancedFactory;
        if (seen.add(key)) {
            String path =
                    sanitizeId(
                            (inputId == null ? input.getDescriptionId() : inputId.getPath())
                                    + "_to_"
                                    + (outputId == null
                                            ? output.getDescriptionId()
                                            : outputId.getPath())
                                    + (advancedFactory ? "_advanced" : ""));
            recipes.add(
                    new SugarFactoryBlockEntity.DisplayRecipe(
                            input.copy(),
                            output.copy(),
                            normalFactory,
                            advancedFactory,
                            ResourceLocation.fromNamespaceAndPath(
                                    Confect.MODID, "sugar_factory/" + path)));
        }
    }

    private static String idText(ResourceLocation id, ItemStack stack) {
        return id == null ? stack.getDescriptionId() : id.toString();
    }

    private static String sanitizeId(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_./-]", "_");
    }

    private boolean canPlaceResult(ItemStack result) {
        ItemStack output = this.items.get(1);
        return output.isEmpty()
                ? true
                : ItemStack.isSameItemSameTags(output, result)
                        && output.getCount() + result.getCount()
                                <= Math.min(output.getMaxStackSize(), this.getMaxStackSize());
    }

    private void craft(ItemStack result, int inputCount) {
        ItemStack output = this.items.get(1);
        if (output.isEmpty()) {
            this.items.set(1, result.copy());
        } else {
            output.grow(result.getCount());
        }

        ItemStack input = this.items.get(0);
        if (inputCount == 1 && input.is(Items.HONEY_BOTTLE)) {
            input.shrink(1);
            this.pendingGlassBottles++;
            if (input.isEmpty()) {
                this.items.set(0, ItemStack.EMPTY);
                this.releasePendingGlassBottles();
            }
        } else if (inputCount != 1
                || !input.is(CCItems.CARAMEL_BUCKET.get())
                        && !input.is(CCItems.GRENADINE_BUCKET.get())) {
            input.shrink(inputCount);
            if (input.isEmpty()) {
                this.items.set(0, ItemStack.EMPTY);
            }
        } else {
            this.items.set(0, new ItemStack(Items.BUCKET));
        }
    }

    public void releasePendingGlassBottles() {
        if (this.pendingGlassBottles > 0 && this.items.get(0).isEmpty()) {
            this.items.set(0, new ItemStack(Items.GLASS_BOTTLE, this.pendingGlassBottles));
            this.pendingGlassBottles = 0;
            this.setChanged();
        }
    }

    public void dropPendingGlassBottles() {
        if (this.pendingGlassBottles > 0 && this.level != null) {
            Containers.dropItemStack(
                    this.level,
                    this.worldPosition.getX(),
                    this.worldPosition.getY(),
                    this.worldPosition.getZ(),
                    new ItemStack(Items.GLASS_BOTTLE, this.pendingGlassBottles));
            this.pendingGlassBottles = 0;
            this.setChanged();
        }
    }

    private SugarFactoryBlockEntity.ProcessRecipe getProcessRecipe(
            List<SugarFactoryRecipe> recipes, ItemStack input) {
        boolean advanced = this.isAdvanced();
        if (this.hasCachedProcessRecipe
                && this.cachedAdvanced == advanced
                && this.cachedRecipes == recipes
                && this.cachedInput.getCount() == input.getCount()
                && ItemStack.isSameItemSameTags(this.cachedInput, input)) {
            return this.cachedProcessRecipe;
        } else {
            SugarFactoryBlockEntity.ProcessRecipe processRecipe = null;

            for (SugarFactoryRecipe recipe : recipes) {
                if (recipe.supportsFactory(advanced) && recipe.accepts(input)) {
                    processRecipe =
                            new SugarFactoryBlockEntity.ProcessRecipe(
                                    recipe.resultForNetwork(),
                                    recipe.ingredientCount(),
                                    recipe.processingTime());
                    break;
                }
            }

            if (processRecipe == null) {
                ItemStack fallback = getFallbackResult(input, advanced);
                processRecipe =
                        fallback.isEmpty()
                                ? null
                                : new SugarFactoryBlockEntity.ProcessRecipe(fallback, 1, 240);
            }

            this.cachedRecipes = recipes;
            this.cachedInput = input.copy();
            this.cachedAdvanced = advanced;
            this.cachedProcessRecipe = processRecipe;
            this.hasCachedProcessRecipe = true;
            return processRecipe;
        }
    }

    private boolean acceptsCustomInput(ItemStack input) {
        return this.level != null
                && this.level
                        .getRecipeManager()
                        .<SimpleContainer, SugarFactoryRecipe>getAllRecipesFor(
                                CCRecipeTypes.SUGAR_FACTORY_TYPE.get())
                        .stream()
                        .anyMatch(
                                recipe ->
                                        recipe.supportsFactory(this.isAdvanced())
                                                && recipe.acceptsItem(input));
    }

    private static ItemStack getFallbackResult(ItemStack input, boolean advanced) {
        if (!input.isEmpty() && !input.is(Items.SUGAR)) {
            Item item = input.getItem();
            if (item == Blocks.BEE_NEST.asItem() || item == Blocks.BEEHIVE.asItem()) {
                return ItemStack.EMPTY;
            } else if (item == Items.STICK) {
                return new ItemStack(CCItems.MARSHMALLOW_STICK.get());
            } else if (item == CCBlocks.FRAISE_TAGADA_FLOWER.get().asItem()) {
                return new ItemStack(CCItems.HONEY_SHARD.get());
            } else if (item == CCBlocks.CHOCOLATE_STONE.get().asItem()) {
                return new ItemStack(CCItems.CHOCOLATE_COIN.get());
            } else if (advanced && item == CCBlocks.NOUGAT_BLOCK.get().asItem()) {
                return new ItemStack(CCBlocks.NOUGAT_HEAD.get());
            } else if (advanced && item == CCBlocks.SUGAR_ESSENCE_FLOWER.get().asItem()) {
                return new ItemStack(Items.GOLD_NUGGET);
            } else if (item == Blocks.AIR.asItem()) {
                return ItemStack.EMPTY;
            } else {
                return !isConfectItem(item)
                                && !input.is(CCItemTags.SWEET_FOODS)
                                && !isVanillaHoneyItem(item)
                                && item != Items.SUGAR_CANE
                                && item != Items.PAPER
                        ? ItemStack.EMPTY
                        : new ItemStack(Items.SUGAR);
            }
        } else {
            return ItemStack.EMPTY;
        }
    }

    private static boolean isVanillaHoneyItem(Item item) {
        return item == Items.HONEY_BOTTLE
                || item == Items.HONEYCOMB
                || item == Blocks.HONEY_BLOCK.asItem()
                || item == Blocks.HONEYCOMB_BLOCK.asItem();
    }

    private static void addVanillaSugarInputs(Set<Item> inputs) {
        inputs.add(Items.COOKIE);
        inputs.add(Items.CAKE);
        inputs.add(Items.PUMPKIN_PIE);
        inputs.add(Items.HONEY_BOTTLE);
        inputs.add(Items.HONEYCOMB);
        inputs.add(Blocks.HONEY_BLOCK.asItem());
        inputs.add(Blocks.HONEYCOMB_BLOCK.asItem());
        inputs.add(Items.SWEET_BERRIES);
        inputs.add(Items.GLOW_BERRIES);
        inputs.add(Items.SUGAR_CANE);
        inputs.add(Items.PAPER);
    }

    private static boolean isConfectItem(Item item) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        return id != null && Confect.MODID.equals(id.getNamespace());
    }

    public record DisplayRecipe(
            ItemStack input,
            ItemStack output,
            boolean normalFactory,
            boolean advancedFactory,
            ResourceLocation id) {}

    private record ProcessRecipe(ItemStack result, int inputCount, int processingTime) {}
}
