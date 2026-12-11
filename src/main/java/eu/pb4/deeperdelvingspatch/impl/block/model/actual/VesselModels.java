package eu.pb4.deeperdelvingspatch.impl.block.model.actual;

import com.mojang.math.Axis;
import eu.pb4.deeperdelvingspatch.impl.DeeperDelvingsPolymerPatch;
import eu.pb4.factorytools.api.util.LazyItemStack;
import eu.pb4.factorytools.api.virtualentity.ItemDisplayElementUtil;
import eu.pb4.polymer.resourcepack.api.AssetPaths;
import eu.pb4.polymer.resourcepack.extras.api.format.atlas.AtlasAsset;
import eu.pb4.polymer.resourcepack.extras.api.format.model.ModelAsset;
import eu.pb4.polymer.resourcepack.extras.api.format.model.ModelElement;
import eu.pb4.polymer.virtualentity.api.elements.ItemDisplayElement;
import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.block.VesselType;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4fStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class VesselModels {
    private static final Map<VesselType, Lid> LIDS = createLids();
    private static final Map<VesselType, LazyItemStack> MODELS = Util.makeEnumMap(VesselType.class,
            type -> ItemDisplayElementUtil.getModel(DeeperDelvingsPolymerPatch.id("block/vessel_lid/" + type.getSerializedName())));

    public static void generateAssets(BiConsumer<String, byte[]> writer, AtlasAsset.Builder atlas) {
        LIDS.forEach((type, lid) -> {
            writer.accept(AssetPaths.model(DeeperDelvingsPolymerPatch.id("block/vessel_lid/" + type.getSerializedName() + ".json")), lid.createAsset().toBytes());
        });
    }
    public static void updateModel(
            ItemDisplayElement element,
            VesselType type
    ) {
        element.setItem(MODELS.get(type).get());
    }

    public static void submit(
            ItemDisplayElement element,
            Direction facing,
            VesselType type,
            float openness,
            Matrix4fStack poseStack
    ) {
        Lid lid = LIDS.get(type);
        if (lid == null) return;

        float open = 1.0F - openness;
        open = 1.0F - open * open * open;
        poseStack.pushMatrix();
        poseStack.rotateAround(Axis.YP.rotationDegrees(180.0F - facing.toYRot()), 0F, 0.0F, 0F);

        if (lid.lift > 0) {
            poseStack.translate(0.0F, open * lid.lift / 16.0F, 0.0F);
        } else {
            poseStack.rotateAround(Axis.XP.rotation(open * Mth.HALF_PI), 0.0F - 0.5f, lid.hingeY / 16.0F - 0.5f, lid.hingeZ / 16.0F - 0.5f);
        }

        element.setTransformation(poseStack);
        element.startInterpolationIfDirty();

        poseStack.popMatrix();
    }

    private static Map<VesselType, Lid> createLids() {
        Map<VesselType, Lid> lids = new EnumMap<>(VesselType.class);
        Identifier urnSide = DeeperDelvings.id("block/soul_urn_side");
        lids.put(VesselType.SOUL_URN, Lid.lifted(
                new Box(4, 12, 4, 12, 13, 12).sides(urnSide)
                        .face(Direction.UP, DeeperDelvings.id("block/soul_urn_top"))
                        .face(Direction.DOWN, DeeperDelvings.id("block/soul_urn_bottom")),
                new Box(7, 13, 7, 9, 15, 9).sides(urnSide)
                        .face(Direction.UP, DeeperDelvings.id("block/soul_urn_top"))
        ));
        Identifier crucibleSide = DeeperDelvings.id("block/basalt_crucible_side");
        Identifier crucibleLid = DeeperDelvings.id("block/basalt_crucible_lid");
        lids.put(VesselType.BASALT_CRUCIBLE, Lid.lifted(
                new Box(3, 9, 3, 13, 10, 13).sides(crucibleSide)
                        .face(Direction.UP, crucibleLid)
                        .face(Direction.DOWN, DeeperDelvings.id("block/basalt_crucible_bottom")),
                new Box(6, 10, 7, 10, 11, 9).sides(crucibleSide)
                        .face(Direction.UP, crucibleLid)
        ));
        Identifier cofferSide = DeeperDelvings.id("block/nether_brick_coffer_side");
        lids.put(VesselType.NETHER_BRICK_COFFER, Lid.hinged(
                new Box(0, 8, 0, 16, 11, 16)
                        .face(Direction.NORTH, DeeperDelvings.id("block/nether_brick_coffer_front"))
                        .face(Direction.SOUTH, DeeperDelvings.id("block/nether_brick_coffer_back"))
                        .face(Direction.EAST, cofferSide)
                        .face(Direction.WEST, cofferSide)
                        .face(Direction.UP, DeeperDelvings.id("block/nether_brick_coffer_top"))
                        .face(Direction.DOWN, DeeperDelvings.id("block/nether_brick_coffer_bottom"))
        ));
        Identifier reliquarySide = DeeperDelvings.id("block/purpur_reliquary_side");
        Identifier rod = Identifier.withDefaultNamespace("block/end_rod");
        List<Box> reliquary = new ArrayList<>();
        reliquary.add(new Box(1, 10, 1, 15, 12, 15)
                .face(Direction.NORTH, DeeperDelvings.id("block/purpur_reliquary_front"))
                .face(Direction.SOUTH, reliquarySide)
                .face(Direction.EAST, reliquarySide)
                .face(Direction.WEST, reliquarySide)
                .face(Direction.UP, DeeperDelvings.id("block/purpur_reliquary_top"))
                .face(Direction.DOWN, Identifier.withDefaultNamespace("block/purpur_block")));
        for (int x : new int[]{2, 13}) {
            for (int z : new int[]{2, 13}) {
                reliquary.add(new Box(x, 12, z, x + 1, 14, z + 1)
                        .sides(rod, 0, 6, 1, 8)
                        .face(Direction.UP, rod, 0, 0, 1, 1));
            }
        }
        lids.put(VesselType.PURPUR_RELIQUARY, Lid.hinged(reliquary.toArray(Box[]::new)));
        return lids;
    }

    public static final class Lid {
        private final Box[] boxes;
        private final float hingeY;
        private final float hingeZ;
        private final float lift;

        private Lid(float lift, Box... boxes) {
            this.boxes = boxes;
            this.lift = lift;
            float minY = Float.MAX_VALUE;
            float maxZ = -Float.MAX_VALUE;
            for (Box box : boxes) {
                minY = Math.min(minY, box.y0);
                maxZ = Math.max(maxZ, box.z1);
            }
            hingeY = minY;
            hingeZ = maxZ;
        }

        private static Lid hinged(Box... boxes) {
            return new Lid(0, boxes);
        }

        private static Lid lifted(Box... boxes) {
            return new Lid(4, boxes);
        }

        private ModelAsset createAsset() {
            var asset = ModelAsset.builder();
            for (var box : this.boxes) {
                var element = ModelElement.builder(new Vec3(box.x0, box.y0, box.z0), new Vec3(box.x1, box.y1, box.z1));

                for (var face : box.faces) {
                    float[] uv = face.uv != null ? face.uv : box.defaultUv(face.direction);
                    element.face(face.direction, uv[0], uv[1], uv[2], uv[3], face.texture.toLanguageKey());
                    asset.texture(face.texture.toLanguageKey(), face.texture);
                }

                asset.element(element.build());
            }

            return asset.build();
        }
    }

    private record Face(Direction direction, Identifier texture, float[] uv) {}

    private static final class Box {
        private final float x0, y0, z0, x1, y1, z1;
        private final List<Face> faces = new ArrayList<>();

        private Box(float x0, float y0, float z0, float x1, float y1, float z1) {
            this.x0 = x0;
            this.y0 = y0;
            this.z0 = z0;
            this.x1 = x1;
            this.y1 = y1;
            this.z1 = z1;
        }

        private Box face(Direction direction, Identifier texture) {
            faces.add(new Face(direction, texture, null));
            return this;
        }

        private Box face(Direction direction, Identifier texture, float u0, float v0, float u1, float v1) {
            faces.add(new Face(direction, texture, new float[]{u0, v0, u1, v1}));
            return this;
        }

        private Box sides(Identifier texture) {
            for (Direction direction : Direction.Plane.HORIZONTAL) face(direction, texture);
            return this;
        }

        private Box sides(Identifier texture, float u0, float v0, float u1, float v1) {
            for (Direction direction : Direction.Plane.HORIZONTAL) face(direction, texture, u0, v0, u1, v1);
            return this;
        }

        private float[] defaultUv(Direction direction) {
            return switch (direction) {
                case DOWN -> new float[]{x0, 16 - z1, x1, 16 - z0};
                case UP -> new float[]{x0, z0, x1, z1};
                case NORTH -> new float[]{16 - x1, 16 - y1, 16 - x0, 16 - y0};
                case SOUTH -> new float[]{x0, 16 - y1, x1, 16 - y0};
                case WEST -> new float[]{z0, 16 - y1, z1, 16 - y0};
                case EAST -> new float[]{16 - z1, 16 - y1, 16 - z0, 16 - y0};
            };
        }
    }
}