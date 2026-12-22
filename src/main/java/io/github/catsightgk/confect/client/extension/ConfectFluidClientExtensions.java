package io.github.catsightgk.confect.client.extension;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.catsightgk.confect.Confect;
import java.util.function.Consumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer.FogMode;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import org.joml.Vector3f;

public final class ConfectFluidClientExtensions {
    private static final ResourceLocation GRENADINE_STILL =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "block/grenadine_static");
    private static final ResourceLocation GRENADINE_FLOWING =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "block/grenadine_flow");
    private static final ResourceLocation CARAMEL_STILL =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "block/caramel_static");
    private static final ResourceLocation LIQUID_CHOCOLATE_STILL =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "block/liquid_chocolate_still");
    private static final ResourceLocation LIQUID_CHOCOLATE_FLOWING =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "block/liquid_chocolate_flow");
    private static final ResourceLocation LIQUID_CANDY_STILL =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "block/liquid_candy_still");
    private static final ResourceLocation LIQUID_CANDY_FLOWING =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "block/liquid_candy_flow");
    private static final ResourceLocation GRENADINE_UNDERWATER =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/misc/grenadine_underwater.png");
    private static final ResourceLocation CARAMEL_UNDERWATER =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/misc/caramel_underwater.png");
    private static final Vector3f GRENADINE_FOG = color(15870249);
    private static final Vector3f CARAMEL_FOG = color(9519104);
    private static final Vector3f LIQUID_CHOCOLATE_FOG = color(4729623);
    private static final Vector3f LIQUID_CANDY_FOG = color(15103178);

    private ConfectFluidClientExtensions() {}

    public static void initializeGrenadine(Consumer<IClientFluidTypeExtensions> consumer) {

        consumer.accept(
                new IClientFluidTypeExtensions() {
                    @Override
                    public ResourceLocation getStillTexture() {
                        return ConfectFluidClientExtensions.GRENADINE_STILL;
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return ConfectFluidClientExtensions.GRENADINE_FLOWING;
                    }

                    @Override
                    public int getTintColor() {
                        return -1325400065;
                    }

                    @Override
                    public ResourceLocation getOverlayTexture() {
                        return ConfectFluidClientExtensions.GRENADINE_UNDERWATER;
                    }

                    @Override
                    public Vector3f modifyFogColor(
                            Camera camera,
                            float partialTick,
                            ClientLevel level,
                            int renderDistance,
                            float darkenWorldAmount,
                            Vector3f fluidFogColor) {
                        return new Vector3f(ConfectFluidClientExtensions.GRENADINE_FOG);
                    }

                    @Override
                    public void modifyFogRender(
                            Camera camera,
                            FogMode mode,
                            float renderDistance,
                            float partialTick,
                            float nearDistance,
                            float farDistance,
                            FogShape shape) {
                        ConfectFluidClientExtensions.renderVanillaWaterFog(
                                renderDistance, shape, 48.0F);
                    }
                });
    }

    public static void initializeCaramel(Consumer<IClientFluidTypeExtensions> consumer) {

        consumer.accept(
                new IClientFluidTypeExtensions() {
                    @Override
                    public ResourceLocation getStillTexture() {
                        return ConfectFluidClientExtensions.CARAMEL_STILL;
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return ConfectFluidClientExtensions.CARAMEL_STILL;
                    }

                    @Override
                    public int getTintColor() {
                        return -1325400065;
                    }

                    @Override
                    public ResourceLocation getOverlayTexture() {
                        return ConfectFluidClientExtensions.CARAMEL_UNDERWATER;
                    }

                    @Override
                    public Vector3f modifyFogColor(
                            Camera camera,
                            float partialTick,
                            ClientLevel level,
                            int renderDistance,
                            float darkenWorldAmount,
                            Vector3f fluidFogColor) {
                        return new Vector3f(ConfectFluidClientExtensions.CARAMEL_FOG);
                    }

                    @Override
                    public void modifyFogRender(
                            Camera camera,
                            FogMode mode,
                            float renderDistance,
                            float partialTick,
                            float nearDistance,
                            float farDistance,
                            FogShape shape) {
                        ConfectFluidClientExtensions.renderVanillaWaterFog(
                                renderDistance, shape, 48.0F);
                    }
                });
    }

    public static void initializeChocolate(Consumer<IClientFluidTypeExtensions> consumer) {

        consumer.accept(
                new IClientFluidTypeExtensions() {
                    @Override
                    public ResourceLocation getStillTexture() {
                        return ConfectFluidClientExtensions.LIQUID_CHOCOLATE_STILL;
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return ConfectFluidClientExtensions.LIQUID_CHOCOLATE_FLOWING;
                    }

                    @Override
                    public int getTintColor() {
                        return -1;
                    }

                    @Override
                    public Vector3f modifyFogColor(
                            Camera camera,
                            float partialTick,
                            ClientLevel level,
                            int renderDistance,
                            float darkenWorldAmount,
                            Vector3f fluidFogColor) {
                        return new Vector3f(ConfectFluidClientExtensions.LIQUID_CHOCOLATE_FOG);
                    }

                    @Override
                    public void modifyFogRender(
                            Camera camera,
                            FogMode mode,
                            float renderDistance,
                            float partialTick,
                            float nearDistance,
                            float farDistance,
                            FogShape shape) {
                        ConfectFluidClientExtensions.renderVanillaLavaFog(
                                camera, renderDistance, shape);
                    }
                });
    }

    public static void initializeCandy(Consumer<IClientFluidTypeExtensions> consumer) {

        consumer.accept(
                new IClientFluidTypeExtensions() {
                    @Override
                    public ResourceLocation getStillTexture() {
                        return ConfectFluidClientExtensions.LIQUID_CANDY_STILL;
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return ConfectFluidClientExtensions.LIQUID_CANDY_FLOWING;
                    }

                    @Override
                    public int getTintColor() {
                        return -1;
                    }

                    @Override
                    public Vector3f modifyFogColor(
                            Camera camera,
                            float partialTick,
                            ClientLevel level,
                            int renderDistance,
                            float darkenWorldAmount,
                            Vector3f fluidFogColor) {
                        return new Vector3f(ConfectFluidClientExtensions.LIQUID_CANDY_FOG);
                    }

                    @Override
                    public void modifyFogRender(
                            Camera camera,
                            FogMode mode,
                            float renderDistance,
                            float partialTick,
                            float nearDistance,
                            float farDistance,
                            FogShape shape) {
                        ConfectFluidClientExtensions.renderVanillaLavaFog(
                                camera, renderDistance, shape);
                    }
                });
    }

    private static void renderVanillaWaterFog(
            float renderDistance, FogShape shape, float maxDistance) {
        RenderSystem.setShaderFogStart(-8.0F);
        RenderSystem.setShaderFogEnd(Math.min(maxDistance, renderDistance));
        RenderSystem.setShaderFogShape(shape);
    }

    private static Vector3f color(int rgb) {
        return new Vector3f(
                (rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F);
    }

    private static void renderVanillaLavaFog(Camera camera, float renderDistance, FogShape shape) {
        if (camera.getEntity().isSpectator()) {
            RenderSystem.setShaderFogStart(-8.0F);
            RenderSystem.setShaderFogEnd(renderDistance * 0.5F);
        } else if (camera.getEntity() instanceof LivingEntity living
                && living.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            RenderSystem.setShaderFogStart(0.0F);
            RenderSystem.setShaderFogEnd(3.0F);
        } else {
            RenderSystem.setShaderFogStart(0.25F);
            RenderSystem.setShaderFogEnd(1.0F);
        }

        RenderSystem.setShaderFogShape(shape);
    }
}
