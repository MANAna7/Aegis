package com.hatsukaze.aegis.register;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.component.TabletRuneData;
import com.hatsukaze.aegis.rune.RuneRegistry;
import com.hatsukaze.aegis.rune.RuneTabletItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModItemRegister {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, Aegis.MODID);

    //instance,元のRuneRegistryがstaticfinalだから、コンストラクタじゃなくてstaticで初期化しないといけない
    public static final RuneRegistry RUNE_REGISTRY = new RuneRegistry();
    static {
        RUNE_REGISTRY.registerDefaults();
    }

    //これは石板アイテム自体のアイテム登録！外部で作ったRuneTabletItemクラスを使って、アイテム化登録をする
    public static final DeferredHolder<Item, RuneTabletItem> RUNE_TABLET =
            ITEMS.register("rune_tablet",
                    () -> new RuneTabletItem(
                            new Item.Properties().component(
                                    ModDataComponentRegister.TABLET_RUNE.get(),
                                    // TODO: seed=0は仮値。初回右クリック時にランダムで振り直す。
                                    //       将来クラフトレシピで石板生成時に正式なseedを付与する。
                                    TabletRuneData.createNew(0L,
                                            ResourceLocation.fromNamespaceAndPath("aegis", "ink_blaze"))
                            ),
                            RUNE_REGISTRY));

    private static <T extends Item> DeferredHolder<Item, T> register(String name, Supplier<T> item) {
        return ITEMS.register(name, item);
    }


}
