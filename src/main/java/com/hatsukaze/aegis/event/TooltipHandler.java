package com.hatsukaze.aegis.event;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.skill.SkillEngine;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.Map;

@EventBusSubscriber(modid = Aegis.MODID)
public class TooltipHandler {
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        Item item = event.getItemStack().getItem();
        Map<ResourceLocation, Integer> skills = SkillEngine.getSkillsForItem(item);

        if (skills == null || skills.isEmpty()) return;

        // 空行 + ヘッダー
        event.getToolTip().add(Component.empty());
        event.getToolTip().add(
                Component.translatable("tooltip.aegis.skill_points")
                        .withStyle(ChatFormatting.GRAY)
        );

        // 各スキルポイントを表示
        skills.forEach((skillId, points) -> {
            // skillId (例: aegis:attack_boost) → 翻訳キー (例: skill.aegis.attack_boost)
            String translationKey = "skill." + skillId.getNamespace() + "." + skillId.getPath();

            event.getToolTip().add(
                    Component.literal("")
                            .append(Component.literal("+" + points + " ")
                                    .withStyle(ChatFormatting.BLUE))
                            .append(Component.translatable(translationKey)
                                    .withStyle(ChatFormatting.BLUE))

            );
        });
    }
}
