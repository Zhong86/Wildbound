package game.v2.overworld;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.imageio.ImageIO;

import game.Camera;
import game.GamePanel;
import game.Input;
import game.ui.Dialog;
import game.ui.Menu;
import game.v2.Pollution;
import game.v2.SaveGame;

public class World {

    // assets 
    public static final int TILE = Entity.TILE; 
    public static final String NPC_SPRITE = "/assets/sprites/npc.png";
    public static final String CLEAN = "/assets/tiles/clean/";
    public static final String POISONED = "/assets/tiles/poisoned/";
    public static final int BLOCKED=-1,LAND=0,GRASS=1,GATE=2;

    // positions
    public static final int[] START = { 4, 14 };
    public static final int[][] NPC_SPOTS = { null, { 6, 19 }, { 16, 15 }, { 30, 16 }, { 36, 17 } }; // by level
    public static final int[] BOSS = { 38, 16 };
    public static final int[][] ENEMY_SPOTS = {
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
    private static final boolean[] cleaned = new boolean[5];
    private static final BufferedImage[] cleanImg = new BufferedImage[128], pollutedImg = new BufferedImage[128]; // by tile char

    // entities / interactions
    public static NPC npc;
    public static final List<Enemy> enemies = new ArrayList<>();
    public static Wildling[] party;
    public static int currentLevel = 1;

    // UI
    private static GamePanel game;
    private static Player player;
    private static Camera camera;
    private static Dialog dialog;
    private static Menu menu;
    private static final PollutionBar pollutionBar = new PollutionBar();

    // additional
    private static boolean isMoveNPC = false;
    private static int fadeTimer = 0;

    private World() {}

    public static void reset(GamePanel panel) {
        // full reset fornew game
        game = panel;
        isMoveNPC = false;
        fadeTimer = 0;
        camera = new Camera();
        dialog = new Dialog();
        menu = new Menu(dialog, World::save, World::quitToTitle);

        Pollution.set(Pollution.START);
        currentLevel = 1;
        Arrays.fill(cleaned, false);
        enemies.clear();
        Inventory.getItems().clear();

        enemies.clear();
        for (int i = 0; i < ENEMY_SPOTS.length; i++)
            enemies.add(new Enemy(ENEMY_SPOTS[i][0], ENEMY_SPOTS[i][1], ENEMY_KINDS[i], i));
        
        int[] pos = NPC_SPOTS[1];
        npc = new NPC(pos[0], pos[1], NPC_SPRITE, Quest.forLevel(1));
        player = new Player(START[0], START[1]);
        party = Roster.starterParty();
    }

    public static void update(Input input) {
        if(dialog.isOpen()) {
            dialog.update(input);
            return;
        }

        if(fadeTimer > 0) return; 
        if(menu.isOpen()) {
            menu.update(input);
            return; 
        }
        
        player.update(input);

        for(Enemy e: enemies) e.update(player);
    }

    public static boolean load(GamePanel panel) {
        World.reset(panel);
        return SaveGame.load(player);
    }

    public static void save() {
        dialog.open(SaveGame.save(player) ? "Game saved." : "Couldn't save the game.");
    }

    public static void quitToTitle() {
        game.switchTo(new TitleScene(game));
    }

    // ================= world clean
    public static void cleanLevel(int n) {
        cleaned[n] = true; 
        enemies.removeIf(enemy -> levelAt(enemy.getTileX(), enemy.getTileY()) == n);

        // need the other algorithm too
    }

    // ================= NPC based
    public static void moveNpcToLevel(int level) {
        if(level >= NPC_SPOTS.length) return; 
        
        int[] pos = NPC_SPOTS[level];
        npc.moveToNext(pos[0], pos[1], level);
    }

    public static String interact(Entity who) {
        int x = who.facingX(), y=who.facingY();
        
        // npc check 
        if(npc.getTileX() == x && npc.getTileY() == y) {
            npc.faceTowards(who);
            String text = npc.talk(currentLevel);
            return text;
        }

        // gate check
        if(gateAt(x,y)) {
            return "Help " + npc.NAME + " clean the pollution in the area first!";
        }
        return null;
    }

    public static Quest getActiveQuest() {
        if(npc == null) return null; 

        String status = npc.quest.status;
        if(status.equals("taken") || status.equals("just-finished")) return npc.quest;
        return null;
    }

    public static void keepEnemies(List<Integer> spots) {
        enemies.removeIf(enemy -> !spots.contains(enemy.getSpot()));
    }

    // ==================== CHECKS
    public static int tileAt(int x, int y) {
        if(npc != null && npc.getTileX() == x && npc.getTileY() == y) return BLOCKED;
        if(enemyAt(x, y) != null) return BLOCKED;

        if(x < 0 || y < 0 || x >= MAP[0].length || y >= MAP.length) return BLOCKED;
        if (gateAt(x, y)) return cleaned[currentLevel] ? LAND : GATE;

        return switch (MAP[y][x]) {
            case 'T', 'R', 'W' -> BLOCKED;
            case ',' -> GRASS;
            default -> LAND;
        };
    }

    public static Enemy enemyAt(int x, int y) {
        for(Enemy e: enemies) {
            if(e.getTileX() == x && e.getTileY() == y) return e;
        }
        return null;
    }

    public static int levelAt(int x, int y) {
        return LEVELS[y][x];
    }

    public static boolean gateAt(int x, int y) {
        return (MAP[y][x] >= '1' && MAP[y][x] <= '3') && !cleaned[currentLevel];
    }

    public static boolean isCleaned(int n) { return cleaned[n]; };

    // GETTER-SETTERS
    public static void setLevel(int n) { currentLevel = n;}

    // awal buat map
    private static void loadImages() {
        for(char[] row: MAP) {
            for(char c: row) {
                if(cleanImg[c] != null) continue; 
                cleanImg[c] = readImage(CLEAN + tileName(c, true) + ".png");
                pollutedImg[c] = readImage(POISONED + tileName(c, false) + ".png");
            }
        }
    }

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

    private static BufferedImage readImage(String path) {
        try(InputStream in = World.class.getResourceAsStream(path)) {
            if(in == null) throw new IllegalArgumentException("Tile not found in path: " + path);
            return ImageIO.read(in);
        } catch (Exception e) {
            throw new RuntimeException("Could not read: " + path, e);
        }
    }

    // ===================== Map 
    // . grass
    // , tall grass
    // f flowers 
    // D den ground
    // T tree
    // R rock
    // W water
    // P path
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

    // runs once when World is first used, has to be below MAP so MAP is already filled
    static {
        loadImages();
    }
}
