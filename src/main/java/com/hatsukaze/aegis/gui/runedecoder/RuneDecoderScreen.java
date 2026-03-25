package com.hatsukaze.aegis.gui.runedecoder;

import com.hatsukaze.aegis.Aegis;
import com.hatsukaze.aegis.gui.base.BaseModScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class RuneDecoderScreen extends BaseModScreen<RuneDecoderMenu> {

    // 仮のテクスチャ（バニラのディスペンサーを流用）
    // TODO: 専用テクスチャ作成後に差し替え
    private static final ResourceLocation TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/gui/container/dispenser.png");

    public RuneDecoderScreen(RuneDecoderMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        // GUIサイズはバニラ標準（176x166）のまま
        // 専用テクスチャ作成時に imageWidth / imageHeight を変更
    }

    @Override
    protected ResourceLocation getBackgroundTexture() {
        return TEXTURE;
    }

    // ========== TODO: カスタムUI ==========
    // @Override
    // protected void renderCustom(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    //     // 解読ボタン
    //     // 確定ボタン
    //     // ルーン文字列表示
    //     // 分岐数表示
    //     // 確定可能スキル表示
    // }
}