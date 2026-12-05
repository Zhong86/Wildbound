package game.overworld;

import java.awt.Graphics2D;
import java.util.Random;

public class NPC extends Entity {

    private static final Random RANDOM = new Random();

    public final String NAME = "BOB";
    protected final String[][] DIALOGS = {
            {}, // kosong krn index 0
            {
                    "Fire can clear Trash Monsters easily! But this also causes the pollution to increase :(",
                    "Don't leave your trash behind, okay?"
            },
            {
                    "I used to fish in this river.",
                    "Water can wash away Toxic Monsters really well even if it contaminates them..."
            },
            {
                    "Cough... the air here stings.",
                    "Nature can purify Smog Monsters effectively!"
            }, 
            {
                    "This is it! Once you clear this, the forest will be restored!", 
                    "Goodluck to you. Don't you dare go hollow..."
            }
    };

    protected Quest quest;

    protected NPC(int tileX, int tileY, String path, Quest newQuest) {
        super(tileX, tileY, path);
        this.quest = newQuest;
    }

    public String talk(int level) {
        if (quest == null)
            return randomLine(level);
        switch (quest.status) {
            case "not-taken" -> {
                quest.status = "taken";
                return quest.startDialog;
            }
            case "just-finished" -> {
                quest.status = "done"; 
                return quest.endDialog;
            }
            default -> {
                return randomLine(level);
            }
        }
    }

    public void moveToNext(int x, int y, int level) {
        tileX=x;
        tileY=y;
        pixelOffsetX=0;
        pixelOffsetY=0;
        moving = false;
        quest = Quest.forLevel(level);
    }

    public String randomLine(int level) {
        int r = RANDOM.nextInt(DIALOGS[level].length);
        return DIALOGS[level][r];
    }

    public Quest getQuest() { return quest; }

    @Override
    public void draw(Graphics2D g) {
        drawSprite(g);
    }
}
