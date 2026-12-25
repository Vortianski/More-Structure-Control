package xox.labvorty.morestructurecontrol.fabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.StructureType;
import xox.labvorty.morestructurecontrol.MoreStructureControlMod;
import xox.labvorty.morestructurecontrol.data.structures.NonRotatedJigsaw;
import xox.labvorty.morestructurecontrol.data.structures.SpecifiedRotationJigsaw;
import xox.labvorty.morestructurecontrol.data.structures.WeightedRotationJigsaw;

public class MoreStructureControlStructureTypes {
    private static final StructureType<NonRotatedJigsaw> NON_ROTATED_JIGSAW = register(
            "non_rotated_jigsaw",
            () -> NonRotatedJigsaw.CODEC
    );
    private static final StructureType<SpecifiedRotationJigsaw> SPECIFIED_ROTATION_JIGSAW = register(
            "specified_rotation_jigsaw",
            () -> SpecifiedRotationJigsaw.CODEC
    );
    private static final StructureType<WeightedRotationJigsaw> WEIGHTED_ROTATION_JIGSAW = register(
            "weighted_rotation_jigsaw",
            () -> WeightedRotationJigsaw.CODEC
    );

    private static <T extends StructureType<?>> T register(String name, T structureType) {
        return Registry.register(
                BuiltInRegistries.STRUCTURE_TYPE,
                ResourceLocation.fromNamespaceAndPath(MoreStructureControlMod.MOD_ID, name),
                structureType
        );
    }

    public static void register() {
        xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureTypes.NON_ROTATED_JIGSAW = () -> NON_ROTATED_JIGSAW;
        xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureTypes.SPECIFIED_ROTATION_JIGSAW = () -> SPECIFIED_ROTATION_JIGSAW;
        xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureTypes.WEIGHTED_ROTATION_JIGSAW = () -> WEIGHTED_ROTATION_JIGSAW;
    }
}
