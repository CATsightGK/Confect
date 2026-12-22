package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SugarBlock extends Block {
    public SugarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        boolean liquidCandy = player.getItemInHand(hand).is(CCItems.LIQUID_CANDY_BUCKET.get());
        if (!player.getItemInHand(hand).is(Items.LAVA_BUCKET)
                && !player.getItemInHand(hand).is(Items.FLINT_AND_STEEL)
                && !player.getItemInHand(hand).is(CCItems.CARAMEL_BUCKET.get())
                && !liquidCandy) {
            return InteractionResult.PASS;
        } else {
            CandyPortalBlock portal =
                    liquidCandy ? CCBlocks.LIQUID_CANDY_PORTAL.get() : CCBlocks.CANDY_PORTAL.get();
            BlockPos pourPos = pos.relative(hit.getDirection());
            if (!portal.trySpawnPortal(level, pourPos)) {
                ItemStack stack = player.getItemInHand(hand);
                if (stack.getItem() instanceof BucketItem bucket
                        && bucket.emptyContents(player, level, pourPos, hit)) {
                    if (!player.getAbilities().instabuild) {
                        player.setItemInHand(hand, Items.BUCKET.getDefaultInstance());
                    }

                    return InteractionResult.sidedSuccess(level.isClientSide);
                } else {
                    return InteractionResult.PASS;
                }
            } else {
                if (!player.getAbilities().instabuild
                        && (player.getItemInHand(hand).is(Items.LAVA_BUCKET)
                                || player.getItemInHand(hand).is(CCItems.CARAMEL_BUCKET.get())
                                || liquidCandy)) {
                    player.setItemInHand(hand, Items.BUCKET.getDefaultInstance());
                }

                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
    }
}
