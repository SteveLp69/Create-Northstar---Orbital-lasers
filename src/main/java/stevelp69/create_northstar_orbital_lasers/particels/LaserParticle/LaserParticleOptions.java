package stevelp69.create_northstar_orbital_lasers.particels.LaserParticle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import stevelp69.create_northstar_orbital_lasers.particels.ParticleTypes;

public class LaserParticleOptions implements ParticleOptions {
    private final float r, g, b, alpha, size;
    private final int lifetime;

    public static final MapCodec<LaserParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("r").forGetter(p -> p.r),
                    Codec.FLOAT.fieldOf("g").forGetter(p -> p.g),
                    Codec.FLOAT.fieldOf("b").forGetter(p -> p.b),
                    Codec.FLOAT.fieldOf("alpha").forGetter(p -> p.alpha),
                    Codec.FLOAT.fieldOf("size").forGetter(p -> p.size),
                    Codec.INT.fieldOf("lifetime").forGetter(p -> p.lifetime)
            ).apply(instance, LaserParticleOptions::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, LaserParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, p -> p.r,
            ByteBufCodecs.FLOAT, p -> p.g,
            ByteBufCodecs.FLOAT, p -> p.b,
            ByteBufCodecs.FLOAT, p -> p.alpha,
            ByteBufCodecs.FLOAT, p -> p.size,
            ByteBufCodecs.INT, p -> p.lifetime,
            LaserParticleOptions::new
    );

    public LaserParticleOptions(float r, float g, float b, float alpha, float size, int lifetime) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.alpha = alpha;
        this.size = size;
        this.lifetime = lifetime;
    }

    @Override
    public ParticleType<?> getType() {
        return ParticleTypes.LASER_PARTICLE.get();
    }

    public float getR() { return r; }
    public float getG() { return g; }
    public float getB() { return b; }
    public float getAlpha() { return alpha; }
    public float getSize() { return size; }
    public int getLifetime() { return lifetime; }
}
