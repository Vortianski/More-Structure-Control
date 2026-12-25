package xox.labvorty.morestructurecontrol.fabric;

import net.fabricmc.api.ModInitializer;
import xox.labvorty.morestructurecontrol.MoreStructureControlMod;
import xox.labvorty.morestructurecontrol.fabric.init.MoreStructureControlStructureProcessors;
import xox.labvorty.morestructurecontrol.fabric.init.MoreStructureControlStructureTypes;

public final class MoreStructureControlModFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        MoreStructureControlMod.init();
        MoreStructureControlStructureTypes.register();
        MoreStructureControlStructureProcessors.register();
    }
}
