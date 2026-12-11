package eu.pb4.deeperdelvingspatch.mixin.mod;

import eu.pb4.polymer.core.api.block.PolymerBlockUtils;
import me.pajic.deeper_delvings.block.ModBlockEntities;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.BiConsumer;

@Mixin(ModBlockEntities.class)
public class ModBlockEntitiesMixin {
    @ModifyVariable(method = "register", at = @At("HEAD"), argsOnly = true, name = "registrar")
    private static BiConsumer<ResourceKey<BlockEntityType<?>>, BlockEntityType<?>> polymerify(BiConsumer<ResourceKey<BlockEntityType<?>>, BlockEntityType<?>> registrar) {
        return (key, item) -> {
            PolymerBlockUtils.registerBlockEntity(item);
            registrar.accept(key, item);
        };
    }
}
