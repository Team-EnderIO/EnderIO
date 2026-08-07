package com.enderio.enderio.content.machines.obelisks.weather;

import com.enderio.core.common.recipes.OutputStack;
import com.enderio.enderio.foundation.MachineRecipe;
import com.enderio.enderio.init.EIORecipeBookCategories;
import com.enderio.enderio.init.EIORecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;

import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;

public record WeatherChangeRecipe(FluidStackTemplate fluid, WeatherMode mode, PlacementInfo placementInfo)
        implements MachineRecipe<WeatherChangeRecipe.Input> {

    public static final MapCodec<WeatherChangeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(inst -> inst
        .group(FluidStackTemplate.CODEC.fieldOf("fluid").forGetter(WeatherChangeRecipe::fluid),
            WeatherMode.CODEC.fieldOf("mode").forGetter(WeatherChangeRecipe::mode))
        .apply(inst, WeatherChangeRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, WeatherChangeRecipe> STREAM_CODEC = StreamCodec
        .composite(FluidStackTemplate.STREAM_CODEC, WeatherChangeRecipe::fluid, WeatherMode.STREAM_CODEC,
            WeatherChangeRecipe::mode, WeatherChangeRecipe::new);

    public static final RecipeSerializer<WeatherChangeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public WeatherChangeRecipe(FluidStackTemplate fluid, WeatherMode mode) {
        this(fluid, mode, PlacementInfo.NOT_PLACEABLE);
    }

    @Override
    public int getOperationTime(Input input) {
        return 0;
    }

    @Override
    public List<OutputStack> craft(Input container, RandomSource randomSource, RegistryAccess registryAccess) {
        return List.of();
    }

    @Override
    public List<OutputStack> getResultStacks(RegistryAccess registryAccess) {
        return List.of();
    }

    @Override
    public boolean matches(Input input, Level level) {
        return FluidStack.isSameFluid(input.fluid(), fluid) && input.fluid.getAmount() >= fluid.amount();
    }

    @Override
    public RecipeSerializer<? extends Recipe<Input>> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<? extends Recipe<Input>> getType() {
        return EIORecipeTypes.WEATHER_CHANGE.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return placementInfo;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return EIORecipeBookCategories.WEATHER.get();
    }

    public record Input(FluidStack fluid, ItemStack fireworks) implements RecipeInput {

        @Override
        public ItemStack getItem(int index) {
            Objects.checkIndex(index, 1);
            return fireworks;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return fluid.isEmpty() && fireworks.isEmpty();
        }
    }

    public enum WeatherMode implements StringRepresentable {
        CLEAR("clear",
                new Fireworks(2,
                        List.of(new FireworkExplosion(FireworkExplosion.Shape.LARGE_BALL,
                                IntList.of(FireworkExplosion.defaultFireworkTint(DyeColor.YELLOW), FireworkExplosion.defaultFireworkTint(DyeColor.WHITE)),
                                IntList.of(FireworkExplosion.defaultFireworkTint(DyeColor.WHITE)), false, true)))),
        RAIN("rain",
                new Fireworks(2,
                        List.of(new FireworkExplosion(FireworkExplosion.Shape.LARGE_BALL,
                                IntList.of(FireworkExplosion.defaultFireworkTint(DyeColor.BLUE), FireworkExplosion.defaultFireworkTint(DyeColor.LIGHT_BLUE)),
                                IntList.of(FireworkExplosion.defaultFireworkTint(DyeColor.LIGHT_BLUE)), false, true)))),
        LIGHTNING("lightning",
                new Fireworks(2,
                        List.of(new FireworkExplosion(FireworkExplosion.Shape.LARGE_BALL,
                                IntList.of(FireworkExplosion.defaultFireworkTint(DyeColor.BLUE), FireworkExplosion.defaultFireworkTint(DyeColor.YELLOW)),
                                IntList.of(FireworkExplosion.defaultFireworkTint(DyeColor.YELLOW)), false, true))));

        public static final Codec<WeatherMode> CODEC = StringRepresentable.fromEnum(WeatherMode::values);
        public static final IntFunction<WeatherMode> BY_ID = ByIdMap.continuous(Enum::ordinal, values(),
                ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<ByteBuf, WeatherMode> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID,
                Enum::ordinal);
        private final String type;
        private final Fireworks fireworks;
        public static final Fireworks SURPRISE = new Fireworks(2,
                List.of(new FireworkExplosion(FireworkExplosion.Shape.LARGE_BALL,
                        IntList.of(FireworkExplosion.defaultFireworkTint(DyeColor.RED), FireworkExplosion.defaultFireworkTint(DyeColor.ORANGE),
                            FireworkExplosion.defaultFireworkTint(DyeColor.YELLOW), FireworkExplosion.defaultFireworkTint(DyeColor.GREEN),
                            FireworkExplosion.defaultFireworkTint(DyeColor.BLUE), FireworkExplosion.defaultFireworkTint(DyeColor.PURPLE)),
                        IntList.of(), true, true)));

        public static final Fireworks SURPRISE_2 = new Fireworks(2,
                List.of(new FireworkExplosion(
                        FireworkExplosion.Shape.LARGE_BALL, IntList.of(FireworkExplosion.defaultFireworkTint(DyeColor.LIGHT_BLUE),
                    FireworkExplosion.defaultFireworkTint(DyeColor.PINK), FireworkExplosion.defaultFireworkTint(DyeColor.WHITE)),
                        IntList.of(), true, true)));

        WeatherMode(String type, Fireworks fireworks) {
            this.type = type;
            this.fireworks = fireworks;
        }

        @Override
        public String getSerializedName() {
            return type;
        }

        public Fireworks getFireworks() {
            return fireworks;
        }
    }
}
