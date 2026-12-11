package eu.pb4.deeperdelvingspatch.impl.entity.model;

import com.mojang.math.Quadrant;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.PolyModelInstance;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.EntityModel;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.LayerDefinition;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.MeshTransformer;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.ModelPart;
import eu.pb4.polymer.resourcepack.api.AssetPaths;
import eu.pb4.polymer.resourcepack.extras.api.format.atlas.AtlasAsset;
import eu.pb4.polymer.resourcepack.extras.api.format.model.ModelAsset;
import eu.pb4.polymer.resourcepack.extras.api.format.model.ModelElement;
import eu.pb4.polymer.resourcepack.extras.api.format.model.ModelTransformation;
import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.entity.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

public interface EntityModels {
    List<PolyModelInstance<?>> ALL = new ArrayList<>();

    PolyModelInstance<SpiderModel> FIERY_SPIDER = create(SpiderModel::new,
            SpiderModel.createSpiderBodyLayer().apply(MeshTransformer.scaling(0.7f)),
            DeeperDelvings.id("entity/spider/fiery_spider"));

    IdentityHashMap<EntityType<?>, PolyModelInstance<?>> BY_TYPE = Util.make(() -> {
        var m = new IdentityHashMap<EntityType<?>, PolyModelInstance<?>>();
        m.put(ModEntities.FIERY_SPIDER, FIERY_SPIDER);
        return m;
    });

    static <T extends EntityModel<?>> PolyModelInstance<T> create(Function<ModelPart, T> modelCreator, LayerDefinition data, Identifier texture) {
        var instance = PolyModelInstance.create(modelCreator, data, texture);
        ALL.add(instance);
        return instance;
    }

    static <T extends EntityModel<?>> PolyModelInstance<T> withTexture(PolyModelInstance<T> original, Identifier texture) {
        var instance = original.withTexture(texture);
        ALL.add(instance);
        return instance;
    }

    static void generateAssetsWithOverlay(PolyModelInstance<?> instance, Identifier overlay, BiConsumer<String, byte[]> writer, AtlasAsset.Builder atlas) {
        atlas.single(instance.texture());
        atlas.single(overlay);

        int id = 0;

        for (var part : instance.model().allParts()) {
            if (part.isEmpty()) continue;
            var modelId = instance.texture().withSuffix("/part_" + (id++));
            var model = ModelAsset.builder();
            model.texture("txt", instance.texture());
            model.texture("txt2", overlay);
            model.textureReference("particle", "txt");

            part.forEachCuboid(cuboid -> {
                for (var quad : cuboid.polygons) {
                    for (var tex : new String[] {"txt", "txt2"}) {
                        var min = new Vector3f(Float.POSITIVE_INFINITY);
                        var max = new Vector3f(Float.NEGATIVE_INFINITY);
                        ModelPart.Vertex v1 = quad.vertices()[0];
                        ModelPart.Vertex v2 = quad.vertices()[0];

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

                        if ((dir.getAxisDirection() == Direction.AxisDirection.NEGATIVE) == (dir.getAxis() == Direction.Axis.Z)) {
                            dir = dir.getOpposite();
                        }

                        b.face(dir, v1.u() * 16, v2.v() * 16, v2.u() * 16, v1.v() * 16, "#" + tex, dir, Quadrant.R0, 0);
                        b.face(dir.getOpposite(), v2.u() * 16, v2.v() * 16, v1.u() * 16, v1.v() * 16, "#" + tex, dir.getOpposite(), Quadrant.R0, 0);

                        if (tex.equals("txt2")) {
                            b.lightEmission(15);
                        }

                        model.element(b.build());
                    }
                }
            });

            model.transformation(ItemDisplayContext.FIXED, new ModelTransformation(new Vec3(0, 180, 0), Vec3.ZERO, new Vec3(4, 4, 4)));

            writer.accept(AssetPaths.model(modelId) + ".json", model.build().toBytes());
        }
    }
}
