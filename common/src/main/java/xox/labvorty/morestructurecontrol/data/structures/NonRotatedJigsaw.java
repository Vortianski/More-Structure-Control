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
import java.util.Optional;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class NonRotatedJigsaw extends Structure {
    public static final MapCodec<NonRotatedJigsaw> CODEC =
            RecordCodecBuilder.<NonRotatedJigsaw>mapCodec(instance ->
                    instance.group(NonRotatedJigsaw.settingsCodec(instance),
                            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool),
                            ResourceLocation.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(structure -> structure.startJigsawName),
                            Codec.intRange(0, 30).fieldOf("size").forGetter(structure -> structure.maxDepth),
                            HeightProvider.CODEC.fieldOf("start_height").forGetter(structure -> structure.startHeight),
                            Codec.BOOL.fieldOf("use_expansion_hack").forGetter((structure) -> structure.useExpansionHack),
                            Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(structure -> structure.projectStartToHeightmap),
                            Codec.intRange(1, 512).fieldOf("max_distance_from_center").forGetter(structure -> structure.maxDistanceFromCenter),
                            PoolAliasBinding.CODEC.listOf().optionalFieldOf("pool_aliases", List.of()).forGetter(structure -> structure.poolAliases),
                            DimensionPadding.CODEC.optionalFieldOf("dimension_padding", DimensionPadding.ZERO).forGetter(structure -> structure.dimensionPadding),
                            LiquidSettings.CODEC.optionalFieldOf("liquid_settings", LiquidSettings.APPLY_WATERLOGGING).forGetter(structure -> structure.liquidSettings)
                    ).apply(instance, NonRotatedJigsaw::new)).validate(NonRotatedJigsaw::verifyRange);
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

    private static DataResult<NonRotatedJigsaw> verifyRange(NonRotatedJigsaw nonRotatedJigsaw) {
        byte b0;
        switch (nonRotatedJigsaw.terrainAdaptation()) {
            case NONE:
                b0 = 0;
                break;
            case BURY:
            case BEARD_THIN:
            case BEARD_BOX:
            case ENCAPSULATE:
                b0 = 12;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        int i = b0;
        return nonRotatedJigsaw.maxDistanceFromCenter + i > 512 ? DataResult.error(() -> {
            return "Structure size including terrain adaptation must not exceed 512";
        }) : DataResult.success(nonRotatedJigsaw);
    }

    public NonRotatedJigsaw(
            StructureSettings settings,
            Holder<StructureTemplatePool> templatePoolHolder,
            Optional<ResourceLocation> resourceLocationOptional,
            int maxDepth,
            HeightProvider heightProvider,
            boolean useExpansionHack,
            Optional<Heightmap.Types> projectStartToHeightmap,
            int maxDistanceFromCenter
    ) {
        this(settings, templatePoolHolder, resourceLocationOptional, maxDepth, heightProvider, useExpansionHack, projectStartToHeightmap, maxDistanceFromCenter, List.of(), DimensionPadding.ZERO, LiquidSettings.APPLY_WATERLOGGING);
    }

    public NonRotatedJigsaw(
            StructureSettings settings,
            Holder<StructureTemplatePool> templatePoolHolder,
            Optional<ResourceLocation> resourceLocationOptional,
            int maxDepth,
            HeightProvider heightProvider,
            boolean useExpansionHack,
            Optional<Heightmap.Types> projectStartToHeightmap,
            int maxDistanceFromCenter,
            List<PoolAliasBinding> poolAliases,
            DimensionPadding dimensionPadding,
            LiquidSettings liquidSettings
    ) {
        super(settings);
        this.poolAliases = List.copyOf(poolAliases);
        this.dimensionPadding = dimensionPadding;
        this.liquidSettings = liquidSettings;
        this.startPool = templatePoolHolder;
        this.startJigsawName = resourceLocationOptional;
        this.maxDepth = maxDepth;
        this.startHeight = heightProvider;
        this.useExpansionHack = useExpansionHack;
        this.projectStartToHeightmap = projectStartToHeightmap;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
    }

    public NonRotatedJigsaw(
            StructureSettings pSettings,
            Holder<StructureTemplatePool> pStartPool,
            int pMaxDepth,
            HeightProvider pStartHeight,
            boolean pUseExpansionHack,
            Heightmap.Types pProjectStartToHeightmap
    ) {
        this(pSettings, pStartPool, Optional.empty(), pMaxDepth, pStartHeight, pUseExpansionHack, Optional.of(pProjectStartToHeightmap), 80);
    }

    public NonRotatedJigsaw(
            StructureSettings pSettings,
            Holder<StructureTemplatePool> pStartPool,
            int pMaxDepth,
            HeightProvider pStartHeight,
            boolean pUseExpansionHack
    ) {
        this(pSettings, pStartPool, Optional.empty(), pMaxDepth, pStartHeight, pUseExpansionHack, Optional.empty(), 80);
    }

    public @NotNull Optional<GenerationStub> findGenerationPoint(
            GenerationContext pContext
    ) {
        ChunkPos chunkpos = pContext.chunkPos();
        int i = this.startHeight.sample(pContext.random(), new WorldGenerationContext(pContext.chunkGenerator(), pContext.heightAccessor()));
        BlockPos blockpos = new BlockPos(chunkpos.getMinBlockX(), i, chunkpos.getMinBlockZ());

        return MoreStructureControlJigsawPlacement.addPieces(
                pContext,
                this.startPool,
                this.startJigsawName,
                this.maxDepth,
                blockpos,
                this.useExpansionHack,
                this.projectStartToHeightmap,
                this.maxDistanceFromCenter,
                PoolAliasLookup.create(this.poolAliases, blockpos, pContext.seed()),
                this.dimensionPadding,
                this.liquidSettings,
                new MoreStructureControlJigsawPlacement.RotationProvider() {
                    @Override
                    public Rotation getRotation(WorldgenRandom worldgenRandom) {
                        return Rotation.NONE;
                    }
                }
        );
    }

    public @NotNull StructureType<?> type() {
        return MoreStructureControlStructureTypes.NON_ROTATED_JIGSAW.get();
    }
}
