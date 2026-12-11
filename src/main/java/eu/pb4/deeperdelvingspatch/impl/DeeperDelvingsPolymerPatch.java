package eu.pb4.deeperdelvingspatch.impl;

import eu.pb4.deeperdelvingspatch.impl.res.ResourcePackGenerator;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import eu.pb4.polymer.resourcepack.extras.api.ResourcePackExtras;
import eu.pb4.polymer.resourcepack.extras.api.format.item.ItemAsset;
import eu.pb4.polymer.resourcepack.extras.api.format.item.model.BasicItemModel;
import eu.pb4.polymer.resourcepack.extras.api.format.item.tint.DyeTintSource;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class DeeperDelvingsPolymerPatch implements ModInitializer {
    public static final String MOD_ID = "deeper-delvings-polymer-patch";
    public static final int FAKE_TRACKER_INDEX = -474654;
    public static final Logger LOGGER = LoggerFactory.getLogger("deeper-delvings-polymer-patch");

    @Override
    public void onInitialize() {
        //MixinEnvironment.getCurrentEnvironment().audit();

        PolymerResourcePackUtils.addModAssets("deeper_delvings");
        PolymerResourcePackUtils.addModAssets(MOD_ID);
        ResourcePackExtras.forDefault().addBridgedModelsFolder(
                Identifier.fromNamespaceAndPath("deeper_delvings", "block"),
                Identifier.fromNamespaceAndPath("deeper-delvings-patch", "block")
        );
        ResourcePackExtras.forDefault().addBridgedModelsFolder(Identifier.fromNamespaceAndPath("deeper_delvings", "entity"), (id, b) -> {
            return new ItemAsset(new BasicItemModel(id, List.of(new DyeTintSource(-1))), new ItemAsset.Properties(true, true));
        });

        ResourcePackGenerator.setup();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("deeper-delvings-patch", path);
    }
}