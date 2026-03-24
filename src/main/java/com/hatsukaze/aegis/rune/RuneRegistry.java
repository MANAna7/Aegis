package com.hatsukaze.aegis.rune;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class RuneRegistry {

    private static final Logger LOGGER = LoggerFactory.getLogger(RuneRegistry.class);

    // インク属性ID → そのインクに対応するルーンエントリ一覧、エントリー型のMAP（エントリーの辞書）を作成
    private final Map<ResourceLocation, List<RuneEntry>> entries = new HashMap<>();

    /**
     * エントリを1件登録する。
     */
    public void register(ResourceLocation inkType, RuneEntry entry) {
        entries.computeIfAbsent(inkType, k -> new ArrayList<>()).add(entry);
    }

    /**
     * 辞書をクリア
     */
    public void clear() {
        entries.clear();
    }

    /**
     * 完全一致検索
     */
    public Optional<RuneEntry> getExactMatch(ResourceLocation inkType, String runes) {
        return getEntriesForInk(inkType).stream()
                .filter(e -> e.runes().equals(runes))
                .findFirst();
    }

    /**
     * 分岐数カウント。この文字列より長いエントリがいくつあるか
     */
    public int countBranches(ResourceLocation inkType, String runes) {
        return (int) getEntriesForInk(inkType).stream()
                .filter(e -> e.runes().startsWith(runes) && e.runes().length() > runes.length())
                .count();
    }

    /**
     * この文字列がどのエントリのプレフィックスにもならない
     */
    public boolean isDeadEnd(ResourceLocation inkType, String runes) {
        List<RuneEntry> list = getEntriesForInk(inkType);
        for (RuneEntry e : list) {
            if (e.runes().equals(runes)) return false;
            if (e.runes().startsWith(runes)) return false;
        }
        return true;
    }

    /**
     * 指定インクのエントリ一覧を返す。なければ空リスト。
     */
    private List<RuneEntry> getEntriesForInk(ResourceLocation inkType) {
        return entries.getOrDefault(inkType, Collections.emptyList());
    }

    /**
     * テスト用ハードコードエントリ登録。
     */
    public void registerDefaults() {
        ResourceLocation blazeInk = ResourceLocation.fromNamespaceAndPath("aegis", "ink_blaze");

        register(blazeInk, new RuneEntry("ルア",     ResourceLocation.fromNamespaceAndPath("aegis", "attack_boost"),  2));
        register(blazeInk, new RuneEntry("ルグ",     ResourceLocation.fromNamespaceAndPath("aegis", "attack_boost"),  2));
        register(blazeInk, new RuneEntry("グア",     ResourceLocation.fromNamespaceAndPath("aegis", "attack_boost"),  2));
        register(blazeInk, new RuneEntry("ルル",     ResourceLocation.fromNamespaceAndPath("aegis", "attack_boost"),  2));
        register(blazeInk, new RuneEntry("グル",     ResourceLocation.fromNamespaceAndPath("aegis", "attack_boost"),  2));
        register(blazeInk, new RuneEntry("グカス",     ResourceLocation.fromNamespaceAndPath("aegis", "attack_boost"),  2));

        register(blazeInk, new RuneEntry("ルアケ",   ResourceLocation.fromNamespaceAndPath("aegis", "night_walker"),  2));
        register(blazeInk, new RuneEntry("ルアケナ", ResourceLocation.fromNamespaceAndPath("aegis", "stealth"),       5));
        register(blazeInk, new RuneEntry("ルアグ",   ResourceLocation.fromNamespaceAndPath("aegis", "defense_boost"), 2));
        register(blazeInk, new RuneEntry("カスル",   ResourceLocation.fromNamespaceAndPath("aegis", "attack_boost"),  2));
        register(blazeInk, new RuneEntry("ケルアス", ResourceLocation.fromNamespaceAndPath("aegis", "stealth"),       3));

        LOGGER.debug("[Aegis] RuneRegistry: Registered {} default entries for {}",
                getEntriesForInk(blazeInk).size(), blazeInk);
    }
}