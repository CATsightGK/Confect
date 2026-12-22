package io.github.catsightgk.confect.integration.jade;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.block.entity.AlchemyTableBlockEntity;
import io.github.catsightgk.confect.registry.CCBlocks;
import java.util.LinkedHashSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum AlchemyTableJadeProvider
        implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "alchemy_table_info");
    private static final String DATA_KEY = "ConfectAlchemy";
    private static final String POWER_SOURCES_KEY = "PowerSources";
    private static final String MIXER_SPEED_KEY = "MixerSpeed";

    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof AlchemyTableBlockEntity table) {
            LinkedHashSet<ResourceLocation> sourceIds = new LinkedHashSet<>();

            for (Direction direction : Direction.values()) {
                BlockState state =
                        accessor.getLevel()
                                .getBlockState(accessor.getPosition().relative(direction));
                if (AlchemyTableBlockEntity.isMixerPowerSource(state)) {
                    Block block =
                            state.is(CCBlocks.LICORICE_FURNACE_ON.get())
                                    ? CCBlocks.LICORICE_FURNACE.get()
                                    : state.getBlock();
                    sourceIds.add(BuiltInRegistries.BLOCK.getKey(block));
                }
            }

            ListTag sources = new ListTag();
            sourceIds.forEach(id -> sources.add(StringTag.valueOf(id.toString())));
            CompoundTag alchemyData = new CompoundTag();
            alchemyData.put("PowerSources", sources);
            alchemyData.putInt("MixerSpeed", Math.round(table.getTargetMixerSpeed()));
            data.put("ConfectAlchemy", alchemyData);
        }
    }

    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (accessor.getServerData().contains("ConfectAlchemy", 10)) {
            CompoundTag data = accessor.getServerData().getCompound("ConfectAlchemy");
            ListTag sourceIds = data.getList("PowerSources", 8);
            MutableComponent sources = Component.empty();

            for (int i = 0; i < sourceIds.size(); i++) {
                ResourceLocation id = ResourceLocation.tryParse(sourceIds.getString(i));
                if (id != null && BuiltInRegistries.BLOCK.containsKey(id)) {
                    if (!sources.getSiblings().isEmpty()) {
                        sources.append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
                    }

                    sources.append(
                            Component.translatable(
                                            BuiltInRegistries.BLOCK.get(id).getDescriptionId())
                                    .withStyle(ChatFormatting.WHITE));
                }
            }

            if (sources.getSiblings().isEmpty()) {
                sources.append(
                        Component.translatable("jade.confect.alchemy.no_power")
                                .withStyle(ChatFormatting.DARK_GRAY));
            }

            tooltip.add(
                    Component.translatable("jade.confect.alchemy.power_sources", sources)
                            .withStyle(ChatFormatting.GRAY));
            tooltip.add(
                    Component.translatable(
                                    "jade.confect.alchemy.mixer_speed",
                                    Component.literal(Integer.toString(data.getInt("MixerSpeed")))
                                            .withStyle(ChatFormatting.AQUA))
                            .withStyle(ChatFormatting.GRAY));
        }
    }

    public ResourceLocation getUid() {
        return UID;
    }
}
