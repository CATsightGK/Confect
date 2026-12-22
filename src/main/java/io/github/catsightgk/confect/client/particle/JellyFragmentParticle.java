package io.github.catsightgk.confect.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public final class JellyFragmentParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private final float baseAlpha;

    private JellyFragmentParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double xSpeed,
            double ySpeed,
            double zSpeed,
            SpriteSet sprites,
            float red,
            float green,
            float blue) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.sprites = sprites;
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        this.gravity = 0.7F;
        this.friction = 0.84F;
        this.lifetime = 14 + this.random.nextInt(9);
        this.quadSize = 0.075F + this.random.nextFloat() * 0.055F;
        this.baseAlpha = 0.68F;
        this.setColor(red, green, blue);
        this.setAlpha(this.baseAlpha);
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);
        float fadeStart = this.lifetime * 0.55F;
        if (this.age > fadeStart) {
            this.setAlpha(
                    this.baseAlpha
                            * Math.max(
                                    0.0F,
                                    (this.lifetime - this.age) / (this.lifetime - fadeStart)));
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        private final float red;
        private final float green;
        private final float blue;

        public Provider(SpriteSet sprites, float red, float green, float blue) {
            this.sprites = sprites;
            this.red = red;
            this.green = green;
            this.blue = blue;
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
            return new JellyFragmentParticle(
                    level,
                    x,
                    y,
                    z,
                    xSpeed,
                    ySpeed,
                    zSpeed,
                    this.sprites,
                    this.red,
                    this.green,
                    this.blue);
        }
    }
}
