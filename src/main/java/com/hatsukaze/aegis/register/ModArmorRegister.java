package com.hatsukaze.aegis.register;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.armor.AegisArmorItem;
import com.hatsukaze.aegis.armor.AegisArmorMaterials;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModArmorRegister {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Aegis.MODID);

    //factory
    private static Supplier<Item> registerArmor(String name , ArmorItem.Type type){
        return ITEMS.register(name,() -> new AegisArmorItem(
                AegisArmorMaterials.PHANTOM, type, new Item.Properties()
        ));
    }

    // --- ファントム防具セット ---
    public static final Supplier<Item> PHANTOM_HELMET =
            registerArmor("phantom_helmet", ArmorItem.Type.HELMET);
    public static final Supplier<Item> PHANTOM_CHESTPLATE =
            registerArmor("phantom_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final Supplier<Item> PHANTOM_LEGGINGS =
            registerArmor("phantom_leggings", ArmorItem.Type.LEGGINGS);
    public static final Supplier<Item> PHANTOM_BOOTS =
            registerArmor("phantom_boots", ArmorItem.Type.BOOTS);

}
