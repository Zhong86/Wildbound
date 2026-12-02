package game.world;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import game.SpriteSheet;
import game.battle.PollutionMonster;
import game.battle.Roster;

// a pollution monster standing on the map, talking to it (E) starts a battle
public class Enemy extends Entity {

    private static final String SHEET = "/assets/sprites/monsters_16x20_sprite_sheet_clearer_colors.png";
    private static final String BOSS_SPRITE = "/assets/sprites/abyssal.png"; // one 80x64 frame
    private static final String[] KINDS = { "smog", "toxic", "trash" }; // row order in the sheet
    private static final int SIGHT = 3; // stops and looks at the player within this many tiles
    private static final int RANGE = 3; // wanders at most this many tiles from its spawn
    private static final int FRAME_TICKS = 10;
    private static final Random RANDOM = new Random();

    // every enemy of the same kind shares one loaded sheet
    private static final Map<String, SpriteSheet> SHEETS = new HashMap<>();

    private final String kind;
    private final int spot; // index in World.ENEMY_SPOTS, used by the save file
    private final SpriteSheet sheet;
    private final BufferedImage bossImage;
    private final int homeX, homeY;
    private int ticks;
    private int waitTicks; // frames left before trying the next step

    public Enemy(int tileX, int tileY, String kind, int spot) {
        super(tileX, tileY, sheetFor(kind));
        this.kind = kind;
        this.spot = spot;
        this.sheet = sheetFor(kind);
        this.bossImage = kind.equals("boss") ? new SpriteSheet(BOSS_SPRITE, 1, 1).get(0, 0) : null;
        this.ticks = spot * 7; // so they don't all bob in sync
        this.homeX = tileX;
        this.homeY = tileY;
        this.stepFrames = 24; // a bit slower than the player
        this.waitTicks = randomWait();
    }

    private static int randomWait() {
        return 60 + RANDOM.nextInt(120); // 1 to 3 seconds at 60 FPS
    }

    private static SpriteSheet sheetFor(String kind) {
        return SHEETS.computeIfAbsent(kind, k -> {
            // the boss draws its own image, the sheet is only there for Entity
            int row = java.util.Arrays.asList(KINDS).indexOf(k.equals("boss") ? "toxic" : k);
            if (row < 0) throw new IllegalArgumentException("Unknown enemy kind: " + k);
            return new SpriteSheet(SHEET, row, 16, 20, 4, 4);
        });
    }

    public void update(World world, Entity player) {
        ticks++;
        advanceStep();
        if (moving) return;

        // the boss guards its den and never wanders off
        if (isBoss()) {
            faceTowards(player);
            return;
        }

        // hold still near the player so they can walk up and fight it
        int dx = player.getTileX() - tileX, dy = player.getTileY() - tileY;
        if (Math.abs(dx) + Math.abs(dy) <= SIGHT) {
            faceTowards(player);
            return;
        }

        if (--waitTicks > 0) return;
        waitTicks = randomWait();

        int dir = RANDOM.nextInt(4);
        int nx = tileX + DX[dir], ny = tileY + DY[dir];
        if (canWanderTo(nx, ny, world, player))
            tryStep(DX[dir], DY[dir], world);
        else
            facing = dir; // just look around instead
    }

    // stays near its spawn, inside its own area, and off the player's tiles
    private boolean canWanderTo(int x, int y, World world, Entity player) {
        if (Math.abs(x - homeX) + Math.abs(y - homeY) > RANGE) return false;
        if (world.levelAt(x, y) != world.levelAt(homeX, homeY)) return false;
        if (x == player.getTileX() && y == player.getTileY()) return false;
        return x != player.nextTileX() || y != player.nextTileY();
    }

    // a fresh monster for the battle screen
    public PollutionMonster toMonster() {
        return switch (kind) {
            case "boss" -> Roster.boss();
            case "smog" -> Roster.smog();
            case "toxic" -> Roster.toxic();
            default -> Roster.trash();
        };
    }

    public int getSpot() { return spot; }

    public boolean isBoss() { return kind.equals("boss"); }

    // the boss is wider than a tile, it blocks the 3x2 tiles at its feet
    public boolean occupies(int x, int y) {
        if (isBoss())
            return Math.abs(x - tileX) <= 1 && y <= tileY && y >= tileY - 1;
        return (x == tileX && y == tileY) || (x == nextTileX() && y == nextTileY());
    }

    // the idle loop doubles as the walk cycle, the sheet has no walking frames
    @Override
    protected BufferedImage currentFrame() {
        return sheet.get(facing, ticks / FRAME_TICKS % sheet.framesPerDir());
    }

    @Override
    public void draw(Graphics2D g) {
        if (!isBoss()) {
            drawSprite(g);
            return;
        }

        // centered on its tile and standing on it
        g.drawImage(bossImage, pixelX() + (TILE - bossImage.getWidth()) / 2,
                pixelY() + TILE - bossImage.getHeight(), null);
    }
}
