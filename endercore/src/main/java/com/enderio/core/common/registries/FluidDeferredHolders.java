package com.enderio.core.common.registries;

import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jspecify.annotations.Nullable;

public final class FluidDeferredHolders {
    private DeferredHolder<Fluid, ? extends FlowingFluid> fluid;
    private DeferredBlock<LiquidBlock> block;
    private @Nullable DeferredItem<BucketItem> bucket;

    public DeferredHolder<Fluid, ? extends FlowingFluid> fluid() {
        return fluid;
    }

    public DeferredBlock<LiquidBlock> block() {
        return block;
    }

    public @Nullable DeferredItem<BucketItem> bucket() {
        return bucket;
    }

    void fluid(DeferredHolder<Fluid, ? extends FlowingFluid> fluid) {
        this.fluid = fluid;
    }

    void block(DeferredBlock<LiquidBlock> block) {
        this.block = block;
    }

    void bucket(@Nullable DeferredItem<BucketItem> bucket) {
        this.bucket = bucket;
    }
}
