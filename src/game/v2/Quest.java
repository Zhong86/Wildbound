package game.v2;

import java.util.Map;

public class Quest {

    protected String title;
    protected Map<String, int[]> tasks; // Task-Name: { target, current }
    protected String status = "not-taken"; // not-taken, taken, just-finished, done
    protected String reward; // manual parsing, REWARD_3

    protected String startDialog;
    protected String endDialog;

    public Quest(String title, Map<String, int[]> tasks, String status, String reward, String startDialog,
            String endDialog) {
        this.title = title;
        this.tasks = tasks;
        this.status = status;
        this.reward = reward;
        this.startDialog = startDialog;
        this.endDialog = endDialog;
    }

    public void addProgress(String task, int increment) {
        if (!status.equals("taken") || !tasks.containsKey(task))
            return;
        int[] prev = tasks.get(task);
        int update = Math.max(prev[0], prev[1] + increment);
        tasks.put(task, new int[] { prev[0], update });
        if (isComplete())
            status = "just-finished";
    }

    public boolean isComplete() {
        for (Map.Entry<String, int[]> task : tasks.entrySet()) {
            String key = task.getKey();
            int[] val = task.getValue();
            if (!key.equals("pollution_level") && val[0] < val[1])
                return false;
            if (val[1] < val[0])
                return false;
        }
        return true;
    }

    public void giveReward() {
        String[] parts = reward.split("_");
        Inventory.add(parts[0], Integer.parseInt(parts[1]));
    }

    public String summary() {
        String statusText = status.equals("taken")
                ? "In progress"
                : "Done! Go back to Bob";

        StringBuilder sb = new StringBuilder(title + " - " + statusText + "\n");
        boolean first = true;
        for (Map.Entry<String, int[]> task : tasks.entrySet()) {
            if (!first)
                sb.append(", ");
            String cleanKey = task.getKey().replace("_", " ");
            String newTitle = cleanKey.substring(0, 1).toUpperCase() + cleanKey.substring(1);
            int[] vals = task.getValue();
            sb.append(newTitle + " " + vals[1] + "/" + vals[0]);
            first = false;
        }
        return sb.toString();
    }

    public static Quest forLevel(int level) {
        return switch (level) {
            case 1 -> new Quest(
                    "Clear the Meadow",
                    Map.of(
                            // "defeat_smog_monster", new int[] {},
                            "defeat_toxic_monster", new int[] {1,0},
                            // "defeat_trash_monster", new int[] {1,0},
                            "pollution_level", new int[] {50, Pollution.get()}),
                    "not-taken",
                    "potion:5",
                    "Pollution monsters have taken over the meadow.\nCan you drive out three of them?",
                    "Thank you, here's 5 potions for your trouble.");
            case 2 -> new Quest(
                    "Save the River",
                    Map.of(
                            "defeat_toxic_monster", new int[] {1,0},
                            // "defeat_smog_monster", new int[] {1,0},
                            // "defeat_trash_monster", new int[] {1,0},
                            "pollution_level", new int[] {30, Pollution.get()}),
                    "not-taken",
                    "antidote:2",
                    "Something is leaking into the river.\nThe fish are gone and the water glows green.\nPlease stop the toxic monsters!",
                    "The water is clearing up already. Take these, you'll need them.");
            case 3 -> new Quest(
                    "Lift the Smog",
                    Map.of(
                            "defeat_smog_monster", new int[] {1,0},
                            "defeat_toxic_monster", new int[] {1,0},
                            "defeat_trash_monster", new int[] {1,0},
                            "pollution_level", new int[] {10, Pollution.get()}),
                    "not-taken",
                    "potion:3",
                    "Someone keeps burning trash out here.\nThe smog is so thick the trees can't breathe.\nCan you chase the smog monsters away?",
                    "I can see the sky again! The way to the heart of the forest is open.");
            case 4 -> new Quest(
                    "Restore Nature",
                    Map.of(
                            "defeat_boss_monster", new int[] {1,0},
                            "pollution_level", new int[] {0,Pollution.get()}),
                    "not-taken",
                    "game_finished:1",
                    "You have to beat the boss",
                    "You beat the game");
            default -> null;
        };
    }

}
