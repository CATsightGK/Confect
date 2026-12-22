package io.github.catsightgk.confect.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.catsightgk.confect.Confect;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class ForkGeometryRenderer {
    public static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/item/fork_3d.png");
    private static final float TEXTURE_SIZE = 64.0F;
    private static final float CENTER_X = 3.0F;
    private static final float CENTER_Y = 13.875F;
    private static final ForkGeometryRenderer.Cuboid[] CUBOIDS =
            new ForkGeometryRenderer.Cuboid[] {
                cuboid(
                        0.5F,
                        23.5F,
                        -1.25F,
                        5.5F,
                        27.5F,
                        1.5F,
                        uv(18.0F, 7.0F, 23.0F, 11.0F),
                        uv(24.0F, 25.0F, 27.0F, 29.0F),
                        uv(18.0F, 11.0F, 23.0F, 15.0F),
                        uv(14.0F, 26.0F, 17.0F, 30.0F),
                        uv(19.0F, 26.0F, 14.0F, 23.0F),
                        uv(24.0F, 23.0F, 19.0F, 26.0F)),
                cuboid(
                        1.5F,
                        -14.5F,
                        -1.0F,
                        4.5F,
                        5.5F,
                        1.0F,
                        uv(4.0F, 16.0F, 7.0F, 36.0F),
                        uv(10.0F, 16.0F, 12.0F, 36.0F),
                        uv(7.0F, 16.0F, 10.0F, 36.0F),
                        uv(12.0F, 16.0F, 14.0F, 36.0F),
                        uv(23.0F, 31.0F, 20.0F, 29.0F),
                        uv(32.0F, 20.0F, 29.0F, 22.0F)),
                cuboid(
                        1.0F,
                        5.5F,
                        -1.5F,
                        5.0F,
                        9.5F,
                        1.5F,
                        uv(23.0F, 7.0F, 27.0F, 11.0F),
                        uv(26.0F, 15.0F, 29.0F, 19.0F),
                        uv(23.0F, 11.0F, 27.0F, 15.0F),
                        uv(17.0F, 26.0F, 20.0F, 30.0F),
                        uv(24.0F, 29.0F, 20.0F, 26.0F),
                        uv(31.0F, 7.0F, 27.0F, 10.0F)),
                cuboid(
                        1.5F,
                        9.5F,
                        -1.0F,
                        4.5F,
                        23.5F,
                        1.0F,
                        uv(7.0F, 19.0F, 10.0F, 33.0F),
                        uv(5.0F, 2.0F, 7.0F, 16.0F),
                        uv(7.0F, 2.0F, 10.0F, 16.0F),
                        uv(5.0F, 2.0F, 7.0F, 16.0F),
                        uv(5.0F, 2.0F, 2.0F, 0.0F),
                        uv(8.0F, 0.0F, 5.0F, 2.0F)),
                cuboid(
                        0.5F,
                        -16.0F,
                        -1.5F,
                        5.5F,
                        -12.0F,
                        1.5F,
                        uv(14.0F, 19.0F, 19.0F, 23.0F),
                        uv(27.0F, 10.0F, 30.0F, 14.0F),
                        uv(19.0F, 19.0F, 24.0F, 23.0F),
                        uv(27.0F, 25.0F, 30.0F, 29.0F),
                        uv(29.0F, 22.0F, 24.0F, 19.0F),
                        uv(29.0F, 22.0F, 24.0F, 25.0F)),
                cuboid(
                        -2.75F,
                        25.75F,
                        -0.75F,
                        8.75F,
                        28.25F,
                        0.75F,
                        uv(14.0F, 16.0F, 26.0F, 19.0F),
                        uv(29.0F, 14.0F, 31.0F, 17.0F),
                        uv(18.0F, 0.0F, 30.0F, 3.0F),
                        uv(29.0F, 17.0F, 31.0F, 20.0F),
                        uv(30.0F, 5.0F, 18.0F, 3.0F),
                        uv(30.0F, 5.0F, 18.0F, 7.0F)),
                cuboid(
                        -2.75F,
                        28.25F,
                        -0.75F,
                        -1.25F,
                        43.75F,
                        0.75F,
                        uv(11.0F, 1.0F, 12.0F, 16.0F),
                        uv(10.0F, 1.0F, 11.0F, 16.0F),
                        uv(13.0F, 1.0F, 14.0F, 16.0F),
                        uv(12.0F, 1.0F, 13.0F, 16.0F),
                        uv(12.0F, 1.0F, 11.0F, 0.0F),
                        uv(13.0F, 0.0F, 12.0F, 1.0F)),
                cuboid(
                        2.25F,
                        28.25F,
                        -0.75F,
                        3.75F,
                        43.75F,
                        0.75F,
                        uv(15.0F, 1.0F, 16.0F, 16.0F),
                        uv(14.0F, 1.0F, 15.0F, 16.0F),
                        uv(17.0F, 1.0F, 18.0F, 16.0F),
                        uv(16.0F, 1.0F, 17.0F, 16.0F),
                        uv(16.0F, 1.0F, 15.0F, 0.0F),
                        uv(17.0F, 0.0F, 16.0F, 1.0F)),
                cuboid(
                        7.25F,
                        28.25F,
                        -0.75F,
                        8.75F,
                        43.75F,
                        0.75F,
                        uv(1.0F, 17.0F, 2.0F, 32.0F),
                        uv(0.0F, 17.0F, 1.0F, 32.0F),
                        uv(3.0F, 17.0F, 4.0F, 32.0F),
                        uv(2.0F, 17.0F, 3.0F, 32.0F),
                        uv(2.0F, 17.0F, 1.0F, 16.0F),
                        uv(3.0F, 16.0F, 2.0F, 17.0F))
            };

    private ForkGeometryRenderer() {}

    public static void renderCentered(
            PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        render(poseStack, buffer, packedLight, true, false);
    }

    public static void renderRaw(
            PoseStack poseStack, MultiBufferSource buffer, int packedLight, boolean foil) {
        render(poseStack, buffer, packedLight, false, foil);
    }

    private static void render(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            boolean centered,
            boolean foil) {
        RenderType renderType = RenderType.entityCutoutNoCull(TEXTURE);
        VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(buffer, renderType, true, foil);
        Pose pose = poseStack.last();

        for (ForkGeometryRenderer.Cuboid cuboid : CUBOIDS) {
            renderCuboid(pose, consumer, packedLight, cuboid, centered);
        }
    }

    private static void renderCuboid(
            Pose pose,
            VertexConsumer consumer,
            int light,
            ForkGeometryRenderer.Cuboid cube,
            boolean centered) {
        float offsetX = centered ? 3.0F : 0.0F;
        float offsetY = centered ? 13.875F : 0.0F;
        float x1 = (cube.x1 - offsetX) / 16.0F;
        float y1 = (cube.y1 - offsetY) / 16.0F;
        float z1 = cube.z1 / 16.0F;
        float x2 = (cube.x2 - offsetX) / 16.0F;
        float y2 = (cube.y2 - offsetY) / 16.0F;
        float z2 = cube.z2 / 16.0F;
        quad(
                pose,
                consumer,
                light,
                cube.north,
                0.0F,
                0.0F,
                -1.0F,
                x2,
                y1,
                z1,
                x1,
                y1,
                z1,
                x1,
                y2,
                z1,
                x2,
                y2,
                z1);
        quad(
                pose, consumer, light, cube.east, 1.0F, 0.0F, 0.0F, x2, y1, z2, x2, y1, z1, x2, y2,
                z1, x2, y2, z2);
        quad(
                pose,
                consumer,
                light,
                cube.south,
                0.0F,
                0.0F,
                1.0F,
                x1,
                y1,
                z2,
                x2,
                y1,
                z2,
                x2,
                y2,
                z2,
                x1,
                y2,
                z2);
        quad(
                pose, consumer, light, cube.west, -1.0F, 0.0F, 0.0F, x1, y1, z1, x1, y1, z2, x1, y2,
                z2, x1, y2, z1);
        quad(
                pose, consumer, light, cube.up, 0.0F, 1.0F, 0.0F, x1, y2, z2, x2, y2, z2, x2, y2,
                z1, x1, y2, z1);
        quad(
                pose, consumer, light, cube.down, 0.0F, -1.0F, 0.0F, x1, y1, z1, x2, y1, z1, x2, y1,
                z2, x1, y1, z2);
    }

    private static void quad(
            Pose pose,
            VertexConsumer consumer,
            int light,
            ForkGeometryRenderer.Uv uv,
            float normalX,
            float normalY,
            float normalZ,
            float... vertices) {
        float u1 = uv.u1 / 64.0F;
        float v1 = uv.v1 / 64.0F;
        float u2 = uv.u2 / 64.0F;
        float v2 = uv.v2 / 64.0F;
        vertex(
                pose,
                consumer,
                light,
                vertices[0],
                vertices[1],
                vertices[2],
                u1,
                v2,
                normalX,
                normalY,
                normalZ);
        vertex(
                pose,
                consumer,
                light,
                vertices[3],
                vertices[4],
                vertices[5],
                u2,
                v2,
                normalX,
                normalY,
                normalZ);
        vertex(
                pose,
                consumer,
                light,
                vertices[6],
                vertices[7],
                vertices[8],
                u2,
                v1,
                normalX,
                normalY,
                normalZ);
        vertex(
                pose,
                consumer,
                light,
                vertices[9],
                vertices[10],
                vertices[11],
                u1,
                v1,
                normalX,
                normalY,
                normalZ);
    }

    private static void vertex(
            Pose pose,
            VertexConsumer consumer,
            int light,
            float x,
            float y,
            float z,
            float u,
            float v,
            float normalX,
            float normalY,
            float normalZ) {
        Matrix4f matrix = pose.pose();
        Matrix3f normal = pose.normal();
        consumer.vertex(matrix, x, y, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(normal, normalX, normalY, normalZ)
                .endVertex();
    }

    private static ForkGeometryRenderer.Uv uv(float u1, float v1, float u2, float v2) {
        return new ForkGeometryRenderer.Uv(u1, v1, u2, v2);
    }

    private static ForkGeometryRenderer.Cuboid cuboid(
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            ForkGeometryRenderer.Uv north,
            ForkGeometryRenderer.Uv east,
            ForkGeometryRenderer.Uv south,
            ForkGeometryRenderer.Uv west,
            ForkGeometryRenderer.Uv up,
            ForkGeometryRenderer.Uv down) {
        return new ForkGeometryRenderer.Cuboid(
                x1, y1, z1, x2, y2, z2, north, east, south, west, up, down);
    }

    private record Cuboid(
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            ForkGeometryRenderer.Uv north,
            ForkGeometryRenderer.Uv east,
            ForkGeometryRenderer.Uv south,
            ForkGeometryRenderer.Uv west,
            ForkGeometryRenderer.Uv up,
            ForkGeometryRenderer.Uv down) {}

    private record Uv(float u1, float v1, float u2, float v2) {}
}
