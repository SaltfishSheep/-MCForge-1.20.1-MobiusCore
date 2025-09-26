package saltsheep.mobiuscore.area.data;

import com.google.common.collect.Lists;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

public class AreaState {

    List<BlockSnapshot> blocks = Lists.newLinkedList();

    public AreaState() {}

    public AreaState loadFromWorld(ServerLevel level, BlockPos first, BlockPos second) {
        var xMin = Math.min(first.getX(), second.getX());
        var xMax = Math.max(first.getX(), second.getX());
        var yMin = Math.min(first.getY(), second.getY());
        var yMax = Math.max(first.getY(), second.getY());
        var zMin = Math.min(first.getZ(), second.getZ());
        var zMax = Math.max(first.getZ(), second.getZ());
        for (var x = xMin; x <= xMax; x++) {
            for (var z = zMin; z <= zMax; z++) {
                for (var y = yMin; y <= yMax; y++) {
                    var pos = new BlockPos(x, y, z);
                    BlockState blockState = level.getBlockState(pos);
                    BlockEntity blockEntity = level.getBlockEntity(pos);
                    CompoundTag nbt = null;
                    if (blockEntity != null) {
                        nbt = blockEntity.saveWithFullMetadata(); // 存储完整的方块实体数据，包括其位置等信息
                    }
                    this.blocks.add(new BlockSnapshot(pos, blockState, nbt));
                }
            }
        }
        return this;
    }

    public void loadToWorld(ServerLevel level) {
        this.blocks.forEach(blockSnapshot -> blockSnapshot.loadToWorld(level));
    }

    public CompoundTag write() {
        CompoundTag nbt = new CompoundTag();
        var listTag = new ListTag();
        listTag.addAll(this.blocks.stream().map(BlockSnapshot::write).toList());
        nbt.put("blocks", listTag);
        return nbt;
    }

    public AreaState read(CompoundTag nbt) {
        var listTag = nbt.getList("blocks", Tag.TAG_COMPOUND);
        listTag.forEach(tag -> this.blocks.add(BlockSnapshot.readFromNBT((CompoundTag) tag)));
        return this;
    }

    public static AreaState readFromNBT(CompoundTag nbt) {
        return new AreaState().read(nbt);
    }

    public static class BlockSnapshot {
        private BlockPos pos;
        private BlockState blockState;
        @Nullable
        private CompoundTag blockEntityData; // 使用CompoundTag存储方块实体数据

        public BlockSnapshot() {
        }

        public BlockSnapshot(BlockPos pos, BlockState blockState, @Nullable CompoundTag blockEntityData) {
            this();
            this.pos = pos;
            this.blockState = blockState;
            this.blockEntityData = blockEntityData;
        }

        public static BlockSnapshot createFromWorld(Level level, BlockPos pos) {
            BlockState blockState = level.getBlockState(pos);
            BlockEntity blockEntity = level.getBlockEntity(pos);
            CompoundTag nbt = null;
            if (blockEntity != null) {
                nbt = blockEntity.saveWithFullMetadata(); // 保存完整的方块实体数据，包括其位置等信息
            }
            return new BlockSnapshot(pos, blockState, nbt);
        }

        public void loadToWorld(Level level) {
            var oldState = level.getBlockState(pos);
            level.setBlock(this.pos, this.blockState, Block.UPDATE_CLIENTS);
            level.sendBlockUpdated(pos, oldState, this.blockState, Block.UPDATE_CLIENTS);
            if (this.blockEntityData != null) {
                BlockEntity blockEntity = level.getBlockEntity(this.pos);
                if (blockEntity != null) {
                    blockEntity.load(this.blockEntityData);
                    blockEntity.setChanged();
                }
            }
        }

        public CompoundTag write() {
            CompoundTag nbt = new CompoundTag();
            nbt.put("pos", NbtUtils.writeBlockPos(this.pos));
            nbt.putString("block", ForgeRegistries.BLOCKS.getKey(this.blockState.getBlock()).toString());
            nbt.put("block_state", NbtUtils.writeBlockState(this.blockState));
            if (this.blockEntityData != null) {
                nbt.put("block_entity_data", this.blockEntityData);
            }
            return nbt;
        }

        public BlockSnapshot read(CompoundTag nbt) {
            this.pos = NbtUtils.readBlockPos(nbt.getCompound("pos"));
            this.blockState = NbtUtils.readBlockState(new BlockHolderGetter(), nbt.getCompound("block_state"));
            this.blockEntityData = nbt.getCompound("block_entity_data");
            if (this.blockEntityData.isEmpty())
                this.blockEntityData = null;
            return this;
        }

        public static BlockSnapshot readFromNBT(CompoundTag nbt) {
            return new BlockSnapshot().read(nbt);
        }

    }

    public static class BlockHolderGetter implements HolderGetter<Block> {

        @Override
        public Optional<Holder.Reference<Block>> get(ResourceKey<Block> pResourceKey) {
            return ForgeRegistries.BLOCKS.getDelegate(pResourceKey);
        }

        @Override
        public Optional<HolderSet.Named<Block>> get(TagKey<Block> pTagKey) {
            return Optional.empty();
        }


    }

}
