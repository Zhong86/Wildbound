package game;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;

import game.overworld.World;

public class GamePanel extends JPanel {

    private static final int FPS = 60;
    public static final int SCALE = 4;
    public static final int WIDTH = 320, HEIGHT = 180;

    private final Input input;
    private final Timer timer;

    private TitleScene title;
    private EndingScene ending;
    private JComponent overlay; // a Swing screen (e.g. battle) shown in place of the game

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH * SCALE, HEIGHT * SCALE));
        setFocusable(true);
        setBackground(Color.black);

        input = new Input();
        addKeyListener(input); // handle keyboard input with our custom Input
        setFocusTraversalKeysEnabled(false);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                input.releaseAll();
            }
        });
        showTitle();

        // makes the game update and repaint every Frame
        timer = new Timer(1000 / FPS, e -> {
            update();
            repaint();
        });
    }

    public void start() {
        timer.start();
    }

    // pauses the game and shows another component in this panel's spot in the
    // window
    public void showOverlay(JComponent component) {
        Container parent = getParent();
        timer.stop();
        input.releaseAll();
        overlay = component;
        parent.remove(this);
        parent.add(overlay);
        parent.revalidate();
        parent.repaint();
    }

    public void closeOverlay() {
        Container parent = overlay.getParent();
        parent.remove(overlay);
        overlay = null;
        parent.add(this);
        parent.revalidate();
        parent.repaint();
        input.releaseAll();
        requestFocusInWindow();
        timer.start();
    }

    private void update() {
        if (title != null)
            title.update(input);
        else if(ending != null)
            ending.update(input);
        else
            World.update(input);
        input.endFrame();
    }

    public void showTitle() {
        SoundManager.playMusic("/assets/audio/overworld.wav");
        title = new TitleScene(this);
        ending = null; 
    }

    public void showWorld() {
        SoundManager.playMusic("/assets/audio/overworld.wav");
        title = null;
        ending = null; 
    }
    
    public void showEnding() {
        SaveGame.delete();
        SoundManager.playMusic("/assets/audio/overworld.wav");
        title = null; 
        ending = new EndingScene(this);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0); // runs parent code as well

        Graphics2D g = (Graphics2D) g0.create(); // copy of g0 so scale and rendering hints can be changed without
                                                 // affecting every paint component
        try {
            g.scale(SCALE, SCALE);

            // specific settings for pixel-art
            // - interpolation: how to handle pixels when its scaled
            // - neighbor: enlarged pixel just copy the neighbor
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            if (title != null)
                title.draw(g);
            else if(ending != null)
                ending.draw(g);
            else World.draw(g);
        } finally {
            g.dispose();
        }
        Toolkit.getDefaultToolkit().sync(); // forces the painted scene to the screen
    }
}
