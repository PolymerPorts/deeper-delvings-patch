package eu.pb4.deeperdelvingspatch.impl.block.model;

import com.mojang.math.Axis;
import eu.pb4.deeperdelvingspatch.impl.block.model.actual.BlockEntityModels;
import eu.pb4.factorytools.api.virtualentity.BlockModel;
import eu.pb4.polymer.virtualentity.api.attachment.BlockAwareAttachment;
import eu.pb4.polymer.virtualentity.api.attachment.HolderAttachment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

public class PolymerChestModel extends BlockModel {
    private final static EntityDimensions DIMENSIONS = EntityDimensions.fixed(1, 1);

    private final BlockEntityModels.ChestState model;
    private final StupidModelHandle<Float> handle;
    private Supplier<Float> opennessGetter = () -> 0f;
    private float open = 0;

    public PolymerChestModel(BlockState state, BlockPos blockPos) {
        this.model = BlockEntityModels.CHEST_MODELS.get(state.getBlock());
        this.handle = new StupidModelHandle<>(this, Vec3.ZERO);
        this.updateModel(state);
    }

    private void updateModel(BlockState state) {
        var mat = matStack();
        mat.rotateAround(Axis.YP.rotationDegrees(-state.getValue(ChestBlock.FACING).toYRot()), 0F, 0.0F, 0F);
        mat.translate(-0.5f, -0.5f, -0.5f);

        this.handle.setModelAndUpdate(switch (state.getValue(ChestBlock.TYPE)) {
            case SINGLE -> this.model.single();
            case LEFT -> this.model.leftDouble();
            case RIGHT -> this.model.rightDouble();
        }, DIMENSIONS, this.open, mat);
        this.handle.interpolate(true);
    }

    @Override
    protected void onTick() {
        super.onTick();

        this.open = this.opennessGetter.get();
        open = 1.0F - open;
        open = 1.0F - open * open * open;

        var mat = matStack();
        mat.rotateAround(Axis.YP.rotationDegrees(-this.blockState().getValue(ChestBlock.FACING).toYRot()), 0F, 0.0F, 0F);
        mat.translate(-0.5f, -0.5f, -0.5f);

        this.handle.update(open, mat);
    }

    public void setOpennessGetter(Supplier<Float> opennessGetter) {
        this.opennessGetter = opennessGetter;
    }

    @Override
    public void notifyUpdate(HolderAttachment.UpdateType updateType) {
        super.notifyUpdate(updateType);
        if (updateType == BlockAwareAttachment.BLOCK_STATE_UPDATE) {
            this.updateModel(this.blockState());
        }
    }
}
