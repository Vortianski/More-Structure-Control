package xox.labvorty.morestructurecontrol.data.processors;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureProcessors;

import java.util.List;

public class ReferenceProcessor extends StructureProcessor {
    public static final Codec<ReferenceProcessor> CODEC = StructureProcessorType.LIST_CODEC.fieldOf("processors").xmap(ReferenceProcessor::new, processor -> processor.processors).codec();
    private final Holder<StructureProcessorList> processors;

    public ReferenceProcessor(Holder<StructureProcessorList> processors) {
        this.processors = processors;
    }

    @Override
    public StructureBlockInfo processBlock(LevelReader level, BlockPos origin, BlockPos pivot, StructureBlockInfo original, StructureBlockInfo current, StructurePlaceSettings settings) {
        for (StructureProcessor processor : this.processors.value().list()) {
            if (current == null) { return null; }
            current = processor.processBlock(level, origin, pivot, original, current, settings);
        }
        return current;
    }

    @Override
    public List<StructureBlockInfo> finalizeProcessing(ServerLevelAccessor level, BlockPos origin, BlockPos pivot, List<StructureBlockInfo> original, List<StructureBlockInfo> processed, StructurePlaceSettings settings) {
        for (StructureProcessor processor : this.processors.value().list()) {
            processed = processor.finalizeProcessing(level, origin, pivot, original, processed, settings);
        }
        return processed;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return MoreStructureControlStructureProcessors.REFERENCE.get();
    }
}
