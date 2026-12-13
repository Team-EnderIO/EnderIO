package com.enderio.enderio.init;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.client.content.paint.PaintedSandRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class EIOEntityRenderers {
    public static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS = DependentDeferredRegister.createEntityRenderers(EnderIO.MOD_ID);

    public static void register(IEventBus eventBus) {
        ENTITY_RENDERERS.register(eventBus);
    }

    public static DeferredHolder<?, ?> PAINTED_SAND = ENTITY_RENDERERS.registerRenderer(EIOEntities.PAINTED_SAND, PaintedSandRenderer::new);
}
