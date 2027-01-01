package com.enderio.enderio.tests.conduits;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.api.conduits.Conduit;
import com.enderio.enderio.api.conduits.ConduitType;
import com.enderio.enderio.api.conduits.connection.config.ConnectionConfig;
import com.enderio.enderio.api.conduits.network.node.ConduitNode;
import com.enderio.enderio.content.conduits.bundle.ConduitBundleBlockEntity;
import com.enderio.enderio.content.paint.BlockPaintData;
import com.enderio.enderio.init.EIOBlocks;
import com.enderio.enderio.init.EIOConduitTypes;
import com.enderio.enderio.init.EIODataComponents;
import com.enderio.enderio.init.EIOItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import java.nio.file.Path;
import java.util.List;

@ExtendWith(EphemeralTestServerProvider.class)
public class ConduitBundleLifecycleTests {

    @Test
    public void addConduitIntoLoadedFacadeOnlyBundle_firesOnCreatedOnce(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            BlockPos pos = new BlockPos(0, 80, 0);
            ConduitBundleBlockEntity bundle = createBundle(level, pos);
            try {
                bundle.setFacadeProvider(createPaintedFacade());
                bundle.onLoad();

                RecordingConduit<?> conduit = new RecordingConduit<>(EIOConduitTypes.ITEM.get());
                Player player = Mockito.mock(Player.class);

                bundle.addConduit(Holder.direct(conduit), null, player);

                Assertions.assertEquals(1, conduit.createdCount, "Adding a conduit to an already-loaded facade-only bundle must invoke onCreated once");
                Assertions.assertSame(player, conduit.lastCreatedPlayer, "onCreated should receive the placing player");
            } finally {
                bundle.clearContent();
            }
        });
    }

    @Test
    public void addFirstConduitBeforeOnLoad_firesOnCreatedOnceAndNotAgainOnLoad(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            BlockPos pos = new BlockPos(2, 80, 0);
            ConduitBundleBlockEntity bundle = createBundle(level, pos);
            try {
                RecordingConduit<?> conduit = new RecordingConduit<>(EIOConduitTypes.ITEM.get());
                Player player = Mockito.mock(Player.class);

                bundle.addConduit(Holder.direct(conduit), null, player);
                Assertions.assertEquals(1, conduit.createdCount, "onCreated should fire immediately during addConduit");
                Assertions.assertSame(player, conduit.lastCreatedPlayer);

                bundle.onLoad();
                Assertions.assertEquals(1, conduit.createdCount, "onLoad must not fire onCreated a second time for an already-created conduit");
            } finally {
                bundle.clearContent();
            }
        });
    }

    @Test
    public void addTwoConduitsBeforeOnLoad_firesOnCreatedOnceForEach(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            BlockPos pos = new BlockPos(4, 80, 0);
            ConduitBundleBlockEntity bundle = createBundle(level, pos);
            try {
                RecordingConduit<?> first = new RecordingConduit<>(EIOConduitTypes.ITEM.get());
                RecordingConduit<?> second = new RecordingConduit<>(EIOConduitTypes.REDSTONE.get());

                bundle.addConduit(Holder.direct(first), null, null);
                bundle.addConduit(Holder.direct(second), null, null);
                bundle.onLoad();

                Assertions.assertEquals(1, first.createdCount, "First conduit should receive onCreated exactly once");
                Assertions.assertEquals(1, second.createdCount, "Second conduit added before onLoad should receive onCreated exactly once");
            } finally {
                bundle.clearContent();
            }
        });
    }

    @Test
    public void upgradeConduitBeforeOnLoad_firesOnCreatedOnceForUpgradedConduit(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            BlockPos pos = new BlockPos(5, 80, 0);
            ConduitBundleBlockEntity bundle = createBundle(level, pos);
            try {
                RecordingConduit<?> base = new RecordingConduit<>(EIOConduitTypes.ITEM.get(), false);
                RecordingConduit<?> upgraded = new RecordingConduit<>(EIOConduitTypes.ITEM.get(), true);

                bundle.addConduit(Holder.direct(base), null, null);
                bundle.addConduit(Holder.direct(upgraded), null, null);
                bundle.onLoad();

                Assertions.assertEquals(1, base.createdCount);
                Assertions.assertEquals(1, upgraded.createdCount, "Upgraded conduit added before onLoad must receive onCreated exactly once");
            } finally {
                bundle.clearContent();
            }
        });
    }

    @Test
    public void removeAndReaddConduitInFacadeBundle_firesOnRemovedAndOnCreatedAgain(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            BlockPos pos = new BlockPos(6, 80, 0);
            ConduitBundleBlockEntity bundle = createBundle(level, pos);
            try {
                bundle.setFacadeProvider(createPaintedFacade());
                bundle.onLoad();

                RecordingConduit<?> conduit = new RecordingConduit<>(EIOConduitTypes.ITEM.get());
                Holder<Conduit<?, ?>> holder = Holder.direct(conduit);

                bundle.addConduit(holder, null, null);
                Assertions.assertEquals(1, conduit.createdCount);

                bundle.removeConduit(holder, stack -> {});
                Assertions.assertEquals(1, conduit.removedCount);

                bundle.addConduit(holder, null, null);
                Assertions.assertEquals(2, conduit.createdCount, "Re-adding a conduit into a facade-only bundle must invoke onCreated again");
            } finally {
                bundle.clearContent();
            }
        });
    }

    @Test
    public void chunkUnloadAndReload_firesOnCreatedAgainOnLoad(MinecraftServer server, @TempDir Path tempDir) {
        withServerLevel(server, tempDir, level -> {
            BlockPos pos = new BlockPos(8, 80, 0);
            ConduitBundleBlockEntity bundle = createBundle(level, pos);
            try {
                RecordingConduit<?> conduit = new RecordingConduit<>(EIOConduitTypes.ITEM.get());
                bundle.addConduit(Holder.direct(conduit), null, null);
                bundle.onLoad();
                Assertions.assertEquals(1, conduit.createdCount);

                bundle.onChunkUnloaded();
                Assertions.assertEquals(1, conduit.removedCount);

                bundle.onLoad();
                Assertions.assertEquals(2, conduit.createdCount, "After chunk unload, a subsequent onLoad must fire onCreated again");
            } finally {
                bundle.clearContent();
            }
        });
    }

    private static ConduitBundleBlockEntity createBundle(ServerLevel level, BlockPos pos) {
        var state = EIOBlocks.CONDUIT_BUNDLE.get().defaultBlockState();
        level.setBlock(pos, state, 2);
        var be = level.getBlockEntity(pos);
        Assertions.assertTrue(be instanceof ConduitBundleBlockEntity);
        return (ConduitBundleBlockEntity) be;
    }

    private static ItemStack createPaintedFacade() {
        var facade = new ItemStack(EIOItems.CONDUIT_FACADE.get());
        facade.set(EIODataComponents.BLOCK_PAINT, BlockPaintData.of(Blocks.STONE));
        return facade;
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
                Assertions.assertNotNull(overworldStem);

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
                try {
                    level.getChunk(0, 0);
                    action.run(level);
                } finally {
                    level.close();
                }
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).join();
    }

    private static final class RecordingConduit<C extends ConnectionConfig> implements Conduit<RecordingConduit<C>, C> {
        private final ConduitType<?, C> type;
        private final boolean canReplace;
        int createdCount;
        int removedCount;
        @Nullable
        Player lastCreatedPlayer;

        private RecordingConduit(ConduitType<?, C> type) {
            this(type, false);
        }

        private RecordingConduit(ConduitType<?, C> type, boolean canReplace) {
            this.type = type;
            this.canReplace = canReplace;
        }

        @Override
        public boolean canReplaceConduit(RecordingConduit<C> otherConduit) {
            return canReplace && !otherConduit.canReplace;
        }

        @Override
        public Identifier texture() {
            return EnderIO.id("block/conduit/item");
        }

        @Override
        public Component description() {
            return Component.literal("Recording Conduit");
        }

        @SuppressWarnings("unchecked")
        @Override
        public ConduitType<RecordingConduit<C>, C> type() {
            return (ConduitType<RecordingConduit<C>, C>) type;
        }

        @Override
        public boolean hasMenu() {
            return false;
        }

        @Override
        public void onCreated(ConduitNode node, Level level, BlockPos pos, @Nullable Player player) {
            createdCount++;
            lastCreatedPlayer = player;
        }

        @Override
        public void onRemoved(ConduitNode node, Level level, BlockPos pos) {
            removedCount++;
        }

        @Override
        public int compareTo(RecordingConduit<C> o) {
            return 0;
        }
    }
}
