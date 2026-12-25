package xox.labvorty.morestructurecontrol.init;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import xox.labvorty.morestructurecontrol.data.processors.AdvancedRuleProcessor;
import xox.labvorty.morestructurecontrol.data.processors.PaletteProcessor;
import xox.labvorty.morestructurecontrol.data.processors.ReferenceProcessor;

import java.util.function.Supplier;

public class MoreStructureControlStructureProcessors {
    public static Supplier<StructureProcessorType<PaletteProcessor>> PALETTE;
    public static Supplier<StructureProcessorType<AdvancedRuleProcessor>> ADVANCED_RULE;
    public static Supplier<StructureProcessorType<ReferenceProcessor>> REFERENCE;
}
