package xox.labvorty.morestructurecontrol.fabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import xox.labvorty.morestructurecontrol.MoreStructureControlMod;
import xox.labvorty.morestructurecontrol.data.processors.AdvancedRuleProcessor;
import xox.labvorty.morestructurecontrol.data.processors.PaletteProcessor;
import xox.labvorty.morestructurecontrol.data.processors.ReferenceProcessor;

public class MoreStructureControlStructureProcessors {
    private static final StructureProcessorType<PaletteProcessor> PALETTE = register(
            "palette",
            () -> PaletteProcessor.CODEC
    );
    private static final StructureProcessorType<AdvancedRuleProcessor> ADVANCED_RULE = register(
            "advanced_rule",
            () -> AdvancedRuleProcessor.CODEC
    );
    private static final StructureProcessorType<ReferenceProcessor> REFERENCE = register(
            "reference",
            () -> ReferenceProcessor.CODEC
    );

    private static <T extends StructureProcessorType<?>> T register(String name, T processor) {
        return Registry.register(
                BuiltInRegistries.STRUCTURE_PROCESSOR,
                ResourceLocation.fromNamespaceAndPath(MoreStructureControlMod.MOD_ID, name),
                processor
        );
    }

    public static void register() {
        xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureProcessors.PALETTE = () -> PALETTE;
        xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureProcessors.ADVANCED_RULE = () -> ADVANCED_RULE;
        xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureProcessors.REFERENCE = () -> REFERENCE;
    }
}
