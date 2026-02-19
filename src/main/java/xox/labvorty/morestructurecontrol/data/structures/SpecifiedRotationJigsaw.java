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
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import xox.labvorty.morestructurecontrol.data.placements.NonRotatedJigsawPlacement;
import xox.labvorty.morestructurecontrol.data.placements.SpecifiedRotationJigsawPlacement;
import xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureTypes;

import java.util.Optional;

public class SpecifiedRotationJigsaw extends Structure {
    public static final Codec<SpecifiedRotationJigsaw> CODEC = ExtraCodecs.validate(
            RecordCodecBuilder.<SpecifiedRotationJigsaw>mapCodec(instance ->
                    instance.group(SpecifiedRotationJigsaw.settingsCodec(instance),
                            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool),
                            ResourceLocation.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(structure -> structure.startJigsawName),
                            Codec.intRange(0, 30).fieldOf("size").forGetter(structure -> structure.maxDepth),
                            HeightProvider.CODEC.fieldOf("start_height").forGetter(structure -> structure.startHeight),
                            Codec.BOOL.fieldOf("use_expansion_hack").forGetter((structure) -> structure.useExpansionHack),
                            Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(structure -> structure.projectStartToHeightmap),
                            Codec.intRange(1, 128).fieldOf("max_distance_from_center").forGetter(structure -> structure.maxDistanceFromCenter),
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

    private static DataResult<SpecifiedRotationJigsaw> verifyRange(SpecifiedRotationJigsaw nonRotatedJigsaw) {
        byte b0;
        switch (nonRotatedJigsaw.terrainAdaptation()) {
            case NONE:
                b0 = 0;
                break;
            case BURY:
            case BEARD_THIN:
            case BEARD_BOX:
                b0 = 12;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        int i = b0;
        return nonRotatedJigsaw.maxDistanceFromCenter + i > 128 ? DataResult.error(() -> {
            return "Structure size including terrain adaptation must not exceed 128";
        }) : DataResult.success(nonRotatedJigsaw);
    }

    public SpecifiedRotationJigsaw(
            Structure.StructureSettings settings,
            Holder<StructureTemplatePool> templatePoolHolder,
            Optional<ResourceLocation> resourceLocationOptional,
            int maxDepth,
            HeightProvider heightProvider,
            boolean useExpansionHack,
            Optional<Heightmap.Types> projectStartToHeightmap,
            int maxDistanceFromCenter,
            RotationMode rotationMode
    ) {
        super(settings);
        this.startPool = templatePoolHolder;
        this.startJigsawName = resourceLocationOptional;
        this.maxDepth = maxDepth;
        this.startHeight = heightProvider;
        this.useExpansionHack = useExpansionHack;
        this.projectStartToHeightmap = projectStartToHeightmap;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
        this.rotationMode = rotationMode;
    }

    public SpecifiedRotationJigsaw(
            Structure.StructureSettings pSettings,
            Holder<StructureTemplatePool> pStartPool,
            int pMaxDepth,
            HeightProvider pStartHeight,
            boolean pUseExpansionHack,
            Heightmap.Types pProjectStartToHeightmap,
            RotationMode rotationMode
    ) {
        this(pSettings, pStartPool, Optional.empty(), pMaxDepth, pStartHeight, pUseExpansionHack, Optional.of(pProjectStartToHeightmap), 80, rotationMode);
    }

    public SpecifiedRotationJigsaw(
            Structure.StructureSettings pSettings,
            Holder<StructureTemplatePool> pStartPool,
            int pMaxDepth,
            HeightProvider pStartHeight,
            boolean pUseExpansionHack,
            RotationMode rotationMode
    ) {
        this(pSettings, pStartPool, Optional.empty(), pMaxDepth, pStartHeight, pUseExpansionHack, Optional.empty(), 80, rotationMode);
    }

    public Optional<Structure.GenerationStub> findGenerationPoint(
            Structure.GenerationContext pContext
    ) {
        ChunkPos chunkpos = pContext.chunkPos();
        int i = this.startHeight.sample(pContext.random(), new WorldGenerationContext(pContext.chunkGenerator(), pContext.heightAccessor()));
        BlockPos blockpos = new BlockPos(chunkpos.getMinBlockX(), i, chunkpos.getMinBlockZ());

        System.out.println(rotationMode);

        return SpecifiedRotationJigsawPlacement.addPieces(
                pContext,
                this.startPool,
                this.startJigsawName,
                this.maxDepth,
                blockpos,
                this.useExpansionHack,
                this.projectStartToHeightmap,
                this.maxDistanceFromCenter,
                this.rotationMode
        );
    }

    public StructureType<?> type() {
        return MoreStructureControlStructureTypes.SPECIFIED_ROTATION_JIGSAW.get();
    }

    public RotationMode getRotationMode() {
        return rotationMode;
    }

    public enum RotationMode implements StringRepresentable {
        NONE("none"),
        RANDOM("random"),
        RANDOM_90("random_90"),
        RANDOM_180("random_180"),
        CC_90("cc_90"),
        C_90("c_90"),
        C_180("c_180");

        private final String name;

        RotationMode(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public static final Codec<RotationMode> CODEC = StringRepresentable.fromEnum(RotationMode::values);
    }
}
