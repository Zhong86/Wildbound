package game.overworld;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

import game.Input;

public class Player extends Entity {

    private static final String FRAMES_PATH = "/assets/sprites/character.png";

    public boolean triggerBattle = false;

    public Player(int tileX, int tileY) {
        super(tileX, tileY, FRAMES_PATH);
    }

    public void update(Input input) {
        boolean wasMoving = moving;
        advanceStep();

        if (wasMoving && !moving) {
            int curr = World.tileAt(tileX, tileY);
            if (curr == World.GRASS) {
                if (Math.random() < 0.2 && World.canTriggerBattle(tileX, tileY)) {
                    triggerBattle = true;
                    return;
                }
            }
        }


        if (!moving) {
            int dx = 0, dy = 0;
            if (input.isDown(KeyEvent.VK_W))
                dy = -1;
            else if (input.isDown(KeyEvent.VK_S))
                dy = 1;
            else if (input.isDown(KeyEvent.VK_D))
                dx = 1;
            else if (input.isDown(KeyEvent.VK_A))
                dx = -1;

            if (dx != 0 || dy != 0)
                tryStep(dx, dy);
        }

    }

    @Override
    public void draw(Graphics2D g) {
        drawSprite(g);
    }
}
