package saltsheep.mobiuscore.area;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import saltsheep.mobiuscore.area.data.Area;
import saltsheep.mobiuscore.area.data.AreaWorldSaveData;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public class AreaManager {

    public static AreaManager instance = new AreaManager();

    public boolean createArea(ServerLevel level, String areaName, int[] first, int[] second) {
        return AreaWorldSaveData.get(level).createArea(areaName, first, second);
    }

    public boolean deleteArea(ServerLevel dimension, String areaName) {
        return AreaWorldSaveData.get(dimension).deleteArea(areaName);
    }

    public boolean saveAreaState(ServerLevel dimension, String areaName, String areaState) {
        return Objects.requireNonNull(getArea(dimension, areaName)).saveState(areaState);
    }

    public boolean loadAreaState(ServerLevel dimension, String areaName, String areaState) {
        return Objects.requireNonNull(getArea(dimension, areaName)).loadState(areaState);
    }

    public boolean deleteAreaState(ServerLevel dimension, String areaName, String areaState) {
        return Objects.requireNonNull(getArea(dimension, areaName)).deleteState(areaState);
    }

    public boolean readToSelector(ItemStack storedItem, ServerLevel dimension, String areaName) {
        var area = getArea(dimension, areaName);
        if (area == null)
            return false;
        AreaSelector.instance.setFirst(storedItem, area.getFirst().getX(), area.getFirst().getY(), area.getFirst().getZ());
        AreaSelector.instance.setSecond(storedItem, area.getSecond().getX(), area.getSecond().getY(), area.getSecond().getZ());
        return true;
    }

    public Collection<Area> listAreas(ServerLevel dimension) {
    	return AreaWorldSaveData.get(dimension).listAreas();
    }

    public Collection<String> listAreaNames(ServerLevel dimension) {
    	return AreaWorldSaveData.get(dimension).listAreaNames();
    }

    @Nullable
    public Area getArea(ServerLevel dimension, String areaName) {
        return AreaWorldSaveData.get(dimension).getArea(areaName);
    }

    public List<Area> getAreaIn(ServerLevel dimension, BlockPos pos) {
    	return AreaWorldSaveData.get(dimension).getAreaIn(pos);
    }

}
