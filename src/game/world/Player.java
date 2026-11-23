package game.world;

import game.Input;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

public class Player extends Entity {

    private static final String FRAMES_PATH = "/assets/sprites/character.png";
    
    private boolean triggerBattle = false;

    public Player(int tileX, int tileY) {
        super(tileX, tileY, FRAMES_PATH);
    }

    // true once after stepping into tall grass rolls an encounter
    public boolean consumeBattleTrigger() {
        boolean triggered = triggerBattle;
        triggerBattle = false;
        return triggered;
    }

    public void update(World world, Input input) {
        boolean wasMoving = moving;
        advanceStep();

        if(input.isDown(KeyEvent.VK_1)) {
            world.npc.finish();
        }

        if(wasMoving && !moving) {
            int curr = world.tileAt(tileX, tileY);
            if(curr == World.GRASS) { 
                // randomize battle chance
                if(Math.random() < 0.2) {
                    triggerBattle = true;
                    return;
                }
            }  
        }

        if (!moving) {
            int dx = 0, dy = 0;
            if (input.isDown(KeyEvent.VK_W)) dy = -1;
            else if (input.isDown(KeyEvent.VK_S)) dy = 1;
            else if (input.isDown(KeyEvent.VK_D)) dx = 1;
            else if (input.isDown(KeyEvent.VK_A)) dx = -1;

            if (dx != 0 || dy != 0) tryStep(dx, dy, world);
        }
    }


    @Override
    public void draw(Graphics2D g) {
        drawSprite(g);
    }
}
