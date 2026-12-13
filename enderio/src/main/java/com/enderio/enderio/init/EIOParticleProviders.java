package com.enderio.enderio.init;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.client.content.conduits.ConduitBreakParticle;
import com.enderio.enderio.client.foundation.particle.RangeParticle;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class EIOParticleProviders {
    private static final DependentDeferredRegister.ParticleProviders PARTICLE = DependentDeferredRegister.createParticleProviders(EnderIO.MOD_ID);

    public static void register(IEventBus bus) {
        PARTICLE.register(bus);
    }

    public static DeferredHolder<?, ?> RANGE_PARTICLE = PARTICLE.registerSpriteRegistration(EIOParticles.RANGE_PARTICLE, RangeParticle.Provider::new);
    public static DeferredHolder<?, ?> CONDUIT_BREAK = PARTICLE.registerProvider(EIOParticles.CONDUIT_BREAK, ConduitBreakParticle.Provider::new);
}
