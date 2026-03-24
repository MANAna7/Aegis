package com.hatsukaze.aegis.event;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.skill.SkillEffectApplier;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

/**
 *　ミルク入りバケツを使用後に発火
 */
@EventBusSubscriber(modid = Aegis.MODID)
public class MilkBucketHandler {

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!event.getItem().is(Items.MILK_BUCKET)) return;

        // 1tick遅延で実行（牛乳のエフェクト除去が先に完了するのを待つ）
        player.getServer().execute(() -> {
            SkillEffectApplier.reapplyFromCache(player);
//            Aegis.LOGGER.debug("Reapplied skill effects after milk bucket for {}",
//                    player.getName().getString());
        });
    }
}