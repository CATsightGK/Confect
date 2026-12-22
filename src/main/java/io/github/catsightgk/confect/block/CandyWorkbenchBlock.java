package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.menu.CandyWorkbenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public class CandyWorkbenchBlock extends Block {
    private final CandyWorkbenchBlock.CandyWorkbenchTheme theme;

    public CandyWorkbenchBlock(
            CandyWorkbenchBlock.CandyWorkbenchTheme theme, Properties properties) {
        super(properties);
        this.theme = theme;
    }

    public CandyWorkbenchBlock.CandyWorkbenchTheme theme() {
        return this.theme;
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (!level.isClientSide && !player.isShiftKeyDown()) {
            if (player instanceof ServerPlayer serverPlayer) {
                NetworkHooks.openScreen(serverPlayer, this.menuProvider(level, pos), pos);
            }

            return InteractionResult.CONSUME;
        } else {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    private MenuProvider menuProvider(Level level, BlockPos pos) {
        Component title = Component.translatable(this.getDescriptionId());
        return new SimpleMenuProvider(
                (id, inventory, player) ->
                        new CandyWorkbenchMenu(
                                id, inventory, ContainerLevelAccess.create(level, pos), this.theme),
                title);
    }

    public static enum CandyWorkbenchTheme {
        MARSHMALLOW(15902408, 16774138, 11951497, "marshmallow_workbench_normal"),
        MARSHMALLOW_LIGHT(15915216, 16774383, 12946833, "marshmallow_workbench_light"),
        MARSHMALLOW_DARK(14520949, 16036502, 10310224, "marshmallow_workbench_dark"),
        MILK_CHOCOLATE(7290658, 13207890, 3875092),
        WHITE_CHOCOLATE(15391158, 16774616, 10124106),
        DARK_CHOCOLATE(2955024, 7027496, 1444359),
        WHITE_HARD_CANDY(15921895, 16777215, 12100750),
        RED_HARD_CANDY(13184824, 16771304, 8396328),
        GREEN_HARD_CANDY(4565061, 15532008, 2518057),
        WHITE_RED_HARD_CANDY(15195605, 14239053, 9250096),
        WHITE_GREEN_HARD_CANDY(15199197, 5814363, 3044399),
        RED_GREEN_HARD_CANDY(13186622, 5023823, 7676711),
        RED_GUMMY(15747656, 16751515, 9313829),
        ORANGE_GUMMY(16747062, 16760954, 10373150),
        YELLOW_GUMMY(16767306, 16773792, 11040276),
        WHITE_GUMMY(16773574, 16777215, 11967338),
        GREEN_GUMMY(8182083, 13107098, 4095776);

        private final int baseColor;
        private final int lightColor;
        private final int darkColor;
        private final String guiTextureName;

        private CandyWorkbenchTheme(int baseColor, int lightColor, int darkColor) {
            this(baseColor, lightColor, darkColor, null);
        }

        private CandyWorkbenchTheme(
                int baseColor, int lightColor, int darkColor, String guiTextureName) {
            this.baseColor = baseColor;
            this.lightColor = lightColor;
            this.darkColor = darkColor;
            this.guiTextureName = guiTextureName;
        }

        public int id() {
            return this.ordinal();
        }

        public int baseColor() {
            return this.baseColor;
        }

        public int lightColor() {
            return this.lightColor;
        }

        public int darkColor() {
            return this.darkColor;
        }

        public String guiTextureName() {
            return this.guiTextureName;
        }

        public static CandyWorkbenchBlock.CandyWorkbenchTheme byId(int id) {
            CandyWorkbenchBlock.CandyWorkbenchTheme[] values = values();
            return id >= 0 && id < values.length ? values[id] : MARSHMALLOW;
        }
    }
}
