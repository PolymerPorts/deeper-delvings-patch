package eu.pb4.deeperdelvingspatch.mixin.mod;

import eu.pb4.deeperdelvingspatch.impl.block.model.PolymerChestModel;
import eu.pb4.factorytools.api.block.BlockEntityExtraListener;
import eu.pb4.polymer.virtualentity.api.attachment.BlockAwareAttachment;
import me.pajic.deeper_delvings.block.ModChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ModChestBlockEntity.class)
public abstract class ModChestBlockEntityMixin extends ChestBlockEntity implements BlockEntityExtraListener {
    protected ModChestBlockEntityMixin(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    @Override
    public void onListenerUpdate(LevelChunk chunk) {
        var model = BlockAwareAttachment.get(chunk, this.getBlockPos());
        if (model != null && model.holder() instanceof PolymerChestModel chestModel) {
            chestModel.setOpennessGetter(() -> {
                ChestBlockEntity.lidAnimateTick(this.level, this.getBlockPos(), this.getBlockState(), this);
                return this.getOpenNess(1);
            });
        }
    }
}
