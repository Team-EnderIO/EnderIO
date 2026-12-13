package com.enderio.enderio.init;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.client.content.machines.renderer.blockentity.CapacitorBankBER;
import com.enderio.enderio.client.content.machines.renderer.blockentity.FluidTankBER;
import com.enderio.enderio.client.content.machines.renderer.blockentity.NiardBER;
import com.enderio.enderio.client.content.machines.renderer.blockentity.ObeliskBER;
import com.enderio.enderio.client.content.machines.renderer.blockentity.PoweredSpawnerBER;
import com.enderio.enderio.client.content.misc_blocks.EnderSkullRenderer;
import com.enderio.enderio.content.machines.capacitor_bank.CapacitorTier;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.util.Util;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Map;

public class EIOBlockEntityRenderers {
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS =
        DependentDeferredRegister.createBlockEntityRenderers(EnderIO.MOD_ID);

    public static void register(IEventBus bus) {
        BLOCK_ENTITY_RENDERERS.register(bus);
    }
// TODO 26.4 why is this a problem?
//    public static final Map<CapacitorTier, DeferredHolder<?, ?>> CAPACITOR_BANKS = Util
//        .make(() -> {
//            Map<CapacitorTier, DeferredHolder<?, ?>> map = Maps.newHashMap();
//            for (var tier : CapacitorTier.values()) {
//                map.put(tier, BLOCK_ENTITY_RENDERERS.registerRenderer(EIOBlockEntities.CAPACITOR_BANKS.get(tier), CapacitorBankBER::new));
//            }
//            return ImmutableMap.copyOf(map);
//        });

    public static final DeferredHolder<?, ?> NIARD = BLOCK_ENTITY_RENDERERS.registerRenderer(EIOBlockEntities.NIARD, NiardBER::new);
    public static final DeferredHolder<?, ?> XP_OBELISK = BLOCK_ENTITY_RENDERERS.registerRenderer(EIOBlockEntities.XP_OBELISK, _ -> new ObeliskBER(EIOItems.EXPERIENCE_ROD::get));
    public static final DeferredHolder<?, ?> INHIBITOR_OBELISK = BLOCK_ENTITY_RENDERERS.registerRenderer(EIOBlockEntities.INHIBITOR_OBELISK, _ -> new ObeliskBER(() -> Items.ENDER_PEARL));
    public static final DeferredHolder<?, ?> AVERSION_OBELISK = BLOCK_ENTITY_RENDERERS.registerRenderer(EIOBlockEntities.AVERSION_OBELISK, _ -> new ObeliskBER(EIOBlocks.ENDERMAN_HEAD::asItem));
    public static final DeferredHolder<?, ?> RELOCATOR_OBELISK = BLOCK_ENTITY_RENDERERS.registerRenderer(EIOBlockEntities.RELOCATOR_OBELISK, _ -> new ObeliskBER(EIOItems.ELECTROMAGNET::get));
    public static final DeferredHolder<?, ?> WEATHER_OBELISK = BLOCK_ENTITY_RENDERERS.registerRenderer(EIOBlockEntities.WEATHER_OBELISK, _ -> new ObeliskBER(() -> Items.FIREWORK_ROCKET));

    public static final DeferredHolder<?, ?> MIND_KILLER = BLOCK_ENTITY_RENDERERS.registerRenderer(EIOBlockEntities.MIND_KILLER, _ -> new ObeliskBER(() -> Items.ZOMBIE_HEAD));

    public static final DeferredHolder<?, ?> FLUID_TANK = BLOCK_ENTITY_RENDERERS.registerRenderer(EIOBlockEntities.FLUID_TANK, FluidTankBER::new);
    public static final DeferredHolder<?, ?> PRESSURIZED_FLUID_TANK = BLOCK_ENTITY_RENDERERS.registerRenderer(EIOBlockEntities.PRESSURIZED_FLUID_TANK, FluidTankBER::new);
    public static final DeferredHolder<?, ?> POWERED_SPAWNER = BLOCK_ENTITY_RENDERERS.registerRenderer(EIOBlockEntities.POWERED_SPAWNER, PoweredSpawnerBER::new);

    public static final DeferredHolder<?, ?> ENDER_SKULL = BLOCK_ENTITY_RENDERERS.registerRenderer(EIOBlockEntities.ENDER_SKULL, EnderSkullRenderer::new);
}
