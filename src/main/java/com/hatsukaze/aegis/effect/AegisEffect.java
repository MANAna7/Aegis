package com.hatsukaze.aegis.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * AttributeModifier系エフェクトは全てこのクラスで登録し、
 * addAttributeModifier() はModEffectRegister側でチェーンする。
 *
 * tick()オーバーライドが必要なロジック系エフェクト（夜行性等）のみ、
 * このクラスを継承してサブクラスを作る。
 */
public class AegisEffect extends MobEffect {
    public AegisEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}