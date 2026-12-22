package io.github.catsightgk.confect.client.renderer.entity;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.entity.CandyWolfEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;

public class CandyWolfRenderer extends WolfRenderer {
    private static final ResourceLocation WILD =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/wolfcandy.png");
    private static final ResourceLocation ANGRY =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/entity/wolf_angrycandy.png");
    private static final ResourceLocation TAME =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/entity/wolf_tamecandy.png");
    private static final ResourceLocation TAME_READY =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/entity/wolf_tamecandy2.png");

    public CandyWolfRenderer(Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Wolf entity) {
        if (entity instanceof CandyWolfEntity wolf) {
            if (wolf.isTame()) {
                return wolf.getFurTime() < 1 ? TAME_READY : TAME;
            } else {
                return wolf.isAngry() ? ANGRY : WILD;
            }
        } else {
            return WILD;
        }
    }
}
