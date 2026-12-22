package io.github.catsightgk.confect.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.block.FacingModelBlock;
import io.github.catsightgk.confect.block.MarshmallowChestBlock;
import io.github.catsightgk.confect.block.entity.MarshmallowChestBlockEntity;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.ChestType;

public class MarshmallowChestRenderer implements BlockEntityRenderer<MarshmallowChestBlockEntity> {
    private static final MarshmallowChestRenderer.Box SINGLE_BODY =
            box(
                    1.0F,
                    0.0F,
                    2.0F,
                    15.0F,
                    10.0F,
                    16.0F,
                    16.0F,
                    uv(0.0F, 7.0F, 3.5F, 9.5F),
                    uv(7.0F, 0.0F, 10.5F, 2.5F),
                    uv(7.0F, 2.5F, 10.5F, 5.0F),
                    uv(3.5F, 7.0F, 7.0F, 9.5F),
                    uv(3.5F, 3.5F, 0.0F, 0.0F),
                    uv(3.5F, 3.5F, 0.0F, 7.0F));
    private static final MarshmallowChestRenderer.Box SINGLE_LID =
            box(
                    1.0F,
                    10.0F,
                    2.0F,
                    15.0F,
                    15.0F,
                    16.0F,
                    16.0F,
                    uv(7.0F, 5.0F, 10.5F, 6.25F),
                    uv(7.0F, 6.25F, 10.5F, 7.5F),
                    uv(7.0F, 7.5F, 10.5F, 8.75F),
                    uv(7.0F, 8.75F, 10.5F, 10.0F),
                    uv(7.0F, 3.5F, 3.5F, 0.0F),
                    uv(7.0F, 3.5F, 3.5F, 7.0F));
    private static final MarshmallowChestRenderer.Box SINGLE_LOCK =
            box(
                    7.0F,
                    8.0F,
                    1.0F,
                    9.0F,
                    12.0F,
                    2.0F,
                    16.0F,
                    uv(0.0F, 9.5F, 0.5F, 10.5F),
                    uv(1.0F, 9.5F, 1.25F, 10.5F),
                    uv(0.5F, 9.5F, 1.0F, 10.5F),
                    uv(1.25F, 9.5F, 1.5F, 10.5F),
                    uv(2.0F, 9.75F, 1.5F, 9.5F),
                    uv(2.5F, 9.5F, 2.0F, 9.75F));
    private static final MarshmallowChestRenderer.Box DOUBLE_BODY_VISUAL_LEFT =
            box(
                    1.0F,
                    0.0F,
                    1.0F,
                    16.0F,
                    10.0F,
                    15.0F,
                    64.0F,
                    uv(15.0F, 42.0F, 30.0F, 52.0F),
                    uv(45.0F, 0.0F, 59.0F, 10.0F),
                    uv(0.0F, 42.0F, 15.0F, 52.0F),
                    uv(45.0F, 10.0F, 59.0F, 20.0F),
                    uv(30.0F, 14.0F, 15.0F, 0.0F),
                    uv(45.0F, 14.0F, 30.0F, 28.0F));
    private static final MarshmallowChestRenderer.Box DOUBLE_LID_VISUAL_LEFT =
            box(
                    1.0F,
                    10.0F,
                    1.0F,
                    16.0F,
                    15.0F,
                    15.0F,
                    64.0F,
                    uv(45.0F, 40.0F, 60.0F, 45.0F),
                    uv(0.0F, 52.0F, 14.0F, 57.0F),
                    uv(45.0F, 45.0F, 60.0F, 50.0F),
                    uv(14.0F, 52.0F, 28.0F, 57.0F),
                    uv(45.0F, 28.0F, 30.0F, 14.0F),
                    uv(45.0F, 28.0F, 30.0F, 14.0F));
    private static final MarshmallowChestRenderer.Box DOUBLE_LOCK_VISUAL_LEFT =
            box(
                    15.0F,
                    8.0F,
                    0.0F,
                    16.0F,
                    12.0F,
                    1.0F,
                    64.0F,
                    uv(56.0F, 55.0F, 57.0F, 59.0F),
                    uv(0.0F, 57.0F, 1.0F, 61.0F),
                    uv(1.0F, 57.0F, 2.0F, 61.0F),
                    uv(2.0F, 57.0F, 3.0F, 61.0F),
                    uv(29.0F, 53.0F, 28.0F, 52.0F),
                    uv(30.0F, 52.0F, 29.0F, 53.0F));
    private static final MarshmallowChestRenderer.Box DOUBLE_BODY_VISUAL_RIGHT =
            box(
                    0.0F,
                    0.0F,
                    1.0F,
                    15.0F,
                    10.0F,
                    15.0F,
                    64.0F,
                    uv(0.0F, 42.0F, 15.0F, 52.0F),
                    uv(45.0F, 20.0F, 59.0F, 30.0F),
                    uv(15.0F, 42.0F, 30.0F, 52.0F),
                    uv(45.0F, 30.0F, 59.0F, 40.0F),
                    uv(15.0F, 14.0F, 0.0F, 0.0F),
                    uv(45.0F, 0.0F, 30.0F, 14.0F));
    private static final MarshmallowChestRenderer.Box DOUBLE_LID_VISUAL_RIGHT =
            box(
                    0.0F,
                    10.0F,
                    1.0F,
                    15.0F,
                    15.0F,
                    15.0F,
                    64.0F,
                    uv(30.0F, 48.0F, 45.0F, 53.0F),
                    uv(28.0F, 53.0F, 42.0F, 58.0F),
                    uv(45.0F, 50.0F, 60.0F, 55.0F),
                    uv(42.0F, 55.0F, 56.0F, 60.0F),
                    uv(45.0F, 14.0F, 30.0F, 0.0F),
                    uv(45.0F, 14.0F, 30.0F, 0.0F));
    private static final MarshmallowChestRenderer.Box DOUBLE_LOCK_VISUAL_RIGHT =
            box(
                    0.0F,
                    8.0F,
                    0.0F,
                    1.0F,
                    12.0F,
                    1.0F,
                    64.0F,
                    uv(3.0F, 57.0F, 4.0F, 61.0F),
                    uv(4.0F, 57.0F, 5.0F, 61.0F),
                    uv(5.0F, 57.0F, 6.0F, 61.0F),
                    uv(6.0F, 57.0F, 7.0F, 61.0F),
                    uv(43.0F, 54.0F, 42.0F, 53.0F),
                    uv(44.0F, 53.0F, 43.0F, 54.0F));

    public MarshmallowChestRenderer(Context context) {}

    public void render(
            MarshmallowChestBlockEntity chest,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int packedLight,
            int packedOverlay) {
        Direction facing = chest.getBlockState().getValue(FacingModelBlock.FACING);
        ChestType type = chest.getBlockState().getValue(MarshmallowChestBlock.TYPE);
        float openness = combinedOpenness(chest, type, partialTick);
        openness = 1.0F - (float) Math.pow(1.0F - openness, 3.0);
        String textureName =
                chest.theme().textureName()
                        + (type == ChestType.SINGLE ? "_custom_single.png" : "_custom_double.png");
        ResourceLocation texture =
                ResourceLocation.fromNamespaceAndPath(
                        Confect.MODID, "textures/entity/chest/" + textureName);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        if (type == ChestType.SINGLE) {
            renderBox(poseStack, consumer, SINGLE_BODY, null, true, packedLight, packedOverlay);
            renderAnimatedGroup(
                    poseStack,
                    consumer,
                    SINGLE_LID,
                    SINGLE_LOCK,
                    8.0F,
                    10.0F,
                    16.0F,
                    null,
                    openness,
                    packedLight,
                    packedOverlay);
        } else if (type == ChestType.RIGHT) {
            renderBox(
                    poseStack,
                    consumer,
                    DOUBLE_BODY_VISUAL_RIGHT,
                    Direction.WEST,
                    true,
                    packedLight,
                    packedOverlay);
            renderAnimatedGroup(
                    poseStack,
                    consumer,
                    DOUBLE_LID_VISUAL_RIGHT,
                    DOUBLE_LOCK_VISUAL_RIGHT,
                    0.0F,
                    10.0F,
                    15.0F,
                    Direction.WEST,
                    openness,
                    packedLight,
                    packedOverlay);
        } else {
            renderBox(
                    poseStack,
                    consumer,
                    DOUBLE_BODY_VISUAL_LEFT,
                    Direction.EAST,
                    true,
                    packedLight,
                    packedOverlay);
            renderAnimatedGroup(
                    poseStack,
                    consumer,
                    DOUBLE_LID_VISUAL_LEFT,
                    DOUBLE_LOCK_VISUAL_LEFT,
                    16.0F,
                    10.0F,
                    15.0F,
                    Direction.EAST,
                    openness,
                    packedLight,
                    packedOverlay);
        }

        poseStack.popPose();
    }

    private static void renderAnimatedGroup(
            PoseStack poseStack,
            VertexConsumer consumer,
            MarshmallowChestRenderer.Box lid,
            MarshmallowChestRenderer.Box lock,
            float pivotX,
            float pivotY,
            float pivotZ,
            Direction seam,
            float openness,
            int packedLight,
            int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(pivotX / 16.0F, pivotY / 16.0F, pivotZ / 16.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(openness * 90.0F));
        poseStack.translate(-pivotX / 16.0F, -pivotY / 16.0F, -pivotZ / 16.0F);
        renderBox(poseStack, consumer, lid, seam, openness > 0.001F, packedLight, packedOverlay);
        renderBox(poseStack, consumer, lock, seam, true, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void renderBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            MarshmallowChestRenderer.Box box,
            Direction skippedFace,
            boolean renderDown,
            int packedLight,
            int packedOverlay) {
        for (Direction face : Direction.values()) {
            if (face != skippedFace && (face != Direction.DOWN || renderDown)) {
                renderFace(poseStack.last(), consumer, box, face, packedLight, packedOverlay);
            }
        }
    }

    private static void renderFace(
            Pose pose,
            VertexConsumer consumer,
            MarshmallowChestRenderer.Box box,
            Direction face,
            int packedLight,
            int packedOverlay) {
        float x0 = box.x0 / 16.0F;
        float y0 = box.y0 / 16.0F;
        float z0 = box.z0 / 16.0F;
        float x1 = box.x1 / 16.0F;
        float y1 = box.y1 / 16.0F;
        float z1 = box.z1 / 16.0F;

        float[][] vertices =
                switch (face) {
                    case DOWN ->
                            new float[][] {{x0, y0, z1}, {x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}};
                    case UP ->
                            new float[][] {{x0, y1, z0}, {x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}};
                    case NORTH ->
                            new float[][] {{x1, y1, z0}, {x1, y0, z0}, {x0, y0, z0}, {x0, y1, z0}};
                    case SOUTH ->
                            new float[][] {{x0, y1, z1}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}};
                    case WEST ->
                            new float[][] {{x0, y1, z0}, {x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}};
                    case EAST ->
                            new float[][] {{x1, y1, z1}, {x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}};
                };
        MarshmallowChestRenderer.Uv uv = box.uvs.get(face);
        float[][] texture =
                new float[][] {
                    {uv.u0 / box.textureSize, uv.v0 / box.textureSize},
                    {uv.u0 / box.textureSize, uv.v1 / box.textureSize},
                    {uv.u1 / box.textureSize, uv.v1 / box.textureSize},
                    {uv.u1 / box.textureSize, uv.v0 / box.textureSize}
                };

        for (int index = 0; index < 4; index++) {
            consumer.vertex(pose.pose(), vertices[index][0], vertices[index][1], vertices[index][2])
                    .color(255, 255, 255, 255)
                    .uv(texture[index][0], texture[index][1])
                    .overlayCoords(packedOverlay)
                    .uv2(packedLight)
                    .normal(pose.normal(), face.getStepX(), face.getStepY(), face.getStepZ())
                    .endVertex();
        }
    }

    private static float combinedOpenness(
            MarshmallowChestBlockEntity chest, ChestType type, float partialTick) {
        float openness = chest.getOpenNess(partialTick);
        if (type != ChestType.SINGLE && chest.getLevel() != null) {
            Direction connection = MarshmallowChestBlock.connectedDirection(chest.getBlockState());
            if (chest.getLevel().getBlockEntity(chest.getBlockPos().relative(connection))
                    instanceof MarshmallowChestBlockEntity other) {
                openness = Math.max(openness, other.getOpenNess(partialTick));
            }

            return openness;
        } else {
            return openness;
        }
    }

    private static MarshmallowChestRenderer.Uv uv(float u0, float v0, float u1, float v1) {
        return new MarshmallowChestRenderer.Uv(u0, v0, u1, v1);
    }

    private static MarshmallowChestRenderer.Box box(
            float x0,
            float y0,
            float z0,
            float x1,
            float y1,
            float z1,
            float textureSize,
            MarshmallowChestRenderer.Uv north,
            MarshmallowChestRenderer.Uv east,
            MarshmallowChestRenderer.Uv south,
            MarshmallowChestRenderer.Uv west,
            MarshmallowChestRenderer.Uv up,
            MarshmallowChestRenderer.Uv down) {
        Map<Direction, MarshmallowChestRenderer.Uv> uvs = new EnumMap<>(Direction.class);
        uvs.put(Direction.NORTH, north);
        uvs.put(Direction.EAST, east);
        uvs.put(Direction.SOUTH, south);
        uvs.put(Direction.WEST, west);
        uvs.put(Direction.UP, up);
        uvs.put(Direction.DOWN, down);
        return new MarshmallowChestRenderer.Box(x0, y0, z0, x1, y1, z1, textureSize, uvs);
    }

    private record Box(
            float x0,
            float y0,
            float z0,
            float x1,
            float y1,
            float z1,
            float textureSize,
            Map<Direction, MarshmallowChestRenderer.Uv> uvs) {}

    private record Uv(float u0, float v0, float u1, float v1) {}
}
