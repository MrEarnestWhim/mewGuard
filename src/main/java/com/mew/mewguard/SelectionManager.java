package com.mew.mewguard;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SelectionManager {
    private static final Map<UUID, Selection> selections = new HashMap<>();

    public static class Selection {
        private BlockPos pos1;
        private BlockPos pos2;
        private ResourceKey<Level> dimension;

        public BlockPos getPos1() { return pos1; }
        public BlockPos getPos2() { return pos2; }
        public ResourceKey<Level> getDimension() { return dimension; }
    }

    public static void setPos1(UUID playerUuid, BlockPos pos, ResourceKey<Level> dim) {
        Selection sel = selections.computeIfAbsent(playerUuid, k -> new Selection());
        // If pos2 exists in different dimension, clear it
        if (sel.pos2 != null && sel.dimension != null && !sel.dimension.equals(dim)) {
            sel.pos2 = null;
        }
        sel.pos1 = pos;
        sel.dimension = dim;
        normalize(sel);
    }

    public static void setPos2(UUID playerUuid, BlockPos pos, ResourceKey<Level> dim) {
        Selection sel = selections.computeIfAbsent(playerUuid, k -> new Selection());
        // If pos1 exists in different dimension, clear it
        if (sel.pos1 != null && sel.dimension != null && !sel.dimension.equals(dim)) {
            sel.pos1 = null;
        }
        sel.pos2 = pos;
        sel.dimension = dim;
        normalize(sel);
    }

    public static Selection getSelection(UUID playerUuid) {
        return selections.get(playerUuid);
    }

    public static void clearSelection(UUID playerUuid) {
        selections.remove(playerUuid);
    }

    public static boolean hasCompleteSelection(UUID playerUuid) {
        Selection sel = selections.get(playerUuid);
        return sel != null && sel.pos1 != null && sel.pos2 != null;
    }

    public static long getVolume(UUID playerUuid) {
        Selection sel = selections.get(playerUuid);
        if (sel == null || sel.pos1 == null || sel.pos2 == null) return 0;
        // After normalization, pos1 is min, pos2 is max
        return (long)(sel.pos2.getX() - sel.pos1.getX() + 1)
             * (sel.pos2.getY() - sel.pos1.getY() + 1)
             * (sel.pos2.getZ() - sel.pos1.getZ() + 1);
    }

    /**
     * Expand selection upward. Positive amount = increase pos2.Y.
     * Negative amount = decrease pos2.Y (but not below pos1.Y).
     */
    public static void expandUp(UUID playerUuid, int amount) {
        Selection sel = selections.get(playerUuid);
        if (sel == null || sel.pos1 == null || sel.pos2 == null) return;
        int newY = sel.pos2.getY() + amount;
        // Don't go below pos1.y
        newY = Math.max(newY, sel.pos1.getY());
        sel.pos2 = new BlockPos(sel.pos2.getX(), newY, sel.pos2.getZ());
    }

    /**
     * Expand selection downward. Positive amount = decrease pos1.Y (go deeper).
     * Negative amount = increase pos1.Y (but not above pos2.Y).
     */
    public static void expandDown(UUID playerUuid, int amount) {
        Selection sel = selections.get(playerUuid);
        if (sel == null || sel.pos1 == null || sel.pos2 == null) return;
        int newY = sel.pos1.getY() - amount;
        // Don't go above pos2.y
        newY = Math.min(newY, sel.pos2.getY());
        sel.pos1 = new BlockPos(sel.pos1.getX(), newY, sel.pos1.getZ());
    }

    /**
     * Expand selection to full world height.
     */
    public static void expandVert(UUID playerUuid, int minY, int maxY) {
        Selection sel = selections.get(playerUuid);
        if (sel == null || sel.pos1 == null || sel.pos2 == null) return;
        sel.pos1 = new BlockPos(sel.pos1.getX(), minY, sel.pos1.getZ());
        sel.pos2 = new BlockPos(sel.pos2.getX(), maxY, sel.pos2.getZ());
    }

    /**
     * Normalize selection so pos1 is always min corner, pos2 is always max corner.
     * Only normalizes if both positions exist.
     */
    private static void normalize(Selection sel) {
        if (sel.pos1 == null || sel.pos2 == null) return;
        BlockPos p1 = sel.pos1;
        BlockPos p2 = sel.pos2;
        sel.pos1 = new BlockPos(
            Math.min(p1.getX(), p2.getX()),
            Math.min(p1.getY(), p2.getY()),
            Math.min(p1.getZ(), p2.getZ())
        );
        sel.pos2 = new BlockPos(
            Math.max(p1.getX(), p2.getX()),
            Math.max(p1.getY(), p2.getY()),
            Math.max(p1.getZ(), p2.getZ())
        );
    }
}
