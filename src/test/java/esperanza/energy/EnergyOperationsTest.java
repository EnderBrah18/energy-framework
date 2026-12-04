package esperanza.energy;

import org.junit.jupiter.api.Test;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class EnergyOperationsTest {
    private final EnergyFramework.EnergyType type = new EnergyRegistry().register("test:power");

    @Test void previewsDoNotMutateAndRespectLimits() {
        var source = new EnergyFramework.Storage(type, 100, 20, 7);
        var target = new EnergyFramework.Storage(type, 100, 3, 10);
        assertEquals(20, source.simulateInsert(50));
        assertEquals(0, source.stored());
        assertEquals(20, source.insert(50));
        assertEquals(7, source.simulateConsume(50));
        assertEquals(3, source.simulateTransferTo(target, 50));
        assertEquals(20, source.stored());
        assertEquals(0, target.stored());
        assertEquals(3, source.transferTo(target, 50));
        assertEquals(17, source.stored());
        assertEquals(3, target.stored());
        assertEquals(7, source.consume(50));
    }

    @Test void rejectsInvalidRequestsAndHandlesZeroLimits() {
        var source = new EnergyFramework.Storage(type, 10, 0, 0);
        assertEquals(0, source.insert(10));
        assertEquals(0, source.simulateConsume(10));
        assertThrows(IllegalArgumentException.class, () -> source.simulateInsert(-1));
        assertThrows(IllegalArgumentException.class, () -> source.simulateConsume(-1));
        assertThrows(IllegalArgumentException.class, () -> source.simulateTransferTo(source, -1));
        assertThrows(IllegalArgumentException.class, () -> new EnergyFramework.Storage(type, 10, -1, 1));
        assertThrows(IllegalArgumentException.class, () -> new EnergyFramework.Storage(type, 10, 1, -1));
    }

    @Test void handlesMaximumLongWithoutOverflow() {
        var source = new EnergyFramework.Storage(type, Long.MAX_VALUE);
        var target = new EnergyFramework.Storage(type, Long.MAX_VALUE);
        source.insert(Long.MAX_VALUE);
        target.insert(Long.MAX_VALUE - 1);
        assertEquals(1, source.simulateTransferTo(target, Long.MAX_VALUE));
        assertEquals(1, source.transferTo(target, Long.MAX_VALUE));
        assertEquals(Long.MAX_VALUE - 1, source.stored());
        assertEquals(Long.MAX_VALUE, target.stored());
        assertEquals(0, source.transferTo(source, Long.MAX_VALUE));
    }

    @Test void randomizedTransfersConserveEnergy() {
        var a = new EnergyFramework.Storage(type, 1000, 37, 19);
        var b = new EnergyFramework.Storage(type, 1000, 23, 31);
        for (int i = 0; i < 20; i++) a.insert(37);
        var random = new Random(42);
        for (int i = 0; i < 2000; i++) {
            var source = random.nextBoolean() ? a : b;
            var target = source == a ? b : a;
            long amount = random.nextInt(200);
            long preview = source.simulateTransferTo(target, amount);
            assertEquals(740, a.stored() + b.stored());
            assertEquals(preview, source.transferTo(target, amount));
            assertEquals(740, a.stored() + b.stored());
            assertTrue(a.stored() >= 0 && a.stored() <= a.capacity());
            assertTrue(b.stored() >= 0 && b.stored() <= b.capacity());
        }
    }
}
