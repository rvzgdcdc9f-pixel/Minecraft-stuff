package com.example.bzflip;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Edit screen: drag the panel, scroll to resize, R to reset, Esc to save & close. */
public class MoveHudScreen extends Screen {
    private boolean dragging = false;
    private double grabDx, grabDy;

    public MoveHudScreen() { super(Component.literal("Move BZ HUD")); }

    private int panelW() { return Math.round(HudRenderer.measure(minecraft)[0] * Settings.hudScale); }
    private int panelH() { return Math.round(HudRenderer.measure(minecraft)[1] * Settings.hudScale); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x60000000); // dim background

        HudRenderer.render(graphics, minecraft);

        // Outline around the panel (x, y, width, height, color)
        int color = dragging ? 0xFF55FF55 : 0xFFFFFFFF;
        graphics.outline(Settings.hudX - 1, Settings.hudY - 1, panelW() + 2, panelH() + 2, color);

        String help = "§eDrag to move  §7|  §eScroll to resize (" + String.format("%.1fx", Settings.hudScale)
                + ")  §7|  §eR to reset  §7|  §eEsc to save";
        graphics.text(font, help, (width - font.width(help)) / 2, height - 20, 0xFFFFFFFF, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (event.button() == 0 && mx >= Settings.hudX && mx <= Settings.hudX + panelW()
                && my >= Settings.hudY && my <= Settings.hudY + panelH()) {
            dragging = true;
            grabDx = mx - Settings.hudX;
            grabDy = my - Settings.hudY;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging) {
            Settings.hudX = (int) Math.max(0, Math.min(width - panelW(), event.x() - grabDx));
            Settings.hudY = (int) Math.max(0, Math.min(height - panelH(), event.y() - grabDy));
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        float s = Settings.hudScale + (scrollY > 0 ? 0.1f : -0.1f);
        Settings.hudScale = Math.max(0.5f, Math.min(3.0f, Math.round(s * 10) / 10f));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_R) {
            Settings.hudX = 6; Settings.hudY = 6; Settings.hudScale = 1.0f;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        ConfigIO.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
