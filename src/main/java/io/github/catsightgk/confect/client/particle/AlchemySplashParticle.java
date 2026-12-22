package io.github.catsightgk.confect.client.particle;

import io.github.catsightgk.confect.block.entity.AlchemyLiquidKind;
import io.github.catsightgk.confect.block.entity.AlchemyTableBlockEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;

public class AlchemySplashParticle extends TextureSheetParticle {
    private final AlchemyLiquidKind liquidKind;
    private final boolean translucent;
    private final SpriteSet sprites;
    private final float baseAlpha;

    protected AlchemySplashParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double xSpeed,
            double ySpeed,
            double zSpeed,
            SpriteSet sprites) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.sprites = sprites;
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        this.gravity = 0.09F;
        this.friction = 0.88F;
        this.lifetime = 7 + level.random.nextInt(5);
        this.quadSize = 0.12F * (level.random.nextFloat() * 0.6F + 0.25F);
        this.liquidKind = kindAt(level, BlockPos.containing(x, y, z));
        this.translucent = isTranslucent(this.liquidKind);
        this.setSprite(sprites.get(level.random));
        float[] color = color(this.liquidKind);
        this.setColor(color[0], color[1], color[2]);
        this.baseAlpha = this.translucent ? 0.72F : 1.0F;
        this.setAlpha(this.baseAlpha);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed) {
            this.setSpriteFromAge(this.sprites);
            float fade =
                    1.0F
                            - Math.max(
                                    0.0F,
                                    (this.age - this.lifetime * 0.6F) / (this.lifetime * 0.4F));
            this.setAlpha(this.baseAlpha * fade);
        }

        if (this.onGround) {
            this.remove();
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return this.translucent
                ? ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT
                : ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    private static AlchemyLiquidKind kindAt(ClientLevel level, BlockPos pos) {
        for (BlockPos candidate :
                BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 0, 1))) {
            if (level.getBlockEntity(candidate) instanceof AlchemyTableBlockEntity table) {
                return table.getLiquidKind();
            }
        }

        return AlchemyLiquidKind.WATER;
    }

    private static boolean isTranslucent(AlchemyLiquidKind kind) {
        return switch (kind) {
            case GRENADINE, WATER, CARAMEL -> true;
            default -> false;
        };
    }

    private static float[] color(AlchemyLiquidKind kind) {
        float[] base =
                switch (kind) {
                    case GRENADINE -> new float[] {0.95F, 0.16F, 0.15F};
                    case WATER -> new float[] {0.25F, 0.55F, 1.0F};
                    case CARAMEL -> new float[] {0.92F, 0.46F, 0.1F};
                    case MILK -> new float[] {0.95F, 0.95F, 0.88F};
                    case CHOCOLATE -> new float[] {0.45F, 0.2F, 0.08F};
                    case LIQUID_CANDY -> new float[] {0.9F, 0.4F, 0.77F};
                    case LAVA -> new float[] {1.0F, 0.32F, 0.02F};
                    case NONE -> new float[] {1.0F, 1.0F, 1.0F};
                };

        for (int i = 0; i < 3; i++) {
            base[i] += (1.0F - base[i]) * 0.35F;
        }

        return base;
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
            return new AlchemySplashParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
