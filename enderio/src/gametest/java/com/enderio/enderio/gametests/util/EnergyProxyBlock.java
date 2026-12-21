package com.enderio.enderio.gametests.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * A test-only block that synchronously proxies energy capability calls straight through itself,
 * mimicking mods like Energy Meter. Energy offered to one face is forwarded to whatever
 * is on the opposite face.
 */
public class EnergyProxyBlock extends Block {

    public EnergyProxyBlock(Properties properties) {
        super(properties);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, Block block) {
        event.registerBlock(Capabilities.Energy.BLOCK,
            (level, pos, state, blockEntity, side) -> side == null ? null : new ProxyEnergyStorage(level, pos, side), block);
    }

    /**
     * @param side the face of the proxy block being accessed.
     */
    private record ProxyEnergyStorage(Level level, BlockPos pos, Direction side) implements EnergyHandler {

        @Nullable
        private EnergyHandler target() {
            // The target sits on the opposite face, and is accessed from its face that touches the proxy.
            return level.getCapability(Capabilities.Energy.BLOCK, pos.relative(side.getOpposite()), side);
        }

        @Override
        public long getAmountAsLong() {
            var target = target();
            return target == null ? 0 : target.getAmountAsLong();
        }

        @Override
        public long getCapacityAsLong() {
            var target = target();
            return target == null ? 0 : target.getCapacityAsLong();
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            var target = target();
            return target == null ? 0 : target.insert(amount, transaction);
        }

        @Override
        public int extract(int amount, TransactionContext transaction) {
            var target = target();
            return target == null ? 0 : target.extract(amount, transaction);
        }
    }
}
