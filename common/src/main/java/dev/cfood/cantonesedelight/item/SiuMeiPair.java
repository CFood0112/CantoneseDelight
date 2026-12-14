package dev.cfood.cantonesedelight.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * The two distinct siu mei portions folded into one double rice bowl.
 * Always normalized, so the insertion order never affects stacking or recipe matching.
 */
public record SiuMeiPair(ResourceLocation first, ResourceLocation second) {
    public static final Codec<SiuMeiPair> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ResourceLocation.CODEC.fieldOf("first").forGetter(SiuMeiPair::first),
        ResourceLocation.CODEC.fieldOf("second").forGetter(SiuMeiPair::second)
    ).apply(instance, SiuMeiPair::of));

    public static final StreamCodec<ByteBuf, SiuMeiPair> STREAM_CODEC = StreamCodec.composite(
        ResourceLocation.STREAM_CODEC, SiuMeiPair::first,
        ResourceLocation.STREAM_CODEC, SiuMeiPair::second,
        SiuMeiPair::of);

    public SiuMeiPair {
        if (first.equals(second)) throw new IllegalArgumentException("A double rice bowl needs two different siu mei");
    }

    /** Sorts the two ids so both insertion orders produce the exact same component value. */
    public static SiuMeiPair of(ResourceLocation left, ResourceLocation right) {
        var a = left.toString();
        var b = right.toString();
        return a.compareTo(b) <= 0 ? new SiuMeiPair(left, right) : new SiuMeiPair(right, left);
    }

    public List<ResourceLocation> ids() {
        return List.of(first, second);
    }

    public boolean contains(ResourceLocation id) {
        return first.equals(id) || second.equals(id);
    }
}
