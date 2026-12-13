package com.enderio.core.common.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class FluidDeferredRegister {
    private final DeferredRegister<Fluid> fluids;
    private final DeferredRegister.Blocks blocks;
    private final DeferredRegister.Items items;

    public static FluidDeferredRegister create(String namespace) {
        return new FluidDeferredRegister(namespace);
    }

    protected FluidDeferredRegister(String namespace) {
        fluids = DeferredRegister.create(Registries.FLUID, namespace);
        blocks = DeferredRegister.createBlocks(namespace);
        items = DeferredRegister.createItems(namespace);
    }

    public Builder builder(String name) {
        return new Builder(name);
    }

    public DeferredRegister<Fluid> fluidsRegister() {
        return fluids;
    }

    public DeferredRegister.Items itemsRegister() {
        return items;
    }

    public DeferredRegister.Blocks blocksRegister() {
        return blocks;
    }

    public void register(IEventBus bus) {
        fluids.register(bus);
        blocks.register(bus);
        items.register(bus);
    }

    public class Builder {
        private final String name;

        private BiFunction<Fluid.Properties, Supplier<LiquidBlock>, FlowingFluid> fluidFactory;
        private Fluid.Properties fluidProperties;
        private BiFunction<FlowingFluid, BlockBehaviour.Properties, ? extends LiquidBlock> blockFactory;
        private BlockBehaviour.Properties blockProperties;

        @Nullable
        private BiFunction<Fluid, Item.Properties, BucketItem> bucketFactory;

        private Builder(String name) {
            this.name = name;

            fluidProperties = Fluid.Properties.of();

            fluidFactory = BaseFlowingFluid::new;
            blockFactory = LiquidBlock::new;
            blockProperties = BlockBehaviour.Properties.ofFullCopy(Blocks.WATER);
        }

        public Builder customFluid(BiFunction<Fluid.Properties, Supplier<LiquidBlock>, FlowingFluid> fluidFactory) {
            this.fluidFactory = fluidFactory;
            return this;
        }

        public Builder fluidProperties(UnaryOperator<Fluid.Properties> fluidProperties) {
            this.fluidProperties = fluidProperties.apply(this.fluidProperties);
            return this;
        }

        public Builder defaultBucket() {
            this.bucketFactory = (fluid, p) -> new BucketItem(fluid, p
                .craftRemainder(Items.BUCKET).stacksTo(1));
            return this;
        }

        public Builder bucketFactory(BiFunction<Fluid, Item.Properties, BucketItem> bucketFactory) {
            this.bucketFactory = bucketFactory;
            return this;
        }

        public Builder noBucket() {
            this.bucketFactory = null;
            return this;
        }

        public Builder blockProperties(UnaryOperator<BlockBehaviour.Properties> blockProperties) {
            this.blockProperties = blockProperties.apply(this.blockProperties);
            return this;
        }

        public FluidDeferredHolders register() {
            // Create the holder instance now so that we can reference it in the factories below.
            var holders = new FluidDeferredHolders();

            // Register everything.

            if (bucketFactory != null) {
                holders.bucket(items.registerItem(name + "_bucket", p -> bucketFactory.apply(holders.fluid().get(), p)));
                fluidProperties = fluidProperties.bucketItem(holders.bucket().key()).soundEvent(SoundEvents.BUCKET_FILL);
            }

            holders.fluid(fluids.register("fluid_" + name, () -> fluidFactory.apply(fluidProperties, holders.block())));

            // TODO: Properly embrace supplier here
            holders.block(blocks.registerBlock(name, p -> blockFactory.apply(holders.fluid().get(), p), () -> blockProperties));

            return holders;
        }
    }
}
