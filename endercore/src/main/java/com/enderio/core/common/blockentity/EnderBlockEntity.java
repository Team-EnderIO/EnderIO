package com.enderio.core.common.blockentity;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SlotProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueOutput;
import com.enderio.core.annotations.UseOnly;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.common.loot.NeoForgeLootContextParams;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Base block entity class for EnderIO.
 * Handles data slot syncing and capability providers.
 */
public class EnderBlockEntity extends BlockEntity {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final String DATA = "Data";
    public static final String INDEX = "Index";

    // TODO: 26.3 - work out slot providers
    private static final SlotProvider EMPTY_SLOT_PROVIDER = new SlotProvider() {
        @Override
        public @Nullable SlotAccess getSlot(int slot) {
            return null;
        }
    };

    private final Map<BlockCapability<?, ?>, EnumMap<Direction, BlockCapabilityCache<?, ?>>> selfCapabilities = new HashMap<>();
    private final Map<BlockCapability<?, ?>, EnumMap<Direction, BlockCapabilityCache<?, ?>>> neighbourCapabilities = new HashMap<>();

    public EnderBlockEntity(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    protected LootContext getLootContext(ServerLevel level) {
        return this.getLootContext(level, ItemStack.EMPTY);
    }

    protected LootContext getLootContext(ServerLevel level, ItemStack queriedStack) {
        return (new LootContext.Builder((new LootParams.Builder(level))
            .withParameter(LootContextParams.BLOCK_STATE, this.getBlockState())
            .withParameter(LootContextParams.BLOCK_ENTITY, this)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.getBlockPos()))
            .withParameter(LootContextParams.CONTAINER, EMPTY_SLOT_PROVIDER)
            .withOptionalParameter(NeoForgeLootContextParams.QUERIED_STACK, queriedStack.isEmpty() ? null : queriedStack)
            .create(LootContextParamSets.CONTAINER_PROCESS))).create(Optional.empty());
    }

    // region Ticking

    @SuppressWarnings("unused")
    public static void tick(Level level, BlockPos pos, BlockState state, EnderBlockEntity blockEntity) {
        if (level.isClientSide()) {
            blockEntity.clientTick();
        } else {
            blockEntity.serverTick();
        }
        blockEntity.endTick();
    }

    private int nextTick = 0;

    /**
     * Perform server-side ticking
     */
    public void serverTick() {
    }

    /**
     * Perform client side ticking.
     */
    public void clientTick() {
    }

    /**
     * Perform client and server side ticking.
     */
    public void endTick() {
    }

    @UseOnly(LogicalSide.CLIENT)
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    }

    // endregion

    // region Sync

    /**
     * This is the initial packet sent to a client loading the block (or when it is placed).
     */

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        try (ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(this.problemPath(), LOGGER)) {
            var tag = TagValueOutput.createWithContext(problemReporter, registries);
            saveAdditionalSynced(tag);
            return tag.buildResult();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveAdditionalSynced(output);
    }

    /**
     * Override this to write data which should be synced over the network.
     * Must be opted-in by overriding {@link BlockEntity#getUpdatePacket}.
     */
    protected void saveAdditionalSynced(ValueOutput output) {
    }

    // endregion

    // region Neighboring Capabilities

    // TODO: NEO-PORT: We might want handling for Void contexts.
    // However cannot have two methods with same method name and different context
    // type params :(

    @Nullable
    protected <T> T getSelfCapability(BlockCapability<T, Direction> capability, Direction side) {
        if (level == null) {
            return null;
        }

        if (!selfCapabilities.containsKey(capability)) {
            // We've not seen this capability before, time to register it!
            selfCapabilities.put(capability, new EnumMap<>(Direction.class));

            for (Direction direction : Direction.values()) {
                populateSelfCachesFor(direction, capability);
            }
        }

        if (!selfCapabilities.get(capability).containsKey(side)) {
            return null;
        }

        // noinspection unchecked
        return (T) selfCapabilities.get(capability).get(side).getCapability();
    }

    private void populateSelfCachesFor(Direction direction, BlockCapability<?, Direction> capability) {
        if (level instanceof ServerLevel serverLevel) {
            selfCapabilities.get(capability)
                    .put(direction, BlockCapabilityCache.create(capability, serverLevel, getBlockPos(), direction));
        }
    }

    @Nullable
    protected <T> T getNeighbouringCapability(BlockCapability<T, Direction> capability, Direction side) {
        if (level == null || !(level instanceof ServerLevel serverLevel)) {
            return null;
        }

        var sidedCaches = neighbourCapabilities.computeIfAbsent(capability, c -> new EnumMap<>(Direction.class));
        var cache = sidedCaches.computeIfAbsent(side,
                s -> BlockCapabilityCache.create(capability, serverLevel, getBlockPos().relative(s), s.getOpposite()));

        // noinspection unchecked
        return (T) cache.getCapability();
    }

    // endregion
}
