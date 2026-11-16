package game.world;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public class World {

    private static final String MAP_PATH = "/assets/maps/map.txt";
    private static final String LEVELS_PATH = "/assets/maps/levels.txt";
    private static final String NPC_SPRITE = "/assets/sprites/npc.png";

    private final TileMap map;
    public static NPC npc;
    private final int[][] npcSpots = new int[5][];
    public final List<Enemy> enemies = new ArrayList<>();
    public final Inventory inventory = new Inventory();

    private int startX, startY;

    public World() {
        map = new TileMap(MAP_PATH, LEVELS_PATH);

        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                switch (map.takeSpawn(x, y)) {
                    case 'S' -> {
                        startX = x;
                        startY = y;
                    }
                    case 'N' -> npcSpots[map.levelAt(x, y)] = new int[] { x, y };
                    case 'E' -> {
                    }
                    case 'B' -> {
                    }
                }
            }
        }
        map.buildImages();
        npc = createNpc(1);
    }

    private NPC createNpc(int level) {
        int[] spot = npcSpots[level];
        return new NPC(spot[0], spot[1], NPC_SPRITE, NPC.linesFor(level), Quest.forLevel(level));
    }

    private void moveNpcToNextLevel() {
        int next = map.levelAt(npc.getTileX(), npc.getTileY()) + 1;
        if (next < npcSpots.length && npcSpots[next] != null) {
            npc.moveToNext(npcSpots[next][0], npcSpots[next][1], next);
        }
    }

    public String interact(Entity who) {
        int x = who.facingX(), y = who.facingY();

        NPC npc = npcAt(x, y);
        if (npcAt(x, y) != null) {
            npc.faceTowards(who);
            String text = npc.talk(this);
            if (npc.questDone()) {
                String r = npc.getReward();
                inventory.add(r.substring(0,r.indexOf("_")), Integer.parseInt(r.substring(r.indexOf("_"+1))));
                moveNpcToNextLevel();
            }
            return text;
        }

        int gate = map.gateAt(x, y);
        if (gate != 0 && !map.isCleaned(gate))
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

    public int tileAt(int x, int y) {
        if (npcAt(x, y) != null)
            return TileMap.BLOCKED;
        return map.tileAt(x, y);
    }

    public NPC npcAt(int x, int y) {
        if (npc != null && npc.getTileX() == x && npc.getTileY() == y)
            return npc;
        return null;
    }

    public int getStartX() {
        return startX;
    }

    public int getStartY() {
        return startY;
    }

    public int getPixelWidth() {
        return map.getPixelWidth();
    }

    public int getPixelHeight() {
        return map.getPixelHeight();
    }

    public void draw(Graphics2D g) {
        map.draw(g);
        npc.draw(g);
        for (Enemy enemy : enemies)
            enemy.draw(g);
    }
}
