package com.enderio.enderio.client;

import com.enderio.enderio.EnderIO;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;

import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.pipeline.PipelineModifier;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EIOPipelineModifiers {

    private static final DeferredRegister<PipelineModifier> PIPELINE_MODIFIERS = DeferredRegister.create(NeoForgeClientRegistries.Keys.RENDER_PIPELINE_MODIFIER, EnderIO.MOD_ID);

    /**
     * Force ENTITY_CUTOUT, ENTITY_CUTOUT_CULLED and ENTITY_SOLID to blend.
     */
    public static final DeferredHolder<PipelineModifier, PipelineModifier> FORCE_TRANSLUCENT = PIPELINE_MODIFIERS.register("force_translucent",
        () -> (pipeline, name) -> {
            if (pipeline == RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.CUTOUT, null)) ||
                pipeline == RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.CUTOUT_CULL, null)) ||
                pipeline == RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.SOLID, null)))
            {
                return pipeline.toBuilder()
                    .withLocation(name)
                    .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                    .build();
            }
            return pipeline;
        });


    public static void register(IEventBus bus) {
        PIPELINE_MODIFIERS.register(bus);
    }


}
