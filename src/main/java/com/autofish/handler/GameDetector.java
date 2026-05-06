package com.autofish.handler;

import com.autofish.AutoFishMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

/**
 * GameDetector
 * =============
 * CustomFishing (Paper plugin) ส่ง minigame UI มาทาง Title + Subtitle packet
 * ฝั่ง client จะเห็นเป็น font/bar พิเศษจาก resource pack
 *
 * วิธีที่ mod ทำงาน:
 *   1. Mixin intercept Title / Subtitle / ActionBar packets
 *   2. ตรวจว่าข้อความมี unicode ของ CustomFishing font หรือ keyword เกม
 *   3. ถ้าใช่ → swingHand() เพื่อส่ง SwingHandC2SPacket ไป server
 *      → server-side CustomFishing รับแล้วนับเป็น "กด" หรือ "interact"
 *   4. ทำซ้ำทุก PRESS_INTERVAL ticks จนกว่า title จะหายไป (game จบ)
 */
public final class GameDetector {

    // กี่ tick ระหว่างการกดแต่ละครั้ง (1 tick = 50ms)
    // ค่าต่ำ = กดบ่อย (ดี สำหรับเกม hold/drag)
    // ค่าสูง = กดนานขึ้น
    private static final int PRESS_INTERVAL = 3;  // ~150ms

    private static int  ticksSincePress = 0;
    private static boolean inGame       = false;

    private GameDetector() {}

    // ── เรียกจาก Mixin เมื่อ Title packet มา ─────────────────────────────

    public static void onTitle(MinecraftClient mc, Text title) {
        if (!AutoFishMod.enabled) return;
        if (isGameText(title.getString())) {
            inGame = true;
        }
    }

    // ── เรียกจาก Mixin เมื่อ Subtitle packet มา ──────────────────────────

    public static void onSubtitle(MinecraftClient mc, Text subtitle) {
        if (!AutoFishMod.enabled) return;
        if (inGame || isGameText(subtitle.getString())) {
            inGame = true;
        }
    }

    // ── เรียกจาก Mixin เมื่อ ActionBar packet มา ─────────────────────────

    public static void onActionBar(MinecraftClient mc, Text msg) {
        if (!AutoFishMod.enabled) return;
        if (inGame || isGameText(msg.getString())) {
            inGame = true;
        }
    }

    // ── เรียกจาก Mixin เมื่อ ClearTitle packet มา ────────────────────────

    public static void onTitleClear() {
        inGame = false;
    }

    // ── เรียกทุก client tick จาก AutoFishMod ─────────────────────────────

    public static void tick(MinecraftClient mc) {
        if (!AutoFishMod.enabled || !inGame) return;
        if (mc.player == null) return;

        ticksSincePress++;
        if (ticksSincePress >= PRESS_INTERVAL) {
            ticksSincePress = 0;
            // swing main hand → server รับเป็น "กด"
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    // ── ตรวจว่าข้อความเป็นของ CustomFishing minigame ─────────────────────

    /**
     * CustomFishing ใช้ font resource pack ที่มี unicode Private Use Area
     * (U+E000–U+F8FF) สำหรับ render bar/UI ของ minigame
     * ข้อความ subtitle จะเต็มไปด้วย chars เหล่านี้
     */
    private static boolean isGameText(String text) {
        if (text == null || text.isBlank()) return false;

        // 1. Unicode Private Use Area (CustomFishing font chars)
        for (char c : text.toCharArray()) {
            if (c >= '\uE000' && c <= '\uF8FF') return true;
            if (c >= '\uB000')                  return true;  // extended range บาง version
        }

        // 2. Keywords จาก CustomFishing default config
        String lo = text.toLowerCase();
        return lo.contains("reel in")
            || lo.contains("critical")
            || lo.contains("biting")
            || lo.contains("catch the fish")
            || lo.contains("fishing game")
            || lo.contains("hold")
            || lo.contains("drag");
    }
}
