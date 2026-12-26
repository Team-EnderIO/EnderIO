package com.enderio.enderio.compat.jei_machines_to_merge.util;

import com.enderio.core.common.util.TooltipUtil;
import com.enderio.enderio.foundation.lang.EIOCommonLang;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Common machine recipe category utilities.
 * Currently has very little, but I'd like this to house some
 *  rendering stuff when that gets more complex.
 */
public abstract class MachineRecipeCategory<T> implements IRecipeCategory<T> {
    protected static boolean playerHasEnoughLevels(@Nullable LocalPlayer player, int cost) {
        if (player == null) {
            return true;
        }
        if (player.isCreative()) {
            return true;
        }
        return cost < 40 && cost <= player.experienceLevel;
    }

    /**
     * @param operationTime the operation time of the recipe, in ticks at the base usage.
     * @param baseUsage     the energy usage of the machine per tick, before capacitor scaling.
     */
    protected static Component getEnergyString(int operationTime, int baseUsage) {
        return TooltipUtil.withArgs(EIOCommonLang.ENERGY_AMOUNT,
                NumberFormat.getIntegerInstance(Locale.ENGLISH).format((long) operationTime * baseUsage));
    }
}
