package com.hatsukaze.aegis.gui.base;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 汎用Menuベースクラス<br/>
 * - プレイヤーインベントリ36スロットの配置を共通化<br/>
 * - quickMoveStackの共通処理<br/>
 * - BlockEntityのインベントリ参照を保持<br/>
 *<br/>
 * 子クラスはコンストラクタでaddCustomSlots()を呼び出して<br/>
 * カスタムスロットを追加するだけでOK、パーツかちっとはめるみたいで楽<br/>
 */
public abstract class BaseModMenu extends AbstractContainerMenu {

    /** BlockEntity側のインベントリ */
    protected final ItemStackHandler blockInventory;

    protected final ContainerData containerData;

    private int customSlotCount = 0;

    // プレイヤーインベントリの描画位置 バニラ標準
    private static final int PLAYER_INV_START_X = 8;
    private static final int PLAYER_INV_START_Y = 84;
    private static final int HOTBAR_START_Y = 142;
    private static final int SLOT_SIZE = 18;

    /**
     * サーバー側コンストラクタ。
     * BlockEntityのインベントリとContainerDataを受け取る。
     *
     * @param menuType       MenuType（Register層から）
     * @param containerId    ID
     * @param playerInventory プレイヤーインベントリ
     * @param blockInventory BlockEntityのItemStackHandler
     * @param containerData  同期するint値（不要ならnull）
     * @param dataSlotCount  ContainerDataのスロット数（containerDataがnullの場合に使用）
     */
    protected BaseModMenu(MenuType<?> menuType, int containerId,
                          Inventory playerInventory,
                          ItemStackHandler blockInventory,
                          @Nullable ContainerData containerData,
                          int dataSlotCount) {
        super(menuType, containerId);
        this.blockInventory = blockInventory;
        this.containerData = containerData != null ? containerData : new SimpleContainerData(dataSlotCount);

        // ContainerDataをメニューに登録（サーバー→クライアント自動同期）
        if (dataSlotCount > 0) {
            addDataSlots(this.containerData);
        }
    }

    // ========== スロット配置 ==========

    /**
     * 子クラスが呼ぶ: カスタムスロットを追加した後、プレイヤーインベントリを配置する。
     * 呼び出し順序:
     *   1. addCustomSlots() で独自スロット追加
     *   2. addPlayerInventory() でプレイヤーインベントリ追加
     *
     * @param playerInventory プレイヤーインベントリ
     * @param invStartY       プレイヤーインベントリ開始Y座標
     * @param hotbarStartY    ホットバー開始Y座標
     */
    protected void addPlayerInventory(Inventory playerInventory, int invStartY, int hotbarStartY) {
        // プレイヤーインベントリ（3行 × 9列 = 27スロット）
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory,
                        col + row * 9 + 9,  // スロットインデックス: 9〜35
                        PLAYER_INV_START_X + col * SLOT_SIZE,
                        invStartY + row * SLOT_SIZE));
            }
        }

        // ホットバー（9スロット）
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory,
                    col,  // スロットインデックス: 0〜8
                    PLAYER_INV_START_X + col * SLOT_SIZE,
                    hotbarStartY));
        }
    }
    /**
     * mayPlace()等をオーバーライドしたSlotItemHandlerのサブクラスを使うときに
     */
    protected Slot addCustomSlot(Slot slot) {
        customSlotCount++;
        return addSlot(slot);
    }

    /**
     * プレイヤーインベントリ配置,overloadで描画座標の位置変更可能
     */
    protected void addPlayerInventory(Inventory playerInventory) {
        addPlayerInventory(playerInventory, PLAYER_INV_START_Y, HOTBAR_START_Y);
    }

    protected Slot addCustomSlot(ItemStackHandler handler, int index, int x, int y) {
        customSlotCount++;
        return addSlot(new SlotItemHandler(handler, index, x, y));
    }

    // ========== quickMoveStack（Shift+クリック） ==========

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);

        if (slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            result = slotStack.copy();

            // カスタムスロット → プレイヤーインベントリへ移動
            if (slotIndex < customSlotCount) {
                if (!moveItemStackTo(slotStack, customSlotCount, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            }
            // プレイヤーインベントリ → カスタムスロットへ移動
            else {
                if (!moveItemStackTo(slotStack, 0, customSlotCount, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (slotStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return result;
    }

    // ========== stillValid ==========

    @Override
    public boolean stillValid(Player player) {
        // デフォルト: 常にtrue。子クラスで距離チェック等に変更可能。
        return true;
    }

    // ========== ContainerDataアクセス ==========

    /**
     * 子クラスがContainerDataの値を取得するためのヘルパー。
     */
    protected int getData(int index) {
        return containerData.get(index);
    }
}