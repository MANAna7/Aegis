package com.hatsukaze.aegis.register;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.gui.runedecoder.RuneDecoderMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModGuiRegister {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Aegis.MODID);

    public static final DeferredHolder<MenuType<?>,MenuType<RuneDecoderMenu>>
            RUNE_DECODER = MENUS.register("rune_decoder",
            () -> IMenuTypeExtension.create(RuneDecoderMenu::new));
}
