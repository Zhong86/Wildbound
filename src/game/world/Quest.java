package game.world;

import java.util.HashMap;
import java.util.Map;

public class Quest {

    protected String title;

    protected Map<String, Integer> tasks;
    protected Map<String, Integer> progress = new HashMap<>();
    protected String status = "not-taken"; // not-taken, taken, just-finished, done
    protected String reward; // manual parsing nnti

    protected String startDialog;
    protected String finishDialog;

    public Quest(String title, Map<String, Integer> tasks, String status, String reward, String startDialog,
            String finishDialog) {
        this.title = title;
        this.tasks = tasks;
        this.status = status;
        this.reward = reward;
        this.startDialog = startDialog;
        this.finishDialog = finishDialog;
    }

    public void addProgress(String task) {
        if(!status.equals("taken") || !tasks.containsKey(task)) return;
        progress.merge(task, 1, Integer::sum);
        if(isComplete()) status = "just-finished";
    }

    public boolean isComplete() {
        for (Map.Entry<String, Integer> task : tasks.entrySet()) {
            if (progress.getOrDefault(task.getKey(), 0) < task.getValue()) return false;
        }
        return true;
    }

    public static Quest forLevel(int level) {
    return switch (level) {
        case 1 -> new Quest(
            "Clear the Meadow",
            Map.of(
                    "defeat_smog_monster", 1, 
                    "defeat_toxic_monster", 1, 
                    "defeat_trash_monster", 2, 
                    "pollution_level", 50
            ),
            "not-taken",
            "potion:5",
            "Pollution monsters have taken over the meadow.\nCan you drive out three of them?",
            "Thank you, here's something for your trouble."
        );
        case 2 -> new Quest(
            "Save the River",
            Map.of(
                    "defeat_toxic_monster", 3, 
                    "defeat_smog_monster", 2, 
                    "defeat_trash_monster", 1,
                    "pollution_level", 30
            ),
            "not-taken",
            "antidote:2",
            "Something is leaking into the river.\nThe fish are gone and the water glows green.\nPlease stop the toxic monsters!",
            "The water is clearing up already. Take these, you'll need them."
        );
        case 3 -> new Quest(
            "Lift the Smog",
            Map.of(
                    "defeat_smog_monster", 3, 
                    "defeat_toxic_monster", 2, 
                    "defeat_trash_monster", 1,
                    "pollution_level", 10
            ),
            "not-taken",
            "potion:3",
            "Someone keeps burning trash out here.\nThe smog is so thick the trees can't breathe.\nCan you chase the smog monsters away?",
            "I can see the sky again! The way to the heart of the forest is open."
        );
        case 4 -> new Quest(
            "Restore Nature",
            Map.of(
                    "defeat_boss_monster", 1, 
                    "pollution_level", 0
            ),
            "not-taken",
            "game:finished",
            "You have to beat the boss",
            "You beat the game"
        );
        default -> null;
    };
}

}
