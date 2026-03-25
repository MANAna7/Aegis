package com.hatsukaze.aegis.register;

import com.hatsukaze.aegis.Aegis;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabRegister {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Aegis.MODID);

    public static final Supplier<CreativeModeTab> AEGIS_TAB = CREATIVE_MODE_TABS.register("aegis_tab",
            () -> CreativeModeTab.builder()
                    //タイトル
                    .title(Component.translatable("Aegis-armor"))
                    //アイコン
                    .icon(() -> new ItemStack(ModArmorRegister.PHANTOM_HELMET.get()))
                    //登録するアイテムたちを並べる
                    .displayItems((params, output) -> {

                        // --- ファントム防具 ---
                        output.accept(ModArmorRegister.PHANTOM_HELMET.get());
                        output.accept(ModArmorRegister.PHANTOM_CHESTPLATE.get());
                        output.accept(ModArmorRegister.PHANTOM_LEGGINGS.get());
                        output.accept(ModArmorRegister.PHANTOM_BOOTS.get());
                        // 新アイテムはここに追加、こういう感じ↓
                        output.accept(ModItemRegister.RUNE_TABLET.get());
                        output.accept(ModItemRegister.RUNE_DECODER_ITEM.get());
                    })
                    .build());
}