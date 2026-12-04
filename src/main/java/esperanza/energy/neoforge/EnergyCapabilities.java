package esperanza.energy.neoforge;
import esperanza.energy.EnergyStorage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;

public final class EnergyCapabilities {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("energy_framework", "storage");
    public static final BlockCapability<EnergyStorage, Direction> BLOCK = BlockCapability.createSided(ID, EnergyStorage.class);
    public static final EntityCapability<EnergyStorage, Void> ENTITY = EntityCapability.createVoid(ID, EnergyStorage.class);
    public static final ItemCapability<EnergyStorage, Void> ITEM = ItemCapability.createVoid(ID, EnergyStorage.class);
    private EnergyCapabilities() {}
}
