package com.enderio.enderio.client;

import com.enderio.core.client.item.FluidBarDecorator;
import com.enderio.enderio.EnderIO;
import com.enderio.enderio.api.EnderIOAPI;
import com.enderio.enderio.api.conduits.model.RegisterConduitModelModifiersEvent;
import com.enderio.enderio.api.conduits.screen.RegisterConduitScreenTypesEvent;
import com.enderio.enderio.api.travel.RegisterTravelRenderersEvent;
import com.enderio.enderio.client.content.conduits.ConduitBreakParticle;
import com.enderio.enderio.client.content.conduits.ConduitBundleExtension;
import com.enderio.enderio.client.content.conduits.gui.screen_type.ConduitScreenTypes;
import com.enderio.enderio.client.content.conduits.gui.screen_type.EnergyConduitScreenType;
import com.enderio.enderio.client.content.conduits.gui.screen_type.FluidConduitScreenType;
import com.enderio.enderio.client.content.conduits.gui.screen_type.ItemConduitScreenType;
import com.enderio.enderio.client.content.conduits.gui.screen_type.RedstoneConduitScreenType;
import com.enderio.enderio.client.content.conduits.model.bundle.port.ConduitBaker;
import com.enderio.enderio.client.content.conduits.model.bundle.port.ConduitBlockStateModel;
import com.enderio.enderio.client.content.conduits.model.bundle.port.ConduitItemModel;
import com.enderio.enderio.client.content.conduits.model.facades.port.FacadeItemModel;
import com.enderio.enderio.client.content.conduits.model.modifier.RedstoneConduitModelModifier;
import com.enderio.enderio.client.content.enderface.EnderfaceRenderer;
import com.enderio.enderio.client.content.filters.fluid.ClientEnderFluidFilterTooltip;
import com.enderio.enderio.client.content.filters.item.ClientEnderItemFilterTooltip;
import com.enderio.enderio.client.content.filters.item.ClientExistingItemFilterTooltip;
import com.enderio.enderio.client.content.filters.item.ClientLimitedItemFilterTooltip;
import com.enderio.enderio.client.content.filters.soul.ClientEnderSoulFilterTooltip;
import com.enderio.enderio.client.content.glass.GlassIconDecorator;
import com.enderio.enderio.client.content.machines.IOOverlayBlockStateModel;
import com.enderio.enderio.client.content.misc_blocks.EnderSkullRenderer;
import com.enderio.enderio.client.content.paint.model.port.PaintedBlockStateModel;
import com.enderio.enderio.client.content.paint.model.port.PaintedItemModel;
import com.enderio.enderio.client.content.travel.TravelAnchorHud;
import com.enderio.enderio.client.content.travel.TravelAnchorRenderer;
import com.enderio.enderio.client.content.travel.TravelTargetRendering;
import com.enderio.enderio.client.foundation.item.SoulNameDecorator;
import com.enderio.enderio.client.foundation.model.IOConfigRealLevelWorkaroundBlockModel;
import com.enderio.enderio.client.foundation.particle.RangeParticle;
import com.enderio.enderio.client.foundation.renderer.feature.GhostBlockModelFeatureRenderer;
import com.enderio.enderio.client.foundation.widgets.ioconfig.IOConfigSceneRenderState;
import com.enderio.enderio.client.foundation.widgets.ioconfig.IOConfigSceneRenderer;
import com.enderio.enderio.content.filters.fluid.EnderFluidFilter;
import com.enderio.enderio.content.filters.item.existing.ExistingItemFilter;
import com.enderio.enderio.content.filters.item.general.EnderItemFilter;
import com.enderio.enderio.content.filters.item.limited.LimitedItemFilter;
import com.enderio.enderio.content.filters.soul.EnderSoulFilter;
import com.enderio.enderio.content.machines.capacitor_bank.CapacitorBankBlock;
import com.enderio.enderio.content.misc_blocks.skull.EnderSkullBlock;
import com.enderio.enderio.content.paint.block.PaintExtension;
import com.enderio.enderio.content.paint.block.PaintedBlock;
import com.enderio.enderio.foundation.block.MachineBlock;
import com.enderio.enderio.init.EIOBlockEntityRenderers;
import com.enderio.enderio.init.EIOBlockStateModels;
import com.enderio.enderio.init.EIOBlocks;
import com.enderio.enderio.init.EIOConditionalItemModelProperties;
import com.enderio.enderio.init.EIOConduitTypes;
import com.enderio.enderio.init.EIOEntityRenderers;
import com.enderio.enderio.init.EIOFluids;
import com.enderio.enderio.init.EIOItemModels;
import com.enderio.enderio.init.EIOItemTintSources;
import com.enderio.enderio.init.EIOItems;
import com.enderio.enderio.init.EIOMenuScreens;
import com.enderio.enderio.init.EIOParticleProviders;
import com.enderio.enderio.init.EIOParticles;
import com.enderio.enderio.init.EIOPipelineModifiers;
import com.enderio.enderio.init.EIOSpecialModelRenderers;
import com.enderio.enderio.init.EIOTravelTargets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.block.BuiltInBlockModels;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.BlockStateModelWrapper;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterBlockModelsEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterFeatureRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@EventBusSubscriber(value = Dist.CLIENT)
@Mod(value = EnderIO.MOD_ID, dist = Dist.CLIENT)
public class EnderIOClient {

    private static final Map<Item, Identifier> HANG_GLIDER_MODEL_LOCATION = new HashMap<>();
    //public static final Map<Item, BakedModel> GLIDER_MODELS = new HashMap<>();

    private static final Identifier TRAVEL_ANCHOR_BACKDROP_MODEL_LOCATION = Identifier.fromNamespaceAndPath(EnderIOAPI.MOD_ID, "block/travel_anchor_backdrop");
    public static final StandaloneModelKey<BlockModel> TRAVEL_ANCHOR_BACKDROP = new StandaloneModelKey<>(() -> "travel_anchor_backdrop");

    public EnderIOClient(IEventBus modEventBus, ModContainer modContainerr) {
        // TODO: Re-enable after config rework.
//        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        EIOPipelineModifiers.register(modEventBus);
        EIOConditionalItemModelProperties.register(modEventBus);
        EIOMenuScreens.register(modEventBus);
        EIOBlockEntityRenderers.register(modEventBus);
        EIOEntityRenderers.register(modEventBus);
        EIOSpecialModelRenderers.register(modEventBus);
        EIOItemTintSources.register(modEventBus);
        EIOParticleProviders.register(modEventBus);
        EIOBlockStateModels.register(modEventBus);
        EIOItemModels.register(modEventBus);
    }

    @SubscribeEvent
    public static void registerClientReloadListeners(AddClientReloadListenersEvent event) {
        // Provides proper access to the block atlas for ConduitBaker.ConduitMaterialBaker.
        event.addListener(EnderIO.id("conduit_baker"), ConduitBaker::reload);
    }

    @SubscribeEvent
    public static void registerPip(RegisterPictureInPictureRenderersEvent event) {
         event.register(IOConfigSceneRenderState.class, IOConfigSceneRenderer::new);
    }

    @SubscribeEvent
    public static void registerFeatureRenderers(RegisterFeatureRenderersEvent event) {
        event.register(GhostBlockModelFeatureRenderer.TYPE, new GhostBlockModelFeatureRenderer());
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        TravelTargetRendering.init();
        ConduitScreenTypes.init();
    }

    @SubscribeEvent
    public static void registerClientTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(EnderItemFilter.class, ClientEnderItemFilterTooltip::new);
        event.register(ExistingItemFilter.class, ClientExistingItemFilterTooltip::new);
        event.register(LimitedItemFilter.class, ClientLimitedItemFilterTooltip::new);
        event.register(EnderSoulFilter.class, ClientEnderSoulFilterTooltip::new);
        event.register(EnderFluidFilter.class, ClientEnderFluidFilterTooltip::new);
    }

    @SubscribeEvent
    public static void registerBlockColorHandlers(RegisterColorHandlersEvent.BlockTintSources event) {
//        event.register(ConduitFacadeColor.INSTANCE, EIOBlocks.CONDUIT_BUNDLE.get());
//
//        event.register(PaintedBlockColor.INSTANCE,
//            EIOBlocks.PAINTED_FENCE.get(),
//            EIOBlocks.PAINTED_FENCE_GATE.get(),
//            EIOBlocks.PAINTED_SAND.get(),
//            EIOBlocks.PAINTED_STAIRS.get(),
//            EIOBlocks.PAINTED_CRAFTING_TABLE.get(),
//            EIOBlocks.PAINTED_REDSTONE_BLOCK.get(),
//            EIOBlocks.PAINTED_TRAPDOOR.get(),
//            EIOBlocks.PAINTED_WOODEN_PRESSURE_PLATE.get(),
//            EIOBlocks.PAINTED_SLAB.get(),
//            EIOBlocks.PAINTED_GLOWSTONE.get(),
//            EIOBlocks.PAINTED_WALL.get());

        for (var glassBlocks : EIOBlocks.GLASS_BLOCKS.values()) {
            for (var entry : glassBlocks.COLORS.entrySet()) {
                event.register(List.of(BlockTintSources.constant(MapColor.DYE_TO_DEFAULT_COLOR.pick(entry.getKey()).col | 0xff000000)), entry.getValue().get());
            }
        }
    }

    // TODO: 1.21.4: Deal with the new item tint system
//    @SubscribeEvent
//    public static void registerItemColorHandlers(RegisterColorHandlersEvent.Item event) {
//        event.register(PaintedBlockColor.INSTANCE,
//            EIOBlocks.PAINTED_FENCE.get(),
//            EIOBlocks.PAINTED_FENCE_GATE.get(),
//            EIOBlocks.PAINTED_SAND.get(),
//            EIOBlocks.PAINTED_STAIRS.get(),
//            EIOBlocks.PAINTED_CRAFTING_TABLE.get(),
//            EIOBlocks.PAINTED_REDSTONE_BLOCK.get(),
//            EIOBlocks.PAINTED_TRAPDOOR.get(),
//            EIOBlocks.PAINTED_WOODEN_PRESSURE_PLATE.get(),
//            EIOBlocks.PAINTED_SLAB.get(),
//            EIOBlocks.PAINTED_GLOWSTONE.get(),
//            EIOBlocks.PAINTED_WALL.get());
//
//        for (var glassBlocks : EIOBlocks.GLASS_BLOCKS.values()) {
//            for (var entry : glassBlocks.COLORS.entrySet()) {
//                event.register((stack, tintIndex) -> entry.getKey().getMapColor().col, entry.getValue().asItem());
//            }
//        }
//    }

    @SubscribeEvent
    public static void additionalModels(ModelEvent.RegisterStandalone event) {
        // TODO: standalone models
//        Set<ResourceLocation> gliderModels = Minecraft.getInstance()
//                .getResourceManager()
//                .listResources("models/enderio_glider", rl -> rl.getPath().endsWith(".json"))
//                .keySet();
//
//        for (ResourceLocation gliderModelPath : gliderModels) {
//            Optional<Item> gliderItem = findGliderForModelRL(gliderModelPath);
//            if (gliderItem.isPresent()) {
//                ResourceLocation modelLookupLocation = ResourceLocation
//                        .fromNamespaceAndPath(gliderModelPath.getNamespace(), gliderModelPath.getPath()
//                                .substring("models/".length(), gliderModelPath.getPath().length() - 5));
//
//                ModelResourceLocation modelLocation = ModelResourceLocation.standalone(modelLookupLocation);
//                event.register(modelLocation);
//                HANG_GLIDER_MODEL_LOCATION.put(gliderItem.get(), modelLocation);
//            }
//        }
//
        event.register(TRAVEL_ANCHOR_BACKDROP, new SimpleUnbakedStandaloneModel<>(TRAVEL_ANCHOR_BACKDROP_MODEL_LOCATION, (model, baker, _) -> {
            var stateModel = new SingleVariant(SimpleModelWrapper.bake(baker, model, BlockModelRotation.IDENTITY));
            return new BlockStateModelWrapper(stateModel, List.of(), new Matrix4f());
        }));
    }

    @SubscribeEvent
    public static void itemDecorators(RegisterItemDecorationsEvent event) {
        event.register(EIOItems.SOUL_VIAL.get(), SoulNameDecorator.INSTANCE);
        event.register(EIOItems.BROKEN_SPAWNER.get(), SoulNameDecorator.INSTANCE);

        // Register tools
        event.register(EIOItems.LEVITATION_STAFF.get(), FluidBarDecorator.INSTANCE);

        // Register all glass blocks
        EIOBlocks.GLASS_BLOCKS.values()
                .forEach(blocks -> blocks.getAllBlocks()
                        .forEach(block -> event.register(block.get(), GlassIconDecorator.INSTANCE)));
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
//            if (event.getSkin(skin) instanceof PlayerRenderer playerRenderer) {
//                playerRenderer.addLayer(new ActiveGliderRenderLayer(playerRenderer));
//            }
        }
    }

    @SubscribeEvent
    public static void bakingCompleted(ModelEvent.BakingCompleted event) {
//        GLIDER_MODELS.clear();
//        HANG_GLIDER_MODEL_LOCATION.forEach((item, modelRL) -> {
//            var bakedModel = event.getModelManager().getStandaloneModel(modelRL);
//            GLIDER_MODELS.put(item, bakedModel);
//        });
//        HANG_GLIDER_MODEL_LOCATION.clear();
    }

    private static Optional<Item> findGliderForModelRL(Identifier rl) {
        String namespace = rl.getNamespace();
        String path = rl.getPath().substring("models/enderio_glider/".length(), rl.getPath().length() - 5);
        return Optional.of(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(namespace, path)));
    }

    @SubscribeEvent
    public static void registerBlockModels(RegisterBlockModelsEvent event) {
        BuiltInBlockModels.ModelFactory factory = (_, state) -> new IOConfigRealLevelWorkaroundBlockModel.Unbaked(state, Optional.empty());

        for (var block : EIOBlocks.BLOCKS.getEntries()) {
            if (block.get() instanceof MachineBlock<?>) {
                event.register(factory, block.get());
            }

            if (block.get() instanceof CapacitorBankBlock) {
                event.register(factory, block.get());
            }

            if (block.get() instanceof PaintedBlock) {
                event.register(factory, block.get());
            }
        }

        event.register(factory, EIOBlocks.CONDUIT_BUNDLE.get());
    }

    @SubscribeEvent
    public static void registerModelLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(EnderSkullRenderer.ENDER_SKULL,
                EnderSkullRenderer.EnderSkullModel::createMobHeadLayer);
    }

    @SubscribeEvent
    public static void registerEnderSkulls(EntityRenderersEvent.CreateSkullModels event) {
        event.registerSkullModel(EnderSkullBlock.EIOSkulls.ENDERMAN, entityModelSet -> new EnderSkullRenderer.EnderSkullModel(
                entityModelSet.bakeLayer(EnderSkullRenderer.ENDER_SKULL)), Identifier.withDefaultNamespace("textures/entity/enderman/enderman.png"));
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterHudLayersEvent event) {
        event.registerAbove(VanillaHudLayers.CROSSHAIR, EnderIO.id("anchor_hud"), TravelAnchorHud.INSTANCE);
    }

    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        Map<Fluid, FluidModel.Unbaked> fluidTypeToModel = new HashMap<>();

        for (Holder<Fluid> fluidType : EIOFluids.FLUIDS.fluidsRegister().getEntries()) {
            String name = Objects.requireNonNull(fluidType.key()).identifier().getPath();

            fluidTypeToModel.put(fluidType.value(), new FluidModel.Unbaked(
                new Material(EnderIO.id("block/" + name + "_still")),
                new Material(EnderIO.id("block/" + name + "_flowing")),
                null,
                null,
                null
            ));
        }

        for (Holder<Fluid> fluid : EIOFluids.FLUIDS.fluidsRegister().getEntries()) {
            FluidModel.Unbaked model = fluidTypeToModel.get(fluid.value());
            event.register(fluid.value(), model);
        }
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerBlock(ConduitBundleExtension.INSTANCE, EIOBlocks.CONDUIT_BUNDLE);
        for (var entry : EIOBlocks.PAINTED_BLOCKS) {
            event.registerBlock(PaintExtension.INSTANCE, entry.first());
        }
        event.registerBlock(PaintExtension.INSTANCE, EIOBlocks.PAINTED_TRAVEL_ANCHOR);

        for (var fluid : EIOFluids.FLUIDS.fluidsRegister().getEntries()) {
            event.registerFluid(new IClientFluidExtensions() {
                @Override
                public Identifier getRenderOverlayTexture(Minecraft mc) {
                    return EnderIO.id("textures/misc/" + fluid.getId().getPath() + ".png");
                }

            }, fluid);
        }
    }

    @SubscribeEvent
    public static void registerTravelRenderers(RegisterTravelRenderersEvent event) {
        event.register(EIOTravelTargets.TRAVEL_ANCHOR_TYPE.get(), TravelAnchorRenderer::new);
        event.register(EIOTravelTargets.ENDERFACE_TYPE.get(), EnderfaceRenderer::new);
    }

    // region Conduits

    @SubscribeEvent
    public static void registerConduitCoreModelModifiers(RegisterConduitModelModifiersEvent event) {
        event.register(EIOConduitTypes.REDSTONE.get(), RedstoneConduitModelModifier::new);
    }

    @SubscribeEvent
    public static void registerConduitScreenTypes(RegisterConduitScreenTypesEvent event) {
        event.register(EIOConduitTypes.ENERGY.get(), new EnergyConduitScreenType());
        event.register(EIOConduitTypes.FLUID.get(), new FluidConduitScreenType());
        event.register(EIOConduitTypes.REDSTONE.get(), new RedstoneConduitScreenType());
        event.register(EIOConduitTypes.ITEM.get(), new ItemConduitScreenType());
    }

    // endregion
}
