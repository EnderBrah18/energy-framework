package esperanza.energy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import esperanza.energy.EnergyFramework.Storage;
import esperanza.energy.EnergyBehaviors.*;
class EnergyBehaviorsTest {
    final EnergyFramework registry = new EnergyFramework();
    final EnergyFramework.EnergyType a = registry.register("test:a"), b = registry.register("test:b");
    @Test void conversion() {
        var source = new Storage(a,100,100,25);
        var target = new Storage(b,100,12,100);
        source.insert(100);
        var rule = new Conversion(a,b,5,3);
        var events = new ArrayList<Event>();
        assertEquals(new Result(20,12), EnergyBehaviors.preview(source,target,rule,100));
        assertEquals(100,source.stored()); assertEquals(0,target.stored());
        assertEquals(new Result(20,12), EnergyBehaviors.convert(source,target,rule,100,events::add));
        assertEquals(80,source.stored()); assertEquals(12,target.stored());
        assertEquals(new Event(Kind.CONVERSION,a,b,20,12),events.getFirst());
    }
    @Test void blockedConversion() {
        var source = new Storage(a,100); source.insert(100);
        var target = new Storage(b,2);
        var rule = new Conversion(a,b,5,3);
        assertEquals(new Result(0,0), EnergyBehaviors.convert(source,target,rule,100,e->fail()));
        assertEquals(100,source.stored());
        assertEquals(new Result(0,0), EnergyBehaviors.preview(source,new Storage(a,100),rule,100));
        assertThrows(IllegalArgumentException.class,()->EnergyBehaviors.preview(source,target,rule,-1));
    }
    @Test void regeneration() {
        var target = new Storage(a,20,12,20);
        var events = new ArrayList<Event>();
        assertEquals(12,EnergyBehaviors.regenerate(target,10,new Modifier(3,2),events::add));
        assertEquals(8,EnergyBehaviors.regenerate(target,10,new Modifier(3,2),events::add));
        assertEquals(0,EnergyBehaviors.regenerate(target,10,new Modifier(3,2),events::add));
        assertEquals(2,events.size()); assertEquals(20,target.stored());
    }
    @Test void arithmetic() {
        assertEquals(Long.MAX_VALUE,new Modifier(Long.MAX_VALUE,1).apply(Long.MAX_VALUE));
        assertEquals(3,new Modifier(1,2).apply(7));
        assertThrows(IllegalArgumentException.class,()->new Modifier(1,0));
        assertThrows(IllegalArgumentException.class,()->new Conversion(a,a,1,1));
    }
}
