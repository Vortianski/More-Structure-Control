package xox.labvorty.morestructurecontrol.data.structures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasBinding;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.morestructurecontrol.data.placement.MoreStructureControlJigsawPlacement;
import xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureTypes;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class WeightedRotationJigsaw extends Structure {
    public static final MapCodec<WeightedRotationJigsaw> CODEC =
            RecordCodecBuilder.<WeightedRotationJigsaw>mapCodec(instance ->
                    instance.group(
                            settingsCodec(instance),
                            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool),
                            ResourceLocation.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(structure -> structure.startJigsawName),
                            Codec.intRange(0, 30).fieldOf("size").forGetter(structure -> structure.maxDepth),
                            HeightProvider.CODEC.fieldOf("start_height").forGetter(structure -> structure.startHeight),
                            Codec.BOOL.fieldOf("use_expansion_hack").forGetter(structure -> structure.useExpansionHack),
                            Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(structure -> structure.projectStartToHeightmap),
                            Codec.intRange(1, 512).fieldOf("max_distance_from_center").forGetter(structure -> structure.maxDistanceFromCenter),
                            Codec.unboundedMap(Rotation.CODEC, Codec.intRange(0, Integer.MAX_VALUE))
                                    .fieldOf("rotations").forGetter(structure -> structure.rotations),
                            PoolAliasBinding.CODEC.listOf().optionalFieldOf("pool_aliases", List.of()).forGetter(structure -> structure.poolAliases),
                            DimensionPadding.CODEC.optionalFieldOf("dimension_padding", DimensionPadding.ZERO).forGetter(structure -> structure.dimensionPadding),
                            LiquidSettings.CODEC.optionalFieldOf("liquid_settings", LiquidSettings.APPLY_WATERLOGGING).forGetter(structure -> structure.liquidSettings)
                    ).apply(instance, WeightedRotationJigsaw::new)).validate(WeightedRotationJigsaw::verifySettings);

    private final List<PoolAliasBinding> poolAliases;
    private final DimensionPadding dimensionPadding;
    private final LiquidSettings liquidSettings;
    private final Holder<StructureTemplatePool> startPool;
    private final Optional<ResourceLocation> startJigsawName;
    private final int maxDepth;
    private final HeightProvider startHeight;
    private final boolean useExpansionHack;
    private final Optional<Heightmap.Types> projectStartToHeightmap;
    private final int maxDistanceFromCenter;
    private final Map<Rotation, Integer> rotations;

    public WeightedRotationJigsaw(
            StructureSettings settings,
            Holder<StructureTemplatePool> startPool,
            Optional<ResourceLocation> startJigsawName,
            int maxDepth,
            HeightProvider startHeight,
            boolean useExpansionHack,
            Optional<Heightmap.Types> projectStartToHeightmap,
            int maxDistanceFromCenter,
            Map<Rotation, Integer> rotations
    ) {
        this(settings, startPool, startJigsawName, maxDepth, startHeight, useExpansionHack, projectStartToHeightmap, maxDistanceFromCenter, rotations, List.of(), DimensionPadding.ZERO, LiquidSettings.APPLY_WATERLOGGING);
    }

    public WeightedRotationJigsaw(
            StructureSettings settings,
            Holder<StructureTemplatePool> startPool,
            Optional<ResourceLocation> startJigsawName,
            int maxDepth,
            HeightProvider startHeight,
            boolean useExpansionHack,
            Optional<Heightmap.Types> projectStartToHeightmap,
            int maxDistanceFromCenter,
            Map<Rotation, Integer> rotations,
            List<PoolAliasBinding> poolAliases,
            DimensionPadding dimensionPadding,
            LiquidSettings liquidSettings
    ) {
        super(settings);
        this.poolAliases = List.copyOf(poolAliases);
        this.dimensionPadding = dimensionPadding;
        this.liquidSettings = liquidSettings;

        this.startPool = startPool;
        this.startJigsawName = startJigsawName;
        this.maxDepth = maxDepth;
        this.startHeight = startHeight;
        this.useExpansionHack = useExpansionHack;
        this.projectStartToHeightmap = projectStartToHeightmap;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
        this.rotations = Map.copyOf(rotations);
    }

    private static DataResult<WeightedRotationJigsaw> verifySettings(
            WeightedRotationJigsaw structure
    ) {
        int terrainAdaptationSize = switch (structure.terrainAdaptation()) {
            case NONE -> 0;
            case BURY, BEARD_THIN, BEARD_BOX, ENCAPSULATE -> 12;
        };

        if (structure.maxDistanceFromCenter + terrainAdaptationSize > 512) {
            return DataResult.error(() -> "Structure size including terrain adaptation must not exceed 512");
        }

        long totalWeight = structure.rotations.values()
                .stream()
                .mapToLong(Integer::longValue)
                .sum();

        if (totalWeight <= 0) {
            return DataResult.error(() -> "At least one rotation must have a positive weight");
        }

        if (totalWeight > Integer.MAX_VALUE) {
            return DataResult.error(() -> "Total rotation weight must not exceed " + Integer.MAX_VALUE);
        }

        return DataResult.success(structure);
    }

    private Rotation getRandomRotation(WorldgenRandom random) {
        int totalWeight = this.rotations.values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();

        int selectedWeight = random.nextInt(totalWeight);

        for (Rotation rotation : Rotation.values()) {
            selectedWeight -= this.rotations.getOrDefault(rotation, 0);

            if (selectedWeight < 0) {
                return rotation;
            }
        }

        throw new IllegalStateException("Failed to select a weighted rotation");
    }

    @Override
    public @NotNull Optional<GenerationStub> findGenerationPoint(
            GenerationContext context
    ) {
        ChunkPos chunkPos = context.chunkPos();

        int height = this.startHeight.sample(
                context.random(),
                new WorldGenerationContext(
                        context.chunkGenerator(),
                        context.heightAccessor()
                )
        );

        BlockPos startPos = new BlockPos(
                chunkPos.getMinBlockX(),
                height,
                chunkPos.getMinBlockZ()
        );

        return MoreStructureControlJigsawPlacement.addPieces(
                context,
                this.startPool,
                this.startJigsawName,
                this.maxDepth,
                startPos,
                this.useExpansionHack,
                this.projectStartToHeightmap,
                this.maxDistanceFromCenter,
                PoolAliasLookup.create(this.poolAliases, startPos, context.seed()),
                this.dimensionPadding,
                this.liquidSettings,
                new MoreStructureControlJigsawPlacement.RotationProvider() {
                    @Override
                    public Rotation getRotation(WorldgenRandom worldgenRandom) {
                        return WeightedRotationJigsaw.this.getRandomRotation(worldgenRandom);
                    }
                }
        );
    }

    @Override
    public @NotNull StructureType<?> type() {
        return MoreStructureControlStructureTypes.WEIGHTED_ROTATION_JIGSAW.get();
    }

}