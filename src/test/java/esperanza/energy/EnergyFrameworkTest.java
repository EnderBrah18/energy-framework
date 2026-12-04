package esperanza.energy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnergyFrameworkTest {
    private final EnergyFramework framework = new EnergyFramework();
    private final EnergyFramework.EnergyType type = framework.register("esperanza:arcane");

    @Test
    void validatesRegistrationAndFindsRegisteredTypes() {
        assertSame(type, framework.find("esperanza:arcane").orElseThrow());
        assertTrue(framework.find("esperanza:unknown").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> framework.register("esperanza:arcane"));
        assertThrows(IllegalArgumentException.class, () -> framework.register("invalid"));
    }

    @Test
    void capsInsertionAndConsumption() {
        var storage = new EnergyFramework.Storage(type, 10);
        assertEquals(10, storage.insert(Long.MAX_VALUE));
        assertEquals(10, storage.consume(Long.MAX_VALUE));
        assertEquals(0, storage.consume(1));
    }

    @Test
    void transferPreservesEnergyAndRespectsCapacity() {
        var source = new EnergyFramework.Storage(type, 10);
        var destination = new EnergyFramework.Storage(type, 3);
        source.insert(7);
        assertEquals(3, source.transferTo(destination, 10));
        assertEquals(4, source.stored());
        assertEquals(3, destination.stored());
        assertEquals(0, source.transferTo(destination, 4));
    }

    @Test
    void rejectsIncompatibleTransfersAndNegativeAmounts() {
        var source = new EnergyFramework.Storage(type, 10);
        var otherType = framework.register("esperanza:kinetic");
        var destination = new EnergyFramework.Storage(otherType, 10);
        source.insert(5);
        assertEquals(0, source.transferTo(destination, 5));
        assertEquals(0, source.transferTo(source, 5));
        assertThrows(IllegalArgumentException.class, () -> source.transferTo(destination, -1));
        assertThrows(IllegalArgumentException.class, () -> source.insert(-1));
        assertThrows(IllegalArgumentException.class, () -> source.consume(-1));
        assertEquals(5, source.stored());
        assertEquals(0, destination.stored());
    }
    @Test
    void sharedRegistryAndIdentifierEquality() {
        var registry = new EnergyRegistry();
        var first = new EnergyFramework(registry);
        var second = new EnergyFramework(registry);
        var registered = first.register("example:power");
        assertSame(registered, second.find("example:power").orElseThrow());
        assertSame(EnergyFramework.globalRegistry(), EnergyFramework.globalRegistry());
        var equivalent = new EnergyRegistry().register("example:power");
        assertEquals(registered, equivalent);
        assertEquals(registered.hashCode(), equivalent.hashCode());
        var source = new EnergyFramework.Storage(registered, 10);
        var target = new EnergyFramework.Storage(equivalent, 10);
        EnergyStorage storage = source;
        storage.insert(6);
        assertEquals(6, source.transferTo(target, 6));
        assertEquals(0, storage.stored());
        assertEquals(6, target.stored());
    }
}
