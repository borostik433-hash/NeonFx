package ua.killfx;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

public class MenuScreen extends Screen {
    private static final int W = 300, H = 204;
    private static final int BG = 0xF0090B12, CARD = 0xFF111521, HOVER = 0xFF182038,
            BLUE = 0xFF2F7BFF, ON = 0xFF12244D, WHITE = 0xFFFFFFFF, GRAY = 0xFF7F8AA3;

    public MenuScreen() { super(Component.literal("NeonFX")); }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int x = left(), y = top();
        g.fill(0, 0, width, height, 0x90000000);
        g.fill(x - 1, y - 1, x + W + 1, y + H + 1, BLUE);
        g.fill(x, y, x + W, y + H, BG);
        g.drawString(font, "NEON", x + 10, y + 9, WHITE, true);
        g.drawString(font, "FX", x + 10 + font.width("NEON"), y + 9, BLUE, true);
        g.fill(x + 10, y + 22, x + W - 10, y + 23, BLUE);

        Effect[] all = Effect.values();
        for (int i = 0; i < all.length; i++) {
            int cx = x + 10 + (i % 2) * 143, cy = y + 30 + (i / 2) * 38;
            boolean selected = Config.effect == all[i];
            g.fill(cx, cy, cx + 137, cy + 34, selected ? ON : inside(mx, my, cx, cy, 137, 34) ? HOVER : CARD);
            if (selected) g.fill(cx, cy, cx + 2, cy + 34, BLUE);
            g.drawString(font, all[i].title, cx + 8, cy + 13, selected ? WHITE : GRAY, true);
            if (inside(mx, my, cx, cy, 137, 34))
                g.drawCenteredString(font, all[i].info, width / 2, y + H + 6, WHITE);
        }

        String q = Config.quality == 1 ? "Мало" : Config.quality == 2 ? "Норм" : "Много";
        button(g, mx, my, x + 10, y + 148, 90, Config.enabled ? "Вкл" : "Выкл", Config.enabled);
        button(g, mx, my, x + 105, y + 148, 90, "Частицы: " + q, false);
        button(g, mx, my, x + 200, y + 148, 90, Config.onlyMine ? "Мои удары" : "Все смерти", false);
        button(g, mx, my, x + 10, y + 174, 280, "Посмотреть эффект", true);
        super.render(g, mx, my, delta);
    }

    private void button(GuiGraphics g, int mx, int my, int x, int y, int w, String text, boolean active) {
        g.fill(x, y, x + w, y + 20, active ? ON : inside(mx, my, x, y, w, 20) ? HOVER : CARD);
        g.fill(x, y + 19, x + w, y + 20, BLUE);
        g.drawCenteredString(font, text, x + w / 2, y + 6, WHITE);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = left(), y = top();
        Effect[] all = Effect.values();
        for (int i = 0; i < all.length; i++)
            if (inside(mx, my, x + 10 + (i % 2) * 143, y + 30 + (i / 2) * 38, 137, 34)) Config.effect = all[i];

        if (inside(mx, my, x + 10, y + 148, 90, 20)) Config.enabled = !Config.enabled;
        if (inside(mx, my, x + 105, y + 148, 90, 20)) Config.quality = Config.quality % 3 + 1;
        if (inside(mx, my, x + 200, y + 148, 90, 20)) Config.onlyMine = !Config.onlyMine;
        if (inside(mx, my, x + 10, y + 174, 280, 20) && minecraft.player != null) {
            Vec3 look = minecraft.player.getLookAngle();
            Vec3 flat = new Vec3(look.x, 0, look.z).normalize().scale(4);
            KillFx.play(Config.effect, minecraft.player.position().add(flat));
            onClose();
        }
        Config.save();
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
