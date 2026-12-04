package esperanza.energy.neoforge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
@Mod("energy_framework")
public final class EnergyMod {
    public EnergyMod(IEventBus bus) { EnergyData.register(bus); }
}
