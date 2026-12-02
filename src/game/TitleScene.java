package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;

import game.world.OverworldScene;
import game.world.SaveGame;
import game.world.World;

public class TitleScene implements Scene {

    private static final String[] OPTIONS = { "Continue", "New Game", "Quit" };
    private static final int CONTINUE = 0, NEW_GAME = 1;

    private static final Font TITLE_FONT = new Font(Font.MONOSPACED, Font.BOLD, 26);
    private static final Font FONT = new Font(Font.MONOSPACED, Font.BOLD, 8);
    private static final Color BACKGROUND = new Color(248, 248, 240);
    private static final Color INK = new Color(43, 34, 51);
    private static final Color FADED = new Color(140, 132, 146);
    private static final Color SHADE = new Color(20, 16, 28, 140);
    private static final Color HINT = new Color(200, 196, 204);

    private static final int PADDING = 8, LINE_HEIGHT = 12;
    private static final int MENU_W = 80, MENU_H = PADDING * 2 + LINE_HEIGHT * OPTIONS.length;
    private static final int MENU_X = (GamePanel.WIDTH - MENU_W) / 2, MENU_Y = 92;

    private final GamePanel game;
    private final World backdrop = new World(); // the map slowly scrolls behind the title
    private final boolean hasSave = SaveGame.exists();

    private int cursor;
    private int ticks;
    private String message;

    public TitleScene(GamePanel game) {
        this.game = game;
        cursor = hasSave ? CONTINUE : NEW_GAME;
    }

    @Override
    public void update(Input in) {
        ticks++;

        boolean up = in.wasPressed(KeyEvent.VK_W) || in.wasPressed(KeyEvent.VK_UP);
        boolean down = in.wasPressed(KeyEvent.VK_S) || in.wasPressed(KeyEvent.VK_DOWN);
        boolean confirm = in.wasPressed(KeyEvent.VK_E) || in.wasPressed(KeyEvent.VK_ENTER) || in.wasPressed(KeyEvent.VK_SPACE);

        if (up) cursor = move(-1);
        if (down) cursor = move(1);
        if (!confirm) return;

        switch (cursor) {
            case CONTINUE -> {
                OverworldScene scene = new OverworldScene(game);
                if (scene.load()) game.switchTo(scene);
                else message = "Couldn't read the save file.";
            }
            case NEW_GAME -> game.switchTo(new OverworldScene(game));
            default -> System.exit(0);
        }
    }

    // skips Continue when there's no save to continue from
    private int move(int step) {
        int next = cursor;
        do {
            next = (next + step + OPTIONS.length) % OPTIONS.length;
        } while (next == CONTINUE && !hasSave);
        return next;
    }

    @Override
    public void draw(Graphics2D g) {
        drawBackdrop(g);

        Graphics2D d = (Graphics2D) g.create();
        d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        d.setFont(TITLE_FONT);
        String title = "WILDBOUND";
        int tx = (GamePanel.WIDTH - d.getFontMetrics().stringWidth(title)) / 2;
        int bob = (int) Math.round(Math.sin(ticks / 30.0) * 2);
        d.setColor(INK);
        d.drawString(title, tx + 2, 52 + bob + 2);
        d.setColor(BACKGROUND);
        d.drawString(title, tx, 52 + bob);

        d.setFont(FONT);
        centered(d, "Clean the forest. Save the Wildlings.", 66, BACKGROUND);

        d.setColor(BACKGROUND);
        d.fillRect(MENU_X, MENU_Y, MENU_W, MENU_H);
        d.setColor(INK);
        d.drawRect(MENU_X, MENU_Y, MENU_W - 1, MENU_H - 1);
        d.drawRect(MENU_X + 2, MENU_Y + 2, MENU_W - 5, MENU_H - 5);

        for (int i = 0; i < OPTIONS.length; i++) {
            int y = MENU_Y + PADDING + LINE_HEIGHT * i;
            Color color = i == CONTINUE && !hasSave ? FADED : INK;
            d.setColor(color);
            d.drawString(OPTIONS[i], MENU_X + 16, y + d.getFontMetrics().getAscent());
            if (i == cursor) arrow(d, MENU_X + 8, y);
        }

        if (message != null) centered(d, message, MENU_Y + MENU_H + 8, BACKGROUND);
        else centered(d, "W/S to move, E to choose", MENU_Y + MENU_H + 8, HINT);
        d.dispose();
    }

    private void drawBackdrop(Graphics2D g) {
        int maxX = backdrop.getPixelWidth() - GamePanel.WIDTH;
        int camX = (int) ((1 - Math.cos(ticks / 900.0)) / 2 * maxX);
        int camY = backdrop.getPixelHeight() / 3;

        Graphics2D worldG = (Graphics2D) g.create();
        worldG.translate(-camX, -camY);
        backdrop.draw(worldG);
        worldG.dispose();

        g.setColor(SHADE);
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
    }

    private static void centered(Graphics2D d, String s, int top, Color color) {
        d.setColor(color);
        int x = (GamePanel.WIDTH - d.getFontMetrics().stringWidth(s)) / 2;
        d.drawString(s, x, top + d.getFontMetrics().getAscent());
    }

    private static void arrow(Graphics2D d, int x, int top) {
        d.setColor(INK);
        int mid = top + 4;
        d.fillPolygon(new int[] { x, x + 4, x }, new int[] { mid - 3, mid, mid + 3 }, 3);
    }
}
