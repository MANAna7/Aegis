package com.hatsukaze.aegis.gui.base;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * 汎用Screenベースクラス。<br/>
 * - 背景テクスチャの描画を共通化<br/>
 * - ラベル描画の共通化
 * @param <T> 対応するMenuの型（BaseModMenu継承）
 */
//子クラスはgetBackgroundTexture()でテクスチャ指定とrenderCustom()でカスタムUI部分を描画するだけでOK
public abstract class BaseModScreen<T extends BaseModMenu> extends AbstractContainerScreen<T> {

    /**
     * @param menu            Menuのインスタンス
     * @param playerInventory プレイヤーインベントリ
     * @param title           GUI上部に表示されるタイトル
     */
    public BaseModScreen(T menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    // ========== テクスチャ定義 ==========

    /**
     * 子クラスで背景テクスチャのResourceLocationを返す。<br/>
     * ex: ResourceLocation.fromNamespaceAndPath("aegis", "textures/gui/rune_decoder.png")
     */
    protected abstract ResourceLocation getBackgroundTexture();

    /**
     * 背景テクスチャのサイズ。バニラ標準は256x256。<br/>
     */
    protected int getTextureWidth() {
        return 256;
    }
    protected int getTextureHeight() {
        return 256;
    }

    // ========== 描画 ==========

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, getBackgroundTexture());

        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(getBackgroundTexture(), x, y, 0, 0,
                imageWidth, imageHeight,
                getTextureWidth(), getTextureHeight());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // 背景の暗転
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        // 親クラスの描画（renderBg + スロット + ラベル）
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        // カスタムUI描画（子クラスが実装）
        renderCustom(guiGraphics, mouseX, mouseY, partialTick);
        // ツールチップ（アイテムにマウスホバーしたとき）
        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    /**
     * カスタムUIを描画するためのフック<br/>
     * ボタン、テキスト、アイコン等の独自要素はここで描画
     */
    protected void renderCustom(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // デフォルトは何もしない
    }

    // ========== レイアウト調整 ==========

    /**
     * GUIサイズを変更したい場合、子クラスのコンストラクタで
     * imageWidth / imageHeight を書き換える。
     *
     * 例:
     *   public RuneDecoderScreen(...) {
     *       super(menu, playerInventory, title);
     *       this.imageWidth = 200;
     *       this.imageHeight = 180;
     *   }
     */
}