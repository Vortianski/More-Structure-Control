package xox.labvorty.morestructurecontrol.data.placement;

import com.google.common.collect.Lists;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SequencedPriorityIterator;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.*;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableObject;
import xox.labvorty.morestructurecontrol.MoreStructureControlMod;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@SuppressWarnings({"OptionalUsedAsFieldOrParameterType", "deprecation"})
public class MoreStructureControlJigsawPlacement {
    public static Optional<Structure.GenerationStub> addPieces(
            Structure.GenerationContext generationContext,
            Holder<StructureTemplatePool> startPool,
            Optional<ResourceLocation> startJigsawName,
            int maxDepth,
            BlockPos startPos,
            boolean useExpansionHack,
            Optional<Heightmap.Types> projectStartToHeightmap,
            int maxDistanceFromCenter,
            PoolAliasLookup poolAliasLookup,
            DimensionPadding dimensionPadding,
            LiquidSettings liquidSettings,
            RotationProvider rotationProvider
    ) {
        WorldgenRandom worldgenRandom = generationContext.random();
        StructureTemplatePool structureTemplatePool = startPool.unwrapKey()
                .flatMap(key -> generationContext.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL).getOptional(poolAliasLookup.lookup(key)))
                .orElse(startPool.value());
        Rotation rotation = rotationProvider.getRotation(worldgenRandom);
        RegistryAccess registryAccess = generationContext.registryAccess();
        ChunkGenerator chunkGenerator = generationContext.chunkGenerator();
        LevelHeightAccessor levelHeightAccessor = generationContext.heightAccessor();
        StructureTemplateManager structureTemplateManager = generationContext.structureTemplateManager();
        StructurePoolElement structurePoolElement = structureTemplatePool.getRandomTemplate(worldgenRandom);
        Registry<StructureTemplatePool> registry = registryAccess.registryOrThrow(Registries.TEMPLATE_POOL);

        if (structurePoolElement == EmptyPoolElement.INSTANCE) {
            return Optional.empty();
        } else {
            BlockPos blockPos;
            if (startJigsawName.isPresent()) {
                ResourceLocation resource = startJigsawName.get();
                Optional<BlockPos> optionalBlockPos = getRandomNamedJigsaw(
                        structurePoolElement,
                        resource,
                        startPos,
                        rotation,
                        structureTemplateManager,
                        worldgenRandom
                );
                if (optionalBlockPos.isEmpty()) {
                    MoreStructureControlMod.LOGGER.error(
                            "No starting jigsaw {} found in start pool {} ",
                            resource,
                            startPool
                                    .unwrapKey()
                                    .map(key -> key.location().toString())
                                    .orElse("<unregistered>")
                    );
                    return Optional.empty();
                }

                blockPos = optionalBlockPos.get();
            } else {
                blockPos = startPos;
            }

            Vec3i vec3i = blockPos.subtract(startPos);
            BlockPos pos = startPos.subtract(vec3i);
            PoolElementStructurePiece poolElementStructurePiece = new PoolElementStructurePiece(
                    structureTemplateManager,
                    structurePoolElement,
                    pos,
                    structurePoolElement.getGroundLevelDelta(),
                    rotation,
                    structurePoolElement.getBoundingBox(
                            structureTemplateManager,
                            pos,
                            rotation
                    ),
                    liquidSettings
            );
            BoundingBox boundingBox = poolElementStructurePiece.getBoundingBox();
            int k = projectStartToHeightmap.map(
                    (types) -> {
                        return startPos.getY() + chunkGenerator.getFirstFreeHeight(
                                (boundingBox.maxX() + boundingBox.minX()) / 2,
                                (boundingBox.maxZ() + boundingBox.minZ()) / 2,
                                types,
                                levelHeightAccessor,
                                generationContext.randomState()
                        );
                    }
            ).orElseGet(pos::getY);
            poolElementStructurePiece.move(
                    0,
                    k - boundingBox.minY() + poolElementStructurePiece.getGroundLevelDelta(),
                    0
            );

            return Optional.of(
                    new Structure.GenerationStub(
                            new BlockPos(
                                    (boundingBox.maxX() + boundingBox.minX()) / 2,
                                    k + vec3i.getY(),
                                    (boundingBox.maxZ() + boundingBox.minZ()) / 2
                            ),
                            (structurePiecesBuilder) -> {
                                List<PoolElementStructurePiece> poolElementStructurePieces = new ArrayList<>();
                                poolElementStructurePieces.add(poolElementStructurePiece);
                                if (maxDepth > 0) {
                                    AABB aabb = new AABB(
                                            ((boundingBox.maxX() + boundingBox.minX()) / 2) - maxDistanceFromCenter,
                                            Math.max(k + vec3i.getY() - maxDistanceFromCenter, levelHeightAccessor.getMinBuildHeight() + dimensionPadding.bottom()),
                                            ((boundingBox.maxZ() + boundingBox.minZ()) / 2) - maxDistanceFromCenter,
                                            ((boundingBox.maxX() + boundingBox.minX()) / 2) + maxDistanceFromCenter + 1,
                                            Math.min(k + vec3i.getY() + maxDistanceFromCenter + 1, levelHeightAccessor.getMaxBuildHeight() - dimensionPadding.top()),
                                            ((boundingBox.maxZ() + boundingBox.minZ()) / 2) + maxDistanceFromCenter + 1
                                    );
                                    VoxelShape voxelshape = Shapes.join(Shapes.create(aabb), Shapes.create(AABB.of(boundingBox)), BooleanOp.ONLY_FIRST);
                                    addPieces(
                                            generationContext.randomState(),
                                            maxDepth,
                                            useExpansionHack,
                                            chunkGenerator,
                                            structureTemplateManager,
                                            levelHeightAccessor,
                                            worldgenRandom,
                                            registry,
                                            poolElementStructurePiece,
                                            poolElementStructurePieces,
                                            voxelshape,
                                            poolAliasLookup,
                                            liquidSettings
                                    );
                                    poolElementStructurePieces.forEach(structurePiecesBuilder::addPiece);
                                }
                            }
                    )
            );
        }
    }

    private static Optional<BlockPos> getRandomNamedJigsaw(
            StructurePoolElement structurePoolElement,
            ResourceLocation resourceLocation,
            BlockPos blockPos,
            Rotation rotation,
            StructureTemplateManager structureTemplateManager,
            WorldgenRandom worldgenRandom
    ) {
        List<StructureTemplate.StructureBlockInfo> structureBlockInfos = structurePoolElement.getShuffledJigsawBlocks(
                structureTemplateManager,
                blockPos,
                rotation,
                worldgenRandom
        );
        Optional<BlockPos> optional = Optional.empty();
        for (StructureTemplate.StructureBlockInfo structureBlockInfo : structureBlockInfos) {
            CompoundTag compoundTag = structureBlockInfo.nbt();
            if (compoundTag != null) {
                ResourceLocation resource = ResourceLocation.tryParse(compoundTag.getString("name"));
                if (resourceLocation.equals(resource)) {
                    optional = Optional.of(structureBlockInfo.pos());
                    break;
                }
            }
        }

        return optional;
    }

    private static void addPieces(
            RandomState randomState,
            int maxDepth,
            boolean useExpansionHack,
            ChunkGenerator chunkGenerator,
            StructureTemplateManager structureTemplateManager,
            LevelHeightAccessor levelHeightAccessor,
            RandomSource randomSource,
            Registry<StructureTemplatePool> structureTemplatePools,
            PoolElementStructurePiece poolElementStructurePiece,
            List<PoolElementStructurePiece> pieces,
            VoxelShape voxelShape,
            PoolAliasLookup poolAliasLookup,
            LiquidSettings liquidSettings
    ) {
        Placer jigsawPlacer = new Placer(
                structureTemplatePools,
                maxDepth,
                chunkGenerator,
                structureTemplateManager,
                pieces,
                randomSource
        );
        jigsawPlacer.tryPlacingChildren(poolElementStructurePiece, new MutableObject<>(voxelShape), 0,
                useExpansionHack, levelHeightAccessor, randomState, poolAliasLookup, liquidSettings);

        while (jigsawPlacer.placing.hasNext()) {
            PieceState pieceState = jigsawPlacer.placing.next();
            jigsawPlacer.tryPlacingChildren(
                    pieceState.piece,
                    pieceState.free,
                    pieceState.depth,
                    useExpansionHack,
                    levelHeightAccessor,
                    randomState,
                    poolAliasLookup,
                    liquidSettings
            );
        }

    }

    public abstract static class RotationProvider {
        public Rotation getRotation(WorldgenRandom worldgenRandom) {
            return Rotation.getRandom(worldgenRandom.fork());
        }
    }

    static final class PieceState {
        final PoolElementStructurePiece piece;
        final MutableObject<VoxelShape> free;
        final int depth;

        PieceState(PoolElementStructurePiece pPiece, MutableObject<VoxelShape> pFree, int pDepth) {
            this.piece = pPiece;
            this.free = pFree;
            this.depth = pDepth;
        }
    }

    static final class Placer {
        private final Registry<StructureTemplatePool> pools;
        private final int maxDepth;
        private final ChunkGenerator chunkGenerator;
        private final StructureTemplateManager structureTemplateManager;
        private final List<? super PoolElementStructurePiece> pieces;
        private final RandomSource random;
        final SequencedPriorityIterator<PieceState> placing = new SequencedPriorityIterator<>();

        Placer(
                Registry<StructureTemplatePool> pools,
                int maxDepth,
                ChunkGenerator chunkGenerator,
                StructureTemplateManager structureTemplateManager,
                List<? super PoolElementStructurePiece> pieces,
                RandomSource randomSource
        ) {
            this.pools = pools;
            this.maxDepth = maxDepth;
            this.chunkGenerator = chunkGenerator;
            this.structureTemplateManager = structureTemplateManager;
            this.pieces = pieces;
            this.random = randomSource;
        }

        void tryPlacingChildren(
                PoolElementStructurePiece poolElementStructurePiece,
                MutableObject<VoxelShape> voxelShapeMutableObject,
                int depth,
                boolean useExpansionHack,
                LevelHeightAccessor levelHeightAccessor,
                RandomState randomState,
                PoolAliasLookup poolAliasLookup,
                LiquidSettings liquidSettings
        ) {
            StructurePoolElement structurePoolElement = poolElementStructurePiece.getElement();
            BlockPos blockPos = poolElementStructurePiece.getPosition();
            Rotation rotation = poolElementStructurePiece.getRotation();
            StructureTemplatePool.Projection projection = structurePoolElement.getProjection();
            boolean flag = projection == StructureTemplatePool.Projection.RIGID;
            MutableObject<VoxelShape> mutableVoxelShape = new MutableObject<>();
            BoundingBox boundingBox = poolElementStructurePiece.getBoundingBox();
            int i = boundingBox.minY();

            delta:
            for(StructureTemplate.StructureBlockInfo structureBlockInfo : structurePoolElement.getShuffledJigsawBlocks(this.structureTemplateManager, blockPos, rotation, this.random)) {
                Direction direction = JigsawBlock.getFrontFacing(structureBlockInfo.state());
                BlockPos blockpos1 = structureBlockInfo.pos();
                BlockPos blockpos2 = blockpos1.relative(direction);
                int j = blockpos1.getY() - i;
                int k = -1;

                ResourceKey<StructureTemplatePool> resourcekey = readPoolName(structureBlockInfo, poolAliasLookup);
                Optional<? extends Holder<StructureTemplatePool>> optional = this.pools.getHolder(resourcekey);
                if (optional.isEmpty()) {
                    MoreStructureControlMod.LOGGER.warn(
                            "Empty or non-existent pool: {}",
                            (Object)resourcekey.location()
                    );
                } else {
                    Holder<StructureTemplatePool> holder = optional.get();
                    if (holder.value().size() == 0 && !holder.is(Pools.EMPTY)) {
                        MoreStructureControlMod.LOGGER.warn(
                                "Empty or non-existent pool: {}",
                                (Object)resourcekey.location()
                        );
                    } else {
                        Holder<StructureTemplatePool> holder1 = holder.value().getFallback();
                        if (holder1.value().size() == 0 && !holder1.is(Pools.EMPTY)) {
                            MoreStructureControlMod.LOGGER.warn(
                                    "Empty or non-existent fallback pool: {}",
                                    holder1
                                            .unwrapKey()
                                            .map(structureTemplatePoolResourceKey -> structureTemplatePoolResourceKey.location().toString())
                                            .orElse("<unregistered>")
                            );
                        } else {
                            boolean flag1 = boundingBox.isInside(blockpos2);
                            MutableObject<VoxelShape> mutableobject1;
                            if (flag1) {
                                mutableobject1 = mutableVoxelShape;
                                if (mutableVoxelShape.getValue() == null) {
                                    mutableVoxelShape.setValue(Shapes.create(AABB.of(boundingBox)));
                                }
                            } else {
                                mutableobject1 = voxelShapeMutableObject;
                            }

                            List<StructurePoolElement> list = Lists.newArrayList();
                            if (depth != this.maxDepth) {
                                list.addAll(holder.value().getShuffledTemplates(this.random));
                            }

                            list.addAll(holder1.value().getShuffledTemplates(this.random));

                            for(StructurePoolElement structurepoolelement1 : list) {
                                if (structurepoolelement1 == EmptyPoolElement.INSTANCE) {
                                    break;
                                }

                                for(Rotation rotation1 : Rotation.getShuffled(this.random)) {
                                    List<StructureTemplate.StructureBlockInfo> list1 = structurepoolelement1.getShuffledJigsawBlocks(this.structureTemplateManager, BlockPos.ZERO, rotation1, this.random);
                                    BoundingBox boundingbox1 = structurepoolelement1.getBoundingBox(this.structureTemplateManager, BlockPos.ZERO, rotation1);
                                    int l;
                                    if (useExpansionHack && boundingbox1.getYSpan() <= 16) {
                                        l = list1.stream().mapToInt((p_255598_) -> {
                                            if (!boundingbox1.isInside(p_255598_.pos().relative(JigsawBlock.getFrontFacing(p_255598_.state())))) {
                                                return 0;
                                            } else {
                                                ResourceKey<StructureTemplatePool> resourcekey1 = readPoolName(p_255598_, poolAliasLookup);
                                                Optional<? extends Holder<StructureTemplatePool>> optional1 = this.pools.getHolder(resourcekey1);
                                                Optional<Holder<StructureTemplatePool>> optional2 = optional1.map((p_255600_) -> {
                                                    return p_255600_.value().getFallback();
                                                });
                                                int j3 = optional1.map((p_255596_) -> {
                                                    return p_255596_.value().getMaxSize(this.structureTemplateManager);
                                                }).orElse(0);
                                                int k3 = optional2.map((p_255601_) -> {
                                                    return p_255601_.value().getMaxSize(this.structureTemplateManager);
                                                }).orElse(0);
                                                return Math.max(j3, k3);
                                            }
                                        }).max().orElse(0);
                                    } else {
                                        l = 0;
                                    }

                                    for(StructureTemplate.StructureBlockInfo structuretemplate$structureblockinfo1 : list1) {
                                        if (JigsawBlock.canAttach(structureBlockInfo, structuretemplate$structureblockinfo1)) {
                                            BlockPos blockpos3 = structuretemplate$structureblockinfo1.pos();
                                            BlockPos blockpos4 = blockpos2.subtract(blockpos3);
                                            BoundingBox boundingbox2 = structurepoolelement1.getBoundingBox(this.structureTemplateManager, blockpos4, rotation1);
                                            int i1 = boundingbox2.minY();
                                            StructureTemplatePool.Projection structuretemplatepool$projection1 = structurepoolelement1.getProjection();
                                            boolean flag2 = structuretemplatepool$projection1 == StructureTemplatePool.Projection.RIGID;
                                            int j1 = blockpos3.getY();
                                            int k1 = j - j1 + JigsawBlock.getFrontFacing(structureBlockInfo.state()).getStepY();
                                            int l1;
                                            if (flag && flag2) {
                                                l1 = i + k1;
                                            } else {
                                                if (k == -1) {
                                                    k = this.chunkGenerator.getFirstFreeHeight(blockpos1.getX(), blockpos1.getZ(), Heightmap.Types.WORLD_SURFACE_WG, levelHeightAccessor, randomState);
                                                }

                                                l1 = k - j1;
                                            }

                                            int i2 = l1 - i1;
                                            BoundingBox boundingbox3 = boundingbox2.moved(0, i2, 0);
                                            BlockPos blockpos5 = blockpos4.offset(0, i2, 0);
                                            if (l > 0) {
                                                int j2 = Math.max(l + 1, boundingbox3.maxY() - boundingbox3.minY());
                                                boundingbox3.encapsulate(new BlockPos(boundingbox3.minX(), boundingbox3.minY() + j2, boundingbox3.minZ()));
                                            }

                                            if (!Shapes.joinIsNotEmpty(mutableobject1.getValue(), Shapes.create(AABB.of(boundingbox3).deflate(0.25D)), BooleanOp.ONLY_SECOND)) {
                                                mutableobject1.setValue(Shapes.joinUnoptimized(mutableobject1.getValue(), Shapes.create(AABB.of(boundingbox3)), BooleanOp.ONLY_FIRST));
                                                int i3 = poolElementStructurePiece.getGroundLevelDelta();
                                                int k2;
                                                if (flag2) {
                                                    k2 = i3 - k1;
                                                } else {
                                                    k2 = structurepoolelement1.getGroundLevelDelta();
                                                }

                                                PoolElementStructurePiece poolelementstructurepiece = new PoolElementStructurePiece(this.structureTemplateManager, structurepoolelement1, blockpos5, k2, rotation1, boundingbox3, liquidSettings);
                                                int l2;
                                                if (flag) {
                                                    l2 = i + j;
                                                } else if (flag2) {
                                                    l2 = l1 + j1;
                                                } else {
                                                    if (k == -1) {
                                                        k = this.chunkGenerator.getFirstFreeHeight(blockpos1.getX(), blockpos1.getZ(), Heightmap.Types.WORLD_SURFACE_WG, levelHeightAccessor, randomState);
                                                    }

                                                    l2 = k + k1 / 2;
                                                }

                                                poolElementStructurePiece.addJunction(new JigsawJunction(blockpos2.getX(), l2 - j + i3, blockpos2.getZ(), k1, structuretemplatepool$projection1));
                                                poolelementstructurepiece.addJunction(new JigsawJunction(blockpos1.getX(), l2 - j1 + k2, blockpos1.getZ(), -k1, projection));
                                                this.pieces.add(poolelementstructurepiece);
                                                if (depth + 1 <= this.maxDepth) {
                                                    this.placing.add(new PieceState(poolelementstructurepiece, mutableobject1, depth + 1),
                                                            structureBlockInfo.nbt() == null ? 0 : structureBlockInfo.nbt().getInt("placement_priority"));
                                                }
                                                continue delta;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

        }

        private static ResourceKey<StructureTemplatePool> readPoolName(
                StructureTemplate.StructureBlockInfo pStructureBlockInfo,
                PoolAliasLookup poolAliasLookup
        ) {
            return poolAliasLookup.lookup(Pools.parseKey(Objects.requireNonNull(pStructureBlockInfo.nbt()).getString("pool")));
        }
    }
}
