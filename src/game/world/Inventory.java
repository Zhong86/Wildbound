package game.world;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Inventory {
    private final Map<String, Integer> items = new LinkedHashMap<>();

    public void add(String item, int amount) {
        items.merge(item, amount, Integer::sum);
    }

    public Map<String, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }
}
