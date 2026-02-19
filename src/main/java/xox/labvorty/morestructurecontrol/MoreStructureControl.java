package xox.labvorty.morestructurecontrol;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import xox.labvorty.morestructurecontrol.init.*;

@Mod(MoreStructureControl.MOD_ID)
public class MoreStructureControl {
    public static final String MOD_ID = "morestructurecontrol";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MoreStructureControl() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        MoreStructureControlStructureTypes.STRUCTURE_TYPES.register(modEventBus);
        MoreStructureControlStructureProcessors.STRUCTURE_PROCESSORS.register(modEventBus);
    }
}