package eu.pb4.deeperdelvingspatch.impl.entity;

import com.mojang.math.Axis;
import eu.pb4.factorytools.api.virtualentity.BlockModel;
import eu.pb4.factorytools.api.virtualentity.ItemDisplayElementUtil;
import eu.pb4.polymer.core.api.entity.PolymerEntity;
import eu.pb4.polymer.virtualentity.api.ElementHolder;
import eu.pb4.polymer.virtualentity.api.LocalInterpolationHandler;
import eu.pb4.polymer.virtualentity.api.attachment.EntityAttachment;
import eu.pb4.polymer.virtualentity.api.attachment.IdentifiedUniqueEntityAttachment;
import eu.pb4.polymer.virtualentity.api.data.DisplayEntityData;
import eu.pb4.polymer.virtualentity.api.elements.ItemDisplayElement;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.OldMinecartBehavior;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;

public record MinecartPolymerEntity(AbstractMinecart minecart) implements PolymerEntity {
    public MinecartPolymerEntity {
        IdentifiedUniqueEntityAttachment.ofTicking(ModelPolymerEntity.MODEL, new Model(minecart), minecart);
    }

    @Override
    public EntityType<?> getPolymerEntityType(PacketContext context) {
        return EntityTypes.MINECART;
    }

    public static class Model extends ElementHolder {
        private final LocalInterpolationHandler interpolator;
        private final AbstractMinecart minecart;
        private final ItemDisplayElement element;
        private boolean firstTick = true;

        public Model(AbstractMinecart minecart) {
            this.minecart = minecart;
            this.interpolator = new LocalInterpolationHandler(minecart);
            this.element = ItemDisplayElementUtil.createSimple();
            this.element.setTeleportDuration(0);
            this.element.setSendPositionUpdates(false);
            this.element.setInterpolationDuration(1);
            this.element.setItemDisplayContext(ItemDisplayContext.NONE);
            this.updateAnimation();
            this.element.getSyncedData().setDirty(DisplayEntityData.TRANSLATION, false);
            this.element.getSyncedData().setDirty(DisplayEntityData.LEFT_ROTATION, false);
            this.element.getSyncedData().setDirty(DisplayEntityData.SCALE, false);
            this.element.getSyncedData().setDirty(DisplayEntityData.RIGHT_ROTATION, false);

            this.addPassengerElement(element);
        }

        @Override
        public boolean startWatching(ServerGamePacketListenerImpl player) {
            this.handleSetup();
            return super.startWatching(player);
        }

        @Override
        protected void onTick() {
            this.handleSetup();
            if (this.minecart.tickCount % this.minecart.getType().updateInterval() == 0) {
                this.interpolator.interpolateTo(this.minecart.position(), this.minecart.getYRot(), this.minecart.getXRot());
            }
            this.interpolator.interpolate();
            this.updateAnimation();
            this.element.startInterpolationIfDirty();

            super.onTick();
        }

        private void updateAnimation() {
            var mat = BlockModel.mat();
            if (this.minecart.getBehavior() instanceof NewMinecartBehavior behavior) {
                var xRot = this.interpolator.xRot();
                var yRot = this.interpolator.yRot();
                if (behavior.cartHasPosRotLerp()) {
                    xRot = behavior.getCartLerpXRot(1);
                    yRot = behavior.getCartLerpYRot(1);
                }

                mat.rotate(Axis.YP.rotationDegrees(yRot));
                mat.rotate(Axis.ZP.rotationDegrees(-xRot));
            } else if (this.minecart.getBehavior() instanceof OldMinecartBehavior behavior) {
                var xRot = this.interpolator.xRot();
                var rotation = this.interpolator.yRot();

                var entityPos = this.interpolator.position();

                Vec3 pos = behavior.getPos(entityPos.x(), entityPos.y(), entityPos.z());
                Vec3 frontPos = null;
                Vec3 backPos = null;
                Vec3 posOnRail = null;
                if (pos != null) {
                    posOnRail = pos;
                    Vec3 p0 = behavior.getPosOffs(entityPos.x(), entityPos.y(), entityPos.z(), 0.3F);
                    Vec3 p1 = behavior.getPosOffs(entityPos.x(), entityPos.y(), entityPos.z(), -0.3F);
                    frontPos = Objects.requireNonNullElse(p0, pos);
                    backPos = Objects.requireNonNullElse(p1, pos);
                }

                if (posOnRail != null) {
                    Vec3 direction = backPos.add(-frontPos.x, -frontPos.y, -frontPos.z);
                    if (direction.length() != 0.0) {
                        direction = direction.normalize();
                        rotation = (float)(Math.atan2(direction.z, direction.x) * 180.0 / Math.PI);
                        xRot = (float)(Math.atan(direction.y) * 73.0);
                    }
                }

                mat.rotate(Axis.YP.rotationDegrees(180.0F - rotation));
                mat.rotate(Axis.ZP.rotationDegrees(-xRot));
            }

            this.element.setTransformation(mat
                    .scale(0.75f)
                    .translate(0, 12 / 16f, 0)
                    .rotateY(90 * Mth.DEG_TO_RAD)
            );
        }

        private void handleSetup() {
            if (this.firstTick) {
                this.element.setItem(minecart.getDisplayBlockState().getBlock().asItem().getDefaultInstance());
                this.firstTick = false;
            }
        }
    }
}
