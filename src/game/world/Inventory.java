package game.world;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import game.battle.Wildling;

public class Inventory {
    private static final Map<String, Integer> items = new LinkedHashMap<>();

    public void add(String item, int amount) {
        items.merge(item, amount, Integer::sum);
    }

    public boolean isEmpty() { return items.isEmpty(); }

    // applies the item to a wildling, returns the message to show
    public String use(String item, Wildling wildling) {
        String name = wildling.getName();
        switch (item) {
            case "potion" -> {
                if (wildling.isFainted() || wildling.getCurrentHP() == wildling.getMaxHP())
                    return "Can't use this item on " + name + ".";
                int before = wildling.getCurrentHP();
                wildling.heal(50);
                remove(item);
                return name + " recovered " + (wildling.getCurrentHP() - before) + " HP!";
            }
            case "antidote" -> {
                if (!wildling.isFainted())
                    return "Can't use this item on " + name + ".";
                wildling.heal(wildling.getMaxHP() / 2);
                remove(item);
                return name + " was revived!";
            }
            default -> {
                return "Can't use this item.";
            }
        }
    }

    private void remove(String item) {
        items.computeIfPresent(item, (k, v) -> v > 1 ? v - 1 : null);
    }

    public Map<String, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }

    public String summary() {
        StringBuilder text = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, Integer> item : items.entrySet()) {
            if (!first)
                text.append(", ");
            text.append(item.getKey() + " " + item.getValue());
            first = false;
        }
        return text.toString();
    }

    private static String label(String id) {
        String words = id.replace('_', ' ');
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }
}
