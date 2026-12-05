package esperanza.energy.testmod;
import esperanza.energy.neoforge.EnergyCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("energy_framework_testmod")
@PrefixGameTestTemplate(false)
public final class EnergyGameTests {
    @GameTest(template = "empty", templateNamespace = "energy_framework_testmod")
    public static void staleCapability(GameTestHelper helper) {
        var pos = new BlockPos(1,1,1);
        helper.setBlock(pos, EnergyBlocks.BATTERY.get());
        var node = (EnergyNodeEntity) helper.getBlockEntity(pos);
        var storage = node.externalStorage();
        helper.assertTrue(storage == node.externalStorage(), "Provider allocated a new wrapper");
        helper.assertTrue(storage.insert(42) == 42, "Live provider failed");
        node.setRemoved();
        helper.assertTrue(storage.insert(1) == 0 && storage.consume(1) == 0 && storage.stored() == 42, "Removed provider mutated");
        helper.succeed();
    }
    @GameTest(template = "empty", templateNamespace = "energy_framework_testmod")
    public static void syncSnapshot(GameTestHelper helper) {
        var pos = new BlockPos(1,1,1);
        helper.setBlock(pos, EnergyBlocks.BATTERY.get());
        var node = (EnergyNodeEntity) helper.getBlockEntity(pos);
        node.storage.insert(73);
        var replica = new esperanza.energy.EnergyFramework.Storage(node.storage.type(), 1000);
        var tag = node.getUpdateTag(helper.getLevel().registryAccess());
        helper.assertTrue(esperanza.energy.neoforge.EnergySync.apply(replica, tag) && replica.stored() == 73, "Sync snapshot failed");
        tag.putLong("energyStored", 1001);
        helper.assertTrue(!esperanza.energy.neoforge.EnergySync.apply(replica, tag) && replica.stored() == 73, "Invalid sync accepted");
        helper.assertTrue(!esperanza.energy.neoforge.EnergySync.apply(replica, null), "Null sync accepted");
        helper.assertTrue(node.getUpdatePacket() != null, "Missing update packet");
        helper.succeed();
    }
    @GameTest(template = "empty", templateNamespace = "energy_framework_testmod", timeoutTicks = 100)
    public static void transfer(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1,1,1), EnergyBlocks.GENERATOR.get());
        helper.setBlock(new BlockPos(2,1,1), EnergyBlocks.BATTERY.get());
        helper.succeedWhen(() -> {
            var node = (EnergyNodeEntity) helper.getBlockEntity(new BlockPos(2,1,1));
            helper.assertTrue(node.storage.stored() > 0, "Battery did not receive energy");
        });
    }
    @GameTest(template = "empty", templateNamespace = "energy_framework_testmod")
    public static void persistence(GameTestHelper helper) {
        var pos = new BlockPos(1,1,1);
        helper.setBlock(pos, EnergyBlocks.BATTERY.get());
        var node = (EnergyNodeEntity) helper.getBlockEntity(pos);
        node.storage.insert(73);
        var registries = helper.getLevel().registryAccess();
        var tag = node.saveWithoutMetadata(registries);
        node.storage.consume(73);
        node.loadWithComponents(tag, registries);
        helper.assertTrue(node.storage.stored() == 73, "NBT round trip lost energy");
        helper.succeed();
    }
    @GameTest(template = "empty", templateNamespace = "energy_framework_testmod")
    public static void capability(GameTestHelper helper) {
        var pos = new BlockPos(1,1,1);
        helper.setBlock(pos, EnergyBlocks.BATTERY.get());
        var storage = helper.getLevel().getCapability(EnergyCapabilities.BLOCK, helper.absolutePos(pos), Direction.UP);
        helper.assertTrue(storage != null, "Missing capability");
        helper.assertTrue(storage.insert(42) == 42 && storage.stored() == 42, "Capability insertion failed");
        helper.succeed();
    }
}
