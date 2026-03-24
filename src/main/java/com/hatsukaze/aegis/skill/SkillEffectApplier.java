package com.hatsukaze.aegis.skill;

import com.hatsukaze.aegis.Aegis;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SkillEffectApplier {
    /**
     * プレイヤーUUIDごとの現在状態のキャッシュを保持するMAP
     */
    private static final Map<UUID, Map<Holder<MobEffect>, Integer>> cache = new HashMap<>();

    public static void apply(ServerPlayer player, Map<Holder<MobEffect>, Integer> newEffects) {
        UUID uuid = player.getUUID();
        Map<Holder<MobEffect>, Integer> current = cache.computeIfAbsent(uuid, k -> new HashMap<>());

        // 1. 消失したエフェクト → 除去
        current.entrySet().removeIf(entry -> {
            if (!newEffects.containsKey(entry.getKey())) {
                player.removeEffect(entry.getKey());
                return true;
            }
            return false;
        });

        // 2. 新規・レベル変更 → 付与
        newEffects.forEach((holder, amplifier) -> {
            Integer currentAmplifier = current.get(holder);

            if (currentAmplifier == null || !currentAmplifier.equals(amplifier)) {
                // 既存を消して新しいレベルで付与
                player.removeEffect(holder);
                player.addEffect(new MobEffectInstance(
                        holder,
                        MobEffectInstance.INFINITE_DURATION,
                        amplifier,
                        false,  // ambient
                        false,  // showParticles
                        true    // showIcon
                ));
                current.put(holder, amplifier);
            }
        });
    }

    /**
     * キャッシュから発動中のエフェクトを取得する。
     */
    public static Map<Holder<MobEffect>, Integer> getCached(UUID uuid) {
        return cache.getOrDefault(uuid, Map.of());
    }

    /**
     * キャッシュからエフェクトを再付与する
     * キャッシュの値をそのまま使う。
     */
    public static void reapplyFromCache(ServerPlayer player) {
        Map<Holder<MobEffect>, Integer> cached = cache.get(player.getUUID());
        if (cached == null || cached.isEmpty()) return;

        cached.forEach((holder, amplifier) -> {
            if (!player.hasEffect(holder)) {
                player.addEffect(new MobEffectInstance(
                        holder,
                        MobEffectInstance.INFINITE_DURATION,
                        amplifier,
                        false,
                        false,
                        true
                ));
            }
        });
    }

    /**
     * プレイヤーのキャッシュをクリアする（ログアウト時等）。
     */
    public static void clearCache(UUID uuid) {
        cache.remove(uuid);
    }
}

