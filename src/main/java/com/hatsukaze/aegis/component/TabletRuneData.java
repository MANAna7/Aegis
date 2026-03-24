package com.hatsukaze.aegis.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

/**
 * ルーン石板の状態を保持するDataComponent。
 * 石板アイテム一個に付与されるデータコンポーネント
 *
 *@param seed 石板生成時に決まる乱数シード。解読結果を決定論的に導く。
 *@param inkType どのインク属性の辞書を参照するか。
 *@param state UNDECODED → DECODING → CONFIRMED の3状態。
 *@param decodedRunes 現在までに解読されたルーン文字列。
 *@param confirmedSkill CONFIRMED時のみ非null。確定したスキルIDとポイント。
 */
public record TabletRuneData(
        long seed,
        ResourceLocation inkType,
        TabletState state,
        String decodedRunes,
        Optional<ConfirmedSkill> confirmedSkill
) {

    // ========== 状態enum ==========

    public enum TabletState {
        UNDECODED("undecoded"),
        DECODING("decoding"),
        CONFIRMED("confirmed");

        private final String serializedName;
        //コンストラクタ
        TabletState(String serializedName) {
            this.serializedName = serializedName;
        }
        //get
        public String getSerializedName() {
            return serializedName;
        }

        public static TabletState fromName(String name) {
            for (TabletState s : values()) {
                if (s.serializedName.equals(name)) return s;
            }
            return UNDECODED;
        }
    }

    // ========== 確定スキル ==========

    public record ConfirmedSkill(
            ResourceLocation skillId,
            int points
    ) {
        //Codec化(JSON変換)
        public static final Codec<ConfirmedSkill> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        ResourceLocation.CODEC.fieldOf("skill").forGetter(ConfirmedSkill::skillId),
                        Codec.INT.fieldOf("points").forGetter(ConfirmedSkill::points)
                ).apply(instance, ConfirmedSkill::new)
        );

        public static final StreamCodec<ByteBuf, ConfirmedSkill> STREAM_CODEC = StreamCodec.composite(
                ResourceLocation.STREAM_CODEC, ConfirmedSkill::skillId,
                ByteBufCodecs.INT, ConfirmedSkill::points,
                ConfirmedSkill::new
        );
    }

    // ========== Codec（ワールド保存用） ==========
    //Codec化(JSON変換)
    public static final Codec<TabletRuneData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.LONG.fieldOf("seed").forGetter(TabletRuneData::seed),
                    ResourceLocation.CODEC.fieldOf("ink_type").forGetter(TabletRuneData::inkType),
                    Codec.STRING.fieldOf("state").forGetter(data -> data.state().getSerializedName()),
                    Codec.STRING.fieldOf("decoded_runes").forGetter(TabletRuneData::decodedRunes),
                    ConfirmedSkill.CODEC.optionalFieldOf("confirmed_skill").forGetter(TabletRuneData::confirmedSkill)
            ).apply(instance, (seed, inkType, stateName, runes, skill) ->
                    new TabletRuneData(seed, inkType, TabletState.fromName(stateName), runes, skill)
            )
    );

    // ========== StreamCodec（ネットワーク同期用） ==========

    public static final StreamCodec<ByteBuf, TabletRuneData> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public TabletRuneData decode(ByteBuf buf) {
            long seed = buf.readLong();
            ResourceLocation inkType = ResourceLocation.STREAM_CODEC.decode(buf);
            TabletState state = TabletState.values()[buf.readByte()];
            String runes = ByteBufCodecs.STRING_UTF8.decode(buf);
            boolean hasSkill = buf.readBoolean();
            Optional<ConfirmedSkill> skill = hasSkill
                    ? Optional.of(ConfirmedSkill.STREAM_CODEC.decode(buf))
                    : Optional.empty();
            return new TabletRuneData(seed, inkType, state, runes, skill);
        }

        @Override
        public void encode(ByteBuf buf, TabletRuneData data) {
            buf.writeLong(data.seed());
            ResourceLocation.STREAM_CODEC.encode(buf, data.inkType());
            buf.writeByte(data.state().ordinal());
            ByteBufCodecs.STRING_UTF8.encode(buf, data.decodedRunes());
            boolean hasSkill = data.confirmedSkill().isPresent();
            buf.writeBoolean(hasSkill);
            if (hasSkill) {
                ConfirmedSkill.STREAM_CODEC.encode(buf, data.confirmedSkill().get());
            }
        }
    };

    // ========== ファクトリメソッド ==========

    /**
     * 新規未解読石板を生成する。
     */
    public static TabletRuneData createNew(long seed, ResourceLocation inkType) {
        return new TabletRuneData(seed, inkType, TabletState.UNDECODED, "", Optional.empty());
    }

    /**
     * 解読を1文字進めた新しいデータを返す。
     * recordは不変なので、フィールドを変えた新インスタンスを作る。
     */
    public TabletRuneData withNextRune(String nextChar) {
        return new TabletRuneData(seed, inkType, TabletState.DECODING, decodedRunes + nextChar, Optional.empty());
    }

    /**
     * 現在の文字列でスキルを確定した新しいデータを返す。
     */
    public TabletRuneData withConfirmed(ResourceLocation skillId, int points) {
        return new TabletRuneData(seed, inkType, TabletState.CONFIRMED, decodedRunes,
                Optional.of(new ConfirmedSkill(skillId, points)));
    }
}