package com.hatsukaze.aegis.rune;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

//レコードはデータを保持する型。不変のデータに用いられ、これを別クラスで操作する
public record RuneEntry(String runes, ResourceLocation skillId, int points) {
    //レコード型をどうJSONに変換するかのメソッド、コーデック
    public static final Codec<RuneEntry> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("runes").forGetter(RuneEntry::runes),
                    ResourceLocation.CODEC.fieldOf("skill").forGetter(RuneEntry::skillId),
                    Codec.INT.fieldOf("points").forGetter(RuneEntry::points)
            ).apply(instance,RuneEntry::new)
    );
}
