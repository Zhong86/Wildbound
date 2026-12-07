package game.overworld;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.imageio.ImageIO;

import game.Camera;
import game.GamePanel;
import game.Input;
import game.battle.Battle;
import game.battle.BossMonster;
import game.battle.Roster;
import game.Dialog;
import game.Menu;
import game.Pollution;
import game.SaveGame;
import game.SoundManager;
import game.battle.PollutionMonster;
import game.battle.Wildling;

public class World {

    // assets
    public static final int TILE = Entity.TILE;
    public static final String NPC_SPRITE = "/assets/sprites/npc.png";
    public static final String CLEAN = "/assets/tiles/clean/";
    public static final String POISONED = "/assets/tiles/poisoned/";
    public static final int BLOCKED = -1, LAND = 0, GRASS = 1, GATE = 2;

    // positions
    public static final int[] START = { 4, 14 };
    public static final int[][] NPC_SPOTS = { null, { 6, 19 }, { 16, 15 }, { 30, 16 }, { 36, 17 } }; // by level
    public static final int[] BOSS = { 38, 16 };
    public static final int[][] ENEMY_SPOTS = {
            { 10, 19 }, { 11, 28 }, { 17, 32 }, // level 1
            { 21, 7 }, { 10, 10 }, { 19, 16 }, // level 2
            { 32, 13 }, { 36, 27 }, { 44, 30 } // level 3
    };
    private static final String[] ENEMY_KINDS = {
            "trash", "trash", "trash",
            "toxic", "toxic", "trash",
            "smog", "smog", "smog"
    };
    private static final int POLLUTION_DECREASE = -10;

    // map
    private static final boolean[] cleaned = new boolean[5];
    private static final BufferedImage[] cleanImg = new BufferedImage[128], pollutedImg = new BufferedImage[128]; // by
                                                                                                                  // tile
                                                                                                                  // char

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
    private static boolean isBlackOut = false;
    private static int fadeTimer = 0;
    private static int quitFadeTimer = 0;
    private static PollutionMonster battleEnemy;
    private static Enemy battleSource;
    private static boolean isEnding = false;
    public static boolean isStart = false;

    private World() {
    }

    public static void reset(GamePanel panel) {
        // full reset fornew game
        game = panel;
        isMoveNPC = false;
        isEnding = false;
        isStart = false;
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
        enemies.add(new Enemy(BOSS[0], BOSS[1], "boss", 9));

        int[] pos = NPC_SPOTS[1];
        npc = new NPC(pos[0], pos[1], NPC_SPRITE, Quest.forLevel(1));
        player = new Player(START[0], START[1]);
        party = Roster.starterParty();
    }

    public static void update(Input input) {
        if (dialog.isOpen()) {
            dialog.update(input);
            return;
        }

        if (isEnding) {
            isEnding = false;
            game.showEnding();
            return;
        }

        if (fadeTimer > 0)
            return;
        if (menu.isOpen()) {
            menu.update(input);
            return;
        }

        player.update(input);
        if (player.triggerBattle) {
            startBattle(Roster.randomEnemy(), null);
            player.triggerBattle = false;
            return;
        }

        for (Enemy e : enemies)
            e.update(player);

        if (!player.isMoving() && input.wasPressed(KeyEvent.VK_ENTER)) {
            Enemy enemy = World.enemyAt(player.facingX(), player.facingY());
            if (enemy != null) {
                enemy.faceTowards(player);

                Quest quest = World.getActiveQuest();
                if (enemy.getKind().equals("boss")
                        && (quest == null || !quest.tasks.containsKey("defeat_boss_monster"))) {
                    dialog.open(
                            "A huge pollution monster blocks the den.\nTalk to " + npc.NAME + " before you face it.");
                    return;
                }
                startBattle(enemy.toMonster(), enemy);
                return;
            }
            String text = interact(player);
            if (text != null)
                dialog.open(text);

        }
        if (!player.isMoving() && input.wasPressed(KeyEvent.VK_ESCAPE))
            menu.open();

        camera.follow(player.pixelX(), player.pixelY());

        if (isStart) {
            isStart = false;
            dialog.open("Welcome to WILDBOUND! Start the game by talking to BOB! Make sure you avoid the grass!");
            return;
        }
    }

    public static void startBattle(PollutionMonster enemy, Enemy source) {
        battleEnemy = enemy;
        battleSource = source;
        Battle battle = new Battle(party, enemy);
        game.showOverlay(battle.getPanel());
    }

    public static void endBattle(boolean win) {
        PollutionMonster enemy = battleEnemy;
        Enemy source = battleSource;
        battleEnemy = null;
        battleSource = null;

        SoundManager.playMusic("/assets/audio/overworld.wav");
        game.closeOverlay();
        if (win) {
            if (enemy instanceof BossMonster)
                Pollution.set(0);
            else
                Pollution.change(POLLUTION_DECREASE);

            if (source != null)
                enemies.remove(source);
            Quest quest = getActiveQuest();
            if (quest == null)
                return;

            quest.addProgress("defeat_" + monsterKey(enemy) + "_monster", 1);
            quest.pollutionProgress(Pollution.get());

            dialog.open("You defeated an enemy! You reduced Pollution by " + (-1 * POLLUTION_DECREASE) + " %");

            if (quest.isComplete()) {
                if (currentLevel < 5)
                    cleanLevel(currentLevel++);
                dialog.open("Area cleaned! Talk to " + npc.NAME + ".");
            }
        } else {
            dialog.open("All of your wildings have fainted! You blacked out...");
            isBlackOut = true;
            return;
        }
    }

    public static boolean load(GamePanel panel) {
        World.reset(panel);
        return SaveGame.load(player);
    }

    public static void save() {
        dialog.open(SaveGame.save(player) ? "Game saved." : "Couldn't save the game.");
    }

    public static void quitToTitle() {
        game.showTitle();
    }

    private static String monsterKey(PollutionMonster enemy) {
        if (enemy instanceof BossMonster)
            return "boss";
        return switch (enemy.getElement()) {
            case "toxic" -> "toxic";
            case "smog" -> "smog";
            default -> "trash";
        };
    }

    // ================= world clean
    public static void cleanLevel(int n) {
        cleaned[n] = true;
        enemies.removeIf(enemy -> levelAt(enemy.getTileX(), enemy.getTileY()) == n);

        // need the other algorithm too
    }

    public static boolean canTriggerBattle(int x, int y) {
        return !cleaned[levelAt(x, y)];
    }

    // ================= NPC based
    public static void moveNpcToLevel(int level) {
        if (level >= NPC_SPOTS.length)
            return;

        int[] pos = NPC_SPOTS[level];
        npc.moveToNext(pos[0], pos[1], level);
    }

    public static String interact(Entity who) {
        int x = who.facingX(), y = who.facingY();

        // npc check
        if (npc.getTileX() == x && npc.getTileY() == y) {
            npc.faceTowards(who);
            String text = npc.talk(currentLevel);
            if (npc.quest != null && npc.quest.status.equals("done")) {
                npc.quest.giveReward();
                if (npc.quest.reward.startsWith("game_finished"))
                    isEnding = true;
                else
                    isMoveNPC = true;
            }
            return text;
        }

        // gate check
        if (gateAt(x, y)) {
            return "Help " + npc.NAME + " clean the pollution in the area first!";
        }
        return null;
    }

    public static Quest getActiveQuest() {
        if (npc == null)
            return null;

        String status = npc.quest.status;
        if (status.equals("taken") || status.equals("just-finished"))
            return npc.quest;
        return null;
    }

    public static void keepEnemies(List<Integer> spots) {
        enemies.removeIf(enemy -> !spots.contains(enemy.getSpot()));
    }

    // ==================== CHECKS
    public static int tileAt(int x, int y) {
        if (npc != null && npc.getTileX() == x && npc.getTileY() == y)
            return BLOCKED;
        if (enemyAt(x, y) != null)
            return BLOCKED;

        if (x < 0 || y < 0 || x >= MAP[0].length || y >= MAP.length)
            return BLOCKED;
        if (gateAt(x, y))
            return cleaned[currentLevel] ? LAND : GATE;

        return switch (MAP[y][x]) {
            case 'T', 'R', 'W' -> BLOCKED;
            case ',' -> GRASS;
            default -> LAND;
        };
    }

    public static Enemy enemyAt(int x, int y) {
        for (Enemy e : enemies) {
            if (e.getTileX() == x && e.getTileY() == y)
                return e;
            else if (e.getKind().equals("boss")) {
                boolean insideX = x >= e.getTileX() -2 && x < e.getTileX() + 3;
                boolean insideY = y >= e.getTileY() -5 && y < e.getTileY() + 1;
                if (insideX && insideY)
                    return e;
            }
        }
        return null;
    }

    public static int levelAt(int x, int y) {
        return LEVELS[y][x];
    }

    public static boolean gateAt(int x, int y) {
        return (MAP[y][x] >= '1' && MAP[y][x] <= '3') && !cleaned[MAP[y][x] - '0'];
    }

    public static boolean isCleaned(int n) {
        return cleaned[n];
    };

    // GETTER-SETTERS
    public static int getPixelWidth() {
        return MAP[0].length * TILE;
    }

    public static int getPixelHeight() {
        return MAP.length * TILE;
    }

    public static void setLevel(int n) {
        currentLevel = n;
    }

    private static void fadeAndMoveNpc(Graphics2D g) {
        if (fadeTimer == 0 && !dialog.isOpen() && isMoveNPC) {
            isMoveNPC = false;
            fadeTimer = 40;
        }
        if (fadeTimer == 0)
            return;

        fadeTimer--;
        if (fadeTimer == 20) {
            moveNpcToLevel(currentLevel);
        }

        int alpha = 255 * (20 - Math.abs(fadeTimer - 20)) / 20;
        g.setColor(new Color(0, 0, 0, alpha));
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
    }

    private static void fadeAndGoToTitleScreen(Graphics2D g) {
        if (quitFadeTimer == 0 && !dialog.isOpen() && isBlackOut) {
            isBlackOut = false;
            quitFadeTimer = 40;
        }
        if (quitFadeTimer == 0)
            return;

        quitFadeTimer--;
        if (quitFadeTimer == 20) {
            quitToTitle();
        }

        int alpha = 255 * (20 - Math.abs(quitFadeTimer - 20)) / 20;
        g.setColor(new Color(0, 0, 0, alpha));
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
    }

    // ========= DRAW
    public static void drawMap(Graphics2D g) {
        Rectangle view = g.getClipBounds();
        int firstX = 0, firstY = 0, lastX = MAP[0].length - 1, lastY = MAP.length - 1;

        if (view != null) {
            firstX = Math.max(0, view.x / TILE);
            firstY = Math.max(0, view.y / TILE);
            lastX = Math.min(lastX, (view.x + view.width) / TILE);
            lastY = Math.min(lastY, (view.y + view.height) / TILE);
        }

        for (int y = firstY; y <= lastY; y++) {
            for (int x = firstX; x <= lastX; x++) {
                char c = MAP[y][x];
                int owner = LEVELS[y][x];
                if (c >= '1' && c <= '3') {
                    int gate = c - '0';
                    if (cleaned[gate])
                        c = 'P';
                    else
                        owner = gate;
                }
                g.drawImage(cleaned[owner] ? cleanImg[c] : pollutedImg[c], x * TILE, y * TILE, null);
            }
        }
    }

    private static void drawWorld(Graphics2D g) {
        drawMap(g);
        npc.draw(g);
        for (Enemy enemy : enemies)
            enemy.draw(g);
    }

    public static void draw(Graphics2D g) {
        Graphics2D worldG = (Graphics2D) g.create();
        worldG.translate(-camera.getX(), -camera.getY());
        drawWorld(worldG);
        player.draw(worldG);
        worldG.dispose();

        pollutionBar.draw(g);
        menu.draw(g);
        dialog.draw(g);
        fadeAndMoveNpc(g);
        fadeAndGoToTitleScreen(g);
    }

    // awal buat map
    private static void loadImages() {
        for (char[] row : MAP) {
            for (char c : row) {
                if (cleanImg[c] != null)
                    continue;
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
        try (InputStream in = World.class.getResourceAsStream(path)) {
            if (in == null)
                throw new IllegalArgumentException("Tile not found in path: " + path);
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
            { 'T', 'T', 'T', 'T', 'T', 'T', 'R', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'R', 'R', 'R', 'R', 'R',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'T', 'R', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'R', 'R', 'R', 'R', 'R',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'R', 'R', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'R', 'R', 'T', 'T', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'R', 'R', 'R', 'T', '.', '.', '.', '.', '.', '.', '.', '.', 'f', '.', '.', 'T', 'T',
                    'T', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'R', 'R', 'R', 'T', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'R', 'R', 'R', 'T', 'T', 'T', '.', 'T', 'T', 'T', 'T', '.', '.', 'T', 'T', 'T', 'T',
                    'T', 'W', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'W', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'R', 'T', 'R', 'R', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', '.', '.', '.', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', '.', 'W', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'R', 'R', 'R', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'f', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', 'T',
                    '.', '.', 'W', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'R', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.',
                    '.', '.', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', '.', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', '.', '.', '.', '.', 'f', '.', '.', '.', '.', '.', '.',
                    '.', 'W', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', ',', ',', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', ',', ',', ',', '.', '.', '.', '.', '.', '.', '.',
                    'W', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', ',', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', ',', ',', ',', ',', ',', '.', '.', '.', '.', '.', '.',
                    'W', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', ',', ',', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'R', 'R' },
            { 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'P', ',', '.', 'f', '.', '.', '.',
                    '.', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', ',', ',', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'R', 'R' },
            { 'T', 'T', 'T', 'T', ',', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'P', 'P', '.', '.', '.', '.', '.',
                    'W', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', ',', '.', 'T', 'T', 'T', 'T', 'D', 'D', 'D', 'T',
                    'R', 'R', 'T', 'T', 'T', 'R', 'R' },
            { 'T', 'T', 'T', 'T', '.', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'P', 'P', 'P', 'P', 'P', 'P', 'P',
                    'P', 'P', 'P', 'P', 'P', 'P', '2', 'P', 'P', 'P', 'P', ',', 'T', 'T', 'D', 'D', 'D', 'D', 'D', 'D',
                    'R', 'R', 'T', 'T', 'T', 'T', 'R' },
            { 'T', 'T', 'R', 'R', 'P', ',', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'P', 'P', '.', '.', '.', '.', '.',
                    'P', 'P', 'P', 'P', 'P', 'P', '2', 'P', 'P', 'P', 'P', ',', 'T', 'R', 'D', 'D', 'D', 'D', 'D', 'D',
                    'R', 'R', 'R', 'T', 'T', 'T', 'T' },
            { 'T', 'R', 'R', 'T', 'P', ',', ',', ',', 'T', 'T', 'T', 'T', 'T', 'T', 'P', 'P', 'T', 'T', ',', '.', ',',
                    'W', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', 'P', ',', 'T', 'R', 'D', 'D', 'D', 'D', 'D', 'D',
                    'D', 'R', 'R', 'T', 'T', 'T', 'T' },
            { 'R', 'R', 'R', 'T', 'P', 'P', ',', ',', ',', ',', 'T', 'T', 'T', 'T', '1', '1', 'T', 'T', 'R', 'R', 'W',
                    'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', 'P', ',', 'T', 'R', 'D', 'D', 'D', 'D', 'D', 'D',
                    'D', 'R', 'R', 'T', 'T', 'T', 'T' },
            { 'R', 'R', 'T', 'T', 'T', 'P', ',', ',', ',', ',', ',', ',', 'T', 'T', 'P', 'P', 'T', 'T', 'T', 'T', 'R',
                    'R', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', 'P', '.', 'T', 'R', 'D', 'D', 'D', 'D', 'D', 'D',
                    'R', 'R', 'R', 'T', 'T', 'T', 'T' },
            { 'R', 'R', 'T', 'T', 'T', 'P', '.', ',', ',', ',', '.', ',', ',', ',', 'P', 'P', 'T', 'T', 'T', 'T', 'T',
                    'T', 'W', 'W', 'T', 'T', 'T', 'T', 'T', 'T', '.', 'P', '.', 'R', 'R', 'R', 'D', 'D', 'D', 'D', 'R',
                    'R', 'R', ',', 'T', 'T', 'T', 'T' },
            { 'R', 'R', 'R', 'T', ',', 'P', '.', '.', '.', ',', ',', ',', ',', ',', 'P', 'P', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', 'P', 'T', ',', 'R', 'R', 'R', 'R', '3', '3', 'R',
                    'R', ',', ',', 'T', 'T', 'T', 'T' },
            { 'R', 'R', 'R', 'T', '.', 'P', 'P', 'P', 'P', 'P', 'P', 'P', 'P', 'P', 'P', '.', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'f', 'P', '.', ',', '.', 'R', 'R', 'R', 'P', 'P', 'R',
                    ',', ',', '.', 'T', 'T', 'T', 'T' },
            { 'R', 'R', 'T', 'T', '.', '.', '.', '.', '.', '.', '.', ',', ',', ',', '.', '.', 'T', 'T', 'T', 'T', 'T',
                    'T', 'W', 'W', 'T', 'T', 'T', 'T', 'T', 'T', '.', 'P', 'P', 'P', 'P', 'P', 'P', 'P', 'P', '.', '.',
                    '.', '.', '.', 'T', 'T', 'T', 'T' },
            { 'R', 'R', 'T', 'T', '.', '.', '.', '.', '.', 'f', 'R', ',', ',', ',', '.', '.', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', 'f', '.', '.', '.', '.', '.', '.', '.', '.',
                    '.', '.', 'T', 'T', 'T', 'T', 'T' },
            { 'T', 'T', 'T', '.', '.', '.', '.', '.', '.', '.', 'f', ',', ',', ',', '.', '.', 'T', 'T', 'T', 'T', 'T',
                    'T', 'W', 'W', 'T', 'T', 'T', 'T', 'T', 'R', 'R', 'R', '.', '.', 'f', '.', '.', '.', '.', '.', '.',
                    '.', '.', 'T', 'T', 'T', 'T', 'R' },
            { 'T', 'T', 'T', '.', '.', '.', '.', '.', '.', '.', '.', '.', ',', ',', '.', '.', 'T', 'T', 'T', 'T', 'T',
                    'T', 'W', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', '.', 'f', 'f', '.', '.', '.', '.', '.', 'T',
                    'T', '.', '.', '.', 'T', 'T', 'R' },
            { 'T', 'T', 'T', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', 'T', 'T', 'T', 'T', 'T',
                    'T', 'W', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', '.', '.', '.', '.', '.', '.', '.', 'T',
                    '.', '.', '.', '.', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'f', '.', '.', '.', '.', '.', 'T', 'T',
                    'T', 'T', '.', '.', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', ',', ',', '.', '.', '.', '.', '.', '.', ',', ',', ',', '.', '.', '.', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', '.', '.', '.', '.', 'T', 'T',
                    'T', 'T', ',', '.', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', ',', ',', ',', ',', ',', ',', ',', ',', ',', ',', 'T', 'T', 'T', '.', '.', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', '.', 'f', 'T', 'T', 'T',
                    'T', ',', ',', '.', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', ',', ',', ',', ',', ',', ',', ',', ',', ',', 'T', 'T', 'T', 'T', '.', 'f', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', '.', '.', 'T', 'T', 'T',
                    'T', ',', ',', '.', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', ',', ',', ',', ',', ',', ',', ',', ',', ',', 'T', 'T', 'T', 'T', '.', '.', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', '.', '.', 'T', 'T', 'T',
                    ',', ',', ',', '.', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'T', ',', ',', ',', ',', ',', 'T', 'T', 'T', ',', ',', '.', '.', '.', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', '.', '.', '.', 'T', 'T', 'T',
                    'T', ',', ',', '.', '.', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'R', 'R', 'T', '.', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'R', 'R', 'R', 'T', 'T', 'T', 'T' },
            { 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T',
                    'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'T', 'R', 'R', 'R', 'R',
                    'R', 'R', 'R', 'R', 'T', 'T', 'T' }
    };

    // which level (area) each tile belongs to
    private static final int[][] LEVELS = {
            { 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
                    2, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3,
                    3, 3, 4, 4, 4, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3,
                    4, 4, 4, 4, 4, 4, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3,
                    4, 4, 4, 4, 4, 4, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3,
                    4, 4, 4, 4, 4, 4, 4, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3,
                    4, 4, 4, 4, 4, 4, 4, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3,
                    4, 4, 4, 4, 4, 4, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3,
                    3, 4, 4, 4, 4, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3,
                    3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 }
    };

    static {
        loadImages();
    }
}
