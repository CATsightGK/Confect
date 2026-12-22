package io.github.catsightgk.confect.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

public class CandyCreeperEntity extends Creeper {
    private static final String LOLLIPOP_STALL_TAG = "LollipopStall";
    private int lollipopStallTicks;

    public CandyCreeperEntity(EntityType<? extends CandyCreeperEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void aiStep() {
        if (this.lollipopStallTicks > 0) {
            this.lollipopStallTicks--;
            this.setSwellDir(-1);
        }

        super.aiStep();
    }

    @Override
    public void ignite() {
        if (this.lollipopStallTicks <= 0) {
            super.ignite();
        }
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    public void stallWithLollipop(int ticks) {
        this.lollipopStallTicks = Math.max(this.lollipopStallTicks, ticks);
        this.setSwellDir(-1);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("LollipopStall", this.lollipopStallTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lollipopStallTicks = tag.getInt("LollipopStall");
    }
}
