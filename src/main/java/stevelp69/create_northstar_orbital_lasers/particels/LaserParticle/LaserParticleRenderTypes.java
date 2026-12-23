package stevelp69.create_northstar_orbital_lasers.particels.LaserParticle;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.particle.ParticleRenderType;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureManager;

public class LaserParticleRenderTypes {
    public static final ParticleRenderType LASER_ADDITIVE = new ParticleRenderType() {
        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
            BufferBuilder bufferbuilder = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT.begin(tesselator, textureManager);

            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.depthMask(false);

            return bufferbuilder;
        }
    };
}
