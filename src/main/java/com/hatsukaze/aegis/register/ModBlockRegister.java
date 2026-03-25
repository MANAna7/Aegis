package com.hatsukaze.aegis.register;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.block.runedecoder.RuneDecoderBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockRegister {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(Aegis.MODID);

    public static final DeferredBlock<RuneDecoderBlock> RUNE_DECODER =
            BLOCKS.register("rune_decoder",
                    () -> new RuneDecoderBlock(BlockBehaviour.Properties.of()
                            .strength(2F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.WOOD)
                    ));



}
