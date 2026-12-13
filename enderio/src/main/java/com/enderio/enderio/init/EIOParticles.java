package com.enderio.enderio.init;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.foundation.particle.ConduitBreakParticleOption;
import com.enderio.enderio.foundation.particle.ConduitBreakParticleType;
import com.enderio.enderio.foundation.particle.RangeParticleData;
import com.enderio.enderio.foundation.particle.RangeParticleType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EIOParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister
            .create(Registries.PARTICLE_TYPE, EnderIO.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, ParticleType<RangeParticleData>> RANGE_PARTICLE = PARTICLE_TYPES
            .register("range_particle", RangeParticleType::new);

    public static final DeferredHolder<ParticleType<?>, ParticleType<ConduitBreakParticleOption>> CONDUIT_BREAK = PARTICLE_TYPES
            .register("conduit_break", ConduitBreakParticleType::new);

    public static void register(IEventBus bus) {
        PARTICLE_TYPES.register(bus);
    }

}
