package eu.pb4.deeperdelvingspatch.impl.block.model;

import com.mojang.math.Quadrant;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.Model;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.ModelPart;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.LayerDefinition;
import eu.pb4.factorytools.api.virtualentity.ItemDisplayElementUtil;
import eu.pb4.polymer.resourcepack.api.AssetPaths;
import eu.pb4.polymer.resourcepack.extras.api.format.atlas.AtlasAsset;
import eu.pb4.polymer.resourcepack.extras.api.format.model.ModelAsset;
import eu.pb4.polymer.resourcepack.extras.api.format.model.ModelElement;
import eu.pb4.polymer.resourcepack.extras.api.format.model.ModelTransformation;
import net.minecraft.world.item.component.DyedItemColor;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.IdentityHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public record StupidPolyModelInstance<T extends Model<?>>(T model, LayerDefinition data, Identifier texture,
                                                          Function<ModelPart, @Nullable Supplier<ItemStack>> modelParts,
                                                          Function<ModelPart, @Nullable Supplier<ItemStack>> damagedModelParts,
                                                          boolean notCulled) {

    public static <T extends Model<?>> StupidPolyModelInstance<T> create(Function<ModelPart, T> modelCreator, LayerDefinition data, boolean notCulled, Identifier texture) {
        var model = modelCreator.apply(data.bakeRoot());

        return of(model, data, notCulled, texture);
    }

    public StupidPolyModelInstance<T> withTexture(Identifier texture) {
        return of(this.model, this.data, notCulled, texture);
    }

    private static <T extends Model<?>> StupidPolyModelInstance<T> of(T model, LayerDefinition data, boolean notCulled, Identifier texture) {
        var map = new IdentityHashMap<ModelPart, Supplier<ItemStack>>();
        var damagedMap = new IdentityHashMap<ModelPart, Supplier<ItemStack>>();
        int id = 0;
        for (var part : model.allParts()) {
            if (part.isEmpty()) continue;
            var stack = ItemDisplayElementUtil.getModel(texture.withSuffix("/part_" + (id++)));
            map.put(part, stack);
            damagedMap.put(part, stack.derivative(s -> {
                s = s.copy();
                s.set(DataComponents.DYED_COLOR, new DyedItemColor(0xff7e7e));
                return s;
            }));
        }
        return new StupidPolyModelInstance<>(model, data, texture, map::get, damagedMap::get, notCulled);
    }

    public void generateAssets(BiConsumer<String, byte[]> writer, AtlasAsset.Builder atlas) {
        atlas.single(texture);

        int id = 0;
        for (var part : model.allParts()) {
            if (part.isEmpty()) continue;
            var modelId = texture.withSuffix("/part_" + (id++));
            var model = ModelAsset.builder();
            model.texture("txt", texture);
            model.textureReference("particle", "txt");

            part.forEachCuboid(cuboid -> {
                for (var quad : cuboid.polygons) {
                    var min = new Vector3f(Float.POSITIVE_INFINITY);
                    var max = new Vector3f(Float.NEGATIVE_INFINITY);
                    ModelPart.Vertex v1 = quad.vertices()[0];
                    ModelPart.Vertex v2 = quad.vertices()[2];

                    for (var vert : quad.vertices()) {
                        var pos = new Vector3f(vert.x(), vert.y(), vert.z());
                        min.min(pos);
                        max.max(pos);
                    }

                    for (var vert : quad.vertices()) {
                        var pos = new Vector3f(vert.x(), vert.y(), vert.z());
                        if (min.equals(pos)) {
                            v1 = vert;
                        }
                        if (max.equals(pos)) {
                            v2 = vert;
                        }
                    }


                    var b = ModelElement.builder(new Vec3(min.x, min.y, min.z).scale(0.25).add(8), new Vec3(max.x, max.y, max.z).scale(0.25).add(8));

                    var dir = Direction.getNearest((int) quad.normal().x(), (int) quad.normal().y(), (int) quad.normal().z(), null);
                    var swapped = false;

                    if (dir.getAxis() != Direction.Axis.Y && (dir.getAxisDirection() == Direction.AxisDirection.NEGATIVE) == (dir.getAxis() == Direction.Axis.Z)) {
                       dir = dir.getOpposite();
                       swapped = true;
                    }

                    if (!swapped || notCulled) {
                        b.face(dir, v1.u() * 16, v2.v() * 16, v2.u() * 16, v1.v() * 16, "#txt", dir, Quadrant.R0, 0);
                    }

                    if (swapped || notCulled) {
                        b.face(dir.getOpposite(), v2.u() * 16, v2.v() * 16, v1.u() * 16, v1.v() * 16, "#txt", dir.getOpposite(), Quadrant.R0, 0);
                    }

                    model.element(b.build());
                }
            });

            model.transformation(ItemDisplayContext.FIXED, new ModelTransformation(new Vec3(0, 180, 0), Vec3.ZERO, new Vec3(4, 4, 4)));

            writer.accept(AssetPaths.model(modelId) + ".json", model.build().toBytes());
        }
    }

}
