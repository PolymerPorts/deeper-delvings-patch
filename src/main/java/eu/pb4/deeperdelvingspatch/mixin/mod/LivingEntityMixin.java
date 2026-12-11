package eu.pb4.deeperdelvingspatch.mixin.mod;


import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import eu.pb4.deeperdelvingspatch.impl.entity.ModelPolymerEntity;
import eu.pb4.polymer.core.api.entity.PolymerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
    public LivingEntityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isClientSide()Z", ordinal = 2))
    private boolean serverWorldIsJustAsGoodAsClientOne(boolean original) {
       return original || PolymerEntity.get(this) instanceof ModelPolymerEntity;
   }
}