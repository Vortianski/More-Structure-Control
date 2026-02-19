package xox.labvorty.morestructurecontrol.init;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import xox.labvorty.morestructurecontrol.MoreStructureControl;
import xox.labvorty.morestructurecontrol.data.structures.NonRotatedJigsaw;
import xox.labvorty.morestructurecontrol.data.structures.SpecifiedRotationJigsaw;

public class MoreStructureControlStructureTypes {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, MoreStructureControl.MOD_ID);
    public static final RegistryObject<StructureType<NonRotatedJigsaw>> NON_ROTATED_JIGSAW = STRUCTURE_TYPES.register(
            "non_rotated_jigsaw",
            () -> explicitStructureTyping(NonRotatedJigsaw.CODEC)
    );
    public static final RegistryObject<StructureType<SpecifiedRotationJigsaw>> SPECIFIED_ROTATION_JIGSAW = STRUCTURE_TYPES.register(
            "specified_rotation_jigsaw",
            () -> explicitStructureTyping(SpecifiedRotationJigsaw.CODEC)
    );

    private static <T extends Structure> StructureType<T> explicitStructureTyping(Codec<T> structureCodec) {
        return () -> structureCodec;
    }
}
