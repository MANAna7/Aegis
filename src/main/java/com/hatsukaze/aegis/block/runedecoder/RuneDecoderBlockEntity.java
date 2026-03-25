package com.hatsukaze.aegis.block.runedecoder;

import com.hatsukaze.aegis.block.base.BaseModBlockEntity;
import com.hatsukaze.aegis.gui.runedecoder.RuneDecoderMenu;
import com.hatsukaze.aegis.register.ModBlockEntityRegister;
import com.hatsukaze.aegis.register.ModItemRegister;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * ルーン解読台のBlockEntity。
 *
 * - 石板用INPUTスロット1つ
 * - 石板アイテム（RUNE_TABLET）のみ受け付ける
 * - BaseModBlockEntityのインベントリ管理・NBT保存・クライアント同期を継承
 */
public class RuneDecoderBlockEntity extends BaseModBlockEntity {

    public static final int SLOT_COUNT = 1;
    /** 石板スロットのインデックス */
    public static final int TABLET_SLOT = 0;

    public RuneDecoderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityRegister.RUNE_DECODER.get(), pos, state, SLOT_COUNT);
    }

    // ========== インベントリ ==========

    /**
     * 石板アイテムのみ受け付けるバリデーション付きのItemStackHandler。
     * BaseModBlockEntityのコンストラクタで生成されるデフォルトのhandlerを
     * オーバーライドしたいが、superのコンストラクタで生成済みのため、
     * 代わりにcreateInventory()をオーバーライドする形にはしていない。
     *
     * → 代替策: isItemValid()をMenu側のSlotで制御する。
     *   SlotItemHandlerのサブクラスでmayPlace()をオーバーライドすれば、
     *   GUIからの不正アイテム挿入を防げる。
     *
     *   Hopperからの挿入制御が必要になったら、
     *   IItemHandler wrapper経由でisItemValid()を実装する。
     */

    /**
     * 石板が入っているかどうか。
     * BlockEntityRendererで石板表示の判定に使う。
     */
    public boolean hasTablet() {
        return !inventory.getStackInSlot(TABLET_SLOT).isEmpty();
    }

    /**
     * 石板のItemStackを取得する。
     * BlockEntityRendererでの描画用。
     */
    public ItemStack getTablet() {
        return inventory.getStackInSlot(TABLET_SLOT);
    }

    // ========== MenuProvider ==========

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.aegis.rune_decoder");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        // サーバー側コンストラクタ: 実際のインベントリを渡す
        return new RuneDecoderMenu(containerId, playerInventory, this.inventory, this.getBlockPos());
    }
}