package stevelp69.create_northstar_orbital_lasers.particels;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;
import stevelp69.create_northstar_orbital_lasers.particels.LaserParticle.LaserParticleType;

import java.util.function.Supplier;
import static stevelp69.create_northstar_orbital_lasers.Create_northstar_orbital_lasers.MODID;

public class ParticleTypes {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, MODID);

    public static final Supplier<LaserParticleType> LASER_PARTICLE =
            PARTICLE_TYPES.register("laser_particle", LaserParticleType::new);
}
