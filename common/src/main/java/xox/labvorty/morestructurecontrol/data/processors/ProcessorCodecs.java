package xox.labvorty.morestructurecontrol.data.processors;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ProcessorCodecs<T> {
    private final Map<ResourceLocation, MapCodec<? extends T>> types = new LinkedHashMap<>();
    private final Codec<T> codec;

    public ProcessorCodecs(java.util.function.Function<T, ResourceLocation> type) {
        this.codec = ResourceLocation.CODEC.partialDispatch("type", value -> DataResult.success(type.apply(value)), id -> {
            MapCodec<? extends T> result = this.types.get(id);
            return result == null ? DataResult.error(() -> "Unknown processor type: " + id) : DataResult.success(result);
        });
    }

    public void register(ResourceLocation id, MapCodec<? extends T> codec) {
        if (this.types.putIfAbsent(id, codec) != null) {
            throw new IllegalArgumentException("Duplicate processor type: " + id);
        }
    }

    public Codec<T> codec() {
        return this.codec;
    }
}
