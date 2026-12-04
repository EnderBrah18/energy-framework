package esperanza.energy.neoforge;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import esperanza.energy.EnergyFramework;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import java.util.function.Supplier;

public final class EnergyData {
    public static final Codec<EnergyFramework.Snapshot> SNAPSHOT = RecordCodecBuilder.create(i -> i.group(
        Codec.STRING.fieldOf("type").forGetter(EnergyFramework.Snapshot::typeId),
        Codec.LONG.validate(value -> value >= 0 ? com.mojang.serialization.DataResult.success(value) : com.mojang.serialization.DataResult.error(() -> "Negative stored energy")).fieldOf("stored").forGetter(EnergyFramework.Snapshot::stored)
    ).apply(i, EnergyFramework.Snapshot::new));
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "energy_framework");
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, "energy_framework");
    public static final Supplier<AttachmentType<EnergyFramework.Snapshot>> ENTITY_ENERGY = ATTACHMENTS.register("energy", () ->
        AttachmentType.builder(() -> new EnergyFramework.Snapshot("energy_framework:unassigned", 0)).serialize(SNAPSHOT).build());
    public static final Supplier<DataComponentType<EnergyFramework.Snapshot>> ITEM_ENERGY = COMPONENTS.register("energy", () ->
        DataComponentType.<EnergyFramework.Snapshot>builder().persistent(SNAPSHOT).build());
    static void register(IEventBus bus) { ATTACHMENTS.register(bus); COMPONENTS.register(bus); }
    private EnergyData() {}
}
