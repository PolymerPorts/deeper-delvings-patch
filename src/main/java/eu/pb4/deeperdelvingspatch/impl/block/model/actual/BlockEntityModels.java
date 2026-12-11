package eu.pb4.deeperdelvingspatch.impl.block.model.actual;

import eu.pb4.deeperdelvingspatch.impl.block.model.StupidPolyModelInstance;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.LayerDefinition;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.Model;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.ModelPart;
import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.block.ModChestBlock;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Function;

public interface BlockEntityModels {
    List<StupidPolyModelInstance<?>> ALL = new ArrayList<>();
    IdentityHashMap<Block, ChestState> CHEST_MODELS = Util.make(() -> {
        var single = ChestModel.createSingleBodyLayer();
        var leftDouble = ChestModel.createDoubleBodyLeftLayer();
        var rightDouble = ChestModel.createDoubleBodyRightLayer();

        var m = new IdentityHashMap<Block, ChestState>();
        for (var val : ModBlocks.getBlocks().values()) {
            if (val instanceof ModChestBlock modChestBlock) {
                var texture = modChestBlock.texture().withPrefix("entity/chest/");
                m.put(val, new ChestState(
                        create(ChestModel::new, single, texture),
                        create(ChestModel::new, leftDouble, texture.withSuffix("_left")),
                        create(ChestModel::new, rightDouble, texture.withSuffix("_right"))
                ));
            }
        }

        return m;
    });

    static <T extends Model<?>> StupidPolyModelInstance<T> create(Function<ModelPart, T> modelCreator, LayerDefinition data, Identifier texture) {
        var instance = StupidPolyModelInstance.create(modelCreator, data, false, texture);
        ALL.add(instance);
        return instance;
    }

    static <T extends Model<?>> StupidPolyModelInstance<T> withTexture(StupidPolyModelInstance<T> original, Identifier texture) {
        var instance = original.withTexture(texture);
        ALL.add(instance);
        return instance;
    }

    public record ChestState(StupidPolyModelInstance<ChestModel> single,
                             StupidPolyModelInstance<ChestModel> leftDouble, StupidPolyModelInstance<ChestModel> rightDouble) {}
}
