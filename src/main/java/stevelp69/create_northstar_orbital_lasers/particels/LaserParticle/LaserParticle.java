package stevelp69.create_northstar_orbital_lasers.particels.LaserParticle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;

public class LaserParticle extends TextureSheetParticle {
    protected LaserParticle(ClientLevel level, double x, double y, double z, double r, double g, double b, float size, int lifetime) {
        super(level, x, y, z);
        this.rCol = (float) r;
        this.gCol = (float) g;
        this.bCol = (float) b;
        this.quadSize *= size;

        this.lifetime = lifetime;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return LaserParticleRenderTypes.LASER_ADDITIVE;
    }

    @Override
    public void tick() {
        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }

    public static class Provider implements ParticleProvider<LaserParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(LaserParticleOptions type, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            LaserParticle particle = new LaserParticle(level, x, y, z, type.getR(), type.getG(), type.getB(), type.getSize(), type.getLifetime());
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}
