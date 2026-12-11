package eu.pb4.deeperdelvingspatch.impl.block.model;

import eu.pb4.factorytools.api.virtualentity.ItemDisplayElementUtil;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.PolyModelInstance;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.EntityModel;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.Model;
import eu.pb4.factorytools.api.virtualentity.emuvanilla.model.ModelPart;
import eu.pb4.polymer.virtualentity.api.ElementHolder;
import eu.pb4.polymer.virtualentity.api.elements.ItemDisplayElement;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

import java.util.IdentityHashMap;
import java.util.Map;

public class StupidModelHandle<T> {
    private final Map<ModelPart, ItemDisplayElement> elements = new IdentityHashMap<>();
    private final ElementHolder holder;
    private final Vec3 offset;
    private StupidPolyModelInstance<Model<T>> model;
    private boolean hurt = false;
    private boolean hidden = false;
    private boolean interpolate = false;

    public <X extends Model<T>> StupidModelHandle(ElementHolder holder, StupidPolyModelInstance<X> model, EntityDimensions dimensions, Vec3 offset) {
        this(holder, offset);
        this.setModel(model, dimensions);
    }

    public StupidModelHandle(ElementHolder holder, Vec3 offset) {
        this.holder = holder;
        this.offset = offset;
    }

    public <X extends Model<T>> void setModel(StupidPolyModelInstance<X> model, EntityDimensions dimensions) {
        if (this.model == model) {
            return;
        }

        if (!this.hidden) {
            updateElements(model, dimensions);
        }
        this.model = (StupidPolyModelInstance<Model<T>>) model;
    }

    public <X extends Model<T>> void setModelAndUpdate(StupidPolyModelInstance<X> model, EntityDimensions dimensions, T state, Matrix4fStack stack) {
        this.hidden = false;
        this.model = (StupidPolyModelInstance<Model<T>>) model;
        this.updateElements(this.model, dimensions);
        this.update(state, stack);
    }


    public void setHidden(boolean hidden, EntityDimensions dimensions) {
        if (this.hidden == hidden) {
            return;
        }
        this.hidden = hidden;

        if (!hidden) {
            updateElements(this.model, dimensions);
        } else {
            removeAllElements();
        }
    }

    private void removeAllElements() {
        for (var old : this.elements.values()) {
            this.holder.removeElement(old);
        }
        this.elements.clear();
    }

    private <X extends Model<T>> void updateElements(StupidPolyModelInstance<X> model, EntityDimensions dimensions) {
        var oldElements = new IdentityHashMap<>(this.elements);
        this.elements.clear();

        for (var part : model.model().allParts()) {
            var stack = model.modelParts().apply(part);
            if (stack != null) {
                var element = oldElements.get(part);
                if (element == null) {
                    element = ItemDisplayElementUtil.createSimple(stack.get());
                    element.setDisplaySize(dimensions.width() * 2, dimensions.height() * 2);
                    element.setInterpolationDuration(0);
                    element.setTeleportDuration(3);
                    element.setViewRange(2);
                    element.setOffset(this.offset);
                } else {
                    element.setItem(stack.get());
                    oldElements.remove(part);
                }
                this.elements.put(part, element);
            }
        }
        for (var old : oldElements.values()) {
            this.holder.removeElement(old);
        }
    }

    public void update(T entity, Matrix4fStack mat) {
        mat.pushMatrix();

        if (entity instanceof LivingEntity livingEntity) {
            var hurt = livingEntity.hurtTime > 0 || livingEntity.deathTime > 0;
            if (this.hurt != hurt) {
                this.hurt = hurt;

                var map = hurt ? this.model.damagedModelParts() : this.model.modelParts();

                for (var entry : elements.entrySet()) {
                    entry.getValue().setItem(map.apply(entry.getKey()).get());
                }
            }
        }

        this.model.model().setupAnim(entity);
        this.model.model().render(mat, this::updateElement);
        mat.popMatrix();
    }

    private void updateElement(ModelPart part, Matrix4f matrix4f, boolean hidden) {
        var element = this.elements.get(part);
        if (element == null) {
            return;
        }

        if (hidden) {
            this.holder.removeElement(element);
        } else {
            element.setTransformation(matrix4f);
            if (this.interpolate) {
                element.setInterpolationDuration(1);
                element.startInterpolationIfDirty();
            } else {
                element.setInterpolationDuration(0);
            }
            this.holder.addElement(element);
        }
    }

    public void interpolate(boolean interpolate) {
        this.interpolate = interpolate;
    }
}
