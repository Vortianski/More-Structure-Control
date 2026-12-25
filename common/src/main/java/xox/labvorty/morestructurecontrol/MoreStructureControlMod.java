package xox.labvorty.morestructurecontrol;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import xox.labvorty.morestructurecontrol.data.processors.BuiltinRules;

public final class MoreStructureControlMod {
    public static final String MOD_ID = "morestructurecontrol";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void init() {
        BuiltinRules.register();
    }
}
