package game.world;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

import game.Camera;
import game.GamePanel;
import game.Input;
import game.Scene;
import game.TitleScene;
import game.battle.Battle;
import game.battle.BossMonster;
import game.battle.Pollution;
import game.battle.PollutionMonster;
import game.battle.Roster;
import game.battle.Wildling;
import game.ui.Dialog;
import game.ui.Menu;
import game.ui.PollutionBar;

public class OverworldScene implements Scene {

    private final GamePanel game;

    private final World world = new World();
    private final Player player = new Player(world.getStartX(), world.getStartY());
    private final Camera camera = new Camera();
    private final Dialog dialog = new Dialog();

    private final Menu menu = new Menu(world, dialog, this::save, this::quitToTitle);
    private final PollutionBar pollutionBar = new PollutionBar();

    private int fadeTimer = 0;

    public OverworldScene(GamePanel game) {
        this.game = game;
        Pollution.set(Pollution.START); // pollution is static, so a new game has to reset it
    }

    // returns false if the save couldn't be read, the scene is then a new game
    public boolean load() {
        return SaveGame.load(world, player);
    }

    private void save() {
        dialog.open(SaveGame.save(world, player) ? "Game saved." : "Couldn't save the game.");
    }

    private void quitToTitle() {
        game.switchTo(new TitleScene(game));
    }

    @Override
    public void update(Input input) {
        if (dialog.isOpen()) {
            dialog.update(input);
            return;
        }

        if (fadeTimer > 0)
            return;

        if (menu.isOpen()) {
            menu.update(input);
            return;
        }

        player.update(world, input);
        world.updateEnemies(player);


        /// SAMPE SINI
        if (player.consumeBattleTrigger()) {
            startBattle(Roster.randomEnemy(), null);
            return;
        }

        if (!player.isMoving() && input.wasPressed(KeyEvent.VK_E)) {
            Enemy enemy = world.enemyAt(player.facingX(), player.facingY());
            if (enemy != null) {
                enemy.faceTowards(player);
                // the boss only fights once Bob gave the quest, so the win always counts
                if (enemy.isBoss() && !bossQuestTaken()) {
                    dialog.open("A huge pollution monster blocks the den.\nTalk to Bob before you face it.");
                    return;
                }
                startBattle(enemy.toMonster(), enemy);
                return;
            }
            String text = world.interact(player);
            if (text != null)
                dialog.open(text);
        }
        if (!player.isMoving() && input.wasPressed(KeyEvent.VK_ESCAPE))
            menu.open();

        camera.follow(player.pixelX(), player.pixelY(), world);
    }

    // source is the monster on the map, null for a random grass encounter
    private void startBattle(PollutionMonster enemy, Enemy source) {
        Battle battle = new Battle(world.party, enemy, win -> endBattle(enemy, source, win));
        game.showOverlay(battle.getPanel());
    }

    private void endBattle(PollutionMonster enemy, Enemy source, boolean win) {
        game.closeOverlay();
        if (win && source != null)
            world.defeat(source);
        if (win) {
            Quest quest = world.getActiveQuest();
            if (quest != null) {
                quest.addProgress("defeat_" + monsterKey(enemy) + "_monster");
                quest.changePollutionProgress(Pollution.get());
                if (quest.isComplete()) {
                    world.cleanMap();
                    dialog.open("Area cleaned! Talk to Bob.");
                }
            }
        } else {
            for (Wildling wildling : world.party)
                wildling.heal(wildling.getMaxHP());
            dialog.open("Your Wildlings fled to safety and rested up.");
        }
    }

    private boolean bossQuestTaken() {
        Quest quest = world.getActiveQuest();
        return quest != null && quest.tasks.containsKey("defeat_boss_monster");
    }

    private static String monsterKey(PollutionMonster enemy) {
        if (enemy instanceof BossMonster)
            return "boss";
        return switch (enemy.getElement()) {
            case TOXIC -> "toxic";
            case SMOG -> "smog";
            default -> "trash";
        };
    }

    @Override
    public void draw(Graphics2D g) {
        Graphics2D worldG = (Graphics2D) g.create();
        worldG.translate(-camera.getX(), -camera.getY());
        world.draw(worldG);
        player.draw(worldG);
        worldG.dispose();

        pollutionBar.draw(g);
        menu.draw(g);
        dialog.draw(g);
        fadeAndMoveNpc(g);
    }

    // fade to black, move the npc while the screen is black, then fade back in
    private void fadeAndMoveNpc(Graphics2D g) {
        if (fadeTimer == 0 && !dialog.isOpen() && world.consumeNpcMove())
            fadeTimer = 40;
        if (fadeTimer == 0)
            return;

        fadeTimer--;
        if (fadeTimer == 20)
            world.moveNpcToNextLevel();

        int alpha = 255 * (20 - Math.abs(fadeTimer - 20)) / 20;
        g.setColor(new Color(0, 0, 0, alpha));
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
    }
}
