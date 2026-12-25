package ruby.bamboo.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class PetalParticle extends SingleQuadParticle {
    private final float rotSpeed;
    private final float swayPhase;

    public PetalParticle(ClientLevel level, double x, double y, double z,
            double r, double g, double b, TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
        if (r >= 0.0D && r <= 1.0D && g >= 0.0D && g <= 1.0D && b >= 0.0D && b <= 1.0D && (r + g + b) > 0.0D) {
            this.rCol = (float) r;
            this.gCol = (float) g;
            this.bCol = (float) b;
        }
        this.quadSize = 0.09F + this.random.nextFloat() * 0.05F;
        this.lifetime = 80 + this.random.nextInt(60);
        this.gravity = 0.04F;
        this.xd = PetalWind.getWindX();
        this.yd = -0.025D - this.random.nextDouble() * 0.015D;
        this.zd = PetalWind.getWindZ();
        this.rotSpeed = (this.random.nextFloat() - 0.5F) * 0.08F;
        this.swayPhase = this.random.nextFloat() * (float) (Math.PI * 2.0D);
        this.roll = this.random.nextFloat() * (float) (Math.PI * 2.0D);
        this.oRoll = this.roll;
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.removed) {
            return;
        }
        this.oRoll = this.roll;
        this.roll += this.rotSpeed;
        double sway = Math.sin(this.age * 0.12D + this.swayPhase) * 0.008D;
        this.xd = this.xd * 0.96D + (PetalWind.getWindX() + sway) * 0.04D;
        this.zd = this.zd * 0.96D + (PetalWind.getWindZ() + sway) * 0.04D;
        if (this.onGround) {
            this.age += 3;
        }
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level,
                double x, double y, double z, double xAux, double yAux, double zAux, RandomSource random) {
            return new PetalParticle(level, x, y, z, xAux, yAux, zAux, this.sprites.get(random));
        }
    }
}
