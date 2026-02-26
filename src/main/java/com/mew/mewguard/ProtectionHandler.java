package com.mew.mewguard;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

@EventBusSubscriber(modid = MewGuard.MODID)
public class ProtectionHandler {

    // 1. Block Breaking
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel().isClientSide()) return;
        Player player = event.getPlayer();
        if (player instanceof ServerPlayer sp && sp.hasPermissions(2)) return;

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return;

        BlockPos pos = event.getPos();
        ResourceKey<Level> dim = ((Level) event.getLevel()).dimension();

        if (!mgr.canInteract(player.getUUID(), pos, dim)) {
            event.setCanceled(true);
            if (player instanceof ServerPlayer sp) {
                Messages.sendActionBar(sp, "protection.denied");
            }
        }
    }

    // 2. Block Placing
    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof Player player)) return;
        if (player instanceof ServerPlayer sp && sp.hasPermissions(2)) return;

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return;

        BlockPos pos = event.getPos();
        ResourceKey<Level> dim = ((Level) event.getLevel()).dimension();

        if (!mgr.canInteract(player.getUUID(), pos, dim)) {
            event.setCanceled(true);
            if (player instanceof ServerPlayer sp) {
                Messages.sendActionBar(sp, "protection.denied");
            }
        }
    }

    // 3. Block Interactions (chests, doors, buttons, etc.) — LOW priority so ToolHandler runs first
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBlockInteract(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // Skip if player is holding gold hoe — ToolHandler handles that
        if (player.getMainHandItem().is(net.minecraft.world.item.Items.GOLDEN_HOE)) return;
        if (player.hasPermissions(2)) return;

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return;

        BlockPos pos = event.getPos();
        ResourceKey<Level> dim = event.getLevel().dimension();

        if (!mgr.canInteract(player.getUUID(), pos, dim)) {
            event.setCanceled(true);
            Messages.sendActionBar(player, "protection.denied");
        }
    }

    // 4 & 5. PVP Protection + Animal Killing (combined in LivingIncomingDamageEvent)
    @SubscribeEvent
    public static void onLivingAttack(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide()) return;

        // Check if attacker is a player
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) return;
        if (attacker.hasPermissions(2)) return;

        // Check if target is a player (PVP) or animal
        if (!(event.getEntity() instanceof Player) && !(event.getEntity() instanceof Animal)) return;

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return;

        BlockPos targetPos = event.getEntity().blockPosition();
        ResourceKey<Level> dim = event.getEntity().level().dimension();

        if (!mgr.canInteract(attacker.getUUID(), targetPos, dim)) {
            event.setCanceled(true);
            Messages.sendActionBar(attacker, "protection.denied");
        }
    }

    // 6. Entity Interaction (milking, shearing, leads, trading)
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.hasPermissions(2)) return;

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return;

        BlockPos pos = event.getTarget().blockPosition();
        ResourceKey<Level> dim = event.getLevel().dimension();

        if (!mgr.canInteract(player.getUUID(), pos, dim)) {
            event.setCanceled(true);
            Messages.sendActionBar(player, "protection.denied");
        }
    }

    // 7. Explosion Protection — remove protected blocks from explosion
    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return;

        ResourceKey<Level> dim = event.getLevel().dimension();

        // Remove protected blocks
        event.getAffectedBlocks().removeIf(pos -> mgr.isProtected(pos, dim));

        // Also protect entities inside regions from explosion damage
        event.getAffectedEntities().removeIf(entity -> mgr.isProtected(entity.blockPosition(), dim));
    }

    // 8. Farmland Trampling
    @SubscribeEvent
    public static void onFarmlandTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (event.getLevel().isClientSide()) return;

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return;

        BlockPos pos = event.getPos();
        ResourceKey<Level> dim = ((Level) event.getLevel()).dimension();

        // If entity is a player, check membership; otherwise block all trampling in regions
        if (event.getEntity() instanceof ServerPlayer player) {
            if (player.hasPermissions(2)) return;
            if (!mgr.canInteract(player.getUUID(), pos, dim)) {
                event.setCanceled(true);
                Messages.sendActionBar(player, "protection.denied");
            }
        } else {
            // Non-player entities (mobs etc.) — block trampling in any protected region
            if (mgr.isProtected(pos, dim)) {
                event.setCanceled(true);
            }
        }
    }
}
