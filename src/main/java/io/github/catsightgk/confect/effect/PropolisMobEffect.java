package io.github.catsightgk.confect.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class PropolisMobEffect extends MobEffect {
    public PropolisMobEffect() {
        super(MobEffectCategory.HARMFUL, 15185981);
        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                "D43B7B37-8CF5-4A2E-A119-06D36B6559C6",
                -0.3,
                Operation.MULTIPLY_TOTAL);
    }
}
