package dev.voidx;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Random;

public class VoidMenu extends Screen {

    private final Random random = new Random(777);

    private final double[] starX = new double[160];
    private final double[] starY = new double[160];
    private final double[] starSpeed = new double[160];

    private int panelX;
    private int panelY;

    private final int panelWidth = 220;
    private final int panelHeight = 208;

    private long startTime;

    public VoidMenu() {
        super(Component.literal("VOID X"));

        for (int i = 0; i < starX.length; i++) {
            starX[i] = random.nextDouble();
            starY[i] = random.nextDouble();
            starSpeed[i] = 0.3 + random.nextDouble();
        }

        startTime = System.currentTimeMillis();
    }

    @Override
    protected void init() {

        panelX = Math.max(
            4,
            width - panelWidth - 18
        );

        panelY = (height - panelHeight) / 2;

        int x = panelX + 12;
        int y = panelY + 46;

        // Auto Crystal toggle
        addRenderableWidget(
            Button.builder(
                crystalText(),
                button -> {
                    VoidX.enabled = !VoidX.enabled;
                    button.setMessage(crystalText());
                }
            ).bounds(x, y, 196, 20).build()
        );

        // Auto Place toggle
        addRenderableWidget(
            Button.builder(
                placeText(),
                button -> {
                    VoidX.autoPlace = !VoidX.autoPlace;
                    button.setMessage(placeText());
                }
            ).bounds(x, y + 25, 196, 20).build()
        );

        // Auto Break toggle
        addRenderableWidget(
            Button.builder(
                breakText(),
                button -> {
                    VoidX.autoBreak = !VoidX.autoBreak;
                    button.setMessage(breakText());
                }
            ).bounds(x, y + 50, 196, 20).build()
        );

        // Decrease delay
        addRenderableWidget(
            Button.builder(
                Component.literal("§d-"),
                button -> {
                    VoidX.delay = Math.max(
                        0,
                        VoidX.delay - 50
                    );
                }
            ).bounds(x, y + 96, 38, 20).build()
        );

        // Increase delay
        addRenderableWidget(
            Button.builder(
                Component.literal("§d+"),
                button -> {
                    VoidX.delay = Math.min(
                        1000,
                        VoidX.delay + 50
                    );
                }
            ).bounds(x + 158, y + 96, 38, 20).build()
        );

        // Close menu
        addRenderableWidget(
            Button.builder(
                Component.literal("§dReturn to Game"),
                button -> onClose()
            ).bounds(x, y + 126, 196, 20).build()
        );
    }

    private Component crystalText() {
        return Component.literal(
            "Auto Crystal   " +
            (VoidX.enabled ? "§aON" : "§cOFF")
        );
    }

    private Component placeText() {
        return Component.literal(
            "Auto Place     " +
            (VoidX.autoPlace ? "§aON" : "§cOFF")
        );
    }

    private Component breakText() {
        return Component.literal(
            "Auto Break     " +
            (VoidX.autoBreak ? "§aON" : "§cOFF")
        );
    }

    @Override
    public void render(
        GuiGraphics graphics,
        int mouseX,
        int mouseY,
        float delta
    ) {

        double time =
            (System.currentTimeMillis() - startTime)
            / 1000.0;

        // Deep space background
        graphics.fillGradient(
            0,
            0,
            width,
            height,
            0xFF030108,
            0xFF100520
        );

        drawStars(graphics, time);

        int blackHoleX = Math.max(55, panelX / 2);
        int blackHoleY = height / 2;

        drawBlackHole(
            graphics,
            blackHoleX,
            blackHoleY,
            time
        );

        drawPanel(graphics, time);

        // Branding
        graphics.drawString(
            font,
            "§d§lV O I D  §f§lX",
            14,
            14,
            0xFFFFFFFF
        );

        graphics.drawString(
            font,
            "§8PREMIUM CLIENT",
            14,
            27,
            0xFFAAAAAA
        );

        // Bottom left version
        graphics.drawString(
            font,
            "§7VOID X §8| §d1.0.0",
            12,
            height - 24,
            0xFFFFFFFF
        );

        graphics.drawString(
            font,
            "§8Fabric 1.21.11",
            12,
            height - 13,
            0xFFAAAAAA
        );

        super.render(
            graphics,
            mouseX,
            mouseY,
            delta
        );
    }

    private void drawStars(
        GuiGraphics graphics,
        double time
    ) {

        for (int i = 0; i < starX.length; i++) {

            int x = (int) (
                (starX[i] * width
                + time * starSpeed[i] * 2)
                % width
            );

            int y = (int) (
                starY[i] * height
            );

            int alpha = (int) (
                130 + 100 * Math.sin(
                    time * starSpeed[i] + i
                )
            );

            int color =
                (alpha << 24) | 0xDCC6FF;

            int size = i % 12 == 0 ? 2 : 1;

            graphics.fill(
                x,
                y,
                x + size,
                y + size,
                color
            );
        }
    }

    private void drawBlackHole(
        GuiGraphics graphics,
        int cx,
        int cy,
        double time
    ) {

        int radius = Math.max(
            15,
            Math.min(
                36,
                Math.min(height / 7, panelX / 5)
            )
        );

        // Outer purple atmosphere
        for (int i = 26; i > 0; i--) {

            int glowRadius = radius + i;

            drawCircle(
                graphics,
                cx,
                cy,
                glowRadius,
                0x087B22FF
            );
        }

        // Rear accretion disk
        for (int layer = 0; layer < 10; layer++) {

            double orbit = radius * 1.45 + layer * 1.8;

            for (int i = 0; i < 180; i++) {

                double angle = Math.toRadians(i * 2)
                    + time * (0.42 + layer * 0.015);

                double sin = Math.sin(angle);
                double cos = Math.cos(angle);

                if (sin > 0) continue;

                int px = (int) (
                    cx + cos * orbit * 1.35
                );

                int py = (int) (
                    cy + sin * orbit * 0.32
                    - cos * orbit * 0.19
                );

                int alpha = (int) (
                    150 + 80 * Math.sin(
                        angle * 3 + time * 2
                    )
                );

                int color =
                    (alpha << 24) | 0xA855FF;

                graphics.fill(
                    px,
                    py,
                    px + 2,
                    py + 2,
                    color
                );
            }
        }

        // Photon ring
        drawCircle(
            graphics,
            cx,
            cy,
            radius + 4,
            0xFF6216B8
        );

        drawCircle(
            graphics,
            cx,
            cy,
            radius + 3,
            0xFF9D42FF
        );

        drawCircle(
            graphics,
            cx,
            cy,
            radius + 2,
            0xFFD5A6FF
        );

        drawCircle(
            graphics,
            cx,
            cy,
            radius + 1,
            0xFFF5E3FF
        );

        // Event horizon
        drawCircle(
            graphics,
            cx,
            cy,
            radius,
            0xFF000000
        );

        // Front accretion disk
        for (int layer = 0; layer < 10; layer++) {

            double orbit = radius * 1.45 + layer * 1.8;

            for (int i = 0; i < 180; i++) {

                double angle = Math.toRadians(i * 2)
                    + time * (0.42 + layer * 0.015);

                double sin = Math.sin(angle);
                double cos = Math.cos(angle);

                if (sin <= 0) continue;

                int px = (int) (
                    cx + cos * orbit * 1.35
                );

                int py = (int) (
                    cy + sin * orbit * 0.32
                    - cos * orbit * 0.19
                );

                int alpha = (int) (
                    165 + 85 * Math.sin(
                        angle * 3 + time * 2
                    )
                );

                int color;

                if (layer < 3) {
                    color = (alpha << 24) | 0xF0D4FF;
                } else if (layer < 6) {
                    color = (alpha << 24) | 0xC084FF;
                } else {
                    color = (alpha << 24) | 0x893BFF;
                }

                graphics.fill(
                    px,
                    py,
                    px + 2,
                    py + 2,
                    color
                );
            }
        }

        // Orbiting energy particles
        for (int i = 0; i < 65; i++) {

            double angle = time * 0.6
                + i * 2.39996;

            double distance = radius + 25
                + 15 * Math.sin(i * 3.1 + time);

            int px = (int) (
                cx + Math.cos(angle) * distance
            );

            int py = (int) (
                cy + Math.sin(angle) * distance * 0.7
            );

            int alpha = (int) (
                120 + 100 * Math.sin(time * 2 + i)
            );

            graphics.fill(
                px,
                py,
                px + 1,
                py + 1,
                (alpha << 24) | 0xDDAAFF
            );
        }

        // Black hole caption
        graphics.drawCenteredString(
            font,
            "§dS I N G U L A R I T Y",
            cx,
            cy + radius + 35,
            0xFFCC88FF
        );
    }

    private void drawCircle(
        GuiGraphics graphics,
        int centerX,
        int centerY,
        int radius,
        int color
    ) {

        for (int y = -radius; y <= radius; y++) {

            int x = (int) Math.sqrt(
                radius * radius - y * y
            );

            graphics.fill(
                centerX - x,
                centerY + y,
                centerX + x + 1,
                centerY + y + 1,
                color
            );
        }
    }

    private void drawPanel(
        GuiGraphics graphics,
        double time
    ) {

        int x = panelX;
        int y = panelY;

        int w = panelWidth;
        int h = panelHeight;

        // Pulsating purple glow
        int pulse = (int) (
            90 + 45 * Math.sin(time * 2)
        );

        int glowColor =
            (pulse << 24) | 0x963CFF;

        // Panel shadow
        for (int i = 7; i > 0; i--) {

            graphics.fill(
                x - i,
                y - i,
                x + w + i,
                y + h + i,
                0x0D000000
            );
        }

        // Neon outline
        graphics.fill(
            x - 2,
            y - 2,
            x + w + 2,
            y + h + 2,
            glowColor
        );

        graphics.fill(
            x - 1,
            y - 1,
            x + w + 1,
            y + h + 1,
            0xFF9D52FF
        );

        // Main dark panel
        graphics.fillGradient(
            x,
            y,
            x + w,
            y + h,
            0xFA110D1D,
            0xFA090710
        );

        // Header
        graphics.fillGradient(
            x,
            y,
            x + w,
            y + 34,
            0xFF291542,
            0xFF150D24
        );

        graphics.drawString(
            font,
            "§f§lCOMBAT",
            x + 12,
            y + 12,
            0xFFFFFFFF
        );

        graphics.drawString(
            font,
            "§dCRYSTAL",
            x + w - 58,
            y + 12,
            0xFFCC88FF
        );

        // Header separator
        graphics.fill(
            x + 8,
            y + 34,
            x + w - 8,
            y + 35,
            0xFF8039D9
        );

        // Delay title
        graphics.drawString(
            font,
            "§7Crystal Delay",
            x + 12,
            y + 123,
            0xFFBBBBBB
        );

        // Current delay
        graphics.drawCenteredString(
            font,
            "§d" + VoidX.delay + " ms",
            x + w / 2,
            y + 148,
            0xFFD19AFF
        );

        // Delay progress bar background
        graphics.fill(
            x + 57,
            y + 160,
            x + w - 57,
            y + 163,
            0xFF30233F
        );

        int progress = (int) (
            (w - 114) * (VoidX.delay / 1000.0)
        );

        // Delay progress bar foreground
        if (progress > 0) {

            graphics.fill(
                x + 57,
                y + 160,
                x + 57 + progress,
                y + 163,
                0xFFAF62FF
            );
        }

        // Module status indicator
        int statusColor = VoidX.enabled
            ? 0xFF55FF99
            : 0xFFFF5577;

        drawCircle(
            graphics,
            x + 14,
            y + h - 8,
            2,
            statusColor
        );

        graphics.drawString(
            font,
            VoidX.enabled
                ? "§aACTIVE"
                : "§cINACTIVE",
            x + 21,
            y + h - 12,
            statusColor
        );

        graphics.drawString(
            font,
            "§8VOID X",
            x + w - 44,
            y + h - 12,
            0xFF888888
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
