package io.github.catsightgk.confect.block;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public class LegacyLeavesBlock extends Block {
    public static final BooleanProperty CHECK_DECAY = BooleanProperty.create("check_decay");
    public static final BooleanProperty DECAYABLE = BooleanProperty.create("decayable");
    public static final EnumProperty<LegacyLeavesBlock.LeafVariant> VARIANT =
            EnumProperty.create("variant", LegacyLeavesBlock.LeafVariant.class);

    public LegacyLeavesBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(
                this.stateDefinition
                        .any()
                        .setValue(CHECK_DECAY, false)
                        .setValue(DECAYABLE, true)
                        .setValue(VARIANT, LegacyLeavesBlock.LeafVariant.OAK));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(CHECK_DECAY, DECAYABLE, VARIANT);
    }

    public static enum LeafVariant implements StringRepresentable {
        OAK("oak"),
        SPRUCE("spruce"),
        BIRCH("birch"),
        JUNGLE("jungle");

        private final String serializedName;

        private LeafVariant(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }
    }
}
