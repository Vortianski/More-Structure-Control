package xox.labvorty.morestructurecontrol.forge;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import xox.labvorty.morestructurecontrol.MoreStructureControlMod;
import xox.labvorty.morestructurecontrol.forge.init.MoreStructureControlStructureProcessors;
import xox.labvorty.morestructurecontrol.forge.init.MoreStructureControlStructureTypes;

@Mod(MoreStructureControlMod.MOD_ID)
public final class MoreStructureControlModForge {
    public MoreStructureControlModForge() {
        MoreStructureControlMod.init();
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        MoreStructureControlStructureTypes.register(modEventBus);
        MoreStructureControlStructureProcessors.register(modEventBus);
    }
}
