package com.mew.mewguard;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.*;

public class Region {
    private final String name;
    private final UUID ownerUuid;
    private final String ownerName;
    private final ResourceKey<Level> dimension;
    private BlockPos pos1; // min corner (always normalized)
    private BlockPos pos2; // max corner (always normalized)
    private final Set<UUID> members;
    private final Map<UUID, String> memberNames;

    public Region(String name, UUID ownerUuid, String ownerName, 
                  ResourceKey<Level> dimension, BlockPos p1, BlockPos p2) {
        this.name = name;
        this.ownerUuid = ownerUuid;
        this.ownerName = ownerName;
        this.dimension = dimension;
        this.members = new HashSet<>();
        this.memberNames = new HashMap<>();
        // Normalize: pos1 = min, pos2 = max
        this.pos1 = new BlockPos(
            Math.min(p1.getX(), p2.getX()),
            Math.min(p1.getY(), p2.getY()),
            Math.min(p1.getZ(), p2.getZ())
        );
        this.pos2 = new BlockPos(
            Math.max(p1.getX(), p2.getX()),
            Math.max(p1.getY(), p2.getY()),
            Math.max(p1.getZ(), p2.getZ())
        );
    }

    // Getters
    public String getName() { return name; }
    public UUID getOwnerUuid() { return ownerUuid; }
    public String getOwnerName() { return ownerName; }
    public ResourceKey<Level> getDimension() { return dimension; }
    public BlockPos getPos1() { return pos1; }
    public BlockPos getPos2() { return pos2; }
    public Set<UUID> getMembers() { return Collections.unmodifiableSet(members); }
    public Map<UUID, String> getMemberNames() { return Collections.unmodifiableMap(memberNames); }

    /** Check if a block position is inside this region (inclusive bounds) */
    public boolean contains(BlockPos pos) {
        return pos.getX() >= pos1.getX() && pos.getX() <= pos2.getX()
            && pos.getY() >= pos1.getY() && pos.getY() <= pos2.getY()
            && pos.getZ() >= pos1.getZ() && pos.getZ() <= pos2.getZ();
    }

    /** Check if UUID is the owner */
    public boolean isOwner(UUID uuid) {
        return ownerUuid.equals(uuid);
    }

    /** Check if UUID is owner OR member */
    public boolean isMember(UUID uuid) {
        return ownerUuid.equals(uuid) || members.contains(uuid);
    }

    public void addMember(UUID uuid, String name) {
        members.add(uuid);
        memberNames.put(uuid, name);
    }

    public void removeMember(UUID uuid) {
        members.remove(uuid);
        memberNames.remove(uuid);
    }

    /** Volume in blocks */
    public long getVolume() {
        return (long)(pos2.getX() - pos1.getX() + 1)
             * (pos2.getY() - pos1.getY() + 1)
             * (pos2.getZ() - pos1.getZ() + 1);
    }

    /** AABB overlap test — only for same dimension */
    public boolean overlaps(Region other) {
        if (!this.dimension.equals(other.dimension)) return false;
        return this.pos1.getX() <= other.pos2.getX() && this.pos2.getX() >= other.pos1.getX()
            && this.pos1.getY() <= other.pos2.getY() && this.pos2.getY() >= other.pos1.getY()
            && this.pos1.getZ() <= other.pos2.getZ() && this.pos2.getZ() >= other.pos1.getZ();
    }

    /** Get all chunks this region touches (for spatial index) */
    public Set<ChunkPos> getChunks() {
        Set<ChunkPos> chunks = new HashSet<>();
        int minChunkX = pos1.getX() >> 4;
        int maxChunkX = pos2.getX() >> 4;
        int minChunkZ = pos1.getZ() >> 4;
        int maxChunkZ = pos2.getZ() >> 4;
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                chunks.add(new ChunkPos(cx, cz));
            }
        }
        return chunks;
    }

    /** Serialize to NBT */
    public CompoundTag toNbt() {
        CompoundTag tag = new CompoundTag();
        tag.putString("name", name);
        tag.putString("ownerUuid", ownerUuid.toString());
        tag.putString("ownerName", ownerName);
        tag.putString("dimension", dimension.location().toString());
        
        CompoundTag pos1Tag = new CompoundTag();
        pos1Tag.putInt("x", pos1.getX());
        pos1Tag.putInt("y", pos1.getY());
        pos1Tag.putInt("z", pos1.getZ());
        tag.put("pos1", pos1Tag);
        
        CompoundTag pos2Tag = new CompoundTag();
        pos2Tag.putInt("x", pos2.getX());
        pos2Tag.putInt("y", pos2.getY());
        pos2Tag.putInt("z", pos2.getZ());
        tag.put("pos2", pos2Tag);
        
        ListTag membersList = new ListTag();
        for (UUID memberUuid : members) {
            CompoundTag memberTag = new CompoundTag();
            memberTag.putString("uuid", memberUuid.toString());
            memberTag.putString("name", memberNames.getOrDefault(memberUuid, "Unknown"));
            membersList.add(memberTag);
        }
        tag.put("members", membersList);
        
        return tag;
    }

    /** Deserialize from NBT */
    public static Region fromNbt(CompoundTag tag) {
        String name = tag.getString("name");
        UUID ownerUuid = UUID.fromString(tag.getString("ownerUuid"));
        String ownerName = tag.getString("ownerName");
        ResourceKey<Level> dimension = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.parse(tag.getString("dimension"))
        );
        
        CompoundTag pos1Tag = tag.getCompound("pos1");
        BlockPos pos1 = new BlockPos(pos1Tag.getInt("x"), pos1Tag.getInt("y"), pos1Tag.getInt("z"));
        
        CompoundTag pos2Tag = tag.getCompound("pos2");
        BlockPos pos2 = new BlockPos(pos2Tag.getInt("x"), pos2Tag.getInt("y"), pos2Tag.getInt("z"));
        
        Region region = new Region(name, ownerUuid, ownerName, dimension, pos1, pos2);
        
        ListTag membersList = tag.getList("members", Tag.TAG_COMPOUND);
        for (int i = 0; i < membersList.size(); i++) {
            CompoundTag memberTag = membersList.getCompound(i);
            UUID memberUuid = UUID.fromString(memberTag.getString("uuid"));
            String memberName = memberTag.getString("name");
            region.addMember(memberUuid, memberName);
        }
        
        return region;
    }

    public int getMemberCount() {
        return members.size();
    }
}
