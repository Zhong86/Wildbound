package game.world;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

import game.Camera;
import game.GamePanel;
import game.Input;
import game.Scene;
import game.ui.Dialog;

public class OverworldScene implements Scene {

    private final GamePanel game;

    private final World world = new World();
    private final Player player = new Player(world.getStartX(), world.getStartY());
    private final Camera camera = new Camera();
    private final Dialog dialog = new Dialog();

    public OverworldScene(GamePanel game) {
        this.game = game;
    }

    @Override
    public void update(Input input) {
        if(dialog.isOpen()) {
            dialog.update(input);
            return;
        }

        player.update(world, input);

        if(!player.isMoving() && input.wasPressed(KeyEvent.VK_E)) {
            String text = world.interact(player);
            if(text != null) System.out.println(text);
            //if(text != null) dialog.open(text);
        }

        camera.follow(player.pixelX(), player.pixelY(), world);
    }

    @Override
    public void draw(Graphics2D g) {
        Graphics2D worldG = (Graphics2D) g.create();
        worldG.translate(-camera.getX(), -camera.getY());
        world.draw(worldG);
        player.draw(worldG); 
        worldG.dispose();

        dialog.draw(g);
    }
}
