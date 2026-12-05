package esperanza.energy.testmod;

import esperanza.energy.EnergyFramework;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

final class EnergyNodeEntity extends BlockEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    final EnergyFramework.Storage storage;
    private final EnergyNodeBlock.Role role;
    private long lastPublished = -1;
    private void publishIfChanged() {
        if (storage.stored() != lastPublished) {
            esperanza.energy.neoforge.EnergySync.publish(this);
            lastPublished = storage.stored();
        }
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return esperanza.energy.neoforge.EnergySync.encode(storage);
    }
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return esperanza.energy.neoforge.EnergySync.packet(this);
    }
    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        if (level != null && level.isClientSide) esperanza.energy.neoforge.EnergySync.apply(storage, tag);
    }
    @Override public void onDataPacket(net.minecraft.network.Connection connection, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        handleUpdateTag(packet.getTag(), registries);
    }
    EnergyNodeEntity(BlockPos pos, BlockState state) {
        super(EnergyBlocks.NODE.get(), pos, state);
        role = ((EnergyNodeBlock) state.getBlock()).role;
        storage = new EnergyFramework.Storage(EnergyFramework.globalRegistry().find("energy_framework_testmod:energy").orElseThrow(), 1000, 100, 100);
    }
    esperanza.energy.EnergyStorage externalStorage() { return external; }
    private final esperanza.energy.EnergyStorage external = new esperanza.energy.EnergyStorage() {
            public EnergyFramework.EnergyType type() { return storage.type(); }
            public long capacity() { return storage.capacity(); }
            public long stored() { return storage.stored(); }
            public long insert(long amount) {
                if (amount < 0) throw new IllegalArgumentException("Negative amount");
                if (level == null || level.isClientSide || isRemoved()) return 0;
                long moved = role == EnergyNodeBlock.Role.GENERATOR ? 0 : storage.insert(amount);
                if (moved > 0) setChanged();
                return moved;
            }
            public long consume(long amount) {
                if (amount < 0) throw new IllegalArgumentException("Negative amount");
                if (level == null || level.isClientSide || isRemoved()) return 0;
                long moved = role == EnergyNodeBlock.Role.CONSUMER ? 0 : storage.consume(amount);
                if (moved > 0) setChanged();
                return moved;
            }
        };
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        var snapshot = storage.snapshot();
        tag.putInt("energyVersion", 1);
        tag.putString("energyType", snapshot.typeId());
        tag.putLong("energyStored", snapshot.stored());
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (!tag.contains("energyVersion")) return;
        try {
            if (!tag.contains("energyVersion", 3) || tag.getInt("energyVersion") != 1 || !tag.contains("energyType", 8) || !tag.contains("energyStored", 4)) throw new IllegalArgumentException("Unsupported energy data");
            storage.restore(new EnergyFramework.Snapshot(tag.getString("energyType"), tag.getLong("energyStored")));
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Invalid test energy data at {}: {}", getBlockPos(), e.getMessage());
        }
    }
    static void tick(Level level, BlockPos pos, BlockState state, EnergyNodeEntity node) {
        if (level.isClientSide) return;
        if (level.getGameTime() % 5 == 0) node.publishIfChanged();
        if (level.getGameTime() % 20 != 0) return;
        if (node.role == EnergyNodeBlock.Role.GENERATOR && node.storage.insert(100) > 0) node.setChanged();
        if (node.role == EnergyNodeBlock.Role.CONSUMER) {
            if (node.storage.consume(20) > 0) node.setChanged();
            return;
        }
        long budget = 100;
        for (Direction direction : Direction.values()) {
            if (budget == 0) break;
            BlockPos neighbor = pos.relative(direction);
            if (!level.hasChunkAt(neighbor)) continue;
            if (level.getBlockEntity(neighbor) instanceof EnergyNodeEntity target &&
                ((node.role == EnergyNodeBlock.Role.GENERATOR && target.role == EnergyNodeBlock.Role.BATTERY) ||
                 (node.role == EnergyNodeBlock.Role.BATTERY && target.role == EnergyNodeBlock.Role.CONSUMER))) {
                long moved = node.storage.transferTo(target.storage, budget);
                if (moved > 0) { node.setChanged(); target.setChanged(); budget -= moved; }
            }
        }
    }
}
