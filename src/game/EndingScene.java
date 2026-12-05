package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;

import game.overworld.World;

public class EndingScene {

    private static final String[] CREDITS = {
        "#WILDBOUND",
        "",
        "#Basic Programming ALP",
        "",
        "#Overworld",
        "Billy - 1076012610034",
        "",
        "#Battle",
        "Kenzo - 1076012610052",
        "",
        "#Made with",
        "Java",
    };

    private static final Font TITLE_FONT = new Font(Font.MONOSPACED, Font.BOLD, 14);
    private static final Font FONT = new Font(Font.MONOSPACED, Font.BOLD, 8);
    private static final Color BACKGROUND = new Color(248, 248, 240);
    private static final Color HEADING = new Color(120, 190, 255);
    private static final Color SHADE = new Color(20, 16, 28, 190);
    private static final Color HINT = new Color(200, 196, 204);

    private static final int LINE_HEIGHT = 12;
    private static final double SCROLL_SPEED = 0.4;

    private final GamePanel game;
    private int ticks;


    public EndingScene(GamePanel game) {
        this.game = game;
    }

    public void update(Input in) {
        ticks++;
        boolean confirm =  in.wasPressed(KeyEvent.VK_ENTER) || in.wasPressed(KeyEvent.VK_SPACE);
        if (confirm && creditsDone()) game.showTitle();
    }

    private boolean creditsDone() {
        return scroll() >= CREDITS.length * LINE_HEIGHT + GamePanel.HEIGHT / 2;
    }

    private int scroll() {
        return (int) (ticks * SCROLL_SPEED);
    }

    public void draw(Graphics2D g) {
        // the cleaned map drifts slowly behind the credits
        int maxX = World.getPixelWidth() - GamePanel.WIDTH;
        int camX = (int) ((1 - Math.cos(ticks / 900.0)) / 2 * maxX);
        Graphics2D worldG = (Graphics2D) g.create();
        worldG.translate(-camX, -World.getPixelHeight() / 3);
        World.drawMap(worldG);
        worldG.dispose();

        g.setColor(SHADE);
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);

        Graphics2D d = (Graphics2D) g.create();
        d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (!creditsDone()) {
            int y = GamePanel.HEIGHT - scroll();
            for (String line : CREDITS) {
                boolean heading = line.startsWith("#");
                d.setFont(heading && y == GamePanel.HEIGHT - scroll() ? TITLE_FONT : FONT);
                centered(d, heading ? line.substring(1) : line, y, heading ? HEADING : BACKGROUND);
                y += LINE_HEIGHT;
            }
        } else {
            d.setFont(TITLE_FONT);
            centered(d, "Thank you for playing!", 70, BACKGROUND);
            d.setFont(FONT);
            centered(d, "The forest is clean again.", 88, HEADING);
            if ((ticks / 30) % 2 == 0) centered(d, "Press ENTER to return to title", 140, HINT);
        }
        d.dispose();
    }

    private static void centered(Graphics2D d, String s, int top, Color color) {
        d.setColor(color);
        int x = (GamePanel.WIDTH - d.getFontMetrics().stringWidth(s)) / 2;
        d.drawString(s, x, top + d.getFontMetrics().getAscent());
    }
}
