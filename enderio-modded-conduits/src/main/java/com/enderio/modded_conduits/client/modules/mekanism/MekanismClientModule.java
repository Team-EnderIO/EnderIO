package com.enderio.modded_conduits.client.modules.mekanism;

import com.enderio.enderio.api.conduits.screen.RegisterConduitScreenTypesEvent;
import com.enderio.modded_conduits.client.ConduitClientModule;
import com.enderio.modded_conduits.client.modules.mekanism.screens.ChemicalConduitScreenType;
import com.enderio.modded_conduits.client.modules.mekanism.screens.EnderChemicalFilterScreen;
import com.enderio.modded_conduits.client.modules.mekanism.screens.HeatConduitScreenType;
import com.enderio.modded_conduits.common.ModdedConduits;
import com.enderio.modded_conduits.common.modules.mekanism.MekanismModule;
import com.enderio.modded_conduits.common.modules.mekanism.chemical_filter.EnderChemicalFilter;
import net.minecraft.core.Holder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class MekanismClientModule implements ConduitClientModule {

    public static final MekanismClientModule INSTANCE = new MekanismClientModule();

    private static final DependentDeferredRegister.MenuScreen MENU_SCREEN = DependentDeferredRegister.createMenuScreens(ModdedConduits.MOD_ID);

    public static final DeferredHolder<?, ?> CHEMICAL_FILTER_SCREEN = MENU_SCREEN.registerScreen(MekanismModule.CHEMICAL_FILTER_MENU, EnderChemicalFilterScreen::new);

    private MekanismClientModule() {
    }

    @Override
    public void initialize(IEventBus modEventBus) {
        modEventBus.addListener(this::registerConduitScreenTypes);
        modEventBus.addListener(this::registerClientComponents);
        MENU_SCREEN.register(modEventBus);
    }

    private void registerConduitScreenTypes(RegisterConduitScreenTypesEvent event) {
        event.register(MekanismModule.TYPE_CHEMICAL.get(), new ChemicalConduitScreenType());
        event.register(MekanismModule.TYPE_HEAT.get(), new HeatConduitScreenType());
    }

    private void registerClientComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(EnderChemicalFilter.class, ClientEnderChemicalFilterTooltip::new);
    }
}
