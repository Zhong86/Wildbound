package game.world;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Inventory {
    private final Map<String, Integer> items = new LinkedHashMap<>();

    public void add(String item, int amount) {
        items.merge(item, amount, Integer::sum);
    }

    public boolean isEmpty() { return items.isEmpty(); }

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
