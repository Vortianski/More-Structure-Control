package xox.labvorty.morestructurecontrol.data.processors;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.List;
import java.util.Map;

public final class BuiltinRules {
    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("morestructurecontrol", path);
    }

    public static void register() {
        ProcessorCondition.TYPES.register(id("rule_test"), Match.CODEC);
        ProcessorCondition.TYPES.register(id("neighbor"), Neighbor.CODEC);
        ProcessorCondition.TYPES.register(id("chance"), Chance.CODEC);
        ProcessorCondition.TYPES.register(id("not"), Not.CODEC);
        ProcessorCondition.TYPES.register(id("any"), Any.CODEC);
        ProcessorAction.TYPES.register(id("replace"), Replace.CODEC);
        ProcessorAction.TYPES.register(id("properties"), Properties.CODEC);
        ProcessorAction.TYPES.register(id("discard"), MapCodec.unit(new Discard()));
    }

    public record Match(RuleTest predicate, long salt) implements ProcessorCondition {
        public static final MapCodec<Match> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                RuleTest.CODEC.fieldOf("predicate").forGetter(Match::predicate),
                Codec.LONG.optionalFieldOf("salt", 0L).forGetter(Match::salt)
        ).apply(instance, Match::new));
        public ResourceLocation type() { return id("rule_test"); }
        public boolean test(ProcessorContext context) {
            return this.predicate.test(context.current().state(), context.random(RandomScope.BLOCK, this.salt));
        }
    }

    public record Neighbor(Direction direction, RuleTest predicate) implements ProcessorCondition {
        public static final MapCodec<Neighbor> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Direction.CODEC.fieldOf("direction").forGetter(Neighbor::direction),
                RuleTest.CODEC.fieldOf("predicate").forGetter(Neighbor::predicate)
        ).apply(instance, Neighbor::new));
        public ResourceLocation type() { return id("neighbor"); }
        public boolean test(ProcessorContext context) {
            BlockPos position = context.current().pos().relative(this.direction);
            return context.level().isOutsideBuildHeight(position) ? false : this.predicate.test(context.level().getBlockState(position), context.random(RandomScope.BLOCK, 0));
        }
    }

    public record Chance(float chance, RandomScope scope, long salt) implements ProcessorCondition {
        public static final MapCodec<Chance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.floatRange(0, 1).fieldOf("chance").forGetter(Chance::chance),
                RandomScope.CODEC.optionalFieldOf("random_mode", RandomScope.BLOCK).forGetter(Chance::scope),
                Codec.LONG.optionalFieldOf("salt", 0L).forGetter(Chance::salt)
        ).apply(instance, Chance::new));
        public ResourceLocation type() { return id("chance"); }
        public boolean test(ProcessorContext context) { return context.random(this.scope, this.salt).nextFloat() < this.chance; }
    }

    public record Not(ProcessorCondition condition) implements ProcessorCondition {
        public static final MapCodec<Not> CODEC = ProcessorCondition.CODEC.fieldOf("condition").xmap(Not::new, Not::condition);
        public ResourceLocation type() { return id("not"); }
        public boolean test(ProcessorContext context) { return !this.condition.test(context); }
    }

    public record Any(List<ProcessorCondition> conditions) implements ProcessorCondition {
        public static final MapCodec<Any> CODEC = ProcessorCondition.CODEC.listOf().fieldOf("conditions").xmap(Any::new, Any::conditions);
        public ResourceLocation type() { return id("any"); }
        public boolean test(ProcessorContext context) { return this.conditions.stream().anyMatch(condition -> condition.test(context)); }
    }

    public record Replace(Block block, boolean preserveProperties) implements ProcessorAction {
        public static final MapCodec<Replace> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(Replace::block),
                Codec.BOOL.optionalFieldOf("preserve_properties", true).forGetter(Replace::preserveProperties)
        ).apply(instance, Replace::new));
        public ResourceLocation type() { return id("replace"); }
        public StructureBlockInfo apply(ProcessorContext context) { return BlockStates.replace(context.current(), this.block, this.preserveProperties); }
    }

    public record Properties(Map<String, String> properties) implements ProcessorAction {
        public static final MapCodec<Properties> CODEC = Codec.unboundedMap(Codec.STRING, Codec.STRING).fieldOf("properties").xmap(Properties::new, Properties::properties);
        public ResourceLocation type() { return id("properties"); }
        public StructureBlockInfo apply(ProcessorContext context) {
            StructureBlockInfo info = context.current();
            BlockState state = info.state();
            for (Map.Entry<String, String> entry : this.properties.entrySet()) {
                state = BlockStates.set(state, entry.getKey(), entry.getValue());
            }
            return new StructureBlockInfo(info.pos(), state, info.nbt());
        }
    }

    public record Discard() implements ProcessorAction {
        public ResourceLocation type() { return id("discard"); }
        public StructureBlockInfo apply(ProcessorContext context) { return null; }
    }
}
