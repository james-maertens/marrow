package com.marrow.mc264;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.resources.ResourceKey;

/** Regression checks for the native targeted-block F3 entry defaults. */
public final class Mc264DebugScreenTest {
    private static int checks;

    private Mc264DebugScreenTest() {}

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError("[Mc264DebugScreenTest] " + message);
        }
    }

    public static void main(String[] args) {
        ClassLoader loader = Mc264DebugScreenTest.class.getClassLoader();
        if (loader.getResource("io/netty/handler/codec/EncoderException.class") == null
            || loader.getResource("com/mojang/logging/LogUtils.class") == null) {
            System.out.println("[Mc264DebugScreenTest] SKIP (requires full Minecraft runtime classpath)");
            return;
        }
        Mc264DebugScreen.onBeforeRebuildEntryList(null);

        Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> statuses = new HashMap<>(
            DebugScreenEntries.PROFILES.get(DebugScreenProfile.DEFAULT));
        Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> original = new HashMap<>(statuses);
        Mc264DebugScreen.onBeforeRebuildEntryList(statuses);
        check(statuses.get(DebugScreenEntries.LOOKING_AT_BLOCK_STATE) == DebugScreenEntryStatus.IN_OVERLAY,
            "targeted block is enabled with no mod entries registered");
        for (var entry : original.entrySet()) {
            check(statuses.get(entry.getKey()) == entry.getValue(), "preserved default " + entry.getKey());
        }
        Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> seeded = new HashMap<>(statuses);
        Mc264DebugScreen.onBeforeRebuildEntryList(statuses);
        check(statuses.equals(seeded), "rebuilding does not duplicate or change defaults");

        for (DebugScreenEntryStatus status : DebugScreenEntryStatus.values()) {
            statuses.put(DebugScreenEntries.LOOKING_AT_BLOCK_STATE, status);
            Mc264DebugScreen.onBeforeRebuildEntryList(statuses);
            check(statuses.get(DebugScreenEntries.LOOKING_AT_BLOCK_STATE) == status,
                "preserved explicit targeted-block status " + status);
        }

        statuses.clear();
        Mc264DebugScreen.onBeforeRebuildEntryList(statuses);
        check(statuses.get(DebugScreenEntries.LOOKING_AT_BLOCK_STATE) == DebugScreenEntryStatus.IN_OVERLAY,
            "empty profile receives targeted-block default");
        System.out.println("[Mc264DebugScreenTest] PASS (" + checks + " checks)");
    }
}
