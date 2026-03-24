package com.hatsukaze.aegis.block.base;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 汎用BlockEntityベースクラス<br/>
 *
 * 子クラスで実装すること:<br/>
 * 1.コンストラクタでスロット数を渡す<br/>
 * 2.createMenu()とgetDisplayName()を実装<br/>
 */
public abstract class BaseModBlockEntity extends BlockEntity implements MenuProvider {

    protected final ItemStackHandler inventory;

    /**
     * @param type      BlockEntityType（Register層から）
     * @param pos       座標
     * @param state     ステート
     * @param slotCount インベントリのスロット数
     */
    protected BaseModBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slotCount) {
        super(type, pos, state);
        this.inventory = new ItemStackHandler(slotCount) {
            @Override
            protected void onContentsChanged(int slot) {
                // インベントリ変更時にワールドへ通知
                setChanged();
                if (level != null && !level.isClientSide()) {
                    // クライアントへブロック更新を送信（BlockEntityRendererの反映用）
                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                }
            }
        };
    }

    // ========== インベントリアクセス ==========

    /**
     * 外部からインベントリを取得する
     */
    public ItemStackHandler getInventory() {
        return this.inventory;
    }

    // ========== NBT保存/読み込み ==========

    // NBTキー、これを参照してNBTキーに紐づいてるNBTデータを取得できる
    private static final String INVENTORY_TAG = "Inventory";

    // ブロック内のNBTを保存する、保存しないと閉じたときに消えちゃう
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(INVENTORY_TAG, inventory.serializeNBT(registries));
        saveExtra(tag, registries);
    }

    // そして保存したもののロード
    // オーバーライド先のloadAdditionalはワールドデータからblockEntityの状態を復元するタイミングで発火
    // チャンクロード時とか
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        // InventoryっていうNBTキーをブロックエンティティが持っているかどうか
        if (tag.contains(INVENTORY_TAG)) {
            // NBTをデシリアライズ、NBT(バイト列)をオブジェクト型に戻す処理
            // NBTってバイナリのBだったんだね…
            // でも確かにセーブデータはバイナリファイルだし、ゲーム内に保存ってそういうことなのかと感動
            inventory.deserializeNBT(registries, tag.getCompound(INVENTORY_TAG));
        }
        loadExtra(tag, registries);
    }

    // ========== 継承用メソッド、ひな形のみ実装 ==========
    /**
     * 子クラスが追加データを保存したい場合にオーバーライド。
     * インベントリの保存は基底クラスが行うため、それ以外のデータのみ記述する。
     */
    protected void saveExtra(CompoundTag tag, HolderLookup.Provider registries) {
        // デフォルトは何もしない
    }

    /**
     * 子クラスが追加データを読み込みたい場合にオーバーライド。
     */
    protected void loadExtra(CompoundTag tag, HolderLookup.Provider registries) {
        // デフォルトは何もしない
    }

    // ========== クライアント同期 ==========

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        // 呼び出されて保存処理を走らせる
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // ========== MenuProvider ==========

    @Override
    public abstract Component getDisplayName();

    @Nullable
    @Override
    public abstract AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player);
}