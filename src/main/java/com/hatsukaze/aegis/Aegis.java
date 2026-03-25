package com.hatsukaze.aegis;

import com.hatsukaze.aegis.register.*;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(Aegis.MODID)
public class Aegis {
    public static final String MODID = "aegis";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Aegis(IEventBus modEventBus, ModContainer modContainer) {
        // --- Register層 ---
        ModBlockRegister.BLOCKS.register(modEventBus);
        ModBlockEntityRegister.BLOCK_ENTITYS.register(modEventBus);
        ModGuiRegister.MENUS.register(modEventBus);
        ModArmorRegister.ITEMS.register(modEventBus);
        //ModItemRegister.ITEMS.register(modEventBus);に使うデータコンポーネントだから、
        //参照されるものを先に登録しておいて処理の順番をきれいにそろえる！（一応）
        ModDataComponentRegister.DATA_COMPONENTS.register(modEventBus);
        ModItemRegister.ITEMS.register(modEventBus);
        ModEffectRegister.MOB_EFFECTS.register(modEventBus);
        ModCreativeTabRegister.CREATIVE_MODE_TABS.register(modEventBus);

        LOGGER.info("Aegis initialized");
    }
}