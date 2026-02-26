package com.mew.mewguard;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.fml.config.ModConfig;

@Mod(MewGuard.MODID)
public class MewGuard {
    public static final String MODID = "mewguard";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static RegionManager regionManager;

    public MewGuard(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, MewGuardConfig.SPEC);

        NeoForge.EVENT_BUS.register(this);
        LOGGER.info("MewGuard initialized");
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        regionManager = event.getServer().overworld().getDataStorage()
            .computeIfAbsent(RegionManager.factory(), "mewguard_regions");
        LOGGER.info("MewGuard regions loaded: {} regions", regionManager.getAllRegions().size());
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        regionManager = null;
        LOGGER.info("MewGuard server stopping");
    }

    public static RegionManager getRegionManager() { return regionManager;
    }
}
