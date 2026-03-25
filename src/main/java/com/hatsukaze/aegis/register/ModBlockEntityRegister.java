package com.hatsukaze.aegis.register;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.block.runedecoder.RuneDecoderBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntityRegister {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITYS =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Aegis.MODID);

    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<RuneDecoderBlockEntity>>
        RUNE_DECODER = BLOCK_ENTITYS.register("rune_decoder",
            () -> BlockEntityType.Builder.of(
                    RuneDecoderBlockEntity::new,
                    ModBlockRegister.RUNE_DECODER.get()
            ).build(null));
}
