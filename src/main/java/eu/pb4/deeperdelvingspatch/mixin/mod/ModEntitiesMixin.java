package eu.pb4.deeperdelvingspatch.mixin.mod;

import eu.pb4.deeperdelvingspatch.impl.entity.ModelPolymerEntity;
import eu.pb4.deeperdelvingspatch.impl.entity.MinecartPolymerEntity;
import eu.pb4.polymer.core.api.entity.PolymerEntityUtils;
import me.pajic.deeper_delvings.entity.ModEntities;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.BiConsumer;

@Mixin(ModEntities.class)
public class ModEntitiesMixin {
    @ModifyVariable(method = "register", at = @At("HEAD"), argsOnly = true, name = "registrar")
    private static BiConsumer<ResourceKey<EntityType<?>>, EntityType<?>> polymerify(BiConsumer<ResourceKey<EntityType<?>>, EntityType<?>> registrar) {
        return (key, item) -> {
            PolymerEntityUtils.registerOverlay(item, x -> x instanceof AbstractMinecart minecart
                    ? new MinecartPolymerEntity(minecart)
                    : new ModelPolymerEntity((LivingEntity) x));
            registrar.accept(key, item);
        };
    }
}
