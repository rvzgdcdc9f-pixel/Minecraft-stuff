package com.example.bzflip;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

/** Draws the flip panel at Settings.hudX/Y with Settings.hudScale. */
public class HudRenderer {
    private static final int PAD = 4, LINE_H = 10;
    private static final int WHITE = 0xFFFFFFFF; // text colors are ARGB in modern versions

    /** Unscaled panel size in GUI pixels (before hudScale). */
    public static int[] measure(Minecraft mc) {
        List<String> lines = buildLines();
        int w = 0;
        for (String l : lines) w = Math.max(w, mc.font.width(l));
        return new int[]{w + PAD * 2, lines.size() * LINE_H + PAD * 2 - 1};
    }

    public static void render(GuiGraphicsExtractor graphics, Minecraft mc) {
        List<String> lines = buildLines();
        int[] size = measure(mc);

        graphics.pose().pushMatrix();
        graphics.pose().translate((float) Settings.hudX, (float) Settings.hudY);
        graphics.pose().scale(Settings.hudScale, Settings.hudScale);

        graphics.fill(0, 0, size[0], size[1], 0x90000000);
        int y = PAD;
        for (String l : lines) {
            graphics.text(mc.font, l, PAD, y, WHITE, true);
            y += LINE_H;
        }
        graphics.pose().popMatrix();
    }

    private static List<String> buildLines() {
        List<String> lines = new ArrayList<>();
        lines.add("§6§lBZ Flips §7(qty | profit | sell ETA | coins/h)");
        List<Flip> flips = BazaarService.getFlips();
        if (flips.isEmpty()) {
            lines.add("§7Loading...");
            return lines;
        }
        int rows = Math.min(Settings.hudRows, flips.size());
        for (int i = 0; i < rows; i++) {
            Flip f = flips.get(i);
            String eta = BzFlipMod.fmtMin(f.sellMinutes());
            lines.add(String.format("§e%s §7| §f%dx §7| §a+%s §7| §d%s §7| §b%s/h",
                    f.prettyName(), f.size(), BzFlipMod.fmt(f.totalProfit()), eta,
                    BzFlipMod.fmt(f.coinsPerHour())));
        }
        return lines;
    }
}
