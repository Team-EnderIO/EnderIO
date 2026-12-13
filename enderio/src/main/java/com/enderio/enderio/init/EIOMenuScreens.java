package com.enderio.enderio.init;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.client.content.conduits.gui.ConduitScreen;
import com.enderio.enderio.client.content.filters.fluid.EnderFluidFilterScreen;
import com.enderio.enderio.client.content.filters.item.EnderItemFilterScreen;
import com.enderio.enderio.client.content.filters.item.LimitedItemFilterScreen;
import com.enderio.enderio.client.content.filters.redstone.RedstoneCountFilterScreen;
import com.enderio.enderio.client.content.filters.redstone.RedstoneDoubleChannelFilterScreen;
import com.enderio.enderio.client.content.filters.redstone.RedstoneTimerFilterScreen;
import com.enderio.enderio.client.content.filters.soul.EnderSoulFilterScreen;
import com.enderio.enderio.client.content.machines.gui.screen.AlloySmelterScreen;
import com.enderio.enderio.client.content.machines.gui.screen.AttractorObeliskScreen;
import com.enderio.enderio.client.content.machines.gui.screen.AversionObeliskScreen;
import com.enderio.enderio.client.content.machines.gui.screen.CapacitorBankScreen;
import com.enderio.enderio.client.content.machines.gui.screen.CrafterScreen;
import com.enderio.enderio.client.content.machines.gui.screen.DrainScreen;
import com.enderio.enderio.client.content.machines.gui.screen.EnchanterScreen;
import com.enderio.enderio.client.content.machines.gui.screen.FarmingStationScreen;
import com.enderio.enderio.client.content.machines.gui.screen.FluidTankScreen;
import com.enderio.enderio.client.content.machines.gui.screen.ImpulseHopperScreen;
import com.enderio.enderio.client.content.machines.gui.screen.InhibitorObeliskScreen;
import com.enderio.enderio.client.content.machines.gui.screen.NiardScreen;
import com.enderio.enderio.client.content.machines.gui.screen.PaintingMachineScreen;
import com.enderio.enderio.client.content.machines.gui.screen.PoweredSpawnerScreen;
import com.enderio.enderio.client.content.machines.gui.screen.RelocatorObeliskScreen;
import com.enderio.enderio.client.content.machines.gui.screen.SagMillScreen;
import com.enderio.enderio.client.content.machines.gui.screen.SlicerScreen;
import com.enderio.enderio.client.content.machines.gui.screen.SoulBinderScreen;
import com.enderio.enderio.client.content.machines.gui.screen.StirlingGeneratorScreen;
import com.enderio.enderio.client.content.machines.gui.screen.TravelAnchorScreen;
import com.enderio.enderio.client.content.machines.gui.screen.VacuumChestScreen;
import com.enderio.enderio.client.content.machines.gui.screen.VatScreen;
import com.enderio.enderio.client.content.machines.gui.screen.WeatherObeliskScreen;
import com.enderio.enderio.client.content.machines.gui.screen.WiredChargerScreen;
import com.enderio.enderio.client.content.machines.gui.screen.WirelessChargerScreen;
import com.enderio.enderio.client.content.machines.gui.screen.XPObeliskScreen;
import com.enderio.enderio.client.content.machines.gui.screen.XPVacuumScreen;
import com.enderio.enderio.client.content.tools.CoordinateMenuScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class EIOMenuScreens {
    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(EnderIO.MOD_ID);

    public static void register(IEventBus bus) {
        MENU_SCREENS.register(bus);
    }

    public static final DeferredHolder<?, ?> BASIC_ITEM_FILTER = MENU_SCREENS.registerScreen(EIOMenus.BASIC_ITEM_FILTER, EnderItemFilterScreen::new);
    public static final DeferredHolder<?, ?> ADVANCED_ITEM_FILTER = MENU_SCREENS.registerScreen(EIOMenus.ADVANCED_ITEM_FILTER, EnderItemFilterScreen::new);
    public static final DeferredHolder<?, ?> BIG_ITEM_FILTER = MENU_SCREENS.registerScreen(EIOMenus.BIG_ITEM_FILTER, EnderItemFilterScreen::new);
    public static final DeferredHolder<?, ?> BIG_ADVANCED_ITEM_FILTER = MENU_SCREENS.registerScreen(EIOMenus.BIG_ADVANCED_ITEM_FILTER, EnderItemFilterScreen::new);
    public static final DeferredHolder<?, ?> LIMITED_ITEM_FILTER = MENU_SCREENS.registerScreen(EIOMenus.LIMITED_ITEM_FILTER, LimitedItemFilterScreen::new);
    public static final DeferredHolder<?, ?> BASIC_FLUID_FILTER = MENU_SCREENS.registerScreen(EIOMenus.BASIC_FLUID_FILTER, EnderFluidFilterScreen::new);
    public static final DeferredHolder<?, ?> BASIC_SOUL_FILTER = MENU_SCREENS.registerScreen(EIOMenus.BASIC_SOUL_FILTER, EnderSoulFilterScreen::new);
    public static final DeferredHolder<?, ?> REDSTONE_DOUBLE_CHANNEL_FILTER = MENU_SCREENS.registerScreen(EIOMenus.REDSTONE_DOUBLE_CHANNEL_FILTER, RedstoneDoubleChannelFilterScreen::new);
    public static final DeferredHolder<?, ?> REDSTONE_TIMER_FILTER = MENU_SCREENS.registerScreen(EIOMenus.REDSTONE_TIMER_FILTER, RedstoneTimerFilterScreen::new);
    public static final DeferredHolder<?, ?> REDSTONE_COUNT_FILTER = MENU_SCREENS.registerScreen(EIOMenus.REDSTONE_COUNT_FILTER, RedstoneCountFilterScreen::new);

    public static final DeferredHolder<?, ?> ALLOY_SMELTER = MENU_SCREENS.registerScreen(EIOMenus.ALLOY_SMELTER, AlloySmelterScreen::new);
    public static final DeferredHolder<?, ?> SAG_MILL = MENU_SCREENS.registerScreen(EIOMenus.SAG_MILL, SagMillScreen::new);
    public static final DeferredHolder<?, ?> STIRLING_GENERATOR = MENU_SCREENS.registerScreen(EIOMenus.STIRLING_GENERATOR, StirlingGeneratorScreen::new);
    public static final DeferredHolder<?, ?> SLICE_N_SPLICE = MENU_SCREENS.registerScreen(EIOMenus.SLICE_N_SPLICE, SlicerScreen::new);
    public static final DeferredHolder<?, ?> IMPULSE_HOPPER = MENU_SCREENS.registerScreen(EIOMenus.IMPULSE_HOPPER, ImpulseHopperScreen::new);
    public static final DeferredHolder<?, ?> SOUL_BINDER = MENU_SCREENS.registerScreen(EIOMenus.SOUL_BINDER, SoulBinderScreen::new);
    public static final DeferredHolder<?, ?> POWERED_SPAWNER = MENU_SCREENS.registerScreen(EIOMenus.POWERED_SPAWNER, PoweredSpawnerScreen::new);
    public static final DeferredHolder<?, ?> VACUUM_CHEST = MENU_SCREENS.registerScreen(EIOMenus.VACUUM_CHEST, VacuumChestScreen::new);
    public static final DeferredHolder<?, ?> XP_VACUUM = MENU_SCREENS.registerScreen(EIOMenus.XP_VACUUM, XPVacuumScreen::new);
    public static final DeferredHolder<?, ?> CRAFTER = MENU_SCREENS.registerScreen(EIOMenus.CRAFTER, CrafterScreen::new);
    public static final DeferredHolder<?, ?> DRAIN = MENU_SCREENS.registerScreen(EIOMenus.DRAIN, DrainScreen::new);
    public static final DeferredHolder<?, ?> NIARD = MENU_SCREENS.registerScreen(EIOMenus.NIARD, NiardScreen::new);
    public static final DeferredHolder<?, ?> WIRED_CHARGER = MENU_SCREENS.registerScreen(EIOMenus.WIRED_CHARGER, WiredChargerScreen::new);
    public static final DeferredHolder<?, ?> WIRELESS_CHARGER = MENU_SCREENS.registerScreen(EIOMenus.WIRELESS_CHARGER, WirelessChargerScreen::new);
    public static final DeferredHolder<?, ?> PAINTING_MACHINE = MENU_SCREENS.registerScreen(EIOMenus.PAINTING_MACHINE, PaintingMachineScreen::new);
    public static final DeferredHolder<?, ?> TRAVEL_ANCHOR = MENU_SCREENS.registerScreen(EIOMenus.TRAVEL_ANCHOR, TravelAnchorScreen::new);
    public static final DeferredHolder<?, ?> XP_OBELISK = MENU_SCREENS.registerScreen(EIOMenus.XP_OBELISK, XPObeliskScreen::new);
    public static final DeferredHolder<?, ?> FARMING_STATION = MENU_SCREENS.registerScreen(EIOMenus.FARMING_STATION, FarmingStationScreen::new);
    public static final DeferredHolder<?, ?> INHIBITOR_OBELISK = MENU_SCREENS.registerScreen(EIOMenus.INHIBITOR_OBELISK, InhibitorObeliskScreen::new);
    public static final DeferredHolder<?, ?> AVERSION_OBELISK = MENU_SCREENS.registerScreen(EIOMenus.AVERSION_OBELISK, AversionObeliskScreen::new);
    public static final DeferredHolder<?, ?> RELOCATOR_OBELISK = MENU_SCREENS.registerScreen(EIOMenus.RELOCATOR_OBELISK, RelocatorObeliskScreen::new);
    public static final DeferredHolder<?, ?> ATTRACTOR_OBELISK = MENU_SCREENS.registerScreen(EIOMenus.ATTRACTOR_OBELISK, AttractorObeliskScreen::new);
    public static final DeferredHolder<?, ?> WEATHER_OBELISK = MENU_SCREENS.registerScreen(EIOMenus.WEATHER_OBELISK, WeatherObeliskScreen::new);
    public static final DeferredHolder<?, ?> VAT = MENU_SCREENS.registerScreen(EIOMenus.VAT, VatScreen::new);

    public static final DeferredHolder<?, ?> CAPACITOR_BANK = MENU_SCREENS.registerScreen(EIOMenus.CAPACITOR_BANK, CapacitorBankScreen::new);
    public static final DeferredHolder<?, ?> FLUID_TANK = MENU_SCREENS.registerScreen(EIOMenus.FLUID_TANK, FluidTankScreen::new);

    public static final DeferredHolder<?, ?> COORDINATE = MENU_SCREENS.registerScreen(EIOMenus.COORDINATE, CoordinateMenuScreen::new);
    public static final DeferredHolder<?, ?> CONDUIT_MENU = MENU_SCREENS.registerScreen(EIOMenus.CONDUIT_MENU, ConduitScreen::new);
    public static final DeferredHolder<?, ?> ENCHANTER = MENU_SCREENS.registerScreen(EIOMenus.ENCHANTER, EnchanterScreen::new);
}
