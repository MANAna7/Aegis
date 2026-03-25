package com.hatsukaze.aegis.block.runedecoder;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * ルーン解読台ブロック。<br/>
 * 将来: 2ブロック構造（ベッド方式）+ FACING/PARTプロパティに拡張予定。
 */
 //BaseEntityBlockを継承しているため、newBlockEntity()でBlockEntityを返せば自動的にBlockEntity持ちブロックになる
public class RuneDecoderBlock extends BaseEntityBlock {

    public static final MapCodec<RuneDecoderBlock> CODEC = simpleCodec(RuneDecoderBlock::new);

    public RuneDecoderBlock(Properties properties) {
        super(properties);
    }

    //MAP型のコーデック（コーデックはネットに流すためにJSON化するやつ多分）
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    // ========== BlockEntity生成 ==========

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RuneDecoderBlockEntity(pos, state);
    }

    // ========== 描画形状 ==========

    /**
     * MODEL を返すことで、通常のブロックモデルとして描画される。
     * BaseEntityBlockのデフォルトはINVISIBLEなので、明示的に指定が必要。
     * 将来BlockEntityRendererでカスタム描画する場合もMODELのままでOK。
     */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    // ========== 右クリック → GUI表示 ==========

    /**
     * プレイヤーが素手（またはアイテム未使用）で右クリックしたときに呼ばれる。
     * サーバー側でのみMenuを開く。
     *
     * useWithoutItem: アイテムを使わない右クリック（1.21.1のAPI）
     * ※ useItemOn とは別。アイテム持ちで右クリックした場合はuseItemOnが先に呼ばれる。
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof RuneDecoderBlockEntity runeDecoder) {
                // サーバー側でGUIを開く
                // openMenu()がMenuProviderのcreateMenu()を呼び、
                // クライアントにパケットが飛んでScreenが開く
                serverPlayer.openMenu(runeDecoder, pos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    // ========== TODO: 2ブロック構造への拡張 ==========
    // - PART (HEAD/FOOT) プロパティ追加
    // - FACING (NORTH/SOUTH/EAST/WEST) プロパティ追加
    // - setPlacedBy() でサブブロック設置
    // - playerWillDestroy() でサブブロック連動破壊
    // - getStateForPlacement() で設置方向決定
}