package game.overworld;

import java.util.Map;

import game.Pollution;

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
        prev[1] = Math.min(prev[0], prev[1] + increment);
        if (isComplete())
            status = "just-finished";
    }

    public void pollutionProgress(int newVal) {
        if (!status.equals("taken") || !tasks.containsKey("pollution_level"))
            return;
        tasks.get("pollution_level")[1] = newVal; // store the real value; isComplete checks <= target
        if (isComplete())
            status = "just-finished";
    }

    public boolean isComplete() {
        for (Map.Entry<String, int[]> task : tasks.entrySet()) {
            int target = task.getValue()[0], current = task.getValue()[1];
            boolean done = task.getKey().equals("pollution_level")
                    ? current <= target
                    : current >= target;
            if (!done)
                return false;
        }
        return true;
    }

    public void giveReward() {
        String[] parts = reward.split(":");
        if (parts[0].equals("game_finished"))
            return;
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
                            // "defeat_toxic_monster", new int[] { 1, 0 },
                            "defeat_trash_monster", new int[] { 3, 0 },
                            "pollution_level", new int[] { 50, Pollution.get() }),
                    "not-taken",
                    "potion:5",
                    "Our forest is in seriour trouble! Pollution Monsters have been appearing everywhere. They destroy plants, contaminate our waters and even intoxicate our fresh air! Please help restore our forest! Please defeat 3 Trash Monsters near here. We need to stop trash spreading deep in our forests!",
                    "Thank you for cleaning the Trash Monsters. Here are 5 potions to heal your Wildlings. We need to head deeper and handle the other monsters!");
            case 2 -> new Quest(
                    "Save the River",
                    Map.of(
                            "defeat_toxic_monster", new int[] { 3, 0 },
                            // "defeat_smog_monster", new int[] {1,0},
                            "defeat_trash_monster", new int[] { 2, 0 },
                            "pollution_level", new int[] { 30, Pollution.get() }),
                    "not-taken",
                    "antidote:2",
                    "We have to deal with these Toxic Monsters near the river to prevent them from contaminating our waters! Could you defeat 3 of these Toxic Monsters and 2 of the Trash Monsters?",
                    "You prevented them from spreading to our waters! Here are 2 antidotes to restore your fainted Wildlings! We are close to encountering the deepest part of the forest!");
            case 3 -> new Quest(
                    "Lift the Smog",
                    Map.of(
                            "defeat_smog_monster", new int[] { 5, 0 },
                            // "defeat_toxic_monster", new int[] { 1, 0 },
                            // "defeat_trash_monster", new int[] { 1, 0 },
                            "pollution_level", new int[] { 10, Pollution.get() }),
                    "not-taken",
                    "potion:5",
                    "The air here makes it so hard to breathe! I bet that if you defeat 5 Smog Monsters it'll be a lot better!",
                    "Ah, fresh air... Okay, we only have to beat the final Monster in the center of the forest!");
            case 4 -> new Quest(
                    "Restore Nature",
                    Map.of(
                            "defeat_boss_monster", new int[] { 1, 0 },
                            "pollution_level", new int[] { 0, Pollution.get() }
                ),
                    "not-taken",
                    "game_finished:1",
                    "Here it is! It's the Pollution Monster that ruined our forest! Please defeat it and restore the forest!",
                    "Thank you for restoring our forest! I hope you can continue to keep our environment healthy!");
            default -> null;
        };
    }

    // GETTER-SETTERS
    public String getTitle() {
        return title;
    }

    public Map<String, int[]> getTasks() {
        return tasks;
    }

    public String getStatus() {
        return status;
    }

    public String getReward() {
        return reward;
    }

    public String getStartDialog() {
        return startDialog;
    }

    public String getEndDialog() {
        return endDialog;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
