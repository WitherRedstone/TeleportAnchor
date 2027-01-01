package com.chinaex123.teleport_anchor.common.init;

import com.chinaex123.teleport_anchor.TeleportAnchor;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface TAParticles {
    DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, TeleportAnchor.MODID);

    DeferredHolder<ParticleType<?>, SimpleParticleType> ACTIVATION_RING =
            PARTICLES.register("activation_ring", () -> new SimpleParticleType(false));

    static void register(IEventBus bus) {
        PARTICLES.register(bus);
    }
}
