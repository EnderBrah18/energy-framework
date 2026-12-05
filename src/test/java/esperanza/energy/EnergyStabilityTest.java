package esperanza.energy;

import java.math.BigInteger;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import esperanza.energy.EnergyFramework.Storage;
import esperanza.energy.EnergyBehaviors.*;

class EnergyStabilityTest {
    @Test void modifierMatchesExactArithmetic() {
        var random = new Random(904);
        for (int i = 0; i < 10000; i++) {
            long amount = i % 2 == 0 ? random.nextInt(100000) : random.nextLong() & Long.MAX_VALUE;
            long n = i % 2 == 0 ? random.nextInt(100000) : random.nextLong() & Long.MAX_VALUE;
            long d = Math.max(1, random.nextLong() & Long.MAX_VALUE);
            long expected = BigInteger.valueOf(amount).multiply(BigInteger.valueOf(n)).divide(BigInteger.valueOf(d))
                .min(BigInteger.valueOf(Long.MAX_VALUE)).longValueExact();
            assertEquals(expected, new Modifier(n,d).apply(amount));
        }
        assertEquals(0,new Modifier(0,1).apply(Long.MAX_VALUE));
        assertEquals(Long.MAX_VALUE,new Modifier(7,7).apply(Long.MAX_VALUE));
    }
    @Test void conversionAtLongBoundary() {
        var registry = new EnergyFramework();
        var a = registry.register("test:a"); var b = registry.register("test:b");
        var source = new Storage(a,Long.MAX_VALUE); var target = new Storage(b,Long.MAX_VALUE);
        source.insert(Long.MAX_VALUE);
        var rule = new Conversion(a,b,2,3);
        var preview = EnergyBehaviors.preview(source,target,rule,Long.MAX_VALUE);
        var actual = EnergyBehaviors.convert(source,target,rule,Long.MAX_VALUE,e->{});
        assertEquals(preview,actual);
        assertEquals(Long.MAX_VALUE/3*2,actual.consumed());
        assertEquals(Long.MAX_VALUE/3*3,target.stored());
        assertEquals(Long.MAX_VALUE-actual.consumed(),source.stored());
    }
    @Test void randomizedConversionMatchesPreview() {
        var registry = new EnergyFramework();
        var a = registry.register("test:a"); var b = registry.register("test:b");
        var random = new Random(905);
        for (int i=0;i<2000;i++) {
            var source = new Storage(a,1000,1000,random.nextInt(1001));
            var target = new Storage(b,1000,random.nextInt(1001),1000);
            source.restore(new EnergyFramework.Snapshot(a.id(),random.nextInt(1001)));
            target.restore(new EnergyFramework.Snapshot(b.id(),random.nextInt(1001)));
            long beforeA=source.stored(), beforeB=target.stored(), limit=random.nextInt(1001);
            var rule=new Conversion(a,b,1+random.nextInt(20),1+random.nextInt(20));
            var expected=EnergyBehaviors.preview(source,target,rule,limit);
            assertEquals(beforeA,source.stored()); assertEquals(beforeB,target.stored());
            assertEquals(expected,EnergyBehaviors.convert(source,target,rule,limit,e->{}));
            assertEquals(beforeA-expected.consumed(),source.stored());
            assertEquals(beforeB+expected.produced(),target.stored());
            assertTrue(target.stored()<=target.capacity());
        }
    }
    @Test void listenerFailureDoesNotRollbackCommittedOperation() {
        var type = new EnergyFramework().register("test:a");
        var storage = new Storage(type,100);
        assertThrows(IllegalStateException.class,()->EnergyBehaviors.regenerate(storage,10,new Modifier(1,1),e->{throw new IllegalStateException();}));
        assertEquals(10,storage.stored());
    }
}
