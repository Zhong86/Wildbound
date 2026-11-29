package game.world;

import java.awt.Graphics2D;
import java.util.List;
import java.util.Random;

public class NPC extends Entity {

    private static final Random RANDOM = new Random();

    protected List<String> dialogs;
    protected Quest quest;

    public NPC(int tileX, int tileY, String framesPath,
            List<String> dialog, Quest newQuest) {
        super(tileX, tileY, framesPath);
        this.dialogs = dialog;
        this.quest = newQuest;
    }

    public String talk(World world) {
        if (quest == null)
            return randomLine();
        switch (quest.status) {
            case "not-taken" -> {
                quest.status = "taken";
                return quest.startDialog;
            }
            case "just-finished" -> {
                quest.status = "done";
                quest.giveReward(world.inventory);
                return quest.finishDialog;
            }
            default -> {
                return randomLine();
            }
        }
    }

    public void moveToNext(int x, int y, int level) {
        tileX = x;
        tileY = y; 
        pixelOffsetX=0;
        pixelOffsetY=0;
        moving = false; 
        dialogs = linesFor(level);
        quest = Quest.forLevel(level);
    }

    public boolean questDone() {
        return quest != null && quest.status.equals("done");
    }

    private String randomLine() {
        return dialogs.get(RANDOM.nextInt(dialogs.size()));
    }

    public Quest getQuest() {
        return quest;
    }

    public static List<String> linesFor(int level) {
        return switch (level) {
            case 1 -> List.of(
                    "People used to have picnics here.",
                    "Don't leave your trash behind, okay?");
            case 2 -> List.of(
                    "I used to fish in this river.",
                    "Watch your step, that water burns.");
            case 4 -> List.of(
                    "That thing in the den is where all the pollution comes from.",
                    "Once it's gone, the forest can finally heal.");
            default -> List.of(
                    "Cough... the air here stings.",
                    "The heart of the forest is just past the smog.");
        };
    }

    @Override
    public void draw(Graphics2D g) {
        drawSprite(g);
    }

    // tmp 
    public void finish() {
        quest.finishQuest();
    }
}
