package eu.pb4.deeperdelvingspatch.impl.block.model;

import eu.pb4.deeperdelvingspatch.impl.block.model.actual.VesselModels;
import eu.pb4.factorytools.api.block.model.generic.BlockStateModel;
import eu.pb4.factorytools.api.virtualentity.ItemDisplayElementUtil;
import eu.pb4.polymer.virtualentity.api.elements.ItemDisplayElement;
import me.pajic.deeper_delvings.block.VesselBlock;
import me.pajic.deeper_delvings.block.VesselType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public class PolymerVesselModel extends BlockStateModel {
    private final static EntityDimensions DIMENSIONS = EntityDimensions.fixed(1, 1);
    private final VesselType vesselType;
    private final ItemDisplayElement element;

    //private final VesselModels model;
    private Supplier<Float> opennessGetter = () -> 0f;

    public PolymerVesselModel(BlockState state, BlockPos blockPos) {
        this.element = ItemDisplayElementUtil.createSimple(ItemStack.EMPTY, 0);
        this.vesselType = ((VesselBlock) state.getBlock()).type();
        super(state, blockPos, 3);
        this.element.setViewRange(3);
        VesselModels.updateModel(this.element, this.vesselType);

        this.addElement(this.element);
    }

    @Override
    protected void onTick() {
        super.onTick();

        float open = this.opennessGetter.get();
        var blockState = this.blockState();


        this.element.setInterpolationDuration(1);
        VesselModels.submit(this.element,
                blockState.hasProperty(VesselBlock.FACING) ? blockState.getValue(VesselBlock.FACING) : Direction.NORTH,
                this.vesselType, open, matStack());
    }

    public void setOpennessGetter(Supplier<Float> opennessGetter) {
        this.opennessGetter = opennessGetter;
    }
}
