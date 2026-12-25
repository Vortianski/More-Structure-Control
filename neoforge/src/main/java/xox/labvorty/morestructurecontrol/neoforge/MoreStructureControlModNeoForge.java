package xox.labvorty.morestructurecontrol.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import xox.labvorty.morestructurecontrol.MoreStructureControlMod;
import xox.labvorty.morestructurecontrol.neoforge.init.MoreStructureControlStructureProcessors;
import xox.labvorty.morestructurecontrol.neoforge.init.MoreStructureControlStructureTypes;

@Mod(MoreStructureControlMod.MOD_ID)
public final class MoreStructureControlModNeoForge {
    public MoreStructureControlModNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        MoreStructureControlMod.init();
        MoreStructureControlStructureTypes.register(modEventBus);
        MoreStructureControlStructureProcessors.register(modEventBus);
    }
}
