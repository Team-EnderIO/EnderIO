package com.enderio.enderio.content.filters.redstone;

import com.enderio.enderio.api.filter.RedstoneInputFilter;
import com.enderio.enderio.init.EIODataComponents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class RedstoneTimerFilter implements RedstoneInputFilter {

    public static final Component INSTANCE = new Component(0, 20);
    private final ItemStack stack;

    public RedstoneTimerFilter(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public int getInputSignal(Level level, BlockPos pos, Direction direction) {
        long ticks = getTicks(); //ensure no overflow
        ticks += 2; //TODO Conduits tick every 2 ticks, so make this clear in the gui
        ticks = Math.min(ticks, Integer.MAX_VALUE);
        int maxTicks = getMaxTicks();
        if (ticks >= maxTicks) {
            ticks = 0;
            setTimer(ticks, maxTicks);
            return 15;
        }
        setTimer(ticks, maxTicks);
        return 0;
    }

    public int getMaxTicks() {
        return stack.get(EIODataComponents.REDSTONE_TIMER_FILTER).maxTicks();
    }

    public int getTicks() {
        return stack.get(EIODataComponents.REDSTONE_TIMER_FILTER).ticks();
    }

    public void setTimer(int ticks, int maxTicks) {
        stack.set(EIODataComponents.REDSTONE_TIMER_FILTER, new Component(ticks, maxTicks));
    }

    public void setMaxTicks(int maxTicks) {
        stack.set(EIODataComponents.REDSTONE_TIMER_FILTER, new Component(0, maxTicks));
    }

    @Override
    public boolean isConfigured() {
        Component current = stack.get(EIODataComponents.REDSTONE_TIMER_FILTER);
        return current != null && !current.equals(INSTANCE);
    }

    public record Component(int ticks, int maxTicks) {
        public static final Codec<Component> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(ExtraCodecs.NON_NEGATIVE_INT.fieldOf("ticks").forGetter(Component::ticks),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("maxTicks").forGetter(Component::maxTicks))
                .apply(instance, Component::new)
        );

        public static final StreamCodec<ByteBuf, Component> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            Component::ticks,
            ByteBufCodecs.VAR_INT,
            Component::maxTicks,
            Component::new
        );
    }
}
