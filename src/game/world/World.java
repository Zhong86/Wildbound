package game.world;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import game.battle.Roster;
import game.battle.Wildling;

public class World {

    // utk level
    private static final int TILE = Entity.TILE;
    private static final String NPC_SPRITE = "/assets/sprites/npc.png";
    private static final String CLEAN = "/assets/tiles/clean/";
    private static final String POISONED = "/assets/tiles/poisoned/";
    public static final int BLOCKED=-1,LAND=0,GRASS=1,GATE=2;

    private static final int[] START = { 4, 14 };
    private static final int[][] NPC_SPOTS = { null, { 6, 19 }, { 16, 15 }, { 30, 16 }, { 36, 17 } }; // by level
    private static final int[] BOSS = { 38, 16 };
    public static final int BOSS_SPOT = 9; // the boss's spot index in the save, after the ENEMY_SPOTS
    private static final int[][] ENEMY_SPOTS = {
        { 10, 19 }, { 11, 28 }, { 17, 32 },             // level 1
        { 21, 7 }, { 10, 10 }, { 19, 16 },              // level 2
        { 32, 13 }, { 36, 27 }, { 44, 30 }              // level 3
    };
    private static final String[] ENEMY_KINDS = {
        "toxic", "trash", "smog",
        "toxic", "toxic", "toxic",
        "smog", "smog", "toxic"
    };

    // map
    private final boolean[] cleaned = new boolean[5];
    private final BufferedImage[] cleanImg = new BufferedImage[128], pollutedImg = new BufferedImage[128]; // by tile char

    public NPC npc;
    public final List<Enemy> enemies = new ArrayList<>();
    public final Inventory inventory = new Inventory();
    public final Wildling[] party = Roster.starterParty();

    private boolean isMoveNPC = false;

    public World() {
        loadImages();
        npc = createNpc(1);
        for (int i = 0; i < ENEMY_SPOTS.length; i++)
            enemies.add(new Enemy(ENEMY_SPOTS[i][0], ENEMY_SPOTS[i][1], ENEMY_KINDS[i], i));
        enemies.add(new Enemy(BOSS[0], BOSS[1], "boss", BOSS_SPOT));
    }

    public void updateEnemies(Entity player) {
        for (Enemy enemy : enemies)
            enemy.update(this, player);
    }

    // counts the tile an enemy is stepping into too, so nothing walks into it mid-step
    public Enemy enemyAt(int x, int y) {
        for (Enemy enemy : enemies) {
            if (enemy.occupies(x, y))
                return enemy;
        }
        return null;
    }

    public void defeat(Enemy enemy) {
        enemies.remove(enemy);
    }

    // used when loading a save, drops every enemy whose spot isn't in the list
    public void keepEnemies(List<Integer> spots) {
        enemies.removeIf(enemy -> !spots.contains(enemy.getSpot()));
    }

    public boolean consumeNpcMove() {
        boolean move = isMoveNPC;
        isMoveNPC = false;
        return move;
    }

    private static BufferedImage readImage(String path) {
        try (InputStream in = World.class.getResourceAsStream(path)) {
            if (in == null) throw new IllegalArgumentException("Tile not found on classpath: " + path);
            return ImageIO.read(in);
        } catch (IOException e) {
            throw new RuntimeException("Could not read " + path, e);
        }
    }

    // a cleaned gate turns into path
    private static String tileName(char c, boolean clean) {
        return switch (c) {
            case ',' -> "tall_grass";
            case 'f' -> "grass_flowers";
            case 'D' -> "den_ground";
            case 'T' -> "tree";
            case 'R' -> "rock";
            case 'W' -> "water";
            case 'P' -> "path";
            case '1' -> clean ? "path" : "blocker_garbage";
            case '2' -> clean ? "path" : "blocker_sludge";
            case '3' -> clean ? "path" : "blocker_smog";
            default -> "grass";
        };
    }

    private void loadImages() {
        for (char[] row : MAP) {
            for (char c : row) {
                if (cleanImg[c] != null) continue;
                cleanImg[c] = readImage(CLEAN + tileName(c, true) + ".png");
                pollutedImg[c] = readImage(POISONED + tileName(c, false) + ".png");
            }
        }
    }

    private NPC createNpc(int level) {
        int[] spot = NPC_SPOTS[level];
        return new NPC(spot[0], spot[1], NPC_SPRITE, NPC.linesFor(level), Quest.forLevel(level));
    }

    public void moveNpcToNextLevel() {
        int next = levelAt(npc.getTileX(), npc.getTileY()) + 1;
        if (next < NPC_SPOTS.length && NPC_SPOTS[next] != null) {
            npc.moveToNext(NPC_SPOTS[next][0], NPC_SPOTS[next][1], next);
        }
    }

    public int npcLevel() {
        return levelAt(npc.getTileX(), npc.getTileY());
    }

    // used when loading a save, the npc starts at level 1
    public void placeNpc(int level) {
        if (level > 1 && level < NPC_SPOTS.length && NPC_SPOTS[level] != null)
            npc.moveToNext(NPC_SPOTS[level][0], NPC_SPOTS[level][1], level);
    }

    public String interact(Entity who) {
        int x = who.facingX(), y = who.facingY();

        NPC npc = npcAt(x, y);
        if (npcAt(x, y) != null) {
            npc.faceTowards(who);
            String text = npc.talk(this);
            if (npc.questDone()) {
                isMoveNPC = true;
            }
            return text;
        }

        int gate = gateAt(x, y);
        if (gate != 0 && !isCleaned(gate))
            return "Help Bob clean the pollution in the area first!";

        return null;
    }

    public Quest getActiveQuest() {
        if (npc == null || npc.getQuest() == null)
            return null;
        String status = npc.getQuest().status;
        if (status.equals("taken") || status.equals("just-finished"))
            return npc.getQuest();
        return null;
    }

    public void cleanMap() {
        int currLvl = levelAt(npc.getTileX(), npc.getTileY());
        cleanLevel(currLvl);
    }

    // terrain only, without the NPC
    private int terrainAt(int x, int y) {
        if (x < 0 || y < 0 || x >= getWidth() || y >= getHeight()) return BLOCKED;
        int gate = gateAt(x, y);
        if (gate != 0) return cleaned[gate] ? LAND : GATE;
        return switch (MAP[y][x]) {
            case 'T', 'R', 'W' -> BLOCKED;
            case ',' -> GRASS;
            default -> LAND;
        };
    }

    public int tileAt(int x, int y) {
        if (npcAt(x, y) != null || enemyAt(x, y) != null)
            return BLOCKED;
        return terrainAt(x, y);
    }

    public int gateAt(int x, int y) {
        if (x < 0 || y < 0 || x >= getWidth() || y >= getHeight()) return 0;
        char c = MAP[y][x];
        return c >= '1' && c <= '3' ? c - '0' : 0;
    }

    public int levelAt(int x, int y) {
        if (x < 0 || y < 0 || x >= getWidth() || y >= getHeight()) return 0;
        return LEVELS[y][x];
    }

    // a cleaned area has no monsters left in it
    public void cleanLevel(int n) {
        cleaned[n] = true;
        enemies.removeIf(enemy -> levelAt(enemy.getTileX(), enemy.getTileY()) == n);
    }

    public boolean isCleaned(int n) { return cleaned[n]; }

    public NPC npcAt(int x, int y) {
        if (npc != null && npc.getTileX() == x && npc.getTileY() == y)
            return npc;
        return null;
    }

    public int getStartX() { return START[0]; }
    public int getStartY() { return START[1]; }

    public int getWidth() { return MAP[0].length; }
    public int getHeight() { return MAP.length; }
    public int getPixelWidth() { return getWidth() * TILE; }
    public int getPixelHeight() { return getHeight() * TILE; }

    private void drawMap(Graphics2D g) {
        Rectangle view = g.getClipBounds();
        int firstX = 0, firstY=0, lastX=getWidth()-1, lastY=getHeight()-1;

        if(view != null) {
            firstX = Math.max(0, view.x/TILE);
            firstY = Math.max(0, view.y/TILE);
            lastX = Math.min(lastX, (view.x+view.width)/TILE);
            lastY = Math.min(lastY, (view.y+view.height)/TILE);
        }

        for (int y = firstY; y <= lastY; y++) {
            for (int x = firstX; x <= lastX; x++) {
                char c = MAP[y][x];
                int gate = gateAt(x, y);
                int owner = gate != 0 ? gate : LEVELS[y][x]; // gate n opens once level n is cleaned
                g.drawImage(cleaned[owner] ? cleanImg[c] : pollutedImg[c], x * TILE, y * TILE, null);
            }
        }
    }

    public void draw(Graphics2D g) {
        drawMap(g);
        npc.draw(g);
        for (Enemy enemy : enemies)
            enemy.draw(g);
    }

    // . grass, , tall grass, f flowers, D den ground, T tree, R rock, W water, P path,
    private static final char[][] MAP = {
        {'T','T','T','T','T','T','R','T','T','T','T','T','T','T','T','T','R','R','R','R','R','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T'},
        {'T','T','T','T','T','T','R','T','T','T','T','T','T','T','T','T','R','R','R','R','R','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T'},
        {'T','T','T','T','T','R','R','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','R','R','T','T','T','T','T'},
        {'T','T','T','T','R','R','R','T','.','.','.','.','.','.','.','.','f','.','.','T','T','T','W','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','R','R','R','T','T','T','T'},
        {'T','T','T','T','R','R','R','T','T','T','.','T','T','T','T','.','.','T','T','T','T','T','W','W','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T'},
        {'T','T','T','T','T','T','T','T','T','T','.','T','T','T','T','T','T','T','T','T','T','T','W','W','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','R','T','R','R','T','T'},
        {'T','T','T','T','T','T','T','T','.','.','.','.','T','T','T','T','T','T','T','T','T','T','.','W','W','T','T','T','T','T','T','T','T','.','T','T','T','T','T','T','T','T','T','T','R','R','R','T'},
        {'T','T','T','T','T','T','T','T','T','f','.','.','.','.','.','.','.','.','.','.','T','.','.','W','W','T','T','T','T','T','T','T','T','.','T','T','T','T','T','T','T','T','T','T','T','R','T','T'},
        {'T','T','T','T','T','T','T','T','T','.','.','.','.','.','.','.','.','.','.','.','.','.','.','W','T','T','T','T','T','T','T','T','.','.','T','T','T','T','T','T','T','T','T','T','T','T','T','T'},
        {'T','T','T','T','T','T','T','T','T','.','.','.','.','.','f','.','.','.','.','.','.','.','W','W','T','T','T','T','T','T','T','T',',',',','T','T','T','T','T','T','T','T','T','T','T','T','T','T'},
        {'T','T','T','T','T','T','T','T','T','T','.',',',',',',','.','.','.','.','.','.','.','W','W','T','T','T','T','T','T','T','T','T',',','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T'},
        {'T','T','T','T','T','T','T','T','T','T',',',',',',',',',',','.','.','.','.','.','.','W','W','T','T','T','T','T','T','T','T','T',',',',','T','T','T','T','T','T','T','T','T','T','T','T','R','R'},
        {'T','T','T','T','T','T','T','T','T','T','T','T','T','T','P',',','.','f','.','.','.','.','W','T','T','T','T','T','T','T','T','T',',',',','T','T','T','T','T','T','T','T','T','T','T','T','R','R'},
        {'T','T','T','T',',','T','T','T','T','T','T','T','T','T','P','P','.','.','.','.','.','W','W','T','T','T','T','T','T','T','T',',','.','T','T','T','T','D','D','D','T','R','R','T','T','T','R','R'},
        {'T','T','T','T','.','T','T','T','T','T','T','T','T','T','P','P','P','P','P','P','P','P','P','P','P','P','P','2','P','P','P','P',',','T','T','D','D','D','D','D','D','R','R','T','T','T','T','R'},
        {'T','T','R','R','P',',','T','T','T','T','T','T','T','T','P','P','.','.','.','.','.','P','P','P','P','P','P','2','P','P','P','P',',','T','R','D','D','D','D','D','D','R','R','R','T','T','T','T'},
        {'T','R','R','T','P',',',',',',','T','T','T','T','T','T','P','P','T','T',',','.',',','W','W','T','T','T','T','T','T','T','.','P',',','T','R','D','D','D','D','D','D','D','R','R','T','T','T','T'},
        {'R','R','R','T','P','P',',',',',',',',','T','T','T','T','1','1','T','T','R','R','W','W','T','T','T','T','T','T','T','T','.','P',',','T','R','D','D','D','D','D','D','D','R','R','T','T','T','T'},
        {'R','R','T','T','T','P',',',',',',',',',',',',','T','T','P','P','T','T','T','T','R','R','W','T','T','T','T','T','T','T','.','P','.','T','R','D','D','D','D','D','D','R','R','R','T','T','T','T'},
        {'R','R','T','T','T','P','.',',',',',',','.',',',',',',','P','P','T','T','T','T','T','T','W','W','T','T','T','T','T','T','.','P','.','R','R','R','D','D','D','D','R','R','R',',','T','T','T','T'},
        {'R','R','R','T',',','P','.','.','.',',',',',',',',',',','P','P','T','T','T','T','T','T','T','T','T','T','T','T','T','T','.','P','T',',','R','R','R','R','3','3','R','R',',',',','T','T','T','T'},
        {'R','R','R','T','.','P','P','P','P','P','P','P','P','P','P','.','T','T','T','T','T','T','T','W','T','T','T','T','T','T','f','P','.',',','.','R','R','R','P','P','R',',',',','.','T','T','T','T'},
        {'R','R','T','T','.','.','.','.','.','.','.',',',',',',','.','.','T','T','T','T','T','T','W','W','T','T','T','T','T','T','.','P','P','P','P','P','P','P','P','.','.','.','.','.','T','T','T','T'},
        {'R','R','T','T','.','.','.','.','.','f','R',',',',',',','.','.','T','T','T','T','T','T','T','W','T','T','T','T','T','T','T','.','f','.','.','.','.','.','.','.','.','.','.','T','T','T','T','T'},
        {'T','T','T','.','.','.','.','.','.','.','f',',',',',',','.','.','T','T','T','T','T','T','W','W','T','T','T','T','T','R','R','R','.','.','f','.','.','.','.','.','.','.','.','T','T','T','T','R'},
        {'T','T','T','.','.','.','.','.','.','.','.','.',',',',','.','.','T','T','T','T','T','T','W','W','T','T','T','T','T','T','T','.','.','f','f','.','.','.','.','.','T','T','.','.','.','T','T','R'},
        {'T','T','T','.','.','.','.','.','.','.','.','.','.','.','.','.','T','T','T','T','T','T','W','T','T','T','T','T','T','T','T','T','.','.','.','.','.','.','.','.','T','.','.','.','.','T','T','T'},
        {'T','T','T','T','.','.','.','.','.','.','.','.','.','.','.','.','.','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','f','.','.','.','.','.','T','T','T','T','.','.','T','T','T'},
        {'T','T','T','T',',',',','.','.','.','.','.','.',',',',',',','.','.','.','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','.','.','.','.','.','T','T','T','T',',','.','T','T','T'},
        {'T','T','T','T',',',',',',',',',',',',',',',',',',',',','T','T','T','.','.','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','.','.','f','T','T','T','T',',',',','.','T','T','T'},
        {'T','T','T','T',',',',',',',',',',',',',',',',',',','T','T','T','T','.','f','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','.','.','.','T','T','T','T',',',',','.','T','T','T'},
        {'T','T','T','T',',',',',',',',',',',',',',',',',',','T','T','T','T','.','.','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','.','.','.','T','T','T',',',',',',','.','T','T','T'},
        {'T','T','T','T','T','T',',',',',',',',',',','T','T','T',',',',','.','.','.','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','.','.','.','T','T','T','T',',',',','.','.','T','T'},
        {'T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','R','R','T','.','T','T'},
        {'T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','R','R','R','T','T','T','T'},
        {'T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','T','R','R','R','R','R','R','R','R','T','T','T'}
    };

    // which level (area) each tile belongs to
    private static final int[][] LEVELS = {
        {2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3},
        {2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,4,4,4,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,4,4,4,4,4,4,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,4,4,4,4,4,4,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,4,4,4,4,4,4,4,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,4,4,4,4,4,4,4,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,4,4,4,4,4,4,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,4,4,4,4,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3}
    };
}
