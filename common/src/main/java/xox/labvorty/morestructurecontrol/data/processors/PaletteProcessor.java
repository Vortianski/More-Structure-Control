package xox.labvorty.morestructurecontrol.data.processors;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureProcessors;

import java.util.List;
import java.util.Map;

public class PaletteProcessor extends StructureProcessor {
    public static final Codec<PaletteProcessor> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Palette.CODEC.listOf()
                    .flatXmap(PaletteProcessor::validatePalettes, PaletteProcessor::validatePalettes)
                    .fieldOf("palettes")
                    .forGetter(processor -> processor.palettes),
            RandomScope.CODEC.optionalFieldOf("random_mode", RandomScope.PIECE)
                    .forGetter(processor -> processor.scope),
            Codec.LONG.optionalFieldOf("salt", 0L)
                    .forGetter(processor -> processor.salt),
            Codec.BOOL.optionalFieldOf("preserve_properties", true)
                    .forGetter(processor -> processor.preserveProperties)
    ).apply(instance, PaletteProcessor::new));

    private final List<Palette> palettes;
    private final RandomScope scope;
    private final long salt;
    private final boolean preserveProperties;

    public PaletteProcessor(List<Palette> palettes, RandomScope scope, long salt, boolean preserveProperties) {
        this.palettes = List.copyOf(palettes);
        this.scope = scope;
        this.salt = salt;
        this.preserveProperties = preserveProperties;
    }

    private static DataResult<List<Palette>> validatePalettes(List<Palette> palettes) {
        long totalWeight = palettes.stream()
                .mapToLong(Palette::weight)
                .sum();

        if (palettes.isEmpty()) {
            return DataResult.error(() -> "At least one palette must be specified");
        }

        if (totalWeight <= 0 || totalWeight > Integer.MAX_VALUE) {
            return DataResult.error(() -> "Invalid total palette weight: " + totalWeight);
        }

        return DataResult.success(palettes);
    }

    @Override
    public StructureBlockInfo processBlock(LevelReader level, BlockPos origin, BlockPos pivot, StructureBlockInfo original, StructureBlockInfo current, StructurePlaceSettings settings) {
        ProcessorContext context = new ProcessorContext(level, origin, pivot, original, current, settings);
        int total = this.palettes.stream().mapToInt(Palette::weight).sum();
        int selected = context.random(this.scope, this.salt).nextInt(total);
        for (Palette palette : this.palettes) {
            selected -= palette.weight();
            if (selected < 0) {
                Block replacement = palette.replacements().get(current.state().getBlock());
                return replacement == null ? current : BlockStates.replace(current, replacement, this.preserveProperties);
            }
        }
        return current;
    }

    @Override
    protected @NotNull StructureProcessorType<?> getType() {
        return MoreStructureControlStructureProcessors.PALETTE.get();
    }

    public record Palette(int weight, Map<Block, Block> replacements) {
        public static final Codec<Palette> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.intRange(1, Integer.MAX_VALUE).fieldOf("weight").forGetter(Palette::weight),
                Codec.unboundedMap(BuiltInRegistries.BLOCK.byNameCodec(), BuiltInRegistries.BLOCK.byNameCodec()).fieldOf("replacements").forGetter(Palette::replacements)
        ).apply(instance, Palette::new));
    }
}
