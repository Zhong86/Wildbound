package game;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import game.overworld.Enemy;
import game.overworld.Inventory;
import game.overworld.Player;
import game.overworld.Quest;
import game.overworld.World;

public class SaveGame {

    private static final Path FILE = Path.of("saves", "save.properties");

    public static boolean save(Player player) {
        Properties data = new Properties();

        // player pos
        data.setProperty("player.x", "" + player.getTileX());
        data.setProperty("player.y", "" + player.getTileY());
        data.setProperty("player.facing", "" + player.getFacing());

        // overworld
        data.setProperty("pollution", "" + Pollution.get());

        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 4; i++) {
            if (World.isCleaned(i)) {
                if (i > 1)
                    sb.append(",");
                sb.append(i);
            }
        }
        data.setProperty("world.cleaned", sb.toString());

        sb = new StringBuilder();
        for (Enemy enemy : World.enemies) {
            if (sb.length() > 0)
                sb.append(",");
            sb.append(enemy.getSpot());
        }
        String enemies = sb.toString();
        data.setProperty("world.enemies", enemies);

        data.setProperty("world.level", "" + World.currentLevel);
        Quest quest = World.npc.getQuest();
        if (quest != null) {
            data.setProperty("quest.status", quest.getStatus());
            for (Map.Entry<String, int[]> task : quest.getTasks().entrySet()) {
                int[] value = task.getValue();
                data.setProperty("quest.target." + task.getKey(), "" + value[0]);
                data.setProperty("quest.progress." + task.getKey(), "" + value[1]);
            }
        }
        for (Map.Entry<String, Integer> item : Inventory.getItems().entrySet())
            data.setProperty("inventory." + item.getKey(), "" + item.getValue());

        // party BLM
        //

        try {
            Files.createDirectories(FILE.getParent());
            try (Writer out = Files.newBufferedWriter(FILE)) {
                data.store(out, "Wildbound save");
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean load(Player player) {
        Properties data = new Properties();
        try (Reader in = Files.newBufferedReader(FILE)) {
            data.load(in);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        try {
            player.setTileX(num(data, "player.x"));
            player.setTileY(num(data, "player.y"));
            player.setFacing(num(data, "player.facing"));
            Pollution.set(num(data, "pollution"));

            World.setLevel(num(data, "world.level"));
            World.moveNpcToLevel(World.currentLevel);

            for (String level : data.getProperty("world.cleaned", "").split(","))
                if (!level.isEmpty())
                    World.cleanLevel(Integer.parseInt(level));

            String enemies = data.getProperty("world.enemies");
            if (enemies != null) {
                List<Integer> spots = new ArrayList<>();
                for (String spot : enemies.split(","))
                    if (!spot.isEmpty())
                        spots.add(Integer.parseInt(spot));

                World.keepEnemies(spots);
            }

            

            Quest quest = World.npc.getQuest();
            if (quest != null) {
                quest.setStatus(data.getProperty("quest.status", quest.getStatus()));
                for (Map.Entry<String, int[]> task : quest.getTasks().entrySet()) {
                    String saved = data.getProperty("quest.progress." + task.getKey());
                    if (saved != null)
                        task.getValue()[1] = Integer.parseInt(saved);
                }
            }

            Inventory.getItems().clear();
            for (String key : data.stringPropertyNames()) {
                if (key.startsWith("inventory."))
                    Inventory.add(key.substring("inventory.".length()), num(data, key));
            }

            // PARTY BLM

            return true;
        } catch (RuntimeException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static int num(Properties data, String key) {
        String value = data.getProperty(key);
        if (value == null)
            throw new IllegalStateException("Save is missing " + key);
        return Integer.parseInt(value.trim());
    }

    public static boolean exists() {
        return Files.exists(FILE);
    }

    public static void delete() {
        try {
            Files.deleteIfExists(FILE);
        } catch (IOException e) {
            System.err.println("Couldn't delete save: " + e.getMessage());
        }
    }
}
