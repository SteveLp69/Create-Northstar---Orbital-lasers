package stevelp69.create_northstar_orbital_lasers.particels.LaserParticle;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class LaserParticleType extends ParticleType<LaserParticleOptions> {
    public LaserParticleType() {
        super(false); // false = wird bei niedrigen Partikeleinstellungen nicht standardmäßig ausgeblendet
    }

    @Override
    public MapCodec<LaserParticleOptions> codec() {
        return LaserParticleOptions.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, LaserParticleOptions> streamCodec() {
        return LaserParticleOptions.STREAM_CODEC;
    }
}