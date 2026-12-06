package com.helheim.world;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;

/**
 * Registro dos abrigos já construídos em Helheim, gravado em disco junto do mundo
 * ({@code data/helheim_shelter.dat} da dimensão).
 *
 * <p>A existência deste registro é o que impede a reconstrução destrutiva: um abrigo é
 * erguido uma única vez. Depois disso, entradas repetidas apenas o reutilizam e tudo o que
 * os jogadores construíram ao redor dele é preservado.</p>
 */
public final class ShelterData extends SavedData {
    private static final String NAME = "helheim_shelter";
    private static final String TAG_SHELTERS = "Shelters";
    private static final String TAG_KEY = "Key";
    private static final String TAG_POS = "Pos";

    private final Long2ObjectMap<Shelter> shelters = new Long2ObjectOpenHashMap<>();

    public static ShelterData get(ServerLevel helheim) {
        return helheim.getDataStorage().computeIfAbsent(
                new Factory<>(ShelterData::new, ShelterData::load), NAME);
    }

    @Nullable
    public Shelter get(long key) {
        return shelters.get(key);
    }

    public int count() {
        return shelters.size();
    }

    public void put(long key, Shelter shelter) {
        shelters.put(key, new Shelter(shelter.floor()));
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Long2ObjectMap.Entry<Shelter> entry : shelters.long2ObjectEntrySet()) {
            BlockPos floor = entry.getValue().floor();
            CompoundTag item = new CompoundTag();
            item.putLong(TAG_KEY, entry.getLongKey());
            item.putIntArray(TAG_POS, new int[]{floor.getX(), floor.getY(), floor.getZ()});
            list.add(item);
        }
        tag.put(TAG_SHELTERS, list);
        return tag;
    }

    private static ShelterData load(CompoundTag tag, HolderLookup.Provider registries) {
        ShelterData data = new ShelterData();
        ListTag list = tag.getList(TAG_SHELTERS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag item = list.getCompound(i);
            int[] pos = item.getIntArray(TAG_POS);
            if (pos.length == 3) {
                data.shelters.put(item.getLong(TAG_KEY), new Shelter(new BlockPos(pos[0], pos[1], pos[2])));
            }
        }
        return data;
    }
}
