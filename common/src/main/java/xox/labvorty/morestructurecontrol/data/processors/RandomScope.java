package xox.labvorty.morestructurecontrol.data.processors;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum RandomScope implements StringRepresentable {
    BLOCK("block"), PIECE("piece");

    public static final Codec<RandomScope> CODEC = StringRepresentable.fromEnum(RandomScope::values);
    private final String name;

    RandomScope(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
