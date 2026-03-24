package com.hatsukaze.aegis.event;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.skill.SkillEffectApplier;
import com.hatsukaze.aegis.skill.SkillEngine;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;

import java.util.Map;

@EventBusSubscriber(modid = Aegis.MODID)
public class EquipmentChangeHandler {
    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        // 防具スロット以外は無視
        if (event.getSlot().getType() != EquipmentSlot.Type.HUMANOID_ARMOR) return;

        // 再計算 & エフェクト適用
        Map<Holder<MobEffect>, Integer> activeEffects =
                SkillEngine.recalculate(player);
        SkillEffectApplier.apply(player, activeEffects);

        Aegis.LOGGER.debug("Equipment changed for {}, recalculated {} active effects",
                player.getName().getString(), activeEffects.size());
    }
}

