package com.hatsukaze.aegis.rune;

import com.hatsukaze.aegis.component.TabletRuneData;
import com.hatsukaze.aegis.component.TabletRuneData.TabletState;
import net.minecraft.resources.ResourceLocation;
import com.hatsukaze.aegis.register.ModDataComponentRegister;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * ルーン石板アイテム。
 *<br/>
 * 右クリック: 次の1文字を解読（seedベースの決定論的ランダム）<br/>
 * しゃがみ右クリック: 現在の文字列でスキルを確定<br/>
 *
 * 状態遷移: UNDECODED → DECODING → CONFIRMED<br/>
 * ハズレの場合: 石板消滅
 */
public class RuneTabletItem extends Item {

    private static final Logger LOGGER = LoggerFactory.getLogger(RuneTabletItem.class);

    // ルーン文字の候補。seedから選ばれる。
    // 将来的にはDataPack駆動にする。
    private static final List<String> RUNE_CHARS = List.of(
            "ル", "ア", "ケ", "ナ", "グ", "カ", "ス", "イ"
    );

    private final RuneRegistry runeRegistry;

    public RuneTabletItem(Properties properties, RuneRegistry runeRegistry) {
        super(properties);
        this.runeRegistry = runeRegistry;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        // メインハンドのみ（二重発火防止）
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        }

        //プレイヤーのメインハンドのアイテムを取得
        ItemStack stack = player.getItemInHand(hand);

        // サーバー側のみ処理
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }

        // DataComponent取得
        TabletRuneData data = getTabletData(stack);
        if (data == null) {
            LOGGER.debug("[Aegis] RuneTablet: No TabletRuneData on stack");
            return InteractionResultHolder.fail(stack);
        }

        // seed=0（デフォルト仮値）なら初回使用時にランダムseedを付与
        // TODO: 将来クラフトレシピで生成時に正式なseedを付与する
        if (data.seed() == 0L) {
            long newSeed = level.getRandom().nextLong();
            data = new TabletRuneData(newSeed, data.inkType(), data.state(), data.decodedRunes(), data.confirmedSkill());
            setTabletData(stack, data);
            LOGGER.debug("[Aegis] RuneTablet: Initialized seed={}", newSeed);
        }

        // 確定済みなら何もしない
        if (data.state() == TabletState.CONFIRMED) {
            LOGGER.debug("[Aegis] RuneTablet: Already confirmed - {}", data.confirmedSkill());
            return InteractionResultHolder.pass(stack);
        }

        // しゃがみ → 確定処理
        if (player.isShiftKeyDown()) {
            return handleConfirm(stack, data, player);
        }

        // 通常右クリック → 解読処理
        return handleDecode(stack, data, player);
    }

    /**
     * 解読処理。seedベースで次の1文字を決定し、石板データを更新する。
     */
    private InteractionResultHolder<ItemStack> handleDecode(ItemStack stack, TabletRuneData data, Player player) {
        // seedと現在の解読進行度から次の文字を決定論的に選ぶ
        String currentRunes = data.decodedRunes();
        String nextChar = pickNextChar(data.seed(), currentRunes.length());
        String newRunes = currentRunes + nextChar;

        // ハズレ判定
        if (runeRegistry.isDeadEnd(data.inkType(), newRunes)) {
            LOGGER.debug("[Aegis] RuneTablet: Dead end! runes={} - tablet destroyed", newRunes);
            stack.shrink(1);
            return InteractionResultHolder.consume(stack);
        }

        // 石板データ更新
        TabletRuneData updated = data.withNextRune(nextChar);
        setTabletData(stack, updated);

        // デバッグ情報
        Optional<RuneEntry> exact = runeRegistry.getExactMatch(data.inkType(), newRunes);
        int branches = runeRegistry.countBranches(data.inkType(), newRunes);

        LOGGER.debug("[Aegis] RuneTablet: Decoded [{}] | confirmable={} | branches ahead={}",
                newRunes,
                exact.map(e -> e.skillId() + " +" + e.points()).orElse("none"),
                branches);

        return InteractionResultHolder.success(stack);
    }

    /**
     * 確定処理。現在のdecodedRunesに一致するエントリがあればスキル確定。
     */
    private InteractionResultHolder<ItemStack> handleConfirm(ItemStack stack, TabletRuneData data, Player player) {
        String currentRunes = data.decodedRunes();

        // まだ1文字も解読してない
        if (currentRunes.isEmpty()) {
            LOGGER.debug("[Aegis] RuneTablet: Nothing decoded yet, cannot confirm");
            return InteractionResultHolder.fail(stack);
        }

        // 完全一致エントリを検索
        Optional<RuneEntry> match = runeRegistry.getExactMatch(data.inkType(), currentRunes);

        if (match.isEmpty()) {
            LOGGER.debug("[Aegis] RuneTablet: No skill at [{}], keep decoding or dead end", currentRunes);
            return InteractionResultHolder.fail(stack);
        }

        // スキル確定
        RuneEntry entry = match.get();
        TabletRuneData confirmed = data.withConfirmed(entry.skillId(), entry.points());
        setTabletData(stack, confirmed);

        LOGGER.debug("[Aegis] RuneTablet: CONFIRMED [{}] → {} +{}",
                currentRunes, entry.skillId(), entry.points());

        return InteractionResultHolder.success(stack);
    }

//    /**
//     * seedと解読段階からルーン文字を決定論的に選ぶ。
//     * 同じseed・同じ段階なら必ず同じ文字が返る。
//     */
//    private String pickNextChar(long seed, int step) {
//        Random random = new Random(seed ^ (step * 31L));
//        return RUNE_CHARS.get(random.nextInt(RUNE_CHARS.size()));
//    }
    /**
     * seedと解読段階からルーン文字を決定論的に選ぶ。
     * 同じseed・同じ段階なら必ず同じ文字が返る。
     * murmur風のビットミキシングでseedの偏りを防ぐ。
     */
    private String pickNextChar(long seed, int step) {
        long mixed = seed + step * 0x9E3779B97F4A7C15L; // golden ratio hash
        mixed ^= (mixed >>> 30);
        mixed *= 0xBF58476D1CE4E5B9L;
        mixed ^= (mixed >>> 27);
        mixed *= 0x94D049BB133111EBL;
        mixed ^= (mixed >>> 31);
        int index = (int) (Math.abs(mixed) % RUNE_CHARS.size());
        return RUNE_CHARS.get(index);
    }

    // ========== DataComponent仮アクセサ ==========
    // TODO: ModDataComponentRegisterにTABLET_RUNEを登録後、これらを差し替える

    // この辺のjava的解説,
    // ModDataComponentRegisterで登録してあるTABLET_RUNE、これ↓
    //    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TabletRuneData>> TABLET_RUNE ...
    // ModDataComponentRegisterは、<?>だけど DataComponentType<TabletRuneData>> って指定してるから、
    // 戻り値が自動的にTabletRuneDataになる。型未定から、型をちゃんと指定して実体化する…みたいなことをしてる
    @javax.annotation.Nullable
    private TabletRuneData getTabletData(ItemStack stack) {
        return stack.get(ModDataComponentRegister.TABLET_RUNE.get());    }

    private void setTabletData(ItemStack stack, TabletRuneData data) {
         stack.set(ModDataComponentRegister.TABLET_RUNE.get(), data);
    }
}