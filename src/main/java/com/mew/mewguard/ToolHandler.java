package com.mew.mewguard;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

@EventBusSubscriber(modid = MewGuard.MODID)
public class ToolHandler {

    private static int tickCounter = 0;
    private static final int PARTICLE_INTERVAL = 4; // every 4 ticks = 5x/second

    // Gold hoe equip detection
    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.getSlot() != EquipmentSlot.MAINHAND) return;
        if (!event.getTo().is(Items.GOLDEN_HOE)) return;

        Messages.sendChat(player, "tool.select_info");
    }

    // Gold hoe LMB → set pos1
    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.getMainHandItem().is(Items.GOLDEN_HOE)) return;

        event.setCanceled(true);

        BlockPos pos = event.getPos();
        var dim = event.getLevel().dimension();

        SelectionManager.setPos1(player.getUUID(), pos, dim);
        Messages.sendChat(player, "tool.pos1_set", pos.getX(), pos.getY(), pos.getZ());
    }

    // Gold hoe RMB → set pos2 | Stick RMB → inspect region
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        // --- Stick: inspect region ---
        if (player.getMainHandItem().is(Items.STICK)) {
            event.setCanceled(true);
            RegionManager mgr = MewGuard.getRegionManager();
            if (mgr == null) return;

            BlockPos pos = event.getPos();
            var dim = event.getLevel().dimension();
            Region region = mgr.getRegionAtPos(pos, dim);

            if (region != null) {
                Messages.sendChat(player, "tool.stick_region",
                        region.getName(), region.getOwnerName(), region.getMemberCount());
            } else {
                Messages.sendChat(player, "tool.stick_no_region");
            }
            return;
        }

        // --- Gold hoe: set pos2 ---
        if (!player.getMainHandItem().is(Items.GOLDEN_HOE)) return;

        event.setCanceled(true);

        BlockPos pos = event.getPos();
        var dim = event.getLevel().dimension();

        SelectionManager.setPos2(player.getUUID(), pos, dim);

        long volume = SelectionManager.getVolume(player.getUUID());
        Messages.sendChat(player, "tool.pos2_set", pos.getX(), pos.getY(), pos.getZ(), volume);
    }

    // Login message
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return;

        if (!mgr.hasAnyRegion(player.getUUID())) {
            Messages.sendChat(player, "login.no_region");
        }
    }

    // Logout cleanup
    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SelectionManager.clearSelection(event.getEntity().getUUID());
    }

    // --- Persistent rotating particles every 4 ticks ---
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        tickCounter++;
        if (tickCounter % PARTICLE_INTERVAL != 0) return;

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;

        // Phase cycles 0→19, shifts particle positions along edges
        double phase = (tickCounter / PARTICLE_INTERVAL) % 20 * 0.5;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!SelectionManager.hasCompleteSelection(player.getUUID())) continue;
            var sel = SelectionManager.getSelection(player.getUUID());
            showRotatingParticles(player, sel.getPos1(), sel.getPos2(), phase);
        }
    }

    /**
     * Show particles along the 12 edges of the selection cuboid with a rotating phase.
     * Particles shift positions each cycle, creating a "flowing" effect along edges.
     * Sent only to the selecting player.
     */
    private static void showRotatingParticles(ServerPlayer player, BlockPos pos1, BlockPos pos2, double phase) {
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        double minX = pos1.getX();
        double minY = pos1.getY();
        double minZ = pos1.getZ();
        double maxX = pos2.getX() + 1;
        double maxY = pos2.getY() + 1;
        double maxZ = pos2.getZ() + 1;

        int totalEdgeLength = (int)(4 * ((maxX - minX) + (maxY - minY) + (maxZ - minZ)));
        double step = Math.max(1.0, totalEdgeLength / 100.0); // max ~100 particles per cycle
        double offset = phase % step;

        // 4 edges along X
        for (double x = minX + offset; x <= maxX; x += step) {
            sendParticle(serverLevel, player, x, minY, minZ);
            sendParticle(serverLevel, player, x, minY, maxZ);
            sendParticle(serverLevel, player, x, maxY, minZ);
            sendParticle(serverLevel, player, x, maxY, maxZ);
        }
        // 4 edges along Y
        for (double y = minY + offset; y <= maxY; y += step) {
            sendParticle(serverLevel, player, minX, y, minZ);
            sendParticle(serverLevel, player, minX, y, maxZ);
            sendParticle(serverLevel, player, maxX, y, minZ);
            sendParticle(serverLevel, player, maxX, y, maxZ);
        }
        // 4 edges along Z
        for (double z = minZ + offset; z <= maxZ; z += step) {
            sendParticle(serverLevel, player, minX, minY, z);
            sendParticle(serverLevel, player, minX, maxY, z);
            sendParticle(serverLevel, player, maxX, minY, z);
            sendParticle(serverLevel, player, maxX, maxY, z);
        }
    }

    private static void sendParticle(ServerLevel level, ServerPlayer player, double x, double y, double z) {
        level.sendParticles(player, ParticleTypes.HAPPY_VILLAGER, true, x, y, z, 1, 0, 0, 0, 0);
    }
}
