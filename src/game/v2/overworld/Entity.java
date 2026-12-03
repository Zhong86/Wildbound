package game.v2.overworld;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;

import javax.imageio.ImageIO;

public abstract class Entity {

    public static final int TILE = 16;
    public static final int DOWN = 0, UP = 1, LEFT = 2, RIGHT = 3;
    protected static final int[] DX = { 0, 0, -1, 1 };
    protected static final int[] DY = { 1, -1, 0, 0 };
    protected final int DIR_N = 4;
    protected final int FRAMES_N = 3;

    // rendering sprites
    protected final BufferedImage[][] frames;

    protected int tileX, tileY;
    protected int pixelOffsetX, pixelOffsetY;

    protected int facing = DOWN;

    protected boolean moving;
    protected boolean footToggle;

    protected int moveTicks;
    protected int stepFrames = 16; // when = 16, moves 1 tick per frame because 1 tile size is 16

    protected int dirX, dirY;

    public Entity(int tileX, int tileY, String spritePath) {
        this.tileX = tileX;
        this.tileY = tileY;

        // get walking frame from asset
        try (InputStream in = Entity.class.getResourceAsStream(spritePath)) {
            if (in == null)
                throw new IllegalArgumentException("Sprite not found on path: " + spritePath);
            BufferedImage sheet = ImageIO.read(in);
            if (!spritePath.endsWith("abyssal.png")) {
                int frameW = sheet.getWidth() / FRAMES_N; // e.g. 48 / 3 = 16
                int frameH = sheet.getHeight() / DIR_N; // e.g. 80 / 4 = 20
                frames = new BufferedImage[DIR_N][FRAMES_N];
                for (int i = 0; i < DIR_N; i++) {
                    for (int j = 0; j < FRAMES_N; j++) {
                        frames[i][j] = sheet.getSubimage(
                                j * frameW, i * frameH, frameW, frameH);
                    }
                }
            } else {
                frames = new BufferedImage[1][1];
                frames[0][0] = sheet;
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load sprite in path: " + spritePath, e);
        }
    }

    // calculating movement
    public boolean tryStep(int dx, int dy) {
        if (moving)
            return false;
        setFacing(dx, dy);
        int nextTile = World.tileAt(tileX + dx, tileY + dy);
        if (nextTile != 0 && nextTile != 1)
            return false;
        dirX = dx;
        dirY = dy;
        moving = true;
        moveTicks = 0;
        return true;
    }

    protected void advanceStep() {
        if (!moving)
            return;
        moveTicks++;
        pixelOffsetX = dirX * TILE * moveTicks / stepFrames;
        pixelOffsetY = dirY * TILE * moveTicks / stepFrames;

        if (moveTicks >= stepFrames) {
            tileX += dirX;
            tileY += dirY;
            pixelOffsetX = 0;
            pixelOffsetY = 0;
            moving = false;
            footToggle = !footToggle;
        }
    }

    protected void setFacing(int dx, int dy) {
        if (dy > 0)
            facing = DOWN;
        else if (dy < 0)
            facing = UP;
        else if (dx > 0)
            facing = RIGHT;
        else if (dx < 0)
            facing = LEFT;
    }

    public void faceTowards(Entity other) {
        setFacing(other.tileX - tileX, other.tileY - tileY);
    }

    // render movement sprite
    protected BufferedImage currentFrame() {
        // start animation after half of a tile
        if (!moving || moveTicks < stepFrames / 2)
            return frames[facing][0];
        return frames[facing][footToggle ? 1 : 2];
    }

    // a sprite taller than a tile stands on its tile, the extra height goes upward
    protected void drawSprite(Graphics2D g) {
        BufferedImage frame = currentFrame();
        g.drawImage(frame, pixelX(), pixelY() + TILE - frame.getHeight(), null);
    }

    public abstract void draw(Graphics2D g);

    public int getFacing() { return facing; }
    public void setFacing(int n) { facing = n; }

    public int facingX() {
        return tileX + DX[facing];
    }

    public int facingY() {
        return tileY + DY[facing];
    }

    public int getTileX() {
        return tileX;
    }

    public int getTileY() {
        return tileY;
    }

    public boolean isMoving() {
        return moving;
    }

    public int pixelX() {
        return tileX * TILE + pixelOffsetX;
    }

    public int pixelY() {
        return tileY * TILE + pixelOffsetY;
    }

    // to check if entity is moving towards another tile
    public int nextTileX() {
        return moving ? tileX + dirX : tileX;
    }

    public int nextTileY() {
        return moving ? tileY + dirY : tileY;
    }

    public void setTileX(int tileX) {
        this.tileX = tileX;
    }

    public void setTileY(int tileY) {
        this.tileY = tileY;
    }
}
