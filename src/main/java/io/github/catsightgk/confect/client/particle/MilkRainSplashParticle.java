package io.github.catsightgk.confect.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class MilkRainSplashParticle extends TextureSheetParticle {
    private static final float[] CHOCOLATE = new float[] {0.612F, 0.357F, 0.235F};
    private static final float[] CREAM = new float[] {1.0F, 0.878F, 0.639F};

    protected MilkRainSplashParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double xSpeed,
            double ySpeed,
            double zSpeed,
            SpriteSet sprites) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.xd *= 0.3;
        this.yd = Math.random() * 0.2 + 0.1;
        this.zd *= 0.3;
        this.setSize(0.01F, 0.01F);
        this.gravity = 0.06F;
        this.lifetime = (int) (8.0 / (Math.random() * 0.8 + 0.2));
        float[] color = level.random.nextBoolean() ? CHOCOLATE : CREAM;
        this.setColor(color[0], color[1], color[2]);
        this.setSprite(sprites.get(level.random));
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.lifetime-- <= 0) {
            this.remove();
        } else {
            this.yd = this.yd - this.gravity;
            this.move(this.xd, this.yd, this.zd);
            this.xd *= 0.98;
            this.yd *= 0.98;
            this.zd *= 0.98;
            if (this.onGround) {
                if (Math.random() < 0.5) {
                    this.remove();
                }

                this.xd *= 0.7;
                this.zd *= 0.7;
            }

            BlockPos pos = BlockPos.containing(this.x, this.y, this.z);
            BlockState state = this.level.getBlockState(pos);
            FluidState fluid = this.level.getFluidState(pos);
            double surfaceHeight =
                    Math.max(
                            state.getCollisionShape(this.level, pos)
                                    .max(Axis.Y, this.x - pos.getX(), this.z - pos.getZ()),
                            (double) fluid.getHeight(this.level, pos));
            if (surfaceHeight > 0.0 && this.y < pos.getY() + surfaceHeight) {
                this.remove();
            }
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        public Particle createParticle(
                SimpleParticleType type,
                ClientLevel level,
                double x,
                double y,
                double z,
                double xSpeed,
                double ySpeed,
                double zSpeed) {
            return new MilkRainSplashParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
