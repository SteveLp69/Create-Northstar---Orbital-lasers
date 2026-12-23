package stevelp69.create_northstar_orbital_lasers.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class NorthstarDimensionLinker {

    private static final Map<ResourceKey<Level>, ResourceKey<Level>> ORBIT_TO_SURFACE = new HashMap<>();
    private static final Map<ResourceKey<Level>, ResourceKey<Level>> SURFACE_TO_ORBIT = new HashMap<>();

    static {
        register("northstar", "earth_orbit", "minecraft", "overworld");

        register("northstar", "mars_orbit", "northstar", "mars");

        register("northstar", "mercury_orbit", "northstar", "mercury");

        register("northstar", "venus_orbit", "northstar", "venus");
    }

    private static void register(String orbitModId, String orbitPath, String surfaceModId, String surfacePath) {
        ResourceKey<Level> orbitKey = ResourceKey.create(
                Registries.DIMENSION,
                ResourceLocation.fromNamespaceAndPath(orbitModId, orbitPath)
        );
        ResourceKey<Level> surfaceKey = ResourceKey.create(
                Registries.DIMENSION,
                ResourceLocation.fromNamespaceAndPath(surfaceModId, surfacePath)
        );

        ORBIT_TO_SURFACE.put(orbitKey, surfaceKey);
        SURFACE_TO_ORBIT.put(surfaceKey, orbitKey);
    }

    public static Optional<ResourceKey<Level>> getSurfaceDimension(ResourceKey<Level> currentDimension) {
        return Optional.ofNullable(ORBIT_TO_SURFACE.get(currentDimension));
    }

    public static Optional<ResourceKey<Level>> getOrbitDimension(ResourceKey<Level> currentDimension) {
        return Optional.ofNullable(SURFACE_TO_ORBIT.get(currentDimension));
    }

    public static boolean isOrbit(ResourceKey<Level> currentDimension) {
        return ORBIT_TO_SURFACE.containsKey(currentDimension);
    }
}
