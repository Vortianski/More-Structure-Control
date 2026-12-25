package xox.labvorty.morestructurecontrol.init;

import net.minecraft.world.level.levelgen.structure.StructureType;
import xox.labvorty.morestructurecontrol.data.structures.NonRotatedJigsaw;
import xox.labvorty.morestructurecontrol.data.structures.SpecifiedRotationJigsaw;
import xox.labvorty.morestructurecontrol.data.structures.WeightedRotationJigsaw;

import java.util.function.Supplier;

public class MoreStructureControlStructureTypes {
    public static Supplier<StructureType<NonRotatedJigsaw>> NON_ROTATED_JIGSAW;
    public static Supplier<StructureType<SpecifiedRotationJigsaw>> SPECIFIED_ROTATION_JIGSAW;
    public static Supplier<StructureType<WeightedRotationJigsaw>> WEIGHTED_ROTATION_JIGSAW;
}
