package com.hatsukaze.aegis.register;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.component.ArmorRuneData;
import com.hatsukaze.aegis.component.TabletRuneData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponentRegister {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Aegis.MODID);

    // ルーン石板用のデータコンポーネントをゲーム内に登録する、DeferredHolderで行う！
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TabletRuneData>> TABLET_RUNE =
            DATA_COMPONENTS.register("tablet_rune",
                    () -> DataComponentType.<TabletRuneData>builder()
                            .persistent(TabletRuneData.CODEC)
                            .networkSynchronized(TabletRuneData.STREAM_CODEC)
                            .build()
            );

    // こっちは防具ルーン用のデータコンポーネント用の登録クラス、やっぱりHolderで実装するみたいだね
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ArmorRuneData>> ARMOR_RUNE =
            DATA_COMPONENTS.register("armor_rune",
                    () -> DataComponentType.<ArmorRuneData>builder()
                            .persistent(ArmorRuneData.CODEC)
                            .networkSynchronized(ArmorRuneData.STREAM_CODEC)
                            .build()
            );
}
