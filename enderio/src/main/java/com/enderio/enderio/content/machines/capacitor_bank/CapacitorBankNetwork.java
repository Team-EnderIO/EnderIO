package com.enderio.enderio.content.machines.capacitor_bank;

import com.enderio.core.common.graph.Network;
import com.enderio.enderio.api.io.RedstoneControl;
import com.enderio.enderio.foundation.block.entity.multienergy.CapacityTier;
import com.enderio.enderio.foundation.network.packets.ClientBoundRemoveCapacitorBankPacket;
import com.enderio.enderio.foundation.network.packets.ClientBoundSyncCapacitorBankPacket;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CapacitorBankNetwork extends Network<CapacitorBankNetwork, CapacitorBankNode> {

    public static final int AVERAGE_IO_OVER_X_TICKS = 10;

    public static final Codec<CapacitorBankNetwork> CODEC = RecordCodecBuilder.create(i ->
        i.group(Codec.LONG.fieldOf("energy").forGetter(c -> c.totalEnergyStored),
                RedstoneControl.CODEC.fieldOf("redstone").forGetter(c -> c.redstoneControl))
            .and(graphCodec(i, CapacitorBankNode.CODEC))
            .apply(i, CapacitorBankNetwork::new));

    private UUID uuid = UUID.randomUUID();
    private RedstoneControl redstoneControl = RedstoneControl.ALWAYS_ACTIVE;

    private long totalEnergyStored;
    private long totalMaxEnergyStored;
    private long energyToDistribute;
    private Set<BlockPos> positions = new HashSet<>();
    private long lastSync;

    //Map to keep track if IO for each position and side
    private final Map<SidedPos, Long> energyIO = new HashMap<>();

    private final EnergyJournal energyJournal = new EnergyJournal();

    public CapacitorBankNetwork(CapacitorBankNode initialNode) {
        super(initialNode);
        totalMaxEnergyStored = initialNode.getMaxEnergyStored();
        this.positions.add(initialNode.getPos());
    }

    public CapacitorBankNetwork(long totalEnergyStored, RedstoneControl redstone, List<CapacitorBankNode> nodes, IndexedEdgeList edges) {
        super(nodes, edges);
        this.totalEnergyStored = totalEnergyStored;
        this.totalMaxEnergyStored = nodes.stream().mapToLong(CapacitorBankNode::getCapacity).sum(); //Load all nodes with the last know capacity
        this.redstoneControl = redstone;
        this.positions.addAll(nodes.stream().map(CapacitorBankNode::getPos).toList());
    }

    public CapacitorBankNetwork() {
        super();
    }

    @Override
    protected CapacitorBankNetwork createEmpty() {
        return new CapacitorBankNetwork();
    }

    public long getTotalEnergyStored() {
        return totalEnergyStored;
    }

    public long getTotalMaxEnergyStored() {
        return totalMaxEnergyStored;
    }

    public void prepareEnergyToDistribute() {
        this.energyToDistribute = getTotalEnergyStored();
    }

    private long getEnergyToDistribute() {
        return energyToDistribute;
    }

    public List<BlockPos> positions() {
        return List.copyOf(positions);
    }

    public long getAddedEnergy() {
        long added = 0;
        for (long io : energyIO.values()) {
            if (io > 0) {
                added += io;
            }
        }
        return added;
    }

    public long getSendEnergy() {
        long send = 0;
        for (long io : energyIO.values()) {
            if (io < 0) {
                send -= io;
            }
        }
        return send;
    }

    public void reset(long time) {
        if (lastSync != time) {
            lastSync = time;
            energyIO.clear();
        }
    }

    public RedstoneControl getRedstoneControl() {
        return redstoneControl;
    }

    public void setRedstoneControl(RedstoneControl redstoneControl) {
        this.redstoneControl = redstoneControl;
        for (CapacitorBankNode n : nodes()) {
            if (n.hasBlockEntity()) {
                n.getBlockEntity().setRedstoneControl(redstoneControl);
            }
        }
    }

    public boolean isRedstoneBlocked() {
        return switch (redstoneControl) {
            case ALWAYS_ACTIVE -> false;
            case ACTIVE_WITH_SIGNAL -> {
                for (CapacitorBankNode n : nodes()) {
                    if (n.hasBlockEntity() && !n.getBlockEntity().isRedstoneBlocked()) {
                        yield false;
                    }
                }
                yield true;
            }
            case ACTIVE_WITHOUT_SIGNAL -> {
                for (CapacitorBankNode n : nodes()) {
                    if (n.hasBlockEntity() && n.getBlockEntity().isRedstoneBlocked()) {
                        yield true;
                    }
                }
                yield false;
            }
            case NEVER_ACTIVE -> true;
        };
    }

    public int receiveEnergy(BlockPos pos, @Nullable Direction side, int amount, TransactionContext transaction) {
        long energyBefore = getTotalEnergyStored();
        long energyAfter = Math.min(energyBefore + amount, getTotalMaxEnergyStored());
        int result = Math.toIntExact(Mth.clamp(energyAfter - energyBefore, 0, Integer.MAX_VALUE));

        this.energyJournal.createSnapshot();
        this.totalEnergyStored = energyAfter;
        if (side != null) {
            long io = energyIO.getOrDefault(new SidedPos(pos, side), 0L);
            energyIO.put(new SidedPos(pos, side), io + result);
        }

        return result;
    }

    public int extractEnergy(BlockPos pos, @Nullable Direction side, int amount, TransactionContext transaction) {
        long extracted = Math.min(getTotalEnergyStored(), amount);

        this.energyJournal.createSnapshot();
        this.totalEnergyStored -= extracted;
        if (side != null) {
            long io = energyIO.getOrDefault(new SidedPos(pos, side), 0L);
            energyIO.put(new SidedPos(pos, side), io - extracted);
        }

        return Math.toIntExact(extracted);
    }

    /**
     * Returns the energy for a node that is removed. The energy is taken from the network at this point
     * @param tier the Capacitor bank tier
     * @return The energy for the capacitor bank
     */
    public int getEnergyForNode(CapacitorTier tier) {
        long energy = getTotalEnergyStored() / (nodes().size() + 1);
        int toExtract = Math.toIntExact(Math.min(tier.getStorageCapacity(), energy));
        this.totalEnergyStored -= toExtract;
        return toExtract;
    }

    public void tick(ServerLevel serverLevel) {
        distributeEnergy();

        //Update client IO
        if (serverLevel.getGameTime() % AVERAGE_IO_OVER_X_TICKS == 0) {
            PacketDistributor.sendToPlayersInDimension(serverLevel,
                new ClientBoundSyncCapacitorBankPacket(this.getUuid(), this.getTotalEnergyStored(),
                    this.getTotalMaxEnergyStored(), this.getAddedEnergy()  / AVERAGE_IO_OVER_X_TICKS,
                    this.getSendEnergy() / AVERAGE_IO_OVER_X_TICKS, this.positions()));
            this.reset(serverLevel.getGameTime());
        }
    }

    private long distributeEnergyEvenlyBetween(long availableEnergy, List<CapacitorBankBlockEntity.SidedEnergy> receivers) {
        // Abort if we have no valid pairs
        if (receivers.isEmpty()) {
            return 0;
        }

        // Distribute evenly
        long energyRemaining = availableEnergy;
        int toShareWith = receivers.size();

        for (var sided : receivers) {
            EnergyHandler receiver = sided.storage();
            // If we have too little energy left, just give it to the first handler that will accept it all
            long shareAmount;
            if (energyRemaining <= toShareWith) {
                shareAmount = energyRemaining;
            } else {
                shareAmount = energyRemaining / toShareWith;
            }

            int inserted;
            try(Transaction transaction = Transaction.openRoot()) {
                inserted = receiver.insert(Math.clamp(shareAmount, 0, Integer.MAX_VALUE), transaction);
                transaction.commit();
            }

            long io = this.energyIO.getOrDefault(sided.sidedPos(), 0L);
            this.energyIO.put(sided.sidedPos(), io - inserted);
            energyRemaining -= inserted;

            toShareWith--;
            if (energyRemaining <= 0) {
                break;
            }
        }

        return availableEnergy - energyRemaining;
    }

    public void distributeEnergy() {
        if (isRedstoneBlocked()) {
            return; //Don't do anything if redstone is blocked
        }

        //Sorted list, so we push to the emptiest first
        List<CapacitorBankBlockEntity.SidedEnergy> validTargets = new ArrayList<>();

        for (CapacitorBankNode node : nodes()) {
            if (node.hasBlockEntity()) {
                validTargets.addAll(node.getBlockEntity().getValidPushTargets());
            }
        }

        validTargets.sort(Comparator.comparingLong(
            c -> c.storage().getCapacityAsLong() - c.storage().getAmountAsLong()
        ));

        long transferred = distributeEnergyEvenlyBetween(Math.min(getEnergyToDistribute(), getTotalEnergyStored()), validTargets);
        this.totalEnergyStored = getTotalEnergyStored() - transferred;
    }

    public void markDirty() {
        nodes().forEach(CapacitorBankNode::markDirty);
    }

    public UUID getUuid() {
        return uuid;
    }

    @Override
    protected void onNodeRemoved(CapacitorBankNode node) {
        totalMaxEnergyStored = Mth.clamp(totalMaxEnergyStored - node.getMaxEnergyStored(), 0, Long.MAX_VALUE);
        totalEnergyStored = Mth.clamp(totalEnergyStored,0, getTotalMaxEnergyStored());
        positions.remove(node.getPos());
    }

    @Override
    protected void onNodeAdded(CapacitorBankNode node) {
        totalMaxEnergyStored = Mth.clamp(totalMaxEnergyStored + node.getMaxEnergyStored(),0, Long.MAX_VALUE);
        if (positions == null) { //This is called in init when it's not ready yet, so just wait
            return;
        }

        positions.add(node.getPos());
    }

    //Node has a BE now, update the network
    public void init(CapacitorBankNode node) {
        //Change the total capacity to the difference of the stored and the current one.
        totalMaxEnergyStored = Mth.clamp(totalMaxEnergyStored - node.getCapacity() + node.getMaxEnergyStored(),0, Long.MAX_VALUE);
        positions.add(node.getPos());
    }

    @Override
    protected void onMerged(CapacitorBankNetwork other) {
        Iterator<CapacitorBankNode> it = other.nodes().iterator();

        if (it.hasNext()) {
            CapacitorBankNode n = it.next();

            if (n.getBlockEntity().getLevel() instanceof ServerLevel level) {
                PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(n.getPos().getX(), n.getPos().getZ()),
                    new ClientBoundRemoveCapacitorBankPacket(n.getNetwork().getUuid())
                );
            }
        }

        other.uuid = this.uuid;
        this.totalMaxEnergyStored += other.getTotalMaxEnergyStored();
        this.totalEnergyStored += other.totalEnergyStored;
        other.totalEnergyStored = 0;
        this.totalEnergyStored = Mth.clamp(totalEnergyStored,0, getTotalMaxEnergyStored());
        this.positions.clear();
        this.positions.addAll(nodes().stream().map(CapacitorBankNode::getPos).toList());
        other.setRedstoneControl(this.redstoneControl);
        other.markDirty();
    }

    @Override
    protected void onGraphSplit(Set<CapacitorBankNetwork> newGraphs) {
        long energy = this.getTotalEnergyStored();
        long capacity = this.getTotalMaxEnergyStored();
        this.positions.clear();
        this.positions.addAll(nodes().stream().map(CapacitorBankNode::getPos).toList());
        ServerLevel level = getLevel();
        for (CapacitorBankNetwork n : newGraphs) {
            n.uuid = UUID.randomUUID();
            n.positions = new HashSet<>();
            n.positions.addAll(n.nodes().stream().map(CapacitorBankNode::getPos).toList());
            n.setRedstoneControl(this.redstoneControl);
            n.markDirty();

            if (level != null) { //Should not happen, this means an unloaded network is split
                CapacitorBankSavedData.onNetworkCreated(level, n);
            }

            this.totalMaxEnergyStored -= n.getTotalMaxEnergyStored();
        }

        for (CapacitorBankNetwork n : newGraphs) {
            long toShare = energy * n.getTotalMaxEnergyStored() / capacity;
            n.totalEnergyStored = Mth.clamp(toShare,0, n.getTotalMaxEnergyStored());
            energy -= n.totalEnergyStored;
        }

        this.totalEnergyStored = Mth.clamp(energy,0, this.getTotalMaxEnergyStored());
        this.totalMaxEnergyStored = Mth.clamp(getTotalMaxEnergyStored(),0, Long.MAX_VALUE);
        this.markDirty();
    }

    @Nullable
    private ServerLevel getLevel() {
        var node = nodes().stream().filter(CapacitorBankNode::hasBlockEntity).findAny().orElse(null);
        return node == null? null:  (ServerLevel) node.getBlockEntity().getLevel();
    }

    public record SidedPos(BlockPos pos, @Nullable Direction side) {}

    private class EnergyJournal extends SnapshotJournal<Long> {
        @Override
        protected Long createSnapshot() {
            return totalEnergyStored;
        }

        @Override
        protected void revertToSnapshot(Long snapshot) {
            totalEnergyStored = snapshot;
        }

        @Override
        protected void onRootCommit(Long originalState) {
            if (originalState != totalEnergyStored) {
                markDirty();
            }
        }
    }
}
