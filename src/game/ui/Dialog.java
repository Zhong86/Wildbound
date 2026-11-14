package game.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import game.GamePanel;
import game.Input;

public class Dialog {

    private static final Font FONT = new Font(Font.MONOSPACED, Font.BOLD, 8);
    private static final Color BACKGROUND = new Color(248, 248, 240);
    private static final Color INK = new Color(43, 34, 51);

    private static final int MAX_LINES = 3;
    private static final int LINE_HEIGHT = 10;
    private static final int MARGIN = 6, PADDING = 7;
    private static final int BOX_W = GamePanel.WIDTH - MARGIN * 2;
    private static final int BOX_H = PADDING * 2 + LINE_HEIGHT * MAX_LINES;
    private static final int BOX_X = MARGIN;
    private static final int BOX_Y = GamePanel.HEIGHT - MARGIN - BOX_H;
    private static final int TEXT_W = BOX_W - PADDING * 2;

    private static final int TICKS_PER_CHAR = 2;

    private final FontMetrics metrics;
    
    private List<List<String>> pages;
    private int page; 
    private int ticks;
    private int blink;
    private boolean open = false;

    public Dialog() {
        Graphics2D g = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
        metrics = g.getFontMetrics(FONT);
        g.dispose();
    }

    public void open(String text) {
        pages = paginate(text); 
        if (pages.isEmpty()) return; 
        page = 0; 
        ticks = 0; 
        open = true;
    }

    public void update(Input in) {
        if (!open) return; 
        blink++; 
        if(!pageDone()) ticks++; 

        boolean next = in.wasPressed(KeyEvent.VK_E)
            || in.wasPressed(KeyEvent.VK_SPACE);
        if(!next) return; 

        if(!pageDone()) {
            ticks = pageLength() * TICKS_PER_CHAR;
        } else if(page < pages.size() - 1) {
            page++; ticks=0;
        } else {
            open = false;
        }
    }

    public void draw(Graphics2D g) {
        if(!open) return; 

        Graphics2D d = (Graphics2D) g.create();
        d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        d.setColor(BACKGROUND);
        d.fillRect(BOX_X, BOX_Y, BOX_W, BOX_H);
        d.setColor(INK);
        d.drawRect(BOX_X, BOX_Y, BOX_W - 1, BOX_H - 1);
        d.drawRect(BOX_X + 2, BOX_Y + 2, BOX_W - 5, BOX_H - 5);
        d.setFont(FONT);

        int left = shownChars();
        int y=BOX_Y + PADDING + metrics.getAscent();
        for (String line : pages.get(page)) {
            if(left <= 0) break; 
            d.drawString(line.substring(0, Math.min(line.length(), left)), BOX_X + PADDING, y);
            left -= line.length();
            y += LINE_HEIGHT;
        }

        if(pageDone() && (blink/20) % 2 == 0) {
            int ax = BOX_X + BOX_W - PADDING - 4, ay = BOX_Y + BOX_H - PADDING - 2;
            d.fillPolygon(new int[] { ax - 3, ax + 3, ax }, new int[] { ay - 2, ay - 2, ay + 1 }, 3);
        }
        d.dispose();
    }

    public boolean isOpen() { return open; }; 

    private int pageLength() {
        int total = 0;
        for(String line: pages.get(page)) total += line.length();
        return total;
    }

    private int shownChars() {
        return Math.min(pageLength(), ticks / TICKS_PER_CHAR);
    }

    private boolean pageDone() {
        return shownChars() >= pageLength();
    }

    private List<List<String>> paginate(String text) {
        List<List<String>> result = new ArrayList<>();
        for (String p : text.split("\n")) {
            List<String> lines = wrap(p.trim());
            for (int i = 0; i < lines.size(); i+=MAX_LINES) {
                result.add(lines.subList(i, Math.min(lines.size(), i+MAX_LINES)));
            }
        }
        return result;
    }

    private List<String> wrap(String p) {
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : p.split(" ")) {
            if(word.isEmpty()) continue; 
            String attempt = line.isEmpty() ? word : line + " " + word;
            if(metrics.stringWidth(attempt) > TEXT_W && !line.isEmpty()) {
                lines.add(line);
                line = word;
            } else {
                line = attempt;
            }
        }
        if(!line.isEmpty()) lines.add(line); 
        return lines;
    }
}
