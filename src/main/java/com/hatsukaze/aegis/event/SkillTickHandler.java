package com.hatsukaze.aegis.event;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.skill.SkillEffectApplier;

import java.util.Map;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 3秒（60tick）ごとに、キャッシュのエフェクトが実際にプレイヤーに付与されているか
 */
@EventBusSubscriber(modid = Aegis.MODID)
public class SkillTickHandler {

    private static final int INTERVAL = 60; // 3秒
    private static int tickCounter = 0;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        //1tickごとにプラスしていって、INTERVAL
        tickCounter++;
        if (tickCounter < INTERVAL) return;
        tickCounter = 0;

        // キャッシュから発動中のエフェクトを取得
        Map<Holder<MobEffect>, Integer> cached =
                SkillEffectApplier.getCached(player.getUUID());
        //からだったらここでおわり
        if (cached.isEmpty()) return;

        boolean reapplied = false;
        // あるかどうかチェック,スキルのMAPをがんまわし
        for (Map.Entry<Holder<MobEffect>, Integer> entry : cached.entrySet()) {
            // 消えてたら再付与
            if (!player.hasEffect(entry.getKey())) {
                //付与
                player.addEffect(new MobEffectInstance(
                        entry.getKey(),
                        MobEffectInstance.INFINITE_DURATION,
                        entry.getValue(),
                        false,
                        false,
                        true
                ));
                reapplied = true;
            }
        }

        if (reapplied) {
//            Aegis.LOGGER.debug("Polling reapplied missing effects for {}",
//                    player.getName().getString());
        }
    }
}