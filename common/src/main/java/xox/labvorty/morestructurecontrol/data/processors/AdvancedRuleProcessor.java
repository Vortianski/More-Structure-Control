package xox.labvorty.morestructurecontrol.data.processors;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureProcessors;

import java.util.List;

public class AdvancedRuleProcessor extends StructureProcessor {
    public static final MapCodec<AdvancedRuleProcessor> CODEC = Rule.CODEC.listOf().fieldOf("rules").xmap(AdvancedRuleProcessor::new, processor -> processor.rules);
    private final List<Rule> rules;

    public AdvancedRuleProcessor(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    @Override
    public StructureBlockInfo processBlock(LevelReader level, BlockPos origin, BlockPos pivot, StructureBlockInfo original, StructureBlockInfo current, StructurePlaceSettings settings) {
        ProcessorContext context = new ProcessorContext(level, origin, pivot, original, current, settings);
        for (Rule rule : this.rules) {
            if (rule.conditions().stream().allMatch(condition -> condition.test(context))) {
                return rule.action().apply(context);
            }
        }
        return current;
    }

    @Override
    protected @NotNull StructureProcessorType<?> getType() {
        return MoreStructureControlStructureProcessors.ADVANCED_RULE.get();
    }

    public record Rule(List<ProcessorCondition> conditions, ProcessorAction action) {
        public static final Codec<Rule> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ProcessorCondition.CODEC.listOf().fieldOf("conditions").forGetter(Rule::conditions),
                ProcessorAction.CODEC.fieldOf("action").forGetter(Rule::action)
        ).apply(instance, Rule::new));
    }
}
