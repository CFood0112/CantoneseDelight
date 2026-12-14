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
    // Validate before constructing the domain object, including on the network path.
    private record Raw(ResourceLocation first, ResourceLocation second) {}
    private static final Codec<Raw> RAW = RecordCodecBuilder.create(instance -> instance.group(
        ResourceLocation.CODEC.fieldOf("first").forGetter(Raw::first),
        ResourceLocation.CODEC.fieldOf("second").forGetter(Raw::second)
    ).apply(instance, Raw::new));

    public static final Codec<SiuMeiPair> CODEC = RAW.comapFlatMap(raw ->
        valid(raw.first(), raw.second())
            ? com.mojang.serialization.DataResult.success(of(raw.first(), raw.second()))
            : com.mojang.serialization.DataResult.error(() -> "Expected two distinct siu mei portions"),
        pair -> new Raw(pair.first(), pair.second()));

    public static final StreamCodec<ByteBuf, SiuMeiPair> STREAM_CODEC =
        net.minecraft.network.codec.ByteBufCodecs.fromCodec(CODEC);

    private static boolean valid(ResourceLocation a, ResourceLocation b) {
        return !a.equals(b) && SiuMeiRiceItem.PORTIONS.contains(a) && SiuMeiRiceItem.PORTIONS.contains(b);
    }

    public SiuMeiPair {
        if (!valid(first, second)) throw new IllegalArgumentException("Invalid siu mei pair");
        if (first.compareTo(second) > 0) {
            var tmp = first;
            first = second;
            second = tmp;
        }
    }

    public static SiuMeiPair of(ResourceLocation left, ResourceLocation right) {
        return new SiuMeiPair(left, right);
    }

    public List<ResourceLocation> ids() {
        return List.of(first, second);
    }

    public boolean contains(ResourceLocation id) {
        return first.equals(id) || second.equals(id);
    }
}
