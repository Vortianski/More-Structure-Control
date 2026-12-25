package xox.labvorty.morestructurecontrol.neoforge.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import xox.labvorty.morestructurecontrol.MoreStructureControlMod;
import xox.labvorty.morestructurecontrol.data.structures.NonRotatedJigsaw;
import xox.labvorty.morestructurecontrol.data.structures.SpecifiedRotationJigsaw;
import xox.labvorty.morestructurecontrol.data.structures.WeightedRotationJigsaw;

public class MoreStructureControlStructureTypes {
    private static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, MoreStructureControlMod.MOD_ID);
    private static final DeferredHolder<StructureType<?>, StructureType<NonRotatedJigsaw>> NON_ROTATED_JIGSAW = STRUCTURE_TYPES.register(
            "non_rotated_jigsaw",
            () -> () -> NonRotatedJigsaw.CODEC
    );
    private static final DeferredHolder<StructureType<?>, StructureType<SpecifiedRotationJigsaw>> SPECIFIED_ROTATION_JIGSAW = STRUCTURE_TYPES.register(
            "specified_rotation_jigsaw",
            () -> () -> SpecifiedRotationJigsaw.CODEC
    );
    private static final DeferredHolder<StructureType<?>, StructureType<WeightedRotationJigsaw>> WEIGHTED_ROTATION_JIGSAW = STRUCTURE_TYPES.register(
            "weighted_rotation_jigsaw",
            () -> () -> WeightedRotationJigsaw.CODEC
    );

    public static void register(IEventBus eventBus) {
        STRUCTURE_TYPES.register(eventBus);
        xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureTypes.NON_ROTATED_JIGSAW = NON_ROTATED_JIGSAW;
        xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureTypes.SPECIFIED_ROTATION_JIGSAW = SPECIFIED_ROTATION_JIGSAW;
        xox.labvorty.morestructurecontrol.init.MoreStructureControlStructureTypes.WEIGHTED_ROTATION_JIGSAW = WEIGHTED_ROTATION_JIGSAW;
    }
}
