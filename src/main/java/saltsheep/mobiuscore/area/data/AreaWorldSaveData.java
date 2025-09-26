package saltsheep.mobiuscore.area.data;

import com.google.common.collect.Lists;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AreaWorldSaveData extends SavedData {

    public static final String NAME = "mobiuscore_area_data";

    public final ServerLevel world;

    private final Map<String, Area> areas = new HashMap<>();

    public AreaWorldSaveData(ServerLevel world) {
        this.world = world;
    }

    @Nullable
    public boolean createArea(String areaName, int[] posA, int[] posB) {
        if (areas.containsKey(areaName))
            return false;
        var area = new Area(this);
        area.setFirst(new BlockPos(posA[0], posA[1], posA[2])).setSecond(new BlockPos(posB[0], posB[1], posB[2]));
        areas.put(areaName, area);
        this.setDirty();
        return true;
    }

    public boolean deleteArea(String areaName) {
        var flag = areas.remove(areaName) != null;
        if (flag)
            this.setDirty();
        return flag;
    }

    @Nullable
    public Area getArea(String areaName) {
        return areas.get(areaName);
    }

    public List<Area> getAreaIn(BlockPos pos) {
        List<Area> list = Lists.newLinkedList();
        for (Area area : areas.values())
            if (area.isIn(pos))
                list.add(area);
        return list;
    }

    public Collection<Area> listAreas() {
        return Lists.newLinkedList(areas.values());
    }

    public Collection<String> listAreaNames() {
        return Lists.newLinkedList(areas.keySet());
    }

    @Override
    public CompoundTag save(CompoundTag pCompoundTag) {
        for (var area : areas.entrySet())
            pCompoundTag.put(area.getKey(), area.getValue().write());
        return pCompoundTag;
    }

    public AreaWorldSaveData read(CompoundTag nbt) {
        for (var entry : nbt.getAllKeys())
            areas.put(entry, new Area(this).read(nbt.getCompound(entry)));
        return this;
    }

    public static AreaWorldSaveData get(ServerLevel worldIn) {
        DimensionDataStorage dataStorage = worldIn.getDataStorage();
        return dataStorage.computeIfAbsent(nbt->AreaWorldSaveData.decode(worldIn, nbt), ()->AreaWorldSaveData.create(worldIn), NAME);
    }

    private static AreaWorldSaveData create(ServerLevel world) {
        return new AreaWorldSaveData(world);
    }

    private static AreaWorldSaveData decode(ServerLevel world, CompoundTag compoundTag) {
        return create(world).read(compoundTag);
    }

}
