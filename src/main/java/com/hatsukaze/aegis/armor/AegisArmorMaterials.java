package com.hatsukaze.aegis.armor;

import com.hatsukaze.aegis.Aegis;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public class AegisArmorMaterials {

    public static final Holder<ArmorMaterial> PHANTOM = register("phantom",
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.HELMET, 2);
                map.put(ArmorItem.Type.CHESTPLATE, 5);
                map.put(ArmorItem.Type.LEGGINGS, 4);
                map.put(ArmorItem.Type.BOOTS, 1);
            }),
            15,                           // enchantment value
            SoundEvents.ARMOR_EQUIP_LEATHER,            // equip sound
            0.0F,                                       // toughness
            0.0F,                                       // knockback resistance
            () -> Ingredient.of(Items.PHANTOM_MEMBRANE) // repair ingredient
    );

    private static Holder<ArmorMaterial> register(
            String name,
            EnumMap<ArmorItem.Type, Integer> defense,
            int enchantmentValue,
            Holder<SoundEvent> equipSound,
            float toughness,
            float knockbackResistance,
            Supplier<Ingredient> repairIngredient
    ) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Aegis.MODID, name);

        // defense map → List<ArmorMaterial.Layer>
        List<ArmorMaterial.Layer> layers = List.of(new ArmorMaterial.Layer(id));

        return Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, id,
                new ArmorMaterial(defense, enchantmentValue, equipSound, repairIngredient,
                        layers, toughness, knockbackResistance));
    }
}