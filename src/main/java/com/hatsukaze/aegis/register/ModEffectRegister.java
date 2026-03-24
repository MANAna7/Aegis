package com.hatsukaze.aegis.register;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.effect.AegisEffect;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffectRegister {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, Aegis.MODID);

    // --- AegisEffect+addAttributeModifier---
    public static final DeferredHolder<MobEffect,MobEffect> ATTACK_BOOST =
            MOB_EFFECTS.register("attack_boost",
                    () -> new AegisEffect(MobEffectCategory.BENEFICIAL, 0xCC3333)
                            .addAttributeModifier(
                                    Attributes.ATTACK_DAMAGE,
                                    ResourceLocation.fromNamespaceAndPath(Aegis.MODID, "effect.attack_boost"),
                                    1.5,
                                    AttributeModifier.Operation.ADD_VALUE
                            )
            );

    // 追加エフェクトは同じパターンで足すだけ
    // public static final Supplier<MobEffect> DEFENSE_BOOST =
    //         MOB_EFFECTS.register("defense_boost",
    //                 () -> new AegisEffect(MobEffectCategory.BENEFICIAL, 0x3333CC)
    //                         .addAttributeModifier(
    //                                 Attributes.ARMOR,
    //                                 ResourceLocation.fromNamespaceAndPath(Aegis.MODID, "effect.defense_boost"),
    //                                 2.0,
    //                                 AttributeModifier.Operation.ADD_VALUE
    //                         )
    //         );
}