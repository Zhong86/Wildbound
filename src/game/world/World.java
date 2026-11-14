package game.world;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public class World {

    private static final String MAP_PATH = "/assets/maps/map.txt";
    private static final String LEVELS_PATH = "/assets/maps/levels.txt";
    private static final String NPC_SPRITE = "/assets/sprites/npc.png";

    private final TileMap map;
    public final List<NPC> npcs = new ArrayList<>();
    public final List<Enemy> enemies = new ArrayList<>();

    private int startX, startY;

    public World() {
        map = new TileMap(MAP_PATH, LEVELS_PATH);

         for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                switch (map.takeSpawn(x, y)) {
                    case 'S' -> { startX = x; startY = y; }
                    case 'N' -> npcs.add(createNpc(x,y));
                    case 'E' -> { }
                    case 'B' -> { }
                }
            }
        }
        map.buildImages();
    }

    private NPC createNpc(int x, int y) {
        int level = map.levelAt(x, y);
        return new NPC(x,y, NPC_SPRITE, NPC.linesFor(level), Quest.forLevel(level));
    }

    public String interact(Entity who) {
        int x = who.facingX(), y = who.facingY();

        NPC npc = npcAt(x, y);
        if(npc != null) {
            npc.faceTowards(who);
            return npc.talk(this);
        }

        int gate = map.gateAt(x, y);
        if(gate != 0 && !map.isCleaned(gate)) return "Help Bob clean the pollution in the area first!";

        return null;
    }

    public int tileAt(int x, int y) {
        if(npcAt(x, y) != null) return TileMap.BLOCKED;
        return map.tileAt(x, y);
    }

    public NPC npcAt(int x, int y) {
        for(NPC npc: npcs) {
            if(npc.getTileX() == x && npc.getTileY() == y) return npc;
        }
        return null;
    }

    public int getStartX() { return startX; }
    public int getStartY() { return startY; }
    public int getPixelWidth() { return map.getPixelWidth(); }
    public int getPixelHeight() { return map.getPixelHeight(); }

    public void draw(Graphics2D g) {
        map.draw(g);
        for (NPC npc : npcs) npc.draw(g);
        for (Enemy enemy: enemies) enemy.draw(g);
    }
}
