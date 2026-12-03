package game.v2.overworld;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import game.v2.Pollution;

public class PollutionBar {
    private static final Font FONT = new Font(Font.MONOSPACED, Font.BOLD, 8);
    private static final Color BACKGROUND = new Color(248, 248, 240);
    private static final Color INK = new Color(43, 34, 51);
    private static final Color EMPTY = new Color(200, 196, 204);
    private static final Color FILL = new Color(155, 75, 180);

    private static final int X = 6, Y = 6, W = 84, H = 24, PADDING = 5;
    private static final int BAR_H = 5;

    public void draw(Graphics2D g) {
        int pollution = Pollution.get();

        Graphics2D d = (Graphics2D) g.create();
        d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        d.setColor(BACKGROUND);
        d.fillRect(X, Y, W, H);
        d.setColor(INK);
        d.drawRect(X, Y, W - 1, H - 1);

        d.setFont(FONT);
        d.drawString("POLLUTION " + pollution + "%", X + PADDING, Y + PADDING + 7);

        int barW = W - PADDING * 2;
        int barY = Y + H - PADDING - BAR_H;
        d.setColor(EMPTY);
        d.fillRect(X + PADDING, barY, barW, BAR_H);
        d.setColor(FILL);
        d.fillRect(X + PADDING, barY, barW * pollution / 100, BAR_H);

        d.dispose();
    }
}
