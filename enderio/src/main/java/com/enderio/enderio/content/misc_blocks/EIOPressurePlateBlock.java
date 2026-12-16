package com.enderio.enderio.content.misc_blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class EIOPressurePlateBlock extends PressurePlateBlock {

    @FunctionalInterface
    public interface Detector {
        int getSignalStrength(Level level, BlockPos pos);
    }

    public static final Detector PLAYER = (level, pos) -> {
        net.minecraft.world.phys.AABB aabb = TOUCH_AABB.move(pos);
        List<? extends Entity> list;
        list = level.getEntitiesOfClass(Player.class, aabb);
        for (Entity entity : list) {
            if (!entity.isIgnoringBlockTriggers()) {
                return 15;
            }
        }
        return 0;
    };

    public static final Detector HOSTILE_MOB = (level, pos) -> {
        net.minecraft.world.phys.AABB aabb = TOUCH_AABB.move(pos);
        List<LivingEntity> list;
        list = level.getEntitiesOfClass(LivingEntity.class, aabb);
        for (LivingEntity entity : list) {
            if (entity instanceof Enemy && !entity.isIgnoringBlockTriggers()) {
                return 15;
            }
        }
        return 0;
    };

    private final boolean silent;
    private final Detector detector;

    public EIOPressurePlateBlock(Properties props, Detector detector, boolean silent) {
        super(BlockSetType.IRON, props);
        this.detector = detector;
        this.silent = silent;
        this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
    }

    @Override
    protected int getSignalStrength(Level level, BlockPos pos) {
        return detector.getSignalStrength(level, pos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int signal = this.getSignalForState(state);
        if (signal > 0) {
            this.checkPressed(null, level, pos, state, signal);
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (!level.isClientSide()) {
            int signal = this.getSignalForState(state);
            if (signal == 0) {
                this.checkPressed(entity, level, pos, state, signal);
            }
        }
    }

    private void checkPressed(@Nullable Entity sourceEntity, Level level, BlockPos pos, BlockState state, int oldSignal) {
        int signal = this.getSignalStrength(level, pos);
        boolean wasPressed = oldSignal > 0;
        boolean isPressed = signal > 0;
        if (oldSignal != signal) {
            BlockState newState = this.setSignalForState(state, signal);
            level.setBlock(pos, newState, UPDATE_CLIENTS);
            this.updateNeighbours(level, pos);
            level.setBlocksDirty(pos, state, newState);
        }

        if (!isPressed && wasPressed) {
            if (!silent) {
                level.playSound(null, pos, this.type.pressurePlateClickOff(), SoundSource.BLOCKS);
            }
            level.gameEvent(sourceEntity, GameEvent.BLOCK_DEACTIVATE, pos);
        } else if (isPressed && !wasPressed) {
            if (!silent) {
                level.playSound(null, pos, this.type.pressurePlateClickOn(), SoundSource.BLOCKS);
            }
            level.gameEvent(sourceEntity, GameEvent.BLOCK_ACTIVATE, pos);
        }

        if (isPressed) {
            level.scheduleTick(pos, this, this.getPressedTime());
        }
    }
}
