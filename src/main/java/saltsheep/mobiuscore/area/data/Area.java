package saltsheep.mobiuscore.area.data;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Area {

    private final AreaWorldSaveData owner;

    private BlockPos first;
    private BlockPos second;

    private final Map<String, AreaState> states = new HashMap<>();
    private final Set<String> tags = new HashSet<>();

    public Area(AreaWorldSaveData owner) {
        this.owner = owner;
    }

    protected void correct() {
        if (first != null && second != null) {
            var xMin = Math.min(first.getX(), second.getX());
            var xMax = Math.max(first.getX(), second.getX());
            var yMin = Math.min(first.getY(), second.getY());
            var yMax = Math.max(first.getY(), second.getY());
            var zMin = Math.min(first.getZ(), second.getZ());
            var zMax = Math.max(first.getZ(), second.getZ());
            first = new BlockPos(xMin, yMin, zMin);
            second = new BlockPos(xMax, yMax, zMax);
        }
    }

    public BlockPos getFirst() {
        return first;
    }

    public Area setFirst(BlockPos first) {
        this.first = first;
        correct();
        return this;
    }

    public BlockPos getSecond() {
        return second;
    }

    public Area setSecond(BlockPos second) {
        this.second = second;
        correct();
        return this;
    }

    @Nullable
    public AreaState getState(String state) {
        return states.get(state);
    }

    public Collection<AreaState> listStates() {
        return states.values();
    }

    public Collection<String> listStateNames() {
        return states.keySet();
    }

    public boolean saveState(String state) {
        if (states.containsKey(state))
            return false;
        owner.setDirty();
        states.put(state, new AreaState().loadFromWorld(owner.world, first, second));
        return true;
    }

    public boolean loadState(String state) {
        if (!states.containsKey(state))
            return false;
        states.get(state).loadToWorld(owner.world);
        return true;
    }

    public boolean deleteState(String state) {
        owner.setDirty();
        return states.remove(state) != null;
    }

    public boolean isIn(BlockPos pos) {
        if (first == null || second == null)
            return false;
        return pos.getX() >= first.getX() && pos.getX() <= second.getX() &&
                pos.getY() >= first.getY() && pos.getY() <= second.getY() &&
                pos.getZ() >= first.getZ() && pos.getZ() <= second.getZ();
    }

    public boolean appendTag(String tag) {
        return tags.add(tag);
    }

    public boolean removeTag(String tag) {
        return tags.remove(tag);
    }

    public boolean hasTag(String tag) {
        return tags.contains(tag);
    }

    public Collection<String> listTags() {
        return tags.stream().toList();
    }

    public boolean isReferred(BlockPos posA, BlockPos posB) {
        var xMin = Math.min(posA.getX(), posB.getX());
        var xMax = Math.max(posA.getX(), posB.getX());
        var yMin = Math.min(posA.getY(), posB.getY());
        var yMax = Math.max(posA.getY(), posB.getY());
        var zMin = Math.min(posA.getZ(), posB.getZ());
        var zMax = Math.max(posA.getZ(), posB.getZ());
        return xMin == first.getX() && xMax == second.getX() &&
                yMin == first.getY() && yMax == second.getY() &&
                zMin == first.getZ() && zMax == second.getZ();
    }

    public void clear() {
        first = second = null;
        states.clear();
        tags.clear();
    }

    public CompoundTag write() {
        CompoundTag nbt = new CompoundTag();
        nbt.put("first", NbtUtils.writeBlockPos(first));
        nbt.put("second", NbtUtils.writeBlockPos(second));
        var statesTag = new CompoundTag();
        for (var state : states.entrySet())
            statesTag.put(state.getKey(), state.getValue().write());
        nbt.put("states", statesTag);
        var tagsTag = new ListTag();
        for (var tag : tags)
            tagsTag.add(StringTag.valueOf(tag));
        nbt.put("tags", tagsTag);
        return nbt;
    }

    public Area read(CompoundTag nbt) {
        this.first = NbtUtils.readBlockPos(nbt.getCompound("first"));
        this.second = NbtUtils.readBlockPos(nbt.getCompound("second"));
        var statesTag = nbt.getCompound("states");
        for (var state : statesTag.getAllKeys())
            states.put(state, AreaState.readFromNBT(statesTag.getCompound(state)));
        var tagsTag = nbt.getList("tags", 8);
        for (var tag : tagsTag)
            tags.add(tag.getAsString());
        return this;
    }

    @Override
    public int hashCode() {
        return first.hashCode()+second.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Area area))
            return false;
        return first.equals(area.first) && second.equals(area.second);
    }


}
