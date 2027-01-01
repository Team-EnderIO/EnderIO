package com.enderio.modded_conduits.tests.appeng;

import appeng.api.util.AECableType;
import com.enderio.enderio.api.EnderIORegistries;
import com.enderio.enderio.api.conduits.Conduit;
import com.enderio.enderio.content.conduits.ConduitBlockItem;
import com.enderio.enderio.content.conduits.bundle.ConduitBundleBlockEntity;
import com.enderio.enderio.content.conduits.network.ConduitNetworkSavedData;
import com.enderio.enderio.content.paint.BlockPaintData;
import com.enderio.enderio.init.EIOConduits;
import com.enderio.enderio.init.EIODataComponents;
import com.enderio.enderio.init.EIOItems;
import com.enderio.modded_conduits.common.modules.appeng.AE2ConduitsModule;
import com.enderio.modded_conduits.common.modules.appeng.MEConduitNodeData;
import com.enderio.modded_conduits.common.modules.refinedstorage.RSConduitNodeData;
import com.enderio.modded_conduits.common.modules.refinedstorage.RefinedStorageCommonModule;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@ExtendWith(EphemeralTestServerProvider.class)
public class MEConduitFacadePlacementTests {

    private static final UUID FAKE_PLAYER_UUID = UUID.fromString("4d6b6e4d-5e5b-4a8e-9b99-82f2d2361538");

    @Test
    public void meConduitPlacedIntoFacadeOnlyBundle_initializesNodeJoinsNetworkAndSaves(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            Holder<Conduit<?, ?>> denseMeConduit = getDenseMeConduit(server);
            BlockPos facadePos = new BlockPos(0, 80, 0);
            BlockPos neighborPos = facadePos.east();

            // 1. Place a painted conduit facade alone, then tick so ConduitBundleBlockEntity#onLoad runs.
            placeBlockItem(level, createPaintedFacade(), facadePos, Direction.UP);
            tickLevel(server, level);

            ConduitBundleBlockEntity facadeBundle = requireBundle(level, facadePos);
            Assertions.assertTrue(facadeBundle.hasFacade());
            Assertions.assertTrue(facadeBundle.getConduits().isEmpty());

            // 2. Place a dense ME conduit next to it and tick so its AE2 grid node is created.
            placeBlockItem(level, ConduitBlockItem.getStackFor(denseMeConduit, 1), neighborPos, Direction.UP);
            tickLevel(server, level);
            tickLevel(server, level);

            ConduitBundleBlockEntity neighborBundle = requireBundle(level, neighborPos);
            MEConduitNodeData neighborData = neighborBundle.getConduitNode(denseMeConduit).getNodeData(MEConduitNodeData.TYPE);
            Assertions.assertNotNull(neighborData);
            Assertions.assertTrue(neighborData.isMainNodeInitialized());
            Assertions.assertNotNull(neighborData.getGridNode(null));

            // 3. Place a dense ME conduit into the already-loaded facade-only block (simulates player right-click).
            useItemOnBlock(level, ConduitBlockItem.getStackFor(denseMeConduit, 1), facadePos, Direction.WEST);
            tickLevel(server, level);
            tickLevel(server, level);

            // 4. Verify the AE2 node is initialized and joined the adjacent ME network.
            MEConduitNodeData facadeMeData = facadeBundle.getConduitNode(denseMeConduit).getNodeData(MEConduitNodeData.TYPE);
            Assertions.assertNotNull(facadeMeData, "MEConduitNodeData should be present");
            // 5. Trigger SavedData save FIRST or after checking node — check both node init and SavedData save!
            assertSaveSucceeds(server, level, facadeBundle);
            Assertions.assertTrue(facadeMeData.isMainNodeInitialized(),
                "ME conduit placed into an already-loaded facade-only bundle must initialize its AE2 managed node");
            Assertions.assertNotNull(facadeMeData.getGridNode(null),
                "ME conduit placed into an already-loaded facade-only bundle must create its AE2 grid node");
            Assertions.assertSame(
                neighborData.getGridNode(null).getGrid(),
                facadeMeData.getGridNode(null).getGrid(),
                "ME conduit placed into a facade-only bundle must join the adjacent ME grid");
        });
    }

    @Test
    public void meConduitReaddedAfterRemovingOnlyConduitFromFacadeBundle_initializesAndSaves(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            Holder<Conduit<?, ?>> denseMeConduit = getDenseMeConduit(server);
            BlockPos pos = new BlockPos(4, 80, 0);

            // Place ME conduit + facade and let onLoad run.
            placeBlockItem(level, ConduitBlockItem.getStackFor(denseMeConduit, 1), pos, Direction.UP);
            ConduitBundleBlockEntity bundle = requireBundle(level, pos);
            bundle.setFacadeProvider(createPaintedFacade());
            tickLevel(server, level);

            // Remove the only conduit, leaving an already-loaded facade-only bundle.
            bundle.removeConduit(denseMeConduit, stack -> {});
            Assertions.assertTrue(bundle.hasFacade());
            Assertions.assertTrue(bundle.getConduits().isEmpty());
            tickLevel(server, level);

            // Place the ME conduit back into the facade-only bundle.
            useItemOnBlock(level, ConduitBlockItem.getStackFor(denseMeConduit, 1), pos, Direction.UP);
            tickLevel(server, level);
            tickLevel(server, level);

            MEConduitNodeData data = bundle.getConduitNode(denseMeConduit).getNodeData(MEConduitNodeData.TYPE);
            Assertions.assertNotNull(data);
            Assertions.assertTrue(data.isMainNodeInitialized());
            Assertions.assertNotNull(data.getGridNode(null));

            assertSaveSucceeds(server, level, bundle);
        });
    }

    @Test
    public void meConduitPlacedIntoFreshBlock_savesBeforeOnLoadAndJoinsNetworkAfterTick(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            Holder<Conduit<?, ?>> denseMeConduit = getDenseMeConduit(server);
            BlockPos existingPos = new BlockPos(8, 80, 0);
            BlockPos freshPos = existingPos.east();

            // Existing ME conduit already loaded and ticked.
            placeBlockItem(level, ConduitBlockItem.getStackFor(denseMeConduit, 1), existingPos, Direction.UP);
            tickLevel(server, level);
            tickLevel(server, level);

            ConduitBundleBlockEntity existingBundle = requireBundle(level, existingPos);
            MEConduitNodeData existingData = existingBundle.getConduitNode(denseMeConduit).getNodeData(MEConduitNodeData.TYPE);
            Assertions.assertNotNull(existingData);
            Assertions.assertNotNull(existingData.getGridNode(null));

            // Place a fresh ME conduit next to it and immediately save BEFORE ticking (before onLoad runs).
            placeBlockItem(level, ConduitBlockItem.getStackFor(denseMeConduit, 1), freshPos, Direction.WEST);
            ConduitBundleBlockEntity freshBundle = requireBundle(level, freshPos);

            assertSaveSucceeds(server, level, freshBundle);

            // Now tick and verify the fresh conduit creates its AE2 node and joins the existing grid.
            tickLevel(server, level);
            tickLevel(server, level);

            MEConduitNodeData freshData = freshBundle.getConduitNode(denseMeConduit).getNodeData(MEConduitNodeData.TYPE);
            Assertions.assertNotNull(freshData);
            Assertions.assertTrue(freshData.isMainNodeInitialized());
            Assertions.assertNotNull(freshData.getGridNode(null));
            Assertions.assertSame(
                existingData.getGridNode(null).getGrid(),
                freshData.getGridNode(null).getGrid());
        });
    }

    @Test
    public void uninitializedMeConduitNodeData_encodesAndDecodesSafely(MinecraftServer server) {
        var ops = server.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        var uninitialized = new MEConduitNodeData();
        Assertions.assertFalse(uninitialized.isMainNodeInitialized());

        var encoded = MEConduitNodeData.CODEC.codec().encodeStart(ops, uninitialized);
        Assertions.assertTrue(encoded.isSuccess(), () -> "Encoding uninitialized MEConduitNodeData failed: " + encoded.error());

        var decoded = MEConduitNodeData.CODEC.codec().parse(ops, encoded.getOrThrow());
        Assertions.assertTrue(decoded.isSuccess(), () -> "Decoding uninitialized MEConduitNodeData failed: " + decoded.error());
        Assertions.assertFalse(decoded.getOrThrow().isMainNodeInitialized());
    }

    @Test
    public void rsConduitPlacedIntoFacadeOnlyBundle_initializesNode(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            Holder<Conduit<?, ?>> rsConduit = server.registryAccess()
                .lookupOrThrow(EnderIORegistries.Keys.CONDUIT)
                .getOrThrow(RefinedStorageCommonModule.ConduitKeys.RS);
            BlockPos facadePos = new BlockPos(0, 82, 0);

            placeBlockItem(level, createPaintedFacade(), facadePos, Direction.UP);
            tickLevel(server, level);

            useItemOnBlock(level, ConduitBlockItem.getStackFor(rsConduit, 1), facadePos, Direction.UP);
            tickLevel(server, level);

            ConduitBundleBlockEntity bundle = requireBundle(level, facadePos);
            RSConduitNodeData rsData = bundle.getConduitNode(rsConduit).getNodeData(RSConduitNodeData.TYPE);
            Assertions.assertNotNull(rsData, "RSConduitNodeData should be initialized via onCreated");
            Assertions.assertTrue(rsData.isAccessible(), "RS conduit in facade-only block should be accessible");
        });
    }

    @Test
    public void meConduitUpgradedToDenseInFacadeOnlyBundle_initializesDenseNodeAndSaves(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            Holder<Conduit<?, ?>> normalMe = server.registryAccess()
                .lookupOrThrow(EnderIORegistries.Keys.CONDUIT)
                .getOrThrow(AE2ConduitsModule.NORMAL);
            Holder<Conduit<?, ?>> denseMe = getDenseMeConduit(server);
            BlockPos pos = new BlockPos(2, 82, 0);

            placeBlockItem(level, createPaintedFacade(), pos, Direction.UP);
            tickLevel(server, level);

            useItemOnBlock(level, ConduitBlockItem.getStackFor(normalMe, 1), pos, Direction.UP);
            tickLevel(server, level);

            // Upgrade normal ME conduit to dense ME conduit in the facade bundle.
            useItemOnBlock(level, ConduitBlockItem.getStackFor(denseMe, 1), pos, Direction.UP);
            tickLevel(server, level);
            tickLevel(server, level);

            ConduitBundleBlockEntity bundle = requireBundle(level, pos);
            MEConduitNodeData data = bundle.getConduitNode(denseMe).getNodeData(MEConduitNodeData.TYPE);
            Assertions.assertNotNull(data);
            Assertions.assertTrue(data.isMainNodeInitialized());
            Assertions.assertNotNull(data.getGridNode(null));
            Assertions.assertEquals(AECableType.DENSE_SMART, data.getCableConnectionType(Direction.NORTH));

            assertSaveSucceeds(server, level, bundle);
        });
    }

    @Test
    public void meConduitRemovedBeforeFirstTickInFacadeBundle_doesNotCrashOnTick(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            Holder<Conduit<?, ?>> denseMe = getDenseMeConduit(server);
            Holder<Conduit<?, ?>> itemConduit = server.registryAccess()
                .lookupOrThrow(EnderIORegistries.Keys.CONDUIT)
                .getOrThrow(EIOConduits.ITEM);
            BlockPos pos = new BlockPos(6, 82, 0);

            placeBlockItem(level, createPaintedFacade(), pos, Direction.UP);
            tickLevel(server, level);

            ConduitBundleBlockEntity bundle = requireBundle(level, pos);
            useItemOnBlock(level, ConduitBlockItem.getStackFor(itemConduit, 1), pos, Direction.UP);
            useItemOnBlock(level, ConduitBlockItem.getStackFor(denseMe, 1), pos, Direction.UP);

            // Remove the ME conduit on the SAME tick before AE2's onFirstTick callback executes.
            bundle.removeConduit(denseMe, stack -> {});

            // Ticking must not throw NPE from a stale onFirstTick callback on the deflated holder.
            Assertions.assertDoesNotThrow(() -> {
                tickLevel(server, level);
                tickLevel(server, level);
            });
            assertSaveSucceeds(server, level, bundle);
        });
    }

    @Test
    public void meConduitInFacadeBundle_survivesChunkUnloadAndReload(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            Holder<Conduit<?, ?>> denseMe = getDenseMeConduit(server);
            BlockPos facadePos = new BlockPos(10, 82, 0);
            BlockPos neighborPos = facadePos.east();

            // Place facade-only bundle -> tick (onLoad) -> place neighbor ME -> place ME into facade -> tick.
            placeBlockItem(level, createPaintedFacade(), facadePos, Direction.UP);
            tickLevel(server, level);

            placeBlockItem(level, ConduitBlockItem.getStackFor(denseMe, 1), neighborPos, Direction.UP);
            tickLevel(server, level);
            tickLevel(server, level);

            useItemOnBlock(level, ConduitBlockItem.getStackFor(denseMe, 1), facadePos, Direction.WEST);
            tickLevel(server, level);
            tickLevel(server, level);

            ConduitBundleBlockEntity originalBundle = requireBundle(level, facadePos);
            assertSaveSucceeds(server, level, originalBundle);
            CompoundTag savedBundleTag = originalBundle.saveWithFullMetadata(server.registryAccess());

            // Simulate chunk unload for the facade bundle (destroys & deflates node, returns it to SavedData).
            originalBundle.onChunkUnloaded();
            MEConduitNodeData deflatedData = originalBundle.getConduitNode(denseMe).getNodeData(MEConduitNodeData.TYPE);
            Assertions.assertNotNull(deflatedData);
            Assertions.assertFalse(deflatedData.isMainNodeInitialized(), "Node should be deflated after chunk unload");

            // Simulate chunk reload with a fresh ConduitBundleBlockEntity loaded from the saved NBT.
            ConduitBundleBlockEntity reloadedBundle = new ConduitBundleBlockEntity(facadePos, level.getBlockState(facadePos));
            reloadedBundle.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, server.registryAccess(), savedBundleTag));
            level.getChunkAt(facadePos).setBlockEntity(reloadedBundle);
            reloadedBundle.onLoad();
            tickLevel(server, level);
            tickLevel(server, level);

            MEConduitNodeData reloadedData = reloadedBundle.getConduitNode(denseMe).getNodeData(MEConduitNodeData.TYPE);
            MEConduitNodeData neighborData = requireBundle(level, neighborPos).getConduitNode(denseMe).getNodeData(MEConduitNodeData.TYPE);
            Assertions.assertNotNull(reloadedData);
            Assertions.assertNotNull(neighborData);
            Assertions.assertTrue(reloadedData.isMainNodeInitialized(), "Reloaded ME conduit must re-inflate its managed node");
            Assertions.assertNotNull(reloadedData.getGridNode(null), "Reloaded ME conduit must recreate its AE2 grid node");
            Assertions.assertSame(
                neighborData.getGridNode(null).getGrid(),
                reloadedData.getGridNode(null).getGrid(),
                "Reloaded ME conduit must rejoin the adjacent ME grid");
            assertSaveSucceeds(server, level, reloadedBundle);
        });
    }

    @FunctionalInterface
    private interface LevelAction {
        void run(ServerLevel level) throws Exception;
    }

    private static void withServerLevel(MinecraftServer server, Path tempDir, LevelAction action) {
        server.submit(() -> {
            try (LevelStorageSource.LevelStorageAccess storageAccess = LevelStorageSource.createDefault(tempDir).createAccess("test")) {
                LevelStem overworldStem = server.registryAccess()
                    .lookupOrThrow(Registries.LEVEL_STEM)
                    .getValue(LevelStem.OVERWORLD);
                Assertions.assertNotNull(overworldStem, "Overworld LevelStem must be present");

                ServerLevel level = new ServerLevel(
                    server,
                    Runnable::run,
                    storageAccess,
                    server.getWorldData().overworldData(),
                    Level.OVERWORLD,
                    overworldStem,
                    false,
                    0L,
                    List.of(),
                    false
                );
                Map<ResourceKey<Level>, ServerLevel> serverLevels = getServerLevelsMap(server);
                ServerLevel previousOverworld = serverLevels.put(Level.OVERWORLD, level);
                NeoForge.EVENT_BUS.post(new LevelEvent.Load(level));
                try {
                    // Force chunk (0, 0) and its 3x3 neighborhood so chunk (0, 0) promotes to BLOCK_TICKING / ENTITY_TICKING
                    // and AE2's TickHandler#readyBlockEntities processes onFirstTick callbacks.
                    level.getChunkSource().addTicketWithRadius(TicketType.FORCED, new ChunkPos(0, 0), 2);
                    for (int cx = -2; cx <= 2; cx++) {
                        for (int cz = -2; cz <= 2; cz++) {
                            level.getChunk(cx, cz);
                        }
                    }
                    level.getChunkSource().tick(() -> true, false);
                    for (int i = 0; i < 20 && !level.getChunkSource().isPositionTicking(ChunkPos.pack(0, 0)); i++) {
                        level.getChunkSource().pollTask();
                        level.getChunkSource().tick(() -> true, false);
                    }
                    Assertions.assertTrue(level.getChunkSource().isPositionTicking(ChunkPos.pack(0, 0)),
                        "Chunk (0, 0) should be ticking for AE2 grid node initialization");
                    action.run(level);
                } finally {
                    NeoForge.EVENT_BUS.post(new LevelEvent.Unload(level));
                    level.close();
                    if (previousOverworld != null) {
                        serverLevels.put(Level.OVERWORLD, previousOverworld);
                    } else {
                        serverLevels.remove(Level.OVERWORLD);
                    }
                }
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).join();
    }

    @SuppressWarnings("unchecked")
    private static Map<ResourceKey<Level>, ServerLevel> getServerLevelsMap(MinecraftServer server) throws ReflectiveOperationException {
        Field levelsField = MinecraftServer.class.getDeclaredField("levels");
        levelsField.setAccessible(true);
        return (Map<ResourceKey<Level>, ServerLevel>) levelsField.get(server);
    }

    private static ConduitBundleBlockEntity requireBundle(ServerLevel level, BlockPos pos) {
        var blockEntity = level.getBlockEntity(pos);
        Assertions.assertTrue(blockEntity instanceof ConduitBundleBlockEntity,
            () -> "Expected ConduitBundleBlockEntity at " + pos + ", found " + blockEntity);
        return (ConduitBundleBlockEntity) blockEntity;
    }

    private static Holder<Conduit<?, ?>> getDenseMeConduit(MinecraftServer server) {
        return server.registryAccess()
            .lookupOrThrow(EnderIORegistries.Keys.CONDUIT)
            .getOrThrow(AE2ConduitsModule.DENSE);
    }

    private static ItemStack createPaintedFacade() {
        var facade = new ItemStack(EIOItems.CONDUIT_FACADE.get());
        facade.set(EIODataComponents.BLOCK_PAINT, BlockPaintData.of(Blocks.STONE));
        return facade;
    }

    private static void placeBlockItem(ServerLevel level, ItemStack stack, BlockPos pos, Direction face) {
        var fakePlayer = FakePlayerFactory.get(level, new GameProfile(FAKE_PLAYER_UUID, "[EnderIO Test]"));
        if (stack.getItem() instanceof BlockItem blockItem) {
            blockItem.place(new BlockPlaceContext(
                level,
                fakePlayer,
                InteractionHand.MAIN_HAND,
                stack,
                new BlockHitResult(pos.getCenter(), face, pos, false)));
        } else {
            Assertions.fail("Expected BlockItem for " + stack);
        }
    }

    private static void useItemOnBlock(ServerLevel level, ItemStack stack, BlockPos pos, Direction face) {
        var fakePlayer = FakePlayerFactory.get(level, new GameProfile(FAKE_PLAYER_UUID, "[EnderIO Test]"));
        var hit = new BlockHitResult(pos.getCenter(), face, pos, false);
        level.getBlockState(pos).useItemOn(stack, level, fakePlayer, InteractionHand.MAIN_HAND, hit);
    }

    private static void tickLevel(MinecraftServer server, ServerLevel level) {
        EventHooks.fireServerTickPre(() -> true, server);
        EventHooks.fireLevelTickPre(level, () -> true);
        level.tick(() -> true);
        EventHooks.fireLevelTickPost(level, () -> true);
        EventHooks.fireServerTickPost(() -> true, server);
    }

    private static void assertSaveSucceeds(MinecraftServer server, ServerLevel level, ConduitBundleBlockEntity bundle) {
        var ops = server.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        var savedData = ConduitNetworkSavedData.get(level);
        var encoded = ConduitNetworkSavedData.CODEC.encodeStart(ops, savedData);
        Assertions.assertTrue(encoded.isSuccess(), () -> "ConduitNetworkSavedData encode failed: " + encoded.error());

        Assertions.assertDoesNotThrow(() -> bundle.saveWithFullMetadata(server.registryAccess()));
        Assertions.assertDoesNotThrow(() -> level.getDataStorage().saveAndJoin());
    }
}
