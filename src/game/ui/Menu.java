package game.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

import game.GamePanel;
import game.Input;
import game.battle.Wildling;
import game.world.Inventory;
import game.world.Quest;
import game.world.World;

public class Menu {

    private enum Screen { CLOSED, MAIN, PARTY, PARTY_ACTION, STATS, USE_ITEM, ITEMS, QUESTS, QUEST_DETAIL, QUIT }

    private static final String[] OPTIONS = { "Party", "Items", "Quests", "Save", "Quit" };
    private static final String[] PARTY_ACTIONS = { "Use item", "Stats" };

    private static final Font FONT = new Font(Font.MONOSPACED, Font.BOLD, 8);
    private static final Color BACKGROUND = new Color(248, 248, 240);
    private static final Color INK = new Color(43, 34, 51);
    private static final Color FADED = new Color(140, 132, 146);

    private static final int MARGIN = 6, PADDING = 8, LINE_HEIGHT = 12;

    private static final int MAIN_W = 72;
    private static final int MAIN_H = PADDING * 2 + LINE_HEIGHT * OPTIONS.length;
    private static final int MAIN_X = GamePanel.WIDTH - MARGIN - MAIN_W;
    private static final int MAIN_Y = MARGIN;

    private static final int SUB_X = MARGIN, SUB_Y = MARGIN;
    private static final int SUB_W = MAIN_X - MARGIN * 2;
    private static final int SUB_H = GamePanel.HEIGHT - MARGIN * 2;

    private final World world; 
    private final Dialog dialog;
    private final Runnable onSave;
    private final Runnable onQuit;

    private Screen screen = Screen.CLOSED;
    private int cursor; 
    private int quitCursor;
    private int partyCursor;
    private int itemCursor;
    private int actionCursor;

    public Menu(World world, Dialog dialog, Runnable onSave, Runnable onQuit) {
        this.world = world;
        this.dialog = dialog;
        this.onSave = onSave;
        this.onQuit = onQuit;
    }

    public void open() {
        screen = Screen.MAIN;
        cursor = 0;
    }

    public boolean isOpen() { return screen != Screen.CLOSED; }

    public void update(Input in) {
        if(!isOpen()) return;

        boolean up = in.wasPressed(KeyEvent.VK_W) || in.wasPressed(KeyEvent.VK_UP);
        boolean down = in.wasPressed(KeyEvent.VK_S) || in.wasPressed(KeyEvent.VK_DOWN);
        boolean confirm = in.wasPressed(KeyEvent.VK_E) || in.wasPressed(KeyEvent.VK_ENTER) || in.wasPressed(KeyEvent.VK_SPACE);
        boolean back = in.wasPressed(KeyEvent.VK_ESCAPE) || in.wasPressed(KeyEvent.VK_X);

        switch (screen) {
            case MAIN -> {
                if (up) cursor = (cursor + OPTIONS.length - 1) % OPTIONS.length;
                if (down) cursor = (cursor + 1) % OPTIONS.length;
                if (back) screen = Screen.CLOSED;
                else if (confirm) choose();
            }
            case PARTY -> {
                int size = world.party.length;
                if (up) partyCursor = (partyCursor + size - 1) % size;
                if (down) partyCursor = (partyCursor + 1) % size;
                if (back) screen = Screen.MAIN;
                else if (confirm) {
                    screen = Screen.PARTY_ACTION;
                    actionCursor = 0;
                }
            }
            case PARTY_ACTION -> {
                if (up || down) actionCursor = 1 - actionCursor;
                if (back) screen = Screen.PARTY;
                else if (confirm && actionCursor == 1) screen = Screen.STATS;
                else if (confirm && world.inventory.isEmpty()) dialog.open("You don't have any items.");
                else if (confirm) {
                    screen = Screen.USE_ITEM;
                    itemCursor = 0;
                }
            }
            case STATS -> {
                if (back || confirm) screen = Screen.PARTY_ACTION;
            }
            case USE_ITEM -> {
                List<String> items = itemNames();
                if (up) itemCursor = (itemCursor + items.size() - 1) % items.size();
                if (down) itemCursor = (itemCursor + 1) % items.size();
                if (back) screen = Screen.PARTY_ACTION;
                else if (confirm) {
                    dialog.open(world.inventory.use(items.get(itemCursor), world.party[partyCursor]));
                    screen = Screen.PARTY;
                }
            }
            case ITEMS -> {
                if (back || confirm) screen = Screen.MAIN;
            }
            case QUIT -> {
                if (up || down) quitCursor = 1 - quitCursor;
                if (back) screen = Screen.MAIN;
                else if (confirm && quitCursor == 0) {
                    screen = Screen.CLOSED;
                    onQuit.run();
                }
                else if (confirm) screen = Screen.MAIN;
            }
            case CLOSED -> { }
        }
    }

    private void choose() {
        switch (cursor) {
            case 0 -> {
                screen = Screen.PARTY;
                partyCursor = 0;
            }
            case 1 -> {
                Inventory inventory = world.inventory;
                dialog.open(inventory.isEmpty() ? "You don't have anything on you right now." : inventory.summary());
            }
            case 2 -> {
                Quest quest = world.getActiveQuest();
                dialog.open(quest == null ? "You don't have a quest right now. Go talk to Bob!" : quest.summary());
            }
            case 3 -> {
                screen = Screen.CLOSED;
                onSave.run();
            }
            default -> {
                screen = Screen.QUIT;
                quitCursor = 1;
            }
        }
    }

    public void draw(Graphics2D g) {
        if (screen == Screen.CLOSED) return;
        Graphics2D d = (Graphics2D) g.create();
        d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        d.setFont(FONT);

        drawMain(d);
        switch (screen) {
            case PARTY, PARTY_ACTION, STATS, USE_ITEM -> drawParty(d);
            case QUIT -> drawQuit(d);
            default -> { }
        }
        d.dispose();
    }

    private void drawMain(Graphics2D d) {
        panel(d, MAIN_X, MAIN_Y, MAIN_W, MAIN_H);
        for (int i = 0; i < OPTIONS.length; i++) {
            int y = MAIN_Y + PADDING + LINE_HEIGHT * i;
            text(d, OPTIONS[i], MAIN_X + 16, y, INK);
            if (i == cursor) arrow(d, MAIN_X + 8, y);
        }
    }

    private void drawParty(Graphics2D d) {
        int y = subPanel(d, "Party");
        for (int i = 0; i < world.party.length; i++) {
            Wildling wildling = world.party[i];
            Color color = wildling.isFainted() ? FADED : INK;
            text(d, wildling.getName() + " Lv" + wildling.getLevel(), SUB_X + 16, y, color);
            rightText(d, "HP " + wildling.getCurrentHP() + "/" + wildling.getMaxHP(), y, color);
            if (i == partyCursor) arrow(d, SUB_X + PADDING, y);
            y += LINE_HEIGHT;
        }

        y += 6;
        d.setColor(INK);
        d.drawLine(SUB_X + PADDING, y, SUB_X + SUB_W - PADDING, y);
        y += 6;

        switch (screen) {
            case PARTY -> {
                text(d, "E: choose a Wildling", SUB_X + PADDING, y, FADED);
                return;
            }
            case PARTY_ACTION -> {
                for (int i = 0; i < PARTY_ACTIONS.length; i++) {
                    text(d, PARTY_ACTIONS[i], SUB_X + 16, y, INK);
                    if (i == actionCursor) arrow(d, SUB_X + PADDING, y);
                    y += LINE_HEIGHT;
                }
                return;
            }
            case STATS -> {
                drawStats(d, world.party[partyCursor], y);
                return;
            }
            default -> { }
        }

        text(d, "Use which item?", SUB_X + PADDING, y, INK);
        y += LINE_HEIGHT;
        List<String> items = itemNames();
        for (int i = 0; i < items.size(); i++) {
            String item = items.get(i);
            text(d, label(item), SUB_X + 16, y, INK);
            rightText(d, "x" + world.inventory.getItems().get(item), y, INK);
            if (i == itemCursor) arrow(d, SUB_X + PADDING, y);
            y += LINE_HEIGHT;
        }
    }

    private void drawStats(Graphics2D d, Wildling w, int y) {
        String[][] rows = {
            { "Level", "" + w.getLevel() },
            { "HP", w.getCurrentHP() + "/" + w.getMaxHP() },
            { "Attack", "" + w.getAttack() },
            { "Speed", "" + w.getSpeed() },
            { "EXP", w.getExperience() + "/" + w.getXPToNextLevel() }
        };
        text(d, w.getName() + " (" + label(w.getElement().name().toLowerCase()) + ")", SUB_X + PADDING, y, INK);
        y += LINE_HEIGHT;
        for (String[] row : rows) {
            text(d, row[0], SUB_X + 16, y, INK);
            rightText(d, row[1], y, INK);
            y += LINE_HEIGHT;
        }
    }

    private List<String> itemNames() {
        return new ArrayList<>(world.inventory.getItems().keySet());
    }

    private void drawQuit(Graphics2D d) {
        int w = 110, h = PADDING * 2 + LINE_HEIGHT * 3;
        int x = (GamePanel.WIDTH - w) / 2, y = (GamePanel.HEIGHT - h) / 2;
        panel(d, x, y, w, h);
        text(d, "Quit to title?", x + PADDING, y + PADDING, INK);
        String[] answers = { "Yes", "No" };
        for (int i = 0; i < answers.length; i++) {
            int ay = y + PADDING + LINE_HEIGHT * (i + 1);
            text(d, answers[i], x + 16, ay, INK);
            if (i == quitCursor) arrow(d, x + 8, ay);
        }
    }

    private int subPanel(Graphics2D d, String title) {
        panel(d, SUB_X, SUB_Y, SUB_W, SUB_H);
        text(d, title, SUB_X + PADDING, SUB_Y + PADDING, INK);
        d.drawLine(SUB_X + PADDING, SUB_Y + PADDING + LINE_HEIGHT, SUB_X + SUB_W - PADDING, SUB_Y + PADDING + LINE_HEIGHT);
        return SUB_Y + PADDING + LINE_HEIGHT + 6;
    }

    private static void panel(Graphics2D d, int x, int y, int w, int h) {
        d.setColor(BACKGROUND);
        d.fillRect(x, y, w, h);
        d.setColor(INK);
        d.drawRect(x, y, w - 1, h - 1);
        d.drawRect(x + 2, y + 2, w - 5, h - 5);
    }

    private static void text(Graphics2D d, String s, int x, int top, Color color) {
        d.setColor(color);
        d.drawString(s, x, top + d.getFontMetrics().getAscent());
    }

    private static void rightText(Graphics2D d, String s, int top, Color color) {
        int x = SUB_X + SUB_W - PADDING - d.getFontMetrics().stringWidth(s);
        text(d, s, x, top, color);
    }

    private static void arrow(Graphics2D d, int x, int top) {
        d.setColor(INK);
        int mid = top + 4;
        d.fillPolygon(new int[] { x, x + 4, x }, new int[] { mid - 3, mid, mid + 3 }, 3);
    }

    private static String label(String id) {
        String words = id.replace('_', ' ');
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }
}
