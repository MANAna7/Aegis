package com.hatsukaze.aegis.gui.runedecoder;

import com.hatsukaze.aegis.gui.base.BaseModMenu;
import com.hatsukaze.aegis.register.ModGuiRegister;
import com.hatsukaze.aegis.register.ModItemRegister;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class RuneDecoderMenu extends BaseModMenu {

    private static final int DATA_SLOT_COUNT = 0;
    private final ContainerLevelAccess access;

    // ========== サーバー側コンストラクタ ==========

    /**
     * BlockEntityのcreateMenu()から呼ばれる。
     * 実際のインベントリを直接参照する。
     *
     * @param containerId     コンテナID（NeoForgeが自動採番）
     * @param playerInventory プレイヤーインベントリ
     * @param blockInventory  BlockEntityのItemStackHandler（実データ）
     * @param pos             ブロック座標（距離チェック + クライアントへの通知用）
     */
    public RuneDecoderMenu(int containerId, Inventory playerInventory,
                           ItemStackHandler blockInventory, BlockPos pos) {
        super(ModGuiRegister.RUNE_DECODER.get(), containerId,
                playerInventory, blockInventory, null, DATA_SLOT_COUNT);

        this.access = ContainerLevelAccess.create(playerInventory.player.level(), pos);

        // ── カスタムスロット: 石板INPUT ──
        addTabletSlot(blockInventory);

        // ── プレイヤーインベントリ（36スロット） ──
        addPlayerInventory(playerInventory);
    }

    // ========== クライアント側コンストラクタ ==========

    /**
     * MenuType登録時にIMenuTypeExtension.typed()で指定するファクトリーから呼ばれる。
     * NeoForgeがネットワーク経由でこのコンストラクタを使ってクライアント側Menuを生成する。
     * サーバーからの受取口みたいなもの
     * @param containerId     コンテナID
     * @param playerInventory プレイヤーインベントリ
     * @param extraData       サーバーから送られる追加データ（BlockPos）
     */
    public RuneDecoderMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        super(ModGuiRegister.RUNE_DECODER.get(), containerId,
                playerInventory,
                new ItemStackHandler(1),  // 空のインベントリ（サーバーから同期される）
                null, DATA_SLOT_COUNT);

        BlockPos pos = extraData.readBlockPos();
        this.access = ContainerLevelAccess.create(playerInventory.player.level(), pos);

        // ── カスタムスロット: 石板INPUT ──
        addTabletSlot(this.blockInventory);

        // ── プレイヤーインベントリ（36スロット） ──
        addPlayerInventory(playerInventory);
    }

    // ========== スロット定義 ==========

    /**
     * 石板専用スロットを追加する。
     * mayPlace()をオーバーライドして、石板アイテムのみ受け付ける。
     *
     * @param handler インベントリ（サーバー: BlockEntityの実データ / クライアント: 空）
     */
    private void addTabletSlot(ItemStackHandler handler) {
        // 座標(80, 35)はGUIテクスチャ上のスロット位置（仮値、テクスチャに合わせて調整）
        addSlot(new SlotItemHandler(handler, 0, 80, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                // 石板アイテムのみ配置可能
                return stack.is(ModItemRegister.RUNE_TABLET.get());
            }

            @Override
            public int getMaxStackSize() {
                // 石板は1枚ずつ
                return 1;
            }
        });
    }

    // ========== stillValid ==========

    @Override
    public boolean stillValid(Player player) {
        // プレイヤーがブロックから8ブロック以内にいるかチェック
        // 離れすぎたらGUIが自動で閉じる（バニラ作法）
        return stillValid(this.access, player,
                com.hatsukaze.aegis.register.ModBlockRegister.BLOCKS.getEntries().stream()
                        .findFirst().map(holder -> holder.get()).orElse(null));
    }
}