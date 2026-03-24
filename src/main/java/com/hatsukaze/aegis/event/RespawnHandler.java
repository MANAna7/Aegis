package com.hatsukaze.aegis.event;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.skill.SkillEngine;
import com.hatsukaze.aegis.skill.SkillEffectApplier;

import java.util.Map;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * 死亡リスポーン時のスキル再計算。
 * リスポーン後は装備が変わっている可能性があるのでフル再計算。
 */
@EventBusSubscriber(modid = Aegis.MODID)
public class RespawnHandler {

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        // フル再計算 & エフェクト適用
        Map<Holder<MobEffect>, Integer> activeEffects =
                SkillEngine.recalculate(player);
        SkillEffectApplier.apply(player, activeEffects);

        Aegis.LOGGER.debug("Recalculated skills on respawn for {}, {} active effects",
                player.getName().getString(), activeEffects.size());
    }
}