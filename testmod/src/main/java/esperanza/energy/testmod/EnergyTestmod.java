package esperanza.energy.testmod;

import com.mojang.brigadier.arguments.LongArgumentType;
import esperanza.energy.EnergyFramework;
import esperanza.energy.EnergyBehaviors;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@Mod("energy_framework_testmod")
public final class EnergyTestmod {
    private final EnergyFramework.EnergyType type = EnergyFramework.globalRegistry().register("energy_framework_testmod:energy");
    private final EnergyFramework.EnergyType convertedType = EnergyFramework.globalRegistry().register("energy_framework_testmod:converted");
    private EnergyFramework.Storage converted;
    private EnergyFramework.Storage generator;
    private EnergyFramework.Storage battery;
    private EnergyFramework.Storage consumer;

    public EnergyTestmod(IEventBus modBus) {
        EnergyBlocks.register(modBus);
        reset();
        NeoForge.EVENT_BUS.addListener(this::commands);
        NeoForge.EVENT_BUS.addListener(this::stopped);
    }

    private void reset() {
        converted = new EnergyFramework.Storage(convertedType, 1000);
        generator = new EnergyFramework.Storage(type, 1000, 100, 150);
        battery = new EnergyFramework.Storage(type, 1000, 100, 100);
        consumer = new EnergyFramework.Storage(type, 1000, 80, 200);
    }

    private void stopped(ServerStoppedEvent event) { reset(); }

    private void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("energytest")
            .requires(source -> source.hasPermission(2))
            .then(Commands.literal("reset").executes(ctx -> {
                reset(); return report(ctx.getSource(), "Reset");
            }))
            .then(Commands.literal("regenerate").then(Commands.argument("amount", LongArgumentType.longArg(0))
                .executes(ctx -> report(ctx.getSource(), "Regenerated " + EnergyBehaviors.regenerate(generator, LongArgumentType.getLong(ctx, "amount"), new EnergyBehaviors.Modifier(3,2), e -> {})))))
            .then(Commands.literal("convert").then(Commands.argument("amount", LongArgumentType.longArg(0))
                .executes(ctx -> report(ctx.getSource(), "Converted " + EnergyBehaviors.convert(generator, converted, new EnergyBehaviors.Conversion(type, convertedType, 5,3), LongArgumentType.getLong(ctx, "amount"), e -> {})))))
            .then(Commands.literal("status").executes(ctx -> report(ctx.getSource(), "Status")))
            .then(Commands.literal("generate").then(Commands.argument("amount", LongArgumentType.longArg(0))
                .executes(ctx -> report(ctx.getSource(), "Generated " + generator.insert(LongArgumentType.getLong(ctx, "amount"))))))
            .then(Commands.literal("preview").then(Commands.argument("amount", LongArgumentType.longArg(0))
                .executes(ctx -> report(ctx.getSource(), "Preview " + generator.simulateTransferTo(battery, LongArgumentType.getLong(ctx, "amount"))))))
            .then(Commands.literal("charge").then(Commands.argument("amount", LongArgumentType.longArg(0))
                .executes(ctx -> report(ctx.getSource(), "Charged " + generator.transferTo(battery, LongArgumentType.getLong(ctx, "amount"))))))
            .then(Commands.literal("deliver").then(Commands.argument("amount", LongArgumentType.longArg(0))
                .executes(ctx -> report(ctx.getSource(), "Delivered " + battery.transferTo(consumer, LongArgumentType.getLong(ctx, "amount"))))))
            .then(Commands.literal("consume").then(Commands.argument("amount", LongArgumentType.longArg(0))
                .executes(ctx -> report(ctx.getSource(), "Consumed " + consumer.consume(LongArgumentType.getLong(ctx, "amount")))))));
    }

    private int report(net.minecraft.commands.CommandSourceStack source, String action) {
        source.sendSuccess(() -> Component.literal(action + " | Generator: " + generator.stored()
            + "/1000 | Battery: " + battery.stored() + "/1000 | Consumer: " + consumer.stored()
            + "/1000 | Converted: " + converted.stored() + "/1000 | Original total: " + (generator.stored() + battery.stored() + consumer.stored())), false);
        return 1;
    }
}
