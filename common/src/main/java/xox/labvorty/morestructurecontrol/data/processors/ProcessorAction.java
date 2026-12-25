package xox.labvorty.morestructurecontrol.data.processors;

import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.jetbrains.annotations.Nullable;

public interface ProcessorAction {
    ProcessorCodecs<ProcessorAction> TYPES = new ProcessorCodecs<>(ProcessorAction::type);
    Codec<ProcessorAction> CODEC = TYPES.codec();

    ResourceLocation type();

    @Nullable
    StructureBlockInfo apply(ProcessorContext context);
}
