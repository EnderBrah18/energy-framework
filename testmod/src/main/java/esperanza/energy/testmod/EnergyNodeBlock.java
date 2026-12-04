package esperanza.energy.testmod;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.network.chat.Component;

final class EnergyNodeBlock extends BaseEntityBlock {
    enum Role { GENERATOR, BATTERY, CONSUMER }
    private static final MapCodec<EnergyNodeBlock> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(instance -> instance.group(
        com.mojang.serialization.Codec.STRING.xmap(Role::valueOf, Role::name).fieldOf("role").forGetter(block -> block.role),
        propertiesCodec()
    ).apply(instance, EnergyNodeBlock::new));
    final Role role;
    EnergyNodeBlock(Role role, Properties properties) { super(properties); this.role = role; }
    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new EnergyNodeEntity(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, EnergyBlocks.NODE.get(), EnergyNodeEntity::tick);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof EnergyNodeEntity node) {
            if (!level.isClientSide) player.sendSystemMessage(Component.literal("Server: " + role + ": " + node.storage.stored() + "/1000 E"));
            else player.displayClientMessage(Component.literal((level.isClientSide ? "Client: " : "Server: ") + role + ": " + node.storage.stored() + "/1000 E"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
