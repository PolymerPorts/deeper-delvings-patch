package eu.pb4.deeperdelvingspatch.mixin.mod;

import eu.pb4.deeperdelvingspatch.impl.item.PolyBaseItem;
import eu.pb4.polymer.core.api.item.PolymerItem;
import me.pajic.deeper_delvings.item.ModItems;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.BiConsumer;

@Mixin(ModItems.class)
public class ModItemsMixin {
    @ModifyVariable(method = "register", at = @At("HEAD"), argsOnly = true, name = "registrar")
    private static BiConsumer<ResourceKey<Item>, Item> polymerify(BiConsumer<ResourceKey<Item>, Item> registrar) {
        return (key, item) -> {
            PolymerItem.registerOverlay(item, new PolyBaseItem(item));
            registrar.accept(key, item);
        };
    }
}
