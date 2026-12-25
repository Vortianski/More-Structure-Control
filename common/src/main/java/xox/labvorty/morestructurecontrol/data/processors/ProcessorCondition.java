package xox.labvorty.morestructurecontrol.data.processors;

import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;

public interface ProcessorCondition {
    ProcessorCodecs<ProcessorCondition> TYPES = new ProcessorCodecs<>(ProcessorCondition::type);
    Codec<ProcessorCondition> CODEC = TYPES.codec();

    ResourceLocation type();

    boolean test(ProcessorContext context);
}
