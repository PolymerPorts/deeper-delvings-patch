package eu.pb4.deeperdelvingspatch.mixin.mod;

import eu.pb4.deeperdelvingspatch.impl.block.model.PolymerChestModel;
import eu.pb4.deeperdelvingspatch.impl.block.model.PolymerVesselModel;
import eu.pb4.factorytools.api.block.BlockEntityExtraListener;
import eu.pb4.polymer.virtualentity.api.attachment.BlockAwareAttachment;
import me.pajic.deeper_delvings.block.ModChestBlockEntity;
import me.pajic.deeper_delvings.block.VesselBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(VesselBlockEntity.class)
public abstract class VesselBlockEntityMixin extends RandomizableContainerBlockEntity implements LidBlockEntity, BlockEntityExtraListener {
    protected VesselBlockEntityMixin(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    @Override
    public void onListenerUpdate(LevelChunk chunk) {
        var model = BlockAwareAttachment.get(chunk, this.getBlockPos());
        if (model != null && model.holder() instanceof PolymerVesselModel chestModel) {
            chestModel.setOpennessGetter(() -> {
                VesselBlockEntity.lidAnimateTick(this.level, this.getBlockPos(), this.getBlockState(), (VesselBlockEntity) (Object) this);
                return this.getOpenNess(1);
            });
        }
    }
}
