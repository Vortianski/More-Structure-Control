package xox.labvorty.morestructurecontrol.forge.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import xox.labvorty.morestructurecontrol.MoreStructureControlMod;
import xox.labvorty.morestructurecontrol.data.processors.AdvancedRuleProcessor;
import xox.labvorty.morestructurecontrol.data.processors.PaletteProcessor;
import xox.labvorty.morestructurecontrol.data.processors.ReferenceProcessor;

public class MoreStructureControlStructureProcessors {
    private static final DeferredRegister<StructureProcessorType<?>> STRUCTURE_PROCESSOR = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, MoreStructureControlMod.MOD_ID);
    private static final RegistryObject<StructureProcessorType<PaletteProcessor>> PALETTE = STRUCTURE_PROCESSOR.register(
            "palette",
            () -> () -> PaletteProcessor.CODEC
    );
    private static final RegistryObject<StructureProcessorType<AdvancedRuleProcessor>> ADVANCED_RULE = STRUCTURE_PROCESSOR.register(
            "advanced_rule",
            () -> () -> AdvancedRuleProcessor.CODEC
    );
    private static final RegistryObject<StructureProcessorType<ReferenceProcessor>> REFERENCE = STRUCTURE_PROCESSOR.register(
            "reference",
            () -> () -> ReferenceProcessor.CODEC
    );

    public static void register(IEventBus eventBus) {
        STRUCTURE_PROCESSOR.register(eventBus);
        xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureProcessors.PALETTE = PALETTE;
        xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureProcessors.ADVANCED_RULE = ADVANCED_RULE;
        xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureProcessors.REFERENCE = REFERENCE;
    }
}
