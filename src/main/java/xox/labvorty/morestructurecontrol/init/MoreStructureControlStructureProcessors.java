package xox.labvorty.morestructurecontrol.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraftforge.registries.DeferredRegister;
import xox.labvorty.morestructurecontrol.MoreStructureControl;

public class MoreStructureControlStructureProcessors {
    public static final DeferredRegister<StructureProcessorType<?>> STRUCTURE_PROCESSORS = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, MoreStructureControl.MOD_ID);

}
