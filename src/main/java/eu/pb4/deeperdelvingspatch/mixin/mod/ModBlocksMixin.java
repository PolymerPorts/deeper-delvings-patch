package eu.pb4.deeperdelvingspatch.mixin.mod;

import eu.pb4.deeperdelvingspatch.impl.block.*;
import eu.pb4.deeperdelvingspatch.impl.block.model.PolymerChestModel;
import eu.pb4.deeperdelvingspatch.impl.block.model.PolymerVesselModel;
import eu.pb4.factorytools.api.block.model.generic.BlockStateModelManager;
import eu.pb4.polymer.common.api.PolymerCommonUtils;
import eu.pb4.polymer.core.api.block.PolymerBlock;
import eu.pb4.polymer.virtualentity.api.BlockWithElementHolder;
import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.block.ModChestBlock;
import me.pajic.deeper_delvings.block.VesselBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BiConsumer;
import java.util.function.Function;

@Mixin(ModBlocks.class)
public class ModBlocksMixin {
    @ModifyVariable(method = "register", at = @At("HEAD"), argsOnly = true, name = "registrar")
    private static BiConsumer<ResourceKey<Block>, Block> polymerify(BiConsumer<ResourceKey<Block>, Block> registrar) {
        return (key, item) -> {
            polymerify(key, item);
            registrar.accept(key, item);
        };
    }

    @Inject(method = "create(Ljava/lang/String;Ljava/util/function/Function;Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;", at = @At("HEAD"))
    private static void occlusionBeNot(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties, CallbackInfoReturnable<Block> cir) {
        properties.noOcclusion();
    }

    @Unique
    private static void polymerify(ResourceKey<Block> key, Block block) {
        PolymerBlock overlay = null;
        var path = key.identifier().getPath();

        if (block instanceof ModChestBlock) {
            overlay = WaterloggedFactoryBlock.BARRIER.withTick(true).withModel(PolymerChestModel::new);
        } else if (block instanceof VesselBlock) {
            overlay = BaseFactoryBlock.BARRIER.withTick(true).withModel(PolymerVesselModel::new);
        } else if (path.contains("_path")) {
            overlay = BaseFactoryBlock.BARRIER;
        } else if (block instanceof CampfireBlock) {
            overlay = CampfireFactoryBlock.INSTANCE;
        } else if (block instanceof WallTorchBlock) {
            overlay = BaseFactoryBlock.SAPLING.withTick(true).withModel(TorchModel.Wall::new);
        } else if (block instanceof TorchBlock) {
            overlay = BaseFactoryBlock.SAPLING.withTick(true).withModel(TorchModel::new);
        } else if (block instanceof ChainBlock) {
            overlay = ChainFactoryBlock.INSTANCE;
        } else if (block instanceof IronBarsBlock) {
            overlay = MapPolymerBlock.ofPaneBlock(block);
        } else if (block instanceof SlabBlock) {
            overlay = SlabFactoryBlock.INSTANCE;
        } else if (block instanceof StairBlock) {
            overlay = StateCopyFactoryBlock.STAIR;
        } else if (block instanceof WallBlock) {
            overlay = StateCopyFactoryBlock.WALL;
        } else if (block instanceof TrapDoorBlock) {
            overlay = TrapdoorPolymerBlock.INSTANCE;
        } else if (block instanceof DoorBlock) {
            overlay = DoorPolymerBlock.INSTANCE;
        } else if (block instanceof FenceBlock) {
            overlay = StateCopyFactoryBlock.FENCE;
        } else if (block instanceof FenceGateBlock) {
            overlay = StateCopyFactoryBlock.FENCE_GATE;
        } else if (block instanceof PressurePlateBlock) {
            overlay = StateCopyFactoryBlock.PRESSURE_PLATE;
        } else if (block instanceof ButtonBlock) {
            overlay = StateCopyFactoryBlock.BUTTON;
        } else if (block instanceof StandingSignBlock) {
            overlay = StateCopyFactoryBlock.SIGN;
        } else if (block instanceof WallSignBlock) {
            overlay = StateCopyFactoryBlock.WALL_SIGN;
        } else if (block instanceof CeilingHangingSignBlock) {
            overlay = StateCopyFactoryBlock.HANGING_SIGN;
        } else if (block instanceof WallHangingSignBlock) {
            overlay = StateCopyFactoryBlock.HANGING_WALL_SIGN;
        } else if (block instanceof ShelfBlock) {
            overlay = ShelfFactoryBlock.INSTANCE;
        } else if (block instanceof LanternBlock) {
            overlay = LanternFactoryBlock.INSTANCE;
        }

        if (overlay == null) {
            if (block.defaultBlockState().getCollisionShape(PolymerCommonUtils.getFakeWorld(), BlockPos.ZERO).isEmpty()) {
                overlay = BaseFactoryBlock.SAPLING;
            } else {
                overlay = BaseFactoryBlock.BARRIER;
            }
        }


        BlockStateModelManager.addBlock(key.identifier(), block);
        PolymerBlock.registerOverlay(block, overlay);
        if (overlay instanceof BlockWithElementHolder blockWithElementHolder) {
            BlockWithElementHolder.registerOverlay(block, blockWithElementHolder);
        }
    }
}
