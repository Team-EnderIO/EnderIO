package com.enderio.enderio.gametests.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;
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
        event.registerBlock(Capabilities.EnergyStorage.BLOCK,
            (level, pos, state, blockEntity, side) -> side == null ? null : new ProxyEnergyStorage(level, pos, side), block);
    }

    /**
     * @param side the face of the proxy block being accessed.
     */
    private record ProxyEnergyStorage(Level level, BlockPos pos, Direction side) implements IEnergyStorage {

        @Nullable
        private IEnergyStorage target() {
            // The target sits on the opposite face, and is accessed from its face that touches the proxy.
            return level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(side.getOpposite()), side);
        }

        @Override
        public int receiveEnergy(int amount, boolean simulate) {
            var target = target();
            return target == null ? 0 : target.receiveEnergy(amount, simulate);
        }

        @Override
        public int extractEnergy(int amount, boolean simulate) {
            var target = target();
            return target == null ? 0 : target.extractEnergy(amount, simulate);
        }

        @Override
        public int getEnergyStored() {
            var target = target();
            return target == null ? 0 : target.getEnergyStored();
        }

        @Override
        public int getMaxEnergyStored() {
            var target = target();
            return target == null ? 0 : target.getMaxEnergyStored();
        }

        @Override
        public boolean canExtract() {
            return true;
        }

        @Override
        public boolean canReceive() {
            // Always advertise as a receiver so conduits connect and insert into it.
            return true;
        }
    }
}
