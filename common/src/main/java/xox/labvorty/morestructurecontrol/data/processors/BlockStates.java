package xox.labvorty.morestructurecontrol.data.processors;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public final class BlockStates {
    public static StructureBlockInfo replace(StructureBlockInfo info, Block block, boolean preserve) {
        BlockState state = block.defaultBlockState();
        if (preserve) {
            for (Property<?> property : info.state().getProperties()) {
                state = set(state, property.getName(), value(info.state(), property));
            }
        }

        return new StructureBlockInfo(info.pos(), state, info.state().is(block) ? info.nbt() : null);
    }

    private static <T extends Comparable<T>> String value(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    public static BlockState set(BlockState state, String name, String value) {
        Property<?> property = state.getBlock().getStateDefinition().getProperty(name);
        return property == null ? state : setValue(state, property, value);
    }

    private static <T extends Comparable<T>> BlockState setValue(BlockState state, Property<T> property, String value) {
        return property.getValue(value).map(parsed -> state.setValue(property, parsed)).orElse(state);
    }
}
