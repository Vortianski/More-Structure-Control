package xox.labvorty.morestructurecontrol.data.structures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.morestructurecontrol.data.placement.MoreStructureControlJigsawPlacement;
import xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureTypes;

import java.util.Optional;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class SpecifiedRotationJigsaw extends Structure {
    public static final Codec<SpecifiedRotationJigsaw> CODEC = ExtraCodecs.validate(
            RecordCodecBuilder.<SpecifiedRotationJigsaw>mapCodec(instance ->
                    instance.group(
                            SpecifiedRotationJigsaw.settingsCodec(instance),
                            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool),
                            ResourceLocation.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(structure -> structure.startJigsawName),
                            Codec.intRange(0, 30).fieldOf("size").forGetter(structure -> structure.maxDepth),
                            HeightProvider.CODEC.fieldOf("start_height").forGetter(structure -> structure.startHeight),
                            Codec.BOOL.fieldOf("use_expansion_hack").forGetter(structure -> structure.useExpansionHack),
                            Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(structure -> structure.projectStartToHeightmap),
                            Codec.intRange(1, 512).fieldOf("max_distance_from_center").forGetter(structure -> structure.maxDistanceFromCenter),
                            RotationMode.CODEC.optionalFieldOf("rotation_mode", RotationMode.RANDOM).forGetter(structure -> structure.rotationMode)
                    ).apply(instance, SpecifiedRotationJigsaw::new)),
            SpecifiedRotationJigsaw::verifyRange
    ).codec();

    private final Holder<StructureTemplatePool> startPool;
    private final Optional<ResourceLocation> startJigsawName;
    private final int maxDepth;
    private final HeightProvider startHeight;
    private final boolean useExpansionHack;
    private final Optional<Heightmap.Types> projectStartToHeightmap;
    private final int maxDistanceFromCenter;
    private final RotationMode rotationMode;

    public SpecifiedRotationJigsaw(
            StructureSettings settings,
            Holder<StructureTemplatePool> startPool,
            Optional<ResourceLocation> startJigsawName,
            int maxDepth,
            HeightProvider startHeight,
            boolean useExpansionHack,
            Optional<Heightmap.Types> projectStartToHeightmap,
            int maxDistanceFromCenter,
            RotationMode rotationMode
    ) {
        super(settings);

        this.startPool = startPool;
        this.startJigsawName = startJigsawName;
        this.maxDepth = maxDepth;
        this.startHeight = startHeight;
        this.useExpansionHack = useExpansionHack;
        this.projectStartToHeightmap = projectStartToHeightmap;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
        this.rotationMode = rotationMode;
    }

    public SpecifiedRotationJigsaw(
            StructureSettings settings,
            Holder<StructureTemplatePool> startPool,
            int maxDepth,
            HeightProvider startHeight,
            boolean useExpansionHack,
            Heightmap.Types projectStartToHeightmap,
            RotationMode rotationMode
    ) {
        this(
                settings,
                startPool,
                Optional.empty(),
                maxDepth,
                startHeight,
                useExpansionHack,
                Optional.of(projectStartToHeightmap),
                80,
                rotationMode
        );
    }

    public SpecifiedRotationJigsaw(
            StructureSettings settings,
            Holder<StructureTemplatePool> startPool,
            int maxDepth,
            HeightProvider startHeight,
            boolean useExpansionHack,
            RotationMode rotationMode
    ) {
        this(
                settings,
                startPool,
                Optional.empty(),
                maxDepth,
                startHeight,
                useExpansionHack,
                Optional.empty(),
                80,
                rotationMode
        );
    }

    private static DataResult<SpecifiedRotationJigsaw> verifyRange(
            SpecifiedRotationJigsaw structure
    ) {
        int terrainAdaptationSize = switch (structure.terrainAdaptation()) {
            case NONE -> 0;
            case BURY, BEARD_THIN, BEARD_BOX -> 12;
        };

        if (structure.maxDistanceFromCenter + terrainAdaptationSize > 512) {
            return DataResult.error(() -> "Structure size including terrain adaptation must not exceed 512");
        }

        return DataResult.success(structure);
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
                new MoreStructureControlJigsawPlacement.RotationProvider() {
                    @Override
                    public Rotation getRotation(WorldgenRandom worldgenRandom) {
                        return rotationMode.getRotation(worldgenRandom);
                    }
                }
        );
    }

    @Override
    public @NotNull StructureType<?> type() {
        return MoreStructureControlStructureTypes.SPECIFIED_ROTATION_JIGSAW.get();
    }

    public RotationMode getRotationMode() {
        return this.rotationMode;
    }

    public enum RotationMode implements StringRepresentable {
        NONE("none"),
        RANDOM("random"),
        RANDOM_90("random_90"),
        RANDOM_180("random_180"),
        CC_90("cc_90"),
        C_90("c_90"),
        C_180("c_180");

        public static final Codec<RotationMode> CODEC = StringRepresentable.fromEnum(RotationMode::values);
        private final String name;

        RotationMode(String name) {
            this.name = name;
        }

        public Rotation getRotation(RandomSource random) {
            return switch (this) {
                case NONE -> Rotation.NONE;
                case RANDOM -> Rotation.getRandom(random);
                case RANDOM_90 -> random.nextBoolean()
                        ? Rotation.CLOCKWISE_90
                        : Rotation.COUNTERCLOCKWISE_90;
                case RANDOM_180 -> random.nextBoolean()
                        ? Rotation.NONE
                        : Rotation.CLOCKWISE_180;
                case CC_90 -> Rotation.COUNTERCLOCKWISE_90;
                case C_90 -> Rotation.CLOCKWISE_90;
                case C_180 -> Rotation.CLOCKWISE_180;
            };
        }

        @Override
        public @NotNull String getSerializedName() {
            return this.name;
        }
    }
}