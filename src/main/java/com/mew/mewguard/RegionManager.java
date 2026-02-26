package com.mew.mewguard;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;

public class RegionManager extends SavedData {
    private final Map<String, Region> regionsByName = new HashMap<>();
    private final Map<ChunkPos, List<Region>> spatialIndex = new HashMap<>();
    private final Map<UUID, List<String>> regionsByOwner = new HashMap<>();

    private RegionManager() {}

    public static SavedData.Factory<RegionManager> factory() {
        return new SavedData.Factory<>(RegionManager::create, RegionManager::load);
    }

    public static RegionManager create() {
        return new RegionManager();
    }

    public static RegionManager load(CompoundTag tag, HolderLookup.Provider provider) {
        RegionManager manager = new RegionManager();

        ListTag regionsList = tag.getList("regions", Tag.TAG_COMPOUND);
        for (int i = 0; i < regionsList.size(); i++) {
            CompoundTag regionTag = regionsList.getCompound(i);
            try {
                Region region = Region.fromNbt(regionTag);
                manager.regionsByName.put(region.getName(), region);
                manager.regionsByOwner
                    .computeIfAbsent(region.getOwnerUuid(), k -> new ArrayList<>())
                    .add(region.getName());
            } catch (Exception e) {
                MewGuard.LOGGER.error("Failed to load region from NBT", e);
            }
        }

        manager.rebuildSpatialIndex();
        return manager;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag regionsList = new ListTag();
        for (Region region : regionsByName.values()) {
            regionsList.add(region.toNbt());
        }
        tag.put("regions", regionsList);
        return tag;
    }

    public boolean addRegion(Region region) {
        if (regionsByName.containsKey(region.getName())) {
            return false;
        }
        if (checkOverlap(region) != null) {
            return false;
        }

        regionsByName.put(region.getName(), region);
        regionsByOwner
            .computeIfAbsent(region.getOwnerUuid(), k -> new ArrayList<>())
            .add(region.getName());
        addToSpatialIndex(region);
        setDirty();
        return true;
    }

    public boolean removeRegion(String name) {
        Region region = regionsByName.remove(name);
        if (region == null) return false;

        List<String> ownerRegions = regionsByOwner.get(region.getOwnerUuid());
        if (ownerRegions != null) {
            ownerRegions.remove(name);
            if (ownerRegions.isEmpty()) {
                regionsByOwner.remove(region.getOwnerUuid());
            }
        }
        removeFromSpatialIndex(region);
        setDirty();
        return true;
    }

    public Region getRegion(String name) {
        return regionsByName.get(name);
    }

    public List<Region> getRegionsByOwner(UUID owner) {
        List<String> names = regionsByOwner.get(owner);
        if (names == null || names.isEmpty()) return Collections.emptyList();

        List<Region> result = new ArrayList<>();
        for (String name : names) {
            Region r = regionsByName.get(name);
            if (r != null) result.add(r);
        }
        return result;
    }

    public List<Region> getRegionsAtPos(BlockPos pos, ResourceKey<Level> dimension) {
        ChunkPos chunk = new ChunkPos(pos);
        List<Region> candidates = spatialIndex.get(chunk);
        if (candidates == null || candidates.isEmpty()) return Collections.emptyList();

        List<Region> result = new ArrayList<>();
        for (Region r : candidates) {
            if (r.getDimension().equals(dimension) && r.contains(pos)) {
                result.add(r);
            }
        }
        return result;
    }

    public Region getRegionAtPos(BlockPos pos, ResourceKey<Level> dimension) {
        ChunkPos chunk = new ChunkPos(pos);
        List<Region> candidates = spatialIndex.get(chunk);
        if (candidates == null || candidates.isEmpty()) return null;

        for (Region r : candidates) {
            if (r.getDimension().equals(dimension) && r.contains(pos)) {
                return r;
            }
        }
        return null;
    }

    public boolean isProtected(BlockPos pos, ResourceKey<Level> dimension) {
        return getRegionAtPos(pos, dimension) != null;
    }

    public boolean canInteract(UUID playerUuid, BlockPos pos, ResourceKey<Level> dimension) {
        Region region = getRegionAtPos(pos, dimension);
        if (region == null) return true;
        return region.isMember(playerUuid);
    }

    public boolean hasAnyRegion(UUID playerUuid) {
        List<String> owned = regionsByOwner.get(playerUuid);
        if (owned != null && !owned.isEmpty()) return true;

        for (Region region : regionsByName.values()) {
            if (region.isMember(playerUuid)) return true;
        }
        return false;
    }

    public Collection<Region> getAllRegions() {
        return Collections.unmodifiableCollection(regionsByName.values());
    }

    public String checkOverlap(Region candidate) {
        Set<ChunkPos> candidateChunks = candidate.getChunks();
        Set<String> checked = new HashSet<>();

        for (ChunkPos chunk : candidateChunks) {
            List<Region> candidates = spatialIndex.get(chunk);
            if (candidates == null) continue;

            for (Region existing : candidates) {
                if (checked.contains(existing.getName())) continue;
                checked.add(existing.getName());

                if (existing.overlaps(candidate)) {
                    return existing.getName();
                }
            }
        }
        return null;
    }

    private void rebuildSpatialIndex() {
        spatialIndex.clear();
        for (Region region : regionsByName.values()) {
            addToSpatialIndex(region);
        }
    }

    private void addToSpatialIndex(Region region) {
        for (ChunkPos chunk : region.getChunks()) {
            spatialIndex.computeIfAbsent(chunk, k -> new ArrayList<>()).add(region);
        }
    }

    private void removeFromSpatialIndex(Region region) {
        for (ChunkPos chunk : region.getChunks()) {
            List<Region> list = spatialIndex.get(chunk);
            if (list != null) {
                list.remove(region);
                if (list.isEmpty()) {
                    spatialIndex.remove(chunk);
                }
            }
        }
    }
}
