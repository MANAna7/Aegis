package com.hatsukaze.aegis.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * 防具のルーンスロット・刻印済みルーンを保持するDataComponent。
 *
 *@param maxSlots この防具が持つルーンスロットの上限。デフォルト1。
 *@param inscribedRunes 刻印済みルーンのリスト（最大maxSlots個）。
 */
public record ArmorRuneData(
        int maxSlots,
        List<InscribedRune> inscribedRunes
) {

    // ========== 刻印済みルーン ==========

    /**
     * 防具に焼き込まれた1つのルーン。
     * TabletRuneData.ConfirmedSkillと似ているが、防具に刻印された後のデータ
     */
    public record InscribedRune(
            ResourceLocation skillId,
            int points
    ) {
        public static final Codec<InscribedRune> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        ResourceLocation.CODEC.fieldOf("skill").forGetter(InscribedRune::skillId),
                        Codec.INT.fieldOf("points").forGetter(InscribedRune::points)
                ).apply(instance, InscribedRune::new)
        );

        public static final StreamCodec<ByteBuf, InscribedRune> STREAM_CODEC = StreamCodec.composite(
                ResourceLocation.STREAM_CODEC, InscribedRune::skillId,
                ByteBufCodecs.INT, InscribedRune::points,
                InscribedRune::new
        );
    }

    // ========== Codec（ワールド保存用） ==========

    public static final Codec<ArmorRuneData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("max_slots").forGetter(ArmorRuneData::maxSlots),
                    InscribedRune.CODEC.listOf().fieldOf("inscribed_runes").forGetter(ArmorRuneData::inscribedRunes)
            ).apply(instance, ArmorRuneData::new)
    );

    // ========== StreamCodec（ネットワーク同期用） ==========

    public static final StreamCodec<ByteBuf, ArmorRuneData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, ArmorRuneData::maxSlots,
            InscribedRune.STREAM_CODEC.apply(ByteBufCodecs.list()), ArmorRuneData::inscribedRunes,
            ArmorRuneData::new
    );

    // ========== ファクトリメソッド ==========

    /**
     * 空スロットの防具ルーンデータを生成する。
     */
    public static ArmorRuneData createEmpty(int maxSlots) {
        return new ArmorRuneData(maxSlots, List.of());
    }

    /**
     * ルーンを1つ刻印した新しいデータを返す。
     * スロット上限チェックは呼び出し側で行うこと。
     */
    public ArmorRuneData withInscription(InscribedRune rune) {
        List<InscribedRune> newList = new ArrayList<>(inscribedRunes);
        newList.add(rune);
        return new ArmorRuneData(maxSlots, List.copyOf(newList));
    }

    /**
     * 空きスロットがあるかの判定。
     * 鍛冶台での刻印バリデーションに使う。
     */
    public boolean hasEmptySlot() {
        return inscribedRunes.size() < maxSlots;
    }
}