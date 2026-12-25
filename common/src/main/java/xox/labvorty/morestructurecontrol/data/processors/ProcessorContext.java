package xox.labvorty.morestructurecontrol.data.processors;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public record ProcessorContext(LevelReader level, BlockPos origin, BlockPos pivot, StructureBlockInfo original, StructureBlockInfo current, StructurePlaceSettings settings) {
    public RandomSource random(RandomScope scope, long salt) {
        BlockPos position = scope == RandomScope.PIECE ? origin : current.pos();
        return RandomSource.create(net.minecraft.util.Mth.getSeed(position) ^ salt);
    }
}
