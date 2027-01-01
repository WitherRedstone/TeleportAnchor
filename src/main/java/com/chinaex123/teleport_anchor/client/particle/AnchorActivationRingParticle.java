package com.chinaex123.teleport_anchor.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

public final class AnchorActivationRingParticle extends TextureSheetParticle {
    private static final float START_HALF_SIZE = .26F;
    private static final float END_HALF_SIZE = 2.05F;
    private final float scale;

    private AnchorActivationRingParticle(ClientLevel level, double x, double y, double z, float scale) {
        super(level, x, y, z);
        this.scale = scale;
        lifetime = 21;
        hasPhysics = false;
        setSize(2 * END_HALF_SIZE * scale, .02F);
    }

    public static AnchorActivationRingParticle create(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                                      double size, double unusedY, double unusedZ) {
        float scale = size > 0 ? (float) Math.min(size, 1) : 1;
        return new AnchorActivationRingParticle(level, x, y, z, scale);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void render(VertexConsumer vertices, Camera camera, float partialTick) {
        float elapsed = age + partialTick;
        float progress = Mth.clamp(elapsed / lifetime, 0, 1);
        float remaining = 1 - progress;
        float halfSize = scale * Mth.lerp(1 - remaining * remaining, START_HALF_SIZE, END_HALF_SIZE);
        float opacity = Math.min(elapsed / 2, 1) * remaining;

        var view = camera.getPosition();
        float cx = (float) (x - view.x);
        float cy = (float) (y - view.y);
        float cz = (float) (z - view.z);

        vertex(vertices, cx - halfSize, cy, cz + halfSize, getU0(), getV1(), opacity);
        vertex(vertices, cx + halfSize, cy, cz + halfSize, getU1(), getV1(), opacity);
        vertex(vertices, cx + halfSize, cy, cz - halfSize, getU1(), getV0(), opacity);
        vertex(vertices, cx - halfSize, cy, cz - halfSize, getU0(), getV0(), opacity);
    }

    private static void vertex(VertexConsumer vertices, float x, float y, float z, float u, float v, float opacity) {
        vertices.addVertex(x, y, z).setUv(u, v).setColor(1F, 1F, 1F, opacity).setLight(LightTexture.FULL_BRIGHT);
    }
}
