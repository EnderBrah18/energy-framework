package esperanza.energy.neoforge;

import esperanza.energy.EnergyFramework;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;

/** Server-owned block synchronization using vanilla chunk tracking. */
public final class EnergySync {
    private EnergySync() {}
    public static CompoundTag encode(EnergyFramework.Storage storage) {
        var tag = new CompoundTag();
        tag.putString("energyType", storage.type().id());
        tag.putLong("energyStored", storage.stored());
        return tag;
    }
    /** Invalid or incompatible snapshots leave the existing balance intact. */
    public static boolean apply(EnergyFramework.Storage storage, CompoundTag tag) {
        if (tag == null || !tag.contains("energyType", 8) || !tag.contains("energyStored", 4)) return false;
        try {
            storage.restore(new EnergyFramework.Snapshot(tag.getString("energyType"), tag.getLong("energyStored")));
            return true;
        } catch (IllegalArgumentException ex) { return false; }
    }
    public static ClientboundBlockEntityDataPacket packet(BlockEntity entity) {
        return ClientboundBlockEntityDataPacket.create(entity);
    }
    /** Call on the server thread, after a change; caller owns throttling. */
    public static void publish(BlockEntity entity) {
        if (entity.getLevel() instanceof ServerLevel level && !entity.isRemoved()) {
            var state = entity.getBlockState();
            level.sendBlockUpdated(entity.getBlockPos(), state, state, 2);
        }
    }
}
