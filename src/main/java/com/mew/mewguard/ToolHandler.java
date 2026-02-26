package com.mew.mewguard;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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

@EventBusSubscriber(modid = MewGuard.MODID)
public class ToolHandler {

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.getSlot() != EquipmentSlot.MAINHAND) return;
        if (!event.getTo().is(Items.GOLDEN_HOE)) return;

        Messages.sendChat(player, "tool.select_info");
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.getMainHandItem().is(Items.GOLDEN_HOE)) return;

        event.setCanceled(true);

        BlockPos pos = event.getPos();
        var dim = event.getLevel().dimension();

        SelectionManager.setPos1(player.getUUID(), pos, dim);

        if (SelectionManager.hasCompleteSelection(player.getUUID())) {
            Messages.sendChat(player, "tool.pos1_set", pos.getX(), pos.getY(), pos.getZ());
            var sel = SelectionManager.getSelection(player.getUUID());
            showSelectionParticles(player, sel.getPos1(), sel.getPos2());
        } else {
            Messages.sendChat(player, "tool.pos1_set", pos.getX(), pos.getY(), pos.getZ());
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!player.getMainHandItem().is(Items.GOLDEN_HOE)) return;

        event.setCanceled(true);

        BlockPos pos = event.getPos();
        var dim = event.getLevel().dimension();

        SelectionManager.setPos2(player.getUUID(), pos, dim);

        long volume = SelectionManager.getVolume(player.getUUID());
        Messages.sendChat(player, "tool.pos2_set", pos.getX(), pos.getY(), pos.getZ(), volume);

        if (SelectionManager.hasCompleteSelection(player.getUUID())) {
            var sel = SelectionManager.getSelection(player.getUUID());
            showSelectionParticles(player, sel.getPos1(), sel.getPos2());
        }
    }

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

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SelectionManager.clearSelection(event.getEntity().getUUID());
    }

    /**
     * Show particles along the 12 edges of the selection cuboid.
     * Only sent to the selecting player.
     */
    private static void showSelectionParticles(ServerPlayer player, BlockPos pos1, BlockPos pos2) {
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        int minX = pos1.getX();
        int minY = pos1.getY();
        int minZ = pos1.getZ();
        int maxX = pos2.getX() + 1; // +1 because block positions are corners
        int maxY = pos2.getY() + 1;
        int maxZ = pos2.getZ() + 1;

        // Limit particles for very large selections
        int totalEdgeLength = 4 * ((maxX - minX) + (maxY - minY) + (maxZ - minZ));
        int step = Math.max(1, totalEdgeLength / 200); // max ~200 particles

        // 4 edges along X
        for (int x = minX; x <= maxX; x += step) {
            sendParticle(serverLevel, player, x, minY, minZ);
            sendParticle(serverLevel, player, x, minY, maxZ);
            sendParticle(serverLevel, player, x, maxY, minZ);
            sendParticle(serverLevel, player, x, maxY, maxZ);
        }
        // 4 edges along Y
        for (int y = minY; y <= maxY; y += step) {
            sendParticle(serverLevel, player, minX, y, minZ);
            sendParticle(serverLevel, player, minX, y, maxZ);
            sendParticle(serverLevel, player, maxX, y, minZ);
            sendParticle(serverLevel, player, maxX, y, maxZ);
        }
        // 4 edges along Z
        for (int z = minZ; z <= maxZ; z += step) {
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
