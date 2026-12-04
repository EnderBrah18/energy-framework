package esperanza.energy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EnergyPersistenceTest {
    @Test void restoresExactBalanceWithoutOperationLimits() {
        var type = new EnergyRegistry().register("test:power");
        var original = new EnergyFramework.Storage(type, 100);
        original.insert(90);
        var restored = new EnergyFramework.Storage(type, 100, 1, 1);
        restored.restore(original.snapshot());
        assertEquals(90, restored.stored());
        assertEquals(1, restored.consume(90));
    }
    @Test void invalidSnapshotDoesNotMutate() {
        var type = new EnergyRegistry().register("test:power");
        var storage = new EnergyFramework.Storage(type, 100);
        storage.insert(40);
        assertThrows(IllegalArgumentException.class, () -> storage.restore(new EnergyFramework.Snapshot("test:other", 10)));
        assertThrows(IllegalArgumentException.class, () -> storage.restore(new EnergyFramework.Snapshot("test:power", 101)));
        assertThrows(IllegalArgumentException.class, () -> new EnergyFramework.Snapshot("test:power", -1));
        assertEquals(40, storage.stored());
    }
}
