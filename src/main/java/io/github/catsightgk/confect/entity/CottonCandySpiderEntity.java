package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.registry.CCMobEffects;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class CottonCandySpiderEntity extends Spider {
    public CottonCandySpiderEntity(
            EntityType<? extends CottonCandySpiderEntity> type, Level level) {
        super(type, level);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType reason,
            @Nullable SpawnGroupData spawnData,
            @Nullable CompoundTag tag) {
        return spawnData;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!CandyTargeting.canAttackEntity(target)) {
            this.setTarget(null);
            return false;
        } else if (super.doHurtTarget(target)) {
            if (target instanceof LivingEntity living) {
                int seconds = this.level().getDifficulty() == Difficulty.HARD ? 15 : 7;
                living.addEffect(
                        new MobEffectInstance(CCMobEffects.CLOYING.get(), seconds * 20), this);
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.6F;
    }
}
