package game.world;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import game.battle.Pollution;
import game.battle.Wildling;

// one save slot, written as a plain key=value text file so it's easy to read and debug
public class SaveGame {

    private static final Path FILE = Path.of("saves", "save.properties");

    private SaveGame() {
    }

    public static boolean exists() {
        return Files.exists(FILE);
    }

    public static boolean save(World world, Player player) {
        Properties data = new Properties();

        data.setProperty("player.x", "" + player.tileX);
        data.setProperty("player.y", "" + player.tileY);
        data.setProperty("player.facing", "" + player.facing);
        data.setProperty("pollution", "" + Pollution.get());

        List<String> cleaned = new ArrayList<>();
        for (int level = 1; level <= 4; level++)
            if (world.isCleaned(level))
                cleaned.add("" + level);
        data.setProperty("world.cleaned", String.join(",", cleaned));

        List<String> enemies = new ArrayList<>();
        for (Enemy enemy : world.enemies)
            enemies.add("" + enemy.getSpot());
        data.setProperty("world.enemies", String.join(",", enemies));
        data.setProperty("world.boss", "" + enemies.contains("" + World.BOSS_SPOT));

        data.setProperty("npc.level", "" + world.npcLevel());
        Quest quest = world.npc.getQuest();
        if (quest != null) {
            data.setProperty("quest.status", quest.status);
            for (Map.Entry<String, Integer> task : quest.progress.entrySet())
                data.setProperty("quest.progress." + task.getKey(), "" + task.getValue());
        }

        for (Map.Entry<String, Integer> item : world.inventory.getItems().entrySet())
            data.setProperty("inventory." + item.getKey(), "" + item.getValue());

        for (int i = 0; i < world.party.length; i++) {
            Wildling w = world.party[i];
            String key = "party." + i + ".";
            data.setProperty(key + "level", "" + w.getLevel());
            data.setProperty(key + "maxHP", "" + w.getMaxHP());
            data.setProperty(key + "hp", "" + w.getCurrentHP());
            data.setProperty(key + "xp", "" + w.getExperience());
        }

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

    // fills a freshly created world and player with the saved progress
    public static boolean load(World world, Player player) {
        Properties data = new Properties();
        try (Reader in = Files.newBufferedReader(FILE)) {
            data.load(in);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        try {
            player.tileX = num(data, "player.x");
            player.tileY = num(data, "player.y");
            player.facing = num(data, "player.facing");
            Pollution.set(num(data, "pollution"));

            for (String level : data.getProperty("world.cleaned", "").split(","))
                if (!level.isEmpty())
                    world.cleanLevel(Integer.parseInt(level));

            // saves from before overworld enemies existed have no list, they keep every enemy
            String enemies = data.getProperty("world.enemies");
            if (enemies != null) {
                List<Integer> spots = new ArrayList<>();
                for (String spot : enemies.split(","))
                    if (!spot.isEmpty())
                        spots.add(Integer.parseInt(spot));
                // saves from before the boss existed don't list it, it should still be there
                if (data.getProperty("world.boss") == null)
                    spots.add(World.BOSS_SPOT);
                world.keepEnemies(spots);
            }

            world.placeNpc(num(data, "npc.level"));
            Quest quest = world.npc.getQuest();
            if (quest != null) {
                quest.status = data.getProperty("quest.status", quest.status);
                quest.progress.clear();
            }

            for (String key : data.stringPropertyNames()) {
                if (key.startsWith("quest.progress.") && quest != null)
                    quest.progress.put(key.substring("quest.progress.".length()), num(data, key));
                else if (key.startsWith("inventory."))
                    world.inventory.add(key.substring("inventory.".length()), num(data, key));
            }

            for (int i = 0; i < world.party.length; i++) {
                String key = "party." + i + ".";
                world.party[i].restore(num(data, key + "level"), num(data, key + "maxHP"),
                        num(data, key + "hp"), num(data, key + "xp"));
            }
            return true;
        } catch (RuntimeException e) {
            // missing or broken values, the save is from an older version or was edited by hand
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
}
