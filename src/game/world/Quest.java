package game.world;

import java.util.HashMap;
import java.util.Map;

import game.battle.Pollution;

public class Quest {

    protected String title;
    protected Map<String, Integer> tasks;
    protected Map<String, Integer> progress = new HashMap<>();
    protected String status = "not-taken"; // not-taken, taken, just-finished, done
    protected String reward; // manual parsing nnti, TEXT_2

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
        if (!status.equals("taken") || !tasks.containsKey(task))
            return;
        progress.merge(task, 1, Integer::sum);
        if (isComplete())
            status = "just-finished";
    }

    public void changePollutionProgress(int val) {
        if (!status.equals("taken") || !tasks.containsKey("pollution_level"))
            return;
        progress.put("pollution_level", val);
        if (isComplete())
            status = "just-finished";

    }

    public boolean isComplete() {
        for (Map.Entry<String, Integer> task : tasks.entrySet()) {
            String key = task.getKey();
            int val = task.getValue();
            if (key.equals("pollution_level")) {
                int curr = Pollution.get();
                if (curr > val)
                    return false;
            } else if (progress.getOrDefault(key, 0) < val)
                return false;
        }
        return true;
    }

    public void giveReward(Inventory inventory) {
        String[] parts = reward.split(":");
        inventory.add(parts[0], Integer.parseInt(parts[1]));
    }

    public String summary() {
        StringBuilder text = new StringBuilder(title + " - " + statusLabel() + "\n");
        boolean first = true;
        for (Map.Entry<String, Integer> task : tasks.entrySet()) {
            int done = Math.min(progress.getOrDefault(task.getKey(), 0), task.getValue());
            if (!first)
                text.append(", ");
            text.append(label(task.getKey())).append(" ").append(done).append("/").append(task.getValue());
            first = false;
        }
        return text.toString();
    }

    private String statusLabel() {
        return switch (status) {
            case "taken" -> "In progress";
            case "just-finished" -> "Done! Go back to Bob";
            default -> status;
        };
    }

    private static String label(String id) {
        String words = id.replace('_', ' ');
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }

    public static Quest forLevel(int level) {
        return switch (level) {
            case 1 -> new Quest(
                    "Clear the Meadow",
                    Map.of(
                            //"defeat_smog_monster", 1,
                            "defeat_toxic_monster", 1,
                            //"defeat_trash_monster", 2,
                            "pollution_level", 50),
                    "not-taken",
                    "potion:5",
                    "Pollution monsters have taken over the meadow.\nCan you drive out three of them?",
                    "Thank you, here's 5 potions for your trouble.");
            case 2 -> new Quest(
                    "Save the River",
                    Map.of(
                            "defeat_toxic_monster", 3,
                            //"defeat_smog_monster", 2,
                            //"defeat_trash_monster", 1,
                            "pollution_level", 30),
                    "not-taken",
                    "antidote:2",
                    "Something is leaking into the river.\nThe fish are gone and the water glows green.\nPlease stop the toxic monsters!",
                    "The water is clearing up already. Take these, you'll need them.");
            case 3 -> new Quest(
                    "Lift the Smog",
                    Map.of(
                            "defeat_smog_monster", 1,
                            //"defeat_toxic_monster", 2,
                            //"defeat_trash_monster", 1,
                            "pollution_level", 10),
                    "not-taken",
                    "potion:3",
                    "Someone keeps burning trash out here.\nThe smog is so thick the trees can't breathe.\nCan you chase the smog monsters away?",
                    "I can see the sky again! The way to the heart of the forest is open.");
            case 4 -> new Quest(
                    "Restore Nature",
                    Map.of(
                            "defeat_boss_monster", 1,
                            "pollution_level", 0),
                    "not-taken",
                    "game_finished:1",
                    "You have to beat the boss",
                    "You beat the game");
            default -> null;
        };
    }


    // tmp func utk test cepet
    public void finishQuest() {
        status = "just-finished";       
    }
}
