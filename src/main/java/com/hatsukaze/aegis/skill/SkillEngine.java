package com.hatsukaze.aegis.skill;

import com.hatsukaze.aegis.register.ModArmorRegister;
import com.hatsukaze.aegis.register.ModEffectRegister;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * スキルポイント集計エンジン（スプリント1: ハードコード版）。
 *
 * Sprint 2でDataPack駆動に切り替える。
 * 現時点ではファントム防具 → attack_boost のマッピングをハードコードしている。
 */
public class SkillEngine {

    // --- ハードコードされたスキルポイントマッピング（Sprint 2でDataPack駆動に移行） ---
    private static final Map<Item, Map<ResourceLocation, Integer>> HARDCODED_SKILLS = new HashMap<>();
    private static final ResourceLocation ATTACK_BOOST_ID =
            ResourceLocation.fromNamespaceAndPath("aegis", "attack_boost");

    static {
        Map<ResourceLocation, Integer> phantomSkills = Map.of(ATTACK_BOOST_ID, 2);
        // アイテムの参照はregister完了後に解決されるため、計算時にget()する
    }

    private static boolean initialized = false;
    /**
     * ハードコードマッピングの遅延初期化。
     * DeferredRegisterの解決後（ゲーム起動完了後）に初回呼び出しで構築。
     */
    private static void ensureInitialized() {
        if (initialized) return;
        initialized = true;

        Map<ResourceLocation, Integer> phantomSkills = Map.of(ATTACK_BOOST_ID, 2);
        HARDCODED_SKILLS.put(ModArmorRegister.PHANTOM_HELMET.get(), phantomSkills);
        HARDCODED_SKILLS.put(ModArmorRegister.PHANTOM_CHESTPLATE.get(), phantomSkills);
        HARDCODED_SKILLS.put(ModArmorRegister.PHANTOM_LEGGINGS.get(), phantomSkills);
        HARDCODED_SKILLS.put(ModArmorRegister.PHANTOM_BOOTS.get(), phantomSkills);
    }
    public static Map<ResourceLocation, Integer> getSkillsForItem(Item item) {
        ensureInitialized();
        return HARDCODED_SKILLS.get(item);
    }

    /**
     * プレイヤーの防具スロットを走査し、発動すべきエフェクトを返す。
     *
     * @return エフェクトHolder → amplifier のマップ
     */
    public static Map<Holder<MobEffect>, Integer> recalculate(Player player) {
        // 1. ポイント集計
        Map<ResourceLocation, Integer> totalPoints = new HashMap<>();

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;

            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            // Sprint 1: ファントム防具かどうか直接判定
            Item item = stack.getItem();
            if (isPhantomArmor(item)) {
                totalPoints.merge(ATTACK_BOOST_ID, 2, Integer::sum);
            }
        }

        // 2. 閾値判定 → エフェクトマップ生成
        Map<Holder<MobEffect>, Integer> activeEffects = new HashMap<>();

        Integer attackPoints = totalPoints.get(ATTACK_BOOST_ID);
        if (attackPoints != null) {
            if (attackPoints >= 10) {
                // Tier 2: amplifier 1
                activeEffects.put(ModEffectRegister.ATTACK_BOOST,1);
            } else if (attackPoints >= 5) {
                // Tier 1: amplifier 0
                activeEffects.put(ModEffectRegister.ATTACK_BOOST,0);
            }
        }

        return activeEffects;
    }

    private static boolean isPhantomArmor(Item item) {
        return item == ModArmorRegister.PHANTOM_HELMET.get()
                || item == ModArmorRegister.PHANTOM_CHESTPLATE.get()
                || item == ModArmorRegister.PHANTOM_LEGGINGS.get()
                || item == ModArmorRegister.PHANTOM_BOOTS.get();
    }
}