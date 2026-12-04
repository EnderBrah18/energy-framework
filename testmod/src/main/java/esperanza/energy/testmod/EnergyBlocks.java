package esperanza.energy.testmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

final class EnergyBlocks {
    static final String ID = "energy_framework_testmod";
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    static final Supplier<Block> GENERATOR = BLOCKS.register("generator", () -> new EnergyNodeBlock(EnergyNodeBlock.Role.GENERATOR, BlockBehaviour.Properties.of().strength(2)));
    static final Supplier<Block> BATTERY = BLOCKS.register("battery", () -> new EnergyNodeBlock(EnergyNodeBlock.Role.BATTERY, BlockBehaviour.Properties.of().strength(2)));
    static final Supplier<Block> CONSUMER = BLOCKS.register("consumer", () -> new EnergyNodeBlock(EnergyNodeBlock.Role.CONSUMER, BlockBehaviour.Properties.of().strength(2)));
    static final Supplier<BlockEntityType<EnergyNodeEntity>> NODE = ENTITIES.register("node", () -> BlockEntityType.Builder.of(EnergyNodeEntity::new, GENERATOR.get(), BATTERY.get(), CONSUMER.get()).build(null));
    static void capabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(esperanza.energy.neoforge.EnergyCapabilities.BLOCK, NODE.get(),
            (node, side) -> node.externalStorage());
    }
    static void register(IEventBus bus) {
        bus.addListener(EnergyBlocks::capabilities);
        ITEMS.register("generator", () -> new BlockItem(GENERATOR.get(), new Item.Properties()));
        ITEMS.register("battery", () -> new BlockItem(BATTERY.get(), new Item.Properties()));
        ITEMS.register("consumer", () -> new BlockItem(CONSUMER.get(), new Item.Properties()));
        BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus);
    }
}
