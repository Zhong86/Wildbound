package game.v2.overworld;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;

import game.battle.PollutionMonster;

public class Enemy extends Entity {

    private static final String BOSS_SPRITE = "/assets/sprites/abyssal.png";

    private static final String[] KINDS = { "smog", "toxic", "trash" };

    private final String kind;
    private final int spot;
    private final int homeX, homeY;

    // utk random movement
    private static final int RANGE = 5;
    private static final int FRAME_TICKS = 10;
    private static final Random RANDOM = new Random();
    private int ticks;
    private int waitTicks;

    public Enemy(int tileX, int tileY, String kind, int spot) {
        super(tileX, tileY, kind.equals("boss") ? BOSS_SPRITE : "/assets/sprites/" + kind + ".png");

        this.kind = kind;
        this.spot = spot;
        this.ticks = spot * 4; // so they don't all bob in sync, can use any number
        this.homeX = tileX;
        this.homeY = tileY;
        this.stepFrames = 24; // a bit slower than the player
        this.waitTicks = randomWait();
    }

    private static int randomWait() {
        return 60 + RANDOM.nextInt(120);
    }

    public void update(World world, Entity player) {
        if(kind.equals("boss")) {
            faceTowards(player);
            return;
        }

        ticks++; 
        advanceStep();
        if(moving) return;

        if(--waitTicks > 0) return; 
        waitTicks = randomWait();

        int dir = RANDOM.nextInt(4);
        int nextX = tileX + DX[dir], nextY = tileY + DY[dir];
        if(canWanderTo(nextX, nextY, player)) tryStep(DX[dir], DY[dir]);
        else facing = dir;
    }

    private boolean canWanderTo(int x, int y, Entity player) {
        if(Math.abs(x - homeX) + Math.abs(y - homeY) > RANGE) return false; 
        if(World.levelAt(x, y) != World.levelAt(homeX, homeY)) return false;
        if(x == player.getTileX() && y == player.getTileY()) return false; 
        return x != player.nextTileX() || y != player.nextTileY();
    }

    public PollutionMonster toMonster() {
        return switch (kind) {
            case "boss" -> Roster.boss(); 
            case "smog" -> Roster.smog();
            case "toxic" -> Roster.toxic();
            default -> Roster.trash();
        };
    }

    @Override
    public void draw(Graphics2D g) {
        if(!kind.equals("boss")) {
            drawSprite(g);
            return;
        }

        BufferedImage bossImg = frames[0][0];
        g.drawImage(
            bossImg, pixelX() + (TILE - bossImg.getWidth()) / 2, 
            pixelY() + TILE - bossImg.getHeight(), null
        );
    }

    // Getter-Setters
    public int getSpot() { return spot; }
}
